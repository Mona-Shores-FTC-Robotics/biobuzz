package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.autokit.AutoRegistry;
import org.firstinspires.ftc.teamcode.localization.HiveFieldPoints;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeedWatch;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretAim;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.vision.CellSighting;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.HiveCellState;
import org.firstinspires.ftc.teamcode.vision.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * The launcher's cards for the Auto Builder: {@code SpinUp}, {@code LaunchAll}, {@code LaunchOne}
 * and the {@code Empty} trigger, built on {@code robot.launcher} and {@code robot.feeder}.
 *
 * <p>A launch card spins the launcher up, waits until it is at speed (or, with {@link #gateLeadS} on, due at speed within it; at most
 * {@link #maxSpinUpWaitS}, then it feeds anyway and logs it) <em>and the robot has
 * settled</em> ({@link PathEndSettle}: aimed at the last path's end heading, and slowing), runs the
 * feeder for a set time ({@code LaunchAll}: or until the launcher counts its last shot, if sooner),
 * then idles the feeder. A fire step after a path therefore waits for the
 * robot, not for Pedro's "done" (#193). If the robot has not settled within
 * {@link PathEndSettle#maxSettleWaitS} of the card starting, it feeds anyway and says so in the
 * match log, so a robot that never quite settles still fires. The launcher is left spinning: the Autos call {@code SpinUp} once
 * and fire several times, and spinning down between shots would cost a spin-up each time. The
 * OpMode's stop cuts the wheels at the end.
 *
 * <h2>Launching on the approach</h2>
 *
 * <p>A good TeleOp driver opens the gate before the robot has stopped at a launch spot. So does a
 * {@code LaunchAll} right after a path card: its {@link #approach()} runs while that path drives
 * ({@link AutoRegistry.Approach}), and opens the gate once the robot is within
 * {@link PathEndSettle#launchWithinIn} of the path's end, within {@link PathEndSettle#aimToleranceDeg}
 * of its end heading, turning slower than {@link PathEndSettle#launchTurnDegPerSec}, and the launcher
 * is at speed ({@link PathEndSettle#readyOnApproach}). The card then only finishes the feed: it ends
 * {@link #launchAllFeedS} after the gate opened, on the approach. An approach that never meets the
 * condition (one that turns late, onto the HIVE only at the last instant) opens nothing, and the
 * card waits for the settle as before. {@link #launchOnApproach} turns it off.
 *
 * <p>Why (match logs 3 and 4 Nov 2026, R-Solo and R-Solo-Staging on 20245): from arriving at
 * LEFT_LAUNCH_OFFSET to the first ball took 1.9 to 2.0 s, of which path end to gate open was 0.98 to
 * 1.12 s (the settle waited 0.38 to 0.57 s for under 2 in/s; a launcher overshoot after a dip kept it
 * off speed about 0.7 s more). At the path end the robot was already within about 1.2° and 0.35 in
 * of its end pose, moving about 10 in/s. The distance and turn knobs are <b>not measured</b>: the
 * hit rate firing on the approach against firing still is a robot check ({@code doc/robot-todo.md}).
 *
 * <h2>What "Empty" means today</h2>
 *
 * <p>A throat beam behind the gate ({@code BeamBreakSubsystem.throatBehindGate}) counts nothing: the
 * volley keeps its shot counter and set time, and also ends once that beam has stayed clear with the
 * lane empty ({@link Launcher#gateClearS()}). Everything below is a beam past the gate.
 *
 * <p>With the throat beam fitted ({@code BeamBreakSubsystem}), a volley ends on its balls: the
 * moment the 4th passes the throat, or once the throat goes quiet with the lane empty, and a stuck
 * feed is backed out and fed again ({@link #throatBackstopS}, {@link #unjamTries}; the private
 * {@code Volley} class). Without it, everything below holds.
 *
 * <p>Without a beam the robot cannot know it is empty. The nearest honest fact is
 * that a {@code LaunchAll} has run its whole feed since the wait began: the Autos use
 * {@code Empty} to end the step that fires, so this moves them on as soon as the shots are out
 * instead of at the step's time limit. A sensor (#164, #181) replaces this with the real thing.
 * {@code LaunchOne} does not count: one shot does not empty the robot.
 *
 * <p>The feed times are {@code @Configurable} and <b>not measured</b>: how long the feeder has to
 * run to push four pieces, or one, through the wheels is a number from the bench, set in Panels
 * and written back here. A card that reaches the wheels' speed but never fed a piece shows up as
 * a {@code LaunchAll} that "finished" with nothing scored, which is what the time limit on the
 * firing step and {@code AutoKit}'s command timeout already catch.
 *
 * <p>The cards hold no requirements, per CLAUDE.md: a card that required the launcher or feeder
 * would interrupt that subsystem's {@code periodic()}. They call the subsystems' request methods
 * and the subsystems' own {@code update()} does the work.
 *
 * <p>Pure apart from the clock: the launcher and feeder are two small interfaces, so a test drives
 * the cards through Ivy's scheduler with fakes and a made-up clock, the way {@code AutoKitTest}
 * does.
 */
@Configurable
public final class LaunchCards {

    /**
     * How long the feeder runs for {@code LaunchAll}, seconds. 3.5: in six R Simple runs on 20245
     * (1 Nov 2026) the last ball left 2.4 to 3.0 s after the gate opened, read from the launcher's
     * dip per ball in the match logs; 3.5 kept a margin and saved 3.5 s over the 7.0 tried first.
     * Kept at 3.5 on 6 Nov 2026 after a look at every Auto LaunchAll on 5 and 6 Nov (52 feeds): the
     * counted shots all came by 3.01 s, but the shot count misses balls (most feeds counted fewer than
     * four, and some show ball-sized wheel dips the count did not take), so a shorter feed is not
     * shown to be safe. Video of a few volleys decides it. Square's volley in TeleOp does not use
     * this: it feeds while held. A step's time limit never cuts a feed that has started
     * (AutoRegistry.holdTimeLimitsWhile).
     *
     * <p><b>2.4 since 22 Nov 2026</b>, for every {@code LaunchAll} after an Auto's first
     * ({@link #firstLaunchAllFeedS} is the first's), deliberately thin: the mentor's call, to win the
     * time back until a sensor at the feeder ends the feed as the last ball passes. Read from every Auto
     * LaunchAll on both robots, 12 to 21 Nov plus the Belding and Fruitport events (311 feeds, balls
     * timed from the gate opening by the wheels' dips and the shot counter): balls leave on a steady
     * rhythm about 0.45 s apart, the 4th a median 2.05 s after the gate and 2.32 s in 90% of volleys.
     * At 2.4 a later volley leaves a ball behind about 9% of the time (13 of 142), almost all of them
     * a ball that hung up for over a second mid-volley. A ball left behind is not lost: it stays in
     * the lane for the next volley, though it takes one of the next pick's four places. Each saves
     * 1.1 s over 3.5 whenever the 4th shot is not counted (44% of volleys, 21 Nov).
     */
    public static double launchAllFeedS = 2.4;

    /**
     * The most a volley's set time is stretched by the lane's jam clear, seconds: the time
     * {@code FeedJamClear} spends backing a stuck piece out ({@link Launcher#laneJamClearing}) is not
     * counted against {@link #launchAllFeedS} / {@link #firstLaunchAllFeedS}, up to this much, so a jam
     * does not eat the volley's time (mentor, 29 Nov 2026: 19429's R-Solo third volley jammed, fired 1
     * after the clear and hit its 2.4 s timer with 2 in the lane). A volley with no jam is unchanged.
     */
    public static double jamClearGraceS = 1.0;

    /**
     * {@link #launchAllFeedS} for the first {@code LaunchAll} these cards feed, an Auto's preloads:
     * 2.8 since 22 Nov 2026. That volley starts with the wheels coming up from rest and its balls
     * run about 0.3 to 0.5 s later than a later volley's; at 2.8 it leaves a ball behind about 4.5%
     * of the time (6 of 134, same logs). Thin on purpose, as {@link #launchAllFeedS}.
     */
    public static double firstLaunchAllFeedS = 2.8;

    /**
     * On a robot with the gate beam behind the gate ({@code BeamBreakSubsystem.throatBehindGate}) that has not yet
     * seen a ball this OpMode ({@link Launcher#gateClearS()} below 0: unplugged, on the wrong pin), a volley's set
     * time is at most this, seconds, {@link #withoutGateBeamFirstFeedS} for the first: the thin times a robot without
     * the beam runs on. A robot whose {@code RobotDifferences} line raises {@link #launchAllFeedS} to a backstop
     * behind its beam (4.0) so never waits that long with nothing to end the volley early (mentor, 7 Dec 2026:
     * nobody should have to remember to lower it again if the beam is dead). The moment the beam sees a ball,
     * the robot's own set time applies.
     */
    public static double withoutGateBeamFeedS = 2.4;

    /** {@link #withoutGateBeamFeedS} for the first volley, the preloads. */
    public static double withoutGateBeamFirstFeedS = 2.8;

    /**
     * With the throat beam fitted ({@code BeamBreakSubsystem.throatFitted}), every volley's set feed
     * time, in place of {@link #launchAllFeedS} and {@link #firstLaunchAllFeedS}: only a backstop. The
     * beam ends a volley the moment its {@link #launchAllEndAfterShots}th ball leaves (median 2.05 s
     * after the gate, 12 to 21 Nov 2026), or 0.9 s after a short volley's last ball with the lane
     * empty ({@code BeamBreakSubsystem.quietS}), so the thin timers that leave a hung ball behind
     * are not needed: 3.5, the timer before 22 Nov, lets a ball that hung over a second still go.
     */
    public static double throatBackstopS = 3.5;

    /**
     * How long a stuck feed is backed out, seconds (throat beam only): the feeder reverses and the
     * wheels back up gently ({@code LauncherSubsystem.reverseTicksPerSecond}), then the card waits for
     * launch speed and feeds again. 0.3: the TeleOp's unjam backs out a ball in a tap. <b>Not measured.</b>
     */
    public static double unjamReverseS = 0.3;

    /** Unjams a stuck volley gets before it gives up and the card ends (throat beam only). 1; 0: none. */
    public static int unjamTries = 1;

    /**
     * A {@code LaunchAll} ends its feed once the launcher has counted this many shots since the
     * gate opened, rather than at {@link #launchAllFeedS}, which stays the backstop. 4: a volley
     * holds four. 0 or NaN: off, every feed runs its set time.
     *
     * <p>A count too low costs nothing (the feed runs its set time, as before); only a count too high
     * would end a feed with a ball still in the robot. On 4 Nov 2026 (20245), replayed with the shot
     * detector of 5 Nov, every R-Solo volley that counted 4 had its four dips evenly spaced, 0.36 to
     * 0.62 s apart, as the feeder delivers balls, and R-Solo 23:41's first volley matches its video
     * (four balls, four counts). The fourth count came 2.0 to 2.6 s after the gate opened, so a full
     * volley ends about 1 to 1.5 s sooner. Still to prove on video: {@code doc/robot-todo.md}.
     */
    public static double launchAllEndAfterShots = 4;

    /**
     * A volley drawn right before {@code CallNectar} (the kit says so as it starts, {@link #volleyCallsNectar}) turns
     * the NECTAR light on at its Nth counted ball, or as its feed ends if fewer are counted, so the human player rolls
     * while the volley finishes and the NECTAR comes just after it (mentor, 7 Dec 2026, L-NoCross: TIP 2 as early as
     * possible). 1: the light at the first ball out; the roll takes about 2 s, the rest of a full volley about 1.2 s.
     * 0 or NaN: off, the light waits for the {@code CallNectar} card. <b>Not measured</b>: raise it if NECTARs reach the
     * lane during the volley.
     */
    public static double callNectarAtShot = 1;

    /**
     * Such a volley that feeds on past its count, a ball still at the gate behind the gate beam (19429: the human
     * player's NECTAR rolled in early, or a miscounted last POLLEN), asks for the NECTAR boost for that ball
     * ({@link LauncherSubsystem#nectarBoost()}, by range as {@code LaunchOneAimed}'s) as the feed goes on
     * (mentor, 7 Dec 2026: a miscounted POLLEN going over is the price). Off: the plain speed, as before.
     */
    public static boolean boostPastCount = true;

    /**
     * Such a volley keeps its feed open for the roll (mentor, 9 Dec 2026: the NECTARs out in the volley's own feed,
     * no second spin-up, wait and gate): where its feed would end (the count, the empty lane, its set time), the gate
     * stays open, the feeder on and the launcher at the NECTAR boost, until our NECTAR has come through or this many
     * seconds after the NECTAR light went on with none seen, whichever is first. 0 or NaN (the shared value): off, the
     * volley ends as before and the hold card after it catches the roll. <b>Not measured</b>: try 2.5 on the bench.
     */
    public static double holdFeedForNectarS = 0.0;

    /**
     * {@link #holdFeedForNectarS}: once our NECTAR has been seen in the lane or a ball at the gate beam behind the
     * gate during the hold, the feed ends when neither has been seen for this long, seconds: longer than the gap
     * between the human player's two NECTARs. <b>Not measured.</b>
     */
    public static double nectarHoldQuietS = 0.8;

    /**
     * An Auto volley with no NECTAR of ours in it ends on the gate beam behind the gate after the beam has been clear
     * this long, seconds, in place of {@code BeamBreakSubsystem.gateClearEmptyS} (mentor, 9 Dec 2026: an Auto knows
     * what it holds, and the long wait is the NECTAR's). 20245's 1.2 s came from two volleys of 4 NECTAR, whose last
     * ball took 0.82 and 0.68 s from the beam to the wheels; its 8-9 Dec logs have that time at 0.63 s or less in 63
     * of 64 volleys (median 0.52). A volley whose lane held our NECTAR as it started, or took one in while it fed,
     * keeps {@code gateClearEmptyS}. 0 or NaN (the shared value): off. <b>Not checked on video.</b>
     */
    public static double pollenGateClearEmptyS = 0.0;

    /** {@link #holdFeedForNectarS}: the hold never lasts longer than this, seconds, whatever the lane reads. */
    public static double nectarHoldMaxS = 3.0;

    /**
     * A {@code LaunchAllAimed} whose lane holds our own NECTAR as it starts ({@link Launcher#holdsOwnNectar}) fires
     * the whole volley at the NECTAR boost for its range ({@link LauncherSubsystem#nectarBoost()}, as
     * {@code LaunchOneAimed}'s), decided before the feed and kept through it, as the TeleOp's automatic boost is;
     * and one whose lane takes our NECTAR in while it feeds (the human player's roll, early) goes to the boost from
     * then on
     * (mentor, 9 Dec 2026: boost a mixed lane; a NECTAR at the plain speed falls short, and a POLLEN in the same
     * volley going long is the price). Off: the plain speed, as before.
     */
    public static boolean boostVolleyWithNectar = true;

    /**
     * The longest a launch card waits for the launcher to reach speed, seconds; after that it feeds
     * at whatever speed the wheels have reached and says so in the match log. A slightly slow shot
     * beats none: on 1 Nov 2026 (20245) R Quals' first LaunchAll never fed, its right wheel stuck at
     * 1520 of 1625 on a sagging battery, until the step timed out and the robot drove off with all
     * four balls. Spin-up takes about 1.2 s on a good battery. NaN or below 0 counts as 0.
     */
    public static double maxSpinUpWaitS = 2.5;

    /** How long the feeder runs for {@code LaunchOne}, seconds. <b>Not measured.</b> */
    public static double launchOneFeedS = 0.5;

    /**
     * {@code LaunchOneAimed}'s backstop, seconds: the feed ends at its first counted shot, or after this. 1.2: the
     * first ball leaves about 0.75 to 0.85 s after the gate opens (19429, 18 Nov 2026; every Auto LaunchAll at
     * Belding and Fruitport), so {@link #launchOneFeedS}' 0.5 s would end before it. <b>Not measured</b> with
     * one piece in the lane.
     */
    public static double launchOneAimedFeedS = 1.2;

    /**
     * Whether a {@code LaunchAll} right after a path opens the gate on the approach (see the class
     * comment) rather than only once the robot has settled. On until a robot check shows the hit
     * rate on the approach is worse than firing still; the condition's knobs are
     * {@link PathEndSettle}'s and <b>not measured</b>.
     */
    public static boolean launchOnApproach = true;

    /**
     * How far ahead of launch speed a launch card may open the gate, seconds: it opens once the
     * launcher forecasts it will be at speed within this long ({@code LauncherSubsystem.secondsToSpeed}),
     * because the first ball still has to travel to the wheels. <b>0: off</b>, the gate waits for
     * {@code atSpeed()} exactly as before; NaN or below 0 is off too. Everything else about the gate
     * (aim, settle, the approach's checks, {@link #maxSpinUpWaitS}) is unchanged.
     *
     * <p>Why (Belding Qualifier logs, 7 Nov 2026, 17 Autos): in all nine that fired their preloads at
     * PLAY the gate was waiting on speed, at-speed coming 0.01 to 0.05 s before the gate opened, 0.42
     * to 0.70 s after PLAY on 19429 and 0.52 to 1.35 s on 20245. The first ball then took 0.58 to
     * 0.93 s from the gate to the wheels. Several later volleys waited on speed too, the wheels coming
     * down from the preloads' speed to the next spot's. So up to about 0.5 s is there to win, on
     * the preloads most.
     *
     * <p>The risks, and why it is off until a robot check: a ball already sitting against the wheels
     * leaves at once (three later volleys at Belding showed a first ball 0.07 to 0.14 s after the
     * gate), so it goes out short of speed; a wheel that overshoots after the gate opened (20245's
     * left, 120 over for a second) sends the first ball fast, where today the gate waits it out. Keep
     * it under the fastest ball's trip, 0.58 s: 0.3 to 0.4 is the place to start. The check is in
     * {@code doc/robot-todo.md}.
     */
    public static double gateLeadS = 0.0;

    /** What a launch card needs from the launcher. {@code LauncherSubsystem} has both methods. */
    public interface Launcher {
        void spinUp();
        /**
         * The path a {@code LaunchAll} approach runs for ends at {@code launchPose}: spin up for a
         * launch from there. Nothing by default; the robot's launcher uses it for the speed table.
         */
        default void spinUpFor(Pose launchPose) { }
        /**
         * {@link #spinUp()} with {@code boostTicksPerSecond} (above 0) added to the speed, for
         * {@code LaunchOneAimed}'s NECTAR ({@link LauncherSubsystem#nectarBoostTicksPerSecond}): {@link #atSpeed()} is then
         * about the boosted speed. The boost lasts until {@link #endBoost()} or the next {@link #spinUp()} or
         * {@link #spinUpFor}. The default has no speed to add to and only spins up.
         */
        default void spinUpBoosted(double boostTicksPerSecond) { spinUp(); }
        /** Take a {@link #spinUpBoosted} boost off again, the launcher still spinning; nothing with none in force. */
        default void endBoost() { }
        boolean atSpeed();
        /**
         * Shots the launcher's detector has counted, or -1 if it has none. A {@code LaunchAll} ends
         * its feed at {@link #launchAllEndAfterShots} of them; -1 leaves every feed its set time.
         */
        default int shots() { return -1; }
        /**
         * How long until {@link #atSpeed()} is due, seconds ({@code LauncherSubsystem.secondsToSpeed}):
         * 0 at speed, infinite when it is not coming. The default knows only {@link #atSpeed()}.
         */
        default double secondsToSpeed() { return atSpeed() ? 0.0 : Double.POSITIVE_INFINITY; }
        /**
         * Balls the throat beam has seen pass since the OpMode started, or -1 with none fitted. With a
         * beam, a volley ends on it ({@code FeedWatch}) and the shot count is only logged.
         */
        default int throatBalls() { return -1; }
        /** How long the throat beam has been broken now, seconds; 0 while clear or with none fitted. */
        default double throatBlockedS() { return 0.0; }
        /** What the lane holds apart from the throat ({@code Robot.laneHolds}): it tells an empty lane from a stuck feed. */
        default FeedWatch.Lane lane() { return FeedWatch.Lane.UNKNOWN; }
        /**
         * How long the beam behind the gate ({@code BeamBreakSubsystem.throatBehindGate}) has been clear,
         * seconds, 0 while a ball waits in it; -1 with no such beam. Such a beam counts nothing, so
         * {@link #throatBalls()} is -1 beside it and the feed keeps its shot counter and set time, and
         * also ends once this has been clear {@code gateClearEmptyS} with the lane empty.
         */
        default double gateClearS() { return -1.0; }
        /**
         * The lane's jam clear ({@code FeedJamClear}, {@code IntakeSubsystem.feedJamming}) is backing a
         * stuck piece out this loop. A volley does not count that time against its set time, up to
         * {@link #jamClearGraceS}. False by default.
         */
        default boolean laneJamClearing() { return false; }
        /**
         * Our own NECTAR is in the lane, as the TeleOp's automatic boost sees it (the lane tracker, or the full
         * spot's witness on a robot that has it): a {@code LaunchAllAimed} then fires boosted
         * ({@link #boostVolleyWithNectar}). False by default.
         */
        default boolean holdsOwnNectar() { return false; }
    }

    /** What a launch card needs from the feeder. {@code FeederSubsystem} has both methods. */
    public interface Feeder {
        void feed();
        void idle();
        /** Back a stuck ball out: the robot's feeder reverses (the gate open, the wheels backing up). */
        default void reverse() { idle(); }
    }

    /**
     * What {@code LaunchAllAimed} needs from the turret: aim it at the CELL at the robot's end from
     * where the robot stands, fall back to its home angle when it cannot, and say when a feed may
     * start. {@code AimedVolley} is the robot's.
     */
    public interface AimedShot {
        /** Begin aiming (the card has started). */
        void start();
        /**
         * One loop of aiming the turret. True while it aims, so the gate waits for {@link #onTarget()};
         * false when it cannot (locked forward, a dropped hold): it holds its home angle, where a
         * {@code LaunchAll} fires, and the gate does not wait for it.
         */
        boolean aim();
        /**
         * Why no feed may start now, or null: no referenced pose, no alliance, or too late for the last
         * piece to be out before AUTO ends. Asked at the start and every loop until the gate opens; a
         * reason ends the card without a feed.
         */
        String refusal();
        /** The turret is on its aim and the aim is inside the firing arc: a feed may start. */
        boolean onTarget();
        /** The card has ended: the turret back to its home angle. */
        void done();
    }

    /** Whether the robot may open the gate on the approach to a path's end: {@link PathEndSettle#readyOnApproach}. */
    public interface ApproachCheck {
        boolean ready(Pose end, Pose pose, double remainingIn);
    }

    private static final ApproachCheck NEVER_ON_APPROACH = (end, pose, remainingIn) -> false;

    private final Launcher launcher;
    private final Feeder feeder;
    private final BooleanSupplier settled;
    private final Consumer<String> note;
    private final DoubleSupplier secondsNow;
    private final ApproachCheck onApproach;
    private int launchAllsCompleted;
    private int feeding;
    /** Where the path a {@code LaunchAll} approach is running for ends; null outside one. */
    private Pose approachEnd;
    /** When the approach opened the gate, seconds; NaN until it has, and once a card takes it over. */
    private double approachFedAt = Double.NaN;
    private int approachShots;
    private int approachBalls;
    /** Whether the approach's open feed is the first volley's ({@link #firstLaunchAllFeedS}). */
    private boolean approachFirst;
    /** {@code LaunchAll} and {@code LaunchAllAimed} feeds started so far: the first gets {@link #firstLaunchAllFeedS}. */
    private int volleyFeedsStarted;
    /** The kit's word for the volley starting now: a {@code CallNectar} is drawn right after it. */
    private boolean nextVolleyCallsNectar;
    /** Turns the NECTAR light on ({@code CallNectar}'s light); nothing until the robot's cards set it. */
    private Runnable callNectar = () -> { };
    private final AutoRegistry.Approach launchAllApproach = new AutoRegistry.Approach() {
        @Override public void started(Pose end) {
            approachEnd = end;
            launcher.spinUpFor(end);
        }

        @Override public void approaching(Pose pose, double remainingIn) {
            if (!launchOnApproach || approachEnd == null || !Double.isNaN(approachFedAt)) return;
            if (!speedReady() || !onApproach.ready(approachEnd, pose, remainingIn)) return;
            approachShots = launcher.shots();
            approachBalls = launcher.throatBalls();
            approachFedAt = secondsNow.getAsDouble();
            approachFirst = claimFirstVolley();
            feeder.feed();
            feeding++;
            note.accept(String.format(Locale.US, "LaunchAll opened the gate on the approach, %.1f in from the path end%s",
                    remainingIn, aheadOfSpeed()));
        }

        @Override public boolean committed() {
            return !Double.isNaN(approachFedAt);
        }

        @Override public void cancel() {
            approachEnd = null;
            if (Double.isNaN(approachFedAt)) return;
            approachFedAt = Double.NaN;
            feeder.idle();
            feeding--;
            note.accept("LaunchAll did not follow its approach: gate closed");
        }
    };

    /** {@link #LaunchCards(Launcher, Feeder, BooleanSupplier, ApproachCheck, Consumer, DoubleSupplier)} that never launches on the approach. */
    public LaunchCards(Launcher launcher, Feeder feeder, BooleanSupplier settled, Consumer<String> note,
                       DoubleSupplier secondsNow) {
        this(launcher, feeder, settled, NEVER_ON_APPROACH, note, secondsNow);
    }

    /**
     * @param settled    true once the robot is aimed and slowing ({@link PathEndSettle#settled})
     * @param onApproach whether the gate may open on the approach ({@link PathEndSettle#readyOnApproach})
     * @param note       where "fed before the robot settled" goes (the match log)
     */
    public LaunchCards(Launcher launcher, Feeder feeder, BooleanSupplier settled, ApproachCheck onApproach,
                       Consumer<String> note, DoubleSupplier secondsNow) {
        if (launcher == null || feeder == null || settled == null || onApproach == null || secondsNow == null) {
            throw new IllegalArgumentException("LaunchCards needs a launcher, a feeder, a settle check and a clock");
        }
        this.launcher = launcher;
        this.feeder = feeder;
        this.settled = settled;
        this.onApproach = onApproach;
        this.note = note == null ? line -> { } : note;
        this.secondsNow = secondsNow;
    }

    /**
     * The cards for a real robot, on the system clock, gated on {@code settle}. With
     * {@link LaunchSpeedTable#enabled} on, each spin-up asks for the table's speed for the range to
     * the CELL on the launch pose's half ({@link #rangeToHalfCellIn}), and logs it: a
     * {@code LaunchAll}'s approach spins up for its path's end as the path starts, so the wheels are
     * there on arrival; the {@code SpinUp} card and a card's own spin-up use where the robot is,
     * by the camera's range when it sees one of our CELLs ({@link #cameraRangeIn}), else the pose's.
     * Held within half the launcher's tolerance ({@link LaunchSpeedTable#held}), so the card's
     * spin-up at the path end, an inch from the approach's pose, never moves the target mid-feed
     * (a new target re-arms at-speed and the shot detector). Off, or with no range, it is the
     * configured speed, exactly as before the table.
     *
     * @param alliance ours, read at each spin-up; null or UNKNOWN gives the configured speed
     */
    public static LaunchCards forRobot(Robot robot, PathEndSettle settle, Consumer<String> note,
                                       Supplier<Alliance> alliance) {
        Consumer<String> log = note == null ? line -> { } : note;
        Launcher launcher = new Launcher() {
            /** The table speed last asked for, ticks/s; NaN before the first. */
            private double heldTps = Double.NaN;
            /** {@code LaunchOneAimed}'s boost in the speed last asked for, ticks/s; 0 with none. */
            private double boostTps = 0.0;

            @Override public void spinUp() { ask(0.0); }

            @Override public void spinUpBoosted(double boostTicksPerSecond) {
                ask(boostTicksPerSecond > 0.0 ? boostTicksPerSecond : 0.0);
            }

            @Override public void endBoost() {
                if (!(boostTps > 0.0)) return;
                boostTps = 0.0;
                // The same table speed as under the boost, so the next volley starts from the plain speed.
                if (LaunchSpeedTable.enabled && !Double.isNaN(heldTps)) robot.launcher.spinUp(heldTps);
                else robot.launcher.spinUp();
                robot.launcher.rearmAtSpeed();
                log.accept(String.format(Locale.US, "launcher: NECTAR boost off, back to %.0f ticks/s", robot.launcher.target()));
            }

            private void ask(double boost) {
                if (!LaunchSpeedTable.enabled) {
                    boolean changed = Double.compare(boost, boostTps) != 0;
                    boostTps = boost;
                    if (boost > 0.0) robot.launcher.spinUp(LauncherSubsystem.targetTicksPerSecond + boost);
                    else robot.launcher.spinUp();
                    if (changed) {
                        // Even a boost inside the at-speed tolerance is waited for, on and off.
                        robot.launcher.rearmAtSpeed();
                        log.accept(String.format(Locale.US, "launcher: configured %.0f ticks/s%s",
                                LauncherSubsystem.targetTicksPerSecond, boostNote(LauncherSubsystem.targetTicksPerSecond, boost)));
                    }
                    return;
                }
                // Where the robot is: the camera's range when it sees one of our CELLs (what the
                // table was measured with, and right even when the pose is not), else the pose's.
                Alliance ours = alliance == null ? null : alliance.get();
                double camera = cameraRangeIn(robot.vision.sightings(), ours, SIGHTING_FRESH_MS);
                Pose at = robot.drive.poseReferenced() ? robot.drive.pose() : null;
                double pose = rangeToHalfCellIn(at, ours);
                if (!Double.isNaN(camera)) {
                    spinUpAtRange(camera, Double.isNaN(pose) ? "here, camera"
                            : String.format(Locale.US, "here, camera; pose says %.1f in", pose), boost);
                    return;
                }
                spinUpAtRange(pose, "here, pose", boost);
            }

            @Override public void spinUpFor(Pose launchPose) {
                if (LaunchSpeedTable.enabled) {
                    spinUpAtRange(rangeToHalfCellIn(launchPose, alliance == null ? null : alliance.get()),
                            "at the path end", 0.0);
                } else {
                    // A boost left by a NECTAR hold whose shot never ran: never into the next volley.
                    endBoost();
                }
            }

            /**
             * {@code boost}: {@code LaunchOneAimed}'s, added on top of the table's speed; 0 for every other launch.
             * Above 0 it becomes the NECTAR boost for this range ({@code LauncherSubsystem.nectarBoost(range)}, the
             * TeleOp's by-range boost; the flat number where the rows give none).
             */
            private void spinUpAtRange(double range, String where, double requestedBoost) {
                double boost = requestedBoost > 0.0 ? LauncherSubsystem.nectarBoost(range) : 0.0;
                // A volley that can only be POLLEN (the intake rejects every NECTAR, rejectAllNectar, and this
                // is not LaunchOneAimed's NECTAR) takes POLLEN's own speed once a robot has measured it.
                boolean pollenOnly = boost == 0.0 && !robot.colorSensor.keepsOwnNectar();
                double answer = LaunchSpeedTable.launchSpeed(range, LauncherSubsystem.targetTicksPerSecond, pollenOnly);
                double tps = LaunchSpeedTable.held(heldTps, answer, LauncherSubsystem.toleranceTicksPerSecond / 2.0);
                boolean boostChanged = Double.compare(boost, boostTps) != 0;
                boolean changed = Double.compare(tps, heldTps) != 0 || boostChanged;
                heldTps = tps;
                boostTps = boost;
                robot.launcher.spinUp(tps + boost);
                // Even a boost inside the at-speed tolerance is waited for, on and off.
                if (boostChanged) robot.launcher.rearmAtSpeed();
                if (!changed) return;
                if (Double.isNaN(range)) {
                    log.accept(String.format(Locale.US, "launcher: speed table on, no range: configured %.0f ticks/s%s",
                            tps, boostNote(tps, boost)));
                } else if (Double.isNaN(LaunchSpeedTable.ticksPerSecondFor(range))) {
                    log.accept(String.format(Locale.US,
                            "launcher: %.0f in (%s) is past the speed table, not believed: configured %.0f ticks/s%s",
                            range, where, tps, boostNote(tps, boost)));
                } else {
                    double offset = LaunchSpeedTable.offset(pollenOnly);
                    boolean ownPollen = pollenOnly && LaunchSpeedTable.pollenOnlyMeasured();
                    log.accept(String.format(Locale.US, "launcher: speed table %.0f ticks/s for %.0f in (%s)%s%s",
                            tps, range, where,
                            ownPollen ? String.format(Locale.US, ", POLLEN-only offset %+.0f in it", offset)
                                    : offset == 0.0 ? "" : String.format(Locale.US, ", robot offset %+.0f in it", offset),
                            boostNote(tps, boost)));
                }
            }
            @Override public boolean atSpeed() { return robot.launcher.atSpeed(); }
            @Override public int shots() { return robot.launcher.shots(); }
            @Override public double secondsToSpeed() { return robot.launcher.secondsToSpeed(); }
            @Override public int throatBalls() {
                return robot.beams.countingThroat() == null ? -1 : robot.beams.countingThroat().passes();
            }
            @Override public double throatBlockedS() {
                return robot.beams.countingThroat() == null ? 0.0 : robot.beams.countingThroat().blockedForMs() / 1000.0;
            }
            @Override public FeedWatch.Lane lane() { return robot.laneHolds(); }
            @Override public double gateClearS() { return robot.beams.gateClearS(); }
            @Override public boolean laneJamClearing() { return robot.intake.feedJamming(); }
            @Override public boolean holdsOwnNectar() {
                Alliance ours = alliance == null ? null : alliance.get();
                // The lane tracker only: 20245's full spot witness said our NECTAR went by with three POLLEN aboard
                // (9 Dec 2026 18:05, R-Solo-3TIP Scoop), and a POLLEN volley went out boosted and on the long wait.
                return robot.colorSensor.lane().holdsOwnNectar(ours);
            }
        };
        Feeder feeder = new Feeder() {
            @Override public void feed() { robot.feeder.feed(); }
            @Override public void idle() { robot.feeder.idle(); }
            @Override public void reverse() { robot.feeder.reverse(); }
        };
        return new LaunchCards(launcher, feeder, settle::settled, settle::readyOnApproach, note,
                () -> System.nanoTime() / 1e9);
    }

    /** A camera sighting older than this, ms, is not a range: as the TeleOp's FIRE takes it. */
    static final long SIGHTING_FRESH_MS = 500;

    /**
     * The camera's ground range from the turret axis to the nearest fresh sighting of one of our
     * CELLs, inches; NaN with none, or with no alliance. From the turret axis, as the pose's range
     * ({@link #rangeToHalfCellIn}) and the speed table's rows are, so the two sources agree; the
     * TeleOp's FIRE and Square take it the same way.
     */
    static double cameraRangeIn(List<CellSighting> sightings, Alliance alliance, long freshMs) {
        if (sightings == null || alliance == null || alliance == Alliance.UNKNOWN) return Double.NaN;
        double best = Double.NaN;
        for (CellSighting sighting : sightings) {
            if (sighting == null || sighting.ageMs() > freshMs) continue;
            if (sighting.cell() == null || !sighting.cell().belongsTo(alliance)) continue;
            double range = sighting.groundRangeFromIn(TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn);
            if (Double.isNaN(range)) continue;
            if (Double.isNaN(best) || range < best) best = range;
        }
        return best;
    }

    /**
     * The horizontal range from the turret at {@code pose} to the raised row of our CELL on that
     * pose's half of the field, inches: the CELL an Auto fires at, as the launch spots choose it
     * ({@code LaunchSpots}: each CELL is scored from its own half). NaN without a pose, an alliance
     * or a field point.
     */
    static double rangeToHalfCellIn(Pose pose, Alliance alliance) {
        if (pose == null || alliance == null || alliance == Alliance.UNKNOWN) return Double.NaN;
        HiveCell cell = TurretAim.nearEndCell(alliance, pose.y(), null, HiveFieldPoints.AXLE_Y_IN, 0.0);
        Vec3 row = cell == null ? null : HiveFieldPoints.rowCentre(cell, HiveCellState.UP);
        if (row == null) return Double.NaN;
        return TurretAim.rangeFromFieldIn(pose.x(), pose.y(), pose.heading(),
                TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn, row.x(), row.y());
    }

    /**
     * The launcher's half of opening the gate: at speed, or with {@link #gateLeadS} on, due at speed
     * within it.
     */
    private boolean speedReady() {
        if (launcher.atSpeed()) return true;
        double lead = gateLeadS;
        return lead > 0.0 && launcher.secondsToSpeed() <= lead;
    }

    /** For the match log: ", 0.25 s ahead of launch speed" when the gate opens before it, else empty. */
    private String aheadOfSpeed() {
        if (launcher.atSpeed()) return "";
        return String.format(Locale.US, ", %.2f s ahead of launch speed (gateLeadS %.2f)",
                launcher.secondsToSpeed(), gateLeadS);
    }

    /** For the match log, after a speed: ", plus the NECTAR boost 110: 1630 ticks/s asked", or empty with no boost. Pure. */
    static String boostNote(double ticksPerSecond, double boost) {
        if (!(boost > 0.0)) return "";
        return String.format(Locale.US, ", plus the NECTAR boost %.0f: %.0f ticks/s asked", boost, ticksPerSecond + boost);
    }

    /**
     * The launcher up to {@code LaunchOneAimed}'s boosted speed ahead of the card, for the hold that waits for the
     * human player's NECTAR ({@code CatchNectar}): the robot stands where it will fire, so the wheels are there
     * when the NECTAR is. Nothing with the boost at 0. The boost comes off at the card's end, or at the next
     * volley's spin-up if the NECTAR never came and the card never ran.
     */
    public void spinUpForNectar() {
        double boost = LauncherSubsystem.nectarBoost();
        if (boost > 0.0) launcher.spinUpBoosted(boost);
    }

    /**
     * Told by the kit as each volley starts ({@code AutoRegistry.volleyCallsNectar}): whether a {@code CallNectar}
     * is drawn right after it, so it calls the NECTAR itself ({@link #callNectarAtShot}, {@link #boostPastCount}).
     */
    public void volleyCallsNectar(boolean on) {
        nextVolleyCallsNectar = on;
    }

    /** What turns the NECTAR light on, for a volley that calls the NECTAR itself ({@link #volleyCallsNectar}). */
    public LaunchCards onCallNectar(Runnable lightOn) {
        callNectar = lightOn == null ? () -> { } : lightOn;
        return this;
    }

    /** {@code SpinUp}: ask the launcher for speed and finish at once. The wheels come up while the robot drives. */
    public Command spinUp() {
        return Commands.instant(launcher::spinUp);
    }

    /**
     * {@code LaunchAll}: spin up, wait for speed and a settled robot, feed until the launcher counts
     * {@link #launchAllEndAfterShots} shots or for {@link #launchAllFeedS}, whichever comes first,
     * idle the feeder. If its {@link #approach()} opened the gate on the drive in, it waits for
     * nothing and ends {@link #launchAllFeedS} after the gate opened.
     */
    public Command launchAll() {
        return launch("LaunchAll", true);
    }

    /**
     * {@code LaunchAll}'s approach, registered with it ({@code AutoRegistry.command(..., approach)}):
     * the path card right before a {@code LaunchAll} card runs it, and it opens the gate once
     * {@link PathEndSettle#readyOnApproach} and the launcher agree (see the class comment). One
     * object, shared by every {@code LaunchAll} card of these cards.
     */
    public AutoRegistry.Approach approach() {
        return launchAllApproach;
    }

    /**
     * {@code LaunchAllAimed}: a volley from where the robot stands, parked, with the turret aimed at
     * the CELL at the robot's end ({@code AimedVolley}, the TeleOp's {@code TurretAimer}). It spins
     * up, aims every loop, and opens the gate only once the launcher is at speed and, while the turret
     * aims, {@code shot} is on target inside the firing arc (a turret that cannot aim, locked forward
     * or with a dropped hold, holds home and fires from there, the park spot facing the CELL); then it
     * feeds as {@link #launchAll()} does, until the last
     * counted shot or {@link #launchAllFeedS}. Until the gate opens, a {@link AimedShot#refusal()}
     * ends it with nothing fed, and it says why: the robot stays where it parked. No settle, and
     * its approach only turns the turret onto the CELL on the drive in ({@code AimedVolley.approach}): no gate opens
     * before the card. Counts toward {@code Empty} like a {@code LaunchAll}.
     */
    public Command launchAllAimed(AimedShot shot) {
        if (shot == null) throw new IllegalArgumentException("LaunchAllAimed needs a turret to aim");
        final Volley volley = new Volley("LaunchAllAimed", true);
        final boolean[] refused = new boolean[1];
        final double[] startedAt = new double[1];
        final double[] boost = new double[1];
        return new CommandBuilder()
                .setStart(() -> {
                    volley.reset();
                    boost[0] = 0.0;
                    startedAt[0] = secondsNow.getAsDouble();
                    String why = shot.refusal();
                    refused[0] = why != null;
                    if (refused[0]) {
                        note.accept("LaunchAllAimed: not firing, " + why + "; staying parked");
                        return;
                    }
                    // Our NECTAR in the lane: the whole volley at the boosted speed, one speed for one volley.
                    boost[0] = boostVolleyWithNectar && launcher.holdsOwnNectar() ? LauncherSubsystem.nectarBoost() : 0.0;
                    if (boost[0] > 0.0) {
                        launcher.spinUpBoosted(boost[0]);
                        note.accept("LaunchAllAimed: our NECTAR in the lane, the volley at the NECTAR boost by range");
                    } else {
                        launcher.spinUp();
                    }
                    shot.start();
                })
                .setExecute(() -> {
                    if (refused[0]) return;
                    boolean aiming = shot.aim();
                    if (volley.fed()) {
                        // Our NECTAR came into the lane while the volley feeds (the human player's roll, early):
                        // the rest of the volley at the boosted speed, so it is not fired short.
                        if (!(boost[0] > 0.0) && boostVolleyWithNectar && launcher.holdsOwnNectar()) {
                            boost[0] = LauncherSubsystem.nectarBoost();
                            if (boost[0] > 0.0) {
                                launcher.spinUpBoosted(boost[0]);
                                note.accept("LaunchAllAimed: our NECTAR came into the lane during the feed,"
                                        + " the rest of the volley at the NECTAR boost");
                            }
                        }
                        return;
                    }
                    String why = shot.refusal();
                    if (why != null) {
                        refused[0] = true;
                        note.accept(String.format(Locale.US, "LaunchAllAimed: not firing, %s (%.2f s in, the gate never opened); staying parked",
                                why, secondsNow.getAsDouble() - startedAt[0]));
                        return;
                    }
                    if (!speedReady() || (aiming && !shot.onTarget())) return;
                    note.accept(String.format(Locale.US, "LaunchAllAimed opened the gate, %s, %.2f s after it started%s",
                            aiming ? "the turret on target" : "the turret at home",
                            secondsNow.getAsDouble() - startedAt[0], aheadOfSpeed()));
                    volley.begin(secondsNow.getAsDouble(), claimFirstVolley());
                })
                .setDone(() -> refused[0] || volley.done(secondsNow.getAsDouble()))
                .setEnd(end -> {
                    shot.done();
                    if (volley.fed()) {
                        volley.end(end);
                        if (end == EndCondition.NATURALLY) launchAllsCompleted++;
                    } else if (!refused[0]) {
                        note.accept("LaunchAllAimed ended before the gate opened (" + end + "): nothing fed");
                    }
                    // A NECTAR volley's boost comes off once the gate is shut, fed or not: the next volley's speed is plain.
                    if (boost[0] > 0.0) launcher.endBoost();
                    boost[0] = 0.0;
                });
    }

    /**
     * {@code LaunchOneAimed}: one piece, from where the robot stands, with the turret aimed at the CELL at the
     * robot's end ({@code AimedVolley} with its arc margin, the TeleOp's {@code TurretAimer}), for a spot whose
     * heading does not aim a locked turret: the robot faces somewhere else (its intake at the LOADING ZONE, for the
     * human player's NECTAR) and the turret alone holds the CELL. It spins up, aims every loop, opens the gate once
     * the launcher is at speed and the turret is on target inside the arc less its margin, and feeds until the first
     * counted shot or {@link #launchOneAimedFeedS}. A turret that cannot aim (locked forward, a dropped hold) fires
     * from home only where home points at the CELL; anywhere else, as for any other {@link AimedShot#refusal()}, the
     * card ends with nothing fed and the piece still in the lane, and it says why. Does not count toward {@code Empty}.
     *
     * <p>Its speed is the launch speed plus the NECTAR boost for its range ({@link LauncherSubsystem#nectarBoost(double)},
     * the TeleOp's by-range boost; {@link LauncherSubsystem#nectarBoostTicksPerSecond} its on switch and the boost where
     * the rows give none; the piece is the human player's NECTAR, which leaves slower than a POLLEN): asked for as the card starts, so "at speed" is the boosted
     * speed and the gate never opens at the plain one, and taken off as the card ends, however it ends, so the next
     * volley gets the plain speed. The gate's log line states the boost.
     */
    public Command launchOneAimed(AimedShot shot) {
        if (shot == null) throw new IllegalArgumentException("LaunchOneAimed needs a turret to aim");
        final Volley volley = new Volley("LaunchOneAimed", false, true);
        final boolean[] refused = new boolean[1];
        final double[] startedAt = new double[1];
        final double[] boost = new double[1];
        return new CommandBuilder()
                .setStart(() -> {
                    volley.reset();
                    startedAt[0] = secondsNow.getAsDouble();
                    boost[0] = LauncherSubsystem.nectarBoost();
                    String why = shot.refusal();
                    refused[0] = why != null;
                    if (refused[0]) {
                        note.accept("LaunchOneAimed: not firing, " + why + "; the piece stays in the lane");
                        return;
                    }
                    if (boost[0] > 0.0) launcher.spinUpBoosted(boost[0]);
                    else launcher.spinUp();
                    shot.start();
                })
                .setExecute(() -> {
                    if (refused[0] || volley.fed()) {
                        if (!refused[0]) shot.aim();
                        return;
                    }
                    boolean aiming = shot.aim();
                    String why = shot.refusal();
                    if (why != null) {
                        refused[0] = true;
                        note.accept(String.format(Locale.US, "LaunchOneAimed: not firing, %s (%.2f s in, the gate never opened);"
                                + " the piece stays in the lane", why, secondsNow.getAsDouble() - startedAt[0]));
                        return;
                    }
                    if (!speedReady() || (aiming && !shot.onTarget())) return;
                    note.accept(String.format(Locale.US, "LaunchOneAimed opened the gate, %s, %.2f s after it started%s, %s",
                            aiming ? "the turret on target" : "the turret at home, which points at the CELL",
                            secondsNow.getAsDouble() - startedAt[0], aheadOfSpeed(),
                            boost[0] > 0.0 ? "NECTAR boost by range on (the launcher line has it)" : "no NECTAR boost"));
                    volley.begin(secondsNow.getAsDouble(), false);
                })
                .setDone(() -> refused[0] || volley.done(secondsNow.getAsDouble()))
                .setEnd(end -> {
                    shot.done();
                    if (volley.fed()) volley.end(end);
                    else if (!refused[0]) note.accept("LaunchOneAimed ended before the gate opened (" + end + "): nothing fed");
                    // Off once the gate is shut, whatever happened, a boost from the NECTAR hold included: the next
                    // volley's speed is plain.
                    launcher.endBoost();
                });
    }

    /** {@code LaunchOne}: as {@link #launchAll()} with {@link #launchOneFeedS}; does not count toward Empty. */
    public Command launchOne() {
        return launch("LaunchOne", false);
    }

    /**
     * Whether a launch card is feeding now: from the feed's start to the card's end. The Autos hold
     * their steps' time limits while it is ({@code AutoRegistry.holdTimeLimitsWhile}), so a feed
     * always runs to its end: its set time, or a {@code LaunchAll}'s last counted shot.
     */
    public boolean feeding() {
        return feeding > 0;
    }

    /** How many {@code LaunchAll} cards have run their whole feed since this object was made. */
    public int launchAllsCompleted() {
        return launchAllsCompleted;
    }

    /**
     * The {@code Empty} check for one wait: true once a {@code LaunchAll} has finished its feed
     * after the wait started. Registered with {@code triggerSince}, so each wait gets its own.
     */
    public BooleanSupplier emptySince() {
        final int before = launchAllsCompleted;
        return () -> launchAllsCompleted > before;
    }

    private Command launch(String name, boolean countsAsEmptying) {
        final Volley volley = new Volley(name, countsAsEmptying);
        final double[] startedAt = new double[1];
        return new CommandBuilder()
                .setStart(() -> {
                    volley.reset();
                    startedAt[0] = secondsNow.getAsDouble();
                    launcher.spinUp();
                    // The drive in already opened the gate: this card only finishes that feed.
                    if (countsAsEmptying && !Double.isNaN(approachFedAt)) {
                        volley.adopt(approachFedAt, approachFirst, approachShots, approachBalls);
                        approachFedAt = Double.NaN;
                    }
                    approachEnd = null;
                })
                .setExecute(() -> {
                    if (volley.fed()) return;
                    double now = secondsNow.getAsDouble();
                    if (!speedReady()) {
                        if (now - startedAt[0] < nonNegative(maxSpinUpWaitS)) return;
                        // Not at speed in time: a slightly slow shot beats driving off with every ball.
                        note.accept(String.format(Locale.US, "%s fed below launch speed: not at speed %.2f s after it started",
                                name, now - startedAt[0]));
                        volley.begin(now, countsAsEmptying && claimFirstVolley());
                        return;
                    }
                    if (settled.getAsBoolean()) {
                        String ahead = aheadOfSpeed();
                        if (!ahead.isEmpty()) note.accept(name + " opened the gate" + ahead);
                        volley.begin(now, countsAsEmptying && claimFirstVolley());
                    } else if (now - startedAt[0] >= PathEndSettle.maxWaitS()) {
                        note.accept(String.format(Locale.US, "%s fed before the robot settled: %.2f s since it started",
                                name, now - startedAt[0]));
                        volley.begin(now, countsAsEmptying && claimFirstVolley());
                    }
                })
                .setDone(() -> volley.done(secondsNow.getAsDouble()))
                .setEnd(end -> {
                    if (volley.fed()) {
                        volley.end(end);
                    } else {
                        feeder.idle();
                    }
                    if (countsAsEmptying && end == EndCondition.NATURALLY) {
                        launchAllsCompleted++;
                    }
                });
    }

    /** True for the first volley feed these cards start ({@link #firstLaunchAllFeedS}), and counts it. */
    private boolean claimFirstVolley() {
        return volleyFeedsStarted++ == 0;
    }

    /**
     * A volley's set feed time: {@link #firstLaunchAllFeedS} for the first, else {@link #launchAllFeedS}; with a gate
     * beam that has not seen a ball yet ({@code deadGateBeam}), no more than {@link #withoutGateBeamFeedS} (the first's,
     * {@link #withoutGateBeamFirstFeedS}).
     */
    static double volleyFeedS(boolean first, boolean deadGateBeam) {
        double set = first ? firstLaunchAllFeedS : launchAllFeedS;
        if (!deadGateBeam) return set;
        double cap = first ? withoutGateBeamFirstFeedS : withoutGateBeamFeedS;
        return Double.isNaN(cap) ? set : Math.min(set, cap);
    }

    /**
     * One card's feed, from the gate opening to the card's end: when it ends (the throat beam's
     * verdict with one fitted, else the shot counter or the set time) and its recovery from a stuck
     * feed. One per card, reset each time the card starts.
     *
     * <p>With the throat beam ({@link Launcher#throatBalls()} not -1) the set time is only a backstop,
     * {@link #throatBackstopS}: a {@code LaunchAll} ends the moment its {@link #launchAllEndAfterShots}th
     * ball passes the throat, or once the throat has gone quiet with the lane empty
     * ({@link FeedWatch}). A ball held in the throat beam is backed out ({@link #unjamReverseS}: the
     * feeder and the wheels reverse, the gate open), then fed again once the wheels are back at speed,
     * up to {@link #unjamTries} times; after that the card ends, the ball left for the next volley. A
     * jam in the lane (no ball coming, the lane holding, the throat clear) is the lane entry's
     * ({@code IntakeSubsystem.clearFeedJam}, {@code FeedJamClear}, which stands down while a ball is
     * held in the throat): the card notes it and feeds on, to its backstop. With that switch off, the
     * feeder backs a lane jam out here too. The unjam's time does not count against
     * the backstop. Without the beam, nothing here changes: the shot counter and the timer, as before.
     */
    private final class Volley {
        private final String name;
        private final boolean volleyCard;
        private final FeedWatch watch = new FeedWatch();
        private double fedAt = Double.NaN;
        private boolean first;
        private int shotsAtFeed;
        private boolean allShotsOut;
        /** The counted last shot came with the gate beam still broken, and the feed went on (noted once). */
        private boolean countHeldByGate;
        private String endWhy = "";
        /** 0 feeding, 1 backing out an unjam, 2 waiting for speed after it. */
        private int phase;
        private double phaseAt;
        private double pausedS;
        private int unjams;
        /** Seconds the lane's jam clear has backed out during this feed, not counted, up to {@link #jamClearGraceS}. */
        private double jamCreditS;
        /** The last loop's time in {@link #done}, to measure the jam clear's time; NaN before the first. */
        private double lastStepAt = Double.NaN;
        /** The beam behind the gate's clear time at the last step, for a late ball's arrival; 0 while blocked. */
        private double prevGateClearS;
        /** When a late ball last reached the gate during this feed (BeamBreakSubsystem.lateBallGapS); NaN: none. */
        private double lateBallAt = Double.NaN;
        /** This feed's lane jam has been noted as the lane entry's to clear. */
        private boolean leftToLane;
        /** A {@code CallNectar} is drawn right after this volley ({@link #volleyCallsNectar}), read as the feed starts. */
        private boolean callsNectar;
        /** This feed has turned the NECTAR light on ({@link #callNectarAtShot}). */
        private boolean calledNectar;
        /** This feed has asked for the NECTAR boost for a ball past its count ({@link #boostPastCount}). */
        private boolean boostedPastCount;
        /** When this feed turned the NECTAR light on; NaN: not yet. */
        private double calledAt = Double.NaN;
        /** When this feed's own end came and it stayed open for the roll ({@link #holdFeedForNectarS}); NaN: not holding. */
        private double nectarHoldAt = Double.NaN;
        /** When our NECTAR, or a ball at the gate beam, was last seen during that hold; NaN: none yet. */
        private double nectarLastAt = Double.NaN;
        /** Our NECTAR was in the lane as this feed started, or came in during it ({@link #pollenGateClearEmptyS}). */
        private boolean nectarInFeed;

        /** A one-ball launch that ends at its first counted shot ({@code LaunchOneAimed}), not on {@code LaunchOne}'s timer alone. */
        private final boolean oneCounted;

        Volley(String name, boolean volleyCard) {
            this(name, volleyCard, false);
        }

        Volley(String name, boolean volleyCard, boolean oneCounted) {
            this.name = name;
            this.volleyCard = volleyCard;
            this.oneCounted = oneCounted;
        }

        void reset() {
            fedAt = Double.NaN;
            first = false;
            allShotsOut = false;
            countHeldByGate = false;
            endWhy = "";
            phase = 0;
            pausedS = 0;
            unjams = 0;
            jamCreditS = 0;
            lastStepAt = Double.NaN;
            leftToLane = false;
            prevGateClearS = 0;
            lateBallAt = Double.NaN;
            callsNectar = false;
            calledNectar = false;
            boostedPastCount = false;
            calledAt = Double.NaN;
            nectarHoldAt = Double.NaN;
            nectarLastAt = Double.NaN;
            nectarInFeed = false;
            watch.stop();
        }

        /** As the feed starts: whether this volley calls the NECTAR itself. */
        private void readNectarCall() {
            callsNectar = volleyCard && nextVolleyCallsNectar;
            calledNectar = false;
            boostedPastCount = false;
        }

        private void callNectarNow(String why) {
            if (!callsNectar || calledNectar) return;
            calledNectar = true;
            calledAt = secondsNow.getAsDouble();
            callNectar.run();
            note.accept(name + ": NECTAR light on, " + why);
        }

        boolean fed() {
            return !Double.isNaN(fedAt);
        }

        /** The gate opens now: the feed starts. */
        void begin(double now, boolean firstVolley) {
            shotsAtFeed = launcher.shots();
            first = firstVolley;
            readNectarCall();
            int balls = launcher.throatBalls();
            if (balls >= 0 || launcher.gateClearS() >= 0) watch.start(now, Math.max(balls, 0));
            feed(now);
        }

        /** The approach already opened the gate at {@code at}: carry its feed on. */
        void adopt(double at, boolean firstVolley, int shots, int balls) {
            fedAt = at;
            first = firstVolley;
            shotsAtFeed = shots;
            readNectarCall();
            if (balls >= 0 || launcher.gateClearS() >= 0) watch.start(at, Math.max(balls, 0));
        }

        private void feed(double now) {
            feeder.feed();
            fedAt = now;
            feeding++;
        }

        private double limitS() {
            if (oneCounted) return nonNegative(launchOneAimedFeedS);
            if (!volleyCard) return nonNegative(launchOneFeedS);
            if (launcher.throatBalls() >= 0) return nonNegative(throatBackstopS);
            return nonNegative(volleyFeedS(first, BeamBreakSubsystem.throatBehindGate && launcher.gateClearS() < 0));
        }

        private double endAfter() {
            return volleyCard ? launchAllEndAfterShots : 1;
        }

        /** Whether this volley stays open for the roll where its own feed ends ({@link #holdFeedForNectarS}). */
        private boolean holdsForNectar() {
            return callsNectar && callNectarAtShot >= 1 && holdFeedForNectarS > 0.0;
        }

        boolean done(double now) {
            if (!fed()) return false;
            if (!Double.isNaN(nectarHoldAt)) return nectarHoldDone(now);
            if (!ownEnd(now)) return false;
            if (!holdsForNectar()) return true;
            // The volley's own end, and a roll on its way: the gate stays open and the wheels go to the NECTAR's speed.
            callNectarNow(String.format(Locale.US, "the volley's own feed ended with %d counted",
                    Math.max(0, launcher.shots() - shotsAtFeed)));
            nectarHoldAt = now;
            double boost = LauncherSubsystem.nectarBoost();
            if (boost > 0.0) launcher.spinUpBoosted(boost);
            note.accept(String.format(Locale.US, "%s: its own feed is over %.2f s in%s; the gate stays open for the NECTAR,"
                    + " at most until %.1f s after the light", name, now - fedAt, endWhy, holdFeedForNectarS));
            return nectarHoldDone(now);
        }

        /** The hold for the roll: over once our NECTAR has come through, or none came in time. */
        private boolean nectarHoldDone(double now) {
            if (launcher.holdsOwnNectar() || launcher.gateClearS() == 0.0) nectarLastAt = now;
            if (now - nectarHoldAt >= nonNegative(nectarHoldMaxS)) {
                endWhy = String.format(Locale.US, ", then held open for the NECTAR to its %.1f s limit", nectarHoldMaxS);
                return true;
            }
            if (!Double.isNaN(nectarLastAt)) {
                if (now - nectarLastAt < nonNegative(nectarHoldQuietS)) return false;
                endWhy = String.format(Locale.US, ", then held open %.2f s for the NECTAR, which came through",
                        now - nectarHoldAt);
                return true;
            }
            if (now - calledAt < holdFeedForNectarS) return false;
            endWhy = String.format(Locale.US, ", then held open %.2f s for a NECTAR that never came", now - nectarHoldAt);
            return true;
        }

        /** How long the gate beam behind the gate stays clear before this feed is over: shorter with no NECTAR in it. */
        private double emptyClearS() {
            return pollenGateClearEmptyS > 0.0 && !nectarInFeed ? pollenGateClearEmptyS : BeamBreakSubsystem.gateClearEmptyS;
        }

        /** The volley's own end: its count, the empty lane, its set time. */
        private boolean ownEnd(double now) {
            if (!nectarInFeed && launcher.holdsOwnNectar()) nectarInFeed = true;
            int balls = launcher.throatBalls();
            if (phase == 1) {
                if (now - phaseAt < nonNegative(unjamReverseS)) return false;
                feeder.idle();
                phase = 2;
                phaseAt = now;
                return false;
            }
            if (phase == 2) {
                if (!speedReady() && now - phaseAt < nonNegative(maxSpinUpWaitS)) return false;
                pausedS += now - phaseAt + nonNegative(unjamReverseS);
                feeder.feed();
                watch.restart(now);
                phase = 0;
                note.accept(String.format(Locale.US, "%s fed again after its unjam, %d ball%s out so far",
                        name, watch.balls(), watch.balls() == 1 ? "" : "s"));
                return false;
            }
            // The lane's jam clear backing a piece out: that time is the volley's back, up to the grace.
            if (!Double.isNaN(lastStepAt) && launcher.laneJamClearing()) {
                jamCreditS = Math.min(nonNegative(jamClearGraceS), jamCreditS + Math.max(0.0, now - lastStepAt));
            }
            lastStepAt = now;
            // The NECTAR light at the Nth counted ball, for a volley drawn right before CallNectar.
            if (callsNectar && !calledNectar && callNectarAtShot >= 1) {
                int shotsNow = launcher.shots();
                if (shotsNow >= 0 && shotsNow - shotsAtFeed >= callNectarAtShot) {
                    callNectarNow(String.format(Locale.US, "ball %d counted, %.2f s into the feed",
                            shotsNow - shotsAtFeed, now - fedAt));
                }
            }
            // A beam behind the gate: a ball that reaches the gate late in a volley (the beam blocked again after
            // a clear stretch, a shot already out) gets lateBallGraceS to leave before the set time ends the feed,
            // up to lateBallMaxS past it (19429's R-Solo, 1 Dec 2026 22:28: the 4th ball reached the gate 2.16 s into
            // the third volley, the 2.4 s timer closed the gate on it and the robot parked holding it). A jam
            // never clears first, so it keeps its set time.
            double gateClear = volleyCard ? launcher.gateClearS() : -1;
            if (gateClear >= 0) {
                int shotsNow = launcher.shots();
                if (gateClear <= 0 && prevGateClearS >= BeamBreakSubsystem.lateBallGapS
                        && shotsNow >= 0 && shotsNow - shotsAtFeed >= 1) {
                    if (Double.isNaN(lateBallAt)) {
                        note.accept(String.format(Locale.US, "%s: a ball reached the gate late, %.2f s into the feed:"
                                + " %.1f s more for it", name, now - fedAt, BeamBreakSubsystem.lateBallGraceS));
                    }
                    lateBallAt = now;
                }
                prevGateClearS = gateClear;
            }
            double lateExtraS = Double.isNaN(lateBallAt) ? 0.0 : Math.min(nonNegative(BeamBreakSubsystem.lateBallMaxS),
                    Math.max(0.0, lateBallAt + nonNegative(BeamBreakSubsystem.lateBallGraceS)
                            - (fedAt + pausedS + jamCreditS + limitS())));
            if (now - fedAt - pausedS - jamCreditS >= limitS() + lateExtraS) {
                String grace = (jamCreditS > 0 ? String.format(Locale.US, " (+%.1f s for a jam clear)", jamCreditS) : "")
                        + (lateExtraS > 0 ? String.format(Locale.US, " (+%.1f s for a late ball)", lateExtraS) : "");
                endWhy = balls >= 0
                        ? String.format(Locale.US, ", ended at its %.1f s backstop%s", limitS(), grace)
                        : volleyCard ? String.format(Locale.US, ", ended at its %.1f s timer%s", limitS(), grace) : "";
                return true;
            }
            if (balls < 0) {
                double enough = endAfter();
                int shots = launcher.shots();
                allShotsOut = (volleyCard || oneCounted) && enough >= 1 && shots >= 0 && shots - shotsAtFeed >= enough;
                // A beam behind the gate: a volley's counted last shot that comes while a ball is still at the
                // gate, or too soon after it cleared for that ball to have reached the wheels
                // (BeamBreakSubsystem.countedEndClearS), is early: the feed goes on until the gate has been clear
                // gateClearEmptyS (19429's R-Solo, 1 Dec 2026: a dip at the gate's opening counted as a shot, the
                // 4th count came with 3 out, and the 4th ball left as the robot drove off). A count that comes
                // later ends it at once, as without the beam.
                double clearS = launcher.gateClearS();
                if (allShotsOut && volleyCard && clearS >= 0) {
                    if (!countHeldByGate && clearS < BeamBreakSubsystem.countedEndClearS) {
                        countHeldByGate = true;
                        note.accept(String.format(Locale.US, "%s counted its last shot with a ball at the gate:"
                                + " feeding on until the gate has been clear %.1f s", name, emptyClearS()));
                        // That ball, in a volley that called the NECTAR: most likely the NECTAR, rolled in early.
                        if (callsNectar && boostPastCount && !boostedPastCount) {
                            boostedPastCount = true;
                            double boost = LauncherSubsystem.nectarBoost();
                            if (boost > 0.0) {
                                launcher.spinUpBoosted(boost);
                                note.accept(name + ": the ball past the count gets the NECTAR boost (the launcher line has it)");
                            }
                        }
                    }
                    if (countHeldByGate && clearS < emptyClearS()) allShotsOut = false;
                }
                if (allShotsOut) endWhy = ", ended at the last counted shot";
                if (allShotsOut || !volleyCard) return allShotsOut;
                // A beam behind the gate: the volley's last ball has passed the gate once it stays clear
                // with the lane empty. It sees no jam at the wheels; a lane jam is the lane entry's.
                if (clearS < 0) return false;
                FeedWatch.Verdict verdict = watch.stepBehindGate(now, clearS, launcher.lane(),
                        emptyClearS(), BeamBreakSubsystem.stuckGapS);
                if (verdict == FeedWatch.Verdict.EMPTY) {
                    endWhy = ", ended: " + watch.why();
                    return true;
                }
                if (verdict == FeedWatch.Verdict.STUCK && !leftToLane) {
                    leftToLane = true;
                    note.accept(String.format(Locale.US, "%s feed stuck (%s): %s", name, watch.why(),
                            IntakeSubsystem.clearFeedJam ? "left to the lane's jam clear" : "feeding on to its set time"));
                }
                return false;
            }
            FeedWatch.Verdict verdict = watch.step(now, balls, launcher.throatBlockedS(), launcher.lane(), endAfter(),
                    BeamBreakSubsystem.quietS, BeamBreakSubsystem.firstBallWithinS, BeamBreakSubsystem.jamBlockedS,
                    BeamBreakSubsystem.stuckGapS);
            switch (verdict) {
                case ALL_OUT:
                case EMPTY:
                    endWhy = ", ended: " + watch.why();
                    return true;
                case STUCK:
                    // A jam in the lane, the throat clear: the lane entry's jam clear backs it out
                    // (IntakeSubsystem.clearFeedJam, FeedJamClear) while this feed goes on. One jam,
                    // one handler; with that off, the feeder backs it out here instead.
                    if (IntakeSubsystem.clearFeedJam) {
                        if (!leftToLane) {
                            leftToLane = true;
                            note.accept(String.format(Locale.US, "%s feed stuck (%s): left to the lane's jam clear",
                                    name, watch.why()));
                        }
                        return false;
                    }
                    // fall through
                case HELD:
                    if (unjams < unjamTries) {
                        unjams++;
                        note.accept(String.format(Locale.US, "%s feed stuck (%s): backing out, unjam %d of %d",
                                name, watch.why(), unjams, unjamTries));
                        feeder.reverse();
                        phase = 1;
                        phaseAt = now;
                        return false;
                    }
                    endWhy = String.format(Locale.US, ", gave up: %s after %d unjam%s", watch.why(), unjams,
                            unjams == 1 ? "" : "s");
                    return true;
                default:
                    return false;
            }
        }

        void end(EndCondition end) {
            feeder.idle();
            feeding--;
            if (callsNectar && callNectarAtShot >= 1) {
                callNectarNow(String.format(Locale.US, "the feed ended with %d counted",
                        Math.max(0, launcher.shots() - shotsAtFeed)));
            }
            double now = secondsNow.getAsDouble();
            int balls = launcher.throatBalls();
            if (balls >= 0) {
                // Logged against the dip count, to judge the beam (and the dips) by video.
                note.accept(String.format(Locale.US, "%s fed %.2f s (%s%s): %d balls through the throat, %d shots detected",
                        name, now - fedAt, end, endWhy, watch.balls(), launcher.shots() - shotsAtFeed));
            } else if (launcher.gateClearS() >= 0) {
                // Logged against the dip count, to judge the gate beam's end (and the dips) by video.
                note.accept(String.format(Locale.US, "%s fed %.2f s (%s%s): gate beam behind the gate, %d shots detected",
                        name, now - fedAt, end, endWhy, launcher.shots() - shotsAtFeed));
            } else if (launcher.shots() >= 0) {
                // Logged to judge the shot detector against what was seen (video).
                note.accept(String.format(Locale.US, "%s fed %.2f s (%s%s): %d shots detected",
                        name, now - fedAt, end, endWhy, launcher.shots() - shotsAtFeed));
            }
            watch.stop();
            fedAt = Double.NaN;
        }
    }

    /** A Panels-editable time clamped to [0, ∞), NaN as 0: a typo makes a short feed, never a stuck card. */
    static double nonNegative(double seconds) {
        return seconds > 0.0 ? seconds : 0.0;
    }
}
