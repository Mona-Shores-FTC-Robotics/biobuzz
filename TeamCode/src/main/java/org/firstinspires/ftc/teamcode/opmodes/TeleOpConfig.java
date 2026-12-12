package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.controls.ControlScheme;
import org.firstinspires.ftc.teamcode.controls.Input;

/**
 * The TeleOp's driver-facing knobs, in one Panels class: the FLOWER pick button, speeds, aim trim,
 * the fire gates, chassis aim and the launch-spot button. A mechanism's own constants (powers,
 * launcher speed, the FLOWER pick's distances) stay on the class that owns the mechanism.
 *
 * <p>Edit in Panels while someone drives, then write the values the drivers like back here:
 * Panels edits are lost on restart. Every value is guarded where it is read, so a typo gives a
 * timid robot, never a runaway one. All of these are written to the match log at PLAY
 * ({@code Tunables}).
 */
@Configurable
public final class TeleOpConfig {

    private TeleOpConfig() {
    }

    /**
     * The driver's FLOWER pick button: any face button or D-pad direction. Whatever was there
     * swaps onto Cross. Anything else is ignored and the pick stays on Cross. Read at INIT.
     */
    public static Input flowerPickButton = ControlScheme.DEFAULT_FLOWER_PICK;

    /**
     * Everyday driving: the sticks are multiplied by this, and no wheel gets more than this
     * ({@code WheelPowerCap}). Full power, with the acceleration limit on. Clamped to [0, 1], NaN
     * stops.
     *
     * <p>1.0 since 5 Nov 2026, the drive team's call: turbo (R1, full power) is gone and its speed
     * is now normal, and the old normal (0.76) is now {@link #slowSpeed}. History: 0.6 until 29 Oct,
     * then 0.8 (which saturated to nearly full power on diagonals before the wheel cap), 0.7 on
     * 4 Nov, 0.76 on 5 Nov, with turbo at 1.0 on R1.
     */
    public static double normalSpeed = 1.0;

    /**
     * Stick multiplier and wheel cap while slow (L1) is held, for lining up: this fraction of full
     * power in every direction and while turning. Clamped to [0, 1].
     *
     * <p>0.76 since 5 Nov 2026: the old normal speed, the drive team's call when turbo became
     * normal. Before that slow was 0.38 (0.25 on 4 Nov did not strafe on 20245: a mecanum strafe
     * needs more wheel power than a straight drive to overcome the rollers).
     */
    public static double slowSpeed = 0.76;

    /** Degrees one trim press moves the aim. Clamped to [0, 5]. */
    public static double trimStepDeg = 1.5;

    /**
     * Degrees one aim trim press moves the aim while the operator holds the fine-trim button
     * (Circle). Clamped to [0, 5], as {@link #trimStepDeg}.
     */
    public static double trimFineStepDeg = 0.5;

    /**
     * The most aim trim the D-pad can set, degrees either way. 180 (mentor, 18 Nov 2026): the trim
     * also corrects a turret zeroed off its mark, of any size, and the firing arc is centred on it
     * ({@code TurretArc}). A press past it stops at it. Clamped to [0, 180]; NaN or negative is
     * the default, 180.
     */
    public static double maxAimTrimDeg = 180.0;

    /**
     * The launcher's speed when it idles (toggled off, or a Square press's keep-spinning time is
     * up), ticks per second. 0 stops it. Never above the launch speed
     * ({@code LauncherSubsystem.targetTicksPerSecond}, or the speed table's). It applies from the
     * first idle on: at PLAY the launcher is stopped until something spins it up.
     *
     * <p>1000 since 13 Nov 2026, the mentor's call after trying it on the robot: the wheels only
     * have to climb from 1000 to the launch speed, so the gate opens sooner after a press (at
     * Belding, with 0, the launcher was not yet at speed on arrival in 42 of 72 Square volleys).
     * The cost is the battery the wheels draw while idling, not measured. Was 0.
     *
     * <p>1495 since 20 Nov 2026, the mentor's call: the speed table's lowest row
     * ({@code LaunchSpeedTable.row1TicksPerSecond}), so from the close end the launcher is already
     * at launch speed and from further out it only climbs to 1590–1795. Never past the launch speed
     * ({@code applyLauncher} caps it). Was 1000; try it on the robot and watch the battery.
     */
    public static double launcherIdleTicksPerSecond = 1495.0;

