package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.hardware.DeviceNames;

/**
 * The FLOWER stick: one servo swinging a stick, the FLOWER extractor's first edition (#177).
 *
 * <p>The smallest real subsystem in the repo, and the pattern every mechanism follows: the OpMode
 * says what it wants ({@link #extend()}, {@link #retract()}, {@link #toggle()}), {@link #update()}
 * does it, once per loop. Which button triggers it belongs in the OpMode's bindings, not here.
 *
 * <p>The servo holds the stick out for as long as it is asked out. It used to go limp once the swing
 * had had {@link #SETTLE_MS} ({@link #LIMP_EXTENDED}), so that the stick rested on the tile by its
 * own weight and the push went into the tile; but a limp stick is lifted by the FLOWER it is pushed
 * into, and the logs show it: see {@link #LIMP_EXTENDED}. Stowed, the servo keeps holding too,
 * because the stowed hard stop may not exist yet; {@link #LIMP_STOWED} releases it there once it does.
 *
 * <p>In a TeleOp's INIT nothing is written, so the stick does not move (G403; see
 * {@link Subsystem}): that INIT runs between AUTO and TELEOP, where a stick swinging in after an
 * Auto is a foul. An Autonomous's INIT takes it in and holds it there ({@link #holdAtInit()},
 * R103.B), so it is in its starting size and still before PLAY (G304.H). Without that call, it is
 * stowed by hand and the servo takes it at PLAY.
 *
 * <p>A stick with a roller ({@link #roller}, 19429's new stick since 17 Nov 2026) spins it, a
 * continuous-rotation servo on the stick's end, whenever the stick is asked down: from the request,
 * so it is already turning when it meets the FLOWER, through the wait to clear the FLOWER
 * ({@link #retractWhenClear}), until the stick is asked up. The pivot going limp does not stop it.
 * Like the pivot, it is not written at all before PLAY: a continuous servo sent "stop" still gets
 * a pulse, and one a hair off its centre creeps.
 *
 * <p>The two positions are {@code @Configurable}: drag them in Panels with the servo moving until
 * the stick sits on each stop, then write the numbers back here with a comment saying which servo
 * and stick they were measured on. Panels edits are lost on restart.
 */
@Configurable
public class FlowerStickSubsystem implements Subsystem {

    /**
     * Servo position with the stick in, 0 to 1. Set on 20245 with its SWYFT servo, which replaced
     * the goBILDA Torque servo (mechanical problem): in 0.46, out 1.0 (mentor, 5 Dec 2026; in 0.25,
     * out 0.85 from 20 Nov; in 0.6, out 0.0 on the goBILDA, 26 Oct). 19429 has its own line in
     * {@code RobotDifferences}.
     */
    public static double RETRACTED = 0.46;

    /** Servo position with the stick out, 0 to 1. Measured with {@link #RETRACTED}. */
    public static double EXTENDED = 1.0;

    /**
     * Milliseconds the servo is given to finish a swing before the pulse is cut. A goBILDA Torque
     * servo does 60 degrees in 0.25 s unloaded, so the 173 degree swing takes about 0.7 s; the stick
     * on it, more. If the stick is still moving when the servo goes limp it just drops the rest of
     * the way onto the tile.
     */
    public static int SETTLE_MS = 1500;

    /**
     * Degrees the servo turns over its whole 0 to 1 range: 320, as the servo is programmed (mentor,
     * 5 Dec 2026; 270 before, the goBILDA Torque servo's), which makes {@link #RETRACTED} to
     * {@link #EXTENDED} a 173 degree swing ({@link #SETTLE_MS}).
     */
    public static final double SERVO_RANGE_DEG = 320.0;

    /**
     * Cut the pulse once the stick is out and settled ({@link #SETTLE_MS}), so the stick rests on
     * the tile. Off on both robots since 22 Nov 2026 (mentor): a limp stick is lifted by the FLOWER.
     * On 20245's SWYFT stick in the Autos of 19 to 21 Nov, a second pick whose pulse was cut early in
     * the push fired 0, 0, 1 and 4 balls after it; held, every pick of the 21st's afternoon fired 4
     * (9 of 9). 19429 was limp all season (its Auto picks fired 2.1 to 2.8 on average) and holds
     * untried: a 19429 line in {@code RobotDifferences} turns this back on if its servo stalls.
     */
    public static boolean LIMP_EXTENDED = false;

