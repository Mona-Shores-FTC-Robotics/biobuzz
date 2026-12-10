"""Partner AUTO clips: every division team's matches at its latest event, cut from the FiM stream to AUTO
only, read for timings, reviewed by a student, and written back to biobuzz. Runs on the mentor's laptop
(the streams are too big for a cloud session). The procedure is .claude/skills/partner-clips/SKILL.md.

  python tools/partner-clips/clips.py index  [--partners auto|N,N,...] [--partner-events all|latest]
  python tools/partner-clips/clips.py cut    [--team N] [--event CODE] [--limit N]
  python tools/partner-clips/clips.py sheets [--team N]
  python tools/partner-clips/clips.py frames EVENT MATCH --from S --to S [--step S] [--crop x,y,w,h]
  python tools/partner-clips/clips.py todo   [--team N]           what is still to read
  python tools/partner-clips/clips.py check                       validates proposed.json
  python tools/partner-clips/clips.py review                      writes review.html
  python tools/partner-clips/clips.py publish [FILE]               reviewed rows -> TeamCode/autos/partner-timings.json
  python tools/partner-clips/clips.py brief                        briefs/<team>.html, one page per partner
  python tools/partner-clips/clips.py status

Work folder: %USERPROFILE%\\BIOBUZZ-Clips (or $BIOBUZZ_CLIPS, or --work). ffmpeg, yt-dlp and Deno are the
BIOBUZZ Replay setup's (%LOCALAPPDATA%\\BIOBUZZ-Replay\\tools), else whatever is on PATH.

Times are field AUTO seconds from the AUTO start buzzer. Every clip starts PRE_S (3 s) before it, so a
clip's second t is match second t - 3. AUTO start in the stream is found from the scoreboard's transition
hand (the replay tool's template and crop): start = hand - 30.45 s. Python 3.8+, standard library only.
"""
import argparse
import datetime as dt
import glob
import html
import json
import math
import os
import re
import shutil
import ssl
import subprocess
import sys
import time
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE)
import timings as T  # noqa: E402

SEASON = 2026
STATES = 'USMINWCMP'
# Our two divisions at States (FiM, 9 Dec 2026): 20245 in Marie Curie, 19429 in Woodie Flowers. One index covers both.
DIVISION = 'USMINWCMPMC,USMINWCMPWF'
OURS = (19429, 20245)
PARTNERS_JSON = os.path.join(ROOT, 'TeamCode', 'autos', 'states-partners.json')
HAND = os.path.join(ROOT, 'tools', 'advantagescope', 'replay', 'marker', 'scoreboard-hand.gray')
# The FiM overlay's transition hand: where it sits (the replay tool's Replay.ps1 $HandCrop, as fractions of the
# frame) and its picture (the replay tool's 28x24 template), compared at 14x12: coarse enough that the 480p
# probe stream matches as well as 720p does (Fruitport Q-2: hand 0.93 at 720p, 0.81 at 360p; no hand at most
# 0.71 at 720p, 0.65 at 360p).
HAND_W, HAND_H = 14, 12
HAND_CROP = 'crop=iw*0.036458:ih*0.052778:iw*0.481771:ih*0.834259,scale=%d:%d:flags=area,format=gray' % (HAND_W, HAND_H)
HAND_THR = 0.76
HAND_AFTER_START_S = 30.45      # field AUTO start = hand - this (tools/match-review SWITCH_AFTER_PLAY_S)
PRE_S, POST_S = 3.0, 40.0       # a clip: 3 s before AUTO start to 40 s after (a TIP settling by 38 s counts)
PROBE_FPS = 15
FMT_PROBE = 'bv*[height<=480][height>=360][vcodec^=avc1]/bv*[height<=480][height>=360]/b[height<=480][height>=360]/bv*[height<=720]/b'
FMT_CUT = 'bv*[height<=720][vcodec^=avc1]/bv*[height<=720][vcodec!^=av01]/b[height<=720]/b'
URL_TTL_S = 3 * 3600


# --- Small helpers -------------------------------------------------------------------------------

def say(*a):
    print(*a, flush=True)


def die(msg):
    sys.exit('clips: ' + msg)


def work_dir(a):
    w = a.work or os.environ.get('BIOBUZZ_CLIPS') or os.path.join(os.path.expanduser('~'), 'BIOBUZZ-Clips')
    os.makedirs(w, exist_ok=True)
    return w


def jload(path, default=None):
    if os.path.exists(path):
        with open(path, encoding='utf-8') as f:
            return json.load(f)
    return default


def jsave(path, doc):
    os.makedirs(os.path.dirname(path) or '.', exist_ok=True)
    tmp = path + '.part'
    with open(tmp, 'w', encoding='utf-8') as f:
        json.dump(doc, f, indent=1)
    os.replace(tmp, path)


def ssl_ctx():
    ca = os.environ.get('SSL_CERT_FILE') or ('/root/.ccr/ca-bundle.crt' if os.path.exists('/root/.ccr/ca-bundle.crt') else None)
    return ssl.create_default_context(cafile=ca)


def http(url, data=None, headers=None, tries=4, fatal=True):
    for i in range(tries):
        try:
            req = urllib.request.Request(url, data, dict({'User-Agent': 'biobuzz-partner-clips/1'}, **(headers or {})))
            with urllib.request.urlopen(req, timeout=60, context=ssl_ctx()) as r:
                return r.read().decode('utf-8', 'replace')
        except Exception as e:  # noqa: BLE001
            if i == tries - 1:
                if fatal:
                    die('could not fetch %s: %s' % (url, e))
                raise
            # A 429 (FiM AV limits quick requests) wants a longer pause than a dropped connection.
            time.sleep((10 if '429' in str(e) else 2) * 2 ** i)


def cached(work, name, fetch, max_age_s=None):
    f = os.path.join(work, 'cache', name)
    if os.path.exists(f) and (max_age_s is None or time.time() - os.path.getmtime(f) < max_age_s):
        return jload(f)
    doc = fetch()
    jsave(f, doc)
    return doc


def gql(q):
    doc = json.loads(http('https://api.ftcscout.org/graphql', json.dumps({'query': q}).encode(),
                          {'content-type': 'application/json'}))
    if doc.get('errors'):
        die('FTCScout: %s' % doc['errors'][0].get('message'))
    return doc['data']


def utc(s):
    return dt.datetime.fromisoformat(s.replace('Z', '+00:00')).timestamp()


def safe(s):
    return re.sub(r'[^A-Za-z0-9-]', '', s)


def clip_name(m):
    red = '-'.join(str(t) for t in m['red'])
    blue = '-'.join(str(t) for t in m['blue'])
    return '%s/%s_red-%s_blue-%s.mp4' % (m['event'], safe(m['match']), red, blue)


def mkey(event, match):
    return '%s %s' % (event, match)


# --- Tools on the laptop -------------------------------------------------------------------------

