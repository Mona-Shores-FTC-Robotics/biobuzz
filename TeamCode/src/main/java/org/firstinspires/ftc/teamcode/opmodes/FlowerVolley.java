package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints;
import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints.Flower;
import org.firstinspires.ftc.teamcode.localization.HiveFieldPoints;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreak;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretAim;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.HiveCellState;
import org.firstinspires.ftc.teamcode.vision.Vec3;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * <b>An Auto's {@code PickFlowerLaunch}, the super FLOWER pick (mentor, 9 Dec 2026):</b> run by
 * {@code opmodes.auto.SuperFlowerPick}, which aims the turret ({@code AimedVolley}) and keeps the feeder feeding while
 * {@link #feeding()}. Shelved from 18 Nov 2026 while the turret could not shoot back over the robot; both robots'
 * turrets now turn 180 each side. The staying pick's intake obeys the full lane ({@code FlowerPicker.ignoresFull}),
 * as the TeleOp's does, so the load aboard takes no fifth until the feed empties the lane.
 *
 * <p>The FLOWER 8-shot: a robot that arrives at a FLOWER with a load fires it from the FLOWER while
 * the stick and the intake bring the FLOWER's pieces in behind it, so eight go up in one feed with
 * no drive between the pick and the volley (mentor's idea, 17 Nov 2026). It is {@link FlowerPicker}'s
 * pick, staying against the FLOWER until the feed is over ({@code FlowerPicker.staying}); this
 * class spins the launcher up, opens the gate, counts the shots and says when to leave. The turret
 * is the caller's: it must be aiming at our CELL every loop ({@link TurretAimer}), since the robot
 * faces the wall and the CELL is behind it.
 *
 * <p><b>Only at the SCORING FLOWER</b> (drawn for red; blue's is its AUDIENCE FLOWER). Pressed
 * against it the turret is about 43 in from the near CELL's raised row and about 11° off square
 * ({@code FlowerVolleyTest}): the speed table's lowest measured row (a push that stalls short, 10
 * to 12.5 in from the FLOWER's centre, is 40 to 42 in). Any spot further back from the FLOWER is
 * nearer the HIVE than that, under every measured row (29 in at the pick's line-up), which is why
 * the load is fired from the FLOWER and not on the way in. From the WALL FLOWER the near CELL is
 * about 80° off square, which no shot makes; {@link #start} refuses it.
 *
 * <p><b>G407 (four pieces at most) is the open question.</b> A FLOWER piece
 * that comes in while all four of the load are still aboard is a fifth. The intake is held by the full
 * lane until the feed starts emptying it ({@code FlowerPicker.ignoresFull}), and the gate opens once the
 * robot is against the FLOWER ({@link #feedStart} CONTACT, as the drive team's TeleOp super pick; PUSH
 * opens it as the push starts, about as long before contact as the first ball takes to leave),
 * and the match log says for each run when each shot left against when the robot touched the
 * FLOWER, and how many times the lane's count went past four ({@code LaneTracker.overflows()}).
 * Film it: the film, not the count, decides whether a fifth piece was ever in the robot.
 *
 * <p>It runs from Basic Drive's super FLOWER pick, the button's way ({@code Drive: Super FLOWER
 * Pick}: {@link #start(Alliance, double, boolean, boolean)}, then {@link #update(boolean, boolean)}
 * every loop while {@link #active()}), which by default fires only the load and keeps the FLOWER's
 * pieces. The caller aims the turret. Every number here is a starting point, not a measurement.
 */
@Configurable
public final class FlowerVolley {

    /** When the gate may open. */
    public enum FeedStart {
        /** As the push into the FLOWER starts: the first ball leaves about as the stick arrives. */
        PUSH,
        /** Once the robot is against the FLOWER. The FLOWER's first pieces come in on a full robot. */
        CONTACT
    }

    /**
     * When the gate may open; see {@link FeedStart}. A cleared Panels field is {@code PUSH}. {@code CONTACT} since
     * 9 Dec 2026 (mentor): the drive team's TeleOp super pick fires once the robot is fully engaged against the FLOWER,
     * 4 aboard, and shoots 8 in a row.
     */
    public static FeedStart feedStart = FeedStart.CONTACT;
    /** The feed ends once the launcher has counted this many shots since the gate opened. 0 or NaN: off. */
    public static double endAfterShots = 8;
    /**
     * The feed ends this long after the gate opened, seconds, whatever was counted: the backstop
     * for a count that misses balls. Eight balls 0.47 s apart and 0.8 s to the first is 4.1 s.
     */
    public static double feedCapS = 6.0;
    /**
     * At the FLOWER, the feed ends when no shot has been counted for this long, ms: the FLOWER gave
     * fewer than four, and waiting out {@link #feedCapS} would be time lost. Not before the robot
     * has been against the FLOWER this long either. 0: off. 800: the longest gap between two counted
     * shots of a full eight was 0.46 s (20245, 9 Dec 2026, R-Solo-3TIP 00-04-24, one ball of the eight
     * not counted), and at 1500 the robot sat 1.5 s at the FLOWER after its last ball. 1200 from 9 Dec 2026 evening:
     * the wheels count under (1 of about 3 balls in 20245's Lean run, 17:48), so two missed in a row is a 0.9 s gap.
     * 1500 again the same evening (mentor): at 1200 the 17:54 Lean run left with seven fired and no TIP, and 1500 is
     * the value that fired eight on 9 Dec 00:04. A ball at the gate beam or the entrance sensor also holds the pick.
     */
    public static double quietEndMs = 1500;
    /**
     * Until the first shot is counted, {@link #quietEndMs} is at least this, ms: the first ball takes longer to
     * register than the gap between two (0.75 and 0.85 s after the gate on 20245, 9 Dec 2026 evening). At 800 the
     * 17:48 Lean run's super pick ended "no more shots" 0.85 s after its gate opened, in the same loop as its first
     * counted shot, and drove off with a full lane.
     */
    public static double firstShotWithinMs = 2000;
    /**
     * A full count is believed: an Auto whose super FLOWER pick counted all eight ({@code SuperPickAll}) skips its
     * drive through the LOADING ZONE. Off: the count is never called full, so such an Auto always drives through
     * the zone. That is how to try the NECTAR leg on the field (set a NECTAR down on the drop mark and run), and
     * the switch for a day the count is not to be trusted.
     */
    public static boolean trustFullCount = true;
    /**
     * The gate opens once the launcher is at speed and the turret is within {@link #aimToleranceDeg};
     * if that has not happened this long after it first could, ms, it opens anyway and the log says
     * so (a slightly off shot beats sitting on a full robot at the FLOWER).
     */
    public static double gateWaitMs = 1500;
    /**
     * Fire the load, keep the FLOWER's ({@link #start}'s {@code keepFlowerLoad}): the feed ends once
     * the launcher has counted this many shots, the load the robot arrived with. 0 or NaN: off.
     */
    public static double loadShots = 4;
    /**
     * Fire the load, keep the FLOWER's: the feed ends this long after the gate opened whatever was
     * counted, seconds. {@code LaunchCards.launchAllFeedS}' old 3.5 (an Auto's is 2.4 since 22 Nov 2026), for the same four balls.
     */
    public static double loadFeedCapS = 3.5;
    /**
     * Fire the load, keep the FLOWER's: once the gate has shut the robot stays against the FLOWER
     * until the lane is full or this long has passed, ms, so the FLOWER's pieces finish coming in.
     */
    public static double pickOnMs = 1500;
    /** The turret is aimed when its error is within this, degrees. */
    public static double aimToleranceDeg = 3.0;
    /** The near CELL may be this far off square to the HIVE, degrees, for the volley to be tried at all. */
    public static double maxOffSquareDeg = 26.0;

    /** Shot times kept for the log: more than a trial can fire. */
    private static final int MAX_SHOTS_LOGGED = 12;

    private final Robot robot;
    private final Consumer<String> event;
    private FlowerPicker picker;
    private boolean ended = true;
    private String result = "";

    private FeedStart running = FeedStart.PUSH;
    private long startNs;
    private long armedNs;
    private long fedNs;
    private long contactNs;
    private long lastShotNs;
    private long gateClosedNs;
    /** The button's way: lined up first, and following the button ({@link #update(boolean, boolean)}). */
    private boolean button;
    /** Fire the load only and keep the FLOWER's pieces, rather than fire all eight. */
    private boolean keepFlowerLoad;
    private boolean gateClosed;
    private int shotsAtFeed;
    private int shotsSeen;
    private int overflowsAtStart;
    private double rangeIn = Double.NaN;
    private double speedTps = Double.NaN;
    private double aimErrorAtGateDeg = Double.NaN;
    private String overWhy = "";
    private final double[] shotAtS = new double[MAX_SHOTS_LOGGED];

    /**
     * @param event where the trial's lines go: the OpMode's {@code log.event}, looked up each time
     */
    public FlowerVolley(Robot robot, Consumer<String> event) {
        this.robot = robot;
        this.event = event;
    }

    /**
     * Begin: spin the launcher up for the shot from the FLOWER and start the pick from where the
     * robot is (in front of the FLOWER, facing it, as an Auto's pick spot). Returns why not, or
     * null when it has started.
     *
     * @param alliance ours: which CELL the volley is for
     * @param trimTps  added to the launch speed, ticks/s (the operator's launch trim)
     */
    public String start(Alliance alliance, double trimTps) {
        return start(alliance, trimTps, false, false);
    }

    /**
     * {@link #start(Alliance, double)} with the two choices a button has.
     *
     * @param button         line up first, from anywhere within reach of a FLOWER, and follow the
     *                       button: run it with {@link #update(boolean, boolean)}
     * @param keepFlowerLoad fire only the load the robot arrived with, shut the gate, and stay until
     *                       the FLOWER's pieces are in: the robot leaves holding them (a pick that
     *                       scores four on the way in). False fires all eight.
     */
    public String start(Alliance alliance, double trimTps, boolean button, boolean keepFlowerLoad) {
        if (active()) return "already running";
        Pose pose = robot.drive.pose();
        if (pose == null || !robot.drive.poseReferenced()) return "no pose on the field";
        Flower flower = FlowerPicker.nearest(pose.x(), pose.y(), !button);
        if (flower == null) return button ? "no FLOWER in range" : "no FLOWER on our side of the centre line in range";
        Pose contact = FlowerFieldPoints.standoff(flower, FlowerPicker.contactStandoffIn(flower));
        double off = offSquareDeg(contact, alliance);
        rangeIn = rangeIn(contact, alliance);
        if (Double.isNaN(off) || Double.isNaN(rangeIn)) return "no alliance, or no field point for our CELL";
        if (off > maxOffSquareDeg) {
            return String.format(Locale.US, "from %s the CELL is %.0f° off square (at most %.0f): no shot from there",
                    flower, off, maxOffSquareDeg);
        }
        running = feedStart == null ? FeedStart.PUSH : feedStart;
        this.button = button;
        this.keepFlowerLoad = keepFlowerLoad;
        gateClosedNs = 0;
        startNs = System.nanoTime();
        armedNs = 0;
        fedNs = 0;
        contactNs = 0;
        lastShotNs = 0;
        gateClosed = false;
        shotsSeen = 0;
        overWhy = "";
        aimErrorAtGateDeg = Double.NaN;
        overflowsAtStart = robot.colorSensor.lane().overflows();
        speedTps = LaunchSpeedTable.launchSpeed(rangeIn, LauncherSubsystem.targetTicksPerSecond)
                + (Double.isNaN(trimTps) ? 0.0 : trimTps);
        robot.launcher.spinUp(speedTps);
        event.accept(String.format(Locale.US,
                "FLOWER volley: start, %s, %s, gate opens at %s, %.0f ticks/s for %.1f in, CELL %.0f° off square",
                flower, keepFlowerLoad ? "fire the load and keep the FLOWER's" : "fire all eight",
                running, speedTps, rangeIn, off));
        picker = button ? FlowerPicker.stayingButton(robot, event, this::over)
                : FlowerPicker.staying(robot, event, this::over);
        ended = false;
        picker.update(true, false);
        return null;
    }

    /** One step, every loop while {@link #active()}, held to the end. */
    public void update() {
        update(true, false);
    }

    /**
     * One step, every loop while {@link #active()}, following a button as a pick does: let go
     * before the robot is against the FLOWER and it stops; let go once it is and it backs out; a
     * drive stick moved stops it.
     */
    public void update(boolean held, boolean sticksMoved) {
        if (ended) return;
        long now = System.nanoTime();
        picker.update(held, sticksMoved);
        // Let go before the dwell: the pick has stopped and gone back to idle.
        if (picker.phase() == GrabRoutine.Phase.IDLE) {
            if (overWhy.isEmpty()) overWhy = "let go";
            end(now);
            return;
        }
        GrabRoutine.Phase phase = picker.phase();
        if (contactNs == 0 && phase == GrabRoutine.Phase.DWELL) {
            contactNs = now;
            event.accept(String.format(Locale.US, "FLOWER volley: at the FLOWER, %s",
                    fedNs == 0 ? "gate not open yet" : String.format(Locale.US,
                            "gate opened %.2f s before, %d shots counted so far", ms(now, fedNs) / 1000.0, shotsSeen)));
        }
        boolean atFlower = phase == GrabRoutine.Phase.IN || phase == GrabRoutine.Phase.DWELL
                || phase == GrabRoutine.Phase.BACK_OFF;
        if (armedNs == 0 && atFlower && (running == FeedStart.PUSH || contactNs != 0)) armedNs = now;
        if (fedNs == 0 && armedNs != 0 && atFlower) {
            double error = robot.turret.errorDegrees();
            boolean aimed = robot.turret.holding() && Math.abs(error) <= nn(aimToleranceDeg);
            boolean atSpeed = robot.launcher.atSpeed();
            if (gateMayOpen(atSpeed, aimed, ms(now, armedNs), nn(gateWaitMs))) {
                fedNs = now;
                lastShotNs = now;
                shotsAtFeed = robot.launcher.launched();
                aimErrorAtGateDeg = error;
                robot.feeder.feed();
                event.accept(String.format(Locale.US, "FLOWER volley: gate open in %s%s, aim error %+.1f°, launcher %s",
                        phase, atSpeed && aimed ? "" : " WITHOUT waiting longer", error,
                        atSpeed ? "at speed" : "below speed"));
            }
        }
        if (fedNs != 0 && !gateClosed) {
            int shots = robot.launcher.launched() - shotsAtFeed;
            if (shots > shotsSeen) {
                for (int i = shotsSeen; i < shots && i < MAX_SHOTS_LOGGED; i++) shotAtS[i] = ms(now, fedNs) / 1000.0;
                shotsSeen = shots;
                lastShotNs = now;
            }
            // A ball still on its way counts as a shot coming: one at the gate beam behind the gate (the gate is open,
            // so it is passing), or a piece at the entrance sensor (the FLOWER's next). The wheels count under, and
            // 20245's Lean run of 9 Dec 2026 17:54 left on "no more shots" 1.2 s after its 5th counted shot with the
            // FLOWER's last ball still to come: seven at LEFT, no TIP, the eighth swallowed on the way out.
            BeamBreak gateBeam = BeamBreakSubsystem.throatBehindGate ? robot.beams.throat() : null;
            if ((gateBeam != null && gateBeam.blocked()) || robot.colorSensor.lane().present()) lastShotNs = now;
        }
        if (picker.finished()) end(now);
    }

    /** Whether the gate is open now: Basic Drive keeps the feeder feeding while it is. */
    /** Shots counted in the volley under way, or in the last one once it is over; 0 before the first. */
    public int shotsCounted() {
        return shotsSeen;
    }

    /**
     * Whether that count has reached the volley's full number ({@link #endAfterShots}, eight): an Auto's
     * {@code SuperPickAll}. Never with {@link #trustFullCount} off.
     */
    public boolean countedAll() {
        return trustFullCount && endAfterShots >= 1 && shotsSeen >= endAfterShots;
    }

    public boolean feeding() {
        return !ended && fedNs != 0 && !gateClosed;
    }

    /** Stop now: the pick stops where it is, and the gate closes. The launcher is left to the caller. */
    public void cancel() {
        if (ended) return;
        overWhy = "cancelled";
        if (picker.active()) picker.update(false, false);
        end(System.nanoTime());
    }

    /** Whether the volley is running, so the OpMode must leave the drive alone. */
    public boolean active() {
        return !ended;
    }

    /** For the Match page: what it is doing, or how the last one went. Empty before the first. */
    public String line() {
        if (ended) return result;
        return String.format(Locale.US, "FLOWER volley: %s · %s · %d shots", picker.phase(),
                fedNs == 0 ? "gate shut" : gateClosed ? "gate closed" : "feeding", shotsSeen);
    }

    /** The range the launch speed was chosen for, inches; NaN before the first start. */
    public double rangeIn() {
        return rangeIn;
    }

    /** The launch speed asked for, ticks/s; NaN before the first start. */
    public double speedTps() {
        return speedTps;
    }

    /** The pick's stay: asked every loop of its last dwell; a reason closes the gate and backs the robot out. */
    private String over() {
        long now = System.nanoTime();
        if (!gateClosed) {
            String why = over(fedNs != 0, shotsSeen, fedNs == 0 ? 0.0 : ms(now, fedNs) / 1000.0,
                    ms(now, lastShotNs), contactNs == 0 ? 0.0 : ms(now, contactNs),
                    keepFlowerLoad ? loadShots : endAfterShots,
                    nn(keepFlowerLoad ? loadFeedCapS : feedCapS), nn(quietEndMs));
            if (why == null) return null;
            overWhy = why;
            closeGate();
            gateClosedNs = now;
            if (!keepFlowerLoad) return why;
            event.accept("FLOWER volley: gate shut on " + why + ", picking on");
        }
        if (!keepFlowerLoad) return overWhy;
        // The load is out and the gate is shut: stay for the FLOWER's pieces, as a pick's dwell does.
        String then = pickOver(robot.colorSensor.full(), ms(now, gateClosedNs), nn(pickOnMs));
        if (then == null) return null;
        overWhy = overWhy + ", then " + then;
        return overWhy;
    }

    private void closeGate() {
        if (fedNs == 0 || gateClosed) return;
        gateClosed = true;
        robot.feeder.idle();
    }

    private void end(long now) {
        closeGate();
        ended = true;
        StringBuilder shots = new StringBuilder();
        for (int i = 0; i < shotsSeen && i < MAX_SHOTS_LOGGED; i++) {
            shots.append(i == 0 ? "" : " ").append(String.format(Locale.US, "%.2f", shotAtS[i]));
        }
        int overflows = robot.colorSensor.lane().overflows() - overflowsAtStart;
        result = String.format(Locale.US,
                "Last FLOWER volley: %d shots counted%s · %s · %s · whole thing %.2f s · %s · lane past four %d time%s"
                        + " · %.0f ticks/s for %.1f in, aim error at the gate %+.1f°",
                shotsSeen,
                shotsSeen == 0 ? "" : " at " + shots + " s after the gate",
                fedNs == 0 ? "gate never opened"
                        : contactNs == 0 ? "never reached the FLOWER"
                        : String.format(Locale.US, "gate opened %.2f s %s contact",
                        Math.abs(contactNs - fedNs) / 1e9, fedNs <= contactNs ? "before" : "after"),
                overWhy.isEmpty() ? "pick ended: " + picker.phase() : "ended on " + overWhy,
                ms(now, startNs) / 1000.0, picker.line(), overflows, overflows == 1 ? "" : "s",
                speedTps, rangeIn, aimErrorAtGateDeg);
        event.accept(result);
    }

    // ------------------------------------------------------------------ the rules, pure

    /**
     * Whether the gate opens this loop, given that it may ({@link FeedStart}): the launcher is at
     * speed and the turret aimed, or the wait for both has run out.
     */
    static boolean gateMayOpen(boolean atSpeed, boolean aimed, double waitedMs, double gateWaitMs) {
        return (atSpeed && aimed) || waitedMs >= gateWaitMs;
    }

    /**
     * Why the robot leaves the FLOWER this loop, or null while it stays: the count is reached, the
     * feed has run its cap, or (once it has been against the FLOWER {@code quietEndMs}) no shot has
     * been counted for {@code quietEndMs}. Before the gate opens it stays: {@link #gateMayOpen}
     * always opens it in the end.
     */
    static String over(boolean fed, int shots, double fedForS, double sinceShotMs, double atFlowerMs,
                       double endAfterShots, double feedCapS, double quietEndMs) {
        if (!fed) return null;
        if (endAfterShots >= 1 && shots >= endAfterShots) return shots + " shots counted";
        if (fedForS >= feedCapS) return "the feed's cap";
        // No shot counted yet: the first ball takes longer than the gap between two, so the quiet end waits longer.
        double quietMs = quietEndMs > 0 && shots == 0 ? Math.max(quietEndMs, firstShotWithinMs) : quietEndMs;
        if (quietMs > 0 && atFlowerMs >= quietMs && sinceShotMs >= quietMs) return "no more shots";
        return null;
    }

    /**
     * Fire the load, keep the FLOWER's: why the robot leaves once the gate has shut, or null while
     * it stays: the lane is full, or it has picked on for {@code pickOnMs}.
     */
    static String pickOver(boolean laneFull, double sinceGateShutMs, double pickOnMs) {
        if (laneFull) return "the lane full";
        if (sinceGateShutMs >= pickOnMs) return "the pick's time";
        return null;
    }

    /** Our CELL at {@code pose}'s end of the field, raised, or null. */
    private static Vec3 nearRow(Pose pose, Alliance alliance) {
        if (pose == null || alliance == null || alliance == Alliance.UNKNOWN) return null;
        HiveCell cell = TurretAim.nearEndCell(alliance, pose.y(), null, HiveFieldPoints.AXLE_Y_IN, 0.0);
        return cell == null ? null : HiveFieldPoints.rowCentre(cell, HiveCellState.UP);
    }

    /** The turret's range from {@code pose} to the near CELL's raised row, inches; NaN with none. */
    static double rangeIn(Pose pose, Alliance alliance) {
        Vec3 row = nearRow(pose, alliance);
        if (row == null) return Double.NaN;
        return TurretAim.rangeFromFieldIn(pose.x(), pose.y(), pose.heading(),
                TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn, row.x(), row.y());
    }

    /**
     * How far off square to the HIVE the shot from {@code pose} to the near CELL's raised row is,
     * degrees, 0 to 90: 0 is straight across the axle, the way a CELL opens. NaN with none.
     */
    static double offSquareDeg(Pose pose, Alliance alliance) {
        Vec3 row = nearRow(pose, alliance);
        if (row == null) return Double.NaN;
        double c = Math.cos(pose.heading());
        double s = Math.sin(pose.heading());
        double axisX = pose.x() + TurretSubsystem.turretForwardIn * c - TurretSubsystem.turretLeftIn * s;
        double axisY = pose.y() + TurretSubsystem.turretForwardIn * s + TurretSubsystem.turretLeftIn * c;
        return Math.toDegrees(Math.atan2(Math.abs(row.x() - axisX), Math.abs(row.y() - axisY)));
    }

    private static double ms(long now, long thenNs) {
        return (now - thenNs) / 1e6;
    }

    private static double nn(double v) {
        return Double.isNaN(v) || v < 0.0 ? 0.0 : v;
    }
}