    /** Cut the pulse once the stick is in and settled. Only once a stowed hard stop exists. */
    public static boolean LIMP_STOWED = false;

    /**
     * Whether this stick has a roller on its end, {@link DeviceNames#FLOWER_ROLLER}, spun while the
     * stick is down. Off: the old stick, as on 20245. On for 19429 in {@code RobotDifferences}
     * (17 Nov 2026). Read once, when the subsystem is built.
     */
    public static boolean roller = false;

    /** Roller power while the stick is down, 0 to 1. Not yet tried on the robot. */
    public static double rollerPower = 1.0;

    /**
     * Flips the roller so that positive power turns it the way the pick wants. {@code false} since
     * 18 Nov 2026 (mentor): 19429, the only robot with a roller, ran it unreversed from Panels and the
     * pick worked; {@code true} from 17 Nov had turned it the wrong way.
     */
    public static boolean rollerReversed = false;

    private final Servo servo;
    private final CRServo rollerServo;   // null for a stick without a roller ({@link #roller})
    private double rollerPowerNow = 0.0;
    private final PwmControl pwm;   // null if this servo cannot switch its pulse off
    private boolean out = false;
    /** When {@link #out} last went true, System.nanoTime; how long the stick has had to swing down. */
    private long outSinceNs = 0;
    private boolean lastOut = false;
    private boolean limp = false;
    private boolean started;
    /** An Autonomous's INIT: hold the stick in before PLAY ({@link #holdAtInit()}). */
    private boolean holdAtInit;
    private long movedAtMs = 0;
    private final DriveSubsystem drive;
    // A pending retractWhenClear: the stick comes in once the robot is clearIn from (clearX, clearY).
    private boolean waitingToClear = false;
    private double clearX;
    private double clearY;
    private double clearIn;
    // ... or once the robot has turned clearTurnRad from clearHeadingRad (NaN: no turn rule).
    private double clearHeadingRad = Double.NaN;
    private double clearTurnRad = Double.NaN;
    // A pending retractAfter: the stick comes in at this System.currentTimeMillis, or -1 for none.
    private long retractAtMs = -1;

    /**
     * Looks the servo (and the roller, with {@link #roller}) up once. A missing device fails init
     * with the SDK's own message.
     *
     * @param drive read for the pose by {@link #retractWhenClear}; updated before this subsystem
     */
    public FlowerStickSubsystem(HardwareMap hardwareMap, DriveSubsystem drive) {
        servo = hardwareMap.get(Servo.class, DeviceNames.FLOWER_STICK);
        pwm = servo instanceof PwmControl ? (PwmControl) servo : null;
        rollerServo = roller ? hardwareMap.get(CRServo.class, DeviceNames.FLOWER_ROLLER) : null;
        this.drive = drive;
    }

    /** Ask for the stick out. Takes effect in the next {@link #update()}. */
    public void extend() {
        waitingToClear = false;
        retractAtMs = -1;
        askOut(true);
    }

    private void askOut(boolean wantOut) {
        if (wantOut && !out) outSinceNs = System.nanoTime();
        out = wantOut;
    }

    /** Ask for the stick in. Takes effect in the next {@link #update()}. */
    public void retract() {
        waitingToClear = false;
        retractAtMs = -1;
        askOut(false);
    }

    /**
     * Ask for the stick in, but only once the robot's centre is at least {@code inches} from the
     * field point ({@code x}, {@code y}): a stick swung up while it is still in a FLOWER pulls on the
     * FLOWER. The stick stays down until then, checked every {@link #update()}, whatever ended the
     * grab and whoever drives the robot away. At once if the robot is already that far, if the stick
     * is in, or if there is no pose to check. Any other request ({@link #extend}, {@link #retract},
     * {@link #toggle}) replaces it, so the operator's button always wins.
     */
    public void retractWhenClear(double x, double y, double inches) {
        retractWhenClear(x, y, inches, Double.NaN);
    }

