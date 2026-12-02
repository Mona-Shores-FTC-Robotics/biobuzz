package org.firstinspires.ftc.teamcode.opmodes.calibration;

import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DigitalChannel;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.opmodes.RobotOpMode;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;

import java.util.Locale;

/**
 * Bench: Beams. Every beam break on one screen: the intake's front and back beams and the gate beam, each
 * BROKEN or clear, with its breaks (mentor, 1 Dec 2026). A beam not in the active configuration shows as not
 * installed; nothing fails for it.
 *
 * <ol>
 *   <li>INIT already reads the beams: wave a hand or a ball through each and watch it go BROKEN.</li>
 *   <li>PLAY. Cross starts the intake (tap again to stop). Circle, held, ejects.</li>
 *   <li>Feed balls one at a time. When one has come to rest, D-pad up: one more in. Up to 4. D-pad down takes
 *       one back; Triangle: lane emptied, back to 0. Each beam's line then shows how much of the time it was
 *       broken at each count, which is what a FULL rule would be built on.</li>
 *   <li>The sticks drive gently, to rock the robot with balls in.</li>
 * </ol>
 *
 * <p>It looks up the beams itself, by their {@link DeviceNames} names, so it needs no {@code BeamBreakSubsystem}
 * switch. Every break goes to the match log as a "beam" event, with {@code /BeamBench/*} keys every loop.
 *
 * <p>What moves: nothing in INIT. After PLAY only the buttons: the sticks drive, Cross runs the intake inward,
 * Circle backs it out. The NECTAR reject is off here, so nothing runs backwards on its own.
 */
@Utility(name = "Bench: Beams", description = "Every beam break on one screen: broken or clear, and how often at each ball count")
public class BeamBench extends RobotOpMode {

    private static final double FORWARD_SIGN = -1.0;
    private static final double STRAFE_SIGN = -1.0;
    private static final double TURN_SIGN = -1.0;
    private static final double STICK_DEADBAND = 0.05;
    private static final double DRIVE_SPEED = 0.4;
    /** A break shorter than this is a flicker, not a ball: a ball crossing at lane speed blocks a beam 120 ms or more (#505). */
    private static final long FLICKER_MS = 40;

    /** The beams, in the order a ball meets them. */
    private static final String[] LABELS = {"FRONT", "BACK", "GATE"};
    private static final String[] NAMES = {DeviceNames.INTAKE_FRONT_BEAM, DeviceNames.INTAKE_BACK_BEAM, DeviceNames.GATE_BEAM};
    private static final String[] KEYS = {"IntakeFront", "IntakeBack", "Gate"};
    /**
     * Each receiver socket's other signal pin (mentor, 2 Dec 2026: all three read broken and never changed):
     * shown under its beam, so a beam wired to the other pin shows there.
     */
    private static final String[] OTHER_NAMES = {DeviceNames.INTAKE_FRONT_BEAM_OTHER_PIN,
            DeviceNames.INTAKE_BACK_BEAM_OTHER_PIN, DeviceNames.GATE_BEAM_OTHER_PIN};
    /** The channel each name above is read on, for the screen: the code's beam, then the other pin. */
    private static final String[] CHANNELS = {"ch 1", "ch 5", "ch 5"};
    private static final String[] OTHER_CHANNELS = {"ch 0", "ch 4", "ch 4"};

    private final DigitalChannel[] beams = new DigitalChannel[NAMES.length];
    private final BeamSpotTally[] tallies = new BeamSpotTally[NAMES.length];
    private final DigitalChannel[] others = new DigitalChannel[NAMES.length];
    private final boolean[] otherBroken = new boolean[NAMES.length];
    private final int[] otherChanges = new int[NAMES.length];
    private int truth;
    private boolean intakeOn;
    private boolean crossWas, upWas, downWas, triangleWas;

    @Override
    protected void onInit() {
        for (int i = 0; i < NAMES.length; i++) {
            beams[i] = hardwareMap.tryGet(DigitalChannel.class, NAMES[i]);
            if (beams[i] != null) beams[i].setMode(DigitalChannel.Mode.INPUT);
            tallies[i] = new BeamSpotTally();
            others[i] = hardwareMap.tryGet(DigitalChannel.class, OTHER_NAMES[i]);
            if (others[i] != null) others[i].setMode(DigitalChannel.Mode.INPUT);
            log.event("beam bench: " + LABELS[i] + " " + (beams[i] == null ? "not installed" : "found"));
        }
        // The bench takes every piece in: no NECTAR reject, which would otherwise run the intake backwards on
        // its own. Nothing here feeds (the gate stays shut), and nothing here is a match.
        robot.intake.rejectWhile(() -> false);
        robot.intake.holdOffWhile(() -> false);
        driver.note("Cross (tap)", "Intake on / off");
        driver.note("Circle (hold)", "Eject");
        driver.note("D-pad up / down", "Balls in the lane: one more / one fewer");
        driver.note("Triangle", "Lane emptied: back to 0");
        driver.note("Sticks", "Drive gently, to rock the robot");
    }

