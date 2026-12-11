package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.autokit.AutoRegistry;
import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints;
import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints.Flower;
import org.firstinspires.ftc.teamcode.subsystems.LaneTracker;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoublePredicate;
import java.util.function.Supplier;

/**
 * Picks the nearest FLOWER: the stick down and the intake on, a push straight in to
 * {@link #contactStandoffIn(Flower)} from the FLOWER's centre, a dwell, and a back-out to where the push
 * started, the stick coming up on the way. The sequence is {@link GrabRoutine}'s, shared with the
 * GARDEN gather; this class says where a FLOWER is and what the stick does.
 *
 * <p>The one pick routine: the driver's FLOWER pick button runs it while held (BasicDriveTeleOp;
 * the button is in {@code controls/ControlScheme}), lining up first, square to the nearest FLOWER within {@link LineUp#maxRangeIn}, {@link LineUp#approachStandoffIn} back
 * ({@link FlowerFieldPoints}); an Auto's {@code PickFlower} card runs it to the end ({@link #command}),
 * squaring up first ({@link #squareUp}): onto the FLOWER's line, facing it, at the distance the
 * Auto's drive left the robot (held between {@link AutoSquareUp#minAutoStartIn} and {@link LineUp#approachStandoffIn}),
 * so the push always goes in along the FLOWER's line however the Auto's drawing approached it. It
 * refuses a spot more than {@link AutoSquareUp#autoMaxOffIn} off that line or {@link AutoSquareUp#autoMaxOffDeg} from facing
 * the FLOWER: that is a drawing error, not something to drive round. The card ends at the squared-up
 * spot. The square-up turns to the FLOWER's facing as odometry knows it, so a heading error in the
 * pose is a crooked push. Each phase is timed and written to the match log, so the pick is made
 * faster with numbers rather than by feel.
 *
 * <p><b>In an Auto the stick comes down on the drive in.</b> The path card before a {@code PickFlower}
 * card runs this pick's {@link #approach} ({@code AutoKit}, {@code AutoRegistry.Approach}): over the
 * last {@link Stick#lowerWithinIn} of that drive the stick goes down and the intake starts, as they would
 * at the pick's own line-up, so when the card starts the {@link Stick#stickDownMs} wait has usually run
 * out already ({@link #readySinceNs}). Measured 29 Oct to 2 Nov 2026: the push started 0.70 to
 * 0.73 s after the drive ended, all of it the stick wait. The pick itself is unchanged: square up,
 * push to contact, dwell, back out (mentor, 3 Nov 2026: the two stay separate cards).
 * {@link #routine} picks between that pick ({@code MASTER}), the same with the waiting taken out
 * ({@code FAST}) and one of two pushes ({@code MULTI_PUSH}).
 *
 * <p>Every number here is a starting point to tune in Panels, not a measurement. The two standoffs
 * come from the Autos' drawings (contact about 12 in from the centre, as R-Quals draws its FLOWER
 * points) and the speeds from nothing at all. The Visualizer's picture of a pick
 * ({@code lib/simple/flowers.ts}) uses the same numbers: change one, change the other.
 */
@Configurable
public final class FlowerPicker extends GrabRoutine {

    /** Which FLOWER, and the TeleOp button's line-up before the push. */
    public static final class LineUp {
        /** Only a FLOWER whose centre is this close to the robot is picked, inches. */
        public double maxRangeIn = 60.0;
        /** The button's line-up: this far back from the FLOWER's centre, inches. */
        public double approachStandoffIn = 24.0;
        /** The line-up path gives up after this long, ms. */
        public double approachTimeoutMs = 4000;
        /** Already lined up: this close to the line-up pose, inches, skips the line-up path. */
        public double atApproachIn = 1.5;
        /** Already lined up: this square to the FLOWER, degrees, skips the line-up path. */
        public double atApproachDeg = 5.0;
    }

    /** See {@link LineUp}. */
    public static LineUp lineUp = new LineUp();

    /** The FLOWER stick: when it goes down (the button's line-up, or an Auto's drive in) and when it comes back up. */
    public static final class Stick {
        /**
         * The stick goes down and the intake starts once the robot is this close to the line-up, inches:
         * the button's line-up, or, in an Auto, the end of the drive before the pick ({@link #approach}).
         * 24 since 5 Nov 2026: at 18 the stick finished lowering only 0.52-0.55 s before arrival at the
         * WALL FLOWER (3-4 Nov Auto picks), short of the 0.7 s it wants.
         */
        public double lowerWithinIn = 24.0;
        /** Time the stick is given to swing down before the push may start, ms. */
        public double stickDownMs = 700;
        /**
         * The stick comes up once the robot has backed out this far, inches: on the back-out, and also
         * whenever a pick ends early (button let go, sticks moved, a timeout, an Auto's card cut short).
         * Either way it waits until the robot's centre is this much further from the FLOWER's centre
         * than the nearest the push got (never nearer than {@link FlowerPicker#contactStandoffIn(Flower)}), so it never
         * swings up while still in the FLOWER, however deep the push aimed or how short it stopped.
         * 6 on both robots from 9 Dec 2026 (mentor; was 13 from 6 Dec 2026, 19429's from 4 Dec 2026).
         */
        public double retractAfterBackIn = 6.0;
        /**
         * The same in an Auto's {@code PickFlower}, inches: the stick stays down this much further out
         * than the nearest the push got, on the back-out and into the Auto's next drive, so a piece
         * shaken loose late still reaches the intake. The button pick keeps {@link #retractAfterBackIn}.
         * 14 (was 10): 19429's from 4 Dec 2026, not 16, at which the stick nearly reached the wall in
         * L-NoCross; on both robots from 6 Dec 2026 (mentor); 16 from 6 Dec 2026 night (mentor: the 4th
         * FLOWER piece needs the help), with L-NoCross's wall clearance to recheck. NaN or negative:
         * {@link #retractAfterBackIn}.
         */
        public double autoRetractAfterBackIn = 16.0;
        /**
         * In an Auto's {@code PickFlower}, degrees: the stick also comes in once the robot has turned this far from its
         * heading as the pick ended, either way, whatever {@link #autoRetractAfterBackIn} says (mentor, 6 Dec 2026: R-Solo
         * turned to the LOADING ZONE with the stick down, its drive from the SCORING FLOWER too short to clear 16 in).
         * A straight back-out keeps the full distance. NaN or not positive: distance only. The button pick never turns it in.
         */
        public double autoRetractAfterTurnDeg = 45.0;
    }

    /** See {@link Stick}. */
    public static Stick stick = new Stick();

