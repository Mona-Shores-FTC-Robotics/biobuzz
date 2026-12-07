# Robot to-do: everything waiting on the real robot

**This is the only list of what waits on the robot.** A finished item comes off this list (delete
the line in a PR) and its result goes to the issue or PR in its source link, not here. A PR that
needs a robot check adds a line here, in the group with the same setup, instead of writing a new
session doc. Long procedures stay in their session doc or PR; this list links to them.

Trimmed 6 Dec 2026 for the State Championship (10–12 Dec): the plan is first, and everything under it
is still open. The November work order is gone (git has it); its open items that matter are under
"Carried over from the November lists" at the end. Launch tests are recorded in the LAUNCHING DATA sheet
(Tests, Shots and Key tabs: one Test # per setup, one row per volley).

## States plan (6 Dec 2026, mentor): what is left, in order

Take a line off when its section is done. Every launch test goes in LAUNCHING DATA as its own Test #.

**Launch setup, final for States (mentor, 7 Dec 2026):** hood K, V3 launch guides, no leaves, feed 2600, on both robots.
The speed table and the NECTAR boost are one set for both robots, measured on 20245's K (rows 35/40/46/53/60 in,
+65 robot offset, held past 60 in; boost +100/+80/+70/+50/+20 at 35/40/45/53/60 in, automatic while our NECTAR is in the
lane and on the operator's Cross). 19429 starts from it on its own K hood; a robot that shoots differently gets a
`RobotDifferences` line, not new shared rows. Every launch test goes in LAUNCHING DATA as its own Test #.

**A. 20245 launch, open after 7 Dec night.**
1. **NECTAR boost at 53 in (+50) and 60 in (+20):** PPNP, 5 volleys each, trim 0. +50 at 53 in is a pick between
   the measured points; tell the session the trim that makes NECTAR go in with POLLEN holding.
2. **Close shots, 33 and 30 in:** PPPP and PPNP. Nobody has shot inside 35 in on K. If they miss at any trim, Circle
   gets a "too close" refusal (decided 7 Dec: no change until this is measured).
3. **Turned 90 degrees at 35 in shot worse than straight on (7 Dec):** shoot 35 in turned 90 left, once with the
   Limelight seeing the CELL and once not. Only the camera-blind one bad = odometry range; Square (below) is the fix.
   Pull logs first (`tools/pull-logs`): the 7 Dec night logs are not on GitHub yet.
4. **The lane count check (test E of the per-ball study):** NNPP, PNPN, NNNN, PPNP loaded by hand, the logged slots against the load.
5. **The POLLEN-only Auto offset** over 4-POLLEN volleys in an Auto ([An Auto's 4-POLLEN volley](#an-autos-4-pollen-volley-takes-its-own-speed-6-dec-2026-each-robot-basic-drive-at-the-autos-launch-spot-about-52-in-fresh-battery-pr-pollen-only-auto-launch-speed)): +65 on K.
6. **The feeder on a real battery:** 5 volleys at 2600, the voltage logged ([One launcher speed](#one-launcher-speed-for-pollen-and-nectar-the-feed-speed-4-dec-2026-20245-first-bench-launch-test-panels-open-one-launch-spot-fresh-battery)).
7. **Mechanical, 20245:** a servo's horn sticks into the lane; balls catch on it, a NECTAR or POLLEN stops in the lane
   and sits on the back beam, which likely makes the false fulls. Fix it before judging FULL (C).

**A2. Square: turn to face the HIVE, then shoot (7 Dec 2026, mentor; PR: Square faces the HIVE).** Square held turns
   the chassis to the near CELL plus a few degrees so the Limelight sees two tags, then fires from where the robot is
   on the camera's range; Circle is unchanged. Check the turn, the tag-view offset, and that a pose gone wrong finds
   the tags; its PR lists the numbers to set.

**B. Turret: 360 aim (20245, then 19429).** 19429's checks: [19429's turret with no firing arc](#19429s-turret-with-no-firing-arc-7-dec-2026-19429-basic-drive-hive-upright), cables first.

**B. 20245 turret: 360 aim.** Circle in AIM turns only the turret ([20245's turret with no firing arc](#20245s-turret-with-no-firing-arc-6-dec-2026-20245-basic-drive-hive-upright)).
   Decides whether the no-arc turret is safe to drive in a match. Also [the hold and the aim offset](#20245s-turret-aims-from-two-tags-only-back-on-kp-002-5-dec-2026-20245-basic-drive-hive-upright-pr-turret-aims-from-two-tags).

**B2. Square faces the HIVE and shoots** (7 Dec, 20245 first): the tag-view offset, the search, and a camera-range
   shot from where the robot is ([Square faces the HIVE](#square-faces-the-hive-and-shoots-7-dec-2026-20245-first-basic-drive-hive-upright-pr-square-faces-the-hive)).
   Decides whether the drive team uses Square or Circle in a match.

**C. FULL lane.** 20245's FULL on or off, 19429's full-spot sensor ([Spot-3 colour sensor](#spot-3-colour-sensor-calls-full-19429-from-1-dec-2026-pr-spot-3-colour-sensor)), and the
   shadow FULL tally through States ([Shadow lane FULL](#shadow-lane-full-and-5th-guard-log-only-6-dec-2026-pr-lane-full-shadow)). Decides when the light and the Auto trust FULL.

**D. Autos on 20245.** Its FLOWER pick (10 picks in an Auto, pieces per pick from `read_logs.py picks`), its launch
   spots and volleys at the new speed, then the Auto list for States with NECTAR ON or OFF decided and a simulator
   re-run ([R-Solo's third volley](#r-solos-third-volley-the-gate-waits-for-the-aim-and-nectar-off-faces-the-hive-29-nov-2026-either-robot-hive-upright-left-cell-up), [the RightUnderHive pair](#r-rightunderhive-with-l-rightunderhive-first-drives-27-nov-2026-both-robots-a-full-field-hive-upright-phones-filming-both-robots-and-the-cells), [Human NECTAR in AUTO](#human-nectar-in-auto-l-rightunderhives-nectar-shot-either-robot-a-nectar-of-each-colour-a-second-person-the-phone),
   [the Auto-time A/Bs](#next-practice-five-5-minute-auto-time-abs-23-nov-2026-either-robot-r-solo-fresh-battery-each-pair)).

**E. 19429 on hood K (from 8 Dec 2026).** Fit hood K and V3 guides, then the shared table and boost run as they
   are (19429's own +115 for hood F is gone). PPPP at 35, 40, 46, 53 and 60 in, trim 0; a robot-wide difference becomes
   its `RobotDifferences` offset, a difference at one range its own rows. Then PPNP at 40 and 53 in for the boost.
   Before K is fitted, do not install master on 19429: its hood F shoots about 50 too slow on these numbers.
   Also the turret zero check, feed 2600, and the home switch after the hood swap ([19429's feed jams](#19429s-feed-jams-fruitport-21-nov-before-the-state-championship), [the NECTAR gate](#the-nectar-gate-fruitport-21-nov-before-the-state-championship),
   [19429's FLOWER pick](#19429s-flower-pick-fast_plus-a-second-push-only-when-nothing-came-in-5-dec-2026-19429)).

**F. States readiness.**
- Batteries: how many, a charging rota, the voltage at queue (swap under 12.0 V).
- Spares: a second printed hood K, V3 guides, servos, a magnet. After a
  hood swap, re-check the home switch (Auto INIT, no "off its mark" warning).
- Inspection: the 18 in cube at INIT on both robots.
- Drive practice with `doc/drive-coach-checklist.md`, both drivers, and [the heading lock](#heading-lock-the-drivers-r1-saturday-28-nov-2026-either-robot-basic-drive-a-stopwatch).
- Pulling logs at the event ([Carried over](#carried-over-from-the-november-lists-6-dec-2026)).
- Scouting: the scouting sheet, read only.

## 20245's turret aims from two tags only, back on kP 0.02 (5 Dec 2026, 20245, Basic Drive, HIVE upright; PR: turret aims from two tags)

On 5 Dec the camera's one-tag aim (-7.8 deg) and its two-tag aim (-1.1, odometry -0.9) took turns
5 to 11 times a second at RIGHT_START, and the turret chased them (the twitch). kP 0.005 hid it by
leaving the turret unable to move (330 s at 0.11 to 0.12 power, not a degree). Now a one-tag sighting
is passed over for odometry, and 20245 is back on the shared kP 0.02, tolerance 2, still 5.

- [ ] **The hold:** AIM, robot still at RIGHT_START 30 s, then a few volleys. **Good:**
      `read_logs.py hold` shows rms under 2 deg and under 10% outside; `/Turret/TargetDeg` stays within
      ±0.5 deg while still; at 30 or more of 35 shots the turret is within 2 deg of its target. **Bad**
      (rocking with a steady target): set kP 0.012 in Panels and say so in the PR.
- [ ] **`aimOffsetDeg` stays 0 (mentor and Brady, 6 Dec).** The zero is fixed: home switch offset +3.3, slow pass
      8 deg/s, ten sweeps within 0.30 deg (#955), and a pass in play corrects the zero by 1 deg at most (#956).
      Brady's 5 Dec set at 0 (LAUNCHING DATA Test 3) missed 1 left and 4 right in 32 volleys. Read Test 4's lefts
      and rights the same way. **Good:** fewer than 3 in 28 volleys to either side. **Else:** move 1–2 deg toward the
      misses' other side (lower moves shots right) and write it on 20245's `RobotDifferences` line.
- [ ] **The floor (Bench: Turret):** a steady +0.09, +0.10 and +0.12, each way. **Good:** it turns at
      0.09 as on 17 Nov. If it needs more, set `minPower` to the least that turns it steadily.

## 20245's turret with no firing arc (6 Dec 2026, 20245, Basic Drive, HIVE upright)

20245's limits reach 180 deg each side (its `RobotDifferences` line), so it has no arc: Circle in AIM turns only the
turret, the shortest way round, and LOCKED turns the chassis.

- [ ] **Aim behind:** AIM, drive so the CELL is behind the robot, hold Circle. **Good:** the turret turns the short
      way, holds on the CELL, and the volley goes in. **Stop:** it turns the long way, or a cable pulls.
- [ ] **Across the back:** turn the robot slowly through a full turn with AIM on. **Good:** the turret follows, with
      no jump as the aim passes 180 deg.
- [ ] **A home-switch pass mid-match:** in AIM, turn so the magnet crosses the switch several times. **Good:** the
      aim does not jump; the log's `/Turret/SwitchCorrectionDeg` stays within 1 deg (#956).

## 19429's turret with no firing arc (7 Dec 2026, 19429, Basic Drive, HIVE upright)

19429 now has 20245's 180 deg limits each side (its `RobotDifferences` line, set before a bench check), so Circle in
AIM turns only the turret, the shortest way round. **Stop** on any of these: remove the line, and 19429 is back on the
shared 90 deg arc.

- [ ] **Cables first:** by hand, power off, turn the turret a full turn each way from its mark. **Good:** nothing
      pulls, snags or winds up. **Stop:** a cable tightens.
- [ ] **Aim behind:** AIM, drive so the CELL is behind the robot, hold Circle. **Good:** the turret turns the short
      way, holds on the CELL, and the volley goes in, clear of the robot. **Stop:** it turns the long way, or a ball
      hits the robot.
- [ ] **Across the back:** turn the robot slowly through a full turn with AIM on. **Good:** the turret follows, with
      no jump as the aim passes 180 deg.
- [ ] **A home-switch pass mid-match:** in AIM, turn so the magnet crosses the switch several times. **Good:** the
      aim does not jump; the log's `/Turret/SwitchCorrectionDeg` stays within 1 deg.

## Square faces the HIVE and shoots (7 Dec 2026, 20245 first, Basic Drive, HIVE upright; PR: Square faces the HIVE)

Square no longer drives to fixed launch spots: held, the robot turns to face the near CELL (`HiveFace`) so the
Limelight sees its tags, and shoots from where it is once the camera has a two-tag range and the turret is on
the CELL at speed. The left stick still drives. Every number below is a starting point, not a measurement.

- [ ] **The tag-view offset (`TeleOpConfig.squareFaceOffsetDeg`, 0):** robot still at 35, 45 and 55 in, square to
      the CELL, then turned in 2° steps each way. **Good:** the offset that keeps two of the CELL's tags in view
      at all three ranges (the Robot page's Square line reads "camera on the CELL", the match log's `Square: camera
      on the … CELL, 2 tags`). Set it on the shared field if both robots agree; else a `RobotDifferences` line.
- [ ] **The turn:** Square from 90° off, both ways, pose referenced. **Good:** it turns onto the CELL without
      swinging past and stops within about 1.5°; the left stick still drives while it turns. **Bad** (swings past):
      lower `chassisAimMaxTurn`; (stalls short): raise `chassisAimMinTurn` (Square uses the chassis aim's gains).
- [ ] **The search:** a pose that is off (drive a while without a reset, or start TeleOp with "start fresh") and
      Square facing away. **Good:** the Match page's shot line reads `NO TAGS`, the robot sweeps
      (`squareSearchSpanDeg` 45, `squareSearchTurn` 0.3) and locks on the first tag it sees, then reads
      `CAM nn`. **Bad** (sweeps past tags): lower `squareSearchTurn`; (gives up the odometry turn too soon or
      too late): `squareSearchAfterS` 0.5.
- [ ] **The shot:** 5 volleys each at 35 in straight on and at 35 in turned 90° left (the 7 Dec miss), with
      Square. **Good:** each volley waits for `CAM nn` and fires on its own; the turned shots score as the
      straight ones do; each fire line reads `driver's Square, facing the HIVE`. Then 5 volleys with Circle from
      the same places, to compare.
- [ ] **With the turret LOCKED:** Square faces the HIVE and does not shoot; the Match page's alert reads
      `SQUARE: AIM TURRET`.

## One launcher speed for POLLEN and NECTAR: the feed speed (4 Dec 2026, 20245 first, Bench: Launch Test, Panels open, one launch spot, fresh battery)

At NECTAR's launcher speed POLLEN sails over. NECTAR is squeezed about 24 mm and gripped from z ~103, POLLEN about 4 mm
from z ~132, so POLLEN keeps more of the speed it was fed at: a slower feed should bring POLLEN down more than NECTAR.

- [ ] **Find the pair.** Set `FeederSubsystem.standbyPower` equal to `feedPower` each time (the wheels stand by behind the
      shut gate at `standbyPower`, so the first ball sees it). At `feedPower` 1.0, step `LauncherSubsystem.targetTicksPerSecond`
      until NECTAR goes in, 5 balls a setting. Hold that speed and try `feedPower` 0.9, 0.8, 0.7 (0.6 last: at 0.5 the balls
      reached the launcher too slowly and hit the turret walls, 1 Nov) with 5 POLLEN each; at the power POLLEN goes in,
      5 NECTAR again and nudge the speed if NECTAR dropped. Restart Launch Test after each change so the log carries it.
      Write down power, speed and in/over/short. **Stop going lower** at the first POLLEN that pauses in the column or
      a stutter in the shot rhythm: POLLEN must leave the feeders at about 1.2 m/s or more just to climb to the flywheels.
- [ ] **19429, 5 Dec 2026: feeder encoder fitted.** Its cable in the encoder socket beside the Expansion Hub's motor port 3;
      `FeederSubsystem.encoderFitted` and `speedControl` are now on in the shared values, for both robots. Sloth Load, restart
      the app, Basic Drive: the Robot page says "Feeder speed control: 2000 ticks/s (now …)" while feeding, and the Shot page's
      last shot shows an F number. **Stop:** the Robot page says speed control gave up (cable not seated, or the encoder reads
      backwards): check the cable, or turn `speedControl` off in Panels and tell a mentor.
- [ ] **Then hold it as a speed.** Both robots' feeder encoder cables in the feeder motor's own socket (the turret's encoder
      stays in the intake's); `FeederSubsystem.encoderFitted` on for both (the shared value since 5 Dec 2026). Read the feeder's
      ticks/s at the chosen power off 20245's log (`/Feeder/TicksPerSecond`), set `FeederSubsystem.feedTicksPerSecond` to
      it, turn `FeederSubsystem.speedControl` on, and repeat the 5 + 5. **Good:** the same in/over/short as on power, and
      the feeder's speed during a volley (`/Feeder/TicksPerSecond` against `/Feeder/TargetTicksPerSecond`) within about
      100 ticks/s, fresh battery and tired. **Stop:** the Robot page says speed control gave up (cable), or the target is
      above about 2,000 ticks/s (no headroom on a tired battery: full power reads about 2,060 at 10.6 V).
- [ ] **Both robots run 2600 (#953, 6 Dec), not yet checked on a battery.** 2600 held about 2,580 ticks/s on the
      wall supply but on a battery only down to about 10.6 V under load, falling to about 1,800 below 10 V. It cannot
      go lower: at 2400 a NECTAR in the middle of a volley paired with the POLLEN behind it (LAUNCHING DATA Test 4).
      **The battery check:** a charged battery, Bench: Launch Test, 5 volleys, `read_logs.py series` on
      `/Feeder/TicksPerSecond` and `/Robot/BatteryVolts`. **Good:** within about 100 of 2600 through all 5. **Else:**
      a fresh battery every match.

## Bench: Launch Test's turret mode (5 Dec 2026, 20245 first, a CELL in view)

- [ ] **LOCKED, then AIM.** PLAY: the page says LOCKED and the Robot page's turret block holds home (push it gently,
      it comes back). Hold Triangle 0.5 s: one buzz, the page says AIM with the CELL and range, and the turret follows
      the CELL as the robot turns slowly on the sticks. Hold it again: two buzzes, back to home. **Stop:** the turret
      drives off or drops its hold (its Robot-page note says why).
- [ ] **The launch speed is the match's (#959).** Park, wait for RANGE, switch the launcher on: the speed line says
      "table at N in, robot +150" on 20245 and about 1678 at 52 in, at trim 0 (the table gives about 1528 at 52 in). With no RANGE it says "no range" and
      takes the configured speed plus the robot offset (1745 on 20245): switch it off and on once RANGE shows a number.
- [ ] **The range line.** At a known spot (RIGHT_START is about 54 in), the page's RANGE says camera and within
      about 2 in of it, in LOCKED and AIM alike; with the camera covered it says `--` and why, never an old number.

## An Auto's 4-POLLEN volley takes its own speed (6 Dec 2026, each robot, Basic Drive at the Auto's launch spot, about 52 in, fresh battery; PR: POLLEN-only Auto launch speed)

LAUNCHING DATA (6 Dec): POLLEN and NECTAR want different speeds. An Auto with NECTAR OFF (or no NECTAR row) rejects
every NECTAR, so its `LaunchAll` volleys are 4 POLLEN for certain; `LaunchSpeedTable.pollenOnlyOffsetTicksPerSecond`
replaces the robot offset (+115) for those volleys only. It is NaN (not measured: the +115 stays) until this test.

- [ ] **Step the speed down with 4 POLLEN.** Basic Drive or Bench: Launch Test (both start at the table's speed with the robot's offset; Launch Test takes the range when the launcher is switched on).
      Park on the Auto's launch spot (about 52 in), 4 POLLEN a volley, 5 volleys at trim 0, then trim down 20, 40 and
      60 ticks/s (the Match page shows the trim), 5 volleys each. Mark every ball M (made), U (over), D (short), L, R.
      **Good:** the setting with the most made, the over-the-top misses gone. Write its total offset (+115 plus the trim)
      on that robot's `RobotDifferences` line as `LaunchSpeedTable.pollenOnlyOffsetTicksPerSecond`.
- [ ] **20245 (6 Dec 2026):** TeleOp now starts at +140 (+195, about 1720 at 52 in, gave 15 of 16 mixed; with the leaves it shot high and was trimmed to about +145) and its POLLEN-only Autos hold
      +115, the speed they ran at before. In Basic Drive the trim sits on +140, so 4-POLLEN volleys at trim −25 are
      +115; also try −45, −5 and +15. Change its `pollenOnlyOffsetTicksPerSecond` only if one beats −25.
      Test 4's 12 PPPP volleys at trim 0 (+140) are the first POLLEN-only numbers; start from them.
- [ ] **Then an Auto with NECTAR OFF** (R-Solo): the match log's launcher line says "POLLEN-only offset …".
      TeleOp and every Auto with NECTAR ON keep +115.

## The launch guide v5 (4 Dec 2026, printing; `cad/feed-centering/README.md`)

- [ ] **Fit `launch_guide_v5_leaf_test` on both sides with the pockets empty**, the 3-hole channel's two screws as
      M4 × 6. Pass a NECTAR and a POLLEN up and down the column by hand: both free. With the pockets empty it runs as
      the rigid guide: NECTAR held to about ±1.8 mm (v3: ±1.3) and centred by z 100, before the flywheels grab it
      (v3 is still narrowing there). If the leaf root binds in its slot on a test fit, sand its ball-side face.
- [ ] **Before and after on the same robot:** 5 NECTAR and 5 POLLEN at the chosen feed power and launcher speed, with
      the old guide and with v5. **Good:** the same or better; the shot spacing in the log unchanged (19429, 3 Dec: median
      446 ms, 90 % within 366 to 515). **Stop:** a ball pausing in the column or longer gaps between shots.
- [x] **20245 has the leaves (6 Dec 2026); they stay, with the feed at 2600** (LAUNCHING DATA Tests 4–7). In slow-mo the four balls of a volley leave 2 to 5 times
      tighter side to side than without them (report: https://claude.ai/artifact/66nyoCvyubQQWfPv23iCsT; 2 volleys
      each way, so a direction, not proof). LAUNCHING DATA Test 4 (with leaves) against Tests 1–3 (without) gives the
      numbers. **Good:** Made % up, or the same with fewer left and right misses. **Then** fit them on 19429.
- [ ] **Leaves only with a fast feed:** the 1.0 mm leaves need POLLEN leaving the feeders at about 1.6 to 1.8 m/s; with
      a slowed feed (above) they stay in the bag. If ever fitted: drop each down its slot 3 mm toward +U, slide it back,
      it drops 1 mm into the lock; pull them if any ball stops in the column.

## R-Solo's third volley: the gate waits for the aim, and NECTAR OFF faces the HIVE (29 Nov 2026, either robot, HIVE upright, LEFT CELL up)

Branch `claude/aimed-gate-r-solo-nectar-off`. Logs 2026-11-29 17-10-54 and 17-32-25 (19429): `LaunchAllAimed` opened the gate
0.03 s in with the turret still at home and its aim 77 deg away.

- [ ] **R-Solo, NECTAR OFF (the default), three runs:** the robot stops at `SOLO_LEFT_AIMED` facing the HIVE (about 300 deg).
      **Good:** `/Turret/TargetDeg` near 0 there, the `LaunchAllAimed opened the gate, the turret on target` line comes
      after `/Turret/AngleDeg` is within 2 deg of the target, and the camera sees the LEFT CELL through the check.
      **Stop:** the gate opens while TargetDeg and AngleDeg differ by more than 2 deg.
- [ ] **R-Solo, NECTAR ON, one run:** as before, the intake to the LOADING ZONE at `NECTAR_LEFT_CATCH`; the gate opens
      only once the turret has swung its ~77 deg and settled (no FeedJamClear during the swing).

## Heading lock, the driver's R1 (Saturday 28 Nov 2026, either robot, Basic Drive, a stopwatch)

R1 held: the robot turns to the nearest field cardinal and holds it, and the left stick within 20°
of an axis drives dead straight along it (`HeadingLock`, `TeleOpConfig.headingLock*`; [#748](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/748)).
The turret mode moved to the operator's Triangle, held 0.5 s. Gyro reset (D-pad up) facing the
driver's forward first, or start from the Autos' start.

- [ ] **Snap and hold.** Turn the robot to about 30°, 60°, 135° and 200° off forward, and hold R1
      each time without touching the right stick. **Good:** it turns the short way to the nearest of
      0/90/180/270 (the Robot page reads `Heading lock: holding …°`, the log `heading lock (R1):
      holding …°, from …°`), settles without rocking, and stays put when pushed by hand and let go.
      **Tune in Panels → TeleOpConfig:** it creeps short → `headingLockMinTurn` up; it swings past →
      `headingLockKd` 0.05 to 0.2, or `headingLockKp` down; it rocks on the heading → `headingLockStopDeg` up.
      **Stop:** it turns the long way or spins → let go, push the log.
- [ ] **Straight along a wall.** Robot against a side wall, facing along it. Hold R1 and strafe and
      drive the length of the field with the stick pushed loosely (10 to 15° off). **Good:** it stays
      parallel to the wall, within about an inch of its start distance, with no wiggle. Then a stick
      30° off: it goes diagonally, as without R1. Let go of R1 mid-drive: the right stick turns again
      at once, with no kick. **Stop:** it drifts off the wall → push the log (`/Controls/HeadingLockDeg`
      beside the pose heading).
- [ ] **Cycle time.** Five pickup ↔ launch-spot cycles without R1, five with it, same driver, same
      route, stopwatch from leaving the FLOWER to the volley's first ball. **Good:** the R1 runs are no
      slower on the median. Write both medians here and on the PR; the drivers' call whether it stays.
- [ ] **Turret mode on the operator's Triangle.** Hold it 0.5 s: one blip on both pads and the Match
      page reads AIM; again: two blips, LOCKED. A tap does nothing.
- [ ] Heading lock: snaps and holds ☐, straight along the wall ☐, cycles without __ s / with __ s (median)

## Next practice: five 5-minute Auto-time A/Bs (23 Nov 2026, either robot, R-Solo, fresh battery each pair)

Each is three runs one way, three the other, Panels → the named knob, no reload. Push the logs after;
a session reads them with `read_logs.py steps` and `legs`. Budget they attack (Belding + Fruitport, s per Auto):
accel ramp 2.74, FLOWER dwell 2.31, gate open → first ball 2.06.

1. **Drive-first** (`DriveSubsystem.drivePriorityOnPaths` off / on). **Log:** `legs`, the
   LEFT_AUTO_HIVE ↔ SCORING_FLOWER_STAGING legs (1.27–1.40 s at Fruitport). **Keep it** if those are
   0.2 s or more shorter and the volleys still go in; details in "Why Auto drives slowly" below.
2. **Gate ahead of speed** (`LaunchCards.gateLeadS` 0 / 0.3). The feeder already holds the first ball
   at the gate (`standbyPower` 1.0), so the 0.85 s from gate to first ball is the gate's swing and the
   ball's trip. **Log:** `steps`, gate → last ball, and film from the side for the first ball's
   flight. **Keep it** if the first ball leaves 0.2 s or more sooner and still goes in.
3. **FLOWER dwell cap** (`FlowerPicker.dwell.dwellMs` 2000 / 1400). At the events a piece reached the
   lane after 1.4 s into the dwell in 6 of 65 (after 1.2 s in 8, after 1.0 s in 14); 1400 saves 0.48 s
   a pick. **Log:** `picks` (pieces per pick) and the next volley's balls. **Keep it** if pieces per
   pick hold within one over the three runs.
4. **FAST pick** (`FlowerPicker.routine` MASTER / FAST: no wait to slow, 1.0 s from contact, hand-over
   6 in back; about 2.2 s against 3.7). **Log:** `picks`, the pick's seconds and pieces. **Keep it** on
   the same rule as 3; it replaces 3 if both hold.
5. **Launch on the approach through the CELL check** (`LaunchCards.launchOnApproach` on / off; #723).
   **Log:** `steps`, the LEFT volleys' gate wait (negative = opened on the approach). **Keep it** if
   the hit rate holds; the full check is under the launch speed table section.



PR: the Endgame row (`AutoOption.ENDGAME`). Every Auto's INIT menu ends with the Endgame row (`TIPS FIRST` by default since 27 Nov 2026); 20245's
TIPS FIRST line in `RobotDifferences` is gone, and R-Clockwise shows no Priority row (it follows Endgame). The
guard's PARK FIRST budget is now a volley's last piece out plus the park, with no 1 s margin.

- [ ] **INIT only, R-Solo or a NoCross Auto, each robot:** the menu's last row reads `Endgame: TIPS FIRST` (the default since
      27 Nov 2026); D-pad down to it, right once: `Endgame ◀▶: PARK FIRST`, amber. PLAY, then the match log's
      `auto options` event says `Endgame=PARK FIRST (drawn TIPS FIRST)`. **Stop:** no Endgame row there.
- [ ] **INIT only, a paired three-TIP Auto (RightUnderHive, LeftUnderHive, Clockwise), each robot** (PR paired
      Autos TIPS FIRST only, 28 Nov 2026): the menu has **no** Endgame row (R-Clockwise: only `Pickup`), and the match
      log's `auto options` event names no Endgame. **Stop:** an Endgame or a Priority row shows.
- [ ] **R-NoCross on 20245, PARK FIRST, loaded, HIVE upright, partner stand-in TIPping early:** the GARDEN volley
      fires only if its last ball and the park fit by 30 s; else the log says `no time to park after it,
      parking now`. Then the same on TIPS FIRST: the volley goes, its last ball out by 30 s. **Good:** every
      PARK FIRST run is parked by 30 s on the video. **Stop:** a PARK FIRST park still driving at 30 s → note
      how late (the margin went from 1 s to none) and tell a mentor; push the logs.

## The one-screen Match page (4 Dec 2026, either robot, Basic Drive; PR: one-screen Match page)

The TeleOp's Match page was rebuilt to fit one Driver Hub screen with nothing to scroll, the trims first and
largest (mentor, 4 Dec 2026; mock-up: https://claude.ai/artifact/VexYMWuGm4YrQtg7n2aGXS). Read it from the
operator's seat and from the coach's spot.

- [ ] **The trims are the biggest thing on the screen.** Under the header: `AIM 0` then `LAUNCH 0`, each about
      three times ordinary text (five nested `<big>`), bigger than everything under them. Tap the trims:
      `AIM L 1.5°` amber, `AIM R 6.0°` red, `LAUNCH +25` green, `LAUNCH -25` red. **Stop:** the trims are no
      bigger than the status line (the Driver Station capped the nesting) → photograph it; `Display.GIANT_NESTING`
      is the knob.
- [ ] **Nothing scrolls.** Under the trims: the shot line (`RANGE 52 · L1850 · F2000`, medium), the status line
      (`AIM · READY · 4 IN`, medium), and the small footer (`Pinpoint OK · loop 21 ms`, and on 20245 `· robot +35`). Then make it
      busy: LOCKED (operator Triangle held 0.5 s), Cross held (`NECTAR BOOST +55` under the trims), the intake off,
      aim trim past 5° (`TURRET ZERO OFF?`), and fire outside the arc (`TURN ROBOT TO FIRE`). **Good:** one alert
      in big amber under the trims and the others on a small amber `also:` line, the footer still on screen,
      no line wrapped. **Stop:** anything cut off at the bottom or wrapped → photograph the screen.

## An Auto's FLOWER stick comes in on a turn (6 Dec 2026, either robot, R-Solo; PR: stick up on a turn)

- [ ] R-Solo: after the SCORING FLOWER pick the stick is up before the robot faces the LOADING ZONE, and stays up through
      the catch-spot volley; the NECTAR light comes on only after that volley.
- [ ] The WALL FLOWER pick's straight back-out still keeps the stick down to 16 in (the 4th piece still gets in).

## The back beam calls full, a 5th by the intake beams, the gate beam latched (6 Dec 2026, both robots, Basic Drive; PR: intake back beam calls full)

- [ ] 19429 and 20245: feed one ball at a time, 5 s apart, up to 4. The light goes green only at the 4th
      (`/Lane/BackBeamFull`, `/Lane/Full`), and stays green until the gate opens.
- [ ] 3 balls in, wait 10 s: never green. Drive intake-first into a ball at the wall with 3 in: note whether it goes green.
- [ ] A 5th fed in by hand with 4 held: the log says "5th piece by the intake beams (log only)". Film it; the back-out
      (`/Lane/FifthBeamsWouldOut`) is turned on only once every such event in a filmed log is a real 5th.
- [ ] **Automatic NECTAR boost by range (`LauncherSubsystem.nectarBoostRow1..5`; 20245 on from 7 Dec 2026, hood K):** with the
      POLLEN rows tuned on PPPP, shoot PPNP in Basic Drive at 40, 45, 50 and 62 in, about 5 volleys each; the Match page shows
      "NECTAR BOOST +N" and the log "automatic boost +N at R in". Trim each row in Panels until NECTAR goes in, accepting a
      little POLLEN; note NECTAR and POLLEN in/out apart on LAUNCHING DATA, push the log, and the rows are refit in one PR.
- [ ] **Bench: Lane Full backs a 5th out by itself** (`LaneFullBench.backOutFifth`, 7 Dec 2026): with 4 held, push a 5th in.
      The roller runs out (stars stopped) until the front beam clears, at most 1 s; the DS counts "seen" and "backed out".
      Check the 5th leaves and the 4th stays. The light may drop FULL for about 0.5 s (a back-out is an eject), then
      the back beam calls it again. If the stars must turn too, set `fifthOutStarsPower` in Panels.
- [ ] 19429: realign the gate beam behind the gate (it read clear up to 15 s with balls behind it). With 4 behind the
      shut gate the light is never white (`/Beam/GateBallLatched` 1), and a volley still ends once the lane is empty.
- [ ] 19429: unplug the back beam, feed 4: the full spot still calls full (`colourBacksUpBeam`).
- [ ] 19429: the match log's "Gate beam latch" events: every "latched" a real ball, and no "released: ... (escape)" with
      balls behind the gate. Unplug the gate beam, feed 4: full still comes, 2 s after the 4th (`fullNeedsGateBall`).

## Shadow lane FULL and 5th guard, log only (6 Dec 2026; PR: lane FULL shadow)

`LaneShadow` logs a second FULL (`/Lane/FullV2`) and a 5th-piece guard (`/Lane/FifthV2`, `/Lane/FifthV2WouldOut`)
beside today's FULL; nothing acts on them. FullV2 is the gate beam and spot 3 both steady 0.3 s with the prefeed
running in 0.5 s, held until a feed, an eject or an empty lane. FifthV2 is those two and the intake front beam steady
0.2 s. On 20245 both read -1, unavailable (no spot-3 sensor; its gate beam is off). Design: the lane FULL placement
report of 6 Dec 2026. Sloth Load is enough (no XML or gradle change).

- [ ] **19429, Bench: Lane Full with the log on: 1 to 6 POLLEN, three loads each, intake running.** **Good:**
      `/Lane/FullV2` never 1 at 1 to 3 in, 1 at 4; `/Lane/FifthV2` never 1 at 4 or fewer, 1 at 5 and 6 (each "5th piece
      (log only)" event at a real 5th). Note each ball's front edge through the top plate with a ruler for the
      placement report. **Stop:** FullV2 at 3, or FifthV2 at 4 → bring the log; the spots, not the times, are wrong.
- [ ] **19429, every practice and match log through States: `read_logs.py fullcheck`.** **Good:** "full v2" never on
      before a volley of 1 to 3 (budget: 1 false FULL in 6 matches, about 1 in 60 loads; 0 over about 180 loads shows
      it) and "fifth v2" never on before a volley of 1 to 4. Keep the running tally; only then does a switch let either act.
- [ ] **20245:** the log's "shadow FULL and 5th guard unavailable" event at INIT, and nothing else changed.

## Beam breaks, the day they are fitted (Michigan State Championship, from 10 Dec)

Code is ready and off on both robots: `BeamBreakSubsystem` ([PR: beam breaks]), issues #213 and
#505. Each beam is turned on per robot, once it is wired: `<DigitalDevice name="throatBeam" port="N" />`
(or `laneBeam`) inside the Control Hub's `<LynxModule>` in `robot_<team>.xml` (the commented template
is already there), and one `RobotDifferences` line, `BeamBreakSubsystem.throatFitted = true` (or
`laneFitted`), with the date. Full TeamCode install (an XML changed), Activate the config.

**The new transfer's gate beam (19429 first, then 20245; [PR #728], `cad/beam-mount/`).** The beam runs
straight up through the ball's last spot behind the gate: the emitter in a printed sled inside the floor channel, the
receiver on the top plate looking down. It reads "a ball is waiting at the gate" and clears when a volley's last ball
has gone. It is **not** the throat beam past the gate the code assumes by default: it always goes with
`BeamBreakSubsystem.throatBehindGate` ([PR #729]), never `throatFitted` alone. Wire it as `throatBeam` in the XML.
Check: Hardware reads it once per INIT (INIT again to re-read). For the live checks, turn `throatFitted` and
`throatBehindGate` both on in Panels for the bench session, INIT Basic Drive, and read the Robot page's "Gate beam"
line; the `RobotDifferences` lines come with the switch item further down this group, once these pass.

- [ ] **Caliper the 2168's body before printing:** thickness (8 or 9 mm?), width, LED from its end. **Good:** 8 mm
      thick, 10 wide, 5 from the end (the files' numbers). **Stop:** anything else → `BODY_T` etc. in
      `floor_sled.py` and `parts.py`, run both, print those files.
- [ ] **Before printing, look inside the floor channel:** the 43 mm of it from the 14 mm hole under the ball's
      last spot away from the gate must be empty (no nut, screw end or wire inside the U), and the open
      side's two side-wall holes there (the side facing the purple wheels) reachable with a small screwdriver. **Stop:** a nut or screw inside → note
      where; the sled gets a notch or flips end for end.
- [ ] **Print one sled first (`cad/beam-mount/README.md`) and click it in empty:** it pushes in by hand and all four
      pins click. **Good:** pulled down hard and shaken it stays; no rattle you can hear; a straightedge across the
      channel's bottom edges touches no plastic; the LED pocket is centred in the 14 mm hole. **Stop:** too stiff to
      push in → `ARM_T` 1.4 to 1.2 in `floor_sled.py`; pins pop out with a pull → `PIN_OUT` 1.0 to 1.2; rattles →
      a strip of thin foam tape on the sled's top. Then the emitter in: its body flush with the sled's top (if not,
      it is thicker than 8 mm, above).
- [ ] **Fit the receiver:** over the emitter's hole, held at both ends (lip, then its screw). **Good:** the body lies
      flat on the mount, no gap at the LED end; Check: Hardware reads HIGH (clear) with the lane empty and LOW with
      a ball on the spot. **Stop:** clear with a ball there → slide the mount in its slots (±3 mm); still clear →
      the plate's hole is too far off the floor's, note by how much.
- [ ] **Nothing else breaks it:** Basic Drive, intake and feeder wheels on, gate opened and shut 10 times, lane
      empty. **Good:** never LOW. Then 4 balls in: LOW from the first ball's arrival until the volley's last ball
      leaves, HIGH within 0.1 s after it (Robot page, phone slow-motion). **Stop:** HIGH between two balls of one
      volley → note the gap's ms; that sets the code's hold time.
- [ ] **Under the lights:** the same 4-ball check at the practice field's brightest spot, receiver under a light.
      **Good:** same as above. **Stop:** HIGH with a ball on the spot → shade the receiver's slots with tape.

- [ ] **Loop time (CLAUDE.md):** `LoopTimeBaseline` on 19429 before the beam's switch goes on and
      after; both numbers to the PR. **Good:** within 0.5 ms (a digital read is in the bulk read).
- [ ] **Check: Hardware** lists the beam under "Optional devices" as `ok - … DigitalChannel`, reads
      HIGH (clear) with nothing in it and LOW with a hand in it. **Stop:** inverted (LOW when clear)
      → `BeamBreakSubsystem.brokenReadsLow` false in Panels, then a `RobotDifferences` line.
- [ ] **Throat beam, by hand (Basic Drive, Robot page, launcher off):** push 10 balls one at a time
      through the throat by hand at about the feed's speed. **Good:** "Throat beam … N balls" goes up
      by exactly one each time, and "last blocked" reads 100 ms or more. **Stop:** a ball missed or
      counted twice → note its "last blocked" ms; raise `minBlockedReads` (double counts) or move the
      beam where the ball blocks it longer (misses; #505: never at the flywheel exit, under 10 ms).
- [ ] **Throat beam, real volleys (Bench or Basic Drive at a launch spot, phone slow-motion side-on):**
      5 Square volleys of 4, 2 of 3. Pull the log. **Good:** `/Beam/ThroatBalls` goes up by the balls
      seen on video in every volley, and the `Throat:` events show no "feed stuck" for a clean volley.
      **Stop:** any miss or extra → bring the log and video back to a session.
- [ ] **Throat beam in an Auto (R-Solo, 3 runs):** **Good:** each `LaunchAll fed` line says
      `ended: ball 4 through the throat` (or `throat quiet` after a short pick) well before 2.4 s, with
      its balls matching the video; the Auto finishes about 1 s sooner than before (the simulator,
      R-Solo with `"throatBeam": true`: 22.8 s against 24.1 s). **Stop:** `throat quiet` with a ball
      still in the lane → note the volley; raise `BeamBreakSubsystem.quietS` (0.9).
- [ ] **Throat beam, a stuck feed (Basic Drive, launcher on):** hold a ball against the wheels with a
      gloved hand for a second while Square feeds, then let go. **Good:** the Match page's alert reads
      `FEED STUCK: UNJAM` while held, and a `Throat: feed stuck (a ball held in the throat …)` event
      is in the log. In an Auto the same backs the feeder out once (`LaunchCards.unjamReverseS` 0.3) and
      feeds again (`fed again after its unjam`), and the lane entry's jam clear stays still (no
      `feed jam` burst in the log while the ball is held). A ball stopped behind the gate instead
      (throat clear, a piece at the entry) is the lane's: a `feed jam` burst, and the card logs
      `left to the lane's jam clear`, never both.
- [ ] **Lane beam, bench loads (Basic Drive, intake on, lane empty):** the beam goes where the third
      piece sits when the lane is packed behind the gate. Load 4 POLLEN → FULL; 3 NECTAR, P-N-P,
      P-P-N, N-P-P → FULL; 3 POLLEN, N-N, N-P → not full (#213's table). Then hold one piece at the
      entrance with only one ahead of it. **Good:** the Robot page's Lane line reads `room: a piece held
      at the entrance, lane beam clear` and the intake keeps running; FULL comes about 0.3 s after the
      last piece settles (`ColorSensorSubsystem.fullHoldWithBeamS`, `laneBeamHoldS`), against 1.0 s
      today. **Stop:** a full load not FULL → the beam is too far back; a not-full load FULL → too far
      forward. Move the beam, not the numbers.
- [ ] **19429's gate beam is on (2 Dec 2026, both `RobotDifferences` lines): before the next Auto, Sloth Load,
      INIT Basic Drive, Robot page.** **Good:** "Gate beam: a ball at the gate" with a ball waiting there,
      "nothing at the gate" with none, and the light white only with the lane empty after PLAY. **Stop:** it
      never changes or reads a ball with none → turn both lines off in Panels for the session (a dead beam reads
      clear and is ignored until it first sees a ball, so a volley then keeps its timer; one stuck broken also
      just keeps the timer) and bring the log.
- [ ] **Gate beam ends a volley (R-Solo, 3 runs, phone slow-motion side-on at the transfer):** **Good:**
      each `LaunchAll fed` line says `ended: nothing at the gate 0.50 s` or `ended at the last counted
      shot`, every volley's last ball reaches the wheels on the video, and no `reverse`. Note on the
      video, for 3 volleys, the last ball's time from leaving the gate spot to leaving the wheels.
      Also, from the log: no launcher dip after a feed that "ended at the last counted shot" (a dip then
      means the last ball reached the wheels after the feed stopped → raise
      `BeamBreakSubsystem.gateClearEmptyS`, 0.6; the last ball's trip from the beam to the wheels was 0.38 to 0.41 s
      on 1 Dec). **Stop:** a last ball left on the ramp when the feed ended → raise `BeamBreakSubsystem.gateClearEmptyS`
      (0.5) above that time; a volley ended with balls still waiting in the lane (a gap between two) →
      note the gap's ms from the video.

**The rail clips (`cad/rail-beam-clip/`, a sensor at the end of each goRAIL either side of the lane, the beam across the lane just under them, mentor 1 Dec 2026).**
Which switch it gets (`laneFitted` for FULL, or another) depends on where along the lane it crosses: decide that
with a session once it reads clean.

- [ ] **20245's beams as a FULL signal (mentor, 3 Dec 2026: 20245's lane may be steadier than 19429's): Bench: Beams,
      intake on, balls in one at a time with D-pad up at each, 0 to 4, three loads, then Triangle; pull the log.**
      Then a session scores the intake back beam, the gate beam and the entrance colour sensor against the counts, as
      19429's 1 Dec bench was scored (`read_logs.py`, `/BeamBench/*Broken` against `/BeamBench/Truth`). **Good:** the
      back beam blocked at 4 and never held blocked at 1 to 3 → a session makes it a FULL signal for 20245 (19429's back
      beam read blocked 16 to 36 % at 3 in, so it stayed log-only there). Also run 20245's Autos with logs: every one
      is a check.
- [ ] **19429's intake beams, after the PR that adds them (1 Dec 2026): full TeamCode install, Activate
      `robot_19429`, Check: Hardware.** **Good:** both `intakeFrontBeam` (Expansion Hub digital 1) and `intakeBackBeam`
      (Control Hub digital 5) found, both switches on. Then **Bench: Beams** in INIT: a hand through each beam turns
      its line BROKEN, and back to clear. PLAY, intake on empty, then balls one at a time, D-pad up as each comes to
      rest, up to 4, Triangle, five times. **Good:** "0 with lane empty", no flickers, every ball breaks each beam.
      **Stop:** a beam that never changes → its XML port to the connector's other channel (`port="4"` / `"0"`); a
      beam that reads broken with nothing in it → `brokenReadsLow` is wrong for it; either way pull the log
      (`beam` events) and bring it to a session. The gate beam (`gateBeam`, Expansion Hub digital 5, emitter on 6-7)
      is in the same screen.
- [ ] **19429's new Pinpoint (1 Dec 2026): Check: Hardware's Pinpoint line healthy, then push the robot 24 in
      forward and 24 in left by hand: the pose's x and y each grow by about 24, the right way.** **Stop:** a sign
      the wrong way → that pod's direction in `pedro/robots/Robot19429.java`; bring the numbers to a session.
- [ ] **Before printing:** the two goRAILs are fixed (they do not turn), the faces the clips go on look straight at
      each other, and the clip (14.3 mm off the face, down to 14 mm below the rail's bottom face, flush with the
      rail's end) catches no ball. **Stop:** any of these fails → a photo side-on with a ruler back to a session.
- [ ] **Fit the two clips, a `right` and a `left`** (`cad/rail-beam-clip/README.md`), M3 x 6 into slide-in M3 T-nuts. **Good:**
      Check: Hardware reads clear with the lane empty and broken with a ball in the beam, in 10 tries with the ball
      turned each time. **Stop:** clear with a ball there → the beam lines up with the ball's holes or misses its
      middle; note which and by how many mm (`DROP` moves the beam).

## Spot-3 colour sensor calls full (19429, from 1 Dec 2026; PR: spot-3 colour sensor)

A second REV Color Sensor V3 at spot 3 of 4, `laneColorSensor` on the Control Hub's I2C bus 3, calls the lane full
(`ColorSensorSubsystem.fullSpotCallsFull`, 19429's `RobotDifferences` line); the entrance sensor keeps colours, count and
reject. Full TeamCode install (an XML changed), Activate.

- [ ] **Check: Hardware** lists `laneColorSensor` answering; INIT's Robot page shows "Spot 3 sensor" with a
      brightness that rises with a ball held under it. **Stop:** all zero → the wrong bus or unplugged.
- [ ] **Loop time:** `LoopTimeBaseline` before and after (a second I2C read when the sensors read). **Good:** within
      3 ms.
- [ ] **Bench: Lane Full, 6 loads, POLLEN and NECTAR:** each count's line reads `FULL n of n` at 4 and `0 of n` at
      1 to 3, beside the entrance's own tally. **Stop:** FULL at 3 (a third piece resting at spot 3, the layering) →
      note how often, and the spot-3 empty and parked brightness from the log (`/FullSpotSensor/Alpha`), to set
      `fullSpotFullHoldS` or `fullSpotPresentAbove`.
- [ ] **Either sensor calls full (`fullSpotOrEntranceFull`, 19429's line, 2 Dec 2026): R-Solo ×3 and a TeleOp intake
      practice, watching the light.** **Good:** green before every volley of 4 after a FLOWER pick, never green with
      fewer (the drivers say so, or `read_logs.py fullcheck` on the logs). **Stop:** green with 3 in → note which
      volley; the log says which sensor called it (`/Lane/EntranceFull`, `/Lane/FullSpotFull`).
- [ ] **A late ball gets out (`BeamBreakSubsystem.lateBallGraceS`, 2 Dec 2026):** when a volley's log has "a ball
      reached the gate late", the next dip comes before the feed ends and the robot parks empty (the light white).
      **Stop:** a ball still in after "(+0.6 s for a late ball)" → raise `lateBallGraceS`.
- [ ] **Full holds until a feed (`fullHoldsUntilFeed`, 19429's line, 2 Dec 2026):** in the same runs, the light
      stays green from the first green to the volley, never dropping out on the drive back from a FLOWER. **Stop:**
      green that never clears after a volley or an eject → bring the log.
- [ ] **Feed gate at 0.35** (19429's line, mentor 5 Dec; 0.75 from 1 Dec): Launch Test, gate shut holds a ball, opens cleanly.
- [ ] **Spot 3's colour, NECTAR (log only so far):** Bench: Lane Full, a few red and a few blue NECTARs each parked at
      spot 3 (the last ball of a load), POLLEN between; pull the log. **Good:** `/Lane/FullSpotWouldReject` is 1 under
      every wrong NECTAR and never under a POLLEN or our own NECTAR (`/FullSpotSensor/HueDeg`: POLLEN read 84° to 90°
      there on 1 Dec). Then a session lets spot 3 hold the feed gate shut on a wrong NECTAR.

## Turret encoder to a drive socket (both robots, before the State Championship from 10 Dec)

Code is ready and off on both robots (PR #712). Today the turret's
REV Through Bore cable is in the intake's encoder socket, so the intake has no encoder (no wedge
clear, no position hold, no stall event, no roller stall for the feed jam clear) and the feeder's
socket is empty. The move frees both. Do one robot at a time; the two robots' drive ports are the
same, so the steps are the same. A wheel's own encoder is only logged (odometry is the Pinpoint),
so back-right's log is the whole cost; back-left is never used (20245's reads 0).

**Rewiring, robot powered off** (Control Hub drive ports: 0 frontRight, 1 frontLeft, 2 backRight,
3 backLeft):

1. **Expansion Hub, encoder socket beside motor port 0:** unplug the turret's Through Bore cable.
2. **Control Hub, encoder socket beside motor port 2 (backRight):** unplug backRight's own encoder
   lead; tape and label it ("BR enc, unplugged for turret"), so nobody plugs it back.
3. **Turret's Through Bore cable → Control Hub, encoder socket beside motor port 2.** It now runs
   to the other hub: use an extension if it will not reach without tension, keep it clear of the
   turret's turning and of motor leads, strain-relieved within 2 in of the socket.
4. **Intake motor's own encoder lead → Expansion Hub, encoder socket beside motor port 0.**
5. **Feeder motor's own encoder lead → Expansion Hub, encoder socket beside motor port 3.**
6. **Code, the same day:** under that robot in `RobotDifferences.java`, two lines with the date:
   ```java
   differs(RobotIdentity.TEAM_<team>, "Turret encoder moved to backRight's socket, the intake's own"
           + " encoder back in its socket (<date>)", () -> TurretSubsystem.encoderOnDriveMotor = true);
   differs(RobotIdentity.TEAM_<team>, "Feeder's own encoder plugged in (<date>)",
           () -> FeederSubsystem.encoderFitted = true);
   ```
   No XML changes (no device is added; the sockets are not in the XML). Sloth Load is enough for
   these lines; the first install after this PR merges is a full TeamCode install (it changed `res/`
   comments). Once both robots have moved, the two switches' shared defaults go to true and the
   lines come out.

**Bench checks, in order:**

- [ ] **Loop time (CLAUDE.md):** `LoopTimeBaseline` before the move and after; both numbers to the
      PR. The turret is now read from the Control Hub every loop, so expect up to about 1 ms more
      (that hub's bulk read). **Stop:** more than 1.5 ms → bring both numbers back to a session.
- [ ] **Check: Hardware:** nothing reported.
- [ ] **Turret zero and sweep (Bench: Turret):** turret on its mark, Cross zeros it. Turn it
      counter-clockwise by hand: `angle` rises (the same sign as before the move; if it falls,
      something other than the socket changed: stop). One full turn reads 360 ±1. Then the bench's
      servo hold at 0 and a sweep to ±90 and back: it settles on each as it did before. **Stop:** no
      count at all → the cable is in the wrong socket (it must be beside port **2**, not 3).
- [ ] **The drive leaves the turret alone (Basic Drive, turret held at home):** 30 s of hard driving,
      strafing and spinning. **Good:** the Robot page's turret angle stays at its hold (no creep, no
      jump), the turret points along the nose at the end. In the log, `/Drive/WheelTicksPerSec/BackRight`
      is NaN and the other three move (20245: back-left still reads 0, as before).
- [ ] **Turret zero across Auto → TeleOp:** any Auto, INIT (turret zeroes and turns home), PLAY,
      stop, then Basic Drive: the turret still points along the nose (the handoff's zero).
- [ ] **Intake count:** Basic Drive, intake in, Robot page: the intake reads about +2400 ticks/s
      (sign: in is positive, `IntakeSubsystem.reversed`). With the intake off, turning the turret
      by hand changes nothing on the intake's line. **Stop:** 0 while running → its lead is not in
      the socket beside Expansion Hub port 0.
- [ ] **Feeder count:** Basic Drive, launcher on, Square: the Robot page's `Feeder N ticks/s` reads
      about 2100–2260 while feeding (record its sign). **Stop:** 0 → its lead is not in the socket
      beside port 3.
- [ ] **Full-lane position hold comes back:** load 4 POLLEN with the intake on. **Good:** the Robot page
      reads "holding the last piece (lane full)", the roller holds still under load without creeping
      or buzzing. **Stop:** it runs away or buzzes → Panels `IntakeSubsystem.positionHoldWhenFull` off.
- [ ] **Wedge clear (WedgeClear, never run on a robot):** intake in, a piece jammed at the roller so
      it stalls with nothing under the lane sensor. **Good:** after about 1 s it backs out for a
      quarter second, at most 3 times, and the log has `intake: wedged (… ticks/s at … A …)`.
- [ ] **A stuck feed (FeedJamClear with both encoders, never run on a robot):** launcher on, Square,
      a gloved hand holding a ball against the feeder. **Good:** within about 0.3 s the lane backs out
      and the log has `feed: stuck (gate open, feeder stopped while feeding; …)`; the feeder's
      `feeder: commanded for 1.0 s, encoder never moved` event follows if held a second. A piece
      wedged at the lane entry with the roller grinding is called at about 0.6 s (`roller stalled on
      the entry piece`). Four clean volleys: no `feed: stuck` at all. **Stop:** a clean volley calls
      one → note its cause from the event; raise `IntakeSubsystem.feedJamFeederStallMs` (300) or
      `feedJamStallMs` (600), or lower `FeederSubsystem.stallTicksPerSecond` (150).

## R-RightUnderHive with L-RightUnderHive, first drives (27 Nov 2026, both robots, a full field, HIVE upright, phones filming both robots and the CELLs)

On the Autonomous menu since 27 Nov 2026 and never driven ([the Auto README](../TeamCode/autos/README.md)). Push the logs
after each run.

- [ ] Every shot in, both robots: three TIPs; R backward up and down the corridor, nothing over the centre line
      (x 70.75), R's turret swinging onto its CELL after passing under the HIVE (the simulator gives the first ball
      1.1 s after R arrives). **Stop:** R's frame touches the centre line or the HIVE → move the corridor path in the
      Visualizer and re-export
- [ ] The camera at each check spot reads its CELL in time: L's "RIGHT still up?" after crossing to `RIGHT_AUTO_OFFSET`
      has 0.75 s for the camera to settle in the simulator
- [ ] R's `IntakeFull` right after the GARDEN gather: it picks R's route, and a false "not full" costs TIP 3. Note how
      many POLLEN the gather took (the simulator's corner wheels give 4)
- [ ] `R_LEFT_CATCH` (61.4, 122.9) beside L on `LEFT_AUTO_OFFSET`: about 1.5 in apart in the simulator's geometry,
      and 1.1 in from the centre line. **Stop:** any contact → move `R_LEFT_CATCH` in the Visualizer
- [ ] Each robot's preloads held back (preloads out of the lane), one run each: L crosses with its preloads and fixes
      TIP 1 (no TIP 1 by 9.5 s), or R waits at `R_LEFT_CATCH` for LEFT; both still park
- [ ] Time the tight legs against the simulator: L's outer lane (3.4 s), R's park from the left end round the HIVE's
      foot (4.8 s), L parked by 28.9 s after its crossing; and the four waits' limits (9.5, 21.5, 22.3 and 24.2 s)
      against the real TIP lags
- [ ] A dead L on `LEFT_START` (a box there): R touches it at `R_LEFT_CATCH` at about 11.6 s in every simulated run,
      the known `LEFT_START` limit; check by hand that nothing else touches it

## R-Solo's wall park beside a partner at the high end (24 Nov 2026, either robot, a partner robot or a box at the high end)

- [ ] **R-Solo from RIGHT_START**, three runs, with a partner robot or a 18 in box parked on PARTNER_PARK (9.8, 117.4:
      against the alliance wall, the LOADING ZONE's high end). **Good:** the park on `RIGHT_PARK_WALL` is done (robot
      still) by 30 s on the robot's PLAY clock, it ends square to the wall at (14.5, 92.5) with a corner in the LOADING
      ZONE, and nothing touches the partner or box at any point (sim: last ball 23.1 s, park done 24.7 s).
      **Stop:** any contact, or the park still moving at 30 s → bring the logs and the video. [PR #742; the wall park
      was the Utility trial R-Solo-WallPark until 27 Nov 2026]

## No still fix moves the pose during a volley (27 Nov 2026, either robot, R-Solo, HIVE upright, phone on the robot)

PR: still fixes held while the feed gate is open (`LocalizationTuning.holdFixesWhileFeeding`, `VolleyFixHold`).
Fruitport Q-42 (20245): a camera still fix moved the pose 2.5 in during R-Solo's first LEFT volley, Pedro's
hold dragged the robot 2 in after it, and the first ball left while it moved.

- [ ] **R-Solo, three runs:** film the robot at `LEFT_AUTO_HIVE` through its first LEFT volley. **Good:** the
      robot does not move while the gate is open, and the match log has `still fix N held through the volley,
      applied as it ended` at most once per volley, after the last ball. **Stop:** the robot still moves during
      the volley → check the log for a fix applied while `/FeedGate/Feeding` is 1, push the logs, tell a mentor.
- [ ] **Basic Drive, a Square shot:** hold Square facing the HIVE, and watch the same: no nudge mid-volley. A
      `dropped` line after a volley the driver drove during is expected (the fix no longer matches where the
      robot is).

## An empty FLOWER ends the dwell sooner (23 Nov 2026, either robot)

- [ ] **R-Solo with its SCORING FLOWER already empty**, three runs. **Good:** that pick's log line reads
      `DWELL 1.3x s (nothing came)` (not `2.0x s (dwellMs)`), and a pick at a loaded FLOWER still takes its
      pieces and dwells as before. **Stop:** a loaded FLOWER's pick ends at 1.3 s with pieces left in it →
      `FlowerPicker.dwell.dwellEmptyMs` 0 (off, as before) and bring the logs. [PR #724]

## FLOWER pick: FAST_PLUS on both robots, a second push only when nothing came in (5 Dec 2026, 19429; 6 Dec 2026, 20245)

- [ ] **20245 picks with 19429's settings, now the shared values (6 Dec 2026):** Panels should read
      `FlowerPicker.routine` FAST_PLUS, `stick.retractAfterBackIn` 13, `stick.autoRetractAfterBackIn` 16,
      `multiPush.multiBackOffIn` 2 and `autoIgnoresFull` on, with nothing typed. Button picks in Basic Drive
      (5 per FLOWER), then R-Solo: a pick that takes pieces backs out after one push, one that takes none pushes
      again, and the stick, down to 16 in in an Auto (14 until 6 Dec 2026 night: the 4th FLOWER piece needed
      the help), clears the wall and the HIVE frame on both robots' drive away, L-NoCross's above all (at 16 the
      stick nearly reached the wall there on 19429, 4 Dec 2026).
      **Stop:** the stick catches anything → `stick.autoRetractAfterBackIn` 14 in Panels and push the logs; an
      Auto pick runs the intake past a full lane and jams the lane → `autoIgnoresFull` off in Panels and say so.
      [PR: FLOWER pick on both robots]

- [ ] **R-Solo on 19429, at least 5 runs (10 picks, both FLOWERs), phone filming the intake.** Panels should read
      `FlowerPicker.routine` FAST_PLUS and `autoRoutine` SAME_AS_BUTTON with nothing typed (the shared values).
      In the match log each pick's line says how it went: no "nothing came in on the push" line for a pick that
      took pieces, and one, then a second push, for a pick that took none. **Good:** picks about 2.6 s when the
      first push takes pieces, about 4 s when it pushes again; at least 3 balls in the volley after in 8 of 10.
      **Stop:** it pushes again with pieces in (the entrance sensor missed them: film shows them going in) →
      push the logs and say so; balls per pick fall below MULTI_PUSH's (about 3.2) → `routine` and `autoRoutine`
      MULTI_PUSH in Panels. Push the logs either way, so `fastPlus.pushAgainExtraS` (1.4 s, an estimate) can be
      measured. [PR: FAST_PLUS]
- [ ] **The button pick on 19429 (Cross at a FLOWER, Basic Drive), 5 picks:** a pick that takes pieces backs out
      after one push; one that takes none pushes again; letting go during the second push backs out at once.

## 19429's FLOWER pick: two pushes, the stick down longer in an Auto (30 Nov 2026, 19429)

- [ ] **R-Solo on 19429, at least 5 runs (10 picks, both FLOWERs), filmed from the side through the back-out
      and the volley after.** Panels should read `FlowerPicker.routine` MULTI_PUSH and
      `stick.autoRetractAfterBackIn` 12 with nothing typed (19429's `RobotDifferences` line). **Good:** 4 in at
      least 8 of 10, the stick clear of the HIVE frame and the wall on the drive away. **Stop:** the stick
      catches anything on the drive away → `autoRetractAfterBackIn` 6 in Panels; picks no better than the
      3s before → `routine` MASTER; either way push the logs. [branch `claude/flower-auto-stick-down`]
- [ ] **The Cross button on 19429 still lifts the stick at 6 in** (`retractAfterBackIn`): hold Cross at the WALL
      FLOWER, the stick comes up early in the back-out as before, with two pushes now.

## Corner wheels and the stick-up GARDEN gather (Saturday 28 Nov 2026, both robots)

Both robots have the corner wheels on Expansion Hub servo ports 1 (left) and 2 (right), and
`CornerWheelSubsystem.fitted` is on for both in the shared value; the GARDEN gather keeps the FLOWER stick
up in the TeleOp and every Auto (`GardenGather.stick.useStick` off; mentor, 26 Nov 2026). Full TeamCode
install on 19429 first (its XML changed), Activate, then **Check: Hardware**: both servos read "ok". A
tripod over the GARDEN corner, filming from above. `doc/corner-wheels.md` has the design.

- [ ] **Bench: Corner wheels, each robot.** Cross spins each wheel; Square / Circle flip `leftReversed` /
      `rightReversed` until each wheel's bottom edge sweeps inward. **Good:** both robots need the shared
      values (`leftReversed` false, `rightReversed` true). **Otherwise:** a robot that needs a flip gets a
      `RobotDifferences` line with the date; if both need the same flip, change the shared value.
- [ ] **Basic Drive, the Robot page's "Corner wheels" line,** each robot: "raking" only while intake is held,
      the stick up and fewer than 4 in; "FLOWER stick down" with the stick out; "holds 4" with a full lane.
- [ ] **TeleOp GARDEN gather (driver Triangle), stick up, each robot,** 5 times facing the audience wall and
      5 facing the side wall, the GARDEN staged as the field model has it. **Good:** the stick never moves, the
      log has no "stick down" line, and the count each time (`read_logs.py volleys` after a volley, not the lane
      counter) is 3 or 4. **Tune:** stops short of the wall → `GardenGather.driveIn.noStickExtraDepthIn` 1 to 2;
      the line-up starts far back now that no stick needs room → try `lineUp.lineUpBackIn` 6.
      **Stop:** a ball wedged between a wheel and a drive wheel, or the robot climbing a ball → bring the clip.
- [ ] **Each Auto that gathers, stick up, once per robot it runs on:** L-Clockwise and R-Clockwise (Pickup
      GARDEN), L-LeftUnderHive and R-NoCross. **Good:** no "stick down on the drive in" line, the gather's log line has no stick
      wait, and its time is within `AutoRegistration.GARDEN_GATHER_TYPICAL_S` (3.0 s; along the wall 2.0 s).
      Write each gather's time and count on the PR.
- [ ] **Tripod clips of four GARDEN layouts,** stick up, the TeleOp gather facing the audience wall, 3 runs each:
      the staged **row** against the audience wall, a ball pinned in the **corner**, the 4 **packed** together,
      and **scattered** within a robot width of the corner. Count each. The simulator's wheels (`FieldSim.rake`,
      `doc/corner-wheels.md` §5) take 4 of the staged row on placeholders; the Visualizer's GARDEN page predicts
      row 3/4, packed 1/4 and scattered 0/4, unverified, so these counts are what both get calibrated from.
- [ ] **Time the rake, both ways in, for the simulator's placeholders** (same clips, plus 3 of an Auto's
      `GardenGatherAlongWall`): from the first POLLEN touching a wheel to the last one taken, and how many of the 4
      came in. The simulator has the corner gather's corner piece in after about 0.35 s and the along-the-wall
      row's 4 after about 1.3 s (6.3 in/s, one piece at a time). **Otherwise:** write the times and counts on the
      PR; `RobotDesign.cornerWheelRakeInPerS` and the model's "never lost" get set from them.
- [ ] **LoopTimeBaseline** on each robot, against the last number before the wheels, both in the PR (CLAUDE.md,
      Loop time).
- [ ] **19429, 1 Dec 2026: passive FLOWER stick, second lights** [branch `claude/confident-gates-m1w6us`]. A **full
      TeamCode install** (the XML changed), then restart the app. **Bench: FLOWER Stick:** the stick goes in at 0.37 and
      out at 0.915, nothing spins on the Control Hub's servo port 0 (the roller is off). **The lights:** any TeleOp's
      INIT shows the alliance colour on both sets, the one on the Expansion Hub's servo port 3 too. With the roller
      servo gone, `flowerRoller` can leave the XML and 19429's device list, which also brings the servo count down
      by one.
- [ ] **New defaults, 1 Dec 2026, both robots** (a Sloth Load and an app restart): FLOWER pick `routine` FAST, the
      stick lifting at 10 in (`retractAfterBackIn` and `autoRetractAfterBackIn`, button and Auto) with FAST's hand-over
      at 10 in, and `DriveSubsystem.drivePriorityOnPaths` on. **Watch:** R-Solo × 3 per robot, the picks' pieces
      (`read_logs.py picks`) and the turning hops' times (`steps`); the stick clear of the HIVE frame and the wall
      on the drive away. **Stop:** any of the three back in Panels (MASTER / 6 / off) and push the logs.
- [ ] **Colour sensors at 400 kHz (`ColorSensorSubsystem.fastI2c`, off), 19429.** Run R-Solo or 2 min of Basic Drive
      with it off, then turn it on in Panels, INIT again (it is set at construction) and run the same. The match log's
      health line says "I2C 400 kHz". **Good:** `read_logs.py loopcost` shows a read well under the 6.6 ms median it costs
      now, and the Robot page's colours look the same. **Stop:** the health line says "unchanged" (the SDK would not set
      it) or the sensor reads all zero at 400 kHz: leave it off. Then a `RobotDifferences` line, or the shared value.
- [ ] **Pinpoint at 400 kHz (`DriveSubsystem.pinpointFastI2c`, off), 19429, only after the colour sensors' 400 kHz
      passes.** Basic Drive 2 min and one R-Solo with it off, then on (Panels, INIT again). The match log's health line
      says "Pinpoint present (…, I2C 400 kHz)". **Good:** `loopcost`'s loop median drops, the drive subsystem's ms
      (`/Loop/Subsystem/DriveSubsystemMs`) drops, the robot drives and holds paths as before, and no Pinpoint fault.
      **Stop:** any Pinpoint fault, a jumpy pose or a path that wanders: off, and push the logs.
- [ ] **Open: R503's servo count on 19429.** With both corner wheels it has 9 servos (the indicator light not
      counted), one over R503's 8. The mentor has set it aside for now (26 Nov 2026); the options are in
      `doc/corner-wheels.md` §4. Settle it before inspection at the next event.

## The GARDEN guides on the FLOWER sticks (24 Nov 2026, both robots, stick out on the bench)

- [ ] **Measure the GARDEN guides on both robots' FLOWER sticks.** The drill and the Visualizer sim use a
      0.5 in PLACEHOLDER for them (`stickGuidePlaceholderIn`, Visualizer #195); the guides are not in the 31 Oct
      CAD (`doc/corner-wheels.md`).
  - For each blue/white guide, on 19429 and 20245, with the stick out (162°):
    - how far it sticks out sideways past the stick's edge, in inches;
    - its angle to the robot's forward direction;
    - its length along the stick;
    - its height above the tile at its lowest edge.
  - Run the TeleOp corner gather (Triangle) at our GARDEN **facing the side wall** 5 times and count the POLLEN each
    time, then 5 times **facing the audience wall** for comparison. (With the real 9.7 in mouth, the sim gets 3
    facing the side wall only because of the placeholder.)
  - The numbers go into the Visualizer sim's `mona-shores.json` (`stickGuidePlaceholderIn` → a measured guide), and
    into `RobotDesign` here if the Java simulator models the stick.

## Why Auto drives slowly (Fruitport, 21 Nov: both robots)

At Fruitport every Auto path sped up 2–3× slower than the same robot under a driver: 3 → 30 in/s
took 0.6–1.1 s in Auto and 0.3–0.4 s at best in TeleOp, which even ramps its power. Pedro 3.0.2's
Foresight asks for full drive along the path whenever it is not braking (no speed or acceleration
caps are set), but it fits the heading correction (P 6.8 on 20245, 8.0 on 19429) and the path
correction into the wheels first, and the drive gets what is left. The match log now records what
Foresight asked for (`/Drive/Path/Drive`, `Heading`, `Correction`, `TargetInPerSec`) and what each
wheel got (`/Drive/WheelPower/*`). Same fresh battery for every run; pull the logs after.

- [ ] **Any Auto, three runs, each robot.** **Look at:** while `/Drive/Path/Drive` is 1, are the
      `/Drive/WheelPower/*` near 1? **If not**, and `/Drive/Path/Heading` is large, the heading
      gain is taking the power: re-run the Foresight Tuner's heading step, or lower
      `headingFeedback` and see if paths still finish on heading. **If the wheels are near 1** and the
      robot still speeds up slowly, it is electrical: compare `/Robot/BatteryVolts` with the
      launcher spinning and the launcher off.
- [ ] **The drive-first switch (`DriveSubsystem.drivePriorityOnPaths`, off; 22 Nov 2026).** In the
      20–21 Nov logs a path that barely turns went 3 → 20 in/s in 0.26–0.28 s, one turning 90° in
      0.33–0.37 s, and the 180° hops by the SCORING FLOWER 0.73–1.63 s. Pedro fits heading power into
      the wheels before the drive. On, the drive goes first until the robot is
      `drivePriorityHeadingToleranceDeg` (25) behind its heading. Same fresh battery: R-Solo 3 times
      off, then 3 times on (Panels, no reload). **Good:** `read_logs.py legs` shows the LEFT_AUTO_HIVE ↔
      SCORING_FLOWER_STAGING legs (median 1.40 and 1.32 s on 21 Nov) shorter, the volleys still
      fire into the CELL, and the FLOWER picks still square up. **Stop:** a path overshoots its turn
      or wobbles at its end, or a volley's gate waits longer for the settle → off, and bring the logs
      back; try 15 before giving up on it.
- [ ] **Battery sag warning (`opmodes/BatterySag`, 22 Nov 2026).** A run whose steady voltage averages
      under 10.0 V while it runs logs `battery sagging: …`; the next INIT with the same battery (INIT
      not 0.3 V or more higher) shows `last run averaged … V under load … Swap it` on the INIT page.
      Run any Auto on a part-used practice battery, then INIT again without swapping. **Good:** the
      warning appears only if the log's `battery sagging` event did, and goes away after a swap.
      **Stop:** it warns after a swap, or never on a battery that dipped near 6 V → bring the log.
      20245's 11:28 and 12:56 R-Solo on 21 Nov dipped to 5.9 and 6.1 V: check that battery and its
      leads and connector.
- [ ] **One straight 72 in path vs full stick**, launcher off, same battery: 3 → 30 in/s time and
      top speed for each. **Good:** within about 20% of each other. **Stop:** Pedro is still 2×
      slower with the wheels at 1 → note it for the issue.

## The new launch speed table (18 Nov, measured on 20245)

`LaunchSpeedTable` now holds 12 rows measured on 20245 on 18 Nov (35 to 74 in), and both robots'
`robotOffsetTicksPerSecond` lines are gone from `RobotDifferences`.

- [ ] **20245: one volley at three ranges** (about 40, 51 and 63 in), turret LOCKED, Circle, speed
      table ON, no trim. **Good:** 4 of 4 at each. **Stop:** a range misses the same way twice →
      note the range and which way, and its speed then.
- [ ] **Right-start Autos fire their preloads from `RIGHT_AUTO_HIVE`** (19 Nov): R-Solo,
      R-Clockwise, R-LeftUnderHive and R-NoCross now drive `RIGHT_START` → `RIGHT_AUTO_HIVE` (about
      13 in, 1.1 s) as they spin up, and fire there, since the preloads from `RIGHT_START` went long.
      Run R-Solo on 20245 and push the log. **Good:** the `launcher: speed table` line says about
      40 in and 1495 ticks/s, the gate opens as the drive ends, 4 of 4 go in. **Stop:** short or
      long → note which, and the range and speed the line gave.
- [ ] **Volley history on the Driver Station** (19 Nov): in an Auto the Match page lists each
      volley above the step trace (`1) 2.0 s · 4 shots · 40 in camera · 1495 ticks/s · dip 180`)
      under a `Volleys: …` summary; in Basic Drive the same list is on the Robot page, under
      "Last shot". At STOP every volley goes to the match log as a `volley …` event. **Good:** one
      line per volley, the shot count matches what left the robot. **Stop:** one volley split in
      two (shots more than 1.5 s apart: `VolleyHistory.VOLLEY_GAP_S`) or two run together → note it.
- [ ] **Speed table during a moving feed** (`TeleOpConfig.speedTableDuringFeed`, 20 Nov, off,
      not driven). Off, the launch speed is held from gate open to feed end: on 19 Nov 19429 held
      1507 ticks/s from 48 in while the driver drove to 52–55 in (table: 1530–1550). Basic Drive,
      loaded, film the shots: hold Circle and drive slowly away from the CELL from about 45 to 60 in,
      five volleys with it off, then five with it on in Panels. **Good:** with it on the log has
      `speed table … during the feed` lines, the far balls land no shorter than the near ones, and
      the shot count matches the video. **Stop:** shots left uncounted with it on (the detector
      reseeds on each change) → leave it off and note the count against the video.
- [ ] **19429, when it is back:** the same three volleys. Its old −25 offset matches the new rows
      within about 5 ticks/s from 42 to 55 in, so it starts at 0. **Stop:** long or short at every
      range by the same amount → that amount is its new `RobotDifferences` offset line.

## Loop time before the State Championship (Fruitport logs, 22 Nov)

From the 15 Fruitport and 17 Belding match logs ([PR: launcher resend stagger]). Auto's loop is a
median 20 ms on both robots at both events; the subsystems' updates are 18 of it (drive 9, feeder
4.1, which is the Expansion Hub's bulk read, colour sensor 1.5, launcher 1.3). Same fresh battery, HIVE upright.

- [ ] **20245's colour sensor (I2C bus 2, Control Hub):** at Fruitport one read in about 300 took
      76–103 ms instead of 6.4 (57 reads, 5–13 a match), and every loop over 100 ms on 20245 was one
      of them; 19429 had none, Belding 3. Reseat both ends of the sensor's cable, or swap the cable,
      then 2 min of Basic Drive with the intake running. **Good:** `read_logs.py series` of
      `/Loop/Subsystem/ColorSensorSubsystemMs` has no value over 30. **Stop:** still slow →
      swap the sensor (or 19429's onto 20245) to tell the cable from the sensor. The same reseat
      is the NECTAR gate's "20245's glitches" item below: one cable job covers both.
- [ ] **`LoopTimeBaseline` and one R-Solo, before and after** today's merges (#703–#708: FeedJamClear,
      the beam subsystem with no beams fitted, the battery sag check, `/Drive/Path/*` and
      `/Drive/WheelPower/*` logging) and the launcher resend stagger, on one robot: the Fruitport
      build, then master. **Good:** `/Robot/LoopMs` median within 0.5 ms (the merges add no hardware
      call; about 13 log channels and some logic), and `/Loop/Subsystem/LauncherSubsystemMs` no longer
      shows 8–9 ms loops every 250 ms while spinning, only single 4–5 ms ones. **Stop:** the median up by
      more than 1 ms → the PR, with both logs.

## Human NECTAR in AUTO: L-RightUnderHive's NECTAR shot (either robot, a NECTAR of each colour, a second person, the phone)

Master's R-RightUnderHive with L-RightUnderHive (both NECTARs, PR #792).
**NECTAR 1:** once LEFT is up, L lights the alliance colour (`CallNectar`), turns on the spot at `LEFT_AUTO_OFFSET` to
215° (`NECTAR_LEFT_CATCH`: its intake at the LOADING ZONE, the turret on the LEFT CELL about 84° left of forward), fires its
preloads there turret-aimed (`LaunchAllAimed`, `kit.commandAwayFromPark`) while the human player rolls the NECTAR TIP 1
earned, holds with the intake on (`CatchNectar`) until `NectarIn` or at most 2.5 s, fires it at LEFT (`LaunchOneAimed`)
and leaves for the WALL FLOWER. **NECTAR 2:** after its WALL FLOWER volley at `RIGHT_AUTO_OFFSET`, L lights again, turns
to 109° (`NECTAR_RIGHT_CATCH`), holds until `NectarIn` or 26.0 s, fires it at RIGHT (the turret about 45° right) and
parks at `L_WALL_PARK`; R, if RIGHT is already up when it arrives, fires and parks at `LEFT_PARK` back under the HIVE.
There is no INIT row to set (the old `FLOWER load` row is gone: R always takes TIP 3). None of it
has run on a robot. Simulated at Fruitport rates with FLOWER picks 4 of 4 and no feed jams: 91 of 120 three-TIP runs,
every one parked, one contact; the failures are NECTARs not caught (NECTAR 1 82 of 120, NECTAR 2 71 of 108) with a
missed shot, so the checks below in this order decide it.
**Clockwise takes NECTAR too** (draft #797, promoted 28 Nov 2026): R-Clockwise at `NECTAR_LEFT_CATCH` (receive until 16.2 s), L-Clockwise at `NECTAR_RIGHT_CATCH` (until 24 s); the checks below cover both, and the pair's first run together waits on them.
**L-NoCross takes NECTAR 1 too** (drafts #800 and #805, promoted 28 Nov 2026): after TIP 1 it turns from `L_NOCROSS_OBSERVE` onto `NECTAR_LEFT_CATCH`, fires its preloads there turret-aimed, holds until 12 s and fires the NECTAR at LEFT, then picks the SCORING FLOWER and fires it turret-aimed from `L_NOCROSS_OBSERVE` (290°), or, when no NECTAR came by 12 s or the NECTAR row is OFF, locked from `LEFT_AUTO_HIVE` (30 Nov 2026); the checks below cover it, and its first run beside R-NoCross waits on them. (The 342° turret swing the simulator logged before that last volley was the simulator's own turret model, fixed in #812; the robot's turret holds its arc's edge.)

- [ ] **The LEFT offset volley against `LEFT_AUTO_HIVE`** (decides the shared LEFT NECTAR spot). HIVE
      upright with the LEFT CELL set up, 4 POLLEN a volley, phone filming the CELL. **A:** 5 volleys from
      `LEFT_AUTO_HIVE`, locked forward, as the Autos fire there today (L-NoCross's preloads). **B:** 5 volleys
      from `NECTAR_LEFT_CATCH` (40.2, 120.8, 215°), turret-aimed about 84° left of forward, as L-RightUnderHive,
      R-Solo, R-LeftUnderHive and R-Clockwise fire there; someone rolls a NECTAR into the intake
      during the last 3, to check a piece coming in does not upset the feed. **Record** balls in of 20 for each,
      and whether the misses go long, short or wide. **Good:** B within 1 ball of A → the spot stays.
      **Tune:** B 2 to 3 worse → a session tries a `LaunchSpeedTable` fix for that range and turret angle,
      and B runs once more. **Stop:** still worse → the shared LEFT spot moves toward the HIVE, and every
      Auto that uses it is re-simulated (L-RightUnderHive is the hard one: R stands by `LEFT_AUTO_HIVE` then).
- [ ] **The colour sensor reads a rolled NECTAR at the entrance, during and after a volley.** Basic Drive,
      alliance set, intake on: roll our NECTAR in from 30 in, ten times with the lane empty and the launcher
      idle, ten with the launcher at speed just after a volley (the wheels still spinning down, the feeder
      just stopped). **Good:** the lane shows it as ours every time (`read_logs.py series <log> /Events |
      grep "NECTAR in"`, and the Robot page's lane letters), no reject burst. **Stop:** one read as the other
      alliance's or as unknown → the gate stays shut and L carries it, which is safe, but the shot is lost:
      the log's hue and brightness to the PR.
- [ ] **The one-ball feed is long enough, and the shot is counted.** A two-card test Auto, one NECTAR in the
      lane, `LaunchOneAimed` at a spot that aims the turret about 80° left; five times, filmed. **Good:** the
      ball leaves every time, and the log says `LaunchOneAimed fed … (…, ended at the last counted shot): 1
      shots detected` in under 1.2 s. **Tune:** it ends on its 1.2 s backstop with the ball already gone →
      the dip detector missed a lone NECTAR (`read_logs.py launcher`); the ball is still in the lane at the
      backstop → raise `LaunchCards.launchOneAimedFeedS`. `LaunchOne` itself still feeds 0.5 s
      (`launchOneFeedS`, never measured), shorter than the 0.75 to 0.85 s from gate to first ball: with one
      piece and a shut gate it probably fires nothing. Try it five times and put the number that works in a PR.
- [ ] **The light tells the human player when to roll** (`claude/nectar-light`). The draft L alone, five runs,
      the human player at the LOADING ZONE. **Good:** as L starts its turn to 215° (`CallNectar`) the light
      flashes the alliance's colour at 2 Hz, through the volley, flashes faster (4 Hz) from 1.5 s into the hold
      (`IndicatorSubsystem.NECTAR_FAST_AFTER_MS`), and goes dark (or green, the NECTAR in) as the hold ends;
      the human player can see it from the zone and rolls on it. **Tune:** the fast flash comes too late to act
      on → lower `NECTAR_FAST_AFTER_MS` in Panels; nobody can tell the two rates apart → note it in the PR.
- [ ] **The turret holds the CELL through the turn, at about 84° left.** The draft L alone, five runs, filmed
      from above the turret. **Good:** `/Turret/…` shows the aim within 2° of the LEFT CELL from the end of
      the turn to the shot, inside the arc (the shot needs 5° of margin: `AutoLaunchSpots.AIMED_SHOT_ARC_MARGIN_DEG`),
      and the NECTAR goes in. **Stop:** `LaunchOneAimed: not firing, …` in the log (the hold dropped, the aim
      at the arc's edge, the pose not referenced) → the reason to the PR; the robot kept the NECTAR, as it should.
      **Never** run it with the turret locked forward expecting a shot: it refuses, by design, because home at
      215° points at the alliance wall and the human player.
- [ ] **A turn on the spot as a drawn path.** The draft's turn is a 0.6 in path that turns 84°. **Good:** it
      ends within 1 in and 2° of the drawn end in under 1 s (`read_logs.py legs`; the simulator gives it
      0.3 s, a real turn at 150°/s takes about 0.6). **Stop:** it wanders or takes over 1.5 s → say so in the PR.
- [ ] **The human player's release after TIP 1.** With the robot running the draft, the human releases the
      NECTAR low onto the LOADING ZONE tile as the CELL settles, rolled at the robot's intake (about 30 in
      away), and never before L has started turning (a ball at a robot that still holds 4, or at its side,
      is wasted). Ten runs: write down the seconds from TIP 1 settled to release and to the ball in the
      intake, and how many are in by 12.0 s. The simulator uses 1 s to release and about 2.4 s of roll,
      placeholders both. **Good:** 8 of 10 in the lane by 12.0 s. If most are in by 11 s, move the hold
      earlier in the Visualizer: each half second is L's margin at `RIGHT_AUTO_OFFSET`.
- [ ] **`PickNectar`, the drive-in grab, stays a placeholder.** If the roll proves unreliable and a still drop
      mid-zone is wanted instead: NECTAR's webcam HSV range (`PieceVisionSubsystem`, still -1), and a FLOWER
      pick that starts with one piece held stopping at four (feed one NECTAR in by hand, D-pad up at the WALL
      FLOWER, five times: 3 POLLEN come in and the light goes green).

- [ ] **The NECTAR roll reaches L, both NECTARs** (the draft above; the human player at the LOADING ZONE, L placed
      by hand). NECTAR 1: L at `NECTAR_LEFT_CATCH` (40.2, 120.8, 215°), released as L's light starts. NECTAR 2: L at
      `NECTAR_RIGHT_CATCH` (32.1, 17.0, 109°), a 76 in roll, released once TIP 2 has settled. Ten each, filmed.
      **Good:** caught 9 of 10 or better, within about 5 in of the intake's middle. **Record** the release to
      catch time and the misses' reason (short, wide, knocked by a loose piece). The simulator assumes 24 in/s, 2°
      spread, released 0.5 s after the cue: put the measured speed and spread in a PR (`humanAimRolls` in
      `TeamCode/sim-requests/r-right-under-hive.json`). **If 76 in does not reach:** the NECTAR 2 hold has a 20 to
      30 in drive-forward version, one parameter away (the study's scripts); check the intake runs on that drive.
- [ ] **Shots from 51 in stay in.** From `RIGHT_AUTO_OFFSET` and `R_RIGHT_CATCH`, a volley of 4, five volleys each,
      filmed. **Record** how many of 20 stay in. The simulator uses Belding's 0.90 there (Fruitport's Autos fired
      only from 39 in, 0.94), and most of its missed shots are long ones from here: the count goes in a PR
      (`FruitportCalibration.STAY_IN`'s 53.9 in row, or a new 51 in row).
- [ ] **The NECTAR 2 shot:** `LaunchOneAimed` from 109° at `NECTAR_RIGHT_CATCH`, the turret about 45° right of
      forward. Five times. **Good:** the NECTAR goes in and the log's `LaunchOneAimed fed … 1 shots detected`.
- [ ] **The NECTAR shot's speed boost** (20245 first, the fixed-wheel launcher with the flat hood; NECTAR row ON;
      Panels → LauncherSubsystem → `nectarBoostTicksPerSecond`, 55 to start (mentor, 4 Dec 2026), 0 is off; branch
      `claude/launch-one-aimed-nectar-boost`). `LaunchOneAimed` asks for the launch speed plus this number, and
      nothing else does. From `NECTAR_LEFT_CATCH`, then from `NECTAR_RIGHT_CATCH`, fire the human player's NECTAR
      five times at each of 0, 55 and steps of 10 either side of 55, filmed. On 20245 the shot is the table + 35
      (its robot offset) + the boost: table + 90 at 55. **Good:** a boost
      at which the NECTAR goes in at both spots; take the middle of the boosts that score. The log's
      `LaunchOneAimed opened the gate, …, NECTAR boost N ticks/s` states what each shot ran, `launcher: … plus the
      NECTAR boost N: … ticks/s asked` the speed asked (from the `CatchNectar` hold on), and `launcher: NECTAR boost
      off, back to …` follows the card. **Check too:** the volley after the NECTAR shot is at its plain table speed
      and waits for it (no POLLEN flies long). **Report** the boost, per spot if they differ, and whether 19429
      needs another (a `RobotDifferences` line); the number goes to the PR. **Stop:** no boost up to 400 (the cap)
      scores: the NECTAR's miss is not speed alone, say where it lands.
- [ ] **20245's +35 launch speed offset** (same branch; `RobotDifferences`, `LaunchSpeedTable.robotOffsetTicksPerSecond`;
      from Brady's shooting on 3 Dec 2026: POLLEN always in at trim +30 to +40). The Match page reads
      `LAUNCH 0` with `robot +35` in the small footer, and **Brady's old trim numbers now read 35 lower** (his +40 is about +5).
      (a) Basic Drive, trim at 0: POLLEN scores from the usual marks, five loads. (b) The same with a NECTAR load and
      Cross held (the check below). (c) An Auto (R-Solo, then one paired Auto): every `LaunchAll` volley still scores
      with the +35 on it; the log's `launcher: speed table … robot offset +35 in it` shows it. **Good:** all
      three with the trim left at 0. **Stop:** POLLEN goes long in the Auto or from the far marks: say from which
      spots and by how much trim it came back, and the offset changes in its `RobotDifferences` line. 19429 stays
      at 0 until someone shoots it.
- [ ] **The operator's NECTAR boost in TeleOp** (same branch and number; Basic Drive, 20245 first, a load of NECTAR
      only, HIVE upright). The operator holds Cross, the Match page shows `NECTAR BOOST +N`, the launcher line
      goes back to READY, then the driver fires (Circle). From each spot where POLLEN scores without the boost
      (35, 45 and 53 in, and one long shot), five NECTAR loads with the boost held and two without. **Good:** the
      NECTAR scores with it held from the spots POLLEN scores from without it, and a POLLEN load right after,
      button up, still scores. The log's `fire (…): … NECTAR boost held +N` and `NECTAR boost held: …` / `let go`
      lines say what each volley ran. **Report** the boost found, whether it is the Auto shot's, and whether it
      holds over the ranges (if the far spots want more, say by how much: one number may not do). **Stop:** the
      operator cannot hold it and trim at once: say which button it should be instead.
- [ ] **R's park back under the HIVE** (`R_RIGHT_CATCH` nose first to `LEFT_PARK`). Five runs, filmed from the end
      of the field. **Good:** about 4.1 s, clear of the HIVE's foot bar (2.2 in in the plan) and short of the centre
      line (1.2 in). **Stop:** it touches the foot bar or reaches over the line: the clearance to the PR, and the
      NECTAR 2 draft does not go to an event until the path is moved.
- [ ] **A volley that fires nothing with balls in the lane** (any Auto, any run): count it with the volleys it was
      among. The simulator assumes no feed jams (`BeldingCalibration.feedJamChance` 0): at 10% a volley the pair's
      three-TIP runs fall from 91 to 50 of 120, so the real rate matters. The count goes in a PR.
- [ ] **R-LeftUnderHive's catch on `NECTAR_LEFT_CATCH`** (R arrives with its WALL FLOWER load at about 11.4 s, turns to 215°, fires it at LEFT aimed, holds to 14.5 s): the same roll as L's NECTAR 1, five runs beside L-LeftUnderHive, filmed. **Good:** in by 14.5 s and fired at LEFT, R away to the SCORING FLOWER before 16 s.
- [ ] **Then the whole pair, filmed,** a human player for both NECTARs: five runs,
      the match logs pulled (`tools/pull-logs`).

## The NECTAR gate (Fruitport, 21 Nov): before the State Championship

We may launch only our own alliance's NECTAR (the other alliance's is a penalty: G408, as the
simulator reads it). From the 15 Fruitport match logs ([PR #709](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/709)): in Q-11, 20245 on BLUE
saw a red NECTAR clearly (hue 14°, brightness 0.97), burst twice, and launched it 7.5 s later: the
NECTAR had ended up inside the lane, reading only 0.02 there, below the 0.05 the reject counted. And
20245's sensor gave 92 glitch readings (brightness 1.00, red 1.0), two of which fired a reject at
nothing on BLUE (Q-20). Now a glitch decides nothing (`maxPlausibleChannel`); an uncertain piece is
wrong (`rejectDoubtDeg`, nearest colour, ties wrong); one reading starts a burst
(`rejectAfterReadings` 1); and from a wrong sighting until the piece is seen leaving outward or
an eject runs (`wrongNectarEjectClearS` 1.0, a guess), **the feed gate stays shut**
(`shutGateOnWrongNectar`) and the Match page says `WRONG NECTAR may be in the lane: gate shut.
EJECT to clear`. 19429's "keep only POLLEN" line is gone, so it now keeps its own NECTAR as 20245
does. Run this on **both robots**, 19429 first (it has never kept NECTAR).

- [ ] **Own NECTAR kept, the other spat out, the gate holds** (Basic Drive, intake on, Panels
      open on `ColorSensorSubsystem`, phone filming the intake). As RED (X/B in INIT), feed in by
      hand ten each: red NECTAR, POLLEN, blue NECTAR; then the same as BLUE with the colours swapped.
      Feed some slowly and half-covered, and some fast. **Good:** every own NECTAR and every POLLEN
      stays in and fires; every wrong NECTAR comes back out with a `Lane: REJECT` event, its
      `Lane: a wrong NECTAR may be in the lane` event, then `Lane: wrong NECTAR seen leaving
      outward` within about 1.5 s; a fire meanwhile logs `Feed gate: a feed asked, kept SHUT` and
      nothing leaves. **Stop:** an own NECTAR or a POLLEN spat out → the event's hue says which
      range or `rejectDoubtDeg` is too wide; to lock a robot out of NECTAR for a match, Panels
      `rejectAllNectar` on (on 19429 put back its line: `differs(TEAM_19429, "Keeps only POLLEN …",
      () -> ColorSensorSubsystem.rejectAllNectar = true)`).
- [ ] **A wrong NECTAR pushed in past the sensor is never launched.** As BLUE, push a red NECTAR
      by hand through the entrance into the lane behind two POLLEN, then hold Circle. **Good:** the
      Match page shows the gate shut, nothing fires; the driver's eject held about 1 s brings the
      NECTAR out and the gate opens (`cleared by an eject`). **Tune:** a full lane's eject needs
      longer to bring the last piece past the sensor → raise `wrongNectarEjectClearS`.
- [ ] **The gate shutting mid-feed does no harm.** Start a 4-POLLEN volley and drop a wrong NECTAR
      into the intake as it fires. **Good:** the gate closes, the plate does not jam on a ball or
      throw one, and the next feed (after an eject) fires the rest. **Stop:** it pinches a ball →
      say so on the PR; the gate may need to wait for the shot in progress.
- [ ] **20245's glitches.** The match log's `Lane: colour sensor glitch ignored` events: 20245 had
      4 to 24 a match at Fruitport, 19429 none. Reseat the colour sensor's I2C cable on 20245 and
      look again; a cable or port fault is the likely cause.
- [ ] **A bench with the other NECTAR on purpose** (Launch Test with a NECTAR) finds the gate
      shut: Panels `shutGateOnWrongNectar` off for that bench, on again after.

## 19429's feed jams (Fruitport, 21 Nov): before the State Championship

From the 7 Fruitport match logs and the per-match video reviews (PR with `FeedJamClear`). 19429
stuck in 22 feeds of its match and practice logs, 20245 in 1 of 37 logs. Two signatures, both with
the gate open, the launcher at speed (no wheel stall and no brownout in any of them: every wheel
drop below 1000 ticks/s was the driver's eject reversing the launcher) and a piece sitting under
the lane's entry sensor: **(a) entry wedge**, the roller grinding at 3.6–10 A on the piece at the
entry (M-6's preloads 2 of 4, M-6 A 17.5 and T 15.2, Q-39 A 23.6, Q-2 A 23.3); **(b) stack still,
roller free** at 0.3 A, the feeder never loaded (M-1's 4 preloads, gate open 3.5 s, 0 out; Q-23
T 88–104). Each time the driver's eject freed it and the next feed fired. The 18 Nov "Feed jam"
step below was never ticked: this is the same fault.

- [ ] **Find where it binds** (cover off, phone filming the lane from the side, slow motion).
      Load 4 POLLEN, sit 3 minutes as a long INIT does, then **Bench: Launch Test** and fire; ten
      times, half with the 4th piece pushed in hard by hand. **Good:** all 4 leave every time.
      **Stop:** note where the last piece stops: between the roller/stars and the prefeed wheel
      (signature a), or the stack at the prefeed or the gate (b), and fix the guide or spacing there.
- [ ] **Right star wheel turns inward.** `IntakeSubsystem.starsRightReversed` is still the
      13 Nov guess. Intake on, watch both star wheels. **Good:** both turn a piece inward.
      **Stop:** the right one turns outward → flip it in Panels and add a `RobotDifferences` line.
- [ ] **Gate opens fully with a load.** With 4 POLLEN in, fire and watch the gate: the servo is
      sent 1.0 but nothing reads where it went. **Stop:** it stays part-closed on the first piece.
- [ ] **A stuck feed backs itself out** (`FeedJamClear`; `IntakeSubsystem.clearFeedJam`, on). A
      feed with the piece at the entry still and no shot for 1.2 s (`feedJamMs`) backs the roller,
      the stars and the prefeed out for 0.25 s (`feedJamBackMs`), at most twice a feed. Make a jam
      as above, or hold the last piece by hand, and fire. **Good:** the log says `feed: stuck …
      backing the lane out, clear N`, the piece then feeds, and a normal volley never logs it.
      **Stop:** it throws a piece out of the intake, or does not free the jam → try 400 ms, then
      note what the eject does that this does not (it also reverses the feeder and the launcher).

## TeleOp cycle switches (Basic Drive practice, either robot): before the State Championship

From the cycle work on the Fruitport logs (`doc/drive-team-cycle-playbook.md`). Run the playbook's
drill, and after each run `python3 tools/pull-logs/read_logs.py cycles <log>`.

- [ ] **Launcher idles at PLAY** (`TeleOpConfig.idleAtPlay`, on). At PLAY the log says `launcher:
      idle (1495 ticks/s)` and the wheels spin. The first fire press says `launcher …/… ticks/s`
      near 1495, not `0/`. **Stop:** anything moves before PLAY → switch it off and report it.
- [ ] **Full-load rule** (`TeleOpConfig.fullLoadGate`, off). Turn it on in Panels. Press fire with 3
      in the lane: the Match page's alert says `WAITING FOR 4`, the intake keeps running, and the volley
      goes the moment the light goes green. Held 1 s with no 4th piece, it fires the 3. **Good:** the
      log has `fire: held back (full load)` and `fire: let through after …` lines, and the `cycles`
      pieces column reads 4 more often than with it off. **Stop:** a volley stops after its first ball
      (the rule must never cut a feed) → off, and report it.
- [ ] **Practice readout** (`TeleOpConfig.practiceReadout`, off; PR for the drill readout). Turn it on in
      Panels, drive one 2-min round of the drill. **Good:** each time the light goes green the Match page's
      top reads `PICK-UP x s (N in)` in green (amber `PICK-UP` when fired short of green), each volley adds
      `CYCLE x s · N balls` with its split under it and the best and median under that, and the numbers
      match `read_logs.py cycles` on the same log to 0.1 s (`read_logs.py practice <log>` lists the robot's
      own lines beside it). **Check:** a fire at an empty lane adds no cycle (the next one says `+1 empty
      feed`); the Match page still fits with the readout on (nothing below the aim trim cut off).
      **Stop:** a loop-time rise on the Match page's `LOOP` line with it on → off, and report it.
- [ ] **Shot line.** `RANGE` reads the tape-measured distance to our CELL within a few inches, `RANGE --`
      (amber) with no CELL in view and no pose; after a shot `L` shows the launch target and `F` the feeder's
      speed (`F--` on 19429, no feeder encoder). **Then** try `TeleOpConfig.holdFireAtDownCell`: fire at a down CELL waits 1 s and
      then fires, and the page's alert says `OUR CELL IS DOWN` meanwhile.
- [ ] **Turret drop alert.** Hold the turret still by hand while it aims (it drops its hold after 0.7 s).
      **Good:** the Match page's alert reads `TURRET: TOGGLE AIM`, and one AIM / LOCKED toggle
      brings the turret back. (19429 dropped its hold 0.7 s into one Fruitport TeleOp and fired blind
      for the rest of it, with the turret driven at full power and its encoder not moving: find why,
      in the jam check above or on Bench: Turret.)

## Carried over from the November lists (6 Dec 2026)

The 3–18 Nov work order (Belding, Fruitport, "Tonight (18 Nov)", §0–§9) is gone; git has it. These are its open items
that still matter for States.

- [ ] **Pinpoint cable and `FAULT_BAD_READ`, both robots.** Every Belding match had read faults. Reseat the cable,
      then `read_logs.py summary` on a practice log. **Good:** no fault lines, or fewer than one a minute.
- [ ] **Launcher wheel encoder cables, both robots.** A wheel read no speed while spinning in one Belding match.
      **Good:** both wheels' speeds in every log (`/Launcher/LeftTicksPerSecond`, `Right…`), no "encoder" events.
- [ ] **19429's left launcher axle has play** (seen 6 Nov; a spacer missing). **Good:** no play by hand before States.
- [ ] **On a tired battery** (11.5 V or less resting): 5 spin-ups from rest and 2 volleys, Bench: Launch Test.
      **Good:** at speed in under about 0.8 s, the feeder still at its target (see the battery check in
      [One launcher speed](#one-launcher-speed-for-pollen-and-nectar-the-feed-speed-4-dec-2026-20245-first-bench-launch-test-panels-open-one-launch-spot-fresh-battery)).
- [ ] **Corner reset on blue** (the reset corners are measured on red and turned): hold the reset at a blue corner.
      **Good:** the pose lands on the corner, and field-centric forward is blue's driver forward.
- [ ] **Drive by hand once the Pinpoint is lost** (the Match page shows "Pinpoint lost"): each driver once.
      **Good:** they finish the cycle robot-centric without help.
- [ ] **The event loop, laptop Wi-Fi off:** Visualizer open from the night before, `tools/pull-logs` from the robot's
      Wi-Fi, logs pushed once back online. **Good:** a match's logs on GitHub within the hour.

## On the board, not for this visit

Lessons, spikes, design work and features still to build. Each needs the robot eventually; none is
one test at one meeting.

- Build first, then test: [#261] localized-at-a-glance on the DS, [#182] Auto wait limits in Panels,
  [#141] HIVE state in the match log, [#239] deleting confirmed logs from the hub, [#251] Auto stick
  cards (partly overtaken by #378).
- Hardware and design: [#213] beam-break lane sensor, [#169] turret OctoQuad, [#164] the transfer,
  [#172] clean-sheet chassis, [#158] spill hook spike, [#179] fixed stick spike.
- Measurement projects: [#155] timing facts (#384 measured some from logs), [#147] filming spills.
- HIVE lessons and demo: [#126] series, [#127], [#128], [#129], [#133], [#156].
- Workstream: [#78] Pedro tuning.

[S1]: robot-session-1.md#at-the-robot-in-order
[S2 §1]: robot-session-2.md#at-the-robot-in-order
[S2 §8]: robot-session-2.md#at-the-robot-in-order
[S3 Before]: robot-session-3.md#before-leaving-the-laptop
[S3 §2]: robot-session-3.md#at-the-robot-in-order
[S4]: robot-session-4.md#at-the-robot-in-order
[S4 Before]: robot-session-4.md#before-leaving-the-laptop
[S4 §1]: robot-session-4.md#at-the-robot-in-order
[S4 §2]: robot-session-4.md#at-the-robot-in-order
[S4 §3]: robot-session-4.md#at-the-robot-in-order
[S4 §4]: robot-session-4.md#at-the-robot-in-order
[S4 §6]: robot-session-4.md#at-the-robot-in-order
[S4 §7]: robot-session-4.md#at-the-robot-in-order
[S4 §9]: robot-session-4.md#at-the-robot-in-order
[S5]: robot-session-5.md
[S5 Before]: robot-session-5.md#before-leaving-the-laptop
[S5 At the robot]: robot-session-5.md#at-the-robot-in-order
[S5 §3-5]: robot-session-5.md#at-the-robot-in-order
[S5 §1]: robot-session-5.md#at-the-robot-in-order
[S5 §2]: robot-session-5.md#at-the-robot-in-order
[S5 §6–7]: robot-session-5.md#at-the-robot-in-order
[S5 seam §2]: robot-session-5.md#also-with-an-auto-on-the-field-the-drive-to-pick-seam-pr-378
[S5 seam §4]: robot-session-5.md#also-with-an-auto-on-the-field-the-drive-to-pick-seam-pr-378
[S5 seam §5]: robot-session-5.md#also-with-an-auto-on-the-field-the-drive-to-pick-seam-pr-378
[handoff]: ../.claude/handoff/20245-camera-calibration.md
[Visualizer PR #44]: https://github.com/Mona-Shores-FTC-Robotics/Visualizer/pull/44
[PR #262]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/262
[PR #267]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/267
[PR #270]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/270
[PR #273]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/273
[PR #275]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/275
[PR #279]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/279
[PR #280]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/280
[PR #281]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/281
[PR #294]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/294
[PR #299]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/299
[PR #307]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/307
[PR #321]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/321
[PR #323]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/323
[PR #324]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/324
[PR #327]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/327
[PR #329]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/329
[PR #333]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/333
[PR #334]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/334
[PR #353]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/353
[PR #354]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/354
[PR #356]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/356
[PR #360]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/360
[PR #361]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/361
[PR #372]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/372
[PR #373]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/373
[PR #374]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/374
[PR #375]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/375
[PR #377]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/377
[PR #378]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/378
[PR #384]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/384
[PR #387]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/387
[PR #391]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/391
[PR #422]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/422
[PR #423]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/423
[PR #536]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/536
[PR #425]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/425
[PR #427]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/427
[PR #430]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/430
[PR #492]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/492
[PR #644]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/644
[PR #728]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/728
[PR #729]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/729
[#33]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/33
[#62]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/62
[#429]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/429
[#78]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/78
[#126]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/126
[#127]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/127
[#128]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/128
[#129]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/129
[#133]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/133
[#141]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/141
[#147]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/147
[#155]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/155
[#156]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/156
[#158]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/158
[#164]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/164
[#169]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/169
[#172]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/172
[#175]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/175
[#179]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/179
[#182]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/182
[#213]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/213
[#239]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/239
[#251]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/251
[#255]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/255
[#261]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/issues/261

[#504]: https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/504
