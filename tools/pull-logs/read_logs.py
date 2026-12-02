#!/usr/bin/env python3
"""Reads the robot's match logs (.wpilog) without AdvantageScope: for a Claude session, or anyone
with Python. Standard library only.

  python3 tools/pull-logs/read_logs.py summary LOG.wpilog [...]   per run: build, battery, knobs,
                                                                   events, every feed (gate open)
  python3 tools/pull-logs/read_logs.py turret LOG.wpilog [...]   per burst: timing, signal, before/after, delta
  python3 tools/pull-logs/read_logs.py hold LOG.wpilog [...]     the turret's hold with the robot still: error,
                                                                   how often it reverses (hunts), how far it
                                                                   coasts past after its power cuts; for tuning
  python3 tools/pull-logs/read_logs.py keys LOG.wpilog            every key and its sample count
  python3 tools/pull-logs/read_logs.py series LOG.wpilog KEY [...] a key's samples, time in s
  python3 tools/pull-logs/read_logs.py picks LOG.wpilog [...]     every FLOWER pick: how the push
                                                                   ended, how deep, pieces, pose gap
  python3 tools/pull-logs/read_logs.py launcher LOG.wpilog [...]  every counted shot: speed, pose, nearest
                                                                   team spot, range; then shots per spot
                                                                   and speed, for the speed table (#80)
  python3 tools/pull-logs/read_logs.py volleys LOG.wpilog [...]   every Auto LaunchAll: the balls it fired,
                                                                   counted from the launcher wheels' dips,
                                                                   beside the shot counter's number
  python3 tools/pull-logs/read_logs.py steps LOG.wpilog [...]     every Auto card, the same table for every Auto:
                                                                   start, length, pieces held, and for a volley
                                                                   the gate wait, gate to last ball and balls
  python3 tools/pull-logs/read_logs.py legs LOG.wpilog [...]      every Auto drive between two spots, grouped by
                                                                   trip: count, seconds (median, best, worst), peak
                                                                   speed and turn rate, heading turned
  python3 tools/pull-logs/read_logs.py cells LOG.wpilog [...]     every CELL that settled the other way: when its
                                                                   tag row was first seen and first moved before
                                                                   the settle, and the robot's speed meanwhile
  python3 tools/pull-logs/read_logs.py cycles LOG.wpilog [...]    every TeleOp volley's cycle, split (drive to pieces,
                                                                   pick up, drive loaded, spin-up and aim, feed) with
                                                                   pieces per volley, against the 9.3 s budget
                                                                   (doc/drive-team-cycle-playbook.md); for practice
  python3 tools/pull-logs/read_logs.py practice LOG.wpilog [...]  the practice readout's own lines (TeleOpConfig.
                                                                   practiceReadout): every pick-up and cycle as the
                                                                   robot timed it, beside the cycles report
  python3 tools/pull-logs/read_logs.py rising LOG.wpilog [...]    every CELL first seen mid-swing on its way up
                                                                   (its tags face away while DOWN): how far up,
                                                                   and how long before it read UP
  python3 tools/pull-logs/read_logs.py creep LOG.wpilog [...]     every UP CELL that fell while the robot stood
                                                                   still with the turret steady: how long its row
                                                                   crept down before it passed mid-swing
  python3 tools/pull-logs/read_logs.py arrivals LOG.wpilog [...]  with the gate beam fitted (throatBehindGate): every
                                                                   piece's time from the lane's entrance sensor counting
                                                                   it in to its arrival at the gate (slot 1), and any
                                                                   clear-then-blocked flicker of a ball sitting there
  python3 tools/pull-logs/read_logs.py loopcost LOG.wpilog [...]  loop time (median, 90th, 99th, worst) and what the
                                                                   colour sensors cost: their subsystem's ms on loops
                                                                   that read the entrance sensor, spot 3's
                                                                   (spot3Full), or neither, and the whole loop on each;
                                                                   to decide whether the second sensor is worth it
  python3 tools/pull-logs/read_logs.py fullcheck LOG.wpilog [...] is the lane's "full" right? Every volley (a feed gate
                                                                   opening, Auto or TeleOp) is a check: the balls it
                                                                   fired (the wheels' dips) against what each full
                                                                   signal said just before the gate opened (the rule
                                                                   in use, the entrance sensor's, spot 3's, the lane
                                                                   beam), then a table per signal over every log; plus
                                                                   any Bench: Lane Full counts
  python3 tools/pull-logs/read_logs.py tips LOG.wpilog [...]      the HIVE's TIPs per Auto: the camera's last look in the
                                                                   Auto and, when a TeleOp carried on the same match log,
                                                                   its first look; a TIP that lands after the robot drives
                                                                   off to park shows only there ("no TeleOp look, TIP
                                                                   unknown" otherwise)
  python3 tools/pull-logs/read_logs.py dsbattery FILE [...]       each Driver Hub's own battery over the day,
                                                                   then every match log given beside it: the DS
                                                                   battery at its start, lowest, at its end

Logs reach GitHub on logs/<date>-<robot network> branches, sent by Pull-MatchLogs.ps1. A session
fetches them with:  git fetch origin 'refs/heads/logs/*:refs/remotes/origin/logs/*'
and reads one with:  git show origin/logs/<branch>:<file>.wpilog.gz > /tmp/x.wpilog.gz
(the logs go up gzipped; this reads .wpilog and .wpilog.gz alike)

A Driver Hub on USB at the pull adds two files per hub per day beside the robot's logs:
<date>_DriverHub-<serial>.dslog.txt (the Driver Station app's own log, that day's lines) and
<date>_DriverHub-<serial>.battery.txt (Android's battery history, one snapshot per pull). Give
dsbattery all of them and the day's .wpilog files: it sorts them by name.
"""
import bisect
import datetime
import gzip
import math
import re
import struct
import sys


