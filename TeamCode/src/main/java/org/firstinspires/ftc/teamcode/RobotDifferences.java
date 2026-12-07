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
                "GARDEN gather's drive in ends 1 in short of the wall, not 3: at 20245's -3 it did not"
                        + " go deep enough into the corner, likely its roller FLOWER stick meeting the wall"
                        + " sooner; -1 was good in Panels (mentor, 21 Nov 2026)",
                () -> GardenGather.driveIn.extraDepthIn = -1.0);
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather in one motion (mentor, 3 Dec 2026: no settings to change, make it work): an Auto's"
                        + " corner gather hands over 1 in out of the corner instead of backing out to GARDEN_STAGING"
                        + " (0.71 s at 23:54), so R-RightUnderHive goes straight into its wall sweep; and the line-up"
                        + " (0.69 s) is skipped when the drive in ends within 7 in of it (the Auto's drive ends 4 to 6 in"
                        + " from its pose, which presses 2 in into the side wall; also the TeleOp button's, only when already that close)",
                () -> {
                    GardenGather.back.autoHandOverBackIn = 1.0;
                    GardenGather.lineUp.atLineUpIn = 7.0;
                });
        differs(RobotIdentity.TEAM_19429,
                "GARDEN gather presses harder into the alliance wall in the dwell (mentor, 4 Dec 2026: the films show"
                        + " a gap to the side wall and the corner piece left outside the intake, while the pose said"
                        + " the frame was touching, x 8.1 to 8.3 for 8.0): the dwell aims about 4.6 in into the wall,"
                        + " so this is a sideways push of about 0.5 power whatever the pose says, against 0.23 before",
                () -> {
                    GardenGather.steering.lateralKp = 0.12;
                    GardenGather.steering.maxCorrection = 0.5;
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
                "Launch speed +115 ticks/s over the table, on every launch, TeleOp and Auto: hood F fitted, POLLEN and"
                        + " NECTAR both about 90% in at +115 (Chad, 5 Dec 2026; the operator's trim climbed to +115 to +135"
                        + " in the 15:07 to 15:33 Basic Drive logs), as 20245's +115 with its hood J (6 Dec 2026: 20245's hood is J, not F)",
                () -> LaunchSpeedTable.robotOffsetTicksPerSecond = 115.0);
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
                "Keeps our own NECTAR when nothing has decided it this run (a TeleOp with no Auto before it, a"
                        + " bench), as 20245; the other alliance's is still rejected, an Auto's NECTAR row starts ON"
                        + " and still decides, and an Auto without the row runs POLLEN only (mentor, 5 Dec 2026; was"
                        + " rejectAllNectar from 4 Dec, after R-RightUnderHive of 19:11 kept TIP 1's spilled red NECTAR)",
                () -> ColorSensorSubsystem.keepOwnNectarByDefault = true);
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
                "Keeps our own NECTAR when nothing has decided it this run (a TeleOp with no Auto before it, a"
                        + " bench); the other alliance's is still rejected, and an Auto's NECTAR row still decides"
                        + " (mentor, 2 Dec 2026)",
                () -> ColorSensorSubsystem.keepOwnNectarByDefault = true);
        differs(RobotIdentity.TEAM_20245,
                "Intake beams fitted as 19429's, front on the Expansion Hub, back on the Control Hub (mentor,"
                        + " 3 Dec 2026; ports in robot_20245.xml); logged only. Its gate beam is in the XML for"
                        + " Bench: Beams, not used until its bench check",
                () -> {
                    BeamBreakSubsystem.intakeFrontFitted = true;
                    BeamBreakSubsystem.intakeBackFitted = true;
                });
        differs(RobotIdentity.TEAM_20245,
                "The intake's back beam, where the 4th ball rests, calls full: the entrance colour sensor never holds the"
                        + " 4th ball, so 20245 almost never called full; the back beam read FULL before 26 of 31 volleys of 4 in"
                        + " the 6 Dec 2026 logs, and on 19429's bench the same beam held the 4th steady (mentor, 6 Dec 2026)",
                () -> ColorSensorSubsystem.intakeBackCallsFull = true);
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
                "Launch speed +35 ticks/s over the table, on every launch, TeleOp and Auto: with the new fixed-wheel"
                        + " launcher and transfer (hood C), as operator trim over the table, POLLEN always went in at"
                        + " +30 to +40, both pieces mostly at +40 to +80, and at +80 to +100 NECTAR went in and POLLEN"
                        + " missed (Brady's shooting, mentor's summary, 3 Dec 2026). The middle of POLLEN's band, so"
                        + " an Auto, which has no operator trim, gets it too; the operator's trim starts at 0 on top"
                        + " (mentor, 4 Dec 2026). The rows are unchanged. +115 from 4 Dec 2026 evening: hood J fitted (first logged as F),"
                        + " POLLEN and NECTAR both going in on video with +80 over the +35 (mentor). +195 from 6 Dec"
                        + " 2026, hood J: Basic Drive at RIGHT_START, 51 to 52 in, 3 POLLEN and 1 NECTAR a volley, feed 2600,"
                        + " about 15 of 16 in with the operator's trim at +80 over the +115, by far the best of +0 to"
                        + " +80 (mentor; logs/2026-12-06-20245-RC, Basic Drive 4). +140 from 6 Dec 2026 afternoon:"
                        + " with the launch guide's leaves fitted, 52 in at +195 (about 1720) shot high and the mentor"
                        + " trimmed to about -50 (L1678 at 53 in); +140 gives about 1668 at 52 in, Brady's best 1665"
                        + " (5 Dec, Launch Test), with trim 0 (mentor; LAUNCHING DATA Test 4). +150 from 6 Dec 2026 evening,"
                        + " with the feed at 2600: a NECTAR in the middle of a volley went low at +140 with trim -10"
                        + " (about 1665; PPNP 26 of 28, both misses the NECTAR, low) and went in at trim +10 (about"
                        + " 1685; PPNP 24 of 24), and POLLEN alone held at 1685 (38 of 40, 2 high); +150 is that"
                        + " +10 with trim 0, about 1685 at 53 in (mentor, Basic Drive; LAUNCHING DATA Tests 5 to 7)."
                        + " +65 from 6 Dec 2026 night, hood K fitted (J could not make 40 in at any trim), no leaves,"
                        + " feed 2600: POLLEN 36 of 36 at 53 in and 32 of 32 at 40 in, both at trim -85 over +150 (about"
                        + " 1600 and 1560); at +150 K's POLLEN went high at 40 in (34 of 40). The table's rise from 40 to"
                        + " 53 in fits K as it is (mentor, Basic Drive, on the battery; LAUNCHING DATA Tests 9, 15, 16)."
                        + " An Auto's 4-POLLEN volley takes the same +65 (it kept +115 on J). NECTAR on K at +65 is"
                        + " still to be measured (doc/robot-todo.md)",
                () -> {
                    LaunchSpeedTable.robotOffsetTicksPerSecond = 65.0;
                    LaunchSpeedTable.pollenOnlyOffsetTicksPerSecond = 65.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "Speed table rows from hood K alone, each the speed sent less the +65 offset above (mentor, 7 Dec 2026:"
                        + " build the table only from what was measured on K). 35 in 1560 sent, good as it was; 40 in 1570,"
                        + " +10 asked; 46 in 1577, +10 asked over the 1567 it then sent; 53 in 1600, POLLEN 36 of 36 (6 Dec"
                        + " night, LAUNCHING DATA Test 16); 60 in 1643, -30 asked. Straight lines between; every farther shot"
                        + " takes 60 in's (LaunchSpeedTable.capRangeIn). The shared rows (18 Nov, an older hood) are 19429's",
                () -> {
                    LaunchSpeedTable.row1RangeIn = 35.0;
                    LaunchSpeedTable.row1TicksPerSecond = 1495.0;
                    LaunchSpeedTable.row2RangeIn = 40.0;
                    LaunchSpeedTable.row2TicksPerSecond = 1505.0;
                    LaunchSpeedTable.row3RangeIn = 46.0;
                    LaunchSpeedTable.row3TicksPerSecond = 1512.0;
                    LaunchSpeedTable.row4RangeIn = 53.0;
                    LaunchSpeedTable.row4TicksPerSecond = 1535.0;
                    LaunchSpeedTable.row5RangeIn = 60.0;
                    LaunchSpeedTable.row5TicksPerSecond = 1578.0;
                    LaunchSpeedTable.row6TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row7TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row8TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row9TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row10TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row11TicksPerSecond = Double.NaN;
                    LaunchSpeedTable.row12TicksPerSecond = Double.NaN;
                });
        differs(RobotIdentity.TEAM_20245,
                "Launcher feedforward F 15.0, from 14.65 (tuned 4 Nov, before the new launcher): from a spin-up"
                        + " from 0 the wheels sat one step (20 ticks/s) under target at 1 s and the Auto's first preload"
                        + " met them 20 to 35 under; at 15.0 on target by 1 s, overshoot 45-65 from rest, gone by 1 s"
                        + " (mentor, 6 Dec 2026 night; Bench: Launch Test 18:53, three spin-ups each)",
                () -> LauncherSubsystem.velocityF = 15.0);
        differs(RobotIdentity.TEAM_20245,
                "NECTAR boost +100, from +55: R-Solo's NECTAR from NECTAR_LEFT_CATCH (about 45 in) went in low"
                        + " with the wheels at 1620-1640 of 1620 asked (mentor, 6 Dec 2026, 18:25 and 19:04). The"
                        + " operator's Cross in TeleOp follows the boost rows by range, this number only where they give none",
                () -> LauncherSubsystem.nectarBoostTicksPerSecond = 100.0);
        differs(RobotIdentity.TEAM_20245,
                "Automatic NECTAR boost on while the lane holds our own NECTAR, by range from the boost rows"
                        + " (the next line); +100 where the rows give none,"
                        + " as the operator's Cross (mentor, 7 Dec 2026)",
                () -> LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0);
        differs(RobotIdentity.TEAM_20245,
                "NECTAR boost rows, hood K (mentor, 7 Dec 2026): 35 in +100 (POLLEN and NECTAR in), 40 in +80 and 45 in"
                        + " +70 from the drive team's PPNP trims; 60 in +20, which looked right on K; 53 in +50, the mentor's"
                        + " pick between them, to check. Straight lines between; held at +20 past 60 in (the cap). The 50 and"
                        + " 62 in rows from before K (LAUNCHING DATA, 6 Dec) are gone",
                () -> {
                    LauncherSubsystem.nectarBoostRow5TicksPerSecond = 100.0;
                    LauncherSubsystem.nectarBoostRow1TicksPerSecond = 80.0;
                    LauncherSubsystem.nectarBoostRow2TicksPerSecond = 70.0;
                    LauncherSubsystem.nectarBoostRow3RangeIn = 53.0;
                    LauncherSubsystem.nectarBoostRow3TicksPerSecond = 50.0;
                    LauncherSubsystem.nectarBoostRow4RangeIn = 60.0;
                    LauncherSubsystem.nectarBoostRow4TicksPerSecond = 20.0;
                });
        differs(RobotIdentity.TEAM_20245,
                "A LaunchAll waits for the robot at its spot: no gate on the approach. On hood K the shots"
                        + " went in standing still in TeleOp, and the volleys that opened the gate with the robot"
                        + " still rolling (5.8 and 6.0 in from the path end) missed (mentor, 6 Dec 2026 night)",
                () -> LaunchCards.launchOnApproach = false);
        differs(RobotIdentity.TEAM_20245,
                "Turret turns all the way round: no firing arc (180 each side), so it takes the shortest way to"
                        + " any aim, behind the robot included, and nothing holds a fire for the arc. With hood J the"
                        + " ball clears the robot in every direction (mentor, 4 Dec 2026); the turret has no cables",
                () -> {
                    TurretSubsystem.arcLeftDeg = 180.0;
                    TurretSubsystem.arcRightDeg = 180.0;
                });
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