    /** In an Auto: the square-up onto the FLOWER's line before the push, and the spots it refuses. */
    public static final class AutoSquareUp {
        /**
         * An Auto's square-up never starts the push closer than this to the FLOWER's centre, inches, and
         * the stick goes down only once the robot is this far out, less 0.5 in for pose noise (a robot
         * closer than that is never "already square": it moves out first). The Autos draw their pick
         * spots about 19.5 in out, where the stick has swung down clear.
         */
        public double minAutoStartIn = 18.0;
        /** An Auto's pick refuses a spot more than this far off the FLOWER's line, inches. */
        public double autoMaxOffIn = 12.0;
        /** An Auto's pick refuses a spot facing more than this far from the FLOWER's facing, degrees. */
        public double autoMaxOffDeg = 30.0;
        /** An Auto's square-up gives up after this long, ms: a short move, so a stuck one ends the card early. */
        public double autoSquareTimeoutMs = 1500;
    }

    /** See {@link AutoSquareUp}. */
    public static AutoSquareUp autoSquareUp = new AutoSquareUp();

    /** The push into the FLOWER: where it aims, how fast, and how it knows it has hit the FLOWER. */
    public static final class Push {
        /**
         * Where the push aims: this far back from the FLOWER's centre, inches. The push also ends when the
         * robot stalls against the FLOWER. The 29 Oct 2026 logs on 20245 put that first touch at 12.2 to
         * 12.5 in (as odometry had it), so a target of 12.0 ends "reached" with the stick short of the
         * FLOWER whenever the pose is a fraction of an inch long, and on 3 Nov an Auto's SCORING FLOWER pick did
         * exactly that (camera 1.8 in further out than odometry, intake current flat, nothing taken). Pushes
         * aimed at 5.0 and at 7.0 on the red WALL FLOWER both stalled at 10.0 to 10.4 in from the centre
         * (3 Nov), so any target under about 9 ends the same way, by stall, and 7.0 leaves about 3 in of grace
         * for a long pose. At the target the face is about 1.6 in from the wall (7.0 less the frame's 8.1
         * half, plus the FLOWER's 2.71 off the wall), so a pose more than that short drives the face into
         * the wall (by odometry, 5 to 6 did on blue). The intake roller stalls (0 ticks/s at 8 to 10 A, 1 to 4 s) in
         * launch feeds at any value, so it is not this number's doing. Three picks per value is the check
         * (doc/robot-todo.md); the pick's start line in the match log says the value in use. The
         * Visualizer's {@code CONTACT_STANDOFF_IN} changes with it. 9.0 since 5 Nov 2026: at 7.0 every
         * R-Solo push on 4 Nov stalled 1.8-4 in short, pressing into the FLOWER; 9 aims 2 in less deep.
         * Since 8 Dec 2026 this is the side-wall FLOWERs' only (red WALL, blue WALL), 10.0 (mentor): 19429's
         * R-Solo WALL pick of 7 Dec reached 9.0 where the others stalled short, and its intake jammed; 10.0
         * then picked well on the WALL FLOWER. The end-wall FLOWERs have {@link #endWallStandoffIn}.
         * Read it through {@link FlowerPicker#contactStandoffIn(Flower)}.
         */
        public double contactStandoffIn = 10.0;
        /**
         * {@link #contactStandoffIn} for the end-wall FLOWERs (red SCORING, blue AUDIENCE, the same FLOWER
         * turned half a turn), inches. 9.0 (mentor, 8 Dec 2026): at 10.0 the SCORING FLOWER pick did not reach
         * far enough, while the WALL FLOWER picked well. The Visualizer's {@code END_WALL_CONTACT_STANDOFF_IN}
         * changes with it.
         */
        public double endWallStandoffIn = 9.0;
        /**
         * An Auto's pick at a side-wall (WALL) FLOWER aims this far to the robot's right of the FLOWER's centre,
         * inches (negative: left): its square-up, push and back-out all run on that line instead. On red, left is
         * toward the audience wall (y down); the same side of the FLOWER on blue (the field turned half a turn).
         * 0: the centre. It was set to -1.5 on 8 Dec 2026 to try on R-Solo's WALL pick, but was read through nn(),
         * which makes a negative 0, so that offset never ran; now read signed, and back at 0 until it is tried
         * (mentor, 9 Dec 2026). The button never moves; the end-wall FLOWERs have their own number, below. The
         * Visualizer and the simulator still draw the pick on the centre.
         */
        public double autoWallRightIn = 0.0;
        /**
         * The same for an Auto's pick at an end-wall FLOWER (red's SCORING FLOWER, the super FLOWER pick's included):
         * inches to the robot's right of the FLOWER's centre, negative left. On red, left is away from the HIVE
         * and from a partner still on LEFT_START (whose frame's near edge is 1.3 in inside ours with the pick on
         * the centre); the same side on blue, the field turned half a turn. 0, the centre, until a run on the
         * robot shows a pick off the centre fires about as many as one on it. The one offset to try is -2, judged
         * against the centred pick's average, not against 8 (mentor, 9 Dec 2026: -3 and -4 are too far off to
         * work; {@code doc/robot-todo.md} row 15).
         */
        public double autoEndWallRightIn = 0.0;
        /**
         * The push starts once the robot has slowed below this after the drive before it, inches/s: the
         * pick's hand-over speed. Pedro calls a path done at its parametric end and brakes in HOLD, with
         * the robot still rolling: 10 to 24 in/s in the 29 Oct to 2 Nov 2026 match logs, under 8 in/s
         * 0.07 to 0.19 s later, under 2 in/s 0.13 to 0.51 s later. A pick need not be still, it squares
         * up on its own and the push ends on contact, so 8 since 3 Nov 2026 (mentor), from the 2 a launch
         * waits for ({@code PathEndSettle}). Capped by {@code GrabRoutine.SETTLE_MAX_MS} either way.
         */
        public double settledInPerSec = 8.0;
        /**
         * The push path's speed cap, a fraction of the robot's top path speed (0 to 1]. 0.5 since
         * 30 Oct 2026: at 0.35 the drive team found the approach too slow on 20245; 0.5 was best.
         */
        public double pushSpeed = 0.5;
        /** The push gives up after this long, ms. */
        public double pushTimeoutMs = 2000;
        /** Less progress than this, inches, in {@link Push#stallMs} means the robot is against the FLOWER. */
        public double stallProgressIn = 0.25;
        /** See {@link Push#stallProgressIn}, ms. */
        public double stallMs = 250;
    }

    /** See {@link Push}. */
    public static Push push = new Push();

    /**
     * How far back from this FLOWER's centre the push aims, inches: {@link Push#contactStandoffIn} for a side-wall
     * FLOWER, {@link Push#endWallStandoffIn} for an end-wall one ({@link FlowerFieldPoints#onSideWall}). A null
     * FLOWER gets the side wall's.
     */
    public static double contactStandoffIn(Flower flower) {
        return nn(flower == null || FlowerFieldPoints.onSideWall(flower) ? push.contactStandoffIn : push.endWallStandoffIn);
    }

