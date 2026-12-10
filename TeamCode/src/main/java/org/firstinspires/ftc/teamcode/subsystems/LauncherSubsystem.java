package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.util.Throttle;
import org.firstinspires.ftc.teamcode.util.VoltageCompensation;
import org.firstinspires.ftc.teamcode.util.WheelSpeed;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

/**
 * The launcher: two flywheels, left and right, held at one commanded speed. The first edition,
 * written to the wiring spec ({@code launcher_left} and {@code launcher_right} on Expansion Hub
 * motor ports 1 and 2) before the mechanism was mounted, so the first bench test has code to run.
 *
 * <p>Same shape as {@link IntakeSubsystem}: the OpMode says what it wants ({@link #spinUp()},
 * {@link #spinDown()}), {@link #update()} does it once per loop, and {@link #atSpeed()} is the one
 * fact the feeder and the Autos need from it. Which button does what belongs in the bindings.
 *
 * <h2>How the speed is held</h2>
 *
 * <p>The hub's own velocity loop: each motor runs in {@code RUN_USING_ENCODER} and is given a
 * target in encoder ticks per second with {@code setVelocity}. That is one write per wheel when
 * the target changes, and again every {@link #RESEND_MS}, the two wheels half a period apart (each is a
 * round trip to the Expansion Hub, about 4.3 ms in the match logs,
 * and the SDK does not skip a repeated velocity; the resend recovers a motor a hub has zeroed), and
 * no controller of ours to run.
 *
 * <h2>Tuning the hub's loop</h2>
 *
 * <p>The hub's velocity loop has four gains, P, I, D and F, set with
 * {@code setVelocityPIDFCoefficients}. Match logs of 3 and 4 Nov 2026 (20245) showed what its
 * defaults do with no tuned feedforward: after each ball's dip the wheels overshot to about 1680
 * of 1595 and at-speed stayed false for about 0.7 s, and a spin-up from rest took 0.9 to 2.1 s,
 * slowest on a sagging battery. So the four gains are Panels knobs here ({@link #velocityP},
 * {@link #velocityI}, {@link #velocityD}, {@link #velocityF}), tuned on 20245 on 4 Nov 2026 (after
 * a dip: back at speed in a median 0.22 s, overshoot a median 25, from about 0.7 s and 85). NaN leaves that gain
 * at what the hub had when this OpMode's {@link #initialize()} read it ({@link #hubDefaults()},
 * shown on the Robot page and in the match log's Metadata). The gains go to the hub only when one changes, never every loop: each write is a hub round
 * trip per wheel. Optionally F follows the battery ({@link #compensateF}): F × {@link #nominalVolts}
 * / battery, from the reading {@code RobotOpMode} already takes once a second
 * ({@link #batteryVolts(double)}), written again only when it moves by more than
 * {@link #F_COMPENSATION_STEP}. The procedure is in {@code doc/robot-todo.md}, "Launcher tuning".
 *
 * <p>The setpoint is in ticks per second, not RPM, because ticks per second is what the hardware
 * measures and commands. RPM is shown as well once {@link #ticksPerRev} is read off the motor
 * label; until then it is NaN rather than a guess. The speed-vs-distance table (#80) is written
 * in whatever unit the bench measures and replaces {@link #targetTicksPerSecond} as the source of
 * the setpoint.
 *
 * <h2>Why there is an encoder check</h2>
 *
 * <p>A velocity loop with no encoder feedback drives the motor to full power forever, trying to
 * reach a speed it never sees. The intake's encoder cable was unplugged at its first bench test,
 * so this is not hypothetical. A wheel that is commanded and still reads no speed after
 * {@link #encoderFaultAfterMs} without a break is cut and reported on the Match page, and tried
 * again every {@link #encoderRetryAfterMs} ({@link EncoderWatch}): a reading that dropped out and
 * came back restores the wheel by itself. {@link #spinDown()} clears the fault too.
 *
 * <h2>Shots are counted from the speed dip</h2>
 *
 * <p>A piece meeting the wheels pulls their speed down and the loop pulls it back. That dip is the
 * one thing the launcher can see of a shot without a sensor, so {@link ShotDetector} counts one
 * shot per dip: the wheels had been at speed, their average fell at least
 * {@link #shotDipTicksPerSecond} below their speed just before (not the target: the wheels settle a
 * little apart) while the feed gate was open, both wheels took part, and they came most of the way
 * back within the 45–180 ms a piece's dip takes. Spin-up is not a dip (the wheels were never at
 * speed), a wobble inside the threshold is not a dip, a sag slower than a piece is not a shot, and a
 * big target change starts the detector afresh so a Panels nudge is not a shot. It is still a
 * reading of the wheel speed: about one piece in twenty leaves no dip it can tell from noise
 * (ShotDetector's comment has the Belding numbers).
 *
 * <p>A dip that starts with the gate shut is not a shot: no piece can reach the wheels. The match
 * log of 4 Nov 2026 (20245, 00:02 Basic Drive) is why: 17 of 88 counted shots started with the gate
 * shut and the feeder unloaded (about 1.6 A against 6 A and more for a fed shot), most of them while
 * the intake took in a NECTAR and its speed collapsed from about 2600 to under 600 ticks/s. Both
 * wheels sagged 80–100 ticks/s over about 0.3 s, a load on the robot (most likely the battery under
 * the intake's stall), not a piece; at 207.38 s and 207.91 s the left wheel alone dipped. Only the start is judged: a dip that
 * began with the gate open and recovers after it shuts still counts.
 *
 * <p>Both wheels must dip, because a piece taken by the wheels pulls both down together: in the same
 * log, 31 of the 34 shots deeper than 120 dipped the two wheels within 40 of each other, bottoming
 * in the same sample, and the most uneven still took both past 140. One wheel dipping alone is the
 * wheels wobbling, each on its own hub velocity loop, while the feeder presses a ball against them
 * before they take it (feeder current climbing to 6 A and more): at 134.46 s the left fell to 1520
 * with the right at 1620, then at 134.81–134.98 s the right fell to 1480 with the left at 1580, and
 * each counted as a shot before the real one at 135.52 s, both wheels 280 down. Requiring both
 * wheels drops 25 such gate-open dips in that log and keeps every shot deeper than 120. The
 * recorded depth is still the slower wheel's ({@link #deficit}).
 *
 * <p>The gate is the one {@link #countShotsWhile} names (the robot's {@code FeedGateSubsystem}), or, for
 * a launcher built without one, the feeder feeding. The count and the last dip's depth go to the Robot page, Panels and the match log; a
 * student writes hit or miss next to each row afterwards. That is how #80's speed-vs-distance
 * table gets its rows. It is a measurement, never a gate: nothing here waits for it.
 *
 * <p>Each spin-up and each shot's dip is also timed ({@link LauncherResponse}: rise, overshoot,
 * settle; dip depth, recovery, overshoot after it), for tuning the velocity PIDF from numbers.
 *
 * <p>Nothing here is measured yet. The directions, the starting setpoint and the tolerance are
 * {@code @Configurable} so the bench sets them in Panels; the values that work get written back
 * here with the robot they were checked on.
 *
 * <h2>Backing up for an unjam</h2>
 *
 * <p>Two balls can meet at the wheels and sit on top of them (20245, 1 Nov 2026); the only way out
 * was to turn the launcher off so they dropped, then reverse the feeder. So while the feeder
 * reverses, the wheels run backwards at {@link #reverseTicksPerSecond}, gently, and push the balls
 * back down onto the reversing feeder. The launcher follows the feeder's request every
 * {@link #update()}, as the intake and the prefeed do ({@link #reverseFor}): an explicit state,
 * not a negative target, which {@link #commandFor} still refuses. What the OpMode asked for is
 * untouched, so on release a spinning launcher spins back up to its launch speed and an idle one
 * stays idle; at-speed and the shot detector sit out the reverse. Only after PLAY.
 */
@Configurable
public class LauncherSubsystem implements Subsystem {

    /** What the launcher is being asked to do. */
    public enum State { IDLE, SPINNING }

    /**
     * How the two flywheel motors are wired. {@link #TWO_MOTORS} is the robot: each motor on its own
     * port with its own encoder, so each wheel has its own speed loop and its own trim.
     * {@link #Y_CABLED} is the bench rig: both motors on one port through a Y cable, so software sees
     * one motor with one encoder, both wheels get the same signal, and the trims do nothing. The
     * wheels turning opposite ways then comes from how the motors are mounted and wired, not code.
     */
    public enum Layout { TWO_MOTORS, Y_CABLED }

    /**
     * The speed both wheels are asked to hold while spinning, encoder ticks per second: the
     * default for the TeleOp and the Bench: Launcher, adjustable live in Panels (and by the bench's
     * D-pad and the TeleOp's trim). <b>A starting point, not a measured value.</b> A goBILDA 5203
     * counts 28 ticks per motor revolution, so a 6000 RPM bare motor tops out near 2800; 1525 is
     * where POLLEN and NECTAR both shoot. The value each leaves cleanly at is the first row of
     * #80's table. 1595 since 1 Nov 2026, the mentor's pick on 20245 (locked turret, POLLEN only),
     * from R Simple at the red right start: 1575 landed a little short (3 and 2 of 4), 1625 was
     * too much (1 of 4); the logs showed every ball leaving at the full target either way.
     */
    public static double targetTicksPerSecond = 1595.0;

    /**
     * Added to {@link #targetTicksPerSecond} for the left wheel only, ticks per second. Zero means
     * both wheels run the same speed. A bench sets it to run the wheels apart (to find whether the
     * pinch wants spin, or to match two motors that differ); a measured value gets written back.
     */
    public static double leftTrimTicksPerSecond = 0.0;

    /** As {@link #leftTrimTicksPerSecond}, for the right wheel. */
    public static double rightTrimTicksPerSecond = 0.0;

