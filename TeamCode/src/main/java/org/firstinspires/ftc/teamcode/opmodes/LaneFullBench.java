package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreak;
import org.firstinspires.ftc.teamcode.subsystems.ColorSensorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FifthByBeams;
import org.firstinspires.ftc.teamcode.subsystems.LaneFull;

import java.util.Locale;

/**
 * Bench: Lane Full. Is the lane's "full" right on this robot? (mentor, 30 Nov 2026: in the Autos of
 * 29 Nov the full rule called short loads full and full loads short, and nobody could say why.)
 *
 * <p>The whole robot runs as in a match, so the intake, prefeed and the full hold behave as they do
 * there. A person feeds balls in by hand and tells the bench how many are really in the lane; the
 * bench keeps, for each count, whether the full rule said FULL and the longest a ball sat under the
 * entrance sensor. The answer it is after: FULL at 4 every time, and never at 1 to 3.
 *
 * <ol>
 *   <li>PLAY. Cross starts the intake (tap again to stop). Circle, held, ejects.</li>
 *   <li>Feed one ball. When it has come to rest, D-pad up: "1 in". Feed the next, D-pad up again,
 *       up to 4. D-pad down takes one back if you miscounted.</li>
 *   <li>Empty the lane (Circle, or by hand), Triangle: back to 0. Repeat five or more times.</li>
 *   <li>The sticks drive gently: with 4 in, drive and stop hard to see whether the 4th ball rolls off
 *       the sensor (the Autos' FLOWER picks rock the robot back and forth).</li>
 * </ol>
 *
 * <p>With the full-spot sensor calling full ({@code ColorSensorSubsystem.fullSpotCallsFull}, 19429), FULL is the full spot's and each
 * count also tallies what the entrance sensor alone said, so one session compares the two.
 *
 * <p>Every count, with what the rule said, goes to the match log as a "lane bench" event, beside the
 * log's own "/Lane" keys and each ball's dwell, so a session can read the result.
 */
@Utility(name = "Bench: Lane Full", description = "Feed balls by hand, tell it how many are in: does the lane read FULL at 4 and only at 4?")
@Configurable
public class LaneFullBench extends RobotOpMode {

    /**
     * A 5th by the intake beams ({@link FifthByBeams}) is backed out, on this bench only (mentor, 7 Dec 2026: try it here
     * before any match OpMode does): the roller and the stars run out at these powers for at least
     * {@link #fifthOutMinS}, then until the front beam clears, at most {@link #fifthOutMaxS}. Off: log only, as everywhere else.
     */
    public static boolean backOutFifth = true;
    public static double fifthOutRollerPower = 0.6;
    /** 0: the stars stop, so the 4th is not pulled out with the 5th. */
    public static double fifthOutStarsPower = 0.0;
    public static double fifthOutMinS = 0.3;
    public static double fifthOutMaxS = 1.0;

    private static final double FORWARD_SIGN = -1.0;
    private static final double STRAFE_SIGN = -1.0;
    private static final double TURN_SIGN = -1.0;
    private static final double STICK_DEADBAND = 0.05;
    /** Gentle: this is for rocking the robot, not driving it anywhere. */
    private static final double DRIVE_SPEED = 0.4;
    /** The lane holds four. */
    static final int MAX_IN = 4;

    /** Per count 1..4: samples taken, and of those how many the rule said FULL. */
    private final int[] samples = new int[MAX_IN + 1];
    private final int[] fullSeen = new int[MAX_IN + 1];
    /** Of those, how many the full-spot sensor saw a ball under it at some point: where should a second sensor be? */
    private final int[] fullSpotSeen = new int[MAX_IN + 1];
    /** Of those, how many the entrance sensor alone said FULL: with the full-spot sensor calling full, to compare. */
    private final int[] entranceSeen = new int[MAX_IN + 1];
    /** Per count, the longest a ball sat under the sensor while taking in, ms, over all samples. */
    private final double[] longestHoldMs = new double[MAX_IN + 1];

    /** How many balls the person says are in the lane now. */
    private int truth;
    /** While at this count: the rule said FULL at some point, and the longest hold. */
    private boolean fullNow;
    private boolean entranceNow;
    private boolean fullSpotNow;
    private double holdNowMs;

    private boolean intakeOn;
    private final FifthByBeams fifth = new FifthByBeams();
    private long fifthOutStartMs = -1;
    private int fifthsSeen, fifthsOut;
    private boolean crossWas, upWas, downWas, triangleWas;
    private String lastSample = "none yet";

