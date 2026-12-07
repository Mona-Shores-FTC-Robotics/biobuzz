package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.controls.Action;
import org.firstinspires.ftc.teamcode.controls.Controls;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.controls.IntakeToggle;
import org.firstinspires.ftc.teamcode.controls.LongPress;
import org.firstinspires.ftc.teamcode.subsystems.FeedGateSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LauncherResponse;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;

import java.util.Locale;

/**
 * The launch test for one person with one controller: drive gently, tap the intake on, spin the
 * launcher up, hold fire, and watch the shots count. The whole path runs on the real {@code Robot}
 * with the same subsystems as the match TeleOp, so what is tuned here is what ships.
 *
 * <p><b>The buttons are Basic Drive's operator layout, on gamepad 1</b> (the mentor's call,
 * 1 Nov 2026), so muscle memory carries over: {@link Controls} is built from
 * {@link org.firstinspires.ftc.teamcode.controls.ControlScheme} with gamepad 1 standing in for
 * both pads, and this class never names a button of its own. With the default layout that is
 * Cross launcher on/off, Circle held fires, L1/R1 trim the launch speed, R2 taps the intake on and
 * off ({@link IntakeToggle}: the only change from the match, where it is held), L2 held unjams
 * (and the launcher backs up too, #323), Square toggles the FLOWER stick, and Triangle held
 * {@link BasicDriveTeleOp#RESET_HOLD_MS} switches the turret between LOCKED and AIM, as the
 * operator's Triangle does in a match.
 *
 * <p><b>The turret</b> (mentor, 5 Dec 2026): LOCKED from PLAY, holding home ({@code RobotOpMode}
 * sends it there at PLAY, zeroed as every TeleOp is, {@code TurretZeroPolicy}); AIM follows our
 * CELL with {@link TurretAimer}, the same aim as Basic Drive's: the camera's sighting, or the pose
 * when it is referenced. This OpMode declares no start, so without a carried pose the aim is the
 * camera's alone and holds its last target with no CELL in view. The page leads with the range to
 * our CELL and where it came from, in either mode, and the turret's angle and target. Nothing moves before PLAY: the
 * mode changes only in {@link #onLoop()}. It replaced the gate, prefeed and step-test setup layer
 * that sat on Triangle (mentor, 5 Dec 2026): gate positions are set in Panels
 * ({@code FeedGateSubsystem}), and a spin-up is timed by the launcher button (the launcher logs
 * every spin-up's rise, overshoot and time to at speed).
 *
 * <p><b>The launch speed is the match's</b> (mentor, 6 Dec 2026: no trim to set before a test):
 * when the launcher is switched on it takes the speed Basic Drive would fire at from that range,
 * the speed table's with this robot's offset ({@link LaunchSpeedTable#launchSpeed(double, double)}),
 * and holds it until the launcher is switched on again, so the range seen at that moment is the
 * range of the whole set; with no range, the table's own fallback (the configured speed plus the
 * robot's offset), named as such on the page. The trim is added on top, for this run only.
 *
 * <p><b>There is no interlock:</b> fire runs the feeder whether or not the launcher is at speed
 * or the turret is aimed. The trim uses {@code TeleOpConfig.launcherTrimStepTps}, the same Panels
 * knob as Basic Drive, and is this run's only: nothing configured is changed, so write a speed
 * that works back into {@code RobotDifferences}.
 *
 * <p>Nothing moves before PLAY, as everywhere ({@code Subsystem}): the bindings are polled only
 * after PLAY and the sticks are read only in {@link #onLoop()}.
 */
@Utility(name = "Bench: Launch Test", description = "Practice shooting alone: the operator's buttons on one controller; Triangle held switches the turret between LOCKED and AIM")
public class LaunchTest extends RobotOpMode {

    /** Stick signs as Basic Drive has them: push away is forward, Pedro's +strafe is left, +turn is CCW. */
    private static final double FORWARD_SIGN = -1.0;
    private static final double STRAFE_SIGN = -1.0;
    private static final double TURN_SIGN = -1.0;
    private static final double STICK_DEADBAND = 0.05;

    /** Stick multiplier. Gentle: this is for lining up a shot, not racing. */
    private static final double DRIVE_SPEED = 0.4;