    /** In an Auto: one more push after a push that stalled far short of the FLOWER. */
    public static final class Retry {
        /**
         * On: an Auto's push that stalls {@link #retryShortIn} or more short backs off and pushes once
         * more, if the endgame guard has the time ({@code AutoKit.grantGrabSeconds}). Since 22 Nov 2026
         * (the FLOWER pick study, doc/flower-picks): every Auto push that stalled 4.0 in or more short
         * took nothing and left the FLOWER full (Belding Q-4 19429, 4.0 and 4.6 in; Fruitport Q-4
         * 20245, 4.7 in), and of the 41 that stalled less short only 2 took nothing. Off: such a push
         * dwells where it stopped, as before. Never on the button: the driver pushes again.
         */
        public boolean retryShortPush = true;
        /**
         * How short of {@link FlowerPicker#contactStandoffIn(Flower)} a stall must be to push again, inches. The study's
         * empty picks stalled 4.0 to 4.7 in short, its good ones 0.7 to 3.5 in.
         */
        public double retryShortIn = 4.0;
        /** How far the robot backs off before pushing again, inches, the stick still down and the intake on. */
        public double retryBackOffIn = 3.0;
        /**
         * What the retry adds to the pick, seconds, asked of the endgame guard first: an estimate, not
         * measured. The back-off (3 in took 0.29 s at Belding) and the push back in (about 0.7 s) less
         * nothing, since the stalled push skips its dwell. Replace it from the first logs.
         */
        public double retryExtraS = 1.2;
    }

    /** See {@link Retry}. */
    public static Retry retry = new Retry();

    /** The dwell at the FLOWER (MASTER's; FAST and MULTI_PUSH have their own lengths in fast and multiPush). */
    public static final class Dwell {
        /**
         * The dwell's cap, ms. It normally ends sooner: when the lane is full ({@link Dwell#dwellEndsOnFull}),
         * or when the driver lets go. On 29 Oct the last piece came as late as 1.55 s into a 1.5 s
         * dwell, so the cap sits above that; a FLOWER that does not fill the lane (empty, or the robot
         * already held some) dwells the whole cap.
         */
        public double dwellMs = 2000;
        /**
         * The dwell ends the moment the lane is full ({@code ColorSensorSubsystem.full()}, the colour
         * sensor's full: the signal the full hold, the light and an Auto's {@code IntakeFull} use), since
         * 3 Nov 2026 (mentor: "we have an intake full sensor now"). A full lane takes nothing more, so
         * dwelling on is time lost. In the 29 Oct to 2 Nov 2026 logs on 20245 the last piece's current
         * spike came a median 1.5 s after the push started (0.64 s into the dwell, latest 1.35 s; 33
         * picks that took pieces), and full latches 0.3 to 1.0 s after a piece stops under the sensor
         * ({@code ColorSensorSubsystem.fullHoldS}); the one pick that filled the lane (2 Nov) was full
         * 1.43 s after its push started, 0.44 s into the dwell. False: the dwell runs to {@link Dwell#dwellMs}
         * as before.
         */
        public boolean dwellEndsOnFull = true;
        /**
         * The dwell ends this long after the intake current's last spike, ms (0: off). <b>Off</b> since
         * 1 Nov 2026, the mentor's call: on 20245 the pick barely dwelt at all. A spike during the push
         * counts too, so a push that ran longer than this after loading the roller ended the dwell the
         * moment it began. The full sensor ({@link Dwell#dwellEndsOnFull}) is the end now. (The longest gap
         * between two pieces' spikes on 29 Oct was 0.55 s, the 600 it was.)
         */
        public double dwellQuietMs = 0;
        /**
         * The dwell ends if no piece has spiked the current this far in, ms (0: off). The latest first
         * piece on 29 Oct came 1.22 s in; at Belding and Fruitport (45 Auto picks) the latest first spike
         * on a pick that took pieces came 1.0 s into the dwell. Works on its own since 23 Nov 2026: before,
         * {@link #dwellQuietMs} at 0 turned it off too, and the 10 of those 45 picks that took nothing
         * dwelt the whole {@link #dwellMs}. Each such pick now leaves 0.7 s sooner.
         */
        public double dwellEmptyMs = 1300;
        /** A current this many amps over the roller's free-running 0.35 A is a piece (they spike 5–6 A). */
        public double spikeAboveAmps = 1.0;
        /** Forward power during the dwell, to keep the stick seated. 0 for none. */
        public double dwellPushPower = 0.1;
    }

    /** See {@link Dwell}. */
    public static Dwell dwell = new Dwell();

    /** Steering onto the line into the FLOWER during the dwell. */
    public static final class Steering {
        /** Turn power per radian of heading error, while dwelling. */
        public double headingKp = 1.0;
        /** Strafe power per inch off the line into the FLOWER, while dwelling. */
        public double lateralKp = 0.05;
        /** The most turn or strafe power either correction may ask for. */
        public double maxCorrection = 0.25;
    }

    /** See {@link Steering}. */
    public static Steering steering = new Steering();

    /** The back out. */
    public static final class Back {
        /** The back-out path's speed cap, a fraction of the robot's top path speed (0 to 1]. */
        public double backSpeed = 0.5;
        /** The back-out gives up after this long, ms. */
        public double backTimeoutMs = 2000;
    }

    /** See {@link Back}. */
    public static Back back = new Back();

    /** Only with routine FAST (and the hand-over, MULTI_PUSH too). */
    public static final class Fast {
        /**
         * FAST and MULTI_PUSH: the push starts once the robot is slower than this after the drive in,
         * inches/s. Above any speed a drive hands over at (9 to 27 in/s at Belding), so no wait; lower it
         * toward {@link Push#settledInPerSec} if the push goes in crooked.
         */
        public double fastSettledInPerSec = 30.0;
        /**
         * FAST: the dwell's cap, ms, counted from contact (MASTER's {@link Dwell#dwellMs} counts from the stall call, 0.27 s later).
         * 600 (mentor, 8 Dec 2026; 1000 before): back off sooner after the push, to try. A full lane still ends it sooner.
         */
        public double fastDwellMs = 600;
        /**
         * The same in an Auto's pick, ms, in place of {@link #fastDwellMs}; 0 or NaN uses {@link #fastDwellMs}, and the
         * button's pick never reads this. 1400 with {@link FastPlus#autoPushAgainBelowPieces} 1 (mentor, 9 Dec 2026; 3 from 10 Dec 2026):
         * one longer stay in place of a push, a back-off and a push again. At 600 the Auto asked for its push again
         * 0.6 s after contact, while a FLOWER takes 1.2 to 1.8 s to empty, so 45 of 48 logged Auto picks pushed twice
         * (7-9 Dec, both robots) and the second push added about 0.4 pieces. On 20245 on 9 Dec evening four WALL FLOWER
         * picks at these values took 2.65 to 3.04 s (3.1 s with two pushes); how many each brought is not counted yet.
         */
        public double autoFastDwellMs = 1400;
        /**
         * FAST and MULTI_PUSH: the pick ends once the robot has backed this far from where the push
         * ended, inches, still rolling; the Auto's next drive or the driver has it from there. 10 is
         * where the stick is clear of the FLOWER, so the robot is never handed over with the stick still in
         * it (it was 6 with the stick lifting at 6, until 1 Dec 2026); the stick may stay down further
         * ({@link Stick#retractAfterBackIn}, 16 in an Auto) to catch a late piece, and
         * lifts on its own in the next drive. Go lower only once the stick's reach is measured.
         * 0 backs all the way, as MASTER does.
         */
        public double handOverBackIn = 10.0;
    }

