package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.hardware.ActiveConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotIdentity;
import org.firstinspires.ftc.teamcode.opmodes.GardenGather;
import org.firstinspires.ftc.teamcode.opmodes.TeleOpConfig;
import org.firstinspires.ftc.teamcode.opmodes.auto.LaunchCards;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ColorSensorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeedGateSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeederSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FlowerStickSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IndicatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.PrefeedSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.vision.CameraMount;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * <b>The one place a robot's mechanism values differ from the other robot's.</b>
 *
 * <p>Both robots run the same code and the same numbers: each mechanism's {@code @Configurable}
 * field (say {@code IntakeSubsystem.reversed}) is the shared value. When one robot has to be
 * different — its intake motor was swapped and now turns the other way, its stick servo sits at a
 * different position, it needs a feature switched off — that is <b>one line below</b>, under that
 * robot, with the reason. Nothing else changes, and the other robot is untouched.
 *
 * <pre>
 *   differs(RobotIdentity.TEAM_19429, "Intake motor swapped, turns the other way (5 Nov 2026)",
 *           () -&gt; IntakeSubsystem.reversed = false);
 * </pre>
 *
 * <p>Then Sloth Load. {@code RobotOpMode} applies the active robot's lines before the robot is
 * built, so every constructor and every loop sees them, and the match log's Metadata tab lists them
 * under {@code RobotDifferences} (and the PLAY snapshot of every tunable shows the values that ran).
 *
 * <h2>Rules</h2>
 *
 * <ul>
 *   <li><b>Only a value that was seen to differ on that robot.</b> Not "probably", not "to be
 *       safe": an unneeded line is a second copy of a number that drifts from the first.</li>
 *   <li><b>The shared value stays in the subsystem.</b> A line here assigns a {@code public static}
 *       field of a {@code @Configurable} class, nothing else. If the difference is behaviour, not a
 *       number ("19429 has no colour sensor yet"), add a {@code public static boolean} switch to
 *       that subsystem with the shared default and flip it here.</li>
 *   <li><b>Device ports are not here.</b> A motor on a different port, or a different kind of
 *       motor, is that robot's {@code res/xml/robot_<name>.xml}. Pedro's drivetrain, Pinpoint and
 *       Foresight values are {@code pedro/robots/Robot<team>.java}.</li>
 *   <li><b>Once per app run.</b> A robot's lines are applied the first time an OpMode runs, so a
 *       Panels edit made later sticks for the rest of the session, as it does on the shared
 *       values. If the active config then changes to another robot after a robot with lines ran,
 *       the next OpMode refuses to start until the Robot Controller app is restarted, rather than
 *       run one robot with the other's values (last season's bug).</li>
 * </ul>
 */
public final class RobotDifferences {

    private RobotDifferences() {}

    private static final Table TABLE = new Table();