    /**
     * After a Square press ends ({@link HiveFace}), the launcher stays at launch speed this many seconds
     * before it idles ({@link LauncherOwner}), so a Square pressed again or the driver's Circle
     * finds it at speed: the first ball then leaves in about 0.8 s, not 1.5 s (#497, Belding). 3 s
     * is a starting point, <b>not measured</b>; the launcher at speed draws about 3 A. Clamped to
     * [0, 10]; 0 or NaN idles it the moment Square is let go (the rule of 7 Nov 2026).
     */
    public static double launcherKeepSpinningAfterSquareS = 3.0;

    /**
     * Ticks per second one launcher trim press moves the launch speed. Clamped to [0, 200]. The
     * trim lasts the OpMode; the launch speed it trims is {@code LauncherSubsystem.targetTicksPerSecond}.
     * 5 (mentor, 4 Dec 2026: small steps in a match; it was 25).
     */
    public static double launcherTrimStepTps = 5.0;

    /**
     * Ticks per second one launcher trim press moves the launch speed while the operator holds the
     * fine-trim button (Circle). Clamped to [0, 200], as {@link #launcherTrimStepTps}. 25, bigger than the plain
     * step (5), so Circle held is the quick way to move the launch speed a lot (mentor, 4 Dec 2026).
     */
    public static double launcherTrimFineStepTps = 25.0;

    /**
     * The most launch speed trim the D-pad can set, ticks per second either way (mentor, 18 Nov
     * 2026). A press past it stops at it. Clamped to [0, 500]; NaN or negative is the default, 500
     * (mentor, 4 Dec 2026: 150 was not low enough on 20245 with its new transfer; it was 150).
     */
    public static double maxLauncherTrimTps = 500.0;

    /**
     * The speed table follows the range during a feed too, so a volley fired while the robot moves
     * goes at the speed for where each ball leaves, not for where the feed started. Off (the rule
     * since the table came in): the launch speed is held from the moment the gate opens until the
     * feed ends. In the 19 Nov 2026 logs on 19429 a Circle pressed at 48 in held 1507 ticks/s while
     * the driver drove to 52–55 in, where the table gives 1530–1550.
     *
     * <p><b>A test switch, not measured.</b> With it on, each change the table makes mid-feed (a
     * step of at least half the launcher's tolerance) reseeds the shot detector's level, so a shot
     * taken while it reseeds can go uncounted, and the lane's count with it. Each mid-feed change
     * is logged ("speed table … during the feed"); compare the shot count with the video and the
     * hits with the off runs. Read every loop. TeleOp only: an Auto's {@code LaunchAll} picks its
     * speed once, from where it stops.
     */
    public static boolean speedTableDuringFeed = false;

    /**
     * The intake runs all match unless something else asks: from PLAY, as in an Auto. The roller
     * slows to hold the last piece and the prefeed stops by themselves when the lane is full, and
     * both start again when a shot makes room; either L2 reverses it while held; a FLOWER pick or
     * GARDEN gather runs it itself. R2 on either pad runs it while held, which with this on changes
     * nothing (mentor, 7 Nov 2026: until then the operator's R2 was a toggle, and 19429's operator
     * turned the intake off by accident 12 times in one 104 s run on 6 Nov). Off, to save battery:
     * the intake runs only while someone holds R2.
     */
    public static boolean intakeAlwaysOn = true;

    /**
     * Enforce the at-speed gate: a feed starts only once the launcher is at launch speed (it never
     * cuts a feed already running). On since 1 Nov 2026, the mentor's call from that day's match
     * logs on 20245: in shadow mode, fire opened the gate with the launcher idle (eleven presses in
     * one run) or still recovering from an unjam (820 of 1575 ticks/s), and those shots fell short.
     */
    public static boolean enforceAtSpeedGate = true;

