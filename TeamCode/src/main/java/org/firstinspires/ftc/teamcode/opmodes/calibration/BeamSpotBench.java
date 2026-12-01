package org.firstinspires.ftc.teamcode.opmodes.calibration;

import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DigitalChannel;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.opmodes.RobotOpMode;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;

import java.util.Locale;

/**
 * Bench: Beam Spot. Where should a beam break go? (mentor, 1 Dec 2026: a beam mounted where we drew it may be
 * torn off by a NECTAR, so try spots by hand before any CAD.) One beam, wired as {@code laneBeam}, is held or
 * taped at a candidate spot; the robot runs its intake as in a match, and this shows and logs what the beam sees
 * there.
 *
 * <p>What a good spot looks like, for the lane's FULL: broken nearly all the time with 4 in, clear nearly all the
 * time with 3 or fewer, every POLLEN and every NECTAR that passes breaks it, and nothing breaks it with the lane
 * empty and the intake running.
 *
 * <ol>
 *   <li>Wire the receiver's signal to a Control Hub digital channel and declare it as {@code laneBeam} in the
 *       robot's XML (full TeamCode install, Activate). It needs no {@code BeamBreakSubsystem} switch: this bench
 *       reads it itself, and nothing else does while {@code laneFitted} is off. It refuses to start without it.</li>
 *   <li>Fix the beam at a spot. D-pad left / right: the spot's number (write down what each number is). A new
 *       number starts that spot's tally afresh; the old one's summary goes to the log.</li>
 *   <li>PLAY. Cross starts the intake (tap again to stop). Circle, held, ejects. Run it empty first: any break
 *       now is something other than a ball.</li>
 *   <li>Feed balls one at a time, POLLEN and NECTAR both. When one has come to rest, D-pad up: one more in. Up
 *       to 4. D-pad down takes one back; Triangle: lane emptied, back to 0.</li>
 *   <li>The sticks drive gently, to rock the robot with balls in.</li>
 * </ol>
 *
 * <p>Every break (its length, the count it came at) and each spot's summary go to the match log as "beam spot"
 * events, with {@code /BeamSpot/*} keys every loop, beside the colour sensor's own, so a session can read them.
 *
 * <p>What moves: nothing in INIT, which already reads the beam (tape it in place there). After PLAY the turret
 * holds where it is (Triangle 1 s in INIT first, to drop a carried zero), and only the buttons move anything: the
 * sticks drive, Cross runs the intake roller, the star wheels, the prefeed and the corner wheels inward, Circle
 * backs them out. The NECTAR reject is off here, so nothing runs backwards on its own.
 *
 * <p>Like {@code LaneFullBench} it runs the whole robot. It looks up its beam itself, as {@code CornerWheelBench}
 * looks up its servos, so it runs before a robot has a beam's {@code RobotDifferences} line; a missing device
 * stops it with what to add.
 */
@Utility(name = "Bench: Beam Spot", description = "Hold a beam break at a spot, run balls: does it see 4, and only 4, and nothing else?")
public class BeamSpotBench extends RobotOpMode {

    private static final double FORWARD_SIGN = -1.0;
    private static final double STRAFE_SIGN = -1.0;
    private static final double TURN_SIGN = -1.0;
    private static final double STICK_DEADBAND = 0.05;
    private static final double DRIVE_SPEED = 0.4;
    /** A break shorter than this is a flicker, not a ball: a ball crossing at lane speed blocks a beam 120 ms or more (#505). */
    private static final long FLICKER_MS = 40;
    private static final int MAX_SPOT = 9;

    private final BeamSpotTally tally = new BeamSpotTally();
    private final String[] spotSummary = new String[MAX_SPOT + 1];
    private DigitalChannel beam;
    private int spot = 1;
    private int truth;
    private boolean intakeOn;
    private boolean crossWas, upWas, downWas, leftWas, rightWas, triangleWas;

    @Override
    protected void onInit() {
        beam = hardwareMap.tryGet(DigitalChannel.class, DeviceNames.LANE_BEAM);
        if (beam == null) {
            throw new IllegalStateException("Bench: Beam Spot reads the beam as \"" + DeviceNames.LANE_BEAM
                    + "\", and the active configuration has none. Add <DigitalDevice name=\"" + DeviceNames.LANE_BEAM
                    + "\" port=\"N\" /> (N: the receiver's digital channel) inside the Control Hub's <LynxModule> in"
                    + " the robot's XML, full TeamCode install, Activate.");
        }
        beam.setMode(DigitalChannel.Mode.INPUT);
        // The bench takes every piece in: no NECTAR reject. A bench run has no Auto's NECTAR choice, so the
        // colour sensor would otherwise spit out every NECTAR (keepOwnNectarByDefault off), running the roller,
        // stars and prefeed backwards on their own, and the NECTAR this bench is for would never reach the
        // beam. Nothing here feeds (the gate stays shut), and nothing here is a match.
        robot.intake.rejectWhile(() -> false);
        robot.intake.holdOffWhile(() -> false);
        driver.note("D-pad left / right", "Spot number");
        driver.note("Cross (tap)", "Intake on / off");
        driver.note("Circle (hold)", "Eject");
        driver.note("D-pad up / down", "Balls in the lane: one more / one fewer");
        driver.note("Triangle", "Lane emptied: back to 0");
        driver.note("Sticks", "Drive gently, to rock the robot");
    }

    @Override
    protected void onInitLoop() {
        if (gamepad1.dpad_left && !leftWas) setSpot(spot - 1);
        if (gamepad1.dpad_right && !rightWas) setSpot(spot + 1);
        leftWas = gamepad1.dpad_left;
        rightWas = gamepad1.dpad_right;
        read();
        show();
    }

