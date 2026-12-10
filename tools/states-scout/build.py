"""Build TeamCode/autos/states-partners.json from analysis.json and overrides.json.

  python3 tools/states-scout/fetch.py --refetch && python3 tools/states-scout/analyze.py && python3 tools/states-scout/build.py

Each team gets an archetype (overrides.json wins; else a guess from the scores, marked
"guessed"), and the archetype gives our Auto, its INIT settings and the queue questions.
"""
import json, os, time
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(ROOT, 'TeamCode', 'autos', 'states-partners.json')

ASK_SIDE = 'Which side do you start, and do you shoot your preloads right at the start?'
ASK_RESHOOT = 'If your preloads miss, do you shoot at that CELL again?'
ASK_PARK = 'Where do you park, and by when?'
ASK_CROSS = 'If your preloads miss, do you drive off your start before 10 s, or stay on it until 16 s?'
ASK_LEAVE = 'Does your Auto LEAVE and PARK every time?'
# Ask a right-side tipper first to start LEFT instead: R-Solo then runs (mentor, 1 Dec 2026). Simulator, Fruitport
# calibration, 120 seeds, NECTAR ON (1 Dec 2026): R-Solo 2 TIPs in 120 of 120 beside a partner that leaves LEFT_START
# at 1 s and parks at the top of the LOADING ZONE, or sits still in the corner, against L-NoCross's 99 / 76.
ASK_SWITCH_LEFT = ("Would you start LEFT instead, skip your preloads, be off your start by 8 s and park at the scoring-table "
                   "end of the LOADING ZONE? Then we run R-Solo, which tips both CELLs on its own.")
INIT_SWITCH_LEFT = ('Ask first: will they start LEFT instead and park at the scoring-table end of the LOADING ZONE? '
                    'Yes: run R-Solo (its asks and settings), not this')
# Our human player rolls L-NoCross's NECTAR from the release mark at the LOADING ZONE's HIVE end (8, 98.3), and
# waits while a robot is near it; L holds for the roll until 12 s (simulator, 30 Nov 2026: a partner on the mark by
# about 5 s means no roll at all; one that enters the zone at 10 s or later costs nothing).
ASK_CLEAR_MARK = ("Our human player rolls a NECTAR from the LOADING ZONE's HIVE end until 12 s. After your shot, wait "
                  "along the wall beside the HIVE, a tile short of the LOADING ZONE, and park in the zone only after 12 s.")
INIT_CLEAR_MARK = ('Partner parks in the LOADING ZONE only after 12 s, waiting before that along the wall beside the HIVE, '
                   'a tile short of the zone (partner-r-launch-park-clear). One that parks there sooner, on our release '
                   'mark, gets no NECTAR rolled: L-NoCross still runs, POLLEN only. Matters only with the NECTAR row ON')

