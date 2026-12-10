package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.controls.Action;
import org.firstinspires.ftc.teamcode.controls.ControlScheme;
import org.firstinspires.ftc.teamcode.controls.Controls;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.controls.Input;
import org.firstinspires.ftc.teamcode.controls.IntakeArbiter;
import org.firstinspires.ftc.teamcode.controls.LongPress;
import org.firstinspires.ftc.teamcode.localization.HiveFieldPoints;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.firstinspires.ftc.teamcode.localization.ResetPositions;
import org.firstinspires.ftc.teamcode.localization.StartPosition;
import org.firstinspires.ftc.teamcode.localization.StartPositions;
import org.firstinspires.ftc.teamcode.subsystems.FeedGateSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeederSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IndicatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretAim;
import org.firstinspires.ftc.teamcode.subsystems.TurretArc;
import org.firstinspires.ftc.teamcode.subsystems.TurretEncoder;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.vision.CellSighting;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.HiveCellState;
import org.firstinspires.ftc.teamcode.vision.HiveTracker;
import org.firstinspires.ftc.teamcode.vision.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The match TeleOp: read the gamepads by {@link Action}, tell the subsystems what you want,
 * report. {@link RobotCentricTeleOp} is the same OpMode driving robot-centric, for a match where
 * the Pinpoint's heading cannot be trusted; it is in the Utility menu so nobody picks it by
 * mistake. There is no field / robot-centric button.
 *
 * <h2>Controls</h2>
 *
 * <p>Which input does what is {@link ControlScheme}, one layout for both teams. Both people run
 * the intake (R2, hold) and unjam (L2, hold), the driver winning when both press
 * ({@link IntakeArbiter}); unjam on either pad also reverses the feeder. The intake runs all match
 * from PLAY ({@code TeleOpConfig.intakeAlwaysOn}), so R2 changes nothing unless that is switched
 * off to save battery; there is no toggle to turn it off by accident. It stops taking in while the
 * lane is full and starts again when a shot makes room; the driver's R2, held, takes in past a
 * full reading (for a false full), and the operator's does not. The Driver Station's Controls page (Share) and the
 * printed cheat sheet are both generated from the layout. Nothing here names a button.
 *
 * <p>Buttons do what is asked at once. Fire feeds the moment it is held: the checks a shot could
 * wait for ({@link FireGates}: launcher at speed, aim on our CELL) run every loop and are logged
 * with every fire press, but block nothing until their flag in {@link TeleOpConfig} is turned on.
 *
 * <p>Moving a drive stick cancels the driver's automatic routines: the FLOWER pick
 * ({@link FlowerPicker}, which stows the stick and idles the intake as it stops) and the GARDEN
 * gather ({@link GardenGather}) on either stick, one of them at a time, and the chassis aim on the
 * right stick, since the left stick keeps driving under it. Square ({@link HiveFace}) takes only the
 * heading: the left stick drives under it and the right stick's turn is ignored while it is held.
 *
 * <p>The launcher ({@link LauncherOwner}): letting go of Square means "done shooting", so the
 * launcher idles when a Square press ends, whoever spun it up. Without Square, a launcher that
 * Circle spun up stays at launch speed.
 * There is no spin up / idle toggle in a match (mentor, 4 Dec 2026): the idle speed
 * ({@code TeleOpConfig.launcherIdleTicksPerSecond}) made it unused.
 *
 * <h2>Aiming</h2>
 *
 * <p>The turret starts at PLAY aiming when it can ({@code TeleOpConfig.startTurretAiming}, on a
 * robot whose turret is not {@code lockedForward}), else LOCKED straight ahead (the mode is large on
 * the Match page). AIM is at our CELL ({@link TurretAimer}: left half of the field, left CELL; right half, right
 * CELL). No match button changes it: the operator's Triangle did until students held it by accident
 * (mentor, 10 Dec 2026), and it is now bench-only ({@code ControlScheme.BENCH_ONLY}), so the hold below
 * never fires here.
 *
 * <p>The driver's Square, held ({@link HiveFace}; mentor, 7 Dec 2026), replaces the fixed launch
 * spots it drove to until then: the robot turns to face the CELL the turret aims at, a set angle off
 * forward ({@link TeleOpConfig#squareFaceOffsetDeg}) so the chassis-mounted Limelight sees at least
 * two of its tags, and shoots from where it is once the camera has a fresh range from them and the
 * turret is on the CELL at speed. The camera's bearing steers it while it sees the CELL, the
 * odometry's with a referenced pose until then, and with neither, or an odometry turn that ends
 * with no tags in view, it sweeps until a tag shows. The left stick still drives. Facing the HIVE
 * gives each volley the camera's range, which the speed table was measured on, and lets still
 * camera fixes correct a pose that drifted without anyone seeing it. With the turret LOCKED it
 * only faces the HIVE; Circle shoots.
 *
 * <p>On a robot whose turret shoots well only near its forward (19429; mentor, 9 Dec 2026) the
 * TeleOp keeps a firing arc of its own ({@link TeleOpConfig#fruitportControls}, a Panels
 * switch: 85, where Fruitport ran 90): Circle in AIM turns the CELL into it ({@link ArcTurn}) and the turret holds at its
 * edge. Square there shoots anywhere instead ({@link TeleOpConfig#fruitportControls}): the same
 * press as Circle's ({@link CirclePress.Button#SQUARE}) with no arc, the turret taking the shortest
 * way round and the robot never turning for it, every other feed gate kept. An Auto keeps the
 * turret's own arc.
 *
 * <p>While LOCKED, the chassis aim trusts the camera: it turns the robot onto the UP
 * CELL of ours the camera sees, aims and ranges to where the camera last saw it when the camera is
 * not on it, and uses the odometry only with neither ({@link ChassisAimTarget}). The driver's
 * Circle follows the operator's turret mode as it goes down ({@link CirclePress}; mentor, 18 Nov
 * 2026): with the turret LOCKED (or locked forward) it turns the robot onto the CELL by the chassis
 * aim and fires from wherever the robot is, spinning up while it turns and feeding once on the CELL
 * and at speed; with the turret AIMing it fires at once (the turret points; the usual spin-up,
 * gates and feed). Letting go stops the turn and the feed; a right stick moved after the press hands
 * the turn back and ends that press's fire. The driver owns every shot: the operator has no fire
 * button (18 Nov 2026); the turret mode (AIM or LOCKED, set at PLAY) sets what Circle does. The
 * operator's trim nudges either one and stays until reset. It zeroes itself, assuming it starts a
 * match at its home mark, or taking the Auto's zero when an Auto just ran
 * ({@link org.firstinspires.ftc.teamcode.subsystems.TurretZeroPolicy}), and its home switch corrects it
 * on every pass across its mark. There is no zero button.
 *
 * <h2>Heading lock</h2>
 *
 * <p>The driver's R1, held ({@link HeadingLock}; mentor, 25 Nov 2026): the robot turns to the
 * nearest field cardinal and holds it, and the left stick near an axis drives dead straight along
 * it, for a fast cycle between pickup and launch spot. The right stick's turn is ignored while it
 * is held. A routine that drives (pick, gather), Circle's turns (chassis aim, arc turn) and
 * Square's turn win over it while they run; the stick snap stays under Circle's turn. With no heading to hold (no
 * Pinpoint, a faulted one, robot-centric) R1 only snaps the stick.
 *
 * <h2>What it reports</h2>
 *
 * <p>The Match page is a glance for the operator and the coach (mentor, 7 Nov 2026), three huge
 * lines and at most one alert: the launch trim (amber while trimmed), the launcher (READY, SPIN,
 * IDLE), the lane tracker's piece count (green while the sensor sees the lane full), and the most urgent of
 * no Pinpoint, intake off, robot-centric, Square with the turret LOCKED, FLOWER stick out. Everything else is on
 * the Robot page. The trim is on every shot, Square's included, and is felt as well as seen: one
 * rumble blip up, two down, a long buzz when D-pad down resets it to 0.
 *
 * <p>The operator's light bar is green at launch speed, amber spinning up, blue at idle, and
 * there is no rumble at launch speed (mentor, 18 Nov 2026). The match log has every fire press with
 * its launcher speed, aim error, trim, pose and gates, every trim, who ran the intake each loop,
 * and every routine a stick cancelled. Each shot the launcher counts from its speed dip is one line
 * with the range to the CELL, which is #80's speed-vs-distance table filled in from ordinary
 * driving.
 */
@TeleOp(name = "Basic Drive", group = "Drive")
public class BasicDriveTeleOp extends RobotOpMode {

    /**
     * Stick-to-robot sign conventions.
     *
     * <p><b>Expect at least one of these to be wrong the first time you run this.</b> Nobody can
     * tell from a desk which way a robot's motors are wired or which way its odometry pods count.
     * If the robot strafes the wrong way, flip {@code STRAFE_SIGN}; if it turns the wrong way, flip
     * {@code TURN_SIGN}. That is a thirty-second fix on the robot, and it is the expected first
     * result — not a bug report.
     */
    private static final double FORWARD_SIGN = -1.0;  // pushing the stick away from you is +forward
    private static final double STRAFE_SIGN  = -1.0;  // Pedro's +strafe is left; stick +x is right
    private static final double TURN_SIGN    = -1.0;  // Pedro's +turn is counter-clockwise

    /** Below this, a stick is treated as centred. Guards against drift on a worn gamepad. */
    private static final double STICK_DEADBAND = 0.05;

    /** A CELL sighting older than this is not shown on the Aim line. */
    private static final long SIGHTING_FRESH_MS = 500;

    /** The range to log with a shot when the camera does not see a CELL: the pose's, to the near-end CELL. */
    private static final double AIM_SWITCH_BAND_IN = TurretAimer.SWITCH_BAND_IN;

    /** What the turret is doing for the operator: held straight ahead, or aiming at our CELL. */
    private enum TurretMode { LOCKED, AIM }

    /** What the operator's light bar shows. */
    private enum Bar { NONE, IDLE, SPINNING, AT_SPEED }

    /** A drive stick past this cancels a routine that is driving the robot. */
    private static final double CANCEL_STICK = 0.2;

    /**
     * How long a reset (gyro, camera, pose, turret zero) must be held. A tap does nothing. 0.5 s since
     * 4 Nov 2026: 1 s felt long to the drivers.
     */
    public static final long RESET_HOLD_MS = 500;

    /** The hint while a reset is held, built once. */
    static final String KEEP_HOLDING = String.format(Locale.US,
            "Keep holding (%.1f s) to reset…", RESET_HOLD_MS / 1000.0);

    /**
     * The buzz when a reset fires: both motors (some pads answer only one), long enough to feel
     * while driving.
     */
    private static final int RESET_RUMBLE_MS = 300;
    /** The driver's buzz when the firing arc refuses a held fire button. */
    private static final int ARC_RUMBLE_MS = 150;

    /** The launch trim reset's buzz: longer than a trim press's blips, so the two never feel alike. */
    private static final int LAUNCHER_TRIM_RESET_RUMBLE_MS = 400;

    /** The launcher trim step can never be more than this, ticks per second, whatever Panels says. */
    /** Package-private: {@link LaunchTest} caps the same Panels step the same way. */
    static final double MAX_LAUNCHER_TRIM_STEP_TPS = 200.0;

    /** The trim step can never be more than this, degrees, whatever Panels says. */
    private static final double MAX_TRIM_STEP_DEG = 5.0;
    /** The aim trim's Match page line turns red past this, degrees: a trim that big is a mistake. */
    static final double AIM_TRIM_LOUD_DEG = 5.0;

    /** {@code /Controls/IntakeOwner} while the FLOWER pick or the GARDEN gather runs the intake. */
    private static final int INTAKE_OWNER_PICK = IntakeArbiter.Owner.values().length;

    private Controls controls;
    private final IntakeArbiter intakeArbiter = new IntakeArbiter();
    private final FireGates gates = new FireGates();
    /** The full-load rule: a fire waits for a full lane ({@link TeleOpConfig#fullLoadGate}). */
    private final FeedHold fullHold = new FeedHold();
    /** A fire waits while our end's CELL is seen down ({@link TeleOpConfig#holdFireAtDownCell}). */
    private final FeedHold cellHold = new FeedHold();
    /** The at-speed gate's give-up ({@link TeleOpConfig#atSpeedGiveUpS}). */
    private final SpeedGiveUp speedGiveUp = new SpeedGiveUp();
    /** The arc turn's give-up (TeleOpConfig.arcTurnGiveUpS): "at speed" there is the aim inside the arc. */
    private final SpeedGiveUp arcGiveUp = new SpeedGiveUp();
    /** This loop's not-at-speed light (orange, flashing): a held fire whose first ball waits for launch speed ({@link #speedLight()}). */
    private boolean speedLightShown;
    /** The practice readout (TeleOpConfig.practiceReadout): pick-ups and cycles timed as they end. */
    private CycleReadout readout;
    /** The driver's fire went down this loop: the moment the match log's "fire (driver's …" line marks. */
    private boolean firePressedThisLoop;
    private FeedHold.Verdict lastFullVerdict = FeedHold.Verdict.OFF;
    private FeedHold.Verdict lastCellVerdict = FeedHold.Verdict.OFF;
    /** Our end's CELL as the camera last saw it settled, this loop ({@link OurCell}). */
    private OurCell.Reading ourCell = OurCell.Reading.UNKNOWN;
    /** The last counted shot's launcher target and the feeder's speed then, ticks per second, for the shot line. */
    private double lastShotLauncherTps = Double.NaN;
    private double lastShotFeederTps = Double.NaN;
    /** The rest of the last counted shot, for the Shot page: as they were the loop it was counted. */
    private double lastShotDipTps = Double.NaN;
    /** The last volley's shots, one row each, for the Shot page (mentor, 6 Dec 2026). */
    private final VolleyShots volley = new VolleyShots();
    /** Each launcher wheel's speed in the last loop out of a dip: what the next ball meets, ticks/s. */
    private double preDipLeftTps = Double.NaN;
    private double preDipRightTps = Double.NaN;
    private double lastShotAimErrorDeg = Double.NaN;
    private double lastShotLaunchTrimTps = Double.NaN;
    private double lastShotAimTrimDeg = Double.NaN;
    private double lastShotVolts = Double.NaN;
    private OurCell.Reading loggedOurCell = OurCell.Reading.UNKNOWN;
    private final LongPress headingReset = new LongPress(RESET_HOLD_MS);
    private final LongPress cameraReset = new LongPress(RESET_HOLD_MS);
    private final LongPress leftCornerReset = new LongPress(RESET_HOLD_MS);
    private final LongPress rightCornerReset = new LongPress(RESET_HOLD_MS);
    /** The operator's turret mode, a hold so a brushed Triangle never changes what Circle does. */
    private final LongPress turretModeHold = new LongPress(RESET_HOLD_MS);
    /** The driver's R1: hold the nearest cardinal, snap the left stick to an axis. */
    private final HeadingLock headingLock = new HeadingLock();

    private TurretMode turretMode = TurretMode.LOCKED;
    private TurretAimer aimer;
    private FlowerPicker picker;
    private GardenGather gatherer;
    private final FreshSticks pickSticks = new FreshSticks();
    private final FreshSticks gatherSticks = new FreshSticks();
    /** The driver's Square: face our near CELL so the camera sees its tags, and shoot from here. */
    private final HiveFace hiveFace = new HiveFace();
    /** Square is held this loop (and no grab is driving). */
    private boolean squareHeld;
    /** This loop's Square turn, degrees, + left; NaN when Square is up. */
    private double squareTurnDeg = Double.NaN;
    /** The heading over the last loops, so Square reads each camera frame against the heading it was taken at. */
    private final org.firstinspires.ftc.teamcode.util.HeadingHistory headingHistory =
            new org.firstinspires.ftc.teamcode.util.HeadingHistory(64);
    /**
     * The camera has a fresh range to the CELL the turret aims at, from two or more of its tags
     * ({@link TurretAimer#aimsFromCamera}): what a Square shot waits for.
     */
    private boolean squareCameraRange;
    /** This loop's feed is Square's (its turret aiming): it waits for the camera's range. */
    private boolean squareFires;
    /** For Square's log lines: when it went down, the source last logged, whether a feed ran. */
    private double squareSinceS;
    private HiveFace.Source loggedSquareSource = HiveFace.Source.NONE;
    private boolean squareFed;
    /** Who has the launcher, and so when it idles: Square's press or the operator ({@link LauncherOwner}). */
    private final LauncherOwner launcherOwner = new LauncherOwner();
    /** From 2:00 less a margin after PLAY, no feed and the launcher stopped ({@link MatchEnd}). */
    private final MatchEnd matchEnd = new MatchEnd();
    /** The operator's trim on the launch speed, ticks per second; lasts the OpMode. */
    private double launcherTrimTps;
    private boolean chassisAimCancelled;
    /** The chassis aim's camera-first target ({@link ChassisAimTarget}): where Circle points the robot. */
    private ChassisAimTarget chassisTarget;
    /** The chassis aim drove the turn this loop: the aim gate is enforced for FIRE ({@code TeleOpConfig.chassisAimGate}). */
    private boolean chassisAimDriving;
    /** The press's last chassis aim, for its let-go log line: error, where it came from, whether the camera locked a CELL. */
    private double lastChassisAimErrorDeg = Double.NaN;
    private ChassisAimTarget.Source lastChassisSource = ChassisAimTarget.Source.NONE;
    private boolean chassisSawCell;
    /** Circle is aiming the chassis this loop (held, turret LOCKED): its range is the shot's. */
    private boolean chassisAiming;
    /** When the chassis aim button went down, ns; 0 while it is up. For its log line. */
    private long chassisAimSinceNs;
    private boolean lastFire;
    /**
     * This Circle press fires at once: the turret was AIMing when it went down
     * ({@link CirclePress.Kind#FIRE}).
     */
    private boolean circleFires;
    /**
     * This Circle press turns the robot onto the CELL and fires once on it: the turret was LOCKED
     * when it went down ({@link CirclePress.Kind#AIM_AND_FIRE}).
     */
    private boolean circleAimFires;
    /** A stick moved after Circle went down hands the turn back (and ends the press's fire) only if fresh. */
    private final FreshSticks circleSticks = new FreshSticks();
    /** The same for a Circle press in AIM that turns the robot into the firing arc ({@link ArcTurn}). */
    private final FreshSticks arcTurnSticks = new FreshSticks();
    /** This loop's {@link ArcTurn#errorDeg} for a Circle press in AIM; NaN when no such press. */
    private double arcTurnErrorDeg = Double.NaN;
    /** A Circle press in AIM is turning the robot into the firing arc this loop ({@link TeleOpConfig#circleTurnsIntoArc}). */
    private boolean arcTurning;
    /** The right stick took this press's arc turn back; lasts until Circle is let go. */
    private boolean arcTurnCancelled;
    /**
     * This press's arc turn has turned the robot; lasts until Circle is let go, and keeps the R1
     * heading lock from turning it back ({@link ArcTurn#headingLockTurn}).
     */
    private boolean arcTurnedThisPress;
    /** Circle was held last loop, to see a press start. */
    private boolean lastCircle;
    /**
     * The button this loop's shot press is on ({@link CirclePress#pressButton}): Circle, or Square on a
     * robot whose Square shoots anywhere ({@link TeleOpConfig#fruitportControls}); null with none.
     */
    private CirclePress.Button shotButton;
    /** A shot press is held this loop: Circle, or Square shooting anywhere. Read as Circle is everywhere below. */
    private boolean shotHeld;
    /** The driver's slow button this loop, for the Robot page. */
    private boolean slowHeld;
    /**
     * The firing arc holds the feed back this loop ({@link TurretArc#allowsFeed}): the turret, or in
     * AIM the aim, points behind the arc, where a ball would go back over the robot.
     */
    private boolean arcBlocked;
    /** The Match page's alerts this loop ({@link #matchAlerts}), one list kept for the OpMode. */
    private final List<String> alerts = new ArrayList<>();
    /**
     * The turret, or in AIM the aim, points behind the firing arc this loop, whether or not the arc
     * is enforced ({@link TeleOpConfig#enforceFiringArc}): what the robot's orange light shows.
     */
    private boolean outsideArc;
    /**
     * The firing arc this loop, degrees left and right of {@link #arcCentre()}: what gates a feed and
     * what Circle turns the CELL into. The turret is held to the same arc unless
     * {@link TeleOpConfig#turretTracksPastArc} lets it track past ({@link CirclePress#holdArcDeg}).
     */
    private double firingArcLeftDeg = TurretArc.left();
    private double firingArcRightDeg = TurretArc.right();
    /**
     * The robot's orange light: flashing with a fire held outside the firing arc that nothing turns in;
     * with {@link TeleOpConfig#circleTurnsIntoArc} off, also steady outside it.
     */
    private final ArcLight arcLight = new ArcLight();
    /** This loop's arc light, handed to the indicator ({@link #arcLight()}). */
    private ArcLight.State arcLightShown = ArcLight.State.NONE;
    /** The arc held back a held fire button last loop: its log line and rumble go once per hold. */
    private boolean arcRefusing;
    /** This fire press spun the launcher up from idle, so it feeds only once at launch speed. */
    private boolean spunUpByFire;
    /** The current Square press has had its spin-up decided. */
    private boolean squarePressSeen;
    private Bar bar = Bar.NONE;
    /** A press has hit the aim trim's cap and been logged; cleared by a press inside it. */
    private boolean aimTrimCapLogged;
    /** The same for the launch speed trim's cap. */
    private boolean launcherTrimCapLogged;
    /** The operator's NECTAR boost in the launch speed this loop, ticks/s: 0 unless the button is held. */
    private double nectarBoostTps;
    private boolean nectarBoostHeld;
    /** Our NECTAR in the lane, as last decided outside a feed ({@code LauncherSubsystem.nectarInLaneBoost()}). */
    private boolean nectarInLane;

    /** The automatic boost for {@link #nectarInLane}, ticks per second, by range; fixed through a feed. */
    private double nectarInLaneTps;
    /** The boost in the launch speed last sent to the wheels ({@link #sendLaunchSpeed()}). */
    private double sentNectarBoostTps;
    /** When the automatic boost comes off inside a feed: the lane's last NECTAR has left ({@link NectarBoostDrop}). */
    private final NectarBoostDrop boostDrop = new NectarBoostDrop();
    /** The automatic boost is off this loop because {@link #boostDrop} dropped it. */
    private boolean boostDroppedNow;
    /** This fire hold has had its arc-refusal rumble: once per hold, however often the arc flaps. */
    private boolean arcRumbled;
    private String poseNote;
    private String autoParkNote;
    private double aimErrorDeg = Double.NaN;

    private TelemetryManager panels;
    private HiveCell nearEndCell;
    private double lastShotRangeIn = Double.NaN;
    private String lastShotRangeSource = "";
    /** Volleys the Robot page lists, newest last (the rest are in the match log). */
    private static final int VOLLEY_LINES = 6;

    /** Where {@link #shotRangeIn()} took its last range from. */
    private enum RangeFrom { NONE, CAMERA, ANCHOR, ODOMETRY }

    private RangeFrom rangeFrom = RangeFrom.NONE;
    /**
     * The CELL measured to: with {@link RangeFrom#ODOMETRY} ours at the robot's end of the field,
     * with {@link RangeFrom#ANCHOR} the one Circle is on.
     */
    private HiveCell rangeCell;
    /**
     * The camera's and the pose's ranges from the turret axis, inches, as {@link #shotRangeIn()}
     * last found them (NaN when it had none), logged side by side: the same range two ways, so a
     * gap of more than an inch or two is a pose or camera problem.
     */
    private double cameraRangeIn = Double.NaN;
    private double poseRangeIn = Double.NaN;
    /** The launch speed {@code LaunchSpeedTable} gave, before trim, ticks/s; NaN: the configured speed. */
    private double tableTps = Double.NaN;
    /** The launch speed last sent to the wheels, ticks per second; NaN while idle or stopped. */
    private double sentLaunchTps = Double.NaN;
    /** The range {@link #tableTps} was read at, inches. */
    private double tableRangeIn = Double.NaN;

    /** True for {@link RobotCentricTeleOp}: every drive request is robot-centric. */
    protected boolean robotCentric() {
        return false;
    }

    @Override
    protected void onInit() {
        panels = panelsTelemetry();
        aimer = new TurretAimer(robot);
        // Made once: the camera's bearing, range and frame age for one of our CELLs, NaN unless freshly in view.
        chassisTarget = new ChassisAimTarget(cell -> {
            CellSighting s = freshSighting(cell);
            return s == null ? Double.NaN : TurretAim.fromRobotFrameDeg(s.rowCentreRobot(),
                    TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn);
        }, cell -> {
            CellSighting s = freshSighting(cell);
            return s == null ? Double.NaN : s.groundRangeFromIn(TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn);
        }, cell -> {
            CellSighting s = freshSighting(cell);
            return s == null ? Double.NaN : s.ageMs();
        }, () -> TurretSubsystem.turretForwardIn, () -> TurretSubsystem.turretLeftIn);
        picker = new FlowerPicker(robot, text -> log.event(text));
        gatherer = new GardenGather(robot, text -> log.event(text));
        readout = new CycleReadout(text -> log.event(text));
        // A locked turret's controls are left out, so the pages show only buttons that work.
        Map<Action, Input> layout = ControlScheme.layout(TeleOpConfig.flowerPickButton,
                TurretSubsystem.lockedForward);
        controls = new Controls(layout, gamepad1, gamepad2, driver, operator);
        log.metadata("Controls/Drive", robotCentric() ? "robot-centric" : "field-centric");
        // Which controller each pad is, as the SDK sees it at INIT: a pad that cannot rumble says so.
        log.metadata("Controls/Gamepad1", String.valueOf(gamepad1.type));
        log.metadata("Controls/Gamepad2", String.valueOf(gamepad2.type));

        // Listed in Action order, most used first: the compact Controls page packs them two to a row,
        // so each pair is a pair of buttons (Circle and Cross, R2 and L2...) and the page fits the
        // Driver Hub's screen. The sticks are left off, as on the cheat sheet: everyone knows they drive.
        driver.compact();
        operator.compact();
        controls.note(Action.CHASSIS_AIM);
        controls.note(Action.FLOWER_PICK);
        controls.note(Action.INTAKE);
        controls.note(Action.DRIVER_UNJAM);
        controls.note(Action.HEADING_LOCK);
        controls.note(Action.SLOW);
        if (TeleOpConfig.squareShootsAnywhere()) {
            controls.note(Action.FACE_HIVE, Action.SHOOT_ANYWHERE_LABEL, Action.SHOOT_ANYWHERE_DESCRIPTION);
        } else {
            controls.note(Action.FACE_HIVE);
        }
        controls.note(Action.GARDEN_GATHER);
        controls.note(Action.RESET_HEADING);
        controls.note(Action.CAMERA_RELOCALIZE);
        controls.note(Action.RESET_LEFT_CORNER);
        controls.note(Action.RESET_RIGHT_CORNER);
        controls.on(Action.AUTO_PARK).onPress(() -> {
            autoParkNote = "Auto-park: not built yet (the loading zone is not measured)";
            log.event("auto-park pressed: not built yet");
        });

        controls.on(Action.LAUNCHER_TRIM_UP).onPress(() -> trimLauncher(+1));
        controls.on(Action.LAUNCHER_TRIM_DOWN).onPress(() -> trimLauncher(-1));
        controls.on(Action.TRIM_LEFT).onPress(() -> trim(+1));
        controls.on(Action.TRIM_RIGHT).onPress(() -> trim(-1));
        controls.note(Action.NECTAR_BOOST);
        controls.note(Action.UNJAM);
        controls.note(Action.FINE_TRIM);
        // An aiming turret has the D-pad, so its trim reset clears the launch trim too.
        controls.on(Action.TRIM_RESET).onPress(() -> {
            trim(0);
            resetLauncherTrim();
        });
        controls.on(Action.LAUNCHER_TRIM_RESET).onPress(this::resetLauncherTrim);
        controls.on(Action.FLOWER_STICK).onPress(robot.flowerStick::toggle);
        controls.note(Action.TURRET_LOCK);
        // The operator's R2 changes nothing while the intake is always on (operatorIn in onLoop), so it is
        // listed only when it does something.
        if (!TeleOpConfig.intakeAlwaysOn) controls.note(Action.OPERATOR_INTAKE);
    }

    /**
     * With no Auto before it (and no TeleOp just restarted), Basic Drive starts from the Autos'
     * start, so the drive team lines up there for a test too: the pose is known, field-centric
     * forward is the alliance's from PLAY, and the run is a calibration sample. After an Auto it
     * keeps the Auto's pose. Red until an alliance is chosen, as the Autos are drawn.
     */
    @Override
    protected StartPosition startPosition() {
        return hasHandoffPose() ? null : StartPositions.forAlliance(setup.alliance());
    }

    /**
     * PLAY: the turret has been zeroed by now (RobotOpMode does it). It starts aiming if it can
     * ({@link TeleOpConfig#startTurretAiming}), else holds straight ahead.
     */
    @Override
    protected void onStart() {
        if (TeleOpConfig.startTurretAiming && !TurretSubsystem.lockedForward) {
            turretMode = TurretMode.AIM;
            aimer.start();
        } else {
            turretMode = TurretMode.LOCKED;
            aimer.off();
            robot.turret.home();
        }
        readout.start(secondsSincePlay());
        log.event("turret at PLAY: " + turretMode);
        log.event("PLAY: " + (robotCentric() ? "robot-centric" : "field-centric"));
        // TeleOpConfig.idleAtPlay: the wheels go to their idle now, not at the first fire press,
        // which found them at 0 and spun up about 1.3 s (Fruitport, 21 Nov 2026).
        if (TeleOpConfig.idleAtPlay && !launcherOwner.spinning()) {
            applyLauncher(LauncherOwner.Effect.SPIN_DOWN);
        }
    }

    /**
     * The driver's R1 ({@link HeadingLock}), one step: it holds a heading only with one to hold, the
     * field-centric drive's (a Pinpoint not faulted; not the robot-centric TeleOp). A referenced pose
     * is not needed: the drive's heading is the driver's frame, set at PLAY or by a gyro or corner
     * reset. One log line on the press and on the let-go.
     */
    private void updateHeadingLock(double forward, double strafe, double turn) {
        boolean headingOk = !robotCentric() && robot.drive.isFieldCentric() && robot.drive.hasHeading()
                && robot.drive.pinpointTrust() != PinpointTrust.State.FAULTED;
        double heading = robot.drive.heading();
        headingLock.update(controls.held(Action.HEADING_LOCK), headingOk, heading,
                robot.drive.odometryTurnRadPerSec(), forward, strafe, turn);
        if (headingLock.pressed()) {
            log.event(headingLock.holding()
                    ? String.format(Locale.US, "heading lock (R1): holding %.0f°, from %.1f°",
                            Math.toDegrees(headingLock.targetRad()), Math.toDegrees(heading))
                    : "heading lock (R1): no heading to hold, stick snap only");
        }
        if (headingLock.released()) {
            log.event(String.format(Locale.US, "heading lock (R1): let go at %.1f°", Math.toDegrees(heading)));
        }
        log.put("/Controls/HeadingLockDeg", Math.toDegrees(headingLock.targetRad()));
    }

    /** The pose set to our alliance's measured spot in {@code corner}, if it has been measured. */
    private void resetToSpot(ResetPositions.Corner corner) {
        poseNote = robot.drive.resetToSpot(setup.alliance(), corner);
        log.event("pose: " + poseNote);
    }

    /**
     * Straight ahead is held at the operator's trim, not dead centre (mentor, 17 Nov 2026): the
     * trim then means one thing in every mode, "the shots go this much left or right", and it
     * corrects every volley, which it could not while a straight turret ignored it.
     * D-pad down clears the trim and the turret comes back to centre. The chassis aim does not
     * count the trim twice: it turns the robot by the aim less the turret's own angle. Not after a
     * dropped hold (asking every loop would drive off, drop and drive off again; the mode button
     * retries), and not for a turret locked forward, which has no trim.
     */
    private void holdStraightAtTrim() {
        if (TurretSubsystem.lockedForward || robot.turret.faultNote() != null) return;
        robot.turret.aim(aimer.trimDeg());
    }

    /** The firing arc's centre: the aim trim, or 0 for a turret locked forward, which has none. */
    private double arcCentre() {
        return TurretSubsystem.lockedForward ? 0.0 : aimer.trimDeg();
    }

    /** LOCKED to AIM and back. Either way a fresh request, which also lets a dropped hold try again. */
    private void toggleTurretMode() {
        if (turretMode == TurretMode.LOCKED) {
            turretMode = TurretMode.AIM;
            aimer.start();
        } else {
            turretMode = TurretMode.LOCKED;
            aimer.off();
            robot.turret.home();
        }
        log.event("turret " + turretMode + " (operator's Triangle)");
        // Felt as well as seen: one blip for AIM, two for LOCKED, on both pads: the operator held
        // it, and the driver's Circle changes with it.
        int blips = turretMode == TurretMode.AIM ? 1 : 2;
        gamepad1.rumbleBlips(blips);
        gamepad2.rumbleBlips(blips);
    }

    /**
     * Does what {@link LauncherOwner} decided: launch speed, or idle. Idle is
     * {@link TeleOpConfig#launcherIdleTicksPerSecond}; 0 stops.
     */
    private void applyLauncher(LauncherOwner.Effect effect) {
        if (effect == LauncherOwner.Effect.KEEP) return;
        // After the match's end nothing spins the wheels up again, not even an idle (MatchEnd).
        if (launchingEnded()) {
            sentLaunchTps = Double.NaN;
            robot.launcher.spinDown();
            return;
        }
        if (effect == LauncherOwner.Effect.SPIN_UP) {
            sendLaunchSpeed();
            log.event(String.format(Locale.US, "launcher: launch speed %.0f ticks/s (%s)",
                    launchSpeed(), launcherOwner.owner() == LauncherOwner.Owner.SQUARE ? "Square" : "operator"));
            return;
        }
        sentLaunchTps = Double.NaN;
        double idle = TeleOpConfig.launcherIdleTicksPerSecond;
        if (idle > 0.0) {
            // Never past the launch speed: an idle typed as 16000 is a typo, not a request.
            robot.launcher.spinUp(Math.min(idle, launchSpeed()));
        } else {
            robot.launcher.spinDown();
        }
        log.event(String.format(Locale.US, "launcher: idle (%.0f ticks/s)", Math.max(0.0, idle)));
    }

    /** The launch speed to the wheels, and remembered as the one sent ({@link #reapplyLaunchSpeed}). */
    private void sendLaunchSpeed() {
        sentNectarBoostTps = nectarBoostTps;
        sentLaunchTps = launchSpeed();
        robot.launcher.spinUp(sentLaunchTps);
    }

    /**
     * A launch speed that moved while the launcher spins goes to the wheels at once (mentor, 18 Nov
     * 2026): a Panels change to {@code LauncherSubsystem.targetTicksPerSecond}, the speed table's
     * switch, offset or rows used to wait for the next spin-up, trim press or table change. Not
     * while the feeder feeds, as the speed table: the next loop after the feed sends it. One log
     * line per change.
     */
    private void reapplyLaunchSpeed() {
        if (launchingEnded()) return;
        double now = launchSpeed();
        // The NECTAR boost is the one change that goes through a feed: letting go mid-volley is the plain speed
        // at once, and pressing it is the boosted one.
        boolean boostMoved = Double.compare(nectarBoostTps, sentNectarBoostTps) != 0;
        if (!resendLaunchSpeed(launcherOwner.spinning(), robot.feeder.state() == FeederSubsystem.State.FEED,
                sentLaunchTps, now, boostMoved)) {
            return;
        }
        double was = sentLaunchTps;
        if (boostDroppedNow && now < was && robot.feeder.state() == FeederSubsystem.State.FEED) {
            // The NECTAR's dip is still in the wheels: the shot detector keeps it, and sees the next ball's.
            sentNectarBoostTps = nectarBoostTps;
            sentLaunchTps = now;
            robot.launcher.retargetThroughDip(now);
        } else {
            sendLaunchSpeed();
        }
        // Even a boost inside the at-speed tolerance is waited for before a feed starts. Not under a feed
        // already running, which would stall on it.
        if (boostMoved && robot.feeder.state() != FeederSubsystem.State.FEED) robot.launcher.rearmAtSpeed();
        log.event(String.format(Locale.US, "launcher: launch speed %.0f ticks/s, was %.0f (%s)", now, was,
                boostMoved ? boostDroppedNow ? "the lane's last NECTAR is out"
                        : nectarBoostTps > 0.0 ? "the NECTAR boost held" : "the NECTAR boost let go"
                        : "a setting changed while spinning"));
    }

    /**
     * The operator's NECTAR boost, once per loop before the launch speed is used: the shared boost
     * ({@code LauncherSubsystem.nectarBoost()}) while the button is held, 0 the moment it is not. Nothing latches.
     * One log line per press and release, whether or not the launcher spins.
     */
    private void updateNectarBoost() {
        boolean held = controls.held(Action.NECTAR_BOOST);
        // Our NECTAR in the lane: decided before a feed and kept through it, so one volley has one speed.
        if (robot.feeder.state() != FeederSubsystem.State.FEED) {
            // Our NECTAR by the lane tracker (the entrance sensor), or seen going by at the full spot (a second witness).
            boolean byTracker = robot.colorSensor.lane().holdsOwnNectar(setup.alliance());
            boolean byFullSpot = robot.colorSensor.fullSpotSawOwnNectar();
            boolean inLane = LauncherSubsystem.nectarInLaneBoost() > 0.0 && (byTracker || byFullSpot);
            // By the range the speed table last took, which already holds against a wobbling range.
            double inLaneTps = inLane ? LauncherSubsystem.nectarInLaneBoost(tableRangeIn) : 0.0;
            if (inLane != nectarInLane || Double.compare(inLaneTps, nectarInLaneTps) != 0) {
                log.event(inLane ? String.format(Locale.US, "NECTAR in the lane: automatic boost +%.0f ticks/s%s (seen by %s)",
                        inLaneTps, Double.isNaN(tableRangeIn) ? "" : String.format(Locale.US, " at %.0f in", tableRangeIn),
                        byTracker && byFullSpot ? "both sensors" : byTracker ? "the entrance sensor" : "the full spot only")
                        : "NECTAR in the lane: automatic boost off");
            }
            nectarInLane = inLane;
            nectarInLaneTps = inLaneTps;
        }
        boostDroppedNow = stepBoostDrop();
        nectarBoostTps = boostFor(held ? LauncherSubsystem.nectarBoost(tableRangeIn) : 0.0,
                nectarInLane && !boostDroppedNow ? nectarInLaneTps : 0.0);
        if (held != nectarBoostHeld) {
            nectarBoostHeld = held;
            log.event(held ? String.format(Locale.US, "NECTAR boost held: +%.0f ticks/s, launch speed %.0f%s",
                    nectarBoostTps, launchSpeed(), nectarBoostTps > 0.0 ? "" : " (the boost is 0: the button does nothing)")
                    : String.format(Locale.US, "NECTAR boost let go: launch speed %.0f", launchSpeed()));
        }
    }

    /**
     * One loop of {@link NectarBoostDrop}: whether the automatic boost is off this loop because the lane's last NECTAR
     * has left in this feed. With {@code LauncherSubsystem.nectarBoostDropsAfterLast} off it never is, and the match
     * log says where it would have been, so ordinary runs show whether the switch is worth turning on.
     */
    private boolean stepBoostDrop() {
        boolean on = LauncherSubsystem.nectarBoostDropsAfterLast;
        boostDrop.step(System.nanoTime() / 1_000_000L,
                nectarInLane && robot.feeder.state() == FeederSubsystem.State.FEED,
                robot.colorSensor.lane().ownNectarCount(setup.alliance()), robot.colorSensor.lane().pieceArrived(),
                robot.launcher.averageDeficitTicksPerSecond(), LauncherSubsystem.nectarDipTicksPerSecond);
        if (boostDrop.justDropped()) {
            log.event(String.format(Locale.US, "NECTAR boost %s: deep dip %d of the %d NECTAR the lane counted,"
                            + " wheels %.0f under %.0f ticks/s, +%.0f off for the rest of the feed",
                    on ? "dropped" : "would drop (log only)", boostDrop.deepDips(), boostDrop.expected(),
                    robot.launcher.averageDeficitTicksPerSecond(), robot.launcher.target(), nectarInLaneTps));
        } else if (boostDrop.justBack()) {
            log.event(String.format(Locale.US, "NECTAR boost %s: %s after the drop (the lane counted %d NECTAR)",
                    on ? "back" : "would be back (log only)",
                    boostDrop.pieceCameIn() ? "a piece came in" : "another deep dip", boostDrop.expected()));
        }
        return on && boostDrop.dropped();
    }

    /** The boost a launch takes: the operator's held one or the lane's automatic one, whichever is bigger; never both. Pure. */
    static double boostFor(double heldTps, double inLaneTps) {
        return Math.max(Math.max(0.0, heldTps), Math.max(0.0, inLaneTps));
    }

    /**
     * Whether the launch speed goes to the wheels again: spinning at launch speed, not feeding, and
     * {@code now} not the speed last sent. Pure, so a test can check it.
     */
    static boolean resendLaunchSpeed(boolean spinning, boolean feeding, double sent, double now) {
        return resendLaunchSpeed(spinning, feeding, sent, now, false);
    }

    /**
     * As {@link #resendLaunchSpeed(boolean, boolean, double, double)}, but a change that is the operator's NECTAR
     * boost pressed or let go ({@code boostMoved}) is sent during a feed too. Pure.
     */
    static boolean resendLaunchSpeed(boolean spinning, boolean feeding, double sent, double now, boolean boostMoved) {
        return spinning && (!feeding || boostMoved) && !Double.isNaN(now) && !Double.isNaN(sent)
                && Double.compare(now, sent) != 0;
    }

    /**
     * The launch speed: the speed table's for the range ({@link #updateTableSpeed()}), else the
     * configured one, plus the operator's trim, plus the NECTAR boost while the operator holds its button
     * ({@link #updateNectarBoost()}), never below zero.
     */
    private double launchSpeed() {
        // The table's answer already carries this robot's offset; the configured speed takes it here.
        double base = Double.isNaN(tableTps)
                ? LauncherSubsystem.targetTicksPerSecond + LaunchSpeedTable.robotOffset() : tableTps;
        return Math.max(0.0, base + launcherTrimTps + nectarBoostTps);
    }

    /**
     * One launcher trim press, +1 up or -1 down. Takes effect at once if the launcher is at launch
     * speed, and otherwise at the next spin-up. The step is guarded: NaN or negative is no step.
     */
    private void trimLauncher(int direction) {
        double step = trimStep(controls.held(Action.FINE_TRIM), TeleOpConfig.launcherTrimStepTps,
                TeleOpConfig.launcherTrimFineStepTps, MAX_LAUNCHER_TRIM_STEP_TPS);
        double cap = trimCap(TeleOpConfig.maxLauncherTrimTps, 500.0, 500.0);
        double wanted = launcherTrimTps + direction * step;
        launcherTrimTps = Math.max(-LauncherSubsystem.targetTicksPerSecond, clampTrim(wanted, cap));
        launcherTrimCapLogged = logCap(wanted, cap, launcherTrimCapLogged,
                String.format(Locale.US, "launcher trim: at its cap, %.0f ticks/s either way (TeleOpConfig.maxLauncherTrimTps)", cap));
        if (launcherOwner.spinning()) {
            sendLaunchSpeed();
        }
        // Felt, not looked at: one blip up, two down (7 Nov 2026).
        gamepad2.rumbleBlips(direction > 0 ? 1 : 2);
        log.event(String.format(Locale.US, "launcher trim %+.1f ticks/s (step %.1f%s): launch speed %.0f",
                launcherTrimTps, step, controls.held(Action.FINE_TRIM) ? ", fine" : "", launchSpeed()));
    }

    /** The launch trim back to 0, at once if the launcher is at launch speed; one long buzz. */
    private void resetLauncherTrim() {
        launcherTrimTps = 0.0;
        if (launcherOwner.spinning()) {
            sendLaunchSpeed();
        }
        gamepad2.rumble(LAUNCHER_TRIM_RESET_RUMBLE_MS);
        log.event(String.format(Locale.US, "launcher trim reset to 0: launch speed %.0f", launchSpeed()));
    }

    /**
     * The Match page's launch trim, giant ({@link Display#giant}, about three times ordinary text) and
     * at the top beside the aim trim, the two numbers the operator reads most (mentor, 4 Dec 2026);
     * green while trimmed up and red while trimmed down, so a trim left on is never missed and its
     * direction reads without the sign (mentor, 14 Nov 2026). "LAUNCH 0" when there is none. The trim is
     * on every shot, Square's included. A robot's own launch speed offset is in the footer
     * ({@link #footerLine}), so this line never wraps.
     */
    static String launchTrimLine(double trimTps) {
        if (trimTps == 0.0 || Double.isNaN(trimTps)) return Display.giant("LAUNCH 0", null);
        // Whole ticks unless a step left a fraction (a fine step typed as 2.5): then to 0.1.
        String format = trimTps == Math.rint(trimTps) ? "LAUNCH %+.0f" : "LAUNCH %+.1f";
        return Display.giant(String.format(Locale.US, format, trimTps),
                trimTps > 0.0 ? Display.Level.OK : Display.Level.FAULT);
    }

    /**
     * The Match page's shot line, medium, always shown (mentor, 5 Dec 2026): the range to our CELL in
     * inches, the number the drive team calls a shot by, then the last counted shot's launcher target and
     * the feeder's speed at that shot, ticks per second, for tuning. "--" for a number not known (no CELL in
     * view and no referenced pose; no shot yet; no feeder encoder); the range amber when unknown. Pure.
     */
    static String rangeLine(double rangeIn, double lastShotLauncherTps, double lastShotFeederTps) {
        String range = Double.isNaN(rangeIn) ? Display.colored("RANGE --", Display.Level.WARN)
                : String.format(Locale.US, "RANGE %.0f", rangeIn);
        return Display.medium(range + " \u00b7 L" + tps(lastShotLauncherTps) + " \u00b7 F" + tps(lastShotFeederTps));
    }

    /**
     * The shot line while Square is held: the range, green, once it is the camera's from two or more
     * of the CELL's tags ("CAM 42"), else amber "NO TAGS" (Square does not shoot without it),
     * then the last shot's speeds as {@link #rangeLine}. One medium row.
     */
    static String squareRangeLine(boolean cameraRange, double rangeIn, double lastShotLauncherTps, double lastShotFeederTps) {
        String range = cameraRange && !Double.isNaN(rangeIn)
                ? Display.colored(String.format(Locale.US, "CAM %.0f", rangeIn), Display.Level.OK)
                : Display.colored("NO TAGS", Display.Level.WARN);
        return Display.medium(range + " \u00b7 L" + tps(lastShotLauncherTps) + " \u00b7 F" + tps(lastShotFeederTps));
    }

    private static String tps(double tps) {
        return Double.isNaN(tps) ? "--" : String.format(Locale.US, "%.0f", Math.abs(tps));
    }

    /** Turret error at or under this reads green on the Shot page, degrees. */
    static final double SHOT_AIM_GOOD_DEG = 1.5;
    /** Over this, red; between, amber. */
    static final double SHOT_AIM_BAD_DEG = 3.0;

    /**
     * The Shot page (mentor, 5 Dec 2026), for tuning: the live range and turret error, huge, then the last
     * counted shot as it was the loop it was counted. 20245's misses left and right lined up with turret
     * errors over 3 degrees at release (5 Dec 2026), so the error leads, coloured.
     */
    @Override
    protected void describeShotPage(Display display) {
        display.line(Display.huge(Double.isNaN(shotRangeIn()) ? "RANGE --"
                : String.format(Locale.US, "RANGE %.0f in", shotRangeIn()), (Display.Level) null));
        display.line(turretErrorLine("TURRET", aimErrorDeg, Display.HUGE_NESTING));
        // The turret's angle and target line gave its rows to the volley (the Robot page has the turret).
        int shots = robot.launcher.shots();
        if (shots == 0) {
            display.section("LAST SHOT: none yet");
            return;
        }
        // The last volley, a row a ball (mentor, 6 Dec 2026): range, each wheel as the ball met it, the feeder.
        display.section(VolleyShots.heading(volley.count(), volley.agoS(secondsSincePlay())));
        for (int i = 0; i < volley.rows(); i++) display.line(volley.row(i));
        display.line(lastShotSummary(lastShotAimErrorDeg, lastShotLauncherTps, lastShotDipTps));
        display.line(lastShotTrims(lastShotLaunchTrimTps, lastShotAimTrimDeg, lastShotVolts));
    }

    /** "TURRET ERR +1.2°" (aim minus turret), coloured by size: green to 1.5°, amber to 3°, red over; "--" with no aim. Pure. */
    static String turretErrorLine(String label, double errorDeg, int nesting) {
        if (Double.isNaN(errorDeg)) return Display.sized(nesting, label + " ERR --");
        double size = Math.abs(errorDeg);
        Display.Level level = size <= SHOT_AIM_GOOD_DEG ? Display.Level.OK
                : size <= SHOT_AIM_BAD_DEG ? Display.Level.WARN : Display.Level.FAULT;
        String text = String.format(Locale.US, "%s %+.1f°", label.equals("ERR") ? "ERR" : label + " ERR", errorDeg);
        return Display.sized(nesting, Display.colored(text, level));
    }

    /** "LAST SHOT #12 · 3 s ago". Pure. */
    static String lastShotHeading(int shots, double agoS) {
        return String.format(Locale.US, "LAST SHOT #%d · %.0f s ago", shots, agoS);
    }

    /** "Last: ERR +0.8° · target 1732 · dip 210" (one row), the error coloured as {@link #turretErrorLine}'s. Pure. */
    static String lastShotSummary(double errorDeg, double targetTps, double dipTps) {
        String err = Double.isNaN(errorDeg) ? "ERR --" : Display.colored(String.format(Locale.US, "ERR %+.1f°", errorDeg),
                Math.abs(errorDeg) <= SHOT_AIM_GOOD_DEG ? Display.Level.OK
                        : Math.abs(errorDeg) <= SHOT_AIM_BAD_DEG ? Display.Level.WARN : Display.Level.FAULT);
        return "Last: " + err + " · target " + tps(targetTps) + " · dip " + tps(dipTps);
    }

    /** "Range 52 · target 1850 · dip 210 · feeder 2000" (ticks/s; feeder -- without an encoder). Pure. */
    static String lastShotDetail(double rangeIn, double targetTps, double dipTps, double feederTps) {
        return "Range " + tps(rangeIn) + " · target " + tps(targetTps) + " · dip " + tps(dipTps)
                + " · feeder " + tps(feederTps);
    }

    /** "Trim launch +25 · aim +1.5° · 12.4 V". Pure. */
    static String lastShotTrims(double launchTrimTps, double aimTrimDeg, double volts) {
        return String.format(Locale.US, "Trim launch %+.0f · aim %+.1f° · %s", launchTrimTps, aimTrimDeg,
                Double.isNaN(volts) ? "-- V" : String.format(Locale.US, "%.1f V", volts));
    }

    /** For the log: ", robot offset +35" on a robot with a launch speed offset, else empty. Pure. */
    static String robotOffsetNote(double robotOffsetTps) {
        return robotOffsetTps == 0.0 || Double.isNaN(robotOffsetTps) ? ""
                : String.format(Locale.US, ", robot offset %+.0f", robotOffsetTps);
    }

    /**
     * The Match page's aim trim, giant like the launch trim's and the line above it, named apart from it
     * (mentor, 17 Nov 2026: the operator read the launch trim's number as the aim's): "AIM", L or R and
     * the degrees, against "LAUNCH" and a signed number. Amber while there is one, red past
     * {@link #AIM_TRIM_LOUD_DEG} (mentor, 18 Nov 2026: a trim run up to +92.5° went unnoticed); plain
     * at 0. Left is the trim's positive direction.
     */
    static String aimTrimLine(double trimDeg) {
        if (trimDeg == 0.0 || Double.isNaN(trimDeg)) return Display.giant("AIM 0", null);
        return Display.giant(String.format(Locale.US, "AIM %s %.1f\u00b0", trimDeg > 0.0 ? "L" : "R",
                Math.abs(trimDeg)), Math.abs(trimDeg) > AIM_TRIM_LOUD_DEG ? Display.Level.FAULT : Display.Level.WARN);
    }

    /**
     * Whether an aim trim is big enough that the turret's zero is the likelier cause (mentor, 18 Nov
     * 2026): past {@link #AIM_TRIM_LOUD_DEG}, where the alert slot says {@link #ALERT_TURRET_ZERO}.
     */
    static boolean aimTrimLoud(double trimDeg) {
        return !Double.isNaN(trimDeg) && Math.abs(trimDeg) > AIM_TRIM_LOUD_DEG;
    }

    /**
     * The Match page's Pinpoint piece of the footer, so a driver who feels the robot drive oddly can see
     * whether the Pinpoint is why (mentor, 14 Nov 2026): green OK; red while it is not there or its pose
     * is lost; amber while it reads again but is not yet confirmed, and amber with the count once it has
     * lost the pose at any time since INIT. A lost Pinpoint also has its own alert above the page
     * (RobotOpMode).
     */
    static String pinpointPiece(boolean present, PinpointTrust.State trust, int faults) {
        if (!present) return Display.colored("Pinpoint NONE", Display.Level.FAULT);
        switch (trust) {
            case FAULTED:
                return Display.colored("Pinpoint LOST", Display.Level.FAULT);
            case TRUSTED:
                return faults == 0 ? Display.colored("Pinpoint OK", Display.Level.OK)
                        : Display.colored("Pinpoint " + faults + (faults == 1 ? " fault" : " faults"), Display.Level.WARN);
            default:
                return Display.colored("Pinpoint CHECK", Display.Level.WARN);
        }
    }

    /**
     * The Match page's last line, small: the Pinpoint ({@link #pinpointPiece}), the last loop's time in
     * whole milliseconds (mentor, 14 Nov 2026), and a robot's own launch speed offset
     * ({@code LaunchSpeedTable.robotOffsetTicksPerSecond}, its {@code RobotDifferences} line: "robot +35",
     * so nobody looks for a trim that has moved into the robot's own number; 4 Dec 2026: 20245's). An
     * offset of 0, or NaN, shows nothing. Nobody acts on these mid-match, so they are small (mentor,
     * 4 Dec 2026).
     */
    static String footerLine(String pinpointPiece, double lastLoopMs, double robotOffsetTps) {
        String loop = Double.isNaN(lastLoopMs) ? "loop -- ms" : String.format(Locale.US, "loop %.0f ms", lastLoopMs);
        String robot = robotOffsetTps == 0.0 || Double.isNaN(robotOffsetTps) ? ""
                : String.format(Locale.US, " · robot %+.0f", robotOffsetTps);
        return "<small>" + pinpointPiece + " · " + loop + robot + "</small>";
    }

    /**
     * The Match page's line while the operator holds the NECTAR boost, medium, under the trims, so the driver
     * confirms it before firing (Cross): the boost in ticks/s, amber. With the boost at 0 the button does nothing, and the
     * line says so in red. Nothing is shown while the button is up.
     */
    static String nectarBoostLine(double boostTps) {
        if (!(boostTps > 0.0)) return Display.medium(Display.colored("NECTAR BOOST 0: OFF", Display.Level.FAULT));
        return Display.medium(Display.colored(String.format(Locale.US, "NECTAR BOOST +%.0f", boostTps), Display.Level.WARN));
    }

    /** For the fire's log line: the NECTAR boost in the launch speed, or that there is none. Pure. */
    static String nectarBoostNote(boolean held, double boostTps) {
        if (!held) return "no NECTAR boost";
        return String.format(Locale.US, "NECTAR boost held +%.0f", boostTps);
    }

    /**
     * The line under the trim: the launch speed it gives, the speed table's for the range (or the
     * configured one) plus the trim; the next volley's, Square's included.
     */
    static String launchSpeedLine(double launchSpeedTps) {
        return String.format(Locale.US, "launch speed %.0f t/s", launchSpeedTps);
    }

    /**
     * One trim press's step: the fine step while the operator holds the fine-trim button (Circle),
     * else the normal one. Guarded as each step always was: NaN or negative is no step, and it is
     * never more than {@code max}. Pure, so a test can check it.
     */
    static double trimStep(boolean fine, double normal, double fineStep, double max) {
        return LaunchTest.trimStep(fine ? fineStep : normal, max);
    }

    /**
     * A trim cap from its {@code TeleOpConfig} field, guarded: NaN or negative is {@code fallback},
     * and it is never more than {@code ceiling}. Pure, so a test can check it.
     */
    static double trimCap(double configured, double fallback, double ceiling) {
        if (Double.isNaN(configured) || configured < 0.0) return fallback;
        return Math.min(configured, ceiling);
    }

    /** {@code trim} kept within {@code ±cap}. Pure. */
    static double clampTrim(double trim, double cap) {
        return Math.max(-cap, Math.min(cap, trim));
    }

    /**
     * A press that the cap stopped is logged once, until a press stays inside it again; returns
     * whether it has been logged.
     */
    private boolean logCap(double wanted, double cap, boolean logged, String line) {
        if (Math.abs(wanted) <= cap) return false;
        if (!logged) log.event(line);
        return true;
    }

    /** +1 a step left, -1 a step right, 0 back to zero. The step is guarded: NaN or negative is no step. */
    private void trim(int direction) {
        double step = trimStep(controls.held(Action.FINE_TRIM), TeleOpConfig.trimStepDeg,
                TeleOpConfig.trimFineStepDeg, MAX_TRIM_STEP_DEG);
        if (direction == 0) {
            aimer.resetTrim();
        } else {
            double cap = trimCap(TeleOpConfig.maxAimTrimDeg, 180.0, 180.0);
            double wanted = aimer.trimDeg() + direction * step;
            aimer.setTrim(clampTrim(wanted, cap));
            aimTrimCapLogged = logCap(wanted, cap, aimTrimCapLogged,
                    String.format(Locale.US, "aim trim: at its cap, %.1f° either way (TeleOpConfig.maxAimTrimDeg)", cap));
        }
        log.event(String.format(Locale.US, "trim %+.1f°", aimer.trimDeg()));
    }

    /**
     * The resets, each a {@link #RESET_HOLD_MS} hold so a brushed button does nothing, each with a
     * short rumble on the pad that held it ({@link #buzz}, which logs it). In INIT only the ones that move nothing: the camera reset and the turret
     * zero.
     */
    private void holdResets(long now, boolean init) {
        if (!init && headingReset.update(controls.held(Action.RESET_HEADING), now)) {
            robot.drive.resetHeading();
            log.event("gyro reset: field-centric forward = the robot's facing");
            buzz(gamepad1, "gamepad1", "gyro reset");
        }
        if (cameraReset.update(controls.held(Action.CAMERA_RELOCALIZE), now)) {
            relocalize();
            buzz(gamepad1, "gamepad1", "camera reset");
        }
        if (!init && leftCornerReset.update(controls.held(Action.RESET_LEFT_CORNER), now)) {
            resetToSpot(ResetPositions.Corner.LEFT);
            buzz(gamepad1, "gamepad1", "left corner reset");
        }
        if (!init && rightCornerReset.update(controls.held(Action.RESET_RIGHT_CORNER), now)) {
            resetToSpot(ResetPositions.Corner.RIGHT);
            buzz(gamepad1, "gamepad1", "right corner reset");
        }
        // The turret mode is set at PLAY (onStart), so the hold does nothing before it.
        if (!init && turretModeHold.update(controls.held(Action.TURRET_LOCK), now)) {
            toggleTurretMode();
        }
    }

    /**
     * A reset's rumble, and a {@code rumble:} line in the match log with the pad's type, so a buzz
     * nobody felt (4 Nov 2026, corner and gyro resets) shows whether the code sent it or the pad
     * cannot rumble (a Logitech F310 has no motors).
     */
    private void buzz(Gamepad pad, String name, String why) {
        pad.rumble(1.0, 1.0, RESET_RUMBLE_MS);
        log.event("rumble: " + why + " on " + name + " (" + pad.type + ")");
    }

    /**
     * The camera sets the pose, if it can; the Match page and the match log say what happened. A
     * {@link #RESET_HOLD_MS} hold, live in INIT, so one person with one gamepad can put a pose carried from the last run
     * right before PLAY.
     */
    private void relocalize() {
        poseNote = robot.drive.relocalizeFromCamera();
        log.event("pose: " + poseNote);
    }

    @Override
    protected void onInitLoop() {
        // Camera reset and turret zero move nothing, so they work before PLAY too.
        holdResets(System.nanoTime(), true);
        display.status("Basic Drive", Display.Level.OK, "ready — Share (Back) shows the controls");
        showControlsNotes();
        showHeadingCheck();
        if (poseNote != null) display.line("Last pose fix: " + poseNote);
        showPinpoint();
    }

    @Override
    protected void onLoop() {
        long now = System.nanoTime();
        boolean slow = controls.held(Action.SLOW);
        slowHeld = slow;
        double scale = unitRange(slow ? TeleOpConfig.slowSpeed : TeleOpConfig.normalSpeed);

        double forward = deadband(gamepad1.left_stick_y) * FORWARD_SIGN * scale;
        double strafe = deadband(gamepad1.left_stick_x) * STRAFE_SIGN * scale;
        double turn = deadband(gamepad1.right_stick_x) * TURN_SIGN * scale;
        boolean leftStick = Math.abs(forward) > CANCEL_STICK || Math.abs(strafe) > CANCEL_STICK;
        boolean rightStick = Math.abs(turn) > CANCEL_STICK;
        // The drive command as the sticks gave it, and whether it is past CANCEL_STICK: a pick, a
        // gather or a launch-spot drive ended "sticks moved" shows here how far, and which stick
        // (Fruitport, 21 Nov 2026: 41 of 89 picks ended so in the dwell, with nothing to say why).
        log.put("/Controls/StickForward", forward);
        log.put("/Controls/StickStrafe", strafe);
        log.put("/Controls/StickTurn", turn);
        log.put("/Controls/SticksMoved", leftStick || rightStick ? 1 : 0);

        holdResets(now, false);
        endOfMatch();
        updateHeadingLock(forward, strafe, turn);

        // Circle is the driver's, and follows the operator's turret mode as it goes down
        // (CirclePress): AIM, it fires as FIRE does; LOCKED (or a locked-forward turret), it turns
        // the robot onto the CELL and fires once on it. On a robot whose Square shoots anywhere
        // (TeleOpConfig.fruitportControls), Square is the same press with no firing arc.
        boolean circleDown = controls.held(Action.CHASSIS_AIM);
        boolean squareDown = controls.held(Action.FACE_HIVE);
        CirclePress.Button button = shotButton != null && CirclePress.held(shotButton, circleDown, squareDown)
                ? shotButton : CirclePress.pressButton(circleDown, squareDown, TeleOpConfig.squareShootsAnywhere());
        boolean circle = button != null;
        if (circle && (!lastCircle || button != shotButton)) {
            CirclePress.Kind kind = CirclePress.kindFor(TurretSubsystem.lockedForward, turretMode == TurretMode.AIM);
            circleFires = kind == CirclePress.Kind.FIRE;
            circleAimFires = kind == CirclePress.Kind.AIM_AND_FIRE;
            log.event((button == CirclePress.Button.SQUARE ? "driver fire (Square, anywhere): pressed, turret "
                    : "driver fire (Circle): pressed, turret ") + turretMode
                    + (circleFires ? ": fires" : ": turns onto the CELL, then fires"));
        }
        if (!circle) {
            circleFires = false;
            circleAimFires = false;
        }
        lastCircle = circle;
        shotButton = button;
        shotHeld = circle;
        // The firing arc this loop: the TeleOp's own (TeleOpConfig.teleOpArcDeg(); NaN, the turret's),
        // none for Square shooting anywhere, nor for a Circle whose arc turn gave up (last loop's
        // verdict, fire() below). Centred on the aim trim: the trim is where the robot's real
        // forward reads on a turret zeroed off its mark (TurretArc).
        // The turret itself is held to that arc, or with TeleOpConfig.turretTracksPastArc to none: it
        // then tracks all the way round, and the arc only gates the feed and turns the robot.
        double firingArc = CirclePress.arcDeg(button, TeleOpConfig.teleOpArcDeg(),
                circle && arcGiveUp.gaveUp());
        firingArcLeftDeg = Double.isNaN(firingArc) ? TurretArc.left() : TurretArc.limit(firingArc);
        firingArcRightDeg = Double.isNaN(firingArc) ? TurretArc.right() : TurretArc.limit(firingArc);
        robot.turret.teleOpArc(CirclePress.holdArcDeg(firingArc, TeleOpConfig.turretTracksPastArc));
        robot.turret.arcCentre(arcCentre());
        // Where a shot would go, every loop: the turret aims there in AIM; LOCKED, the chassis aim
        // and the aim gate use it.
        if (turretMode == TurretMode.AIM) {
            aimer.update(setup.alliance(), AIM_SWITCH_BAND_IN);
        } else {
            aimer.solve(setup.alliance(), AIM_SWITCH_BAND_IN);
            holdStraightAtTrim();
        }
        double aimDeg = aimer.aimDeg();
        // The chassis aim (Circle) is camera first: the CELL the camera sees, then where the camera
        // last saw it (the anchor), and only then the odometry's aim above (ChassisAimTarget). It
        // runs every loop, held or not, so the anchor is ready when the press starts.
        boolean circleHeld = turretMode == TurretMode.LOCKED && circleAimHeld();
        chassisAiming = circleHeld;
        Pose here = robot.drive.pose();
        HiveTracker ourHive = robot.hive.of(setup.alliance());
        chassisTarget.update(circleHeld, setup.alliance(),
                TurretAim.upCellOr(setup.alliance(), ourHive == null ? null : ourHive.state(), null),
                here == null ? Double.NaN : here.x(), here == null ? Double.NaN : here.y(),
                here == null ? Double.NaN : here.heading(),
                here != null && robot.drive.pinpointTrust() != PinpointTrust.State.FAULTED,
                robot.drive.poseSets(), aimDeg, aimer.trimDeg());
        if (circleHeld) {
            aimDeg = chassisTarget.aimDeg();
            lastChassisSource = chassisTarget.source();
            chassisSawCell = chassisTarget.cameraThisPress();
        }
        if (chassisTarget.lockedThisLoop()) log.event(chassisLockLine());
        aimErrorDeg = Double.isNaN(aimDeg) ? Double.NaN : TurretEncoder.wrap180(aimDeg - robot.turret.angleDegrees());
        if (circleHeld) lastChassisAimErrorDeg = aimErrorDeg;

        // A FLOWER pick or a GARDEN gather drives the robot while held, one at a time, and not while
        // Square is held; a stick, or letting go (before the dwell), hands it back this loop. Let go
        // in a grab's dwell, it backs out first.
        // Only a stick moved after the press: one still moving from the drive up to it is ignored
        // until it centres (FreshSticks, #495).
        boolean sticksMoved = leftStick || rightStick;
        double nowS = now / 1e9;
        double staleS = staleStickCancelsAfterS();
        boolean pickHeld = controls.held(Action.FLOWER_PICK) && !gatherer.active() && !squareHeld;
        picker.update(pickHeld, pickSticks.moved(pickHeld, sticksMoved, nowS, staleS));
        boolean gatherHeld = controls.held(Action.GARDEN_GATHER) && !picker.active() && !squareHeld;
        gatherer.update(gatherHeld, gatherSticks.moved(gatherHeld, sticksMoved, nowS, staleS));
        // Square: the heading turns to face our near CELL (the left stick still drives), and the
        // shot goes from here once the camera has its range (HiveFace).
        updateSquare(nowS);
        updateTableSpeed();
        updateNectarBoost();
        reapplyLaunchSpeed();
        squareLauncher();
        boolean chassisAim = chassisAim(circleSticks.moved(circleAimHeld(), rightStick, nowS, staleS));
        boolean arcTurn = arcTurn(arcTurnSticks.moved(circleFiresNow(), rightStick, nowS, staleS));
        // Either turn holds the aim gate, so the feed waits until the shot is on the CELL.
        chassisAimDriving = chassisAim || arcTurn;
        if (!routineActive()) {
            // R1 held: the left stick snapped to an axis, and the turn holding the cardinal; Circle's
            // turns win, then Square's, which ignores the right stick while held.
            forward = headingLock.forward();
            strafe = headingLock.strafe();
            double turnCommand = chassisAim ? chassisAimTurn() : arcTurn ? arcTurnPower()
                    : squareHeld ? squareTurnPower()
                    : ArcTurn.headingLockTurn(headingLock.turn(), arcTurnedThisPress);
            robot.drive.setAccelLimited(true);
            // The scale is also the wheel cap, so slow is that fraction of full power in every
            // direction: without it, a diagonal or a turn saturated to full power
            // (TeleOpConfig.slowSpeed). The cap holds the chassis aim's turn too: slow turns
            // slowly whoever asks.
            if (robotCentric()) {
                robot.drive.driveRobotCentric(forward, strafe, turnCommand, scale);
            } else {
                robot.drive.drive(forward, strafe, turnCommand, scale);
            }
        }
        // The pick and the gather run the intake themselves; Square leaves it to the people.
        if (!grabActive()) {
            boolean driverIn = controls.held(Action.INTAKE);
            // TeleOpConfig.intakeAlwaysOn: the intake runs unless something else asks, counted as the
            // operator's request (IntakeArbiter); R2 on either pad runs it while held. The driver
            // wins while held, as does either unjam. A full lane stops the roller and the prefeed,
            // except for the driver's R2, which takes in past it: the colour sensor reads false
            // fulls (mentor, 18 Nov 2026).
            boolean operatorIn = TeleOpConfig.intakeAlwaysOn || controls.held(Action.OPERATOR_INTAKE);
            intakeArbiter.decide(driverIn, controls.held(Action.DRIVER_UNJAM),
                    controls.held(Action.UNJAM), operatorIn);
            if (intakeArbiter.state() == IntakeSubsystem.State.IN
                    && intakeArbiter.owner() == IntakeArbiter.Owner.DRIVER) {
                robot.intake.intakePastFull();
                // The corner wheels rake past the full with it (CornerWheelSubsystem.driverR2RakesPastFull).
                robot.cornerWheels.rakePastFull();
            } else {
                setIntake(intakeArbiter.state());
            }
        }
        // The pick or the gather runs the intake itself while it is active.
        log.put("/Controls/IntakeOwner", grabActive() ? INTAKE_OWNER_PICK : intakeArbiter.owner().ordinal());
        log.put("/Controls/TrimDeg", aimer.trimDeg());
        log.put("/Controls/LauncherTrimTps", launcherTrimTps);
        log.put("/Controls/NectarBoostTps", nectarBoostTps);
        log.put("/Controls/TableTicksPerSecond", tableTps);
        log.put("/Launch/CameraRangeIn", cameraRangeIn);
        log.put("/Launch/PoseRangeIn", poseRangeIn);
        log.put("/Controls/AimErrorDeg", aimErrorDeg);

        ourCell = ourCellNow();
        if (ourCell != loggedOurCell) {
            log.event("our CELL: " + ourCell + (aimer.cell() != null ? " (" + aimer.cell() + ")" : ""));
            loggedOurCell = ourCell;
        }
        fire();
        // The lane's arrival and the gate's state are the latest update's, as the match log has them.
        readout.update(secondsSincePlay(), robot.colorSensor.lane().pieceArrived(), robot.colorSensor.full(),
                firePressedThisLoop, robot.feedGate.state() == FeedGateSubsystem.State.FEEDING,
                robot.launcher.launched());
        lightBar();
        // The Match page is a glance that fits one screen (mentor, 4 Dec 2026; 7 Nov 2026): the operator
        // and the coach read it from the Driver Station mid-match, so nothing scrolls. The two trims
        // first and largest, the numbers the operator reads most, named apart (AIM L 1.5°, LAUNCH +10);
        // then the shot line (range, last shot's speeds), one alert slot, the state in one medium line, and a
        // small footer. Our CELL's line is gone (mentor, 5 Dec 2026: not needed).
        // Everything a person testing wants is on the Robot page (describeRobotPage).
        // TeleOpConfig.practiceReadout: the drill's pick-up and cycle times first, in large type.
        if (TeleOpConfig.practiceReadout) readout.show(display);
        // Only with the turret's controls on the gamepad: locked forward there is no aim trim to set.
        if (!TurretSubsystem.lockedForward) display.line(aimTrimLine(aimer.trimDeg()));
        display.line(launchTrimLine(launcherTrimTps));
        if (nectarBoostHeld || nectarInLane) display.line(nectarBoostLine(nectarBoostTps));
        if (robot.launcher.shotJustDetected()) {
            volley.shot(secondsSincePlay(), shotRangeIn(), preDipLeftTps, preDipRightTps,
                    FeederSubsystem.encoderFitted ? robot.feeder.ticksPerSecond() : Double.NaN);
            lastShotLauncherTps = robot.launcher.lastShotTargetTicksPerSecond();
            lastShotFeederTps = FeederSubsystem.encoderFitted ? robot.feeder.ticksPerSecond() : Double.NaN;
            lastShotDipTps = robot.launcher.lastShotDipTicksPerSecond();
            lastShotAimErrorDeg = aimErrorDeg;
            lastShotLaunchTrimTps = launcherTrimTps;
            lastShotAimTrimDeg = aimer.trimDeg();
            lastShotVolts = batteryVolts();
        }
        // After the shot's capture, so a shot counted this loop keeps the speeds from before its dip.
        if (!robot.launcher.inDip()) {
            preDipLeftTps = robot.launcher.leftTicksPerSecond();
            preDipRightTps = robot.launcher.rightTicksPerSecond();
        }
        // While Square is held the shot line says whether its range is the camera's yet.
        display.line(squareHeld ? squareRangeLine(squareCameraRange, shotRangeIn(), lastShotLauncherTps, lastShotFeederTps)
                : rangeLine(shotRangeIn(), lastShotLauncherTps, lastShotFeederTps));
        matchAlerts(alerts);
        if (!alerts.isEmpty()) display.line(matchAlertLine(alerts.get(0)));
        String also = alsoLine(alerts);
        if (also != null) display.line(also);
        // The turret mode decides what Circle does, so it leads the status line.
        display.line(statusLine(TurretSubsystem.lockedForward ? null : turretModePiece(turretMode == TurretMode.AIM),
                launcherPiece(launcherOwner.spinning(), robot.launcher.atSpeed()),
                piecesPiece(robot.colorSensor.lane().count(), robot.colorSensor.full())));
        // While a reset button is held, its hint takes the footer's place, so the page still fits.
        if (headingReset.pending() || cameraReset.pending() || leftCornerReset.pending() || rightCornerReset.pending()) {
            display.line(keepHoldingLine());
        } else {
            display.line(footerLine(pinpointPiece(robot.drive.localizerFault() == null, robot.drive.pinpointTrust(),
                    robot.drive.pinpointFaults()), loopTimer.lastMs(), LaunchSpeedTable.robotOffset()));
        }
        recordShot();
        publish();
    }

    /**
     * Whether the chassis aim drives the turn this loop: held, the turret LOCKED (an aiming turret
     * does the pointing), and not cancelled by the right stick since the button went down. A
     * cancel lasts until the button is let go.
     */
    private boolean chassisAim(boolean rightStick) {
        if (!circleAimHeld()) {
            if (chassisAimSinceNs != 0) {
                // One line per press, to compare with Square's.
                // aimErrorDeg is this loop's, the turret's own aim now the button is up; the press's
                // last chassis aim is the one to report.
                log.event(String.format(Locale.US, "chassis aim: let go after %.2f s, aim %s from %s, camera %s, %s",
                        (System.nanoTime() - chassisAimSinceNs) / 1e9,
                        Double.isNaN(lastChassisAimErrorDeg) ? "unknown" : String.format(Locale.US, "%+.1f° off", lastChassisAimErrorDeg),
                        lastChassisSource, chassisSawCell ? "locked a CELL" : "saw none of ours",
                        chassisAimCancelled ? "cancelled by the right stick" : "not cancelled"));
                chassisAimSinceNs = 0;
            }
            chassisAimCancelled = false;
            return false;
        }
        if (chassisAimSinceNs == 0) {
            chassisAimSinceNs = System.nanoTime();
            Pose pose = robot.drive.pose();
            log.event("chassis aim: pressed at " + (pose == null ? "no pose" : String.format(Locale.US,
                    "(%.1f, %.1f, %.0f°)", pose.x(), pose.y(), Math.toDegrees(pose.heading()))));
        }
        if (turretMode != TurretMode.LOCKED || chassisAimCancelled || routineActive()) return false;
        if (rightStick) {
            chassisAimCancelled = true;
            log.event("chassis aim cancelled: right stick");
            return false;
        }
        return true;
    }

    /**
     * Whether a Circle press in AIM turns the robot into the firing arc this loop ({@link ArcTurn},
     * {@link TeleOpConfig#circleTurnsIntoArc}): held as a plain fire, the aim outside the arc (or the
     * turn not yet finished), no routine driving, and not handed back by the right stick since the
     * press. One log line as it starts and one as it ends.
     */
    private boolean arcTurn(boolean rightStick) {
        boolean was = arcTurning;
        if (!circleFiresNow() || !TeleOpConfig.circleTurnsIntoArc || TurretSubsystem.lockedForward
                || turretMode != TurretMode.AIM) {
            arcTurnCancelled = false;
            arcTurnErrorDeg = Double.NaN;
            arcTurning = false;
            arcTurnedThisPress = false;
        } else {
            double aim = aimer.aimDeg();
            arcTurnErrorDeg = ArcTurn.errorDeg(aim, arcCentre(), firingArcLeftDeg,
                    firingArcRightDeg, TeleOpConfig.arcTurnMarginDegNow());
            boolean outside = !Double.isNaN(aim) && !TurretArc.contains(aim, arcCentre(),
                    firingArcLeftDeg, firingArcRightDeg);
            boolean wants = ArcTurn.turning(was, arcTurnErrorDeg, outside, 0.5 * TeleOpConfig.aimToleranceDeg);
            if (wants && rightStick && !arcTurnCancelled) {
                arcTurnCancelled = true;
                log.event("arc turn cancelled: right stick");
            }
            arcTurning = wants && !arcTurnCancelled && !routineActive();
            arcTurnedThisPress |= arcTurning;
        }
        if (arcTurning && !was) {
            // One solid orange as the turn starts, so the driver lets the robot turn (ArcLight.PULSE).
            arcLight.pulse(System.nanoTime() / 1_000_000L, (long) IndicatorSubsystem.ARC_TURN_PULSE_MS);
            log.event(String.format(Locale.US, "arc turn: aim %.0f° is behind the firing arc, turning %+.0f° to bring it in",
                    TurretEncoder.wrap180(aimer.aimDeg()), arcTurnErrorDeg));
        } else if (!arcTurning && was) {
            log.event(arcGiveUp.gaveUp() ? "arc turn: stopped, gave up" : circleFiresNow() && !arcTurnCancelled ? "arc turn: aim inside the firing arc" : "arc turn: stopped");
        }
        return arcTurning;
    }

    /** The arc turn's power: the chassis aim's gains on {@link #arcTurnErrorDeg} ({@link ChassisAimTurn}). */
    private double arcTurnPower() {
        return ChassisAimTurn.power(arcTurnErrorDeg, TeleOpConfig.chassisAimKp, TeleOpConfig.chassisAimMinTurn,
                TeleOpConfig.chassisAimMaxTurn, 0.5 * TeleOpConfig.aimToleranceDeg);
    }

    /**
     * The turn that brings the shot onto our CELL: the aim's error, which with the turret locked
     * is how far the robot must turn, times {@link TeleOpConfig#chassisAimKp}, lifted to
     * {@link TeleOpConfig#chassisAimMinTurn} so it does not stall short, and nothing inside half the
     * aim gate's tolerance, so it stops where the gate opens ({@link ChassisAimTurn}). No aim, no
     * turn: the robot holds its heading rather than guess.
     */
    private double chassisAimTurn() {
        return ChassisAimTurn.power(aimErrorDeg, TeleOpConfig.chassisAimKp, TeleOpConfig.chassisAimMinTurn,
                TeleOpConfig.chassisAimMaxTurn, 0.5 * TeleOpConfig.aimToleranceDeg);
    }

    /** {@code cell}'s camera sighting if it is fresh enough to aim by ({@link TurretAimer#SIGHTING_FRESH_MS}), else null. */
    private CellSighting freshSighting(HiveCell cell) {
        CellSighting s = robot.vision.sighting(cell);
        return s != null && s.ageMs() <= TurretAimer.SIGHTING_FRESH_MS ? s : null;
    }

    /**
     * The chassis aim's first camera lock in a press, one log line: the camera's bearing and range to
     * the CELL beside what the odometry would have said for the same CELL. Their gap is how far off
     * the pose is where it matters for a shot.
     */
    private String chassisLockLine() {
        HiveCell cell = chassisTarget.locked();
        CellSighting s = freshSighting(cell);
        double fwd = TurretSubsystem.turretForwardIn;
        double left = TurretSubsystem.turretLeftIn;
        double camDeg = s == null ? Double.NaN : TurretAim.fromRobotFrameDeg(s.rowCentreRobot(), fwd, left);
        double camRange = s == null ? Double.NaN : s.groundRangeFromIn(fwd, left);
        String line = String.format(Locale.US, "chassis aim: camera locked %s CELL, %+.1f° at %.0f in",
                ChassisAimTarget.driverName(cell), camDeg, camRange);
        Pose pose = robot.drive.poseReferenced() ? robot.drive.pose() : null;
        Vec3 row = HiveFieldPoints.rowCentre(cell, HiveCellState.UP);
        if (pose == null || row == null) return line + "; odometry: " + (pose == null ? "pose not on the field" : "no field point");
        double odoDeg = TurretAim.fromFieldDeg(pose.x(), pose.y(), pose.heading(), fwd, left, row.x(), row.y());
        double odoRange = TurretAim.rangeFromFieldIn(pose.x(), pose.y(), pose.heading(), fwd, left, row.x(), row.y());
        return line + String.format(Locale.US, "; odometry %+.1f° at %.0f in (gap %+.1f°, %+.1f in) from (%.1f, %.1f, %.0f°)",
                odoDeg, odoRange, TurretEncoder.wrap180(odoDeg - camDeg), odoRange - camRange,
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
    }

    /**
     * Square, one loop ({@link HiveFace}): held, with no grab driving, the robot turns to face the
     * CELL the turret aims at ({@link TurretAimer#cell}), {@link TeleOpConfig#squareFaceOffsetDeg}
     * off its forward: on the camera's bearing while it sees the CELL, else on the odometry's with a
     * referenced pose, else it searches. The camera's range ({@link #squareCameraRange}) is two or
     * more of that CELL's tags in a fresh frame, as the turret aims by. A log line as it goes down,
     * at each change of where its heading comes from, and as it is let go.
     */
    private void updateSquare(double nowS) {
        boolean held = controls.held(Action.FACE_HIVE) && !grabActive() && !TeleOpConfig.squareShootsAnywhere();
        HiveCell cell = aimer.cell();
        CellSighting sighting = cell == null ? null : freshSighting(cell);
        squareCameraRange = TurretAimer.aimsFromCamera(sighting, true);
        double cameraDeg = sighting == null ? Double.NaN : Math.toDegrees(sighting.bearingRad());
        double odometryDeg = Double.NaN;
        Pose pose = robot.drive.poseReferenced() ? robot.drive.pose() : null;
        Vec3 row = pose == null || cell == null ? null : HiveFieldPoints.rowCentre(cell, HiveCellState.UP);
        if (row != null) {
            odometryDeg = TurretAim.fromFieldDeg(pose.x(), pose.y(), pose.heading(), 0.0, 0.0, row.x(), row.y());
        }
        boolean headingOk = robot.drive.hasHeading() && robot.drive.pinpointTrust() != PinpointTrust.State.FAULTED;
        double headingDeg = headingOk ? Math.toDegrees(robot.drive.heading()) : Double.NaN;
        headingHistory.record(System.nanoTime(), headingDeg);
        double cameraHeadingDeg = sighting == null ? Double.NaN : headingHistory.at(sighting.captureTimeNs());
        squareTurnDeg = hiveFace.update(held, cameraDeg, cameraHeadingDeg, odometryDeg, headingDeg, nowS,
                squareFaceOffsetDeg(), 0.5 * TeleOpConfig.aimToleranceDeg, TeleOpConfig.aimToleranceDeg,
                squareReaimDeg(), squareSearchAfterS(), squareSearchSpanDeg());
        if (held && !squareHeld) {
            squareSinceS = nowS;
            squareFed = false;
            Pose here = robot.drive.pose();
            log.event("Square (face HIVE): pressed, turret " + turretMode
                    + (squareShoots() ? "" : ": faces the HIVE, no shot (Circle shoots with the turret LOCKED)")
                    + ", at " + (here == null ? "no pose" : String.format(Locale.US, "(%.1f, %.1f, %.0f°)%s",
                    here.x(), here.y(), Math.toDegrees(here.heading()), robot.drive.poseReferenced() ? "" : " not on the field")));
        }
        if (held && hiveFace.source() != loggedSquareSource) {
            log.event("Square: " + squareSourceNote(hiveFace.source(), cell, cameraDeg, odometryDeg,
                    sighting == null ? 0 : sighting.tagCount()));
        }
        if (!held && squareHeld) {
            log.event(String.format(Locale.US, "Square: let go after %.2f s, last %s, %s",
                    nowS - squareSinceS, loggedSquareSource, squareFed ? "fed" : "no feed"));
        }
        loggedSquareSource = hiveFace.source();
        squareHeld = held;
        if (held && robot.feeder.state() == FeederSubsystem.State.FEED) squareFed = true;
        log.put("/Controls/SquareTurnDeg", squareTurnDeg);
        log.put("/Controls/SquareErrorDeg", hiveFace.errorDeg());
        log.put("/Controls/SquareSettled", hiveFace.settled() ? 1 : 0);
        log.put("/Controls/SquareSource", hiveFace.source().ordinal());
        log.put("/Controls/SquareCameraRange", squareCameraRange ? 1 : 0);
    }

    /** Square's log line for where its heading now comes from. Pure. */
    static String squareSourceNote(HiveFace.Source source, HiveCell cell, double cameraDeg, double odometryDeg, int tags) {
        String name = cell == null ? "no CELL chosen" : ChassisAimTarget.driverName(cell) + " CELL";
        switch (source) {
            case CAMERA:
                return String.format(Locale.US, "camera on the %s, %d tag%s, %+.1f° off forward", name, tags,
                        tags == 1 ? "" : "s", cameraDeg);
            case ODOMETRY:
                return String.format(Locale.US, "no tags yet, turning by odometry to the %s (%+.1f°)", name, odometryDeg);
            case SEARCH:
                return "no tags yet, searching (" + (Double.isNaN(odometryDeg)
                        ? "no pose on the field" : "the odometry's turn ended with none in view") + ")";
            default:
                return "off";
        }
    }

    /** Square shoots: the turret aims (AIM, not locked forward). LOCKED, it only faces the HIVE. */
    private boolean squareShoots() {
        return !TurretSubsystem.lockedForward && turretMode == TurretMode.AIM;
    }

    /**
     * Square's turn: the chassis aim's gains on {@link #squareTurnDeg} ({@link ChassisAimTurn}), no
     * faster than {@link TeleOpConfig#squareSearchTurn} while it searches.
     */
    private double squareTurnPower() {
        double max = hiveFace.searching() ? squareSearchTurn() : TeleOpConfig.chassisAimMaxTurn;
        return ChassisAimTurn.power(squareTurnDeg, TeleOpConfig.chassisAimKp, TeleOpConfig.chassisAimMinTurn,
                max, 0.5 * TeleOpConfig.aimToleranceDeg);
    }

    /**
     * Square's launcher: spun up to the launch speed as a press that shoots starts, if it is idle,
     * and idled {@link TeleOpConfig#launcherKeepSpinningAfterSquareS} after it ends, whoever spun it
     * up: letting go is "done shooting" ({@link LauncherOwner}).
     */
    private void squareLauncher() {
        boolean wants = squareHeld && squareShoots();
        if (wants && !squarePressSeen) {
            squarePressSeen = true;
            applyLauncher(launcherOwner.squarePressStarted());
        } else if (!wants && squarePressSeen) {
            squarePressSeen = false;
            applyLauncher(launcherOwner.squarePressEnded(System.nanoTime() / 1e9, keepSpinningAfterSquareS()));
        }
        applyLauncher(launcherOwner.tick(System.nanoTime() / 1e9));
    }

    /**
     * The Robot page's top: what the Match page used to carry for the people testing (7 Nov 2026),
     * above every subsystem's own block.
     */
    @Override
    protected void describeRobotPage(Display display) {
        display.section("Basic Drive");
        display.line(launchSpeedLine(launchSpeed()));
        display.status("Intake", intakeRunning() ? Display.Level.OK : Display.Level.WARN, intakeState()
                + (TeleOpConfig.intakeAlwaysOn ? "" : " (battery saving: runs while R2 is held)"));
        if (squareHeld) {
            HiveFace.Source source = hiveFace.source();
            display.line("Square: " + (source == HiveFace.Source.CAMERA ? "camera on the CELL"
                    : source == HiveFace.Source.ODOMETRY ? "no tags yet, turning by odometry"
                    : source == HiveFace.Source.SEARCH ? "no tags yet, searching" : "off")
                    + (squareShoots() ? (squareCameraRange ? " · camera range: shoots on target" : " · no shot until 2 tags")
                    : " · turret LOCKED: no shot"));
        }
        String pick = picker.line();
        if (!pick.isEmpty()) display.line(pick);
        String gather = gatherer.line();
        if (!gather.isEmpty()) display.line(gather);
        if (circleFiresNow()) {
            display.line("Circle: firing (turret " + turretMode + ")");
        } else if (circleAimHeld()) {
            display.line(chassisAimCancelled ? "Circle: handed back by the right stick, no fire (let go to re-arm)"
                    : turretMode == TurretMode.AIM ? "Chassis aim: off while the turret aims (lock it first)"
                    : "Circle: turning onto the CELL, fires when on it · " + chassisTarget.describe());
        }
        showPinpoint();
        display.status("Mode", robotCentric() ? Display.Level.WARN : Display.Level.OK,
                robotCentric() || !robot.drive.isFieldCentric() ? "robot-centric" : "field-centric");
        display.status("Speed", Display.Level.OK, slowHeld ? "slow" : "normal");
        if (headingLock.held()) {
            display.status("Heading lock", headingLock.holding() ? Display.Level.OK : Display.Level.WARN,
                    headingLock.holding() ? String.format(Locale.US, "holding %.0f°", Math.toDegrees(headingLock.targetRad()))
                            : "stick snap only (no heading)");
        }
        display.status("FLOWER stick", Display.Level.OK, (robot.flowerStick.waitingToClear() ? "out until clear of the FLOWER" : robot.flowerStick.extended() ? "out" : "in") + (robot.flowerStick.limp() ? ", servo limp" : ", servo holding")
                + (robot.flowerStick.hasRoller() ? (robot.flowerStick.rollerPowerNow() != 0.0 ? ", roller on" : ", roller off") : ""));
        display.line("Intake: " + (picker.active() ? "FLOWER pick" : gatherer.active() ? "GARDEN gather" : intakeArbiter.owner().toString().toLowerCase(Locale.US)));
        if (!LaunchSpeedTable.enabled) {
            display.line(String.format(Locale.US, "Speed table: OFF, launch speed %.0f + trim",
                    LauncherSubsystem.targetTicksPerSecond));
        } else if (!Double.isNaN(tableTps)) {
            display.line(String.format(Locale.US, "Speed table: ON, %.0f ticks/s at %.0f in (%s)", tableTps,
                    tableRangeIn, "range"));
        } else {
            display.line(LaunchSpeedTable.usableRows() > 0 ? "Speed table: ON, no range yet: configured speed"
                    : "Speed table: ON but no rows: configured speed");
        }
        if (!Double.isNaN(lastShotRangeIn)) {
            display.line(String.format(Locale.US, "Last shot: %.0f in (%s) at %.0f ticks/s", lastShotRangeIn,
                    lastShotRangeSource, robot.launcher.lastShotTargetTicksPerSecond()));
        }
        if (volleys.volleys() > 0) {
            display.line(volleys.summary());
            volleys.forEachRecent(VOLLEY_LINES, display::line);
        }
        if (turretMode == TurretMode.AIM) {
            display.line(aimer.line());
        } else {
            display.status("Turret", Display.Level.WARN, "LOCKED forward: the driver points the robot (chassis aim)"
                    + (aimer.trimDeg() == 0.0 ? "" : String.format(Locale.US, " · trim %+.1f°", aimer.trimDeg())));
        }
        display.line("Gates (shadow" + (TeleOpConfig.enforceAtSpeedGate || TeleOpConfig.enforceAimGate ? ", some enforced" : "")
                + "): " + gates.summary());
        showHeadingCheck();
        if (poseNote != null) display.line("Last pose fix: " + poseNote);
        if (autoParkNote != null) display.line(autoParkNote);
        showAim();
    }

    /** The status line's launcher piece: READY in green, SPIN in amber, IDLE plain. */
    static String launcherPiece(boolean spinning, boolean atSpeed) {
        if (!spinning) return "IDLE";
        return atSpeed ? Display.colored("READY", Display.Level.OK) : Display.colored("SPIN", Display.Level.WARN);
    }

    /**
     * The status line's turret mode piece, because it decides what the driver's Circle does: green AIM
     * (Circle fires), amber LOCKED (Circle turns, then fires; the Controls page says so). Left out on a
     * robot locked forward.
     */
    static String turretModePiece(boolean aim) {
        return aim ? Display.colored("AIM", Display.Level.OK) : Display.colored("LOCKED", Display.Level.WARN);
    }

    /**
     * The status line's lane piece: the lane tracker's count, "4 IN", green while the sensor sees the
     * lane full (the robot's light means the same). Just the number, no "FULL" beside it, which read as a
     * contradiction when the two disagreed (mentor, 7 Nov 2026). The count is the tracker's guess (data
     * only, never decided from); a green count under 4 is the tracker missing a piece, plain to the drive
     * team and the coach, which is how it gets better.
     */
    static String piecesPiece(int count, boolean sensorFull) {
        return Display.colored(count + " IN", sensorFull ? Display.Level.OK : null);
    }

    /**
     * The Match page's status line, medium, under the trims: the turret mode (null on a robot locked
     * forward), the launcher, the lane, one row (mentor, 4 Dec 2026: each was a huge line of its own,
     * and the page ran off the screen).
     */
    static String statusLine(String turretModePiece, String launcherPiece, String piecesPiece) {
        String sep = " \u00b7 ";
        return Display.medium((turretModePiece != null ? turretModePiece + sep : "") + launcherPiece + sep + piecesPiece);
    }

    /**
     * The alert slot's texts, most urgent first ({@link #matchAlerts}): first why a fire button did
     * nothing, then what needs doing. Each fits one huge row (about 20 characters).
     */
    static final String ALERT_TURN_TO_FIRE = "TURN ROBOT TO FIRE";
    static final String ALERT_WAIT_FOR_ARC = "WAIT: OUT OF ARC";
    static final String ALERT_OUTSIDE_ARC = "OUT OF ARC: MAY HIT";
    static final String ALERT_WRONG_NECTAR = "WRONG NECTAR: EJECT";
    static final String ALERT_WAITING_FOR_4 = "WAITING FOR 4";
    static final String ALERT_CELL_DOWN = "OUR CELL IS DOWN";
    static final String ALERT_FEED_STUCK = "FEED STUCK: UNJAM";
    static final String ALERT_TURRET_DROPPED = "TURRET: TOGGLE AIM";
    static final String ALERT_NO_PINPOINT = "NO PINPOINT";
    static final String ALERT_INTAKE_OFF = "INTAKE OFF";
    static final String ALERT_ROBOT_CENTRIC = "ROBOT-CENTRIC";
    static final String ALERT_SQUARE_LOCKED = "SQUARE: AIM TURRET";
    static final String ALERT_FLOWER_STICK_OUT = "FLOWER STICK OUT";
    static final String ALERT_TURRET_ZERO = "TURRET ZERO OFF?";
    static final String[] MATCH_ALERTS = {ALERT_TURN_TO_FIRE, ALERT_WAIT_FOR_ARC, ALERT_OUTSIDE_ARC,
            ALERT_WRONG_NECTAR, ALERT_WAITING_FOR_4, ALERT_CELL_DOWN, ALERT_FEED_STUCK, ALERT_TURRET_DROPPED,
            ALERT_NO_PINPOINT, ALERT_INTAKE_OFF, ALERT_ROBOT_CENTRIC, ALERT_SQUARE_LOCKED, ALERT_FLOWER_STICK_OUT,
            ALERT_TURRET_ZERO};

    /** The alert slot: the first alert that holds, huge and amber (never red: red is an alliance). */
    static String matchAlertLine(String alert) {
        return Display.huge(alert, Display.Level.WARN);
    }

    /**
     * Under the alert slot, small and amber: every other alert that holds, "also: INTAKE OFF ·
     * TURRET ZERO OFF?", so a second problem is never hidden behind the first. Null with none.
     */
    static String alsoLine(List<String> alerts) {
        if (alerts.size() < 2) return null;
        StringBuilder b = new StringBuilder("also: ");
        for (int i = 1; i < alerts.size(); i++) b.append(i > 1 ? " \u00b7 " : "").append(alerts.get(i));
        return Display.small(b.toString(), Display.Level.WARN);
    }

    /** The last line while a reset button is held, small, in the footer's place. */
    static String keepHoldingLine() {
        return Display.small(KEEP_HOLDING, null);
    }

    /**
     * Every alert that holds, most urgent first, into {@code out} (cleared first): the alert slot shows
     * the first and {@link #alsoLine} the rest. A fire button that did nothing says why first. A lost
     * Pinpoint has its own alert above the page (RobotOpMode).
     */
    private void matchAlerts(List<String> out) {
        out.clear();
        if (arcBlocked) out.add(turretMode == TurretMode.AIM ? ALERT_TURN_TO_FIRE : ALERT_WAIT_FOR_ARC);
        else if (outsideArc) out.add(ALERT_OUTSIDE_ARC);
        // The feed gate stays shut to every fire button (FeedGateSubsystem.shutWhile): say why, and the way out.
        if (robot.colorSensor.wrongNectarMayBeIn()) out.add(ALERT_WRONG_NECTAR);
        if (fullHold.holds()) out.add(ALERT_WAITING_FOR_4);
        if (cellHold.holds()) out.add(ALERT_CELL_DOWN);
        // The throat beam sees a ball held at the wheels, or none coming with the lane holding:
        // unjam (hold) backs it out. Only with the beam fitted (BeamBreakSubsystem).
        if (robot.beams.feedStuck()) out.add(ALERT_FEED_STUCK);
        // A dropped hold stays dropped until a new request (Fruitport, 21 Nov 2026: 19429's turret
        // dropped 0.7 s into one TeleOp and fired blind for the rest of it, the Robot page's note
        // unread). The AIM / LOCKED toggle asks again.
        if (!TurretSubsystem.lockedForward && robot.turret.faultNote() != null) out.add(ALERT_TURRET_DROPPED);
        if (!robot.drive.hasHeading() && !robot.drive.pinpointLost()) out.add(ALERT_NO_PINPOINT);
        if (TeleOpConfig.intakeAlwaysOn && !intakeRunning()) out.add(ALERT_INTAKE_OFF);
        if (robotCentric() || !robot.drive.isFieldCentric()) out.add(ALERT_ROBOT_CENTRIC);
        if (squareHeld && !squareShoots()) out.add(ALERT_SQUARE_LOCKED);
        if (robot.flowerStick.extended() || robot.flowerStick.waitingToClear()) out.add(ALERT_FLOWER_STICK_OUT);
        // A trim that big most likely means the turret's zero is off: swing it across its mark (mentor, 18 Nov 2026).
        if (!TurretSubsystem.lockedForward && aimTrimLoud(aimer.trimDeg())) out.add(ALERT_TURRET_ZERO);
    }

    /** The intake is running, or waiting on a full lane, rather than off. */
    private boolean intakeRunning() {
        return grabActive() || intakeArbiter.owner() != IntakeArbiter.Owner.NONE;
    }

    /** The Match page's intake line: who runs it, or OFF. */
    private String intakeState() {
        if (picker.active()) return "FLOWER pick";
        if (gatherer.active()) return "GARDEN gather";
        if (!intakeRunning()) return "OFF";
        if (robot.intake.pastFull()) return robot.colorSensor.full() ? "driver, past full" : "driver";
        return robot.colorSensor.full() ? "on, holding (lane full)" : "on";
    }

    /** A FLOWER pick or a GARDEN gather is driving the robot and running the intake. */
    private boolean grabActive() {
        return picker.active() || gatherer.active();
    }

    /** A grab is driving the robot: the sticks wait. */
    private boolean routineActive() {
        return grabActive();
    }

    private void setIntake(IntakeSubsystem.State state) {
        switch (state) {
            case IN:
                robot.intake.intake();
                break;
            case OUT:
                robot.intake.eject();
                break;
            default:
                robot.intake.idle();
        }
    }

    /**
     * The feeder, decided every loop: unjam wins (clearing a jam is always allowed), then fire.
     * Pressed with the launcher idle, fire spins it up first and feeds once it reaches launch
     * speed, whatever the gates are set to: 17 presses on 1 Nov 2026 fired an idle launcher and did
     * nothing. Otherwise it feeds at once unless an enforced gate is closed, and an enforced gate
     * only holds back the start of a feed, never cuts one ({@code FeederSubsystem.requestFor}).
     * Every press is one log line with what a gate would have said.
     */
    private void fire() {
        // Square held with the turret aiming is a fire too, gated on the camera's range below; a
        // Circle held with it is the driver's own call and fires as Circle does.
        boolean circleHeld = fireButtonHeld();
        squareFires = squareHeld && squareShoots() && !circleHeld;
        boolean fireHeld = circleHeld || squareFires;
        boolean pressed = fireHeld && !lastFire;
        firePressedThisLoop = pressed;
        if (pressed) {
            boolean wasIdle = !launcherOwner.spinning();
            applyLauncher(launcherOwner.operatorFire(unjamHeld()));
            if (wasIdle && launcherOwner.spinning()) spunUpByFire = true;
        }
        if (!fireHeld) spunUpByFire = false;
        gates.evaluate(launcherOwner.spinning(), robot.launcher.atSpeed(), aimErrorDeg, TeleOpConfig.aimToleranceDeg);
        // The aim gate also holds while the chassis aim is turning the robot, and always for Circle's
        // aim-and-fire: the feed waits until the robot is on the CELL.
        boolean enforceAim = TeleOpConfig.enforceAimGate || (TeleOpConfig.chassisAimGate && chassisAimDriving)
                || circleAimFires || squareFires;
        // The firing arc is enforced for every feed unless this robot's drivers make the call
        // (TeleOpConfig.enforceFiringArc): behind it a ball goes back over the robot.
        outsideArc = !TurretArc.allowsFeed(TurretSubsystem.lockedForward ? 0.0 : robot.turret.angleDegrees(),
                turretMode == TurretMode.AIM ? aimer.aimDeg() : Double.NaN, arcCentre(),
                firingArcLeftDeg, firingArcRightDeg);
        arcBlocked = TeleOpConfig.enforceFiringArc && outsideArc;
        // TeleOpConfig.circleTurnsIntoArc: a Circle press in AIM waits for the aim to come inside
        // the arc, on every robot, while the arc turn brings it there (ArcTurn). It is not a refusal:
        // no rumble, no refusal line, no light.
        boolean arcWaiting = arcTurning && outsideArc;
        // The arc turn's give-up (TeleOpConfig.arcTurnGiveUpS): a Circle in AIM held with the aim
        // outside the arc that long lifts the arc for the rest of the press (the turret's arc above,
        // from the next loop), so a robot that cannot turn still shoots.
        arcGiveUp.update(fireHeld, !outsideArc,
                shotButton == CirclePress.Button.CIRCLE && circleFires && TeleOpConfig.circleTurnsIntoArc,
                System.nanoTime() / 1e9, TeleOpConfig.arcTurnGiveUpS);
        if (arcGiveUp.justGaveUp()) {
            log.event(String.format(Locale.US,
                    "arc turn: gave up after %.2f s outside the firing arc, the turret goes the rest of the way: turret %.0f°, aim %s",
                    TeleOpConfig.arcTurnGiveUpS, TurretEncoder.wrap180(robot.turret.angleDegrees()),
                    Double.isNaN(aimer.aimDeg()) ? "none" : String.format(Locale.US, "%.0f°", TurretEncoder.wrap180(aimer.aimDeg()))));
        }
        // The at-speed gate gives up after TeleOpConfig.atSpeedGiveUpS (SpeedGiveUp), except for a
        // press that spun the launcher up from idle.
        // Speed only gates a feed's start (FeederSubsystem.requestFor), so the clock stops once the
        // feeder runs: a volley's dips never count toward a give-up (mentor, 9 Dec 2026).
        boolean atSpeed = robot.launcher.atSpeed();
        boolean feeding = robot.feeder.state() == FeederSubsystem.State.FEED;
        boolean speedGaveUp = speedGiveUp.update(fireHeld, atSpeed,
                TeleOpConfig.enforceAtSpeedGate && launcherOwner.spinning() && !spunUpByFire && !feeding,
                System.nanoTime() / 1e9, TeleOpConfig.atSpeedGiveUpS);
        if (speedGiveUp.justGaveUp()) {
            log.event(String.format(Locale.US,
                    "fire: launcher not at speed after %.2f s held, feeding anyway: left %.0f, right %.0f, target %.0f ticks/s",
                    TeleOpConfig.atSpeedGiveUpS, robot.launcher.leftTicksPerSecond(),
                    robot.launcher.rightTicksPerSecond(), robot.launcher.target()));
        }
        boolean speedOk = atSpeed || speedGaveUp;
        boolean open = gates.enforcedOpen(TeleOpConfig.enforceAtSpeedGate && !speedGaveUp, enforceAim)
                && (!spunUpByFire || atSpeed) && !arcBlocked && !arcWaiting;
        // The drive team's two optional rules (FeedHold), each holding a feed's start for at most
        // its give-up time: a full lane, and our end's CELL not seen down.
        double holdNowS = System.nanoTime() / 1e9;
        boolean lastSeconds = secondsSincePlay() >= MatchEnd.TELEOP_S - TeleOpConfig.fullLoadOffLastS;
        FeedHold.Verdict fullVerdict = fullHold.update(TeleOpConfig.fullLoadGate, fireHeld,
                robot.colorSensor.full() || lastSeconds, holdNowS, TeleOpConfig.fullLoadGiveUpS);
        FeedHold.Verdict cellVerdict = cellHold.update(TeleOpConfig.holdFireAtDownCell, fireHeld,
                ourCell != OurCell.Reading.DOWN, holdNowS, TeleOpConfig.downCellGiveUpS);
        logHold("full load", fullHold, lastFullVerdict, fullVerdict, holdNowS, String.format(Locale.US,
                "lane count %d, %s", robot.colorSensor.lane().count(), robot.colorSensor.full() ? "full" : "not full"));
        logHold("our CELL down", cellHold, lastCellVerdict, cellVerdict, holdNowS, "our CELL " + ourCell);
        lastFullVerdict = fullVerdict;
        lastCellVerdict = cellVerdict;
        open = open && !fullHold.holds() && !cellHold.holds();
        // Square: only on the camera's range, with the turret on the CELL and at launch speed (HiveFace).
        if (squareFires) {
            open = open && HiveFace.mayFeed(squareShoots(), squareCameraRange,
                    gates.verdict(FireGates.Gate.AIM_ON_TARGET) == FireGates.Verdict.PASS, speedOk, squareSteady());
        }
        // Circle alone in LOCKED: the feed waits until the robot is on the CELL and at speed.
        if (circleAimShot()) {
            open = CirclePress.mayFeed(CirclePress.Kind.AIM_AND_FIRE, open,
                    gates.verdict(FireGates.Gate.AIM_ON_TARGET), speedOk);
        }
        if (pressed) {
            log.event(fireLine(open));
        }
        boolean wantsFeed = fireHeld;
        boolean refusing = wantsFeed && arcBlocked && !arcTurning;
        if (!wantsFeed) arcRumbled = false;
        if (refusing && !arcRefusing) {
            log.event(String.format(Locale.US, "fire: refused, outside the firing arc (turret %.0f°, aim %s, arc +%.0f/-%.0f° about %.1f°, the aim trim)",
                    TurretEncoder.wrap180(robot.turret.angleDegrees()),
                    Double.isNaN(aimer.aimDeg()) ? "none" : String.format(Locale.US, "%.0f°", TurretEncoder.wrap180(aimer.aimDeg())),
                    firingArcLeftDeg, firingArcRightDeg, arcCentre()));
            // Once per hold: a turret at the arc's edge flaps in and out of it, and each re-entry
            // would buzz again.
            if (!arcRumbled) gamepad1.rumble(1.0, 1.0, ARC_RUMBLE_MS);
            arcRumbled = true;
        }
        arcRefusing = refusing;
        // The robot's orange light: steady while the shot is behind the arc, so the driver sees it
        // before pressing; flashing while a fire is held there, refused or (arc not enforced) fed.
        // With TeleOpConfig.circleTurnsIntoArc the light stays out of normal driving: it flashes only
        // for a fire held outside the arc that nothing is turning into it (refused, or with the arc
        // not enforced, fed anyway).
        ArcLight.State light = arcLight.update(TeleOpConfig.circleTurnsIntoArc
                        ? wantsFeed && outsideArc && !arcTurning : outsideArc,
                wantsFeed, System.nanoTime() / 1_000_000L);
        // In the log, so a light the drive team never saw can be told from one never shown.
        if (light != arcLightShown) log.event("indicator: firing arc " + light);
        if (light == ArcLight.State.FLASH && arcLightShown != ArcLight.State.FLASH) {
            if (!arcBlocked) {
                log.event(String.format(Locale.US, "fire: outside the firing arc, fed anyway: the arc is not enforced on this robot (turret %.0f°, aim %s)",
                        TurretEncoder.wrap180(robot.turret.angleDegrees()),
                        Double.isNaN(aimer.aimDeg()) ? "none" : String.format(Locale.US, "%.0f°", TurretEncoder.wrap180(aimer.aimDeg()))));
            }
        }
        arcLightShown = light;
        lastFire = fireHeld;
        // requestFor's "at speed" is the enforced gates' verdict here, and it is always required:
        // with nothing enforced the gates are always open.
        FeederSubsystem.State feed = FeederSubsystem.requestFor(fireHeld, unjamHeld(),
                open, true, robot.feeder.state() == FeederSubsystem.State.FEED);
        // Unlike the other gates, the arc also stops a feed already going: the robot turned the CELL behind.
        if (arcBlocked && feed == FeederSubsystem.State.FEED) feed = FeederSubsystem.State.IDLE;
        // The match is over (MatchEnd): nothing feeds, not a press, a Square shot or an unjam.
        if (launchingEnded()) feed = FeederSubsystem.State.IDLE;
        // Orange, flashing: a held fire whose first ball waits for launch speed. Once the feeder runs,
        // nothing waits for speed, so a volley's dips show nothing (mentor, 9 Dec 2026).
        speedLightShown = SpeedGiveUp.light(fireHeld, launcherOwner.spinning(), atSpeed,
                feed == FeederSubsystem.State.FEED);
        switch (feed) {
            case FEED:
                robot.feeder.feed();
                break;
            case REVERSE:
                robot.feeder.reverse();
                break;
            default:
                robot.feeder.idle();
        }
    }

    /**
     * The end of the match on the robot's clock ({@link MatchEnd}): from 2:00 less
     * {@link TeleOpConfig#matchEndMarginS} after PLAY the feeder stops, the launcher spins down to 0
     * and stays there, and the Match page says so. G404: no powered movement after the end of
     * TELEOP. One log line, with whether a fire or a feed was cut.
     */
    private void endOfMatch() {
        if (TeleOpConfig.stopLaunchingAtMatchEnd
                && matchEnd.update(secondsSincePlay(), TeleOpConfig.matchEndMarginS)) {
            boolean feeding = robot.feeder.state() == FeederSubsystem.State.FEED;
            robot.feeder.idle();
            sentLaunchTps = Double.NaN;
            robot.launcher.spinDown();
            log.event(String.format(Locale.US,
                    "match end: launching stopped at %.2f s after PLAY (2:00 less %.2f s): feeder idle, launcher off%s%s",
                    secondsSincePlay(), TeleOpConfig.matchEndMarginS,
                    feeding ? ", a feed cut" : "", fireButtonHeld() ? ", fire held" : ""));
        }
        if (launchingEnded()) {
            display.status("Match end", Display.Level.WARN, "launcher off: press stop (G404)");
        }
    }

    /** One log line as a {@link FeedHold} starts holding a press, and one as it lets it through. */
    private void logHold(String rule, FeedHold hold, FeedHold.Verdict was, FeedHold.Verdict now, double nowS, String detail) {
        if (now == was) return;
        if (now == FeedHold.Verdict.WAITING) {
            log.event("fire: held back (" + rule + "): " + detail);
        } else if (was == FeedHold.Verdict.WAITING && (now == FeedHold.Verdict.PASS || now == FeedHold.Verdict.GAVE_UP)) {
            log.event(String.format(Locale.US, "fire: %s after %.2f s (%s): %s",
                    now == FeedHold.Verdict.PASS ? "let through" : "gave up waiting, fired anyway",
                    hold.heldS(nowS), rule, detail));
        }
    }

    /**
     * Our end's CELL ({@link OurCell}): the turret's aimed CELL, else the near-end one by the pose,
     * read against our HIVE's state.
     */
    private OurCell.Reading ourCellNow() {
        HiveTracker hive = robot.hive.of(setup.alliance());
        if (hive == null) return OurCell.Reading.UNKNOWN;
        HiveCell cell = aimer.cell() != null ? aimer.cell() : nearEndCell;
        return OurCell.of(cell, setup.alliance(), hive.state(), hive.position());
    }

    /** The match is over and launching has stopped: {@link #endOfMatch}. */
    private boolean launchingEnded() {
        return TeleOpConfig.stopLaunchingAtMatchEnd && matchEnd.over();
    }

    /** The firing arc's part of the robot's indicator light: {@link ArcLight}, decided in {@link #fire()}. */
    @Override
    protected ArcLight.State arcLight() {
        return arcLightShown;
    }

    /** The at-speed part of the robot's indicator light: orange, flashing, decided in {@link #fire()}. */
    @Override
    protected boolean speedLight() {
        return speedLightShown;
    }

    /**
     * The driver's Circle asks for a shot: a fire press ({@link #circleFires}), or an aim-and-fire
     * press not handed back ({@link #circleAimShot}). Same spin-up, gates and feed.
     */
    private boolean fireButtonHeld() {
        return circleFiresNow() || circleAimShot();
    }

    /** Circle fires as in AIM this loop: the driver's press. */
    private boolean circleFiresNow() {
        return circleFires;
    }

    /** The shot this loop is Circle's aim-and-fire, so it waits for the turn. */
    private boolean circleAimShot() {
        return CirclePress.wantsFire(circleAimFires, CirclePress.Kind.AIM_AND_FIRE, chassisAimCancelled);
    }

    /** Circle is held as the chassis aim: a press that began with the turret LOCKED. */
    private boolean circleAimHeld() {
        return shotHeld && !circleFires;
    }

    /** Unjam on either pad: it reverses the feeder as well as the intake. */
    private boolean unjamHeld() {
        return controls.held(Action.UNJAM) || controls.held(Action.DRIVER_UNJAM);
    }

    /** One fire press, for the log: launcher, aim, trim, pose, gates, and what happened. */
    private String fireLine(boolean open) {
        Pose pose = robot.drive.pose();
        String where = pose == null ? "no pose"
                : String.format(Locale.US, "pose (%.1f, %.1f, %.0f°)%s", pose.x(), pose.y(),
                Math.toDegrees(pose.heading()), robot.drive.poseReferenced() ? "" : " not on the field");
        String outcome = unjamHeld() ? "not fed: unjam is held"
                : arcTurning && outsideArc ? "TURNING: the robot turns the CELL into the firing arc, then feeds"
                : arcBlocked ? "NOT FED: outside the turret's firing arc (CELL behind)"
                : !open && squareFires && !squareCameraRange ? "WAITING: Square, no tags yet (feeds on the camera's range)"
                : !open && spunUpByFire ? "SPINNING UP: feeds at launch speed"
                : !open ? "WAITING: an enforced gate is closed"
                : gates.anyWouldBlock() ? "fired; a gate would have blocked it (shadow)" : "fired; gates clear";
        return String.format(Locale.US, "fire (%s): launcher %.0f/%.0f ticks/s%s%s, %s, aim %s (%s), trim %+.1f°, turret %s, %s, gates %s → %s",
                circleAimFires ? "driver's Circle, aim then fire" : squareFires
                        ? "driver's Square, facing the HIVE" : "driver's Circle",
                (robot.launcher.leftTicksPerSecond() + robot.launcher.rightTicksPerSecond()) / 2.0,
                robot.launcher.target(), launcherOwner.spinning() ? "" : " (idle)",
                robotOffsetNote(LaunchSpeedTable.robotOffset()),
                nectarBoostNote(nectarBoostHeld, nectarBoostTps),
                Double.isNaN(aimErrorDeg) ? "unknown" : String.format(Locale.US, "%+.1f°", aimErrorDeg),
                aimer.source(), aimer.trimDeg(), turretMode, where, gates.summary(), outcome);
    }

    /**
     * The operator's light bar, sent only when it changes. No rumble at launch speed (mentor, 18 Nov
     * 2026): at speed flaps with every shot's dip and the moving range target, and it buzzed all match.
     */
    private void lightBar() {
        Bar now = !launcherOwner.spinning() ? Bar.IDLE : robot.launcher.atSpeed() ? Bar.AT_SPEED : Bar.SPINNING;
        if (now == bar) return;
        switch (now) {
            case AT_SPEED:
                gamepad2.setLedColor(0.0, 1.0, 0.0, Gamepad.LED_DURATION_CONTINUOUS);
                break;
            case SPINNING:
                gamepad2.setLedColor(1.0, 0.6, 0.0, Gamepad.LED_DURATION_CONTINUOUS);
                break;
            default:
                gamepad2.setLedColor(0.0, 0.0, 1.0, Gamepad.LED_DURATION_CONTINUOUS);
        }
        bar = now;
    }

    /** On the INIT page: robot-centric if it is, and a FLOWER pick button Panels cannot use. */
    private void showControlsNotes() {
        if (robotCentric()) {
            display.status("Drive", Display.Level.WARN, "ROBOT-CENTRIC");
        }
        if (TeleOpConfig.flowerPickButton != null && !TeleOpConfig.flowerPickButton.isFaceOrDpad()) {
            display.status("FLOWER pick", Display.Level.WARN, TeleOpConfig.flowerPickButton.label
                    + " is not a face button or D-pad: the pick stays on " + ControlScheme.DEFAULT_FLOWER_PICK.label);
        }
    }

    /**
     * One match-log line per shot the launcher counted in its last update, with the range it was
     * taken from, so the log is #80's table: target, dip, range, and a hit or miss added by hand.
     */
    private void recordShot() {
        if (robot.launcher.shotJustDetected()) {
            lastShotRangeIn = shotRangeIn();
            lastShotRangeSource = rangeSource();
            log.event(String.format(Locale.US, "shot %d: target %.0f ticks/s, dip %.0f, range %s",
                    robot.launcher.shots(), robot.launcher.lastShotTargetTicksPerSecond(),
                    robot.launcher.lastShotDipTicksPerSecond(),
                    Double.isNaN(lastShotRangeIn) ? "unknown"
                            : String.format(Locale.US, "%.0f in (%s)", lastShotRangeIn, lastShotRangeSource)));
            volleys.shot(secondsSincePlay(), robot.launcher.lastShotTargetTicksPerSecond(),
                    robot.launcher.lastShotDipTicksPerSecond(), lastShotRangeIn, shortRangeSource());
        }
    }

    /**
     * The horizontal range from the turret axis to the CELL a shot was aimed at, inches (the speed
     * table's range). While Circle aims the chassis it is the range to the CELL Circle is on: the
     * camera's, else to where the camera last saw it ({@link ChassisAimTarget}'s anchor), so the
     * aim and the launch speed are for the same CELL and neither needs the pose to be right.
     * Otherwise: the camera's ground range to the nearest fresh CELL of our alliance (any CELL if the alliance is not chosen yet), else the
     * pose's range from the turret axis to the raised row of our CELL at the robot's end of the
     * field, the one the turret aims at ({@link TurretAim#nearEndCell}), else NaN. Sets
     * {@link #lastShotRangeSource} to say which.
     */
    private double shotRangeIn() {
        Alliance alliance = setup.alliance();
        double best = Double.NaN;
        for (CellSighting sighting : robot.vision.sightings()) {
            if (sighting == null || sighting.ageMs() > SIGHTING_FRESH_MS) continue;
            if (alliance != Alliance.UNKNOWN && !sighting.cell().belongsTo(alliance)) continue;
            double range = sighting.groundRangeFromIn(TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn);
            if (Double.isNaN(best) || range < best) best = range;
        }
        cameraRangeIn = best;
        poseRangeIn = poseRangeIn(alliance);
        // Square shoots on the camera's range to the CELL the turret aims at, two tags or more.
        if (squareHeld && squareCameraRange) {
            CellSighting sighting = freshSighting(aimer.cell());
            if (sighting != null) {
                double range = sighting.groundRangeFromIn(TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn);
                cameraRangeIn = range;
                rangeFrom = RangeFrom.CAMERA;
                rangeCell = aimer.cell();
                return range;
            }
        }
        double circleRange = chassisAiming ? chassisTarget.rangeIn() : Double.NaN;
        if (!Double.isNaN(circleRange)) {
            boolean camera = chassisTarget.source() == ChassisAimTarget.Source.CAMERA;
            if (camera) cameraRangeIn = circleRange;
            rangeFrom = camera ? RangeFrom.CAMERA : RangeFrom.ANCHOR;
            rangeCell = chassisTarget.locked();
            return circleRange;
        }
        if (!Double.isNaN(best)) {
            rangeFrom = RangeFrom.CAMERA;
            return best;
        }
        rangeFrom = Double.isNaN(poseRangeIn) ? RangeFrom.NONE : RangeFrom.ODOMETRY;
        return poseRangeIn;
    }

    /**
     * The pose's range from the turret axis to the CELL a shot would aim at (see
     * {@link #shotRangeIn()}), inches; NaN without a referenced pose, an alliance or a field point.
     * It is the near-end CELL whatever the HIVE's state: the range must be to the CELL the shot is
     * aimed at, and the operator decides whether that one is up. Sets {@link #rangeCell}.
     */
    private double poseRangeIn(Alliance alliance) {
        Pose pose = robot.drive.poseReferenced() ? robot.drive.pose() : null;
        if (pose == null || alliance == Alliance.UNKNOWN) return Double.NaN;
        nearEndCell = TurretAim.nearEndCell(alliance, pose.y(), nearEndCell, HiveFieldPoints.AXLE_Y_IN, AIM_SWITCH_BAND_IN);
        Vec3 row = nearEndCell == null ? null : HiveFieldPoints.rowCentre(nearEndCell, HiveCellState.UP);
        if (row == null) return Double.NaN;
        rangeCell = nearEndCell;
        return TurretAim.rangeFromFieldIn(pose.x(), pose.y(), pose.heading(),
                TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn, row.x(), row.y());
    }

    /** Where {@link #shotRangeIn()}'s last answer came from, for a log line: "" when it had none. */
    /** {@link #rangeSource()} in a word, for the volley history's one-line volleys. */
    private String shortRangeSource() {
        switch (rangeFrom) {
            case CAMERA:
                return "camera";
            case ANCHOR:
                return "last seen";
            case ODOMETRY:
                return "pose";
            default:
                return "";
        }
    }

    private String rangeSource() {
        switch (rangeFrom) {
            case CAMERA:
                return "camera";
            case ANCHOR:
                return "where the camera last saw " + rangeCell;
            case ODOMETRY:
                return "odometry, " + rangeCell;
            default:
                return "";
        }
    }

    /**
     * The launch speed from {@code LaunchSpeedTable}, once per loop, before Square and the
     * operator's buttons spin anything up, at {@link #shotRangeIn()}: the camera's whenever it sees
     * one of our CELLs (the table's rows were measured with it, 4 Nov 2026), else the odometry's.
     * Held within half the launcher's tolerance
     * ({@link LaunchSpeedTable#held}) and never changed while the feeder feeds, so a range that
     * wobbles never re-arms at-speed or the shot detector mid-volley, unless
     * {@link TeleOpConfig#speedTableDuringFeed} is on ({@link #tableFollowsRange}). With the table switched off
     * ({@link LaunchSpeedTable#enabled}) or no usable row, the configured speed stands, exactly as
     * before the table.
     */
    private void updateTableSpeed() {
        boolean feeding = robot.feeder.state() == FeederSubsystem.State.FEED;
        if (!tableFollowsRange(feeding, TeleOpConfig.speedTableDuringFeed)) return;
        double next;
        double range = Double.NaN;
        if (!LaunchSpeedTable.enabled || LaunchSpeedTable.usableRows() == 0) {
            next = Double.NaN;
        } else {
            range = shotRangeIn();
            next = LaunchSpeedTable.held(tableTps, LaunchSpeedTable.ticksPerSecondFor(range),
                    LauncherSubsystem.toleranceTicksPerSecond / 2.0);
        }
        if (Double.compare(next, tableTps) == 0) return;
        tableTps = next;
        tableRangeIn = range;
        if (launcherOwner.spinning()) sendLaunchSpeed();
        log.event(Double.isNaN(next)
                ? String.format(Locale.US, "launcher: speed table %s, configured speed %.0f ticks/s%s",
                        LaunchSpeedTable.enabled ? "has no rows" : "off", launchSpeed(),
                        robotOffsetNote(LaunchSpeedTable.robotOffset()))
                : String.format(Locale.US, "launcher: speed table %.0f ticks/s at %.0f in (%s)%s, launch speed %.0f%s",
                        next, range, rangeSource(),
                        robotOffsetNote(LaunchSpeedTable.robotOffset()), launchSpeed(),
                        feeding ? " during the feed" : ""));
    }

    /**
     * Whether the speed table may move the launch speed this loop: always between feeds, and during
     * one only with {@link TeleOpConfig#speedTableDuringFeed} on. Pure, so a test can check it.
     */
    static boolean tableFollowsRange(boolean feeding, boolean duringFeed) {
        return !feeding || duringFeed;
    }

    /** The launcher, feeder, aim and controls to Panels, flat keys, one update per loop. Never takes the robot down. */
    private void publish() {
        if (panels == null) return;
        try {
            panels.addData("left_target_tps", robot.launcher.isSpinning() ? robot.launcher.leftTarget() : 0.0);
            panels.addData("right_target_tps", robot.launcher.isSpinning() ? robot.launcher.rightTarget() : 0.0);
            panels.addData("left_tps", robot.launcher.leftTicksPerSecond());
            panels.addData("right_tps", robot.launcher.rightTicksPerSecond());
            panels.addData("left_amps", robot.launcher.leftCurrentAmps());
            panels.addData("right_amps", robot.launcher.rightCurrentAmps());
            panels.addData("at_speed", robot.launcher.atSpeed() ? 1.0 : 0.0);
            panels.addData("launch_mode", launcherOwner.spinning() ? 1.0 : 0.0);
            panels.addData("launcher_trim_tps", launcherTrimTps);
            panels.addData("table_tps", tableTps);
            panels.addData("shots", robot.launcher.shots());
            panels.addData("last_shot_dip_tps", robot.launcher.lastShotDipTicksPerSecond());
            panels.addData("last_shot_range_in", lastShotRangeIn);
            panels.addData("feeder_power", robot.feeder.power());
            // The feeder's encoder socket is empty: this reads nothing (the turret's encoder is in the intake's).
            panels.addData("feeder_tps", robot.feeder.ticksPerSecond());
            panels.addData("feeder_amps", robot.feeder.currentAmps());
            LanePanels.publish(panels, robot.colorSensor.lane());
            panels.addData("turret_mode", turretMode == TurretMode.AIM ? 1 : 0);
            panels.addData("turret_angle_deg", robot.turret.angleDegrees());
            panels.addData("turret_target_deg", robot.turret.targetDegrees());
            panels.addData("turret_error_deg", robot.turret.errorDegrees());
            panels.addData("turret_power", robot.turret.power());
            panels.addData("aim_error_deg", aimErrorDeg);
            panels.addData("trim_deg", aimer.trimDeg());
            panels.addData("gate_speed", gates.verdict(FireGates.Gate.LAUNCHER_AT_SPEED).ordinal());
            panels.addData("gate_aim", gates.verdict(FireGates.Gate.AIM_ON_TARGET).ordinal());
            panels.addData("intake_owner", grabActive() ? INTAKE_OWNER_PICK : intakeArbiter.owner().ordinal());
            // How far the shadow pose (what still fixes would do) sits from the real one; graph it.
            panels.addData("shadow_offset_in", robot.drive.shadow().offsetIn());
            panels.addData("loop_ms", loopTimer.lastMs());
            panels.update();
        } catch (RuntimeException ignored) {
            // Telemetry never takes a mechanism down.
        }
    }

    /**
     * The numbers a turret will aim with, so they can be checked against a tape measure before a
     * turret exists: the robot's heading in the field frame, and for every CELL the camera sees,
     * its bearing from the robot's forward (0 ahead, + left, - right) and its ground range.
     */
    private void showAim() {
        String heading = robot.drive.hasHeading()
                ? String.format(Locale.US, "heading %.0f°", Math.toDegrees(robot.drive.heading()))
                : "heading n/a";
        StringBuilder cells = new StringBuilder();
        for (CellSighting sighting : robot.vision.sightings()) {
            if (sighting == null || sighting.ageMs() > SIGHTING_FRESH_MS) continue;
            double bearingDeg = Math.toDegrees(sighting.bearingRad());
            cells.append(String.format(Locale.US, " · %s %s: bearing %+.0f° (%s), %.0f in",
                    sighting.cell(), robot.vision.state(sighting.cell()), bearingDeg,
                    bearingDeg > 0.5 ? "left" : bearingDeg < -0.5 ? "right" : "ahead",
                    sighting.groundRangeFromIn(TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn)));
        }
        display.line("Aim: " + heading + (cells.length() == 0 ? " · no CELL in view" : cells));
    }

    private void showPinpoint() {
        if (!robot.drive.hasHeading()) {
            display.status("Pinpoint", Display.Level.WARN,
                    "MISSING — robot-centric only (" + robot.drive.localizerFault() + ")");
        }
    }

    /**
     * Clamps a Panels-editable speed to [0, 1], and treats NaN as 0. A typo in Panels should give
     * a robot that is too slow, never one commanded past full power or sent NaN.
     */
    private static double unitRange(double value) {
        return value > 0.0 ? Math.min(value, 1.0) : 0.0;
    }

    /**
     * Square's robot is steady enough to shoot: settled on the CELL ({@link HiveFace#settled}) and turning
     * slower than {@link TeleOpConfig#squareFeedMaxTurnDegPerSec}. An unknown turn rate (no Pinpoint) does
     * not hold it back.
     */
    private boolean squareSteady() {
        double rate = robot.drive.odometryTurnRadPerSec();
        double max = TeleOpConfig.squareFeedMaxTurnDegPerSec;
        boolean slow = Double.isNaN(rate) || !(max > 0.0) || Math.abs(Math.toDegrees(rate)) <= max;
        return hiveFace.settled() && slow;
    }

    /** {@link TeleOpConfig#squareReaimDeg}, guarded: [0, 10]°, NaN is 2. */
    static double squareReaimDeg() {
        double v = TeleOpConfig.squareReaimDeg;
        return Double.isNaN(v) ? 2.0 : Math.max(0.0, Math.min(10.0, v));
    }

    /** {@link TeleOpConfig#squareFaceOffsetDeg}, guarded: [-30, 30]°, NaN is 0. */
    static double squareFaceOffsetDeg() {
        double v = TeleOpConfig.squareFaceOffsetDeg;
        return Double.isNaN(v) ? 0.0 : Math.max(-30.0, Math.min(30.0, v));
    }

    /** {@link TeleOpConfig#squareSearchAfterS}, guarded: [0, 3] s, NaN is 0.5. */
    static double squareSearchAfterS() {
        double v = TeleOpConfig.squareSearchAfterS;
        return Double.isNaN(v) ? 0.5 : Math.max(0.0, Math.min(3.0, v));
    }

    /** {@link TeleOpConfig#squareSearchSpanDeg}, guarded: [5, 180]°, NaN is 45. */
    static double squareSearchSpanDeg() {
        double v = TeleOpConfig.squareSearchSpanDeg;
        return Double.isNaN(v) ? 45.0 : Math.max(5.0, Math.min(180.0, v));
    }

    /**
     * {@link TeleOpConfig#squareSearchTurn}, guarded: within [chassisAimMinTurn, chassisAimMaxTurn],
     * so it always turns the robot and never faster than the chassis aim; NaN is the floor.
     */
    static double squareSearchTurn() {
        double min = TeleOpConfig.chassisAimMinTurn;
        double max = TeleOpConfig.chassisAimMaxTurn;
        double lo = Double.isNaN(min) ? 0.0 : Math.max(0.0, Math.min(1.0, min));
        double hi = Double.isNaN(max) ? 1.0 : Math.max(lo, Math.min(1.0, max));
        double v = TeleOpConfig.squareSearchTurn;
        return Double.isNaN(v) ? lo : Math.max(lo, Math.min(hi, v));
    }

    /** {@link TeleOpConfig#launcherKeepSpinningAfterSquareS}, guarded: [0, 10] s, NaN is 0 (idle at once). */
    private static double keepSpinningAfterSquareS() {
        double v = TeleOpConfig.launcherKeepSpinningAfterSquareS;
        return v > 0.0 ? Math.min(v, 10.0) : 0.0;
    }

    /** {@link TeleOpConfig#staleStickCancelsAfterS}, guarded: [0, 2] s, NaN is 0 (the old rule). */
    private static double staleStickCancelsAfterS() {
        double v = TeleOpConfig.staleStickCancelsAfterS;
        return v > 0.0 ? Math.min(v, 2.0) : 0.0;
    }

    private static double deadband(double value) {
        return Math.abs(value) < STICK_DEADBAND ? 0.0 : value;
    }
}
