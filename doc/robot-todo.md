# Robot to-do: everything waiting on the real robot

**This is the only list of what waits on the robot.** A finished item comes off this list (delete the line in a PR)
and its result goes to the issue or PR in its source link, not here. A PR that needs a robot check adds a line here
instead of writing a new session doc. Only what has to happen before an event goes on it: no nice-to-haves.

Cut to five items on 7 Dec 2026 for the State Championship (10–12 Dec, mentor). Everything else is done, decided
or dropped; git history has the old list. Launch tests go in the LAUNCHING DATA sheet (one Test # per setup, one
row per volley).

## Before States

| # | Robot | Item |
|---|---|---|
| 1 | 20245 | **NECTAR boost at 53 in (+50) and 60 in (+20):** PPNP, 5 volleys each, trim 0. If NECTAR misses with POLLEN in, tell a session the trim that fixes it |
| 2 | 20245 | **Mechanical:** the lane servo's mount has a hard corner that balls catch on (a ball stops on the back beam, a likely cause of false fulls). Round it off or reshape the mount |
| 3 | 20245 | **Square:** [the checks below](#square-faces-the-hive-and-shoots-7-dec-2026-20245-first-basic-drive-hive-upright-pr-square-faces-the-hive). Decides whether the drive team uses Square or Circle |
| 4 | 19429 | **Hood K, then [the smoke test](#19429-smoke-test-on-hood-k)** (the V3 guide is already on) |
| 5 | 20245 | **Gate beam, back on** (8 Dec 2026, after the build team fixed its mount): first, on Bench: Lane Full, the beam reads clear with the lane empty and blocked with a ball at the gate. Then in an Auto the log's volleys say `ended: nothing at the gate` well before the 4 s backstop, with every ball out (no wheel dip after the feed ends; 20245 waits 1.2 s clear, from 8 Dec). Every volley, TeleOp too, logs `volley: gate beam last clear to last wheel dip N s`: once 10 or more volleys, POLLEN and NECTAR, are in, set 20245's `gateClearEmptyS` to the longest seen plus 0.2 s (mentor, 8 Dec 2026: shave it if the data allows). A beam that reads blocked the whole run (as on 7 Dec 18:58) makes every volley run the full 4 s and squeezes the park: turn it off again |
| 7 | 20245 | **Second colour sensor, the full spot** (8 Dec 2026; full TeamCode install, the XML changed): mounted on the lane's centreline between the star wheels, about 5/8 in past the back beam toward the intake, face just clear of a NECTAR, on Control Hub I2C 3. **Check: Hardware** finds `laneColorSensor`. **Bench: Lane Full**: 1 POLLEN + 2 NECTAR, D-pad up at each ball, then 4 POLLEN; the page's "full spot saw a ball" reads 0 at 3 and every time at 4. Push the logs; a session reads where to move it |
| 8 | 20245 | **Full by what the lane holds** (`nectarAwareFull`, 8 Dec 2026; Sloth Load; full spot present 0.30, gone 0.20, held 1.0 s from 10 Dec 2026): Bench: Lane Full, intake on, gate shut. 1 POLLEN + 2 NECTAR: **not** green at 3; the 4th comes in, then green. 2 POLLEN + 1 NECTAR in every order (PPN, PNP, NPP): **not** green at 3, green as the 4th settles under the full spot (or the tracker counts 4); green at 3 means the full spot saw a 3rd, so note the load and push the log. 4 POLLEN: green at 4, as before. The match log says "full held back" and "full let through" with the lane's letters. If it misbehaves, turn `ColorSensorSubsystem.nectarAwareFull` off in Panels: the back beam alone again |
| 9 | 20245 | **NECTAR boost, second witness** (`fullSpotWitnessesNectar`, 8 Dec 2026; Sloth Load): Basic Drive, alliance BLUE, launcher spinning, feed in 3 POLLEN + 1 **blue** NECTAR: the log says `NECTAR in the lane: automatic boost … (seen by both sensors)`, and `/Lane/FullSpotOwnNectar` goes to 1 as the NECTAR rolls by. Then 4 POLLEN: no boost line. A POLLEN that sets it, or blue NECTAR it never sees, turns it off in `RobotDifferences` until its hue band is fixed |
| 14 | 20245 | **Lane tracker empties on the gate beam** (PR: lane empty reset and boost drop; Sloth Load; on by default): Basic Drive, a few mixed volleys held until the lane is empty. **Good:** the log's `lane: empty by the gate beam, N counted piece(s) dropped` as the light goes white whenever the count was left over, the Robot page's lane letters are the load just taken in (not behind old letters), and no `a piece arrived with the lane counted full` on a 4-piece load. **Bad** (the line appears with balls still in the lane, so a NECTAR's boost is lost): turn `ColorSensorSubsystem.emptyResetsLane` off in Panels and push the log |
| 15 | 20245 | **Boost off after the last NECTAR** (`LauncherSubsystem.nectarBoostDropsAfterLast`, off; same PR): first with it off, any NECTAR volleys: the log says `NECTAR boost would drop (log only)` at the NECTAR and nothing on POLLEN-only volleys. Then on in Panels, at 40 in: PNPP and NPPP, 5 volleys each, against 5 with it off. **Good:** the POLLEN behind the NECTAR go in more often with it on, and the NECTAR still goes in. `NECTAR boost back: another deep dip` on a one-NECTAR load means a POLLEN dipped like a NECTAR: raise `nectarDipTicksPerSecond` (140). Tell a session the result for a `RobotDifferences` line |
| 6 | — | **The final Auto list**, with NECTAR yes or no ([PR #997](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/997) puts NECTAR on everywhere) |
| 6 | 19429 | **L-NoCross's NECTAR during volley 2** (PR: a volley before CallNectar calls the NECTAR itself): 5 runs, the human rolls on the light. **Good:** the log's `NECTAR light on, ball 1 counted` right after the 1st shot, and the NECTAR fired boosted (in the volley as `the ball past the count gets the NECTAR boost`, or after it by `LaunchOneAimed`). NECTARs slipping into the volley unboosted: raise `LaunchCards.callNectarAtShot` to 2 or 3 |
| 7 | both | **At-speed give-up and orange flash** (PR: at-speed give-up): Basic Drive, launcher spinning, a gloved hand slowing the right wheel, hold Circle. **Good:** the light flashes orange, the feed starts 0.5 s in, the log has `fire: launcher not at speed after 0.50 s held, feeding anyway`. A normal volley shows no flash once its first ball is fed, even through its dips (9 Dec 2026: before, the dips flashed it mid-volley). Also hand-check the right wheel with the turret turned 30-150° left: on 7 Dec it stalled there on both robots |
| 11 | both | **GARDEN button press** (PR: GARDEN press at power; Sloth Load): hold the GARDEN button from 20-30 in off the alliance wall, facing anywhere. **Good:** it strafes hard to the alliance wall, turning to face the audience wall on the way, and starts the slide down the wall the instant it touches (the log's `press at the wall, … s in`). **Bad** (bounces off): lower `GardenGather.start.pressPower` (0.9); (sits at the wall): lower `pressContactMs` (100); (turns too slowly or overshoots): `pressMaxTurn` 0.6, `pressTurnKp` 1.5; `pressPower` 0 puts the old path back |
| 12 | both | **GARDEN press near the corner** (PR: GARDEN press near the corner; Sloth Load): hold the GARDEN button from 30-40 in up the alliance wall. **Good:** it heads for the wall and the corner together and touches the wall about 10 in from the corner, then slides in. **Bad** (hits the wall too far up): lower `GardenGather.start.maxBackIn` or raise `pressAlongKp` / `pressMaxAlong`; (clips the audience wall or the corner balls on the way): raise `maxBackIn`; 0 puts back the press level with the robot |
| 13 | 19429 | **GARDEN sweep angle** (PR: GARDEN sweep angle; Sloth Load): 4 POLLEN along the audience wall, 5 gathers each at `GardenGather.sweep.angleDeg` 0, +5 and -5. **Good:** the angle that misses fewest; +5 opens the intake toward where it is going (a funnel), -5 leads with the side on the wall (a scoop). If it rubs the wall, raise `sweep.offWallIn`. Tell a session the winner for a `RobotDifferences` line |
| 10 | both | **GARDEN button sweep** (PR: GARDEN gather sweeps; Sloth Load): Basic Drive, 4 POLLEN loose in the corner, hold the GARDEN button. **Good:** press, slide into the corner, dwell, then it slides along the audience wall away from the side wall with the intake on (`GardenGather.sweep.lengthIn` 24, `speed` 0.5, `offWallIn` 0.5), and backs straight off the wall 8 in; the log has `sweep N s (...)`. Let go during the sweep: it backs out. **Bad** (scrapes the wall or stalls): raise `offWallIn`; (balls pushed ahead, not taken): lower `speed`; (runs past the balls): shorten `lengthIn`; (sweep never helps): `lengthIn` 0 turns it off |
| 14 | both | **Super FLOWER pick in an Auto** (`PickFlowerLaunch`, PR: super FLOWER pick; Sloth Load; the R-Solo-3TIP draft on `claude/r-solo-3tip-test` uses it): 4 POLLEN aboard, 4 on the SCORING FLOWER, the HIVE's LEFT CELL up. **Good:** the stick lowers on the drive in with the intake held by the full lane (no 5th piece in before the first shot), the turret turns to LEFT over the drive's last 36 in (the log's `turret aiming on the drive in`) so the gate opens as the robot meets the FLOWER, and the FLOWER's four stream in behind the load, 8 out in one feed; the log's `FLOWER volley:` lines give each shot's time against contact and the lane's overflow count (0). **Bad** (fewer than 8, or a 5th aboard on film): tell a session; the gate opens once the robot is against the FLOWER (`FlowerVolley.feedStart` CONTACT, as the drive team's TeleOp super pick; PUSH opens it as the push starts), `endAfterShots`/`feedCapS`/`quietEndMs` end the feed. Its times set `AutoRegistration.PICK_FLOWER_LAUNCH_LAST_PIECE_S` (4.1, from 20245's one run of 9 Dec) |
| 15 | both | **Super FLOWER pick off centre** (PR: super FLOWER pick; Sloth Load; mentor, 9 Dec 2026: a partner parked at the far wall right of the SCORING FLOWER needs room, so our pick goes in left of centre): as row 14, 4 POLLEN aboard and 4 on the SCORING FLOWER, with `FlowerPicker.push.autoEndWallRightIn` in Panels at 0, the baseline, then -2 (negative is left, facing the FLOWER). Only -2 is tried: -3 and -4 are too far off the centre to work (mentor, 9 Dec 2026). 10 picks at each, both on the same day and robot, alternating 0 and -2 in pairs if the batteries allow, filmed from the side with the FLOWER's foot in frame. The baseline is needed, not skipped: a super pick rarely gets all 8 (the mentor expects 6 or 7), so -2 is judged against the centre, not against 8. Count per pick: pieces fired, left in the FLOWER, on the floor. **Good:** -2's average pieces fired is no more than 0.5 below the centre's (5 balls over the 10 picks; about the noise between two runs of 10 at 6 or 7 each), no more picks at -2 than at 0 leave a piece on the floor or in the FLOWER, and the stick enters the FLOWER cleanly: tell a session both averages, and -2 goes on the Autos' super picks. **Bad** (more than 0.5 below the centre, the stick catches a post, or balls drop beside the intake more often than at 0): -2 is out and the pick stays on the centre; tell a session. The offset sets how wide a partner fits beside us (15.6 in of room centred, 17.6 at -2) |
| 16 | both | **R-NoCross fires its preloads from `RIGHT_START`** (PR: R-NoCross shoots from the start, as R-Solo; Sloth Load): one run of R-NoCross with the HIVE upright. **Good:** the preloads go in turret-aimed before it drives (as R-Solo's do), and it reaches `RIGHT_PARK` by 30 s with the GARDEN volley fired (the preview gives 0.5 s to spare). **Bad** (preloads go long or wide, as locked shots from `RIGHT_START` did on 19 Nov): revert this PR, so R-NoCross moves up to `RIGHT_AUTO_HIVE` first again |

Decided on 7 Dec, so not on the list: no shots from closer than 35 in (they hit the lip); 35 in turned 90° is fine;
the lane-order check and the feeder on a battery were done on 6 Dec; K needs no POLLEN-only Auto offset (its table
is POLLEN's); FLOWER picks work on both robots; FULL works on both robots and is left alone until after States.

## CornerGather at the scoring-table corner (branch claude/corner-gather-1796938070; R-Dragatrons)

The GARDEN gather's routine and settings, run at red's scoring-table corner (gather pose 9.5, 133.0, facing the
alliance wall, the scoring-table wall on the robot's right). Never run on a robot; the any-corner button of 20 Nov
2026 (20245, "both ways in") is the only evidence the routine works away from the GARDEN.

- [ ] 4 POLLEN set down against the alliance wall between the scoring-table wall and a robot backed onto it 4 in
      off the alliance wall (the partner's layout); our robot on `DRAG_CORNER_IN` (20, 133, facing the alliance
      wall). Run R-Dragatrons' corner step (or a test Auto with only that card): does the press find the
      scoring-table wall, the drive in reach the alliance wall, and the corner wheels rake all 4? Count, and the
      time from the card to the hand-over (sim: 4 in 2.5 s).
- [ ] The press and drive in steer by the walls as at the GARDEN: watch for the robot turning off the wall or
      stalling short; note it before changing any GardenGather setting (they are shared with the GARDEN gather).

## 19429 smoke test on hood K

After hood K is fitted. Stop at the first step that fails.

| # | Step | Good |
|---|---|---|
| 1 | **Check: Hardware** | Every device answers: gate beam, back beam, colour sensors, home switch |
| 2 | **Auto INIT** | The turret sweeps, finds the magnet and turns home, with no "off its mark" warning |
| 3 | **Basic Drive** | It drives, the field-centric forward is right, and a corner reset works |
| 4 | **Intake to full** | It takes in 4 one at a time; the light goes green at the 4th and not before; a wrong NECTAR is spat out |
| 5 | **Shots on K** | PPPP at 35, 40, 46, 53 and 60 in, trim 0, then PPNP at 40 and 53 in. A miss at every range becomes 19429's offset line in `RobotDifferences`; a miss at one range, its own rows |
| 6 | **Square shoots 360°** (`TeleOpConfig.fruitportControls`: on for 19429 from 10 Dec 2026, Panels on 20245; Sloth Load) | Off first: Square faces the HIVE as before, Circle shoots anywhere. Then on, in AIM with the CELL behind the robot, hold Square: the turret turns the short way, the robot does not turn, and the volley goes in; across a full turn, no jump at 180°. The log says `driver fire (Square, anywhere)`; the DS Controls page lists Square as "Shoot 360°". With a wrong NECTAR in, Square does not feed |
| 7 | **Circle, as at Fruitport** (`fruitportControls` on; `fruitportArcDeg` 85 shared, 65 on 19429 from 10 Dec 2026) | In AIM with the CELL 120–170° off forward: before any press the turret holds at 85° (19429: 65°); hold Circle and the robot turns until the CELL is about 80° off (19429: 60°) (one orange pulse; log `arc turn: … turning`, then `arc turn: aim inside the firing arc`), then the volley goes in. With the CELL inside 85° (19429: 65°), no turn. A right stick after the press hands the turn back. Hold R1 too, CELL behind: the robot turns once and stays there through the volley, no back-and-forth; let Circle go and it turns back to its cardinal. Pinned against a wall (or with the robot held), Circle with the CELL behind: after 1 s outside the arc the turret swings the rest of the way and the volley goes (log `arc turn: gave up after 1.00 s`). From the log, how long a full turn (CELL straight behind) takes to bring the aim inside 85°; if a normal turn comes near 1 s, raise `TeleOpConfig.arcTurnGiveUpS`. Shots at 80° that miss while nearer ones go in: lower `fruitportArcDeg` in Panels (80 turns the CELL to 75; margin 5). On for 19429 by its `RobotDifferences` line from 10 Dec 2026: Panels shows it on after INIT |
| 8 | **The turret tracks past the arc** (`TeleOpConfig.turretTracksPastArc`, with `fruitportControls`; on for 19429 from 10 Dec 2026, Panels on 20245) | Off first: row 7's hold at the edge. On, in AIM, drive a full circle near the HIVE with no button: the turret stays on the CELL all the way round, crossing the back with no swing across the front and no jump at 180°. CELL behind, hold Circle: nothing feeds until the robot has turned it to 60° (19429), the turret on the CELL throughout, then the volley goes. Tap Square with the CELL behind: it feeds with no turret swing first. Robot held, Circle with the CELL behind: at 1 s the volley goes with no swing. Watch the turret's wiring over several turns the same way; if it winds up, turn the switch off in Panels |
| 8 | **Feed** | 2600 with no jams; the gate beam ends each volley with nothing left behind. The light goes white only after the last ball is out, stays white after Circle is let go, and goes out as the next ball comes in (any beam or the entrance sensor); never white with balls behind the shut gate (`EmptyLight`, [PR: empty light](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/tree/claude/lane-empty-light)) |
| 9 | **FLOWER pick** | Cross at a FLOWER takes pieces and backs out |
| 10 | **Autos** | R-Solo, then each Auto 19429 runs at States, once each, logs pulled |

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
- [ ] **Held still** (PR: Square settles, 9 Dec 2026; 19429 first, it wiggled): hold Square 5 s once it has turned on.
      **Good:** the robot stops and stays stopped (the match log's `/Controls/SquareSettled` 1, `/Controls/SquareTurnDeg`
      0), and the volley waits for it. **Bad** (still twitches): raise `squareReaimDeg` (3 or 4); (settles a few degrees
      off and the turret cannot take it up): lower it. A shot that never comes: `squareFeedMaxTurnDegPerSec` too low.
- [ ] **The search:** a pose that is off (drive a while without a reset, or start TeleOp with "start fresh") and
      Square facing away. **Good:** the Match page's shot line reads `NO TAGS`, the robot sweeps
      (`squareSearchSpanDeg` 45, `squareSearchTurn` 0.3) and locks on the first tag it sees, then reads
      `CAM nn`. **Bad** (sweeps past tags): lower `squareSearchTurn`; (gives up the odometry turn too soon or
      too late): `squareSearchAfterS` 0.5.
- [ ] **The shot:** 5 volleys at 35 in with Square. **Good:** each volley waits for `CAM nn` and fires on its own;
      each fire line reads `driver's Square, facing the HIVE`. Then 5 volleys with Circle from the same place, to compare.
- [ ] **With the turret LOCKED:** Square faces the HIVE and does not shoot; the Match page's alert reads
      `SQUARE: AIM TURRET`.
