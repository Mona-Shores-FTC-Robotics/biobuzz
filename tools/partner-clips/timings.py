"""Partner AUTO timings read off match video: the row format, and the per-team summary that
tools/states-scout/build.py and clips.py publish fold into TeamCode/autos/states-partners.json.

Every time is FIELD AUTO SECONDS: seconds after the field's AUTO start buzzer (the scoreboard's 2:30),
placed in each clip from the stream scoreboard's transition hand (AUTO start = hand - 30.45 s, the
offset measured at Belding; tools/match-review). Never a robot's PLAY clock. Words are
TeamCode/autos/timing-terms.md's: a TIP is timed at "CELL settled" (moment 7), never "swing starts".
Standard library only.
"""
import json
import os
import statistics

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..'))
TIMINGS_JSON = os.path.join(ROOT, 'TeamCode', 'autos', 'partner-timings.json')

# One row per team per clipped match. Every time field has a quality in row['q'][field]: 'seen' (the
# moment is visible in the clip) or 'estimated' (hidden, off camera, or read from a coarse sheet only).
TIME_FIELDS = ('firstBallS', 'lastBallS', 'tipSeenS', 'leavesS', 'parkedS')
FIELDS = {
    'side': "'L' or 'R': LEFT_START (scoring-table wall, in front of the LEFT CELL) or RIGHT_START, as its alliance sees it; 'other' with a note; null unknown",
    'shoots': "'yes', 'no' or null (can't tell)",
    'balls': 'pieces it fired in AUTO, if countable',
    'firstBallS': 'its first ball leaves its launcher',
    'lastBallS': 'its last ball leaves its launcher (moment 4)',
    'tipSeenS': 'a CELL its balls tipped is up and still (moment 7, "CELL settled"); null if none',
    'tipCell': "'LEFT' or 'RIGHT', the CELL that tipped",
    'leavesS': 'it first moves off its start',
    'parkSpot': "'LOADING ZONE', 'corner', 'alliance wall', 'under HIVE', 'behind LEFT CELL', 'start' (never moved), or a few words",
    'parkedS': 'it stops for good in its park spot',
    'odd': 'free text: broke down, crossed, hit someone, never moved, the stream was off it',
}
QUALITY = ('seen', 'estimated')


def check_row(r):
    """Problems with one row, as strings (empty when fine)."""
    out = []
    for k in ('event', 'match', 'team'):
        if not r.get(k):
            out.append('no %s' % k)
    if r.get('side') not in (None, 'L', 'R', 'other'):
        out.append('side %r' % r.get('side'))
    if r.get('shoots') not in (None, 'yes', 'no'):
        out.append('shoots %r' % r.get('shoots'))
    for f in TIME_FIELDS:
        v = r.get(f)
        if v is None:
            continue
        if not isinstance(v, (int, float)) or not -1 <= v <= 40:
            out.append('%s %r (field AUTO seconds, -1 to 40)' % (f, v))
        elif (r.get('q') or {}).get(f) not in QUALITY:
            out.append('%s has no quality (q.%s: seen or estimated)' % (f, f))
    if r.get('firstBallS') is not None and r.get('lastBallS') is not None and r['firstBallS'] > r['lastBallS']:
        out.append('firstBallS after lastBallS')
    if r.get('tipSeenS') is not None and r.get('lastBallS') is not None and r['tipSeenS'] < r['lastBallS']:
        out.append('tipSeenS before lastBallS')
    return out


def key(r):
    return '%s %s %s' % (r['event'], r['match'], r['team'])


def load_timings(path=TIMINGS_JSON):
    if not os.path.exists(path):
        return {'rows': []}
    return json.load(open(path, encoding='utf-8'))


def _mode(xs):
    xs = [x for x in xs if x]
    if not xs:
        return None
    return max(sorted(set(xs)), key=xs.count)


def summary(rows):
    """One team's confirmed rows → the summary states-partners.json carries."""
    rows = [r for r in rows if r.get('status') == 'confirmed']
    if not rows:
        return None

    def stat(f):
        xs = [r[f] for r in rows if r.get(f) is not None]
        if not xs:
            return None
        seen = sum(1 for r in rows if r.get(f) is not None and (r.get('q') or {}).get(f) == 'seen')
        return {'median': round(statistics.median(xs), 1), 'min': round(min(xs), 1), 'max': round(max(xs), 1),
                'n': len(xs), 'seen': seen}

    shoot = [r for r in rows if r.get('shoots') == 'yes']
    tips = [r for r in rows if r.get('tipSeenS') is not None]
    return {
        'matches': len(rows),
        'clips': ['%s %s' % (r['event'], r['match']) for r in rows],
        'side': _mode([r.get('side') for r in rows]),
        'sides': {s: sum(1 for r in rows if r.get('side') == s) for s in ('L', 'R', 'other') if any(r.get('side') == s for r in rows)},
        'shotIn': len(shoot), 'tippedIn': len(tips),
        'firstBallS': stat('firstBallS'), 'lastBallS': stat('lastBallS'), 'tipSeenS': stat('tipSeenS'),
        'leavesS': stat('leavesS'), 'parkedS': stat('parkedS'),
        'parkSpot': _mode([r.get('parkSpot') for r in rows]),
        'odd': ['%s %s: %s' % (r['event'], r['match'], r['odd']) for r in rows if r.get('odd')],
        'source': 'TeamCode/autos/partner-timings.json (field AUTO seconds, confirmed from video)',
    }


def fold(partners_doc, timings_doc):
    """Put each team's summary on its states-partners.json entry as 'timings' (None without confirmed rows)."""
    by = {}
    for r in timings_doc.get('rows', []):
        by.setdefault(int(r['team']), []).append(r)
    for t in partners_doc.get('teams', []):
        t['timings'] = summary(by.get(int(t['team']), []))
    return partners_doc
