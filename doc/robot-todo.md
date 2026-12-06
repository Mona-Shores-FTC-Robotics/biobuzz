# Robot to-do: everything waiting on the real robot

**This is the only list of what waits on the robot.** A finished item comes off this list (delete
the line in a PR) and its result goes to the issue or PR in its source link, not here. A PR that
needs a robot check adds a line here, in the group with the same setup, instead of writing a new
session doc. Long procedures stay in their session doc or PR; this list links to them.

Built 3 Nov 2026 for the mentor's lab visit, from `doc/robot-session-1.md` to `-5.md`, the open
`needs:robot` issues, and the robot checks in PRs merged since 29 Oct. **No session doc checkbox
was ever ticked**, so nothing here is assumed done. Where the repo has evidence that an item already
ran, the line says *likely done* and why: strike it if so.

Trimmed 4 Nov against the earlier 20245 logs. The 5 Nov review subsequently found
R-Solo running build `733501e`, with the fourth-shot cutoff active and the park settling
at about 28.5 s. Earlier claims that nothing after PR #422 had run are superseded;
this is not a claim that every unchecked item below has passed.

## Next robot session: the top 4 (28 Nov 2026, mentor)

Everything below waits on the robot; these four settle the decisions in flight, in this order. Each
says what it decides. Take a line off here when its item below is done.

1. **The LEFT offset volley against `LEFT_AUTO_HIVE`** ("Human NECTAR in AUTO" below). Decides whether
   the shared LEFT NECTAR spot stays where it is, which every NECTAR Auto uses.
2. **The NECTAR roll reaches the intake, 9 of 10** (same group). Decides whether the human-NECTAR plans
   are real at all, and gives the simulator its roll speed.
3. **The colour sensor reads a rolled NECTAR right after a volley** (same group). A misread keeps the
   gate shut and loses the NECTAR shot.
4. **`LaunchOneAimed` feeds and counts one ball** (same group). Every NECTAR shot is this card.

## 20245's turret aims from two tags only, back on kP 0.02 (5 Dec 2026, 20245, Basic Drive, HIVE upright; PR: turret aims from two tags)

On 5 Dec the camera's one-tag aim (-7.8 deg) and its two-tag aim (-1.1, odometry -0.9) took turns
5 to 11 times a second at RIGHT_START, and the turret chased them (the twitch). kP 0.005 hid it by
leaving the turret unable to move (330 s at 0.11 to 0.12 power, not a degree). Now a one-tag sighting
is passed over for odometry, and 20245 is back on the shared kP 0.02, tolerance 2, still 5.

- [ ] **The hold:** AIM, robot still at RIGHT_START 30 s, then a few volleys. **Good:**
      `read_logs.py hold` shows rms under 2 deg and under 10% outside; `/Turret/TargetDeg` stays within
      ±0.5 deg while still; at 30 or more of 35 shots the turret is within 2 deg of its target. **Bad**
      (rocking with a steady target): set kP 0.012 in Panels and say so in the PR.
- [ ] **Re-trim `aimOffsetDeg` (7):** the turret sat 5.4 deg clockwise of the true aim on 5 Dec, so
      shots move about 5 deg counter-clockwise now. If they sit to one side, re-trim it in Panels
      (expect it to come down, by up to about 5) and update 20245's `RobotDifferences` line.
- [ ] **The floor (Bench: Turret):** a steady +0.09, +0.10 and +0.12, each way. **Good:** it turns at
      0.09 as on 17 Nov. If it needs more, set `minPower` to the least that turns it steadily.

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

## An Auto's 4-POLLEN volley takes its own speed (6 Dec 2026, each robot, Basic Drive at the Auto's launch spot, about 52 in, fresh battery; PR: POLLEN-only Auto launch speed)

LAUNCHING DATA (6 Dec): POLLEN and NECTAR want different speeds. An Auto with NECTAR OFF (or no NECTAR row) rejects
every NECTAR, so its `LaunchAll` volleys are 4 POLLEN for certain; `LaunchSpeedTable.pollenOnlyOffsetTicksPerSecond`
replaces the robot offset (+115) for those volleys only. It is NaN (not measured: the +115 stays) until this test.

- [ ] **Step the speed down with 4 POLLEN.** Basic Drive, not Launch Test (Launch Test skips the table and the +115).
      Park on the Auto's launch spot (about 52 in), 4 POLLEN a volley, 5 volleys at trim 0, then trim down 20, 40 and
      60 ticks/s (the Match page shows the trim), 5 volleys each. Mark every ball M (made), U (over), D (short), L, R.
      **Good:** the setting with the most made, the over-the-top misses gone. Write its total offset (+115 plus the trim)
      on that robot's `RobotDifferences` line as `LaunchSpeedTable.pollenOnlyOffsetTicksPerSecond`.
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
- [ ] **Leaves only with a fast feed:** the 1.0 mm leaves need POLLEN leaving the feeders at about 1.6 to 1.8 m/s; with
      a slowed feed (above) they stay in the bag. If ever fitted: drop each down its slot 3 mm toward +U, slide it back,
      it drops 1 mm into the lock; pull them if any ball stops in the column.

## The launcher hood (2 Dec 2026, the robot it is fitted on, HIVE upright; `cad/launcher-hood/`, hood A first)

- [ ] **Hood A fits where the Fruitport hood was.** Same side plates, same screws. **Good:** the plates bolt to the
      hood and their feet to the turret, the homing switch still finds its magnet at the same angle, and the top is
      under 18 in with the turret at every angle of its INIT sweep (17.7 in by the CAD). **Stop:** a hole does not
      line up, or the top is over 17.9 in → say which on the PR; the part is built from the 2 Dec export.
- [ ] **The speed table's rows on the hood that is fitted.** `LaunchSpeedTable`'s rows were measured on the Fruitport
      hood. With the table off, re-measure each row as its Javadoc says (Square, trim until it scores, the middle
      of the speeds that score), POLLEN first, then a NECTAR at POLLEN's speed at 34.5, 39.2 and 52.5 in.
      **Good:** new rows from 34 to 55 in, written into `LaunchSpeedTable` in their own PR, and a NECTAR in at each.
      **Stop:** shots from 34 in arrive too flat → hood B; a POLLEN clears or clips the lip → hood C; a NECTAR is
      short or long at POLLEN's speed → say by how many ticks/s on the PR.

## The two-zone hoods E and F, the lower lip and the switch holes (4 Dec 2026, 20245, HIVE upright; `cad/launcher-hood/`, hood F first)

- [ ] **The old hood C's wear marks, before it comes off.** Measure down the face from the lip to the top and bottom
      of each mark. **Good:** the upper (POLLEN) mark ends above 31 mm and its top stops 4 mm or more short of the
      lip; the lower (NECTAR) mark starts below 39 mm. **Stop:** a mark crosses 35 mm, or POLLEN's reaches the lip
      → say the four numbers on the PR; the crease (`CREASE_H`) or the lip (`TOP_H`) in `parts.py` moves.
- [ ] **Under 18 in with the new lip.** Every hood's lip is 4 mm lower than the hood C that measured 18.0 to
      18.1 in. **Good:** 17.95 in or less at the lip, turret at every angle of its INIT sweep. **Stop:** more →
      sand the top flat until it is, and say how much came off.
- [ ] **The home switch on its two screws.** Two M3 screws into the 2.7 mm holes in the hood's back. **Good:** the
      switch sits flat, and **Check: Hardware** and an Auto's INIT sweep find the magnet as before. **Stop:** the
      holes do not match the switch → say its hole spacing; a zero that moved → `TurretSubsystem.homeSwitchOffsetDeg`.