    @Override
    protected void onInit() {
        driver.note("Cross (tap)", "Intake on / off");
        driver.note("Circle (hold)", "Eject");
        driver.note("(by itself)", "A 5th at the intake beams is backed out (backOutFifth)");
        driver.note("D-pad up / down", "Balls in the lane: one more / one fewer");
        driver.note("Triangle", "Lane emptied: back to 0");
        driver.note("Sticks", "Drive gently, to rock the robot");
    }

    @Override
    protected void onInitLoop() {
        show();
    }

    @Override
    protected void onLoop() {
        // The bench never aims: the turret stays limp, so people can work on it while the bench runs.
        robot.turret.idle();
        robot.drive.drive(
                deadband(gamepad1.left_stick_y) * FORWARD_SIGN * DRIVE_SPEED,
                deadband(gamepad1.left_stick_x) * STRAFE_SIGN * DRIVE_SPEED,
                deadband(gamepad1.right_stick_x) * TURN_SIGN * DRIVE_SPEED);

        if (gamepad1.cross && !crossWas) {
            intakeOn = !intakeOn;
            log.event("lane bench: intake " + (intakeOn ? "on" : "off"));
        }
        boolean backingOut = stepFifth(System.nanoTime() / 1_000_000L);
        if (gamepad1.circle) {
            robot.intake.eject();
        } else if (backingOut) {
            robot.intake.eject(fifthOutRollerPower, fifthOutStarsPower);
        } else if (intakeOn) {
            robot.intake.intake();
        } else {
            robot.intake.idle();
        }

        LaneFull lane = robot.colorSensor.laneFull();
        fullNow |= robot.colorSensor.full();
        entranceNow |= robot.colorSensor.entranceFull();
        fullSpotNow |= fullSpotPresent();
        holdNowMs = Math.max(holdNowMs, lane.heldWhileIntakingMs());

        if (gamepad1.dpad_up && !upWas && truth < MAX_IN) setTruth(truth + 1, true);
        if (gamepad1.dpad_down && !downWas && truth > 0) setTruth(truth - 1, false);
        if (gamepad1.triangle && !triangleWas) setTruth(0, false);
        crossWas = gamepad1.cross;
        upWas = gamepad1.dpad_up;
        downWas = gamepad1.dpad_down;
        triangleWas = gamepad1.triangle;

        log.put("/LaneBench/Truth", truth);
        show();
    }

    /** One loop of the 5th: whether the intake is backing it out now. */
    private boolean stepFifth(long nowMs) {
        BeamBreak back = robot.beams.intakeBack();
        BeamBreak front = robot.beams.intakeFront();
        if (back == null || front == null) return false;
        fifth.step(nowMs, ColorSensorSubsystem.beamFull(back, ColorSensorSubsystem.intakeBackFullHoldS), front.blocked(),
                ColorSensorSubsystem.fifthFrontHoldS, fifthOutMinS);
        if (fifth.fifthRose()) {
            fifthsSeen++;
            if (backOutFifth && fifthOutStartMs < 0) {
                fifthOutStartMs = nowMs;
                fifthsOut++;
            }
            log.event(String.format(Locale.US, "lane bench: 5th by the intake beams (%d), %s; you say %d in", fifthsSeen,
                    backOutFifth ? "backing it out" : "log only", truth));
        }
        if (fifthOutStartMs < 0) return false;
        if (backingOut(nowMs - fifthOutStartMs, front.blocked(), fifthOutMinS, fifthOutMaxS)) return true;
        log.event(String.format(Locale.US, "lane bench: 5th back-out done after %.2f s, front beam %s", (nowMs - fifthOutStartMs) / 1000.0,
                front.blocked() ? "STILL BLOCKED" : "clear"));
        fifthOutStartMs = -1;
        return false;
    }

    /** A 5th's back-out runs at least {@code minS}, then while the front beam is blocked, at most {@code maxS}. Pure. */
    static boolean backingOut(long sinceMs, boolean frontBlocked, double minS, double maxS) {
        if (sinceMs < 0 || !(sinceMs < maxS * 1000.0)) return false;
        return sinceMs < minS * 1000.0 || frontBlocked;
    }

    /**
     * A new count. Going up, the count before it is a sample: the person has just said one more came
     * in, so what the rule said up to now was said with {@code truth} balls in. Nothing comes after 4,
     * so emptying the lane from 4 (Triangle) records the 4. A correction down, or emptying from fewer,
     * throws the time at the old count away.
     */
    private void setTruth(int next, boolean sample) {
        if ((sample && truth > 0) || (next == 0 && truth == MAX_IN)) {
            record(truth);
        }
        truth = next;
        fullNow = robot.colorSensor.full();
        entranceNow = robot.colorSensor.entranceFull();
        fullSpotNow = fullSpotPresent();
        holdNowMs = robot.colorSensor.laneFull().heldWhileIntakingMs();
        log.event("lane bench: " + truth + " in");
    }