    @Override
    protected void onInitLoop() {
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
            log.event("beam bench: intake " + (intakeOn ? "on" : "off"));
        }
        if (gamepad1.circle) {
            robot.intake.eject();
        } else if (intakeOn) {
            robot.intake.intake();
        } else {
            robot.intake.idle();
        }

        if (gamepad1.dpad_up && !upWas && truth < BeamSpotTally.MAX_IN) setTruth(truth + 1);
        if (gamepad1.dpad_down && !downWas && truth > 0) setTruth(truth - 1);
        if (gamepad1.triangle && !triangleWas) setTruth(0);
        crossWas = gamepad1.cross;
        upWas = gamepad1.dpad_up;
        downWas = gamepad1.dpad_down;
        triangleWas = gamepad1.triangle;

        read();
        for (int i = 0; i < NAMES.length; i++) {
            if (beams[i] == null) continue;
            BeamSpotTally t = tallies[i];
            if (t.breakEndedThisStep()) {
                log.event(String.format(Locale.US, "beam %s: break %d ms at %d in%s", LABELS[i], t.lastBreakMs(), truth,
                        t.lastBreakMs() < FLICKER_MS ? " (flicker)" : ""));
            }
            log.put("/BeamBench/" + KEYS[i] + "Broken", t.broken() ? 1 : 0);
            if (others[i] != null) log.put("/BeamBench/" + KEYS[i] + "OtherPinBroken", otherBroken[i] ? 1 : 0);
        }
        log.put("/BeamBench/Truth", truth);
        show();
    }

    /** One reading of each beam, once a loop (the bulk read holds it). */
    private void read() {
        long nowMs = System.nanoTime() / 1_000_000L;
        for (int i = 0; i < NAMES.length; i++) {
            if (beams[i] != null) {
                tallies[i].step(nowMs, BeamBreakSubsystem.brokenReadsLow != beams[i].getState(), truth, FLICKER_MS);
            }
            if (others[i] != null) {
                boolean broken = BeamBreakSubsystem.brokenReadsLow != others[i].getState();
                if (broken != otherBroken[i]) {
                    otherChanges[i]++;
                    log.event("beam bench: " + LABELS[i] + " other pin " + (broken ? "blocked" : "clear"));
                }
                otherBroken[i] = broken;
            }
        }
    }

    private void setTruth(int next) {
        truth = next;
        log.event("beam bench: " + truth + " in");
    }

    @Override
    protected void onStop() {
        robot.intake.idle();
        for (int i = 0; i < NAMES.length; i++) {
            if (beams[i] != null) log.event("beam bench " + LABELS[i] + " summary: " + shares(tallies[i]));
        }
    }

    private void show() {
        display.section("Bench: Beams");
        for (int i = 0; i < NAMES.length; i++) {
            if (beams[i] == null) {
                display.line(Display.huge(LABELS[i] + ": none", Display.Level.WARN));
                display.line("<small>not installed: no \"" + NAMES[i] + "\" in this config</small>");
                continue;
            }
            BeamSpotTally t = tallies[i];
            // One word a person reads from across the pit: BLOCKED in green (a ball is there), clear in plain.
            display.line(Display.huge(LABELS[i] + ": " + (t.broken() ? "BLOCKED" : "clear"),
                    t.broken() ? Display.Level.OK : null));
            if (others[i] != null) {
                // The socket's other pin: if this one follows your hand and the line above does not, the
                // signal wire is on this pin.
                display.line(String.format(Locale.US, "<big><b>other pin (%s): %s</b></big> · %d changes · main pin (%s) %d breaks",
                        OTHER_CHANNELS[i], otherBroken[i] ? "BLOCKED" : "clear", otherChanges[i], CHANNELS[i], t.breaks()));
            }
            display.line(String.format(Locale.US, "<small>%d breaks · last %s · %d flickers · %d with lane empty</small>",
                    t.breaks(), ms(t.lastBreakMs()), t.flickers(), t.emptyBreaks()));
            display.line("<small>Broken by balls in: " + shares(t) + "</small>");
        }
        display.line(String.format(Locale.US, "%d in (you say) · intake %s · colour sensor %s",
                truth, intakeOn ? "ON" : "off", robot.colorSensor.full() ? "FULL" : "not full"));
        display.line("<small>Cross intake · D-pad up when a ball has come to rest · Triangle emptied · Circle eject"
                + " · sticks rock it</small>");
    }

    /** The broken share at each count, 0 to 4 in. */
    private static String shares(BeamSpotTally t) {
        StringBuilder b = new StringBuilder();
        for (int n = 0; n <= BeamSpotTally.MAX_IN; n++) {
            double share = t.brokenShare(n);
            if (n > 0) b.append(" · ");
            b.append(n).append(": ").append(Double.isNaN(share) ? "-" : String.format(Locale.US, "%.0f%%", share * 100));
        }
        return b.toString();
    }

    private static String ms(long v) {
        return v < 0 ? "-" : v + " ms";
    }

    private static double deadband(double v) {
        return Math.abs(v) < STICK_DEADBAND ? 0.0 : v;
    }
}
