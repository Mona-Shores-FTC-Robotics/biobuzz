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
| 8 | 20245 | **Full by what the lane holds** (`nectarAwareFull`, 8 Dec 2026; Sloth Load): Bench: Lane Full, intake on, gate shut. 1 POLLEN + 2 NECTAR: **not** green at 3; the 4th comes in, then green. 2 POLLEN + 1 NECTAR in every order (PPN, PNP, NPP): **not** green at 3, green as the 4th settles under the full spot (or the tracker counts 4); green at 3 means the full spot saw a 3rd, so note the load and push the log. 4 POLLEN: green at 4, as before. The match log says "full held back" and "full let through" with the lane's letters. If it misbehaves, turn `ColorSensorSubsystem.nectarAwareFull` off in Panels: the back beam alone again |
| 9 | 20245 | **NECTAR boost, second witness** (`fullSpotWitnessesNectar`, 8 Dec 2026; Sloth Load): Basic Drive, alliance BLUE, launcher spinning, feed in 3 POLLEN + 1 **blue** NECTAR: the log says `NECTAR in the lane: automatic boost … (seen by both sensors)`, and `/Lane/FullSpotOwnNectar` goes to 1 as the NECTAR rolls by. Then 4 POLLEN: no boost line. A POLLEN that sets it, or blue NECTAR it never sees, turns it off in `RobotDifferences` until its hue band is fixed |
| 6 | — | **The final Auto list**, with NECTAR yes or no ([PR #997](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/997) puts NECTAR on everywhere) |
| 6 | 19429 | **L-NoCross's NECTAR during volley 2** (PR: a volley before CallNectar calls the NECTAR itself): 5 runs, the human rolls on the light. **Good:** the log's `NECTAR light on, ball 1 counted` right after the 1st shot, and the NECTAR fired boosted (in the volley as `the ball past the count gets the NECTAR boost`, or after it by `LaunchOneAimed`). NECTARs slipping into the volley unboosted: raise `LaunchCards.callNectarAtShot` to 2 or 3 |
| 7 | both | **At-speed give-up and orange flash** (PR: at-speed give-up): Basic Drive, launcher spinning, a gloved hand slowing the right wheel, hold Circle. **Good:** the light flashes orange, the feed starts 0.5 s in, the log has `fire: launcher not at speed after 0.50 s held, feeding anyway`. A normal volley at speed shows no flash. Also hand-check the right wheel with the turret turned 30-150° left: on 7 Dec it stalled there on both robots |

Decided on 7 Dec, so not on the list: no shots from closer than 35 in (they hit the lip); 35 in turned 90° is fine;
the lane-order check and the feeder on a battery were done on 6 Dec; K needs no POLLEN-only Auto offset (its table
is POLLEN's); FLOWER picks work on both robots; FULL works on both robots and is left alone until after States.

## Intake corner deflectors (8 Dec 2026, 20245 first; `cad/intake-corner-deflector/`)

Printed walls for the intake's front corners, in place of the zip-tied plates. Every number about the corner wheels,
the outer plate and the screw holes is an estimate from photos, so the gauges go on first.

- [ ] **Gauges:** print `gauge_right_wedge` and `gauge_left_plain`, lay each at its corner with the lug on the side
      rail's front inner corner, and follow the README's four steps. **Good:** the gaps and hole positions are written
      down and put in `parts.py`'s `ASSUMED` block.
- [ ] **Size:** with both parts on, the robot is inside the 18 in cube and no wider than before at the corners.
- [ ] **Corner wheels:** both spin freely with the parts on; nothing rubs the fender, the strap or the tip.
- [ ] **4 across a wall** (along a wall into the corner), 10 gathers leading with each corner. **Good:** count the
      gathers that take all 4, and those where the corner ball sticks under the wheel; the right (fender) corner should
      beat the left.
- [ ] **4 in line along a wall**, 10 gathers on each side. **Good:** the same counts; no ball wedges between the tip
      and the wall.
- [ ] **Two POLLEN side by side** rolled into the mouth, 10 times. **Good:** no jam on the star wheels, no false full.

## 19429 smoke test on hood K

After hood K is fitted. Stop at the first step that fails.

| # | Step | Good |
|---|---|---|
| 1 | **Check: Hardware** | Every device answers: gate beam, back beam, colour sensors, home switch |
| 2 | **Auto INIT** | The turret sweeps, finds the magnet and turns home, with no "off its mark" warning |
| 3 | **Basic Drive** | It drives, the field-centric forward is right, and a corner reset works |
| 4 | **Intake to full** | It takes in 4 one at a time; the light goes green at the 4th and not before; a wrong NECTAR is spat out |
| 5 | **Shots on K** | PPPP at 35, 40, 46, 53 and 60 in, trim 0, then PPNP at 40 and 53 in. A miss at every range becomes 19429's offset line in `RobotDifferences`; a miss at one range, its own rows |
| 6 | **Turret all the way round** | In AIM with the CELL behind the robot, the turret turns the short way and the volley goes in; across a full turn, no jump at 180° |
| 7 | **Square** | Faces the HIVE, sees two tags, fires on the camera's range |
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
- [ ] **The search:** a pose that is off (drive a while without a reset, or start TeleOp with "start fresh") and
      Square facing away. **Good:** the Match page's shot line reads `NO TAGS`, the robot sweeps
      (`squareSearchSpanDeg` 45, `squareSearchTurn` 0.3) and locks on the first tag it sees, then reads
      `CAM nn`. **Bad** (sweeps past tags): lower `squareSearchTurn`; (gives up the odometry turn too soon or
      too late): `squareSearchAfterS` 0.5.
- [ ] **The shot:** 5 volleys at 35 in with Square. **Good:** each volley waits for `CAM nn` and fires on its own;
      each fire line reads `driver's Square, facing the HIVE`. Then 5 volleys with Circle from the same place, to compare.
- [ ] **With the turret LOCKED:** Square faces the HIVE and does not shoot; the Match page's alert reads
      `SQUARE: AIM TURRET`.