    @Override
    protected void onLoop() {
        robot.drive.drive(
                deadband(gamepad1.left_stick_y) * FORWARD_SIGN * DRIVE_SPEED,
                deadband(gamepad1.left_stick_x) * STRAFE_SIGN * DRIVE_SPEED,
                deadband(gamepad1.right_stick_x) * TURN_SIGN * DRIVE_SPEED);

        if (gamepad1.cross && !crossWas) {
            intakeOn = !intakeOn;
            log.event("beam spot: intake " + (intakeOn ? "on" : "off"));
        }
        if (gamepad1.circle) {
            robot.intake.eject();
        } else if (intakeOn) {
            robot.intake.intake();
        } else {
            robot.intake.idle();
        }

        if (gamepad1.dpad_left && !leftWas) setSpot(spot - 1);
        if (gamepad1.dpad_right && !rightWas) setSpot(spot + 1);
        if (gamepad1.dpad_up && !upWas && truth < BeamSpotTally.MAX_IN) setTruth(truth + 1);
        if (gamepad1.dpad_down && !downWas && truth > 0) setTruth(truth - 1);
        if (gamepad1.triangle && !triangleWas) setTruth(0);
        crossWas = gamepad1.cross;
        upWas = gamepad1.dpad_up;
        downWas = gamepad1.dpad_down;
        leftWas = gamepad1.dpad_left;
        rightWas = gamepad1.dpad_right;
        triangleWas = gamepad1.triangle;

        read();
        if (tally.breakEndedThisStep()) {
            log.event(String.format(Locale.US, "beam spot %d: break %d ms at %d in%s", spot, tally.lastBreakMs(), truth,
                    tally.lastBreakMs() < FLICKER_MS ? " (flicker)" : ""));
        }
        log.put("/BeamSpot/Broken", tally.broken() ? 1 : 0);
        log.put("/BeamSpot/Spot", spot);
        log.put("/BeamSpot/Truth", truth);
        show();
    }

    /** One reading of the beam, once a loop (the bulk read holds it). */
    private void read() {
        boolean high = beam.getState();
        tally.step(System.nanoTime() / 1_000_000L, BeamBreakSubsystem.brokenReadsLow != high, truth, FLICKER_MS);
    }

    private void setTruth(int next) {
        truth = next;
        log.event("beam spot " + spot + ": " + truth + " in");
    }

    private void setSpot(int next) {
        int clamped = Math.max(1, Math.min(MAX_SPOT, next));
        if (clamped == spot) return;
        spotSummary[spot] = summary();
        log.event("beam spot " + spot + " summary: " + spotSummary[spot]);
        spot = clamped;
        tally.reset();
        log.event("beam spot: now spot " + spot);
    }

    /** One line: the broken share at each count, then the breaks. */
    private String summary() {
        StringBuilder b = new StringBuilder();
        for (int n = 0; n <= BeamSpotTally.MAX_IN; n++) {
            double share = tally.brokenShare(n);
            b.append(n).append(" in ").append(Double.isNaN(share) ? "-" : String.format(Locale.US, "%.0f%%", share * 100)).append(" · ");
        }
        return b.append(String.format(Locale.US, "%d breaks, %d flickers, %d empty", tally.breaks(), tally.flickers(),
                tally.emptyBreaks())).toString();
    }

    @Override
    protected void onStop() {
        robot.intake.idle();
        log.event("beam spot " + spot + " summary: " + summary());
    }

    private void show() {
        display.section("Bench: Beam Spot " + spot);
        display.line(String.format(Locale.US, "<big><b>%s</b></big>%s · %d in (you say) · intake %s",
                tally.broken() ? "BROKEN" : "clear",
                tally.broken() ? String.format(Locale.US, " %d ms", tally.brokenForMs()) : "",
                truth, intakeOn ? "ON" : "off"));
        display.line(String.format(Locale.US, "Breaks %d · last %s · shortest %s · longest %s",
                tally.breaks(), ms(tally.lastBreakMs()), ms(tally.shortestMs()), ms(tally.longestMs())));
        display.status("Lane empty", tally.emptyBreaks() == 0 ? Display.Level.OK : Display.Level.WARN,
                tally.emptyBreaks() == 0 ? "nothing broke it" : tally.emptyBreaks() + " breaks with no ball: something else crosses it");
        display.status("Flickers", tally.flickers() == 0 ? Display.Level.OK : Display.Level.WARN,
                tally.flickers() + " under " + FLICKER_MS + " ms");
        display.section("Broken, by balls in (FULL wants 4 only)");
        for (int n = 0; n <= BeamSpotTally.MAX_IN; n++) {
            double share = tally.brokenShare(n);
            display.line(Double.isNaN(share) ? n + " in: no time yet"
                    : String.format(Locale.US, "%d in: broken %.0f%% of %.1f s", n, share * 100, tally.secondsAt(n)));
        }
        display.line(String.format(Locale.US, "Colour sensor: %s", robot.colorSensor.full() ? "FULL" : "not full"));
        for (int s = 1; s <= MAX_SPOT; s++) {
            if (spotSummary[s] != null && s != spot) display.line("<small>Spot " + s + ": " + spotSummary[s] + "</small>");
        }
        display.line("<small>D-pad left/right spot · Cross intake · D-pad up when a ball has come to rest · Triangle"
                + " emptied · Circle eject · sticks rock it</small>");
    }

    private static String ms(long v) {
        return v < 0 ? "-" : v + " ms";
    }

    private static double deadband(double v) {
        return Math.abs(v) < STICK_DEADBAND ? 0.0 : v;
    }
}