    /**
     * The at-speed gate gives up ({@link SpeedGiveUp}): a fire held with the launcher spinning but not
     * at speed waits at most this long, s, then feeds anyway for the rest of the press, and the light
     * flashes orange while it waits or feeds slow. Mentor, 8 Dec 2026, from 7 Dec's right-flywheel
     * stalls (both robots, turret left, the wheel overshooting for 6 s after): the robot must never
     * sit on a held Circle. A press that spun the launcher up from idle still waits for speed. NaN or
     * negative: waits as long as held (the gate as before).
     */
    public static double atSpeedGiveUpS = 0.5;

    /**
     * How often a TeleOp reads the battery for the launcher's F and the feeder's power, ms: 1000
     * shared, as every Autonomous always does. A robot whose volleys start hot gets a shorter one
     * on its {@code RobotDifferences} line (20245's, 12 Dec 2026), with {@link #batterySteadyReadings};
     * the launcher then also looks at its F this often. Each read is a hub round trip. Read every
     * loop, so a Panels edit applies at once. Limited to 100..1000; NaN counts as 1000
     * ({@link #batteryEveryMsNow()}).
     */
    public static double batteryEveryMs = 1000.0;

    /**
     * How many of the latest battery readings a TeleOp's compensation takes the highest of
     * ({@code VoltageCompensation.Steady}): 2 shared, as every Autonomous always does. More readings
     * hold the battery's standing level through a drive, so F is already right as the robot stops
     * to fire. Limited to 2..{@code Steady.MAX_READINGS} ({@link #batterySteadyReadingsNow()}).
     */
    public static int batterySteadyReadings = 2;

    /** {@link #batteryEveryMs}, guarded: 100..1000, 1000 for NaN. */
    public static double batteryEveryMsNow() {
        double ms = batteryEveryMs;
        if (Double.isNaN(ms)) return 1000.0;
        return Math.max(100.0, Math.min(1000.0, ms));
    }

    /** {@link #batterySteadyReadings}, guarded: 2..{@code Steady.MAX_READINGS}. */
    public static int batterySteadyReadingsNow() {
        return Math.max(2, Math.min(org.firstinspires.ftc.teamcode.util.VoltageCompensation.Steady.MAX_READINGS,
                batterySteadyReadings));
    }

    /**
     * Enforce the aim gate: a feed starts only with the aim within {@link #aimToleranceDeg}, for
     * every Circle press (and always for one that turns the robot, {@code CirclePress}). The aim is the camera's when it saw our
     * CELL in the last {@code TurretAimer.SIGHTING_FRESH_MS}, else odometry's; with neither it is
     * unknown and never blocks. On since 18 Nov 2026 (mentor), with Circle firing while the turret
     * aims.
     */
    public static boolean enforceAimGate = true;

    /**
     * Enforce the turret's firing arc on the TeleOp's feeds ({@code TurretArc#allowsFeed}): no fire
     * button feeds, and a feed already going stops, while the turret, or in AIM its aim, is behind
     * the arc. Off, the TeleOp feeds wherever the turret points and leaves the call to the driver;
     * the turret still holds at the arc's edge rather than turn through the robot's back, and an
     * Auto always enforces the arc. Either way, the robot's indicator light is orange while the turret
     * or its aim is outside the arc, and flashes orange while a fire is held there ({@code ArcLight}). On by default; a robot whose drivers fire past it gets a line in
     * {@code RobotDifferences}.
     */
    public static boolean enforceFiringArc = true;