    /**
     * {@link #retractWhenClear(double, double, double)}, or sooner, once the robot has turned {@code turnDeg} from its
     * heading now, either way (NaN or not positive: no turn rule; no pose: none either). An Auto's FLOWER pick: the
     * stick stays down on a straight back-out to help the 4th piece in, but never swings round with the robot (mentor,
     * 6 Dec 2026: R-Solo turned to the LOADING ZONE with the stick still down, its drive too short to clear the distance).
     */
    public void retractWhenClear(double x, double y, double inches, double turnDeg) {
        if (!out) return;
        retractAtMs = -1;
        waitingToClear = true;
        clearX = x;
        clearY = y;
        clearIn = inches;
        Pose pose = drive.pose();
        clearHeadingRad = pose == null ? Double.NaN : pose.heading();
        clearTurnRad = turnDeg > 0 ? Math.toRadians(turnDeg) : Double.NaN;
    }

    /**
     * Ask for the stick in {@code delayMs} from now (NaN or negative: now): a GARDEN gather raises it
     * once the robot has backed out and stopped, so the stick does not drag pieces back out with it.
     * Any other request replaces it, as for {@link #retractWhenClear}.
     */
    public void retractAfter(double delayMs) {
        if (!out) return;
        waitingToClear = false;
        retractAtMs = System.currentTimeMillis() + (delayMs > 0.0 ? Math.round(delayMs) : 0L);
    }

    /** Whether the stick is out only until the robot is clear ({@link #retractWhenClear}) or a set time ({@link #retractAfter}). */
    public boolean waitingToClear() {
        return waitingToClear || retractAtMs >= 0;
    }

    /**
     * Ask for the other end: in if the stick is out, out if it is in. One button on a gamepad does
     * both; a press mid-swing turns the stick round, which the servo handles as a new target.
     */
    public void toggle() {
        waitingToClear = false;
        retractAtMs = -1;
        askOut(!out);
    }

    /** Whether the stick has been asked out. The servo has no sensor, so this is the request. */
    public boolean extended() {
        return out;
    }

    /**
     * When the stick was asked out, System.nanoTime, or 0 while it is asked in: how long it has had
     * to swing down. A grab whose stick was lowered on the drive in to it ({@code FlowerPicker}'s
     * approach) counts its stick time from here rather than from its own start. The request, not
     * the swing: the servo reports nothing back.
     */
    public long extendedSinceNs() {
        return out ? outSinceNs : 0;
    }

    /** Whether the servo's pulse is off and the stick is resting on its own. */
    public boolean limp() {
        return limp;
    }

    /** Whether this stick has a roller ({@link #roller}). */
    public boolean hasRoller() {
        return rollerServo != null;
    }

    /** The power last written to the roller, 0 while it is stopped or there is none. */
    public double rollerPowerNow() {
        return rollerPowerNow;
    }

    /** The swing from in to out, degrees: the two positions' distance over the servo's range. */
    public static double swingDegrees() {
        return Math.abs(unitRange(RETRACTED) - unitRange(EXTENDED)) * SERVO_RANGE_DEG;
    }

    /**
     * Degrees swung out from stowed as commanded: 0 in, {@link #swingDegrees()} out. What the
     * servo was asked for, not a measurement (nothing measures the stick); it jumps at the request
     * while the stick takes about a second to follow. For the robot model in the match log.
     */
    public double commandedDegrees() {
        return out ? swingDegrees() : 0.0;
    }

    /**
     * Asked in, and nothing written: the servo stays limp until PLAY (the SDK cuts every servo's
     * pulse when an OpMode ends, and a servo port sends none until it is written).
     */
    @Override
    public void initialize() {
        waitingToClear = false;
        retractAtMs = -1;
        out = false;
        outSinceNs = 0;
        lastOut = false;
        limp = pwm != null;
        started = false;
        holdAtInit = false;
        rollerPowerNow = 0.0;
    }

    /**
     * An Autonomous's INIT only: from the next {@link #update()} the servo takes the stick in and
     * holds it there until PLAY, the one servo write allowed before PLAY (R103.B). Never from a
     * TeleOp: its INIT runs between AUTO and TELEOP, where any movement is a G403 foul. The roller
     * stays unwritten. Called after {@link #initialize()}, which clears it.
     */
    public void holdAtInit() {
        holdAtInit = true;
    }

    /** PLAY: the servo takes the stick and holds it in, unless something already asked it out. */
    @Override
    public void start() {
        started = true;
        movedAtMs = System.currentTimeMillis();
    }