    /**
     * The NECTAR boost, ticks per second: added to the launch speed for a shot a person or an Auto knows is NECTAR,
     * and for nothing else. Two things read it: an Auto's {@code LaunchOneAimed} (the human player's NECTAR, fired
     * one at a time: {@code LaunchCards}), and the TeleOp while the operator holds the NECTAR boost button
     * ({@code Action.NECTAR_BOOST}). No sensor chooses it: the lane tracker labels a real NECTAR at the gate
     * correctly only about half the time. <b>0 is off</b>: every launch is at the speed it had before this number,
     * and the button does nothing. NaN or below 0 counts as 0, and it is capped at {@link #MAX_NECTAR_BOOST_TPS}
     * ({@link #nectarBoost()}). The subsystem itself never adds it: a caller asks for the boosted speed with
     * {@link #spinUp(double)}, so {@link #atSpeed()} is about the boosted speed.
     *
     * <p><b>55 is the mentor's starting value (4 Dec 2026), from shooting, not yet a measured optimum.</b> On
     * 20245 on 3 Dec 2026 (the new fixed-wheel launcher and transfer, hood C; Brady's shooting, the mentor's
     * summary, as operator trim over the table): POLLEN always went in at +30 to +40, both pieces mostly at +40
     * to +80, and at +80 to +100 NECTAR basically always went in and POLLEN basically always missed. 20245's
     * robot offset is +35 ({@code RobotDifferences}, the middle of POLLEN's band), so 55 puts its NECTAR at the
     * table plus 90, the middle of NECTAR's band. 19429 has no measurement of its own yet: it shares this
     * number over an offset of 0. An earlier estimate of about 110, from how much further a NECTAR pulls the
     * wheels down than a POLLEN (20245's TeleOp logs of 3 Dec 2026: about 204 against 95 ticks/s), overstated
     * the gap. The checks that confirm the number are in {@code doc/robot-todo.md}.
     *
     * <p>A boost no bigger than {@link #toleranceTicksPerSecond} would not make {@link #spinUp(double)} start
     * "at speed" over, so a caller that puts the boost on or takes it off also calls {@link #rearmAtSpeed()}.
     */
    // Hood K, both robots (mentor, 7 Dec 2026): +100 where the rows give none, as 20245 ran it on K; 19429 starts here.
    public static double nectarBoostTicksPerSecond = 100.0;

    /**
     * The most {@link #nectarBoostTicksPerSecond} may add, ticks per second: a guard against a Panels typo (1100
     * for 110), not a measured limit. About twice the NECTAR's whole dip.
     */
    public static final double MAX_NECTAR_BOOST_TPS = 400.0;

    /**
     * {@link #nectarBoostTicksPerSecond} as its callers use it: 0 for NaN or below 0, never above
     * {@link #MAX_NECTAR_BOOST_TPS}. Pure.
     */
    public static double nectarBoost() {
        double boost = nectarBoostTicksPerSecond;
        if (!(boost > 0.0)) return 0.0;
        return Math.min(boost, MAX_NECTAR_BOOST_TPS);
    }

    /**
     * The automatic NECTAR boost, ticks per second: added to the TeleOp's launch speed while the lane tracker holds our
     * own NECTAR in any slot ({@code LaneTracker.holdsOwnNectar}), decided before a feed and kept through it, so one
     * volley has one speed. A volley with NECTAR and POLLEN goes all at this speed. The operator's held boost
     * ({@link #nectarBoost()}) wins when it is bigger; the two never add. <b>0 is off</b> (the default): try it on the
     * bench before a robot's {@code RobotDifferences} line keeps it (mentor, 7 Dec 2026: "automate as much as we can";
     * tonight's 20245 logs never called a POLLEN a NECTAR, while a real NECTAR is labelled only about half the time,
     * which is the safe way to be wrong). NaN or below 0 counts as 0, capped at {@link #MAX_NECTAR_BOOST_TPS}.
     * Above 0 it is the switch, and the boost itself comes from the range rows below
     * ({@link #nectarInLaneBoost(double)}); this number is used only where they give none.
     */
    // On for both robots from 7 Dec 2026 (mentor): 20245's night of PPNP on K showed it working; 19429 takes it with K.
    public static double nectarInLaneBoostTicksPerSecond = 100.0;

    /**
     * The automatic boost comes off for the rest of a TeleOp feed once the lane's last NECTAR has left, so the POLLEN
     * behind it (PNPP's last two) go at the plain speed ({@code opmodes/NectarBoostDrop}; mentor, 9 Dec 2026). The lane
     * tracker says how many of our NECTAR it holds as the feed starts, not where they are; each NECTAR leaving is a dip
     * of {@link #nectarDipTicksPerSecond} or more, and after as many as the tracker counted the launch speed drops, to
     * which the wheels only have to recover, since the NECTAR has pulled them further down than the boost. A deep dip
     * after the drop (a NECTAR the tracker did not count) puts the boost back for the rest of the feed, as does a piece
     * coming in during it. Replayed over 20245's 34 NECTAR volleys of 8 Dec 2026: right in 25, the boost left on as
     * today in 7, dropped a NECTAR early in 2, and 22 of 62 POLLEN at the plain speed. <b>Off (the shared value)</b>:
     * the whole volley at the boost, and the match log says where it would have dropped; a robot's
     * {@code RobotDifferences} line turns it on once a PNPP bench shows the POLLEN it saves go in
     * ({@code doc/robot-todo.md}). The operator's held boost is never dropped.
     */
    public static boolean nectarBoostDropsAfterLast = false;

    /**
     * A NECTAR's dip: the wheels' average at least this far under the target in force, ticks per second. 20245, hood
     * K, 8 Dec 2026 (13 logs, 55 volleys): a NECTAR pulled the average 146 to 260 under, a POLLEN 40 to 110, with
     * five dips of 116 to 139 between that could be either. NaN or 0: no dip is a NECTAR's, and
     * {@link #nectarBoostDropsAfterLast} never drops.
     */
    public static double nectarDipTicksPerSecond = 140.0;

    /** {@link #nectarInLaneBoostTicksPerSecond}, guarded as {@link #nectarBoost()} is. Pure. */
    public static double nectarInLaneBoost() {
        double boost = nectarInLaneBoostTicksPerSecond;
        if (!(boost > 0.0)) return 0.0;
        return Math.min(boost, MAX_NECTAR_BOOST_TPS);
    }

    /*
     * The automatic boost by range: rows of (range from the turret axis, boost), read as the speed table's rows are
     * (straight lines between rows, the end rows held past the ends). A NECTAR on hood K needs more over POLLEN's
     * speed close in than far out (LAUNCHING DATA, 20245, 6 Dec 2026: at 40 in POLLEN scored 32 of 32 at about
     * 1560 and NECTAR fell short twice in 7 at 1645, so over +85; at 53 in POLLEN 36 of 36 at about 1600 and
     * NECTAR in at about 1640, +40; R-Solo's lone NECTAR at about 45 in needed +100; in the 62 in corner one speed
     * scored both). Shared, no row (NaN boosts: the flat number everywhere); a robot's measured boosts are its RobotDifferences line,
     * refit from PPNP volleys at each range (doc/robot-todo.md).
     * A row's boost must be above 0; NaN on either number: no row.
     */
    /** Boost row 1: range from the turret axis, inches. */
    public static double nectarBoostRow1RangeIn = 40.0;
    /** Boost row 1: the automatic boost there, ticks per second. */
    public static double nectarBoostRow1TicksPerSecond = 80.0;
    /** As row 1. */
    public static double nectarBoostRow2RangeIn = 45.0;
    /** As row 1. */
    public static double nectarBoostRow2TicksPerSecond = 70.0;
    /** As row 1. */
    public static double nectarBoostRow3RangeIn = 53.0;
    /** As row 1. */
    public static double nectarBoostRow3TicksPerSecond = 50.0;
    /** As row 1. */
    public static double nectarBoostRow4RangeIn = 60.0;
    /** As row 1. */
    public static double nectarBoostRow4TicksPerSecond = 20.0;
    /** As row 1. Any order: the rows are read by range. */
    public static double nectarBoostRow5RangeIn = 35.0;
    /** As row 1. */
    public static double nectarBoostRow5TicksPerSecond = 100.0;

    /** The boost rows copied out of the fields, so a lookup allocates nothing. Loop thread only. */
    private static final double[] BOOST_RANGES = new double[5];
    private static final double[] BOOSTS = new double[5];

    /**
     * The automatic NECTAR boost at {@code rangeIn}, ticks per second: 0 while {@link #nectarInLaneBoost()} is 0
     * (that number is the on switch); else the boost rows' answer for the range, held at the end rows, capped at
     * {@link #MAX_NECTAR_BOOST_TPS}; and {@link #nectarInLaneBoost()} itself where the rows give none (no range, no
     * usable row, or a range further than {@link LaunchSpeedTable#trustBeyondIn} past them). Pure.
     */
    public static double nectarInLaneBoost(double rangeIn) {
        return byRange(rangeIn, nectarInLaneBoost());
    }

    /**
     * The operator's held NECTAR boost at {@code rangeIn}, ticks per second: the same as the automatic one would be
     * there (mentor, 7 Dec 2026: the button acts as a NECTAR in the lane, so holding it on a volley the tracker
     * already boosts changes nothing), the boost rows' answer, with {@link #nectarBoost()} where they give none.
     * 0 while {@link #nectarBoost()} is 0 (the button does nothing). An Auto's {@code LaunchOneAimed} takes the same by its
     * range. Pure.
     */
    public static double nectarBoost(double rangeIn) {
        return byRange(rangeIn, nectarBoost());
    }

    /**
     * The side-aim boost, ticks per second: added to whatever speed the wheels are asked to hold while the turret's
     * aimed angle (the angle it is holding, {@code TurretSubsystem.targetDegrees()}, counted from the robot's forward)
     * is more than {@link #sideAimAboveDeg} either side of forward. Every launch speed gets it, the TeleOp's and the
     * Auto's, the NECTAR boost on top. <b>0 is off</b>, the shared value; a robot that shoots short to the side gets a
     * {@code RobotDifferences} line (19429's, 10 Dec 2026). Read every loop, so a Panels edit applies at once. NaN or
     * below 0 counts as 0, capped at {@link #MAX_NECTAR_BOOST_TPS} ({@link #sideAimBoost(double)}).
     */
    public static double sideAimBoostTicksPerSecond = 0.0;

    /** How far either side of forward the turret's aim must be, degrees, before {@link #sideAimBoostTicksPerSecond} applies. */
    public static double sideAimAboveDeg = 40.0;

    /**
     * {@link #sideAimBoostTicksPerSecond} for a turret aimed {@code aimDeg} from forward (wrapped to ±180): the boost
     * when strictly more than {@link #sideAimAboveDeg} either side, else 0. 0 for a NaN aim (not holding) or a NaN
     * threshold. Pure.
     */
    public static double sideAimBoost(double aimDeg) {
        double boost = sideAimBoostTicksPerSecond;
        if (!(boost > 0.0) || Double.isNaN(aimDeg) || Double.isInfinite(aimDeg) || Double.isNaN(sideAimAboveDeg)) {
            return 0.0;
        }
        double wrapped = ((aimDeg % 360.0) + 540.0) % 360.0 - 180.0;
        if (!(Math.abs(wrapped) > sideAimAboveDeg)) return 0.0;
        return Math.min(boost, MAX_NECTAR_BOOST_TPS);
    }