    /** The operator's turret mode: held, LOCKED to AIM and back, as in a match. */
    static final Action TURRET_MODE = Action.TURRET_LOCK;
    /** The operator actions this bench uses, all on gamepad 1 here. */
    static final Action[] NORMAL_LAYER = {
            Action.LAUNCHER_TOGGLE, Action.FIRE, Action.LAUNCHER_TRIM_DOWN, Action.LAUNCHER_TRIM_UP,
            Action.OPERATOR_INTAKE, Action.UNJAM, Action.FLOWER_STICK, TURRET_MODE};

    private TelemetryManager panels;
    private Controls controls;
    private final IntakeToggle intakeToggle = new IntakeToggle();
    /** Added to the base speed for this run, ticks per second. */
    private double trimTps;
    /** The speed the launcher took when switched on, before trim: the match's for that range. */
    private double baseTps = Double.NaN;
    /** The range {@link #baseTps} was taken at, inches; NaN when there was none. */
    private double baseRangeIn = Double.NaN;
    /** Where the turret points: LOCKED holds home, AIM follows our CELL. */
    enum TurretMode { LOCKED, AIM }

    private TurretMode turretMode = TurretMode.LOCKED;
    private TurretAimer aimer;
    private final LongPress turretModeHold = new LongPress(BasicDriveTeleOp.RESET_HOLD_MS);
    /** The page's one-line legend, built once from the layout. */
    private String legend;
    /** Each ball at its own speed, when {@link PerBallSpeed#enabled} (a bench experiment, off by default). */
    private final PerBallSpeed perBall = new PerBallSpeed();
    /** The speed last sent to the launcher by {@link #perBallStep}; NaN forces the next send. */
    private double perBallSentTps = Double.NaN;

    @Override
    protected void onInit() {
        panels = panelsTelemetry();
        // Gamepad 1 is both pads, and everything lists on the one Controls page.
        controls = new Controls(TeleOpConfig.flowerPickButton, gamepad1, gamepad1, driver, driver);

        driver.note("Left stick / right stick X", "Drive, gentle fixed speed");
        aimer = new TurretAimer(robot);

        controls.on(Action.LAUNCHER_TOGGLE).onPress(this::toggleLauncher);
        controls.note(Action.FIRE);
        controls.on(Action.LAUNCHER_TRIM_DOWN).onPress(() -> trim(-1));
        controls.on(Action.LAUNCHER_TRIM_UP).onPress(() -> trim(+1));
        driver.note(controls.input(Action.OPERATOR_INTAKE).label, "Intake on / off (tap)");
        controls.note(Action.UNJAM);
        controls.on(Action.FLOWER_STICK).onPress(robot.flowerStick::toggle);
        controls.note(TURRET_MODE);

        legend = String.format(Locale.US, "<small>Sticks drive · %s launcher · %s fire (hold) · %s / %s launch speed · "
                        + "%s intake on/off (tap) · %s unjam (hold) · %s FLOWER stick · %s held %.1f s turret LOCKED / AIM · "
                        + "Share (Back): controls page</small>",
                label(Action.LAUNCHER_TOGGLE), label(Action.FIRE), label(Action.LAUNCHER_TRIM_DOWN),
                label(Action.LAUNCHER_TRIM_UP), label(Action.OPERATOR_INTAKE), label(Action.UNJAM),
                label(Action.FLOWER_STICK), label(TURRET_MODE), BasicDriveTeleOp.RESET_HOLD_MS / 1000.0);
    }

    private String label(Action action) {
        return controls.input(action).label;
    }

    @Override
    protected void onInitLoop() {
        show();
    }

    /** PLAY: the turret starts LOCKED, holding home (RobotOpMode sent it there). */
    @Override
    protected void onStart() {
        turretMode = TurretMode.LOCKED;
        aimer.off();
        log.event("turret at PLAY: " + turretMode);
    }