def tool(name):
    exe = name + ('.exe' if os.name == 'nt' else '')
    replay = os.path.join(os.environ.get('LOCALAPPDATA', ''), 'BIOBUZZ-Replay', 'tools', exe)
    if os.environ.get('LOCALAPPDATA') and os.path.exists(replay):
        return replay
    p = shutil.which(name)
    if p:
        return p
    die('%s not found: run the BIOBUZZ Replay setup (tools/advantagescope/replay/README.md, step 1), '
        'or install it and put it on PATH' % name)


def run(cmd, binary=False):
    r = subprocess.run(cmd, capture_output=True)
    if r.returncode != 0:
        raise RuntimeError('%s failed: %s' % (os.path.basename(cmd[0]), r.stderr.decode('utf-8', 'replace')[-800:]))
    return r.stdout if binary else r.stdout.decode('utf-8', 'replace')


class Streams:
    """yt-dlp lookups: a stream's start time and length (cached for good), and a format's direct URL with its
    HTTP headers (cached for URL_TTL_S, since YouTube's URLs expire)."""

    def __init__(self, work, cookies=None):
        self.work, self.cookies, self.mem = work, cookies, {}

    def _yt(self, url, fmt, fields):
        deno = None
        try:
            deno = tool('deno')
        except SystemExit:
            pass
        a = [tool('yt-dlp'), '--no-playlist', '--no-warnings']
        if deno:
            a += ['--js-runtimes', 'deno:' + deno]
        if self.cookies:
            a += ['--cookies-from-browser', self.cookies]
        if fmt:
            a += ['-f', fmt]
        for f in fields:
            a += ['-O', f]
        out = run(a + [url]).strip().splitlines()
        if len(out) < len(fields):
            raise RuntimeError('yt-dlp gave %d of %d fields for %s' % (len(out), len(fields), url))
        return out

    def info(self, url):
        vid = yt_id(url)

        def fetch():
            start, dur, title = self._yt(url, None, ['%(release_timestamp,timestamp)s', '%(duration)s', '%(title)s'])
            num = lambda s: float(s) if re.match(r'^\d+(\.\d+)?$', s) else None  # noqa: E731
            return {'id': vid, 'url': url, 'start': num(start), 'duration': num(dur), 'title': title}
        return cached(self.work, 'yt-%s.json' % vid, fetch)

    def direct(self, url, fmt):
        k = (yt_id(url), fmt)
        hit = self.mem.get(k)
        if hit and time.time() - hit[2] < URL_TTL_S:
            return hit[0], hit[1]
        u, h = self._yt(url, fmt, ['%(url)s', '%(http_headers)j'])
        headers = ''.join('%s: %s\r\n' % kv for kv in json.loads(h).items())
        self.mem[k] = (u, headers, time.time())
        return u, headers


def yt_id(url):
    m = re.search(r'(?:v=|youtu\.be/|/live/)([A-Za-z0-9_-]{11})', url)
    return m.group(1) if m else safe(url)[-11:]


def ffmpeg_input(src, headers, t0, dur):
    a = [tool('ffmpeg'), '-hide_banner', '-loglevel', 'error', '-y']
    if headers and src.startswith('http'):
        a += ['-headers', headers]
    return a + ['-ss', '%.3f' % max(0.0, t0), '-t', '%.3f' % dur, '-i', src]


# --- Finding AUTO in a stream ----------------------------------------------------------------------

def ncc(a, ao, b, n):
    ma = sum(a[ao:ao + n]) / n
    mb = sum(b) / n
    ab = aa = bb = 0.0
    for i in range(n):
        x = a[ao + i] - ma
        y = b[i] - mb
        ab += x * y
        aa += x * x
        bb += y * y
    return 0.0 if aa < 1e-6 or bb < 1e-6 else ab / math.sqrt(aa * bb)


_TPL = None


def hand_template():
    global _TPL
    if _TPL is None:
        _TPL = subprocess.run([tool('ffmpeg'), '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'gray', '-s', '28x24', '-i', HAND,
                               '-vf', 'scale=%d:%d:flags=area' % (HAND_W, HAND_H), '-f', 'rawvideo', '-pix_fmt', 'gray', '-'],
                              capture_output=True, check=True).stdout
    return _TPL


def hand_scores(src, headers, t0, dur, keyframes):
    """[(seconds into the source, score)] for the hand's spot: every keyframe (cheap: nothing else is decoded), or
    every frame at PROBE_FPS."""
    tpl = hand_template()
    n = len(tpl)
    a = [tool('ffmpeg'), '-hide_banner', '-loglevel', 'info', '-nostats', '-y']
    if keyframes:
        a += ['-skip_frame', 'nokey']
    if headers and src.startswith('http'):
        a += ['-headers', headers]
    a += ['-ss', '%.3f' % t0, '-t', '%.3f' % dur, '-i', src,
          '-vf', ('' if keyframes else 'fps=%d,' % PROBE_FPS) + HAND_CROP + ',showinfo',
          '-fps_mode', 'passthrough', '-f', 'rawvideo', '-pix_fmt', 'gray', '-']
    r = subprocess.run(a, capture_output=True)
    if r.returncode != 0:
        raise RuntimeError('ffmpeg failed: %s' % r.stderr.decode('utf-8', 'replace')[-600:])
    pts = [float(x) for x in re.findall(rb'pts_time:\s*(-?[\d.]+)', r.stderr)]
    raw = r.stdout
    frames = len(raw) // n
    if len(pts) != frames:  # showinfo missing (an old ffmpeg): space them evenly
        pts = [i * dur / max(1, frames) for i in range(frames)]
    return [(t0 + pts[i], ncc(raw, i * n, tpl, n)) for i in range(frames)]


def onsets(scored, step):
    """The moments the hand appears and stays: absent 2 s before, present in 80% of the next 7.5 s (the rule of
    Replay.ps1's BiobuzzScoreboard.Onset)."""
    before, stay = int(round(2 / step)), int(round(7.5 / step))
    sc = [x[1] for x in scored]
    out, f = [], before
    while f <= len(scored) - stay:
        if sc[f] >= HAND_THR and all(v < HAND_THR for v in sc[f - before:f]) \
                and sum(1 for v in sc[f:f + stay] if v >= HAND_THR) >= stay * 0.8:
            out.append(scored[f][0])
            f += stay
        else:
            f += 1
    return out


