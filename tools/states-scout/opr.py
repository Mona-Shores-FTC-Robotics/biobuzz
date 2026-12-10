"""States division OPR sheet: every team in our two divisions, ranked by what it scores.

  python3 tools/states-scout/fetch.py --refetch    # FTCScout, cached in cache/
  python3 tools/states-scout/opr.py                # out/opr.json + out/states-opr.html

Two kinds of OPR, both without penalties (np):
- Event OPR: FTCScout's own, per team per event (quals only). Best and latest are shown.
- Season OPR: our own ridge least-squares fit over every played match (quals and playoffs) of every event
  any States team played this season, all teams in them included. One number per team across events, so a
  team that played a weak qualifier and a strong one is placed on one scale. Split into auto, teleop
  (driver-controlled scoring, park excluded), endgame park and TIPs, each its own fit.
Stdlib only. Republish out/states-opr.html to the States OPR artifact.
"""
import glob, json, os, time
HERE = os.path.dirname(os.path.abspath(__file__))
CACHE = os.path.join(HERE, 'cache')
OURS = {19429: 'Infrared', 20245: 'Ultraviolet'}
PARTS = {  # season-fit name -> per-alliance score
    'np': lambda s: s['totalPointsNp'],
    'auto': lambda s: s['autoPoints'],
    'teleop': lambda s: s['dcPoints'] - s['dcParkPoints'],
    'park': lambda s: s['dcParkPoints'],
    'tips': lambda s: s['tips'],
    'autoTips': lambda s: s['autoHiveTips'],
}


def jl(name):
    f = os.path.join(CACHE, name)
    return json.load(open(f)) if os.path.exists(f) else None


def alliances():
    """(teams, scores) per alliance per played match, every cached event."""
    out = []
    for f in sorted(glob.glob(os.path.join(CACHE, 'matches-*.json'))):
        for m in json.load(open(f)):
            if not m.get('hasBeenPlayed') or not m.get('scores') or 'red' not in m['scores']:
                continue
            for al in ('Red', 'Blue'):
                s = m['scores'].get(al.lower())
                ts = [t['teamNumber'] for t in m['teams'] if t['alliance'] == al and t.get('onField', True)]
                if s and ts and 'totalPointsNp' in s:
                    out.append((ts, s))
    return out


def ridge(rows, lam):
    """x minimising |Ax - b|^2 + lam |x|^2, A the 0/1 alliance matrix; Gauss-Seidel on the normal equations."""
    idx = {}
    for ts, _ in rows:
        for t in ts:
            idx.setdefault(t, len(idx))
    n = len(idx)
    ata = [dict() for _ in range(n)]
    atb = [0.0] * n
    for ts, b in rows:
        ii = [idx[t] for t in ts]
        for i in ii:
            atb[i] += b
            for j in ii:
                ata[i][j] = ata[i].get(j, 0) + 1
    x = [0.0] * n
    for _ in range(300):
        for i in range(n):
            s = atb[i] - sum(v * x[j] for j, v in ata[i].items() if j != i)
            x[i] = s / (ata[i].get(i, 0) + lam)
    return {t: x[i] for t, i in idx.items()}


def r1(v):
    return None if v is None else round(v, 1)


def main():
    stats = json.load(open(os.path.join(HERE, 'out', 'stats.json')))
    divs = stats.get('divisions') or {}
    al = alliances()
    played = {}
    for ts, _ in al:
        for t in ts:
            played[t] = played.get(t, 0) + 1
    fits = {k: ridge([(ts, f(s)) for ts, s in al], 0.5) for k, f in PARTS.items()}
    ev_meta, ev_size = {}, {}
    teams = []
    for t, d in stats['teams'].items():
        n = int(t)
        evs = []
        for e in jl('team-%d-events.json' % n) or []:
            st = e.get('stats')
            if not st or not st.get('opr') or not st.get('qualMatchesPlayed'):
                continue
            code = e['eventCode']
            if code not in ev_meta:
                ev_meta[code] = jl('event-%s.json' % code) or {}
                ms = jl('matches-%s.json' % code) or []
                ev_size[code] = len({x['teamNumber'] for m in ms if m.get('tournamentLevel') == 'Quals' for x in m['teams']})
            meta, o = ev_meta[code], st['opr']
            evs.append({
                'code': code, 'name': meta.get('name', code), 'date': meta.get('start', ''), 'type': meta.get('type'),
                'rank': st.get('rank'), 'of': ev_size[code] or None,
                'w': st.get('wins'), 'l': st.get('losses'), 't': st.get('ties'), 'qm': st.get('qualMatchesPlayed'),
                'np': r1(o['totalPointsNp']), 'auto': r1(o['autoPoints']), 'teleop': r1(o['dcPoints'] - o['dcParkPoints']),
                'park': r1(o['dcParkPoints']), 'tips': r1(o.get('tips')),
                'avg': r1(st['avg']['totalPointsNp']), 'high': st['max']['totalPointsNp'],
            })
        evs.sort(key=lambda e: e['date'])
        qs = jl('team-%d-qs.json' % n) or {}
        best = max(evs, key=lambda e: e['np']) if evs else None
        teams.append({
            'team': n, 'name': d['name'], 'city': d['city'], 'division': d.get('division'),
            'ours': OURS.get(n), 'matches': played.get(n, 0),
            'season': {k: r1(fits[k].get(n)) if n in fits[k] else None for k in PARTS},
            'best': best and {'np': best['np'], 'event': best['name']},
            'latest': evs[-1] if evs else None,
            'trend': r1(evs[-1]['np'] - evs[0]['np']) if len(evs) > 1 else None,
            'world': {'opr': r1(qs['tot']['value']), 'rank': qs['tot']['rank'], 'of': qs.get('count')} if qs.get('tot') else None,
            'events': evs,
        })
    for code in divs:
        ds = sorted((x for x in teams if x['division'] == code), key=lambda x: -(x['season']['np'] or -99))
        for i, x in enumerate(ds, 1):
            x['divRank'] = i
    doc = {'event': 'Michigan FiM Championship NW (Midland, 10-12 Dec 2026)', 'fetched': stats['fetched'],
           'built': time.strftime('%Y-%m-%d'), 'alliances': len(al), 'events': len(glob.glob(os.path.join(CACHE, 'matches-*.json'))),
           'divisions': divs, 'teams': sorted(teams, key=lambda x: x['team'])}
    json.dump(doc, open(os.path.join(HERE, 'out', 'opr.json'), 'w'), indent=1)
    html = open(os.path.join(HERE, 'opr.html')).read().replace('/*DATA*/null', json.dumps(doc, separators=(',', ':')))
    open(os.path.join(HERE, 'out', 'states-opr.html'), 'w').write(html)
    for code, dv in divs.items():
        ds = sorted((x for x in teams if x['division'] == code), key=lambda x: x['divRank'])
        print('%s (%s)' % (dv['name'], ', '.join(OURS[o] for o in dv['ours'])))
        for x in ds[:8] + [x for x in ds[8:] if x['ours']]:
            print('  %2d %6d %-28s np %5.1f auto %5.1f tele %5.1f park %4.1f' % (
                x['divRank'], x['team'], (x['name'] or '')[:28], x['season']['np'] or 0, x['season']['auto'] or 0,
                x['season']['teleop'] or 0, x['season']['park'] or 0))


if __name__ == '__main__':
    main()