- [ ] **Hood F: one setting for both pieces.** From the 45 in mark, NECTAR **without** the Cross boost. Raise
      `LaunchSpeedTable.robotOffsetTicksPerSecond` on Panels from 35 in steps of 10 until POLLEN stops falling
      short, then fire 10 of each at that setting, and again from 51 in. **Good:** both pieces in at one offset
      (the model puts it 20 to 45 above today's), written into `RobotDifferences` in its own PR. **Stop:** POLLEN
      wants more than 80 above today's, or NECTAR goes long before POLLEN is in → fit hood E and repeat at today's
      offset; say both results on the PR.
- [ ] **How a NECTAR leaves the wheels.** Film one from the side in slow motion, turret straight. **Good:** it rises
      straight, or leans forward, and by about how much: that picks the column of the README's table for D, E and F.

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
(`ColorSensorSubsystem.spot3Full`, 19429's `RobotDifferences` line); the entrance sensor keeps colours, count and
reject. Full TeamCode install (an XML changed), Activate.

- [ ] **Check: Hardware** lists `laneColorSensor` answering; INIT's Robot page shows "Spot 3 sensor" with a
      brightness that rises with a ball held under it. **Stop:** all zero → the wrong bus or unplugged.
- [ ] **Loop time:** `LoopTimeBaseline` before and after (a second I2C read when the sensors read). **Good:** within
      3 ms.
- [ ] **Bench: Lane Full, 6 loads, POLLEN and NECTAR:** each count's line reads `FULL n of n` at 4 and `0 of n` at
      1 to 3, beside the entrance's own tally. **Stop:** FULL at 3 (a third piece resting at spot 3, the layering) →
      note how often, and the spot-3 empty and parked brightness from the log (`/ColorSensor3/Alpha`), to set
      `spot3FullHoldS` or `spot3PresentAbove`.
- [ ] **Either sensor calls full (`spot3OrEntranceFull`, 19429's line, 2 Dec 2026): R-Solo ×3 and a TeleOp intake
      practice, watching the light.** **Good:** green before every volley of 4 after a FLOWER pick, never green with
      fewer (the drivers say so, or `read_logs.py fullcheck` on the logs). **Stop:** green with 3 in → note which
      volley; the log says which sensor called it (`/Lane/EntranceFull`, `/Lane/Spot3Full`).
- [ ] **A late ball gets out (`BeamBreakSubsystem.lateBallGraceS`, 2 Dec 2026):** when a volley's log has "a ball
      reached the gate late", the next dip comes before the feed ends and the robot parks empty (the light white).
      **Stop:** a ball still in after "(+0.6 s for a late ball)" → raise `lateBallGraceS`.
- [ ] **Full holds until a feed (`fullHoldsUntilFeed`, 19429's line, 2 Dec 2026):** in the same runs, the light
      stays green from the first green to the volley, never dropping out on the drive back from a FLOWER. **Stop:**
      green that never clears after a volley or an eject → bring the log.
- [ ] **Feed gate at 0.35** (19429's line, mentor 5 Dec; 0.75 from 1 Dec): Launch Test, gate shut holds a ball, opens cleanly.
- [ ] **Spot 3's colour, NECTAR (log only so far):** Bench: Lane Full, a few red and a few blue NECTARs each parked at
      spot 3 (the last ball of a load), POLLEN between; pull the log. **Good:** `/Lane/Spot3WouldReject` is 1 under
      every wrong NECTAR and never under a POLLEN or our own NECTAR (`/ColorSensor3/HueDeg`: POLLEN read 84° to 90°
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
- [ ] **Basic Drive, a Square launch spot:** drive to one, fire, and watch the same: no nudge mid-volley. A
      `dropped` line after a volley the driver drove during is expected (the fix no longer matches where the
      robot is).

## An empty FLOWER ends the dwell sooner (23 Nov 2026, either robot)

- [ ] **R-Solo with its SCORING FLOWER already empty**, three runs. **Good:** that pick's log line reads
      `DWELL 1.3x s (nothing came)` (not `2.0x s (dwellMs)`), and a pick at a loaded FLOWER still takes its
      pieces and dwells as before. **Stop:** a loaded FLOWER's pick ends at 1.3 s with pieces left in it →
      `FlowerPicker.dwell.dwellEmptyMs` 0 (off, as before) and bring the logs. [PR #724]

## 19429's FLOWER pick: FAST_PLUS, a second push only when nothing came in (5 Dec 2026, 19429)

- [ ] **R-Solo on 19429, at least 5 runs (10 picks, both FLOWERs), phone filming the intake.** Panels should read
      `FlowerPicker.routine` and `autoRoutine` FAST_PLUS with nothing typed (19429's `RobotDifferences` lines).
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
      (the Square spots, and one long shot), five NECTAR loads with the boost held and two without. **Good:** the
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

## Tonight (18 Nov): 19429, in this order

Each step stands alone: what to run, what good looks like, when to stop. Push the logs
(`tools/pull-logs`) after each step, so a session can read them. Nothing below has run on a robot.

1. **Feed jam.** On 17 Nov from about 18:59 to 19:25, 19429 fed for 3.5 s with the gate open, the
   feeder at full power and the launcher at speed, and fired **0** balls, three times (R-OutsideLane
   twice, Basic Drive once). Load 4 POLLEN, run **Bench: Launch Test**, fire 3 volleys, and watch
   the gate, the feeder wheel and the prefeed. **Good:** every volley sends all 4 out (the shot
   counter may say fewer: it misses shots, being fixed). **Stop:** a volley fires 0 or 1 → find
   what binds before any Auto runs; nothing after this step means anything until the feed works.
- [ ] Feed jam checked
2. **Pinpoint cable.** 19429 logged dozens of `Pinpoint: FAULT_BAD_READ` events on the 17 Nov
   evening. Reseat the Pinpoint's cable at both ends, run **Check: Hardware**, then Basic Drive for
   2 minutes of normal driving. **Good:** no `Pinpoint: FAULT_BAD_READ` in the log. **Stop:**
   faults again → swap the cable.
- [ ] Pinpoint cable checked
3. **Lane sensor with the black bottom plate.** Levels are `leaveBelow` 0.09 / `presentAbove`
   0.11 (`RobotDifferences`). With the plate the empty lane read 0.052 (17 Nov, one run). In Basic
   Drive: lane empty, intake on, 1 minute; then 4 POLLEN in one at a time; leave one parked at the
   sensor. Then INIT R-Solo with the 4 preloads loaded. **Good:** no "Lane sensor reads … empty"
   INIT warning; the lane count goes 1, 2, 3, 4; FULL only with 4 in. **Stop:** the warning shows,
   or FULL with fewer than 4 → push the logs; a session sets both levels from them.
- [ ] Lane sensor checked with the plate
4. **Camera mount: set from the Belding and Fruitport logs (22 Nov 2026), check only.** Both
   robots' forward/left came from `mountfit.py` (the localization-triage skill), which splits the
   camera from the field: 20245's are the shared `CameraMount` values, 19429's are its
   `RobotDifferences` line. Nothing to measure: Sloth Load, run any Auto and TeleOp as usual, pull
   the logs, and a session runs `mountfit.py` on them. **Good:** each robot's camera error within
   about ±0.3 in, and the start check's camera-minus-start about 1 in to the robot's left or less.
   **Stop:** a robot's error past ±0.5 in, or larger than before → push the logs, change nothing.
   The launch speed comes from the camera's range, so a mount change moves each speed by a few
   ticks/s (20245's forward moved 0.81 in): watch the first volleys at the Auto spots.
- [ ] Camera mounts checked in the next logs (Sloth Load first)
5. **Shooting at the Auto spots,** after the mount is in. The launch speed comes from the camera's
   range to the CELL, so a mount change moves every speed. HIVE upright with the CELL being shot
   **up**, 4 POLLEN each time, phone filming the CELL. Fire 5 volleys from each spot by running
   the Auto that fires there, stopping it after that volley:
   - `RIGHT_START`: R-Solo's preloads
   - `RIGHT_AUTO_HIVE`: R-Solo's second volley
   - `LEFT_AUTO_HIVE`: L-NoCross's preloads
   - `LEFT_AUTO_OFFSET`: R-LeftUnderHive's LEFT volley (set the LEFT CELL up by hand)

   Count balls in per volley from the video. **Good:** 4 of 4 in most volleys at every spot.
   **Stop:** one spot long or short every time → note it, with the robot; a session turns it into
   an offset for that robot (`RobotDifferences`) or a fix to one row of `LaunchSpeedTable`. Do
   not change speeds at the robot.
- [ ] Spot shooting: hits per volley written down for each spot
6. **Turret firing arc, both robots — optional.** The arc is ±90° on both robots
   (`TurretSubsystem.arcLeftDeg` / `arcRightDeg`), the mentor's judgement on 18 Nov 2026, not a
   hand measurement. Measure it only to check or widen that. Robot
   on its home mark, **Bench: Turret** in INIT (it reads the angle from the mark; nothing moves until
   PLAY), turret limp and turned by hand, a phone filming from above. Turn it left until a ball
   leaving the launcher would touch the robot (frame, intake, light, cables, the launcher's own
   side), back off 5°, and read the angle. The same to the right. Write down left and right for
   each robot. **Good:** both read 90° or more (90° stays). **Stop:** either side under 90° → tell
   the mentor; that robot gets its line in `RobotDifferences`.
- [ ] (Optional) Firing arc measured: 19429 left __° right __°, 20245 left __° right __°
7. **Circle follows the turret mode, both robots** (code in the Circle PR, not on the robot
   tonight). Basic Drive, HIVE upright with our CELL **up**, 4 POLLEN each time, phone filming the
   CELL. Operator's Triangle held 0.5 s to **LOCKED** (two rumble blips, Match page reads LOCKED): from three spots (the right launch spot, mid-field facing
   about 60° off the CELL, and near the far wall with the CELL behind-left), the driver holds Circle
   and does nothing else. **Good:** each time the robot turns onto the CELL by itself, the launcher
   spins up while it turns, and all 4 go once it is on (the match log's `fire (driver's Circle, aim
   then fire)` line, then the shot lines). Letting go mid-turn stops the turn and fires nothing; the
   right stick moved mid-turn hands the turn back and fires nothing. Then Triangle again to **AIM** (one blip): Circle
   fires as before (the turret points). The operator's Circle fires nothing in either mode, and the
   Controls page lists no operator fire. In INIT, Triangle held 1 s on either
   pad still discards a handoff (start fresh). **Stop:** it fires before it is on the CELL, or keeps turning
   after Circle is let go → push the log.
- [ ] Circle LOCKED: turned on and fired 4 from all three spots; AIM unchanged
8. **Operator trim step.** Basic Drive: the operator taps R1 (launch trim +5) and D-pad left (aim trim
   L 1.5°), then holds Circle and taps them again: +25 (bigger, since #930) and 0.5° (finer) per press
   (Match page: LAUNCH +30, AIM L 2.0°), one/two rumble blips as before, and Circle fires nothing.
   **Stop:** Circle fires, or the step does not change → push the log.
- [ ] Trim step: Circle held makes the launch step bigger and the aim step finer, no fire
- [ ] Controls page (Share once from the Match page), in INIT and after PLAY, on a Driver Hub: the whole page shows
      without scrolling, two buttons a row ("R2 Intake past full · L2 Unjam"), and the D-pad arrows (D↑ D↓ D← D→)
      draw as arrows, not boxes. **Stop:** it scrolls or an arrow is a box → a photo of the screen.
9. **Backward with a load (bottom plate).** R-Solo's WALL FLOWER leg (`BACKWARD to LEFT_AUTO_HIVE`) drives backward
   since 20 Nov 2026, promoted from R-Solo-Backwards after it ran clean on 20245 with its plate (mentor). The promoted R-Solo
   is master's, with its move up to `RIGHT_AUTO_HIVE` for the preloads, plus that one leg: the combination has not run yet.
   R-Clockwise's two outside lanes drive backward too since 20 Nov 2026 (promoted from R-Clockwise-Backwards), each after a
   short wait on the match clock so L has left `LEFT_AUTO_HIVE`. Basic Drive,
   4 POLLEN in the lane, phone filming the intake low from the side. Drive **backward** at full stick, with a hard start and
   a hard stop, 3 times each:
   - from `WALL_FLOWER_STAGING` north to `LEFT_AUTO_HIVE` (R-Solo's backward leg)
   - from `GARDEN_STAGING` north up the outside lane to `LEFT_AUTO_HIVE` (R-Clockwise, Pickup GARDEN)
   - from `WALL_FLOWER_STAGING` north up the outside lane to `LEFT_AUTO_HIVE` (R-Clockwise, Pickup WALL_FLOWER)

   **Good:** the lane still holds 4 after every run, and the video shows none leave; then run **R-Solo** alone from
   `RIGHT_START`, `LEFT_START` empty, and **R-Clockwise** (each Pickup) with L-Clockwise on the other
   robot, and push the logs. **Stop:** any piece leaves → that robot does not run R-Solo or R-Clockwise until its
   plate is fixed; push the logs and the video.
- [x] Backward with a load, 19429 and 20245: all 4 POLLEN stay in, no issue (mentor, 20 Nov 2026)
- [x] Backward with a load, 20245: R-Solo-Backwards ran clean with the plate (mentor, 20 Nov 2026)
- [ ] Promoted R-Clockwise (backward outside lanes, waits at 9.8 / 9.9 s), each Pickup, beside L-Clockwise: no contact at `LEFT_AUTO_HIVE`, push the logs
- [ ] R-Clockwise on Endgame TIPS FIRST, which drives Priority's THREE_TIP leg (20 Nov 2026; the row since 22 Nov): its new backward leg under the HIVE, `BACKWARD under the HIVE from
  the scoring FLOWER to RIGHT_AUTO_FIX_TIP`, with its SCORING FLOWER load. **Good:** it clears the HIVE's frame, the
  lane holds its load, it fires at RIGHT and parks by 30 s. **Stop:** it touches the frame or a piece leaves → run
  Endgame PARK FIRST (the default) until the leg is redrawn; push the logs and a video
- [ ] L-Clockwise's park, `LEFT_AIMED_PARK` (13.0, 119.0, 345°), set from AdvantageScope only (20 Nov 2026): put L on it
  by hand. **Good:** a referee would call it parked in the LOADING ZONE without a second look, and with LEFT up
  **Vision: HIVE & Pose** reads LEFT up from there. **Stop:** either is in doubt → move the spot in the Visualizer and
  re-export; push a photo
- [ ] Promoted R-Solo (preloads from `RIGHT_AUTO_HIVE`, backward WALL FLOWER leg), alone from `RIGHT_START`, on 20245: push the logs
- [x] Promoted R-Solo on 19429: ran clean (log `2026-11-19_23-13-43_R-Solo`, build `08b0290`): the backward leg 3.2 s, 1.4 in off
  its end, and the volley after it fired 5 balls by the launcher's dips
- [ ] R-LeftUnderHive with L-LeftUnderHive (20 Nov 2026: `wall lane north BACKWARD to LEFT_AUTO_OFFSET` and `BACKWARD to
  RIGHT_AUTO_CLOSE`, after a wait at the SCORING FLOWER until 18.6 s): balls fired after each backward leg (launcher
  dips), no contact near `LEFT_AUTO_OFFSET` or on the way down to `RIGHT_AUTO_CLOSE`; push the logs
10. **19429's turret hunts: tune its hold** (20 Nov 2026). 19429 runs 20245's turret values and never had
   Bench: Turret. Its Basic Drive logs (`read_logs.py hold`) show it reversing 1.18 (18 Nov) and 1.38
   (19 Nov) times a second holding with the robot still, against 20245's 0.48. At power 1.0 the two
   match (154 and 146 deg/s), and neither drifts at power 0, so the stop power is fine. Panels open,
   pushing the logs after each:
   1. ~~By hand~~: done, it turns freely (mentor, 20 Nov 2026). The floor is not it either: from rest
      both robots start at power 0.145 within about 33 ms (18 and 19 Nov logs). It is the coast:
      once its power cuts, 19429's turret runs on 3.3° (20245: 3.4°), more than the ±2° band, so it
      crosses the band and is kicked back.
   2. **Floor: done.** Bench: Turret, 19429 turns steadily at +0.06 (10 to 12 deg/s) and -0.065
      (10 to 13 deg/s), smoother than 20245 (mentor, 20 Nov 2026): `minPower` 0.065 for 19429 in
      `RobotDifferences`; the 0.005 between the two ways is too small to move the stop power. Run Basic Drive with it
      first and push the log; only if it still hunts go on to 3.
   3. **kP: 0.008** for 19429 (mentor, 20 Nov 2026, in Panels), in `RobotDifferences`. Push a Basic
      Drive log with it: still holding, driving past the CELL, and a big swing (CELL from one side to the
      other) to check it still gets there quickly. Only if it hunts, go on to 4.
   4. **Basic Drive, AIM, robot still near the CELL, then driving past it:** in Panels set
      `TurretSubsystem.kD` 0.0015 (it cuts the power about 3° early at the 40 to 60 deg/s the turret
      comes in at, onto a still target only). Still swings past → 0.002; stops short and creeps in by
      small hops → 0.001. Leave `kP` and `holdToleranceDeg`.
   **Good:** `read_logs.py hold` on the new log reads under 0.6 reversals a second, and the shots
   still go in → the values that did it get one `RobotDifferences` line for 19429 with the date.
   **Stop:** nothing helps and the turret felt free by hand → push the logs and say so.
- [ ] 19429 turret: floor 0.065 (done), kP 0.008 (done), kD ___, reversals/s before 1.18 (18 Nov) / 1.38 (19 Nov),
      after 0.75 to 1.29 at kP 0.008 (00:18 logs, only 59 s still: too little to judge; kP 0.005 read 0.38 to 0.41
      but sat 3° off). Next: a longer still hold, then `kD` 0.0015 if it still hunts.
11. **Circle turns the CELL into the firing arc, and Circle in LOCKED** (20 Nov 2026, not yet on a
    robot). Basic Drive.
   - Turret **AIM**, `TeleOpConfig.circleTurnsIntoArc` on (the default): drive so the CELL is behind
     the robot, loaded, and press Circle. **Good:** the robot turns the short way until the CELL is about
     10° inside the arc's edge (`arcTurnMarginDeg`), the turret swings onto it, and the volley goes, on
     both robots; the log has `arc turn: … turning` then `arc turn: aim inside the firing arc`. As
     the turn starts the light gives one solid orange pulse of about 0.4 s
     (`IndicatorSubsystem.ARC_TURN_PULSE_MS`), over the green if the lane is full, then goes back to
     green or dark; no rumble. The light stays dark while driving with the CELL behind. Pushing the
     right stick during the turn hands it back (`arc turn cancelled: right stick`); then the light
     flashes orange while Circle is held behind the arc (19429 does not shoot; 20245 shoots). Ten
     presses from all round the CELL. **Stop:** it turns the long way, swings past and back, or the
     drivers find it fights them → switch `circleTurnsIntoArc` off in Panels (the old steady light
     and refusal) and note which press. The orange is goBILDA's chart value
     (`IndicatorSubsystem.ORANGE` 0.333): if it reads red or yellow, set it in Panels and put the
     number in a PR.
   - Turret **LOCKED**, the CELL 10 to 40° off: hold Circle. **Good:** the robot turns onto the CELL and
     stops on it, and the volley goes. The chassis aim now never asks for less than
     `TeleOpConfig.chassisAimMinTurn` (0.2, a starting point: 0.14 did not turn 19429, 0.28 did): if it
     stops short, raise it in Panels; if it swings past the CELL and back, lower it. Put the value that
     worked in a PR.
- [x] Orange light on 19429 (19 Nov 2026, 00:18 logs): orange whenever the CELL went behind, flashing on both
      refused presses, off when it came back. Still to confirm by eye that 0.333 reads orange, not red or yellow.
- [x] LOCKED Circle on 19429 with `chassisAimMinTurn` 0.2: all 6 presses turned onto the CELL and stopped
      0.4 to 1.3° off it (19 Nov 2026, 00:18 logs). Leave 0.2 unless it swings past.
- [ ] Orange light on 20245; LOCKED Circle on 20245
12. **The turret home switch, both robots** (for States; 20 Nov 2026 on 19429, 22 Nov 2026 on 20245;
    **19429 passed (28 Nov 2026, mentor):** switch reads, band calibrated (offset -0.5°, max band 14°,
    #817), INIT sweep reliable; `homeSweep` on in its `RobotDifferences`. 20245 still to do.
    none of it has run on a robot yet). A REV Magnetic Limit Switch (`DeviceNames.TURRET_HOME`, an
    optional device like the beam breaks) under a magnet on the back of the turret, over it on the
    mark. Both XMLs declare it on the Control Hub's digital connector 0-1, channel 1. Two switches,
    both in `RobotDifferences`: `TurretSubsystem.homeSwitch` (read the switch, re-zero on a slow pass;
    moves nothing; on for 19429, **off for 20245** until step 2 passes there) and
    `TurretSubsystem.homeSweep` (an Auto's INIT turns the turret to find the mark; **off on both**
    until step 5 passes on that robot). Full TeamCode install (the XML changed), Activate the robot's
    config, then, on each robot:
   1. **20245 only: confirm the port.** `robot_20245.xml` assumes the same channel as 19429's
      (connector 0-1, `port="1"`), unchecked. Look at where the switch is plugged in; if it is another
      connector, the channel is that connector's second one (2-3 → 3, 4-5 → 5, 6-7 → 7): fix `port`,
      full install, Activate.
   2. **The readout.** **Check: Hardware**: `turretHome` reads `ok - … DigitalChannel`, LOW with the
      turret on its mark and HIGH turned well off it. **Bench: Turret, INIT only**: the `home switch`
      line reads MAGNET on the mark and nothing off it. **Stop:** never MAGNET → try the connector's
      other channel (`port="0"` for 0-1) in the XML, full install, again; still nothing → the magnet is
      too far from the switch. **Pass on 20245** → its `RobotDifferences` line
      `() -> TurretSubsystem.homeSwitch = true`, with the port and the date, in a PR.
   3. **The band.** Cross with the turret on its mark, then turn it slowly by hand right across the
      mark, both ways, three times each: write down each way's band width and middle. **Good:** the
      middles agree each way within about 1°. Put `homeSwitchOffsetDeg` (both ways' middle, negated,
      as the bench shows it) and `homeSwitchMaxBandDeg` (the widest band plus 5°) in a PR (a
      `RobotDifferences` line if the two robots differ).
   4. **Passes while driving.** **Basic Drive**, turret AIM, swing the turret across straight ahead a
      few times. **Good:** the log has `turret: home switch pass … zero moved` events of under 1° each,
      and the Robot page says `zeroed by the home switch`. TeleOp INIT with the turret 20° off its mark
      warns `Turret off its mark`, and turning it by hand across the mark clears it.
   5. **The Auto INIT sweep, from each side of the mark.** Turn `homeSweep` on in Panels for this test
      only (it stays on until the RC app restarts; nothing is committed yet). Panels open, a stopwatch
      ready. First check the turret stays inside the 18 in cube all the way round (the search may turn
      it a full turn). The sweep holds still `homeSweepStartDelayS` (1.5 s) for the servo to wake (on
      19429 it did not answer for 0.93 s after INIT, 21 Nov 2026), then turns counter-clockwise. INIT
      any Auto with the turret: on its mark; 20° counter-clockwise of it; 20° clockwise of it (the
      search goes nearly a full turn); and about 180° round. Each time time it from pressing INIT to
      the turret holding still at its home angle. **Good:** it crosses the switch, goes about 10° past,
      crosses back slowly, goes 10° past the other side, crosses slowly once more, then turns home and
      holds; about 5 s from the mark, up to about 11 s from clockwise of it, never the 20 s timeout;
      the log has `turret: the sweep found the mark, +x.xx° from where it stood`. **Stop:** it turns
      the wrong way and the hold drops, it stalls on a slow pass (raise `homeSweepFineDps` to 20), or
      it never stops searching (no pass taken: the log says why) → push the log.
   6. **The zero agrees with the mark.** Started on the mark, the `found the mark` number is under 1°.
      After each sweep in step 5, turn the turret by hand back onto the mark (Bench: Turret, or the
      Robot page's angle): it reads within 1° of 0 from every start. The two slow passes' log lines show
      how far apart the directions read (the switch's hysteresis): write it down.
   7. **Pass** (steps 5 and 6 good from all four starts) → that robot's `RobotDifferences` line
      `() -> TurretSubsystem.homeSweep = true`, with the four times and the date, in a PR.

   - [ ] 19429: readout · band · passes · sweep from each side · zero on the mark · time
   - [ ] 20245: port · readout · band · passes · sweep from each side · zero on the mark · time (`homeSwitch` and `homeSweep` turned on 4 Dec 2026 at the mentor's word, before this bench; its band and offset are still the shared values until measured)

## Belding work order (agreed 5 Nov)

The old night-by-night plan is superseded by this order. R-Solo remains the working
reference. Keep both turrets locked; do not spend this session tuning benched Autos.

1. **L-NoCross** (formerly L-Partner). Qualify it alongside a reliable RIGHT preload
   shooter, whether that partner stays clear or parks. When TIP 1 does not come, the INIT
   row `if no TIP 1` picks CROSS AND FIX IT (as drawn: cross to RIGHT and fix it) or WAIT FOR PARTNER FIX
   (stay on `LEFT_AUTO_HIVE` until 23 s, for a partner that fixes its own miss, such as
   R-NoCross). Test CELL-up recognition, the two LEFT volleys, the scoring FLOWER
   pickup, and park, including a partner that never makes TIP 1, once on each `if no TIP 1` choice.
   **Partner wait:** drawn to give up at 9 s (was 8.5), and the INIT line reads "waiting for
   TIP 1 until 9 s"; D-pad left and right move that second. In the run with a partner that
   never makes TIP 1, check the no-TIP route still parks in time, starting half a second later.
   **CROSS AND FIX IT crosses straight from `L_NOCROSS_OBSERVE`** (no stop at `LEFT_AUTO_HIVE` first, 30 Nov 2026):
   in the no-TIP run, film the crossing and check it clears the Red HIVE's end and feet (the drawn path passes the
   HIVE's end about 0.7 in nearer than before, at x 58.4) and reaches `RIGHT_AUTO_FIX_TIP` about 1 s sooner.
2. **R-NoCross** (formerly R-Partner-Tip). Qualify the right-side actions, then run it
   together with L-NoCross as the coordinated two-TIP baseline. Its CELL-up wait runs
   until 20 s on the match clock ("waiting for TIP 2 until 20 s" in INIT); then its
   `if no TIP 2` row picks WAIT FOR PARTNER (as drawn: stay, watch for TIP 2 until 23 s,
   fire if it comes, park) or CROSS AND FIX IT (wall side to `LEFT_AUTO_OFFSET`, fire at
   the LEFT CELL if it is still up, park on `RIGHT_PARK`). Check CROSS AND FIX IT's crossing
   clears the HIVE's feet and a partner parked on `LEFT_PARK`, and that both park by 30 s.
3. **R-Clockwise / L-Clockwise.** The coordinated pair (§3). The Infraviolet pair was retired
   on 16 Nov 2026.

- [ ] **After loading the lineup cleanup:** the Driver Station's Autonomous menu has
      exactly L-NoCross, R-NoCross, R-Solo, L-Clockwise and R-Clockwise (with their
      save timestamps); neither Infraviolet Auto nor a Drive: L/R-Infraviolet Utility is listed. Preload,
      Staging, the old Partner names and R-Solo-Nudge are absent. Check INIT on each,
      including alliance, measured start and the available D-pad options. A stale name
      after Sloth Load needs a clean restart/reload check before any field test.
- [ ] **R-Solo reference:** repeat the current three-volley run; record the TIPs and
      park on video and retain its build/settings with the log.

### Retained R-Solo setup and measurement notes from master

The numbered items below are the previous R-Solo reference procedure, retained in
full with the mentor's latest measurements. They do not replace the Belding work
order above or reactivate benched Autos. Names in these historical notes refer to
the pre-cleanup lineup.

1. Full TeamCode install, then Check: Hardware and the Pinpoint cable (§0, §1).
2. ~~Launcher PIDF (§7c)~~ done on 20245, 4 Nov: F 14.65, P 40, I 0.2, D 0, now the defaults in
   `LauncherSubsystem`. Load master before item 3 so the robot runs them without Panels. Still
   open in §7c: the shot count against video, feed pace, the tired battery.
3. ~~Launch speeds~~ measured on 20245, 4 Nov, now `LaunchSpeedTable`'s rows with the table on
   (§7d; ranges from the turret axis since 5 Nov, so 3.4 in more than first written): 42.4 in → 1520
   (RIGHT_LAUNCH_CATCH), 45.7 → 1560 (RIGHT_LAUNCH_OFFSET), 53.9 → 1570 (RIGHT_START; 1600 since 5 Nov: at 1580 R-Solo's first volley put 3 of 4 in on video, the
   fourth low off the front lip), 58.8 → 1635 (near the GARDEN). 1600 confirmed 5 Nov: R-Solo's
   start volley scored 4 (mentor). Left after the load: Square from
   LEFT_LAUNCH_OFFSET, where TIP 2 in every R Auto but R-Partner-Tip is fired (at 1595 it went
   long), and from each right spot once. **Good:** each scores 3 or 4 of 4 at the table's speed
   (the Match page's "Last launch spot" line shows it). **Stop:** a spot misses → note its range,
   the speed and long or short; the table switches off in Panels (`LaunchSpeedTable.enabled`).
4. R-Solo five times or more, the rebuilt one (#439, on master): TIP 1 from the start, the wall FLOWER, then a CellUp check at LEFT_LAUNCH_CATCH (since 5 Nov; it was LEFT_LAUNCH_OFFSET) (at
   most 0.75 s). Up: LEFT volley, scoring FLOWER, LEFT volley (TIP 2), park RIGHT_PARK. Down:
   RIGHT_LAUNCH_OFFSET, fire, park. Count TIP 1, TIP 2 and the park on each run, and note when
   TIP 2's last ball leaves: the preview says about 27 s, and the check adds 0.6–1 s it does not
   show, so the park may be skipped for TIP 2. Run half with `LaunchCards.launchOnApproach` on and
   half off, and judge it only on the volley after the scoring FLOWER: the checked volley stops and
   settles either way. Not clearly as good on → set it false for the event. Same runs:
   `FlowerPicker.stick.lowerWithinIn` 24 (§3's WALL FLOWER stick line, a number, not code). Every pick card
   is now limited to 4.5 s (was 8; logged picks took 1.8–3.7 s): note any pick that hits the limit.
   **CellUp now needs the camera** (5 Nov): an assumed HIVE position no longer passes it, and a
   mid-tip sighting counts only with the robot under 10 in/s and 30°/s (`HiveSubsystem.Tuning`).
   On video, per run: was the LEFT CELL really up at the check, and which way did the Auto go? The
   match log's `CellUp after` line (or the wait running its 0.75 s) says which. **Good:** up → it
   fires LEFT, down → the other way, every run. **Stop:** up but it went the other way → the
   camera did not see the CELL settle in 0.75 s: note the time from arrival to the HIVE line in the
   log; the wait may need longer. A TIP missed while driving shows as no `HIVE (RED)` TRANSITION
   line around it: note it with the speed.

**Deferred for Belding:** dedicated LEFT-preload partner support, staged-preload
collection, active turrets, and sophisticated runtime shoot-versus-park decisions.
R-Partner-Preload and R-Solo-Staging are preserved on `autos-experiment`; their
old checks are not gates for this lineup. See `TeamCode/autos/BENCH.md`.

Each line: what to do · **Good:** what passing looks like · **Stop:** when to stop and what to
record · source. `S4 §2` means `doc/robot-session-4.md`, "At the robot", step 2.

20245 throughout unless a line says 19429. The selectable Autos are R-Solo, R-NoCross and L-NoCross.
Benched Autos are not deployment choices.
Starts: **Red audience** (`RIGHT_START`, tile C1) for the R- Autos, **Red far wall** (`LEFT_START`,
tile C6) for L-NoCross. Place by the marks, never by the camera.

## 0. Before leaving the laptop

- [ ] Master pulled. A **full TeamCode install** if this robot has had none since 2 Nov (the
      indicator light added `res/xml`); Sloth Load after that. [S4 Before], [S5 Before]
- [ ] **20245 rewired 6 Nov:** indicator lights on **Expansion Hub servo port 0**, turret servo on
      **Control Hub servo port 4** (`robot_20245.xml`). A **full TeamCode install** (a Sloth Load
      keeps the old ports), re-Activate `robot_20245`, then **Check: Hardware**.
- [ ] **19429 rewired 6 Nov:** FLOWER stick on **Control Hub servo port 0**, indicator lights on
      **port 1**, turret servo on **port 4** (`robot_19429.xml`; 20245's layout but the lights on
      the Control Hub). A **full TeamCode install**, re-Activate `robot_19429`, then
      **Check: Hardware**, and the light looks and turret-sits-still checks in §2 on this robot too.
- [ ] **19429 rewired 13 Nov: two intake star-wheel servos and the turret moved.** Right star wheel
      on **Control Hub servo port 4** (`intakeStarsRight`), left on **port 5** (`intakeStars`),
      turret servo on **Expansion Hub servo port 5** (`robot_19429.xml`). A **full TeamCode
      install**, re-Activate `robot_19429`, then **Check: Hardware** (it lists `intakeStarsRight`).
      Then Basic Drive, PLAY, intake on: **both** stars turn inward. If the right one turns
      outward, flip `IntakeSubsystem.starsRightReversed` in Panels (the default `false` is a guess
      that it is mounted mirror-image to the left), see it turn inward, and put the value that
      worked in a PR (the shared field, or a 19429 line in `RobotDifferences`). Eject: both back
      out. Turret: still sits at home after PLAY, as before.
- [ ] **Both robots' FLOWER sticks now hold out, powered, instead of going limp**
      (`FlowerStickSubsystem.LIMP_EXTENDED` off, the shared value, 22 Nov). A limp stick is lifted
      by the FLOWER: on 20245 at Fruitport the held stick's Auto picks fired 4 every time (9 of 9),
      the limp one's second pick 0 to 4. **20245** held all of Fruitport's afternoon: nothing to
      check but the servo (below). **19429 has never held**, so before Basic Drive: Bench: FLOWER
      Stick, stick out on the tile, robot still, 10 s: the pivot servo is not buzzing or hot, and the
      roller still turns. If the servo strains, raise `EXTENDED` (0.44) a hair toward `RETRACTED`
      (1.00) until it is quiet with the wheels still on the tile, and put the number in a PR; if no
      position works, add a 19429 line in `RobotDifferences` setting `LIMP_EXTENDED = true`. Then
      R-Solo on 19429: the first (WALL) pick fires 4 (all season limp, 3 of 15 picks did), and
      `/FlowerStick/Powered` stays 1 while `/FlowerStick/Out` is 1. Same servo check on 20245 (out
      at 0.85). **Then the stick decision:** at least 10 R-Solo Auto picks on 19429, held, both
      FLOWERs, filmed from the robot's side; pull the logs and re-run `tools/flower-picks` (the FLOWER
      pick study, PR for `claude/flower-pick-study`). **Good:** 4 in at least 8 of 10 → keep the
      active stick. **Stop:** fewer → fit 20245's passive stick on 19429 (on video, the held passive
      stick got 4 on every clearly seen Fruitport pick; 19429's limp active stick got 4 in 4 of 10).
- [ ] **20245's FLOWER stick pivot becomes a SWYFT servo** (the goBILDA Torque servo had a
      mechanical problem, mentor, 20 Nov 2026), same port, Control Hub servo port 0
      (`robot_20245.xml`). The shared `FlowerStickSubsystem.RETRACTED` 0.6 / `EXTENDED` 0.0 were
      measured on the goBILDA, so **before Basic Drive:** Bench: FLOWER Stick, step to the in and
      out stops on the SWYFT servo and put the two numbers in a PR (they are the shared values;
      19429 keeps its own line in `RobotDifferences`). Also check the swing finishes inside
      `SETTLE_MS` (1.5 s),
      and whether the SWYFT's range is the 270 degrees `SERVO_RANGE_DEG` assumes (only the bench's
      and the logs' degrees read it). Then Basic Drive's operator Square swings it between them.
- [ ] **An Auto's FLOWER push that stalls 4 in or more short pushes once more** (`FlowerPicker.Retry`,
      on, both robots, 22 Nov 2026, from the FLOWER pick study: all three such pushes took nothing).
      Nothing new to set up: in R-Solo practice, put the robot's start 3 to 4 in off its mark toward
      the FLOWER's side wall, or a game piece on the tile in front of the FLOWER, so a push stops
      short. Match log: `the push stalled N in short (4.0 or more): backing off 3.0 in to push once more`,
      then a second `IN` line, and the guard's `1.2 s more for the grab` line. **Good:** the second push
      reaches the FLOWER (stalls under 4 in short) and the next volley fires more than 0; the Auto still
      parks. **Stop:** the second push stalls short again in the same place → it is not the push that is
      short but the pose (run `localization-triage` on the log); a retried pick runs past its card's
      timeout or the park is cut → set `retryExtraS` from the log's back-off and second-IN times. Turn it
      off in Panels (`retryShortPush`) if it ever pushes into a partner.
- [ ] **19429 rewired 17 Nov: the new FLOWER stick.** Pivot servo on **Expansion Hub servo
      port 5** (`flowerStick`), turret servo moved to **Expansion Hub servo port 4** (the pivot
      was found in port 5, the turret's, when Bench: Turret moved the stick), roller
      (continuous-rotation servo) on **Control Hub servo port 0** (`flowerRoller`)
      (`robot_19429.xml`). The turret servo was found in the +5V POWER header, not a
      servo port, and unplugged; it was refitted in **port 4** on 18 Nov (the item below). A **full TeamCode install**, re-Activate `robot_19429`,
      then **Check: Hardware** (it lists `flowerRoller`). The stick's positions were
      measured again on 20 Nov in Bench: FLOWER Stick (RETRACTED 1.00, EXTENDED 0.44, a 19429 line in
      `RobotDifferences`); check Basic Drive's operator Square swings it between them. Then Basic Drive, PLAY: stick in,
      roller still; stick down, the roller spins at once (from the request, not once it lands) and
      the DS FLOWER stick line says "roller on"; stick up, it stops. If it turns the wrong way for
      the pick, flip `FlowerStickSubsystem.rollerReversed` in Panels (`true` since 17 Nov,
      seen on 19429) and put the value that worked in a PR. Then a few FLOWER picks: does the spinning
      roller help, and does it pull pieces back out while the robot backs away with the stick
      still down? Match log: `/FlowerStick/RollerPower`.
- [ ] **Both robots: the turret servo becomes a goBILDA 25-3 Speed in continuous mode, on
      Expansion Hub servo port 5** (the SWYFT positional servo comes off; set continuous mode with
      the goBILDA programmer). **19429:** same port as now. **20245:** the turret servo moves from
      Control Hub servo port 4 to **Expansion Hub servo port 5**; its Control Hub port 4 stays
      empty, kept for a right star wheel like 19429's (`robot_20245.xml`). The turret's encoder is a
      **REV Through Bore Encoder in the intake's encoder socket** (beside Expansion Hub motor
      port 0; the intake's own encoder cable stays out, and the Cypher Max comes out of the
      feeder's socket). 20245 was wired this way on 17 Nov, 19429 on 18 Nov (servo on
      **Expansion Hub servo port 4**, since port 5 is its FLOWER stick's), and both robots'
      turrets are unlocked (`lockedForward` off, a line each in `RobotDifferences`).
      **19429, first time:** Bench: Turret before Basic Drive (signs, stop power, floor, top
      speed run on 20245's shared values); **Stop:** it runs away or holds the wrong way → set
      `TurretSubsystem.lockedForward` true in Panels and note what it did. With the turret's encoder there the intake's position
      hold on a full lane, its wedge clear and its stall event are off: watch a full lane hold
      its pieces on the power hold alone (`IntakeSubsystem.holdPowerWhenFull`). The configs on this branch
      already say this, so **install it only on a robot that is wired this way**: a positional
      servo sent a continuous servo's pulses swings to an end. A **full TeamCode install**,
      re-Activate, then **Check: Hardware**, then the Bench: Turret items in §2.
- [ ] **Panels 1.0.20 (FullPanels bump):** a **full TeamCode install** on each robot (a Sloth Load
      keeps the old Panels). **Good:** Panels opens at `192.168.43.1:8001`, the field and graphs
      update, the Driver Station still lists every `robot_*` config after a Sloth Load, and
      restarting the Robot Controller app brings Panels back without a `BindException`.
      **Stop:** any of those fails → back to `fullpanels:1.0.19` and note it in the PR. [PR #548]
- [ ] Charged batteries, more than one; swap at 12.0 V. [S4 Before]
- [ ] Tape measure, phone level app. Four POLLEN per FLOWER reload, and someone to reload. [S4], [S5]
- [ ] The HIVE on the field, red side, RIGHT CELL up (match start), tags on. [S3 Before], [S4 Before]
- [ ] Panels open (`192.168.43.1:8001`); robot Wi-Fi + REV Hardware Client so `pull-logs.cmd`
      works. Pull logs after each group: every check below ends in a match log. [S2 §1]
- [ ] A taped spot about 3 ft out from the red WALL FLOWER, square to the wall. [S5 Before]
- [ ] **Dry-run the competition loop once:** in Chrome, Visualizer → File → Save to repo folder…,
      pick this checkout, save R-Solo under its own name, Sloth Load. **Good:** the Driver Station's
      R-Solo name ends with that save's time; a fresh Chrome window later only asks to allow the
      folder, not to pick it. **Stop:** Chrome refuses or forgets the folder → note the Chrome
      version and do Save to GitHub instead. → [Visualizer PR #44]. [autos README](../TeamCode/autos/README.md#open-the-autos-on-master)
- [ ] **Event-loop dry run, laptop Wi-Fi off:** open the Visualizer once with Wi-Fi on the night before,
      then offline change one step in one of the three selectable Autos, **Export → Export Auto (Java)** and
      **File → Save to computer**, drop both into the checkout (`generated/` and `TeamCode/autos/`),
      Sloth Load over USB. **Good:** the Visualizer opens and exports offline, the robot runs the
      change. **Stop:** the offline copy does not open → open it online once more and re-check; note
      what failed. Commit the two files on an `auto/<name>` branch afterwards. [PR #374]

## 1. Hardware is all there (5 min)

- [ ] **Activate `robot_20245`, run Check: Hardware.** **Good:** nothing reported. **Stop:**
      anything reported; fix it before the rest. [S3 §2], [S4 Before]
- [ ] **Pinpoint `FAULT_BAD_READ`:** every Belding match had them (19429 2.3–2.7 a minute enabled
      on 6–7 Nov, 20245 1.0–1.6, up from 0.03–0.22 before 6 Nov), almost none with nothing running,
      and two held 7 s and 64 s; the hub's read was cut short in those, so the Pinpoint was not
      answering on I2C bus 1 (it is alone there). Most likely the cable or its connectors.
      One change per session, then 5 minutes of Basic Drive with the launcher spinning, counting
      `Pinpoint: FAULT_BAD_READ` events: (1) a new short 4-pin cable, strain-relieved within 2 in of
      both ends, routed away from motor leads; (2) the Pinpoint on bus 3 instead (its XML only).
      **Good:** none in 5 minutes. **Stop:** still there after both → the Pinpoint itself; note it
      on the hub photo (§8). [PR #503]
      On 19429 the Pinpoint was declared lost in Q13 and the lower final; that refused 13
      launch-spot presses and 9 FLOWER picks. Check the mount and connector on both robots, not only the cable.
- [ ] **20245: backLeft's encoder read 0 in all 8 Belding matches (and at Fruitport).** The turret's
      encoder belongs in the encoder socket beside **Expansion Hub** motor port 0 (`intake`), or,
      after the move above, beside **Control Hub** motor port 2 (`backRight`,
      `TurretSubsystem.encoderHostName()`); backLeft is Control Hub motor port 3. Check that the
      turret encoder did not go into backLeft's socket, and that backLeft's own encoder is plugged in.
      **Good:** Check: Hardware, then a Basic Drive log with all four wheel speeds moving. [#500]
- [ ] **Both robots: launcher wheel encoder cables.** A wheel read no speed while spinning in one
      Belding match each (19429 Q32 right wheel, 20245 Q27), and the code shut it off: about 29 s and
      23 s with no shots. Reseat and strain-relieve both launcher encoder cables. **Good:** a 5-minute
      Bench: Launch Test with no "reads no speed" event. [#496]
- [ ] **A launcher wheel that drops out comes back** (`EncoderWatch`, #496). Bench: Launch Test,
      launcher spinning: pull one wheel's encoder cable at the hub, wait 5 s, plug it back.
      **Good:** the Match page warns within about half a second and that wheel stops; it kicks
      for half a second about every 2.5 s while unplugged; within about 3 s of plugging back the
      warning clears, the log has `launcher: reads speed again, wheel restored`, and the launcher
      reads READY with no spin-down. **Stop:** the pulsing wheel does anything alarming → Panels
      `LauncherSubsystem.encoderRetryAfterMs` 0 (the old rule: cut until spun down).
- [ ] **Both Control Hubs: which IMU chip, and how the hub is mounted** (logo and USB directions,
      for the SDK's orientation), before the IMU is logged. A Driver Station config scan shows the chip
      (BHI260AP or BNO055). Then one bench bump test with the IMU logged, to see what a hit looks like. [#498]

## 2. Any Auto, INIT only, no PLAY (about 20 min; camera connected, HIVE upright)

**INIT names the start the robot is on** ([PR #372]; the 10 in match radius is untested). Pick
the Auto, place the robot on the marks, INIT, press **no** alliance button. 5 frames settle a match,
about a second. Written out on branch `claude/eager-pasteur-f4trol` (`doc/robot-session-5.md`, last
section, not on master); this is that section.

- [ ] **Auto INIT holds the FLOWER stick in and the gate closed** (this PR). Stick out by hand and
      gate open, preloads behind it, INIT any Auto. **Good:** within a second the stick swings in
      and the gate closes, then both stay still until PLAY (G304.H), and the preloads stay behind
      the plate. Then INIT Basic Drive with the stick out by hand: **nothing moves** (G403). On
      19429 too: its stick is in at 0.06, not 20245's 0.6.
- [ ] **Auto INIT zeroes the turret and holds it at its home angle** (the Auto-INIT turret PR).
      Turret on its home mark, INIT any Auto. **Good:** the turret turns to `aimOffsetDeg` from the
      mark (20245 5°, 19429 5°; a locked-forward turret holds the mark) and
      holds there, still, until PLAY; the Robot page says "zeroed at the Auto's INIT"; PLAY does not
      move it again. Turned 20° off the mark by hand and INIT again: it holds 20° off the right place
      (the zero is wherever it sat), so re-seat it on the mark and INIT once more, and it is right.
      Then INIT Basic Drive after the Auto: the turret does **not** move in INIT (G403), and keeps
      the Auto's zero.
- [ ] **L-NoCross on Red far wall.** Same pass and fail.
- [ ] **R-Solo on Red far wall.** **Good:** "On Red far wall, not this Auto's start · … or move to
      Red audience", "No alliance" above it. Press Circle (red): "move to" still says Red audience.
- [ ] **L-NoCross on Red audience.** **Good:** "On Red audience, not this Auto's start · … or move to
      Red far wall", and the plain "Not on the … start" line does **not** also show, even after 10 s.
- [ ] **Off every start:** R-Solo one tile out from Red audience, same heading, then L-NoCross one
      tile out from Red far wall. **Good:** no "not this Auto's start" line; after 10 s, "Not on the
      Red audience start" (resp. "Red far wall").
- [ ] If the field allows: **R-Solo on Blue far wall.** **Good:** `BLUE (vision)`. (Blue audience
      wall is computed, not measured: say if it matches the wrong start.)

**Stop:** on its own start an Auto shows "No alliance" for more than 5 s with tags in view. Save that
run's match log: the 10 in radius is too tight for placement plus camera error. Read the start-check
gap with `tools/pull-logs/read_logs.py`; don't widen past 11.8 in (half of 23.6) without the logs.
Result, with the gap on each own-start run, → [PR #372].

- [ ] **INIT menu, L-NoCross on Red far wall:** gamepad 1 D-pad right three times (the first
      row, the partner wait, is selected).
      **Good:** `▶ waiting for TIP 1 ◀▶ until 12 s`, amber; left three times
      turns it back green, as drawn (until 9 s). D-pad down selects the second row,
      `if no TIP 1: CROSS AND FIX IT`; right shows `if no TIP 1: WAIT FOR PARTNER FIX`, amber; right again goes back.
      Nothing else on the robot reacts to gamepad 1's D-pad
      in INIT. **Stop:** a line does not change, or something else moves → save the match log.
      [PR #391]; the menu is the Clockwise PR's.
- [ ] **L-NoCross on WAIT FOR PARTNER FIX, with no partner** (Red far wall, `if no TIP 1: WAIT FOR PARTNER FIX`, the
      HIVE with RIGHT up and nobody shooting at it). **Good:** the robot drives to
      `LEFT_AUTO_HIVE`, the wait gives up at 9 s, it stays put (no crossing), and it parks on
      `LEFT_PARK` after 23 s with its preloads still in. **Stop:** it crosses under the HIVE → save
      the match log; the INIT pick did not reach the Auto.
- [ ] **INIT menu, R-Clockwise on Red audience, then L-Clockwise on Red far wall** (INIT only).
      **Good:** R shows three rows (waiting for TIP 2 until 23.2 s, Pickup WALL_FLOWER,
      Priority THREE_TIP), L two (waiting for TIP 1 until 9.5 s, Pickup GARDEN). D-pad down walks the rows and wraps;
      right on Pickup shows the other pickup; right on the time adds 1 s; everything changed is amber
      and bold. Read the two robots' Pickup rows to each other: WALL_FLOWER pairs with GARDEN.
      The page lists every row on its own line with `▶` at the selected one, which also shows
      `◀▶`; no line wraps. On 14 Nov 2026 the page showed only the
      selected row, ending `· ▲▼ row 1 of 3`, which wrapped and confused the drive team.
      **Stop:** a line wraps, or the pointer does not follow D-pad up and down → photograph it.
      **Stop:** a row does not change, or the two pages disagree → photograph both screens. **Not yet seen on a robot:** at Belding every L-NoCross wait gave up at the drawn
      8.0 s, and no log can say what INIT showed (the next item). Show the drive team the line too.
- [ ] **The chosen INIT options reach the match log** (same run: set the wait to 12 s,
      PLAY, let it run a few seconds, STOP). Belding's logs lost every `AutoOptions` line: PLAY
      wrote 160 tunables into a 160-slot loop. **Good:** `read_logs.py series <log>
      /RealMetadata/AutoOptions` prints `… waiting for TIP 1 until 12 s (drawn 9 s)`, and
      the log's last events have no `metadata lines` drop. **Stop:** it is missing → save the log.
      [PR #529](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/529)
- [ ] **INIT with the Limelight unplugged** (the warning line itself was logged 4 Nov 00:43; what is
      left is what the drive team sees). **Good:** light
      flashes white, "Camera: not answering" at the top of the Match page with what to do, the page
      fits without scrolling; right after a restart, "no frames yet" until the first frame.
      [PR #353], [PR #281], [S4 §9]
- [ ] **INIT with the colour sensor unplugged.** **Good:** its warning shows, the light flashes white.
      [PR #354]
- [ ] **Light looks:** Basic Drive INIT steady red, X → steady blue; off after PLAY; intake until a
      piece sits under the colour sensor → green after about 1 s and the roller stops. **Stop:** a
      wrong colour → set it in Panels → IndicatorSubsystem, note the value. [S4 §9], [PR #353]
- [ ] **19429 (20245 done 17 Nov, except step 6): the turret's continuous servo, on Bench:
      Turret, before anything else drives it.** Needs the 25-3 Speed fitted and the config installed (§0). The bench's javadoc is the
      checklist; in order, and put each value in a PR (`TurretSubsystem`, or a `RobotDifferences`
      line if the two robots differ):
      1. **Encoder**, in INIT, nothing powered: Cross with the turret on its mark, then one full
         turn counter-clockwise by hand. **Good:** `encoder turns` 2.75, `angle` +360. `angle`
         falls → flip `direction`. `angle` near 1440 or 90 → `countsPerEncoderTurn` is the other
         encoder's (8192 REV Through Bore, 2048 Cypher Max). Nothing moves → the cable is not in
         the intake's socket. (19429's `direction` has never been checked; -1 is 20245's.)
      2. **`servoStopPower`**: PLAY. The turret stands still at power 0, or creeps: step the power
         until it is still and note it.
      3. **`servoDirection`**: one R1 press. `angle` rises → +1; falls → -1 (the default, 20245's
         with its earlier servo).
      4. **`minPower`**: the smallest step from stopped that turns it steadily, each way (0.07 on
         another servo, 24 Oct).
      5. **`topSpeedDps`**: power +1.0 then -1.0, read `fastest`. 196 is the data sheet's. Much
         slower than 150 → tell a mentor before going on (it must out-turn the drivers).
      6. **The loop**: Triangle, Square. Push the turret off its target: it comes back and stops
         without hunting. D-pad up four times from 0: at 180 the next step goes on to -135 the
         short way. **Stop:** it runs away → a sign from steps 1 or 3 is wrong. Tune `kP` (0.03)
         and `kD` (0.001) in Panels; none of the loop's values has run on a robot.
      **20245, 17 Nov:** one turn 359.9° and 358.3°, `direction` -1; stop power 0;
      `servoDirection` +1; `minPower` 0.09; top speed 180°/s both ways (peak 194). All in the
      code. Its first encoder cable was an OctoQuad cable, which gave the hub one signal only:
      the count wandered by about 200 over a turn. Use the encoder's own 6-pin to 4-pin hub cable.
      Step 6, the loop, same day: `kP` 0.035, `kD` 0.006, `holdToleranceDeg` 2, floor back at
      0.09 (0.06 buzzes without moving). A 45° step turns to the angle and glides in, no
      overshoot. Then in Basic Drive, holding straight ahead: those rocked back and forth (its
      loop is slower than the bench's), and `kP` 0.02, `kD` 0.003 hold cleanly. In the code.
      Also found there: the intake reverses its motor, which flipped the turret's count read
      through its socket; fixed (`TurretSubsystem.hostSign`). Not yet run: tracking.
      **19429, 18 Nov (mentor: still 20245's numbers, tuning to do):** with `aimOffsetDeg` 5 the
      turn at PLAY (R-Solo 22:27 log) passed the target by 3.4°, came back, and stopped 1.9° short
      by 0.5 s, inside `holdToleranceDeg` 2, so the loop called it held. Steps 1–6 on 19429; for
      step 6 also read `/Turret/ErrorDeg` settling after a 5° step: **Good:** under 1°.
- [ ] **Square's wall spots on 19429, and 20245's launch trim, after 17 Nov's changes.**
      `wallGapIn` is 0.04 for both robots (found on 20245: 0 pushed into the audience wall and
      never settled, 1 was too much): on 19429 press Square from the tile row against the audience
      wall and against the scoring table's wall. **Good:** it arrives, settles and fires. 20245
      now launches 50 ticks/s slower at every range, in TeleOp and the Autos
      (`LaunchSpeedTable.robotOffsetTicksPerSecond`, its `RobotDifferences` line): its launch trim
      starts at 0. Check its shots land from a wall spot and a close spot, and in an Auto. 20245's turret is
      unlocked in the code (`RobotDifferences`); 19429's stays locked until it is rewired.
- [ ] **20245: straight ahead holds at the aim trim** (17 Nov). Basic Drive, turret straight
      (not aiming): D-pad left on gamepad 2. **Good:** the turret steps 1.5° left and holds, AIM
      TRIM on the Match page says L 1.5°; D-pad down brings it back to centre. Triangle to aim and
      back: it returns to the trim, not centre. A Square volley lands shifted by the trim. Circle
      (chassis aim) still puts the shot on the CELL plus the trim, once, not twice.
- [ ] **20245: does the turret need an aim offset?** `TurretSubsystem.aimOffsetDeg` is 0 again:
      4.5° counter-clockwise was tried on 17 Nov and the operator trimmed 4.5 back to shoot
      straight, so the first reading was not a fixed offset. To find one: shots from a wall spot,
      a close spot and each side, trimming to centre and resetting between spots. The same trim
      everywhere → that is the offset (Panels first, then its `RobotDifferences` line). A trim
      that changes with where the robot is → the pose, or the turret's axis (`turretForwardIn`,
      `turretLeftIn`). Also set the turret on the mark three times and see how much the aim
      moves between settings.
- [ ] **Both robots: the turret holds straight ahead in a match OpMode** (still `lockedForward`).
      Basic Drive, turret on its mark in INIT (limp, nothing powered), PLAY. **Good:** the Robot
      page says "locked straight ahead: holding 0°", a push by hand is resisted and comes back,
      spinning the robot leaves the turret on the nose, and a feed does not move it. **Stop:**
      "DROPPED" on the Robot page → the note says which sign or cable; back to the bench.
- [ ] **Both robots: unlock and track** (`TurretSubsystem.lockedForward` false in Panels, the
      mentor's call, only after the two items above). Basic Drive, pose known, turret mode AIM.
      **Good:** the turret stays on our CELL while the robot spins on the spot both ways and
      drives past the HIVE; it goes all the way round with no stop; `/Turret/ErrorDeg` in the log
      stays within a few degrees in a normal turn. A turn it cannot keep up with (faster than
      `topSpeedDps`) leaves it behind and it catches up after. Lagging in every turn →
      `topSpeedDps` is set too high or `feedforward` too low; leading → the other way.
      Then pull logs: the session reads the error against the turn rate.

## 3. The selected Autos, on the field (HIVE upright, preloads in, Panels open)

Use the work order above to select checks; the detailed mechanism checks below are not all Belding gates. Run each from its start, alliance from §2.

- [ ] **Autos keep the park (`belding-park`: Endgame PARK FIRST, then `BuiltAuto.parkAfterVolley` on):** R-NoCross and
      R-Solo once each, loaded, HIVE upright. **Good:** R-NoCross parks every run; when its second
      volley ends late the Match page and the log say `… no time to park after it, parking now`
      and it parks from RIGHT_LAUNCH_CATCH; R-Solo still fires its third volley and parks by about
      29 s. **Stop:** R-Solo parks instead of its third volley every run → note the time it gave
      and tell a mentor (the INIT menu's Endgame TIPS FIRST is the old rule; was Panels `BuiltAuto.parkAfterVolley` off).
- [ ] **Loop-time cuts, before and after:** Loop Time Baseline and one R-Solo run on the selected build,
      then the same on branch `claude/adoring-dirac-3ag180`, then 2 min of Basic Drive on it (intake
      to full, drive, fire four). Compare with `tools/pull-logs/read_logs.py series`:
      `/Robot/LoopMs` (median, p95), `/Loop/PageMs` (p95), `/Loop/Subsystem/ColorSensorSubsystemMs`,
      `FeederSubsystemMs`, `LauncherSubsystemMs`, `IntakeSubsystemMs` (means). **Good:** PageMs p95
      well under 8 ms; Launcher, Intake and Feeder means each lower by about the current reads they
      dropped (Feeder stays near 3.6 ms: that is the Expansion Hub's bulk read, not the feeder);
      ColorSensor lower while `/Intake/HoldingForFull` is 1 (`/ColorSensor/Watching` 0 there). The
      lane still goes full (indicator green, "Wait for IntakeFull" ends on the sensor), full clears
      in the first loop of a feed, and every volley still feeds all four. **Stop:** full late or
      stuck → `ColorSensorSubsystem.readIdleEveryMs` 50 in Panels (reads as before) and note the
      log; Panels field too jumpy → `FieldLayers.drawEveryMs` 100.
- [ ] **Panels disabled costs the loop nothing:** on the branch, run the Panels disable OpMode, then
      Basic Drive 1 min. The match log has the event "Panels disabled: no field view and no Panels
      telemetry this run", and `/Loop/PageMs` p95 is near the Match page's ~0.1 ms (no 7–8 ms field
      sends). Re-enable Panels and confirm the field and graphs come back. **Stop:** the event is
      missing with Panels off → `PanelsSwitch` cannot read the setting; note it in the PR.
- [ ] **Each selected Auto once:** L-NoCross and R-NoCross, then the two together.
      **Good:** no FAULT or robot/HIVE contact; verify the missed-TIP behavior before
      calling either routine qualified. See the work order above for the intended result.
- [ ] **L-NoCross: the two CELL checks in its Otherwise route**, drawn and exported 10 Nov
      ([the change, step by step](belding-auto-review.md#1-l-nocross-check-the-cell-before-each-volley-in-the-otherwise-route-about-3-points-a-match-in-playoffs-fairly-sure)).
      As exported, every route ends on LEFT_LAUNCH_CATCH and goes on with the steps below the wait,
      so the one endgame guard watches all of it: "RIGHT CELL still up?" seen up fires at the RIGHT
      CELL and then drives to LEFT_LAUNCH_CATCH if the guard lets it (else it parks from
      RIGHT_LAUNCH_CLOSE, the bent park). New drives, never driven on a robot: RIGHT_LAUNCH_CLOSE →
      LEFT_LAUNCH_CATCH (the existing curve reversed, turning over its second half, drawn 3.0 s) and
      WALL_FLOWER_STAGING → RIGHT_LAUNCH_CLOSE (straight, drawn 1.8 s): time both, and watch the
      first under the HIVE. In the simulator it scores as master does with every curated partner
      and parks every run; with a partner whose TIP lands while we cross, the 4 preloads go into
      the up LEFT CELL instead of the down RIGHT one (0–1 at a down CELL, master 4), with no time
      left for a second volley.
      Run it against three partner set-ups, each with the TIP wait timing out:
      - a partner that TIPs the RIGHT CELL a second or two after our 8 s limit (tip it by hand);
      - no TIP at all;
      - our own RIGHT volley not tipping it.

      **Good:**
      - "TIP seen?" ends on `LeftCellUp` within 0.75 s whenever the RIGHT CELL went down, and the
        robot goes back to LEFT_LAUNCH_CATCH.
      - "RIGHT CELL still up?" sends the WALL FLOWER's pieces to whichever CELL is up.
      - No volley at a down CELL.

      **Stop:** a check times out with its CELL in plain view and settled. Note how long the camera
      took in the log and in the PR.
- [ ] **Every volley after the first waits for its CELL to be seen up** (12 Nov, R-Solo, R-NoCross
      and L-NoCross; the first volley, into the RIGHT CELL the manual starts up, is the one with no
      check). New checks, none run on a robot:
      - R-Solo: "RIGHT CELL still up?" (0.75 s) before the volley back at RIGHT_LAUNCH_CLOSE, and
        "LEFT CELL still up?" (0.75 s) before the third volley.
      - R-NoCross: "RIGHT CELL back up?" before the third volley, waiting until 22 s on the match clock.
      - L-NoCross: "RIGHT CELL up?" (0.75 s, after "TIP seen?") before its first RIGHT volley;
        "LEFT CELL up?" and "LEFT CELL back up?" before each LEFT volley, waiting until 23 s.

      A check that times out fires nothing: the robot parks, or on L-NoCross's no-TIP route
      drives back to LEFT_LAUNCH_CATCH. A drive into a checked volley no longer opens the gate on
      the way in, so that volley starts from a stopped robot. Each check is a Wait step with an
      Otherwise in the Visualizer; all three Autos open in the builder. Run each Auto with the HIVE left alone, then with the
      checked CELL held down by hand at each check in turn.

      **Good:** with the CELL up, each check ends on `CellUp` (or `RightCellUp`) within about
      0.1 s and the volley fires; held down, the match log has the check `timed out`, no ball
      leaves, and the robot parks in time. **Stop:** a check times out with its CELL up, in plain
      view and settled → save the match log and note how long the camera took; a volley that used
      to fit now starts too late to finish → note the times of the drive's end and the gate.
- [ ] **The HIVE tracker counts only what the camera sees** (branch `claude/pensive-mccarthy-0wkna8`):
      one R-Solo run and two minutes of TeleOp, filmed, turning away from the HIVE and back several
      times, with one TIP made by hand while the robot sits still facing it. **Good:** no
      `HIVE (…): TRANSITION` line as the robot turns away, only `UNSEEN`; after each turn back the
      HIVE line names the CELL the video shows up; the hand TIP reads `TRANSITION`, then the other
      CELL; the Robot page's "at least N TIPs" is never above the video's count. In TeleOp with no
      CELL in view, the `speed table … (odometry, <CELL>)` line names our CELL at the robot's end of
      the field. **Stop:** the hand TIP reads `UNSEEN` before the camera settles it → note the
      seconds from `TRANSITION` to the settled line (`HiveTracker.Tuning.confirmSeconds`, a number).
- [ ] **R-Solo's second TIP: count what lands.** Film 5 R-Solo runs from the side, and count the
      pieces that land in the LEFT CELL from V2 and V3. At Belding it never TIPped (0 of 7), while
      the simulator TIPs it every time.
      - **It reaches 7 less than about one time in four:** draw R1 (park after V2, dropping the
        SCORING FLOWER leg; [review](belding-auto-review.md#3-dont-add-a-second-branch-to-r-solo-yet-first-find-out-why-its-second-tip-never-comes-no-change-the-open-question-is-worth-up-to-20)).
      - **Otherwise:** keep R-Solo as it is.
- [ ] **RIGHT_PARK moved 3 in toward LEFT_PARK (y 95.7 → 98.7), unseen: check it on the tape.**
      At Belding the scoreboard gave AUTO PARK to every LEFT_PARK end (6 of 6) but to RIGHT_PARK
      4 of 6 (not in Q-4, red, or Q-31, blue), from the same logged pose each time (14.1–14.5,
      95.6–96.1, or its blue turn); by the field model its centre was only 1.4 in inside the zone's
      edge. The move was made from those numbers, with no robot on a field (R-Solo, R-NoCross and
      the R-Two-Tip draft re-exported; in the simulator both still park and touch no partner on
      LEFT_PARK). Put the robot on RIGHT_PARK and look at the tape from above, then put a second
      robot on LEFT_PARK. **Good:** clearly over the line, and a hand's width between the two
      robots (the model leaves about 2.7 in for 16 in frames). **Stop:** still on the line, or the
      two touch → move RIGHT_PARK again in the Visualizer and Save team spots, by what the tape
      shows. [PR #373], [#516]
- [ ] **Stick down on the drive in:** spotters at WALL_FLOWER_STAGING and SCORING_FLOWER_STAGING,
      R-Solo, two picks each. **Good:** the stick swings down about 18 in before
      the robot stops and touches nothing before the push. **Stop:** it touches → Panels
      `FlowerPicker.stick.lowerWithinIn` 12, write it back. [S5 seam §2], [PR #378]
      Belding stream (7 Nov): at the WALL FLOWER it swings from 12–17 in out, is down 4–5 in before
      the stop and reaches the FLOWER's foot with no visible knock; the SCORING approach is hidden behind
      the FLOWER and wall, so only the SCORING FLOWER still needs spotters.
- [ ] **The stick lowers earlier at the WALL FLOWER:** the 3–4 Nov Auto picks read `prep done on
      the way in` 0.52–0.55 s at the WALL FLOWER (SCORING FLOWER 0.80–0.84), under the 0.7 s this check
      wanted, so its Stop applies: Panels `FlowerPicker.stick.lowerWithinIn` 24, then the stick line above.
      **Good:** X ≥ 0.7 at both FLOWERs and the stick still touches nothing. Write 24 back if so.
      [S5 seam §4], [PR #378]
      Belding (24, master's value since 5 Nov): WALL 0.62–0.73 s in 11 Auto picks (4 reach 0.7), FAR
      0.94–1.29 s; on video the WALL stick lands 0.2–0.4 s before the stop, touching nothing seen.
- [ ] **Time GARDEN gathers in Autos** (R-NoCross and L-LeftUnderHive, or L-Clockwise with Pickup
      GARDEN, GARDEN loaded with its 4 POLLEN, two runs each; count the next volley). No Auto gather
      has run on the 19 Nov defaults (dwell 150 ms, `intoCornerDeg` 15, `stallMs` 400):
      `AutoRegistration.GARDEN_GATHER_TYPICAL_S` 3.0 rests on 19429's TeleOp button gathers of 18 Nov,
      2.26 to 2.50 s without their line-up (`logs/2026-11-18-19429-RC`). **Good:** every
      `Last GARDEN gather: N s` line is under 3.0 (about 2.5). **Stop:** one over 3.0 → write the line
      down and raise the number to cover it, and `gardenGatherS` in `TeamCode/autos/timing.json`. [S5], [PR #384], [PR #378], [PR #422], [PR #553]
- [ ] **GARDEN gather, stick down on the drive in (13 Nov; never run):** spotter at the GARDEN
      corner watching the stick and both walls, L-LeftUnderHive, or L-Clockwise with Pickup GARDEN (they
      arrive facing the GARDEN), then R-NoCross (it turns half a turn evenly on its way in). The
      stick may come down early only on a drive that ends facing the GARDEN, once the robot has held
      that facing 0.2 s (`GardenGather.autoStick.facingHoldMs`), never while it turns. **Good:** on the L Autos
      the log says `GARDEN gather: stick down on the drive in, N in to go` with N near 24, then
      `prep done on the way in, 0.7 s ago` or more and `PREP 0.2 s` or less, and the stick touches
      no wall and no ball before the drive in. On R-NoCross there is no `stick down on the drive in`
      line at all: the card lowers it standing, `PREP 0.7 s`, as before. **Stop:** the stick comes
      down while the robot is still turning, or touches a wall → Panels `lowerOnDriveIn` off (the
      card lowers it itself) and write down the heading and where it touched; it only touches the
      floor ahead of a ball → `approachLowerWithinIn` 12.
- [ ] **R-NoCross and R-Clockwise: draw the turn to GARDEN_STAGING finished early (Visualizer):**
      both turn from 90° to 270° evenly over the whole drive, so the robot is 22° off with 6 in to go
      and the stick stays up until the card (0.7 s standing). Draw the heading turned to 270° by
      about halfway, held from there, and export. The turn passes through facing the side wall, so
      it must be over while the robot is still well out from it. **Good:** the robot faces the
      GARDEN from about 24 in out, the log says `stick down on the drive in`, and the gather starts
      with `PREP 0.2 s` or less. **Stop:** the faster turn swings the robot off its line or toward
      the wall → the old drawing, and the 0.7 s stays.
- [ ] **A volley before the park,** from any Auto run whose trace shows `going for it, not
      parking` (pull its log). **Good:** that volley's last ball left before 30 s on the match clock
      (the launcher's shot count), and the robot ended AUTO at the launch spot, touching no wall
      (LEAVE). **Stop:** the last ball left after 30 s → note the volley's path end → gate open → last
      ball times: `AutoRegistration.LAUNCH_ALL_LAST_PIECE_S` (4.0) is short. [PR #422]
- [x] **Fixed by the PIDF tune (#444), mentor 5 Nov.** **Launcher overshoot after a drive:** 4 Nov 00:48 the launcher ran to about 1680 ticks/s of
      1595 ±60 after each drive to `LEFT_LAUNCH_OFFSET`, and `AtSpeed` stayed false about 0.7 s, so
      the gate opened 0.98–1.12 s after arrival where the settle alone took 0.38–0.57 s. Graph
      `/Launcher/LeftTicksPerSecond`, `RightTicksPerSecond` and `AtSpeed` in Panels over an R-Solo
      run. **Good:** at speed by the time the robot settles. **Stop:** it overshoots again → it is
      the launcher's speed loop (a tuning issue for its own PR), and each volley costs ~0.5 s until
      then. [PR #422]
- [ ] **CellUp with the CELL already up:** L-NoCross at `LEFT_AUTO_HIVE` with the left CELL
      tipped up by hand first (or a partner's tip over before the wait starts). **Good:** the wait ends
      at once and the Auto fires, not at its limit (9 s on the match clock). Then with the
      CELL **down** and nobody tipping: it waits out its limit and fires anyway (the Auto's own choice for now). **Stop:** it waits with
      the CELL up, or fires at once with it down → save the match log; check which CELL the robot
      aims at from its end of the field (`AutoRegistration.aimedLeft`). [PR #377]
      *Belding (7 Nov):* no L-NoCross run started its wait with the CELL up. R-Solo Q-27 (20245) did: the red CELL tipped about 6 s in and stayed up, and its wait ended "CellUp after 0.02 s". The CELL-down half ran three times (Q-14 20245, M-7 20245, M-9 19429): video shows the CELL down at each 8 s limit, and the Auto took its no-TIP route.
- [ ] **L-NoCross's TIP wait on the match clock:** the wait set to 12 s in INIT, nobody tips.
      **Good:** the trace shows `Wait for TIP or CELL up: 12.0 s on the match clock` about 12 s into
      the match, then the no-TIP route. **Stop:** it ends at 9 s or counts from its arrival → save
      the log. [PR #391]
      *Belding (7 Nov):* every L-NoCross run had the limit at the drawn 8 s (nobody entered a later shot). The three timeouts ended "8.0 s on the match clock" 7.00–7.12 s after the wait began, so the limit is on the match clock. The 11 s setting was not tried.
- [ ] **Early park from L-NoCross's no-TIP route:** nobody tips, the wait set late (16 s or more)
      so time runs short at RIGHT_LAUNCH_CATCH or WALL_FLOWER_STAGING.
      **Good:** "parking from the spot the robot is on", the park from RIGHT_LAUNCH_CATCH bending west
      of the Red HIVE, parked by 30 s. **Stop:** it touches the HIVE → note the pose; bend that park
      (P on the step) in the Visualizer. [PR #391]
      *Belding (7 Nov):* the bent RIGHT_LAUNCH_CATCH park never ran. Q-14 (20245) parked early from SCORING_FLOWER_STAGING: it reached LEFT_PARK (127.2, 24.2) at the field's 30 s, still slowing, against the partner by the wall and nowhere near the HIVE. M-7 (20245) parked early from LEFT_LAUNCH_CATCH with 1.4 s left of a 2.9 s park: it was still at 24 in/s at the field's 30 s, and the disable stopped it about 9 in short of LEFT_PARK. Our PLAY was 0.9–2.6 s after the field's start, so our 30 s ends that much after the field's.
- [ ] **A launch's time limit never cuts a feed;** the Auto graphs the launcher in Panels. **Good:**
      every launch feeds its full `LaunchCards` time; launcher graph live. [PR #333], [PR #334]
- [x] **Fixed by the PIDF tune (#444), mentor 5 Nov.** **Launch on the approach: fix the launcher overshoot first.** It is a separate issue. After a
      dip the wheels overshot to about 1680 tps and kept AtSpeed false for about 0.7 s (3 and 4 Nov
      R-Solo logs), and the approach's gate waits for AtSpeed too. **Good:** `at_speed` in Panels
      stays 1 through the drive into LEFT_LAUNCH_OFFSET. **Stop:** still overshooting → judge the
      next two lines only on runs where the trace shows `LaunchAll opened the gate on the approach`.
      [PR #430]
- [ ] **Launch on the approach: hit rate against firing still.** R-Solo, three runs with
      `LaunchCards.launchOnApproach` on (the default) and three with it off. Count the balls that
      score from each LaunchAll after a drive. From the logs, time each arrival → first ball (was
      1.9–2.0 s at LEFT_LAUNCH_OFFSET). **Good:** the same hit rate, with about 0.5 s or more saved
      per LaunchAll after a drive. The late-turning drive from SCORING_FLOWER_STAGING shows no
      `opened the gate on the approach` line. **Stop:** more misses on → `PathEndSettle.launchWithinIn`
      3, again; still worse → `launchOnApproach` false. Write back the one that held. If it stays
      on, the measured LaunchAll time goes into `volleyS` in `TeamCode/autos/timing.json` and the
      Visualizer's LaunchAll time: both still plan the 4 s measured before #430.
      [PR #430]
- [ ] **Launch on the approach through the CELL check (23 Nov 2026).** Every volley after an Auto's first now
      opens its gate on the drive in too, while the camera reads the CELL up (`AutoKit.CheckApproach`). At
      Belding and Fruitport none did: the gate opened 0.1–0.6 s after the path's end. R-Solo, HIVE with our
      LEFT CELL up, three runs. **Good:** the trace shows `LaunchAll opened the gate on the approach` on the
      drive to LEFT_AUTO_HIVE and `CellUp (gate opened on the approach)` on the check; the balls go in as
      often as before; `read_logs.py steps` shows the LEFT volleys' gate wait negative. Then one run with the
      LEFT CELL down: no gate opens, the check times out and parks, `LaunchAll did not follow its approach`
      or nothing at all in the trace. **Stop:** a ball at a down CELL, or more misses → `launchOnApproach`
      false (turns off both) and bring the logs.
- [ ] **Early gate: open ahead of launch speed (`LaunchCards.gateLeadS`, 0 = off, the default).**
      R-Solo (its preloads fire from rest at PLAY), filmed from the side so the first ball's flight
      shows. Three runs at 0, three at 0.3, three at 0.5, Panels → LaunchCards. Count the balls that
      score from each LaunchAll, the first ball of each volley above all. From the logs: PLAY → gate
      (was 0.42–0.70 s on 19429, 0.52–1.35 s on 20245 at Belding) and the `opened the gate, N s ahead
      of launch speed` lines; `/Launcher/SecondsToSpeed` against when `/Launcher/AtSpeed` really came.
      **Good:** the same hit rate, the volley's last ball about the lead sooner → write back the
      largest lead that held, never past 0.58 s (the fastest gate-to-first-ball at Belding). **Stop:**
      the first ball short or long → back to the lead below it; if it is short at 0.3 too, leave it
      0. A first ball that left within about 0.1 s of the gate was already against the wheels: it
      says nothing about the lead, but count it as a miss if it missed.
- [ ] **The looser settle (aimed and slowing, under 6 in/s):** read the `settled X s after path end`
      lines from the same runs with `launchOnApproach` off. **Good:** X under 0.3 s (was 0.38–0.57),
      and hits as good as before. **Stop:** misses → `PathEndSettle.slowSpeedInPerSec` 3.
      [PR #430]
- [ ] **Clockwise pair: R-Clockwise beside L-Clockwise.**
      [The plan, the stops, the times and the simulator's tables](../TeamCode/autos/clockwise.md). Not yet
      driven as a pair. Run with the DS AUTO
      timer on. Every volley is from a spot the drivers' Square goes to, and the guard
      plans a volley at 2.5 s (4.0 until 12 Nov), for every Auto. In this order, since each step
      decides whether the next is worth running:
      - **Volleys from the six launch spots, in TeleOp first:** eight pieces each from
        RIGHT_START, LEFT_WALL_HIVE, LEFT_WALL_NEAR and RIGHT_WALL_NEAR (hold Square; about 50 in)
        and from RIGHT_CLOSE_HIVE and LEFT_CLOSE_HIVE (hold Square from the middle tile row in front of them; about 32 in), counted on
        video. **Good:** 7 or 8 of 8 stay in from each. **Stop:** a spot holds fewer → note which
        and by how much; the pair shoots from all six.
      - **How long a volley really is**, from `read_logs.py steps` on every Auto run tonight:
        the whole card, the gate wait, and gate to last ball. **Good:** the card is 2.5 s or less
        in most volleys. **Stop:** most run about 4 s (the counter missed a ball and the feed ran
        its 3.5 s) → `AutoRegistration.LAUNCH_ALL_TYPICAL_S` and `LAUNCH_ALL_LAST_PIECE_S` go back
        up, or a late volley eats the park in every Auto.
      - **Each robot alone, HIVE in place, no partner, the new paths:** R's outside lane from the
        WALL FLOWER and from the GARDEN onto LEFT_CLOSE_HIVE (in front of the HIVE, on L's road:
        L must be gone); LEFT_CLOSE_HIVE to the SCORING FLOWER; back under the HIVE from
        the half turn from the SCORING FLOWER to LEFT_CLOSE_HIVE and the park from there; and
        from LEFT_CLOSE_HIVE under the HIVE nose-first to RIGHT_CLOSE_HIVE (it turns to the HIVE
        after it is out from under it) and the outside lane from there. L's 2.4 in
        slide to LEFT_WALL_HIVE; under the HIVE to RIGHT_START and its park from there; under the
        HIVE to the GARDEN and on to RIGHT_WALL_NEAR; under the HIVE to LANE_END and on to
        WALL_FLOWER_STAGING (it turns west just past the end of the HIVE's foot bar: watch that
        corner), and the FLOWER to RIGHT_WALL_NEAR. **Good:** no touch of the HIVE's feet, a
        FLOWER or a wall but at the spot itself; write each drive's seconds beside the drawn
        ones. **Stop:** a corner touches → note the pose and bend the path in the Visualizer.
      - **Arriving on a wall.** Three of the four wall-row spots end against a wall with the robot still
        rolling (a path card never settles). **Good:** the launch starts within about 0.5 s of
        arriving and the pose has not jumped. **Stop:** the robot bounces off or the Pinpoint
        faults → note the speed it arrived at.
      - **Turning with a load.** On 12 Nov (20245) pieces left the intake on both backward legs;
        every loaded leg is now nose-first. Four POLLEN in the lane: R from the WALL FLOWER up the
        outside lane onto LEFT_CLOSE_HIVE (it turns north at once, then round to aim), R from the
        SCORING FLOWER to LEFT_CLOSE_HIVE (a half turn in 13 in), and L from GARDEN_STAGING and
        from the WALL FLOWER to RIGHT_WALL_NEAR, at Auto speed. **Good:** four still in the lane
        at each end, five runs of each. **Stop:** a piece leaves → note where on the path, and
        whether braking or the turn did it.
      - **The two parks, both robots.** RIGHT_PARK and LEFT_PARK leave 2.7 in between parked
        robots. Park R first, then run L's park; then the other order. **Good:** neither touches
        the other coming in (L turns east of the park zone and drives straight in; R comes in
        along RIGHT_PARK's own line). **Stop:** a touch → note which robot was moving and where.
      - **R's view of the HIVE at each stop:** `LeftCellUp` on LEFT_CLOSE_HIVE (270°),
        `RightCellUp` at RIGHT_CLOSE_HIVE having backed in (90°), and `RightCellUp` from
        LEFT_CLOSE_HIVE (270°). L: `LeftCellUp` on LEFT_WALL_HIVE and `RightCellUp` on
        RIGHT_WALL_NEAR (66.9°). **Good:** each within 0.3 s of arriving with that CELL up.
        **Stop:** the camera does not settle the CELL → note which tags it does see.
      - **The spill after a TIP, on video, with pieces in both CELLs:** how long after the last
        ball leaves the last spilled piece is still falling, and where the spill lands at each
        end. R does not wait before backing under the HIVE from the SCORING FLOWER (in the simulator
        it drove into falling pieces in about a third of the runs where it crossed), and L waits to
        22.5 s (TLr) on RIGHT_START after a rescue volley. **Good:** nothing still falling when
        either moves, and no piece lands on a robot standing on a wall spot. **Stop:** a piece
        does → write the seconds and where; the waits change in the Visualizer.
      - **The times, from `read_logs.py steps` on each run's log:** `LeftCellUp` for L (T1
        9.5 s; the Belding films have it as late as 9.98 s, so expect to raise it); R on
        LEFT_CLOSE_HIVE and its volley's end (T2 15.5 s, TS 17.6 s; drawn 13.2 and 17.0 s); R's
        SCORING FLOWER pick's end (T3b 22.2 s; drawn 21.3 s); R at LEFT_CLOSE_HIVE (T3 23.2 s; drawn 23.1 s); L on
        RIGHT_WALL_NEAR (T4 22 s) and each robot parked (TL 22.7 s). **Good:**
        each within 0.5 s of the drawn. Otherwise set the row in INIT for the next run and write
        the measured value on the PR; the drawn values change only in the Visualizer.
      - **The look, and the Priority row.** After the SCORING FLOWER R turns to LEFT_CLOSE_HIVE and
        asks for RIGHT up until 23.2 s. With L's preloads and R's first load in LEFT (TIP 2 comes):
        on Priority THREE_TIP R goes under the HIVE nose-first and shoots at RIGHT, and is not
        parked at 30 s; on PARK it waits to 26.4 s and parks with its load. With TIP 2 held back
        (hold L's preloads): R shoots at LEFT and parks. **Good:** the trace shows the row taken,
        the last ball at RIGHT leaves before 30 s on the DS timer, and the robot is off the walls
        when AUTO ends. **Stop the run by hand** if L is still in the lane when R leaves
        LEFT_CLOSE_HIVE for its park. Write when R reached LEFT_CLOSE_HIVE, when `RightCellUp`
        fired, and when its last ball left: T3 (23.2 s) and T3b (22.2 s) are set from the simulator.
      - **The fallbacks, on purpose, both robots:** hold R's preloads back (L1 "no": at 9.5 s L
        crosses, shoots from RIGHT_START and parks at 22.5 s; R parks at 15.5 s with its load),
        then L's. **Good:** the trace shows those rows, and both robots park.
      - **The other pickup:** Pickup GARDEN on R and WALL_FLOWER on L. **Good:** L stands at the
        LANE_END until 14.0 s (TF) and R has passed the WALL FLOWER by then.
      - **Shot trigger TIMER on both,** with T1 8 and T2 13 set in INIT, the camera covered.
        **Good:** each stop shoots at its time; nothing waits on the HIVE.
- [ ] **Drive times for the planning numbers** ([#504], the Belding timing analysis): a Utility
      that follows a Pedro path, empty and again with 4 POLLEN in the lane, a
      charged battery (note `/Robot/BatteryVolts`), three runs each. (a) A straight 90 in run at a
      constant heading, (b) the same 90 in with a 180° turn spread along it, (c) R-Solo's
      `WALL_FLOWER_STAGING` to `LEFT_LAUNCH_CLOSE` (it turns 270° on the way). Read each run's
      `auto: path` to `path end` seconds and `/Drive/OdometrySpeedInPerSec`. **Good:** (a) peaks
      55–63 in/s and takes about 2.4 s; (b) and (c) cruise 20–30 in/s, (c) 3.6–4.3 s, as at
      Belding: then the simulator's `TURN_SHARE_RAD_PER_S` (130°/s) stands. A loaded run more than
      0.3 s slower than the empty one means the planning numbers need a loaded value.
      **What these runs decide** (10 Nov, from the 17 Belding logs): the Visualizer's drawn times
      are within 0.1 to 0.6 s, on the slow side, for every kind of Auto drive but one: the 90 to
      100 in curves from `WALL_FLOWER_STAGING` to the left launch spots, drawn 2.9 s, driven in a
      median 4.1 s (R-Solo, 9 runs) and 4.3 s (L-NoCross, 2). Timing every drive by the
      simulator's shared-wheels rule (130°/s) in the Visualizer was tried and not kept: it put
      those curves at 4.35 s but made the rest worse (51 in with a 90° turn: 2.3 s against 1.8 s
      driven; 13 in with a 180° turn: 1.8 s against 1.2 s; 92 in with its 180° turn in the first
      fifth: 3.8 s against 2.6 to 2.9 s). A 180° turn bunched at the start of a 92 in drive cost
      nothing, so the slow curves may be their sharp bend, not their turn: (b) against (c) tells
      which, and so whether turning the short way (the R-Two-Tip draft) would help.
      **Also:** the two Belding runs that crawled for 4 s about 10 in short of `LEFT_LAUNCH_CLOSE`
      / `LEFT_LAUNCH_CATCH` (20245, 14:39 and 16:53 hub time) look blocked: check the match video.

- [ ] **The lane pair: R-LeftUnderHive and L-LeftUnderHive (R-OutsideLane and L-UnderHive until 20 Nov), on the
      Autonomous menu since 16 Nov** (they were the Utilities Drive: R-OutsideLane and Drive: L-UnderHive). Redrawn that day onto the
      Autos' launch spots and never driven: where the steps below say L4, read `LEFT_AUTO_HIVE` for
      L and `LEFT_AUTO_OFFSET` for R; R5 is `RIGHT_AUTO_OFFSET` and R4 `RIGHT_AUTO_HIVE`.
      [Routes and the simulator's numbers](../TeamCode/autos/drafts/README.md#the-lane-pair-r-outsidelane-and-l-underhive).
      In this order:
      - **Each alone, no pieces:** it drives its route and parks. **Stop:** it touches the HIVE, a
        FLOWER it is not picking, or crosses the centre line → save the log.
      - **R alone, four preloads:** note the match second its LEFT volley ends. Past 15.5 s it parks
        from the left spot (expected today); before 15.5 s it goes on to the SCORING FLOWER and R5.
      - **Both together,** four preloads each. Count the pieces that stay in from L4 (L's preloads)
        and from the same spot by R (its WALL FLOWER load), and the TIPs.
      - **The Pickup row:** in INIT each trial shows `▶ Pickup ◀▶: WALL_FLOWER` (R) or `GARDEN` (L);
        D-pad left and right change it and the line turns amber. **Leave both as drawn.** The swap
        (R `GARDEN`, L `WALL_FLOWER`) waits on a quicker GARDEN gather: the robots meet at the south
        end. To try it, run R alone on `GARDEN` first and note the second it leaves the corner.
        **Good:** by about 9.5 s. Later → do not run the swap as a pair.
      - **Does R keep its four going up the lane?** It drives intake first now, turning to the
        HIVE only at the end. Count what its LEFT volley fires. **Good:** 4. **Stop:** 3 → note
        where the ball left (the film), and whether it was in the last turn into the spot.
      - **Time R's leg from the WALL FLOWER to the left spot** (`auto: path wall lane north` to
        its `path end`). Drawn about 3 s; the simulator says 4.4 s. **Good:** under 3.6 s, and the
        third volley fits on a 2.5 s volley. Over 4 s → R parks after its LEFT volley; say so.
      - **Does L clear L4 before R gets there?** Both fire from L4. Note the match second L leaves
        it and the second R arrives (simulated: R within reach at 12.0 s, there at 13.2 s). **Stop:**
        R arrives while L is still on the spot or just leaving → note both seconds; the fix is a
        short wait for R, which costs its third volley.
      - **R's park from L4:** it squares up and drives into `RIGHT_PARK` straight. **Stop:** it
        comes in at an angle beside a parked robot → save the log.
      - **If R goes on while L is on the right side:** R5 and R4 overlap, and R passes the GARDEN
        as L leaves it. **Stop the run** if they are closing, and note the match second.
      - Film each paired run from the side.
## 4. Basic Drive at one FLOWER (Panels → FlowerPicker; tape measure)

The pick-depth session. Procedure and tables: [S5 At the robot]. The student version of the same
measurement is [#255].

- [ ] **Pose on the field:** face the HIVE, relocalize. **Good:** no "refused". [S5 §1]
- [ ] **Touch point and stick reach, by tape.** **Good:** touch point within 1 in of 12.4 in; stick
      reach ahead of the face written down (must be < `retractAfterBackIn` 6). **Stop:** off by more
      → measure the FLOWER's position first. [S5 §2]
- [ ] **`contactStandoffIn` 7.0 (the default since 4 Nov), then 8.0 and 9.0: three picks each,**
      reloading between, in the R-Solo Auto where the start pose is known. The red WALL FLOWER
      stalled at 10.0 to 10.4 in at both 5.0 and 7.0 (3 Nov), so expect the same stall at 8.0, and at
      9.0 a pose 1 in short may end `reached` again. **Good:** every push ends `stalled`, 1.0-1.3 s,
      the lane reads FULL within about 1.2 s, robot square. Read the value from each pick's start
      line (`read_logs.py picks`). [S5 §3-5]
- [ ] **Pose 2 in long, then 4 in long,** at the best value; then **9.5, three picks** if time.
      **Good:** 2 in long changes nothing. [S5 §6–7]
      **Stop (whole block):** `timed out`; skew > a few degrees (try `pushSpeed` 0.4); the stick
      swinging up near the FLOWER. Results → the PR that changes the default. [S5]
- [ ] **TeleOp, stick already down, press pick.** **Good:** no 0.7 s pause; stick up, as before.
      [S5 seam §5], [PR #378]
- [ ] **Pick from about 55 in, and from the line-up spot turned 90°.** **Good:** it reaches; it
      turns before it pushes. [S4 §7], [PR #281]
- [ ] **Ten picks from loaded FLOWERs:** pieces left behind. **Good:** none left, no waiting on an
      empty FLOWER (the dwell also ends on `full` since #384). **Stop:** tune `dwellQuietMs`. [S4 §7]
- [ ] **A wedged intake backs itself out** (`WedgeClear`, on; `IntakeSubsystem.clearWedge`, #507).
      At Belding the roller stalled in 8 of the 17 match logs (under 50 ticks/s at 7–10 A; it runs
      at about 2400 and under 3.4 A), the worst for 13 s with an empty lane (Infrared Q26). Now a
      stall of 1 s with nothing under the lane sensor backs the roller and stars out for 0.25 s
      (the prefeed follows the stars, as in a reject), at most 3 times in a row. Bench, intake on,
      lane empty: roll in pairs of POLLEN side by side, 20 pairs, and hold one piece against the
      roller by hand once. Then with the lane full (4 in, the light green) push a 5th at the mouth
      for 3 s. **Good:** each wedge logs `intake: wedged … backing out, clear N` and the pair then
      goes in; held by hand it tries 3 times and stops; the full lane never backs out and keeps all
      4; a FLOWER pick in R-Solo still ends as before. **Stop:** it backs out with pieces in a
      healthy lane, or throws a piece clear of the robot → Panels `clearWedge` off, and note the
      `/Intake/TicksPerSecond` and `/Intake/CurrentAmps` at that moment. The 0.25 s (`wedgeBackMs`)
      is a guess: write back what frees a pair without throwing it. This is the code half of the
      fix list's "stop two pieces wedging"; the guide or sprung wall at the pinch is still open.
- [ ] **FLOWER pick: a 1 s dwell, ten picks on 20245 first** (Panels `FlowerPicker.dwell.dwellMs` 1000,
      from 2000; a number, no code; `routine` MASTER). Do this before the three-routines line
      below if PR #550 is not on the robot yet: it is the cheap way to a faster pick, and the
      biggest single part of what `FAST` does. Why: of a Belding Auto pick's 3.6 s (median 3.68, 23
      picks, match logs), 2.0 s is the dwell, and on 20245 it is mostly waiting: the FLOWER is empty
      within about 0.8 s of contact (Q-27, film) and the 4th piece comes in as the robot backs out;
      of the pieces that do arrive in a dwell, half are in by 0.5 s after contact and nine in ten
      by 1.4 s (78 Auto picks, intake current). So a 1.0 s cap gives up some late pieces: that is
      what this counts. Expected pick: about 2.6 s.
      *Setup:* as the line below (empty lane, 4 POLLEN in the FLOWER, reload every pick). R-Solo
      from the Red audience marks, five runs, so five picks at the WALL FLOWER and five at the
      SCORING FLOWER; the last five runs at 2000 on the same night are the baseline if there is no
      20-pick baseline yet.
      *Write down, per pick:* pieces the next volley fired (by eye or phone; `read_logs.py steps`
      for the wheel-dip count, never the lane count or the shot counter), pick time (`Last FLOWER
      pick: N s`), how the dwell ended (`DWELL N s (dwellMs)` or `(full)`), and pieces left on the
      floor or in the FLOWER.
      **Good:** 4 fired from at least 9 of the 10, nothing left behind, pick time about 1 s under
      the 2000 runs → go on to 20 at each FLOWER (18 of 20), then write 1000 into `FlowerPicker`,
      re-measure `AutoRegistration.PICK_FLOWER_TYPICAL_S`, and tell whoever owns the Autos that
      each pick is about 1 s shorter. **Stop:** 3 or fewer from more than one pick → try 1400 (the
      nine-in-ten mark), ten more; still short → leave 2000 and say so here. On 19429 only after its
      stick check (§7): its dwell brought nothing in 7 of 13 Belding picks, so a shorter one loses
      little there but proves nothing either.
- [ ] **The lane count after a pick or a gather: does it say what is in the lane?** Reported
      by two Auto chats on 16 Nov (`doc/auto-handoffs.md`): on three picks of 14 Nov (20245)
      `/Lane/Count` read 2, 3 and 1 where the volleys then fired 4, 4 and 5, and `/Lane/Full` was
      right on two of the three. The colour sensor refreshes about every 130 ms and saturates, so
      it cannot count balls that touch; the beam break of [#213] is the fix. Until then nothing
      decides on "the lane is not full" from the count. Ten picks at a FLOWER, on each robot:
      write the Robot page's lane count and whether it shows full right after the pick, then the
      pieces the next volley fires, by eye. **Good:** full is shown on every pick that fired 4.
      **Stop:** full missed on a 4 → note how many of ten; that is how often a "lane full" wait
      would time out.
- [ ] **FLOWER pick: three routines, 20 picks at each FLOWER on each robot** (Panels
      `FlowerPicker.routine`: `MASTER`, the default and the Belding pick; `FAST`; `MULTI_PUSH`;
      PR #550). The pick's start line in the match log names the routine.
      Where a Belding pick's 3.66 s went (median, 25 Auto picks, both robots, match logs): waiting
      to slow after the drive in 0.13 · push moving 0.66 (8.8 in) · push stopped before the stall is
      called 0.27 · dwell 2.01 · back-out 0.63 (9.7 in; 6 in at 0.44).
      `FAST` takes the waiting out: no wait to slow, the dwell is 1.0 s from contact, and the pick
      ends 6 in into the back-out, still rolling, the stick lifting on its own once clear.
      **Expected about 2.2 s**, 1.5 s under MASTER. `MULTI_PUSH` is FAST with two pushes: dwell
      0.6 s, back off 3 in with the stick down and the intake on, push again, dwell at most 0.5 s.
      **Expected about 3.0 s.** Why two pushes: at Belding the last piece came in as the robot
      backed off, not in the dwell (20245: 0.1 to 0.4 s into the back-out in 6 of 10 match Auto
      picks, the FLOWER empty within about 0.8 s of contact on Q-27's film; 19429: nothing in the
      dwell in 7 of 13, a piece 0.6 to 0.7 s into the back-out in 11, the POLLEN still in the
      FLOWER through the dwell on Q-13's film). Neither expected time has been run on a robot.
      *Setup:* an empty lane before every pick, 4 POLLEN in the FLOWER, someone to reload. R-Solo
      from the Red audience marks, 10 runs per robot per routine (10 picks at each FLOWER), then 10
      more at each FLOWER in Basic Drive with the pick button held to the end, firing every load
      before the next pick. MASTER first: it is the baseline, and nobody has counted 20 on either
      robot. Five picks of a new routine before committing to its 20.
      *Write down, per pick:* **pieces the next volley fired** (count the balls leaving, by eye or
      phone; `read_logs.py steps` gives the wheel-dip count, never the lane count or the shot
      counter); **pick time** (`Last FLOWER pick: N s`); **stall depth** of each push (`IN … (stalled
      N in short)`); pieces left on the floor or in the FLOWER; for MULTI_PUSH the `BACK_OFF N s`
      line (0.6 is its timeout).
      *Watch, on FAST and MULTI_PUSH, the hand-over:* the Auto's next drive starts with the robot
      about 3 to 4 in short of the staging spot and still rolling back. **Good:** it flows into the
      drive, no swerve, and the stick is out of the FLOWER before the robot turns or strafes.
      **Stop:** the stick drags on the FLOWER or the drive hooks → `handOverBackIn` 0 (backs all the
      way, as MASTER) and say so here. Lower than 6 only after the stick's reach is measured
      (§4, "Touch point and stick reach").
      **Good:** `FAST`: 4 fired from at least 18 of 20 at each FLOWER, no worse than that robot's
      MASTER count, pick time at least 1 s under MASTER's. `MULTI_PUSH`: 4 from at least 18 of 20,
      more often than MASTER and FAST on that robot, pick time no more than MASTER's. Then set the
      winner as `routine`'s default, re-measure `AutoRegistration.PICK_FLOWER_TYPICAL_S` (4.0 is
      MASTER's), replace `MULTI_PUSH_MOVE_MS` (0.65 s, an estimate) from the logs, and tell whoever
      owns the Autos how much shorter a pick is. **Stop:** FAST loses a piece MASTER gets →
      `fastDwellMs` 1400, ten more; the push goes in crooked → `fastSettledInPerSec` 8; MULTI_PUSH's
      second push knocks a piece away or wedges one at the mouth → `multiBackOffIn` 2, then 5, five
      picks each. If a routine is no better than MASTER on a robot, leave MASTER and say so here
      (on 19429 see its stick check in §7 first).
- [ ] **Let go mid-push, then mid-dwell.** **Good:** mid-dwell backs out, stick up once ~18 in clear;
      operator Square while waiting raises it at once. [PR #273], [PR #280]
- [ ] **GARDEN into the corner,** driver Triangle near the red GARDEN, three times. **Good:** pressed
      into both walls, intake in the corner; note the `towardWallIn` that works (0 = off).
      [S4 §6], [PR #279]
- [ ] **Drive speeds, the drivers' call:** Basic Drive, a few minutes each driver: normal across
      the field, diagonals included, then hold L1 (slow) to line up on a FLOWER. Turbo is gone
      (5 Nov): normal is now full power 1.0 (the old turbo, but with the acceleration ramp on), slow
      is 0.76 (the old normal), and R1 does nothing. Change them live in Panels → TeleOpConfig if
      they ask. **Good:** the drivers keep full power as normal and slow is slow enough to line up;
      write the values they keep in `TeleOpConfig`, pull the log. **Stop:** normal feels sluggish
      off the line compared with the old turbo → the ramp is the difference (turbo skipped it);
      tell a mentor. [PR #425]
- [ ] **Faster acceleration ramp (21 Nov 2026, both robots, TeleOp only):** `DriveSubsystem.accelPerSec`
      2 → 8 and `turnAccelPerSec` 4 → 8, after a mentor's test showed it a huge improvement. An Auto
      keeps 2 and 4 (`autoAccelPerSec`, `autoTurnAccelPerSec`): at 8 an Auto turned and moved on oddly
      before its last volley; pull that run's log if it is ever repeated. Hold Circle
      on a CELL a few times, run one FLOWER grab, and slam the stick forward once with four pieces
      in the lane. **Good:** the chassis aim settles without hunting, the grab is clean, nothing
      shifts or rocks. **Stop:** the aim overshoots or wobbles → lower `turnAccelPerSec` in Panels
      first (4 was the old value); the robot lurches or pieces shift → lower `accelPerSec`.

## 5. Pose and camera (Basic Drive / Vision: HIVE & Pose)

- [ ] **Does the camera see a TIP's swing before it settles?** (20 Nov 2026, for R-NoCross's late
      volley: firing as TIP 2 swings, with half the guard margin, took R from 6 to 11 of 12 in the
      simulator.) Every match log now has `/Hive/Cell/<CELL>/RowHeightIn`, `/Tags` and `/State`, one
      sample per camera frame that saw the CELL; nothing to set up. **At the lab:** the robot still on
      `RIGHT_AUTO_HIVE` facing the RIGHT CELL, LEFT up and loaded; tip the HIVE by hand, slowly, five
      times, filming it. **After Fruitport:** the same from every match where a robot stood watching a
      TIP (R-NoCross's late wait, L-NoCross's wait for TIP 1). Run
      `python3 tools/pull-logs/read_logs.py cells LOG.wpilog`: per settle, how long before it the row
      was first seen and first moved, and the robot's top speed (still is under about 1 in/s).
      **Good:** "moved lead" (or "seen lead" for a CELL rising into view) of 1 s or more in most
      TIPs, never in a log without a TIP. Then a swing trigger can be built. **Stop:** the lead is
      under 0.5 s or the height wanders as much with nothing tipping → the camera cannot tell; leave
      R-NoCross as it is.
      **Fruitport, from the logs (22 Nov 2026):** `cells` misleads here: most "settles" are the camera
      turning onto a CELL that had already tipped, not a swing it watched. Use `rising` and `creep`
      instead (`tools/pull-logs/README.md`, "CELL swings"). A rising CELL's tags came into view at
      about 39-42 in, a median 0.65 s before it read UP (23 rises; 0.55-1.3 s in the 8 with the robot
      still and the turret steady). An UP CELL's row crept 0.5 in below rest 0.4, 1.8 and 2.1 s
      before it passed mid-swing, in the only 3 falls watched still; at 1 in the lead was no better
      than the tracker's own. So the lab test is still needed, for the creep; the rise is enough to
      try a "seen rising" trigger in the simulator.
- [ ] **Camera calibration:** done from the Belding and Fruitport logs (22 Nov 2026, `mountfit.py`); see
      the camera-mount check in the 19429 list above. No R1 run needed.
- [ ] **Continuous fixes, on the home field, before States** (22 Nov 2026). Every run already scores them:
      `FusionShadow` takes the moving frames beside the real pose, and each stop after a drive logs a
      "fusion shadow: stop N ... camera X in from the real pose, Y in from the shadow" line, with one
      summary line when the OpMode stops. **Session 1, off (as shipped):** Sloth Load, then two full
      practice matches per robot, Auto and TeleOp, driven the way the drive team drives at an event
      (FLOWER picks, GARDEN, volleys from both ends, a wall push or two); pull the logs. **Good:** in
      the summary lines the shadow's arrival median is under half the real pose's, "over 1 in further"
      at no more than about 1 stop in 30, and the shadow's worst no worse than the real pose's worst plus
      1 in. **Session 2, on:** set `LocalizationTuning.continuousFixes` true in Panels (or a
      `RobotDifferences` line for one robot), the same two matches. **Good:** the real pose's arrival
      median now matches session 1's shadow (about 0.3-0.5 in), no Auto path or FLOWER pick misses
      that session 1 did not, nothing odd on the field drawing near the HIVE while a CELL tips.
      **Stop:** any stop with the real pose 4 in or more off on arrival that session 1 did not have, a
      path that ends somewhere visibly wrong, or the pose jumping on the field drawing → turn it off,
      push the logs. Both good → the shared value goes to true in `LocalizationTuning`, in a PR with
      both sessions' summary lines.
      [handoff](../.claude/handoff/20245-camera-calibration.md), [PR #360]
- [ ] **Heading-aware camera reset:** lift the robot, turn ~15°, set it down off the mark, still,
      hold D-pad down. **Good:** heading corrected, field-centric drives right again. [handoff], [PR #360]
- [ ] **Marks in Panels:** grey crosses on the starts and reset corners; park on 3–4 marks over a
      match-length drive and note `shadow_offset_in`. [PR #361]
- [ ] **Panels drawing:** X then B in INIT turns the outline blue → red; each FieldLayers switch
      shows and hides its robot. [PR #356], [PR #307]
- [x] **Done on red at all six spots (mentor, 5 Nov); blue and the left corner at Belding (7 Nov);
      the right corner's heading is in §7d.** **Go to launch spot (driver Square, hold) vs chassis aim (Circle):** pose set (corner or
      camera reset), the drivers try both from around the field over a practice, firing from where
      each leaves them. It goes to the nearest of six spots (the two starts and the four
      CATCH/OFFSET spots); press it once near each start: it stops `LaunchSpotDrive.startOffWallIn`
      (3) off the wall, aimed at the CELL. From beside the HIVE, watch the straight path's clearance
      from the frame (let go if it heads for a leg). **Good:** arrives aimed (`launch spot: arrived
      … in N s, X in and Y° off`), shots land, never touches the wall; the drivers say which they
      prefer. Compare the match log's `launch spot:` events with its `chassis aim:` ones.
      **Stop:** it refuses with the pose set, or clips the HIVE or the wall →
      `TeleOpConfig.launchSpot` off and note where. [PR #423]
- [ ] **Square also fires (`TeleOpConfig.goToSpotAlsoFires`, on):** loaded, hold Square from
      15–30 in off a spot; then let go mid-feed; then, loaded, hold Square 6 s at a spot (since
      6 Nov it feeds for as long as Square is held, no 3.5 s cutoff). **Good:** launcher spins up
      as it drives, feeds once there (`launch spot: gate open … at speed, settled`), all four leave; the end line
      says `fired by button`, shots counted ≈ 4; let go stops the feeder at once and idles the
      launcher; held 6 s, the gate stays open all 6 s. **Stop:** it feeds before it is aimed, or
      feeds after let go → `goToSpotAlsoFires` off. [PR #423]
- [ ] **Square fires from a stall (`LaunchSpotDrive.fireOnStall`, on; 23 Nov 2026):** turret in
      AIM, loaded, pose set. Park a partner robot (or a stack of boxes) across the path, 15–25 in
      short of a spot about 45 in from our CELL, on our side of the centre line; hold Square from
      behind it. **Good:** the robot stops against it, and about 0.6 s later the log has `launch spot:
      stalled at (x, y) after N s, … firing from range R in (Circle's AIM shot)`, R inside the speed
      table's rows (35–74 in); the Match page reads `STALLED … firing from R in`; the turret aims,
      the launcher retunes to R, the feed waits for at speed and aim, and the four score; the end
      line says `fired by Circle's AIM shot (stalled)` with shots counted ≈ 4. Then: let go mid-feed
      stops it at once; a stick mid-feed ends it and gives the robot back; a block past the centre
      line, or with the robot over 74 in out, ends `stalled, past the centre line` / `stalled, out of
      range (… in)` and fires nothing; a slow push that still creeps toward the spot never stalls.
      **Stop:** it fires past the centre line or out of range, pushes the partner, or feeds below
      speed → `fireOnStall` off in Panels and note the log line.
- [ ] **The operator cannot hurt a Square volley (`belding-plus`, `LauncherOwner`, 7 Nov):**
      (a) operator spin up, wait for the rumble, then the driver holds Square: the gate opens on
      arrival with no spin-up wait, and the launcher idles when Square is let go. (b) gone with the
      operator's launcher toggle (off the match layout, 4 Dec 2026). (c) Square from idle, operator holds FIRE before the robot arrives: nothing feeds
      early (`fire: held back`), the volley opens at the spot as usual. (d) gone with the toggle too.
      **Stop:** FIRE feeds before arrival, or the launcher keeps spinning after Square is let go
      → run `Belding`'s Basic Drive and tell a mentor.
- [ ] **Match page: Pinpoint in the footer (mentor, 14 Nov 2026; small since 4 Dec):** Basic Drive, Match page.
      **Good:** the small last line reads `Pinpoint OK` in green and `loop 21 ms`. Unplug the Pinpoint's cable for a
      second and plug it back: `Pinpoint LOST` in red (and RobotOpMode's own alert above the page), then
      `Pinpoint CHECK` in amber until a corner or camera reset, then `Pinpoint 1 fault` in amber for the rest of
      the OpMode. **Stop:** the footer stays green through the unplug → photograph the screen and save the match log.
- [ ] **Trim rumble, D-pad trim reset, no intake toggle (`belding-plus`, 7 Nov):** Basic Drive, Match page.
      Operator R1: `LAUNCH +25` in green and one rumble blip; L1: `LAUNCH -25` in red, two blips; D-pad down: back
      to `LAUNCH 0` with a long buzz. The intake runs from PLAY with nobody touching R2, and no R2 press on either
      pad stops it; with `TeleOpConfig.intakeAlwaysOn` off it runs only while R2 is held. Note every green count
      under 4 (`3 IN` in green on the status line): that is the tracker missing a piece.
- [ ] **Unassigned gamepad warning (`belding-plus`, 7 Nov):** INIT Basic Drive with only
      gamepad 1 assigned. **Good:** under the alliance, `Gamepad 2 (operator) not assigned` big and
      amber with `operator: hold Options, press Circle`, and the light flashing white; Options +
      Circle on the second pad clears both, and the light shows the alliance. Same in an Auto's
      INIT, in its list. The log has `gamepad 2 (operator): assigned (SONY_PS4)` and, at its first
      press, `first input`. **Stop:** the warning shows with both pads assigned (the SDK reports
      no gamepad ID before a pad's first input) → note when it clears, and tell a mentor.
- [ ] **Autos keep the park (`belding-plus`: Endgame PARK FIRST, then `BuiltAuto.parkAfterVolley` on):** R-NoCross and
      R-Solo once each, loaded, HIVE upright. **Good:** R-NoCross parks
      every run; when its second volley ends late the Match page and the log say `… no time to
      park after it, parking now` and it parks from RIGHT_LAUNCH_CATCH; R-Solo still fires its
      third volley and parks by about 29 s; a full volley still ends at its 4th counted shot.
      **Stop:** R-Solo parks instead of its third volley every run → note the time it gave and tell a
      mentor (the INIT menu's Endgame TIPS FIRST is the old rule; was Panels `BuiltAuto.parkAfterVolley` off).
- [ ] **GARDEN gather, no standing for the stick (16 Nov; never run):** button, GARDEN loaded, a
      spotter on the stick, 6 gathers, then R-NoCross once. On 14 Nov the robot stood 0.20 to
      0.71 s after its line-up waiting for the stick (34 gathers). Now the stick starts down 16 in
      from the line-up (`lowerWithinIn`, 10 before) and the drive in no longer waits for it
      (`stickDownMs` 0, 700 before): it finishes its swing while the robot drives in. **Good:**
      `PREP` in the log is under 0.1 s (up to 0.5 s where the robot was still turning: the stick
      now waits until it turns slower than 30°/s, `lowerMaxTurnDegPerSec`), the stick never comes
      down while the robot is swinging round, it is down and still before it reaches the pieces,
      and no stick on a wall. The button's line-up is also 3 in further back (`lineUpBackIn` 6). The tight case is R-NoCross, whose card lowers the stick as the drive
      in starts: by the 14 Nov logs it lands with 0 to 0.2 s to spare. **20 Nov, 20245, button:**
      at `stickDownMs` 0 the stick sometimes came down on top of the audience wall; 250 fixed it
      and is the default now. Still to run: 19429's button gathers and R-NoCross at 250. **Stop:** the stick lands on
      the pieces or is still swinging at the wall → `stickDownMs` 300; or keep 0 and start further
      back still: `lineUpBackIn` 9 for the button, and GARDEN_STAGING 3 in further from the
      GARDEN in the Visualizer for the Autos (about 0.04 s more per inch). The stick touches the
      side wall on the line-up → `lowerWithinIn` back to 10.
- [ ] **Corner gather on the button, all four corners (20 Nov; never run with the button):** the
      driver's Triangle now gathers in the nearest field corner, facing whichever of its two walls
      the robot already faces more nearly (`GardenGather.button.anyCorner`; driven by hand on 20 Nov
      it worked). The way in facing the side wall, along the audience wall, and the two corners
      without a GARDEN are red's measured gather mirrored, not measured. Pose referenced, Panels
      open, phone filming from above: at the red GARDEN, 3 gathers coming in facing the audience
      wall and 3 facing the side wall; then 2 each way in one of the other corners with 4 POLLEN
      placed along a wall. **Good:** the log names the way in (`red GARDEN corner, facing the side
      wall …`), the line-up turns at most 45°, the side rides the wall it runs along, the stick
      never lands on a wall, and the facing-the-side-wall gathers bring in as many as the other way.
      **Stop:** a mirrored way in sits off its wall or the stick hits the corner → write down the
      pose at the wall; Panels `GardenGather.button.anyCorner` off is the old button (the GARDEN only,
      facing the audience wall).
- [ ] **The Auto's GARDEN gather presses onto the wall first (20 Nov; branch
      `claude/eloquent-albattani-krkecl`, not yet run):** the `GardenGather` card now strafes from where its
      drive left it onto the side wall (`lineUp.autoPressOntoWall`, `lineUpOutIn` -2), then drives in along
      where that stopped, as the button does. Sloth Load the branch, run an Auto with a GARDEN gather (red,
      from GARDEN_STAGING) 3 times. **Good:** the log shows the square-up ("Auto, squaring up"), then "line-up
      stalled … against the wall" or the line-up's end, the drive in "path done", and the POLLEN come in.
      Time the card: `AutoRegistration.GARDEN_GATHER_TYPICAL_S` is 3.0 s, and the 850 ms dwell, `inSpeed`
      0.5 and the strafe may make it longer, which the endgame guard needs to know. **Stop:** the stick
      catches the wall on the strafe, or the card times out → `lineUp.autoPressOntoWall` off in Panels.
- [ ] **Corner gather on 19429 (20 Nov; tuned on 20245 only):** 20245's settings of 20 Nov are the
      defaults: the line-up 14 in further back and 2 in into the wall (`lineUpOutIn` -2), going on when it
      stalls there (`lineUp.stallWithinIn`); the drive in along where the line-up stopped
      (`lineUp.followWallLine`), ending 3 in short of the wall (`extraDepthIn` -3) at `inSpeed` 0.5 so
      Pedro brakes; 4° into the corner; a dwell of 850 ms at 0.25 push. On 20245 the mentor called it
      perfect. The Auto's GARDEN card shares them (no line-up). On 19429: 3 gathers each way in at the red
      GARDEN, one after a lap, and one Auto with a GARDEN gather. **Good:** the drive in's log line says
      "path done", no bounce off the wall, `Lane/Count` rises. **Stop:** it rams ("stalled") → `extraDepthIn`
      -4; it stops short of the corner → `dwellPushPower` 0.35. 19429 went short at -3; it has its own
      `extraDepthIn` -1 in `RobotDifferences` (21 Nov), found in Panels, not yet from a log.
- [ ] **GARDEN gather, onto the side wall sooner (idea, 16 Nov; nothing changed):** the line-up
      spot is 3 in out from the side wall (`lineUpOutIn`, room to turn in the corner) and the drive
      in curves over to it. Try `lineUpOutIn` 1 with the button, 4 gathers. **Good:** the side is
      on the wall earlier in the film, and the volley count is no lower. **Stop:** the robot
      scrubs the wall on its line-up turn, or the stick touches it → back to 3.
- [ ] **GARDEN gather, the back out that stalls short (14 Nov; `backStallMs` never run):** twice on
      19429, with the battery sagging to 8 V, the back out stopped about an inch short of where it
      started and crept there, 2.4 and 3.7 s against 0.6 to 0.85 s for the other 30. The back out
      now ends once it has got no closer for 0.4 s (`GardenGather.back.backStallMs`). **Good:** no
      `Last GARDEN gather` line has `back` over 1.5 s, and a stalled one logs `back out stalled N
      in short, done there` with N under 2. **Stop:** it ends the back out early with the robot
      still well inside the corner → `backStallMs` 0 (off) and write down N.
- [ ] **GARDEN gather, the smaller knobs (same setup):** one at a time, 3 gathers each, counting
      the volley. (a) `stallMs` 150: the robot has stopped 0.27 to 0.47 s before the stall rule
      ends the drive in; 150 should take 0.1 s off. **Stop:** a drive in that ends before the robot
      reaches the corner → back to 250. (b) `dwellMs` 200 and 800 against 400. Keep the shortest
      that loses no piece; a physics model (13 Nov, unmeasured) says not to go under about 0.5 s
      at the wall in all. (c) With 3 pieces already in the lane, gather a fourth and watch the back
      out (mentor, 13 Nov: the fourth ball rides on the floor at the front and backing up can let
      it squirt out). **Stop:** the fourth is left on the floor twice → tell a mentor.
- [ ] **GARDEN gather, `driveIn.laneTowardWallIn` 5 (19 Nov; never run):** button, GARDEN loaded,
      19429 then 20245, 3 gathers on **each** alliance's GARDEN, phone filming from above. 19 Nov on
      19429 at 3: blue's side reached the side wall and gathered, red's sat 1 to 2 in off it and
      missed. **Good:** the side is on the side wall on both alliances before the nose reaches the
      audience wall, and `in` in the `Last GARDEN gather` line is no longer than at 3. **Stop:** the
      drive in is slow (as at 6 on 18 Nov) → 4. If red still sits off the wall at 5, the gap is not
      this knob: note the pose at the wall (red against blue) for a localization check.
- [ ] **GARDEN gather, a harder drive in, and the two-step (18 Nov; never run):** button, GARDEN
      loaded, 19429, Panels open. First check Panels: GardenGather and FlowerPicker now show their
      knobs in folders (`driveIn`, `twoStep`, `dwell`, `steering`, `back`, …), and an edit in a
      folder changes the robot (`Tunable/GardenGather.driveIn.…`
      is in the log). Then 3 gathers each: (a) the new defaults, `driveIn.extraDepthIn` 10 and
      `driveIn.laneTowardWallIn` 3 (19429 ran 4 and 6 from Panels that day, and the drive in was
      slow); (b) `twoStep.twoStepIn` on: a path over to the side wall, then a full-power push down
      it (`twoStep.pushPower` 1.0) with nothing braking before the wall. **Good:** `in` in the
      `Last GARDEN gather` line is shorter than (a)'s, the event line says `over to the wall … then
      pushing in`, and the side stays on the wall. **Stop:** it hits the wall hard enough to bounce,
      the stick catches, or pieces are knocked out → `twoStep.pushPower` 0.7, then off. Write the
      winner back as the default. [PR: branch `claude/focused-albattani-ag687y`]
- [ ] **GARDEN gather, curve to the wall and quick out (`garden-gather` branch):** at the
      practice field with the TeleOp gather button (driver Triangle, held), GARDEN loaded, phone
      filming from above; then once in R-NoCross. It lines up where it always has, stick going
      down; then the drive in curves (`GardenGather.driveIn.curveToWall`): over to the side wall first,
      then down it into the corner. It aims 1 in past the gather pose (`extraDepthIn` 1), dwells 0.4 s (`dwellMs` 400), backs out at 0.8 speed
      (`backSpeed`) with the stick still down, straight up the side wall first then over
      (`curveBackOut`; off is a straight diagonal back), stops, and raises the stick 0.25 s later
      (`raiseAfterStopMs`). Try `curveBackOut` on and off and note which leaves fewer balls behind. Then `useStick` off: the
      stick stays in and the intake drives 2 in deeper (`noStickExtraDepthIn`) all the way to
      the wall; compare balls in with the stick and without. **Good:** the side is on the side wall well before the nose reaches
      the audience wall, the nose gets there (`GARDEN gather: IN … reached` or under 1 in short,
      against 2–4.5 in on 6 Nov), more balls come in than 6 Nov's 0–1, and the stick never drags
      a ball back out. **Stop:** it scrubs into the side wall and stalls early, or the curve
      swings wide → `curveToWall` off (the old diagonal); `raiseAfterStopMs` -1 is the old stick
      rule. Tune `dwellMs`, `backSpeed`, `laneTowardWallIn` (2.0 since 14 Nov, with `inSpeed` 1.0, `dwellPushPower` 1.0, `lowerWithinIn` 10, `lowerWithinDeg` 30, `settledInPerSec` 20, `maxRangeIn` 45: 8 gathers on 19429, 4 in a row) and `extraDepthIn` in Panels and
      write down what works.
- [ ] **Thin Auto feed timers (22 Nov 2026, both robots):** `LaunchCards.launchAllFeedS` 3.5 → 2.4
      for every volley after the first, and `firstLaunchAllFeedS` 2.8 for the preloads, from 311 Auto
      feeds in the logs (4th ball a median 2.05 s after the gate, 2.32 s in 90%). Thin on purpose
      until a sensor at the feeder exists. Run R-Solo or R-NoCross 3 times, filmed side-on if you
      can, and pull the logs. **Good:** volleys that fired 4 still fire 4; the match log's
      "ended at its 2.4 s timer" lines are followed by a pick whose lane count starts at 0.
      **Stop (and the case for the sensor):** a pick starting with a ball already in the lane, or
      a ball seen leaving after the gate shut → note the volley; raise the timer in Panels only if
      it happens most runs.
- [ ] **Superseded 11 Nov by "Square launch spots" in §7f (Square no longer drives to
      the starts or the corners).** **Square's start and corner spots aim the turret (`belding-plus`, 7 Nov):** turret locked,
      hold Square from near each start and each corner (RIGHT_START now 89°, LEFT_START 267°,
      RIGHT_LAUNCH_CORNER 61° instead of 54°, LEFT_LAUNCH_CORNER 303° as before) and fire.
      **Good:** the volley goes into the CELL, centred; RIGHT_LAUNCH_CORNER scores at least as well
      as on 4 Nov. **Stop:** shots land to one side → note which side and by how much.
- [ ] **Square from past the centre line (`LaunchSpotDrive.maxPastCentreIn`, 24):** on 6 Nov the
      drivers pressed Square with the robot 3–4 in past the line and it refused every time. Hold
      Square with the robot about 6 in, then about 20 in, past the line, on red and on blue.
      **Good:** it drives to the wall spot in line with the robot (past the line that is the FAR one,
      `…_WALL_FAR`) and fires; past 24 in the Match page
      says `REFUSED: robot N in past the centre line`. **Stop:** the path heads into the HIVE frame
      or a partner → let go, note where, and lower `maxPastCentreIn` (0 is the old rule).
- [ ] **Circle is camera first (`ChassisAimTarget`), the fallback when the pose is off:** Basic
      Drive, loaded, turret locked. (a) Pose good: from 45–55 in, roughly facing our UP CELL, the
      driver holds Circle and the operator holds FIRE at once. (b) Pose off: knock the pose out
      (push the robot 6 in sideways by hand, no reset), D-pad up facing the opponents' wall, then
      the same. (c) Start Circle facing 60° away from the CELL, so it begins on odometry. (d)
      Mid-turn, a hand over the Limelight for about half a second. **Good:** the Robot page reads
      `Chassis aim: camera, RIGHT CELL` (or LEFT), the robot settles on the CELL in both (a) and
      (b), and FIRE waits until it is on target and then feeds (`fire: … WAITING: an enforced gate
      is closed` first, then the volley); in (c) it switches to `camera` once the CELL comes into
      view; in (d) it reads `camera not on it, aiming where it last saw it` and carries on, not
      swinging away. Every press logs `chassis aim: camera locked … ; odometry … (gap …)`: (b)'s gap
      shows the pose error the camera ignored. **Stop:** it turns to the DOWN CELL (the HIVE's state
      is wrong: note the log's HIVE line), it overshoots and hunts (lower `chassisAimKp`), or FIRE
      never opens on target (`TeleOpConfig.chassisAimGate` off, note the aim error the log shows).
- [ ] **Circle's anchor: where the camera last saw the CELL** (branch `claude/pensive-mccarthy-0wkna8`):
      Basic Drive, loaded, turret locked, filmed. (a) Circle on the CELL, then a hand over the
      Limelight and strafe about 24 in with Circle still held. (b) Circle on the CELL, let go, turn
      90° away and drive about 3 ft, then hold Circle again with the Limelight covered. (c) As (b)
      with the pose knocked out first (push the robot 6 in sideways by hand, no reset). (d) As (b),
      but a corner reset before the second press. **Good:** in (a) to (c) the Robot page reads
      `camera not on it, aiming where it last saw it`, the robot turns onto the CELL, and FIRE's
      shots land (the log's `shot N: … (where the camera last saw …)` range within about 2 in of a
      tape); in (d) it reads `odometry` or holds its heading, never the old point. **Stop:** it
      settles more than about 3° off the CELL in (a) → the frame behind the anchor was too old for
      a turning robot: note the turn rate, and lower `ChassisAimTarget.ANCHOR_MAX_AGE_MS` (120, a
      number).
- [ ] **Every press is a drift sample:** across a practice, pull the logs and read each press's
      `launch spot: drift at …` line (camera − odometry at a known spot, settled, never applied) and
      its `CELL N in` range beside the shots it fired. **Good:** gaps stay under
      `TeleOpConfig.spotDriftWarnIn` (3, not measured) through a 2-minute TeleOp, and the range/shot
      pairs add to #80's speed-vs-distance table beside §7d's rows. **Stop:** gaps grow
      over the match → the evidence for TeleOp relocalization; set `spotDriftWarnIn` from what the
      drivers can act on. [PR #423]
- [ ] **Pinpoint recovery mid-match** (Basic Drive, robot on the field, HIVE upright). Drive, then
      unplug the Pinpoint's I2C cable at the hub for about 3 s and plug it back. **Good:** within
      0.5 s the Match page says "Pinpoint not reading"; plugged back, "Pinpoint back"; face our HIVE
      a second → the alert goes, Square works, and the log has `Pinpoint trusted again: confirmed by
      the camera`. Repeat, confirming with a corner reset instead. **Stop:** never "Pinpoint back"
      after replugging (the bus does not come back without a restart: note it), or trusted with the
      robot visibly off → raise `PinpointTrust.AGREE_FRAMES`. Read `/Drift/GapXIn`/`GapYIn` across
      the episode (logged while not trusted now) for the full-position check. [PR #503]
- [ ] **Pinpoint drift over a 2-minute TeleOp:** Basic Drive for 2 min of ordinary driving, HIVE in
      view now and then; read `/Drift/GapXIn` and `/Drift/GapYIn` (camera minus odometry) over the
      run. **Good:** the gap stays within a few inches, so a launch spot driven late in the match is
      where it was early. **Stop:** it grows steadily → the launch-spot button needs a camera reset
      first; note the rate. [PR #423]

## 6. Tape measure and level (camera geometry)

- [ ] **Tag size.** Pipeline 82.55 mm (*19429: was 165.1, the DECODE size, set to 82.55 on 6 Nov;
      20245: read 82.55 on 31 Oct, check it again*); measure a
      printed tag's black square: 3.25 in. [S4 §1]
- [ ] **Lens to tag 35 from the Red audience start.** **Good:** tape and camera within 1 in (CAD
      ~57.5 in). [S4 §2]
- [ ] **Red HIVE rocker:** axle 70.75 in from the audience wall and 43.95 in up; raised row 49.76 in
      up and 57.65 in out; raised CELL 30°. **Good:** each within 0.5 in / 1°. [S4 §2]
- [ ] **Camera tilt:** 45° on the Limelight's face; tower plumb? [S4 §3]
- [ ] **Camera run at 22, 35, 50 in** from the HIVE, 10 s still each; pull the log. [S4 §4]
- [ ] **Robot width across the side plates** (16.0 in assumed) and both **reset corners** taped
      (`ResetPositions` uses 8.1 in wall-to-centre). [PR #262]
- [ ] **20245: intake reach past the frame, at the mouth**: from the frame's front face to where
      the intake first touches a POLLEN, in, and whether a GARDEN gather takes the corner POLLEN (count
      the next volley by `read_logs.py volleys`). 20245 has the passive FLOWER stick, so the simulator
      models its gather by what the mouth touches, with `RobotDesign.intakeReachIn` 0 (a placeholder):
      it takes 3, the square frame turned 15° into the corner leaving the mouth about 0.9 in short of
      the corner piece. 19429's roller stick fills the lane in the simulator (mentor, 19 Nov). **Good:**
      a number to set there; about 1 in would reach the corner piece. It moves every intake contact in
      the simulator, so change it in its own PR. [PR #644]

## 7. 19429, if it is at the lab

- [ ] **R-Solo on 19429:** its first path from the Red audience marks. 19429's drivetrain is tuned
      on its own values (6 Nov, PR #480: Check: Drive Motors, Pod Offsets, Foresight, Tests all
      passed), so a path that drifts on 19429 but not on 20245 is now worth reporting. [#175]
- [ ] **Anything 19429 does differently** from 20245 (a motor turning the other way, a servo
      position, the intake sign): one line in `RobotDifferences.java` under `TEAM_19429`, with what
      was seen and the date, then Sloth Load. Never edit the shared value: that changes 20245 too.
- [ ] **19429's FLOWER stick against 20245's, before judging any pick routine on 19429.** On the
      Belding stream 20245's stick empties a FLOWER within about 0.8 s of touching it (Q-27, red
      WALL); 19429's left the POLLEN standing in the FLOWER for a whole 2 s dwell (Q-13, blue WALL),
      and they came out only as it backed off. Same code, same numbers, and
      `FlowerStickSubsystem.EXTENDED` 0.0 was measured on 20245 only (19429's stick was rewired to
      Control Hub servo port 0 on 6 Nov and has no line in `RobotDifferences`). Both robots side by
      side at one loaded FLOWER, stick down, pushed in by hand: measure the stick tip's height off
      the tile, how far it reaches ahead of the frame, and where on the FLOWER's foot it lands;
      film both from the side. **Good:** the same within a quarter inch, and 19429's FLOWER empties
      while pressed. **Stop:** it differs → fix the stick or its down position on 19429 (a servo
      position that differs is one `RobotDifferences` line, with the date), then do §4's 20 picks.
      A stick that does not trip the FLOWER is not fixed by `MULTI_PUSH`, only hidden by it.
- [ ] **19429's stick: right-arm gap and the WALL FLOWER stall** (14 Nov; the "FLOWER stick: GARDEN
      polish" chat owns the guides and has the new right-arm guide's print files). On both robots:
      the arms' inner faces apart at the axle; each side's parts on the shaft, arm to wall, in order
      with lengths; with the stick down on a flat tile, the ramp nose's bottom edge off the tile
      (20245 about 0.44 in) and the little wheels' diameter with O-ring (1.45 in by the CAD). On
      19429 a side photo at a WALL FLOWER stall: what touches the FLOWER first. **Good:** 19429's
      nose as high as 20245's. **Stop:** under about 0.38 in → O-rings, the ramp's hex flat or the arm
      angle, before any pick tuning. Notes and photos: `cad/stick-shoulder-19429/`.
- [ ] **19429's Limelight pipeline:** Marker Size set to 82.55 mm on 6 Nov (it was 165.1, the
      DECODE size; Full 3D Targeting Yes). Later that night 20245's pipeline file was uploaded to
      19429's slot 0: identical but for its name. Power-cycle and check it held, then run the 5-minute start check and Vision: HIVE & Pose. [handoff] step 6
      First reading after the fix (6 Nov, red audience start, placement not confirmed): camera
      (54.3, 6.1) vs start (55.6, 7.7). y 1.6 in short means ranges ~3 % long, like 20245's; x 54.3 is
      the old wheels-on-seam placement. Tape lens to tag 35, measure a printed tag, level the camera.
- [ ] **Drive check table** (10 steps), on both robots. [#62]
- [ ] **19429's left launcher axle has play** (seen 6 Nov; a spacer is missing; not planned to
      fix, recorded in case launching gets worse). If 19429 shows launch trouble that does not
      follow the gains, check this axle before tuning: the left flywheel's speed ripple or
      dips larger or slower to recover than the right's, shots pulling to one side, or the left
      motor's current running high. Compare with 20245's left and right traces (4 Nov).
      **Good:** the left and right wheels recover alike after a shot. **Stop:** they do not →
      fit the spacer, then re-check the launcher in §7c.

## 7b2. Drive: Super FLOWER Pick (20245, the SCORING FLOWER, HIVE upright, phone filming the intake and the CELL)

**Shelved 18 Nov 2026 (mentor): the turret cannot shoot back over the robot.** The Utility and its R1
binding are gone; `opmodes/FlowerVolley` is kept. Nothing below can run until both come back.

One driver button, on trial: fire the load from against the SCORING FLOWER, then pick it
(`opmodes/FlowerVolley`; mentor's idea, 17 Nov 2026). Never run on a robot.

- [ ] **Drive: Super FLOWER Pick** (Utility menu: Basic Drive plus the driver's R1, held; 20245,
      whose turret aims. On a locked turret R1 does nothing). Four in the robot, four in the SCORING
      FLOWER, the robot anywhere within about 5 ft of it. Hold R1. **Good:** it drives to the
      line-up, the launcher spins up, the turret swings back to the LEFT CELL whatever the operator's
      turret mode, it pushes in, fires the four it came with, shuts the gate, stays until the lane is
      full (at most 1.5 s more) and backs out holding the FLOWER's four. Letting go before it touches
      the FLOWER stops it; letting go after backs it out; a stick stops it. **Stop:** the balls hit
      the robot or go wide of the CELL → the turret cannot shoot back over the robot (the dead
      zone): nothing else here can work until that is fixed. The Robot page says "Super FLOWER pick
      refused" → it says why (no pose, not the SCORING FLOWER). **Film it:** is a FLOWER piece
      inside the robot before the first ball has left (G407, four at most)? Panels →
      `TeleOpConfig.superPickFiresFlowerLoad` on fires all eight instead.

## 7c. Launcher tuning (Bench: Launch Test, Panels open)

Before §7d: the distance rows are only worth having once the wheels hold their speed. The match logs
of 3 and 4 Nov (20245) showed the hub's default velocity loop, untuned: after each ball's dip the
wheels overshot to ~1680 of 1595 (±60) and "at speed" stayed false ~0.7 s; a spin-up from rest took
0.9–2.1 s, slowest on a tired battery. The knobs are `LauncherSubsystem.velocityP/I/D/F` (NaN = the
hub's own), `compensateF` and `nominalVolts`; `FeederSubsystem.compensateVoltage` and `nominalVolts`.
The Launch Test page shows the gains, every spin-up's and dip's timing and the step test; Panels has
the same as `launcher_*` (graph `left_tps`, `right_tps`, `launch_target_tps`); the match log has
each spin-up and dip as an event, with the battery. Panels edits are lost on restart: write each
number down as it is found. [branch claude/launcher-tuning]

Tuned on 20245, 4 Nov 2026 (two Launch Test logs, 18:45 and 18:51): the hub's own gains (P 10 I 3 D
0 F 0, the same in every OpMode) spun up in about 0.98 s from rest; F 14.65, P 40, I 0.2, D 0 in
about 0.57 s, and after a shot's dip back at speed in a median 0.22 s (overshoot a median 25, 1
of 94 dips over 60). Those are `LauncherSubsystem`'s defaults now. On 19429, check the same way;
a difference is one `RobotDifferences` line.

- [ ] **FIRE from the 1000 idle** (Basic Drive; `TeleOpConfig.launcherIdleTicksPerSecond` 1000 since
      13 Nov). With the launcher at its idle (the match layout has no toggle since 4 Dec 2026), press and hold the operator's
      FIRE. **Good:** the gate opens only once the wheels reach the launch speed (the `fire:` line, then
      `/Launcher/AtSpeed`), and the volley scores like one from rest. **Stop:** balls leave slow → note
      the log; set the idle back to 0 in Panels. Also note the battery at the end of a match with it.
      Before this PR, FIRE from an idle at speed could open the gate at the idle speed.
- [ ] **Measure the wheels**, for the surface speeds (in/s, the one unit that compares the feeder
      with the flywheels; ticks/s do not). Calipers on the flywheel: `LauncherSubsystem.wheelDiameterInches`.
      The flywheel module's belt (count teeth, or mark the wheel and turn the motor once by hand):
      `LauncherSubsystem.beltRatio`, wheel revolutions per motor revolution. Calipers on the feeder
      wheel: `FeederSubsystem.wheelDiameterInches` (a placeholder now, 48 mm from `doc/transfer.md`),
      and check the feeder wheel is on the motor shaft (ratio 1). Read both motor labels: flywheels
      believed goBILDA 5203 6000 rpm (28 ticks/rev), feeder 5203 435 rpm (384.5). **Good:** the
      Launch Test page shows both surface speeds instead of "unknown". **Stop:** write the numbers
      back with the robot and date.
- [ ] **Shot count only with the gate open and both wheels down.** A dip now counts only if it
      starts while the gate is open and both wheels are 70 under target (4 Nov log: the intake's
      NECTAR stalls, and the wheels wobbling while a ball pressed on them, counted as shots). Fire 3 volleys of 4, letting go
      of FIRE the moment the last ball passes the plate, then intake 4 NECTAR with the launcher
      spinning. **Good:** 12 shots counted for 12 fired, none while intaking. **Stop:** if a last
      ball goes uncounted, the gate shut before it reached the wheels: note how long after letting
      go its dip came (log), for a grace after the gate shuts.
- [ ] **Is the shot count good enough to end a feed?** `LaunchAll` already ends its feed at the 4th
      counted shot (3.5 s backstop). At Belding (7 Nov) the count read 47 of the 64 preloaded pieces
      in the first Auto volleys, so most volleys ran to the backstop. Since 8 Nov the detector uses
      both wheels' average, a duration window (a piece's dip is 35–180 ms) and a smaller count
      depth (55); replayed over the Belding logs it finds 59 of 64, and never more than 4 in a
      preloaded volley (#505). **Checked against the Belding video (9 Nov):** 18 volleys counted by
      hand, replayed through master's detector (`ShotCountVideoTest`, opt-in): none counted more than
      left the robot, including three with nothing fed (0 counted in 10.6 s of open gate); 11 of
      the 14 clearly counted volleys exact (the Belding rule: 9), the other three one short (two in
      TeleOp, where the loop is slower). Since 10 Nov the level seeds only once the wheels hold the
      target (it seeded on wheels still falling onto a new one): 12 of 14, none over, and a third
      less noise with the gate shut. The two left are a 36 ticks/s dip, no deeper than the noise,
      and a ball with no dip at all: only the throat beam counts those. Where the video has ball times (Q-7), each count comes
      0.13–0.17 s after its ball, never before. So `launchAllEndAfterShots` stays 4. What is left,
      on the robot with the new detector running live, after the PIDF and feed pace below: fire 10
      volleys of 4 the way an Auto does (`LaunchAll`), and 5 TeleOp Square volleys, with a phone
      filming the launcher. Per volley, write down the count (Launch Test page, or `/Launcher/Shots`
      in the log) and the balls that left (video). A count too low only keeps the 3.5 s feed, a
      count too high ends a feed with a ball still in the robot. **Good:** no volley counted more
      than left, and at least 9 of 10 Auto volleys counted exactly 4; the TeleOp ones are only
      for a Square that ends on the count, which waits for the throat beam (#505). **Stop:** any
      over-count: note the volley's time and set `LaunchCards.launchAllEndAfterShots` to 0 (fixed
      feed) until the throat beam (#505, #213) counts pieces out. Also note any volley with 5 in the
      robot (Q-7's 2nd had 5): it ends at the 4th count with the 5th still in. Read off the same
      volleys how long the gate's opening took to the first dip: a long one means the first ball is
      not waiting at the wheels. [#433, #505; mentor, 8 Nov 2026; video replay #515]
- [ ] **Feed pace**, once the PIDF is set: the aim is each ball arriving after the wheels have
      recovered from the one before. Bench: Launch Test, `FeederSubsystem.feedPower` 0.6, then 0.8,
      then 1.0, 12 balls each (three volleys of 4), fresh battery, from one launch spot. Each dip's
      log event and `/Launcher/ShotGapMs` beside `/Launcher/RecoverMs` give the gap between
      consecutive shots and the recovery after each (Panels: `launcher_shot_gap_ms`,
      `launcher_recover_ms`). **Good:** the power at which every gap is longer than the recovery
      before it, with the best hits per 12 (count on video). Too slow: balls hit the turret walls
      (0.5 on 1 Nov). **Stop:** per power, record hits / 12, mean gap, mean recover and the battery;
      write the winner into `feedPower` with the robot and date.
- [ ] **On a tired battery** (≤ 11.5 V resting): run the step test 5 times with `compensateF` off,
      then 5 with it on (`nominalVolts` = the battery F was tuned at, rounded). **Good:** with it on,
      the mean matches the fresh-battery one within ~0.1 s. **Stop:** record both means and the
      battery; leave it off if it does not help.
- [ ] **Feeder compensation**, from match logs, not by eye. Pull the logs of a fresh-battery run
      (≥ 12.5 V) and a tired one (≤ 11 V), three volleys each, `FeederSubsystem.compensateVoltage`
      off: per volley, the feeder's ticks/s (`/Feeder/TicksPerSecond`) and the shot spacing (time
      between `/Launcher/Shots` steps). Then the same with it on and `feedPower` 0.88 (`nominalVolts`
      12.0: 1.0 leaves it no headroom on a tired battery; 0.88 holds down to 10.6 V). **Good:** with
      it on, the feeder's speed and the shot spacing at the tired battery match the fresh one within
      ~5%, and shots still leave cleanly (0.5 was too slow on 1 Nov: balls hit the turret walls).
      **Stop:** record both runs' numbers; write `compensateVoltage` and `feedPower` back only if
      it helped. [4 Nov 00:48 log: 2260 → 2060 ticks/s as the battery fell 10.83 → 10.61 V]

## 7d. Launcher distances (Basic Drive, HIVE upright)

After §7c: the rows are only worth having once the wheels hold their speed. One
`LauncherSubsystem.targetTicksPerSecond` (1595) serves every distance today. On 4 Nov it went
4/4 from RIGHT_START and long from LEFT_LAUNCH_OFFSET on the third volley. Four rows fill
`LaunchSpeedTable` (#80). Measure them on the right side; the left spots are the same distances on
the other side of the field.

**The loop, at each spot:** with `LaunchSpeedTable.enabled` off (the Robot page says
"Speed table: OFF"), hold Square. The robot drives to the wall launch spot in line with it and fires while Square is held.
On a miss, the operator trims the speed up or down, then Square again, until it scores. The Match
page's "Last launch spot" line shows the spot's CELL range and the launch speed: write both down.
Take the middle of the speeds that score 4/4, not the first one that does. The trim carries from
press to press.

Measured 4 Nov 2026 (20245, tuned PIDF) and in `LaunchSpeedTable` with the table on: 42.4 in → 1520,
45.7 → 1560, 53.9 → 1600, 58.8 → 1635 (ranges from the turret axis since 5 Nov; first written from
the wheels' centre as 39, 42.3, 50.5, 55.4). What is left here is the right corner's heading.

- [ ] **Superseded 11 Nov: Square no longer drives to the corners (§7f).** **`RIGHT_LAUNCH_CORNER` faces about 5° right of the CELL.** At Belding (turret locked
      forward) the aim error held at +4.5° there on red (Q-7) and +5.5° on blue (Q-31), against 0°
      at `LEFT_LAUNCH_CORNER` (M-7, red) and within ±2.5° at the other spots; 3 and 2 shots counted
      of 4. Set its heading to about 59° in the Visualizer (Save team spots), then hold Square there
      once. **Good:** aim error under 2° on the Match page and 3–4 of 4 in. [mentor, 5 Nov]

- [ ] **A row at 36 in, for `LEFT_LAUNCH_CLOSE` and `RIGHT_LAUNCH_CLOSE`, and for the close
      row (34.6 to 35.7 in; Square drives there from the middle tile row, so the loop below can be run from it).** The table's rows start
      at 42.4 in, so both CLOSE spots fire at an extrapolated speed (1459–1480 ticks/s in the
      Belding logs). The four measured rows fit one arc, which puts 36 in at about 1513 ticks/s
      (1458 to 1573 allowed by the fit). Run the loop above at `RIGHT_LAUNCH_CLOSE` and write the
      speed into `LaunchSpeedTable` row 5. **Good:** 4 of 4 stay in the CELL at the row's speed.
      [`doc/one-robot-two-tips.md`]

- [ ] **Count the balls that stay in, spot by spot** (the number `doc/three-tips.md` and
      `doc/one-robot-two-tips.md` both turn on). Five volleys of four from `RIGHT_START`,
      `LEFT_LAUNCH_CATCH` and `LEFT_LAUNCH_OFFSET`, filmed from the side, fed by a FLOWER pick as in an
      Auto, not by hand. Write down pieces that stay in of 20 at each. The simulator has 0.82, 0.92 and
      0.89, inferred from TIPs, never counted. **Good:** 19 or 20 of 20 at the LEFT spots (0.98 gives two
      TIPs in 3 runs of 4 beside a partner that only leaves its preloads; 0.92 gives half).
      [mentor session, 11 Nov]

- [ ] **The road under the HIVE** (`doc/three-tips.md`, R-Pair-Garden's exit; draft PR #531): drive
      `RIGHT_PAIR_CATCH` (61, 13) to `LEFT_PARK` under the HIVE, slowly first, then at 50 in/s, 5 times.
      The curve leaves 3.3 in between the frame and our foot bar, and the same to the centre line.
      **Pass:** no touch and no crossing in 5 of 5. Write down the closest it came on each side.
- [ ] **Two robots at the right end, both shooting** (`doc/three-tips.md`, the pair's last two
      volleys): one on `RIGHT_PAIR_CATCH` (61, 13, 96.2), one on `RIGHT_LAUNCH_OFFSET`. 5 volleys of
      4 from each, one after the other. Count the ones that stay in. **Good:** the two frames do
      not touch, and the OFFSET spot (21 degrees off square) is within 1 ball in 20 of the other.
- [ ] **R's rescue road** (`doc/three-tips.md`, "The blend"): with a robot standing on
      `LEFT_LAUNCH_OFFSET`, drive `RIGHT_PAIR_CATCH` under the HIVE to (58.5, 100.5), sideways to
      (26, 100.5), and into `LEFT_PARK`. It has 2 in on each side between the foot bar's end and
      that robot. **Pass:** no touch in 5 of 5, slowly first.
- [ ] **A row of 4 loose POLLEN, picked up at a creep** (Basic Drive, intake on; `doc/three-tips.md`'s
      partner row). Lay 4 POLLEN touching in a line on open tiles and drive along the line at about
      6 in/s (a quarter stick), 10 times, then 10 times with the row against a wall as the GARDEN's is.
      Count the pieces in the lane each time and time first touch to full from the log
      (`read_logs.py picks`). The simulator's 1.3 to 2.6 s and 4 of 4 are a placeholder; the GARDEN
      gathers in practice took 0 to 2 (#508). **Good:** 4 of 4 in under 2.5 s, 9 times in 10.
      [mentor session, 11 Nov]

- [ ] **A shot while the robot rolls** (Basic Drive, only once the turret tracks a CELL while driving).
      Drive past `LEFT_LAUNCH_OFFSET` along the far wall at about 20 in/s and fire four on the way,
      5 passes each way, filmed. Count what stays in against the same spot standing still. The
      simulator's what-if assumes a moving shot stays in as often as a standing one once it is led for
      the robot's speed; unled, 1 in 4 of its runs made the second TIP. [mentor session, 11 Nov]

- [ ] **Camera range = pose range, from the turret axis** (since 5 Nov both are measured from the
      turret, and the table's rows were converted to match). Any Basic Drive with the camera on a
      CELL: graph `/Launch/CameraRangeIn` and `/Launch/PoseRangeIn` from the match log (an Auto
      writes both on its `launcher: speed table` line). **Good:** within about 1–2 in at the launch
      spots, and shots score as before at the same speeds. **Stop:** a steady gap of 3 in or more →
      the turret offset (`TurretSubsystem.turretForwardIn/LeftIn`, from the CAD, never taped)
      or the camera mount; tape the turret axis from the wheels' midpoint first.
- [ ] **Tape the turret's place on the robot (either robot; turret at home, tape measure).**
      `TurretSubsystem.turretLeftIn` went from −1.87 to −2.68 on 16 Nov from two CAD readings
      (the bearing 4.94 in from the right edge of the 15.236 in chassis; the CAD model's bearing
      axis at 2.67). From the outside of each side plate straight across to the centre of the
      turret ring: half the difference is how far right of the centre line it sits. From the
      front wheels' axle line back to the ring's centre, less half the wheelbase: how far behind.
      **Good:** 2.5 to 2.9 in right, 3.1 to 3.5 in behind. **Stop:** outside that → write both
      readings here; the number in `TurretSubsystem` changes to the tape's. Then, turret locked,
      Square to `RIGHT_START` and to `LEFT_WALL_HIVE` and count what stays in of 4 at each, as
      before the change: the aim moved by about 1° (0.8 in at the CELL). **Stop:** fewer stay in
      than before → note which side the misses fall.
- [ ] **The Autos' four launch spots, by hand first (Basic Drive, HIVE upright, a taped mark at
      each).** `AutoLaunchSpots`, drawn 16 Nov and never launched from: `LEFT_AUTO_HIVE`
      (61.4, 120.45, 268.9°), `LEFT_AUTO_OFFSET` (40.7, 121.1, 298.7°), `RIGHT_AUTO_HIVE`
      (59.2, 20.9, 96.1°), `RIGHT_AUTO_OFFSET` (32.1, 16.4, 61°); blue's are these turned half a
      turn. Tape each from the walls, place the robot on it at its heading, turret locked, and
      fire five volleys of four. Write the count that stays in of 20 at each, and the range the
      robot shows. **Good:** 18 or more of 20 from each HIVE spot (40 in, 2° and 6° off square) and
      from each OFFSET spot (44 in on the left, 52 in on the right, both about 29° off square), and nothing off the HIVE's lip from
      40 in. **Stop:** lip hits from a HIVE spot → note how many, and try 2 in further back; an
      OFFSET spot clearly worse than its HIVE spot → note which side the misses fall. That is the
      angle, and the spot moves back along its line (26° at 48 in on the left).
- [ ] **R-NoCross and L-NoCross on the Autos' launch spots (moved 16 Nov, not driven).**
      R-NoCross's two later volleys are from `RIGHT_AUTO_HIVE`; L-NoCross moves up to
      `LEFT_AUTO_HIVE` to wait for the TIP and fires its LEFT volleys there. When no TIP comes by
      its time (9 s), L-NoCross crosses under the HIVE to `RIGHT_AUTO_FIX_TIP` (55.3, 25.7, square,
      its back 18 in from the audience wall), fires its preloads at RIGHT, comes back under the
      HIVE to the SCORING FLOWER, picks, fires at LEFT from `LEFT_AUTO_HIVE` and parks. Run each
      alone, then L-NoCross with a robot left on `RIGHT_START` and no TIP. **Good:** L-NoCross
      stops about 2 in short of the robot on the start, touching neither it nor the HIVE on the
      way down or back; its four at RIGHT go in from 35 in; it parks by about 28 s alone. When it
      has to park early from the right end it goes back under the HIVE, not up the wall lane.
      **Stop:** pieces off the HIVE's lip from `RIGHT_AUTO_FIX_TIP` → count them (35 in is lip
      range) and try the launcher 25 to 50 slower; still driving at 30 s → write the time; it
      clips a HIVE leg on the park back under the HIVE → note where (that park path is new).
- [ ] **How close can we shoot? (Basic Drive, square on to the RIGHT CELL, tape from the wall.)**
      Five volleys of four each with the robot's back edge 18, 16 and 14 in from the audience
      wall (35, 37 and 39 in from the row), then with the launcher trimmed 25 and 50 slower at
      18 in. Write the count in of 20 and the count off the lip at each. `RIGHT_AUTO_FIX_TIP`
      stands at 18 in because nothing on the start can reach it there; this says what that costs.
- [ ] **R-Solo on the Autos' launch spots (moved 16 Nov, not driven).** Preloads from
      `RIGHT_START` as before; both LEFT volleys from `LEFT_AUTO_HIVE` and the volley back at the
      right end from `RIGHT_AUTO_HIVE`. The partner is expected in the corner, parked, not on
      `LEFT_START`: `LEFT_AUTO_HIVE` stands in front of that start. Run it alone. **Good:** each
      volley 3 or 4 of 4 in, nothing off the lip from 40 in, parked by about 27 s. **Stop:** a
      partner still on `LEFT_START` when R-Solo arrives → the two touch (the simulator has it at
      12.5 s); that match needs another Auto.
- [ ] **Two robots at one end.** One on `LEFT_AUTO_HIVE`, one on `LEFT_AUTO_OFFSET`, both at
      their headings. **Good:** about 2 in between the frames, HIVE's frame half an inch short of
      the centre line, OFFSET clear of the SCORING FLOWER, and each can fire without the other
      in its line. The same on the right. **Stop:** they touch, or one shoots across the other →
      note which and by how much.

## 7e. Blue alliance (HIVE and FLOWERs on the blue side)

Everything blue is red turned half a turn about the field centre, in code and unit-tested
(`LaunchSpotsTest.blueIsRedTurnedHalfATurn`, `NectarRejectTest`). Both robots ran on blue at
Belding (7 Nov): vision read BLUE in INIT and the Autos ran there. What follows is what those
matches did not show.

- [ ] **Corner reset on blue** (the reset corners are measured on red and turned): hold the reset
      button at a blue corner. **Good:** the pose on the Robot page matches the corner, field-centric
      forward is right.

## 7f. Drive practice from the Belding logs (Basic Drive, two drivers)

The cycle and press analysis of the 7 Nov match logs: `events/2026-11-belding` branch.

- [ ] *(Off by default since 23 Nov: mentor's call, a late shot is rarely called and stopping early costs a volley. Run this only with `TeleOpConfig.stopLaunchingAtMatchEnd` turned on in Panels.)*
- [ ] **Both robots: launching stops at the end of the match** (`MatchEnd`, branch
      `claude/stop-launch-at-buzzer`; 20245 fed after 0:00 in Fruitport Q-20, Q-42, M-3, M-7). Basic
      Drive, phone stopwatch started with PLAY, pieces loaded. At about 1:55 hold the driver's Circle
      and keep holding. **Good:** the feed stops at 1:59 on the stopwatch (`TeleOpConfig.matchEndMarginS`,
      1.0 s), the launcher's wheels spin down to a stop, the Match page shows "Match end: launcher off",
      the log has one `match end: launching stopped at 119.0x s ... a feed cut, fire held` line, and
      Circle, Square, FIRE and unjam then do nothing until stop. Drive and intake still work.
      **Stop:** a ball leaves after 1:59, or the wheels spin up again → note which button. Then on a
      field with the real FCS timer, check the field's 0:00 against the robot's log (it was 119.8 to
      120.3 s after TeleOp PLAY at Fruitport) and tell the drive team: press stop at 0:00 (G404).
- [ ] **20245: turret aims from PLAY, driver's Circle fires, aim gate on** (branch
      `claude/relaxed-carson-rwuvvl`, 18 Nov). Basic Drive, HIVE upright: at PLAY the turret swings
      onto our CELL by itself (log: `turret at PLAY: AIM`). Driver holds Circle: it fires as the
      operator's FIRE does. Trim the aim 5° off and fire: it waits (log line `aim BLOCK`) until the
      trim is reset. Cover the camera and fire from a known pose: odometry's aim still lets it go.
      (Superseded by step 7 of tonight's list: the turret mode is now the driver's R1, and in LOCKED
      Circle turns onto the CELL and then fires.)
- [ ] **Square, Cross and Triangle pressed while still steering** (`FreshSticks`, #495). In 50 of
      51 Square presses cancelled within 0.1 s at Belding, the stick was already moving when Square
      went down. A stick already off centre at the press is now ignored until it centres once, or
      for `TeleOpConfig.staleStickCancelsAfterS` (0.6 s, not measured). Basic Drive: drive toward a
      launch spot and press Square without letting the stick go, ten times; then the same with
      Cross at a FLOWER. Then, holding Square with the stick centred, push the stick. **Good:** none
      of the ten ends `sticks moved early`, the robot takes over within about half a second of the
      stick coming back, and a stick pushed after the press hands the robot back at once.
      **Stop:** the robot fights a driver who meant to keep driving → lower
      `staleStickCancelsAfterS` (0 is the old rule) and note the value that felt right.
- [ ] **Drive by hand once the Pinpoint is lost** (the Match page shows "Pinpoint lost"). A corner
      or camera reset cannot clear it (`PinpointLoss`: only a restart does), so Square and the FLOWER
      pick stay refused for the rest of the match, even though their refusal text suggests a reset.
      At Belding, 19429's driver kept pressing Square after the loss (8 presses in 14 s in Q13).
      Practise: the first refused press means stop pressing it, drive and aim by hand, and restart
      the robot after the match. **Good:** at most one refused press after a loss.
- [ ] **Operator: spin up before FIRE** when the next shot is coming, so FIRE finds the launcher at
      speed (first ball 0.8 s instead of 1.5 s).
- [ ] **The launcher keeps spinning after Square** (`TeleOpConfig.launcherKeepSpinningAfterSquareS`,
      3 s, not measured; #497). Basic Drive, loaded: (a) hold Square, fire, let go, and press Square
      again within 2 s: the gate opens on arrival with no spin-up wait. (b) Let go of Square and the
      operator holds FIRE within 2 s: the first ball leaves at once, and the launcher then stays at
      launch speed (no toggle in a match since 4 Dec 2026). (c) Let go and touch nothing: `launcher: idle` in the log about
      3 s later, and the Match page reads IDLE. **Good:** all three, and the drivers say whether 3 s is long enough for their cycle.
      **Stop:** they want it off between volleys → 0 in Panels is the old rule.
- [ ] **19429: a shorter route from full to the shot.** At Belding it drove a median 191 in with a
      full robot before shooting (20245: 97 in). Try filling nearer a launch spot, or firing from
      where it is. **Good:** a timed practice cycle under 20 s.

### Square launch spots (11 Nov, one button again 14 Nov; nothing here has been driven)

Square drives to one of the six spots on the half the robot is in, picked by its tile row
(`localization/LaunchSpots`): from the tile row against the end wall (audience or scoring table),
the nearest of the three wall spots, the middle one counted 6 in nearer
(`LaunchSpotDrive.wallCentreBiasIn`, in Panels); from the next row in, the nearest of the three close spots,
the middle one counted 6 in nearer (`LaunchSpotDrive.closeCentreBiasIn`, in Panels); from the two rows beside the
centre line, refused. The close spots are driven 4 in back toward their end wall
(`LaunchSpotDrive.closeBackIn`, in Panels; 14 Nov: close volleys were hitting the HIVE's lip).
Gather GARDEN is back on Triangle; R1 is free. Turret locked. Map and
reasons: the "Square Launch Spots" page (mentor's claude.ai artifacts). [PR #536]

- [ ] **Each wall spot, on red then blue:** pose set, loaded, hold Square from about 2 ft out in
      front of each of the six (`RIGHT_WALL_NEAR`, `RIGHT_START`, `RIGHT_WALL_FAR`, and the LEFT
      three; the RIGHT middle one is the measured start itself, since 12 Nov). **Good:**
      the log says `launch spot: start … → <the spot> … (nearest, N in)`, then `arrived`
      and `gate open … settled` within about 2 s; the HIVE spots sit with the whole back on the
      wall, the NEAR and FAR ones with one corner on it; 3 or 4 of 4 stay in. Write the count per
      spot. **Stop:** a press that never arrives or never settles (the pose is asking it to push
      into the wall) → `LaunchSpotDrive.wallGapIn` 1 in Panels and try again; note which spot.
- [ ] **The wall row stops 1 in out from the wall (13 Nov, `LaunchSpots.WALL_STAND_OFF_IN`):**
      Square to any of the six wall spots now stops 1 in toward the HIVE from where it is drawn.
      `LEFT_WALL_NEAR` is then about half an inch clear of the SCORING FLOWER, and a robot on
      `LEFT_WALL_HIVE` meets one on `LEFT_CLOSE_HIVE` edge to edge. The Autos are not changed:
      they launch from the spots as drawn. **Good:** it arrives and settles without pushing on the
      wall, and scores as before. **Stop:** it still presses the wall, or a defender can now get
      behind it → note which, and the number changes there.
- [ ] **Square's early gate (`TeleOpConfig.squareGateOnApproach`, on since 13 Nov; nothing driven):**
      the gate opens on the approach, within `PathEndSettle.launchWithinIn` (6 in) of the spot,
      aimed and at speed. Ten Square volleys with it on and ten off, same spots, filmed. The log says
      `gate open … (before arriving, N in out), on the approach` when it fired early. **Good:** the
      first ball leaves sooner after the press (`gate open X s after the press`; Belding's median was
      1.03 s) and 3 or 4 of 4 still stay in, as with it off. **Stop:** more misses with it on, or
      the robot still moving at the wall spot as the balls leave → try `launchWithinIn` 3 in Panels
      (it is the Autos' number too), else switch it off and note the counts.
- [ ] **LEFT_WALL_NEAR and LEFT_WALL_HIVE at the SCORING FLOWER:** NEAR's corner should rest
      against the FLOWER's far side and HIVE's side about 2 in from its near side. **Stop:** either
      drives into the FLOWER → note by how much; the spot's x moves in `LaunchSpots`.
- [ ] **The FAR spots are 5 to 9 in past the centre line** (fair in TELEOP). Hold Square from just
      past the HIVE on each side. **Good:** arrives and scores as the others do. **Stop:** the
      straight path clips the HIVE frame from where the drivers would press it → note where.
- [ ] **Both robots on neighbouring spots:** one on `RIGHT_START`, the other pressed to
      `RIGHT_WALL_NEAR`, then `RIGHT_WALL_FAR`; the same on the left. They are drawn 1 in apart.
      **Good:** no contact, both volleys score. **Stop:** they touch → note the gap the logs show
      (`arrived … X in … off`, `drift`), and the side spot's x moves out by that much.
- [ ] **The spot is the one the driver expects:** from six or so places on each of the two tile
      rows of our half, the driver says which spot they expect before pressing. **Good:** it goes
      there every time, and a press from the two rows beside the centre line says `SQUARE REFUSED`.
      **Stop:** a press goes somewhere unexpected → note where it was pressed from; the middle close
      spot's favour (`LaunchSpotDrive.wallCentreBiasIn` or `closeCentreBiasIn` in Panels, 12 in and 10 in;
      try them there first) or the row edge is the number to change.
- [ ] **The close spots (measure the 36 in row first, §7d: until then they fire at the table's held
      end speed, about 1460):** hold Square from the middle tile row in front of each of the three on
      both sides. **Good:** drives to that `…_CLOSE_…` spot, 3 in back from where it is drawn
      (`closeBackIn`), about 38 to 39 in from the CELL, 3 or 4 of 4 in, clear of the HIVE's lip.
      **Stop:** still hitting the lip, or now short → change `closeBackIn` in Panels and write the
      number that works here. The NEAR
      and FAR close spots overlap the HIVE one by about a third of a robot: never send both robots
      to the middle and a side one at once.
- [ ] **Superseded 16 Nov: the Autos gave CATCH up and it is no longer a team spot; they launch from `AutoLaunchSpots` (see "The Autos' four launch spots, by hand first" above).** **`RIGHT_LAUNCH_CATCH` against `RIGHT_CLOSE_HIVE`, before the Autos give CATCH up** (mentor,
      12 Nov; needs the 36 in row first, §7d). Neither button drives to CATCH now: drive there by
      hand (57.5, 18, facing the CELL; the Match page's "Last shot" line shows 43 in) and fire with
      FIRE; then Square from the middle tile row in front of the HIVE for `RIGHT_CLOSE_HIVE` (36 in). Ten volleys of 4
      from each, counting how many stay in. **Good:** one is clearly better; write both counts
      here. CATCH stays a team spot only if it scores more.
- [ ] **Gather GARDEN back on the driver's Triangle (14 Nov):** hold Triangle at the GARDEN.
      **Good:** the gather runs as it did; the Controls page and the cheat sheet show Triangle, and
      R1 does nothing.

## 8. If time: anyone, no driving

- [ ] **Feed path: gate open to first ball is about 0.85 s** on both robots (Belding median), the
      biggest single step of a volley. Look at whether the first ball can sit closer to the wheels
      before the gate opens. Mechanical; no code change.

- [ ] **Photograph both robots' hubs** for `doc/wiring/`, ports against the XML. [#33]
- [ ] **Launcher: the exit angle and the exit height**, robot off: a protractor on the launch path
      where the ball leaves the wheels, and a tape from the floor. **Good:** both written in the PR
      that replaces the simulator's placeholders (`FieldSim.SETPOINT_PITCH_DEG` 75°, exit height
      17 in). **Stop:** if the angle changes with the wheel speed (a flexible hood), say so instead.
      [#429]
- [ ] **Driver Hub battery in the logs:** at the end of the session, plug each Driver Hub into the
      laptop by USB and double-click `pull-logs.cmd`. **Good:** it says `Driver Hub <serial>: battery
      N % now`, the robot folder gets `<date>_DriverHub-<serial>.battery.txt` and `.dslog.txt`, and
      `read_logs.py dsbattery` on them gives a falling series from the OS history with sensible
      times (compare one with the Driver Hub's clock). Then once with the Driver Hub run below 30 %:
      the `.dslog.txt` has `BatteryChecker: percent remaining: N` lines, and none above 30 %.
      **Stop:** no Driver Hub found (`adb devices` on the laptop must list it: allow USB debugging on
      the hub's prompt), `dumpsys batterystats` refused or empty, the battery lines' format or the
      30 % threshold not as the reader expects, or the folder is `DriverHub` while on the robot's
      Wi-Fi (the SSID read) → note the exact output in the PR. [Driver Hub battery PR]

## 9. From PRs merged 29 Oct–1 Nov, not in any session doc

Small checks the PRs asked for. Several likely ran at the 31 Oct–2 Nov sessions: strike what did.

- [ ] **Auto: Hold Still**, red, through PLAY: no FAULT (1 Nov it was INIT only). [S1]
- [ ] Turn exactly 180° in place at the red start: pose moves < 0.5 in. [PR #275] (*#330 re-measured
      the pods on 1 Nov after they moved: likely done*)
- [ ] Reset holds are 0.5 s and buzz gamepad 1 (turret zero: gamepad 2). If a reset gives no buzz,
      the match log's `rumble:` line says the code sent it, and `Controls/Gamepad1` in Metadata
      names the pad type: swap in another controller (or charge this one) before changing code.
- [ ] AdvantageScope 3D: the stick swings, the rocker tips the right way; on a clean Windows account,
      `tools/advantagescope/replay/README.md` steps 1-2 for one Belding match: models, layout and the
      video's own lock. [PR #294], [PR #299]
- [ ] Star-wheel servo turned round on both robots (4 Nov 2026), `IntakeSubsystem.starsReversed` now
      true (`reversed` stays true): on 20245 the roller reads positive (4 Nov logs); left: the stars
      turn inward on 20245, and the same on 19429; L2 backs both out.
- [ ] R2 toggles the intake with its Panels switch on; feeder runs whenever intaking. [PR #321],
      [PR #327]
- [ ] Operator R2 toggles the intake (no Panels switch); driver R2 held runs it with the toggle
      off, either L2 held reverses it, and letting go returns to the toggle. Toggled on, load 4: at
      full the roller and the prefeed stop, the stars keep the 4th in, the Match page says "holding
      (lane full)", and the driver's R2 does not restart them; one shot and both start again.
      Sensor at slot 4: confirm `presentAbove`/`leaveBelow`/`fullHoldS` there, and that no piece
      merely pausing leaves it stuck "full" (if one does, `PrefeedSubsystem.stopWhenFull` off).
      (intake toggle + prefeed stop)
- [ ] **Bench: Lane Full, 19429, five loads of 4** (30 Nov 2026: in the 29 Nov Autos the full rule called
      loads of 1–3 FULL and missed loads of 4, the sensor itself clean, empty 0.045, a ball 0.95+). Cross starts
      the intake; D-pad up as each ball comes to rest; Triangle once emptied. **Good:** the Results read FULL 5 of
      5 at 4 and 0 of 5 at 1–3. Then, with 4 in, drive and stop hard with the sticks: does it stay FULL? Push the
      logs ("lane bench" events). [branch `claude/confident-gates-m1w6us`]
- [ ] **Spit out the other alliance's NECTAR** (`NectarReject`; Panels `ColorSensorSubsystem`:
      `rejectEnemyNectar`, `rejectBurstS` 0.5 and `rejectHoldOffS` 0.3, both guesses, the roller at
      `rejectRollerPower` 1.0 during a burst (0.6 left one at the mouth, 5 Nov),
      `rejectAfterReadings` 1 since 22 Nov, the cap `rejectMaxBursts` 3 in `rejectWindowS` 3; the
      gate check is "The NECTAR gate (Fruitport, 21 Nov)" above). Basic Drive, red,
      intake on: feed in a blue NECTAR by hand, ten times, then a red NECTAR and POLLEN ten times
      each. **Good:** every blue one comes back out within about 0.2 s of reaching the sensor and
      lands clear of the roller (the whole lane backs out with it: the mentor's call, 5 Nov), and no red NECTAR or
      POLLEN is ever spat out; each burst is a `Lane: REJECT` event in the match log with its hue.
      Repeat as blue with a red NECTAR, then once during a FLOWER pick (the pick's dwell should not
      end early on the burst). **Tune:** bursts back to back on one piece, or the roller takes it
      straight back in after the hold-off → raise `rejectBurstS` or `rejectHoldOffS`; it is thrown
      much further than needed → lower `rejectBurstS`. A `REJECT gave up` or a `FULL with the other
      alliance's NECTAR` event means a burst could not clear it: film it. A POLLEN or our own NECTAR spat out → the event's hue says which range
      (`redNectarHueMin/Max`, `blueNectarHueMin/Max`) to narrow; until fixed, `rejectEnemyNectar` off.
      Since 10 Nov the red NECTAR / POLLEN boundary is 42° / 43° (it was 47° / 48°), from the
      Belding logs: a dim POLLEN at 46° was spat out, real red NECTAR read up to 39°. The gap is
      narrow, so in this check feed some POLLEN in slowly and half-covered (a dim reading) and note
      every hue the Robot page shows between 35° and 55° with what the piece really was.
- [ ] 19429 keeps its own alliance's NECTAR: now in "The NECTAR gate (Fruitport, 21 Nov)" above.
- [ ] **Full-lane position hold:** Panels `IntakeSubsystem.positionHoldWhenFull` defaults on
      for both robots (19429's encoder wire was plugged in 6 Nov, so its off line is gone). The roller captures
      its encoder position once, stars continue inward and prefeed stops. Initial `positionHoldMaxPower` 0.3 and
      2-tick tolerance need robot confirmation. During normal practice, load 4 and back away:
      the 4th stays in and a loose 5th stays out. Match logs include `PositionHolding`,
      `HoldTargetTicks`, `HoldErrorTicks` and current. Feed/eject/reject release the hold.
      If correction is too weak, adjust the max in Panels; if the shaft holds but the ball
      slips, mechanical retention needs attention. Position hold off restores legacy roller
      power (`holdPowerWhenFull`); `starsPowerWhenFull` separately controls the stars (default 1).
- [ ] Unjam with a ball on the launcher wheels: rolls back, launcher returns to speed. [PR #323]
- [ ] Launch Test on gamepad 1, operator layout. [PR #324]
- [ ] Turret locked: hold Circle after intaking, the chassis settles on the CELL. [PR #329]
- [ ] Controls page and printed sheet match what the robot does ("checklist coming separately").
      [PR #270]
- [ ] GARDEN: measure red's gather and line-up poses for `GardenFieldPoints`. [PR #267]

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