def find_hands(src, headers, t0, dur):
    """Every moment in [t0, t0+dur) the scoreboard's transition hand appears and stays (each one a field's AUTO
    end), in seconds into the source. Keyframes first; then each hit decoded at PROBE_FPS around it for the
    exact frame."""
    t0 = max(0.0, t0)
    hits = [t for t, v in hand_scores(src, headers, t0, dur, True) if v >= HAND_THR]
    out, done_to = [], -1e9
    for t in hits:
        if t < done_to:
            continue
        # The onset is at most a keyframe interval (YouTube: 2 to 5 s) before the hit; the rule needs 2 s without
        # the hand before it and 7.5 s with it after.
        w0 = max(0.0, t - 9.0)
        fine = hand_scores(src, headers, w0, t + 9.0 - w0, False)
        found = [h for h in onsets(fine, 1.0 / PROBE_FPS) if t - 7.0 <= h <= t + 0.1]
        if found:
            out.append(found[0])
        done_to = t + 20.0  # one hand lasts the 8 s transition; the next AUTO end is minutes away
    return out


class HandCache:
    """Hands found in one stream, and which stretches have been searched, so neighbouring matches share probes."""

    def __init__(self, src, headers, dur):
        self.src, self.headers, self.dur = src, headers, dur
        self.spans, self.hands = [], set()

    def get(self, t0, t1):
        t0, t1 = max(0.0, t0), min(self.dur, t1)
        cur = t0
        for a, b in sorted(self.spans) + [(t1, t1)]:
            if b <= cur:
                continue
            if a > cur:
                end = min(a, t1)
                if end - cur > 1:
                    # Overlap the edges by 12 s so a hand on a boundary is still seen whole.
                    lo = max(0.0, cur - 12)
                    self.hands.update(round(h, 3) for h in find_hands(self.src, self.headers, lo, end - lo))
                    self.spans.append((cur, end))
            cur = max(cur, b)
            if cur >= t1:
                break
        return sorted(h for h in self.hands if t0 <= h <= t1)


def best_offset(hands, pred, k, neighbours, tol=3.0, near=None):
    """The offset (stream minus clock) at which a hand lines up with match k AND with the most of its neighbours
    (matches just before and after it, by the clock). (offset, neighbours agreeing, tied) or (None, 0, False).
    near: prefer offsets close to it on a tie."""
    scored = []
    for h in hands:
        c = h - pred[k]
        agree = sum(1 for j in neighbours if any(abs(x - (pred[j] + c)) <= tol for x in hands))
        scored.append((agree, -abs(c - near) if near is not None else 0, c))
    if not scored:
        return None, 0, False
    scored.sort(reverse=True)
    tied = len(scored) > 1 and scored[1][0] == scored[0][0] and near is None
    return scored[0][2], scored[0][0], tied


def locate(streams, ev, stream, todo, events_matches, fixes, log):
    """AUTO start (seconds into the stream) for each match in todo, all on one stream. The clock says where each
    match should be (FTCScout's start time after the stream's own start), but a stream that stalls drops the stall
    from its video (Fruitport: an hour early by the afternoon), and matches run on a near-regular cycle, so a hand
    near the guess may be another match's. A hand counts only when the hands of neighbouring matches line up at
    the same offset. Returns {match: (start, how)}."""
    info = streams.info(stream)
    src, headers = streams.direct(stream, FMT_PROBE)
    dur = info['duration'] or 14 * 3600
    allm = sorted((m for m in events_matches if m.get('start_utc') and m.get('stream') == stream), key=lambda m: m['start_utc'])
    names = [m['match'] for m in allm]
    pred = {m['match']: utc(m['start_utc']) - (info['start'] or 0) + HAND_AFTER_START_S for m in allm}
    cache = HandCache(src, headers, dur)
    out, offset = {}, None
    for k in sorted(todo, key=lambda k: pred.get(k, 0)):
        fx = fixes.get(mkey(ev, k))
        if fx is not None:
            out[k] = (fx, 'fix.json')
            offset = fx + HAND_AFTER_START_S - pred[k]
            continue
        if info['start'] is None or k not in pred:
            log('  %s %s: the stream gives no start time; add it to fix.json' % (ev, k))
            continue
        i = names.index(k)
        nb = names[max(0, i - 3):i] + names[i + 1:i + 4]
        found = None
        base = offset or 0.0
        # Widening searches: this match and its nearest neighbours, then 20 min and an hour each way, then the stream.
        lo = min(pred[j] for j in nb + [k]) if nb else pred[k] - 400
        hi = max(pred[j] for j in nb + [k]) if nb else pred[k] + 400
        for (t0, t1, need, label) in [(pred[k] + base - 8, pred[k] + base + 8, 2, 'near'),
                                      (lo + base - 40, hi + base + 40, 2, 'neighbours'),
                                      (pred[k] + base - 1200, pred[k] + base + 1200, 3, '20 min'),
                                      (pred[k] + base - 3600, pred[k] + base + 3600, 3, '1 h'),
                                      (0, dur, 3, 'whole stream')]:
            if label == 'near' and offset is None:
                continue
            if label == 'near':
                # Cheap first try: a hand within 8 s of where the last match's offset puts it (the stream's delay
                # drifts by a second or two; a stall moves it by minutes), confirmed by neighbours at that same
                # offset (from the cache or a short probe).
                hs = cache.get(t0, t1)
                if not hs:
                    continue
                c = min(hs, key=lambda h: abs(h - pred[k] - base)) - pred[k]
                # Confirmed by a LATER neighbour when there is one: a stall moves everything after it, so an earlier
                # neighbour agrees with the old offset even when this hand is another match's.
                later = [j for j in names[i + 1:i + 3] if pred[j] - pred[k] < 900]
                check = later or [j for j in nb if abs(pred[j] - pred[k]) < 900]
                ok = sum(1 for j in check if cache.get(pred[j] + c - 3, pred[j] + c + 3))
                if ok >= min(need, len(check)) and ok > 0:
                    found = (pred[k] + c, 'hand, %d neighbour%s agree' % (ok, '' if ok == 1 else 's'))
                    break
                continue
            if label == 'whole stream':
                log('  %s %s: searching the whole stream for scoreboard hands (once per stream; slow)' % (ev, k))
            hs = cache.get(t0, t1)
            c, agree, tied = best_offset(hs, pred, k, nb, near=offset)
            if c is not None and agree >= min(need, len(nb)) and not tied:
                found = (pred[k] + c, 'hand, %s, %d neighbours agree' % (label, agree))
                break
        if found:
            hand, how = found
            offset = hand - pred[k]
            out[k] = (hand - HAND_AFTER_START_S, how + ', offset %+.0f s' % offset)
        else:
            log('  %s %s: no scoreboard hand lined up near %s; add its AUTO start to fix.json by hand'
                % (ev, k, hms(pred[k] + base - HAND_AFTER_START_S)))
    return out


