package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.localization.GardenFieldPoints;
import org.firstinspires.ftc.teamcode.localization.GardenFieldPoints.Garden;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Gathers from the nearest GARDEN, one way in only (mentor, 9 Dec 2026): facing the audience wall, sliding
 * down the alliance (side) wall into the corner, intake on, the FLOWER stick stowed, while the corner
 * wheels ({@code CornerWheelSubsystem}) rake the corner and the wall's POLLEN into the mouth. The
 * sequence is {@link GrabRoutine}'s, shared with the FLOWER pick; this class says where a GARDEN is and
 * what the mechanisms do.
 *
 * <p><b>The button does what an Auto's card does.</b> Both run the same steps, each with its own group
 * of settings:
 * <ol>
 *   <li>{@link Start}: from where the robot is, a strafe onto the side wall, level with the robot (but at
 *       least {@link Start#minBackIn} back from the GARDEN), aimed {@link Start#wallPressIn} into the wall
 *       so the wall stops it, turning to face the audience wall on the way.</li>
 *   <li>{@link DriveIn}: a curve down the wall into the corner, along the line where the press stopped,
 *       ending {@link DriveIn#extraDepthIn} past the gather pose, turned {@link DriveIn#intoCornerDeg}
 *       toward the side wall. It ends when the robot stops getting closer.</li>
 *   <li>{@link Dwell}: a light push on that line, intake running, until the lane is full or the time is up.</li>
 *   <li>{@link Sweep}: the second chance. Nose on the audience wall, a slide along it away from the side
 *       wall, intake still running, over the GARDEN's row of POLLEN and whatever the drive in pushed
 *       along the wall. The button's; an Auto's only with {@link Sweep#inAuto}.</li>
 *   <li>{@link Back}: back up the wall to where the press ended (an Auto may hand over sooner); after a
 *       sweep, straight back off the audience wall {@link Sweep#backOffIn}.</li>
 * </ol>
 * The differences: the button runs while held (let go during the dwell or the back means done, a stick
 * moved means stop) and gathers from either GARDEN; an Auto's card runs to the end, only from a GARDEN on
 * its own half, and may use its own dwell cap ({@link Dwell#autoDwellMs}) and hand-over
 * ({@link Back#autoHandOverBackIn}).
 *
 * <p>Removed 9 Dec 2026 (mentor: "we are never going back to using the stick"): the stick-down gather and its
 * early lowering on an Auto's drive, the two-step drive in, the along-the-audience-wall way in
 * ({@code GardenGatherAlongWall}), the any-corner button and the old line-up spot. Git has them.
 *
 * <p>Every number here is a starting point to tune in Panels, not a measurement. The Visualizer's
 * picture of a gather ({@code lib/simple/garden.ts}) uses the same numbers: change one, change the
 * other.
 */
@Configurable
public final class GardenGather extends GrabRoutine {

    /** Step 1, button and Auto alike: which GARDEN, and the press onto the side wall before the drive in. */
    public static final class Start {
        /**
         * Only a GARDEN whose gather pose is this close to the robot is gathered from, inches. An Auto's card
         * starts at GARDEN_STAGING, about 13 in away.
         */
        public double maxRangeIn = 45.0;
        /**
         * The press ends at least this far back from the gather pose along the wall, inches, so the drive in
         * has room to run down the wall. A robot already further back presses level with where it is (an
         * Auto at GARDEN_STAGING is about 13 in back). Replaces the button's fixed line-up spot, which was
         * 14 in back (9 Dec 2026).
         */
        public double minBackIn = 6.0;
        /**
         * The button's press ends at most this far back from the gather pose along the wall, inches: from
         * further up the wall the robot strafes to the wall and closes on the corner at once, rather than
         * pressing level with where it is and running the whole way down the wall (mentor, 9 Dec 2026:
         * "start a lot closer to where it needs to be"). 0: level with the robot, however far. An Auto's
         * press is always level with it.
         */
        public double maxBackIn = 10.0;
        /**
         * How far past the side wall the press aims, inches: more than the robot can go, so the wall stops
         * it and the robot starts the drive in on the real wall however far off the pose is. 2 since
         * 20 Nov 2026 (mentor, on 20245: "perfect" this way).
         */
        public double wallPressIn = 2.0;
        /**
         * The drive in runs along the line the press ended on, but moved at most this far from the gather
         * pose's line, inches, so a press stopped by something other than the wall does not send the drive
         * in astray.
         */
        public double maxWallLineShiftIn = 4.0;
        /**
         * The press is done once it stalls (no {@link DriveIn#stallProgressIn} in {@link DriveIn#stallMs})
         * this close to its pose, inches: pressed against the wall, it never reaches its end. 0: never, it
         * waits for its path's end or {@link Start#timeoutMs}.
         */
        public double stallWithinIn = 8.0;
        /** Already this close to the press pose, inches, and this square ({@link Start#skipWithinDeg}): no press. 0: always press. */
        public double skipWithinIn = 0.0;
        /** See {@link Start#skipWithinIn}, degrees. */
        public double skipWithinDeg = 5.0;
        /** The press gives up after this long, ms. */
        public double timeoutMs = 4000;
        /**
         * The button's press is driven at this power straight at the wall, 0 to 1, turning on the way,
         * rather than a Pedro path that brakes as it nears the wall and waits {@link DriveIn#stallMs} there
         * (mentor, 9 Dec 2026: "there's no way we are strafing max speed"). 0: the path, as an Auto's press
         * always is.
         */
        public double pressPower = 0.9;
        /**
         * The powered press is at the wall once it has made no {@link DriveIn#stallProgressIn} toward it for
         * this long, ms (a path's press waits {@link DriveIn#stallMs}, after twice that from its start).
         */
        public double pressContactMs = 100;
        /** The powered press's turn power per radian of heading error. */
        public double pressTurnKp = 1.5;
        /** The most turn power the powered press may ask for. */
        public double pressMaxTurn = 0.6;
        /** The powered press's power toward its spot along the wall, per inch it is off it. */
        public double pressAlongKp = 0.1;
        /** The most power the powered press may put along the wall. */
        public double pressMaxAlong = 0.6;
    }

    /** See {@link Start}. */
    public static Start start = new Start();

    /** Step 2: the drive down the wall into the corner, and how it knows it has hit the audience wall. */
    public static final class DriveIn {
        /**
         * The drive in starts once the robot has slowed below this, inches/s. 20 since 14 Nov 2026 (mentor,
         * on 19429 at the field): it starts without waiting to slow.
         */
        public double settledInPerSec = 20.0;
        /**
         * Speed cap, a fraction of the robot's top path speed (0 to 1]. 0.6 since 4 Dec 2026 (mentor, on
         * 19429 with intoCornerDeg 1: two perfect gathers).
         */
        public double inSpeed = 0.6;
        /**
         * How much further than the gather pose the drive in aims, inches. Negative ends the path short of
         * the wall, so Pedro brakes and the robot arrives gently, and the dwell's push
         * ({@link Dwell#dwellPushPower}) seats it the rest of the way; positive keeps it driving into the
         * wall until it stalls. -3 since 20 Nov 2026 (mentor, on 20245: past the wall it hit at 35 to 44 in/s
         * and bounced). Held at {@link #MIN_EXTRA_DEPTH_IN} or more.
         */
        public double extraDepthIn = -3.0;
        /**
         * How far the robot turns toward the side wall, degrees, so the intake angles into the corner and
         * takes the corner piece; held to 15 either way. 1 since 4 Dec 2026 (mentor, on 19429 with the corner
         * wheels: two perfect gathers, where 4 had taken 2 and 3).
         */
        public double intoCornerDeg = 1.0;
        /** The drive in gives up after this long, ms. */
        public double inTimeoutMs = 4000;
        /** Less progress than this, inches, in {@link DriveIn#stallMs} means the robot is against something. */
        public double stallProgressIn = 0.25;
        /**
         * See {@link DriveIn#stallProgressIn}, ms. 300 since 20 Nov 2026 (mentor, on 20245): less shoving at
         * the wall.
         */
        public double stallMs = 300;
    }

    /** See {@link DriveIn}. */
    public static DriveIn driveIn = new DriveIn();

    /** Step 3: sitting in the corner with the intake on, pushed lightly and steered onto the line in. */
    public static final class Dwell {
        /**
         * The dwell's cap, ms (a full lane ends it sooner, {@link Dwell#dwellEndsOnFull}). 850 since 20 Nov 2026
         * (mentor, on 20245, with {@link DriveIn#extraDepthIn} -3: "perfect").
         */
        public double dwellMs = 850;
        /**
         * An Auto's dwell cap, ms, in place of {@link Dwell#dwellMs}; 0 uses {@link Dwell#dwellMs}. Why
         * (mentor, 4 Dec 2026): in Auto the pieces were in 0.05 to 0.51 s into the dwell, and the back out,
         * intake on, takes what is left.
         */
        public double autoDwellMs = 0;
        /** The dwell ends as soon as the lane is full (the colour sensor's full). */
        public boolean dwellEndsOnFull = true;
        /**
         * An Auto's gather ignores a full lane, as an Auto's FLOWER pick does ({@code FlowerPicker.autoIgnoresFull}):
         * the intake takes in past it, the corner wheels rake past it and the dwell never ends on it; the full hold
         * is back as the gather ends. Why (20245's R-Solo-Scoop, 9 Dec 2026 7:06 p.m.): the lane called full on two
         * pieces as the gather lined up (one POLLEN slow past the intake's back beam), the dwell ended the moment
         * the robot reached the corner and it left with nothing more. An Auto's gather starts on an emptied lane
         * and the GARDEN holds four, so a fifth is not the risk a false full is. The button's gather keeps
         * stopping on full.
         */
        public boolean autoIgnoresFull = true;
        /**
         * Ending the dwell from the intake current, as the FLOWER pick does: off (0) until a GARDEN gather
         * has data for it.
         */
        public double dwellQuietMs = 0;
        /** See {@link Dwell#dwellQuietMs}: no spike by this long ends it, ms. 0: off. */
        public double dwellEmptyMs = 0;
        /** See {@link Dwell#dwellQuietMs}: a spike is this much over the intake's running current, amps. */
        public double spikeAboveAmps = 1.0;
        /**
         * Forward power during the dwell, 0 for none: seats the robot the last 2 or 3 in when the drive in
         * ends short ({@link DriveIn#extraDepthIn} negative). 0.25 since 20 Nov 2026.
         */
        public double dwellPushPower = 0.25;
        /** Turn power per radian of heading error, while dwelling. */
        public double headingKp = 1.0;
        /** Strafe power per inch off the line in, while dwelling. */
        public double lateralKp = 0.05;
        /** The most turn or strafe power either correction may ask for. */
        public double maxCorrection = 0.25;
    }

    /** See {@link Dwell}. */
    public static Dwell dwell = new Dwell();

    /**
     * Step 4, after the dwell: the slide along the audience wall, the drawn sweep of R-RightUnderHive
     * (its {@code garden-sweep} path, R_GARDEN_WALL to GARDEN_SWEEP_END at (34, 9.8), facing 270°) made
     * part of the gather (mentor, 9 Dec 2026: the second chance that makes the gather sure).
     */
    public static final class Sweep {
        /** The TeleOp button's gather sweeps. */
        public boolean onButton = true;
        /**
         * An Auto's {@code GardenGather} card sweeps too. Off: R-RightUnderHive draws its own sweep after
         * the card, and the card hands over to it; turn this on only with that path redrawn.
         */
        public boolean inAuto = false;
        /**
         * How far along the audience wall the sweep ends, inches, from the gather pose, away from the side
         * wall. 24 ends about where R-RightUnderHive's drawn sweep does (red: x 32.5 against its 34).
         */
        public double lengthIn = 24.0;
        /**
         * How far off the audience wall the robot's centre runs, inches, past the gather pose's 9.5: the
         * nose just off the wall, so it slides rather than drags. R-RightUnderHive's runs at y 9.8.
         */
        public double offWallIn = 0.5;
        /** Speed cap, a fraction of the robot's top path speed (0 to 1]: slow enough for the intake to take each piece. */
        public double speed = 0.5;
        /**
         * The robot's angle to the audience wall while it sweeps, degrees, at most 15 either way (mentor,
         * 9 Dec 2026: balls still missed on the sweep). Positive opens the intake toward where it is going:
         * its leading side off the wall and its trailing side on it, a funnel for a ball hugging the wall.
         * Negative leads with the side on the wall, a scoop. 0: square to the wall.
         */
        public double angleDeg = 0.0;
        /** How much of the sweep the robot takes to turn to {@link #angleDeg}, 0 to 1. */
        public double turnFraction = 0.25;
        /** The sweep gives up after this long, ms. */
        public double timeoutMs = 3000;
        /** After the sweep, the robot backs straight off the audience wall this far, inches, and stops. */
        public double backOffIn = 8.0;
    }

    /** See {@link Sweep}. */
    public static Sweep sweep = new Sweep();

    /** Step 5: the back out, up the wall. */
    public static final class Back {
        /** Speed cap, a fraction of the robot's top path speed (0 to 1]. 0.8 since 6 Nov 2026. */
        public double backSpeed = 0.8;
        /**
         * The back out curves: straight back up the side wall first, then over to where the drive in
         * started. Off: one straight line back.
         */
        public boolean curveBackOut = true;
        /** The back out gives up after this long, ms. */
        public double backTimeoutMs = 4000;
        /**
         * The back out ends where it is once the robot has got no closer to where the drive in started for
         * this long, ms; 0 waits for the path's end, up to {@link Back#backTimeoutMs}. Why (14 Nov 2026, 19429,
         * battery sagging): it crept the last inch for 2 to 4 s.
         */
        public double backStallMs = 400;
        /**
         * An Auto's card hands the robot to the next path once it has backed this far out of the corner,
         * inches, instead of backing all the way. 0: all the way. The button always backs all the way. Why
         * (mentor, 3 Dec 2026): R-RightUnderHive's next path drives straight back down the wall, so handing
         * over in the corner joins the gather and the drive after it into one motion.
         */
        public double autoHandOverBackIn = 0.0;
    }

    /** See {@link Back}. */
    public static Back back = new Back();


    private Garden garden;
    /** Where the robot was when the gather found its GARDEN: the press starts from here. */
    private Pose startPose;
    /** A corner gather ({@code CornerGather}): at a scoring-table corner ({@link GardenFieldPoints#CORNERS}), never a GARDEN. */
    private final boolean atCorner;

    /** The button's gather: presses onto the wall first. */
    public GardenGather(Robot robot, Consumer<String> event) {
        this(robot, event, true, false);
    }

    private GardenGather(Robot robot, Consumer<String> event, boolean button, boolean atCorner) {
        super(robot, event, button);
        this.atCorner = atCorner;
    }

    /** An Auto's {@code GardenGather} card: the same gather as the button's, run to the end. */
    public static Command command(Robot robot, Consumer<String> event) {
        return GrabRoutine.command(() -> new GardenGather(robot, event, false, false));
    }

    /**
     * An Auto's {@code CornerGather} card: the same four steps and the same settings, at the scoring-table corner on
     * our half ({@link GardenFieldPoints#CORNERS}): facing the alliance wall, sliding along the scoring-table wall
     * into the corner for the POLLEN a partner left there (R-Dragatrons; mentor, 10 Dec 2026). It never sweeps.
     */
    public static Command cornerCommand(Robot robot, Consumer<String> event) {
        return GrabRoutine.command(() -> new GardenGather(robot, event, false, true));
    }

    /**
     * The GARDEN whose gather pose is nearest ({@code x}, {@code y}) within {@link Start#maxRangeIn}, or
     * null; with {@code ownHalfOnly}, only one on the same side of the centre line (an Auto's rule).
     */
    static Garden nearest(double x, double y, boolean ownHalfOnly) {
        return nearest(GardenFieldPoints.ALL, x, y, ownHalfOnly);
    }

    /** {@link #nearest(double, double, boolean)} among {@code places}: the GARDENs, or the corners. */
    static Garden nearest(java.util.List<Garden> places, double x, double y, boolean ownHalfOnly) {
        Garden nearest = null;
        double best = nn(start.maxRangeIn);
        for (Garden g : places) {
            if (ownHalfOnly && !ownHalf(x, g.gather.x())) continue;
            double range = Math.hypot(g.gather.x() - x, g.gather.y() - y);
            if (range <= best) {
                nearest = g;
                best = range;
            }
        }
        return nearest;
    }

    @Override
    protected String what() {
        return atCorner ? "corner gather" : "GARDEN gather";
    }

    @Override
    protected String findTarget(Pose pose) {
        // The nearest in range; in an Auto, only one on the robot's own half (GrabRoutine).
        garden = nearest(atCorner ? GardenFieldPoints.CORNERS : GardenFieldPoints.ALL, pose.x(), pose.y(), inAuto());
        startPose = pose;
        return garden == null ? null : garden.toString();
    }

    @Override
    protected double handOverBackIn() {
        return handOverBackIn(inAuto());
    }

    /** {@link #handOverBackIn()}, pure: an Auto's {@link Back#autoHandOverBackIn}, else 0 (back all the way). */
    public static double handOverBackIn(boolean inAuto) {
        return inAuto ? Math.max(0.0, nn(back.autoHandOverBackIn)) : 0.0;
    }

    @Override
    protected String noTargetWhy() {
        if (atCorner) {
            return String.format(Locale.US, "no scoring-table corner on our side of the centre line within %.0f in", start.maxRangeIn);
        }
        return inAuto()
                ? String.format(Locale.US, "no GARDEN on our side of the centre line within %.0f in (an Auto may not cross it)", start.maxRangeIn)
                : String.format(Locale.US, "no GARDEN within %.0f in", start.maxRangeIn);
    }

    /** The button's press: the same as an Auto's ({@link #pressPose}), from where the button was pressed. */
    @Override
    protected Pose lineUpPose() {
        return pressPose(garden, startPose, start.maxBackIn);
    }

    /** An Auto's press: {@link #pressPose} from where the drive before the card left the robot. */
    @Override
    protected InPlan autoLineUp(Pose from) {
        return InPlan.to(pressPose(garden, from));
    }

    /**
     * Step 1's end: on the side wall's line through {@code g}'s gather pose, level with {@code from} but at
     * least {@link Start#minBackIn} back from the gather pose, {@link Start#wallPressIn} past the wall,
     * facing the gather heading.
     */
    public static Pose pressPose(Garden g, Pose from) {
        return pressPose(g, from, 0.0);
    }

    /**
     * {@link #pressPose(Garden, Pose)}, but at most {@code maxBackIn} back from the gather pose along the
     * wall (0 or less: no limit), and never less than {@link Start#minBackIn}.
     */
    public static Pose pressPose(Garden g, Pose from, double maxBackIn) {
        Pose p = g.gather;
        double h = p.heading();
        double cos = Math.cos(h), sin = Math.sin(h);
        double along = (from.x() - p.x()) * cos + (from.y() - p.y()) * sin;
        double minBack = Math.max(0.0, nn(start.minBackIn));
        along = Math.min(along, -minBack);
        if (nn(maxBackIn) > 0.0) along = Math.max(along, -Math.max(nn(maxBackIn), minBack));
        // Toward the wall is the robot's right as it faces the gather heading: (sin h, -cos h).
        double wall = nn(start.wallPressIn);
        return new Pose(p.x() + along * cos + wall * sin, p.y() + along * sin - wall * cos, h);
    }

    @Override
    protected Pose inControl(Pose from, Pose to) {
        return wallControl(from, to);
    }

    @Override
    protected Pose backControl(Pose from, Pose to) {
        // The mirror of the drive in: on the wall's line through where the drive in ended, level
        // with where it started.
        return back.curveBackOut ? wallControl(to, new Pose(from.x(), from.y(), garden.gather.heading())) : null;
    }

    /**
     * The drive in's control point: on the line through {@code to} along its heading (the side wall's
     * line into the corner), level with {@code from}. A curve through it leaves {@code from} toward the
     * wall and arrives at {@code to} running along the wall.
     */
    public static Pose wallControl(Pose from, Pose to) {
        double h = to.heading();
        double along = (from.x() - to.x()) * Math.cos(h) + (from.y() - to.y()) * Math.sin(h);
        return new Pose(to.x() + along * Math.cos(h), to.y() + along * Math.sin(h), h);
    }

    /** The most {@link DriveIn#extraDepthIn} may end the drive in short of the gather pose, inches. */
    public static final double MIN_EXTRA_DEPTH_IN = -8.0;

    /** {@link DriveIn#extraDepthIn}, held to {@link #MIN_EXTRA_DEPTH_IN} and above; NaN is 0. */
    static double extraDepthIn() {
        double d = driveIn.extraDepthIn;
        return Double.isNaN(d) ? 0.0 : Math.max(MIN_EXTRA_DEPTH_IN, d);
    }

    /**
     * How far {@code from} is from the gather pose's line toward the side wall, inches (negative where it
     * is off the line away from the wall), held to {@code maxIn} either way.
     */
    static double wallLineShiftIn(Pose g, Pose from, double maxIn) {
        double h = g.heading();
        // Toward the wall is (sin h, -cos h): the robot's right.
        double towardIn = (from.x() - g.x()) * Math.sin(h) - (from.y() - g.y()) * Math.cos(h);
        double m = Math.max(0.0, maxIn);
        return Math.max(-m, Math.min(m, towardIn));
    }

    /**
     * Step 2's end: the gather pose {@link DriveIn#extraDepthIn} deeper along its heading, on the line the
     * press ended on ({@link Start#maxWallLineShiftIn} at most from the pose's), turned
     * {@link DriveIn#intoCornerDeg} toward the side wall.
     */
    @Override
    protected InPlan inPose(Pose from, boolean linedUp) {
        return InPlan.to(inPoseFrom(garden, from));
    }

    /** {@link #inPose}, pure. */
    public static Pose inPoseFrom(Garden g, Pose from) {
        Pose p = g.gather;
        double h = p.heading();
        double deeper = extraDepthIn();
        double wall = wallLineShiftIn(p, from, nn(start.maxWallLineShiftIn));
        double corner = Math.toRadians(Math.max(-15.0, Math.min(15.0, nn(driveIn.intoCornerDeg))));
        // Toward the wall the robot's right, so into the corner is clockwise.
        return new Pose(p.x() + deeper * Math.cos(h) + wall * Math.sin(h),
                p.y() + deeper * Math.sin(h) - wall * Math.cos(h), h - corner);
    }

    @Override
    protected Pose sweepPose(Pose from) {
        if (garden == null || atCorner || !(inAuto() ? sweep.inAuto : sweep.onButton)) return null;
        return sweepEnd(garden);
    }

    /**
     * Where {@code g}'s sweep ends: {@link Sweep#lengthIn} along the audience wall from the gather pose,
     * away from the side wall (the robot's left), {@link Sweep#offWallIn} off the audience wall, facing it.
     * Null for a length of 0 or less.
     */
    public static Pose sweepEnd(Garden g) {
        double along = nn(sweep.lengthIn);
        if (!(along > 0.0)) return null;
        Pose p = g.gather;
        double h = p.heading();
        double off = Math.max(0.0, nn(sweep.offWallIn));
        double angle = Math.toRadians(Math.max(-15.0, Math.min(15.0, nn(sweep.angleDeg))));
        // Left is (-sin h, cos h); off the wall is back along the heading. The angle turns the robot CCW,
        // which swings the intake's leading (left) side off the wall and its trailing side onto it.
        return new Pose(p.x() - along * Math.sin(h) - off * Math.cos(h),
                p.y() + along * Math.cos(h) - off * Math.sin(h), h + angle);
    }

    @Override
    protected Pose afterSweepBackPose(Pose sweepEnd) {
        double h = garden.gather.heading();
        double b = Math.max(0.0, nn(sweep.backOffIn));
        return new Pose(sweepEnd.x() - b * Math.cos(h), sweepEnd.y() - b * Math.sin(h), h);
    }

    @Override protected double sweepSpeed() { return sweep.speed; }
    @Override protected double sweepTurnFraction() { return sweep.turnFraction; }
    @Override protected double sweepTimeoutMs() { return sweep.timeoutMs; }

    @Override
    protected void prep() {
        robot.flowerStick.retract();
        if (ignoresFull()) robot.intake.intakePastFull();
        else robot.intake.intake();
    }

    /** This gather ignores a full lane: an Auto's, with {@link Dwell#autoIgnoresFull} on. */
    private boolean ignoresFull() {
        return ignoresFull(inAuto());
    }

    /** {@link Dwell#autoIgnoresFull} for an Auto's gather; never the button's. Pure, so a test can check it. */
    public static boolean ignoresFull(boolean inAuto) {
        return inAuto && dwell.autoIgnoresFull;
    }

    /** While a gather that ignores full runs, the corner wheels rake past the full too: asked every loop. */
    @Override
    protected void watch() {
        if (ignoresFull() && robot.cornerWheels != null) robot.cornerWheels.rakePastFull();
    }

    @Override
    protected void unprep() {
    }

    @Override
    protected void stopMechanisms() {
        // The stick is never the gather's: keep it stowed however the gather ends.
        robot.flowerStick.retract();
        // The full hold is back as a gather that took in past full ends; the intake stays on.
        if (ignoresFull() && robot.intake.pastFull()) robot.intake.intake();
    }

    // The intake starts as soon as the gather does, and nothing waits for it.
    @Override protected double prepMs() { return 0.0; }
    @Override protected double prepWithinIn() { return Double.MAX_VALUE; }
    @Override protected double prepWithinDeg() { return 180.0; }
    @Override protected double unprepAfterBackIn() { return 0.0; }

    @Override protected double atLineUpIn() { return start.skipWithinIn; }
    @Override protected double atLineUpDeg() { return start.skipWithinDeg; }
    @Override protected double lineUpStallWithinIn() { return start.stallWithinIn; }
    @Override protected double pressPower() { return inAuto() ? 0.0 : start.pressPower; }
    @Override protected double pressContactMs() { return start.pressContactMs; }
    @Override protected double pressTurnKp() { return start.pressTurnKp; }
    @Override protected double pressMaxTurn() { return start.pressMaxTurn; }
    @Override protected double pressAlongKp() { return start.pressAlongKp; }
    @Override protected double pressMaxAlong() { return start.pressMaxAlong; }
    @Override protected double lineUpTimeoutMs() { return start.timeoutMs; }
    @Override protected double settledInPerSec() { return driveIn.settledInPerSec; }
    @Override protected double inSpeed() { return driveIn.inSpeed; }
    @Override protected double inTimeoutMs() { return driveIn.inTimeoutMs; }
    @Override protected double stallProgressIn() { return driveIn.stallProgressIn; }
    @Override protected double stallMs() { return driveIn.stallMs; }
    @Override protected double dwellQuietMs() { return dwell.dwellQuietMs; }
    @Override protected boolean dwellFull() { return dwell.dwellEndsOnFull && !ignoresFull() && robot.colorSensor.full(); }
    @Override protected double dwellEmptyMs() { return dwell.dwellEmptyMs; }
    @Override protected double spikeAboveAmps() { return dwell.spikeAboveAmps; }
    @Override protected double dwellMs() { return dwellMs(inAuto()); }

    /** {@link Dwell#autoDwellMs} for an Auto when set (over 0), else {@link Dwell#dwellMs}. */
    public static double dwellMs(boolean inAuto) {
        double auto = nn(dwell.autoDwellMs);
        return inAuto && auto > 0.0 ? auto : dwell.dwellMs;
    }

    @Override protected double dwellPushPower() { return dwell.dwellPushPower; }
    @Override protected double backSpeed() { return back.backSpeed; }
    @Override protected double backTimeoutMs() { return back.backTimeoutMs; }
    @Override protected double backStallMs() { return back.backStallMs; }
    @Override protected double headingKp() { return dwell.headingKp; }
    @Override protected double lateralKp() { return dwell.lateralKp; }
    @Override protected double maxCorrection() { return dwell.maxCorrection; }
}
