#!/usr/bin/env python3
"""Full-match video of our two robots at States, cut from the division streams and pushed to the throwaway
branch match-video/USMINWCMP for a cloud session to fetch (YouTube refuses cloud sessions, so this runs on the
mentor's laptop).

    py -3 tools/partner-clips/match_video.py                 # every played match of both teams on 11 Dec
    py -3 tools/partner-clips/match_video.py --day all       # every played match
    py -3 tools/partner-clips/match_video.py --cookies edge  # if YouTube asks to sign in
    py -3 tools/partner-clips/match_video.py --fix "MC Q-13=3:41:07"   # a match's AUTO start in its stream, by hand

One file per match per team: 20 s before the field's AUTO start to 15 s after the end of TeleOp, whole frame,
720p H.264, no audio, with a .json beside it and index.json at the branch root. AUTO start is found by
clips.py's scoreboard-hand search; where that fails the FTCScout clock is used with wider margins and the
file's json says so ("how": "clock"). A frame 18 s into each file (scoreboard at or just before 2:30) is saved
in <work>/check/ to look at. Pushed after every two clips. Standard library only; ffmpeg, yt-dlp and Deno as
clips.py finds them.
"""
import argparse
import datetime as dt
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import clips as C  # noqa: E402

EVENT = 'USMINWCMP'
BRANCH = 'match-video/' + EVENT
# Division code on FTCScout, team, short name for --fix, and each day's stream (titles checked 12 Dec 2026:
# both "... Division - Day 1", streamed live on 11 Dec; Day 2 is the 12 Dec stream).
DIVISIONS = (
    ('USMINWCMPMC', 20245, 'MC', {'2026-12-11': 'https://www.youtube.com/watch?v=4L5qX1V4OYk',
                                  '2026-12-12': 'https://www.youtube.com/watch?v=OHbduK2NWVw'}),
    ('USMINWCMPWF', 19429, 'WF', {'2026-12-11': 'https://www.youtube.com/watch?v=_XkipkJ4F9A',
                                  '2026-12-12': 'https://www.youtube.com/watch?v=EqupN_0hpRo'}),
)
PRE_S = 20.0
MATCH_S = 30.0 + 8.0 + 120.0    # AUTO, transition, TeleOp
POST_S = 15.0
CLOCK_PAD_S = 45.0              # extra each side when only the clock places the match
EASTERN = dt.timezone(dt.timedelta(hours=-5))


def git(repo, *a, check=True):
    r = subprocess.run(['git', '-C', repo] + list(a), capture_output=True, text=True)
    if check and r.returncode != 0:
        raise RuntimeError('git %s: %s' % (' '.join(a), r.stderr.strip()[-400:]))
    return r.stdout.strip()


def branch_repo(work, push):
    """A separate small repository holding only the throwaway branch, so the biobuzz checkout is never touched."""
    repo = os.path.join(work, 'branch')
    if not os.path.isdir(os.path.join(repo, '.git')):
        os.makedirs(repo, exist_ok=True)
        git(repo, 'init', '-q')
        git(repo, 'remote', 'add', 'origin', git(C.ROOT, 'remote', 'get-url', 'origin'))
        for k in ('user.name', 'user.email'):
            v = git(C.ROOT, 'config', k, check=False)
            if v:
                git(repo, 'config', k, v)
        if push and subprocess.run(['git', '-C', repo, 'fetch', '-q', 'origin', BRANCH], capture_output=True).returncode == 0:
            git(repo, 'checkout', '-q', '-b', BRANCH, 'FETCH_HEAD')
        else:
            git(repo, 'checkout', '-q', '--orphan', BRANCH)
        with open(os.path.join(repo, '.git', 'info', 'exclude'), 'a', encoding='utf-8') as f:
            f.write('*.part.mp4\n*.part\n')
        readme = os.path.join(repo, 'README.md')
        if not os.path.exists(readme):
            with open(readme, 'w', encoding='utf-8') as f:
                f.write('Throwaway: full-match stream video of 19429 and 20245 at %s (tools/partner-clips/match_video.py). Never merged.\n' % EVENT)
    return repo


def save_index(repo, team, missing):
    """index.json from the .mp4.json files on disk, so two runs at once (one per --team) both end up in it."""
    path = os.path.join(repo, 'index.json')
    old = C.jload(path, {}) or {}
    files = []
    for f in sorted(os.listdir(repo)):
        if f.endswith('.mp4.json') and os.path.exists(os.path.join(repo, f[:-5])):
            d = C.jload(os.path.join(repo, f))
            files.append({'file': f[:-5], 'match': d['match'], 'team': d['team'], 'alliance': d['alliance'],
                          'url': d['url'], 'from': d['from'], 'how': d['how']})
    have = set((f['match'], f['team']) for f in files)
    keep = [x for x in old.get('missing', []) if x['team'] != team] + missing
    C.jsave(path, {'event': EVENT, 'files': files, 'missing': [x for x in keep if (x['match'], x['team']) not in have]})