def read(path):
    """{key: [(seconds, value), ...]} for every entry in a .wpilog (format: WPILib DataLog v1.0)."""
    b = (gzip.open if path.endswith('.gz') else open)(path, 'rb').read()
    if b[:6] != b'WPILOG':
        raise ValueError(path + ' is not a .wpilog')
    i = 12 + struct.unpack_from('<I', b, 8)[0]
    entries, data = {}, {}
    while i < len(b):
        h = b[i]
        i += 1
        il, sl, tl = (h & 3) + 1, ((h >> 2) & 3) + 1, ((h >> 4) & 7) + 1
        eid = int.from_bytes(b[i:i + il], 'little'); i += il
        size = int.from_bytes(b[i:i + sl], 'little'); i += sl
        ts = int.from_bytes(b[i:i + tl], 'little'); i += tl
        p = b[i:i + size]; i += size
        if eid == 0:
            if p and p[0] == 0:  # start record: id, name, type
                e = struct.unpack_from('<I', p, 1)[0]
                o = 5
                n = struct.unpack_from('<I', p, o)[0]; o += 4
                name = p[o:o + n].decode(errors='replace'); o += n
                n = struct.unpack_from('<I', p, o)[0]; o += 4
                typ = p[o:o + n].decode(errors='replace')
                entries[e] = (name, typ)
                data.setdefault(name, [])
            continue
        if eid not in entries:
            continue
        name, typ = entries[eid]
        try:
            if typ == 'double': v = struct.unpack('<d', p)[0]
            elif typ == 'float': v = struct.unpack('<f', p)[0]
            elif typ == 'int64': v = struct.unpack('<q', p)[0]
            elif typ == 'boolean': v = bool(p[0])
            elif typ in ('string', 'json'): v = p.decode(errors='replace')
            elif typ == 'double[]': v = struct.unpack('<%dd' % (len(p) // 8), p)
            else: continue
        except (struct.error, IndexError):
            continue
        data[name].append((ts / 1e6, v))
    return data


def at(series, t):
    v = None
    for ts, x in series:
        if ts > t:
            break
        v = x
    return v


def low(series, a, b):
    xs = [x for t, x in series if a <= t <= b and isinstance(x, (int, float))]
    return min(xs) if xs else float('nan')


KNOBS = ['LauncherSubsystem.targetTicksPerSecond', 'FeederSubsystem.feedPower', 'FeederSubsystem.standbyPower',
         'FeederSubsystem.reversePower', 'LaunchCards.launchAllFeedS', 'PrefeedSubsystem.inPower',
         'PrefeedSubsystem.gateClearSeconds', 'PrefeedSubsystem.gateClearPower', 'LauncherSubsystem.leftReversed',
         'LauncherSubsystem.rightReversed', 'LauncherSubsystem.toleranceTicksPerSecond']
EVENT_WORDS = ['battery', 'launch', 'fed', 'fault', 'play', 'stall', 'stuck', 'never moved', 'auto:', 'timed out']


def summary(path):
    d = read(path)
    md = lambda k: (d.get('/RealMetadata/' + k) or [(0, '?')])[0][1]
    print('=' * 78)
    print(path.split('/')[-1])
    print('  build %s | %s | %s | battery at INIT %s' % (md('Build'), md('OpMode'), md('RobotConfig'), md('BatteryAtInit')))
    for k in KNOBS:
        v = d.get('/RealMetadata/Tunable/' + k)
        if v:
            print('  %-45s %s' % (k, v[0][1]))
    for ts, e in d.get('/Events', []):
        if any(w in str(e).lower() for w in EVENT_WORDS):
            print('   %7.1f s  %s' % (ts, str(e)[:150]))
    g = d.get('/FeedGate/Feeding', [])
    L, R = d.get('/Launcher/LeftTicksPerSecond', []), d.get('/Launcher/RightTicksPerSecond', [])
    T, F = d.get('/Launcher/TargetTicksPerSecond', []), d.get('/Feeder/TicksPerSecond', [])
    S, V = d.get('/Launcher/Shots', []), d.get('/Robot/BatteryVolts', [])
    windows, start = [], None
    for ts, v in g:
        if v and start is None: start = ts
        if not v and start is not None: windows.append((start, ts)); start = None
    if start is not None: windows.append((start, g[-1][0]))
    print('  feeds (gate open): %d' % len(windows))
    for a, b in windows:
        print('   %7.1f s %4.1f s | target %5s | at open L %5.0f R %5.0f | lowest L %5.0f R %5.0f | feeder %5.0f | shots %s | battery low %.2f V'
              % (a, b - a, at(T, a), at(L, a) or 0, at(R, a) or 0, low(L, a, b), low(R, a, b), at(F, a) or 0,
                 (at(S, b) or 0) - (at(S, a) or 0), low(V, a, b)))


FLOWER_FACING = {'red WALL': math.pi, 'red SCORING': math.pi / 2, 'blue WALL': 0.0, 'blue AUDIENCE': -math.pi / 2}


def flower_name(name):
    """A FLOWER's name as the logs print it now. Logs before 12 Nov 2026 called the two non-WALL
    FLOWERs "FAR": red's is on the scoring-table wall (SCORING), blue's on the audience wall (AUDIENCE)."""
    return {'red FAR': 'red SCORING', 'blue FAR': 'blue AUDIENCE'}.get(name, name)


def spikes(amps, a, b, above=1.35, gap_s=0.08):
    """Rising edges of the intake current over `above` A between a and b: about one per piece."""
    n, last, high = 0, -9.0, False
    for t, x in amps:
        if t < a or t > b:
            continue
        if x > above and not high:
            if t - last > gap_s:
                n += 1
            high, last = True, t
        elif x <= above:
            high = False
    return n


def picks(paths):
    """One row per FLOWER pick, from the pick's own event lines (opmodes/GrabRoutine), the intake
    current, the lane count and the camera's last gap to odometry:

      push end   reached | path done N in short | stalled N in short | timed out N in short
      depth      robot centre to the FLOWER's centre when the push ended, inches, as odometry had it
                 (the pick's own contact value, from its start line, plus what the push end line says
                 is short; older logs: the start-of-run contactStandoffIn)
      spikes     intake-current spikes during the push and dwell: about one per piece
      lane       /Lane/Count at the push's start -> half a second after the pick (newer logs only)
      along      camera minus odometry at the pick, along the push, inches: negative means the robot
                 was really further from the FLOWER than odometry said, so "reached" stopped short
      side       the same gap across the push (positive: the robot's left)

    The gap is the camera's last fix, wherever the robot was then, and the camera itself reads
    about 3.5 % long (doc/robot-session-4.md), so it is a hint about the sign and size of a pose
    error, not a measurement of it.
    """
    print('%-19s %7s %-13s %-22s %-24s %5s %3s %-6s %6s %6s  %s' % (
        'log', 't', 'flower', 'how', 'push end', 'depth', 'spk', 'lane', 'along', 'side', 'outcome'))
    for path in paths:
        d = read(path)
        ev = [(t, str(e)) for t, e in d.get('/Events', []) if 'FLOWER pick' in str(e) or 'flower pick' in str(e)]
        if not ev:
            continue
        amps, lane = d.get('/Intake/CurrentAmps', []), d.get('/Lane/Count', [])
        gx, gy = d.get('/Drift/GapXIn', []), d.get('/Drift/GapYIn', [])
        # FlowerPicker.push.contactStandoffIn since 18 Nov 2026; FlowerPicker.contactStandoffIn before.
        contact = float((d.get('/RealMetadata/Tunable/FlowerPicker.push.contactStandoffIn')
                         or d.get('/RealMetadata/Tunable/FlowerPicker.contactStandoffIn') or [(0, 12.0)])[0][1])
        i = 0
        while i < len(ev):
            t, e = ev[i]
            m = re.search(r'start, (.*?) FLOWER \(([\d.]+), ([\d.]+)\), from \(.*?\)(.*)', e)
            if not m:
                i += 1
                continue
            flower, how = flower_name(m.group(1)), m.group(4)
            # Newer logs end the start line with ", contact 7.0 in": the push depth as it was set then,
            # which Panels may have changed since INIT. Older logs fall back to the start-of-run value.
            cm = re.search(r', contact ([\d.]+) in', how)
            pick_contact = float(cm.group(1)) if cm else contact
            how = re.sub(r', contact [\d.]+ in', '', how)
            rm = re.search(r', (FAST|MULTI_PUSH)\b', how)  # FlowerPicker.routine; MULTI_PUSH: the push end and depth are the last push's
            if rm:
                how = how.replace(rm.group(0), '').strip(', ') + ', ' + rm.group(1)
            how = how.strip(', ') or '-'
            t_in = t_dwell = t_back = t_end = None
            push_end, outcome = '-', '?'
            j = i + 1
            while j < len(ev) and 'start,' not in ev[j][1] and 'refused' not in ev[j][1]:
                tj, ej = ev[j]
                if 'then IN' in ej and t_in is None:  # a MULTI_PUSH pick goes IN more than once: the first
                    t_in = tj
                mm = re.search(r'IN [\d.]+ s \((.*?)\), then DWELL', ej)
                if mm:
                    push_end, t_dwell = mm.group(1), tj
                if re.search(r'DWELL [\d.]+ s.*, then BACK', ej):
                    t_back = tj
                if 'done,' in ej:
                    outcome, t_end = 'done', tj
                mm = re.search(r'stopped in (\w+) after [\d.]+ s \((.*?)\)', ej)
                if mm:
                    outcome, t_end = 'stopped in %s (%s)' % (mm.group(1), mm.group(2)), tj
                j += 1
            i = j
            if t_in is None:
                continue
            a, b = t_in, t_back or t_end or t_in + 4
            mm = re.search(r'([\d.]+) in short', push_end)
            depth = pick_contact + (float(mm.group(1)) if mm else 0.0) if push_end != '-' else float('nan')
            l0, l1 = at(lane, t_in), at(lane, (t_end or b) + 0.5)
            lane_s = '-' if l0 is None else '%d->%d' % (l0, l1 if l1 is not None else l0)
            x, y, f = at(gx, t_in), at(gy, t_in), FLOWER_FACING.get(flower)
            if x is None or f is None:
                along_s = side_s = '-'
            else:
                along_s = '%+6.1f' % (x * math.cos(f) + y * math.sin(f))
                side_s = '%+6.1f' % (-x * math.sin(f) + y * math.cos(f))
            print('%-19s %7.1f %-13s %-22s %-24s %5.1f %3d %-6s %6s %6s  %s' % (
                path.split('/')[-1][:19], t, flower, how[:22], push_end, depth, spikes(amps, a, b),
                lane_s, along_s, side_s, outcome))


FIELD_SIZE_IN = 141.5  # FieldFrame.FIELD_SIZE_INCHES: blue's spots are red's turned half a turn about the centre
SPOT_NEAR_IN = 8.0     # a shot this close to a team spot counts as taken from it
SPOTS_JSON = __import__('os').path.join(__import__('os').path.dirname(__file__), '..', '..', 'TeamCode', 'autos', 'spots.json')


def team_spots():
    """[(name, x, y)] for every team spot we launch from (a START or a LAUNCH spot) in
    TeamCode/autos/spots.json, red as drawn plus blue turned. Other spots are left out: a "shot"
    counted at a FLOWER or a staging spot is a dip with no launch behind it."""
    import json
    spots = json.load(open(SPOTS_JSON))['spots']
    out = []
    for name, xyh in sorted(spots.items()):
        if 'START' not in name and 'LAUNCH' not in name:
            continue
        x, y = xyh[0], xyh[1]
        out.append(('RED ' + name, x, y))
        out.append(('BLUE ' + name, FIELD_SIZE_IN - x, FIELD_SIZE_IN - y))
    return out


SHOT_RE = re.compile(r'shot \d+: target (\d+) ticks/s, dip (\d+), range (?:(\d+) in \(([^)]*)\)|unknown)')
SPOT_START_RE = re.compile(r'launch spot: start .*? → (\S+) .*CELL (\d+) in from the spot')
SPOT_END_RE = re.compile(r'launch spot: .*(?: early after | after arriving at |refused)')


def launcher(paths):
    """One row per counted shot (/Launcher/Shots going up), from any OpMode: the target speed in
    force, the pose, the nearest team spot (within SPOT_NEAR_IN, red or blue), and the range the
    TeleOp's shot line or the launch-spot press gave, if either logged one. Then the shots grouped
    by spot and speed, with an empty hits column for the video count: doc/robot-todo.md's
    "Launcher distances" rows, ready for LaunchSpeedTable (a row is the middle of the speeds that
    went 11/12 or better at a spot, at that spot's range)."""
    spots = team_spots()
    groups = {}
    print('%-34s %8s  %-28s %6s  %-26s %s' % ('log', 't s', 'pose (x, y, heading)', 'target', 'nearest spot', 'range'))
    for path in paths:
        d = read(path)
        shots = d.get('/Launcher/Shots', [])
        target = d.get('/Launcher/TargetTicksPerSecond', [])
        xs, ys, hs = (d.get('/Odometry/PedroInches/' + k, []) for k in ('X', 'Y', 'HeadingDeg'))
        events = d.get('/Events', [])
        name = path.split('/')[-1][:34]
        last = None
        for t, n in shots:
            if last is not None and n > last:
                x, y, h = at(xs, t), at(ys, t), at(hs, t)
                tps = at(target, t)
                spot, off = '', float('nan')
                if x is not None and y is not None:
                    best = min(spots, key=lambda s: math.hypot(s[1] - x, s[2] - y))
                    off = math.hypot(best[1] - x, best[2] - y)
                    spot = best[0] if off <= SPOT_NEAR_IN else ''
                # The TeleOp's shot line just after the count, else the press in progress.
                rng = ''
                press = None
                for te, v in events:
                    v = str(v)
                    if te > t + 0.2:
                        break
                    m = SPOT_START_RE.search(v)
                    if m:
                        press = '%s in (launch spot %s)' % (m.group(2), m.group(1))
                    elif SPOT_END_RE.search(v):
                        press = None
                    m = SHOT_RE.search(v)
                    if m and te >= t - 0.2 and m.group(3):
                        rng = '%s in (%s)' % (m.group(3), m.group(4))
                rng = rng or press or ''
                where = '' if x is None else '(%.1f, %.1f, %.0f°)' % (x, y, h if h is not None else float('nan'))
                print('%-34s %8.2f  %-28s %6s  %-26s %s' % (name, t, where,
                      '?' if tps is None else '%.0f' % tps,
                      (spot + ' (%.1f off)' % off) if spot else 'none within %.0f in' % SPOT_NEAR_IN, rng))
                key = (spot or '(no spot)', '?' if tps is None else '%.0f' % tps)
                g = groups.setdefault(key, [0, set()])
                g[0] += 1
                if rng:
                    g[1].add(rng.split(' in')[0])
            last = n
    print()
    print('%-30s %7s %6s  %-10s %s' % ('spot', 'target', 'shots', 'range in', 'hits (from video)'))
    for (spot, tps), (count, ranges) in sorted(groups.items()):
        print('%-30s %7s %6d  %-10s %s' % (spot, tps, count, '/'.join(sorted(ranges)) or '?', '___ of %d' % count))


# ------------------------------------------------------------------ the Driver Hub's own battery
#
# The robot cannot log it: in SDK 12.0 the Driver Station never sends its battery to the robot
# (the heartbeat carries time and robot state only). Two sources on the Driver Hub itself, both
# pulled by Pull-MatchLogs.ps1 over adb:
#
#   *.battery.txt  "dumpsys battery" and "dumpsys batterystats --history": Android's own record
#                  of every level change and plug-in since the last full charge. The main source.
#   *.dslog.txt    the Driver Station app's log. Its BatteryChecker (RobotCore 12.0) writes
#                  "percent remaining: N is charging: B" only while N < 30 (BATTERY_WARN_THRESHOLD;
#                  the class's LOG_THRESHOLD of 70 is never used), on every battery broadcast and
#                  every 5 min (FtcDriverStationActivity). So it is empty on a charged hub, and
#                  only a backstop for the history.

DS_LINE_RE = re.compile(r'^(\d\d)-(\d\d) (\d\d):(\d\d):(\d\d)\.(\d{3})\s.*?\bBatteryChecker\s*:\s*'
                        r'(?:\{[^}]*\}\s*)?percent remaining: (\d+) is charging: (true|false)')
DS_FILE_RE = re.compile(r'(\d{4})-(\d\d)-(\d\d)_DriverHub-(.+?)\.(dslog|battery)\.txt(?:\.gz)?$')
HIST_RE = re.compile(r'^\s*(0|\+[0-9dhms]+)\s+\(\d+\)\s+(.*)$')
DUR_RE = re.compile(r'^\+?(?:(\d+)d)?(?:(\d+)h)?(?:(\d+)m(?!s))?(?:(\d+)s)?(?:(\d+)ms)?$')
SNAPSHOT_HEADER = '=== '  # Pull-MatchLogs.ps1 starts every snapshot with a line like this


def wheel_dips(speeds, target, under=0.978, level=0.988, apart_s=0.28):
    """Times of the balls in [(seconds, wheel ticks/s)]: one ball is one sharp dip, a local low at
    least 2.2% under the target, coming from a level within 1.2% of the target held just before it,
    and at least 0.28 s after the last. Against the nine Belding Auto volleys that were also counted
    on video it was within one ball of the video every time and never under it; the shot counter was
    under on seven. A volley that starts from a standstill (the preloads) hides its dips in the
    spin-up: do not count that one this way."""
    out = []
    for t, v in speeds[1:-1]:  # a low needs a sample either side of it
        if v > target * under:
            continue
        if v > min(x for tt, x in speeds if abs(tt - t) <= 0.12) + 1e-9:
            continue
        before = sorted(x for tt, x in speeds if t - 0.40 <= tt <= t - 0.12)
        if len(before) < 3 or before[len(before) // 2] < target * level:
            continue
        if out and t - out[-1] < apart_s:
            continue
        out.append(t)
    return out


def volleys(paths):
    """Every LaunchAll card of each log's Autonomous: when it ran, the target speed, the balls it
    fired by the wheels' dips (wheel_dips), and what the shot counter said. The first volley of an
    Auto fires from a standstill and is not counted by dips."""
    print('%-34s %-13s %6s  %-14s %s' % ('log', 'volley (s)', 'target', 'balls by dips', 'counter'))
    for path in paths:
        d = read(path)
        events = [(t, str(v)) for t, v in d.get('/Events', [])]
        play = [t for t, v in events if re.match(r'PLAY: (RED|BLUE) alliance', v)]
        if not play:
            continue
        t0 = play[0]
        left, right = d.get('/Launcher/LeftTicksPerSecond', []), d.get('/Launcher/RightTicksPerSecond', [])
        target, shots = d.get('/Launcher/TargetTicksPerSecond', []), d.get('/Launcher/Shots', [])
        cards = [(t, v) for t, v in events if t0 <= t <= t0 + 33 and v.startswith('auto:')]
        starts = [t for t, v in cards if 'auto: command LaunchAll' in v]
        for i, ts in enumerate(starts):
            later = [t for t, v in cards if t > ts + 0.5]
            te = min(later[0] if later else ts + 5, ts + 5.5)
            tgt = at(target, ts + 1.0) or at(target, ts)
            speeds = [(ta, (a + b) / 2) for (ta, a), (tb, b) in zip(left, right) if ts - 0.45 <= ta <= te + 0.1]
            if not tgt or not speeds:
                continue
            counted = (at(shots, te) or 0) - (at(shots, ts) or 0)
            dips = 'from a standstill' if i == 0 else str(len([t for t in wheel_dips(speeds, tgt) if ts - 0.05 <= t <= te + 0.1]))
            print('%-34s %5.1f-%-5.1f  %6.0f  %-14s %.0f' % (path.split('/')[-1][:34], ts - t0, te - t0, tgt, dips, counted))


CELL_NAMES = ['RED_SCORING', 'RED_AUDIENCE', 'BLUE_AUDIENCE', 'BLUE_SCORING']
CELL_STATES = ['UP', 'DOWN', 'UNKNOWN']


def cell_settles(heights, states, before_s=3.0, moved_in=1.0):
    """Each time one CELL settles opposite to its last settled state: (settle time, from, to,
    first seen, first moved). heights and states are one CELL's /Hive/Cell/<CELL>/RowHeightIn and
    /State samples. "First seen" is the first height sample in the before_s before the settle (a
    lowered CELL's tags face away, so a rising one may come into view only as it swings). "First
    moved" starts the last unbroken run of samples, up to the settle, at least moved_in past the
    row's resting height toward the new state; the resting height is the median of the samples
    in the window taken while the old state was still settled. None when there is no such run or
    no resting height."""
    out, last = [], None
    for t, v in states:
        v = int(v)
        if v == 2:
            continue
        if last is not None and v != last[1]:
            window = [(ht, h) for ht, h in heights if t - before_s <= ht <= t]
            seen = window[0][0] if window else None
            rest = sorted(h for ht, h in window if at(states, ht) == last[1])
            moved = None
            if rest:
                base, sign = rest[len(rest) // 2], (1 if v == 0 else -1)
                for ht, h in reversed(window):
                    if sign * (h - base) < moved_in:
                        break
                    moved = ht
            out.append((t, CELL_STATES[last[1]], CELL_STATES[v], seen, moved))
        last = (t, v)
    return out


def cells(paths):
    """For each log: every CELL that settled the other way, when its row was first seen and first
    moved before the settle, and the robot's top speed over those 3 s (still means watching).
    For telling whether the camera sees a TIP's swing before it settles (20 Nov 2026)."""
    print('%-34s %-14s %7s %-11s %10s %10s %9s' % ('log', 'CELL', 'settled', 'to', 'seen lead', 'moved lead', 'top in/s'))
    for path in paths:
        d = read(path)
        play = [t for t, v in d.get('/Events', []) if re.match(r'PLAY: (RED|BLUE) alliance', str(v))]
        t0 = play[0] if play else 0.0
        speed = d.get('/Drive/OdometrySpeedInPerSec', [])
        for name in CELL_NAMES:
            heights = d.get('/Hive/Cell/%s/RowHeightIn' % name, [])
            states = d.get('/Hive/Cell/%s/State' % name, [])
            for t, a, b, seen, moved in cell_settles(heights, states):
                top = max([x for st, x in speed if t - 3.0 <= st <= t] or [float('nan')])
                lead = lambda x: '%9.2fs' % (t - x) if x is not None else '%10s' % '-'
                print('%-34s %-14s %7.2f %-11s %s %s %9.1f' % (path.split('/')[-1][:34], name, t - t0,
                                                              a + '->' + b, lead(seen), lead(moved), top))


def _stepper(series):
    """at() for many lookups: a function t -> the series' last value at or before t (None before
    the first). Binary search, so a whole log's frames can be looked up without a quadratic scan."""
    times = [t for t, _ in series]
    values = [v for _, v in series]

    def value(t):
        i = bisect.bisect_right(times, t) - 1
        return values[i] if i >= 0 else None
    return value


# A CELL's tag row is about 50 in high UP and 35 in DOWN (CellStateTracker.Geometry); the tracker
# calls it UP or DOWN within 2.5 in of those. MID_SWING_IN is the band between, which a row reaches
# only while it swings.
MID_SWING_IN = (37.5, 46.0)


def cell_rises(heights, states, unseen_s=1.0, within_s=6.0):
    """Each time a CELL's row is first seen mid-swing on its way up: (first seen, its height, read
    UP). A DOWN CELL's tags face away from the camera, so a rising one comes into view partway up.
    An appearance is the first height sample after unseen_s with none, inside MID_SWING_IN, that
    climbs over 1 in within its next five samples, reaches 48 in and reads UP within within_s."""
    state = _stepper(states)
    out = []
    for i, (t, h) in enumerate(heights):
        if i and t - heights[i - 1][0] < unseen_s:
            continue
        if not (MID_SWING_IN[0] <= h <= MID_SWING_IN[1]):
            continue
        after = [x for x in heights[i:] if x[0] - t <= within_s]
        if after[min(5, len(after) - 1)][1] <= h + 1.0 or max(x[1] for x in after) < 48.0:
            continue
        up = next((ht for ht, _ in after if state(ht) is not None and int(state(ht)) == 0), None)
        if up is not None:
            out.append((t, h, up))
    return out


def cell_creeps(heights, states, still, crossing_in=44.0, rest_min_in=48.0, before_s=8.0,
                still_s=5.0, drops_in=(0.5, 1.0, 2.0)):
    """Each time an UP CELL's row falls through crossing_in while still(t, t_ref) holds for every
    frame of the still_s before it, t_ref being the first of those frames; before_s is the whole
    window looked at: (crossing time, resting height, {drop: lead or None}, left UP lead or
    None). Only a crossing from one frame to the next counts, so a row that comes back into view
    already low is not a fall. The resting height is the median of the frames over 4 s before the crossing, at least
    rest_min_in. A drop's lead is how long before the crossing the row's last unbroken run of
    frames at least that far below its rest began; the left UP lead starts the last unbroken run
    of frames, up to the crossing, the tracker no longer read UP."""
    state = _stepper(states)
    out, next_ok = [], float('-inf')
    for i, (t, h) in enumerate(heights):
        if h > crossing_in or t < next_ok or i == 0:
            continue
        if heights[i - 1][1] <= crossing_in or t - heights[i - 1][0] > 0.25:
            continue  # a falling crossing, seen frame to frame: not a row coming back into view low
        window = [x for x in heights[max(0, i - 400):i] if t - before_s <= x[0]]
        rest = sorted(x[1] for x in window if x[0] < t - 4.0)
        if len(window) < 15 or len(rest) < 5 or rest[len(rest) // 2] < rest_min_in:
            continue
        recent = [x[0] for x in window if x[0] >= t - still_s]
        if not recent or not all(still(x, recent[0]) for x in recent):
            continue
        base = rest[len(rest) // 2]
        leads = {}
        for drop in drops_in:
            began = None
            for ht, x in reversed(window):
                if base - x < drop:
                    break
                began = ht
            leads[drop] = t - began if began is not None else None
        left = None
        for ht, _ in reversed(window):
            if state(ht) is not None and int(state(ht)) == 0:
                break
            left = ht
        out.append((t, base, leads, t - left if left is not None else None))
        next_ok = t + before_s
    return out


def _still_and_steady(d, still_in_s=3.0, steady_deg=4.0):
    """still(t, t_ref) for a log: the robot under still_in_s and the turret within steady_deg of its
    angle at t_ref (the turret turning moves the camera's view as much as driving does)."""
    speed = _stepper(d.get('/Drive/OdometrySpeedInPerSec', []))
    turret = _stepper(d.get('/Turret/AngleDeg', []))

    def check(t, t_ref):
        v = speed(t)
        a, b = turret(t), turret(t_ref)
        return (v is not None and abs(v) < still_in_s
                and (a is None or b is None or abs(a - b) < steady_deg))
    return check


def rising(paths):
    """For each log: every CELL first seen rising mid-swing, how high, and how long before it read
    UP; still/steady says whether the robot stood still and the turret held, which is when the lead
    is cleanest. For a trigger that fires as the CELL comes up rather than once it reads UP (22 Nov
    2026: Fruitport, median 0.65 s, 0.55 to 1.3 s with the robot still and the turret steady)."""
    print('%-34s %-14s %8s %9s %8s  %s' % ('log', 'CELL', 'seen', 'height', 'UP lead', 'robot, turret'))
    leads = []
    for path in paths:
        d = read(path)
        t0 = _play(d)
        speed = _stepper(d.get('/Drive/OdometrySpeedInPerSec', []))
        turret = _stepper(d.get('/Turret/AngleDeg', []))
        for name in CELL_NAMES:
            heights = d.get('/Hive/Cell/%s/RowHeightIn' % name, [])
            for t, h, up in cell_rises(heights, d.get('/Hive/Cell/%s/State' % name, [])):
                frames = [ht for ht, _ in heights if t <= ht <= up]
                still = all(speed(x) is not None and abs(speed(x)) < 3.0 for x in frames)
                steady = all(turret(x) is None or turret(t) is None or abs(turret(x) - turret(t)) < 4.0
                             for x in frames)
                leads.append(up - t)
                print('%-34s %-14s %8.2f %7.1fin %7.2fs  %s, %s' % (path.split('/')[-1][:34], name, t - t0, h,
                                                                  up - t, 'still' if still else 'moving',
                                                                  'steady' if steady else 'turning'))
    if leads:
        leads.sort()
        print('%d rises; UP lead median %.2f s, range %.2f to %.2f s' % (len(leads), leads[len(leads) // 2],
                                                                       leads[0], leads[-1]))


def creep(paths):
    """For each log: every UP CELL that fell through mid-swing (44 in) while the robot stood still
    with the turret steady for the 5 s before, how long its row had crept 0.5, 1 and 2 in below its
    rest by then, when the tracker stopped reading it UP, and how long after our own feed gate
    closed (our volley tipping it). For telling whether a TIP can be seen coming before the CELL
    leaves UP (22 Nov 2026: Fruitport had 3 such falls; at 0.5 in, 0.4, 1.8 and 2.1 s)."""
    print('%-34s %-14s %8s %7s %8s %8s %8s %9s  %s' % ('log', 'CELL', 'crossed', 'rest', '0.5 in', '1 in', '2 in',
                                                       'left UP', 'our volley'))
    for path in paths:
        d = read(path)
        t0 = _play(d)
        check = _still_and_steady(d)
        gate = d.get('/FeedGate/Feeding', [])
        closes = [b[0] for a, b in zip(gate, gate[1:]) if a[1] and not b[1]]
        for name in CELL_NAMES:
            found = cell_creeps(d.get('/Hive/Cell/%s/RowHeightIn' % name, []),
                                d.get('/Hive/Cell/%s/State' % name, []), check)
            for t, base, leads, left in found:
                lead = lambda x: '%7.2fs' % x if x is not None else '%8s' % '-'
                before = [c for c in closes if c < t]
                ours = ('%.1f s after our gate closed' % (t - before[-1])
                        if before and t - before[-1] < 10 else 'none in the 10 s before')
                print('%-34s %-14s %8.2f %5.1fin %s %s %s %s  %s' % (path.split('/')[-1][:34], name, t - t0, base,
                                                                   lead(leads[0.5]), lead(leads[1.0]),
                                                                   lead(leads[2.0]), lead(left) + ' ', ours))


def _play(d):
    play = [t for t, v in d.get('/Events', []) if re.match(r'PLAY: (RED|BLUE) alliance', str(v))]
    return play[0] if play else 0.0


def _auto_steps(d):
    """[(kind, name, start, end)] for the cards of a log's Autonomous, seconds from PLAY, from the kit's
    own "auto: path|command|wait <name>" events. A card ends when the next starts; the last at 30 s or
    the last event of the Auto, whichever is first. Also returns PLAY's log time, or None with no Auto."""
    events = [(t, str(v)) for t, v in d.get('/Events', [])]
    play = [t for t, v in events if re.match(r'PLAY: (RED|BLUE) alliance', v)]
    if not play:
        return [], None
    t0 = play[0]
    starts = []
    for t, v in events:
        m = re.match(r'auto: (path|command|wait) (.*)', v)
        if m and t0 <= t <= t0 + 33:
            starts.append((m.group(1), m.group(2).strip(), t))
    if not starts:
        return [], t0
    last = max([t for t, v in events if t0 <= t <= t0 + 33] + [starts[-1][2]])
    out = []
    for i, (kind, name, t) in enumerate(starts):
        end = starts[i + 1][2] if i + 1 < len(starts) else min(max(last, t), t0 + 30)
        out.append((kind, name, t - t0, end - t0))
    return out, t0


HIVE_EVENT_RE = re.compile(r'HIVE \((RED|BLUE)\): (\w+)')


def tips_after_auto(d):
    """What the camera saw of our HIVE around an Auto, from the "HIVE (RED|BLUE): <state>" events, seconds
    from PLAY: (last settled look in the Auto, its state), (first settled look in a TeleOp that carried on
    this match log, its state), whether the feed gate opened in that TeleOp before that look, and a verdict.

    A TIP that lands after the Auto has driven off (R-Solo's second, which falls after the robot leaves for
    its park, Dustin 2 Dec 2026) is never in the Auto's own looks; only a later look can show it. With no
    later look the verdict says so rather than reading the Auto's last LEFT_CELL_UP as no TIP."""
    events = [(t, str(v)) for t, v in d.get('/Events', [])]
    play = [(t, m.group(1)) for t, v in events for m in [re.match(r'PLAY: (RED|BLUE) alliance', v)] if m]
    if not play:
        return None
    t0, alliance = play[0]
    stopped = [t for t, v in events if t > t0 and v.startswith('OpMode stopped')]
    auto_end = stopped[0] if stopped else t0 + 30.0
    looks = [(t, m.group(2)) for t, v in events for m in [HIVE_EVENT_RE.match(v)]
             if m and m.group(1) == alliance and m.group(2) in ('RIGHT_CELL_UP', 'LEFT_CELL_UP')]
    in_auto = [(t, s) for t, s in looks if t0 <= t <= auto_end]
    teleop = [t for t, v in events if t > auto_end and v.startswith('OpMode init:') and 'continues match' in v]
    after = [(t, s) for t, s in looks if teleop and t > teleop[0]]
    last = (in_auto[-1][0] - t0, in_auto[-1][1]) if in_auto else None
    first = (after[0][0] - t0, after[0][1]) if after else None
    fed_first = False
    if first:
        fed_first = any(v and teleop[0] < t < after[0][0] for t, v in d.get('/FeedGate/Feeding', []))
    if not last:
        verdict = 'HIVE never seen settled in the Auto'
    elif last[1] == 'RIGHT_CELL_UP':
        verdict = 'no TIP seen in the Auto'
    elif not teleop or not first:
        verdict = 'TIP 1 seen; no TeleOp look, TIP 2 unknown'
    elif first[1] == 'LEFT_CELL_UP':
        verdict = 'TIP 1 seen; LEFT still up at the first TeleOp look: no TIP 2'
    elif fed_first:
        verdict = 'TIP 1 seen; LEFT down at the first TeleOp look, but the TeleOp fed first: TIP 2 unknown'
    else:
        verdict = 'TIP 1 seen; LEFT down at the first TeleOp look: TIP 2 between %.1f s and %.1f s' % (last[0], first[0])
    return {'alliance': alliance, 'last_auto': last, 'first_teleop': first, 'teleop_fed_first': fed_first,
            'verdict': verdict}


def tips(paths):
    """One line per log: the Auto's last look at our HIVE, the first TeleOp look, and the verdict."""
    two = known = 0
    for path in paths:
        r = tips_after_auto(read(path))
        name = path.split('/')[-1][:40]
        if r is None:
            print('%-40s no PLAY' % name)
            continue
        look = lambda x: '%5.1f s %-13s' % x if x else '%21s' % '-'
        print('%-40s %-4s auto %s teleop %s %s' % (name, r['alliance'], look(r['last_auto']), look(r['first_teleop']),
                                                   r['verdict']))
        if 'TIP 2 between' in r['verdict'] or 'no TIP 2' in r['verdict']:
            known += 1
            two += 'TIP 2 between' in r['verdict']
    print('TIP 2 seen in %d of the %d logs with a TeleOp look after the Auto' % (two, known))


def steps(paths):
    """The same table for every Auto, one row per card, so two Autos' logs compare step for step:

      start, s    seconds from PLAY to the card's start, and the card's length (to the next card's start)
      lane        /Lane/Count at the card's start -> at its end (pieces held; newer logs only)
      gate        LaunchAll only: seconds from the card's start to the feed gate opening (the spin-up
                  and settle wait)
      last ball   LaunchAll only: seconds from the gate opening to the last ball, by the wheels' dips
                  (wheel_dips); '-' for a volley from a standstill, whose dips hide in the spin-up
      balls       LaunchAll only: balls by the wheels' dips, then the shot counter's number
      note        a wait: what ended it; a pick: how the push ended

    Then one block per log of the numbers to compare between Autos: each pick's time and what it
    brought (the balls the next volley fired, by dips: the lane count is shown too, but it has read 4
    through a volley that fired four, so it is not the measure), each volley's length, its gate wait
    and its gate-to-last-ball, and each drive's seconds by name."""
    for path in paths:
        d = read(path)
        cards, t0 = _auto_steps(d)
        md = lambda k: (d.get('/RealMetadata/' + k) or [(0, '?')])[0][1]
        print('=' * 100)
        print('%s | %s | %s | build %s' % (path.split('/')[-1], md('OpMode'), md('RobotConfig'), md('Build')))
        if not cards:
            print('  no Autonomous cards in this log')
            continue
        events = [(t - t0, str(v)) for t, v in d.get('/Events', [])]
        lane = [(t - t0, v) for t, v in d.get('/Lane/Count', [])]
        gate = [(t - t0, v) for t, v in d.get('/FeedGate/Feeding', [])]
        left, right = d.get('/Launcher/LeftTicksPerSecond', []), d.get('/Launcher/RightTicksPerSecond', [])
        target, shots = d.get('/Launcher/TargetTicksPerSecond', []), d.get('/Launcher/Shots', [])
        print('  %6s %5s  %-8s %-38s %-6s %5s %9s %-7s %s' % ('start', 's', 'kind', 'card', 'lane', 'gate', 'last ball', 'balls', 'note'))
        picks_, volleys_, drives = [], [], []
        n_launch = 0
        for kind, name, a, b in cards:
            l0, l1 = at(lane, a), at(lane, b)
            lane_s = '-' if l0 is None else '%d->%d' % (l0, l1 if l1 is not None else l0)
            gate_s = ball_s = balls_s = ''
            note = ''
            if kind == 'command' and name.startswith('LaunchAll'):
                n_launch += 1
                opened = [t for t, v in gate if v and a - 0.05 <= t <= b + 0.05]
                g = opened[0] if opened else None
                tgt = at(target, t0 + a + 1.0) or at(target, t0 + a)
                speeds = [(ta, (x + y) / 2) for (ta, x), (tb, y) in zip(left, right) if t0 + a - 0.45 <= ta <= t0 + b + 0.1]
                counted = (at(shots, t0 + b) or 0) - (at(shots, t0 + a) or 0)
                dips = [] if n_launch == 1 or not tgt or not speeds else [t - t0 for t in wheel_dips(speeds, tgt) if a - 0.05 <= t - t0 <= b + 0.1]
                gate_s = '-' if g is None else '%.2f' % (g - a)
                ball_s = '-' if g is None or not dips else '%.2f' % (dips[-1] - g)
                balls_s = ('?' if n_launch == 1 else str(len(dips))) + '/%.0f' % counted
                volleys_.append((a, b - a, None if g is None else g - a, None if g is None or not dips else dips[-1] - g,
                                 None if n_launch == 1 else len(dips), counted))
            elif kind == 'command' and (name.startswith('PickFlower') or name.startswith('GardenGather')):
                ends = [v for t, v in events if a <= t <= b + 0.05 and ('then DWELL' in v or 'stopped in' in v)]
                m = re.search(r'\((.*?)\)', ends[0]) if ends else None
                note = m.group(1) if m else ''
                picks_.append((name, a, b - a, l0, l1))
            elif kind == 'wait':
                done = [v for t, v in events if a <= t <= b + 0.05 and v.startswith('auto: ' + name + ':')]
                note = done[-1].split(':', 2)[2].strip() if done else ''
            elif kind == 'path':
                if (kind, name, a, b) == cards[-1]:
                    note = 'the last card: its end is not logged, so this runs to 30 s'
                else:
                    drives.append((name, b - a))
            print('  %6.1f %5.2f  %-8s %-38s %-6s %5s %9s %-7s %s' % (a, b - a, kind, name[:38], lane_s, gate_s, ball_s, balls_s, note[:60]))
        print('  -- to compare between Autos --')
        for name, a, s, l0, l1 in picks_:
            nxt = [v for v in volleys_ if v[0] > a]
            fired = '-' if not nxt else '?' if nxt[0][4] is None else '%d' % nxt[0][4]
            print('  pick    %-14s at %5.1f s: %.2f s; the next volley fired %s; lane count %s' % (
                name, a, s, fired, '-' if l0 is None else '%d->%d' % (l0, l1 if l1 is not None else l0)))
        for a, s, g, lb, n, c in volleys_:
            print('  volley  at %5.1f s: %.2f s whole card; gate wait %s; gate to last ball %s; balls %s by dips, %.0f counted' % (
                a, s, '-' if g is None else '%.2f s' % g, '-' if lb is None else '%.2f s' % lb, '?' if n is None else n, c))
        for name, s in drives:
            print('  drive   %-40s %.2f s' % (name[:40], s))


def _text_lines(path):
    with (gzip.open(path, 'rt', encoding='utf-8', errors='replace') if path.endswith('.gz')
          else open(path, encoding='utf-8', errors='replace')) as f:
        for line in f:
            yield line.rstrip('\r\n')


def _duration_s(text):
    if text == '0':
        return 0.0
    m = DUR_RE.match(text)
    if not m:
        return None
    d, h, mi, s, ms = (int(g) if g else 0 for g in m.groups())
    return d * 86400 + h * 3600 + mi * 60 + s + ms / 1000.0


def ds_log_samples(path):
    """[(datetime, percent, plugged)] from a Driver Station log; the year is the file name's."""
    m = DS_FILE_RE.search(path.split('/')[-1])
    year = int(m.group(1)) if m else datetime.date.today().year
    out = []
    for line in _text_lines(path):
        mm = DS_LINE_RE.match(line)
        if mm:
            mo, dd, hh, mi, ss, ms, pct, chg = mm.groups()
            t = datetime.datetime(year, int(mo), int(dd), int(hh), int(mi), int(ss), int(ms) * 1000)
            out.append((t, int(pct), chg == 'true'))
    return out


def battery_history_samples(path):
    """[(datetime, percent, plugged)] from the pull's snapshots: "dumpsys battery" (the level at the
    pull, at the time in the snapshot's header) and "dumpsys batterystats --history".

    Each record's time is an offset from the snapshot's first record; a TIME: or RESET:TIME: record
    says what the wall clock was at its offset, so a record's wall time is the latest such clock
    plus the offset since it. Records before the first clock, or after a START (a reboot) until the
    next clock, have no wall time and are skipped. plugged is None until the history says."""
    out = []
    ref = None          # (offset s, datetime) of the latest TIME record in this snapshot
    plug = None
    pulled, powered = None, False   # the snapshot's own time, for "dumpsys battery" (level now)
    for line in _text_lines(path):
        if line.startswith(SNAPSHOT_HEADER):
            ref, plug, powered = None, None, False
            hm = re.match(r'=== (\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)', line)
            pulled = datetime.datetime.strptime(hm.group(1), '%Y-%m-%d %H:%M:%S') if hm else None
            continue
        if pulled is not None:
            pm = re.match(r'\s+(?:AC|USB|Wireless|Dock) powered: (true|false)\s*$', line)
            if pm:
                powered = powered or pm.group(1) == 'true'
                continue
            lm = re.match(r'\s+level: (\d+)\s*$', line)
            if lm:
                out.append((pulled, int(lm.group(1)), powered))
                pulled = None
                continue
        m = HIST_RE.match(line)
        if not m:
            continue
        off = _duration_s(m.group(1))
        rest = m.group(2).strip()
        if off is None:
            continue
        if rest.startswith('RESET:TIME:') or rest.startswith('TIME:'):
            stamp = rest.split('TIME:', 1)[1].strip().split()[0]
            try:
                ref = (off, datetime.datetime.strptime(stamp, '%Y-%m-%d-%H-%M-%S'))
            except ValueError:
                ref = None
            if rest.startswith('RESET'):
                plug = None
            continue
        if rest.startswith('START') or rest.startswith('SHUTDOWN'):
            ref = None
            continue
        lm = re.match(r'(\d{3})\b', rest)
        if not lm:
            continue
        pm = re.search(r'\bplug=(\w+)', rest)
        if pm:
            plug = pm.group(1) != 'none'
        if ref is not None:
            out.append((ref[1] + datetime.timedelta(seconds=off - ref[0]), int(lm.group(1)), plug))
    return out


def _match_window(path, d):
    """(start, end) wall times of a match log: MatchId (or the file name) plus its last sample."""
    mid = (d.get('/RealMetadata/MatchId') or [(0, '')])[0][1]
    mm = re.search(r'(\d{4}-\d\d-\d\d_\d\d-\d\d-\d\d)', str(mid)) or re.search(
        r'(\d{4}-\d\d-\d\d_\d\d-\d\d-\d\d)', path.split('/')[-1])
    if not mm:
        return None
    start = datetime.datetime.strptime(mm.group(1), '%Y-%m-%d_%H-%M-%S')
    last = max((s[-1][0] for s in d.values() if s), default=0.0)
    return start, start + datetime.timedelta(seconds=last)


def _plug(p):
    return '?' if p is None else ('yes' if p else 'no')


def dsbattery(paths):
    """Each Driver Hub's battery through the day (changes only), then one row per match log and
    Driver Hub: the DS battery at the match's start, its lowest and at its end, beside the robot's
    own battery. The match's times are the robot's clock, which the Control Hub takes from the
    Driver Station, so the two line up to within a few seconds."""
    hubs = {}
    logs = []
    for p in sorted(paths):
        name = p.split('/')[-1]
        m = DS_FILE_RE.search(name)
        if m:
            src = 'OS history' if m.group(5) == 'battery' else 'DS log'
            samples = battery_history_samples(p) if m.group(5) == 'battery' else ds_log_samples(p)
            hubs.setdefault(m.group(4), []).extend((t, pct, plug, src) for t, pct, plug in samples)
        elif '.wpilog' in name:
            logs.append(p)
        else:
            print('skipped (neither a Driver Hub file nor a .wpilog): ' + name)
    if not hubs:
        print('No Driver Hub files (*_DriverHub-*.battery.txt / .dslog.txt) given: was a Driver Hub on '
              'USB at the pull?')
    series = {}
    for hub, samples in sorted(hubs.items()):
        # The history wins where both have a sample in the same second; snapshots overlap, so dedupe.
        seen, merged = set(), []
        for t, pct, plug, src in sorted(samples, key=lambda s: (s[0], s[3] != 'OS history')):
            key = (t.replace(microsecond=0), pct)
            if key in seen:
                continue
            seen.add(key)
            merged.append((t, pct, plug, src))
        series[hub] = merged
        print('=' * 78)
        print('Driver Hub %s: %d samples, %s to %s' % (
            hub, len(merged), merged[0][0].strftime('%Y-%m-%d %H:%M') if merged else '-',
            merged[-1][0].strftime('%H:%M') if merged else '-'))
        if merged and all(s[3] == 'DS log' for s in merged):
            print('  (DS log only: it records only below 30 %, so the hub was under 30 % for all of these)')
        print('  %-19s %5s %8s  %s' % ('time', 'DS %', 'plugged', 'from'))
        last = None
        for i, (t, pct, plug, src) in enumerate(merged):
            if last is not None and (pct, plug) == last and i != len(merged) - 1:
                continue
            last = (pct, plug)
            print('  %-19s %5d %8s  %s' % (t.strftime('%Y-%m-%d %H:%M:%S'), pct, _plug(plug), src))
    if not logs:
        return
    print()
    print('%-40s %8s %8s  %-14s %-26s %s' % ('match log', 'start', 'end', 'Driver Hub', 'DS % start / low / end',
                                           'robot V init / low'))
    for p in logs:
        d = read(p)
        win = _match_window(p, d)
        name = p.split('/')[-1][:40]
        volts = [x for _, x in d.get('/Robot/BatteryVolts', []) if isinstance(x, (int, float))]
        robot = '%s / %s' % ((d.get('/RealMetadata/BatteryAtInit') or [(0, '?')])[0][1],
                             '%.2f V' % min(volts) if volts else '?')
        if win is None:
            print('%-40s %8s %8s  %s' % (name, '?', '?', 'no match time in the log or its name'))
            continue
        a, b = win
        if not series:
            print('%-40s %8s %8s  %-14s %-26s %s' % (name, a.strftime('%H:%M:%S'), b.strftime('%H:%M:%S'),
                                                   '-', '-', robot))
        for hub, merged in sorted(series.items()):
            before = [s for s in merged if s[0] <= a]
            inside = [s for s in merged if a <= s[0] <= b]
            start = before[-1] if before else None
            end_s = ([s for s in merged if s[0] <= b] or [None])[-1]
            if start is None and not inside:
                ds = 'no sample yet'
            else:
                lows = [s[1] for s in inside] + ([start[1]] if start else [])
                ds = '%s / %d / %s' % ('?' if start is None else start[1], min(lows),
                                       '?' if end_s is None else end_s[1])
                if start is not None and (a - start[0]).total_seconds() > 1800:
                    ds += ' (start: %d min old)' % ((a - start[0]).total_seconds() // 60)
            print('%-40s %8s %8s  %-14s %-26s %s' % (name, a.strftime('%H:%M:%S'), b.strftime('%H:%M:%S'),
                                                   hub[:14], ds, robot))

def turret_bursts(data, settle_s=0.25):
    """Per-command movement from recorded absolute angles; never assume the angle is a delta.

    A settled sample needs 250 ms of recorded OFF time without a new burst or zero reference.
    SDK signal/enable values describe software commands, not an oscilloscope measurement.
    """
    prefix = '/TurretBurst/'
    def value(key, t, default=None):
        v = at(data.get(prefix + key, []), t)
        return default if v is None else v

    power = data.get(prefix + 'Power', [])
    angle = data.get(prefix + 'AngleDeg', [])
    if not power or not angle:
        return []
    segments, active = [], None
    previous = 0
    for t, p in power:
        direction = 1 if p > 0 else -1 if p < 0 else 0
        if active is not None and direction != previous:
            segments.append((active[0], t, active[1], True))
            active = None
        if direction and active is None:
            active = (t, direction)
        previous = direction
    if active is not None:
        segments.append((active[0], power[-1][0], active[1], False))
    angle_times = [t for t, _ in angle]
    rows = []
    for i, (start, end, direction, ended) in enumerate(segments):
        before = value('AngleDeg', start, float('nan'))
        after = value('AngleDeg', end, float('nan'))
        zero = value('ZeroCounts', start)
        same_zero = zero == value('ZeroCounts', end)
        manual = value('ManualSingleBurst', start, 0) and not value('Holding', start, 0)
        configured = value('ManualBurstMs', start, float('nan')) if manual else (
            value('HoldBurstMs', start, value('BurstOnMs', start, float('nan')))
            if value('Holding', start, 0) else value('BurstOnMs', start, float('nan')))
        next_start = segments[i + 1][0] if i + 1 < len(segments) else float('inf')
        settle_index = bisect.bisect_left(angle_times, end + settle_s)
        settled_at = angle_times[settle_index] if settle_index < len(angle) else float('inf')
        settled = (ended and next_start > settled_at and same_zero
                   and value('ZeroCounts', settled_at) == zero)
        settled_angle = angle[settle_index][1] if settled else float('nan')
        if not ended:
            reason = 'incomplete'
        elif value('Circle', end, 0):
            reason = 'cancel'
        elif value('R2', end, 0) <= 0.5 or (not value('Holding', end, 0)
                and not value('L1', end, 0) and not value('R1', end, 0)):
            reason = 'released'
        elif value('RawRequest', end, 0) and not value('AllowedRequest', end, 0):
            reason = 'blocked'
        else:
            reason = 'ended'
        rows.append(dict(start_s=start, configured_ms=configured,
                         on_ms=value('LastOnMs', end, (end - start) * 1000) if ended else (end-start)*1000,
                         pulse_us=value('PulseUs', start, 0),
                         pwm_enabled=value('PwmEnabledSdk', start, 0),
                         before_deg=before, after_deg=after,
                         drive_delta_deg=after-before if same_zero else float('nan'),
                         settled_delta_deg=settled_angle-before, settled=settled,
                         reason=reason, zero_changed=not same_zero,
                         battery_v=value('BatteryVolts', start, float('nan'))))
    return rows


def turret(paths):
    for path in paths:
        data = read(path)
        print(path)
        for k in ('Build', 'BenchVersion', 'RobotConfig'):
            values = data.get('/RealMetadata/' + k, [])
            if values:
                print('  %s: %s' % (k, values[-1][1]))
        rows = turret_bursts(data)
        if not rows:
            print('  No recorded turret drive commands. Check /TurretBurst/R2, L1, R1, Zeroed, RawRequest and AllowedRequest.')
            continue
        print('  SDK commands/readback only; settled = 250 ms recorded OFF, not proof of rest.')
        print('  #   start  set/ms   on/ms signal PWM   before -> after    drive-delta settle-delta  volts  end')
        for i, r in enumerate(rows, 1):
            print('%3d %7.2f %7.1f %7.1f %6.0f %3.0f %8.3f -> %8.3f %11.3f %12.3f %6.2f  %s%s' %
                  (i, r['start_s'], r['configured_ms'], r['on_ms'], r['pulse_us'], r['pwm_enabled'],
                   r['before_deg'], r['after_deg'], r['drive_delta_deg'], r['settled_delta_deg'],
                   r['battery_v'], r['reason'], ' ZERO CHANGED' if r['zero_changed'] else ''))
        print()


def hold_stats(data, still_rad_s=0.05, near_deg=15.0):
    """The turret holding with the robot still (|turn| under still_rad_s, |error| under near_deg).

    Returns None with under a second of it, else: seconds, rms error (deg), the share of loops
    outside the hold tolerance, power reversals per second (the hunt), and the stops: each time the
    power cuts to 0 inside the tolerance, (how far past the target it coasted, deg; whether it
    coasted right through the band, so the next drive was the other way).
    """
    ang, err, pw, hold = (data.get('/Turret/' + k, []) for k in ('AngleDeg', 'ErrorDeg', 'Power', 'Holding'))
    turn = data.get('/Drive/OdometryTurnRadPerSec', [])
    tol = data.get('/RealMetadata/Tunable/TurretSubsystem.holdToleranceDeg', [])
    tol = float(tol[0][1]) if tol else 2.0
    n = min(len(ang), len(err), len(pw), len(hold))
    still, seconds, reversals, last_sign, last_t, ti = [], 0.0, 0, 0, None, 0
    coasts, coast = [], None
    for i in range(n):
        t, e, p = err[i][0], err[i][1], pw[i][1]
        while ti + 1 < len(turn) and turn[ti + 1][0] <= t:
            ti += 1
        turning = abs(turn[ti][1]) >= still_rad_s if turn else False
        if not hold[i][1] or e != e or turning or abs(e) >= near_deg:
            last_t, coast = None, None
            continue
        still.append(e)
        if last_t is not None:
            seconds += t - last_t
        last_t = t
        sign = (p > 0) - (p < 0)
        if sign and last_sign and sign != last_sign:
            reversals += 1
        if sign:
            if coast is not None:
                coasts.append((coast[1], sign != coast[0]))
                coast = None
            last_sign = sign
        elif last_sign:
            # Power cut: the error had the sign of the last drive; past the target it flips.
            if coast is None:
                coast = [last_sign, 0.0]
            if e * coast[0] < 0:
                coast[1] = max(coast[1], abs(e))
    if seconds < 1.0:
        return None
    return {
        'seconds': seconds,
        'rms_deg': math.sqrt(sum(e * e for e in still) / len(still)),
        'outside_share': sum(1 for e in still if abs(e) > tol) / len(still),
        'reversals_per_s': reversals / seconds,
        'coasts_deg': coasts,
        'tolerance_deg': tol,
    }


def hold(paths):
    print('turret hold, robot still: rms error, loops outside the tolerance, reversals/s (the hunt),')
    print('and its stops: how far it coasts past the target once its power cuts (median), and the share of')
    print('stops that coast right through the tolerance band, so the next drive is back the other way')
    total = {'seconds': 0.0, 'rev': 0.0, 'coasts': []}
    for path in paths:
        data = read(path)
        h = hold_stats(data)
        if h is None:
            continue
        k = lambda name: (data.get('/RealMetadata/Tunable/TurretSubsystem.' + name) or [(0, '?')])[0][1]
        c = h['coasts_deg']
        past = sorted(x for x, _ in c)
        med = past[len(past) // 2] if c else 0.0
        through = sum(1 for _, r in c if r) / len(c) if c else 0.0
        print('%-46s %5.0f s  rms %4.1f°  out %3.0f%%  rev/s %4.2f  coast %4.1f°  through %3.0f%% of %3d  kP %s kD %s min %s tol %s' %
              (path.split('/')[-1][:46], h['seconds'], h['rms_deg'], 100 * h['outside_share'],
               h['reversals_per_s'], med, 100 * through, len(c), k('kP'), k('kD'), k('minPower'), k('holdToleranceDeg')))
        total['seconds'] += h['seconds']
        total['rev'] += h['reversals_per_s'] * h['seconds']
        total['coasts'] += c
    if total['seconds']:
        c = total['coasts']
        past = sorted(x for x, _ in c)
        print('all: %.0f s still, %.2f reversals/s, median coast %.1f°, %d stops, %.0f%% through the band' %
              (total['seconds'], total['rev'] / total['seconds'], past[len(past) // 2] if c else 0.0,
               len(c), 100 * sum(1 for _, r in c if r) / len(c) if c else 0.0))


def _leg_to(card):
    """The spot a path card drives to, from its name ("BACKWARD to LEFT_AUTO_HIVE" -> LEFT_AUTO_HIVE), or None."""
    m = re.search(r'\bto (\S+)\s*$', card)
    return m.group(1) if m else None


def leg_rows(d):
    """One row per path card of a log's Autonomous, the last (which runs to 30 s) left out: the spot it
    left from (the previous path's end, 'start' for the first), the spot it drove to, its seconds, its
    peak speed (in/s), its peak turn rate (deg/s), the heading it turned through (deg) and the steady
    battery meanwhile (V). A leg is the trip between two spots, whatever Auto drove it."""
    cards, t0 = _auto_steps(d)
    paths = [c for c in cards if c[0] == 'path']
    if not paths:
        return []
    speed =[(t - t0, v) for t, v in d.get('/Drive/OdometrySpeedInPerSec', []) if v == v]
    turn = [(t - t0, abs(math.degrees(v))) for t, v in d.get('/Drive/OdometryTurnRadPerSec', []) if v == v]
    heading = [(t - t0, v) for t, v in d.get('/Odometry/PedroInches/HeadingDeg', [])]
    battery = [(t - t0, v) for t, v in d.get('/Robot/BatteryVoltsSteady', [])]
    rows, came_from = [], 'start'
    for kind, name, a, b in paths:
        to = _leg_to(name) or name
        if (kind, name, a, b) != cards[-1]:
            during = lambda series: [v for t, v in series if a <= t <= b]
            hs = during(heading)
            turned = sum(abs((y - x + 180) % 360 - 180) for x, y in zip(hs, hs[1:])) if len(hs) > 1 else float('nan')
            volts = during(battery)
            rows.append(dict(came_from=came_from, to=to, card=name, s=b - a,
                             peak_in_s=max(during(speed), default=float('nan')),
                             peak_deg_s=max(during(turn), default=float('nan')),
                             turned_deg=turned,
                             volts=sum(volts) / len(volts) if volts else float('nan')))
        came_from = to
    return rows


def legs(paths):
    """Every Auto drive between two spots across the logs given, grouped by Auto as saved and by trip
    (from -> to): how many, the seconds (median, fastest, slowest), the median peak speed, turn rate,
    heading turned and steady battery. Grouping by the saved Auto keeps one trip drawn two ways apart
    (R-Solo's WALL FLOWER leg turned 270 degrees the long way until 19 Nov and 88 degrees after).
    The leg library's times come from here (from 22 Nov 2026)."""
    by = {}
    for path in paths:
        try:
            d = read(path)
        except (OSError, ValueError, EOFError):
            continue
        # Grouped by the Auto as saved too ("R-Solo 11-19|10:35PM"): one trip drawn two ways is two legs.
        auto = str((d.get('/RealMetadata/OpMode') or [(0, '?')])[0][1])
        for r in leg_rows(d):
            by.setdefault((auto, r['came_from'], r['to']), []).append(r)
    print('%-24s %-22s %-22s %3s  %6s %6s %6s  %5s %6s %6s %5s' % (
        'auto', 'from', 'to', 'n', 'median', 'best', 'worst', 'in/s', 'deg/s', 'turned', 'volts'))
    med = lambda xs: sorted(xs)[len(xs) // 2] if xs else float('nan')
    for (auto, a, b), rs in sorted(by.items(), key=lambda kv: (kv[0][0], -len(kv[1]), kv[0])):
        ss = [r['s'] for r in rs]
        print('%-24s %-22s %-22s %3d  %6.2f %6.2f %6.2f  %5.0f %6.0f %6.0f %5.1f' % (
            auto[:24], a[:22], b[:22], len(rs), med(ss), min(ss), max(ss), med([r['peak_in_s'] for r in rs]),
            med([r['peak_deg_s'] for r in rs]), med([r['turned_deg'] for r in rs]), med([r['volts'] for r in rs])))


# The TeleOp cycle budget for 5.4 TIPs a match (Fruitport, 21 Nov 2026; doc/drive-team-cycle-playbook.md):
# seconds per volley for each phase, and the pieces a volley should carry.
CYCLE_BUDGET = [('drive to pieces', 2.0), ('pick up', 2.6), ('drive loaded', 2.0), ('spin-up and aim', 0.4),
                ('feed', 1.3)]
CYCLE_BUDGET_S = 9.3
CYCLE_BUDGET_PIECES = 4
_PIECE_IN = re.compile(r'lane: (.* in, \d+ in the lane|a piece arrived)')


def _windows(series, a, b):
    """[(start, end)] of the stretches a boolean series is true between a and b."""
    out, start = [], None
    for ts, v in series:
        if ts < a:
            if v and start is None:
                start = a
            elif not v:
                start = None
            continue
        if ts > b:
            break
        if v and start is None:
            start = ts
        if not v and start is not None:
            out.append((start, ts))
            start = None
    if start is not None:
        out.append((start, b))
    return out


def _still_s(speeds, a, b, below=3.0):
    """Seconds between a and b with the robot under `below` in/s, from a sampled speed."""
    total, prev = 0.0, None
    for ts, v in speeds:
        if ts > b:
            break
        if prev is not None and ts > a:
            t0 = max(prev[0], a)
            if isinstance(prev[1], (int, float)) and abs(prev[1]) < below and ts - t0 < 0.5:
                total += ts - t0
        prev = (ts, v)
    return total


def cycle_rows(gate, shots, pieces_in, presses, speeds, a, b, merge_s=1.0):
    """The TeleOp volleys between a and b, one dict each, from the feed gate's open windows (merged when
    one opens within merge_s of the last closing: a press let go and pressed again), the launcher's
    shot count, the times a piece entered the lane, the driver's fire presses and the robot's speed.
    A cycle runs from the end of one feed to the end of the next (the first from a, TeleOp's PLAY).
    A gate window that fired nothing is not a volley; it is counted on the next one as an empty feed.

    Phases, as the cycle budget defines them: drive to pieces, until the first piece enters the lane;
    pick up, first piece to last; drive loaded, last piece to the fire press; spin-up and aim, the press
    to the gate opening; feed, while the gate is open. Standing still (under 3 in/s) is counted inside
    the first three phases and also on its own."""
    wins = []
    for w in _windows(gate, a, b):
        if wins and w[0] - wins[-1][1] < merge_s:
            wins[-1] = (wins[-1][0], w[1])
        else:
            wins.append(w)
    rows, prev_end, empty = [], a, 0
    for ga, gb in wins:
        n = int((at(shots, gb + 0.4) or 0) - (at(shots, ga) or 0))
        if n <= 0:
            empty += 1
            continue
        ins = [t for t in pieces_in if prev_end <= t <= ga]
        ps = [t for t in presses if prev_end <= t <= ga]
        # The press that started this volley: the first one after the last piece came in. One made
        # before that (Circle at an empty lane, then a pickup) is an early press, counted, not a start:
        # timing spin-up from it would put the pickup in "spin-up and aim" (19429 at Fruitport: 2.2 s
        # a volley that way, 0.45 s of it real).
        after = [t for t in ps if not ins or t >= ins[-1]]
        press = after[0] if after else ga
        first_in = ins[0] if ins else press
        last_in = ins[-1] if ins else press
        rows.append({'start': prev_end, 'end': gb, 'shots': n, 'empty_feeds': empty,
                     'drive to pieces': first_in - prev_end, 'pick up': last_in - first_in,
                     'drive loaded': press - last_in, 'spin-up and aim': ga - press, 'feed': gb - ga,
                     'still': _still_s(speeds, prev_end, press), 'pressed': bool(ps),
                     'early_presses': len(ps) - len(after)})
        prev_end, empty = gb, 0
    return rows, prev_end


def _teleop_window(d):
    """(TeleOp's PLAY, its end): the PLAY that a TeleOp logs ("turret at PLAY"), else the last PLAY;
    the end is the match-end stop, else 120 s on for a match log, else the log's last sample."""
    ev = d.get('/Events', [])
    plays = [t for t, e in ev if 'turret at PLAY' in str(e)] or [t for t, e in ev if str(e).startswith('PLAY:')]
    if not plays:
        return None
    a = plays[-1]
    ends = [t for t, e in ev if t > a and str(e).startswith('match end: launching stopped')]
    last = max((s[-1][0] for s in d.values() if s), default=a)
    if ends:
        return a, ends[0] + 1.0
    # A match log runs its Auto first: an earlier PLAY. Its TeleOp is 2:00; a practice drive runs to the end.
    is_match = any(t < a and str(e).startswith('PLAY:') for t, e in ev)
    return a, min(last, a + 121.0) if is_match else last


def cycles(paths):
    total = {k: 0.0 for k, _ in CYCLE_BUDGET}
    total_still = total_cycle = 0.0
    total_shots = total_vol = 0
    for path in paths:
        d = read(path)
        w = _teleop_window(d)
        print('=' * 78)
        print(path.split('/')[-1])
        if w is None:
            print('  no TeleOp PLAY in this log')
            continue
        a, b = w
        ev = d.get('/Events', [])
        pieces_in = [t for t, e in ev if _PIECE_IN.search(str(e))]
        presses = [t for t, e in ev if str(e).startswith('fire (driver')]
        rows, last_end = cycle_rows(d.get('/FeedGate/Feeding', []), d.get('/Launcher/Shots', []), pieces_in,
                                    presses, d.get('/Drive/OdometrySpeedInPerSec', []), a, b)
        print('  TeleOp %.0f s from PLAY; %d volleys, %d pieces' % (b - a, len(rows), sum(r['shots'] for r in rows)))
        print('   #    at  cycle | to pieces  pick up  loaded  spin/aim   feed | still | pieces%s'
              % ('' if all(r['pressed'] for r in rows) else '  (* no fire press: not a driver volley)'))
        for i, r in enumerate(rows, 1):
            cyc = r['end'] - r['start']
            print('  %2d %5.1f %6.1f | %9.1f %8.1f %7.1f %9.1f %6.1f | %5.1f | %d%s%s%s'
                  % (i, r['start'] - a, cyc, r['drive to pieces'], r['pick up'], r['drive loaded'],
                     r['spin-up and aim'], r['feed'], r['still'], r['shots'],
                     '' if r['pressed'] else ' *',
                     ' (+%d empty feed%s)' % (r['empty_feeds'], '' if r['empty_feeds'] == 1 else 's') if r['empty_feeds'] else '',
                     ' (%d early press%s)' % (r['early_presses'], '' if r['early_presses'] == 1 else 'es') if r['early_presses'] else ''))
        if rows:
            n = len(rows)
            print('  mean    %6.1f | %9.1f %8.1f %7.1f %9.1f %6.1f | %5.1f | %.1f'
                  % (sum(r['end'] - r['start'] for r in rows) / n,
                     *[sum(r[k] for r in rows) / n for k, _ in CYCLE_BUDGET],
                     sum(r['still'] for r in rows) / n, sum(r['shots'] for r in rows) / n))
            print('  budget  %6.1f | %9.1f %8.1f %7.1f %9.1f %6.1f | ≤0.5 | %d'
                  % (CYCLE_BUDGET_S, *[v for _, v in CYCLE_BUDGET], CYCLE_BUDGET_PIECES))
            print('  after the last volley: %.1f s' % (b - last_end))
            for k, _ in CYCLE_BUDGET:
                total[k] += sum(r[k] for r in rows)
            total_still += sum(r['still'] for r in rows)
            total_cycle += sum(r['end'] - r['start'] for r in rows)
            total_shots += sum(r['shots'] for r in rows)
            total_vol += n
    if len(paths) > 1 and total_vol:
        print('=' * 78)
        print('all %d logs: %d volleys, %.1f pieces a volley, %.1f s a cycle (budget %.1f s, %d pieces)'
              % (len(paths), total_vol, total_shots / total_vol, total_cycle / total_vol, CYCLE_BUDGET_S,
                 CYCLE_BUDGET_PIECES))
        for k, v in CYCLE_BUDGET:
            print('  %-16s %4.1f s  (budget %.1f)' % (k, total[k] / total_vol, v))
        print('  %-16s %4.1f s  (budget ≤0.5)' % ('standing still', total_still / total_vol))
        print('  seconds per piece %.1f (5.4 TIPs needs 2.3)' % (total_cycle / max(total_shots, 1)))


def practice(paths):
    """Every "practice: pick-up" and "practice: cycle" event line (CycleReadout), seconds from TeleOp's
    PLAY, then the cycles' best and median as the Match page showed them."""
    for path in paths:
        d = read(path)
        w = _teleop_window(d)
        a = w[0] if w else 0.0
        print('=' * 78)
        print(path.split('/')[-1])
        lines = [(t, str(e)) for t, e in d.get('/Events', []) if str(e).startswith('practice: ')]
        if not lines:
            print('  no practice lines (CycleReadout writes them in Basic Drive from this build on)')
            continue
        cyc = []
        for t, e in lines:
            print('  %6.1f  %s' % (t - a, e[len('practice: '):]))
            m = re.match(r'practice: cycle \d+ ([\d.]+) s', e)
            if m:
                cyc.append(float(m.group(1)))
        if cyc:
            print('  %d cycles: best %.1f s, median %.1f s' % (len(cyc), min(cyc), sorted(cyc)[len(cyc) // 2]))


def _edges(series):
    """[(t, value)] at each change of a sampled series, the first sample included."""
    out, last = [], None
    for t, v in series:
        if v != last:
            out.append((t, v))
            last = v
    return out


def gate_arrivals(count, blocked, feeding, after_feed_s=0.5):
    """A gate beam's arrivals and flickers, from /Lane/Count, /Beam/ThroatBlocked and /FeedGate/Feeding.

    An arrival is the beam going blocked with the gate shut, after the lane's entrance sensor counted a
    piece in (a /Lane/Count rise) while slot 1 was empty: (time counted in, time at the gate). Pieces
    counted in while a ball already waits queue behind it and reach the gate only in a feed, so they
    are not timed. A feed, and after_feed_s after it, times nothing (the balls run through the gate).

    A flicker is the beam clear and then blocked again with the gate shut and no piece counted in
    since: a ball sitting at the gate with a hole lined up with the beam, or nudged. (time clear,
    seconds clear). Returns (arrivals, flickers)."""
    ev = [(t, 'count', v) for t, v in _edges(count)] + [(t, 'beam', bool(v)) for t, v in _edges(blocked)] \
        + [(t, 'gate', bool(v)) for t, v in _edges(feeding)]
    ev.sort(key=lambda e: (e[0], {'gate': 0, 'count': 1, 'beam': 2}[e[1]]))
    arrivals, flickers = [], []
    last_count = None
    beam = None
    gate_open = False
    quiet_from = float('-inf')        # arrivals are timed from here on (after a feed)
    pending = None                    # when a piece was counted in with slot 1 empty
    clear_at = None                   # when the beam last went clear with the gate shut
    new_since_clear = False
    for t, kind, v in ev:
        if kind == 'gate':
            gate_open = v
            if v:
                pending, clear_at = None, None
            else:
                quiet_from = t + after_feed_s
            continue
        if kind == 'count':
            if last_count is not None and v > last_count:
                new_since_clear = True
                if not beam and pending is None and not gate_open:
                    pending = t
            last_count = v
            continue
        was, beam = beam, v
        if was is None or gate_open or t < quiet_from:
            if not v:
                clear_at, new_since_clear = None, False
            continue
        if not v:
            clear_at, new_since_clear = t, False
        elif was is False:
            if pending is not None:
                arrivals.append((pending, t))
                pending = None
            elif clear_at is not None and not new_since_clear:
                flickers.append((clear_at, t - clear_at))
            clear_at = None
    return arrivals, flickers


def arrivals(paths):
    """Every piece's trip from the lane's entrance sensor to the gate beam, per log, and the beam's
    flickers with a ball sitting at the gate. Needs the gate beam fitted (/Beam/ThroatBlocked); needs no
    motor encoder. Times are seconds from PLAY (from the log's start without one)."""
    for path in paths:
        d = read(path)
        name = path.split('/')[-1]
        if not d.get('/Beam/ThroatBlocked'):
            print('%s: no /Beam/ThroatBlocked (the beam is not fitted on this run)' % name)
            continue
        t0 = _play(d)
        arr, flick = gate_arrivals(d.get('/Lane/Count', []), d['/Beam/ThroatBlocked'], d.get('/FeedGate/Feeding', []))
        print('%s: %d arrivals at the gate, %d flickers' % (name, len(arr), len(flick)))
        for a, b in arr:
            print('  in %7.2f  at the gate %7.2f  %5.2f s' % (a - t0, b - t0, b - a))
        trips = sorted(b - a for a, b in arr)
        if trips:
            print('  entrance to gate: median %.2f s, best %.2f, worst %.2f' % (trips[len(trips) // 2], trips[0], trips[-1]))
        for a, dur in flick:
            print('  flicker at %7.2f: clear %.2f s with the gate shut and no new piece' % (a - t0, dur))



def _pct(xs, q):
    if not xs:
        return float('nan')
    xs = sorted(xs)
    return xs[min(len(xs) - 1, int(q * (len(xs) - 1) + 0.5))]


def loopcost_rows(d):
    """Per loop kind ('entrance', 'spot 3', 'neither', 'all'): (loops, colour ms median, p90, worst, loop ms median,
    p90). A loop's kind is which colour sensor wrote a reading in that loop's frame: /ColorSensor/Alpha (the entrance)
    or /ColorSensor3/Alpha (spot 3, only with spot3Full on), each written only on a loop that read it. The loop's own
    costs (/Loop/Subsystem/*Ms, RobotOpMode.LoopCosts) and its period (/Robot/LoopMs, the loop timer's last) are
    written into the next frame, so each is counted against the frame before the one it is stamped in."""
    frames = sorted({t for t, _ in d.get('/ColorSensor/Watching', [])} | {t for t, _ in d.get('/Robot/LoopMs', [])})

    def previous(t):
        i = bisect.bisect_left(frames, t) - 1
        return round(frames[i], 4) if i >= 0 else None

    def stamps(key):
        return {round(t, 4) for t, _ in d.get(key, [])}
    entrance, spot3 = stamps('/ColorSensor/Alpha'), stamps('/ColorSensor3/Alpha')
    loop = {previous(t): v for t, v in d.get('/Robot/LoopMs', [])}
    kinds = {'entrance': ([], []), 'spot 3': ([], []), 'neither': ([], []), 'all': ([], [])}
    for t, ms in d.get('/Loop/Subsystem/ColorSensorSubsystemMs', []):
        f = previous(t)
        if f is None:
            continue
        kind = 'spot 3' if f in spot3 else 'entrance' if f in entrance else 'neither'
        for k in (kind, 'all'):
            kinds[k][0].append(ms)
            if f in loop:
                kinds[k][1].append(loop[f])
    rows = {}
    for k, (c, l) in kinds.items():
        rows[k] = (len(c), _pct(c, 0.5), _pct(c, 0.9), max(c) if c else float('nan'), _pct(l, 0.5), _pct(l, 0.9))
    return rows


def loopcost(paths):
    for path in paths:
        d = read(path)
        loops = [v for _, v in d.get('/Robot/LoopMs', [])]
        spot3_on = bool(d.get('/ColorSensor3/Alpha'))
        print('=' * 96)
        print('%s | spot 3 sensor %s' % (path.split('/')[-1], 'ON (spot3Full)' if spot3_on else 'off'))
        if loops:
            print('  loop ms: median %.1f  90th %.1f  99th %.1f  worst %.1f  (%d loops logged)' % (
                _pct(loops, 0.5), _pct(loops, 0.9), _pct(loops, 0.99), max(loops), len(loops)))
        print('  %-9s %6s  %-28s %-18s' % ('read', 'loops', 'colour ms (median/90th/worst)', 'loop ms (median/90th)'))
        for kind, (n, c50, c90, cmax, l50, l90) in loopcost_rows(d).items():
            if n:
                print('  %-9s %6d  %6.2f %6.2f %8.2f          %6.1f %6.1f' % (kind, n, c50, c90, cmax, l50, l90))


FULL_SIGNALS = [  # (column, log key): what each full signal said; a key a log lacks is left out
    ('rule', '/Lane/Full'),               # the full the robot acted on (colorSensor.full())
    ('entrance', '/Lane/EntranceFull'),   # the entrance colour sensor's own (with spot3Full on)
    ('spot 3', '/Lane/Spot3Full'),        # the spot-3 colour sensor's own (spot3Full)
    ('lane beam', '/Beam/LaneBlocked'),   # the lane beam broken (laneFitted)
    ('gate beam', '/Beam/ThroatBlocked'),  # a ball in the throat or gate beam: not empty
    ('intake front', '/Beam/IntakeFrontBlocked'),  # the intake's front beam (intakeFrontFitted)
    ('intake back', '/Beam/IntakeBackBlocked'),    # the intake's back beam (intakeBackFitted)
]
_BENCH = re.compile(r'lane bench: (\d) in: (FULL|not full)')


def fullcheck_rows(d, before_s=0.05):
    """One dict per volley: when the feed gate opened (s), the balls it fired by the wheels' dips (None when the
    wheels were not up to speed and level before it, as for preloads from a standstill), and what each signal in
    FULL_SIGNALS said before_s before the gate opened (1, 0, or absent)."""
    gate = d.get('/FeedGate/Feeding', [])
    if not gate:
        return []
    left, right = d.get('/Launcher/LeftTicksPerSecond', []), d.get('/Launcher/RightTicksPerSecond', [])
    target = d.get('/Launcher/TargetTicksPerSecond', [])
    wins = []
    for w in _windows(gate, gate[0][0], gate[-1][0]):
        if wins and w[0] - wins[-1][1] < 1.0:
            wins[-1] = (wins[-1][0], w[1])
        else:
            wins.append(w)
    rows = []
    for ga, gb in wins:
        tgt = at(target, ga)
        speeds = [(ta, (a + b) / 2) for (ta, a), (tb, b) in zip(left, right) if ga - 0.45 <= ta <= gb + 0.5]
        fired = None
        if tgt and speeds:
            level = [x for tt, x in speeds if ga - 0.40 <= tt <= ga - 0.05]
            if level and sorted(level)[len(level) // 2] >= tgt * 0.988:
                fired = len([t for t in wheel_dips(speeds, tgt) if ga - 0.05 <= t <= gb + 0.5])
        said = {}
        for name, key in FULL_SIGNALS:
            if d.get(key):
                v = at(d[key], ga - before_s)
                if v is not None:
                    said[name] = 1 if v else 0
        rows.append({'t': ga, 'fired': fired, 'said': said})
    return rows


def bench_counts(d):
    """Bench: Lane Full's own records in a log: [(balls in, the rule said FULL)]."""
    out = []
    for _, e in d.get('/Events', []):
        m = _BENCH.search(str(e))
        if m:
            out.append((int(m.group(1)), m.group(2) == 'FULL'))
    return out


def fullcheck(paths):
    tally = {}   # signal -> [full said at 4, volleys at 4, full said at 1-3, volleys at 1-3]
    bench = {}   # balls in -> [FULL said, samples]
    for path in paths:
        d = read(path)
        rows = fullcheck_rows(d)
        counts = bench_counts(d)
        if not rows and not counts:
            continue
        print('=' * 96)
        print(path.split('/')[-1])
        for r in rows:
            if r['fired'] is None or r['fired'] == 0:
                continue
            words = '  '.join('%s %s' % (k, 'FULL' if v else '-') for k, v in r['said'].items())
            print('  %7.1f s  fired %d   %s' % (r['t'], r['fired'], words))
            for k, v in r['said'].items():
                t = tally.setdefault(k, [0, 0, 0, 0])
                if r['fired'] >= 4:
                    t[0] += v
                    t[1] += 1
                else:
                    t[2] += v
                    t[3] += 1
        for n, full in counts:
            b = bench.setdefault(n, [0, 0])
            b[0] += full
            b[1] += 1
    print('=' * 96)
    print('Volleys, every log: right means FULL before a volley of 4, and not FULL before one of 1 to 3.')
    print('  %-10s %-22s %-22s %s' % ('signal', 'FULL before 4 fired', 'FULL before 1-3 fired', 'right'))
    for k, (f4, n4, f13, n13) in tally.items():
        right = f4 + (n13 - f13)
        print('  %-10s %4d of %-15d %4d of %-15d %d of %d' % (k, f4, n4, f13, n13, right, n4 + n13))
    if bench:
        print('Bench: Lane Full (balls in, as the person said): the rule FULL at 4 and never under is right.')
        for n in sorted(bench):
            f, m = bench[n]
            print('  %d in: FULL %d of %d' % (n, f, m))

def main(argv):
    if len(argv) < 3:
        print(__doc__)
        return 1
    cmd, path = argv[1], argv[2]
    if cmd == 'summary':
        for p in argv[2:]:
            summary(p)
    elif cmd == 'keys':
        for k, v in sorted(read(path).items()):
            print('%6d  %s' % (len(v), k))
    elif cmd == 'picks':
        picks(argv[2:])
    elif cmd == 'launcher':
        launcher(argv[2:])
    elif cmd == 'volleys':
        volleys(argv[2:])
    elif cmd == 'steps':
        steps(argv[2:])
    elif cmd == 'legs':
        legs(argv[2:])
    elif cmd == 'cells':
        cells(argv[2:])
    elif cmd == 'cycles':
        cycles(argv[2:])
    elif cmd == 'practice':
        practice(argv[2:])
    elif cmd == 'rising':
        rising(argv[2:])
    elif cmd == 'creep':
        creep(argv[2:])
    elif cmd == 'dsbattery':
        dsbattery(argv[2:])
    elif cmd == 'turret':
        turret(argv[2:])
    elif cmd == 'hold':
        hold(argv[2:])
    elif cmd == 'arrivals':
        arrivals(argv[2:])
    elif cmd == 'loopcost':
        loopcost(argv[2:])
    elif cmd == 'fullcheck':
        fullcheck(argv[2:])
    elif cmd == 'tips':
        tips(argv[2:])
    elif cmd == 'series':
        d = read(path)
        for k in argv[3:]:
            for ts, v in d.get(k, []):
                print('%9.3f  %s  %s' % (ts, k, v))
    else:
        print(__doc__)
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