    /** The boost rows' answer at {@code rangeIn}, or {@code flat} where they give none; 0 while {@code flat} is. */
    private static double byRange(double rangeIn, double flat) {
        if (!(flat > 0.0)) return 0.0;
        rangeIn = LaunchSpeedTable.capped(rangeIn);
        BOOST_RANGES[0] = nectarBoostRow1RangeIn;
        BOOSTS[0] = nectarBoostRow1TicksPerSecond;
        BOOST_RANGES[1] = nectarBoostRow2RangeIn;
        BOOSTS[1] = nectarBoostRow2TicksPerSecond;
        BOOST_RANGES[2] = nectarBoostRow3RangeIn;
        BOOSTS[2] = nectarBoostRow3TicksPerSecond;
        BOOST_RANGES[3] = nectarBoostRow4RangeIn;
        BOOSTS[3] = nectarBoostRow4TicksPerSecond;
        BOOST_RANGES[4] = nectarBoostRow5RangeIn;
        BOOSTS[4] = nectarBoostRow5TicksPerSecond;
        if (!boostRangeTrusted(rangeIn)) return flat;
        double boost = LaunchSpeedTable.interpolate(BOOST_RANGES, BOOSTS, rangeIn, 0.0);
        if (!(boost > 0.0)) return flat;
        return Math.min(boost, MAX_NECTAR_BOOST_TPS);
    }

    /**
     * Whether the boost rows answer for {@code rangeIn} (already capped): within {@link LaunchSpeedTable#trustBeyondIn}
     * of the first and last rows, except that with a range cap ({@link LaunchSpeedTable#capRangeIn}) every range past
     * the last row is answered by it, held: the cap has already dealt with a far bad pose, and rows that end short of
     * the cap (20245's, which stop at 45 in) hold their last boost out to it. NaN range or no row: false.
     */
    private static boolean boostRangeTrusted(double rangeIn) {
        if (Double.isNaN(rangeIn)) return false;
        double lo = Double.NaN;
        double hi = Double.NaN;
        for (int i = 0; i < BOOST_RANGES.length; i++) {
            if (!LaunchSpeedTable.usable(BOOST_RANGES[i], BOOSTS[i])) continue;
            if (Double.isNaN(lo) || BOOST_RANGES[i] < lo) lo = BOOST_RANGES[i];
            if (Double.isNaN(hi) || BOOST_RANGES[i] > hi) hi = BOOST_RANGES[i];
        }
        if (Double.isNaN(lo)) return false;
        double beyond = LaunchSpeedTable.trustBeyondIn;
        if (!(beyond >= 0.0) || Double.isInfinite(beyond)) beyond = 0.0;
        if (rangeIn < lo - beyond) return false;
        return !Double.isNaN(LaunchSpeedTable.capRangeIn) || rangeIn <= hi + beyond;
    }

    /** How close each wheel must be to its own target, ticks per second, to count as at speed. */
    public static double toleranceTicksPerSecond = 60.0;

    /** How long both wheels must stay within tolerance before {@link #atSpeed()} says so, ms. */
    public static double atSpeedHoldMs = 150.0;

    /**
     * How far the two wheels' average must fall below its level (its speed just before:
     * {@link ShotDetector}) for the dip to count as a shot, ticks per second. 55, from the Belding
     * Qualifier's logs (7 Nov 2026): POLLEN dips the average 60–100 (NECTAR deeper), and with the
     * detector's duration window 55 keeps the gate-shut noise at the old rule's rate while finding
     * 59 of 64 preloaded pieces. Before 8 Nov it was 60 on each wheel separately, which missed
     * shallow dips on the 20 ticks/s velocity step (47 of those 64). Earlier history: 150, a
     * starting guess, counted nothing; 70 below target missed shots on 4 Nov.
     */
    public static double shotDipTicksPerSecond = 55.0;

    /**
     * Flips the left wheel so that a positive command throws a piece out. Checked on robot 20245 on
     * 1 Nov 2026 with the Full Path Bench: the left wheel (the robot's left, seen from behind) needs
     * flipping and the right does not, as expected for two mirror-image modules. The speed readout
     * is an absolute value, so it cannot show a wheel spinning backwards: check by eye. 19429 is
     * not checked yet.
     */
    public static boolean leftReversed = true;

    /** As {@link #leftReversed}, for the right wheel: not flipped, checked on 20245 on 1 Nov 2026. */
    public static boolean rightReversed = false;

    /**
     * Speed both wheels run backwards while the feeder reverses (an unjam), ticks per second, to
     * drive a ball sitting on top of the wheels back down onto the reversing feeder. 300, about a
     * fifth of the launch speed: the mentor's call on 1 Nov 2026 once the robot went POLLEN only.
     * 1500 had been set that afternoon to clear NECTAR, but the match logs showed its cost: the
     * wheels took about a second to swing from -1500 back to launch speed, and a fire straight
     * after an unjam went out at 820 ticks/s. The hub's velocity loop holds it, so it is the same
     * on a fresh or a tired battery. 0 turns the reverse off.
     */
    public static double reverseTicksPerSecond = 300.0;

    /**
     * Encoder ticks per revolution of each flywheel <b>motor</b>, for the RPM display. 28: the
     * motors are believed to be goBILDA 5203 6000 RPM (1:1) at the bench on 24 Oct 2026; confirm on
     * the label. The encoder is on the motor, so the RPM shown is motor RPM; the wheel turns at that
     * times the module's belt ratio, which is a CAD number not written here yet.
     */
    public static double ticksPerRev = 28.0;

    /**
     * Flywheel revolutions per motor revolution (the module's belt), for the surface speed. NaN
     * until measured (count teeth, or mark the wheel and turn the motor by hand): the surface speed
     * shows as unknown rather than a guess.
     */
    public static double beltRatio = Double.NaN;

    /** Flywheel diameter, inches, for the surface speed. NaN until measured with calipers on the robot. */
    public static double wheelDiameterInches = Double.NaN;

    /**
     * A wheel commanded for this long without a break that still reads below
     * {@link #encoderSilentTicksPerSecond} is treated as having no encoder and is cut. Long enough
     * for a real spin-up to show movement.
     */
    public static double encoderFaultAfterMs = 500.0;

    /**
     * A cut wheel is commanded again this long after the cut, and restored if it then reads speed
     * ({@link EncoderWatch}). At Belding a cut wheel stayed off until the launcher was next spun
     * down: 29 s and 23 s with nothing launched (#496). 2 s is a starting point, <b>not
     * measured</b>. 0, negative or NaN never retries: cut until {@link #spinDown()}.
     */
    public static double encoderRetryAfterMs = 2000.0;

    /** Below this measured speed, a commanded wheel is "not moving" for the encoder check. */
    public static double encoderSilentTicksPerSecond = 20.0;

    /**
     * The hub velocity loop's proportional gain for both wheels: 40, tuned on 20245 on 4 Nov 2026
     * at about 11.8 V with Bench: Launch Test's step test and about 90 real shots (P 20 left the
     * left wheel 40 ticks/s high after a spin-up; 90 overshot 85–125 from rest). NaN: the hub's
     * own, as read at init ({@link #hubDefaults()}; P 10 I 3 D 0 F 0 on 20245). A negative,
     * infinite or absurd value (above {@link #MAX_GAIN}) counts as NaN, so a Panels typo leaves the
     * hub's gain in place.
     */
    public static double velocityP = 40.0;

    /**
     * As {@link #velocityP}, the integral gain: 0.2, 20245, 4 Nov 2026. The two wheels need about
     * 10% different power for the same speed (at F alone the right ran ~150 ticks/s under the
     * left), and I is what closes each wheel's own offset. 0.3 matched them a little better and
     * 0.5 slowed the spin-up to ~1 s; keep it small: it is what winds up into overshoot.
     */
    public static double velocityI = 0.2;

    /** As {@link #velocityP}, the derivative gain: 0 (0.01 changed nothing, 4 Nov 2026). */
    public static double velocityD = 0.0;

    /**
     * As {@link #velocityP}, the feedforward gain: the hub's power per tick per second of target,
     * scaled so that 32767 is full power. 14.65, 20245, 4 Nov 2026, at about 11.8 V: with P, I and
     * D at 0 it held the left wheel near 1560 and the right near 1400 at F 14, so F sits between
     * the two wheels and P and I take up the rest.
     */
    public static double velocityF = 14.65;

    /**
     * Scale F by the battery: F × {@link #nominalVolts} / battery, so the feedforward pushes as hard
     * on a tired battery as on the one it was tuned on. Off until a robot run shows it helps.
     * Applies to F as it stands, set here or the hub's own.
     */
    // On since 5 Nov 2026: on a 12.9-13.4 V battery the wheels ran 20-40 ticks/s over target with F
    // tuned at 11.8 V (R-Solo logs, 4 Nov), sending shots long and hiding their dips from the shot count.
    public static boolean compensateF = true;

    /** The battery voltage F is tuned at, volts, for {@link #compensateF}. NaN, zero or negative: no compensation. */
    public static double nominalVolts = 11.8;

    /** Above this a gain from Panels is treated as a typo and the hub's own is kept. */
    static final double MAX_GAIN = 1000.0;

    /** A compensated F is written again only when its scale moves by more than this fraction (1%, about 0.1 V). */
    static final double F_COMPENSATION_STEP = 0.01;

    private final Layout layout;
    private final DcMotorEx left;
    /** The right wheel's motor, or null when {@link Layout#Y_CABLED}: the left motor object drives both. */
    private final DcMotorEx right;

