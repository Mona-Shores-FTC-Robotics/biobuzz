package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.BeamBreak;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.subsystems.ColorSensorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.CornerWheelSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeedWatch;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeedGateSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeederSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FlowerStickSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IndicatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.PrefeedSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.vision.HiveSubsystem;
import org.firstinspires.ftc.teamcode.vision.LimelightVisionSubsystem;
import org.firstinspires.ftc.teamcode.vision.PieceVisionSubsystem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Every mechanism on the robot, in one place. Think of it as the parts list: the subsystems get
 * built here, and the rest of the code asks {@code Robot} for the one it needs.
 *
 * <p>An OpMode that extends {@link org.firstinspires.ftc.teamcode.opmodes.RobotOpMode} gets one of
 * these built for it, as the {@code robot} field.
 *
 * <h2>To add a new mechanism</h2>
 *
 * <ol>
 *   <li>Copy {@link org.firstinspires.ftc.teamcode.subsystems.ExampleSubsystem} into the
 *       {@code subsystems/} package and fill it in.</li>
 *   <li>Add a {@code public final} field for it here.</li>
 *   <li>Build it in the constructor below.</li>
 *   <li>Add it to {@link #subsystems}. That one list is how it gets initialized, stepped every
 *       loop, and stopped at the end — there is nowhere else to register it.</li>
 * </ol>
 *
 * <h2>Fallback</h2>
 *
 * <p>If a mechanism misbehaves, comment out its line in the list and its construction, and Sloth
 * Load. The robot runs without it. {@link #drive} is the exception: it is never removed.
 *
 * <p>The FLOWER stick and the intake roller are the first mechanisms, and the examples of how
 * small a subsystem can be. The launcher and the feeder are written to the wiring spec the build
 * team wires to (Expansion Hub 1, 2 and 3), ahead of the mechanism, so the first bench test has
 * code to run; nothing in them is measured yet. The turret is a goBILDA 25-3 Speed servo in
 * continuous mode, held on its angle by a Cypher Max encoder.
 */
public class Robot {

    /** The drivetrain. Always present; drives robot-centric if the Pinpoint is missing. */
    public final DriveSubsystem drive;

    /**
     * Tracks the HIVE CELLs. Always present: unavailable if the active config has no Limelight, and
     * not {@code isConnected()} if the config has one but it is not answering.
     */
    public final LimelightVisionSubsystem vision;

    /** Both HIVEs over the match: which way each is, and whether a TIP has started. */
    public final HiveSubsystem hive;

    /** Game pieces by colour, from the webcam. Optional; off unless enabled while intaking. */
    public final PieceVisionSubsystem pieces;

    /** The FLOWER stick: one servo on a stick, the extractor's first edition (#177). */
    public final FlowerStickSubsystem flowerStick;

    /** The intake roller and star wheels: in, out or idle (#160), and they join a feed. Piece counting is #181. */
    public final IntakeSubsystem intake;

    /** The launcher: two flywheels held at one speed (#80). Aiming is #81, the table is #80. */
    public final LauncherSubsystem launcher;

    /** The feeder: one motor that pushes a piece into the launcher. The transfer's first rung (#164). */
    public final FeederSubsystem feeder;

    /** The prefeed wheel: a continuous servo that runs whenever the intake runs and whenever the robot is launching. */
    public final PrefeedSubsystem prefeed;

    /** The feed gate: a plate on a servo, BLOCKING (at most four pieces) or FEEDING (a piece goes to the feeder). */
    public final FeedGateSubsystem feedGate;

    /** The turret: a continuous servo held on an angle by its encoder, with no stops (#81, #169). */
    public final TurretSubsystem turret;

    /** The indicator light: what the drive team most needs to know, in one colour. */
    public final IndicatorSubsystem indicator;

    /** The REV Color Sensor V3 in the transfer: lane full, and the other alliance's NECTAR to spit out. */
    public final ColorSensorSubsystem colorSensor;

    /**
     * The throat and lane beam breaks: optional, each off until a {@code RobotDifferences} line says
     * the robot has it ({@link BeamBreakSubsystem}).
     */
    public final BeamBreakSubsystem beams;

    /**
     * The corner wheels, raking a POLLEN at a front corner into the intake: on both robots
     * ({@link CornerWheelSubsystem#fitted}), off for one whose {@code RobotDifferences} line says it has none.
     */
    public final CornerWheelSubsystem cornerWheels;

    /**
     * Every subsystem above, for the code that has to walk all of them. Built once rather than per
     * call, because it is read inside the control loop.
     */
    private final List<Subsystem> subsystems;

    public Robot(HardwareMap hardwareMap) {
        // Vision first: the drivetrain reads its sightings to correct the pose, and list order is
        // update order, so this loop's sightings reach this loop's pose.
        vision = new LimelightVisionSubsystem(hardwareMap);
        drive = new DriveSubsystem(hardwareMap, vision);
        // After the drive, so it compares this loop's camera with this loop's pose.
        hive = new HiveSubsystem(vision, drive);
        pieces = new PieceVisionSubsystem(hardwareMap);
        flowerStick = new FlowerStickSubsystem(hardwareMap, drive);
        // Before everything that reads a beam (the launcher's count, the colour sensor's full), so
        // they all see this loop's reading. Each beam is looked up only if its switch is on.
        beams = new BeamBreakSubsystem(hardwareMap);
        feeder = new FeederSubsystem(hardwareMap);
        // After the feeder, which they follow: the launcher backs up for an unjam, the intake joins
        // a feed, the prefeed and the gate carry it. List order is update order, so each sees this
        // loop's requests, not last loop's.
        launcher = new LauncherSubsystem(hardwareMap, feeder);
        intake = new IntakeSubsystem(hardwareMap, feeder);
        // The feeder wheels run whenever the launcher spins or the intake is asked to take pieces in,
        // behind the shut gate (the requests, set by the OpMode or an Auto card before any update, so
        // no loop of lag and no order problem).
        feeder.runWhile(() -> launcher.state() == LauncherSubsystem.State.SPINNING
                || intake.requested() == IntakeSubsystem.State.IN);
        prefeed = new PrefeedSubsystem(hardwareMap, intake, feeder);
        feedGate = new FeedGateSubsystem(hardwareMap, feeder);
        // A dip is a shot only with the gate open. The gate updates after the launcher, so this is
        // last loop's gate: one loop late at either edge, against about 0.7 s from the gate
        // opening to a piece reaching the wheels (log of 4 Nov 2026).
        launcher.countShotsWhile(() -> feedGate.state() == FeedGateSubsystem.State.FEEDING);
        // No camera still fix moves the pose under a volley: Pedro's hold would chase it and the
        // turret's aim would move with it (Fruitport Q-42). The drive updates before the gate, so
        // this is last loop's gate, one loop late at either edge.
        drive.holdStillFixesWhile(() -> feedGate.state() == FeedGateSubsystem.State.FEEDING);
        // After the drive and the hive: an aim this loop uses this loop's pose and HIVE state.
        turret = new TurretSubsystem(hardwareMap);
        indicator = new IndicatorSubsystem(hardwareMap);
        colorSensor = new ColorSensorSubsystem(hardwareMap, launcher, intake, prefeed, feeder);
        // The intake holds the last piece in once the lane is full (IntakeSubsystem.holdWhenFull).
        intake.laneFull(colorSensor::full);
        // A stalled roller with a piece under the sensor is the lane backed up, not a wedge
        // (WedgeClear); with the sensor not answering nothing can tell, so no wedge is cleared.
        intake.laneBackedUp(() -> colorSensor.silent() || colorSensor.lane().present());
        // A feed whose piece at the entry sits still with no shot is stuck: the lane backs out a moment (FeedJamClear).
        // Movement is a launch: with the throat beam, every ball it sees (launcher.launched()). A ball held
        // in the throat beam is the throat's jam (LaunchCards backs the feeder out), so this stands down.
        // A beam behind the gate holds no jam (a ball waits in it): countingThroat() is null then.
        intake.feedJamFrom(() -> colorSensor.lane().present(), launcher::launched,
                () -> beams.countingThroat() != null
                        && beams.countingThroat().blockedForMs() >= BeamBreakSubsystem.jamBlockedS * 1000.0);
        // And the prefeed stops, the stars and a slow roller holding the last piece (PrefeedSubsystem.stopWhenFull).
        prefeed.laneFull(colorSensor::full);
        // The other alliance's NECTAR at the entrance is spat out in a burst (NectarReject): the
        // roller and stars back out, and the prefeed, reading the intake, backs out with them.
        intake.rejectWhile(colorSensor::rejecting);
        // Then the roller and stars stop a moment, so the piece rolls clear rather than back in.
        intake.holdOffWhile(colorSensor::holdingOffAfterReject);
        // Once the rejected piece has passed back out past the entrance sensor, the prefeed stops backing the lane out.
        prefeed.rejectedPieceOutWhile(colorSensor::rejectedPieceOut);
        // And no feed opens the gate while a wrong NECTAR may still be in the lane (NectarReject.suspect).
        feedGate.shutWhile(colorSensor::wrongNectarMayBeIn);
        colorSensor.releaseFullWhile(() -> feedGate.state() == FeedGateSubsystem.State.FEEDING);
        // A fitted throat beam past the gate counts the launches (behind the gate it cannot: the dip
        // count stays); a fitted lane beam must agree before the lane is full.
        launcher.countLaunchesBy(beams.countingThroat());
        colorSensor.laneBeam(beams.lane());
        // The intake's back beam, where the 4th ball rests, calls full on a robot whose RobotDifferences line says so.
        if (ColorSensorSubsystem.intakeBackCallsFull && beams.intakeBack() == null) {
            throw new IllegalStateException("ColorSensorSubsystem.intakeBackCallsFull is on, but the intake's back beam is not"
                    + " fitted (BeamBreakSubsystem.intakeBackFitted, and " + DeviceNames.INTAKE_BACK_BEAM + " in the XML)");
        }
        colorSensor.intakeBackBeam(ColorSensorSubsystem.intakeBackCallsFull ? beams.intakeBack() : null);
        // And, on a robot whose line says so, with NECTAR in the lane the back beam's full needs a 4th piece seen too.
        if (ColorSensorSubsystem.nectarAwareFull && (beams.intakeFront() == null || !ColorSensorSubsystem.intakeBackCallsFull)) {
            throw new IllegalStateException("ColorSensorSubsystem.nectarAwareFull is on, but it needs the intake's back beam calling"
                    + " full (intakeBackCallsFull) and the front beam fitted (BeamBreakSubsystem.intakeFrontFitted, and "
                    + DeviceNames.INTAKE_FRONT_BEAM + " in the XML)");
        }
        colorSensor.intakeFrontBeam(ColorSensorSubsystem.nectarAwareFull ? beams.intakeFront() : null);
        beams.releaseGateLatchWhile(() -> intake.requested() == IntakeSubsystem.State.OUT);
        // And, on a robot whose line says so, a quick full needs a ball latched at the gate (a slow one does not).
        if (ColorSensorSubsystem.fullNeedsGateBall && !BeamBreakSubsystem.latchGateBall) {
            throw new IllegalStateException("ColorSensorSubsystem.fullNeedsGateBall is on, but BeamBreakSubsystem.latchGateBall"
                    + " is off: turn both on in the robot's RobotDifferences line");
        }
        colorSensor.ballAtGate(ColorSensorSubsystem.fullNeedsGateBall ? beams::gateBallLatched : null);
        beams.watchFeeds(() -> feedGate.state() == FeedGateSubsystem.State.FEEDING, launcher::atSpeed, this::laneHolds);
        // After the colour sensor, so its stop rules read this loop's lane: they rake only while the
        // OpMode's intake takes in, the lane does not read full, no wrong NECTAR is in or going out, and
        // the FLOWER stick is up (CornerWheelSubsystem). Looks nothing up unless fitted.
        cornerWheels = new CornerWheelSubsystem(hardwareMap);
        cornerWheels.watch(
                () -> intake.requested() == IntakeSubsystem.State.IN && intake.state() == IntakeSubsystem.State.IN
                        && !intake.rejectActive() && !intake.holdingForFull(),
                colorSensor::full,
                () -> colorSensor.wrongNectarMayBeIn() || colorSensor.rejecting(),
                flowerStick::extended);

        subsystems = Collections.unmodifiableList(
                Arrays.<Subsystem>asList(vision, drive, hive, pieces, flowerStick, beams, feeder, launcher, intake, prefeed,
                        feedGate, turret, indicator, colorSensor, cornerWheels));
    }

    /**
     * The battery's latest reading, volts, for the mechanisms that scale an open-loop number by it
     * (the launcher's feedforward, the feeder's power). {@code RobotOpMode} passes in the reading
     * it already takes once a second, so no subsystem reads the hub for it. NaN: no reading.
     */
    /**
     * What the lane holds apart from the throat, for judging a feed ({@link FeedWatch}): a piece
     * if the lane beam or the intake's back beam is broken, one is under the entrance sensor, or the lane tracker counts one
     * (it loses one per ball the throat beam sees); none otherwise.
     *
     * <p>With the beam behind the gate ({@code BeamBreakSubsystem.throatBehindGate}) the lane count is left
     * out: a piece under the entrance sensor now, or seen there within {@link BeamBreakSubsystem#entranceToGateS}
     * (still rolling to the gate), is the lane holding, as for {@link #laneEmptyByBeam}. The count is slow and
     * misses pieces (mentor, 29 Nov 2026): in 19429's Autos of 29 Nov and 1 Dec it still counted pieces after a
     * third of the volleys (4->4, 4->1), which would have kept every such volley feeding to its set time.
     */
    public FeedWatch.Lane laneHolds() {
        return laneHolds(System.nanoTime());
    }

    FeedWatch.Lane laneHolds(long nowNs) {
        BeamBreak lane = beams.lane();
        BeamBreak back = beams.intakeBack();
        boolean behindGate = BeamBreakSubsystem.throatBehindGate && beams.throatPresent();
        return laneHolds(
                lane != null && lane.blocked(),
                back != null && back.blocked(),
                colorSensor.lane().present(),
                behindGate,
                behindGate && entranceQuiet(nowNs),
                colorSensor.lane().count());
    }

    /**
     * {@link #laneHolds()} on plain values. A ball in the intake's back beam is the lane holding, whatever the
     * entrance sensor says: preloads never pass the entrance sensor, so on 11 Dec 2026 three of 20245's R-Solo
     * first volleys (11:33, 16:16, 16:46) ended "nothing at the gate 0.7 s" after one ball, with the next ball
     * waiting in the back beam the whole time.
     */
    static FeedWatch.Lane laneHolds(
            boolean laneBeamBlocked,
            boolean backBeamBlocked,
            boolean entrancePresent,
            boolean gateBeamBehindGate,
            boolean entranceQuiet,
            int laneCount) {
        if (laneBeamBlocked || backBeamBlocked || entrancePresent) return FeedWatch.Lane.HOLDS;
        if (gateBeamBehindGate) return entranceQuiet ? FeedWatch.Lane.EMPTY : FeedWatch.Lane.HOLDS;
        return laneCount > 0 ? FeedWatch.Lane.HOLDS : FeedWatch.Lane.EMPTY;
    }

    /** When the entrance colour sensor last saw a piece, System.nanoTime; never yet: Long.MIN_VALUE. */
    private long entranceLastSeenNs = Long.MIN_VALUE;

    /**
     * The lane is empty, by the gate beam: the beam behind the gate clear for
     * {@link BeamBreakSubsystem#gateClearEmptyS}, and the entrance colour sensor has seen no piece for
     * {@link BeamBreakSubsystem#entranceToGateS}, so a ball still rolling to the gate after intake does not
     * read as empty. The beam decides, not the lane count, which is slow and misses pieces (mentor,
     * 29 Nov 2026). False on a robot without the gate beam ({@code BeamBreakSubsystem.throatBehindGate}).
     * The indicator light shows it white. Called once a loop ({@code RobotOpMode}).
     */
    public boolean laneEmptyByBeam() {
        return laneEmptyByBeam(System.nanoTime());
    }

    boolean laneEmptyByBeam(long nowNs) {
        double clearS = beams.gateClearS();
        boolean quiet = entranceQuiet(nowNs);
        if (clearS < 0.0) return false;
        double needS = Double.isNaN(BeamBreakSubsystem.gateClearEmptyS) ? 0.5 : BeamBreakSubsystem.gateClearEmptyS;
        return clearS >= needS && quiet;
    }

    /**
     * No piece under the entrance colour sensor for {@link BeamBreakSubsystem#entranceToGateS}: the last one
     * seen has had time to roll to the gate beam. Notes a piece seen now, so whichever of {@link #laneHolds}
     * and {@link #laneEmptyByBeam} asks first each loop keeps the time.
     */
    private boolean entranceQuiet(long nowNs) {
        if (colorSensor.lane().present()) entranceLastSeenNs = nowNs;
        double transitS = Double.isNaN(BeamBreakSubsystem.entranceToGateS) ? 1.0 : BeamBreakSubsystem.entranceToGateS;
        return entranceLastSeenNs == Long.MIN_VALUE || (nowNs - entranceLastSeenNs) / 1e9 >= transitS;
    }

    public void batteryVolts(double volts) {
        launcher.batteryVolts(volts);
        feeder.batteryVolts(volts);
    }

    /** Every subsystem, in the order they were built. */
    public List<Subsystem> subsystems() {
        return subsystems;
    }

    /**
     * Bring every subsystem up, in the order they were built. Called once, from the OpMode's init.
     */
    public void initialize() {
        for (Subsystem subsystem : subsystems) {
            subsystem.initialize();
        }
    }

    /**
     * An Autonomous's INIT: take the FLOWER stick in and close the feed gate, zero the turret where
     * it stands (assumed on its mark) and turn it to its home angle, and hold all three there until
     * PLAY (R103.B). Called once, after {@link #initialize()}, by {@code RobotOpMode} for an
     * {@code @Autonomous} only: a TeleOp's INIT runs between AUTO and TELEOP, where any movement is
     * a G403 foul.
     */
    public void holdForAutoInit() {
        flowerStick.holdAtInit();
        feedGate.holdAtInit();
        turret.holdAtInit();
    }

    /**
     * The match has started: tell every subsystem, in the order they were built. Called once, at
     * PLAY. Until then no mechanism moves (see {@link Subsystem}, "Nothing moves before PLAY").
     */
    public void start() {
        for (Subsystem subsystem : subsystems) {
            subsystem.start();
        }
    }

    /**
     * Shut every subsystem down, in the reverse of the order they were built. Called once, when the
     * OpMode ends.
     *
     * <p>Reverse order for the usual reason: something built later may depend on something built
     * earlier, so it should let go first.
     */
    public void stop() {
        for (int i = subsystems.size() - 1; i >= 0; i--) {
            subsystems.get(i).stop();
        }
    }
}
