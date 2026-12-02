package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.algorithm.ForesightPowerAllocator;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.autokit.AutoDrive;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.hardware.I2cBusSpeed;
import com.pedropathing.localization.FusionLocalizer;

import org.firstinspires.ftc.teamcode.localization.CellFix;
import org.firstinspires.ftc.teamcode.localization.HeadingFix;
import org.firstinspires.ftc.teamcode.localization.FixAverager;
import org.firstinspires.ftc.teamcode.localization.FusionShadow;
import org.firstinspires.ftc.teamcode.localization.HiveFieldPoints;
import org.firstinspires.ftc.teamcode.localization.LocalizationTuning;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.firstinspires.ftc.teamcode.localization.ResetPositions;
import org.firstinspires.ftc.teamcode.localization.SettledStats;
import org.firstinspires.ftc.teamcode.localization.ShadowPose;
import org.firstinspires.ftc.teamcode.localization.TagGate;
import org.firstinspires.ftc.teamcode.localization.VolleyFixHold;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.util.AccelLimiter;
import org.firstinspires.ftc.teamcode.util.WheelPowerCap;
import org.firstinspires.ftc.teamcode.util.Throttle;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.FieldFrame;
import org.firstinspires.ftc.teamcode.vision.CellSighting;
import org.firstinspires.ftc.teamcode.vision.CellStateTracker;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.HiveCellState;
import org.firstinspires.ftc.teamcode.vision.LimelightVisionSubsystem;
import org.firstinspires.ftc.teamcode.vision.Vec3;

/**
 * The mecanum drivetrain. Always drives: field-centric when the Pinpoint is there, robot-centric
 * when it is not.
 *
 * <p>An OpMode says what it wants with {@link #drive(double, double, double)} in {@code onLoop()};
 * {@link #update()} then does it, in the same loop. Stick mapping, deadband and speed modes belong
 * to the OpMode — they are driver preferences. How fast power may rise belongs here, because it is
 * about keeping this robot from lurching whoever is driving it.
 *
 * <h2>Fallback</h2>
 *
 * <p>The motors are required: without them this throws at construction, and the OpMode fails to
 * init with the SDK's "could not find" message. The Pinpoint is not: if it is missing, this builds
 * anyway, drives robot-centric, and {@link #localizerFault()} says why. That is the one optional
 * device here, and it is optional on purpose (#21).
 *
 * <h2>Localization</h2>
 *
 * <p>The pose comes from Pedro's {@link FusionLocalizer} over the Pinpoint. Every camera frame goes
 * through {@link TagGate} first: tags off their map height, too far away, or disagreeing with the
 * others are dropped, and a frame needs {@link LocalizationTuning#minFixTags} tags left. Once the
 * pose is referenced the camera gives <b>position only</b>, with the Pinpoint's heading: a heading
 * solved from a 13 in row of tags is the noisy part, and 1° of it is an inch at 60 in.
 * <ul>
 *   <li><b>Seed.</b> While the pose is not {@link #poseReferenced()} (no declared start, no Auto
 *       handoff), two or more gated tags on settled CELLs give the whole pose, heading included
 *       ({@link CellFix#fit}); once {@link LocalizationTuning#seedFrames} frames in a row agree,
 *       the pose is set from it. The driver's field-centric forward does not move.</li>
 *   <li><b>Relocalize.</b> {@link #relocalizeFromCamera()} on demand: x and y only, heading kept,
 *       refused beyond {@link LocalizationTuning#maxRelocalizeJumpIn}.</li>
 *   <li><b>Reset spot.</b> {@link #resetToSpot} puts the robot at its alliance's measured spot,
 *       heading included, for when the pose is lost too far for the camera. It also sets the
 *       driver's field-centric forward to the alliance's, as PLAY does: the corner is the gyro reset.</li>
 *   <li><b>Stationary fixes.</b> While still, {@link LocalizationTuning#stillFixFrames} gated frames
 *       are averaged; if they agree and sit near the pose, the mean goes into the filter with
 *       {@link LocalizationTuning#stillFixes} on ({@link StillFix} says how the last batch went).</li>
 *   <li><b>Fixes.</b> Each gated frame is a position fix. They feed the filter only with
 *       {@link LocalizationTuning#continuousFixes} on, which is off until shown to help; they are
 *       always counted, for the start check.</li>
 *   <li><b>Would-relocalize.</b> Whenever the robot has held still for
 *       {@link LocalizationTuning#stillForMs} and a gated frame is in, it records how far the camera
 *       says the pose is off ({@link #wouldRelocalizeCount()} and friends). Nothing is changed.</li>
 * </ul>
 *
 * <h2>Following paths</h2>
 *
 * <p>An Autonomous built in the Auto Builder drives through this class as its {@link AutoDrive}.
 * The Pedro {@code Follower} is built only by {@link #preparePathFollowing()}, because
 * {@code Constants.createAlgorithm()} throws until the Foresight Tuner has run and this subsystem
 * has to work on an untuned robot. While a path or hold is in control, {@link #update()} hands the
 * whole loop to the Follower — it updates the localizer itself — and still offers camera fixes.
 * The next {@link #drive} call hands control back to the sticks.
 */
@Configurable
public class DriveSubsystem implements Subsystem, AutoDrive {

    /**
     * How fast drive power may rise outside an Autonomous, in power per second. Slowing and stopping
     * are instant. 8 (full power in about 0.13 s) on both robots, from the drivers' test before
     * Fruitport (21 Nov 2026): 2 felt sluggish off the line and 8 was a huge improvement. Paths skip this.
     */
    public static double accelPerSec = 8.0;

    /** The same, for turning. Separate because a laggy turn makes aiming feel mushy. 8 with {@link #accelPerSec}. */
    public static double turnAccelPerSec = 8.0;

    /**
     * {@link #accelPerSec} in an Autonomous ({@link #useAutonomousRamp}), where it reaches only what
     * drives off a path: a grab's dwell. 2, the value every Auto was tested with: at 8 an Auto turned
     * and moved on oddly before its last volley (21 Nov 2026, Fruitport).
     */
    public static double autoAccelPerSec = 2.0;

    /** {@link #turnAccelPerSec} in an Autonomous; 4, as {@link #autoAccelPerSec}. */
    public static double autoTurnAccelPerSec = 4.0;

    /**
     * On a path, the drive keeps the wheels' power ahead of the heading's correction while the robot
     * is within {@link #drivePriorityHeadingToleranceDeg} of the heading Pedro wants. <b>Off</b> (Pedro
     * 3.0.2's own split) until the robot check in {@code doc/robot-todo.md} shows paths speed up and
     * still arrive on heading.
     *
     * <p>Why (22 Nov 2026). Foresight asks for full drive along a path whenever it is not braking,
     * then fits the requests into the wheels in order ({@code ForesightPowerAllocator}): heading
     * feedforward first, then path correction, then the drive, then heading feedback; and with
     * {@code headingDriveRatio} at its default 0.5 it moves half of the heading feedback (P 6.8 on
     * 20245, 8.0 on 19429: 0.7 of power for a 6° error) into that first, feedforward share. In the
     * 20 and 21 Nov Auto logs (both robots) a path that barely turns went from 3 to 20 in/s in 0.26 to
     * 0.28 s, as fast as a driver; one that turns 90° in 0.33 to 0.37 s; the 180° hops by the SCORING
     * FLOWER and the cross to fix a TIP, turning 150 to 220°/s, took 0.73 to 1.63 s. On, it sets
     * {@code headingDriveRatio} to 0 and {@code headingDeviationTolerance} to
     * {@link #drivePriorityHeadingToleranceDeg}, so heading feedback comes after the drive until the
     * robot falls that far behind its heading, when Pedro's heading-first order takes over again.
     * Read before and after with {@code /Drive/Path/*} and {@code /Drive/WheelPower/*}. On for both robots
     * since 1 Dec 2026 (the mentor).
     */
    public static boolean drivePriorityOnPaths = true;

    /**
     * Run the Pinpoint's I2C bus at 400 kHz instead of the SDK's default ({@link I2cBusSpeed}). <b>Off</b>: the SDK's
     * speed. A trial switch (mentor, 1 Dec 2026), tried only after the colour sensors' ({@code
     * ColorSensorSubsystem.fastI2c}) passes: the Pinpoint is read every loop, so any time a read saves, every loop
     * saves, but goBILDA's pages do not state the Pinpoint's top I2C speed and the pose depends on it. Set once, at
     * construction: a Panels flip takes the next INIT. {@link #health()} says whether it was set.
     */
    public static boolean pinpointFastI2c = false;

    /**
     * How far behind Pedro's heading, degrees, before {@link #drivePriorityOnPaths} gives the heading
     * the wheels first again. 25; Pedro's own is 11.25. Clamped to 5 to 90; NaN is Pedro's.
     */
    public static double drivePriorityHeadingToleranceDeg = 25.0;