    private State state = State.IDLE;
    private final FeederSubsystem feeder;
    /** PLAY has happened: the wheels may run backwards for an unjam. */
    private boolean started;
    /** The wheels are running backwards for an unjam, as of the last update. */
    private boolean reversing;
    /** A speed this OpMode asked for with {@link #spinUp(double)}, ticks per second; NaN for {@link #targetTicksPerSecond}. */
    private double heldTicksPerSecond = Double.NaN;
    private double leftTicksPerSecond;
    private double rightTicksPerSecond;
    private double leftCurrentAmps = Double.NaN;
    private double rightCurrentAmps = Double.NaN;
    private long spinUpStartedNs = -1;
    private final EncoderWatch leftWatch = new EncoderWatch();
    private final EncoderWatch rightWatch = new EncoderWatch();
    private final AtSpeedTimer readiness = new AtSpeedTimer();
    private boolean atSpeed;
    private final SpinUpForecast leftForecast = new SpinUpForecast();
    private final SpinUpForecast rightForecast = new SpinUpForecast();
    /** {@link #secondsToSpeed()}, as the last {@link #update()} worked it out. */
    private double secondsToSpeed = Double.POSITIVE_INFINITY;
    private final ShotDetector shots = new ShotDetector();
    /** The throat beam that counts launches ({@link #countLaunchesBy}); null: the dip count does. */
    private BeamBreak throatBeam;
    /** Whether the feed gate is open, so a dip may be a shot ({@link #countShotsWhile}). */
    private BooleanSupplier gateOpen;
    /** The turret's aimed angle from forward, degrees, NaN when not aiming ({@link #boostSideAimsBy}); null: no side-aim boost. */
    private DoubleSupplier turretAim;
    /** {@link #sideAimBoost(double)} as the latest {@link #update()} found it, ticks per second. */
    private double sideAimBoostTps;
    private final LauncherResponse response = new LauncherResponse();
    /** The last update ran the SPINNING branch (not idle, not reversing): a new one starts a spin-up measurement. */
    private boolean measuring;
    private double lastLeftTarget = Double.NaN;
    private double lastRightTarget = Double.NaN;
    /** The velocity last sent to each wheel; NaN when none is standing, so the next one goes. */
    private double leftSent = Double.NaN;
    private double rightSent = Double.NaN;
    /** An unchanged velocity is sent again this often, ms. */
    static final double RESEND_MS = 250;
    /**
     * Each wheel's resend has its own throttle, the right half a period after the left, so the two
     * Expansion Hub writes (about 4.3 ms each) land in different loops. One throttle for both put
     * 8.6 ms into a single loop every 250 ms: at Fruitport (21 Nov 2026) the launcher was the largest
     * part of more loops over 50 ms than anything else, on both robots.
     */
    private final Throttle leftResend = new Throttle(RESEND_MS, 0);
    private final Throttle rightResend = new Throttle(RESEND_MS, RESEND_MS / 2);
    /**
     * Current is not in the bulk read: each wheel's is read every
     * {@link IntakeSubsystem#CURRENT_READ_MS}, at its own offset, so the two reads (2–4 ms each)
     * never land in the same loop.
     */
    private final Throttle leftCurrentRead = new Throttle(IntakeSubsystem.CURRENT_READ_MS, 62);
    private final Throttle rightCurrentRead = new Throttle(IntakeSubsystem.CURRENT_READ_MS, 187);

    /** Each wheel's velocity PIDF as read at init; null when the hub did not answer with one. */
    private PIDFCoefficients leftDefaults;
    private PIDFCoefficients rightDefaults;
    /** The Panels gains and switch last acted on, so a write happens only when one changes. NaN-aware. */
    private double seenP = Double.NaN;
    private double seenI = Double.NaN;
    private double seenD = Double.NaN;
    private double seenF = Double.NaN;
    private boolean seenCompensate;
    private double seenNominal = Double.NaN;
    /** The battery, volts, as {@code RobotOpMode} last passed it in; NaN until then. */
    private double batteryVolts = Double.NaN;
    /** The scale on F in force (1 when not compensating). */
    private double fScale = 1.0;
    /** The battery's scale on F is looked at once a second at most. */
    private final Throttle fScaleCheck = new Throttle(1000, 0);
    /** The left wheel's gains as last written (the right's differ only if its defaults do); NaN before the first write. */
    private double appliedP = Double.NaN;
    private double appliedI = Double.NaN;
    private double appliedD = Double.NaN;
    private double appliedF = Double.NaN;
    private int pidfWrites;

    /**
     * The robot's launcher: looks both motors up once. A missing motor fails init with the SDK's own message.
     *
     * @param feeder read for its request: the wheels back up while it reverses
     */
    public LauncherSubsystem(HardwareMap hardwareMap, FeederSubsystem feeder) {
        layout = Layout.TWO_MOTORS;
        left = hardwareMap.get(DcMotorEx.class, DeviceNames.LAUNCHER_LEFT);
        right = hardwareMap.get(DcMotorEx.class, DeviceNames.LAUNCHER_RIGHT);
        this.feeder = feeder;
        gateOpen = this::feederFeeding;
    }

    private LauncherSubsystem(DcMotorEx pair, FeederSubsystem feeder) {
        layout = Layout.Y_CABLED;
        left = pair;
        right = null;
        this.feeder = feeder;
        gateOpen = this::feederFeeding;
    }

    private boolean feederFeeding() {
        return feeder.state() == FeederSubsystem.State.FEED;
    }

    /**
     * Count a speed dip as a shot only if it starts while {@code gateOpen} says the feed gate is open
     * (class comment). Wired once by {@code Robot} to its feed gate, so a bench holding the gate open
     * counts too; until then, and on a launcher built without a gate, it is the feeder feeding.
     */
    public void countShotsWhile(BooleanSupplier gateOpen) {
        this.gateOpen = gateOpen;
    }

    /**
     * Add {@link #sideAimBoostTicksPerSecond} while {@code aimDeg} (the turret's aimed angle from the robot's forward,
     * NaN when it aims nowhere) is past {@link #sideAimAboveDeg}. Wired once by {@code Robot} to the turret.
     */
    public void boostSideAimsBy(DoubleSupplier aimDeg) {
        this.turretAim = aimDeg;
    }

    /** The side-aim boost in force, ticks per second (0 when the aim is within {@link #sideAimAboveDeg}), for the log. */
    public double sideAimBoostTicksPerSecond() {
        return sideAimBoostTps;
    }

    /**
     * The bench rig's launcher: both motors on one port through a Y cable, one device named
     * {@link DeviceNames#LAUNCHER}. An explicit decision, not a missing device being tolerated.
     */
    public static LauncherSubsystem yCabled(HardwareMap hardwareMap, FeederSubsystem feeder) {
        return new LauncherSubsystem(hardwareMap.get(DcMotorEx.class, DeviceNames.LAUNCHER), feeder);
    }

    /** How the motors are wired; see {@link Layout}. */
    public Layout layout() {
        return layout;
    }

    /** Ask both wheels to hold {@link #targetTicksPerSecond}. Takes effect in the next {@link #update()}. */
    public void spinUp() {
        double before = target();
        heldTicksPerSecond = Double.NaN;
        beginSpinning(before);
    }

    /**
     * Ask both wheels to hold a given speed, ticks per second: a trimmed launch speed or an idle
     * speed. For this OpMode only: {@link #targetTicksPerSecond}, the configured speed, is left as
     * it is, since a static changed here would outlive the OpMode and every run would start from
     * the last one's trim. {@link #spinUp()} goes back to the configured speed.
     */
    public void spinUp(double ticksPerSecond) {
        double before = target();
        heldTicksPerSecond = ticksPerSecond;
        beginSpinning(before);
    }

    /**
     * As {@link #spinUp(double)}, for a launch speed lowered while a piece is in the wheels (the NECTAR boost taken
     * off as the lane's last NECTAR leaves, {@link #nectarBoostDropsAfterLast}): the shot detector keeps its level,
     * moved by the change, so the dip in progress is still counted and the next ball's dip is seen. A plain
     * {@link #spinUp(double)} that far off starts the detector afresh, which would lose both.
     */
    public void retargetThroughDip(double ticksPerSecond) {
        shots.keepLevelThroughNextRetarget();
        spinUp(ticksPerSecond);
    }

    /**
     * How far the wheels' average is under the common target, ticks per second (negative: over it), from the last
     * {@link #update()}. A NECTAR's dip is {@link #nectarDipTicksPerSecond} of it or more.
     */
    public double averageDeficitTicksPerSecond() {
        double average = right == null ? leftTicksPerSecond : 0.5 * (leftTicksPerSecond + rightTicksPerSecond);
        return target() - average;
    }

    /**
     * {@code before}: the target until this call. Already spinning, a target that moves by more
     * than {@link #toleranceTicksPerSecond} (an idle speed up to the launch speed) is not at speed
     * from this moment, not from the next {@link #update()}: otherwise a FIRE that spins up from
     * the idle speed reads the idle speed's "at speed" in the same loop and feeds at the idle speed
     * (TeleOp's idle of 1000, 13 Nov 2026). A small retarget (a trim, the speed table) keeps it.
     */
    private void beginSpinning(double before) {
        if (state != State.SPINNING) {
            spinUpStartedNs = System.nanoTime();
            leftWatch.restart(spinUpStartedNs);
            rightWatch.restart(spinUpStartedNs);
            readiness.reset();
            shots.reset();
        } else if (!(Math.abs(target() - before) <= toleranceTicksPerSecond)) {
            readiness.reset();
            atSpeed = false;
            secondsToSpeed = Double.POSITIVE_INFINITY;
        }
        state = State.SPINNING;
    }

    /**
     * Start "at speed" over at the target in force: {@link #atSpeed()} is false until both wheels have again held
     * it for {@link #atSpeedHoldMs}. For a retarget too small for {@link #spinUp(double)} to do it (within
     * {@link #toleranceTicksPerSecond}) that must still be waited for: the NECTAR boost going on or off. Nothing
     * unless spinning.
     */
    public void rearmAtSpeed() {
        if (state != State.SPINNING) return;
        readiness.reset();
        atSpeed = false;
        secondsToSpeed = Double.POSITIVE_INFINITY;
    }

    /** Let both wheels coast to a stop. Not {@link #stop()}: the subsystem keeps running. Clears any encoder fault. */
    public void spinDown() {
        state = State.IDLE;
        spinUpStartedNs = -1;
        leftWatch.restart(-1);
        rightWatch.restart(-1);
        readiness.reset();
        shots.reset();
        atSpeed = false;
        secondsToSpeed = Double.POSITIVE_INFINITY;
        response.cancel();
        measuring = false;
    }

    /** What the launcher has been asked to do. The request, not a measurement. */
    public State state() {
        return state;
    }

    /** True while spinning has been asked for, whether or not the wheels are there yet. */
    public boolean isSpinning() {
        return state == State.SPINNING;
    }

    /** True while the wheels run backwards for an unjam (the feeder is reversing). For the match log. */
    public boolean reversing() {
        return reversing;
    }

    /**
     * Both wheels have held the target within {@link #toleranceTicksPerSecond} for
     * {@link #atSpeedHoldMs}. The feeder's green light. False while idle or faulted.
     */
    public boolean atSpeed() {
        return atSpeed;
    }

    /**
     * How long until {@link #atSpeed()} is due to say so, seconds, from how fast each wheel is
     * closing on its target now: 0 when it already does; the slower wheel's time into the
     * {@link #toleranceTicksPerSecond} band plus what is left of {@link #atSpeedHoldMs}; infinite
     * when not spinning, faulted, unjamming, or a wheel is not closing on its band (an overshoot
     * settling slowly back down is infinite until it closes). A forecast, for an Auto's early gate
     * ({@code LaunchCards.gateLeadS}): nothing else feeds on it.
     */
    public double secondsToSpeed() {
        return secondsToSpeed;
    }

    /**
     * Pieces launched since this OpMode started: the throat beam's count when one is fitted
     * ({@link #countLaunchesBy}), every ball that passed it; otherwise {@link #shots()}, the dip
     * count. What a volley ends on and the lane tracker loses a piece by. The dip count itself stays
     * {@link #shots()}, the launcher's own measurement (dip depth for the speed table, PIDF timing).
     */
    public int launched() {
        return throatBeam != null ? throatBeam.passes() : shots.shots();
    }