    /**
     * Circle with the turret AIMing and the CELL behind its firing arc: the robot turns just far
     * enough for the aim to come {@link #arcTurnMarginDeg} inside the arc, the turret swings onto the
     * CELL, and the shot goes ({@link ArcTurn}). The feed waits for the aim to be inside, whatever
     * {@link #enforceFiringArc} says, and the robot's light stays out of it: no steady orange, and no
     * flash or rumble for a press the turn is sorting out. The light only flashes when a fire is
     * refused and nothing turns (the right stick took the turn back, or no aim). Moving the right
     * stick after the press hands the turn back, as the LOCKED chassis aim does.
     *
     * <p>Off: the rule until 20 Nov 2026, the steady orange light outside the arc and a refusal (or,
     * with the arc not enforced, a shot into the robot). The turn uses the chassis aim's
     * {@link #chassisAimKp}, {@link #chassisAimMinTurn} and {@link #chassisAimMaxTurn}. On (mentor,
     * 20 Nov 2026: the orange light was gaudy and broke up normal driving), <b>not yet driven</b>.
     */
    public static boolean circleTurnsIntoArc = true;

    /**
     * {@link #circleTurnsIntoArc}: how far inside the arc's edge the turn stops, degrees, so a robot
     * that drifts does not put the aim straight back outside. 10 is a starting point, <b>not
     * measured</b>. Kept below half the narrower side of the arc; NaN or negative is 0, the edge.
     */
    public static double arcTurnMarginDeg = 10.0;

    /**
     * {@link #circleTurnsIntoArc}'s give-up: a Circle held in AIM with the aim still outside the
     * firing arc this long, s, lifts the arc for the rest of the press, so the turret swings the rest
     * of the way round and the shot goes, as Square shooting anywhere does (mentor, 9 Dec 2026: a
     * robot that cannot turn, pinned or stuck, must never sit on a held Circle). The clock counts only
     * while the aim is outside the arc, and starts again if it comes inside; every other feed gate
     * stays. 1 s is the mentor's pick, <b>not measured</b> against a full turn (a CELL straight behind
     * turns about 95 degrees before it is inside 85 at {@link #chassisAimMaxTurn}). NaN or negative:
     * waits as long as held.
     */
    public static double arcTurnGiveUpS = 1.0;

    /**
     * The Fruitport controls, one Panels switch (mentor, 9 Dec 2026: for a turret that does not shoot
     * well all the way round). On:
     * <ul>
     *   <li>the TeleOp keeps a firing arc of {@link #fruitportArcDeg} either side of the aim trim, in
     *       place of the turret's own ({@code TurretSubsystem.arcLeftDeg}, {@code arcRightDeg}, which
     *       an Auto keeps): the turret holds at its edge, no fire feeds behind it, and the driver's
     *       Circle turns the CELL to {@link #fruitportArcMarginDeg} inside it
     *       ({@link #circleTurnsIntoArc}), giving up after {@link #arcTurnGiveUpS};</li>
     *   <li>the driver's Square shoots anywhere instead of facing the HIVE ({@link HiveFace}): a Circle
     *       press with no arc, the turret taking the shortest way round and the robot never turning
     *       for it (LOCKED, it turns onto the CELL as Circle does), every other feed gate kept.</li>
     * </ul>
     * Off, the shared value: neither (the turret's own arc, 180 on both robots, and Square faces the
     * HIVE). Read every loop, so a flip in Panels takes effect at once; the Controls page's Square
     * label follows it from the next INIT.
     */
    public static boolean fruitportControls = false;

    /** {@link #fruitportControls}: the TeleOp's firing arc, degrees either side; Fruitport ran 90. Clamped to [0, 180]. */
    public static double fruitportArcDeg = 85.0;

    /** {@link #fruitportControls}: the arc turn's margin in place of {@link #arcTurnMarginDeg}, so Circle turns the CELL to 80. */
    public static double fruitportArcMarginDeg = 5.0;

    /**
     * {@link #fruitportControls}: the turret tracks the CELL past the TeleOp's firing arc, all the way
     * round by the shortest way, instead of holding at the arc's edge. The arc still gates every feed
     * and Circle still turns the robot to bring the CELL inside it; only the turret is no longer held
     * to it. So Square's shot anywhere and Circle's give-up ({@link #arcTurnGiveUpS}) find the turret
     * already on the CELL, and a CELL passing behind the robot is followed across the back, not by a
     * swing across the front from one edge to the other. Without a TeleOp arc
     * ({@link #fruitportControls} off) it does nothing: the turret's own limits are never lifted.
     * Off shared; 19429's by its {@code RobotDifferences} line (mentor, 10 Dec 2026), <b>not yet
     * driven</b>. Read every loop.
     */
    public static boolean turretTracksPastArc = false;