def commit_push(repo, msg, push):
    for i in range(6):  # another run may hold the repository's lock for a moment
        try:
            git(repo, 'add', '-A')
            if not git(repo, 'status', '--porcelain'):
                break
            git(repo, 'commit', '-q', '-m', msg)
            break
        except RuntimeError:
            if i == 5:
                raise
            C.time.sleep(3)
    if not push:
        return
    for i in range(4):
        r = subprocess.run(['git', '-C', repo, 'push', '-q', '-u', 'origin', BRANCH], capture_output=True, text=True)
        if r.returncode == 0:
            C.say('  pushed: %s' % msg)
            return
        C.time.sleep(2 * 2 ** i)
    C.say('  PUSH FAILED (%s); the commit is kept, the next push retries' % r.stderr.strip()[-200:])


def download(streams, url, t0, dur, raw):
    """One section of the stream, by yt-dlp itself (its own YouTube handling, progress on screen), cut exactly at t0."""
    a = [C.tool('yt-dlp'), '--no-playlist', '--force-overwrites', '--no-part']
    try:
        a += ['--js-runtimes', 'deno:' + C.tool('deno')]
    except SystemExit:
        pass
    if streams.cookies:
        a += ['--cookies-from-browser', streams.cookies]
    a += ['-f', C.FMT_CUT, '--download-sections', '*%.2f-%.2f' % (t0, t0 + dur), '--force-keyframes-at-cuts',
          '--remux-video', 'mp4', '-o', raw, url]
    if os.path.exists(raw):
        os.remove(raw)
    if subprocess.run(a).returncode != 0 or not os.path.exists(raw):
        raise RuntimeError('yt-dlp could not download the section (its messages are above)')