    /** {@link #launched()} went up in the latest {@link #update()} (the beam's update, with one fitted). */
    public boolean launchedThisLoop() {
        return throatBeam != null ? throatBeam.passedThisStep() : shots.justCounted();
    }

    /** Whether {@link #launched()} is the throat beam's count rather than the dip count. */
    public boolean countsByBeam() {
        return throatBeam != null;
    }

    /**
     * Count launches by the throat beam ({@code BeamBreakSubsystem.throat()}) from now on; null
     * keeps the dip count. Wired once by {@code Robot}, which updates the beam before anything
     * reads {@link #launched()}.
     */
    public void countLaunchesBy(BeamBreak throat) {
        this.throatBeam = throat;
    }

    /** Shots counted from speed dips since this OpMode started (class comment). Not cleared by {@link #spinDown()}. */
    public int shots() {
        return shots.shots();
    }

    /** True in the loop after a shot was counted, for a once-per-shot log line. */
    public boolean shotJustDetected() {
        return shots.justCounted();
    }

    /** How far below target the slower wheel fell on the last counted shot, ticks per second; NaN before the first. */
    public double lastShotDipTicksPerSecond() {
        return shots.lastDipTicksPerSecond();
    }

    /** The common target in force on the last counted shot, ticks per second; NaN before the first. */
    public double lastShotTargetTicksPerSecond() {
        return shots.lastTargetTicksPerSecond();
    }

    /** Spin-up and dip timings (class comment), for tuning the velocity PIDF. */
    public LauncherResponse response() {
        return response;
    }

    /** True while the wheels are down in a dip that has not yet recovered: a piece in the wheels, or a jam. */
    public boolean inDip() {
        return shots.inDip();
    }

    /**
     * The common speed in force, ticks per second: the one {@link #spinUp(double)} asked for, else
     * {@link #targetTicksPerSecond}, clamped the way the wheels get it.
     */
    public double target() {
        return nonNegative(common());
    }

    private double common() {
        return (Double.isNaN(heldTicksPerSecond) ? targetTicksPerSecond : heldTicksPerSecond) + sideAimBoostTps;
    }

    /** The left wheel's own target: the common target plus its trim, never below zero. */
    public double leftTarget() {
        return wheelTarget(common(), leftTrimTicksPerSecond);
    }

    /**
     * The right wheel's own target: the common target plus its trim, never below zero. Y-cabled,
     * there is one signal, so this is {@link #leftTarget()}.
     */
    public double rightTarget() {
        return layout == Layout.Y_CABLED ? leftTarget()
                : wheelTarget(common(), rightTrimTicksPerSecond);
    }

    /** Left wheel speed from the last {@link #update()}, ticks per second, direction removed. */
    public double leftTicksPerSecond() {
        return leftTicksPerSecond;
    }

    /** Right wheel speed from the last {@link #update()}, ticks per second, direction removed. */
    public double rightTicksPerSecond() {
        return rightTicksPerSecond;
    }

    /** {@link #leftTicksPerSecond()} in output-shaft RPM, or NaN until {@link #ticksPerRev} is set. */
    public double leftRpm() {
        return IntakeSubsystem.rpm(leftTicksPerSecond, ticksPerRev);
    }

    /**
     * The flywheels' surface speed, inches per second, the mean of both wheels: comparable with the
     * feeder's ({@code FeederSubsystem.surfaceInchesPerSecond()}), as ticks per second are not. NaN
     * until {@link #beltRatio} and {@link #wheelDiameterInches} are measured.
     */
    public double surfaceInchesPerSecond() {
        return WheelSpeed.surfaceInchesPerSecond((leftTicksPerSecond + rightTicksPerSecond) / 2.0,
                ticksPerRev, beltRatio, wheelDiameterInches);
    }

    /** {@link #rightTicksPerSecond()} in output-shaft RPM, or NaN until {@link #ticksPerRev} is set. */
    public double rightRpm() {
        return IntakeSubsystem.rpm(rightTicksPerSecond, ticksPerRev);
    }

    /** Left motor current as of its last read (four a second), amps; NaN while idle (read only while spinning). */
    public double leftCurrentAmps() {
        return leftCurrentAmps;
    }

    /** Right motor current from the last {@link #update()}, amps; NaN while idle. */
    public double rightCurrentAmps() {
        return rightCurrentAmps;
    }

    /**
     * The battery's latest reading, volts, from {@code RobotOpMode}'s once-a-second read (no hub
     * read here). Used only for {@link #compensateF}; NaN means no compensation.
     */
    public void batteryVolts(double volts) {
        batteryVolts = volts;
    }

    /** The left wheel's velocity PIDF as read at init, or null when the hub gave none. */
    public PIDFCoefficients hubDefaults() {
        return leftDefaults;
    }

    /** The P written to the hub last, or NaN while the hub's own gains stand untouched. Likewise I, D and F below. */
    public double appliedP() {
        return appliedP;
    }

    public double appliedI() {
        return appliedI;
    }

    public double appliedD() {
        return appliedD;
    }

    /** The F written last, battery scale included. */
    public double appliedF() {
        return appliedF;
    }

    /** The scale on F in force: 1 unless {@link #compensateF} is on and a battery reading came in. */
    public double fScale() {
        return fScale;
    }

    /** How many times the gains were written to the hub this OpMode, so the log can mark each write. */
    public int pidfWrites() {
        return pidfWrites;
    }

    /** A one-line description of what is wrong, or null when nothing is. */
    public String fault() {
        boolean leftFault = leftWatch.fault();
        boolean rightFault = rightWatch.fault();
        if (layout == Layout.Y_CABLED && leftFault) return "launcher reads no speed while commanded: encoder cable?";
        if (leftFault && rightFault) return "both wheels read no speed while commanded: encoder cables?";
        if (leftFault) return "left wheel reads no speed while commanded: encoder cable?";
        if (rightFault) return "right wheel reads no speed while commanded: encoder cable?";
        return null;
    }

    /** Start idle, coasting, with the hub's velocity loop selected. */
    @Override
    public void initialize() {
        spinDown();
        started = false;
        reversing = false;
        for (DcMotorEx motor : new DcMotorEx[] {left, right}) {
            if (motor == null) continue;
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            motor.setPower(0.0);
        }
        // What the hub has now, so NaN can mean "these" and the tuner starts from known numbers.
        leftDefaults = left.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        rightDefaults = right == null ? null : right.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        seenP = seenI = seenD = seenF = seenNominal = Double.NaN;
        seenCompensate = false;
        fScale = 1.0;
        fScaleCheck.reset();
        appliedP = appliedI = appliedD = appliedF = Double.NaN;
        pidfWrites = 0;
    }

    /**
     * PLAY: from now on an unjam may run the wheels backwards. Spinning up already needed PLAY,
     * since only an OpMode's loop asks for it.
     */
    @Override
    public void start() {
        started = true;
    }

    /**
     * While the feeder reverses, both wheels run backwards at {@link #reverseTicksPerSecond}
     * ({@link #reverseFor}) and nothing else is judged. Otherwise a velocity write per wheel when
     * its target changes (and every {@link #RESEND_MS}), one read of each speed (from the bulk read)
     * and, while running, one of each current every {@link IntakeSubsystem#CURRENT_READ_MS}. A wheel that has been commanded for
     * {@link #encoderFaultAfterMs} and still reads nothing is cut, and tried again every
     * {@link #encoderRetryAfterMs} ({@link EncoderWatch}).
     */
    @Override
    public void update() {
        long now = System.nanoTime();
        applyGains(now);
        // The side-aim boost going on or off is smaller than the tolerance, so at-speed starts over, as for the NECTAR boost.
        double sideBoost = turretAim == null ? 0.0 : sideAimBoost(turretAim.getAsDouble());
        if (sideBoost != sideAimBoostTps) {
            sideAimBoostTps = sideBoost;
            rearmAtSpeed();
        }
        double leftTarget = leftTarget();
        double rightTarget = rightTarget();

        // Y-cabled: one motor object, one encoder, so the right side mirrors the left.
        leftTicksPerSecond = Math.abs(left.getVelocity());
        rightTicksPerSecond = right == null ? leftTicksPerSecond : Math.abs(right.getVelocity());

        boolean reverse = reverseFor(feeder.state(), started);
        if (reverse != reversing) {
            // Into or out of the unjam: neither counts as a shot, and at-speed starts over. Out of
            // it while spinning, the spin-up starts over too, so the wheels passing through zero on
            // their way back up are not taken for a silent encoder.
            reversing = reverse;
            readiness.reset();
            shots.reset();
            leftForecast.reset();
            rightForecast.reset();
            atSpeed = false;
            if (!reverse && state == State.SPINNING) {
                spinUpStartedNs = now;
                leftWatch.restart(now);
                rightWatch.restart(now);
            }
        }
        if (measuring && (reverse || state != State.SPINNING)) {
            // Not spinning toward a target any more: a timing in progress means nothing.
            response.cancel();
            measuring = false;
        }
        if (reverse) {
            leftSent = command(left, leftWatch.cut() ? 0.0 : reverseCommandFor(reverseTicksPerSecond, leftReversed),
                    leftSent, leftResend.due(now));
            if (right != null) {
                rightSent = command(right, rightWatch.cut() ? 0.0 : reverseCommandFor(reverseTicksPerSecond, rightReversed),
                        rightSent, rightResend.due(now));
            }
            readCurrents(now);
            secondsToSpeed = Double.POSITIVE_INFINITY;
        } else if (state == State.SPINNING) {
            leftWatch.update(leftTarget, leftTicksPerSecond, now,
                    encoderFaultAfterMs, encoderSilentTicksPerSecond, encoderRetryAfterMs);
            if (right != null) {
                rightWatch.update(rightTarget, rightTicksPerSecond, now,
                        encoderFaultAfterMs, encoderSilentTicksPerSecond, encoderRetryAfterMs);
            }
            // Reported, and not "at speed", from the cut until the wheel reads speed again.
            boolean leftFault = leftWatch.fault();
            boolean rightFault = rightWatch.fault();
            leftSent = command(left, leftWatch.cut() ? 0.0 : commandFor(leftTarget, leftReversed), leftSent,
                    leftResend.due(now));
            if (right != null) {
                rightSent = command(right, rightWatch.cut() ? 0.0 : commandFor(rightTarget, rightReversed),
                        rightSent, rightResend.due(now));
            }
            readCurrents(now);
            boolean within = !leftFault && !rightFault && (leftTarget > 0.0 || rightTarget > 0.0)
                    && Math.abs(leftTicksPerSecond - leftTarget) <= toleranceTicksPerSecond
                    && Math.abs(rightTicksPerSecond - rightTarget) <= toleranceTicksPerSecond;
            atSpeed = readiness.update(within, now, atSpeedHoldMs);
            leftForecast.update(leftTicksPerSecond, now);
            rightForecast.update(rightTicksPerSecond, now);
            if (atSpeed) {
                secondsToSpeed = 0.0;
            } else if (leftFault || rightFault) {
                secondsToSpeed = Double.POSITIVE_INFINITY;
            } else {
                double band = Math.max(
                        leftForecast.secondsToBand(leftTarget, leftTicksPerSecond, toleranceTicksPerSecond),
                        right == null ? 0.0
                                : rightForecast.secondsToBand(rightTarget, rightTicksPerSecond, toleranceTicksPerSecond));
                // In the band the hold is already counting; out of it, the whole hold is still to come.
                secondsToSpeed = band + (within ? readiness.remainingS(now, atSpeedHoldMs)
                        : Math.max(0.0, atSpeedHoldMs) / 1000.0);
            }
            // A target change (Panels nudge, a table lookup) is not a shot: the detector seeds its
            // level afresh after a big one and keeps it through the speed table's small ones.
            boolean newTarget = leftTarget != lastLeftTarget || rightTarget != lastRightTarget;
            shots.update(leftTarget, leftTicksPerSecond, rightTarget, rightTicksPerSecond, within,
                    gateOpen.getAsBoolean(), target(), shotDipTicksPerSecond, now / 1_000_000L);
            // A step starts here: from idle, out of an unjam, or to a new target.
            if (!measuring || newTarget) {
                response.command(now, Math.min(leftTicksPerSecond, rightTicksPerSecond));
                measuring = true;
            }
            if (leftFault || rightFault) {
                response.cancel();
            } else {
                response.update(now, within, atSpeed,
                        excess(leftTarget, leftTicksPerSecond, rightTarget, rightTicksPerSecond),
                        shots.inDip(), shots.justCounted(), shots.lastDipTicksPerSecond());
            }
        } else {
            left.setPower(0.0);
            if (right != null) right.setPower(0.0);
            leftSent = Double.NaN;
            rightSent = Double.NaN;
            leftResend.reset();
            rightResend.reset();
            leftCurrentRead.reset();
            rightCurrentRead.reset();
            leftCurrentAmps = Double.NaN;
            rightCurrentAmps = Double.NaN;
            atSpeed = false;
            shots.reset();
            leftForecast.reset();
            rightForecast.reset();
            secondsToSpeed = Double.POSITIVE_INFINITY;
        }
        lastLeftTarget = leftTarget;
        lastRightTarget = rightTarget;
    }