    /** Pedro 3.0.2's own {@code headingDriveRatio} and {@code headingDeviationTolerance}, put back when the switch is off. */
    static final double PEDRO_HEADING_DRIVE_RATIO = 0.5;
    static final double PEDRO_HEADING_TOLERANCE_DEG = 11.25;

    /** A loop slower than this (a hiccup, a GC pause) is treated as this long, so power cannot jump. */
    private static final double MAX_LOOP_DT_SEC = 0.1;

    private final Mecanum drivetrain;
    private final FusionLocalizer localizer;
    private boolean poseReferenced;
    private int poseSets;
    /** A Pinpoint fault that held after PLAY: the pose is not believed until it reads again and is confirmed. */
    private final PinpointTrust pinpointTrust = new PinpointTrust();
    private boolean started;
    private final LimelightVisionSubsystem vision;

    /** Capture time of the last sighting consumed, per cell — so each frame is used once. */
    private final long[] consumedNs = new long[CELLS.length];
    private static final HiveCell[] CELLS = HiveCell.values();
    private int fixCount;
    /**
     * The latest fixes, newest overwriting oldest: the start check averages these, not every fix
     * since the pose was set, so a robot nudged during INIT reads its new spot within a second.
     */
    private static final int RECENT_FIXES = 10;
    private final double[] recentFixX = new double[RECENT_FIXES];
    private final double[] recentFixY = new double[RECENT_FIXES];
    private int recentFixNext;
    private int recentFixFilled;
    /** Camera poses in a row that agreed, toward a seed; and the last of them. */
    private int seedAgreeing;
    private Pose seedCandidate;
    /** What last set the pose (camera, reset spot), for the Robot page. */
    private String poseNote = "not yet";

    /** For "still": the pose last loop, when, and since when the robot has been still. */
    private Pose lastPose;
    private long lastPoseNs;
    private long stillSinceNs = -1;
    private boolean still;
    /** This frame's tags and what the checks made of them. Sized for every HIVE tag. */
    private final TagGate gate = new TagGate(16);
    private long newestCaptureNs;
    /** This frame's worst row height off its settled height among the CELLs used, inches ({@link #gatherTags}). */
    private double worstRowHeightErrorIn;
    /** Gated frames while still, toward one stationary fix; and what the last batch came to. */
    private final FixAverager averager = new FixAverager();
    private StillFix stillFix = StillFix.WAITING;
    private double stillFixSpreadIn = Double.NaN;
    private double stillFixJumpIn = Double.NaN;
    private int stillFixesApplied;
    private Pose stillFixPose;
    /** The camera's view of the placement over the time the robot has sat untouched: see {@link SettledStats}. */
    private final SettledStats settled = new SettledStats();
    /** Whether a volley is feeding ({@link #holdStillFixesWhile}); set by {@code Robot}. */
    private java.util.function.BooleanSupplier feeding = () -> false;
    /** A still fix that passes during a volley waits for its end ({@link VolleyFixHold}). */
    private final VolleyFixHold volleyFixHold = new VolleyFixHold();
    private String heldFixNote = "";

    /** Whether stationary fixes go into the filter this run: {@link LocalizationTuning#stillFixes} at init. */
    private boolean applyStillFixes = LocalizationTuning.stillFixes;
    private Pose lastCameraPose;
    private long lastCameraPoseNs;
    /** An Auto in INIT wants the camera's whole pose, heading included, on every frame. */
    private boolean wholePoseFits;
    private Pose wholeCameraPose;
    private long wholeCameraPoseNs;
    /**
     * The starts an INIT may be on ({@link #setStartCandidates}): each frame is solved position-only
     * with each candidate's own heading, which needs one HIVE, not two, and puts a robot on the other
     * start about two ranges away.
     */
    private Pose[] startCandidates = new Pose[0];
    private Pose[] candidateFixes = new Pose[0];
    private long candidateFixNs;

    /** What the pose would be with still fixes on ({@link ShadowPose}): logged, never driven on. */
    private final ShadowPose shadow = new ShadowPose();

    /** What the pose would be with continuous fixes on ({@link FusionShadow}): logged, never driven on. */
    private final FusionShadow fusionShadow = new FusionShadow();

    /** Continuous fixes the real pose took ({@link LocalizationTuning#continuousFixes} on). */
    private int continuousFixesApplied;

    /** Heading corrections taken from the camera ({@link #relocalizeHeading}): by the button, and by themselves. */
    private int headingFixesApplied;
    private int autoHeadingFixesApplied;
    private String lastHeadingFix;

    /** Would-relocalize: samples so far, the latest, and the worst. */
    private int wouldCount;
    private double wouldErrorIn = Double.NaN;
    private double wouldDx = Double.NaN;
    private double wouldDy = Double.NaN;
    private double wouldHeadingErrDeg = Double.NaN;
    private double wouldMaxErrorIn = 0.0;
    private Pose wouldCameraPose;
    private final String localizerFault;

    private final AccelLimiter forwardLimiter = new AccelLimiter();
    private final AccelLimiter strafeLimiter = new AccelLimiter();
    private final AccelLimiter turnLimiter = new AccelLimiter();

    private double forward;
    private double strafe;
    private double turn;
    /** This command is in the robot's own frame, whatever {@link #fieldCentric} says. */
    private boolean robotCentricCommand;
    /** No wheel gets more than this ({@link WheelPowerCap}); 1 unless a speed mode asked for less. */
    private double maxWheelPower = 1.0;
    private boolean accelLimited = true;
    /** Set by {@link #useAutonomousRamp}: which pair of ramp values {@link #update()} uses. */
    private boolean autonomousRamp;

    /** Built by {@link #preparePathFollowing()}; null until then. */
    private Follower follower;
    /** The follower's Foresight, for what it asked of the wheels ({@link #pathDriveRequest}); null until then. */
    private Foresight foresight;
    /** The path last given to {@link #follow}, for progress. */
    private Path followedPath;
    /** True while a path or hold, not the sticks, drives the robot. */
    private boolean pathControl;
    /** The Pinpoint the localizer reads, for its status only; null without one. */
    private final GoBildaPinpointDriver pinpoint;
    /** What the wheels were last told by the sticks or a routine, after the ramp; NaN under a path. */
    private double appliedForward = Double.NaN;
    private double appliedStrafe = Double.NaN;
    private double appliedTurn = Double.NaN;
    /**
     * The four drive wheels' encoder speeds, ticks/s, front left, front right, back left, back
     * right, for the match log. Wheels turning while the dead-wheel pods read still is the pods
     * doing their job (the robot pushing on something and not moving), not a fault: these mark
     * when the robot was driven into something, which is when a pod could lift. A pod off the
     * floor misses motion that did happen, so only an outside reference (the camera's gap,
     * {@code /Drift/*}) shows it. Read ten times a second, since the first read after the bulk-cache
     * clear costs the Control Hub's bulk read (about 1 ms), which nothing else in the loop needs.
     */
    private final DcMotorEx[] wheels;
    private final double[] wheelTicksPerSec = {Double.NaN, Double.NaN, Double.NaN, Double.NaN};
    /**
     * The wheel whose encoder socket holds the turret's encoder ({@code TurretSubsystem.encoderHostName()}),
     * or -1: its speed is the turret's, so it is not read and logs NaN.
     */
    private final int turretSocketWheel;
    private final Throttle wheelRead = new Throttle(100, 50);
    private boolean fieldCentric;
    private double headingOffset;
    private long lastUpdateNs;

    public DriveSubsystem(HardwareMap hardwareMap, LimelightVisionSubsystem vision) {
        this.vision = vision;
        drivetrain = Constants.createDrivetrain(hardwareMap);

        FusionLocalizer found = null;
        String fault = null;
        try {
            found = LocalizationTuning.newFusionLocalizer(Constants.createLocalizer(hardwareMap));
        } catch (RuntimeException e) {
            fault = e.getMessage() == null ? e.toString() : e.getMessage();
        }
        localizer = found;
        localizerFault = fault;
        fieldCentric = found != null;
        // The same motor objects Pedro's drivetrain drives; only their encoders are read here.
        wheels = new DcMotorEx[] {
                hardwareMap.get(DcMotorEx.class, DeviceNames.FRONT_LEFT),
                hardwareMap.get(DcMotorEx.class, DeviceNames.FRONT_RIGHT),
                hardwareMap.get(DcMotorEx.class, DeviceNames.BACK_LEFT),
                hardwareMap.get(DcMotorEx.class, DeviceNames.BACK_RIGHT)};
        turretSocketWheel = wheelIndex(TurretSubsystem.encoderHostName());
        // The same device the localizer reads; its status comes with the localizer's own read.
        pinpoint = found != null ? hardwareMap.get(GoBildaPinpointDriver.class, DeviceNames.PINPOINT) : null;
        pinpointBus = pinpointFastI2c && pinpoint != null ? I2cBusSpeed.fast(pinpoint) : null;
    }

