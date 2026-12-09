package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.api.Paths;
import com.pedropathing.config.Modifier;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.util.FieldFrame;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The one sequence behind every grab the robot makes from a fixed place on the field: a FLOWER pick
 * ({@link FlowerPicker}) and a GARDEN gather ({@link GardenGather}). Each subclass says only where it
 * goes and what its mechanisms do; the driving, the timing, the stops and the log are here, once.
 *
 * <h2>The sequence</h2>
 *
 * <ol>
 *   <li><b>Line up.</b> A Pedro path from the robot's localized pose to the target's line-up pose:
 *       {@link #lineUpPose} on the button; on an Auto's card, {@link #autoLineUp}, the square-up from
 *       where the Auto's drive left the robot (none unless the subclass gives one). Skipped when
 *       already there. It ends once the
 *       path is done <em>and</em> the robot faces the line-up's heading to {@link #atLineUpDeg}
 *       (waiting at most {@link #SETTLE_MAX_MS} for that): Pedro calls a short path done before the
 *       robot has turned.</li>
 *   <li><b>Prep.</b> The mechanisms get ready ({@link #prep}), and the robot waits {@link #prepMs}
 *       for them. Prep starts during the line-up once the robot is within {@link #prepWithinIn};
 *       on an Auto's card the drive before it may have done it already on its way in
 *       ({@link #readySinceNs}: a FLOWER pick's stick, lowered over the last stretch of the drive),
 *       and then the wait counts from then and is usually over. The In also waits for the robot to
 *       slow below {@link #settledInPerSec} (at most {@link #SETTLE_MAX_MS}): Pedro calls a path done
 *       at its end with the robot still rolling, and a grab need not be still, only slow (its
 *       hand-over speed, lighter than a launch's), since it squares up on its own and ends on
 *       contact.</li>
 *   <li><b>In.</b> A Pedro path to where the grab happens ({@link #inPose}), capped at
 *       {@link #inSpeed} of the robot's top speed. It ends when the path does, or when the robot
 *       stops getting closer (it is against something; not counted in the path's first moments,
 *       while it ramps up from rest), or at {@link #inTimeoutMs}.</li>
 *   <li><b>Dwell</b>, pushing lightly ({@link #dwellPushPower}), steered, until the lane is full
 *       ({@link #dwellFull}: the colour sensor's full, for a grab that opts in), or the intake's
 *       current says the pieces have stopped coming ({@link DwellWatch}: quiet for
 *       {@link #dwellQuietMs} after the last spike, or no spike by {@link #dwellEmptyMs}), at most
 *       {@link #dwellMs}. The current is read every loop while a grab runs.</li>
 *   <li><b>Back.</b> A Pedro path back to exactly where the In started, capped at
 *       {@link #backSpeed}. {@link #unprep} once the robot has backed {@link #unprepAfterBackIn}.</li>
 * </ol>
 *
 * <p><b>Three things a subclass may change, each off by default</b> (a FLOWER pick's
 * {@code FlowerPicker.routine} turns them on):
 * <ul>
 *   <li><b>The dwell counts from contact</b> ({@link #dwellFromContact}): from the moment the robot
 *       last got closer on the In, not from the moment the stall was declared {@link #stallMs} later.
 *       The mechanisms are already in what they went into for that quarter second.</li>
 *   <li><b>An early hand-over</b> ({@link #handOverBackIn}): the grab ends once the robot has backed
 *       that far, still rolling, rather than at the end of the Back's path, so the Auto's next drive
 *       (or the driver) has the robot sooner. The mechanisms are put away as for a grab cut short
 *       ({@link #stopMechanisms}), which for a FLOWER pick lifts the stick once it is clear.</li>
 *   <li><b>More than one push</b> ({@link #pushCount}): the In and the dwell run that many times.
 *       Every dwell but the last lasts {@link #firstDwellMs} whatever the lane says, then the robot
 *       backs off {@link #backOffIn} along the line it came in on, mechanisms still out
 *       ({@link Phase#BACK_OFF}), and goes in again; the last dwell is at most {@link #lastDwellMs}
 *       under the usual rules, then the Back as above. Letting go of the button during a back-off
 *       or a later In means done, like the dwell.</li>
 *   <li><b>One more push after a push that stalled far short</b> ({@link #retryShortIn}), on an Auto's
 *       card only, with one push planned: an In that stalls at least that far short of its pose
 *       backs off {@link #retryBackOffIn} with the mechanisms still out and goes in once more,
 *       without dwelling first, if the Auto has the time ({@link #mayTakeMoreTime}); else it dwells
 *       where it stopped, as before.</li>
 *   <li><b>One more push when the first took nothing in</b> ({@link #pushAgainIfEmpty}), with one push
 *       planned: when the dwell ends (but not on a full lane, nor on the button let go) and
 *       {@link #tookNothing} says nothing came in, the robot backs off {@link #backOffIn}, mechanisms
 *       still out, goes in again and dwells at most {@link #lastDwellMs}, then the Back as above. An
 *       Auto's card asks {@link #mayTakeMoreTime} for {@link #pushAgainExtraS} first; the button
 *       always may, and letting go stops it as in a grab of several pushes. Once a grab, and never
 *       after the stalled-short retry.</li>
 * </ul>
 *
 * <p><b>Its contract: it ends where its In started.</b> On the button that is the line-up pose. On an
 * Auto's card ({@link #command}) it is the square-up pose when the subclass squares up
 * ({@link #autoLineUp}: a FLOWER pick), else where the card started (a GARDEN gather): the Auto's
 * next drive starts from there, and the Visualizer ({@code lib/simple/flowers.ts}, {@code garden.ts})
 * draws each grab as it is, from the same numbers.
 *
 * <p>On the button: hold to run. Letting go before the dwell, or moving a drive stick at any time,
 * stops it where it is: the drive stops, the mechanisms stop, and the sticks have the robot again on
 * the next loop. <b>Letting go during the dwell or the back-out means done</b>
 * ({@link #releaseFinishes}): the dwell ends there and the robot backs out on its own, putting the
 * mechanisms away as usual, so a driver who sees the pieces are in need not hold on, nor wait out
 * {@link #dwellMs}. A stick still stops it. It refuses, and
 * says why, without a Pinpoint, without a field-referenced pose, with no target in range, or on a
 * robot whose path follower cannot be built (no Foresight block yet).
 *
 * <p>It drives the robot by calling {@code robot.drive} each loop, as the sticks and the Auto's paths
 * do; {@link #command} does not require the drive, which would interrupt the drive's own
 * {@code periodic()}. Nothing else may drive while {@link #active()}.
 *
 * <p><b>An Auto never leaves its half.</b> A robot may not cross the centre line during the Auto, so
 * an Auto's card only considers targets on the robot's own side of it ({@link #ownHalf}); the button
 * considers every one, since in TeleOp they are all ours to use. The robot is always on its own half
 * in an Auto, so this needs no alliance.
 *
 * <p>A grab starts from a robot still slowing (the drive before it hands over at Pedro's path end)
 * and comes to rest at its end. A grab that keeps moving into the next drive is a later change,
 * here, for every grab at once.
 */
public abstract class GrabRoutine {

    /** Where a grab is. */
    public enum Phase { IDLE, LINE_UP, PREP, IN, DWELL, BACK_OFF, BACK, DONE, ABORTED, REFUSED, SWEEP }

    /** Where the In goes, or why there is none. */
    protected static final class InPlan {
        final Pose in;
        final String refusal;

        private InPlan(Pose in, String refusal) {
            this.in = in;
            this.refusal = refusal;
        }

        static InPlan to(Pose in) {
            return new InPlan(in, null);
        }

        static InPlan refuse(String why) {
            return new InPlan(null, why);
        }
    }

    protected final Robot robot;
    private final Consumer<String> event;
    private final boolean lineUp;

    private Phase phase = Phase.IDLE;
    private String target = "";
    private Pose in;
    private Pose home;
    /** Where the Back drives to: {@link #home}, or after a sweep {@link #afterSweepBackPose}. */
    private Pose backTo;
    /** The sweep's end ({@link #sweepPose}), and the least distance to it so far. */
    private Pose sweepEnd;
    private double sweepBestIn;
    private boolean prepped;
    private long startNs;
    private long phaseStartNs;
    private long preppedNs;
    private long progressNs;
    private double bestRemainingIn;
    /** A two-step In's first leg's end ({@link #inOver}), or null: the In is one path. */
    private Pose overPose;
    /** The nearest the robot has been to {@link #overPose} on the first leg. */
    private double overBestIn;
    /** A two-step In is on its second leg, the straight push ({@link #inPushPower}). */
    private boolean pushing;
    /** When the push started, System.nanoTime. */
    private long pushStartNs;
    /** The Back's own progress watch: the nearest the robot has been to where the In started, and when it last got nearer. */
    private double backBestIn;
    private long backProgressNs;
    private Pose inEnd;
    private String inEndWhy = "";
    private boolean unprepped;
    /** Ins started in this grab: 1, or more on a grab of several pushes. */
    private int pushes;
    /** This grab has backed off for one more push after stalling short ({@link #retryShortIn}); only once. */
    private boolean retried;
    /** This grab has gone in again because its push took nothing in ({@link #pushAgainIfEmpty}); only once. */
    private boolean pushedAgain;
    /** The back-off now running is that retry's, not a grab of several pushes': it starts no new count. */
    private boolean retryBackingOff;
    /** When the dwell now running counts from: its start, or the In's contact ({@link #dwellFromContact}). */
    private long dwellFromNs;
    /** When the line-up's path was first done, or -1. */
    private long lineUpDoneNs = -1;
    /** This grab's line-up is a powered press ({@link #pressPower}) rather than a Pedro path. */
    private boolean poweredPress;
    /** The powered press's best distance to its pose across the wall's line, inches. */
    private double pressBestIn;
    /** This grab's line-up gives up after this long: the button's, or an Auto's square-up's. */
    private double lineUpLimitMs;
    /** Let go during the dwell or the back-out: the grab runs to its end without the button. */
    private boolean finishing;
    private final DwellWatch dwell = new DwellWatch();
    private String dwellEndWhy = "";
    private final double[] phaseMs = new double[Phase.values().length];
    private String result = "";

    /**
     * @param event  where phase lines go: the OpMode's {@code log.event}, looked up each time, since
     *               the match log is opened after the OpMode is built
     * @param lineUp the button's way: line up first, from the localized pose
     */
    protected GrabRoutine(Robot robot, Consumer<String> event, boolean lineUp) {
        this.robot = robot;
        this.event = event;
        this.lineUp = lineUp;
    }

    /** An Auto's card, which must not leave the robot's half; the button may. */
    protected boolean inAuto() {
        return !lineUp;
    }

    // ------------------------------------------------------------- what a grab says about itself

    /** For the log and the Match page: "FLOWER pick". */
    protected abstract String what();

    /** One line to the match log's events, for a subclass. */
    protected final void event(String line) {
        event.accept(line);
    }

    /**
     * Appended to the start line in the match log: a value a person may have changed in Panels since
     * INIT, which the log's start-of-run metadata cannot show. Empty, or ", name value" with its comma.
     */
    protected String startNote() {
        return "";
    }

    /**
     * The target nearest the robot, by name, or null with {@link #noTargetWhy} when none is in range.
     * Called once, at the start; the subclass keeps what it found for the methods below.
     */
    protected abstract String findTarget(Pose pose);

    /** Why {@link #findTarget} found none. */
    protected abstract String noTargetWhy();

    /** The button's line-up pose for the target found. */
    protected abstract Pose lineUpPose();

    /**
     * Where the In goes from {@code from}: after a line-up ({@code linedUp}), or from wherever an
     * Auto's card started; or why the robot refuses.
     */
    protected abstract InPlan inPose(Pose from, boolean linedUp);

    /**
     * An Auto's card only: the pose to square up to before the In, from where the Auto's drive left
     * the robot; null for none (the In starts from here); or why the robot refuses. Skipped, like the
     * button's line-up, when already within {@link #atLineUpIn} and {@link #atLineUpDeg} of it and
     * {@link #mayPrepAt} allows prep where the robot is; the In is then planned as after a line-up.
     * None by default.
     */
    protected InPlan autoLineUp(Pose from) {
        return null;
    }

    /**
     * A line-up that has stalled (no {@link #stallProgressIn} in {@link #stallMs}) this close to its pose,
     * inches, is done: it is pressed against something, as a line-up aimed into a wall is. 0, the default:
     * never, the line-up waits for its path's end.
     */
    protected double lineUpStallWithinIn() {
        return 0.0;
    }

    /**
     * Power for a powered press, 0 to 1: the line-up driven straight at the wall at this power, turning
     * to face the way in on the way, instead of a Pedro path that brakes as it nears its end. It ends at
     * the wall ({@link #pressContactMs}). 0, the default: the line-up is a path.
     */
    protected double pressPower() {
        return 0.0;
    }

    /**
     * A powered press is at the wall once it has made no {@link #stallProgressIn} toward it for this long,
     * ms, within {@link #lineUpStallWithinIn} of its pose.
     */
    protected double pressContactMs() {
        return 100.0;
    }

    /** A powered press counts no contact before this long, ms: the robot starting from rest is not a wall. */
    protected double pressMinMs() {
        return 150.0;
    }

    /** A powered press's turn power per radian of heading error, and the most it may ask for. */
    protected double pressTurnKp() {
        return 1.5;
    }

    /** See {@link #pressTurnKp}. */
    protected double pressMaxTurn() {
        return 0.6;
    }

    /** A powered press's power toward its spot along the wall, per inch off it. */
    protected double pressAlongKp() {
        return 0.1;
    }

    /** The most power a powered press may put along the wall. */
    protected double pressMaxAlong() {
        return 0.6;
    }

    /** An Auto's square-up gives up after this long, ms. The button's line-up time by default. */
    protected double autoLineUpTimeoutMs() {
        return lineUpTimeoutMs();
    }

    /**
     * Whether prep may start during the line-up with the robot at {@code pose}, as well as within
     * {@link #prepWithinIn} and {@link #prepWithinDeg}; also whether a robot near its line-up pose
     * counts as already there. Always, by default.
     */
    protected boolean mayPrepAt(Pose pose) {
        return true;
    }

    /**
     * Whether the robot is steady enough for prep right now: a mechanism swung out while the robot
     * is turning fast can catch a wall, however well it happens to face at that instant. Prep waits
     * for this on the line-up and, at most {@link #SETTLE_MAX_MS}, once the line-up (or an Auto's
     * drive) has ended. Always, by default.
     */
    protected boolean steadyForPrep() {
        return true;
    }

    /** The mechanisms get ready (stick down, intake on). Called once. */
    protected abstract void prep();

    /**
     * When the mechanisms were already made ready before this grab started, System.nanoTime, or 0
     * when they were not: an Auto's drive lowers a FLOWER pick's stick on its way in
     * ({@code FlowerPicker}'s approach, run by {@code AutoKit}), and the driver may have it down
     * already. The prep wait ({@link #prepMs}) then counts from that moment, so a stick that has been
     * down long enough costs the push nothing. Never, by default.
     */
    protected long readySinceNs() {
        return 0;
    }

    /** The mechanisms put away during the back-out (stick up). Called once, if prepped. */
    protected abstract void unprep();

    /**
     * The end of a grab, finished or not: its mechanisms stop and the drive is stopped by the
     * caller. The intake is left running: whoever owns it outside a grab decides from there (an
     * Auto runs it to the end, {@code BuiltAuto}; the TeleOp hands it back to the operator's
     * toggle, {@code IntakeArbiter}), and a full lane holds its own last piece either way. Idling it
     * here left the roller off for R-Solo's drives to the launch spot, and a piece still at the
     * mouth stayed on the floor (4 Nov 2026).
     */
    protected abstract void stopMechanisms();

    /**
     * The nearest the robot's centre has been to the field point ({@code x}, {@code y}) on this
     * grab's In, inches: where the In ended, or where the robot is now if the grab is being cut
     * short during the In. {@code neverIn} before the In starts. For a subclass's rule about when a
     * mechanism may come back in: a mechanism that went into something is clear of it some distance
     * out from where it went in, wherever the In was aimed.
     */
    protected double closestOnInIn(double x, double y, double neverIn) {
        Pose at = inEnd != null ? inEnd : phase == Phase.IN ? robot.drive.pose() : null;
        return at == null ? neverIn : Math.hypot(at.x() - x, at.y() - y);
    }

    protected abstract double prepMs();
    protected abstract double prepWithinIn();
    /**
     * Prep during the line-up also waits until the robot faces the line-up's heading to within this
     * many degrees: a mechanism swung out while the robot still turns can catch a wall.
     */
    protected abstract double prepWithinDeg();
    protected abstract double atLineUpIn();
    protected abstract double atLineUpDeg();
    protected abstract double lineUpTimeoutMs();
    /**
     * The In starts once the robot is slower than this, inches/s (see {@link #SETTLE_MAX_MS}): the
     * grab's hand-over speed, from the drive before it. Slow, not still: a launch waits for still.
     */
    protected abstract double settledInPerSec();
    protected abstract double inSpeed();
    protected abstract double inTimeoutMs();
    protected abstract double stallProgressIn();
    protected abstract double stallMs();
    protected abstract double dwellMs();
    /** The dwell ends this long after the intake current's last spike, ms; 0 turns it off. */
    protected abstract double dwellQuietMs();
    /** The dwell ends if the current has had no spike this far into it, ms; 0 turns it off. */
    protected abstract double dwellEmptyMs();
    /**
     * Whether the dwell may end now because the lane is full: a state the colour sensor already
     * keeps current ({@code ColorSensorSubsystem.full()}), read here once a loop, never hardware.
     * Never, by default.
     */
    protected boolean dwellFull() {
        return false;
    }
    /**
     * Whether the last dwell is held for something other than the grab: then only {@link #stayOver}
     * ends it. False for a plain grab.
     */
    protected boolean dwellStays() {
        return false;
    }

    /** With {@link #dwellStays}: why the last dwell ends this loop, for the log, or null while it goes on. */
    protected String stayOver() {
        return null;
    }

    /**
     * The dwell's time counts from the In's contact (the robot's last progress) rather than from the
     * stall being declared {@link #stallMs} later. Off by default.
     */
    protected boolean dwellFromContact() {
        return false;
    }

    /**
     * The grab ends once the robot has backed this far from where its last In ended, inches, without
     * finishing the Back's path; 0 (the default) backs all the way to where the In started.
     */
    protected double handOverBackIn() {
        return 0.0;
    }

    /**
     * The Back ends where it is once the robot has got no closer to where the In started for this
     * long, ms; 0 (the default) waits for the Back's path, up to {@link #backTimeoutMs}.
     */
    protected double backStallMs() {
        return 0.0;
    }

    /** How many times the grab goes in; 1 by default (see the class comment). */
    protected int pushCount() {
        return 1;
    }

    /** Several pushes: the length of every dwell but the last, ms. Nothing ends it sooner but the driver. */
    protected double firstDwellMs() {
        return 600;
    }

    /** Several pushes: how far the robot backs off between Ins, inches; under 1 is no further In. */
    protected double backOffIn() {
        return 3.0;
    }

    /** Several pushes: a back-off gives up after this long, ms, and the next In starts from there. */
    protected double backOffTimeoutMs() {
        return 600;
    }

    /** Several pushes: the last dwell's cap, ms, in place of {@link #dwellMs}. */
    protected double lastDwellMs() {
        return 500;
    }

    /**
     * An Auto's In that stalls at least this far short of its pose, inches, backs off and goes in
     * once more ({@link #retryPush}); 0 (the default) never. Only on a grab of one push.
     */
    protected double retryShortIn() {
        return 0.0;
    }

    /** That retry: how far the robot backs off before going in again, inches, mechanisms still out. */
    protected double retryBackOffIn() {
        return 3.0;
    }

    /** That retry: the seconds it adds to the grab, which the Auto must have ({@link #mayTakeMoreTime}). */
    protected double retryExtraS() {
        return 0.0;
    }

    /**
     * One more push when the dwell of a one-push grab ends with nothing taken in ({@link #tookNothing});
     * see the class comment. Off by default.
     */
    protected boolean pushAgainIfEmpty() {
        return false;
    }

    /** With {@link #pushAgainIfEmpty}: nothing has come in on this grab so far. Read as the dwell ends. */
    protected boolean tookNothing() {
        return false;
    }

    /** That push again: the seconds it adds, which an Auto must have ({@link #mayTakeMoreTime}). */
    protected double pushAgainExtraS() {
        return 0.0;
    }

    /**
     * Called every loop while the grab runs, after the intake's current is read: a subclass's own
     * watch of what is coming in (a FLOWER pick counts the pieces the colour sensor sees arrive).
     * Reads state its subsystems already keep current, never hardware.
     */
    protected void watch() {
    }

    /**
     * Whether the Auto can give this running grab {@code seconds} more: its endgame guard's answer
     * ({@code AutoKit.grantGrabSeconds}), which also extends the card's timeout by that much when
     * it says yes. Never, by default (the button, and a grab with nobody to ask).
     */
    protected boolean mayTakeMoreTime(double seconds) {
        return false;
    }

    /** A current this many amps over the roller's free-running current is a piece. */
    protected abstract double spikeAboveAmps();
    protected abstract double dwellPushPower();
    protected abstract double backSpeed();
    protected abstract double unprepAfterBackIn();
    protected abstract double backTimeoutMs();
    protected abstract double headingKp();
    protected abstract double lateralKp();
    protected abstract double maxCorrection();

    // --------------------------------------------------------------------------- the routine

    /**
     * An Auto's card for a grab: the whole grab from where the robot is, as if the button were held
     * to the end, with the subclass's square-up ({@link #autoLineUp}) in place of the button's line-up. It ends when the grab does (done, stopped or refused, each in the
     * match log); cut short by the card's timeout, it stops the grab where it is. It does not
     * require the drive (see the class comment).
     */
    protected static Command command(java.util.function.Supplier<GrabRoutine> make) {
        final GrabRoutine[] grab = new GrabRoutine[1];
        return new CommandBuilder()
                .setStart(() -> {
                    grab[0] = make.get();
                    grab[0].update(true, false);
                })
                .setExecute(() -> grab[0].update(true, false))
                .setDone(() -> grab[0].finished())
                .setEnd(end -> {
                    if (grab[0].active()) grab[0].update(false, false);
                });
    }

    /** Whether a grab is driving the robot, so the OpMode must leave the drive alone. */
    public boolean active() {
        return phase == Phase.LINE_UP || phase == Phase.PREP || phase == Phase.IN
                || phase == Phase.DWELL || phase == Phase.BACK_OFF || phase == Phase.SWEEP || phase == Phase.BACK;
    }

    /** The grab has ended: done, stopped, or refused. */
    public boolean finished() {
        return phase == Phase.DONE || phase == Phase.ABORTED || phase == Phase.REFUSED;
    }

    public Phase phase() {
        return phase;
    }

    /**
     * One step, every loop.
     *
     * @param held         the button is held (an Auto's card holds it to the end)
     * @param sticksMoved  a drive stick is off centre: the driver wants the robot back
     */
    public void update(boolean held, boolean sticksMoved) {
        long now = System.nanoTime();
        if (!held && !(finishing && active())) {
            // A later In of a grab of several pushes counts as the dwell does: it has been in once.
            boolean secondIn = lineUp && phase == Phase.IN && pushes >= 2;
            if (active() && (releaseFinishes(phase, lineUp) || secondIn)) {
                finishing = true;
                event.accept(String.format(Locale.US, "%s: let go in %s, %.2f s in: done, backing out",
                        what(), phase, ms(now, phaseStartNs) / 1000.0));
                if (phase == Phase.DWELL || phase == Phase.BACK_OFF || phase == Phase.SWEEP || secondIn) {
                    if (sticksMoved) {
                        abort(now, "sticks moved");
                    } else if (phase == Phase.DWELL) {
                        dwellEndWhy = "let go";
                        endDwell(now, robot.drive.pose());
                    } else {
                        if (secondIn) inEndWhy = "let go";
                        startBack(now, robot.drive.pose());
                    }
                }
                return;
            }
            if (active()) abort(now, "released");
            phase = Phase.IDLE;
            return;
        }
        if (phase == Phase.IDLE) {
            start(now);
            return;
        }
        if (!active()) return; // DONE, ABORTED or REFUSED: wait for the button to be let go
        if (sticksMoved) {
            abort(now, "sticks moved");
            return;
        }
        Pose pose = robot.drive.pose();
        double remaining = Math.hypot(in.x() - pose.x(), in.y() - pose.y());
        // A reject burst reverses the roller, and its spike is not a piece coming in; the hold-off
        // stops it. Neither is read, and the dwell keeps its own clock (dwellMs still caps it).
        if (prepped && !robot.intake.rejectActive()) dwell.observe(ms(now, startNs), robot.intake.currentAmps(), nn(spikeAboveAmps()));
        watch();
        switch (phase) {
            case LINE_UP:
                if (Math.abs(Math.toDegrees(wrapRad(in.heading() - pose.heading()))) <= nn(prepWithinDeg())
                        && mayPrepAt(pose) && steadyForPrep()) {
                    prepIfClose(now, remaining); // in is the line-up pose until the line-up ends
                }
                // Pressed against a wall short of the line-up pose: the path can never end, so a stall
                // within lineUpStallWithinIn ends it, holding where it stopped, turned to face the way in.
                if (remaining < bestRemainingIn - nn(stallProgressIn())) {
                    bestRemainingIn = remaining;
                    progressNs = now;
                }
                if (poweredPress) {
                    // Progress is toward the wall only: across the wall's line to the press pose.
                    double toWall = pressToWallIn(pose, in);
                    if (toWall < pressBestIn - nn(stallProgressIn())) {
                        pressBestIn = toWall;
                        progressNs = now;
                    }
                    if (lineUpDoneNs < 0 && ms(now, phaseStartNs) > nn(pressMinMs())
                            && ms(now, progressNs) > nn(pressContactMs()) && toWall <= nn(lineUpStallWithinIn())) {
                        event.accept(String.format(Locale.US, "%s: press at the wall, %.1f in short of its aim, %.2f s in",
                                what(), toWall, ms(now, phaseStartNs) / 1000.0));
                        robot.drive.setAccelLimited(true);
                        robot.drive.hold(new Pose(pose.x(), pose.y(), in.heading()));
                        lineUpDoneNs = now;
                    } else if (lineUpDoneNs < 0) {
                        press(pose);
                    }
                } else if (!robot.drive.pathDone() && remaining <= nn(lineUpStallWithinIn()) && stalled(now, phaseStartNs)) {
                    event.accept(String.format(Locale.US, "%s: line-up stalled %.1f in short, %.2f s in: against the wall, going on",
                            what(), remaining, ms(now, phaseStartNs) / 1000.0));
                    robot.drive.hold(new Pose(pose.x(), pose.y(), in.heading()));
                }
                boolean pathDone = poweredPress ? lineUpDoneNs >= 0 : robot.drive.pathDone();
                if (pathDone && lineUpDoneNs < 0) lineUpDoneNs = now;
                boolean facing = Math.abs(Math.toDegrees(wrapRad(in.heading() - pose.heading())))
                        <= nn(atLineUpDeg());
                // The follower holds, and turns, after the path; wait for it to face, but not long.
                if (pathDone && (facing || ms(now, lineUpDoneNs) >= SETTLE_MAX_MS)) {
                    pose = robot.drive.pose(); // where the line-up ended, not where this loop began
                    InPlan plan = inPose(pose, true);
                    if (plan.in == null) {
                        abort(now, plan.refusal);
                        return;
                    }
                    in = plan.in;
                    // Prepped by now whatever prepWithinIn says, unless the robot is still turning: then
                    // the PREP phase does it once it is steady.
                    if (steadyForPrep()) prepIfClose(now, 0.0);
                    home = pose;
                    next(now, Phase.PREP);
                } else if (ms(now, phaseStartNs) > nn(lineUpLimitMs)) {
                    abort(now, lineUp ? "line-up timed out" : "square-up timed out");
                }
                break;
            case PREP:
                // The follower holds where the line-up ended until the next drive command.
                if (!prepped) {
                    // Held back because the robot was still turning: prep once it is steady, but not
                    // for long (a robot that never quite stops turning still goes).
                    if (!steadyForPrep() && ms(now, phaseStartNs) < SETTLE_MAX_MS) break;
                    prepIfClose(now, 0.0);
                }
                if (ms(now, preppedNs) >= nn(prepMs())
                        && (settled(robot.drive.speedInPerSec(), settledInPerSec())
                                || ms(now, phaseStartNs) >= SETTLE_MAX_MS)) {
                    progressNs = now;
                    bestRemainingIn = remaining;
                    pushes = 1;
                    next(now, Phase.IN);
                    driveIn(now, pose, in, remaining);
                }
                break;
            case IN:
                if (overPose != null && !pushing) {
                    // A two-step In's first leg: over to the wall's line. Its end, a stall (against
                    // the side wall) or the path's end, starts the push.
                    double toOver = Math.hypot(overPose.x() - pose.x(), overPose.y() - pose.y());
                    if (toOver < overBestIn - nn(stallProgressIn())) {
                        overBestIn = toOver;
                        progressNs = now;
                    }
                    String overWhy = robot.drive.pathDone() ? "path done"
                            : stalled(now, phaseStartNs) ? String.format(Locale.US, "stalled %.1f in short", toOver)
                            : null;
                    if (overWhy != null) {
                        startPush(now, pose, remaining, overWhy);
                        break;
                    }
                    if (ms(now, phaseStartNs) > nn(inTimeoutMs())) {
                        inEndWhy = String.format(Locale.US, "timed out on the way over, %.1f in short", remaining);
                    }
                } else {
                    if (remaining < bestRemainingIn - nn(stallProgressIn())) {
                        bestRemainingIn = remaining;
                        progressNs = now;
                    }
                    if (pushing) {
                        // The second leg: no path, so no braking at its end; the wall stops it.
                        if (remaining <= 0.5) {
                            inEndWhy = "reached";
                        } else if (stalled(now, pushStartNs)) {
                            inEndWhy = String.format(Locale.US, "stalled %.1f in short, pushing", remaining);
                        } else if (ms(now, phaseStartNs) > nn(inTimeoutMs())) {
                            inEndWhy = String.format(Locale.US, "timed out %.1f in short, pushing", remaining);
                        } else {
                            steer(pose, inPushPower());
                        }
                    } else if (robot.drive.pathDone()) {
                        pose = robot.drive.pose();
                        remaining = Math.hypot(in.x() - pose.x(), in.y() - pose.y());
                        inEndWhy = remaining <= 0.5 ? "reached"
                                : String.format(Locale.US, "path done %.1f in short", remaining);
                    } else if (stalled(now, phaseStartNs)) {
                        inEndWhy = String.format(Locale.US, "stalled %.1f in short", remaining);
                    } else if (ms(now, phaseStartNs) > nn(inTimeoutMs())) {
                        inEndWhy = String.format(Locale.US, "timed out %.1f in short", remaining);
                    }
                }
                if (!inEndWhy.isEmpty()) {
                    pushing = false;
                    robot.drive.setAccelLimited(true);
                    inEnd = pose;
                    double shortIn = Math.hypot(in.x() - pose.x(), in.y() - pose.y());
                    double room = Math.hypot(home.x() - pose.x(), home.y() - pose.y());
                    if (retryPush(nn(retryShortIn()), inAuto(), pushCount(), pushes, retried, inEndWhy, shortIn, room)) {
                        // Stalled far short: it never reached what it went for. Push once more rather
                        // than dwell here, if the Auto has the time for it.
                        if (mayTakeMoreTime(nn(retryExtraS()))) {
                            retried = true;
                            retryBackingOff = true;
                            next(now, Phase.BACK_OFF);
                            event.accept(String.format(Locale.US,
                                    "%s: the push stalled %.1f in short (%.1f or more): backing off %.1f in to push once more",
                                    what(), shortIn, nn(retryShortIn()), nn(retryBackOffIn())));
                            drivePath(pose, backOffPose(pose, home, nn(retryBackOffIn())), backSpeed());
                            break;
                        }
                        event.accept(String.format(Locale.US,
                                "%s: the push stalled %.1f in short, but there is no time to push again: dwelling here",
                                what(), shortIn));
                    }
                    // Stalled: the robot has been against it since its last progress.
                    dwellFromNs = dwellFromContact() && inEndWhy.startsWith("stalled") ? progressNs : now;
                    next(now, Phase.DWELL);
                    steer(pose, dwellPushPower());
                }
                break;
            case DWELL:
                if (anotherInAhead(pushCount(), pushes, nn(backOffIn()),
                        Math.hypot(home.x() - pose.x(), home.y() - pose.y()))) {
                    // Not the last dwell: its own length, and a full lane does not end it (the full
                    // sensor has latched on one or two pieces held at the mouth).
                    if (ms(now, dwellFromNs) >= nn(firstDwellMs())) {
                        dwellEndWhy = "going in again";
                        next(now, Phase.BACK_OFF);
                        drivePath(pose, backOffPose(pose, home, nn(backOffIn())), backSpeed());
                    } else {
                        steer(pose, dwellPushPower());
                    }
                    break;
                }
                // A grab that stays for something else (a volley fired from the FLOWER) ends its last
                // dwell on that alone; its own cap, the full lane and the current do not.
                String why = dwellStays() ? stayOver()
                        : dwellEnd(ms(now, dwellFromNs) >= nn((pushCount() >= 2 || pushedAgain) && pushes >= 2 ? lastDwellMs() : dwellMs()), dwellFull(),
                        dwell.done(ms(now, startNs), ms(phaseStartNs, startNs), dwellQuietMs(), dwellEmptyMs()),
                        dwell.sawSpike());
                if (why != null && !dwellStays() && pushAgain(pushAgainIfEmpty(), pushCount(), pushes,
                        retried || pushedAgain, why, tookNothing(), nn(backOffIn()),
                        Math.hypot(home.x() - pose.x(), home.y() - pose.y()))) {
                    // Nothing came in: go in once more rather than leave empty, if there is the time.
                    if (lineUp || mayTakeMoreTime(nn(pushAgainExtraS()))) {
                        pushedAgain = true;
                        dwellEndWhy = why + ", too few in: going in again";
                        next(now, Phase.BACK_OFF);
                        event.accept(String.format(Locale.US,
                                "%s: too few came in on the push: backing off %.1f in to push once more",
                                what(), nn(backOffIn())));
                        drivePath(pose, backOffPose(pose, home, nn(backOffIn())), backSpeed());
                        break;
                    }
                    event.accept(String.format(Locale.US,
                            "%s: nothing came in on the push, but there is no time to push again", what()));
                }
                if (why != null) {
                    dwellEndWhy = why;
                    endDwell(now, pose);
                } else {
                    steer(pose, dwellPushPower());
                }
                break;
            case BACK_OFF:
                // Mechanisms stay out; the roller takes what the first In shook loose.
                if (robot.drive.pathDone() || ms(now, phaseStartNs) > nn(backOffTimeoutMs())) {
                    // A retry's In is still the one push the grab planned; another push is the next.
                    if (retryBackingOff) {
                        retryBackingOff = false;
                    } else {
                        pushes++;
                    }
                    inEndWhy = "";
                    dwellEndWhy = "";
                    progressNs = now;
                    bestRemainingIn = remaining;
                    next(now, Phase.IN);
                    driveIn(now, pose, in, remaining);
                }
                break;
            case SWEEP: {
                double toEnd = Math.hypot(sweepEnd.x() - pose.x(), sweepEnd.y() - pose.y());
                if (toEnd < sweepBestIn - nn(stallProgressIn())) {
                    sweepBestIn = toEnd;
                    progressNs = now;
                }
                String sweepWhy = robot.drive.pathDone() ? "path done"
                        : dwellFull() ? "full"
                        : stalled(now, phaseStartNs) ? String.format(Locale.US, "stalled %.1f in short", toEnd)
                        : ms(now, phaseStartNs) > nn(sweepTimeoutMs()) ? "timed out" : null;
                if (sweepWhy != null) {
                    event.accept(String.format(Locale.US, "%s: sweep %.2f s (%s)", what(),
                            ms(now, phaseStartNs) / 1000.0, sweepWhy));
                    startBack(now, pose);
                }
                break;
            }
            case BACK:
                double backed = Math.hypot(pose.x() - inEnd.x(), pose.y() - inEnd.y());
                if (!unprepped && backed >= nn(unprepAfterBackIn())) {
                    unprepped = true;
                    unprep();
                }
                double toHome = Math.hypot(pose.x() - backTo.x(), pose.y() - backTo.y());
                if (toHome < backBestIn - nn(stallProgressIn())) {
                    backBestIn = toHome;
                    backProgressNs = now;
                }
                boolean backStalled = backStalled(ms(now, phaseStartNs), ms(now, backProgressNs), nn(backStallMs()));
                if (backStalled) {
                    event.accept(String.format(Locale.US, "%s: back out stalled %.1f in short, done there", what(), toHome));
                }
                if (robot.drive.pathDone() || ms(now, phaseStartNs) > nn(backTimeoutMs())
                        || handOverNow(nn(handOverBackIn()), backed) || backStalled) {
                    finish(now);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Why the dwell ends this loop, for the log, or null while it goes on: the lane is full
     * ({@code full}), then the cap ({@code capped}), then the intake current's answer
     * ({@code currentDone}: "pieces in" after a spike, else "nothing came").
     */
    static String dwellEnd(boolean capped, boolean full, boolean currentDone, boolean sawSpike) {
        if (full) return "full";
        if (capped) return "dwellMs";
        if (currentDone) return sawSpike ? "pieces in" : "nothing came";
        return null;
    }

    /**
     * Whether letting go of the button in {@code phase} means done (back out on its own) rather than
     * stop here: during the dwell and the back-out, on the button only. An Auto's card lets go only
     * when it is cut short, which always stops the grab.
     */
    static boolean releaseFinishes(Phase phase, boolean button) {
        return button && (phase == Phase.DWELL || phase == Phase.BACK_OFF || phase == Phase.SWEEP
                || phase == Phase.BACK);
    }

    /**
     * Whether another In follows the dwell now running: the grab goes in {@code pushCount} times and
     * this is not the last, the back-off is a real move (1 in or more) and there is that much room
     * behind the robot before where its In started.
     */
    static boolean anotherInAhead(int pushCount, int pushes, double backOffIn, double roomIn) {
        return pushes >= 1 && pushes < pushCount && backOffIn >= 1.0 && roomIn >= 1.0;
    }

    /**
     * Whether the In that just ended earns one more push: {@code retryShortIn} is on (over 0), it is
     * an Auto's card ({@code auto}), the grab plans one push and this is it, it has not retried
     * already, the In ended by stalling ({@code inEndWhy}) at least {@code retryShortIn} short of
     * its pose ({@code shortIn}), and there is at least an inch to back off into ({@code roomIn}).
     * Whether the Auto has the time is asked after ({@link #mayTakeMoreTime}).
     */
    static boolean retryPush(double retryShortIn, boolean auto, int pushCount, int pushes, boolean retried,
                             String inEndWhy, double shortIn, double roomIn) {
        return retryShortIn > 0.0 && auto && pushCount == 1 && pushes == 1 && !retried
                && inEndWhy.startsWith("stalled") && shortIn >= retryShortIn && roomIn >= 1.0;
    }

    /**
     * Whether the dwell that just ended ({@code why}) earns one more push because nothing came in: it is
     * on, the grab plans one push and this is it, it has not pushed again or retried already, the
     * dwell did not end on a full lane or the button let go, {@code tookNothing}, and the back-off is a
     * real move (1 in or more) with that much room behind the robot. Whether an Auto has the time is
     * asked after ({@link #mayTakeMoreTime}).
     */
    static boolean pushAgain(boolean on, int pushCount, int pushes, boolean already, String why,
                             boolean tookNothing, double backOffIn, double roomIn) {
        return on && pushCount == 1 && pushes == 1 && !already && tookNothing
                && !"full".equals(why) && !"let go".equals(why)
                && backOffIn >= 1.0 && roomIn >= 1.0;
    }

    /**
     * Whether the Back has stalled short of where the In started: {@code backStallMs} is on (over 0),
     * the Back is past its first moments (a path ramps up from rest), and the robot has not got
     * {@code stallProgressIn} closer for {@code backStallMs}. The grab is then done where it is.
     */
    static boolean backStalled(double sinceStartMs, double sinceProgressMs, double backStallMs) {
        return backStallMs > 0.0 && sinceStartMs > 2 * backStallMs && sinceProgressMs > backStallMs;
    }

    /**
     * Whether the Back hands the robot over now, {@code backedIn} from where the last In ended:
     * {@code handOverBackIn} is on (over 0) and the robot has backed that far.
     */
    static boolean handOverNow(double handOverBackIn, double backedIn) {
        return handOverBackIn > 0.0 && backedIn >= handOverBackIn;
    }

    /**
     * Where a grab of several pushes backs off to: {@code backOffIn} from {@code at} toward {@code home} (where
     * the In started), never past it, facing as {@code home} does.
     */
    static Pose backOffPose(Pose at, Pose home, double backOffIn) {
        double room = Math.hypot(home.x() - at.x(), home.y() - at.y());
        if (!(room > 1e-6)) return new Pose(at.x(), at.y(), home.heading());
        double f = Math.min(1.0, nn(backOffIn) / room);
        return new Pose(at.x() + f * (home.x() - at.x()), at.y() + f * (home.y() - at.y()), home.heading());
    }

    /** For the Match page: what a grab is doing, or how the last one went. Empty before the first. */
    public String line() {
        if (active()) {
            return String.format(Locale.US, "%s: %s %.1f s · %s", what(), phase,
                    ms(System.nanoTime(), startNs) / 1000.0, target);
        }
        return result;
    }

    // ------------------------------------------------------------------ steps

    private void start(long now) {
        startNs = now;
        phaseStartNs = now;
        Arrays.fill(phaseMs, 0.0);
        prepped = false;
        unprepped = false;
        pushes = 0;
        retried = false;
        pushedAgain = false;
        retryBackingOff = false;
        finishing = false;
        lineUpDoneNs = -1;
        poweredPress = false;
        dwell.reset();
        dwellEndWhy = "";
        inEnd = null;
        inEndWhy = "";
        Pose pose = robot.drive.pose();
        if (pose == null) {
            refuse("no Pinpoint");
            return;
        }
        if (!robot.drive.poseReferenced()) {
            refuse(robot.drive.notReferencedWhy());
            return;
        }
        String found = findTarget(pose);
        if (found == null) {
            refuse(noTargetWhy());
            return;
        }
        target = found;
        try {
            robot.drive.preparePathFollowing();
        } catch (RuntimeException e) {
            refuse("no path following on this robot: " + e.getMessage());
            return;
        }
        long ready = readySinceNs();
        if (ready != 0) {
            // Made ready on the way here: the prep wait counts from then, and is usually over.
            prepped = true;
            preppedNs = ready;
            prep();
            robot.intake.readCurrentEveryLoop(true);
            event.accept(String.format(Locale.US, "%s: prep done on the way in, %.2f s ago", what(),
                    ms(now, ready) / 1000.0));
        }
        boolean there = true;
        Pose lineUpPose = null;
        if (lineUp) {
            lineUpPose = lineUpPose();
        } else {
            InPlan square = autoLineUp(pose);
            if (square != null && square.in == null) {
                refuse(square.refusal);
                return;
            }
            if (square != null) lineUpPose = square.in;
        }
        boolean squares = lineUpPose != null;
        lineUpLimitMs = lineUp ? lineUpTimeoutMs() : autoLineUpTimeoutMs();
        if (squares) {
            // Not "there" where prep may not start: the line-up moves the robot out first.
            there = atPose(pose, lineUpPose, nn(atLineUpIn()), nn(atLineUpDeg())) && mayPrepAt(pose);
            if (!there) {
                in = lineUpPose; // what "remaining" measures until the line-up is done
                poweredPress = nn(pressPower()) > 0.0;
                if (poweredPress) {
                    pressBestIn = Double.MAX_VALUE;
                    robot.drive.setAccelLimited(false); // straight to the press power, no ramp
                    press(pose);
                } else {
                    // The same call shape as the generated Autos' paths.
                    robot.drive.setAccelLimited(true);
                    robot.drive.follow(Paths.line(pose, lineUpPose).heading(
                            Interpolator.piecewise().until(1, Interpolator.linear(pose, lineUpPose))));
                }
            }
        }
        if (there) {
            InPlan plan = inPose(pose, squares);
            if (plan.in == null) {
                refuse(plan.refusal);
                return;
            }
            in = plan.in;
            home = pose;
        }
        progressNs = now; // the line-up's stall clock (lineUpStallWithinIn)
        bestRemainingIn = Double.MAX_VALUE;
        phase = there ? Phase.PREP : Phase.LINE_UP;
        event.accept(String.format(Locale.US, "%s: start, %s, from (%.1f, %.1f, %.0f°)%s%s", what(), target,
                pose.x(), pose.y(), Math.toDegrees(pose.heading()),
                !lineUp && !squares ? ", from here (Auto)"
                        : !lineUp ? (there ? ", Auto, already square" : ", Auto, squaring up")
                        : there ? ", already lined up" : "",
                startNote()));
        if (there && steadyForPrep()) prepIfClose(now, 0.0); // else the PREP phase, once steady
    }

    /** Prep, once {@code remainingIn} is within reach. Once. */
    private void prepIfClose(long now, double remainingIn) {
        if (prepped || remainingIn > nn(prepWithinIn())) return;
        prepped = true;
        preppedNs = now;
        prep();
        robot.intake.readCurrentEveryLoop(true);
        event.accept(String.format(Locale.US, "%s: prep, %.1f in to go, %.2f s in", what(),
                Math.max(0.0, remainingIn), ms(now, startNs) / 1000.0));
    }

    private void next(long now, Phase to) {
        double took = ms(now, phaseStartNs);
        phaseMs[phase.ordinal()] += took; // several pushes run IN and DWELL more than once: the totals add up
        event.accept(String.format(Locale.US, "%s: %s %.2f s%s, then %s", what(), phase,
                took / 1000.0,
                phase == Phase.IN ? " (" + inEndWhy + ")"
                        : phase == Phase.DWELL && !dwellEndWhy.isEmpty() ? " (" + dwellEndWhy + ")" : "", to));
        phase = to;
        phaseStartNs = now;
    }

    /** The dwell is over: sweep, when the subclass gives one ({@link #sweepPose}), else back out. */
    private void endDwell(long now, Pose pose) {
        Pose sweep = sweepPose(pose);
        if (sweep != null && Math.hypot(sweep.x() - pose.x(), sweep.y() - pose.y()) >= 1.0) {
            next(now, Phase.SWEEP);
            sweepEnd = sweep;
            sweepBestIn = Math.hypot(sweep.x() - pose.x(), sweep.y() - pose.y());
            progressNs = now;
            drivePathTurning(pose, sweep, sweepSpeed(), sweepTurnFraction());
            return;
        }
        startBack(now, pose);
    }

    /** The dwell is over (its time, or the button let go): back out to where the In started. */
    private void startBack(long now, Pose pose) {
        boolean swept = phase == Phase.SWEEP;
        next(now, Phase.BACK);
        if (swept) {
            // Straight back from where the sweep ended; the hand-over and unprep count from there.
            backTo = afterSweepBackPose(pose);
            inEnd = pose;
        } else {
            backTo = home;
        }
        backBestIn = Math.hypot(pose.x() - backTo.x(), pose.y() - backTo.y());
        backProgressNs = now;
        driveCurve(pose, backTo, backSpeed(), swept ? null : backControl(pose, home));
    }

    private void finish(long now) {
        phaseMs[phase.ordinal()] += ms(now, phaseStartNs);
        stopAll();
        phase = Phase.DONE;
        result = String.format(Locale.US,
                "Last %s: %.2f s · line-up %.2f, prep %.2f, in %.2f (%s), dwell %.2f, %sback %.2f%s", what(),
                ms(now, startNs) / 1000.0, phaseMs[Phase.LINE_UP.ordinal()] / 1000.0,
                phaseMs[Phase.PREP.ordinal()] / 1000.0, phaseMs[Phase.IN.ordinal()] / 1000.0, inEndWhy,
                phaseMs[Phase.DWELL.ordinal()] / 1000.0,
                phaseMs[Phase.SWEEP.ordinal()] > 0 ? String.format(Locale.US, "sweep %.2f, ",
                        phaseMs[Phase.SWEEP.ordinal()] / 1000.0) : "",
                phaseMs[Phase.BACK.ordinal()] / 1000.0,
                pushes >= 2 ? String.format(Locale.US, " · %d pushes: in and dwell add them all, back-offs %.2f",
                        pushes, phaseMs[Phase.BACK_OFF.ordinal()] / 1000.0)
                        : retried ? String.format(Locale.US, " · pushed once more after stalling short: in adds both, back-off %.2f",
                        phaseMs[Phase.BACK_OFF.ordinal()] / 1000.0) : "");
        event.accept(what() + ": done, " + target + ". " + result);
    }

    private void abort(long now, String why) {
        String during = phase.toString();
        stopAll();
        phase = Phase.ABORTED;
        result = String.format(Locale.US, "Last %s: stopped in %s after %.2f s (%s)", what(),
                during, ms(now, startNs) / 1000.0, why);
        event.accept(what() + ": " + result);
    }

    private void refuse(String why) {
        phase = Phase.REFUSED;
        result = what() + " refused: " + why;
        event.accept(what() + ": refused, " + why);
        refused();
    }

    /**
     * A refused grab undoes what its approach set up: nothing went into anything, so a mechanism an
     * approach lowered comes back at once (19429's L-NoCross, 4 Dec 2026: the FLOWER pick refused and
     * the stick stayed down to the park). The default stops the mechanisms as any end does.
     */
    protected void refused() {
        stopMechanisms();
    }

    /** Drive stops (the sticks take the next loop), and the mechanisms stop. */
    private void stopAll() {
        pushing = false;
        robot.drive.setAccelLimited(true);
        robot.drive.drive(0.0, 0.0, 0.0);
        robot.intake.readCurrentEveryLoop(false);
        stopMechanisms();
    }

    /**
     * A Pedro path straight from {@code from} to {@code to}, turning to {@code to}'s heading, capped
     * at {@code speed} of the robot's top path speed: the In and the Back, which the Visualizer draws
     * as the same straight lines.
     */
    /** {@link #drivePath}, turning to {@code to}'s heading over the first {@code turnFraction} of it. */
    private void drivePathTurning(Pose from, Pose to, double speed, double turnFraction) {
        double t = Double.isFinite(turnFraction) ? Math.max(0.05, Math.min(1.0, turnFraction)) : 1.0;
        if (t >= 1.0) {
            drivePath(from, to, speed);
            return;
        }
        Path path = Paths.line(from, to)
                .heading(Interpolator.piecewise().until(t, Interpolator.linear(from, to))
                        .until(1, Interpolator.constant(to)))
                .with(speedCap(speed));
        robot.drive.setAccelLimited(true);
        robot.drive.follow(path);
    }

    private void drivePath(Pose from, Pose to, double speed) {
        Path path = Paths.line(from, to)
                .heading(Interpolator.piecewise().until(1, Interpolator.linear(from, to)))
                .with(speedCap(speed));
        robot.drive.setAccelLimited(true);
        robot.drive.follow(path);
    }

    /**
     * The In: straight from {@code from} to {@code to} ({@link #drivePath}), or, when the subclass
     * gives one ({@link #inControl}), a curve through that control point, holding the heading turn
     * to {@code to}'s as a straight In does.
     */
    private void driveIn(long now, Pose from, Pose to, double remaining) {
        pushing = false;
        overPose = inOver(from, to);
        if (overPose != null) {
            overBestIn = Math.hypot(overPose.x() - from.x(), overPose.y() - from.y());
            if (overBestIn < 1.0) {
                // Already on the wall's line: straight to the push.
                startPush(now, from, remaining, "already there");
                return;
            }
            drivePath(from, overPose, inSpeed());
            return;
        }
        driveCurve(from, to, inSpeed(), inControl(from, to));
    }

    /**
     * A two-step In's second leg: straight at {@link #in} at {@link #inPushPower}, steered onto its
     * line and heading as the dwell is, with no acceleration limit, until the robot stalls against
     * the wall. No Pedro path, so nothing brakes before the wall.
     */
    private void startPush(long now, Pose pose, double remaining, String overWhy) {
        event.accept(String.format(Locale.US, "%s: over to the wall %.2f s (%s), then pushing in", what(),
                ms(now, phaseStartNs) / 1000.0, overWhy));
        pushing = true;
        pushStartNs = now;
        progressNs = now;
        bestRemainingIn = remaining;
        robot.drive.setAccelLimited(false);
        steer(pose, inPushPower());
    }

    /** Less than {@link #stallProgressIn} of progress for {@link #stallMs}, not in a leg's first moments (a path ramps up from rest). */
    private boolean stalled(long now, long legStartNs) {
        return ms(now, legStartNs) > 2 * nn(stallMs()) && ms(now, progressNs) > nn(stallMs());
    }

    /** {@link #drivePath} when {@code control} is null, else a curve through it, the heading as a straight path's. */
    private void driveCurve(Pose from, Pose to, double speed, Pose control) {
        if (control == null) {
            drivePath(from, to, speed);
            return;
        }
        Path path = Paths.curve(from, control, to)
                .heading(Interpolator.piecewise().until(1, Interpolator.linear(from, to)))
                .with(speedCap(speed));
        robot.drive.setAccelLimited(true);
        robot.drive.follow(path);
    }

    /**
     * A control point for the Back's path, as {@link #inControl} is for the In's: a GARDEN gather's
     * backs straight up the side wall before turning off it. Null (the default): a straight Back.
     */
    protected Pose backControl(Pose from, Pose to) {
        return null;
    }

    /**
     * A control point for the In's path, which then curves through it rather than running straight:
     * a GARDEN gather's reaches the side wall's line before the audience wall. Null (the default): a
     * straight In.
     */
    protected Pose inControl(Pose from, Pose to) {
        return null;
    }

    /**
     * A two-step In: where its first leg, a Pedro path, ends; then the robot pushes straight at the
     * In's end ({@link #inPushPower}) until it stalls. Null (the default): the In is one path
     * ({@link #inControl}). A GARDEN gather's, with its switch: over to the side wall's line first.
     */
    protected Pose inOver(Pose from, Pose to) {
        return null;
    }

    /**
     * Where a sweep after the dwell drives to, from {@code from} (where the dwell ended), with the
     * mechanisms still running; null (the default) for none: the Back starts at once. A GARDEN gather's
     * slides along the audience wall, over the row of POLLEN. It ends at its path's end, on a stall, on a
     * full lane ({@link #dwellFull}) or at {@link #sweepTimeoutMs}; letting go of the button during it means
     * done, as in the dwell. The Back then goes to {@link #afterSweepBackPose}, straight.
     */
    protected Pose sweepPose(Pose from) {
        return null;
    }

    /** How much of the sweep its turn to {@link #sweepPose}'s heading takes, 0 to 1; 1 (the default): all of it. */
    protected double sweepTurnFraction() {
        return 1.0;
    }

    /** The sweep's speed cap, a fraction of the robot's top path speed. */
    protected double sweepSpeed() {
        return 0.5;
    }

    /** The sweep gives up after this long, ms. */
    protected double sweepTimeoutMs() {
        return 3000;
    }

    /** Where the Back goes after a sweep that ended at {@code sweepEnd}: where the In started, by default. */
    protected Pose afterSweepBackPose(Pose sweepEnd) {
        return home;
    }

    /** A two-step In's push: forward power, 0 to 1. */
    protected double inPushPower() {
        return 1.0;
    }

    /** Pedro's per-path cap on speed, as a fraction of the active robot's top path speed. */
    private static Modifier speedCap(double fraction) {
        return Constants.forActiveRobot().foresightConfig.maxPathSpeed.at(unitFraction(fraction));
    }

    /**
     * One loop of a powered press toward {@code aim}: {@link #pressPower} across the wall's line, the
     * along-the-wall error closed as {@link #lateralKp} closes the dwell's, turning to {@code aim}'s heading.
     */
    private void press(Pose pose) {
        Pose aim = in;
        double[] v = pressCommand(pose, aim, nn(pressPower()), nn(pressAlongKp()), nn(pressMaxAlong()));
        double turn = clamp(pressTurnKp() * wrapRad(aim.heading() - pose.heading()), pressMaxTurn());
        robot.drive.driveRobotCentric(v[0], v[1], turn);
    }

    /**
     * A powered press's robot-centric {forward, left} at {@code pose}: {@code power} toward {@code aim}
     * across the wall's line (the robot's right as it faces {@code aim}'s heading), plus a correction
     * along the wall toward {@code aim}, at most {@code maxAlong}; scaled down so neither exceeds 1.
     */
    static double[] pressCommand(Pose pose, Pose aim, double power, double kAlong, double maxAlong) {
        double h = aim.heading();
        // Field unit vectors: into the wall is the aim's right, (sin h, -cos h); along is (cos h, sin h).
        double wx = Math.sin(h), wy = -Math.cos(h);
        double ax = Math.cos(h), ay = Math.sin(h);
        double along = (aim.x() - pose.x()) * ax + (aim.y() - pose.y()) * ay;
        double a = clamp(kAlong * along, maxAlong);
        double fx = power * wx + a * ax, fy = power * wy + a * ay;
        double th = pose.heading();
        double forward = fx * Math.cos(th) + fy * Math.sin(th);
        double left = -fx * Math.sin(th) + fy * Math.cos(th);
        double big = Math.max(1.0, Math.max(Math.abs(forward), Math.abs(left)));
        return new double[] {forward / big, left / big};
    }

    /** How far {@code pose} is from {@code aim} across the wall's line, inches: positive short of it. */
    static double pressToWallIn(Pose pose, Pose aim) {
        double h = aim.heading();
        return (aim.x() - pose.x()) * Math.sin(h) - (aim.y() - pose.y()) * Math.cos(h);
    }

    /** Robot-centric drive at {@code forward}, steering back onto the line into the In and square to it. */
    private void steer(Pose pose, double forward) {
        double lateral = lateralIn(pose.x(), pose.y(), in.x(), in.y(), in.heading());
        double headingError = wrapRad(in.heading() - pose.heading());
        robot.drive.driveRobotCentric(clamp(forward, 1.0),
                clamp(-lateralKp() * lateral, maxCorrection()),
                clamp(headingKp() * headingError, maxCorrection()));
    }

    // ------------------------------------------------------------- pure math

    /**
     * The longest a grab waits, ms, for the robot to face the line-up's heading after its path, and
     * again for it to slow below {@link #settledInPerSec} before the In: a robot that never quite
     * gets there still goes.
     */
    static final double SETTLE_MAX_MS = 500;

    /** Slower than {@code limitInPerSec}; an unknown speed counts as settled. */
    static boolean settled(double speedInPerSec, double limitInPerSec) {
        return Double.isNaN(speedInPerSec) || speedInPerSec < nn(limitInPerSec);
    }

    /**
     * How far (px, py) is past the point (cx, cy) along heading {@code h}, inches: negative before
     * it, positive beyond it.
     */
    static double alongTrackIn(double px, double py, double cx, double cy, double h) {
        return (px - cx) * Math.cos(h) + (py - cy) * Math.sin(h);
    }

    /**
     * How far (px, py) is to the left of the line through (cx, cy) along heading {@code h}, inches;
     * negative to the right. A robot facing along the line strafes right (negative) to correct a
     * positive value.
     */
    static double lateralIn(double px, double py, double cx, double cy, double h) {
        return -(px - cx) * Math.sin(h) + (py - cy) * Math.cos(h);
    }

    /**
     * Whether a target at {@code targetX} is on the same side of the centre line (x = the field's
     * centre) as a robot at {@code robotX}: the only targets an Auto may go to.
     */
    static boolean ownHalf(double robotX, double targetX) {
        double c = FieldFrame.FIELD_CENTRE_INCHES;
        return (robotX < c) == (targetX < c);
    }

    /** Whether {@code pose} is within {@code inches} and {@code degrees} of {@code target}. */
    static boolean atPose(Pose pose, Pose target, double inches, double degrees) {
        return Math.hypot(pose.x() - target.x(), pose.y() - target.y()) <= inches
                && Math.abs(Math.toDegrees(wrapRad(pose.heading() - target.heading()))) <= degrees;
    }

    /** An angle in (-π, π]. */
    static double wrapRad(double a) {
        double w = Math.IEEEremainder(a, 2 * Math.PI);
        return w <= -Math.PI ? w + 2 * Math.PI : w;
    }

    /** {@code value} clamped to ±{@code limit}; NaN and a bad limit give 0. */
    static double clamp(double value, double limit) {
        if (!(limit > 0.0) || Double.isNaN(value)) return 0.0;
        return Math.max(-limit, Math.min(limit, value));
    }

    /** A Panels-editable speed fraction in (0, 1]: a typo makes a slow drive, never a stopped or wild one. */
    static double unitFraction(double fraction) {
        if (!(fraction > 0.05)) return 0.05;
        return Math.min(1.0, fraction);
    }

    /** A Panels-editable distance or time: negative and NaN read as 0, so a typo stops early, never runs away. */
    static double nn(double value) {
        return value > 0.0 ? value : 0.0;
    }

    private static double ms(long now, long since) {
        return (now - since) / 1e6;
    }
}
