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
| 5 | 20245 | **Gate beam off the robot** (8 Dec 2026: its emitter sled dragged on the ground). To put it back: print `cad/gate-beam/flush_sled_long` (snaps further out, M4 x 8 side screws where the snaps were; check the channel has 20 mm toward the gate and 52 mm away from the beam's hole) or `flush_sled_screwed` (no side pins: four M3 x 8 down through the floor's holes) or `flush_sled` (nothing below the channel; the LED's dome 0.9 mm above the lane floor: watch that balls still roll to the gate and the waiting ball still breaks the beam), or `shaved_sled` (the same sensor, sled flush, the body 1.6 mm below the channel: check the ground clearance) or, fully flush, `cad/gate-beam/led_sled`, wire a bare 940 nm IR LED in the emitter's place ([README](../cad/gate-beam/README.md#the-flush-emitter-led_sled-a-bare-ir-led-8-dec-2026)), check it sits flush, then Check: Hardware. While it is off, **unplug the receiver too**: an unplugged beam reads clear, never sees a ball, and volleys feed no longer than `withoutGateBeamFeedS`; a receiver left plugged in with no emitter reads broken all the time, and every Auto volley then feeds to its 4 s backstop. Once it is back: **Gate beam, now on** (7 Dec 2026, no bench log). Nothing to remember: a beam that never sees a ball changes nothing but its log (volleys keep the 2.4 / 2.8 s timers). Whenever logs are pulled, a session checks that the beam ended 20245's volleys; if it never saw a ball, try `port="4"` in `robot_20245.xml` |
| 6 | — | **The final Auto list**, with NECTAR yes or no ([PR #997](https://github.com/Mona-Shores-FTC-Robotics/biobuzz/pull/997) puts NECTAR on everywhere) |
| 6 | 19429 | **L-NoCross's NECTAR during volley 2** (PR: a volley before CallNectar calls the NECTAR itself): 5 runs, the human rolls on the light. **Good:** the log's `NECTAR light on, ball 1 counted` right after the 1st shot, and the NECTAR fired boosted (in the volley as `the ball past the count gets the NECTAR boost`, or after it by `LaunchOneAimed`). NECTARs slipping into the volley unboosted: raise `LaunchCards.callNectarAtShot` to 2 or 3 |

Decided on 7 Dec, so not on the list: no shots from closer than 35 in (they hit the lip); 35 in turned 90° is fine;
the lane-order check and the feeder on a battery were done on 6 Dec; K needs no POLLEN-only Auto offset (its table
is POLLEN's); FLOWER picks work on both robots; FULL works on both robots and is left alone until after States.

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