    /** What {@link #pinpointFastI2c} did at construction, for {@link #health()}; null with it off. */
    private final String pinpointBus;

    // ------------------------------------------------------------- commands

    /**
     * What to do this loop, in Pedro's robot frame: +forward, +strafe is left, +turn is
     * counter-clockwise, each in [-1, 1]. Holds until the next call. Full power available: a
     * command whose wheels would pass 1 is scaled down together, as Pedro does.
     */
    public void drive(double forward, double strafe, double turn) {
        drive(forward, strafe, turn, 1.0);
    }

    /**
     * As {@link #drive(double, double, double)}, with no wheel given more than
     * {@code maxWheelPower} (clamped to [0, 1], NaN stops): a command that would pass it is scaled
     * down together, after the field-centric turn, so the robot goes the way it was told. This is a
     * TeleOp speed mode: pass the sticks already times the mode's scale, and the scale here, and the
     * mode is that fraction of full power in every direction and while turning, not only straight
     * along a robot axis ({@link WheelPowerCap} has the reason and the measurement).
     */
    public void drive(double forward, double strafe, double turn, double maxWheelPower) {
        if (pathControl) releasePath();
        pathControl = false;
        robotCentricCommand = false;
        this.forward = forward;
        this.strafe = strafe;
        this.turn = turn;
        this.maxWheelPower = maxWheelPower;
    }

    /**
     * As {@link #drive}, but always in the robot's own frame (+forward is the way it faces), even
     * while the driver is field-centric. For a sequence that drives the robot into something it
     * faces, such as a FLOWER. The next {@link #drive} call goes back to the driver's mode.
     */
    public void driveRobotCentric(double forward, double strafe, double turn) {
        driveRobotCentric(forward, strafe, turn, 1.0);
    }

    /** {@link #driveRobotCentric(double, double, double)} with a wheel cap, as {@link #drive(double, double, double, double)}. */
    public void driveRobotCentric(double forward, double strafe, double turn, double maxWheelPower) {
        drive(forward, strafe, turn, maxWheelPower);
        robotCentricCommand = true;
    }

    /** True for an Autonomous: the ramp uses {@link #autoAccelPerSec} and {@link #autoTurnAccelPerSec}. */
    public void useAutonomousRamp(boolean autonomous) {
        autonomousRamp = autonomous;
    }

    /** False skips the acceleration limit, for a driver who wants speed now. */
    public void setAccelLimited(boolean limited) {
        accelLimited = limited;
    }

    /** Field-centric "forward" becomes the way the robot faces now. No-op without a Pinpoint. */
    public void resetHeading() {
        if (localizer != null) {
            headingOffset = localizer.pose().heading();
        }
    }

    /**
     * Field-centric "forward" becomes this field heading, radians. Used at PLAY when the pose is
     * field-referenced (handed over from Autonomous, or seeded by the camera) and the driver's
     * forward for the alliance is known.
     */
    public void setFieldForward(double fieldHeading) {
        headingOffset = fieldHeading;
    }

    /**
     * Put the robot at {@code pose} in Pedro field coordinates — how
     * TeleOp continues from where Autonomous left it, and how an Autonomous declares its start.
     * Headings become field headings from here on. No-op without a Pinpoint.
     */
    public void setPose(Pose pose) {
        if (localizer != null && pose != null) {
            localizer.setPose(pose);
            poseSets++;
            shadow.follow();
            fusionShadow.follow();
            poseReferenced = true;
            pinpointTrust.poseSet(System.nanoTime() / 1_000_000L);
            fixCount = 0;
            recentFixNext = 0;
            recentFixFilled = 0;
            settled.reset();
            averager.reset();
        }
    }

    /**
     * Sets the pose from the camera now. Once the pose is field-referenced, only x and y move: the
     * gated tags ({@link TagGate}) give the position with the Pinpoint's heading, which is kept;
     * averaged over the frames since the robot stopped, if it is still. Before that, two or more
     * gated tags give the whole pose ({@link CellFix#fit}). A correction bigger than
     * {@link LocalizationTuning#maxRelocalizeJumpIn}, or one the current heading cannot solve, is what
     * a lost pose looks like (a TeleOp that assumed the start mark with the robot elsewhere, a robot
     * carried after an Auto): with the robot still and two or more gated tags on settled CELLs, the
     * camera's whole pose is taken, heading too, exactly as when the pose is first seeded. Moving, or
     * with fewer tags, it is refused, so one bad frame cannot throw the robot across the field
     * (1 Nov 2026, 20245: "refused: 94.5 in" left the driver no way back). The driver's field-centric
     * forward stays where it was. For a button; best done holding still.
     *
     * @return what happened, for the driver
     */
    public String relocalizeFromCamera() {
        if (localizer == null) {
            return poseNote = "relocalize: no Pinpoint";
        }
        gatherTags(false);
        if (!poseReferenced) {
            gate.solve(Double.NaN);
            Pose best = fitAccepted();
            if (best == null) {
                return poseNote = "relocalize: need 2+ tags on settled CELLs in view";
            }
            setPoseKeepingDriverForward(best);
            return poseNote = "relocalized " + describePose(best) + " from " + gate.acceptedCount() + " tags";
        }
        Pose now = localizer.pose();
        // A wrong Pinpoint heading makes every x, y solved with it wrong too: check the heading first.
        String headingFix = relocalizeHeading(now, "button");
        if (headingFix != null) return poseNote = headingFix;
        TagGate.Verdict verdict = gate.solve(now.heading());
        double x;
        double y;
        String from;
        if (still && averager.frames() >= 2) {
            x = averager.x();
            y = averager.y();
            from = averager.frames() + " still frames";
        } else if (verdict == TagGate.Verdict.OK) {
            x = gate.x();
            y = gate.y();
            from = gate.acceptedCount() + " tags";
        } else {
            // With a wrong heading the tags may not solve at all: try the heading-free whole pose.
            String lost = relocalizeLostPose(now);
            return poseNote = lost != null ? lost : "relocalize refused: " + describe(verdict)
                    + (still ? "" : " (hold still to reset a lost pose)");
        }
        double jumpIn = Math.hypot(x - now.x(), y - now.y());
        if (jumpIn > LocalizationTuning.maxRelocalizeJumpIn) {
            String lost = relocalizeLostPose(now);
            if (lost != null) return poseNote = lost;
            return poseNote = String.format(java.util.Locale.US,
                    "relocalize refused: %.1f in from the current pose%s", jumpIn,
                    still ? "; needs 2+ tags on settled CELLs to reset it" : "; hold still to reset it");
        }
        Pose moved = new Pose(x, y, now.heading());
        setPoseKeepingDriverForward(moved);
        return poseNote = "relocalized " + describePose(moved) + " from " + from + ", heading kept";
    }

    /**
     * The lost-pose reset: with the robot still, the whole pose from two or more gated tags on
     * settled CELLs (heading-free, as when seeding), however far it is from {@code now}. Null when
     * moving or with too few tags, so the caller refuses.
     */
    /**
     * The DECODE cross-check, in our code: while the robot is still, {@link SettledStats} averages the
     * camera's own heading (the whole-pose fit) against the Pinpoint's. A disagreement past
     * {@link LocalizationTuning#headingFixDeg} over {@link LocalizationTuning#headingFixFrames} frames
     * ({@link HeadingFix#due}) means the Pinpoint's heading is wrong, and so is any x, y solved with it:
     * the tags are re-solved with the corrected heading and the pose is set, heading included. Null when
     * the headings agree, the robot is moving, or the tags will not solve. The driver's field-centric
     * forward stays where it was; because the heading moved under it, the robot now drives the way the
     * driver meant. Setting the pose restarts the settled statistics, so the next check needs fresh frames.
     *
     * <p>Why not the x, y path alone: 1 Nov 2026, 20245, a TeleOp started with the robot off its mark drove
     * "funny" after every camera reset, since the reset kept the wrong heading and solved a wrong position
     * from it (about 13 in per 15 deg at 50 in), under the refusal limit.
     */
    private String relocalizeHeading(Pose now, String how) {
        double diffDeg = settled.headingDiffDeg();
        int frames = settled.headingFrames();
        if (!still || !HeadingFix.due(diffDeg, frames)) return null;
        double corrected = HeadingFix.corrected(now.heading(), diffDeg);
        if (gate.solve(corrected) != TagGate.Verdict.OK) return null;
        Pose fixed = new Pose(gate.x(), gate.y(), corrected);
        double jumpIn = Math.hypot(fixed.x() - now.x(), fixed.y() - now.y());
        setPoseKeepingDriverForward(fixed);
        headingFixesApplied++;
        if (!"button".equals(how)) autoHeadingFixesApplied++;
        lastHeadingFix = String.format(java.util.Locale.US,
                "heading corrected %+.1f° over %d still frames (%s), moved %.1f in", diffDeg, frames, how, jumpIn);
        return "relocalized " + describePose(fixed) + ", " + lastHeadingFix;
    }

