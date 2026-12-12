# BIOBUZZ — Mona Shores FTC (teams 19429 & 20245)

FTC 2026–27, game **BIOBUZZ**. Two competition robots with identical hardware, plus test rigs,
from one codebase. A fork of the stock `FtcRobotController` v12.0 SDK project.

**The stack is Sloth + Pedro + Ivy + Panels, and nothing else.** Use them the way this file
describes, so every OpMode looks like every other one. Longer reasoning for anything here is in
`TeamCode/README.md`; follow the `→` pointers.

> **About this file.** Claude reads all of it at the start of every session and treats it as
> current and binding. So it holds only rules a session would otherwise get wrong, stated in the
> present tense. No history, no status, no counts: history lives in git and the README, status
> lives in issues. Change a rule here in the same PR that changes it in the code.

## How the code is structured

Paths below are under `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`.

| Piece | Rule |
|---|---|
| `Robot` | Owns every subsystem, in one list. That list is the only registration: it is how a subsystem is initialized, started, updated and stopped. |
| `subsystems/Subsystem` | `initialize()` / `start()` / `update()` / `stop()`. **Nothing moves before PLAY** (G304.H, G403): until `start()`, `update()` writes no servo and no motor power but zero. The one exception is an Autonomous's INIT (R103.B): `RobotOpMode` calls `robot.holdForAutoInit()`, which takes the FLOWER stick in, closes the feed gate, and zeroes the turret where it stands (assumed on its mark; with a home switch and `TurretSubsystem.homeSweep` on, first turns it up to a full turn to find the switch, then across it slowly both ways and zeroes on the average; the sweep is off shared and a robot's `RobotDifferences` line turns it on once its bench check passes) and turns it to its home angle (`aimOffsetDeg`; 0 for one `lockedForward`), and holds all three until PLAY; a TeleOp's INIT, which runs between AUTO and TELEOP, holds nothing, so anything else that leaves the 18 in cube unpowered gets a mechanical stop. `InitMovesNothingTest` enforces it. `update()` is one non-blocking step; `stop()` is final teardown only — a mechanism that pauses needs its own name (`idle()`, `spinDown()`). `health()` is one line for the match log on what it found at init; a motor-only subsystem says "presence unknown", never "present". |
| `opmodes/RobotOpMode` | Owns the loop. OpModes that run the robot extend it and fill in `onInit`/`onLoop`; `LoopContractTest` fails any that set bulk caching or call `Scheduler`/`robot.stop()` themselves. Standalone diagnostics (`ValidateHardware`, `LoopTimeBaseline`) and rigs are the exception. Only match OpModes are `@TeleOp` / `@Autonomous`; every diagnostic, bench and tuner is `@Utility`, so the Driver Station's Utility menu holds them and the TeleOp list holds what a drive team runs. A `@Utility` name starts with its group (`Bench:`, `Check:`, `Drive:`, `Measure:`, `Vision:`), so the menu sorts into groups. |
| `subsystems/DriveSubsystem` | The drivetrain, and the worked example: the OpMode says what it wants (`drive(...)`), `update()` does it. Drives robot-centric if the Pinpoint is missing. Also the Auto Builder's `AutoDrive`: a path or hold hands the loop to Pedro's `Follower` until the next `drive(...)`. |
| `controls/` | `ControlScheme` is the only place an input is chosen: one layout for both teams, mapping each `Action` to an `Input`. The TeleOp asks `controls.held(Action.CHASSIS_AIM)` / `controls.on(Action.X)`, never a raw button. The driver owns every shot (Circle); the driver's R1, held, is the heading lock (`HeadingLock`: the nearest field cardinal held, the left stick snapped to an axis, the right stick's turn ignored). The driver's Square, held, faces the HIVE and shoots (`HiveFace`; mentor, 7 Dec 2026): it drives to no spot; the robot turns so our near CELL sits `TeleOpConfig.squareFaceOffsetDeg` off its forward, where the chassis-mounted Limelight sees two of its tags (the camera's bearing, else a referenced pose's, else a sweep until a tag shows), the left stick still driving and the right stick's turn ignored, and it feeds from where it is only on the camera's two-tag range with the turret AIMing and on the CELL at speed (LOCKED, it only faces); while it is held the Match page's shot line reads CAM and the range, or NO TAGS. With `TeleOpConfig.fruitportControls` on (off shared, 19429's by its `RobotDifferences` line from 10 Dec 2026, read every loop; mentor, 9 Dec 2026) Square is not `HiveFace` but Circle's own press with no firing arc (`CirclePress.Button.SQUARE`): the turret takes the shortest way round to any aim and the robot never turns for it (LOCKED, it turns onto the CELL as Circle does), every other feed gate kept, its Controls page label `Action.SHOOT_ANYWHERE_LABEL` from the next INIT; the printed sheet and `controls.json`, made from the shared values, describe both. The operator's FIRE and the launcher's spin up / idle toggle are bench-only (`ControlScheme.BENCH_ONLY`; in a match the launcher idles at speed by itself); in a match (`MATCH_ONLY`) the operator's Circle is only the fine-trim modifier, never a fire. The turret mode (AIM or LOCKED, what the driver's Circle does) has no match button: the TeleOp starts AIM (`TeleOpConfig.startTurretAiming`; off in Panels before PLAY for a failed turret), and the operator's Triangle, held 0.5 s, toggles it only on the bench (Bench: Launch Test, `ControlScheme.BENCH_ONLY`; mentor, 10 Dec 2026: students held it by accident and lost matches). The operator's Cross, held, is the NECTAR boost (`Action.NECTAR_BOOST`): while held, the launch speed plus what the automatic boost below would add at that range (as if our NECTAR were in the lane; `LauncherSubsystem.nectarBoost(range)`, `nectarBoostTicksPerSecond` its on switch and the boost where the rows give none), plain the moment it is let go, never latched and never chosen by a sensor; an Auto's `LaunchOneAimed` adds the same by its range, as does a `LaunchAllAimed` whose lane holds our NECTAR as it starts, by the lane tracker only, never the full spot's witness (`LaunchCards.boostVolleyWithNectar`, the whole volley at one speed; mentor, 9 Dec 2026: a mixed lane is boosted, its POLLEN going long the price), and nothing else boosts a NECTAR. Apart from NECTAR, every launch speed gets `LauncherSubsystem.sideAimBoostTicksPerSecond` (0 shared, off; 60 on 19429 by its `RobotDifferences` line, 11 Dec 2026) while the turret's aimed angle is more than `sideAimAboveDeg` (40) from forward. Apart from it, the TeleOp's automatic NECTAR boost (`LauncherSubsystem.nectarInLaneBoostTicksPerSecond`, 0 = off; on, the boost is by range from its own rows, `nectarBoostRow1..5`, straight lines between them as the speed table's, that number only where they give none) is added while the lane tracker holds our own NECTAR (`LaneTracker.holdsOwnNectar`), or, with `ColorSensorSubsystem.fullSpotWitnessesNectar` on (20245's), the full spot sensor has seen our NECTAR go by since the lane was last let out (`OwnNectarSeen`; it only adds a NECTAR), decided before a feed and kept through it; the larger of the two applies, never both. With `LauncherSubsystem.nectarBoostDropsAfterLast` on (off shared; a robot's `RobotDifferences` line once its PNPP bench passes), the automatic boost comes off for the rest of a feed once as many NECTAR-deep dips (`nectarDipTicksPerSecond`, the wheels' average under their target) have passed as the tracker counted our NECTAR when the feed started (`NectarBoostDrop`), so the POLLEN behind the last NECTAR go at the plain speed; a deep dip after the drop, or a piece coming in during the feed, puts it back, and the held boost is never dropped. Off, the match log says where it would have dropped. `Input` cannot name Share, Options, the touchpad or PS. `Bindings` underneath labels every binding, and the DS Controls page and the printed cheat sheet (`CheatSheet`, written by `CheatSheetTest` to `TeamCode/build/cheat-sheets/`) are generated from the same layout, as is `TeamCode/cheat-sheets/controls.json` (`ControlsExport`, rewritten by `CheatSheetTest`, which fails while the committed copy is stale; the Visualizer's driver drill reads it), so never document controls anywhere else. `Display`: the DS pages; write the Match page in `onLoop()`, each line from a static helper on the TeleOp, give a subsystem a Robot-page block by overriding `describe()`. `TeamCode/cheat-sheets/match-page.json` (`opmodes/MatchPageExport`, its samples those helpers' own lines) is generated from the Match page and kept current by `CheatSheetTest` like `controls.json`, so the drill's DS panel reads it. |
| `localization/` | CELL sighting → gated position fix (`TagGate`, `CellFix`), field points, start and reset positions, the start check. The filter is Pedro's. See "Localization" below. |
| `hardware/` | Device names, robot identity, active config — see below. |
| `pedro/` | `Constants.java`, `Tuning.java`, `RobotConstants.java` and `robots/` (tuned values, one file per robot) are ours. `pedro/procedures/**` is upstream: never edit it. |
| `autokit/` | The Auto Builder's runtime: the cards a generated Auto calls — commands, paths, the one branching block (`firstOf`: wait for a trigger, at most some time or until a time on the match clock, optionally while a command runs) and the endgame guard. A route choice is `kit.route(option, index, card)` on each card of each alternative leg, so the card list stays flat and the guard plans through the picked leg; a route choice named `AutoOption.PRIORITY` (its first leg the third TIP, its second the park) is no row of its own: it follows the Endgame row, its TIP leg on TIPS FIRST (and on an Auto with no Endgame row) and its park leg on PARK FIRST; one named `AutoOption.NECTAR` (its first leg OFF, its second ON) is no row either and always drives its ON leg; a stop that shoots by the camera or the timer is `kit.shotLimit` and `kit.shotWhen`, never an `if` on the pick. Before each card the guard asks whether it and every card up to the next volley (`AutoRegistry.volley`: LaunchAll), at their planned times (a hold, a wait with a plain command alongside such as `CatchNectar`, at its time limit; a wait beside a volley or a grab has no plan and ends the look-ahead), finish with that volley's last piece out by 30 s (`AutoRegistration.LAUNCH_ALL_LAST_PIECE_S`) and, on the drive team's Endgame row (`AutoOption.ENDGAME`, never drawn or set per robot; on the NoCross pair's INIT menus, while the paired three-TIP Autos, RightUnderHive, LeftUnderHive and Clockwise, R-Solo, R-Solo-Scoop and the Dragatron Autos have none and always run TIPS FIRST) at PARK FIRST, with that volley's last piece out and then the park done by 30 s too, no margin; if so the robot goes and nothing parks or cuts it. If the volley is ahead but the park would not fit after it, the guard parks now, before the trip toward it starts: AUTO PARK (5 pts) counts toward SWARM and decides it whenever a partner misses its LEAVE or a PARK, so a volley never takes the park's time. TIPS FIRST, the default (mentor, 27 Nov 2026), is the volley before the park (an AUTO TIP, 20 pts toward the POLLINATOR RPs); PARK FIRST is the drive team's pick for a qualifier where our park decides SWARM (`doc/drive-coach-checklist.md`). A TIP whose last ball left by 30 s counts as AUTO if it settles by 38 s (mentor, 19 Nov 2026: a TIP settling up to 8 s after AUTO counts), so the guard asks only for the last piece out by 30 s and the park done by 30 s, never for the TIP itself; a sim report counts TIPs "by 38 s". Otherwise it parks when time runs short, cutting a wait or a command, never a path, a grab or a feeding launch. A running grab may ask the guard for more seconds (`grantGrabSeconds`: an Auto's FLOWER push that stalls `FlowerPicker.Retry.retryShortIn` or more short backs off and pushes once more); the guard says yes only while what it planned around the grab still fits, and the card's timeout then waits that much longer. A step's own time limit (a command's timeout, a `firstOf`'s "at most") never cuts a feed once it has started: it guards the wait for spin-up, and the feed runs until the launcher counts the volley's 4th shot (`LaunchCards.launchAllEndAfterShots`) or for `LaunchCards`' set time, whichever is first: `firstLaunchAllFeedS` for an Auto's first volley, `launchAllFeedS` after it, kept thin on purpose for a robot without the throat beam (a robot whose gate beam behind the gate has not yet seen a ball this OpMode feeds no longer than `LaunchCards.withoutGateBeamFeedS`, the first `withoutGateBeamFirstFeedS`, whatever its own set time); the time the lane's jam clear spends backing a stuck piece out (`Launcher.laneJamClearing`) is not counted against it, up to `LaunchCards.jamClearGraceS`. With the throat beam fitted (`BeamBreakSubsystem.throatFitted`), the beam ends the feed (`FeedWatch`): the moment the 4th ball passes it, or once the throat goes quiet (`quietS`) with the lane holding nothing; `LaunchCards.throatBackstopS` is then the set time, and a ball held in the beam is backed out by the feeder and fed again `unjamTries` times, its unjam not counted against the backstop. A throat beam behind the gate instead, under the ball that waits there (`BeamBreakSubsystem.throatBehindGate`, a robot's `RobotDifferences` line beside `throatFitted`), counts nothing: the feed keeps its shot counter and set time, and also ends once that beam has stayed clear `gateClearEmptyS` with the lane empty (`FeedWatch.stepBehindGate`), empty there being no piece at the entrance sensor for `entranceToGateS`, never the lane count (`Robot.laneHolds`); a counted last shot that comes with that beam clear less than `countedEndClearS` is early and the feed goes on until the beam has been clear `gateClearEmptyS`, so a miscounted shot never leaves a ball behind; a ball that reaches that beam late (blocked again after `lateBallGapS` clear, a shot already out) gets `lateBallGraceS` before the set time ends the feed, up to `lateBallMaxS` past it; a beam that has not yet seen a ball this OpMode ends nothing; a ball waiting in it is never held or jammed. One jam has one handler: a jam in the lane (none coming, the lane holding, the throat clear) is `FeedJamClear`'s, which counts a launch (`launcher.launched()`) as movement and stands down while a ball is held in the throat beam. A path card ends at Pedro's path end with the robot still rolling, and the kit never adds a settle; a path that only turns (under `AutoKit.TURN_ONLY_LENGTH_IN`, a turn in place) ends on its heading instead, within `TURN_DONE_DEG` or after `TURN_WAIT_MAX_S`, since Pedro ends it at once. A grab refused before it starts brings back what its approach lowered (`GrabRoutine.refused`). A path card right before a command card runs that command's `AutoRegistry.Approach` while it drives: the FLOWER pick's lowers the stick over the last stretch; a GARDEN gather never lowers it and has no approach (mentor, 9 Dec 2026: no stick, ever): `GardenGather` is the TeleOp button's gather run to the end, one way in, facing the audience wall: a press onto the side wall level with the robot (the button's at most `start.maxBackIn` back from the corner, strafed at `start.pressPower` and done the moment it stops at the wall, an Auto's a path), a slide down it into the corner with the intake running while the corner wheels (`CornerWheelSubsystem`, on both robots) rake, a dwell (an Auto's ignores a full lane, as its FLOWER pick does: intake and corner wheels past it, the dwell never ended by it, `GardenGather.dwell.autoIgnoresFull`), on the button a sweep along the audience wall away from the side wall with the intake on (an Auto's only with `sweep.inAuto`, off: R-RightUnderHive draws its own), and a back out; its settings are five groups, one per step (`start`, `driveIn`, `dwell`, `sweep`, `back`). `CornerGather` is the same gather with the same settings at the scoring-table corner on our half (`GardenFieldPoints.CORNERS`: facing the alliance wall, sliding along the scoring-table wall into the corner), never a sweep, for the POLLEN a partner left there (R-Dragatrons; mentor, 10 Dec 2026). `LaunchAll`'s approach opens the gate near the end once aimed and at speed, so the card only finishes the feed; `LaunchAllAimed`'s only turns the turret onto the CELL over the drive's last stretch (`AimedVolley.approach`), and opens no gate before its card. A path card right before a CELL check runs its volley's approach through the check (`AutoKit.CheckApproach`, a check on a state trigger such as `CellUp`): the launcher spins up for the path's end, the gate opens on the approach only while the trigger reads true, and a gate so opened takes the check's trigger row. An approach whose command then does not run is cancelled. Without an early gate, a launch waits for `PathEndSettle` (aimed and slowing, not still), and a grab waits for its own lighter hand-over speed (`GrabRoutine`). So never add a stick card or an early-fire card to an Auto, or a settle to the kit. A volley drawn right before `CallNectar`, no card between (`AutoRegistry.nectarCall`, `volleyCallsNectar`), calls the NECTAR itself: the light at its Nth counted ball, or as its feed ends (`LaunchCards.callNectarAtShot`, 0 off), and on a robot with the gate beam behind the gate, a ball fed past its count gets the NECTAR boost (`LaunchCards.boostPastCount`; mentor, 7 Dec 2026: TIP 2 as early as possible, a miscounted POLLEN going over the price). With `LaunchCards.holdFeedForNectarS` above 0 (off shared; mentor, 9 Dec 2026) such a volley keeps its gate open where its own feed ends, the launcher at the NECTAR boost, until our NECTAR has come through (`nectarHoldQuietS` after it was last seen) or that long after the light with none seen, so the roll goes out in the volley's own feed; the hold card drawn after it stays as the fallback. With `LaunchCards.pollenGateClearEmptyS` above 0 (off shared; mentor, 9 Dec 2026) an Auto volley with none of our NECTAR in it (none in the lane as it starts, none taken in while it feeds) ends on the gate beam after that shorter clear time, and one with our NECTAR keeps `gateClearEmptyS`. Every volley after an Auto's first sits behind a CELL check, drawn in the Visualizer as a Wait for CELL up whose Otherwise parks (or, inside an Otherwise that goes on, skips the steps below), then Launch all, so no volley goes at a CELL not seen up. One exception (mentor, 10 Dec 2026): a volley at the CELL a check already saw up, with only our own smaller volley at it since, needs no second check (R-Dragatrons' super FLOWER pick at LEFT after its GARDEN load, beside a partner that left us its preloads and fires at neither CELL); the guard still asks for it as it starts `LaunchAll`'s approach opens the gate near the end once aimed and at speed, so the card only finishes the feed; `LaunchAllAimed`'s only turns the turret onto the CELL over the drive's last stretch (`AimedVolley.approach`), and opens no gate before its card. A path card right before a CELL check runs its volley's approach through the check (`AutoKit.CheckApproach`, a check on a state trigger such as `CellUp`): the launcher spins up for the path's end, the gate opens on the approach only while the trigger reads true, and a gate so opened takes the check's trigger row. An approach whose command then does not run is cancelled. Without an early gate, a launch waits for `PathEndSettle` (aimed and slowing, not still), and a grab waits for its own lighter hand-over speed (`GrabRoutine`). So never add a stick card or an early-fire card to an Auto, or a settle to the kit. A volley drawn right before `CallNectar`, no card between (`AutoRegistry.nectarCall`, `volleyCallsNectar`), calls the NECTAR itself: the light at its Nth counted ball, or as its feed ends (`LaunchCards.callNectarAtShot`, 0 off), and on a robot with the gate beam behind the gate, a ball fed past its count gets the NECTAR boost (`LaunchCards.boostPastCount`; mentor, 7 Dec 2026: TIP 2 as early as possible, a miscounted POLLEN going over the price). With `LaunchCards.holdFeedForNectarS` above 0 (off shared; mentor, 9 Dec 2026) such a volley keeps its gate open where its own feed ends, the launcher at the NECTAR boost, until our NECTAR has come through (`nectarHoldQuietS` after it was last seen) or that long after the light with none seen, so the roll goes out in the volley's own feed; the hold card drawn after it stays as the fallback. With `LaunchCards.pollenGateClearEmptyS` above 0 (off shared; mentor, 9 Dec 2026) an Auto volley with none of our NECTAR in it (none in the lane as it starts, none taken in while it feeds) ends on the gate beam after that shorter clear time, and one with our NECTAR keeps `gateClearEmptyS`. Every volley after an Auto's first sits behind a CELL check, drawn in the Visualizer as a Wait for CELL up whose Otherwise parks (or, inside an Otherwise that goes on, skips the steps below), then Launch all, so no volley goes at a CELL not seen up. The check is `CellUp` where the camera faces the HIVE; where the robot faces away from it (a NECTAR catch spot, facing the LOADING ZONE), it is `CellLastSeenUp`, on the last sighting: the CELL last seen up and not seen tipping since (no TRANSITION, the other CELL not seen up), UNSEEN keeping it, the match-start assumption no sighting (mentor, 29 Nov 2026: we saw it up when we got there). A wait for a TIP, which must see the CELL change, is made facing the HIVE, before any turn away (Clockwise's R2 and L2). The guard counts that check as its volley, whether or not it spins up while it waits, as if the CELL were up at once; a volley deeper in a block, or behind a check that has waited, asks for itself as it starts and does not fire if the park would not fit after it. Depends only on Ivy and Pedro, never on `Robot` or the SDK. |
| `opmodes/auto/` | `BuiltAuto` runs a generated Auto; each Auto is a five-line `*OpMode extends BuiltAuto`, which passes the generated `OPTIONS`: what the drive team may change in INIT, as one menu on gamepad 1's D-pad (`InitOptions`: up and down select a row, left and right change it). The rows are the Auto's own, then, on the NoCross pair, the Endgame row (`AutoOption.withEndgame`: TIPS FIRST, the default, or PARK FIRST); the paired three-TIP Autos (RightUnderHive, LeftUnderHive, Clockwise) R-Solo (mentor, 7 Dec 2026) and R-Solo-Scoop (R-Solo's start and first stops, the super FLOWER pick for TIP 2, the GARDEN, then a camera look at RIGHT from `GARDEN_LOOK`, where it sees one of RIGHT's tags with RIGHT up and no HIVE tag with it down: a tag in view, the GARDEN load there and a scoop of TIP 1's spill along the audience wall with a last volley; none in view (`CameraBlind`), the GARDEN load back to LEFT; on the Driver Station beside R-Solo to try, and run without the endgame guard by its OpMode's `guarded()`, the Driver Station saying so in INIT; mentor, 9 Dec 2026) and the Dragatron Autos have none and always run TIPS FIRST, their OpMode passing `BuiltAuto.Endgame.TIPS_FIRST_ONLY` (`AutoOption.tipsFirstOnly`, `EndgameRowTest`). L-DragatronWallFlower runs without the endgame guard by its OpMode's `guarded()`, as R-Solo-Scoop does, but as its match plan (`piecesFirst()`; mentor, 12 Dec 2026: for playoffs, pieces in before the park, no ranking point riding on it): only its drawn parks park it, and the Driver Station says PIECES FIRST as plain status, never the practice fault. The Auto's own rows: the PARK spot; the second the Auto's wait for the partner's TIP gives up (the DS shows that one number, "waiting for TIP 1 until 9 s", naming the TIP the drawing says the wait is for, and the drive team asks a partner only "do you shoot your preloads right at the start?" and, for L-NoCross's `if no TIP 1`, "if your preloads miss, do you shoot at that CELL again?"); and an Auto's route choices (Clockwise: the pickup; L-NoCross: `if no TIP 1`, CROSS AND FIX IT or WAIT FOR PARTNER FIX when TIP 1 does not come; R-NoCross: `if no TIP 2`, WAIT FOR PARTNER or CROSS AND FIX IT when TIP 2 does not come). Both robots always do NECTAR (mentor, 7 Dec 2026): there is no NECTAR row, every Auto takes the human player's NECTAR as drawn (CallNectar, CatchNectar, LaunchOneAimed), and every OpMode keeps our own NECTAR and rejects only the other alliance's (`ColorSensorSubsystem.keepsOwnNectar()`; `rejectAllNectar`, off shared, is the one switch that spits out both, for a robot locked out of NECTAR, on its `RobotDifferences` line). A drawn NECTAR route choice (R-Solo's) always drives its ON leg, so its OFF leg is dead drawing until the Visualizer removes it. One time, the choices and, where it is, the Endgame row are the whole menu: no Auto or draft uses a shot trigger (camera or timer), further times or a partner line, though the kit still has them. All drawn in the Visualizer, never a hand-written flag. The Clockwise pair is retired: frozen and `@Disabled`, off the Driver Station (mentor, 4 Dec 2026). A paired Auto (`R-Clockwise` with `L-Clockwise`, `R-LeftUnderHive` with `L-LeftUnderHive`, `R-RightUnderHive` with `L-RightUnderHive`, `R-DragatronsWithPartner` with `L-DragatronWallFlower` or `L-DragatronsScoop`, mentor, 10 Dec 2026) runs only beside its other half. `AutoRegistration` is the only list of command and trigger names an Auto may use; a name whose mechanism does not exist yet is an explicit placeholder in `PLACEHOLDERS`, never a silent stub (today one: `PickNectar`, our NECTAR by the LOADING ZONE, which only the simulator runs). `opmodes/auto/generated/**` is written by the Auto Builder's export: never edit it, change the `.pp` and export again. |
| `util/` | Shared helpers: `LoopTimer`, `FieldView`, `AccelLimiter`, `Alliance`, `WelfordVariance`. Reuse before writing another. |

**Adding a mechanism:** copy `subsystems/ExampleSubsystem`, add a `public final` field on `Robot`,
build it in the constructor, add it to the list. If `Subsystem` doesn't fit your mechanism, change
the interface in your PR — don't work around it.

## Hardware names and robot configs

Three layers, each written in exactly one place:

| Layer | Question | Lives in | Differs per robot? |
|---|---|---|---|
| Name | What does the code call it? (`frontLeft`) | `hardware/DeviceNames` | No |
| Port | Where is it plugged in? | `TeamCode/src/main/res/xml/robot_<name>.xml` | Yes — the only place wiring is written |
| Identity | Which robot is this, and what should it have? | `hardware/RobotIdentity` (config name → device list) | One line per robot |

- **A device name appears only in `DeviceNames`.** Never a string literal, never a field on an
  `@Configurable` object. A name is identity, not tuning.
- **Java never knows a port.** Two robots wired differently differ only in their XML.
- **Adding a device:** the `DeviceNames` constant, the device list of every robot that has it
  (`COMPETITION_ROBOT` covers both), and the element in each of those robots' XML — same PR.
- **Adding a robot or rig:** a `robot_<name>.xml` plus a `RobotIdentity` line. A rig with
  different hardware also gets its own device list (`LAUNCHER_BENCH` is the example).
- **Per-robot numbers key off `ActiveConfig.requireIdentity()`** — never the Wi-Fi name, hub
  serial, or a fallback default. An unknown config fails loudly. Pedro's values are
  `pedro/robots/Robot<team>.java`; every other value is the subsystem's one `@Configurable` field,
  shared by both robots, and a robot that was seen to differ gets one line in `RobotDifferences`
  (the reason, the date, the assignment), never a second field or an `if` on the robot. A
  difference in behaviour is a `public static boolean` switch on the subsystem, flipped there.
- **Look up hardware in the subsystem constructor, and never swallow a missing device.** No
  catch-and-return-null helpers. An optional device is an explicit, named decision: a part bought and
  not yet fitted (the beam breaks) is in `DeviceNames.BEAM_BREAKS`, a robot's `RobotIdentity.optional`,
  so its XML may leave it out, and its subsystem asks for it only once a `RobotDifferences` line turns
  its switch on (`BeamBreakSubsystem.throatFitted`, `laneFitted`), then fails loudly if the XML lacks it.
  A digital input is `Kind.DIGITAL` and `<DigitalDevice>`, asked for as `DigitalChannel`.
- A launch is counted by `robot.launcher.launched()`: the throat beam's balls when it is fitted past the gate
  (`beams.countingThroat()`), else the wheels' dip count, a beam behind the gate included. Anything that ends on, or subtracts, a launch reads that; `launcher.shots()` is the dip
  detector's own measurement (dip depth for the speed table, PIDF timing). With the lane beam fitted,
  `colorSensor.full()` needs the entrance colour sensor and the beam to agree. With
  `ColorSensorSubsystem.fullSpotCallsFull` on (a robot's `RobotDifferences` line, 19429's from 1 Dec 2026; 20245's from 8 Dec 2026, where the back beam calls full and it is only `nectarAwareFull`'s 1-NECTAR witness, `ColorSensorSubsystem.fullSpotRole()`), the second
  colour sensor over the 4th ball's resting place, the full spot (`DeviceNames.LANE_COLOR_SENSOR`, an optional device) calls full in the entrance
  sensor's place (with `ColorSensorSubsystem.fullSpotOrEntranceFull` on, either sensor's held
  piece is full; with `fullHoldsUntilFeed` on (both robots; 20245's from 7 Dec 2026), a full lane stays full until the feed gate opens, an eject, or neither
  sensor has seen a piece for `fullReleaseEmptyS`); the entrance sensor keeps colours, the lane count and the reject, and its own full is logged beside
  the full spot's (`/Lane/EntranceFull`, `/Lane/FullSpotFull`). The full spot also judges each piece's colour as the reject would, log
  only (`/Lane/FullSpotWouldReject`): nothing acts on it until a bench with NECTAR at the full spot shows it separates them. With `ColorSensorSubsystem.intakeBackCallsFull` on (a robot's `RobotDifferences` line; both robots from 6 Dec 2026),
  the intake's back beam, where the 4th ball rests, calls full: blocked `intakeBackFullHoldS` (a passing ball is shorter); the
  colour sensors keep colours, count and reject, and with `colourBacksUpBeam` on (19429's) their own full backs the beam up. With `ColorSensorSubsystem.nectarAwareFull` on (20245's, 8 Dec 2026; `NectarAwareFull`), NECTAR in the tracker's slots makes the back beam's full need a 4th piece seen too (the tracker counting 4; with 2 NECTAR the front beam held `nectarFrontHoldS`; with exactly 1 NECTAR, where the full spot is read, it held on a ball `nectarFullSpotHoldS`, the tracker counting a second piece, since a lone NECTAR is the ball it sees; never the front beam's own count, which counts too many): three pieces with NECTAR already reach the back beam; POLLEN only, the back beam alone.
  A 5th by the intake beams (back full and the front held `fifthFrontHoldS`, `FifthByBeams`) is logged only
  (`/Lane/FifthBeams`, `/Lane/FifthBeamsWouldOut`): nothing in a match backs it out until a log checked against video says so; Bench: Lane Full does (`LaneFullBench.backOutFifth`), to try it. With
  `BeamBreakSubsystem.latchGateBall` on (19429's), the gate beam behind the gate latches a ball held `latchGateBallAfterS`
  until the gate opens, an eject runs or it reads clear `latchGateBallEscapeS` (each latch and release in the match log), so a
  misaligned beam's dropouts never call a shut lane empty; with `ColorSensorSubsystem.fullNeedsGateBall` on (19429's) the back
  beam's quick full needs that latch, else it holds `intakeBackFullNoGateS`.
- The lane tracker (`LaneTracker`) loses a piece per counted launch, and that count runs under, so its count is also
  emptied when the gate beam calls the lane empty after a feed or an eject (`ColorSensorSubsystem.emptyResetsLane`, on;
  the same moment `EmptyLight` turns the light white). Without it the next load queues behind ghost pieces. Trust the
  tracker for how many of our NECTAR the lane holds, never for which slot a piece is in.
- We launch only our own alliance's NECTAR. `NectarReject` treats an uncertain piece as wrong, and
  while `colorSensor.wrongNectarMayBeIn()` the feed gate stays shut to every feed (TeleOp and Auto)
  until the piece is seen leaving outward or an eject runs; never add a feed path around the gate.
- A continuous-rotation servo is `Kind.CR_SERVO` and `<ContinuousRotationServo>`, asked for as
  `CRServo`; it shares the servo ports. The turret's encoder has no device of its own: it is read
  through the encoder socket of `TurretSubsystem.encoderHostName()`, the intake's, or with
  `TurretSubsystem.encoderOnDriveMotor` (a robot's `RobotDifferences` line, the day it is rewired)
  the back-right drive wheel's, whose own encoder is only logged. Nothing sets that motor's run
  mode to one that uses its encoder, and only turret code may reset that count. A mechanism's speed
  decides anything only with its own encoder in its socket: the intake's (`IntakeSubsystem.ownEncoder()`,
  off while the turret's is there) and the feeder's (`FeederSubsystem.encoderFitted`). The turret's servo is
  continuous and the turret has no stops: `TurretSubsystem` closes the loop on that count, a turret
  angle is a direction (wrap a difference from `angleDegrees()`), and an aim at a point on the
  field passes the target's rate with it (`aim(deg, rateDps)`), which is how the turret cancels the
  robot's turning. It fires only inside its firing arc (`TurretArc`; `arcLeftDeg`/`arcRightDeg`, a
  robot that differs in `RobotDifferences`), centred on the operator's aim trim, which is where the
  robot's real forward reads on a turret zeroed off its mark: an aim behind it is held at the arc's
  edge, the turret never turns through the robot's back, and no fire button feeds while the turret
  or its aim is outside it, unless the robot's `TeleOpConfig.enforceFiringArc` is off (a
  `RobotDifferences` line): then the TeleOp feeds and the driver makes the call. Both robots' limits are 180 each side,
  the shared value, so neither has an arc: the turret takes the shortest way round to any aim, and an Auto may fire with
  the CELL behind the robot (a robot that needs an arc again gets a `RobotDifferences` line). The TeleOp may keep a
  firing arc of its own (`TeleOpConfig.teleOpArcDeg()`, either side of the aim trim: `fruitportArcDeg`, 85 shared and 65 on 19429 by its `RobotDifferences` line, near the Fruitport
  Qualifier's 90, with `fruitportControls` on; else the turret's own): it sets it on the turret every loop
  (`TurretSubsystem.teleOpArc`), the turret holds at its edge and the TeleOp's arc gates and arc turn use it, and
  Square shooting anywhere lifts it for its press; an Auto never sets it, so an Auto keeps the turret's 180. With
  `TeleOpConfig.turretTracksPastArc` on (off shared, 19429's by its `RobotDifferences` line; only with a TeleOp arc) the turret
  is not held to the TeleOp's arc: it tracks the CELL all the way round, and the arc only gates the feed and turns the robot
  (`CirclePress.holdArcDeg`). With
  `TeleOpConfig.circleTurnsIntoArc` on, the driver's Circle in AIM never needs either: with the aim
  behind the arc the robot turns just far enough to bring it `arcTurnMarginDegNow()` inside (`ArcTurn`; with
  `fruitportControls` on the margin is `fruitportArcMarginDeg`, 5, so Circle turns the CELL to 80, 60 on 19429), and the feed waits for that on every robot, at most
  `TeleOpConfig.arcTurnGiveUpS` with the aim outside the arc (mentor, 9 Dec 2026: a robot that cannot turn still shoots): then
  the press's arc is lifted, as Square shooting anywhere does, and the turret goes the rest of the way. Once a press's arc turn has turned the robot, the R1 heading lock turns it no more until Circle is let go (`ArcTurn.headingLockTurn`; 10 Dec 2026: the lock turned it back and the two fought). The robot's indicator light then stays out of normal driving: one solid orange
  pulse (`IndicatorSubsystem.ARC_TURN_PULSE_MS`) as the turn starts, over a full lane's green, and an
  orange flash, over everything, only while a fire is held outside the arc with nothing turning it in
  (`ArcLight`, `IndicatorSubsystem.choose`); with it off the light is steady orange outside the arc as well. On a robot with the
  gate beam (`BeamBreakSubsystem.throatBehindGate`) the light is white once a feed or an eject has emptied the lane
  (`EmptyLight`: `Robot.laneEmptyByBeam`, the beam clear `gateClearEmptyS` and no piece at the entrance sensor for
  `entranceToGateS`, while the gate is open or up to `IndicatorSubsystem.emptyArmAfterFeedS` after; never the lane count,
  which is slow and misses pieces, and never the gate beam alone with the gate shut), and stays white until any beam (the
  intake's front or back, the gate) or the entrance sensor sees a piece; off with some pieces in, green when full; white is the
  lowest signal, under every other. A fire held with the launcher spinning but not at speed, the feeder not yet running, flashes orange, as the arc's flash does, under the arc's
  flash and pulse and over the rest, and the at-speed gate gives up after `TeleOpConfig.atSpeedGiveUpS` (`SpeedGiveUp`;
  mentor, 8 Dec 2026: a stalled flywheel never leaves Circle doing nothing); a press that spun the launcher up from idle
  still waits for speed. Speed gates only a feed's start, so once the feeder runs neither the give-up's clock nor the
  light counts a volley's dips (mentor, 9 Dec 2026). The light never stops the intake or moves the gate. Nothing signals on the gamepad's
  light, which nobody watches. An Auto always enforces the arc.
  → README § "The turret: a servo on a servo port, an encoder on a motor's encoder socket"
- XML: no `name` attribute on `<Robot>` (the filename is the identity). For I2C, `bus` is what
  the SDK reads; keep `port` equal to it.
- The Limelight is an `<EthernetDevice>` directly under `<Robot>` (`Kind.ETHERNET`, checked by
  `ipAddress`, no port). The SDK builds it from the XML whether or not a camera is plugged in, so
  "in the hardware map" never means "connected": check `robot.vision.isConnected()`.
- `RobotConfigXmlTest` enforces all of this in CI. On a robot: Activate the config once per hub,
  then run **Check: Hardware**.
  → README § "Robot configuration"

## The libraries

**Pedro** (`com.pedropathing` 3.x, tuning via AutoTune). All drivetrain and localizer
construction goes through `Constants.createDrivetrain/createLocalizer/createAlgorithm/create`.
Tuner output is pasted into **that robot's** file, `pedro/robots/Robot<team>.java` — the active
config picks which runs. Values are measured, never guessed.
`createAlgorithm()` throws until the Foresight Tuner has run, so an OpMode that must work on an
untuned robot uses the drivetrain and localizer directly (`BasicDriveTeleOp` is the pattern).
→ README § "The `pedro` package"

**Ivy** (commands). The `Scheduler` is always on, in TeleOp and Autonomous: every subsystem
updates through `periodic()`, and behaviour beyond that is commands. Each loop runs clear bulk
cache → `onLoop()` → `Scheduler.execute()`, so inputs reach hardware in the same loop. No default
commands (not in Ivy 1.1.1). Subsystems share state through read-only accessors, never statics —
the single exception is `controls/Handoff`, which carries alliance, pose, the turret's zero (and how the
battery held up under load, for the next INIT's warning, `opmodes/BatterySag`) from one OpMode to the next and is written and read only by `RobotOpMode`: the Auto's final record, and
the latest loop's state every loop, so a crashed Auto or a restarted TeleOp resumes where the robot
is. Triangle (Y) held 1 s in INIT discards a handoff ("start fresh"): pose, alliance and turret zero
go, as if nothing ran before. The turret zeroes itself: an Autonomous zeroes it at INIT (assumed on its mark; INIT again zeroes
again, PLAY keeps it, and the TeleOp after it takes it), a TeleOp takes a carried zero, and otherwise the
turret is assumed at home and zeroes at PLAY (`TurretZeroPolicy`); there is no zero button. A turret
with a home switch (`TurretSubsystem.homeSwitch`, a magnetic switch; an optional device, `DeviceNames.TURRET_HOME_SWITCH`,
declared in a robot's XML and turned on by its `RobotDifferences` line, as the beam breaks are) re-zeroes on every full pass of its magnet
across the switch, INIT included (reading it moves nothing): to a sliding average of the
last passes each way (`TurretMarkAverage`), which an Auto's sweep seeds, so one pass refines a measured zero and never
replaces it, while a pass `homeSwitchSlipDeg` or more off is a slip and starts over from it; and INIT warns when the
switch sees the turret off the mark it is counted from. Only an Autonomous's INIT sweeps the turret to find the magnet
(R103.B, mentor, 21 Nov 2026); a TeleOp's INIT never moves it.
`RobotOpMode` logs an uncaught exception to the match log and rethrows it; it never swallows one.

**Localization.** The Pinpoint carries the pose, through Pedro's `FusionLocalizer`. The camera
sets it and may correct it, only through `localization/`: every frame passes `TagGate` (height,
range, outlier, tag count, field bounds) before `CellFix` uses it. Gated tags on both HIVEs give
the whole pose (each tag's field position is known, since a TIP turns the row about its own line),
which seeds an unreferenced pose; the fit has no heading under `minFitLeverIn`, so tags on one CELL
never give one (measured: ±12° from two tags). Once the pose is referenced the camera gives position
only, with the Pinpoint's heading: `relocalizeFromCamera()` moves x and y and keeps the heading,
up to `maxRelocalizeJumpIn`. A bigger correction means the pose is lost: with the robot still and
a fit from both HIVEs it resets the whole pose, heading too, as the seed does; otherwise it is refused.
Stationary fixes (`stillFixes`) go into the filter (on: an Auto's pose
was 2 in off by the GARDEN without them), but never while the feed gate is open: one that passes during a
volley is held and applied as the volley ends, or dropped if the robot moved since its frames (`VolleyFixHold`,
`holdFixesWhileFeeding`), so no fix moves the robot or the turret's aim under a volley; continuous fixes (`continuousFixes`, frames taken while
moving, with their own `continuousFixVarianceScale`) stay off until a run on the robot shows they help:
`FusionShadow` takes them beside the real pose in every run and the match log's "fusion shadow" lines
score it at each stop, so that evidence comes from ordinary runs. The reset spots (`ResetPositions`, NaN until measured) are
fixed, measured poses, the left and right corners of each alliance's wall, chosen by the button the
driver holds, never "the nearest corner". Relocalizing never moves the driver's field-centric
forward; a corner reset is the gyro reset too, setting it to the alliance's driver forward as PLAY
does (D-pad up still sets it to the robot's facing, anywhere). Read the pose from `robot.drive`, never from the
Pinpoint or the Limelight directly. Anything that drives or aims from field coordinates checks
`robot.drive.poseReferenced()` first and degrades without it; driving itself never needs it.
`HiveFieldPoints` is the field CAD's rocker model (axle on the centre line, one row radius),
checked against the field once; `FlowerFieldPoints` is the official field model's four FLOWER
centres; `StartPositions`, `FieldFrame` and `LocalizationTuning` hold
measured field facts — NaN or empty until measured, never guessed. Every `…_START` team spot in
`TeamCode/autos/spots.json` (the Visualizer's start buttons) is a start: `StartPositions` builds its
list from the generated `localization/generated/TeamSpots.java`, `RIGHT_START` and `LEFT_START`
being the measured ones, so a start is made or moved in the Visualizer, never in Java. A spot several Autos share is a team
spot (`TeamCode/autos/README.md` lists them, side first: `RIGHT_START`, `RIGHT_PARK`); an Auto may also
have spots of its own, made in the Visualizer (mentor, 17 Nov 2026). An Auto launches from its start or
from a named spot, a team spot or its own, in one of two ways (mentor, 28 Nov 2026: the turret works out to
about 90 degrees either side). **Locked** (`LaunchAll`, `LaunchOne`): a spot fit to launch from
(`AutoLaunchSpots.launchSpotProblem`: the turret, locked, aimed at the CELL at its end within 0.3 degrees, the
frame inside the field and short of the centre line; the Visualizer aims a spot a Launch all fires from as it
is made or moved). **Turret-aimed** (`LaunchAllAimed`, `LaunchOneAimed`; `AimedVolley`, the TeleOp's
`TurretAimer`, at the near CELL only): any named spot whose heading keeps that CELL inside the firing arc
(`TurretArc`) by 5 degrees, the frame inside the field and short of the centre line
(`AutoLaunchSpots.aimedShotProblem`). `PickFlowerLaunch`, the super FLOWER pick (`SuperFlowerPick` running `FlowerVolley`; mentor, 9 Dec 2026), fires only from `SCORING_FLOWER_STAGING`: the pick stays against the FLOWER while the turret fires the load and the FLOWER's four stream in behind it, eight in one feed, then backs out; a volley to the guard, its feed holding time limits as `LaunchAll`'s; a staying pick's intake obeys the full lane, as the TeleOp's does, where an Auto's plain pick takes in past it (`FlowerPicker.autoIgnoresFull`). Never from one of the old Square spots (`LaunchSpots`, kept as field
facts, no longer driven to); `AutoVolleySpotsTest` fails an Auto that launches anywhere else. An aimed shot keeps two safeguards:
with no referenced pose it does not fire, and a turret locked forward or that dropped its hold fires from home
only where home points at the CELL within 3 degrees (a spot that also aims a locked turret); anywhere else the
robot keeps its load, never a shot from home at a heading nobody aimed. `LaunchAllAimed` right after a park card
(no drive since) is the volley after a park: fired from a `…_PARK` spot, behind a CELL check, so the guard
adds no park after it (`AutoRegistry.parkedVolley`), but its last piece is out by 30 s or it does not fire and
the robot stays parked. Drawn anywhere else it is an ordinary aimed volley the guard parks after, exported as
`kit.commandAwayFromPark` (L-RightUnderHive's preloads from its NECTAR turn; mentor, 28 Nov 2026). `LaunchOneAimed` is one piece, ended at its counted shot: L-RightUnderHive's two human NECTARs,
fired at LEFT from `NECTAR_LEFT_CATCH` and at RIGHT from `NECTAR_RIGHT_CATCH` (R-Clockwise's and L-NoCross's from `NECTAR_LEFT_CATCH` too, R-LeftUnderHive's NECTAR 1 from its own `R_NECTAR_LEFT_CATCH_OUT`, 3 in toward the wall, clear of a partner hiding under the HIVE, L-Clockwise's from `NECTAR_RIGHT_CATCH`), the robot's intake turned to the LOADING ZONE
and its light calling the roll (`CallNectar`). Those two team spots are where an Auto receives the human player's NECTAR, so
the human player practises two targets in every Auto, R-Solo's included (mentor, 28 Nov 2026: one target beats a
hair of simulated TIPs); they are not `…_AUTO_…` launch spots, whose heading aims a locked turret. Every volley
after an Auto's first still sits behind a CELL check, locked or aimed. The team's launch spots are `AutoLaunchSpots.all()` (every team
spot named `…_AUTO_…`); `AutoLaunchSpots.Spot` names the five placed by hand, `LEFT_AUTO_HIVE`,
`LEFT_AUTO_OFFSET`, their RIGHT twins, and `RIGHT_AUTO_FIX_TIP` for a left-start Auto that crossed to
tip RIGHT itself, and `AutoLaunchSpotsTest` checks every one and the five's own placement. HIVE and OFFSET at
one end hold two of our robots together; which a volley uses is the Auto's to work out. A
left-start Auto moves up to `LEFT_AUTO_HIVE` for its first volley; a right-start Auto fires its preloads either turret-aimed
from `RIGHT_START` (`LaunchAllAimed`: R-Solo, R-NoCross, R-LeftUnderHive; mentor, 10 Dec 2026) or locked from `RIGHT_AUTO_HIVE`, moving up
while it spins up (mentor, 19 Nov 2026: locked from `RIGHT_START` they went long). An Autonomous declares its start by
overriding `startPosition()`; `RobotOpMode` sets the pose and runs the start check. A TeleOp with
no handoff declares its alliance's start too (`StartPositions.forAlliance`), so a test drive starts
from a known pose with the right field-centric forward; after an Auto it keeps the Auto's pose. The drive team
places by the marks (wall and seam, the manual's tile names), and the marks win: the start check
never tells anyone to move the robot by the camera. It warns only past `startMarginIn` (a real
mistake), and logs the camera's gap at PLAY as a calibration sample.

**Autos from the Visualizer.** A generated Auto lives in `opmodes/auto/generated/`, and its `.pp`
source is committed in `TeamCode/autos/` in the same PR, under the name its `SOURCE` constant
gives. The `.pp` is the source: change the Auto in the Visualizer and export again, never edit the
generated Java by hand. `AutoSourcesTest` fails a generated class whose `.pp` is missing.
`TeamCode/autos/spots.json` is the team's shared spots, written only by the Visualizer, with its
Java twin `localization/generated/TeamSpots.java` and every Auto that uses a changed spot,
re-exported, in the same commit (*Save team spots*, or a save of an Auto that moved one); never
edit either by hand. `TeamSpotsTest` fails while the two differ. Java that needs a team spot's
pose reads it from `TeamSpots`, never a copy of its own.
→ `TeamCode/autos/README.md`

**The simulator** is test code only (`src/test/.../logging/`: `AutoSim`, `FieldSim`, `SimRunTest`), and
it runs the current checkout's generated Autos as they are. `tools/simulate-auto/simulate_auto.py`
runs a saved local candidate with a selected partner or its curated study, without a push or CI;
its request, results and AdvantageScope logs are under `TeamCode/build/local-sim/`. It knows one robot, the real one, in four variants
(`RobotDesign.real`: turret or locked forward, POLLEN + NECTAR or POLLEN only), on the shared values unless a request
names `"robot"` (`"19429"` or `"20245"`: that robot's `RobotDifferences` lines, for both robots of a pair); the `"19429"` and
`"20245"` designs are it with each robot's measured transfer (feed rhythm, shots in), and a request's `"design"`, ours or a
partner's, may name either; a number master
states (frame, FLOWER stick, feed, launcher setpoint and speed table, GARDEN gather) is read from master's code, never copied, and the rest is a
placeholder until a match log measures it; its launcher is hood K (`FieldSim.HoodK`: each piece from over the turret axis at a pitch and
exit speed fitted so master's table plus robot offset, and for NECTAR the boost, score mid-window at the five measured ranges,
`HoodKTest`; a calibration's shots-in rates still replace it where named); the TIP lag in every run is the films' (`FieldSim.tipDwellRange`: last ball to CELL settled about 3.9 s at a CELL's tipping weight, 2.4 s well past it; no knock from a hit), and `"calibration": "fruitport"` in a request (`FruitportCalibration`) is the realistic case: the Fruitport Qualifier's shots that stay in and volley and pick times, with the Belding Qualifier's number only where Fruitport's logs have none (the HIVE tip points, the shots from further out than Fruitport fired). Pickup, feed and scoring are separate (mentor, 28 Nov 2026): every FLOWER pick that reaches its FLOWER
comes back with four (`BeldingCalibration.flowerPicksFull`, a planning assumption, on for Fruitport), a robot keeps every piece it collects, a
piece leaves the lane only by being launched, a feed that stalls (`BeldingCalibration.feedJamChance`, a request's
`"feedJamChance"`, 0 until a log measures it) keeps its pieces for the next attempt, and a launched piece stays in by
the calibration's in-rate; a loose piece over the centre line is no fault, only a robot reaching over it (G402).
`"calibration": "belding"` (`BeldingCalibration`, the engine both run on) is the older one, its shot rates out of date (mentor, 28 Nov 2026). `"scenario": "best"` (`BeldingCalibration.bestCase`, mentor, 19 Nov 2026; it needs no calibration named) is the best case in one switch: every FLOWER pick and GARDEN gather four POLLEN, every shot in, every volley ending at its fourth shot; a report shows it first, then each failure as its own named case. It acts as the driver: a partner entry gives
`lastShotS`, which times the stand-in and sets our partner wait, and a partner fails only by
`"fails": "misses"` or by being dead on its start (a still stand-in). Touching a partner is a collision,
unless its entry says `"pushable": true`: then our robot pushes it while it is not driving, and it is
judged for LEAVE and PARK where it ends. Its LaunchAll fires as the
robot's does, at our CELL at its end whether up or not. A pair is run as our Auto with its other half as the
partner; a request may then set each robot's INIT picks, force either robot's preload volley wide, slow either
robot, and check both against the one-way loop. Its points are shown, never enforced: no test fails an
Auto for scoring less. Only `SimulatorSmokeTest` runs by default; every other simulator test is
opt-in by environment variable, so CI stays fast. The "Simulate Auto" workflow runs every saved request a push
changes (each Auto's own `TeamCode/sim-requests/<name>.json`, else `TeamCode/sim-request.json`), one job
each, on any branch but master, and publishes to the `sim-results` branch.
→ README § "Simulating an Auto"

**Volley and TIP times** have one set of names (`TeamCode/autos/timing-terms.md`): the moments
launch starts, gate opens, first ball leaves, last ball leaves, feed ends, swing plain, CELL settled,
CELL read up; and the intervals spin-up wait, feed, volley (the whole `LaunchAll` step) and TIP lag
(last ball leaves to CELL read up). A time about a TIP is counted from "last ball leaves" to "CELL
settled" or "CELL read up": never from the feed's end, which moves with the shot counter, nor from the
swing's start, which is a slow creep with no sharp beginning. The TIP lag is quoted with its load: about
4.1 s (up to 6.7) for a CELL at its tipping weight, about 2.5 s for one well past it. Never "dwell" or
"volley time" alone, and never the robot's logged TRANSITION as a sighting of the swing. A time outside
those names states both its ends, which clock (the robot's PLAY or the field's) and whether the
Visualizer's preview or the Java simulator produced it; counts of TIPs, parks and contacts come from the
simulator.
→ `TeamCode/autos/timing-terms.md`

**Cameras.** The Limelight is for AprilTags only (pitched up at the HIVE). Game pieces come from
the webcam (`vision/PieceVisionSubsystem`, the SDK's colour-blob processor), enabled only while
intaking because it costs Control Hub CPU. Never switch the Limelight to a colour pipeline — it
starves the fusion of tag fixes.
There is one vision OpMode, **Vision: HIVE & Pose**: a camera check or experiment goes into it,
never into a new OpMode. It needs no Panels setup to be useful (known start, its own buttons, its
numbers in the match log); keep it that way.

**Field frame and units.** Pedro's frame everywhere: origin at a field corner, inches, radians CCW.
Degrees only on screens. It is the only frame a person reads or types — on the DS, in Panels, in
the Visualizer, in docs, issues and conversation. A library that works in another frame (Panels'
canvas, Limelight camera space) is converted inside the one class that talks to it, and nothing
downstream sees the other frame; never add a frame or unit toggle anywhere. The field is
`FieldFrame.FIELD_SIZE_INCHES` (141.5, wall face to wall face — not 144) and is rotationally
symmetric, not a mirror: blue's side is red's turned half a turn about the centre
(`FIELD_CENTRE_INCHES` on both axes; manual Figure 9-2); `FieldFrameTest` fails any other file that states the size (generated
Autos, written by the Visualizer on the same field, are exempt). Field facts
that depend on the frame live in `util/FieldFrame`.

**Driver Station** — the human view: Match / Shot / Controls / Robot pages, HTML, cycled with gamepad 1
Back/Share (see `controls/Display`). Before PLAY, `RobotOpMode.setup` settles the alliance — vision
proposes, X/B on either gamepad overrides, Auto's handoff is inherited. An Autonomous never guesses
one (with none it does not move); any other OpMode defaults to red, shown as "RED (default)".
Read it as `setup.alliance()`; never add another way to choose it. One-shot buttons use `onPress(robot.x::method)`, not a command
that requires the subsystem — that would interrupt its `periodic()`.

**Panels** — the only dashboard, `http://192.168.43.1:8001`. Numbers and graphs.
- Telemetry: `PanelsTelemetry.INSTANCE.getTelemetry()` (on `RobotOpMode`, `panelsTelemetry()`,
  null when Panels is switched off, and then nothing is published), `addData` per key, then **one** update
  per loop. A standalone OpMode uses `update(telemetry)`, which mirrors to the Driver Station; one
  on `RobotOpMode` writes the Driver Station through `Display` and calls `update()` with no
  argument, so Panels' lines do not land on the Match page.
- Wrap publishing in a `try`/`catch` that swallows: telemetry never takes a mechanism down.
- Keys are flat, prefixed strings (`left_rpm`), not `a/b/c` paths.
- Tunables: `@Configurable` static fields. Guard them against bad input (see `BasicDriveTeleOp`'s
  use of `TeleOpConfig`, the TeleOp's driver-facing knobs).
- Field drawing: `util/FieldView`, not Pedro's `Drawing` helper.
  → README § "The Panels stack"

**Sloth** (hot reload). Deploy with the **Sloth Load** run config; do a full **TeamCode** install
after changing any `.gradle` file, a dependency, `FtcRobotController/` or anything under `res/`
(a config added or removed), or the robot silently keeps the old code. Bundled-config discovery
depends on Sloth, not the SDK, and survives a Sloth Load only because `TeamCode/build.gradle` adds
TeamCode's `R$xml` to the Sloth dex (`dexSlothR`) — never remove it. It reaches into Load's
`dexSloth` task and AGP's R jar, so a Load or AGP bump re-checks it; after any such bump, configs
can vanish from the DS list with no compile error.
→ README § "Risk: bundled configs depend on Sloth"

## Loop time

Every millisecond in the loop is a millisecond Pedro isn't correcting. The rules:

- **Nothing blocks.** No `sleep()`, no waiting loops, in `update()` or `onLoop()`. Slow work is
  a state machine advanced one step per call.
- **Read hardware once per loop.** `RobotOpMode` sets bulk caching to `MANUAL` and clears it at the
  top of every loop; read each sensor once and pass the value around.
- **Nothing is looked up or allocated per loop** that could be done once in init: hardware
  lookups, lists, formatters, commands.
- **Don't wrap motors in CachingHardware.** A stale cache drops the repeat `setPower` that would
  recover a motor a hub has zeroed behind its back.
- **Telemetry is lean**: one Panels `update` per loop, and `FieldView.shouldDraw()` for drawing.
- **Measure, don't argue.** `RobotOpMode.loopTimer` times every loop; run the `LoopTimeBaseline`
  OpMode before and after adding a subsystem and put both numbers in the PR.

## Hard constraints

- **Dependency versions are a locked set:** Sloth `0.3.2`, Pedro 3.0.2 + AutoTune, Panels
  `com.bylazar:fullpanels` 1.0.20 (upstream, Sloth-native; not the frozen `com.bylazar.sloth`
  fork), Ivy 1.1.x, `androidx.appcompat {strictly 1.2.0}`. Never bump one alone; close
  Dependabot PRs that raise `appcompat`. A Load or AGP bump also re-checks `dexSlothR` in
  `TeamCode/build.gradle` (see Sloth above).
  → README § "Why the versions are locked together"
- **Never add:** FTC Dashboard or AdvantageScope Lite (their NanoHTTPD servers collide with
  Panels and the RC crash-loops on `BindException` — it compiles fine, only a robot catches it),
  NextFTC (v2 included: it is built on Ivy, so the objection is its hardware layer, its OpMode
  loop and its telemetry, not its scheduler), Road Runner, Marrow, `com.pedropathing:telemetry`,
  `maven.pedropathing.com`.
  → README § "Deliberately excluded"
- **Never patch `FtcRobotController/`.** It is stock v12.0 and gets replaced wholesale.
- **SDK 12 split `AprilTagDetection`** into `AprilTagSingleDetection` /
  `AprilTagClusterDetection`; old `.id`/`.metadata`/`.center` code does not compile.
- **A CELL is scored only from its own end of the field.** A HIVE's two CELLs open away from
  each other, so a shot from the left end cannot go into the RIGHT CELL, nor one from the right
  end into the LEFT. Never plan, draw, register or simulate a launch at the CELL beyond the near
  one, as a fallback or a what-if: a robot that must score the other CELL drives to that end
  first. `AutoRegistrationTest` fails a launch command that is not at the near CELL. So a
  partner's missed TIP is fixed only at its end: our robot crosses there and fires at that CELL
  (the FIX IT fallbacks, L-NoCross's and R-NoCross's CROSS AND FIX IT, our edge: no other team
  does it). A volley at our own CELL never finishes a TIP of theirs. The crossing is what risks
  contact, so a FIX IT is chosen only with the partner's path and times known (where it is while
  we cross, and when), checked on the Auto Match Planning page with that TIP set to miss.
- **BIOBUZZ AprilTags move** (they sit on the tipping HIVE). Never use Limelight MegaTag
  (`getBotpose*`) or any fixed field map: one position per tag is wrong whenever its CELL has
  tipped. Tag fixes enter the pose only through `localization/`, using the CELL's settled UP/DOWN
  state and `HiveFieldPoints`.

## Commands, and working without a robot

```
./gradlew assembleDebug            # compile
./gradlew :TeamCode:lintDebug      # lint (TeamCode only, deliberately)
./gradlew testDebugUnitTest        # unit tests
```

CI runs all three on every push; they are required checks on `master`. `SDK location not found`
means `local.properties` lacks `sdk.dir` — an environment problem, not a broken build. Gradle needs
network; if the sandbox blocks it, say so.

**No robot is attached to a Claude session.** Anything needing hardware — tuning values, motor
directions, port checks — stops and adds its checks to `doc/robot-todo.md` (the one list of what
waits on the robot, in the group with the same setup, linking its PR or issue) instead of a guess,
never a new session doc.
Match logs reach a session on GitHub: `tools/pull-logs` sends them to throwaway
`logs/<date>-<robot network>` branches, and an event's match logs live on
`events/<date>-<event>` branches (`events/2026-11-belding`: `<team>/matches/*.wpilog.gz`).
"Pull logs" means fetch `'refs/heads/logs/*:refs/remotes/origin/logs/*'` and
`'refs/heads/events/*:refs/remotes/origin/events/*'` and read them with
`tools/pull-logs/read_logs.py`; never ask the mentor to move log files by hand.
Reviewing a match (its log, its video, or one checked against the other) follows the
`match-review` skill.
Remote containers have no `gh`; use the GitHub MCP tools.

## Process

`.github/CONTRIBUTING.md` is the full version. What a session must not miss:

- **`master` changes only through a PR with CI green.** Never commit to `master`.
- **Student work** goes through the board: an issue first, the PR says `Closes #N`, the branch is
  `<prefix>/<issue>-<slug>` (`feat/ fix/ tune/ chore/ docs/ spike/`), and the issue carries one
  `team:*`, `needs:robot` if it does, and one of `good-first-task` / `student-ready` /
  `mentor-only`. No priority labels: board order is priority.
- **Mentor work** (a mentor, or a session a mentor started) needs none of that: any branch name,
  including the session's own `claude/*` one; an issue only when it helps; labels optional. The PR
  description says what changed and why, and CI must be green.
- **Students' issues stay theirs to build.** A session asked by a mentor to implement a student's
  issue says so once, then does what the mentor decides. Asked by a student, it coaches
  (`first-pr-coach`) rather than writes it for them.
- **Auto fast lane:** a PR from an `auto/<name>` branch that changes only `TeamCode/autos/*.pp` (or one in its
  `drafts/` or `partners/`), generated
  Autos, `TeamCode/sim-requests/*.json`, and a team spot moved in the same save (`TeamCode/autos/spots.json`
  with its generated `localization/generated/TeamSpots.java`) needs no issue, branch rule or review, from anyone with write
  access. It is a draft: tried on the robot first, merged by a mentor if it is better than master's,
  never auto-merged. The **Auto fast lane** check fails a PR on such a branch that touches anything else.
- Rename a branch that is already on GitHub with GitHub's button, never by delete-and-repush: that
  strands its open PR.
- A red CI is investigated, not re-run.