    /** Each wheel's current when its own throttle is due; a Y-cabled right wheel has none. */
    private void readCurrents(long now) {
        if (leftCurrentRead.due(now)) {
            leftCurrentAmps = left.getCurrent(CurrentUnit.AMPS);
        }
        if (right == null) {
            rightCurrentAmps = Double.NaN;
        } else if (rightCurrentRead.due(now)) {
            rightCurrentAmps = right.getCurrent(CurrentUnit.AMPS);
        }
    }

    /**
     * Writes the velocity PIDF when a Panels gain or the switch changed, or the battery's scale on
     * F moved by more than {@link #F_COMPENSATION_STEP} (looked at once a second). Nothing is
     * written while every gain is NaN, F is unscaled and nothing was written before: the hub's own
     * gains stand. A gain set back to NaN writes what was read at init. Gains are not motion, so
     * this runs from INIT on.
     */
    private void applyGains(long now) {
        boolean changed = !same(velocityP, seenP) || !same(velocityI, seenI) || !same(velocityD, seenD)
                || !same(velocityF, seenF) || compensateF != seenCompensate || !same(nominalVolts, seenNominal);
        if (changed) {
            seenP = velocityP;
            seenI = velocityI;
            seenD = velocityD;
            seenF = velocityF;
            seenCompensate = compensateF;
            seenNominal = nominalVolts;
        }
        double scale = VoltageCompensation.scale(compensateF, nominalVolts, batteryVolts);
        if (scale != fScale && (changed
                || (VoltageCompensation.worthApplying(fScale, scale, F_COMPENSATION_STEP) && fScaleCheck.due(now)))) {
            fScale = scale;
            changed = true;
        }
        if (!changed) return;
        boolean nothingSet = !validGain(velocityP) && !validGain(velocityI) && !validGain(velocityD)
                && !validGain(velocityF) && fScale == 1.0;
        if (nothingSet && Double.isNaN(appliedP)) return;
        if (writeGains(left, leftDefaults, true) && right != null) {
            writeGains(right, rightDefaults, false);
        }
    }

    /**
     * One wheel's gains: each Panels gain or, where it is unset, that wheel's own read at init; F
     * times the battery scale. Not written when any gain is still unknown (the hub gave no
     * defaults and Panels has not set it). Returns whether it wrote.
     */
    private boolean writeGains(DcMotorEx motor, PIDFCoefficients defaults, boolean record) {
        double p = gain(velocityP, defaults == null ? Double.NaN : defaults.p);
        double i = gain(velocityI, defaults == null ? Double.NaN : defaults.i);
        double d = gain(velocityD, defaults == null ? Double.NaN : defaults.d);
        double f = gain(velocityF, defaults == null ? Double.NaN : defaults.f) * fScale;
        if (Double.isNaN(p) || Double.isNaN(i) || Double.isNaN(d) || Double.isNaN(f)) return false;
        motor.setVelocityPIDFCoefficients(p, i, d, f);
        if (record) {
            appliedP = p;
            appliedI = i;
            appliedD = d;
            appliedF = f;
            pidfWrites++;
        }
        return true;
    }

    /**
     * A gain to write: the Panels value when it is a real one (finite, 0 to {@link #MAX_GAIN}),
     * otherwise {@code hubDefault}. So NaN, a negative or an absurd typo keeps the hub's gain. Pure.
     */
    static double gain(double configured, double hubDefault) {
        return validGain(configured) ? configured : hubDefault;
    }

    private static boolean validGain(double value) {
        return value >= 0.0 && value <= MAX_GAIN;
    }

    /** Equal, counting NaN equal to NaN: a Panels field left at NaN is not a change. */
    private static boolean same(double a, double b) {
        return Double.compare(a, b) == 0;
    }

    /** Cut power. Safe to call whether or not {@link #initialize()} ran. */
    @Override
    public void stop() {
        state = State.IDLE;
        left.setPower(0.0);
        if (right != null) right.setPower(0.0);
    }

    @Override
    public String health() {
        String fault = fault();
        return "motors configured (" + layout + "); presence unknown until they spin"
                + "; hub velocity PIDF at init " + pidfText(leftDefaults)
                + (right != null && !samePidf(leftDefaults, rightDefaults) ? " (right " + pidfText(rightDefaults) + ")" : "")
                + (fault != null ? "; " + fault : "");
    }

    /** The velocity PIDF line for the Robot page and the bench: what the hub had, what is written, the battery's scale. */
    public String pidfLine() {
        String applied = Double.isNaN(appliedP) ? "hub's own (nothing set in Panels)"
                : gainsText(appliedP, appliedI, appliedD, appliedF);
        String comp = !compensateF ? ""
                : Double.isNaN(batteryVolts) ? " · F compensation on, no battery reading"
                : String.format(Locale.US, " · F × %.3f at %.2f V", fScale, batteryVolts);
        return "Velocity PIDF " + applied + " · at init " + pidfText(leftDefaults) + comp;
    }

    private static String pidfText(PIDFCoefficients c) {
        return c == null ? "unread" : gainsText(c.p, c.i, c.d, c.f);
    }

    /** Four gains as "P 10 I 3 D 0 F 13.5": four significant figures, no trailing zeros. */
    public static String gainsText(double p, double i, double d, double f) {
        return "P " + gainText(p) + " I " + gainText(i) + " D " + gainText(d) + " F " + gainText(f);
    }

    static String gainText(double value) {
        if (Double.isNaN(value)) return "NaN";
        String text = String.format(Locale.US, "%.4g", value);
        if (text.contains("e") || !text.contains(".")) return text;
        text = text.replaceAll("0+$", "");
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }

    private static boolean samePidf(PIDFCoefficients a, PIDFCoefficients b) {
        if (a == null || b == null) return a == b;
        return a.p == b.p && a.i == b.i && a.d == b.d && a.f == b.f;
    }

    @Override
    public void describe(Display display) {
        String fault = fault();
        if (fault != null) {
            display.status("Launcher", Display.Level.FAULT, fault);
        } else if (reversing) {
            display.status("Launcher", Display.Level.WARN, String.format(Locale.US,
                    "REVERSING for the unjam at %.0f ticks/s · back to %s on release",
                    nonNegative(reverseTicksPerSecond), state == State.SPINNING ? "launch speed" : "idle"));
        } else if (state == State.IDLE) {
            display.status("Launcher", Display.Level.OK, "idle");
        } else {
            double l = leftTarget();
            double r = rightTarget();
            display.status("Launcher", atSpeed ? Display.Level.OK : Display.Level.WARN,
                    String.format(Locale.US, "%s · target %s ticks/s", atSpeed ? "AT SPEED" : "spinning up",
                            l == r ? String.format(Locale.US, "%.0f", l)
                                    : String.format(Locale.US, "L %.0f / R %.0f", l, r)));
        }
        if (layout == Layout.Y_CABLED) {
            double rpm = leftRpm();
            display.line(String.format(Locale.US, "Y-cabled pair %.0f ticks/s%s · %s · one encoder, trims unused",
                    leftTicksPerSecond,
                    Double.isNaN(rpm) ? "" : String.format(Locale.US, " (%.0f rpm)", rpm),
                    Double.isNaN(leftCurrentAmps) ? "current not read while idle"
                            : String.format(Locale.US, "%.1f A (both motors)", leftCurrentAmps)));
            display.line(shotsLine());
            display.line(responseLine());
            display.line(pidfLine());
            return;
        }
        display.line(String.format(Locale.US, "Wheels L %.0f / R %.0f ticks/s%s · surface %s · %s",
                leftTicksPerSecond, rightTicksPerSecond, rpmSuffix(), surfaceText(surfaceInchesPerSecond()),
                Double.isNaN(leftCurrentAmps) ? "current not read while idle"
                        : String.format(Locale.US, "L %.1f / R %.1f A", leftCurrentAmps, rightCurrentAmps)));
        display.line(shotsLine());
        display.line(responseLine());
        display.line(pidfLine());
    }