    @Override
    protected void onLoop() {
        robot.drive.drive(
                deadband(gamepad1.left_stick_y) * FORWARD_SIGN * DRIVE_SPEED,
                deadband(gamepad1.left_stick_x) * STRAFE_SIGN * DRIVE_SPEED,
                deadband(gamepad1.right_stick_x) * TURN_SIGN * DRIVE_SPEED);
        if (turretModeHold.update(controls.held(TURRET_MODE), System.nanoTime())) {
            toggleTurretMode();
        }
        if (turretMode == TurretMode.AIM) {
            aimer.update(setup.alliance(), TurretAimer.SWITCH_BAND_IN);
        } else {
            // Where a shot would go, without moving the turret: the page's range in LOCKED too.
            aimer.solve(setup.alliance(), TurretAimer.SWITCH_BAND_IN);
        }
        boolean unjam = controls.held(Action.UNJAM);
        boolean fire = controls.held(Action.FIRE);
        // A tap toggles; the toggle is always enabled here (it is the point of a solo test).
        boolean intakeOn = intakeToggle.update(true, controls.held(Action.OPERATOR_INTAKE));
        // The subsystems update after this: the launcher, intake, prefeed and gate read these requests this loop.
        if (unjam) {
            robot.intake.eject();
            robot.feeder.reverse();
        } else {
            if (intakeOn) robot.intake.intake(); else robot.intake.idle();
            boolean pause = perBallStep(fire);
            if (fire && !pause) robot.feeder.feed(); else robot.feeder.idle();
        }
        if (unjam && perBall.firing()) perBall.end();
        show();
    }

    // ------------------------------------------------------------ per-ball speed (bench experiment)

    /**
     * {@link PerBallSpeed}: takes the lane's order at FIRE, sets the launcher to the next ball's speed after
     * each counted launch, and says whether the feeder pauses after a NECTAR (the gate held open meanwhile).
     * Off, it does nothing and returns false.
     */
    private boolean perBallStep(boolean fire) {
        if (!PerBallSpeed.enabled) {
            if (perBall.firing()) perBall.end();
            if (!Double.isNaN(perBallSentTps)) {
                perBallSentTps = Double.NaN;
                robot.launcher.shotLevelFollowsRetarget(false);
                if (robot.launcher.isSpinning()) robot.launcher.spinUp(launchSpeed());
                robot.feedGate.follow();
            }
            return false;
        }
        robot.launcher.shotLevelFollowsRetarget(true);
        double nowS = System.nanoTime() / 1e9;
        int launched = robot.launcher.launched();
        if (fire && !perBall.firing()) {
            perBall.start(robot.colorSensor.lane(), launched);
            log.event(String.format(Locale.US, "per-ball: FIRE, order %s (front first), plain %.0f, NECTAR %.0f, pause %.2f s",
                    perBall.order(), launchSpeed(), launchSpeed() + perBallBoost(), PerBallSpeed.pauseS()));
        } else if (!fire && perBall.firing()) {
            perBall.end();
            log.event("per-ball: FIRE released");
        }
        int counted = perBall.step(launched, nowS);
        if (counted >= 0) {
            log.event(String.format(Locale.US, "per-ball: ball %d counted at %.0f ticks/s (wheels %.0f); next %s",
                    counted + 1, perBallSentTps, robot.launcher.leftTicksPerSecond(),
                    perBall.nextIsNectar(robot.colorSensor.lane()) ? "NECTAR" : "plain"));
        }
        double want = PerBallSpeed.speedFor(perBall.nextIsNectar(robot.colorSensor.lane()), launchSpeed(), perBallBoost());
        if (robot.launcher.isSpinning() && want != perBallSentTps) {
            robot.launcher.spinUp(want);
            perBallSentTps = want;
        }
        boolean pause = perBall.pausing(nowS);
        if (pause) robot.feedGate.hold(FeedGateSubsystem.State.FEEDING); else robot.feedGate.follow();
        log.put("/PerBall/TargetTps", want);
        log.put("/PerBall/NextBall", perBall.firing() ? perBall.nextIndex() + 1 : 0);
        log.put("/PerBall/Pausing", pause ? 1.0 : 0.0);
        return pause;
    }

    /** The NECTAR's boost at the range the launcher took its speed at: the boost rows, as the operator's Cross. */
    private double perBallBoost() {
        return LauncherSubsystem.nectarBoost(baseRangeIn);
    }

    // ------------------------------------------------------------ launcher