# Our plan per archetype. Sim numbers: sim-results branch, latest run of each Auto's
# sim-request (L-NoCross auto/l-no-cross 25 Nov, R-NoCross claude/fresh-sim-7 23 Nov), mean of 5 seeds.
ARCHETYPES = {
    'RIGHT-SHOOT-PARK': {
        'label': 'RIGHT-SHOOT-PARK', 'standIn': 'partner-r-launch-park-clear (lastShotS 1-5; fails: misses); partner-r-launch-park parks on our release mark',
        'auto': 'L-NoCross', 'weStart': 'LEFT_START',
        'init': [INIT_SWITCH_LEFT,
                 'Wait: as drawn, "waiting for TIP 1 until 9 s"',
                 'if no TIP 1: CROSS AND FIX IT only if they promise to drive off their start before 10 s, or stay on it until 16 s, when their preloads miss; otherwise WAIT FOR PARTNER FIX',
                 INIT_CLEAR_MARK,
                 'Endgame: PARK FIRST (quals); TIPS FIRST in playoffs only if our shots land'],
        'ask': [ASK_SIDE, ASK_SWITCH_LEFT, ASK_CROSS, ASK_RESHOOT, ASK_CLEAR_MARK, ASK_PARK],
        'sim': '40 pts when they hit, 28 when they miss (reality-check sims, 26 Nov 2026).',
        'watch': ('CROSS AND FIX IT crosses straight from L_NOCROSS_OBSERVE at 9 s and leaves RIGHT_AUTO_FIX_TIP at about 14.2 s: '
                  'a partner leaving RIGHT_START between about 11.8 and 14.8 s hits us. Raising our partner wait moves that window later '
                  'by the same amount. A partner parked on our human player\'s release mark before 12 s means no NECTAR is rolled '
                  '(simulator: 2+ TIPs 78 of 120 instead of 99 when its last shot leaves at 2 s).'),
        'crossWindow': {'oursInRightLaneS': [9.0, 14.2], 'partnerLeavesHitsS': [11.8, 14.8],
                        'shiftsWithPartnerWait': True, 'source': 'simulator, partner-r-launch-park-clear missing, leaving every 0.5 s, 30 Nov 2026'},
        'clearOfReleaseMark': {'parkInLoadingZoneAfterS': 12, 'holdUntilThen': 'along the alliance wall beside the HIVE, a tile short of the LOADING ZONE (about 12, 72)',
                               'releaseMark': [8, 98.3], 'standIn': 'partner-r-launch-park-clear',
                               'source': 'simulator, 30 Nov 2026: entering at 6 s rolls no NECTAR; 9 s loses it when the last shot is at 5 s; 10 to 14 s all keep it'}},
    'LEFT-SHOOT-PARK': {
        'label': 'LEFT-SHOOT-PARK', 'standIn': 'partner-l-tip-park / partner-l-launch-park',
        'auto': 'R-NoCross', 'weStart': 'RIGHT_START',
        'init': ['Wait: nothing to set (our preloads make TIP 1; they shoot after it)',
                 'if no TIP 2: WAIT FOR PARTNER (default)',
                 'Endgame: PARK FIRST (quals); TIPS FIRST in playoffs only if our shots land'],
        'ask': [ASK_SIDE, 'Do you wait for the LEFT CELL to come up before you shoot?', ASK_PARK],
        'sim': '40 pts, no contact.',
        'watch': 'Their CELL is down until our TIP 1, so their shot depends on ours.'},
    'LEAVE-PARK': {
        'label': 'LEAVE-PARK', 'standIn': 'partner-leave-park',
        'auto': 'R-Solo (with #759), else R-NoCross', 'weStart': 'RIGHT_START',
        'init': ['R-Solo: nothing to set',
                 'R-NoCross: if no TIP 2: CROSS AND FIX IT (36 pts, no contact beside a LEAVE-PARK partner)',
                 'Endgame (R-NoCross only; R-Solo has none): PARK FIRST (their park is our SWARM)'],
        'ask': [ASK_SIDE, ASK_LEAVE, ASK_PARK],
        'sim': 'R-Solo 36 pts, 0 contacts (with #759). R-NoCross on CROSS AND FIX IT 36 pts, no contact.',
        'watch': 'SWARM needs their LEAVE and PARK too.'},
    'STILL': {
        'label': 'STILL', 'standIn': 'partner-still (corner)',
        'auto': 'R-Solo or R-NoCross', 'weStart': 'RIGHT_START',
        'init': ['R-NoCross: if no TIP 2: CROSS AND FIX IT (28 pts, no contact beside a partner in the corner)',
                 'Endgame (R-NoCross only; R-Solo has none): PARK FIRST'],
        'ask': ['Do you have an Auto at all?', 'If you won\'t move, sit in the corner past the LOADING ZONE tape.'],
        'sim': 'In the corner: R-NoCross on CROSS AND FIX IT 28 pts, no contact.',
        'watch': 'A partner may not sit still in the LOADING ZONE at States (mentor, 28 Nov 2026): it sits in the corner.'},
    'CROSSER': {
        'label': 'CROSSER', 'standIn': None,
        'auto': 'L-NoCross on WAIT FOR PARTNER FIX, or R-NoCross', 'weStart': 'the start it leaves free',
        'init': ['Take whichever start it leaves free',
                 'L-NoCross: if no TIP 1: WAIT FOR PARTNER FIX; R-NoCross: if no TIP 2: WAIT FOR PARTNER. Never CROSS AND FIX IT',
                 'Endgame: PARK FIRST'],
        'ask': [ASK_SIDE, 'Where are you at 10 s and 20 s, and where do you park?'],
        'sim': 'No stand-in: never seen as a partner. Its route needs video.',
        'watch': 'Contact risk: it uses both ends of the field in AUTO.'},
}