    static {
        // ---------------------------------------------------------------- 19429 (Infrared)
        // One line per difference, with what was seen and the date, and the subsystem's import at
        // the top of this file.
        differs(RobotIdentity.TEAM_19429,
                "Prefeed servo does not feed inward at the default direction; reversed makes it feed"
                        + " inward in Basic Drive's intake (6 Nov 2026)",
                () -> PrefeedSubsystem.reversed = true);
        differs(RobotIdentity.TEAM_19429,
                "Intake star wheels split onto two servos, right and left (13 Nov 2026, from the build"
                        + " team; their ports are in robot_19429.xml)",
                () -> IntakeSubsystem.rightStarWheel = true);
        differs(RobotIdentity.TEAM_19429,
                "Second indicator lights on the Expansion Hub's servo port 3: the Y-cable from one port did"
                        + " not light them all (mentor, 1 Dec 2026; its port is in robot_19429.xml)",
                () -> IndicatorSubsystem.secondLight = true);
        differs(RobotIdentity.TEAM_19429,
                "Intake beams fitted, front of the go-rail channel on the Expansion Hub, behind it on the"
                        + " Control Hub (mentor, 1 Dec 2026; ports in robot_19429.xml); logged only",
                () -> {
                    BeamBreakSubsystem.intakeFrontFitted = true;
                    BeamBreakSubsystem.intakeBackFitted = true;
                });
        differs(RobotIdentity.TEAM_19429,
                "Passive FLOWER stick, no roller (as 20245's), its pivot in at 0.37 and out at 0.915"
                        + " (mentor, 1 Dec 2026; the roller stick before it was in 1.00, out 0.44)",
                () -> {
                    FlowerStickSubsystem.RETRACTED = 0.37;
                    FlowerStickSubsystem.EXTENDED = 0.915;
                });
        differs(RobotIdentity.TEAM_19429,
                "Lane colour sensor's empty lane reads 0.064 (top 0.1% 0.088) since more ambient light"
                        + " reached the lane on 16 Nov, above the shared leave level 0.05, so a piece never"
                        + " left and the lane read FULL empty; leave at 0.09, presence at 0.11 (dim POLLEN"
                        + " parked 0.09 to 0.25), from 52 runs of 16 and 17 Nov 2026. Re-measure after"
                        + " the black bottom plate (mentor, 18 Nov 2026; was presentAbove 0.068, 17 Nov)",
                () -> {
                    ColorSensorSubsystem.leaveBelow = 0.09;
                    ColorSensorSubsystem.presentAbove = 0.11;
                });
        differs(RobotIdentity.TEAM_19429,
                "Turret unlocked: rewired like 20245, the 25-3 Speed servo (continuous) on Expansion Hub"
                        + " servo port 4 and the REV Through Bore encoder in the intake's encoder socket"
                        + " (mentor, 18 Nov 2026)",
                () -> TurretSubsystem.lockedForward = false);
        differs(RobotIdentity.TEAM_19429,
                "Turret home switch fitted: a REV Magnetic Limit Switch in the Control Hub's digital"
                        + " connector 0-1, under a magnet on the back of the turret on its mark (mentor,"
                        + " 20 Nov 2026; its port is in robot_19429.xml)",
                () -> TurretSubsystem.homeSwitch = true);
        differs(RobotIdentity.TEAM_19429,
                "Shots sit to one side: turret aimed 5 degrees round from its mark, what worked in"
                        + " Panels with the speed and gate lines here (mentor, 18 Nov 2026)",
                () -> TurretSubsystem.aimOffsetDeg = 5.0);
        differs(RobotIdentity.TEAM_19429,
                "Turret floor 0.065: on Bench: Turret it turns steadily at +0.06 (10 to 12 deg/s) and"
                        + " -0.065 (10 to 13 deg/s), the larger kept; smoother than 20245 (0.09, sticky below"
                        + " that). With 20245's floor it came in fast, coasted past its band and hunted (mentor,"
                        + " 20 Nov 2026)",
                () -> TurretSubsystem.minPower = 0.065);
        differs(RobotIdentity.TEAM_19429,
                "Turret kP 0.008, from 20245's 0.02: with its lower floor (0.065) and smoother turret,"
                        + " 0.02 came in fast and hunted; 0.008 set in Panels by the mentor (20 Nov 2026)",
                () -> TurretSubsystem.kP = 0.008);
        differs(RobotIdentity.TEAM_19429,
                "Early gate: the Auto opens the feed gate 0.1 s ahead of launch speed (LaunchCards"
                        + " gateLeadS), set in Panels with the speed and aim lines here (mentor, 18 Nov 2026)",
                () -> LaunchCards.gateLeadS = 0.1);

        differs(RobotIdentity.TEAM_19429,
                "Black bottom plate under the intake: it may drive backward with a load, so the"
                        + " backward-leg Auto trials may run (mentor, 18 Nov 2026; doc/robot-todo.md has"
                        + " the backward drive that must pass first)",
                () -> IntakeSubsystem.holdsLoadDrivingBackward = true);
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather's drive in ends at the wall, not 3 in short: at 20245's -3 it did not"
                        + " go deep enough into the corner (-1 from 21 Nov 2026); 0 with the faster drive in, set"
                        + " in Panels on the button (mentor, 9 Dec 2026)",
                () -> GardenGather.driveIn.extraDepthIn = 0.0);
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather made faster on the button, set in Panels (mentor, 9 Dec 2026): the drive in at 0.8"
                        + " (0.6 shared); the powered press at 0.6, which stopped the bounce off the alliance wall at 0.9,"
                        + " aimed 0.5 in past the wall (2 shared) and going on 50 ms after contact (100 shared); the sweep"
                        + " at 0.6 (0.5 shared; 0.8 on 9 Dec, back to 0.6 the same night). The drive in and the wall aim apply to an Auto's gather too",
                () -> {
                    GardenGather.driveIn.inSpeed = 0.8;
                    GardenGather.start.pressPower = 0.6;
                    GardenGather.start.wallPressIn = 0.5;
                    GardenGather.start.pressContactMs = 50;
                    GardenGather.sweep.speed = 0.6;
                });
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather's press touches the alliance wall 3 in from the gather pose (6 to 10 shared; 3 to 7 earlier the same night), so"
                        + " the slide into the corner is short; set in Panels on the button (mentor, 9 Dec 2026)",
                () -> {
                    GardenGather.start.minBackIn = 3.0;
                    GardenGather.start.maxBackIn = 3.0;
                });
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather set in Panels on the button the same night (mentor, 9 Dec 2026): the press mostly"
                        + " strafes and drifts toward the corner slowly (along kp 0.05, at most 0.25; 0.1 and 0.6 shared),"
                        + " which ran it near the audience wall before the alliance wall; the drive in square to the wall"
                        + " (intoCornerDeg 0, 1 shared: the 1° rubbed the alliance wall and slowed the slide; an Auto's"
                        + " gather too); the sweep angled -3° (leading with the side on the wall), 18 in long, 0.1 in off"
                        + " the audience wall (24 and 0.5 shared)",
                () -> {
                    GardenGather.start.pressAlongKp = 0.05;
                    GardenGather.start.pressMaxAlong = 0.25;
                    GardenGather.driveIn.intoCornerDeg = 0.0;
                    GardenGather.sweep.angleDeg = -3.0;
                    GardenGather.sweep.lengthIn = 18.0;
                    GardenGather.sweep.offWallIn = 0.1;
                });
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather in one motion (mentor, 3 Dec 2026: no settings to change, make it work): an Auto's"
                        + " corner gather hands over 1 in out of the corner instead of backing out to GARDEN_STAGING"
                        + " (0.71 s at 23:54), so R-RightUnderHive goes straight into its wall sweep; and the press onto"
                        + " the wall (0.69 s) is skipped when the drive in ends within 7 in of it (the Auto's drive ends 4 to 6 in"
                        + " from its pose, which presses 2 in into the side wall; also the TeleOp button's, only when already that close)",
                () -> {
                    GardenGather.back.autoHandOverBackIn = 1.0;
                    GardenGather.start.skipWithinIn = 7.0;
                });
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather presses harder into the alliance wall in the dwell (mentor, 4 Dec 2026: the films show"
                        + " a gap to the side wall and the corner piece left outside the intake, while the pose said"
                        + " the frame was touching, x 8.1 to 8.3 for 8.0): the dwell aims about 4.6 in into the wall,"
                        + " so this is a sideways push of about 0.5 power whatever the pose says, against 0.23 before",
                () -> {
                    GardenGather.dwell.lateralKp = 0.12;
                    GardenGather.dwell.maxCorrection = 0.5;
                });
        differs(RobotIdentity.TEAM_19429,
                "Camera mount: fitted from the Belding and Fruitport logs, the camera read -0.92 in"
                        + " forward and +0.90 in left of the robot (each +/-0.15) at 3.55 / 0.95; 20245's"
                        + " camera reads differently (CameraMount has the method; 22 Nov 2026)",
                () -> {
                    CameraMount.mountForwardIn = 2.63;
                    CameraMount.mountLeftIn = 1.85;
                });


        differs(RobotIdentity.TEAM_19429,
                "Home switch calibrated on Bench: Turret: band 8.9 deg wide counter-clockwise, 8.6"
                        + " clockwise, middles +0.4 and +0.6 deg from the mark, so the mark is -0.5 deg"
                        + " from the band's middle; widest band + 5 (mentor, 28 Nov 2026)",
                () -> {
                    TurretSubsystem.homeSwitchOffsetDeg = -0.5;
                    TurretSubsystem.homeSwitchMaxBandDeg = 14.0;
                });

        differs(RobotIdentity.TEAM_19429,
                "Auto INIT sweeps the turret to find its home switch: bench-checked and reliable"
                        + " from its starts, zero on the mark, holding at the 5 deg aim offset (mentor,"
                        + " 28 Nov 2026)",
                () -> TurretSubsystem.homeSweep = true);


        differs(RobotIdentity.TEAM_19429,
                "Feed gate blocks at 0.34 and opens to feed at 0.8, not the shared 0.82 and 1.0 (mentor, 6 Dec 2026: set"
                        + " on Panels in the Basic Drive bench of 20:42; 0.35 from 5 Dec, 0.5 earlier that day, 0.75 from 1 Dec)",
                () -> {
                    FeedGateSubsystem.blockingPosition = 0.34;
                    FeedGateSubsystem.feedingPosition = 0.8;
                });
        differs(RobotIdentity.TEAM_19429,
                "A second colour sensor over the 4th ball's resting place, the full spot (I2C bus 3), calls the lane full, the entrance sensor keeping"
                        + " colours, count and reject: its entrance full was wrong both ways in the 29 Nov Autos;"
                        + " a trial, to see how often the full spot is right (mentor, 1 Dec 2026). Moved over the 4th piece's"
                        + " resting place on 4 Dec 2026 and the only sensor that calls full: Bench: Lane Full 21:01, FULL"
                        + " 5 of 5 at 4 in, never at 3 or fewer; the entrance keeps colour and NECTAR only (mentor)",
                () -> ColorSensorSubsystem.fullSpotCallsFull = true);
        differs(RobotIdentity.TEAM_19429,
                "Full holds until the feed gate opens or an eject: in the 1 Dec 22:10 R-Solo the 4th piece rolled off"
                        + " the entrance sensor as the robot drove back, the light went out and the intake ran again"
                        + " for 1.1 s until the full spot called it (mentor, 2 Dec 2026)",
                () -> ColorSensorSubsystem.fullHoldsUntilFeed = true);
        differs(RobotIdentity.TEAM_19429,
                "The intake's back beam, where the 4th ball rests, calls full in the full-spot sensor's place (which stays"
                        + " logged): on the Basic Drive bench of 6 Dec 2026 20:42 balls 1 to 3 blipped it 0.15 to 0.4 s, the 4th"
                        + " held it 2 to 18 s until the gate opened, while the full spot dropped FULL about 8 times in 30 s with"
                        + " the ball still (mentor, 6 Dec 2026)",
                () -> {
                    ColorSensorSubsystem.intakeBackCallsFull = true;
                    // Backup: on that bench the full spot called full only with a 4th already holding the beam.
                    ColorSensorSubsystem.colourBacksUpBeam = true;
                });
        differs(RobotIdentity.TEAM_19429,
                "Gate beam fitted behind the feed gate, under the ball that waits there (Expansion Hub digital 5):"
                        + " an Auto volley also ends once it has stayed clear gateClearEmptyS with nothing at the"
                        + " entrance sensor, instead of feeding an empty lane to its set time (mentor, 2 Dec 2026)",
                () -> {
                    BeamBreakSubsystem.throatFitted = true;
                    BeamBreakSubsystem.throatBehindGate = true;
                });
        differs(RobotIdentity.TEAM_19429,
                "Fruitport controls in the TeleOp: 19429's turret does not shoot well all the way round, so Circle keeps"
                        + " a 65 degree arc and turns the robot to bring the CELL inside it (to 60), and Square shoots anywhere"
                        + " (mentor, 10 Dec 2026, after trying it in Panels; the arc 85 until that evening; Autos unchanged)",
                () -> {
                    TeleOpConfig.fruitportControls = true;
                    TeleOpConfig.fruitportArcDeg = 65.0;
                });
        differs(RobotIdentity.TEAM_19429,
                "The turret tracks the CELL past the TeleOp's 65 degree firing arc instead of holding at its edge:"
                        + " the arc is about where it shoots well, not where it can turn, so it only gates the feed and"
                        + " turns the robot, and Square and Circle's give-up find the turret already on the CELL"
                        + " (mentor, 10 Dec 2026; not yet driven)",
                () -> TeleOpConfig.turretTracksPastArc = true);
        differs(RobotIdentity.TEAM_19429,
                "The gate beam latches a ball until the gate opens or an eject: it is slightly misaligned, and on the"
                        + " Basic Drive bench of 6 Dec 2026 20:42 it read clear up to 15 s at a time with 2 to 4 balls behind"
                        + " the shut gate, the lane called empty (white) with 4 in (mentor, 6 Dec 2026). Realign it too",
                () -> BeamBreakSubsystem.latchGateBall = true);
        differs(RobotIdentity.TEAM_19429,
                "A quick full (the back beam 0.5 s) needs a ball latched at the gate, else the back beam must hold 2 s: a"
                        + " ball at the back with nothing at the gate is a jam (mentor, 6 Dec 2026; the latch was set at 62 of"
                        + " 62 back-beam fulls on the 20:42 bench)",
                () -> ColorSensorSubsystem.fullNeedsGateBall = true);
        differs(RobotIdentity.TEAM_19429,
                "Auto volleys feed until the gate beam says the lane is empty, the set time only a 4 s backstop"
                        + " (was 2.4, the preloads' 2.8): the beam already ends a volley whose lane is empty, so the"
                        + " thin timer only ever cut volleys with balls still coming (R-RightUnderHive 3 Dec 21:21:"
                        + " volley 2's second ball came 1.4 s after the first and the 2.4 s timer ended the feed;"
                        + " mentor, 3 Dec 2026: we need all 4 to leave)",
                () -> {
                    LaunchCards.launchAllFeedS = 4.0;
                    LaunchCards.firstLaunchAllFeedS = 4.0;
                });

        differs(RobotIdentity.TEAM_19429,
                "No feed jam clear (mentor, 4 Dec 2026): its first run on a robot, R-RightUnderHive 18:46, called a"
                        + " slow two-piece feed after the long corridor drive stuck after 1.2 s and backed the lane"
                        + " out twice, spitting a ball out of the intake; with the gate beam behind the gate a"
                        + " stuck feed now feeds on to its set time and nothing reverses",
                () -> IntakeSubsystem.clearFeedJam = false);

        // ---------------------------------------------------------------- 20245 (Ultraviolet)
        // The shared values were mostly measured on 20245.
        differs(RobotIdentity.TEAM_20245,
                "Turret unlocked: the 25-3 Speed servo and the REV Through Bore encoder are fitted,"
                        + " checked on Bench: Turret, and it held and aimed in Basic Drive (17 Nov 2026)",
                () -> TurretSubsystem.lockedForward = false);
        differs(RobotIdentity.TEAM_20245,
                "Turret home switch fitted as 19429's: a REV Magnetic Limit Switch in the Control Hub's digital"
                        + " connector 0-1 under a magnet on the back of the turret on its mark, and the Auto INIT"
                        + " sweep on (mentor, 4 Dec 2026: identical to 19429; its port is in robot_20245.xml). Its"
                        + " band and offset are the shared values until Bench: Turret measures them (doc/robot-todo.md)",
                () -> {
                    TurretSubsystem.homeSwitch = true;
                    TurretSubsystem.homeSweep = true;
                });
        differs(RobotIdentity.TEAM_20245,
                "Home switch re-calibrated on Bench: Turret for the new magnet in hood K (mentor, 7 Dec 2026): zeroed on"
                        + " the mark, the hand passes' middles were -0.6 deg counter-clockwise and -0.3 clockwise (bands 12.5 and"
                        + " 12.6 wide, so 16 stays), -0.5 both ways; at the old +3.3 the code's zero sat 2.8 deg off the mark."
                        + " Ten sweeps at 8 deg/s spread 0.46 deg (SD 0.16). Before: +3.3 on 6 Dec for the old magnet's place"
                        + " (the slow pass at 8 deg/s, not 15: at 15 ten sweeps spread 2.92 deg, SD 0.88)",
                () -> {
                    TurretSubsystem.homeSwitchOffsetDeg = 0.5;
                    TurretSubsystem.homeSwitchMaxBandDeg = 16.0;
                    TurretSubsystem.homeSweepFineDps = 8.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "A switch pass outside the sweep moves the zero 1 deg at most: on 6 Dec 2026 (Auto: Hold Still, then the"
                        + " TeleOp) the turret, holding near its mark, crossed the band's edges slowly and the passes it"
                        + " took, bands 2.3 to 3.7 deg, put the mark anywhere from -1.2 to +2.5 deg, and one right after"
                        + " the INIT sweep restarted the zero 3.6 deg off it; ten sweeps agree within 0.30 deg, so the"
                        + " sweep's zero stands (mentor, 6 Dec 2026)",
                () -> TurretSubsystem.homeSwitchMaxCorrectionDeg = 1.0);
        differs(RobotIdentity.TEAM_20245,
                "Aim offset 2 degrees left, held to 1.2 degrees: on the zero calibrated 6 Dec (home switch offset"
                        + " +3.3, slow sweep), the turret held its target but shots went right of straight. At +1.25 12"
                        + " POLLEN volleys made 46 of 48, both misses right and the group on the HIVE's right side; at"
                        + " +2.0 the volleys after it were centred (mentor, Basic Drive at 53 in, LAUNCHING DATA Tests 4"
                        + " to 7, 6 Dec 2026). The hold band is tightened from 2 to 1.2 so the turret settles nearer it."
                        + " Before: +1.25 earlier on 6 Dec; 0 from 5 Dec, while the magnet was not centred",
                () -> {
                    TurretSubsystem.aimOffsetDeg = 2.0;
                    TurretSubsystem.holdToleranceDeg = 1.2;
                });
        differs(RobotIdentity.TEAM_20245,
                "Firing arc not enforced in the TeleOp: the driver did not see why a shot was held back"
                        + " and the arc refused shots the driver wanted, so the driver makes the call"
                        + " (mentor, 20 Nov 2026; the turret still holds at the arc's edge, the Auto still"
                        + " enforces it)",
                () -> TeleOpConfig.enforceFiringArc = false);
        differs(RobotIdentity.TEAM_20245,
                "Bottom plate under the intake, half fitted: it may drive backward with a load, so the"
                        + " backward-leg Auto trials may run (mentor, 20 Nov 2026, on before the plate is finished;"
                        + " doc/robot-todo.md step 9 has the backward drive that must pass first, and the lane"
                        + " sensor to re-measure with the plate)",
                () -> IntakeSubsystem.holdsLoadDrivingBackward = true);
        differs(RobotIdentity.TEAM_20245,
                "Prefeed servo turns the wrong way: reversed, as 19429's (mentor, 2 Dec 2026)",
                () -> PrefeedSubsystem.reversed = true);
        differs(RobotIdentity.TEAM_20245,
                "Intake beams fitted as 19429's, front on the Expansion Hub, back on the Control Hub (mentor,"
                        + " 3 Dec 2026; ports in robot_20245.xml); logged only",
                () -> {
                    BeamBreakSubsystem.intakeFrontFitted = true;
                    BeamBreakSubsystem.intakeBackFitted = true;
                });
        differs(RobotIdentity.TEAM_20245,
                "Gate beam fitted behind the feed gate, under the ball that waits there, as 19429's (Expansion Hub"
                        + " digital 5): an Auto volley also ends once it has stayed clear gateClearEmptyS with nothing at the"
                        + " entrance sensor, and the light goes white once a feed empties the lane (mentor, 7 Dec 2026; off"
                        + " 8 Dec after it read blocked in every loop of the 18:58 R-Solo, back on 8 Dec once the build team"
                        + " fixed its mount)",
                () -> {
                    BeamBreakSubsystem.throatFitted = true;
                    BeamBreakSubsystem.throatBehindGate = true;
                });
        differs(RobotIdentity.TEAM_20245,
                "Auto volleys feed until the gate beam says the lane is empty, the set time only a 4 s backstop"
                        + " (was 2.4, the preloads' 2.8), as 19429's: in the 6 Dec 18:14 R-Solo volley 2's last ball left"
                        + " 2.30 s after the gate opened, just inside the 2.4 s timer (mentor, 7 Dec 2026)",
                () -> {
                    LaunchCards.launchAllFeedS = 4.0;
                    LaunchCards.firstLaunchAllFeedS = 4.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "An Auto volley ends on the gate beam only after it has been clear 1.2 s, not 0.6: in the 7 Dec 23:19"
                        + " Basic Drive (two volleys of 4 NECTAR) the balls passed the beam faster than the wheels took them"
                        + " and waited their turn about 0.6 s apart, so the 4th ball's wheel dip came 0.82 and 0.68 s after"
                        + " the beam last cleared; 0.6 s with the entrance quiet would have ended both feeds before it (by"
                        + " 0.22 and 0.08 s). 1.2 s still ends them about 1 s before the 4 s backstop (mentor, 8 Dec 2026)",
                () -> BeamBreakSubsystem.gateClearEmptyS = 1.2);
        differs(RobotIdentity.TEAM_20245,
                "An Auto volley with none of our NECTAR in it ends on the gate beam after 0.7 s clear, not the 1.2 s above,"
                        + " which is the NECTAR's: in its 8-9 Dec logs the last ball reached the wheels within 0.63 s of the"
                        + " beam clearing in 63 of 64 volleys (median 0.52), and on 9 Dec evening, set by the three-TIP drafts,"
                        + " its POLLEN volleys ended 0.70 to 0.73 s after the beam cleared in four Autos (17:41 to 18:05); not"
                        + " yet checked against video for a ball left behind (mentor, 9 Dec 2026)",
                () -> LaunchCards.pollenGateClearEmptyS = 0.7);
        differs(RobotIdentity.TEAM_20245,
                "The intake's back beam, where the 4th ball rests, calls full: the entrance colour sensor never holds the"
                        + " 4th ball, so 20245 almost never called full; the back beam read FULL before 26 of 31 volleys of 4 in"
                        + " the 6 Dec 2026 logs, and on 19429's bench the same beam held the 4th steady (mentor, 6 Dec 2026)",
                () -> ColorSensorSubsystem.intakeBackCallsFull = true);
        differs(RobotIdentity.TEAM_20245,
                "A second colour sensor over the lane between the star wheels, about 5/8 in past the back beam toward the"
                        + " intake (I2C bus 3). The back beam still calls full here and colourBacksUpBeam is off; the sensor is"
                        + " nectarAwareFull's witness for a 4th with 1 NECTAR in (mentor, 8 Dec 2026)",
                () -> ColorSensorSubsystem.fullSpotCallsFull = true);
        differs(RobotIdentity.TEAM_20245,
                "The full spot's thresholds and hold, at its 9 Dec 2026 mount (Bench: Lane Full, 21:33, three runs): the"
                        + " empty lane reads 0.03, a 4th at rest 0.88 to 0.99; a NECTAR as the 3rd piece settled with its edge at"
                        + " 0.14 (the old present threshold: a false full), and pieces rolling slowly past stayed over 0.14 up to"
                        + " 0.72 s (two more false fulls on the old 0.3 s hold); so present above 0.30, gone below 0.20, and 1 s"
                        + " held for a 1-NECTAR 4th. A NECTAR stuck under it still reads as a 4th (mentor, 10 Dec 2026)",
                () -> {
                    ColorSensorSubsystem.fullSpotPresentAbove = 0.30;
                    ColorSensorSubsystem.fullSpotLeaveBelow = 0.20;
                    ColorSensorSubsystem.nectarFullSpotHoldS = 1.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "The full spot sits on the path in, so every piece rolls under it: a second witness for our own NECTAR in the"
                        + " TeleOp's automatic boost. In the 7 Dec benches and Basic Drive it agreed with the entrance sensor"
                        + " on all 74 pieces it read (44 POLLEN, 30 red NECTAR) and missed 3 NECTAR that went by too fast; the"
                        + " tracker missed a whole piece once, which this would catch were it NECTAR (mentor, 8 Dec 2026)."
                        + " Blue NECTAR not yet seen there",
                () -> ColorSensorSubsystem.fullSpotWitnessesNectar = true);
        differs(RobotIdentity.TEAM_20245,
                "Full by what the lane holds: with NECTAR in it the back beam's full needs a 4th piece seen too (the tracker's"
                        + " count; with 2 NECTAR the front beam held; with 1 the full spot sensor). 3 POLLEN never held the back beam in"
                        + " the 5 Dec all-orders logs (0 of 19), but 2 POLLEN + 1 NECTAR did 7 of 13 and 1 POLLEN + 2 NECTAR"
                        + " 12 of 14, so the light went green at 3 and the 4th could not come in (mentor, 8 Dec 2026)",
                () -> ColorSensorSubsystem.nectarAwareFull = true);
        differs(RobotIdentity.TEAM_20245,
                "Full holds until the feed gate opens or an eject, as 19429's does: on 19429's bench of 6 Dec 2026 20:42"
                        + " the back beam dropped and came back about 60 times under a still 4th ball, and without the hold"
                        + " 20245's light and intake would follow each dropout (mentor, 7 Dec 2026)",
                () -> ColorSensorSubsystem.fullHoldsUntilFeed = true);
        differs(RobotIdentity.TEAM_20245,
                "New transfer's feed gate: blocks at 0, open to feed at 0.4 (mentor, 2 Dec 2026; 0.2 blocked at first)",
                () -> {
                    FeedGateSubsystem.blockingPosition = 0.0;
                    FeedGateSubsystem.feedingPosition = 0.4;
                });
        differs(RobotIdentity.TEAM_20245,
                "Launcher feedforward F 15.0, from 14.65 (tuned 4 Nov, before the new launcher): from a spin-up"
                        + " from 0 the wheels sat one step (20 ticks/s) under target at 1 s and the Auto's first preload"
                        + " met them 20 to 35 under; at 15.0 on target by 1 s, overshoot 45-65 from rest, gone by 1 s"
                        + " (mentor, 6 Dec 2026 night; Bench: Launch Test 18:53, three spin-ups each)",
                () -> LauncherSubsystem.velocityF = 15.0);
        differs(RobotIdentity.TEAM_20245,
                "A LaunchAll waits for the robot at its spot: no gate on the approach. On hood K the shots"
                        + " went in standing still in TeleOp, and the volleys that opened the gate with the robot"
                        + " still rolling (5.8 and 6.0 in from the path end) missed (mentor, 6 Dec 2026 night)",
                () -> LaunchCards.launchOnApproach = false);
        differs(RobotIdentity.TEAM_20245,
                "NECTAR boost 15 ticks/s higher at the two close rows: 115 at 35 in (shared 100) and 95 at 40 in"
                        + " (shared 80). On the States NW video of 11 Dec 2026 (Q-2, Q-13, Q-27) four of the five balls"
                        + " that fell short from 44 in and under were NECTAR, fired with 73 to 86 of boost at 39 to"
                        + " 44 in; the 45 in row and further stay shared, where NECTAR went in or long (mentor,"
                        + " 12 Dec 2026; four balls, so tune in Panels if the practice field disagrees)",
                () -> {
                    LauncherSubsystem.nectarBoostRow5TicksPerSecond = 115.0;
                    LauncherSubsystem.nectarBoostRow1TicksPerSecond = 95.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "A TeleOp reads the battery every 200 ms and scales the launcher's F by the highest of the last 40"
                        + " readings (8 s), not once a second by the last two. In the States NW logs of 11 Dec 2026"
                        + " (Q-2, Q-13, Q-27) Circle was pressed as the robot stopped in 37 of 38 volleys, the battery"
                        + " sprang back a median 0.76 V, and F scaled for the sag ran the wheels a median 71 ticks/s"
                        + " over target (118 at most) until the next reading; all 8 first balls 40 or more over came"
                        + " within 1 s of stopping. Replayed on those logs the standing level leaves F within 3% at"
                        + " the stop. Not yet run on the robot (mentor, 12 Dec 2026): 1000 and 2 in Panels is the"
                        + " shared behaviour again. An Autonomous is unchanged",
                () -> {
                    TeleOpConfig.batteryEveryMs = 200.0;
                    TeleOpConfig.batterySteadyReadings = 40;
                });
        differs(RobotIdentity.TEAM_20245,
                "Robot offset 80 ticks/s (shared 65). At States on 12 Dec 2026 the first preload of four Autos"
                        + " in a row fell short (three R-NoCrossPlus practice runs and the R-NoCross field run)."
                        + " In that day's nine Auto logs the first ball of the standstill volley met the wheels"
                        + " 5 to 34 ticks/s under target (typically 15), the same as on 11 Dec, with every launcher"
                        + " setting unchanged, so the cause is not in the log (grip, hood or balls). 15 puts that"
                        + " ball on target; later Auto volleys and TeleOp, about 35 over already, go to about 50"
                        + " over (mentor, 12 Dec 2026: back to 65 once the mechanical cause is found, or if those"
                        + " go long)",
                () -> LaunchSpeedTable.robotOffsetTicksPerSecond = 80.0);
        // Corner wheels: both robots have them (mentor, 26 Nov 2026), so CornerWheelSubsystem.fitted is on in
        // the shared value and no robot has a line here. 19429's, mounted sideways like 20245's since
        // 1 Dec 2026, turn the shared way (left not reversed, right reversed; mentor, bench).
    }

    /**
     * Declares that {@code robot} differs: {@code why} is what was seen, with the date, and
     * {@code assignment} sets the field, e.g. {@code () -> IntakeSubsystem.reversed = false}.
     */
    private static void differs(RobotIdentity robot, String why, Runnable assignment) {
        TABLE.add(robot, why, assignment);
    }

    /**
     * Applies the active robot's lines (once per app run) and returns their reasons, empty if it
     * runs the shared values.
     *
     * @throws IllegalStateException if no config, or an unknown one, is active
     *     ({@link ActiveConfig#requireIdentity()}), or if another robot's lines were applied
     *     earlier in this app run.
     */
    public static List<String> applyForActiveRobot() {
        return TABLE.apply(ActiveConfig.requireIdentity());
    }

    /**
     * Applies {@code robot}'s lines without an active config, for the simulator only (a request's {@code "robot"},
     * through the test source's {@code SimRobotDifferences}): never from robot code, which keys off
     * {@link ActiveConfig#requireIdentity()} through {@link #applyForActiveRobot()}.
     */
    static List<String> applyForSimulation(RobotIdentity robot) {
        return TABLE.apply(robot);
    }

    /** The reasons listed for {@code robot}, without applying anything. */
    public static List<String> of(RobotIdentity robot) {
        return TABLE.reasons(robot);
    }

    /** The table and its once-per-run bookkeeping, apart from the real lines so it can be tested. */
    static final class Table {

        private final Map<RobotIdentity, List<String>> reasons = new EnumMap<>(RobotIdentity.class);
        private final Map<RobotIdentity, List<Runnable>> assignments = new EnumMap<>(RobotIdentity.class);
        private RobotIdentity applied;

        void add(RobotIdentity robot, String why, Runnable assignment) {
            if (robot == null || assignment == null) {
                throw new IllegalArgumentException("RobotDifferences: a line needs a robot and an assignment");
            }
            if (why == null || why.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "RobotDifferences: every line for " + robot + " says why it differs, and when");
            }
            listFor(reasons, robot).add(why.trim());
            listFor(assignments, robot).add(assignment);
        }

        List<String> reasons(RobotIdentity robot) {
            List<String> list = reasons.get(robot);
            return list == null ? Collections.<String>emptyList() : Collections.unmodifiableList(list);
        }

        synchronized List<String> apply(RobotIdentity robot) {
            if (robot == null) {
                throw new IllegalArgumentException("RobotDifferences: no robot to apply");
            }
            if (applied == robot) {
                return reasons(robot);
            }
            if (applied != null && !reasons(applied).isEmpty()) {
                throw new IllegalStateException(
                        "The active config changed from " + applied.configName + " to " + robot.configName
                                + " since this app started, and " + applied.configName + "'s robot "
                                + "differences are still loaded. Restart the Robot Controller app so "
                                + robot.configName + " runs its own values.");
            }
            List<Runnable> list = assignments.get(robot);
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    list.get(i).run();
                }
            }
            applied = robot;
            return reasons(robot);
        }

        private static <T> List<T> listFor(Map<RobotIdentity, List<T>> map, RobotIdentity robot) {
            List<T> list = map.get(robot);
            if (list == null) {
                list = new ArrayList<>();
                map.put(robot, list);
            }
            return list;
        }
    }
}