    private void toggleLauncher() {
        if (robot.launcher.isSpinning()) {
            robot.launcher.spinDown();
            log.event("launcher: off");
        } else {
            takeBase();
            robot.launcher.spinUp(launchSpeed());
            perBallSentTps = Double.NaN;
            log.event(String.format(Locale.US, "launcher: on at %.0f ticks/s (%s, trim %+.0f)", launchSpeed(),
                    baseNote(baseRangeIn, LaunchSpeedTable.robotOffset()), trimTps));
        }
    }

    /** One trim press: the trim moves a step and a spinning launcher takes the new speed at once. */
    private void trim(int direction) {
        double step = trimStep(TeleOpConfig.launcherTrimStepTps, BasicDriveTeleOp.MAX_LAUNCHER_TRIM_STEP_TPS);
        trimTps = trimmed(trimTps, direction * step, base());
        if (robot.launcher.isSpinning()) {
            robot.launcher.spinUp(launchSpeed());
            perBallSentTps = Double.NaN;
        }
        log.event(String.format(Locale.US, "launcher: trim %+.0f, launch speed %.0f ticks/s", trimTps, launchSpeed()));
    }

    /** The launch speed in force: the base plus this run's trim, never below zero. */
    private double launchSpeed() {
        return launchSpeedFor(base(), trimTps);
    }

    /** Takes the base speed from the range seen now, as Basic Drive would fire from it. */
    private void takeBase() {
        baseRangeIn = Double.isNaN(aimer.aimDeg()) ? Double.NaN : aimer.rangeIn();
        baseTps = baseSpeed(baseRangeIn, LauncherSubsystem.targetTicksPerSecond);
    }

    /** The base taken at the last switch-on; before one, the speed from the range seen now. */
    private double base() {
        if (!Double.isNaN(baseTps)) return baseTps;
        double range = Double.isNaN(aimer.aimDeg()) ? Double.NaN : aimer.rangeIn();
        return baseSpeed(range, LauncherSubsystem.targetTicksPerSecond);
    }

    /**
     * The match's launch speed from {@code rangeIn}, before trim: the speed table's, which carries the
     * robot's offset, else {@code configured} plus that offset, as Basic Drive's. Pure but for the
     * table's statics.
     */
    static double baseSpeed(double rangeIn, double configured) {
        return LaunchSpeedTable.launchSpeed(rangeIn, configured);
    }

    /** Where the base came from, for the page and the log: "table at 52 in, robot +195" or "no range: configured, robot +195". Pure. */
    static String baseNote(double rangeIn, double robotOffset) {
        return Double.isNaN(rangeIn)
                ? String.format(Locale.US, "no range: configured, robot %+.0f", robotOffset)
                : String.format(Locale.US, "table at %.0f in, robot %+.0f", rangeIn, robotOffset);
    }

    /** The Panels trim step, guarded as Basic Drive guards it: NaN or negative is no step, and never past {@code max}. Pure. */
    static double trimStep(double configured, double max) {
        return configured > 0.0 ? Math.min(configured, max) : 0.0;
    }

    /**
     * The trim after a step of {@code delta}, clamped so the launch speed ({@code base + trim}) never
     * goes below zero. A base that is NaN or negative counts as zero. Pure, so a test can check it.
     */
    static double trimmed(double trim, double delta, double base) {
        double b = base > 0.0 ? base : 0.0;
        return Math.max(-b, trim + delta);
    }

    /** {@code base + trim}, never below zero; a NaN or negative base counts as zero. Pure. */
    static double launchSpeedFor(double base, double trim) {
        double b = base > 0.0 ? base : 0.0;
        return Math.max(0.0, b + trim);
    }

    // ------------------------------------------------------------ turret

    /**
     * LOCKED to AIM and back, as Basic Drive's operator Triangle does. Either way a fresh request,
     * which also lets a dropped hold try again. A turret locked forward by config has no mode.
     */
    private void toggleTurretMode() {
        if (TurretSubsystem.lockedForward) {
            log.event("turret: locked forward by config, no AIM");
            return;
        }
        if (turretMode == TurretMode.LOCKED) {
            turretMode = TurretMode.AIM;
            aimer.start();
        } else {
            turretMode = TurretMode.LOCKED;
            aimer.off();
            robot.turret.home();
        }
        log.event("turret " + turretMode + " (" + label(TURRET_MODE) + ")");
        // Felt as well as seen, as in a match: one blip for AIM, two for LOCKED.
        gamepad1.rumbleBlips(turretMode == TurretMode.AIM ? 1 : 2);
    }