# The States rule (mentor, 26 Nov 2026): R-Solo beside every partner, which starts LEFT, LEAVEs and is
# parked or out of the left end by about 9 s. L-NoCross only beside a partner seen on video starting
# RIGHT and tipping (verifiedRightTipper). Exceptions are a plan id in overrides.json.
ASK_LEFT = "Start LEFT. Be off your start by 8 seconds. Don't stop along the scoring-table wall. Park at the scoring-table end of the LOADING ZONE, in the corner."
PLANS = {
    'R-SOLO': {
        'auto': 'R-Solo', 'weStart': 'RIGHT_START',
        'init': ['Partner starts LEFT, is off its start by 8 s, does not stop along the scoring-table wall, and parks in the corner at the scoring-table end of the LOADING ZONE',
                 'They must not park at the HIVE end of the LOADING ZONE: R-Solo parks there (RIGHT_PARK_WALL, since #763) and our human player rolls the NECTAR from there. One that must: note it and tell the mentor',
                 'R-Solo: nothing else to set (no Endgame row: it always runs TIPS FIRST)'],
        'ask': [ASK_LEFT, ASK_LEAVE, ASK_PARK],
        'sim': ('Fruitport calibration, 120 seeds, NECTAR ON: 2 TIPs in 120 of 120 beside a partner parked at the top of the LOADING ZONE by 3 s or still in the corner, '
                '0 contacts, the NECTAR caught. Why the ask: a partner still on its start after 8 s is hit at about 11 s; one parked at the zone\'s HIVE end is hit at about 25.6 s, '
                'as R-Solo parks, and no NECTAR is rolled. It need not park late.'),
        'why': 'Default: not seen on video starting RIGHT and tipping.'},
    'L-NOCROSS': {
        'auto': 'L-NoCross', 'weStart': 'LEFT_START',
        'init': [INIT_SWITCH_LEFT,
                 'Wait: as drawn, "waiting for TIP 1 until 9 s"',
                 'if no TIP 1: CROSS AND FIX IT only if they promise to drive off their start before 10 s, or stay on it until 16 s, when their preloads miss; otherwise WAIT FOR PARTNER FIX',
                 INIT_CLEAR_MARK,
                 'Endgame: PARK FIRST (quals); TIPS FIRST in playoffs only if our shots land'],
        'ask': [ASK_SWITCH_LEFT, ASK_CROSS, ASK_RESHOOT, ASK_CLEAR_MARK, ASK_PARK],
        'sim': ('Fruitport calibration, 120 seeds, NECTAR ON: 2+ TIPs in 99 when their last shot leaves at 2 s and 76 at 5 s, L parked in 120 '
                '(78 and 66 when they park on our release mark, or with NECTAR OFF). Our cross leaves L_NOCROSS_OBSERVE at 9 s; a partner leaving RIGHT_START at 11.8-14.8 s hits us.'),
        'why': 'Seen on video starting RIGHT and tipping.'},
    'L-NOCROSS-WAIT': {
        'auto': 'L-NoCross', 'weStart': 'LEFT_START',
        'init': ['Wait: as drawn, "waiting for TIP 1 until 9 s"',
                 'if no TIP 1: WAIT FOR PARTNER FIX (never cross: it uses our right side)',
                 'Endgame: PARK FIRST'],
        'ask': [ASK_SIDE, ASK_PARK],
        'sim': 'Not simulated with this partner.',
        'why': ('Exception: a partner that uses our right side, so no R- Auto beside it and never a cross (15104 waits on '
                'RIGHT_AUTO_HIVE 7-19 s; 10653 likely tips both CELLs itself, from its scores: ask it first).')},
    'R-NOCROSS': {
        'auto': 'R-NoCross', 'weStart': 'RIGHT_START',
        'init': ['Partner starts LEFT and shoots at the LEFT CELL after our TIP 1',
                 'if no TIP 2: WAIT FOR PARTNER (default)',
                 'Endgame: PARK FIRST (quals); TIPS FIRST in playoffs only if our shots land'],
        'ask': ['Will you start LEFT and shoot at the LEFT CELL?', ASK_PARK],
        'sim': '40 pts, no contact beside a left shooter; 3 of 3 on video, no contact.',
        'why': 'Exception: a left shooter (seen on video beside our R-NoCross).'},
}