    /** See {@link Fast}. */
    public static Fast fast = new Fast();

    /** Only with routine MULTI_PUSH. */
    public static final class MultiPush {
        /** MULTI_PUSH: how many pushes, 2 or 3. */
        public int multiPushCount = 2;
        /** MULTI_PUSH: every dwell but the last, ms from contact. A full lane does not end it. */
        public double multiFirstDwellMs = 600;
        /**
         * MULTI_PUSH: how far the robot backs off between pushes, inches, the stick still down: under
         * {@link Stick#retractAfterBackIn}. 3 in took 0.29 s of a Belding back-out; 2, the driver's choice
         * on 19429 (4 Dec 2026), on both robots from 6 Dec 2026 (mentor).
         */
        public double multiBackOffIn = 2.0;
        /** MULTI_PUSH: a back-off gives up after this long, ms, and the next push starts from there. */
        public double multiBackOffTimeoutMs = 600;
        /**
         * MULTI_PUSH: the last dwell's cap, ms from contact; a full lane ends it sooner ({@link Dwell#dwellEndsOnFull}).
         * Also FAST_PLUS's push again. 400 (mentor, 8 Dec 2026; 500 before), with {@link Fast#fastDwellMs} 600, to try.
         */
        public double multiLastDwellMs = 400;
    }

    /** See {@link MultiPush}. */
    public static MultiPush multiPush = new MultiPush();

    /** Only with routine FAST_PLUS. Its push again backs off {@link MultiPush#multiBackOffIn} and dwells at most {@link MultiPush#multiLastDwellMs}. */
    public static final class FastPlus {
        /**
         * FAST_PLUS: what the push again adds to the pick, seconds, asked of an Auto's endgame guard first:
         * an estimate from 19429's MULTI_PUSH Auto picks of 3-4 Dec 2026 (back-off median 0.40 s, a push
         * in about 0.8 s, last dwell about 0.25 s). Replace it from the first FAST_PLUS logs.
         */
        public double pushAgainExtraS = 1.4;
        /**
         * FAST_PLUS in an Auto: it pushes again while fewer than this many pieces arrived at the entrance colour
         * sensor and the lane is not full. 4 (mentor, 6 Dec 2026: 20245's R-Solo WALL FLOWER picks took 1 and 2,
         * each one push and back out, and 20245's entrance sensor never calls full with 4 in, so the lane count of
         * arrivals is what stops it). 1 is the button's rule, a second push only when nothing came in: an Auto's too
         * from 9 Dec 2026 (mentor), with the longer stay of {@link Fast#autoFastDwellMs}. 3 from 10 Dec 2026 (mentor):
         * with 1, 20245's Auto picks of 9 Dec evening were 0.5 s quicker (median 2.7 s, 3.2 before) but brought about
         * 2.0 pieces against 2.5, and 4 of 11 brought 0 or 1; a pick that brought 1 never pushed again. So a pick with
         * 0 to 2 in pushes again, after the same longer stay.
         */
        public int autoPushAgainBelowPieces = 3;
    }

    /** See {@link FastPlus}. */
    public static FastPlus fastPlus = new FastPlus();

    /** Which pick runs: see {@link #routine}. */
    public enum Routine { MASTER, FAST, MULTI_PUSH, FAST_PLUS }

    /**
     * <b>Which pick runs</b>, on the button and on an Auto's {@code PickFlower} card alike. Change it
     * in Panels; it is read when a pick starts, and the pick's start line in the match log names it.
     *
     * <ul>
     *   <li>{@link Routine#MASTER} (the default): the pick as it was at the Belding Qualifier. One push,
     *       a dwell of up to {@link Dwell#dwellMs} counted from the stall being declared, and a back-out all
     *       the way to where the push started.</li>
     *   <li>{@link Routine#FAST}: the same one push with the waiting taken out. The push starts without
     *       waiting for the robot to slow ({@link Fast#fastSettledInPerSec}); the dwell is
     *       {@link Fast#fastDwellMs} counted from contact; the pick ends {@link Fast#handOverBackIn} into the
     *       back-out, still rolling, the stick lifting on its own once clear.</li>
     *   <li>{@link Routine#MULTI_PUSH}: FAST's push and hand-over, with {@link MultiPush#multiPushCount} pushes:
     *       dwell {@link MultiPush#multiFirstDwellMs}, back off {@link MultiPush#multiBackOffIn} with the stick down and
     *       the intake on, push again, dwell at most {@link MultiPush#multiLastDwellMs}. Only the last dwell
     *       ends on a full lane.</li>
     *   <li>{@link Routine#FAST_PLUS}: FAST, and MULTI_PUSH's second push only when the first took nothing in
     *       (in an Auto, fewer than {@link FastPlus#autoPushAgainBelowPieces}):
     *       no piece arrived at the entrance colour sensor ({@code LaneTracker.pieceArrived}) from the pick's
     *       start to the end of its dwell, and the lane is not full. Then it backs off
     *       {@link MultiPush#multiBackOffIn}, pushes again and dwells at most {@link MultiPush#multiLastDwellMs}; an
     *       Auto asks its endgame guard for {@link FastPlus#pushAgainExtraS} first. Why (19429's FAST Auto picks
     *       of 1 Dec 2026): about one in four came back empty, and every one that fired nothing at its next
     *       volley had seen no arrival; MULTI_PUSH's second push on every pick cost about 1.1 s (3.6-3.7 s a
     *       pick on 3-4 Dec against FAST's 2.6 s) for 0.2 to 0.5 more balls a pick.</li>
     * </ul>
     *
     * <p><b>Where a Belding pick's 3.66 s went</b> (median of 25 Auto picks, both robots, the 7 Nov
     * match logs and 12 Nov's two; odometry and the pick's own event lines):
     * <pre>
     *   waiting to slow after the drive in   0.13 s   (it arrives at 9 to 27 in/s, waits for 8)
     *   push, moving                         0.66 s   (8.8 in, from rest)
     *   push, stopped, stall not yet called  0.27 s   (stallMs 250: the stick is already in the FLOWER)
     *   dwell                                2.01 s   (the cap, 20 times in 25)
     *   back-out                             0.63 s   (9.7 in; 2 in at 0.22 s, 3 at 0.29, 4 at 0.34,
     *                                                  6 at 0.44; the stick is up at 0.52)
     * </pre>
     * FAST's numbers come from that table: no wait to slow (about 0.1 s), the 0.27 s stall wait
     * counted as dwell, a dwell of 1.0 s from contact (on 20245 the FLOWER is empty within about 0.8 s
     * of contact on Q-27's film, and half the pieces that arrive in a dwell are in by 0.76 s after
     * contact, nine in ten by 1.67), and a hand-over 6 in back (0.44 s, not 0.63). About 2.2 s
     * expected, 1.5 s under MASTER. MULTI_PUSH spends part of that on a second push: about 3.0 s
     * expected. Why a second push: the last piece came in as the robot backed off, not in the dwell
     * (20245: 0.1 to 0.4 s into the back-out in 6 of its 10 match Auto picks; 19429: nothing arrived
     * in the dwell in 7 of 13, a piece 0.6 to 0.7 s into the back-out in 11), and on 12 Nov both picks'
     * dwells ended on "full" with 2 and 1 counted. None of the expected times or loads has been run
     * on a robot: doc/robot-todo.md, "FLOWER pick: three routines". FAST on both robots from 1 Dec
     * 2026; FAST_PLUS on 19429 from 5 Dec 2026 and on both robots from 6 Dec 2026 (mentor), button and
     * Auto alike ({@link #autoRoutine} SAME_AS_BUTTON).
     */
    public static Routine routine = Routine.FAST_PLUS;