    /**
     * Nothing before PLAY, unless an Autonomous asked for the stick held in ({@link #holdAtInit()}):
     * then the in position, pulse on. Then one write per loop while the servo is working: the position the
     * request asks for, clamped so Panels cannot overdrive it. A change of request powers the servo
     * and starts the swing; once the swing has had {@link #SETTLE_MS} the pulse is cut if that end
     * asks for it. The position goes out before the pulse is switched back on, so a limp servo
     * never wakes up driving to an old one.
     */
    @Override
    public void update() {
        if (!started) {
            if (holdAtInit) {
                servo.setPosition(unitRange(RETRACTED));
                power(true);
            }
            return;
        }
        long now = System.currentTimeMillis();
        if (waitingToClear && (clearOf(drive.pose(), clearX, clearY, clearIn)
                || turnedPast(drive.pose(), clearHeadingRad, clearTurnRad))) {
            waitingToClear = false;
            askOut(false);
        }
        if (retractAtMs >= 0 && now >= retractAtMs) {
            retractAtMs = -1;
            askOut(false);
        }
        if (out != lastOut) {
            lastOut = out;
            movedAtMs = now;
        }
        boolean wantLimp = shouldGoLimp(now - movedAtMs, SETTLE_MS, out ? LIMP_EXTENDED : LIMP_STOWED);
        if (wantLimp) {
            power(false);
        } else {
            servo.setPosition(unitRange(out ? EXTENDED : RETRACTED));
            power(true);
        }
        if (rollerServo != null) {
            rollerPowerNow = rollerPowerFor(out, rollerPower, rollerReversed);
            rollerServo.setPower(rollerPowerNow);
        }
    }

    /** The pivot holds where it is; the roller stops. */
    @Override
    public void stop() {
        if (rollerServo != null) rollerServo.setPower(0.0);
        rollerPowerNow = 0.0;
    }

    @Override
    public String health() {
        String rollerNote = rollerServo != null ? ", roller servo configured" : "";
        if (pwm == null) {
            return "servo configured" + rollerNote + "; it cannot switch its pulse off, so it holds the stick down";
        }
        return "servo configured" + rollerNote + "; presence unknown (a servo reports nothing back)";
    }

    /** Switches the servo's pulse on or off, if it can, and remembers which. */
    private void power(boolean on) {
        if (pwm == null) {
            limp = false;
            return;
        }
        if (on && limp) {
            pwm.setPwmEnable();
        } else if (!on && !limp) {
            pwm.setPwmDisable();
        }
        limp = !on;
    }

    /**
     * Whether the servo should be limp: the swing has had its settle time and this end asks for it.
     * Pure, so the test can pin it down.
     */
    static boolean shouldGoLimp(long sinceMoveMs, int settleMs, boolean limpWanted) {
        return limpWanted && sinceMoveMs >= settleMs;
    }

    /**
     * The roller's power: {@code power} clamped to [0, 1] while the stick is asked down, flipped
     * with {@code reversed}, and 0 while it is up. Pure, so the test can pin it down.
     */
    public static double rollerPowerFor(boolean stickOut, double power, boolean reversed) {
        double p = stickOut ? unitRange(power) : 0.0;
        if (p == 0.0) return 0.0;
        return reversed ? -p : p;
    }

    /**
     * Whether {@code pose} is at least {@code inches} from (x, y). No pose counts as clear: without
     * one the stick could never come in. Pure, so the test can pin it down.
     */
    static boolean clearOf(Pose pose, double x, double y, double inches) {
        return pose == null || Math.hypot(pose.x() - x, pose.y() - y) >= inches;
    }

    /**
     * Whether {@code pose}'s heading is at least {@code turnRad} from {@code fromRad}, either way, wrapped. NaN for
     * either, or no pose: never (the distance rule still brings the stick in). Pure, so the test can pin it down.
     */
    static boolean turnedPast(Pose pose, double fromRad, double turnRad) {
        if (pose == null || Double.isNaN(fromRad) || Double.isNaN(turnRad)) return false;
        double d = pose.heading() - fromRad;
        d = Math.atan2(Math.sin(d), Math.cos(d));
        return Math.abs(d) >= turnRad;
    }

    /**
     * Clamps a Panels-editable position to [0, 1], and treats NaN as 0. A typo in Panels should
     * leave the stick in, never command the servo past its travel or send NaN.
     */
    public static double unitRange(double value) {
        return value > 0.0 ? Math.min(value, 1.0) : 0.0;
    }
}