    // ------------------------------------------------------------ Match page and Panels

    /** The one page: launcher, turret, intake, transfer, FLOWER stick and battery. */
    private void show() {
        display.section("Bench: Launch Test");
        boolean spinning = robot.launcher.isSpinning();
        display.status("Launch speed", spinning && !robot.launcher.atSpeed() ? Display.Level.WARN : Display.Level.OK,
                String.format(Locale.US, "%.0f ticks/s (%.0f %+.0f, %s) · %s / %s ±%.0f · %s",
                        launchSpeed(), base(), trimTps,
                        baseNote(Double.isNaN(baseTps) ? (Double.isNaN(aimer.aimDeg()) ? Double.NaN : aimer.rangeIn())
                                : baseRangeIn, LaunchSpeedTable.robotOffset()),
                        label(Action.LAUNCHER_TRIM_DOWN), label(Action.LAUNCHER_TRIM_UP),
                        trimStep(TeleOpConfig.launcherTrimStepTps, BasicDriveTeleOp.MAX_LAUNCHER_TRIM_STEP_TPS),
                        !spinning ? "launcher OFF" : robot.launcher.atSpeed() ? "AT SPEED" : "spinning up"));
        display.line(Display.huge(rangeLine(aimer.aimDeg(), aimer.rangeIn(), aimer.source()), (Display.Level) null));
        display.line(String.format(Locale.US, "Turret %.1f° · target %.1f°",
                robot.turret.angleDegrees(), robot.turret.targetDegrees()));
        if (PerBallSpeed.enabled) {
            display.status("Per-ball speed", Display.Level.WARN, String.format(Locale.US,
                    "ON (bench experiment) · NECTAR +%.0f · pause after NECTAR %.2f s%s",
                    perBallBoost(), PerBallSpeed.pauseS(),
                    perBall.firing() ? " · order " + perBall.order() + ", next ball " + (perBall.nextIndex() + 1) : ""));
        }
        robot.launcher.describe(display);
        if (TurretSubsystem.lockedForward) {
            display.status("Turret mode", Display.Level.OK, "locked forward by config");
        } else if (turretMode == TurretMode.AIM) {
            display.status("Turret mode", Display.Level.OK, "AIM · " + label(TURRET_MODE) + " held for LOCKED");
            display.line(aimer.line());
        } else {
            display.status("Turret mode", Display.Level.OK, "LOCKED, holding home · " + label(TURRET_MODE) + " held for AIM");
        }
        robot.turret.describe(display);
        display.line("Intake toggle: " + (intakeToggle.on() ? "ON (tap to stop)" : "off (tap to start)"));
        robot.intake.describe(display);
        robot.prefeed.describe(display);
        robot.feedGate.describe(display);
        robot.feeder.describe(display);
        display.status("FLOWER stick", Display.Level.OK, (robot.flowerStick.extended() ? "out" : "in")
                + (robot.flowerStick.limp() ? ", servo limp" : ", servo holding"));
        double volts = batteryVolts();
        display.line(Double.isNaN(volts) ? "Battery: no voltage sensor" : String.format(Locale.US, "Battery %.2f V", volts));

        display.line(String.format(Locale.US, "Gate positions: blocking %s · feeding %s (Panels: FeedGateSubsystem)",
                position(FeedGateSubsystem.blockingPosition), position(FeedGateSubsystem.feedingPosition)));
        display.status("Interlock", Display.Level.WARN, "none: fire runs whether or not the launcher is at speed or the turret aimed");
        display.line(legend);
        publish();
    }

    /**
     * "RANGE 55 in (camera)": the turret's range to our CELL this loop and where it came from (the
     * camera's sighting, else the pose); "RANGE --" with the reason when there is no fresh answer
     * ({@code aimDeg} NaN), never a stale range. Pure.
     */
    static String rangeLine(double aimDeg, double rangeIn, String source) {
        if (Double.isNaN(aimDeg) || Double.isNaN(rangeIn)) return "RANGE -- (" + source + ")";
        return String.format(Locale.US, "RANGE %.0f in (%s)", rangeIn, source);
    }