def encode(src, headers, t0, dur, out, crf):
    C.run(C.ffmpeg_input(src, headers, t0, dur) + [
        '-vf', 'scale=-2:720', '-an', '-c:v', 'libx264', '-preset', 'fast', '-crf', str(crf),
        '-pix_fmt', 'yuv420p', '-movflags', '+faststart', out])


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--work', help='work folder (default %%USERPROFILE%%\\BIOBUZZ-Clips\\match-video)')
    ap.add_argument('--day', default='2026-12-11', help="local (Eastern) date of the matches, or 'all'")
    ap.add_argument('--team', type=int, help='only this team')
    ap.add_argument('--cookies', help="yt-dlp --cookies-from-browser, e.g. 'edge' or 'chrome'")
    ap.add_argument('--fix', action='append', default=[], help='"MC Q-13=h:mm:ss": AUTO start in the stream, by hand')
    ap.add_argument('--clock', action='store_true', help='skip the scoreboard-hand search: place every match by the FTCScout clock, with wider margins')
    ap.add_argument('--again', action='store_true', help='cut files that exist again')
    ap.add_argument('--no-push', action='store_true')
    a = ap.parse_args()
    work = a.work or os.path.join(os.path.expanduser('~'), 'BIOBUZZ-Clips', 'match-video')
    os.makedirs(os.path.join(work, 'check'), exist_ok=True)
    push = not a.no_push
    repo = branch_repo(work, push)
    streams = C.Streams(work, a.cookies)
    missing = []
    fixes_in = dict(f.split('=', 1) for f in a.fix)
    since_push = 0

    for code, team, short, by_day in DIVISIONS:
        if a.team and a.team != team:
            continue
        ev = C.gql('{ eventByCode(season: %d, code: "%s") { matches { matchNum tournamentLevel series actualStartTime '
                   'teams { teamNumber alliance station } } } }' % (C.SEASON, code))['eventByCode']
        rows = []
        for m in ev['matches']:
            if not m.get('actualStartTime'):
                continue
            day = dt.datetime.fromtimestamp(C.utc(m['actualStartTime']), EASTERN).strftime('%Y-%m-%d')
            name = ('Q-%d' % m['matchNum']) if m['tournamentLevel'] == 'Quals' else \
                '%s-%d-%d' % (m['tournamentLevel'][:2].upper(), m['series'], m['matchNum'])
            rows.append({'match': name, 'start_utc': m['actualStartTime'], 'day': day, 'stream': by_day.get(day),
                         'teams': m['teams']})
        ours = [r for r in rows if any(t['teamNumber'] == team for t in r['teams']) and a.day in ('all', r['day'])]
        C.say('%s %d: %d matches: %s' % (code, team, len(ours), ', '.join(r['match'] for r in ours)))
        for url in sorted(set(r['stream'] for r in ours if r['stream'])):
            todo = [r for r in ours if r['stream'] == url]
            todo = [r for r in todo if a.again or not os.path.exists(os.path.join(repo, '%s_%s_%d.mp4' % (EVENT, r['match'], team)))]
            if not todo:
                continue
            try:
                info = streams.info(url)
                C.say('  stream %s "%s"' % (url, info.get('title')))
                fixes = {C.mkey(code, k.split(' ', 1)[1]): C.parse_hms(v) for k, v in fixes_in.items() if k.split(' ')[0] == short}
                found = {} if a.clock else C.locate(streams, code, url, [r['match'] for r in todo], rows, fixes, C.say)
            except (RuntimeError, SystemExit) as err:
                C.say('  %s: %s' % (url, str(err)[-400:]))
                missing += [{'match': r['match'], 'team': team, 'stream': url, 'why': str(err)[-200:]} for r in todo]
                save_index(repo, team, [x for x in missing if x['team'] == team])
                continue
            for r in sorted(todo, key=lambda r: r['start_utc']):
                k = r['match']
                if k in found:
                    start, how = found[k]
                    t0, dur = start - PRE_S, PRE_S + MATCH_S + POST_S
                elif info.get('start') is not None:
                    start, how = C.utc(r['start_utc']) - info['start'], 'clock'
                    t0, dur = start - PRE_S - CLOCK_PAD_S, PRE_S + MATCH_S + POST_S + 2 * CLOCK_PAD_S
                else:
                    missing.append({'match': k, 'team': team, 'stream': url, 'why': 'not found in the stream'})
                    continue
                t0 = max(0.0, t0)
                base = '%s_%s_%d.mp4' % (EVENT, k, team)
                out = os.path.join(repo, base)
                try:
                    raw = os.path.join(work, 'raw-%d.mp4' % team)
                    download(streams, url, t0, dur, raw)
                    encode(raw, '', 0, dur, out + '.part.mp4', 26)
                    if os.path.getsize(out + '.part.mp4') > 48e6:
                        encode(raw, '', 0, dur, out + '.part.mp4', 31)
                    os.remove(raw)
                    if os.path.getsize(out + '.part.mp4') < 500000:
                        raise RuntimeError('the clip came out empty')
                    os.replace(out + '.part.mp4', out)
                    C.run([C.tool('ffmpeg'), '-hide_banner', '-loglevel', 'error', '-y', '-ss', '%.1f' % (start - t0 - 2), '-i', out,
                           '-frames:v', '1', os.path.join(work, 'check', base + '.jpg')])
                except RuntimeError as err:
                    C.say('  %s: %s' % (k, str(err)[-300:]))
                    missing.append({'match': k, 'team': team, 'stream': url, 'why': str(err)[-200:]})
                    continue
                me = next(t for t in r['teams'] if t['teamNumber'] == team)
                doc = {'event': EVENT, 'division': code, 'match': k, 'team': team, 'alliance': me['alliance'],
                       'station': 1 if me['station'] == 'One' else 2, 'url': url, 'from': round(t0, 2),
                       'auto_start_in_file': round(start - t0, 2), 'how': how, 'field_start_utc': r['start_utc'],
                       'partner': [t['teamNumber'] for t in r['teams'] if t['alliance'] == me['alliance'] and t['teamNumber'] != team],
                       'opponents': [t['teamNumber'] for t in r['teams'] if t['alliance'] != me['alliance']]}
                C.jsave(out + '.json', doc)
                save_index(repo, team, [x for x in missing if x['team'] == team])
                C.say('  %-5s %d  AUTO at %s (%s), %.0f MB -> %s' % (k, team, C.hms(start), how, os.path.getsize(out) / 1e6, base))
                since_push += 1
                if since_push >= 2:
                    commit_push(repo, 'Match video: through %s %s' % (short, k), push)
                    since_push = 0
    for _, team, _, _ in DIVISIONS:
        if not a.team or a.team == team:
            save_index(repo, team, [x for x in missing if x['team'] == team])
    commit_push(repo, 'Match video: index', push)
    index = C.jload(os.path.join(repo, 'index.json'))
    C.say('%d files, %d missing. Look at the frames in %s (scoreboard at or just before 2:30, right match number).'
          % (len(index['files']), len(index['missing']), os.path.join(work, 'check')))
    for x in index['missing']:
        C.say('  missing: %s %s (%s)' % (x['team'], x['match'], x['why']))


if __name__ == '__main__':
    main()