def plan_for(arch, o):
    if o.get('plan'):
        return o['plan']
    return 'L-NOCROSS' if o.get('verifiedRightTipper') else 'R-SOLO'


def guess(a):
    if a['matches'] == 0:
        return 'STILL', 'no matches this season'
    leave = a['leaveRecent'] if a['leaveRecent'] is not None else a['leave']
    tip = a['tipShare']
    if leave < 0.5:
        return 'STILL', 'LEAVE in under half its last event\'s matches'
    if tip >= 1.0 and a['allianceTipsDist'].get('2', 0) + a['allianceTipsDist'].get('3', 0) >= a['matches'] / 3:
        return 'CROSSER', 'TIP share over 1 and 2+ TIPs in a third of its matches'
    if tip < 0.4:
        return 'LEAVE-PARK', 'TIP share under 0.4: of 20 qualifier partners on our video none tipped, and low scorers ran LEAVE-PARK from the left'
    return 'RIGHT-SHOOT-PARK', 'tips with its preloads; side not seen (only the RIGHT CELL is up at the start, so a preload TIP is usually from the right)'


def likely_side(arch, hit, o):
    """(likely start side, confidence). Seen on video: high. Else from the archetype: in our 32 partner
    runs every LEAVE-PARK started left, and a preload TIP needs the RIGHT CELL, which alone is up at the start."""
    if o.get('side'):
        return o['side'], 'high'
    if arch == 'LEAVE-PARK':
        return 'LEFT', 'medium'
    if arch == 'RIGHT-SHOOT-PARK':
        return 'RIGHT', 'medium' if hit >= 0.6 else 'low'
    if arch == 'LEFT-SHOOT-PARK':
        return 'LEFT', 'medium'
    return None, 'none'