    /** The TeleOp's firing arc this loop, degrees either side: {@link #fruitportArcDeg} with {@link #fruitportControls}, else NaN (the turret's own). */
    public static double teleOpArcDeg() {
        return fruitportControls ? fruitportArcDeg : Double.NaN;
    }

    /** Whether the driver's Square shoots anywhere this loop ({@link #fruitportControls}) rather than facing the HIVE. */
    public static boolean squareShootsAnywhere() {
        return fruitportControls;
    }

    /** The arc turn's margin this loop: {@link #fruitportArcMarginDeg} with {@link #fruitportControls}, else {@link #arcTurnMarginDeg}. */
    public static double arcTurnMarginDegNow() {
        return fruitportControls ? fruitportArcMarginDeg : arcTurnMarginDeg;
    }

    /**
     * Basic Drive starts at PLAY with the turret aiming (AIM) rather than LOCKED straight ahead, on
     * a robot whose turret aims ({@code TurretSubsystem.lockedForward} off: both robots). Nothing in a
     * match toggles it since 10 Dec 2026 (mentor: the operator's Triangle, held by accident, lost
     * matches), so a robot whose turret fails is put LOCKED by turning this off in Panels before PLAY.
     * On since 18 Nov 2026 (mentor).
     */
    public static boolean startTurretAiming = true;

    /**
     * Enforce the aim gate while the driver's chassis aim (Circle) is turning the robot, whatever
     * {@link #enforceAimGate} says: the feed starts only once the robot is within
     * {@link #aimToleranceDeg} of the CELL, so an early shot waits rather than goes wide. On since 7 Nov 2026 (mentor), with the chassis aim
     * camera first ({@code ChassisAimTarget}). An unknown aim never blocks.
     */
    public static boolean chassisAimGate = true;

    /** How far off our CELL a shot may be aimed and still pass the aim gate, degrees. */
    public static double aimToleranceDeg = 3.0;

    /**
     * The full-load rule ({@link FeedHold}): a driver's fire waits to start its feed until the lane
     * reads full ({@code colorSensor.full()}, the light's green), so a volley carries 4. Held past
     * {@link #fullLoadGiveUpS} it fires what is there, and in the last {@link #fullLoadOffLastS} of
     * TeleOp it never waits. The intake keeps taking in meanwhile, so the driver can press Circle
     * while the last piece comes in and the volley goes the moment the lane fills. Fruitport (21 Nov
     * 2026): 3.1 pieces a volley on 20245 and 2.6 on 19429. <b>Off</b>: a switch to try in practice;
     * the light's green says the same with the rule off (doc/drive-team-cycle-playbook.md).
     */
    public static boolean fullLoadGate = false;

    /**
     * {@link #fullLoadGate}: how long a fire is held back for a lane not yet full, seconds; then it
     * fires what is there. NaN or negative: it waits as long as the button is held.
     */
    public static double fullLoadGiveUpS = 1.0;

    /** {@link #fullLoadGate}: the last this-many seconds of TeleOp, a fire never waits for a full lane. */
    public static double fullLoadOffLastS = 10.0;

    /**
     * Hold a driver's fire while the camera sees our end's CELL down ({@link OurCell}), where a volley
     * is wasted (a CELL is scored only from its own end; the down one takes nothing). An unseen CELL
     * never holds, and held past {@link #downCellGiveUpS} it fires anyway (the camera can be wrong).
     * <b>Off</b>: a switch to try with the one-end-per-robot strategy; the Match page's OUR CELL line
     * shows the same with it off.
     */
    public static boolean holdFireAtDownCell = false;

    /** {@link #holdFireAtDownCell}: how long a fire is held back at a down CELL, seconds; NaN or negative: as long as held. */
    public static double downCellGiveUpS = 1.0;