    /** One sample at {@code n} in: what the rule said, and the longest hold, into the tally and the log. */
    private void record(int n) {
        samples[n]++;
        if (fullNow) fullSeen[n]++;
        if (entranceNow) entranceSeen[n]++;
        if (fullSpotNow) fullSpotSeen[n]++;
        longestHoldMs[n] = Math.max(longestHoldMs[n], holdNowMs);
        lastSample = String.format(Locale.US, "%d in: %s, longest hold %.0f ms%s", n, fullNow ? "FULL" : "not full", holdNowMs,
                robot.colorSensor.usesFullSpot() ? " (full spot " + ColorSensorSubsystem.fullSpotRole() + ": it " + (fullSpotNow ? "saw a ball" : "saw none")
                        + "; entrance alone: " + (entranceNow ? "FULL" : "not full") + ")" : "");
        log.event("lane bench: " + lastSample + (verdictRight(n, fullNow) ? "" : " (WRONG)"));
    }

    /** The full-spot sensor sees a piece under it now; false without one. */
    private boolean fullSpotPresent() {
        LaneFull spot = robot.colorSensor.fullSpotLaneFull();
        return spot != null && spot.present();
    }

    /** The rule is right at {@code n} in when it says FULL at 4 and only at 4. */
    static boolean verdictRight(int n, boolean full) {
        return full == (n >= MAX_IN);
    }

    @Override
    protected void onStop() {
        robot.intake.idle();
    }

    private void show() {
        display.section("Bench: Lane Full");
        LaneFull lane = robot.colorSensor.laneFull();
        display.line(String.format(Locale.US, "<big><b>%d in</b></big> (you say) · rule says %s",
                truth, robot.colorSensor.full() ? "<b>FULL</b>" : "not full"));
        display.line(String.format(Locale.US, "Sensor %.3f (piece above %.2f, gone below %.2f) · %s",
                robot.colorSensor.alpha(), ColorSensorSubsystem.presentAbove, ColorSensorSubsystem.leaveBelow,
                lane.present() ? String.format(Locale.US, "ball under it %.0f ms, %.0f ms of it intaking",
                        lane.presentForMs(), lane.heldWhileIntakingMs()) : "nothing under it"));
        if (robot.colorSensor.usesFullSpot()) {
            display.line(String.format(Locale.US, "Full spot (%s) %.3f (ball above %.2f) · %s",
                    ColorSensorSubsystem.fullSpotRole(), robot.colorSensor.fullSpotAlpha(), ColorSensorSubsystem.fullSpotPresentAbove,
                    fullSpotPresent() ? "<b>ball under it</b>" : "nothing under it"));
        }
        display.line(String.format(Locale.US, "Full after %.1f s held · intake %s%s · %.1f A · lane count %d",
                ColorSensorSubsystem.fullHoldS, intakeOn ? "ON" : "off",
                robot.intake.holdingForFull() ? " (holding: full)" : "", robot.intake.currentAmps(),
                robot.colorSensor.lane().count()));
        display.section("Results (FULL should be 4 only)");
        for (int n = 1; n <= MAX_IN; n++) {
            if (samples[n] == 0) {
                display.line(n + " in: no samples yet");
                continue;
            }
            int right = n >= MAX_IN ? fullSeen[n] : samples[n] - fullSeen[n];
            display.status(n + " in", right == samples[n] ? Display.Level.OK : Display.Level.WARN,
                    String.format(Locale.US, "FULL %d of %d · longest hold %.0f ms%s", fullSeen[n], samples[n], longestHoldMs[n],
                            robot.colorSensor.usesFullSpot()
                                    ? String.format(Locale.US, " · full spot saw a ball %d of %d · entrance alone %d of %d",
                                            fullSpotSeen[n], samples[n], entranceSeen[n], samples[n]) : ""));
        }
        display.line("Last: " + lastSample);
        display.line(String.format(Locale.US, "5th by the beams: seen %d, backed out %d%s", fifthsSeen, fifthsOut,
                backOutFifth ? (fifthOutStartMs >= 0 ? " · <b>BACKING OUT</b>" : "") : " (back-out off: log only)"));
        display.line("<small>Cross intake · D-pad up when a ball has come to rest · Triangle when emptied"
                + " (records the 4) · Circle eject · sticks rock it</small>");
    }

    private static double deadband(double v) {
        return Math.abs(v) < STICK_DEADBAND ? 0.0 : v;
    }
}