    /** The pose with still fixes on, as the shadow has it ({@link ShadowPose}); null without a Pinpoint. */
    public Pose shadowPose() { return shadow.of(pose()); }

    /** The shadow's bookkeeping, for the log. */
    public ShadowPose shadow() { return shadow; }

    /** The pose with continuous fixes on, as {@link FusionShadow} has it; null without a Pinpoint. */
    public Pose fusionShadowPose() { return fusionShadow.of(pose()); }

    /** The continuous-fix shadow's bookkeeping and arrival scores, for the log. */
    public FusionShadow fusionShadow() { return fusionShadow; }

    /** Continuous fixes the real pose took this run (0 with {@link LocalizationTuning#continuousFixes} off). */
    public int continuousFixesApplied() { return continuousFixesApplied; }

    /** Camera heading minus the Pinpoint's, degrees, averaged while still; NaN without one. See {@link HeadingFix}. */
    public double cameraHeadingDiffDeg() { return settled.headingDiffDeg(); }

    /** Settled frames behind {@link #cameraHeadingDiffDeg()}. */
    public int cameraHeadingFrames() { return settled.headingFrames(); }

    /** Heading corrections applied since init, by the button or by themselves; and the automatic ones alone. */
    public int headingFixesApplied() { return headingFixesApplied; }
    public int autoHeadingFixesApplied() { return autoHeadingFixesApplied; }

    /** The last heading correction, one line; null before the first. */
    public String lastHeadingFix() { return lastHeadingFix; }

    private String relocalizeLostPose(Pose now) {
        if (!still) return null;
        gate.solve(Double.NaN);
        Pose whole = fitAccepted();
        if (whole == null) return null;
        double jumpIn = Math.hypot(whole.x() - now.x(), whole.y() - now.y());
        setPoseKeepingDriverForward(whole);
        return String.format(java.util.Locale.US, "relocalized %s from %d tags, whole pose (lost: %.0f in off)",
                describePose(whole), gate.acceptedCount(), jumpIn);
    }

    /**
     * Puts the robot at {@code alliance}'s marked reset spot in {@code corner} ({@link ResetPositions}),
     * heading included: the drive team has squared it into the corner there. It is the gyro reset too:
     * field-centric forward becomes the alliance's driver forward ({@link FieldFrame#driverForwardHeading}),
     * as at PLAY, which is the way a robot squared into the corner faces. Drivers lose forward and the pose
     * together, and held the corner and D-pad up one after the other (mentor, 4 Nov 2026). For a button,
     * when the pose is lost.
     *
     * @return what happened, for the driver
     */
    public String resetToSpot(Alliance alliance, ResetPositions.Corner corner) {
        if (localizer == null) {
            return poseNote = "reset: no Pinpoint";
        }
        String where = alliance + "'s " + corner.toString().toLowerCase(java.util.Locale.US) + " corner";
        Pose spot = ResetPositions.of(alliance, corner);
        if (spot == null) {
            return poseNote = alliance == Alliance.UNKNOWN ? "reset: no alliance chosen"
                    : "reset: " + where + " is not measured yet (ResetPositions)";
        }
        setPoseKeepingDriverForward(spot);
        double forward = FieldFrame.driverForwardHeading(alliance);
        if (Double.isNaN(forward)) {
            return poseNote = "reset to " + where + " " + describePose(spot) + ", forward kept";
        }
        setFieldForward(forward);
        return poseNote = "reset to " + where + " " + describePose(spot) + ", forward reset";
    }

    private static String describe(TagGate.Verdict verdict) {
        switch (verdict) {
            case NO_TAGS: return "no tag on a settled CELL in view";
            case TOO_FEW_TAGS: return "fewer than " + LocalizationTuning.minFixTags + " tags passed the checks";
            case OUTSIDE_FIELD: return "the tags put the robot outside the field";
            default: return verdict.toString();
        }
    }

    /**
     * {@link CellFix#fit} over the tags the gate accepted; null with too few, or with too short a
     * lever for a heading ({@link LocalizationTuning#minFitLeverIn}: tags on one CELL never have one).
     */
    private Pose fitAccepted() {
        return CellFix.fit(gate.acceptedFieldX(), gate.acceptedFieldY(), gate.acceptedRobotX(),
                gate.acceptedRobotY(), gate.acceptedCount(), LocalizationTuning.minFitLeverIn);
    }

    /**
     * Fills the gate from the CELLs in view that are settled UP or DOWN: each tag's field position
     * against where the robot sees it. {@code freshOnly} takes only sightings not used before (once
     * per camera frame) and marks them used; with none new it leaves the last frame in place, so a
     * loop between camera frames does not blank it, and returns false.
     */
    private boolean gatherTags(boolean freshOnly) {
        if (vision == null || !vision.isAvailable()) {
            gate.clear();
            return false;
        }
        if (freshOnly && !anyFreshSighting()) {
            if (!anySighting()) gate.clear(); // nothing in view any more: no stale frame on show
            return false;
        }
        gate.clear();
        newestCaptureNs = 0;
        worstRowHeightErrorIn = 0;
        for (int i = 0; i < CELLS.length; i++) {
            CellSighting sighting = vision.sighting(CELLS[i]);
            if (sighting == null) continue;
            if (freshOnly) {
                if (sighting.captureTimeNs() <= consumedNs[i]) continue;
                consumedNs[i] = sighting.captureTimeNs();
            }
            HiveCellState state = vision.state(CELLS[i]);
            boolean used = false;
            java.util.List<CellSighting.Member> members = sighting.members();
            for (int m = 0; m < members.size(); m++) { // index loop: no iterator per loop
                CellSighting.Member member = members.get(m);
                // Every settled row has a CAD field point (HiveFieldPoints); an unsettled CELL gives none.
                Vec3 field = HiveFieldPoints.tagPositionForFix(member.tagId, state);
                if (field == null) continue;
                gate.add(member.tagId, field.x(), field.y(), field.z(),
                        member.positionRobot.x(), member.positionRobot.y(), member.positionRobot.z());
                used = true;
            }
            if (used) {
                newestCaptureNs = Math.max(newestCaptureNs, sighting.captureTimeNs());
                double settledHeight = state == HiveCellState.UP ? CellStateTracker.Geometry.upRowHeightIn
                        : CellStateTracker.Geometry.downRowHeightIn;
                worstRowHeightErrorIn = Math.max(worstRowHeightErrorIn,
                        Math.abs(sighting.rowCentreRobot().z() - settledHeight));
            }
        }
        return true;
    }

    private boolean anySighting() {
        for (int i = 0; i < CELLS.length; i++) {
            if (vision.sighting(CELLS[i]) != null) return true;
        }
        return false;
    }

    private boolean anyFreshSighting() {
        for (int i = 0; i < CELLS.length; i++) {
            CellSighting sighting = vision.sighting(CELLS[i]);
            if (sighting != null && sighting.captureTimeNs() > consumedNs[i]) return true;
        }
        return false;
    }

    /** {@link #setPose}, shifting the field-centric reference so the driver's forward stays put. */
    private void setPoseKeepingDriverForward(Pose pose) {
        double before = localizer.pose().heading();
        setPose(pose);
        headingOffset += pose.heading() - before;
        seedAgreeing = 0;
        seedCandidate = null;
    }