    /**
     * The practice readout ({@link CycleReadout}): the Match page opens with the last pick-up
     * ("PICK-UP 2.4 s (4 in)"), the last cycle ("CYCLE 11.2 s · 4 balls") and its split, and the
     * session's best and median, each the moment it ends, timed as {@code read_logs.py cycles}
     * times them. For the cycle drill (doc/drive-team-cycle-playbook.md). <b>Off</b>, so a match's
     * Match page is unchanged; the match log's "practice:" lines are written either way.
     */
    public static boolean practiceReadout = false;

    /**
     * At TeleOp's PLAY the launcher spins to its idle ({@link #launcherIdleTicksPerSecond}) at once,
     * rather than waiting for the first fire press to spin it up from 0. Fruitport (21 Nov 2026):
     * the first Circle of TeleOp found the wheels at 0 in 7 of 7 of 19429's matches and 5 of 8 of
     * 20245's, about 1.3 s of spin-up each. The idle is what the wheels go to after the first
     * press anyway. <b>On</b>, not yet seen on the robot; off restores the old start.
     */
    public static boolean idleAtPlay = true;

    /**
     * The driver's Square ({@link HiveFace}): when it is done turning, our near CELL sits this many
     * degrees off the robot's forward, + left, so the chassis-mounted Limelight sees at least two of
     * the CELL's tags (one tag cannot say where along the row it is, so the shot waits for two).
     * <b>Not measured</b>: 0 faces the CELL square on; set it on the robot to the angle where two
     * tags stay in view ({@code doc/robot-todo.md}). Clamped to [-30, 30]; NaN is 0. Read every loop.
     */
    public static double squareFaceOffsetDeg = 0.0;

    /**
     * Square: an odometry turn that ends with the camera seeing none of the CELL's tags waits this
     * long, seconds, before it searches ({@link HiveFace}): the pose is off. 0.5 s is a starting
     * point, <b>not measured</b> (the Limelight's frames reach the loop within about 0.1 s).
     * Clamped to [0, 3]; NaN is 0.5.
     */
    public static double squareSearchAfterS = 0.5;

    /**
     * Square's search sweeps this many degrees either side of the heading where it began, until a
     * tag shows. 45 is a starting point, <b>not measured</b>; with no pose at all the HIVE can be
     * anywhere, so it is wide. Clamped to [5, 180]; NaN is 45.
     */
    public static double squareSearchSpanDeg = 45.0;

    /**
     * Square's search turns no faster than this power, so the Limelight's frames keep up and a tag
     * coming into view is not swept past. Lifted to {@link #chassisAimMinTurn}, the least that turns
     * the robot (19429: 0.14 did not, 0.28 did). 0.3 is a starting point, <b>not measured</b>.
     * Clamped to [chassisAimMinTurn, chassisAimMaxTurn].
     */
    public static double squareSearchTurn = 0.3;

    /**
     * Square: a new camera frame moves the heading the robot faces only when it disagrees with it by
     * more than this, degrees ({@link HiveFace}). Why (mentor, 9 Dec 2026: the robot wiggled after Square
     * was held, "it has to be rock solid for the shot"): the bearing jitters by about a degree from frame to
     * frame, and steering on every frame kept the robot moving. The turret aims the last degrees. 2 is a
     * starting point, <b>not measured</b>. Clamped to [0, 10]; NaN is 2.
     */
    public static double squareReaimDeg = 2.0;

    /**
     * Square feeds only while the robot turns slower than this, degrees a second, and has settled on the
     * CELL ({@link HiveFace}): a shot from a turning chassis is not a steady shot. 10 is a starting point,
     * <b>not measured</b>. 0 or NaN: no limit on the turn rate (settled still applies).
     */
    public static double squareFeedMaxTurnDegPerSec = 10.0;

    /**
     * A drive stick already off centre when the FLOWER pick or the GARDEN gather is pressed
     * does not cancel the press until it has been centred once, or has stayed off centre this many
     * seconds after the press ({@link FreshSticks}); a stick moved after the press cancels at once,
     * as ever. 0.6 s is a starting point, <b>not measured</b>: at Belding the stick was moving at
     * 50 of the 51 Square presses cancelled within 0.1 s (#495). Clamped to [0, 2]; 0 or NaN is
     * the old rule, any stick cancels at once.
     */
    public static double staleStickCancelsAfterS = 0.6;