    private static String position(double value) {
        return Double.isNaN(value) ? "NaN (not set)" : String.format(Locale.US, "%.3f", value);
    }

    /** The path's numbers to Panels, flat keys, one update per loop. Never takes the robot down. */
    private void publish() {
        if (panels == null) return;
        try {
            panels.addData("launch_target_tps", launchSpeed());
            panels.addData("launch_trim_tps", trimTps);
            panels.addData("left_tps", robot.launcher.leftTicksPerSecond());
            panels.addData("right_tps", robot.launcher.rightTicksPerSecond());
            panels.addData("at_speed", robot.launcher.atSpeed() ? 1.0 : 0.0);
            panels.addData("launcher_reversing", robot.launcher.reversing() ? 1.0 : 0.0);
            panels.addData("shots", robot.launcher.shots());
            // Tuning the velocity PIDF: the last spin-up's and dip's timings, and the gains as written.
            LauncherResponse response = robot.launcher.response();
            panels.addData("launcher_rise_ms", response.riseMs());
            panels.addData("launcher_overshoot_tps", response.spinOvershootTps());
            panels.addData("launcher_settle_ms", response.settleMs());
            panels.addData("launcher_dip_tps", response.dipDepthTps());
            panels.addData("launcher_recover_ms", response.recoverMs());
            panels.addData("launcher_dip_overshoot_tps", response.dipOvershootTps());
            panels.addData("launcher_resettle_ms", response.resettleMs());
            panels.addData("launcher_shot_gap_ms", response.shotGapMs());
            panels.addData("launcher_p_applied", robot.launcher.appliedP());
            panels.addData("launcher_i_applied", robot.launcher.appliedI());
            panels.addData("launcher_d_applied", robot.launcher.appliedD());
            panels.addData("launcher_f_applied", robot.launcher.appliedF());
            panels.addData("launcher_f_scale", robot.launcher.fScale());
            panels.addData("feeder_tps", robot.feeder.ticksPerSecond());
            // Surface speeds, the comparable unit (NaN until the wheels are measured).
            panels.addData("feeder_surface_ips", robot.feeder.surfaceInchesPerSecond());
            panels.addData("launcher_surface_ips", robot.launcher.surfaceInchesPerSecond());
            panels.addData("intake_toggle", intakeToggle.on() ? 1.0 : 0.0);
            panels.addData("intake_tps", robot.intake.ticksPerSecond());
            panels.addData("intake_amps", robot.intake.currentAmps());
            panels.addData("intake_feed_assist", robot.intake.feedAssist() ? 1.0 : 0.0);
            panels.addData("prefeed_power", robot.prefeed.power());
            panels.addData("gate_feeding", robot.feedGate.state() == FeedGateSubsystem.State.FEEDING ? 1.0 : 0.0);
            panels.addData("gate_blocking_position", FeedGateSubsystem.blockingPosition);
            panels.addData("gate_feeding_position", FeedGateSubsystem.feedingPosition);
            panels.addData("feeder_power", robot.feeder.power());
            panels.addData("feeder_amps", robot.feeder.currentAmps());
            panels.addData("color_hue_deg", robot.colorSensor.hueDegrees());
            panels.addData("color_saturation", robot.colorSensor.saturation());
            panels.addData("color_alpha", robot.colorSensor.alpha());
            LanePanels.publish(panels, robot.colorSensor.lane());
            panels.addData("flower_stick_out", robot.flowerStick.extended() ? 1.0 : 0.0);
            panels.addData("battery_volts", batteryVolts());
            panels.addData("turret_mode", turretMode == TurretMode.AIM ? 1 : 0);
            panels.addData("turret_deg", robot.turret.angleDegrees());
            panels.addData("turret_target_deg", robot.turret.targetDegrees());
            panels.addData("turret_aim_range_in", Double.isNaN(aimer.aimDeg()) ? Double.NaN : aimer.rangeIn());
            panels.addData("loop_ms", loopTimer.lastMs());
            panels.update();
        } catch (RuntimeException ignored) {
            // A Panels hiccup must never take the robot down.
        }
    }

    private static double deadband(double value) {
        return Math.abs(value) < STICK_DEADBAND ? 0.0 : value;
    }
}