    /** The shot count and the last dip, for the Robot page and the bench. */
    public String shotsLine() {
        int n = shots.shots();
        String last = n == 0 ? "no shots yet"
                : String.format(Locale.US, "last dip %.0f ticks/s below a %.0f target",
                        shots.lastDipTicksPerSecond(), shots.lastTargetTicksPerSecond());
        return String.format(Locale.US, "Shots %d · %s%s", n, last, shots.inDip() ? " · IN A DIP" : "");
    }

    /** The last spin-up's and the last dip's timings (LauncherResponse), for the Robot page and the bench. */
    public String responseLine() {
        String spin = response.spinUps() == 0 ? "no spin-up timed yet"
                : String.format(Locale.US, "spin-up rise %.0f ms, over %.0f, at speed %.0f ms",
                        response.riseMs(), response.spinOvershootTps(), response.settleMs());
        String dip = response.dips() == 0 ? "no dip timed yet"
                : String.format(Locale.US, "dip %.0f, back %.0f ms, over %.0f, at speed %s, gap %s",
                        response.dipDepthTps(), response.recoverMs(), response.dipOvershootTps(),
                        Double.isNaN(response.resettleMs()) ? "never"
                                : String.format(Locale.US, "%.0f ms", response.resettleMs()),
                        Double.isNaN(response.shotGapMs()) ? "first"
                                : String.format(Locale.US, "%.0f ms", response.shotGapMs()));
        return spin + " · " + dip;
    }

    /** A surface speed for a page: "123 in/s", or "unknown (not measured)" while it is NaN. */
    public static String surfaceText(double inchesPerSecond) {
        return Double.isNaN(inchesPerSecond) ? "unknown (not measured)"
                : String.format(Locale.US, "%.0f in/s", inchesPerSecond);
    }

    private String rpmSuffix() {
        double l = leftRpm();
        double r = rightRpm();
        return Double.isNaN(l) || Double.isNaN(r) ? "" : String.format(Locale.US, " (%.0f / %.0f rpm)", l, r);
    }

    /**
     * Sends {@code ticksPerSecond} unless it is what was last sent and {@code force} is false.
     * Returns what now stands.
     */
    private static double command(DcMotorEx motor, double ticksPerSecond, double lastSent, boolean force) {
        if (!force && ticksPerSecond == lastSent) return lastSent;
        if (ticksPerSecond == 0.0) {
            motor.setPower(0.0);
        } else {
            motor.setVelocity(ticksPerSecond);
        }
        return ticksPerSecond;
    }

    /**
     * The velocity command for one wheel: the target, negated when that wheel is reversed. Pure,
     * so a test can check it. A negative or NaN target commands nothing.
     */
    static double commandFor(double target, boolean reversed) {
        double t = nonNegative(target);
        return reversed ? -t : t;
    }

    /** Whether the wheels run backwards: the feeder is reversing (an unjam) and PLAY has happened. Pure. */
    static boolean reverseFor(FeederSubsystem.State feeder, boolean started) {
        return started && feeder == FeederSubsystem.State.REVERSE;
    }

    /**
     * The velocity command for one wheel while reversing: {@code speed} backwards in that wheel's
     * own sense ({@link #commandFor} negated, so the wiring flip still applies). A zero, negative
     * or NaN speed commands nothing. Pure, so a test can check it.
     */
    static double reverseCommandFor(double speed, boolean reversed) {
        double forward = commandFor(speed, reversed);
        return forward == 0.0 ? 0.0 : -forward;
    }

    /**
     * True when a wheel has been commanded to {@code target} for {@code elapsedMs} or longer and
     * still measures below {@code silentFloor}: the signature of a motor with no encoder feedback.
     * Never true for a zero target, in the first {@code faultAfterMs}, or once the wheel moves.
     */
    static boolean encoderSilent(double target, double measured, double elapsedMs,
                                 double faultAfterMs, double silentFloor) {
        return target > 0.0 && elapsedMs >= faultAfterMs && Math.abs(measured) < silentFloor;
    }

    /**
     * One wheel's target: the common target plus that wheel's trim, clamped to [0, ∞). A NaN trim
     * counts as zero, so a Panels typo in a trim leaves the wheel at the common speed.
     */
    static double wheelTarget(double common, double trim) {
        return nonNegative(nonNegative(common) + (Double.isNaN(trim) ? 0.0 : trim));
    }

    /**
     * How far below target the slower wheel is, ticks per second: the larger of the two wheels'
     * shortfalls, so one wheel dragged down by a piece shows even if the other holds. Negative when
     * both are over target. Pure, so a test can check it.
     */
    static double deficit(double leftTarget, double leftMeasured, double rightTarget, double rightMeasured) {
        return Math.max(leftTarget - leftMeasured, rightTarget - rightMeasured);
    }

    /**
     * How far over its target the faster wheel is, ticks per second: the larger of the two wheels'
     * excesses, negative when both are under. The mirror of {@link #deficit}. Pure.
     */
    static double excess(double leftTarget, double leftMeasured, double rightTarget, double rightMeasured) {
        return Math.max(leftMeasured - leftTarget, rightMeasured - rightTarget);
    }

    /** Clamps a Panels-editable speed to [0, ∞) and treats NaN as 0: a typo spins down, never backwards. */
    static double nonNegative(double value) {
        return value > 0.0 ? value : 0.0;
    }

    /**
     * Counts shots from speed dips (class comment). Pure, so a test can drive it with made-up or
     * logged readings.
     *
     * <p><b>Level.</b> Each wheel's level is its own speed just before, not the target: the two
     * wheels settle a little apart (on 20245 the left about 20 over, the right about 20 under). It
     * is seeded from the wheels once both have been within tolerance for {@link #SEED_HOLD_MS} and
     * their average is within {@link #SEED_BAND_TPS} of the target (or within tolerance for
     * {@link #SEED_ANYWAY_MS}, whatever the average), then follows each wheel
     * ({@link #LEVEL_WEIGHT} of each loop's reading) while the two wheels' average is within
     * {@link #LEVEL_BAND_TPS} of it and no dip is in progress, so neither a dip nor the overshoot
     * after one moves it. Wheels away from it for {@link #RESEED_MS} (settling onto a new target)
     * seed it again where they are. A target change of more than {@link #RETARGET_TPS} seeds it
     * afresh; a smaller one (the speed table's every-loop nudges) keeps it.
     *
     * <p><b>Dip.</b> A dip starts when the two wheels' average has fallen {@link #START_BELOW_TPS}
     * less than the count depth below its level, with the gate open, from a level the wheels were
     * following within the last {@link #SETTLED_MS}. It ends when the average is back within the
     * larger of {@link #END_TPS} and {@link #END_FRACTION} of the dip's depth. It is a shot if it
     * went at least the count depth deep, each wheel at least {@link #EACH_WHEEL_TPS} (both wheels
     * dip: class comment), and lasted {@link #MIN_DIP_MS} to {@link #MAX_DIP_MS} (see there). A dip still open
     * after {@link #ABANDON_MS} (a jam, a spin-down) is dropped and the level seeded where the
     * wheels are.
     *
     * <p><b>Why these, and not "back within tolerance".</b> At the Belding Qualifier (7 Nov 2026)
     * the old rule (each wheel 60 below its level, and back inside the ±60 at-speed band) counted
     * 47 of the 64 preloaded pieces in the 16 Autos' first volleys. The velocity reads in steps of
     * 20 ticks/s, so a 60–75 POLLEN dip on the average is often 50 on one wheel: the old rule missed
     * it. The average halves that step. The duration window is what keeps the noise down: with the
     * gate shut, where no piece can be a shot, dips this deep happen about 0.14 times a second (the
     * intake stalling, the battery sagging, the robot starting a path), but they are either one
     * loop long or slower than 0.2 s, and a piece's dip is 60–140 ms. With the window the shut-gate
     * rate is 0.064 a second, the old rule's own 0.053. Measured over the Belding logs: 59 of 64
     * preloaded pieces, 13 of 16 first volleys counted 4, none more than 4; all volleys 329 shots
     * against 267, out of at most 355 pieces seen arriving (#505). Faster loops count better:
     * the same logs with every other loop dropped (about 35 ms loops) give 283 against 224.
     *
     * <p>A dip that starts within {@link #MIN_SHOT_GAP_MS} of the last counted shot is not a shot:
     * real shots come no closer than about 0.4 s apart (Belding median 0.47 s).
     */
    static final class ShotDetector {
        /** The weight of each loop's reading in a wheel's level. */
        static final double LEVEL_WEIGHT = 0.1;
        /** The level follows the wheels only while their average is this close to it, ticks/s. */
        static final double LEVEL_BAND_TPS = 30.0;
        /** Wheels away from the level this long seed it again where they are, ms. */
        static final long RESEED_MS = 300;
        /** A dip starts only from a level the wheels were following this recently, ms. */
        static final long SETTLED_MS = 150;
        /** A target change bigger than this seeds the level afresh, ticks/s. */
        static final double RETARGET_TPS = 25.0;
        /** A dip starts this much short of the count depth, ticks/s, so its first loop is caught. */
        static final double START_BELOW_TPS = 10.0;
        /** A dip ends when the average is back within this of the level, ticks/s ... */
        static final double END_TPS = 20.0;
        /** ... or within this fraction of the dip's depth, whichever is larger. */
        static final double END_FRACTION = 0.25;
        /** Each wheel must fall at least this far below its own level, ticks/s. */
        static final double EACH_WHEEL_TPS = 25.0;
        /** A shot's dip lasts at least this long, start to end, ms. */
        static final long MIN_DIP_MS = 35;
        /**
         * And at most this long, ms, plus one loop (the end is seen up to a loop late) and
         * {@link #DEEP_SLACK_MS_PER_TPS} for each tick/s deeper than twice the count depth.
         */
        static final long MAX_DIP_MS = 180;
        /** A deep dip (NECTAR, a fresh-battery shot) takes longer to recover: ms per tick/s. */
        static final double DEEP_SLACK_MS_PER_TPS = 1.0;
        /** A dip still open this long is dropped, ms. */
        static final long ABANDON_MS = 400;
        /** A dip starting this soon after the last counted shot is not a shot, ms. */
        static final long MIN_SHOT_GAP_MS = 150;
        /**
         * The level is seeded only after both wheels have been within tolerance this long, ms (the
         * at-speed hold), and with their average this close to the target, ticks/s. Seeded the first
         * loop within tolerance, it caught wheels still falling onto a lower target: Belding Q-4
         * (19429), 1613 → 1477, seeded at 1520 with the wheels on their way to 1480, and the gate
         * opened 0.27 s later. Every reading at the new target then looked 40 below the level. Over
         * the Belding logs this seed lowers the shut-gate noise from 0.067 to 0.041 dips a second,
         * gets one more of the 14 clearly video-counted volleys right (12) and none over, and leaves
         * no practice Auto's first volley under 3 (#515).
         */
        static final long SEED_HOLD_MS = 150;
        /** See {@link #SEED_HOLD_MS}. Most loops' average is this close (median offset −14 to +7 per match). */
        static final double SEED_BAND_TPS = 20.0;
        /** Within tolerance this long seeds the level anyway, ms, so wheels settled off target still count. */
        static final long SEED_ANYWAY_MS = 500;