    /**
     * The routine an Auto's {@code PickFlower} runs: {@link AutoRoutine#SAME_AS_BUTTON} (the shared value)
     * runs {@link #routine} in Autos too. A robot that picks better another way in Autos sets it in
     * {@code RobotDifferences} (19429: MASTER, mentor, 2 Dec 2026). Read when a pick starts. Not null, so
     * Panels always has a value to show.
     */
    public static AutoRoutine autoRoutine = AutoRoutine.SAME_AS_BUTTON;

    /**
     * An Auto's FLOWER pick ignores a full lane: the intake keeps taking in (as the driver's R2,
     * {@code IntakeSubsystem.intakePastFull}) and the dwell never ends on full, so the pick runs its whole routine;
     * the full hold is back as the pick ends. Pieces come in on the back-out, and a false full had a whole pick run
     * with the intake stopped (19429, 3 Dec 2026 17:59). The button pick keeps stopping on full. On, 19429's
     * from 3 Dec 2026, on both robots from 6 Dec 2026 (mentor).
     */
    public static boolean autoIgnoresFull = true;

    /**
     * An Auto's FLOWER pick that ends with the lane reading full but the lane tracker counting fewer than 4 keeps
     * taking in past full this much longer, seconds, before the full hold is back (0: off). 20245's R-Solo WALL picks
     * of 8 Dec 2026 (12:22 and 12:32 a.m.) called full with 3 in while the intake was still pulling from the FLOWER:
     * the back beam and the full spot both saw a piece at the 4th ball's place, a gap ahead of it, and the intake
     * stopped as the pick ended, so a 4th never came in (the bench, 3 POLLEN still, never calls full). A gapped 3
     * closes up with the intake running; a true 4 stays full. Mentor, 8 Dec 2026. Only with {@link #autoIgnoresFull}.
     */
    public static double autoFullUnder4GraceS = 0.8;

    /** {@link #autoRoutine}'s choices: the button's routine, or one of {@link Routine}'s. */
    public enum AutoRoutine {
        SAME_AS_BUTTON(null), MASTER(Routine.MASTER), FAST(Routine.FAST), MULTI_PUSH(Routine.MULTI_PUSH),
        FAST_PLUS(Routine.FAST_PLUS);

        final Routine routine;

        AutoRoutine(Routine routine) {
            this.routine = routine;
        }
    }
    /**
     * MULTI_PUSH: one back-off and the push after it, ms, for anything that plans a pick's length
     * without running it (the simulator). An estimate, not measured: 3 in out (0.29 s at Belding) and
     * 3 in back in. Replace it from the first logs.
     */
    public static final double MULTI_PUSH_MOVE_MS = 650;

    /** The routine in use; a cleared Panels field runs MASTER. */
    static Routine routineInUse() {
        return routine == null ? Routine.MASTER : routine;
    }

    /** The routine a pick runs: in an Auto {@link #autoRoutine} when set, else {@link #routine}; cleared, MASTER. */
    static Routine routineFor(boolean auto) {
        Routine r = auto && autoRoutine != null && autoRoutine.routine != null ? autoRoutine.routine : routine;
        return r == null ? Routine.MASTER : r;
    }

    /** MULTI_PUSH's pushes, held to 2 or 3; 1 for the other routines. */
    static int pushesInUse() {
        return pushesFor(routineFor(true));
    }

    private static int pushesFor(Routine r) {
        return r == Routine.MULTI_PUSH ? Math.max(2, Math.min(3, multiPush.multiPushCount)) : 1;
    }

    /**
     * The longest the robot stays at the FLOWER, from first contact to the start of the back-out, ms:
     * MASTER's {@link Dwell#dwellMs}, FAST's {@link Fast#fastDwellMs}, or MULTI_PUSH's dwells and the moves
     * between them. An Auto's routine ({@link #routineFor}): what plans an Auto's pick reads it.
     */
    public static double atFlowerCapMs() {
        switch (routineFor(true)) {
            case FAST:
            case FAST_PLUS: return fastDwellMsFor(true); // its push again is asked for as it happens
            case MULTI_PUSH: return fullEndsAfterMs() + nn(multiPush.multiLastDwellMs);
            default: return nn(dwell.dwellMs);
        }
    }

    /**
     * How long after first contact a full lane may first end the stay at the FLOWER, ms: at once, or
     * with MULTI_PUSH not until the last dwell.
     */
    public static double fullEndsAfterMs() {
        return routineFor(true) == Routine.MULTI_PUSH
                ? (pushesInUse() - 1) * (nn(multiPush.multiFirstDwellMs) + MULTI_PUSH_MOVE_MS) : 0.0;
    }

    private Flower flower;
    /** Why a staying pick leaves the FLOWER, or null while it stays; null itself for a plain pick ({@link #staying}). */
    private final Supplier<String> stay;
    /** An Auto's card: asks the endgame guard for more seconds ({@link #mayTakeMoreTime}); null asks nobody. */
    private final DoublePredicate moreTime;
    /** The routine this pick runs, and its pushes: {@link #routine} as it was when the pick started. */
    private Routine running = Routine.MASTER;
    private int runningPushes = 1;
    /** Pieces seen arriving at the entrance colour sensor since this pick started ({@link #watch}). */
    private int arrivals;

