package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.util.Throttle;
import org.firstinspires.ftc.teamcode.util.VoltageCompensation;
import org.firstinspires.ftc.teamcode.util.WheelSpeed;

import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * The feeder: one motor that pushes a held piece into the launcher's wheels. The first rung,
 * written to the wiring spec ({@code feeder} on Expansion Hub motor port 3) before the transfer
 * is designed (#164): run forward, run backward, or idle, from a held button.
 *
 * <p>Same shape as {@link IntakeSubsystem}. What this does not do yet: feed exactly one piece
 * ({@code feedOne()}), know how many pieces it holds, or feed the Auto's {@code LaunchOne} and
 * {@code Empty} cards. Those need the transfer's geometry and a sensor, and come with #164.
 *
 * <p>Whether the feeder may run while the launcher is still spinning up is a TeleOp policy, not a
 * fact about this motor, so it lives in the OpMode; {@link #requestFor} is the pure form of that
 * policy so a test can check it without a gamepad.
 *
 * <h2>The battery</h2>
 *
 * <p>The feeder runs on open-loop power, so its speed follows the battery: on 4 Nov 2026 (20245,
 * 00:48) it fell 2260 → 2120 → 2060 ticks/s across three volleys as the battery's low fell
 * 10.83 → 10.74 → 10.61 V, and the third volley's shots were unevenly spaced and went long.
 * {@link #compensateVoltage} scales the power by {@link #nominalVolts} / battery
 * ({@link VoltageCompensation}), from the reading {@code RobotOpMode} takes once a second, so the
 * feed rate stays the same from a fresh battery to a tired one. It cannot push past full power:
 * at {@code feedPower} 1.0 it only ever slows a fresh battery down, and gives a tired one nothing.
 * To hold the rate down to a battery of V volts, {@code feedPower} must be at most V / nominal:
 * 0.88 for 10.6 V at 12.0 nominal (0.85 at 12.5). Off until a robot run shows it helps
 * ({@code doc/robot-todo.md}, "Launcher tuning").
 */
@Configurable
public class FeederSubsystem implements Subsystem {
    /**
     * Whether the feeder motor's own encoder (a goBILDA 5203's, built in) is plugged into its
     * socket, beside the feeder's motor port on the Expansion Hub. On both robots: 20245's from
     * 4 Dec 2026, 19429's from 5 Dec (mentor). A feeder that stops while feeding is then a stuck
     * feed ({@link #stalled()}, {@code FeedJamClear}) and the match log has the feeder's stall event.
     * Off, {@link #ticksPerSecond()} and {@link #rpm()} read nothing and nothing decides from them.
     * Read every loop.
     */
    public static boolean encoderFitted = true;

    /**
     * With {@link #encoderFitted}: below this speed, ticks/s, a feeder driven at {@link #STALL_MIN_POWER}
     * or more is not turning. It runs at about 2100 to 2260 ticks/s feeding (20245, 4 Nov 2026); a
     * ball going through dips it, never to a standstill. <b>A guess, not measured</b> on a stuck feed.
     */
    public static double stallTicksPerSecond = 150.0;

    /** A power at least this big is "driven" for {@link #stalled()}. */
    static final double STALL_MIN_POWER = 0.2;

    /** What the feeder is being asked to do. */
    public enum State { IDLE, FEED, REVERSE }

    /**
     * Motor power while feeding into the launcher, 0 to 1. 1.0 since 1 Nov 2026, set by the mentor
     * on robot 20245 from launch testing: at 0.5 the balls reached the launcher too slowly and hit
     * the turret walls instead of being taken by the wheels. 19429 is not checked yet.
     */
    public static double feedPower = 1.0;

    /**
     * Motor power while backing a piece out of the launcher (unjam), 0 to 1. 1.0: set by the mentor
     * on robot 20245 from launch testing, 1 Nov 2026.
     */
    public static double reversePower = 1.0;

    /**
     * Motor power, toward the launcher, while the robot is ready to shoot or taking pieces in (the
     * launcher spinning, or the intake taking in) and the feeder has not been asked for anything
     * else, 0 to 1; 0 turns it off. Only the wheels: the feeder's {@link #state()} stays IDLE, so the
     * gate stays BLOCKING and holds the pieces back, and nothing else treats it as a feed. A fire
     * then only has to open the gate, with the wheels already at speed. The mentor's call on robot
     * 20245, 1 Nov 2026: with the intake (#327), and with the launcher, SpinUp included. 1.0, the
     * same as {@link #feedPower}, until a test says otherwise.
     */
    public static double standbyPower = 1.0;

    /**
     * Flips the motor so that positive power feeds toward the launcher. {@code true}: on the
     * launcher bench the default direction ran the feeder backwards (Square reversed, Triangle
     * fed). <b>Not yet checked on a robot:</b> if its feeder runs the wrong way, flip this in Panels.
     */
    public static boolean reversed = true;

    /**
     * Encoder ticks per revolution of the feeder motor's output shaft, for {@link #rpm()}. 384.5:
     * the feeder motors are goBILDA 5203 435 RPM, read off the label at the bench on 24 Oct 2026.
     */
    public static double ticksPerRev = 384.5;

    /**
     * Feeder wheel diameter, inches, for the surface speed. <b>A placeholder from the design, not
     * measured:</b> {@code doc/transfer.md} gives 48 mm gecko wheels. Measure with calipers on the
     * robot and write it here with the robot and date. The wheel is taken to be on the motor's
     * output shaft (ratio 1); check that too.
     */
    public static double wheelDiameterInches = 48.0 / 25.4;

    /**
     * Scale the power by {@link #nominalVolts} / battery (class comment, "The battery"), capped at
     * full power. Off: no robot run has shown it helps yet. Turn it on with {@link #feedPower} below
     * full (0.88 at 12.0 nominal), or it has no headroom on a tired battery.
     */
    public static boolean compensateVoltage = false;

    /** The battery voltage the feeder's powers are meant at, for {@link #compensateVoltage}. NaN, zero or negative: no compensation. */
    public static double nominalVolts = 12.0;

    /**
     * Feed (and stand by) at a speed, {@link #feedTicksPerSecond}, held by the hub's velocity loop,
     * instead of at a power. Needs the feeder's own encoder: it acts only with {@link #encoderFitted}
     * on. A power sets a speed that falls with the battery and dips under every ball; a speed loop
     * holds it, so each ball leaves the feeders at about the same speed, which is what lets one
     * launcher speed suit both POLLEN and NECTAR (the mentor's aim, 4 Dec 2026: at NECTAR's launcher
     * speed POLLEN sails over, and a slower feed should bring POLLEN down more than NECTAR).
     * Reverse (unjam) stays on {@link #reversePower}. With {@link #compensateVoltage} it is the speed
     * loop that holds the speed, so that switch then does nothing here.
     *
     * <p>If the encoder reads nothing for {@link #ENCODER_SILENT_MS} of a feed before it has ever
     * read the feeder turning in this OpMode (a cable not plugged in), the feeder goes back to
     * {@link #feedPower} for the rest of the OpMode and the Robot page and match log say so, rather
     * than driving a motor it cannot see. On for both robots (mentor, 5 Dec 2026; 20245 from 4 Dec).
     */
    public static boolean speedControl = true;

    /**
     * With {@link #speedControl}: the feeder's speed while feeding and standing by, encoder ticks per
     * second (384.5 a turn). Toward the launcher whatever {@link #reversed} says. 2,600 for States
     * (mentor, 6 Dec 2026): 20245's speed sweep on 4-5 Dec counted few shots below about 1,400 and its
     * cleanest volleys at 2,300 to 2,600, a faster feed needed less trim, and at 2,600 the loop held
     * 2,560 to 2,620 across about 70 feeds of 5 Dec (batteries 11.2 to 11.8 V; on a battery sagging
     * under 10 V it fell to about 1,800 to 2,100). At 2,000 a POLLEN stalled short of the flywheels in
     * the launch guide v5's leaves (5 Dec video).
     */
    public static double feedTicksPerSecond = 2600.0;

    /** Speed mode's encoder check: this long driven with the encoder reading under {@link #MOVING_TICKS_PER_SECOND}, ms. */
    static final double ENCODER_SILENT_MS = 500.0;
    /** Faster than this, ticks/s, the encoder has seen the feeder turn. */
    static final double MOVING_TICKS_PER_SECOND = 150.0;

    private final DcMotorEx motor;
    private State state = State.IDLE;
    private BooleanSupplier ready = () -> false;
    private boolean started;
    private boolean standby;
    private double power;
    /** The battery, volts, as {@code RobotOpMode} last passed it in; NaN until then. */
    private double batteryVolts = Double.NaN;
    private double voltageScale = 1.0;
    private double ticksPerSecond;
    private double currentAmps = Double.NaN;
    /** The speed the hub's loop was given in the last {@link #update()}, ticks/s, signed; NaN on power. */
    private double targetTicksPerSecond = Double.NaN;
    /** Whether the motor is in RUN_USING_ENCODER now, so the mode is written only when it changes. */
    private boolean usingEncoder;
    /** The encoder has read the feeder turning since INIT. */
    private boolean encoderSeen;
    /** Speed mode gave up on a silent encoder this OpMode (see {@link #speedControl}). */
    private boolean encoderSilent;
    /** When speed mode first drove with the encoder reading nothing, ns; 0 when it is not doing so. */
    private long silentSinceNs;
    /** Four reads a second, not one a loop: see {@code IntakeSubsystem}'s {@link IntakeSubsystem#CURRENT_READ_MS}. */
    private final Throttle currentRead = new Throttle(IntakeSubsystem.CURRENT_READ_MS, 125);

    /**
     * The battery scale is changed only when it moves by more than this fraction (1%, about 0.1 V),
     * as the launcher's F is ({@code LauncherSubsystem.F_COMPENSATION_STEP}): the power, and so the
     * hub write, then stays put through a battery's tenth-of-a-volt noise.
     */
    static final double SCALE_STEP = 0.01;

    /** Looks the motor up once. A missing motor fails init with the SDK's own message. */
    public FeederSubsystem(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.FEEDER);
    }

    /**
     * Run the wheels at {@link #standbyPower} while {@code ready} says so: the launcher spinning or
     * the intake taking in (the OpMode's requests, set before this updates). Wired once by
     * {@code Robot}; a feeder built alone never does it.
     */
    public void runWhile(BooleanSupplier ready) {
        this.ready = ready;
    }

    /** Whether the last {@link #update()} ran the wheels behind the shut gate (launcher spinning or intake taking in). */
    public boolean standby() {
        return standby;
    }

    /** Ask for pieces toward the launcher. Takes effect in the next {@link #update()}. */
    public void feed() {
        state = State.FEED;
    }

    /** Ask for pieces back out of the launcher, to clear a jam. Takes effect in the next {@link #update()}. */
    public void reverse() {
        state = State.REVERSE;
    }

    /** Ask for the feeder to hold still. Not {@link #stop()}: the subsystem keeps running. */
    public void idle() {
        state = State.IDLE;
    }

    /** What the feeder has been asked to do. The request, not a measurement. */
    public State state() {
        return state;
    }

    /** The battery's latest reading, volts, from {@code RobotOpMode}'s once-a-second read; for {@link #compensateVoltage}. */
    public void batteryVolts(double volts) {
        batteryVolts = volts;
    }

    /** The battery's scale on the power in the last {@link #update()}: 1 unless compensating with a reading. */
    public double voltageScale() {
        return voltageScale;
    }

    /** The motor power written in the last {@link #update()}, signed, battery scale included, for the match log. */
    public double power() {
        return power;
    }

    /** The speed the feeder was held to in the last {@link #update()}, ticks/s, signed; NaN when it ran on power. */
    public double targetTicksPerSecond() {
        return targetTicksPerSecond;
    }

    /** Whether {@link #speedControl} gave up this OpMode because the encoder never read the feeder turning. */
    public boolean speedControlGaveUp() {
        return encoderSilent;
    }

    /** Feeder motor speed from the last {@link #update()}, encoder ticks per second, signed. 0 without an encoder. */
    public double ticksPerSecond() {
        return ticksPerSecond;
    }

    /**
     * The feeder is feeding, driven, and not turning: a ball pinned at it. Always false without its
     * own encoder ({@link #encoderFitted}). As of the last {@link #update()}; the caller times it.
     */
    public boolean stalled() {
        return stalls(encoderFitted, started, state, power, ticksPerSecond, stallTicksPerSecond);
    }

    static boolean stalls(boolean encoderFitted, boolean started, State state, double power,
                          double ticksPerSecond, double stallTicksPerSecond) {
        return encoderFitted && started && state == State.FEED && Math.abs(power) >= STALL_MIN_POWER
                && Math.abs(ticksPerSecond) < stallTicksPerSecond;
    }

    /**
     * Feeder motor current as of its last read, amps; NaN while idle. Read only while running, and
     * four times a second, since current is a separate hub transaction. A rising current with a falling speed is
     * a piece jamming.
     */
    public double currentAmps() {
        return currentAmps;
    }

    /**
     * The feeder wheel's surface speed, inches per second: comparable with the flywheels'
     * ({@code LauncherSubsystem.surfaceInchesPerSecond()}), as ticks per second are not. From
     * {@link #wheelDiameterInches}, a placeholder until measured; NaN if that is unset.
     */
    public double surfaceInchesPerSecond() {
        return WheelSpeed.surfaceInchesPerSecond(ticksPerSecond, ticksPerRev, 1.0, wheelDiameterInches);
    }

    /** {@link #ticksPerSecond()} in output-shaft RPM, or NaN until {@link #ticksPerRev} is set. */
    public double rpm() {
        return IntakeSubsystem.rpm(ticksPerSecond, ticksPerRev);
    }

    /** Start idle, in plain power mode, braking so a held piece stays put. */
    @Override
    public void initialize() {
        state = State.IDLE;
        started = false;
        standby = false;
        usingEncoder = false;
        encoderSeen = false;
        encoderSilent = false;
        silentSinceNs = 0L;
        targetTicksPerSecond = Double.NaN;
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setPower(0.0);
    }

    /** PLAY: from now on the wheels may run with the intake. */
    @Override
    public void start() {
        started = true;
    }

    /**
     * One write per loop, the power the request asks for, clamped so Panels cannot overdrive it;
     * then one read of speed (from the bulk read) and, while running, one of current every
     * {@link IntakeSubsystem#CURRENT_READ_MS}.
     *
     * <p>The write every loop is not a hub round trip every loop: the SDK sends a motor power only
     * when it differs from the one it last sent, and forgets that when a hub resets, so an unchanged
     * power costs nothing and a hub that zeroed the motor is sent it again (20245's logs, 1–4 Nov
     * 2026: the launcher's idle {@code setPower(0)} every loop costs 0.1 ms). So this keeps no cache
     * of its own, which could go stale (CLAUDE.md, "Loop time"); it keeps the power from changing
     * instead ({@link #SCALE_STEP}). This subsystem's {@code /Loop/Subsystem/FeederSubsystemMs} is
     * mostly the Expansion Hub's bulk read, about 3.6 ms, paid by whichever subsystem reads that hub
     * first in a loop, which is this one.
     */
    @Override
    public void update() {
        standby = standsBy(state, started, ready.getAsBoolean(), standbyPower);
        voltageScale = steppedScale(voltageScale,
                VoltageCompensation.scale(compensateVoltage, nominalVolts, batteryVolts), SCALE_STEP);
        boolean speed = holdsSpeed(standby ? State.FEED : state, speedControl, encoderFitted, encoderSilent);
        if (speed) {
            if (!usingEncoder) {
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                usingEncoder = true;
            }
            targetTicksPerSecond = speedFor(feedTicksPerSecond, reversed);
            power = reversed ? -1.0 : 1.0;   // driven toward the launcher: for the stall check and the log
            motor.setVelocity(targetTicksPerSecond);
        } else {
            if (usingEncoder) {
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                usingEncoder = false;
            }
            targetTicksPerSecond = Double.NaN;
            power = VoltageCompensation.power(standby
                    ? powerFor(State.FEED, standbyPower, 0.0, reversed)
                    : powerFor(state, feedPower, reversePower, reversed), voltageScale);
            motor.setPower(power);
        }
        ticksPerSecond = motor.getVelocity();
        if (Math.abs(ticksPerSecond) > MOVING_TICKS_PER_SECOND) encoderSeen = true;
        long now = System.nanoTime();
        if (speed && !encoderSeen) {
            if (silentSinceNs == 0L) silentSinceNs = now;
            else if ((now - silentSinceNs) / 1e6 >= ENCODER_SILENT_MS) encoderSilent = true;
        } else {
            silentSinceNs = 0L;
        }
        if (state == State.IDLE && !standby) {
            currentAmps = Double.NaN;
            currentRead.reset();
        } else if (currentRead.due(System.nanoTime())) {
            currentAmps = motor.getCurrent(CurrentUnit.AMPS);
        }
    }

    /** Cut power. Safe to call whether or not {@link #initialize()} ran. */
    @Override
    public void stop() {
        state = State.IDLE;
        power = 0.0;
        motor.setPower(0.0);
    }

    @Override
    public String health() {
        return "motor configured; presence unknown until it moves";
    }

    @Override
    public void describe(Display display) {
        display.status("Feeder", state == State.IDLE ? Display.Level.OK : Display.Level.WARN,
                state == State.FEED ? String.format(Locale.US, "FEEDING (%.2f)", power)
                        : state == State.REVERSE ? String.format(Locale.US, "REVERSE (%.2f)", power)
                        : standby ? String.format(Locale.US, "standing by, gate shut (%.2f)", power)
                        : "idle");
        if (encoderSilent) {
            display.status("Feeder speed", Display.Level.WARN,
                    "speed control off: its encoder never read the feeder turning; on power " + feedPower);
        } else if (speedControl && encoderFitted) {
            display.line(String.format(Locale.US, "Feeder speed control: %.0f ticks/s%s", feedTicksPerSecond,
                    Double.isNaN(targetTicksPerSecond) ? "" : String.format(Locale.US, " (now %.0f)", ticksPerSecond)));
        } else if (speedControl) {
            display.line("Feeder speed control asked for, but encoderFitted is off: on power");
        }
        double rpm = rpm();
        display.line(String.format(Locale.US, "Feeder %.0f ticks/s%s · surface %s · %s", ticksPerSecond,
                Double.isNaN(rpm) ? "" : String.format(Locale.US, " (%.0f rpm)", rpm),
                LauncherSubsystem.surfaceText(surfaceInchesPerSecond()),
                Double.isNaN(currentAmps) ? "current not read while idle"
                        : String.format(Locale.US, "%.2f A", currentAmps)));
    }

    /**
     * The battery scale to apply: {@code next} when it differs from {@code applied} by more than
     * {@code step} as a fraction ({@link VoltageCompensation#worthApplying}), or when compensation
     * was switched off ({@code next} exactly 1); otherwise {@code applied}, so the power does not
     * wander with battery noise. Pure, so a test can check it.
     */
    static double steppedScale(double applied, double next, double step) {
        return VoltageCompensation.worthApplying(applied, next, step) ? next : applied;
    }

    /**
     * The TeleOp policy for the feeder, as one pure function: reverse wins (clearing a jam is
     * always allowed); then feed if asked, where the launcher being at speed is a condition for
     * <b>starting</b> a feed, not for continuing one. A piece meeting the wheels slows them for a
     * moment, and a gate checked every loop would stop the feeder on that dip, recover, feed again,
     * and pulse. So once feeding ({@code alreadyFeeding}), a held button keeps feeding until it is
     * released. {@code requireAtSpeed} false drops the start condition for a bench.
     */
    public static State requestFor(boolean feedHeld, boolean reverseHeld, boolean launcherAtSpeed,
                                   boolean requireAtSpeed, boolean alreadyFeeding) {
        if (reverseHeld) return State.REVERSE;
        if (feedHeld && (alreadyFeeding || launcherAtSpeed || !requireAtSpeed)) return State.FEED;
        return State.IDLE;
    }

    /**
     * Whether the wheels stand by: after PLAY, with nothing else asked of the feeder, {@code ready}
     * (the launcher spinning or the intake taking in), and {@code standbyPower} above 0 (NaN counts
     * as off). Pure, so a test can check it.
     */
    static boolean standsBy(State state, boolean started, boolean ready, double standbyPower) {
        return started && state == State.IDLE && ready && standbyPower > 0.0;
    }

    /** The fastest speed target taken, ticks/s: about the motor's free speed (435 rpm x 384.5 / 60 = 2,790). */
    static final double MAX_TICKS_PER_SECOND = 2800.0;

    /**
     * Whether the feeder holds a speed rather than a power: feeding (or standing by, which is a feed
     * behind the shut gate), {@link #speedControl} on, its own encoder fitted, and speed mode not given
     * up on a silent encoder. Reverse and idle are always on power. Pure, so a test can check it.
     */
    static boolean holdsSpeed(State drive, boolean speedControl, boolean encoderFitted, boolean gaveUp) {
        return drive == State.FEED && speedControl && encoderFitted && !gaveUp;
    }

    /**
     * The velocity target for a feed, ticks/s: {@code ticksPerSecond} clamped to
     * [0, {@link #MAX_TICKS_PER_SECOND}] (NaN stops it), negated when {@code reversed}, as
     * {@link #powerFor} negates a power. Pure, so a test can check it.
     */
    static double speedFor(double ticksPerSecond, boolean reversed) {
        double v = Double.isNaN(ticksPerSecond) ? 0.0 : Math.max(0.0, Math.min(MAX_TICKS_PER_SECOND, ticksPerSecond));
        return reversed ? -v : v;
    }

    /**
     * The motor power for a request: {@code +feed} for FEED, {@code -reverse} for REVERSE, 0 when
     * idle, each magnitude clamped to [0, 1] and negated when {@code reversed}. Pure, so a test can
     * check it.
     */
    static double powerFor(State state, double feed, double reverse, boolean reversed) {
        double p;
        switch (state) {
            case FEED:
                p = IntakeSubsystem.unitRange(feed);
                break;
            case REVERSE:
                p = -IntakeSubsystem.unitRange(reverse);
                break;
            default:
                p = 0.0;
        }
        return reversed ? -p : p;
    }
}