    private static String describePose(Pose pose) {
        return String.format(java.util.Locale.US, "(%.1f, %.1f, %.0f°)",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
    }

    /** Switch between field- and robot-centric. Stays robot-centric without a Pinpoint. */
    public void toggleFieldCentric() {
        fieldCentric = !fieldCentric && localizer != null;
    }

    // ---------------------------------------------------------------- state

    public boolean isFieldCentric() {
        return fieldCentric;
    }

    /** Whether a heading is available — false means the Pinpoint was missing at init. */
    public boolean hasHeading() {
        return localizer != null;
    }

    /** Heading relative to the last {@link #resetHeading()}, radians. 0 without a Pinpoint. */
    public double heading() {
        return localizer == null ? 0.0 : localizer.pose().heading() - headingOffset;
    }

    /**
     * How many times the pose has been set on purpose ({@link #setPose}: a start, a handoff, a corner
     * or camera reset). A point remembered in the Pinpoint's frame is stale once this changes.
     */
    public int poseSets() {
        return poseSets;
    }

    /** Field pose in Pedro coordinates, or null without a Pinpoint. */
    public Pose pose() {
        return localizer == null ? null : localizer.pose();
    }

    /**
     * Whether the pose is in field coordinates — set from a declared start or Autonomous's handoff.
     * False without a Pinpoint, or in a TeleOp with no handoff, where (0, 0) is just where the robot
     * sat at init. Anything that drives or aims from field coordinates checks this first.
     */
    public boolean poseReferenced() {
        return poseReferenced && pinpointTrust.trusted();
    }

    /**
     * Whether the pose has been put in field coordinates (a start, a handoff, a seed, a reset),
     * believed or not: while the Pinpoint is {@link #pinpointLost() lost} this stays true and
     * {@link #poseReferenced()} does not. For the log's camera-vs-odometry gap, which is how a
     * recovery is checked afterwards; never for driving or aiming.
     */
    public boolean poseSetOnField() {
        return poseReferenced;
    }

    /**
     * Whether the pose is not believed because of the Pinpoint ({@link PinpointTrust}): a fault that
     * held past {@link PinpointTrust#LOST_AFTER_MS} and either still holds or has cleared without a
     * confirmation yet (a corner reset, a camera reset, or the camera agreeing). Meanwhile
     * {@link #poseReferenced()} is false, so everything that aims or drives from field coordinates
     * degrades as it does without a pose: Square and the FLOWER pick refuse, a launch takes the
     * camera's range or the configured speed, and the handoff carries no pose. Driving carries on.
     */
    public boolean pinpointLost() {
        return !pinpointTrust.trusted();
    }

    /** Trusted, faulted, or reading again and waiting for a confirmation. */
    public PinpointTrust.State pinpointTrust() {
        return pinpointTrust.state();
    }

    /** Pinpoint faults that held long enough to lose the pose, since init. */
    public int pinpointFaults() {
        return pinpointTrust.faults();
    }

    /** The status of the last fault that held ({@code FAULT_BAD_READ}), or null if none has. */
    public String pinpointLostStatus() {
        return pinpointTrust.faultStatus();
    }

    /** What confirmed the pose after the last fault, or null. */
    public String pinpointConfirmedBy() {
        return pinpointTrust.confirmedBy();
    }

    /** Agreeing camera frames in a row so far while confirming, of {@link PinpointTrust#AGREE_FRAMES}. */
    public int pinpointAgreeingFrames() {
        return pinpointTrust.agreeingFrames();
    }

    /** Why an aim or a drive from field coordinates must refuse: what fixes it. Null when {@link #poseReferenced()}. */
    public String notReferencedWhy() {
        if (localizer == null) return "no Pinpoint";
        switch (pinpointTrust.state()) {
            case FAULTED: return WHY_FAULTED;
            case CONFIRMING: return WHY_CONFIRMING;
            default: return poseReferenced ? null : WHY_NOT_SET;
        }
    }

    /** {@link #notReferencedWhy()}'s texts: constants, so a refusal allocates nothing. */
    public static final String WHY_FAULTED =
            "Pinpoint not reading: keep driving (field-centric goes wrong as the robot turns); wait for PINPOINT BACK";
    public static final String WHY_CONFIRMING =
            "Pinpoint back, pose not confirmed: show the camera a HIVE, or corner reset (D-pad left/right, held in the corner)";
    public static final String WHY_NOT_SET =
            "pose not on the field yet: corner reset (D-pad left/right, held in the corner) or camera reset (D-pad down, robot still)";

    /** Camera fixes offered since the pose was last set. */
    public int fixCount() {
        return fixCount;
    }

    /**
     * Average x of the latest few fixes (up to ten), inches — where the camera says the robot is
     * now. For the start check. NaN with none.
     */
    public double meanFixX() {
        return recentMean(recentFixX);
    }

    /** Average y of the latest few fixes, inches. */
    public double meanFixY() {
        return recentMean(recentFixY);
    }

    private double recentMean(double[] values) {
        if (recentFixFilled == 0) return Double.NaN;
        double sum = 0;
        for (int i = 0; i < recentFixFilled; i++) sum += values[i];
        return sum / recentFixFilled;
    }

    /** Why the Pinpoint is missing, or null when it is there. */
    public String localizerFault() {
        return localizerFault;
    }

    // ------------------------------------------------------- path following

    /**
     * Builds the Pedro Follower. Call it in an Autonomous's init, so an untuned robot or a missing
     * Pinpoint stops the OpMode there, with the reason, rather than when the first path starts.
     */
    public void preparePathFollowing() {
        if (follower != null) {
            return;
        }
        if (localizer == null) {
            throw new IllegalStateException("Following a path needs the Pinpoint: " + localizerFault);
        }
        foresight = Constants.createAlgorithm();
        follower = new Follower(localizer, drivetrain, foresight);
    }

    /**
     * Ends Pedro's path or hold. A path's speed caps ({@code .with(...)}) are written into the
     * robot's static {@code foresightConfig} while it runs, and Pedro puts the old values back only
     * when the path finishes or its Follower is cleared. A path cut short (the sticks, a timeout,
     * STOP) left them there for every later path until the app restarted: on 6 Nov the nudge test's
     * 4 in/s cap stopped R-Solo-Nudge's full-speed paths. So every way out of path control clears it.
     */
    /**
     * Writes {@link #drivePriorityOnPaths}' two settings into a Foresight config, or Pedro's own when
     * off. The Follower reads its config every loop, so a Panels change takes effect at the next path.
     */
    static void applyPathPriority(ForesightConfig config, boolean drivePriority, double toleranceDeg) {
        if (drivePriority) {
            double deg = Double.isNaN(toleranceDeg) ? PEDRO_HEADING_TOLERANCE_DEG : Math.max(5.0, Math.min(90.0, toleranceDeg));
            config.headingDriveRatio.set(0.0);
            config.headingDeviationTolerance.set(Math.toRadians(deg));
        } else {
            config.headingDriveRatio.set(PEDRO_HEADING_DRIVE_RATIO);
            config.headingDeviationTolerance.set(Math.toRadians(PEDRO_HEADING_TOLERANCE_DEG));
        }
    }

    private void releasePath() {
        if (follower != null) follower.stop();
    }

    @Override
    public void follow(Path path) {
        preparePathFollowing();
        applyPathPriority(Constants.forActiveRobot().foresightConfig, drivePriorityOnPaths,
                drivePriorityHeadingToleranceDeg);
        followedPath = path;
        follower.follow(path);
        pathControl = true;
    }

    @Override
    public boolean pathDone() {
        // The Follower leaves FOLLOW (for HOLD at the end point) once the path is finished.
        return follower == null || followedPath == null || !follower.following();
    }

    @Override
    public void hold(Pose pose) {
        preparePathFollowing();
        followedPath = null;
        follower.hold(pose);
        pathControl = true;
    }

    // Read-only, for the Auto's settle check and its path-end log (opmodes/auto/PathEndSettle).
    // Pedro's own numbers, so the log can say which end condition ended a path.

    /** Speed over the ground, inches/s, from Pedro's Follower; NaN without one. */
    public double speedInPerSec() {
        return follower == null ? Double.NaN : follower.velocity().linSpeed();
    }

    // Read-only, for the match log's drift signals (RobotOpMode, localization/ImpactWatch).

    /** The drive's last command after the ramp, before field-centric turns it; NaN under a path. */
    public double appliedForward() { return appliedForward; }
    public double appliedStrafe() { return appliedStrafe; }
    public double appliedTurn() { return appliedTurn; }

    /** Drive wheel {@code i}'s encoder speed, ticks/s (0 FL, 1 FR, 2 BL, 3 BR), as of the last read; NaN for the wheel whose socket holds the turret's encoder. */
    public double wheelTicksPerSec(int i) { return wheelTicksPerSec[i]; }

    /** The index {@link #wheelTicksPerSec(int)} uses for the drive motor named {@code name}, or -1 for any other motor. */
    static int wheelIndex(String name) {
        String[] names = {DeviceNames.FRONT_LEFT, DeviceNames.FRONT_RIGHT, DeviceNames.BACK_LEFT, DeviceNames.BACK_RIGHT};
        for (int i = 0; i < names.length; i++) if (names[i].equals(name)) return i;
        return -1;
    }

    /**
     * Drive wheel {@code i}'s power as Pedro's drivetrain last set it (0 FL, 1 FR, 2 BL, 3 BR),
     * under a path or the sticks: the number the motor was given, after Pedro scaled the four to
     * fit in 1. Read from the drivetrain's own array, so no hardware read.
     */
    public double wheelPower(int i) { return drivetrain.wheelPowers[i]; }

    // What Foresight asked for on this loop's path step, before it fit the requests into the
    // wheels' power, highest priority first (heading feedforward, path correction, drive, heading
    // feedback). Beside the wheel powers they say why a path drives slowly: drive asked 1 and the
    // wheels got less (a turn or a correction took the power), or the wheels got 1 and the robot
    // still sped up slowly (the motors and the battery). NaN unless a path is being followed.

    /** The drive along the path: 1 is full power; negative while Foresight brakes for the end. */
    public double pathDriveRequest() {
        ForesightPowerAllocator a = followingAllocator();
        if (a == null || a.getDriveVector() == null) return Double.NaN;
        double m = a.getDriveVector().magnitude();
        return foresight.isBraking() ? -m : m;
    }

    /** The turn asked for, feedforward and feedback together. */
    public double pathHeadingRequest() {
        ForesightPowerAllocator a = followingAllocator();
        return a == null ? Double.NaN : a.getHeadingFeedforward() + a.getHeadingPower();
    }

    /** The push back onto the path, the size of the correction asked for. */
    public double pathCorrectionRequest() {
        ForesightPowerAllocator a = followingAllocator();
        if (a == null || a.getTranslationalVector() == null) return Double.NaN;
        return a.getTranslationalVector().magnitude();
    }

    /** The speed Foresight aimed for along the path, inches/s. */
    public double pathTargetInPerSec() {
        return followingAllocator() == null ? Double.NaN : foresight.targetVelocity();
    }

    private ForesightPowerAllocator followingAllocator() {
        return follower != null && pathControl && followedPath != null && follower.following()
                ? foresight.allocator : null;
    }

    /** Whether the sticks' command was field-centric (then {@link #appliedForward} is field "away"). */
    public boolean commandFieldCentric() {
        return fieldCentric && !robotCentricCommand;
    }

    /** Speed over the ground from the localizer, inches/s; NaN without one. Works without a Follower. */
    public double odometrySpeedInPerSec() {
        return localizer == null ? Double.NaN : localizer.velocity().linSpeed();
    }

    /**
     * Turn rate from the localizer (the Pinpoint's own heading rate, in its bulk read), radians/s,
     * counter-clockwise positive; NaN without one. A turn nobody commanded is what a hit looks like.
     */
    public double odometryTurnRadPerSec() {
        return localizer == null ? Double.NaN : localizer.velocity().omega;
    }

    /** The Pinpoint's status as of the localizer's last read (READY when well), or null without one. */
    public GoBildaPinpointDriver.DeviceStatus pinpointStatus() {
        return pinpoint == null ? null : pinpoint.getDeviceStatus();
    }

    /** When the camera last gave a gated pose ({@link #cameraPose()}'s source), System.nanoTime; 0 never. */
    public long cameraPoseNs() { return lastCameraPoseNs; }

    /**
     * Fit the camera's whole pose (two or more gated tags, no heading assumed) on every fresh frame,
     * even with the pose referenced: an Auto in INIT, finding which of its starts the robot is on.
     */
    public void setWholePoseFits(boolean on) {
        wholePoseFits = on;
        if (!on) wholeCameraPose = null;
    }

    /**
     * The starts the robot may be on in INIT (an Auto's drawn and rotated starts). On every fresh
     * camera frame each is tried as the heading for a position-only solve ({@code TagGate.solve}),
     * read back by {@link #candidateFix}. One HIVE's tags are enough: with the wrong start's heading
     * the tags put the robot about two ranges away, with the right one within inches, so this is a
     * stronger test than the whole-pose fit's heading ever was. None clears them.
     */
    public void setStartCandidates(Pose... candidates) {
        startCandidates = candidates == null ? new Pose[0] : candidates;
        candidateFixes = new Pose[startCandidates.length];
        candidateFixNs = 0;
    }

    /** Where the latest frame puts the robot with candidate {@code i}'s heading, or null. See {@link #candidateFixNs}. */
    public Pose candidateFix(int i) {
        return i < candidateFixes.length ? candidateFixes[i] : null;
    }

    /** When the candidates were last solved, System.nanoTime; 0 never. */
    public long candidateFixNs() { return candidateFixNs; }

    /** The last whole-pose fit, or null; see {@link #setWholePoseFits}. Paired with {@link #wholeCameraPoseNs}. */
    public Pose wholeCameraPose() { return wholeCameraPose; }

    /** When {@link #wholeCameraPose} was fitted, System.nanoTime; 0 never. */
    public long wholeCameraPoseNs() { return wholeCameraPoseNs; }

    /** The camera's last gated pose, however old; null before the first. See {@link #cameraPoseNs()}. */
    public Pose lastCameraPose() { return lastCameraPose; }

    /** Turn rate, radians/s, either sign, from Pedro's Follower; NaN without one. */
    public double turnRadPerSec() {
        return follower == null ? Double.NaN : follower.velocity().omega;
    }

    /** The Follower's mode (FOLLOW, HOLD, MANUAL, IDLE), or NONE before one is built. */
    public String followerMode() {
        return follower == null ? "NONE" : follower.mode().name();
    }

    /** Pedro's {@code atParametricEnd()}; false without a Follower. */
    public boolean atParametricEnd() {
        return follower != null && follower.atParametricEnd();
    }

    /** Pedro's {@code distanceToEndpoint()}, inches; NaN without a Follower. */
    public double distanceToEndpoint() {
        return follower == null ? Double.NaN : follower.distanceToEndpoint();
    }

    // ------------------------------------------------------------ lifecycle

    @Override
    public void initialize() {
        lastUpdateNs = System.nanoTime();
    }

    /**
     * The wheels turn only when an OpMode asks, and it asks only after PLAY; from here on a Pinpoint
     * fault that holds counts as lost ({@link PinpointTrust}).
     */
    @Override
    public void start() {
        started = true;
    }

    @Override
    public void update() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastUpdateNs) / 1e9, MAX_LOOP_DT_SEC);
        lastUpdateNs = now;
        if (wheelRead.due(now)) {
            for (int i = 0; i < wheels.length; i++) {
                if (i != turretSocketWheel) wheelTicksPerSec[i] = wheels[i].getVelocity();
            }
        }

        if (pinpoint != null) {
            // The status of the last read (a stored field: no extra I2C), so this sees last loop's.
            GoBildaPinpointDriver.DeviceStatus status = pinpoint.getDeviceStatus();
            pinpointTrust.observe(started, status == null ? null : status.name(), now / 1_000_000L);
        }

        if (pathControl && follower != null) {
            follower.update(dt); // updates the localizer too, so it is not updated twice
            offerSightings();
            appliedForward = Double.NaN;
            appliedStrafe = Double.NaN;
            appliedTurn = Double.NaN;
            return;
        }

        if (localizer != null) {
            localizer.update();
            offerSightings();
        }

        double f = forward;
        double s = strafe;
        double t = turn;
        if (accelLimited) {
            double rise = autonomousRamp ? autoAccelPerSec : accelPerSec;
            double turnRise = autonomousRamp ? autoTurnAccelPerSec : turnAccelPerSec;
            f = forwardLimiter.step(f, rise, dt);
            s = strafeLimiter.step(s, rise, dt);
            t = turnLimiter.step(t, turnRise, dt);
        } else {
            // Keep the limiters in step with what the wheels really get, so turning the limit back on drops
            // straight to the new command rather than ramping from wherever they were before.
            forwardLimiter.reset(f);
            strafeLimiter.reset(s);
            turnLimiter.reset(t);
        }

        appliedForward = f;
        appliedStrafe = s;
        appliedTurn = t;
        DrivePowers powers = fieldCentric && !robotCentricCommand
                ? ManualDrive.fieldCentric(f, s, t, heading())
                : new DrivePowers(f, s, t);
        // After the field-centric turn, since which wheels saturate depends on the robot's heading.
        double k = WheelPowerCap.factor(powers.forward(), powers.strafe(), powers.turn(), maxWheelPower);
        if (k != 1.0) {
            powers = new DrivePowers(k * powers.forward(), k * powers.strafe(), k * powers.turn());
        }

        // manual = true selects BRAKE over FLOAT when the command is zero, if the drivetrain
        // config asks for it: under a driver, the robot stops where it is put.
        drivetrain.drive(powers, true);
    }

    /**
     * Each new CELL sighting, once, through the gate: toward a seed while the pose is unreferenced,
     * a fix after, and toward a stationary fix while the robot holds still.
     */
    private void offerSightings() {
        still = trackStillness();
        releaseHeldFix();
        if (poseReferenced) fusionShadow.odometry(localizer.pose(), System.nanoTime());
        if (!still) {
            averager.reset();
            settled.reset();
            if (stillFix == StillFix.AVERAGING) stillFix = StillFix.WAITING;
        }
        if (!gatherTags(true) || gate.count() == 0) {
            return;
        }
        solveStartCandidates();
        if (!poseReferenced) {
            gate.solve(Double.NaN);
            Pose full = fitAccepted();
            if (full != null) {
                lastCameraPose = full;
                lastCameraPoseNs = System.nanoTime();
                if (wholePoseFits) {
                    wholeCameraPose = full;
                    wholeCameraPoseNs = lastCameraPoseNs;
                }
                if (LocalizationTuning.seedFromCamera) considerSeed(full);
            }
            return;
        }
        if (wholePoseFits) {
            // Heading-free: the fit's own heading, not the one the declared start set. Before the
            // heading-checked solve below, which then refills the gate's verdict.
            gate.solve(Double.NaN);
            Pose whole = fitAccepted();
            if (whole != null) {
                wholeCameraPose = whole;
                wholeCameraPoseNs = System.nanoTime();
            }
        }
        double heading = localizer.pose().heading();
        if (gate.solve(heading) != TagGate.Verdict.OK) {
            return;
        }
        // Position only: heading NaN, so the filter leaves the Pinpoint's heading alone.
        Pose fix = new Pose(gate.x(), gate.y(), Double.NaN);
        lastCameraPose = new Pose(gate.x(), gate.y(), heading);
        lastCameraPoseNs = System.nanoTime();
        // After a fault: the camera agreeing with the pose is one way it is believed again.
        Pose current = localizer.pose();
        pinpointTrust.cameraGap(Math.hypot(gate.x() - current.x(), gate.y() - current.y()),
                lastCameraPoseNs / 1_000_000L);
        if (still) {
            Pose full = fitAccepted();
            recordWouldRelocalize(fix, full);
            Pose now = localizer.pose();
            settled.add(gate, now.x(), now.y(), heading, full == null ? Double.NaN : full.heading(),
                    lastCameraPoseNs);
            offerStillFix(heading);
            if (LocalizationTuning.autoHeadingFixes) {
                String fixed = relocalizeHeading(now, "automatic");
                if (fixed != null) poseNote = fixed;
            }
        }
        // A row reading off its settled height while moving is a CELL starting to swing or the camera
        // pitching with the robot (its range is off with it): not a continuous fix. Still frames keep
        // TagGate's wider band, since the still fix's averaging and spread check cover them.
        if (!still && worstRowHeightErrorIn <= LocalizationTuning.continuousFixMaxRowHeightErrorIn) {
            // Moving: a continuous fix, on the real pose with continuousFixes on and on its shadow either way.
            // Its own variance (LocalizationTuning.continuousFixVarianceScale) and the still fix's jump gate.
            Pose stillVariance = CellFix.variance(gate.nearestRangeIn(), gate.acceptedCount());
            double v = stillVariance.x() * LocalizationTuning.continuousFixVarianceScale;
            if (LocalizationTuning.continuousFixes) {
                if (Math.hypot(fix.x() - current.x(), fix.y() - current.y()) <= LocalizationTuning.maxFixJumpIn) {
                    localizer.addMeasurement(fix, newestCaptureNs, new Pose(v, v, stillVariance.heading()));
                    continuousFixesApplied++;
                }
                fusionShadow.matchReal();
            } else {
                fusionShadow.continuousFix(fix.x(), fix.y(), newestCaptureNs, v, LocalizationTuning.maxFixJumpIn);
            }
        }
        fixCount++;
        recentFixX[recentFixNext] = fix.x();
        recentFixY[recentFixNext] = fix.y();
        recentFixNext = (recentFixNext + 1) % RECENT_FIXES;
        recentFixFilled = Math.min(recentFixFilled + 1, RECENT_FIXES);
    }

    /** {@link #setStartCandidates}: the gate solved once per candidate, before the solves the frame is used for. */
    private void solveStartCandidates() {
        if (startCandidates.length == 0) return;
        for (int i = 0; i < startCandidates.length; i++) {
            Pose c = startCandidates[i];
            candidateFixes[i] = c != null && gate.solve(c.heading()) == TagGate.Verdict.OK
                    ? new Pose(gate.x(), gate.y(), c.heading()) : null;
        }
        candidateFixNs = System.nanoTime();
    }

    /**
     * Adds this gated frame toward a stationary fix; once {@link LocalizationTuning#stillFixFrames}
     * agree to {@link LocalizationTuning#maxFixSpreadIn} and sit within
     * {@link LocalizationTuning#maxFixJumpIn} of the pose, their mean goes into the filter (with
     * {@link LocalizationTuning#stillFixes} on). Then a new batch starts.
     *
     * <p>The fix keeps a single frame's variance rather than dividing it by the frame count:
     * averaging removes jitter, not a mount or field-point error, which every frame shares.
     */
    private void offerStillFix(double heading) {
        averager.add(gate.x(), gate.y(), gate.acceptedCount(), gate.nearestRangeIn(), newestCaptureNs);
        if (!averager.ready()) {
            stillFix = StillFix.AVERAGING;
            return;
        }
        Pose now = localizer.pose();
        double x = averager.x();
        double y = averager.y();
        stillFixSpreadIn = averager.spreadIn();
        stillFixJumpIn = Math.hypot(x - now.x(), y - now.y());
        stillFixPose = new Pose(x, y, heading);
        if (stillFixSpreadIn > LocalizationTuning.maxFixSpreadIn) {
            stillFix = StillFix.TOO_SPREAD;
        } else if (stillFixJumpIn > LocalizationTuning.maxFixJumpIn) {
            stillFix = StillFix.TOO_FAR;
        } else if (applyStillFixes && volleyFixHold.holding()) {
            // A volley is feeding: keep the robot and the turret's aim where they are; the newest
            // batch waits for the feed's end (releaseHeldFix).
            volleyFixHold.hold(x, y, CellFix.variance(averager.nearestRangeIn(), averager.minTags()),
                    averager.newestCaptureNs(), now);
            stillFix = StillFix.HELD;
        } else if (applyStillFixes) {
            applyStillFix(x, y, CellFix.variance(averager.nearestRangeIn(), averager.minTags()),
                    averager.newestCaptureNs(), now);
        } else {
            stillFix = StillFix.READY;
            shadow.applyFix(x, y, now); // the shadow takes the batch the real pose was only shown
            fusionShadow.stillFix(x, y, CellFix.variance(averager.nearestRangeIn(), averager.minTags()).x(), now, now);
        }
        averager.reset();
    }

    /** A stationary fix into the filter, and the shadows told. */
    private void applyStillFix(double x, double y, Pose variance, long captureNs, Pose before) {
        localizer.addMeasurement(new Pose(x, y, Double.NaN), captureNs, variance);
        stillFixesApplied++;
        stillFix = StillFix.APPLIED;
        shadow.applyFix(x, y, before);
        if (LocalizationTuning.continuousFixes) fusionShadow.matchReal();
        fusionShadow.stillFix(x, y, variance.x(), before, localizer.pose());
    }

    /**
     * Tracks the feed ({@link #holdStillFixesWhile}); at its end, the fix held through it goes into
     * the filter, or is dropped if the robot moved or turned since its frames ({@link VolleyFixHold}).
     */
    private void releaseHeldFix() {
        VolleyFixHold.Release release = volleyFixHold.observe(feeding.getAsBoolean(), localizer.pose(), System.nanoTime());
        if (release == null) return;
        if (release.apply) {
            applyStillFix(release.fix.x(), release.fix.y(), release.variance, release.stampNs, release.at);
        } else if (stillFix == StillFix.HELD) {
            stillFix = StillFix.WAITING;
        }
        heldFixNote = release.note;
    }

    /**
     * A stationary fix that passes while {@code feeding} is true is held until it goes false
     * ({@link LocalizationTuning#holdFixesWhileFeeding}), so a volley is fired from a pose that does
     * not move under it. {@code Robot} passes the feed gate's state.
     */
    public void holdStillFixesWhile(java.util.function.BooleanSupplier feeding) {
        this.feeding = feeding;
    }

    /** Stationary fixes held through a volley so far, and how many of them were dropped. */
    public int stillFixesHeld() { return volleyFixHold.held(); }

    public int heldFixesDropped() { return volleyFixHold.dropped(); }

    /** What became of the last held fix, for the match log; empty before the first. */
    public String heldFixNote() { return heldFixNote; }

    /**
     * Where the camera put the robot in the last half second, from the gated tags of the settled
     * CELLs in view: position with the Pinpoint's heading once the pose is referenced, the whole
     * fitted pose before. Null if nothing recent. For showing; it changes nothing.
     */
    public Pose cameraPose() {
        return lastCameraPose != null && System.nanoTime() - lastCameraPoseNs < 500_000_000L
                ? lastCameraPose : null;
    }

    /** Whether the robot has been still for {@link LocalizationTuning#stillForMs}; updates the tracking. */
    private boolean trackStillness() {
        Pose pose = localizer.pose();
        long now = System.nanoTime();
        boolean stillThisLoop = false;
        if (lastPose != null && now > lastPoseNs) {
            double dt = (now - lastPoseNs) / 1e9;
            double speed = Math.hypot(pose.x() - lastPose.x(), pose.y() - lastPose.y()) / dt;
            double turn = Math.toDegrees(Math.abs(
                    Math.IEEEremainder(pose.heading() - lastPose.heading(), 2 * Math.PI))) / dt;
            stillThisLoop = speed <= LocalizationTuning.stillSpeedInPerSec
                    && turn <= LocalizationTuning.stillTurnDegPerSec;
        }
        lastPose = pose;
        lastPoseNs = now;
        // A faulted Pinpoint's pose is frozen, so it always looks still: it says nothing, and the
        // still-only camera paths (averaged fixes, the lost-pose reset, heading fixes) must wait.
        if (pinpointTrust.state() == PinpointTrust.State.FAULTED) stillThisLoop = false;
        if (!stillThisLoop) {
            stillSinceNs = -1;
            return false;
        }
        if (stillSinceNs < 0) stillSinceNs = now;
        return (now - stillSinceNs) / 1e6 >= LocalizationTuning.stillForMs;
    }

    /**
     * Records where a stationary relocalize would move the robot: position from the camera with the
     * Pinpoint's heading ({@code fix}), and the camera's own heading from the row ({@code full},
     * null if this CELL's row direction is unknown). Changes nothing.
     */
    private void recordWouldRelocalize(Pose fix, Pose full) {
        Pose now = localizer.pose();
        wouldDx = fix.x() - now.x();
        wouldDy = fix.y() - now.y();
        wouldErrorIn = Math.hypot(wouldDx, wouldDy);
        wouldHeadingErrDeg = full == null ? Double.NaN : Math.toDegrees(
                Math.IEEEremainder(full.heading() - now.heading(), 2 * Math.PI));
        wouldCameraPose = new Pose(fix.x(), fix.y(), full == null ? now.heading() : full.heading());
        wouldMaxErrorIn = Math.max(wouldMaxErrorIn, wouldErrorIn);
        wouldCount++;
    }

    /** What last set the pose: "not yet", "seeded (…)", "relocalized (…)", "reset to …", "refused …". */
    public String poseNote() { return poseNote; }

    /** Where the stationary fix stands: see {@link StillFix}. */
    public enum StillFix {
        /** Not still, or no gated frame yet. */
        WAITING,
        /** Still, collecting frames. */
        AVERAGING,
        /** The last batch disagreed with itself by more than {@link LocalizationTuning#maxFixSpreadIn}. */
        TOO_SPREAD,
        /** The last batch was further than {@link LocalizationTuning#maxFixJumpIn} from the pose. */
        TOO_FAR,
        /** The last batch passed, but stationary fixes are off ({@link #stillFixesOn}). */
        READY,
        /** The last batch went into the filter. */
        APPLIED,
        /** The last batch passed during a volley's feed and waits for its end ({@link LocalizationTuning#holdFixesWhileFeeding}). */
        HELD
    }

    public StillFix stillFix() { return stillFix; }

    /**
     * Turns stationary fixes on or off for this run only, for a test OpMode's button. The next
     * OpMode starts from {@link LocalizationTuning#stillFixes} again.
     */
    public void setStillFixes(boolean on) { applyStillFixes = on; }

    /** Whether stationary fixes go into the filter this run. */
    public boolean stillFixesOn() { return applyStillFixes; }

    /** Frames in the batch being averaged. */
    public int stillFixFrames() { return averager.frames(); }

    /** The last batch: how far its frames spread, and how far its mean sat from the pose, inches. */
    public double stillFixSpreadIn() { return stillFixSpreadIn; }
    public double stillFixJumpIn() { return stillFixJumpIn; }

    /** The last batch's mean, with the Pinpoint's heading; null before the first. */
    public Pose stillFixPose() { return stillFixPose; }

    /** Stationary fixes that went into the filter since init. */
    public int stillFixesApplied() { return stillFixesApplied; }

    /**
     * The latest camera frame's tags and what the checks made of each, for a diagnostic screen.
     * Read only: the drive refills it every frame.
     */
    public TagGate lastFrame() { return gate; }

    /** The camera's view of the placement since the robot last moved. Read only. */
    public SettledStats settled() { return settled; }

    /** Whether the robot has been still long enough for a would-relocalize sample. */
    public boolean isStill() { return still; }

    /** Stationary sightings recorded as would-relocalize samples since init; one per camera frame. */
    public int wouldRelocalizeCount() { return wouldCount; }

    /** Latest: how far the camera says the pose is off, inches; NaN before the first. */
    public double wouldRelocalizeErrorIn() { return wouldErrorIn; }

    /** Latest: camera minus pose, field x and y, inches. */
    public double wouldRelocalizeDx() { return wouldDx; }
    public double wouldRelocalizeDy() { return wouldDy; }

    /** Latest: camera heading minus pose heading, degrees; NaN if that CELL gives no heading. */
    public double wouldRelocalizeHeadingErrDeg() { return wouldHeadingErrDeg; }

    /** The worst of them so far, inches. */
    public double wouldRelocalizeMaxErrorIn() { return wouldMaxErrorIn; }

    /** Latest: where the camera put the robot. Null before the first. */
    public Pose wouldRelocalizePose() { return wouldCameraPose; }

    /** Seeds once {@link LocalizationTuning#seedFrames} camera poses in a row agree. */
    private void considerSeed(Pose candidate) {
        if (candidate == null) {
            return;
        }
        boolean agrees = seedCandidate != null
                && Math.hypot(candidate.x() - seedCandidate.x(), candidate.y() - seedCandidate.y())
                        <= LocalizationTuning.seedAgreementIn
                && Math.toDegrees(Math.abs(Math.IEEEremainder(
                        candidate.heading() - seedCandidate.heading(), 2 * Math.PI)))
                        <= LocalizationTuning.seedAgreementDeg;
        seedAgreeing = agrees ? seedAgreeing + 1 : 1;
        seedCandidate = candidate;
        if (seedAgreeing >= Math.max(1, LocalizationTuning.seedFrames)) {
            setPoseKeepingDriverForward(candidate);
            poseNote = "seeded " + describePose(candidate);
        }
    }

    @Override
    public void stop() {
        releasePath();
        pathControl = false;
        drivetrain.stop();
    }

    @Override
    public String health() {
        return localizer != null ? "Pinpoint present (" + pinpointIdentity()
                + (pinpointBus != null ? ", " + pinpointBus : "")
                + "); drive motors configured, presence unknown until they move"
                : "Pinpoint missing (" + localizerFault + "): driving robot-centric, no paths";
    }

    /**
     * Which Pinpoint this is, as the board reports it: its device ID and firmware version, which
     * tell a first Pinpoint from a V2 (whose IMU also measures tilt). Two register reads over I2C,
     * so only at INIT, through {@link #health()}.
     */
    private String pinpointIdentity() {
        try {
            return "device ID " + pinpoint.getDeviceID() + ", version " + pinpoint.getDeviceVersion();
        } catch (RuntimeException e) {
            return "identity unread: " + e;
        }
    }

    @Override
    public void describe(Display display) {
        if (localizer != null) {
            display.status("Pinpoint", Display.Level.OK, "present");
        } else {
            display.status("Pinpoint", Display.Level.WARN, "MISSING — " + localizerFault);
        }
        display.status("Mode", Display.Level.OK, fieldCentric ? "field-centric" : "robot-centric");
        if (localizer != null) {
            describeLocalization(display);
        }
        if (localizer != null) {
            display.line(String.format(java.util.Locale.US, "Heading %.1f°", Math.toDegrees(heading())));
        }
    }

    private void describeLocalization(Display display) {
        Pose pose = localizer.pose();
        String where = String.format(java.util.Locale.US, "(%.1f, %.1f, %.0f°)",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        if (poseReferenced && pinpointTrust.trusted()) {
            display.status("Pose", Display.Level.OK, where);
        } else if (poseReferenced) {
            display.status("Pose", Display.Level.WARN, where + " — not believed: " + notReferencedWhy());
        } else {
            display.status("Pose", Display.Level.WARN,
                    "not field-referenced — no start, handoff or camera seed yet");
        }
        display.line("<small>Pose set by: " + poseNote + "</small>");
        if (wouldCount > 0) {
            display.line(String.format(java.util.Locale.US,
                    "<small>Would relocalize: %.1f in, %s (worst %.1f in, %d samples)</small>",
                    wouldErrorIn,
                    Double.isNaN(wouldHeadingErrDeg) ? "heading n/a"
                            : String.format(java.util.Locale.US, "%+.1f°", wouldHeadingErrDeg),
                    wouldMaxErrorIn, wouldCount));
        }
        display.line("<small>Camera fixes: " + fixCount
                + (LocalizationTuning.continuousFixes ? " (correcting)" : " (counted only)")
                + " · still fixes: " + stillFix
                + (applyStillFixes ? ", " + stillFixesApplied + " applied" : " (off)") + "</small>");
    }
}
