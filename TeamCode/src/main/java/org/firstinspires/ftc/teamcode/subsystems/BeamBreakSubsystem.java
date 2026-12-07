package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * The two IR break-beams bought for the Michigan State Championship (#213, #505): one across the
 * launcher's <b>throat</b> that sees each ball leave, and one across the <b>lane</b> where the
 * third piece sits when the lane is packed behind the gate. Both are optional devices
 * ({@link DeviceNames#BEAM_BREAKS}) and <b>off until a robot has them</b>.
 *
 * <h2>Turning one on, the day it is fitted</h2>
 *
 * <ol>
 *   <li>Wire it to a Control Hub digital channel and add it to that robot's
 *       {@code res/xml/robot_<team>.xml}, inside the Control Hub's {@code <LynxModule>}:
 *       {@code <DigitalDevice name="gateBeam" port="N" />} ({@code laneBeam} for the lane's).</li>
 *   <li>One {@code RobotDifferences} line under that robot, with the date:
 *       {@code () -> BeamBreakSubsystem.throatFitted = true} ({@code laneFitted} for the lane's).</li>
 *   <li>Full TeamCode install (an XML changed), Activate the config, run <b>Check: Hardware</b>,
 *       then the bench checks in {@code doc/robot-todo.md}.</li>
 * </ol>
 *
 * <p>With a switch on, the constructor asks for the device and the OpMode refuses to start if the
 * XML lacks it: never a silent "no beam". With it off, nothing is looked up and every answer here is
 * "not fitted", so the robot runs exactly as before.
 *
 * <h2>What each beam changes</h2>
 *
 * <ul>
 *   <li><b>Throat:</b> the launcher counts each ball that passes it instead of guessing from the
 *       wheels' dips ({@code LauncherSubsystem.launched()}; the dip count stays, for the speed table
 *       and PIDF timing); an Auto {@code LaunchAll} ends the moment its 4th ball leaves, or the throat
 *       goes quiet with the lane empty, instead of at its thin feed timer, and recovers a stuck feed
 *       ({@code LaunchCards}); the lane tracker loses a piece per real ball; a TeleOp feed that sticks
 *       is on the Match page ({@link #feedStuck()}).</li>
 *   <li><b>Throat, behind the gate</b> ({@link #throatBehindGate}): it sees a ball waiting at the
 *       gate, so it counts nothing; an Auto {@code LaunchAll} ends once it has stayed clear with the lane
 *       empty, and a TeleOp feed with nothing reaching the gate while the lane holds is on the Match page.</li>
 *   <li><b>Lane:</b> "full" needs the entrance colour sensor and this beam to agree
 *       ({@code ColorSensorSubsystem.full()}): at Fruitport the colour sensor alone read FULL with a
 *       piece held at the entrance and two or fewer ahead of it about 20 s a match on 19429.</li>
 * </ul>
 *
 * <p>Read once a loop, from the bulk read: free. Nothing here moves anything.
 */
@Configurable
public class BeamBreakSubsystem implements Subsystem {

    /** The throat beam is fitted on this robot: a {@code RobotDifferences} line turns it on. */
    public static boolean throatFitted = false;

    /** The lane beam is fitted on this robot: a {@code RobotDifferences} line turns it on. */
    public static boolean laneFitted = false;

    /**
     * The intake's front beam ({@link DeviceNames#INTAKE_FRONT_BEAM}, in front of the go-rail channel) is
     * fitted: a {@code RobotDifferences} line turns it on. <b>Logged only</b> ({@code /Beam/IntakeFrontBlocked}):
     * nothing decides by it until its logs show what it can tell.
     */
    public static boolean intakeFrontFitted = false;

    /** The intake's back beam ({@link DeviceNames#INTAKE_BACK_BEAM}, behind the go-rail channel), as the front's: logged only. */
    public static boolean intakeBackFitted = false;

    /**
     * The throat beam sits <b>behind the gate</b>, under the ball that waits there (the new transfer,
     * {@code cad/beam-mount/}), not past it: a {@code RobotDifferences} line beside
     * {@link #throatFitted} turns it on. Such a beam is broken whenever a ball waits, and stays broken
     * through a volley (its balls come through touching), so it cannot count. With this on, nothing
     * counts launches by it ({@link #countingThroat()} is null: {@code launcher.launched()} stays the
     * dip count), nothing calls a ball in it held or jammed, and a feed ends once it has been clear
     * {@link #gateClearEmptyS} with the lane empty ({@link FeedWatch#stepBehindGate}). Off: the beam is
     * past the gate and does all of that by its count.
     */
    public static boolean throatBehindGate = false;

    /**
     * With the beam behind the gate ({@link #throatBehindGate}): clear this long with the gate open and
     * the lane empty is the volley's last ball gone, and the feed ends. Longer than the gap between two
     * balls of one volley (20 to 60 ms), and than the last ball's trip from the beam to the wheels after it
     * clears (the feed's end idles the feeder): 0.38 to 0.41 s, from the beam clearing to that ball's wheel dip,
     * in 19429's 9 R-Solo volleys of 1 Dec 2026 (21:50 to 22:10). 0.6 s (0.5 before, which left 0.1 s).
     */
    public static double gateClearEmptyS = 0.6;

    /**
     * With the beam behind the gate ({@link #throatBehindGate}): once it has been blocked {@link #latchGateBallAfterS}
     * with the gate shut, a ball is at the gate until the gate opens or an eject runs, whatever the beam reads after
     * (mentor, 6 Dec 2026: 19429's gate beam is slightly misaligned). A ball behind a shut gate has no other way out. On
     * 19429's Basic Drive of 6 Dec 20:42 the beam read clear for up to 15 s at a time with 2 to 4 balls behind the gate,
     * and the lane was called empty (the white light) with 4 in. Only the gate-shut reading changes: as the gate opens
     * the latch lets go and the beam's clear time counts from that moment, so a volley's beam rules
     * ({@link #gateClearEmptyS}) start fresh. Off (the shared value): the beam as it reads. Read every loop.
     */
    public static boolean latchGateBall = false;

    /** How long the gate beam must stay blocked before {@link #latchGateBall} latches, seconds: one ball, not a flicker. */
    public static double latchGateBallAfterS = 0.2;

    /**
     * {@link #latchGateBall}'s escape: a latch whose beam has read clear this long lets go, seconds, in case it latched on
     * something that was not a ball (mentor, 6 Dec 2026). 30: longer than any dropout with balls behind the gate on
     * 19429's bench of 6 Dec 2026 (up to about 25 s). NaN or not positive: no escape.
     */
    public static double latchGateBallEscapeS = 30.0;

    /**
     * With the beam behind the gate ({@link #throatBehindGate}): a volley's counted last shot
     * ({@code LaunchCards.launchAllEndAfterShots}) that comes with the beam clear less than this is early, a
     * miscounted shot with the last ball still at the gate or on its way to the wheels, and the feed goes on until
     * the beam has been clear {@link #gateClearEmptyS} (19429, 1 Dec 2026: the counter reached 4 with 3 out and the
     * robot drove off as the 4th left). A true last shot comes 0.38 to 0.41 s after the beam clears (see
     * {@link #gateClearEmptyS}), so it ends the feed at once. Longer than the beam's clear flickers under a waiting
     * ball (at most 0.07 s on the 1 Dec bench). 0.3 s.
     */
    public static double countedEndClearS = 0.3;

    /**
     * With the beam behind the gate ({@link #throatBehindGate}): the beam blocked again after being clear this long,
     * with a shot already out, is a late ball reaching the gate (19429, 1 Dec 2026 22:28: the 4th ball of the third
     * volley arrived 2.16 s into the feed and the 2.4 s timer closed the gate on it). Longer than the gaps between
     * the touching balls of one volley (20 to 60 ms) and the beam's flicker under a waiting ball (at most 0.07 s).
     * 0.15 s.
     */
    public static double lateBallGapS = 0.15;

    /**
     * A late ball ({@link #lateBallGapS}) has this long from reaching the gate before a volley's set time may end
     * the feed: its trip from the beam to the wheels (0.38 to 0.41 s, 1 Dec) and some. 0.6 s.
     */
    public static double lateBallGraceS = 0.6;

    /** The most late balls may stretch a volley past its set time, seconds. 1.2 s (two late balls). */
    public static double lateBallMaxS = 1.2;

    /**
     * The white "empty" light ({@code Robot.laneEmptyByBeam}) also waits this long after the entrance
     * colour sensor last saw a piece, seconds: how long an intaken ball takes to roll from that sensor to
     * the gate beam, while the beam is still clear. The sensor's live reading, not the lane count, which
     * is slow and misses pieces (mentor, 29 Nov 2026). <b>Not measured</b>: today's slow-motion 4-ball
     * check gives it.
     */
    public static double entranceToGateS = 1.0;

    /**
     * The receiver reads LOW when its beam is broken: true for the Adafruit 2167/2168 (open
     * collector, the hub's pull-up). A beam that reads the other way: false, in Panels, then here.
     */
    public static boolean brokenReadsLow = true;

    /**
     * Readings a break must last to be a piece ({@link BeamBreak}). 2: a piece blocks the beam six
     * to a dozen loops (#505); one reading is noise. <b>Bench-check</b> ({@code doc/robot-todo.md}).
     */
    public static int minBlockedReads = 2;

    /**
     * After a ball, a throat quiet this long with the lane not holding a piece is the lane run dry:
     * the volley ends ({@link FeedWatch}). 0.9 s: balls leave about 0.45 s apart (311 Auto feeds,
     * 12 to 21 Nov 2026), so two missed beats. <b>Not measured on a beam.</b>
     */
    public static double quietS = 0.9;

    /**
     * No ball through the throat this long after the gate opened is an empty lane, or a stuck one
     * if the lane says it holds a piece. 1.5 s: the first ball took 0.58 to 0.93 s from the gate to
     * the wheels at Belding (7 Nov 2026), slower from a standstill.
     */
    public static double firstBallWithinS = 1.5;

    /** The throat beam broken this long is a ball stuck there: a piece passes in 120 to 250 ms (#505). */
    public static double jamBlockedS = 0.5;

    /** With the lane holding a piece, no ball this long after the last is a stuck feed. */
    public static double stuckGapS = 1.2;

    private final DigitalChannel throatChannel;
    private final DigitalChannel laneChannel;
    private final DigitalChannel intakeFrontChannel;
    private final DigitalChannel intakeBackChannel;
    private final BeamBreak intakeFront = new BeamBreak();
    private final BeamBreak intakeBack = new BeamBreak();
    private final BeamBreak throat = new BeamBreak();
    private final BeamBreak lane = new BeamBreak();
    private final FeedWatch teleOpWatch = new FeedWatch();
    private final String atInit;

    private BooleanSupplier gateOpen = () -> false;
    private BooleanSupplier launcherAtSpeed = () -> false;
    private BooleanSupplier ejecting = () -> false;
    /** {@link #latchGateBall}'s latch: a ball at the gate since the beam held one, until the gate opens or an eject. */
    private boolean gateBallLatched;
    /** When the latch last let go, ms ({@code System.nanoTime}); never yet: Long.MIN_VALUE. */
    private long latchReleasedMs = Long.MIN_VALUE;
    /** The latch's last change, for the log ({@link #takeGateLatchChange}); null when none is waiting. */
    private String latchChange;
    private Supplier<FeedWatch.Lane> laneHolds = () -> FeedWatch.Lane.UNKNOWN;
    private boolean started;
    private boolean wasFeeding;
    private boolean stuck;
    private int stuckFeeds;
    private String stuckWhy = "";

    /**
     * Looks up each beam whose switch is on, and only those. A switch on with no such device in
     * the active configuration fails here with what to add, rather than running without it.
     */
    public BeamBreakSubsystem(HardwareMap hardwareMap) {
        throatChannel = throatFitted ? lookUp(hardwareMap, DeviceNames.GATE_BEAM, "throatFitted") : null;
        laneChannel = laneFitted ? lookUp(hardwareMap, DeviceNames.LANE_BEAM, "laneFitted") : null;
        intakeFrontChannel = intakeFrontFitted
                ? lookUp(hardwareMap, DeviceNames.INTAKE_FRONT_BEAM, "intakeFrontFitted") : null;
        intakeBackChannel = intakeBackFitted
                ? lookUp(hardwareMap, DeviceNames.INTAKE_BACK_BEAM, "intakeBackFitted") : null;
        atInit = (throatChannel == null ? "throat beam not fitted"
                : throatBehindGate ? "throat beam fitted, behind the gate" : "throat beam fitted")
                + ", " + (laneChannel == null ? "lane beam not fitted" : "lane beam fitted")
                + (intakeFrontChannel == null ? "" : ", intake front beam fitted (logged only)")
                + (intakeBackChannel == null ? "" : ", intake back beam fitted (logged only)");
    }

    private static DigitalChannel lookUp(HardwareMap hardwareMap, String name, String switchName) {
        DigitalChannel channel = hardwareMap.tryGet(DigitalChannel.class, name);
        if (channel == null) {
            throw new IllegalStateException("BeamBreakSubsystem." + switchName + " is on, but the active"
                    + " configuration has no DigitalDevice \"" + name + "\". Add <DigitalDevice name=\"" + name
                    + "\" port=\"N\" /> to the robot's XML (full TeamCode install, Activate), or turn the"
                    + " switch off in RobotDifferences.");
        }
        return channel;
    }

    /** Whether the beam named {@code name} ({@link DeviceNames#GATE_BEAM} or {@code LANE_BEAM}) has its switch on. */
    public static boolean fitted(String name) {
        if (DeviceNames.GATE_BEAM.equals(name)) return throatFitted;
        if (DeviceNames.LANE_BEAM.equals(name)) return laneFitted;
        if (DeviceNames.INTAKE_FRONT_BEAM.equals(name)) return intakeFrontFitted;
        if (DeviceNames.INTAKE_BACK_BEAM.equals(name)) return intakeBackFitted;
        return false;
    }

    /** The switch for the beam named {@code name}, for Check: Hardware. */
    public static String switchName(String name) {
        if (DeviceNames.GATE_BEAM.equals(name)) return "BeamBreakSubsystem.throatFitted";
        if (DeviceNames.LANE_BEAM.equals(name)) return "BeamBreakSubsystem.laneFitted";
        if (DeviceNames.INTAKE_FRONT_BEAM.equals(name)) return "BeamBreakSubsystem.intakeFrontFitted";
        if (DeviceNames.INTAKE_BACK_BEAM.equals(name)) return "BeamBreakSubsystem.intakeBackFitted";
        if (name.endsWith("OtherPin")) return "(none: Bench: Beams reads it)";
        return "(no switch)";
    }

    /**
     * What the TeleOp's stuck-feed watch reads: the gate open, the launcher at speed, and what the
     * lane holds. Wired once by {@code Robot}; until then nothing is ever stuck.
     */
    /** What also lets {@link #latchGateBall}'s latch go besides the gate opening: an eject. Wired once by {@code Robot}. */
    public void releaseGateLatchWhile(BooleanSupplier ejecting) {
        this.ejecting = ejecting;
    }

    /**
     * {@link #latchGateBall}'s latch, one step: off, released (the gate open or an eject), or latched once the beam has
     * been blocked {@code afterMs} (NaN or negative: as 0); held until released, or until the beam has read clear
     * {@code escapeMs} (not positive: never). Pure, so a test can check it.
     */
    static boolean gateLatch(boolean latched, boolean on, boolean released, boolean blocked, double blockedForMs,
                             double afterMs, double clearForMs, double escapeMs) {
        if (!on || released) return false;
        if (latched && !blocked && escapeMs > 0 && clearForMs >= escapeMs) return false;
        return latched || (blocked && blockedForMs >= (afterMs > 0 ? afterMs : 0.0));
    }

    /** Whether {@link #latchGateBall} holds a ball at the gate now. False with the switch off or no gate beam. */
    public boolean gateBallLatched() {
        return gateBallLatched;
    }

    public void watchFeeds(BooleanSupplier gateOpen, BooleanSupplier launcherAtSpeed, Supplier<FeedWatch.Lane> lane) {
        this.gateOpen = gateOpen;
        this.launcherAtSpeed = launcherAtSpeed;
        this.laneHolds = lane;
    }

    @Override
    public void initialize() {
        if (throatChannel != null) throatChannel.setMode(DigitalChannel.Mode.INPUT);
        if (laneChannel != null) laneChannel.setMode(DigitalChannel.Mode.INPUT);
        if (intakeFrontChannel != null) intakeFrontChannel.setMode(DigitalChannel.Mode.INPUT);
        if (intakeBackChannel != null) intakeBackChannel.setMode(DigitalChannel.Mode.INPUT);
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public void update() {
        long nowMs = System.nanoTime() / 1_000_000L;
        if (throatChannel != null) throat.step(nowMs, broken(throatChannel.getState()), minBlockedReads);
        if (laneChannel != null) lane.step(nowMs, broken(laneChannel.getState()), minBlockedReads);
        if (intakeFrontChannel != null) intakeFront.step(nowMs, broken(intakeFrontChannel.getState()), minBlockedReads);
        if (intakeBackChannel != null) intakeBack.step(nowMs, broken(intakeBackChannel.getState()), minBlockedReads);
        stepGateLatch(nowMs);
        watchFeed(nowMs / 1000.0);
    }

    private void stepGateLatch(long nowMs) {
        boolean on = latchGateBall && throatChannel != null && throatBehindGate;
        boolean released = gateOpen.getAsBoolean() || ejecting.getAsBoolean();
        boolean was = gateBallLatched;
        double escapeMs = Double.isNaN(latchGateBallEscapeS) ? 0.0 : latchGateBallEscapeS * 1000.0;
        gateBallLatched = gateLatch(was, on, released, throat.blocked(), throat.blockedForMs(),
                Double.isNaN(latchGateBallAfterS) ? 0.0 : latchGateBallAfterS * 1000.0, throat.clearForMs(), escapeMs);
        if (was && !gateBallLatched) {
            latchReleasedMs = nowMs;
            latchChange = !on ? null : gateOpen.getAsBoolean() ? "released: the gate opened"
                    : ejecting.getAsBoolean() ? "released: an eject"
                    : String.format(Locale.US, "released: the beam read clear %.0f s (escape)", latchGateBallEscapeS);
        } else if (!was && gateBallLatched) {
            latchChange = String.format(Locale.US, "latched: a ball held %.1f s", throat.blockedForMs() / 1000.0);
        }
    }

    /**
     * What {@link #latchGateBall}'s latch did since the last call ("latched: ...", "released: ..."), for the match log;
     * null when nothing changed. Clears it.
     */
    public String takeGateLatchChange() {
        String change = latchChange;
        latchChange = null;
        return change;
    }

    private static boolean broken(boolean high) {
        return brokenReadsLow != high;
    }

    /** The stuck-feed watch, for the Match page and the match log; it moves nothing. */
    private void watchFeed(double nowS) {
        boolean feeding = throatChannel != null && started && gateOpen.getAsBoolean();
        if (feeding && !wasFeeding) teleOpWatch.start(nowS, throat.passes());
        if (!feeding) {
            teleOpWatch.stop();
            stuck = false;
        } else if (launcherAtSpeed.getAsBoolean()) {
            // A feed the robot holds at the gate on purpose waits for speed; only an at-speed feed sticks.
            // Behind the gate, only a lane jam sticks (EMPTY is the Auto's to act on, not an alert).
            FeedWatch.Verdict verdictNow = throatBehindGate
                    ? teleOpWatch.stepBehindGate(nowS, throat.clearForMs() / 1000.0, laneHolds.get(), Double.NaN, stuckGapS)
                    : teleOpWatch.step(nowS, throat.passes(), throat.blockedForMs() / 1000.0, laneHolds.get(),
                    Double.NaN, quietS, firstBallWithinS, jamBlockedS, stuckGapS);
            boolean now = verdictNow == FeedWatch.Verdict.STUCK || verdictNow == FeedWatch.Verdict.HELD;
            if (now && !stuck) {
                stuckFeeds++;
                stuckWhy = teleOpWatch.why();
            }
            stuck = now;
        }
        wasFeeding = feeding;
    }

    @Override
    public void stop() {
    }

    /** The throat beam's state and count, or null when it is not fitted. */
    public BeamBreak throat() {
        return throatChannel == null ? null : throat;
    }

    /**
     * The throat beam when it counts balls: fitted and past the gate. Null when it is not fitted or
     * sits behind the gate ({@link #throatBehindGate}), so the launcher keeps the dip count and no
     * ball in it is called held.
     */
    public BeamBreak countingThroat() {
        return throatChannel == null || throatBehindGate ? null : throat;
    }

    /**
     * How long the beam behind the gate has been clear, seconds (0 while a ball is in it), or -1 when
     * there is none: no throat beam, or one past the gate ({@link #throatBehindGate}). Also -1 until the
     * beam has seen a ball this OpMode (broken now, or one pass), so a dead or unplugged beam, which reads
     * clear for ever, never ends a volley early or lights the lane empty: a volley then keeps its shot
     * counter and set time, as on a robot without the beam.
     */
    public double gateClearS() {
        if (throatChannel == null || !throatBehindGate) return -1.0;
        if (gateBallLatched) return 0.0;
        if (!throat.blocked() && throat.passes() == 0) return -1.0;
        double clearMs = throat.clearForMs();
        // A latch that just let go: the beam's clear time counts from then, not from a misaligned dropout before.
        if (latchReleasedMs != Long.MIN_VALUE && !throat.blocked()) {
            clearMs = Math.min(clearMs, System.nanoTime() / 1_000_000L - latchReleasedMs);
        }
        return clearMs / 1000.0;
    }

    /** The lane beam's state, or null when it is not fitted. */
    public BeamBreak lane() {
        return laneChannel == null ? null : lane;
    }

    /** The intake's front beam, or null when it is not fitted. Logged only. */
    public BeamBreak intakeFront() {
        return intakeFrontChannel == null ? null : intakeFront;
    }

    /** The intake's back beam, or null when it is not fitted. Logged only. */
    public BeamBreak intakeBack() {
        return intakeBackChannel == null ? null : intakeBack;
    }

    /** The throat beam is fitted (its switch on and the device found). */
    public boolean throatPresent() {
        return throatChannel != null;
    }

    /** The lane beam is fitted (its switch on and the device found). */
    public boolean lanePresent() {
        return laneChannel != null;
    }

    /**
     * A feed is open, the launcher at speed, and the throat says it is stuck ({@link FeedWatch}):
     * for the Match page. False without the throat beam.
     */
    public boolean feedStuck() {
        return stuck;
    }

    /** Why the feed last stuck, for the match log. */
    public String feedStuckWhy() {
        return stuckWhy;
    }

    /** Feeds that have stuck since this OpMode started. */
    public int stuckFeeds() {
        return stuckFeeds;
    }

    @Override
    public String health() {
        return atInit;
    }

    @Override
    public void describe(Display display) {
        if (throatChannel == null && laneChannel == null && intakeFrontChannel == null && intakeBackChannel == null) {
            display.status("Beam breaks", Display.Level.OK, "not fitted (BeamBreakSubsystem.throatFitted, laneFitted,"
                    + " intakeFrontFitted, intakeBackFitted)");
            return;
        }
        if (throatChannel != null && throatBehindGate) {
            display.status("Gate beam", stuck ? Display.Level.WARN : Display.Level.OK, String.format(Locale.US,
                    "%s%s", throat.blocked() ? "a ball at the gate" : "nothing at the gate",
                    stuck ? " · FEED STUCK: " + stuckWhy : ""));
        } else if (throatChannel != null) {
            display.status("Throat beam", stuck ? Display.Level.WARN : Display.Level.OK, String.format(Locale.US,
                    "%s · %d balls · last blocked %d ms%s", throat.blocked() ? "BROKEN" : "clear", throat.passes(),
                    throat.lastPassBlockedMs(), stuck ? " · FEED STUCK: " + stuckWhy : ""));
        }
        if (laneChannel != null) {
            display.status("Lane beam", Display.Level.OK, lane.blocked()
                    ? String.format(Locale.US, "BROKEN %.0f ms", lane.blockedForMs()) : "clear");
        }
        if (intakeFrontChannel != null) {
            display.status("Intake front beam", Display.Level.OK, intakeFront.blocked()
                    ? String.format(Locale.US, "BROKEN %.0f ms", intakeFront.blockedForMs()) : "clear");
        }
        if (intakeBackChannel != null) {
            display.status("Intake back beam", Display.Level.OK, intakeBack.blocked()
                    ? String.format(Locale.US, "BROKEN %.0f ms", intakeBack.blockedForMs()) : "clear");
        }
    }
}