    /** The button's pick: lines up first. */
    public FlowerPicker(Robot robot, Consumer<String> event) {
        this(robot, event, true);
    }

    private FlowerPicker(Robot robot, Consumer<String> event, boolean lineUp) {
        this(robot, event, lineUp, null, null);
    }

    private FlowerPicker(Robot robot, Consumer<String> event, boolean lineUp, Supplier<String> stay,
                         DoublePredicate moreTime) {
        super(robot, event, lineUp);
        this.stay = stay;
        this.moreTime = moreTime;
    }

    /**
     * An Auto-style pick (squared up from where the robot is) that stays against the FLOWER, stick
     * down and intake on, until {@code stay} gives a reason to leave: {@link FlowerVolley}'s pick,
     * which fires from the FLOWER while the pieces come in. {@code stay} is asked every loop of the
     * last dwell and returns null while the robot stays; the pick's own dwell cap, the full lane and
     * the intake current do not end that dwell (a lane being emptied by the feeder is never full).
     * The caller runs it with {@link #update}, held, to the end.
     */
    static FlowerPicker staying(Robot robot, Consumer<String> event, Supplier<String> stay) {
        return new FlowerPicker(robot, event, false, stay, null);
    }

    /**
     * {@link #staying}, the button's way: it lines up first, from anywhere within reach of a
     * FLOWER, and follows the button (let go in the dwell and it backs out; a stick stops it).
     */
    static FlowerPicker stayingButton(Robot robot, Consumer<String> event, Supplier<String> stay) {
        return new FlowerPicker(robot, event, true, stay, null);
    }

    /** An Auto's {@code PickFlower} card: a whole pick, squared up from where the robot is. */
    public static Command command(Robot robot, Consumer<String> event) {
        return command(robot, event, null);
    }

    /**
     * {@link #command(Robot, Consumer)}, asking {@code moreTime} (the endgame guard,
     * {@code AutoRegistry.grantGrabSeconds}) before a push that stalled far short goes in again
     * ({@link Retry}).
     */
    public static Command command(Robot robot, Consumer<String> event, DoublePredicate moreTime) {
        return GrabRoutine.command(() -> new FlowerPicker(robot, event, false, null, moreTime));
    }

    /**
     * What the drive before an Auto's {@code PickFlower} card does for it: the stick down and the
     * intake on over the last {@link Stick#lowerWithinIn} of the drive, for the FLOWER the pick will go
     * for from the drive's end ({@link #lowerOnApproach}). Registered with the grab
     * ({@code AutoRegistration}); {@code AutoKit} runs it while that path card drives. Cancelled, the
     * stick comes back up.
     */
    public static AutoRegistry.Approach approach(Robot robot, Consumer<String> event) {
        return new Approach(robot, event, autoIgnoresFull);
    }

    /**
     * {@link #approach}, for a pick that fires while it picks (an Auto's {@code PickFlowerLaunch},
     * {@link FlowerVolley}): the intake obeys the full lane, as the TeleOp's does, so a robot that
     * arrives with four takes nothing more until its feed starts emptying the lane.
     */
    public static AutoRegistry.Approach approachKeepingFull(Robot robot, Consumer<String> event) {
        return new Approach(robot, event, false);
    }

    private static final class Approach implements AutoRegistry.Approach {
        private final Robot robot;
        private final Consumer<String> event;
        /** The FLOWER the pick after this drive will go for, from where the drive ends; null for none. */
        private Flower flower;
        private boolean lowered;
        /** The intake takes in past a full lane ({@link #autoIgnoresFull}); false, it obeys it. */
        private final boolean pastFull;

        Approach(Robot robot, Consumer<String> event, boolean pastFull) {
            this.robot = robot;
            this.event = event;
            this.pastFull = pastFull;
        }

        @Override
        public void started(Pose end) {
            flower = aimedAt(nearest(end.x(), end.y(), true), true);
            lowered = false;
        }

        @Override
        public void approaching(Pose pose, double remainingIn) {
            if (lowered || flower == null || !lowerOnApproach(flower, pose, remainingIn)) return;
            lowered = true;
            robot.flowerStick.extend();
            if (pastFull) robot.intake.intakePastFull();
            else robot.intake.intake();
            event.accept(String.format(Locale.US, "FLOWER pick: stick down on the drive in, %.1f in to go", remainingIn));
        }

        @Override
        public void cancel() {
            if (!lowered) return;
            lowered = false;
            robot.flowerStick.retract();
            if (robot.intake.pastFull()) robot.intake.intake();
            event.accept("FLOWER pick: not running after this drive, stick up");
        }
    }

    /**
     * Whether the drive in to a pick of {@code f} may lower the stick with the robot at {@code pose},
     * {@code remainingIn} from the drive's end: within {@link Stick#lowerWithinIn} of it, and no closer to
     * the FLOWER than the stick swings down clear ({@link #mayPrepAt}'s rule). Any heading: a FLOWER
     * is in open field.
     */
    static boolean lowerOnApproach(Flower f, Pose pose, double remainingIn) {
        return remainingIn <= nn(stick.lowerWithinIn)
                && Math.hypot(f.x - pose.x(), f.y - pose.y()) >= nn(autoSquareUp.minAutoStartIn) - 0.5;
    }

    /**
     * The FLOWER nearest ({@code x}, {@code y}) within {@link LineUp#maxRangeIn}, or null; with
     * {@code ownHalfOnly}, only one on the same side of the centre line (an Auto's rule).
     */
    /**
     * Where a pick at this FLOWER aims: in an Auto, a side-wall FLOWER moved {@link Push#autoWallRightIn} to the
     * robot's right and an end-wall one {@link Push#autoEndWallRightIn}; otherwise the FLOWER itself. Null stays null.
     */
    static Flower aimedAt(Flower f, boolean auto) {
        if (f == null || !auto) return f;
        // Both numbers are signed (left is negative), so neither is read through nn(), which makes a negative 0:
        // only NaN and a typo past MAX_OFF_CENTRE_IN are stopped.
        return FlowerFieldPoints.shiftedRight(f,
                offCentre(FlowerFieldPoints.onSideWall(f) ? push.autoWallRightIn : push.autoEndWallRightIn));
    }

    /** The furthest {@link Push#autoWallRightIn} or {@link Push#autoEndWallRightIn} moves a pick off its FLOWER's centre, either way, inches. */
    static final double MAX_OFF_CENTRE_IN = 4.0;

    /** A Panels-editable signed offset: NaN reads as 0, and it is held to {@link #MAX_OFF_CENTRE_IN} either way. */
    static double offCentre(double in) {
        if (Double.isNaN(in)) return 0.0;
        return Math.max(-MAX_OFF_CENTRE_IN, Math.min(MAX_OFF_CENTRE_IN, in));
    }