        private double leftLevel = Double.NaN;
        private double rightLevel = Double.NaN;
        /** When the wheels last left the level's band, ms; -1 while they are in it. */
        private long outSinceMs = -1;
        private double lastTargetSeen = Double.NaN;
        /** {@link #keepLevelThroughNextRetarget()} was asked for the next update. */
        private boolean keepLevel;
        private boolean inDip;
        private long dipStartMs;
        private double deepest;
        private double leftDeepest;
        private double rightDeepest;
        /** The slower wheel's deepest fall below its target in this dip, for the log. */
        private double deepestBelowTarget;
        private double dipTarget;
        private int shots;
        private double lastDip = Double.NaN;
        private double lastTarget = Double.NaN;
        private boolean justCounted;
        private boolean shotYet;
        private long lastShotMs;
        /** The previous update's clock, ms; -1 before the first. */
        private long lastUpdateMs = -1;
        /** Since when both wheels have been within tolerance while the level is unseeded, ms; -1 while not. */
        private long withinSinceMs = -1;

        /**
         * Feed this loop's reading: each wheel's target and measured speed, {@code within} whether
         * both wheels are inside the at-speed tolerance (seeds the level), {@code gateOpen} whether a
         * piece can reach the wheels (a dip only starts while it is), {@code target} the common
         * target in force, {@code countDip} the depth that makes a shot ({@link #shotDipTicksPerSecond}),
         * {@code nowMs} a clock in milliseconds. Returns true in the loop a shot is counted.
         */
        boolean update(double leftTarget, double left, double rightTarget, double right, boolean within,
                       boolean gateOpen, double target, double countDip, long nowMs) {
            justCounted = false;
            long loopMs = lastUpdateMs < 0 ? 0 : nowMs - lastUpdateMs;
            lastUpdateMs = nowMs;
            if (!Double.isNaN(lastTargetSeen) && Math.abs(target - lastTargetSeen) > RETARGET_TPS) {
                if (keepLevel && !Double.isNaN(leftLevel) && !Double.isNaN(rightLevel)) {
                    // The level moves with the target: a dip in progress stays one, measured from the new level.
                    double by = target - lastTargetSeen;
                    leftLevel += by;
                    rightLevel += by;
                } else {
                    reset();
                }
            }
            keepLevel = false;
            lastTargetSeen = target;
            if (Double.isNaN(leftLevel) || Double.isNaN(rightLevel)) {
                if (!within) {
                    withinSinceMs = -1;
                    return false;
                }
                if (withinSinceMs < 0) withinSinceMs = nowMs;
                long held = nowMs - withinSinceMs;
                double offTarget = Math.abs(0.5 * (left + right) - 0.5 * (leftTarget + rightTarget));
                if ((held >= SEED_HOLD_MS && offTarget <= SEED_BAND_TPS) || held >= SEED_ANYWAY_MS) {
                    seed(left, right);
                }
                return false;
            }
            // A level seeded while the wheels sagged under their target rises with them as they come
            // up to it, never past it: 19429 on 18 Nov 2026 seeded about 1560 on a 1588 target in the
            // sag after a spin-up from rest, the wheels then recovered to 1600, outside the level's
            // band, so the level stayed behind and the next balls' dips (1600 to 1530) read 35 deep
            // and went uncounted; the feed then ran its whole set time. Capped at the target, an
            // overshoot never lifts the level, so settling back from one is not a dip.
            if (!inDip) {
                leftLevel = Math.max(leftLevel, Math.min(left, leftTarget));
                rightLevel = Math.max(rightLevel, Math.min(right, rightTarget));
            }
            double dLeft = leftLevel - left;
            double dRight = rightLevel - right;
            double d = 0.5 * (dLeft + dRight);
            if (inDip && nowMs - dipStartMs > ABANDON_MS) {
                inDip = false;
                seed(left, right);
                return false;
            }
            if (inDip) {
                if (d > deepest) deepest = d;
                if (dLeft > leftDeepest) leftDeepest = dLeft;
                if (dRight > rightDeepest) rightDeepest = dRight;
                double belowTarget = deficit(leftTarget, left, rightTarget, right);
                if (belowTarget > deepestBelowTarget) deepestBelowTarget = belowTarget;
                if (d <= Math.max(END_TPS, END_FRACTION * deepest)) {
                    inDip = false;
                    long lasted = nowMs - dipStartMs;
                    double longest = MAX_DIP_MS + loopMs
                            + DEEP_SLACK_MS_PER_TPS * Math.max(0.0, deepest - 2.0 * countDip);
                    if (deepest >= countDip && lasted >= MIN_DIP_MS && lasted <= longest
                            && Math.min(leftDeepest, rightDeepest) >= EACH_WHEEL_TPS) {
                        shots++;
                        lastDip = deepestBelowTarget;
                        lastTarget = dipTarget;
                        justCounted = true;
                        lastShotMs = nowMs;
                        shotYet = true;
                    }
                }
            } else if (d >= countDip - START_BELOW_TPS && gateOpen
                    && (!shotYet || nowMs - lastShotMs >= MIN_SHOT_GAP_MS)
                    && (outSinceMs < 0 || nowMs - outSinceMs <= SETTLED_MS)) {
                inDip = true;
                dipStartMs = nowMs;
                deepest = d;
                leftDeepest = dLeft;
                rightDeepest = dRight;
                deepestBelowTarget = deficit(leftTarget, left, rightTarget, right);
                dipTarget = target;
            } else if (Math.abs(d) <= LEVEL_BAND_TPS) {
                leftLevel += LEVEL_WEIGHT * (left - leftLevel);
                rightLevel += LEVEL_WEIGHT * (right - rightLevel);
                outSinceMs = -1;
            } else if (outSinceMs < 0) {
                outSinceMs = nowMs;
            } else if (nowMs - outSinceMs > RESEED_MS) {
                seed(left, right);
            }
            return justCounted;
        }

        private void seed(double left, double right) {
            leftLevel = left;
            rightLevel = right;
            outSinceMs = -1;
        }

        /**
         * The next update's target change, however big, moves the level by as much instead of forgetting it
         * ({@link LauncherSubsystem#retargetThroughDip}). For that one update only.
         */
        void keepLevelThroughNextRetarget() {
            keepLevel = true;
        }

        /** Forget the level and any dip in progress (spin-down, unjam, a big retarget); the count and the last shot stay. */
        void reset() {
            keepLevel = false;
            inDip = false;
            justCounted = false;
            leftLevel = Double.NaN;
            rightLevel = Double.NaN;
            outSinceMs = -1;
            withinSinceMs = -1;
            lastTargetSeen = Double.NaN;
        }

        int shots() {
            return shots;
        }

        boolean justCounted() {
            return justCounted;
        }

        boolean inDip() {
            return inDip;
        }

        double lastDipTicksPerSecond() {
            return lastDip;
        }

        double lastTargetTicksPerSecond() {
            return lastTarget;
        }
    }

    /**
     * Says "at speed" only after the wheels have been within tolerance continuously for a hold
     * time, so a wheel passing through the band on its way up does not fire the feeder. Pure
     * timing, no hardware, so a test can drive it with made-up clocks.
     */
    static final class AtSpeedTimer {
        private long withinSinceNs = -1;

        /** Feed the latest reading; returns whether the hold has been satisfied. */
        boolean update(boolean withinTolerance, long nowNs, double holdMs) {
            if (!withinTolerance) {
                withinSinceNs = -1;
                return false;
            }
            if (withinSinceNs < 0) {
                withinSinceNs = nowNs;
            }
            return (nowNs - withinSinceNs) >= holdMs * 1e6;
        }

        /** What is left of the hold, seconds: the whole of it when not within tolerance now. */
        double remainingS(long nowNs, double holdMs) {
            double holdS = Math.max(0.0, holdMs) / 1000.0;
            if (withinSinceNs < 0) return holdS;
            return Math.max(0.0, holdS - (nowNs - withinSinceNs) / 1e9);
        }

        void reset() {
            withinSinceNs = -1;
        }
    }

    /**
     * One wheel's rate of change, and from it how long until the wheel is inside its at-speed band.
     * The rate is taken over at least {@link #WINDOW_MS}, so the velocity's 20 ticks/s steps do not
     * read as a rate. Pure, no hardware: a test drives it with made-up speeds and clocks.
     *
     * <p>At the Belding Qualifier (7 Nov 2026) the wheels climbed from rest at about 5000 to 7000
     * ticks/s² and were within the band about 0.3 s after PLAY; what the gate waited on after that
     * was the hold and, on 20245, a left wheel that overshot by 120 and came back down slowly (that
     * reads as infinite here until it closes).
     */
    static final class SpinUpForecast {
        /** The rate is measured over at least this long, ms. */
        static final double WINDOW_MS = 60.0;
        /** A wheel closing on its band slower than this, ticks/s², is not coming: infinite. */
        static final double MIN_CLOSING_TPS2 = 300.0;

        private long anchorNs = -1;
        private double anchorSpeed;
        private double rate = Double.NaN;

        /** Feed this loop's speed, ticks/s, and the clock, ns. */
        void update(double speed, long nowNs) {
            if (anchorNs < 0) {
                anchorNs = nowNs;
                anchorSpeed = speed;
                return;
            }
            double dtS = (nowNs - anchorNs) / 1e9;
            if (dtS * 1000.0 < WINDOW_MS) return;
            rate = (speed - anchorSpeed) / dtS;
            anchorNs = nowNs;
            anchorSpeed = speed;
        }

        /** The rate last measured, ticks/s²; NaN until a whole window has passed. */
        double rate() {
            return rate;
        }

        /**
         * Seconds until {@code speed} is within {@code tolerance} of {@code target} at the measured
         * rate: 0 inside the band, infinite with no rate yet or one not closing on the band.
         */
        double secondsToBand(double target, double speed, double tolerance) {
            double tol = Math.max(0.0, tolerance);
            if (Math.abs(speed - target) <= tol) return 0.0;
            if (Double.isNaN(rate)) return Double.POSITIVE_INFINITY;
            boolean below = speed < target;
            double gap = below ? (target - tol) - speed : speed - (target + tol);
            double closing = below ? rate : -rate;
            if (!(closing >= MIN_CLOSING_TPS2)) return Double.POSITIVE_INFINITY;
            return gap / closing;
        }

        void reset() {
            anchorNs = -1;
            rate = Double.NaN;
        }
    }
}