def hms(s):
    s = max(0, int(s))
    return '%d:%02d:%02d' % (s // 3600, s % 3600 // 60, s % 60)


def parse_hms(text):
    parts = [float(p) for p in str(text).split(':')]
    v = 0.0
    for p in parts:
        v = v * 60 + p
    return v


# --- index ---------------------------------------------------------------------------------------

def fimav_streams(work, code, live_url=None):
    """An event's YouTube streams: FTCScout's liveStreamURL when it is YouTube itself; otherwise the FiM AV page it
    points to, which lists one link per day, or redirects straight to YouTube when there is only one."""
    def fetch():
        if live_url and 'youtu' in live_url:
            return [{'url': 'https://www.youtube.com/watch?v=' + yt_id(live_url), 'title': 'FTCScout live stream link'}]
        time.sleep(2)  # FiM AV answers 429 to back-to-back requests
        url = live_url or 'https://fimav.us/live/%d/%s' % (SEASON, code)
        for i in range(5):
            try:
                req = urllib.request.Request(url, headers={'User-Agent': 'biobuzz-partner-clips/1'})
                with urllib.request.urlopen(req, timeout=60, context=ssl_ctx()) as r:
                    final, page = r.geturl(), r.read().decode('utf-8', 'replace')
                break
            except Exception as e:  # noqa: BLE001
                if i == 4:
                    raise
                time.sleep((10 if '429' in str(e) else 2) * 2 ** i)
        if 'youtu' in final:
            return [{'url': 'https://www.youtube.com/watch?v=' + yt_id(final), 'title': 'FiM AV redirect'}]
        out = [{'url': 'https://www.youtube.com/watch?v=' + yt_id(u), 'title': html.unescape(t).strip()}
               for u, t in re.findall(r'<a class="watch-button" href="([^"]+)">([^<]+)</a>', page) if 'youtu' in u]
        if not out:  # a page that redirected via YouTube's consent or bot check still names the video
            out = [{'url': 'https://www.youtube.com/watch?v=' + v, 'title': 'FiM AV (via YouTube page)'}
                   for v in dict.fromkeys(re.findall(r'youtube\.com/watch\?v=([A-Za-z0-9_-]{11})', page))]
        return out
    return cached(work, 'fimav-%s.json' % code, fetch, 6 * 3600)


def streams_of(work, code, live_url=None):
    try:
        return fimav_streams(work, code, live_url)
    except Exception as e:  # noqa: BLE001
        say('  %s: stream list not read (%s); run index again later, or use streams-override.json' % (code, e))
        return []


def event_doc(work, code, fresh=False):
    q = ('{ eventByCode(season: %d, code: "%s") { code name start end timezone finished liveStreamURL '
         'teams { teamNumber team { name } } '
         'matches { description tournamentLevel series matchNum actualStartTime scheduledStartTime '
         'teams { teamNumber alliance station noShow onField } } } }') % (SEASON, code)
    return cached(work, 'event-%s.json' % code, lambda: gql(q)['eventByCode'], 600 if fresh else None)


def team_events(work, n):
    q = '{ teamByNumber(number: %d) { name events(season: %d) { eventCode event { name start end } } } }' % (n, SEASON)
    return cached(work, 'team-%d.json' % n, lambda: gql(q)['teamByNumber'], 12 * 3600)


def match_rows(ev):
    out = []
    for m in ev['matches']:
        if not m.get('actualStartTime'):
            continue
        red = [t['teamNumber'] for t in sorted(m['teams'], key=lambda t: t['station']) if t['alliance'] == 'Red']
        blue = [t['teamNumber'] for t in sorted(m['teams'], key=lambda t: t['station']) if t['alliance'] == 'Blue']
        st = {t['teamNumber']: {'alliance': t['alliance'].lower(), 'station': 1 if t['station'] == 'One' else 2}
              for t in m['teams']}
        out.append({'event': ev['code'], 'eventName': ev['name'], 'match': m['description'],
                    'playoff': m['tournamentLevel'] != 'Quals', 'start_utc': m['actualStartTime'],
                    'red': red, 'blue': blue, 'stations': {str(k): v for k, v in st.items()}})
    return out


def pick_stream(streams_list, start_utc, info_of):
    """The event stream a match is on: the one of its day (by the title's date, else the stream's own start),
    not a practice day's; with several that day, the one whose start comes before the match and nearest it."""
    t = utc(start_utc)
    cands = []
    for s in streams_list:
        i = info_of(s['url'])
        if not i or i.get('start') is None:
            continue
        if 'practice' in s['title'].lower():
            continue
        if i['start'] - 3600 <= t <= i['start'] + (i.get('duration') or 14 * 3600) + 3 * 3600:
            cands.append((t - i['start'] if t >= i['start'] else 1e9, s['url']))
    return min(cands)[1] if cands else None


def do_index(a):
    work = work_dir(a)
    codes = [c for c in re.split(r'[,\s]+', a.event) if c]
    say('Division %s: teams from FTCScout' % ', '.join(codes))
    docs = [event_doc(work, c, fresh=True) for c in codes]
    div = {'name': ' + '.join(d['name'] for d in docs),
           'teams': [t for d in docs for t in d['teams']], 'matches': [m for d in docs for m in d['matches']]}
    teams = sorted(t['teamNumber'] for t in div['teams'])
    names = {t['teamNumber']: (t.get('team') or {}).get('name') for t in div['teams']}
    # Our partners first: from our qual schedule once it is out, or as given.
    partners, schedule = [], []
    if a.partners == 'auto':
        for m in div['matches']:
            if m['tournamentLevel'] != 'Quals':
                continue
            for t in m['teams']:
                if t['teamNumber'] in OURS:
                    mate = [x['teamNumber'] for x in m['teams'] if x['alliance'] == t['alliance'] and x['teamNumber'] != t['teamNumber']]
                    opp = [x['teamNumber'] for x in m['teams'] if x['alliance'] != t['alliance']]
                    schedule.append({'match': m['description'], 'us': t['teamNumber'], 'alliance': t['alliance'].lower(),
                                     'partner': mate[0] if mate else None, 'opponents': opp,
                                     'scheduled': m.get('scheduledStartTime')})
                    if mate and mate[0] not in partners and mate[0] not in OURS:
                        partners.append(mate[0])
        say('  our qual schedule: %s' % ('%d matches, %d partners' % (len(schedule), len(partners)) if schedule else 'not out yet'))
    elif a.partners:
        partners = [int(x) for x in re.split(r'[,\s]+', a.partners) if x]
    rest = [t for t in teams if t not in partners and t not in OURS]
    order = partners + rest
    events, need, per_team = {}, {}, {}
    for n in order:
        te = team_events(work, n)
        evs = [e for e in (te or {}).get('events') or [] if e['eventCode'] not in codes and e['eventCode'] != STATES and e['event']['start'] <= time.strftime('%Y-%m-%d')]
        evs.sort(key=lambda e: e['event']['start'])
        if not evs:
            say('  %d: no event played yet' % n)
            per_team[n] = []
            continue
        use = evs if (n in partners and a.partner_events == 'all') else evs[-1:]
        per_team[n] = []
        for e in use:
            code = e['eventCode']
            if code not in events:
                ev = event_doc(work, code)
                events[code] = {'name': ev['name'], 'start': ev['start'], 'timezone': ev.get('timezone'),
                                'streams': streams_of(work, code, ev.get('liveStreamURL')), 'matches': match_rows(ev)}
                say('  %s %s: %d matches, %d streams' % (code, ev['name'], len(events[code]['matches']), len(events[code]['streams'])))
            for m in events[code]['matches']:
                if str(n) in m['stations']:
                    need.setdefault(mkey(code, m['match']), m)
                    per_team[n].append(mkey(code, m['match']))
    over = jload(os.path.join(work, 'streams-override.json'), {})
    for code, urls in over.items():
        if code in events:
            events[code]['streams'] = [{'url': u, 'title': 'override'} for u in urls]
    # Work order: our partners' matches first (latest event, playoffs first), then everyone else's.
    seen, plan = set(), []
    for n in order:
        for k in sorted(per_team.get(n, []), key=lambda k: (not need[k]['playoff'], need[k]['start_utc'])):
            if k not in seen:
                seen.add(k)
                plan.append(k)
    doc = {'built': time.strftime('%Y-%m-%d %H:%M'), 'division': a.event, 'divisionName': div['name'],
           'teams': teams, 'names': {str(k): v for k, v in names.items()}, 'partners': partners,
           'schedule': schedule, 'perTeam': {str(k): v for k, v in per_team.items()},
           'events': events, 'plan': plan}
    jsave(os.path.join(work, 'index.json'), doc)
    nostream = sorted(c for c, e in events.items() if not e['streams'])
    say('index.json: %d teams, %d events, %d matches to cut%s' % (len(teams), len(events), len(plan),
        ('; no stream listed for %s (add streams-override.json)' % ', '.join(nostream)) if nostream else ''))
    if partners:
        say('partners first: %s' % ' '.join(map(str, partners)))


# --- cut -----------------------------------------------------------------------------------------

def load_index(work):
    idx = jload(os.path.join(work, 'index.json'))
    if not idx:
        die('no index.json yet: run  clips.py index  first')
    return idx


def load_clips(work):
    return jload(os.path.join(work, 'clips.json'), {'clips': {}, 'failed': {}})


def save_clips(work, doc):
    teams = {}
    for k, c in doc['clips'].items():
        for t, s in c['stations'].items():
            teams.setdefault(t, []).append({'clip': c['file'], 'event': c['event'], 'match': c['match'],
                                            'alliance': s['alliance'], 'station': s['station'], 'playoff': c['playoff']})
    doc['teams'] = teams
    jsave(os.path.join(work, 'clips.json'), doc)


def do_cut(a):
    work = work_dir(a)
    idx = load_index(work)
    clips = load_clips(work)
    fixes = {k: parse_hms(v) for k, v in (jload(os.path.join(work, 'fix.json'), {}) or {}).items() if not k.startswith('_')}
    streams = Streams(work, a.cookies)
    plan = [k for k in idx['plan'] if k not in clips['clips'] or a.again]
    if a.team:
        plan = [k for k in plan if k in idx['perTeam'].get(str(a.team), [])]
    if a.event:
        plan = [k for k in plan if k.split(' ')[0] == a.event]
    if a.limit:
        plan = plan[:a.limit]
    if not plan:
        say('nothing to cut')
        return
    say('%d matches to cut' % len(plan))
    # Which stream each match of each event is on.
    by_event = {}
    for k in plan:
        by_event.setdefault(k.split(' ')[0], []).append(k.split(' ', 1)[1])
    for ev, todo in sorted(by_event.items(), key=lambda kv: min(idx['plan'].index(mkey(kv[0], m)) for m in kv[1])):
        e = idx['events'][ev]
        say('%s %s: %d to cut' % (ev, e['name'], len(todo)))
        if not e['streams']:
            say('  no stream: put its YouTube links in streams-override.json as {"%s": ["https://..."]}' % ev)
            continue

        def info_of(u):
            try:
                return streams.info(u)
            except RuntimeError as err:
                say('  yt-dlp could not read %s: %s' % (u, str(err)[-300:]))
                return None
        for m in e['matches']:
            m['stream'] = pick_stream(e['streams'], m['start_utc'], info_of)
        mm = {m['match']: m for m in e['matches']}
        on = {}
        for k in todo:
            s = mm[k].get('stream')
            if not s:
                clips['failed'][mkey(ev, k)] = 'no stream covers its start time'
                say('  %s: no stream covers %s' % (k, mm[k]['start_utc']))
                continue
            on.setdefault(s, []).append(k)
        for s, ks in on.items():
            try:
                found = locate(streams, ev, s, ks, e['matches'], fixes, lambda x: say(x))
            except RuntimeError as err:
                say('  %s: %s' % (s, str(err)[-400:]))
                for k in ks:
                    clips['failed'][mkey(ev, k)] = str(err)[-200:]
                save_clips(work, clips)
                continue
            for k in sorted(ks, key=lambda k: mm[k]['start_utc']):
                if k not in found:
                    clips['failed'][mkey(ev, k)] = 'no scoreboard hand found'
                    continue
                start, how = found[k]
                m = mm[k]
                rel = clip_name(m)
                out = os.path.join(work, 'clips', rel)
                os.makedirs(os.path.dirname(out), exist_ok=True)
                try:
                    src, headers = streams.direct(s, FMT_CUT)
                    run(ffmpeg_input(src, headers, start - PRE_S, PRE_S + POST_S) + [
                        '-vf', 'scale=1280:720:force_original_aspect_ratio=decrease,pad=1280:720:(ow-iw)/2:(oh-ih)/2,setsar=1',
                        '-an', '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '23', '-pix_fmt', 'yuv420p',
                        '-movflags', '+faststart', out + '.part.mp4'])
                    if os.path.getsize(out + '.part.mp4') < 50000:
                        raise RuntimeError('the clip came out empty')
                    os.replace(out + '.part.mp4', out)
                except RuntimeError as err:
                    clips['failed'][mkey(ev, k)] = str(err)[-200:]
                    say('  %s: %s' % (k, str(err)[-300:]))
                    continue
                clips['failed'].pop(mkey(ev, k), None)
                clips['clips'][mkey(ev, k)] = {
                    'event': ev, 'eventName': e['name'], 'match': k, 'playoff': m['playoff'], 'file': rel,
                    'stream': s, 'autoAt': round(start, 2), 'autoAtHms': hms(start), 'how': how,
                    'clipAutoAt': PRE_S, 'red': m['red'], 'blue': m['blue'], 'stations': m['stations'],
                    'cut': time.strftime('%Y-%m-%d %H:%M')}
                save_clips(work, clips)
                say('  %-6s AUTO at %s (%s) -> %s' % (k, hms(start), how, rel))
    save_clips(work, clips)
    say('clips.json: %d clips, %d failed' % (len(clips['clips']), len(clips['failed'])))


# --- sheets and frames: pictures Claude reads ----------------------------------------------------

SHEETS = ((0.0, 0.5, 5, 4), (10.0, 1.0, 5, 4), (30.0, 1.0, 5, 2))   # (from, step, cols, rows), match seconds


def sheet(clip_path, out, t_from, step, cols, rows, width, crop=None):
    vf = []
    if crop:
        x, y, w, h = crop
        vf.append('crop=iw*%f:ih*%f:iw*%f:ih*%f' % (w, h, x, y))
    vf += ['fps=1/%g' % step if step >= 1 else 'fps=%g' % (1 / step), 'scale=%d:-2:flags=lanczos' % width,
           'tile=%dx%d:padding=4:color=white' % (cols, rows)]
    run([tool('ffmpeg'), '-hide_banner', '-loglevel', 'error', '-y', '-ss', '%.3f' % (PRE_S + t_from),
         '-i', clip_path, '-frames:v', '1', '-vf', ','.join(vf), '-q:v', '3', out])


def sheet_name(base, t_from, step, cols, rows):
    # The name says how to read it: tiles row by row, the first at match second t_from, one every step.
    return '%s__from%04.1f_every%.2f_%dx%d.jpg' % (base, t_from, step, cols, rows)


def do_sheets(a):
    work = work_dir(a)
    idx, clips = load_index(work), load_clips(work)
    ks = [k for k in idx['plan'] if k in clips['clips']]
    if a.team:
        ks = [k for k in ks if k in idx['perTeam'].get(str(a.team), [])]
    made = 0
    for k in ks:
        c = clips['clips'][k]
        base = os.path.join(work, 'sheets', c['event'], safe(c['match']))
        os.makedirs(os.path.dirname(base), exist_ok=True)
        for t_from, step, cols, rows in SHEETS:
            out = sheet_name(base, t_from, step, cols, rows)
            if os.path.exists(out) and not a.again:
                continue
            sheet(os.path.join(work, 'clips', c['file']), out, t_from, step, cols, rows, 480 if step < 1 else 384)
            made += 1
    say('%d sheets made in %s' % (made, os.path.join(work, 'sheets')))


def do_frames(a):
    work = work_dir(a)
    clips = load_clips(work)
    c = clips['clips'].get(mkey(a.event_code, a.match))
    if not c:
        die('no clip for %s %s' % (a.event_code, a.match))
    n = int(round((a.to - a.frm) / a.step)) + 1
    cols = min(n, a.cols)
    rows = int(math.ceil(n / cols))
    crop = [float(x) for x in a.crop.split(',')] if a.crop else None
    base = os.path.join(work, 'frames', c['event'], safe(c['match']))
    os.makedirs(os.path.dirname(base), exist_ok=True)
    out = sheet_name(base + ('_crop' if crop else ''), a.frm, a.step, cols, rows)
    sheet(os.path.join(work, 'clips', c['file']), out, a.frm, a.step, cols, rows, a.width, crop)
    say(out)


# --- proposed / todo / check ---------------------------------------------------------------------

def proposed_rows(work):
    doc = jload(os.path.join(work, 'proposed.json'), {'rows': []})
    return {T.key(r): r for r in doc.get('rows', [])}


def team_rows_needed(idx, clips):
    """(key, clip, team, station info) for every division team in every clip, partners first."""
    out = []
    for k in idx['plan']:
        c = clips['clips'].get(k)
        if not c:
            continue
        for t, s in sorted(c['stations'].items(), key=lambda ts: (ts[1]['alliance'], ts[1]['station'])):
            if int(t) in idx['teams'] and int(t) not in OURS:
                out.append(('%s %s' % (k, t), c, int(t), s))
    return out


def do_todo(a):
    work = work_dir(a)
    idx, clips, prop = load_index(work), load_clips(work), proposed_rows(work)
    left = [(k, c, t, s) for k, c, t, s in team_rows_needed(idx, clips) if k not in prop and (not a.team or t == a.team)]
    for k, c, t, s in left[:a.limit or None]:
        base = os.path.join(work, 'sheets', c['event'], safe(c['match']))
        say('%s  %s %s  clip %s  sheets %s__*' % (k, s['alliance'], s['station'], os.path.join(work, 'clips', c['file']), base))
    say('%d team-matches still to read (%d read)' % (len(left), len(prop)))


def do_check(a):
    work = work_dir(a)
    bad = 0
    for k, r in proposed_rows(work).items():
        for p in T.check_row(r):
            say('%s: %s' % (k, p))
            bad += 1
    say('proposed.json: %d problems' % bad)


# --- review page ---------------------------------------------------------------------------------

def do_review(a):
    work = work_dir(a)
    idx, clips, prop = load_index(work), load_clips(work), proposed_rows(work)
    reviewed = {}
    for f in review_files(work):
        for r in jload(f, {}).get('rows', []):
            reviewed[T.key(r)] = r
    rows = []
    for k, c, t, s in team_rows_needed(idx, clips):
        r = dict(reviewed.get(k) or prop.get(k) or {})
        r.update({'event': c['event'], 'match': c['match'], 'team': t, 'alliance': s['alliance'], 'station': s['station']})
        r.setdefault('status', 'proposed' if k in prop else 'unread')
        r.setdefault('q', {})
        rows.append(r)
    data = {'built': time.strftime('%Y-%m-%d %H:%M'), 'names': idx['names'], 'partners': idx['partners'],
            'fields': T.FIELDS, 'preS': PRE_S,
            'clips': {k: {'file': 'clips/' + c['file'], 'eventName': c['eventName'], 'how': c['how'],
                          'red': c['red'], 'blue': c['blue'], 'playoff': c['playoff']} for k, c in clips['clips'].items()},
            'rows': rows}
    tpl = open(os.path.join(HERE, 'review.html'), encoding='utf-8').read()
    out = os.path.join(work, 'review.html')
    with open(out, 'w', encoding='utf-8') as f:
        f.write(tpl.replace('/*DATA*/null', json.dumps(data).replace('</', '<\\/')))
    say('%s: %d team-matches (%d proposed, %d confirmed)' % (out, len(rows), sum(1 for r in rows if r['status'] == 'proposed'),
                                                            sum(1 for r in rows if r['status'] == 'confirmed')))


def review_files(work):
    fs = glob.glob(os.path.join(work, 'partner-timings-reviewed*.json'))
    fs += glob.glob(os.path.join(os.path.expanduser('~'), 'Downloads', 'partner-timings-reviewed*.json'))
    return sorted(fs, key=os.path.getmtime)


# --- publish -------------------------------------------------------------------------------------

def do_publish(a):
    work = work_dir(a)
    files = [a.file] if a.file else review_files(work)
    if not files:
        die('no partner-timings-reviewed*.json in %s or Downloads: press "Save file" on review.html first' % work)
    doc = T.load_timings()
    rows = {T.key(r): r for r in doc.get('rows', [])}
    took = 0
    for f in files:
        for r in jload(f, {}).get('rows', []):
            if r.get('status') != 'confirmed':
                continue
            probs = T.check_row(r)
            if probs:
                say('skipped %s: %s' % (T.key(r), '; '.join(probs)))
                continue
            keep = {k: r.get(k) for k in ('event', 'match', 'team', 'alliance', 'station', 'side', 'shoots', 'balls',
                                          'firstBallS', 'lastBallS', 'tipSeenS', 'tipCell', 'leavesS', 'parkSpot',
                                          'parkedS', 'odd', 'q', 'by', 'status', 'confirmedOn')}
            rows[T.key(r)] = keep
            took += 1
    out = {'_doc': 'Partner AUTO timings, read off FiM stream clips and confirmed by a student or mentor '
                   '(tools/partner-clips, .claude/skills/partner-clips). One row per team per match. Times are field '
                   'AUTO seconds from the AUTO start buzzer, never a robot\'s PLAY clock. q says per time whether it '
                   'was seen or estimated. tipSeenS is "CELL settled" (moment 7, TeamCode/autos/timing-terms.md). '
                   'states-partners.json carries each team\'s summary as "timings".',
           'fields': T.FIELDS, 'updated': time.strftime('%Y-%m-%d'),
           'rows': sorted(rows.values(), key=lambda r: (int(r['team']), r['event'], r['match']))}
    jsave(T.TIMINGS_JSON, out)
    partners = jload(PARTNERS_JSON)
    if partners:
        T.fold(partners, out)
        with open(PARTNERS_JSON, 'w', encoding='utf-8') as f:
            json.dump(partners, f, indent=1)
    say('%s: %d rows (%d from this review); states-partners.json timings updated' % (T.TIMINGS_JSON, len(out['rows']), took))


# --- briefs --------------------------------------------------------------------------------------

def fmt_t(r, f):
    v = r.get(f)
    if v is None:
        return ''
    q = (r.get('q') or {}).get(f)
    return '%.1f%s' % (v, '' if q == 'seen' else ' ~')


def do_brief(a):
    work = work_dir(a)
    idx, clips = load_index(work), load_clips(work)
    prop = proposed_rows(work)
    confirmed = {T.key(r): r for r in T.load_timings().get('rows', [])}
    reviewed = {}
    for f in review_files(work):
        for r in jload(f, {}).get('rows', []):
            reviewed[T.key(r)] = r
    partners = {t['team']: t for t in (jload(PARTNERS_JSON, {}) or {}).get('teams', [])}
    plans = (jload(PARTNERS_JSON, {}) or {}).get('plans', {})
    who = idx['partners'] or [t for t in idx['teams'] if t not in OURS]
    if a.team:
        who = [a.team]
    os.makedirs(os.path.join(work, 'briefs'), exist_ok=True)
    links = []
    for t in who:
        rows = []
        for k in idx['perTeam'].get(str(t), []):
            c = clips['clips'].get(k)
            key = '%s %s' % (k, t)
            r = confirmed.get(key) or reviewed.get(key) or prop.get(key)
            rows.append((k, c, r))
        p = partners.get(t, {})
        ours = [s for s in idx['schedule'] if s['partner'] == t]
        page = brief_html(t, idx['names'].get(str(t)) or p.get('name') or '', p, plans.get(p.get('plan'), {}), rows, ours)
        with open(os.path.join(work, 'briefs', '%d.html' % t), 'w', encoding='utf-8') as f:
            f.write(page)
        links.append((t, idx['names'].get(str(t)) or '', ours, sum(1 for _, c, _ in rows if c)))
    li = ''.join('<li><a href="%d.html">%d %s</a> %s<span class="m">%d clips</span></li>' % (
        t, t, html.escape(n), ' '.join('<b>%s</b> with %d' % (html.escape(s['match']), s['us']) for s in ours), k)
        for t, n, ours, k in links)
    with open(os.path.join(work, 'briefs', 'index.html'), 'w', encoding='utf-8') as f:
        f.write(PAGE_HEAD % 'Partner briefs' + '<h1>Partner briefs</h1><p class="m">%s. %s</p><ul class="idx">%s</ul></body></html>' % (
            html.escape(idx['divisionName']),
            'Our partners, in our match order.' if idx['partners'] else 'Our schedule is not out yet: every division team.', li))
    say('%d briefs in %s' % (len(links), os.path.join(work, 'briefs')))


PAGE_HEAD = ('<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
             '<title>%s</title><style>'
             'body{font:15px/1.45 system-ui,Segoe UI,sans-serif;margin:1.2em auto;max-width:1100px;padding:0 1em;color:#1b1b1b}'
             'h1{font-size:1.5em;margin:.2em 0}h2{font-size:1.1em;margin:1.2em 0 .3em}.m{color:#666}'
             'table{border-collapse:collapse;width:100%%;font-size:.92em}th,td{border-bottom:1px solid #ddd;padding:.3em .4em;text-align:left;vertical-align:top}'
             'th{background:#f3f3f3}td.n{text-align:right;font-variant-numeric:tabular-nums}.big{font-size:1.25em}'
             '.box{border:1px solid #ccc;border-radius:6px;padding:.6em .8em;margin:.6em 0}.warn{color:#9a5b00}'
             'video{width:100%%;max-width:640px;background:#000}.vids{display:grid;grid-template-columns:repeat(auto-fill,minmax(320px,1fr));gap:.8em}'
             'ul.idx li{margin:.3em 0}@media print{video,.vids{display:none}}</style></head><body>')


def brief_html(t, name, p, plan, rows, ours):
    e = html.escape
    read = [r for _, c, r in rows if r]
    conf = [r for r in read if r.get('status') == 'confirmed']
    use = conf or read
    s = T.summary([dict(r, status='confirmed') for r in use]) if use else None
    head = '<h1>%d %s</h1><p class="m">%s</p>' % (t, e(name), e(', '.join(filter(None, [p.get('city'), p.get('archetype') and 'archetype %s (%s)' % (p['archetype'], p.get('archetypeFrom'))]))))
    if ours:
        head += '<p class="big">With us in %s</p>' % ', '.join('<b>%s</b> (%d, %s)' % (e(o['match']), o['us'], o['alliance']) for o in ours)
    lines = []
    if s:
        def st(k, word):
            v = s.get(k)
            return '%s %.1f s (%.1f to %.1f, %d match%s)' % (word, v['median'], v['min'], v['max'], v['n'], '' if v['n'] == 1 else 'es') if v else None
        lines = [x for x in [
            'Starts %s in %d of %d' % ({'L': 'LEFT', 'R': 'RIGHT'}.get(s['side'], s['side'] or '?'), s['sides'].get(s['side'], 0), s['matches']) if s['side'] else None,
            'Shot in %d of %d; tipped a CELL in %d' % (s['shotIn'], s['matches'], s['tippedIn']),
            st('lastBallS', 'Last ball out'), st('tipSeenS', 'TIP settled'), st('leavesS', 'Leaves its start'),
            ('Parks: %s' % s['parkSpot']) if s['parkSpot'] else None, st('parkedS', 'Parked by')] if x]
        if not conf:
            lines.append('<span class="warn">Not yet checked by a student: Claude\'s reading only.</span>')
    else:
        lines = ['<span class="warn">No clip read yet.</span>']
    body = head + '<div class="box big">%s</div>' % '<br>'.join(lines)
    if p.get('plan'):
        body += '<h2>Our plan beside them: %s</h2>' % e(p['plan'])
        if plan.get('init'):
            body += '<p><b>INIT:</b> %s</p>' % e('; '.join(plan['init'] if isinstance(plan['init'], list) else [str(plan['init'])]))
        if plan.get('ask'):
            body += '<p><b>Ask them:</b></p><ul>%s</ul>' % ''.join('<li>%s</li>' % e(q) for q in plan['ask'])
    if p.get('note'):
        body += '<p><b>Scout note:</b> %s</p>' % e(p['note'])
    body += ('<h2>Every match we have on video</h2><p class="m">Field AUTO seconds from the start buzzer. "~" = estimated, '
             'not plainly seen. TIP = the CELL up and still.</p><table><tr><th>Match</th><th>Side</th><th>Shoots</th><th>First ball</th>'
             '<th>Last ball</th><th>TIP</th><th>Leaves</th><th>Parks</th><th>Odd</th><th>Checked</th></tr>')
    for k, c, r in rows:
        if not c:
            body += '<tr><td>%s</td><td colspan="9" class="m">no clip (%s)</td></tr>' % (e(k), 'not cut yet')
            continue
        r = r or {}
        body += '<tr><td><a href="../clips/%s">%s</a>%s</td><td>%s</td><td>%s</td><td class="n">%s</td><td class="n">%s</td><td class="n">%s</td><td class="n">%s</td><td>%s</td><td>%s</td><td>%s</td></tr>' % (
            e(c['file']), e(k), ' (playoff)' if c['playoff'] else '', e(r.get('side') or ''), e(r.get('shoots') or ''),
            fmt_t(r, 'firstBallS'), fmt_t(r, 'lastBallS'), fmt_t(r, 'tipSeenS') + (' ' + r['tipCell'] if r.get('tipCell') and r.get('tipSeenS') is not None else ''),
            fmt_t(r, 'leavesS'), e(' '.join(filter(None, [r.get('parkSpot'), fmt_t(r, 'parkedS')]))), e(r.get('odd') or ''),
            {'confirmed': 'yes', 'proposed': 'not yet'}.get(r.get('status'), ''))
    body += '</table><h2>Clips</h2><div class="vids">'
    for k, c, r in rows:
        if c:
            body += '<div><b>%s</b> %s<br><video controls preload="none" src="../clips/%s"></video></div>' % (
                e(k), e('red %s / blue %s' % ('-'.join(map(str, c['red'])), '-'.join(map(str, c['blue'])))), e(c['file']))
    body += '</div><p class="m">Clip time = match time + %.0f s.</p></body></html>' % PRE_S
    return PAGE_HEAD % ('%d %s' % (t, e(name))) + body


# --- status --------------------------------------------------------------------------------------

def do_status(a):
    work = work_dir(a)
    idx, clips, prop = load_index(work), load_clips(work), proposed_rows(work)
    need = team_rows_needed(idx, clips)
    conf = {T.key(r) for r in T.load_timings().get('rows', [])}
    size = sum(os.path.getsize(f) for f in glob.glob(os.path.join(work, 'clips', '*', '*.mp4')))
    say('work folder %s' % work)
    say('matches: %d planned, %d cut, %d failed; clips %.1f GB' % (len(idx['plan']), len(clips['clips']), len(clips['failed']), size / 1e9))
    say('team-matches: %d in clips, %d read by Claude, %d confirmed in biobuzz' % (
        len(need), sum(1 for k, *_ in need if k in prop), sum(1 for k, *_ in need if k in conf)))
    if idx['partners']:
        for t in idx['partners']:
            ks = idx['perTeam'].get(str(t), [])
            say('  partner %d: %d matches, %d cut, %d read, %d confirmed' % (
                t, len(ks), sum(1 for k in ks if k in clips['clips']), sum(1 for k in ks if '%s %s' % (k, t) in prop),
                sum(1 for k in ks if '%s %s' % (k, t) in conf)))
    for k, why in sorted(clips['failed'].items()):
        say('  failed %s: %s' % (k, why))


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--work', help='work folder (default %%USERPROFILE%%\\BIOBUZZ-Clips)')
    sp = ap.add_subparsers(dest='cmd', required=True)
    p = sp.add_parser('index')
    p.add_argument('--event', default=DIVISION)
    p.add_argument('--partners', default='auto', help="'auto' (our qual schedule from FTCScout), N,N,... or ''")
    p.add_argument('--partner-events', default='latest', choices=('latest', 'all'))
    p = sp.add_parser('cut')
    p.add_argument('--team', type=int)
    p.add_argument('--event')
    p.add_argument('--limit', type=int)
    p.add_argument('--again', action='store_true', help='cut clips that exist again')
    p.add_argument('--cookies', help="yt-dlp --cookies-from-browser, e.g. 'edge' or 'chrome', if YouTube asks to sign in")
    p = sp.add_parser('sheets')
    p.add_argument('--team', type=int)
    p.add_argument('--again', action='store_true')
    p = sp.add_parser('frames')
    p.add_argument('event_code')
    p.add_argument('match')
    p.add_argument('--from', dest='frm', type=float, required=True, help='match second')
    p.add_argument('--to', type=float, required=True)
    p.add_argument('--step', type=float, default=0.2)
    p.add_argument('--cols', type=int, default=5)
    p.add_argument('--width', type=int, default=480)
    p.add_argument('--crop', help='x,y,w,h as fractions of the frame, e.g. 0,0.3,0.5,0.6')
    p = sp.add_parser('todo')
    p.add_argument('--team', type=int)
    p.add_argument('--limit', type=int)
    sp.add_parser('check')
    sp.add_parser('review')
    p = sp.add_parser('publish')
    p.add_argument('file', nargs='?')
    p = sp.add_parser('brief')
    p.add_argument('--team', type=int)
    sp.add_parser('status')
    a = ap.parse_args()
    {'index': do_index, 'cut': do_cut, 'sheets': do_sheets, 'frames': do_frames, 'todo': do_todo, 'check': do_check,
     'review': do_review, 'publish': do_publish, 'brief': do_brief, 'status': do_status}[a.cmd](a)


if __name__ == '__main__':
    main()