    static Flower nearest(double x, double y, boolean ownHalfOnly) {
        Flower nearest = null;
        double best = nn(lineUp.maxRangeIn);
        for (Flower f : FlowerFieldPoints.ALL) {
            if (ownHalfOnly && !ownHalf(x, f.x)) continue;
            double range = Math.hypot(f.x - x, f.y - y);
            if (range <= best) {
                nearest = f;
                best = range;
            }
        }
        return nearest;
    }

    @Override
    protected String what() {
        return "FLOWER pick";
    }

    /** How deep this push aims, as it is now: Panels can change it after the log's metadata is written. */
    @Override
    protected String startNote() {
        Routine r = running;
        return String.format(Locale.US, ", contact %.1f in%s", contactStandoffIn(flower),
                r == Routine.MASTER ? "" : ", " + r);
    }

    @Override
    protected String findTarget(Pose pose) {
        running = routineFor(inAuto());
        runningPushes = pushesFor(running);
        arrivals = 0;
        // The nearest in range; in an Auto, only one on the robot's own half (GrabRoutine).
        flower = aimedAt(nearest(pose.x(), pose.y(), inAuto()), inAuto());
        return flower == null ? null : flower.toString();
    }

    @Override
    protected String noTargetWhy() {
        return inAuto()
                ? String.format(Locale.US, "no FLOWER on our side of the centre line within %.0f in (an Auto may not cross it)", lineUp.maxRangeIn)
                : String.format(Locale.US, "no FLOWER within %.0f in", lineUp.maxRangeIn);
    }

    @Override
    protected Pose lineUpPose() {
        return FlowerFieldPoints.standoff(flower, nn(lineUp.approachStandoffIn));
    }

    @Override
    protected InPlan inPose(Pose from, boolean linedUp) {
        // Both the button and an Auto's card are square to the FLOWER by now: push in along its line.
        return InPlan.to(FlowerFieldPoints.standoff(flower, contactStandoffIn(flower)));
    }

    @Override
    protected InPlan autoLineUp(Pose from) {
        String refusal = squareUpRefusal(flower, from, nn(autoSquareUp.autoMaxOffIn), nn(autoSquareUp.autoMaxOffDeg));
        return refusal != null ? InPlan.refuse(refusal)
                : InPlan.to(squareUpPose(flower, from, nn(autoSquareUp.minAutoStartIn), nn(lineUp.approachStandoffIn)));
    }

    /**
     * Why an Auto's pick refuses to square up to {@code f} from {@code from}, or null when it may:
     * {@code from} is not in front of the FLOWER, is more than {@code maxOffIn} off its line, or faces
     * more than {@code maxOffDeg} from its facing. Also the simulator's rule ({@code AutoSim}).
     */
    public static String squareUpRefusal(Flower f, Pose from, double maxOffIn, double maxOffDeg) {
        double back = -alongTrackIn(from.x(), from.y(), f.x, f.y, f.facingRad);
        double off = Math.abs(lateralIn(from.x(), from.y(), f.x, f.y, f.facingRad));
        double turn = Math.abs(Math.toDegrees(wrapRad(from.heading() - f.facingRad)));
        if (!(back > 0.0)) {
            return String.format(Locale.US, "the Auto's pick spot is not in front of %s: nothing to push into", f);
        }
        if (!(off <= maxOffIn)) {
            return String.format(Locale.US,
                    "the Auto's pick spot is %.1f in off %s's line (at most %.0f): draw it closer", off, f, maxOffIn);
        }
        if (!(turn <= maxOffDeg)) {
            return String.format(Locale.US,
                    "the Auto's pick spot faces %.0f° from %s (at most %.0f°): draw it facing the FLOWER", turn, f, maxOffDeg);
        }
        return null;
    }

    /**
     * Where an Auto's pick squares up to: on {@code f}'s line, facing it, as far back from its centre
     * as {@code from} is, held between {@code minIn} and {@code maxIn}. Also the simulator's rule.
     */
    public static Pose squareUpPose(Flower f, Pose from, double minIn, double maxIn) {
        double back = -alongTrackIn(from.x(), from.y(), f.x, f.y, f.facingRad);
        return FlowerFieldPoints.standoff(f, Math.max(minIn, Math.min(maxIn, back)));
    }

    @Override
    protected boolean mayPrepAt(Pose pose) {
        // The button's line-up is never closer than approachStandoffIn; an Auto's may start closer, and
        // the stick swings down only once the robot is out where it swings clear (0.5 in for noise).
        return !inAuto() || Math.hypot(flower.x - pose.x(), flower.y - pose.y()) >= nn(autoSquareUp.minAutoStartIn) - 0.5;
    }

    @Override
    protected void prep() {
        robot.flowerStick.extend();
        if (ignoresFull()) robot.intake.intakePastFull();
        else robot.intake.intake();
    }

    /**
     * This pick takes in past a full lane: an Auto's, with {@link #autoIgnoresFull} on, but never one that
     * stays to fire ({@link #staying}, {@link FlowerVolley}): with a load aboard that would take a fifth piece
     * in. That pick's intake obeys the full lane, as the TeleOp's does: held while the lane is full, running
     * once the feed empties it (mentor, 9 Dec 2026: the TeleOp's super pick works this way).
     */
    private boolean ignoresFull() {
        return inAuto() && autoIgnoresFull && stay == null;
    }

    /** A stick already down (lowered on the drive in, or by the driver) has had its time since it was asked out. */
    @Override
    protected long readySinceNs() {
        return robot.flowerStick.extended() ? robot.flowerStick.extendedSinceNs() : 0;
    }

    @Override
    protected void unprep() {
        retractWhenClear();
        fullHoldAgain();
    }

    @Override
    protected void stopMechanisms() {
        retractWhenClear();
        fullHoldAgain();
    }

    /** Refused before any push: the stick never reached the FLOWER, so it comes in now, not once clear. */
    @Override
    protected void refused() {
        robot.flowerStick.retract();
        fullHoldAgain();
    }

    /**
     * As a pick that took in past full ends, the intake keeps taking in, with the full hold back: at once, or after
     * {@link #autoFullUnder4GraceS} when the lane reads full on fewer than 4 counted ({@link #fullGraceS}).
     */
    private void fullHoldAgain() {
        if (!(ignoresFull() && robot.intake.pastFull())) return;
        LaneTracker lane = robot.colorSensor == null ? null : robot.colorSensor.lane();
        boolean full = robot.colorSensor != null && robot.colorSensor.full();
        double grace = fullGraceS(full, lane == null ? -1 : lane.count(), nn(autoFullUnder4GraceS));
        if (grace > 0) {
            event(String.format(Locale.US, "FLOWER pick: full on %d counted, intake past full %.1f s more",
                    lane.count(), grace));
        }
        robot.intake.intakePastFullFor(grace);
    }