def main():
    an = json.load(open(os.path.join(HERE, 'out', 'analysis.json')))
    ov = json.load(open(os.path.join(HERE, 'overrides.json')))['teams']
    divs = an.get('divisions') or {}
    teams = []
    for t, a in sorted(an['teams'].items(), key=lambda kv: int(kv[0])):
        if a['ours']:
            continue
        arch, why = guess(a)
        o = ov.get(t, {})
        if 'archetype' in o:
            arch, why = o['archetype'], o.get('source', 'scouted')
        hit = max(0.0, min(1.0, a['tipShare']))
        side, conf = likely_side(arch, hit, o)
        shoots = 'none' if arch in ('LEAVE-PARK', 'STILL') else ('hits' if hit >= 0.6 else 'misses')
        teams.append({
            'team': int(t), 'name': a['name'], 'city': a['city'],
            'division': a.get('division'), 'divisionName': divs.get(a.get('division'), {}).get('name'),
            'partnerOf': divs.get(a.get('division'), {}).get('ours', []),
            'archetype': arch, 'archetypeFrom': 'scouted' if 'archetype' in o else 'guessed', 'why': why,
            'plan': plan_for(arch, o), 'planFixed': bool(o.get('plan')),
            'verifiedRightTipper': bool(o.get('verifiedRightTipper')),
            'verifyAtMidland': not o.get('verifiedRightTipper') and not o.get('plan') and arch == 'RIGHT-SHOOT-PARK' and side == 'RIGHT',
            'side': o.get('side'), 'likelySide': side, 'sideConfidence': conf, 'shoots': o.get('shoots', shoots), 'lastShotS': o.get('lastPreloadS'), 'note': o.get('note'),
            'tipRate': round(hit, 2), 'leave': a['leave'], 'park': a['park'],
            'leaveRecent': a['leaveRecent'], 'parkRecent': a['parkRecent'], 'recentEvent': a['recentEvent'],
            'matches': a['matches'], 'events': a['events'],
            'allianceAuto': a['allianceAuto'], 'autoOpr': a['autoOpr'], 'autoOprRank': a['autoOprRank'],
            'allianceTipsDist': a['allianceTipsDist'],
            'hardToPlan': arch in ('CROSSER', 'STILL') or (a['leaveRecent'] or 0) < 0.8 or (a['parkRecent'] or 0) < 0.6,
        })
    doc = {
        '_doc': 'Written by tools/states-scout/build.py; refresh with fetch.py --refetch, analyze.py, build.py. '
                'tipRate is the team\'s own AUTO TIPs per match, a least-squares share of its alliances\' TIPs (FTCScout scores TIPs per alliance). '
                'likelySide/sideConfidence: seen on video = high; otherwise from the archetype (LEAVE-PARK: LEFT, medium; RIGHT-SHOOT-PARK: RIGHT, medium if tipRate 0.6+, else low). shoots: hits (own TIP rate 0.6+), misses (it tips, under 0.6) or none; lastShotS: its last preload, from video. Archetype names are the partner reality-check chat\'s. leave/park are its own, per robot, all season; *Recent are its last event. allianceAuto is its alliance\'s AUTO points (best/median/worst).',
        'event': an['event'], 'eventName': 'Michigan FiM Championship NW (Midland, 10-12 Dec 2026)',
        'built': time.strftime('%Y-%m-%d'), 'dataFetched': an['fetched'],
        'rule': 'R-Solo beside every partner (it starts LEFT, is off its start by 8 s, never stops along the scoring-table wall, parks in the LOADING ZONE corner at the scoring-table end); L-NoCross only beside a partner seen on video starting RIGHT and tipping (mentor, 26 Nov 2026), and even then ask it first to start LEFT so R-Solo runs (mentor, 1 Dec 2026).',
        'divisions': divs,
        'plans': PLANS, 'archetypes': ARCHETYPES, 'teams': teams,
    }
    # Timings read off partner video (tools/partner-clips), so a rebuild keeps them: each team's summary as 'timings'.
    import sys
    sys.path.insert(0, os.path.join(ROOT, 'tools', 'partner-clips'))
    import timings
    timings.fold(doc, timings.load_timings())
    json.dump(doc, open(OUT, 'w'), indent=1)
    from collections import Counter
    print(Counter(x['divisionName'] for x in teams), 'by division')
    print(Counter(x['plan'] for x in teams), 'verify:', [x['team'] for x in teams if x['verifyAtMidland']])
    print(Counter(x['archetype'] for x in teams), 'hard:', [x['team'] for x in teams if x['hardToPlan']])


def page():
    """tools/states-scout/out/states-partners.html: page.html with the catalog inlined."""
    data = open(OUT).read()
    html = open(os.path.join(HERE, 'page.html')).read().replace('/*DATA*/null', data)
    open(os.path.join(HERE, 'out', 'states-partners.html'), 'w').write(html)


if __name__ == '__main__':
    main()
    page()