    /** Chassis aim: turn power per radian of heading error. A starting point, not a measurement. */
    public static double chassisAimKp = 1.0;

    /**
     * Chassis aim: the least turn power it asks for outside half the aim tolerance, so it keeps
     * turning onto the CELL instead of stalling a few degrees short ({@code ChassisAimTurn}). On
     * 19429 (19 Nov 2026 logs) 0.14 or less did not rotate the robot and 0.28 always did; 0.2 is a
     * starting point between them, to be tuned in Panels: raise it until the robot creeps onto the
     * CELL, lower it if it swings past. Clamped to [0, chassisAimMaxTurn].
     */
    public static double chassisAimMinTurn = 0.2;

    /** Chassis aim: the most turn power it may ask for. Clamped to [0, 1]. */
    public static double chassisAimMaxTurn = 0.5;

    /**
     * The TeleOp stops launching this many seconds before its own 2:00 ({@link MatchEnd}): from
     * then the feeder does nothing and the launcher spins down to 0 until stop is pressed. G404:
     * no powered movement after the end of TELEOP; §10.5: anything scored after 0:00 may be
     * penalized. 1.0 s (Fruitport, 21 Nov 2026): the field read 0:00 at 119.8 to 120.3 s on the
     * robot's TeleOp clock, and a ball takes about 0.4 to 0.5 s from gate to air. Clamped to
     * [0, 10]; NaN or negative is 0, never a later stop.
     */
    public static double matchEndMarginS = 1.0;

    /**
     * On: the TeleOp stops launching at the end of the match ({@link #matchEndMarginS}). Off by
     * default (mentor, 23 Nov 2026): a late shot is rarely called, and stopping at 1:59 gives up
     * a last volley that can still score; the drive team presses stop at 0:00 (G404). Turn it on
     * in Panels to try it.
     */
    public static boolean stopLaunchingAtMatchEnd = false;

    /**
     * Heading lock (the driver's R1, held; {@code HeadingLock}): inside this many degrees of an
     * axis the left stick drives straight along it, at the stick's full magnitude; outside, it
     * passes through. 20 is a starting point, <b>not measured</b>. Clamped to [0, 45]; NaN or
     * negative is 0, no snap.
     */
    public static double headingLockConeDeg = 20.0;

    /**
     * Heading lock: the headings it snaps to, degrees apart. 90 is the field's cardinals (0, 90,
     * 180, 270); 45 adds the diagonals. Rounded to a whole fraction of a turn, 15 to 180; NaN or
     * not positive is 90.
     */
    public static double headingLockStepDeg = 90.0;

    /**
     * Heading lock: turn power per radian of heading error. A starting point, <b>not measured</b>,
     * a little stiffer than {@link #chassisAimKp}, since the lock holds against the driver's strafe.
     * Clamped to [0, 10].
     */
    public static double headingLockKp = 1.2;

    /**
     * Heading lock: turn power taken off per radian/s of turn rate (the Pinpoint's), to damp the
     * swing onto the heading. 0 (P only) until a run shows it overshoots. Clamped to [0, 2].
     */
    public static double headingLockKd = 0.0;

    /**
     * Heading lock: the least turn power outside {@link #headingLockStopDeg}, so it does not stall
     * short; as {@link #chassisAimMinTurn}, which 19429 measured (0.14 did not turn, 0.28 did).
     * Clamped to [0, headingLockMaxTurn].
     */
    public static double headingLockMinTurn = 0.2;

    /** Heading lock: the most turn power it asks for. Clamped to [0, 1]. */
    public static double headingLockMaxTurn = 0.6;

    /**
     * Heading lock: inside this many degrees of the target it asks for no turn, so the floor
     * cannot rock it across the heading. Clamped to [0, 10].
     */
    public static double headingLockStopDeg = 1.5;
}