    /**
     * How long past the pick the intake keeps taking in past full, seconds: {@code graceS} when the lane reads full
     * but the tracker counts fewer than 4 (an unknown count, below 0, gets none), else 0. Pure, so a test can check it.
     */
    static double fullGraceS(boolean full, int counted, double graceS) {
        return full && counted >= 0 && counted < 4 && graceS > 0 ? graceS : 0.0;
    }

    /**
     * The stick comes in once the robot is clear of the FLOWER, however the pick ends: finished,
     * let go, or cut short. Clear is {@link Stick#retractAfterBackIn} out from the nearest the push got
     * to the FLOWER (where it stalled, or where the robot is if cut during the push), and never
     * nearer than {@link #contactStandoffIn(Flower)} plus that: a push aimed deeper than the FLOWER lets the
     * robot in, and a pose that stops it short does not bring the lift-off point in with it. The
     * stick subsystem holds it down until then, after this pick is over.
     */
    private void retractWhenClear() {
        // A pick refused before it found a FLOWER has nothing to clear: the stick comes in at once (as GardenGather's).
        if (flower == null) {
            robot.flowerStick.retract();
            return;
        }
        double contact = contactStandoffIn(flower);
        double nearest = Math.max(contact, closestOnInIn(flower.x, flower.y, contact));
        robot.flowerStick.retractWhenClear(flower.x, flower.y, nearest + retractAfterBackInUse(),
                inAuto() ? stick.autoRetractAfterTurnDeg : Double.NaN);
    }

    @Override protected double prepMs() { return stick.stickDownMs; }
    @Override protected double prepWithinIn() { return stick.lowerWithinIn; }
    @Override protected double prepWithinDeg() { return 180.0; } // any heading: the FLOWER is in open field
    @Override protected double atLineUpIn() { return lineUp.atApproachIn; }
    @Override protected double atLineUpDeg() { return lineUp.atApproachDeg; }
    @Override protected double lineUpTimeoutMs() { return lineUp.approachTimeoutMs; }
    @Override protected double autoLineUpTimeoutMs() { return autoSquareUp.autoSquareTimeoutMs; }
    @Override protected double inSpeed() { return push.pushSpeed; }
    @Override protected double inTimeoutMs() { return push.pushTimeoutMs; }
    @Override protected double stallProgressIn() { return push.stallProgressIn; }
    @Override protected double stallMs() { return push.stallMs; }
    @Override protected double dwellMs() { return running == Routine.FAST || running == Routine.FAST_PLUS ? fastDwellMsFor(inAuto()) : dwell.dwellMs; }

    /** FAST's dwell cap, ms: an Auto's own ({@link Fast#autoFastDwellMs}) where it is set, else the button's. */
    static double fastDwellMsFor(boolean auto) {
        return auto && fast.autoFastDwellMs > 0.0 ? fast.autoFastDwellMs : nn(fast.fastDwellMs);
    }
    // The routine is read once, as the pick starts (findTarget): a Panels change mid-pick waits for the next.
    @Override protected boolean dwellFromContact() { return running != Routine.MASTER; }
    @Override protected double handOverBackIn() { return running == Routine.MASTER ? 0.0 : fast.handOverBackIn; }
    @Override protected int pushCount() { return runningPushes; }
    @Override protected double firstDwellMs() { return multiPush.multiFirstDwellMs; }
    @Override protected double backOffIn() { return multiPush.multiBackOffIn; }
    @Override protected double backOffTimeoutMs() { return multiPush.multiBackOffTimeoutMs; }
    @Override protected double lastDwellMs() { return multiPush.multiLastDwellMs; }
    @Override protected double dwellQuietMs() { return dwell.dwellQuietMs; }
    @Override protected double retryShortIn() { return retry.retryShortPush && stay == null ? retry.retryShortIn : 0.0; }
    @Override protected double retryBackOffIn() { return retry.retryBackOffIn; }
    @Override protected double retryExtraS() { return retry.retryExtraS; }
    @Override protected boolean mayTakeMoreTime(double seconds) { return moreTime != null && moreTime.test(seconds); }
    @Override protected boolean pushAgainIfEmpty() { return running == Routine.FAST_PLUS && stay == null; }
    @Override protected double pushAgainExtraS() { return fastPlus.pushAgainExtraS; }

    /**
     * Too few pieces arrived at the entrance sensor since the pick started (none on the button; under
     * {@link FastPlus#autoPushAgainBelowPieces} in an Auto), and the lane is not full (a full lane needs nothing).
     */
    @Override
    protected boolean tookNothing() {
        return arrivals < pushAgainBelowFor(inAuto()) && !(robot.colorSensor != null && robot.colorSensor.full());
    }

    /** Arrivals under which FAST_PLUS pushes again: {@link FastPlus#autoPushAgainBelowPieces} in an Auto (at least 1), else 1. */
    static int pushAgainBelowFor(boolean auto) {
        return auto ? Math.max(1, fastPlus.autoPushAgainBelowPieces) : 1;
    }

    /** Counts the pieces the entrance sensor sees arrive, counted into the lane or not. */
    @Override
    protected void watch() {
        LaneTracker lane = robot.colorSensor == null ? null : robot.colorSensor.lane();
        if (lane != null && lane.pieceArrived()) arrivals++;
    }
    @Override protected boolean dwellStays() { return stay != null; }
    @Override protected String stayOver() { return stay.get(); }
    @Override protected boolean dwellFull() { return dwell.dwellEndsOnFull && !ignoresFull() && robot.colorSensor.full(); }
    @Override protected double dwellEmptyMs() { return dwell.dwellEmptyMs; }
    @Override protected double spikeAboveAmps() { return dwell.spikeAboveAmps; }
    @Override protected double settledInPerSec() { return running == Routine.MASTER ? push.settledInPerSec : fast.fastSettledInPerSec; }
    @Override protected double dwellPushPower() { return dwell.dwellPushPower; }
    @Override protected double backSpeed() { return back.backSpeed; }
    @Override protected double unprepAfterBackIn() { return retractAfterBackInUse(); }

    /** How far past the nearest the push got the stick comes up: an Auto's own distance, else the button's. */
    private double retractAfterBackInUse() {
        return retractAfterBackInFor(inAuto());
    }

    /** {@link Stick#autoRetractAfterBackIn} in an Auto (NaN or negative falls back), else {@link Stick#retractAfterBackIn}. */
    static double retractAfterBackInFor(boolean auto) {
        double autoIn = stick.autoRetractAfterBackIn;
        return nn(auto && !Double.isNaN(autoIn) && autoIn >= 0.0 ? autoIn : stick.retractAfterBackIn);
    }
    @Override protected double backTimeoutMs() { return back.backTimeoutMs; }
    @Override protected double headingKp() { return steering.headingKp; }
    @Override protected double lateralKp() { return steering.lateralKp; }
    @Override protected double maxCorrection() { return steering.maxCorrection; }
}
