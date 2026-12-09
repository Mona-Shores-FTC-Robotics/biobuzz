package org.firstinspires.ftc.teamcode.logging;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.autokit.AutoDrive;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ColorSensorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FlowerStickSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretArc;
import org.firstinspires.ftc.teamcode.autokit.AutoKit;
import org.firstinspires.ftc.teamcode.autokit.AutoRegistry;
import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints;
import org.firstinspires.ftc.teamcode.localization.GardenFieldPoints;
import org.firstinspires.ftc.teamcode.opmodes.FlowerPicker;
import org.firstinspires.ftc.teamcode.opmodes.FlowerVolley;
import org.firstinspires.ftc.teamcode.opmodes.GardenGather;
import org.firstinspires.ftc.teamcode.opmodes.auto.AutoRegistration;
import org.firstinspires.ftc.teamcode.opmodes.auto.LaunchCards;
import org.firstinspires.ftc.teamcode.opmodes.auto.PathEndSettle;
import org.firstinspires.ftc.teamcode.opmodes.auto.AutoTrace;
import org.firstinspires.ftc.teamcode.util.FieldFrame;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.vision.HiveState;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Runs an Autonomous exported by the Auto Builder, unchanged, against {@link FieldSim}, and writes
 * what happens to a {@code .wpilog}: does this Auto tip the HIVE, from which spot, and when?
 *
 * <p>The Auto is the generated class itself, built with its own {@code build(kit, rotated)} and
 * run through autokit and Ivy's real {@link Scheduler}, exactly as {@code BuiltAuto} runs it on the
 * robot. Only what is underneath is simulated:
 * <ul>
 *   <li><b>Driving</b> ({@link SimDrive}): each path is Pedro's own {@code Path}, driven along its
 *       length with a trapezoidal speed profile, the same approximation {@code VisualizerPath}
 *       uses. The real follower carries speed through joins, so real timing differs a little.</li>
 *   <li><b>Commands and triggers</b> ({@code Bot.registry}): every name a generated Auto may use, backed
 *       by the simulation. The robot starts holding its 4 preloaded POLLEN (Competition Manual
 *       §10.3.4) and never holds more than 4 (G407). The intake runs whenever the robot has room,
 *       unless the Auto turns it off. A launch aims at the alliance's raised CELL from wherever the
 *       robot is (as if the robot aims); whether it goes in is up to the physics. {@code Tip} is
 *       true once the alliance's HIVE has started to tip since the wait began, as the robot's
 *       {@code HiveTracker} reports it, but from the simulation's truth rather than a camera.</li>
 *   <li><b>The opponents</b> ({@link #alsoRunOpponent}): up to two robots of the other alliance, each running an
 *       exported Auto turned half a turn as it would on blue, so a whole match is on the field: their pieces,
 *       their spills across the centre line, their traffic (mentor, 8 Oct 2026). The result reports both
 *       alliances' AUTO points; the log shows them as {@code /Odometry/OpponentA3d} and {@code OpponentB3d}.</li>
 *   <li><b>The other robot</b> ({@link #alsoRun}): an alliance's second robot can run its own Auto on
 *       the same field at the same time; the log shows it as {@code /Odometry/Partner3d} and both
 *       robots together as {@link FieldRobot#ALL_3D}. A partner that stands still
 *       ({@link #partner}) is logged the same way. Both are
 *       judged for LEAVE and AUTO PARK when AUTO ends (§10.5.4), and the run notes it if they ever
 *       overlap or one reaches into the other alliance's half (G402).</li>
 * </ul>
 * An Auto that needs a name not simulated here fails at the start and lists it, as the robot
 * would at INIT.
 *
 * <p>{@code AutoSimTest} runs every exported Auto for both alliances and writes
 * {@code TeamCode/build/sim-logs/auto-<name>-<alliance>.wpilog}.
 */
public final class AutoSim {

    static final double LOOP_S = 0.020;
    /**
     * Logged past the end of the Auto: the 8 s between AUTO and TELEOP (Competition Manual §10.1).
     * A TIP that completes in it still counts for AUTO (§10.5 B), so a shot launched just before
     * 30 s can still score its TIP.
     */
    static final double AFTER_S = 8.0;
    /** When after a TIP starts its spill is counted ({@link Result#tipSpills}): landed and scattered, not yet driven into. */
    static final double SPILL_LOOK_S = 3.0;
    /**
     * Disabled time on each side of the run, robots standing where they are, so AdvantageScope's
     * timeline has room to grab the start and the end. AUTO starts at {@code PRE_ROLL_S} in the log.
     * 1 s each (mentor, 4 Oct 2026; was 10 s and 7 s): enough to grab, without scrolling past idle robots.
     */
    static final double PRE_ROLL_S = 1.0;
    static final double POST_ROLL_S = 1.0;
    /** How often the {@code /Match/} clock is logged. */
    static final double CLOCK_STEP_S = 0.1;

    // Drivetrain profile, from the Belding match logs (7 Nov 2026, both robots, 70 Auto drives; the
    // table is in the PR that set these, and doc/robot-todo.md lists the timed run that would
    // check them). The default is a request's "@50" (SimRunTest): 50 in/s, 45 in/s² up and down. On
    // its own that is a fair fit for a drive that barely turns while it goes (39 to 98 in: within
    // about 0.3 s of the logs) but far too quick for one that turns all the way, so the wheels are
    // shared between driving and turning ({@link #TURN_SHARE_RAD_PER_S}).
    static final double MAX_SPEED_IN_PER_S = 50;
    static final double ACCEL_IN_PER_S2 = 45;
    /**
     * A mecanum drive's wheels do both jobs: driving at {@code v} while turning at {@code w} needs
     * {@code v / maxSpeed + w / TURN_SHARE_RAD_PER_S <= 1}, so a path whose heading changes by
     * {@code k} rad per inch is driven at most {@code maxSpeed / (1 + maxSpeed * k / TURN_SHARE)}.
     * Belding: the 90 in curves that turn 270° on the way (WALL_FLOWER_STAGING to the left launch
     * spots) were driven at 20 to 30 in/s the whole way, 3.6 to 4.6 s (drawn 2.9 s); a drive that
     * does not turn reached 55 to 63 in/s. 130°/s fits the 24 kinds of drive best (a median error
     * of 0.15 s on 19429, 0.26 s on 20245; 0.5 to 0.6 s with no sharing).
     */
    static final double TURN_SHARE_RAD_PER_S = Math.toRadians(130);

    /**
     * With the beam behind the gate: how long before a ball's counted shot that ball leaves the beam, s. The robots'
     * volleys that ended on the beam (7 to 9 Dec 2026 Auto logs) ended a median 0.20 s after their last counted shot
     * on 19429 ({@code gateClearEmptyS} 0.6: 0.41 s) and 0.72 s on 20245 (1.2: 0.49 s).
     */
    static final double GATE_BEAM_CLEAR_TO_SHOT_S = 0.45;

    /**
     * How near its end a path before a grab (a FLOWER pick, the super pick, a GARDEN gather) is handed over, inches.
     * The robot's grabs start where the path was drawn to end, still rolling: 20245's R-Solo-3TIP run of 9 Dec 2026
     * (00:04) began its WALL FLOWER pick 0.6 in from WALL_FLOWER_STAGING at 9 in/s, its super pick 0.6 in from
     * SCORING_FLOWER_STAGING and its gather 0.6 in from SOLO_GARDEN_WALL. {@link SimDrive#JOIN_IN} (4 in) started a
     * pick 4 in short and to one side, so it lined up where the robot was already square and pushed 14 in for 10.
     */
    static final double GRAB_HAND_OVER_IN = 1.0;

    // Mechanisms: not measured, like the rest of the simulated robot.
    /** How long after a TIP a drive-team member gets a NECTAR into the LOADING ZONE. */
    static final double HUMAN_DELAY_S = 2.0;
    /**
     * The rolled entry (doc/human-nectar.md, 9 Oct 2026): released this long after the TIP once no robot is on the
     * release half of the zone, this far off the wall give or take an inch, at this speed give or take 2 in/s, and
     * one in twenty goes wide (6 in further off the wall). The numbers are placeholders until a practice drill
     * measures them. BIOBUZZ_AUTO_HUMAN_ENTRY=roll turns it on; BIOBUZZ_AUTO_HUMAN_BANK=N holds the first entries
     * until N are owed (TU02's G426 note: a NECTAR need not be entered at once) and rolls them in one after another.
     */
    static boolean humanRolls = false;
    static int humanBank = 0;
    /**
     * Roll on cue (BIOBUZZ_AUTO_HUMAN_CUE=1): every owed NECTAR, bank or single, is held until one of the alliance's
     * robots sits at the catch spot, {@link #HUMAN_CUE_RADIUS_IN} around {@link #HUMAN_CATCH_SPOT_RED} (blue the
     * half turn) and nearly still, as a drive team would wait for its robot. With no catcher, nothing is entered.
     */
    static boolean humanCue = false;
    static final double[] HUMAN_CATCH_SPOT_RED = {10, 96};
    static final double HUMAN_CUE_RADIUS_IN = 4;
    static final double HUMAN_ROLL_DELAY_S = 1.0;
    static final double HUMAN_ROLL_OFF_WALL_IN = 5.0;
    static final double HUMAN_ROLL_SPEED_IN_PER_S = 12.0;
    static final double HUMAN_ROLL_MISS_CHANCE = 0.05;
    static final double HUMAN_ROLL_GAP_S = 0.6;
    /**
     * The aimed roll (BIOBUZZ_AUTO_HUMAN_ENTRY=aim; PR #424, 4 Nov 2026): a long roll from the LOADING ZONE to a robot
     * waiting at a team spot with its intake toward the zone, the swap pairs' RIGHT launch spots (78 to 105 in). Released
     * on the tile at {@link #humanAimFrom} (red; blue the half turn) once the owed NECTAR is due and no robot is within
     * {@link #HUMAN_AIM_CLEAR_IN} of the release, or no sooner than {@link #humanAimReleaseAtS} on the match clock if
     * set (the human times the release off the robot's drive, not its stop), aimed at the intake mouth of a robot on
     * {@link #humanAimSpot} ({@link RobotDesign#frameIn} / 2 ahead of the spot along its heading), at
     * {@link #humanAimSpeedInPerS}. Every number is a placeholder until the long-roll drill measures it (PR #424's
     * doc: the first five rolls decide whether the idea lives); the spread is the drill's target, ±2° (1 sigma).
     * BIOBUZZ_AUTO_HUMAN_AIM_SPOT (a spots.json name, or "x,y,heading°"), _AIM_FROM ("x,y"), _AIM_SPEED (in/s),
     * _AIM_SPREAD_DEG and _AIM_AT_S set them; BIOBUZZ_AUTO_HUMAN_BANK=N banks them as for the wall roll.
     */
    static boolean humanAims = false;
    /** The old RIGHT_LAUNCH_OFFSET team spot, retired 16 Nov 2026: where PR #424's long-roll study had the robot wait. */
    static final String OLD_RIGHT_LAUNCH_OFFSET = "41,20,68.7";
    static String humanAimSpot = OLD_RIGHT_LAUNCH_OFFSET;
    static double[] humanAimFrom = {5.5, 95};
    static double humanAimSpeedInPerS = 21;
    static double humanAimSpeedSpreadInPerS = 2;
    static double humanAimSpreadDeg = 2;
    static double humanAimReleaseAtS = Double.NaN;
    /**
     * The aimed roll, one setting per NECTAR (the first TIP's, the second's, ...; the last repeats), each
     * {@code spot | from | speed | facing | after}: where the robot waits ("x,y,heading°" or a team spot), where on the zone's
     * tile it is released ("x,y"), its speed (in/s), and "facing" when the human holds it until one of our robots
     * stands within {@link #HUMAN_AIM_AT_SPOT_IN} of that spot with its intake within {@link #HUMAN_AIM_FACING_DEG}
     * of the spot's heading, its light calling the roll if its Auto calls ({@code Bot.callingNectar}, 4 Dec 2026:
     * L-NoCross stands there for its preloads long before it calls), and then {@link #humanAimReactS} more ("light" in
     * its place: released {@link #humanAimReactS} after one of our robots' lights starts calling, wherever that robot is,
     * as the playbook's "roll as soon as the light starts" reads; not drilled; "counted" in its place: held until the
     * human player has counted the next TIP's fill into the raised CELL ({@link #HUMAN_COUNTED_PIECES} pieces lying in
     * it, or the HIVE already tipping), then {@link #humanAimReactS}, and until one of our robots is within
     * {@link #HUMAN_COUNTED_ROBOT_WITHIN_IN} of the release point, coming off the SCORING FLOWER toward the LOADING ZONE:
     * a NECTAR that reaches the robot then tells it the next TIP is made, and it is never rolled if the fill falls
     * short; "short" is the other way about: rolled as the robot comes off the SCORING FLOWER only if the fill fell short,
     * the NECTAR being the piece that finishes the TIP, and with the fill all in this NECTAR takes the next setting);
     * and, optionally, the least seconds after the TIP before it is released (1 s when left out).
     * {@code BIOBUZZ_AUTO_HUMAN_AIM_ROLLS="40.7,121.1,195|8,112|15|facing;RIGHT_AUTO_OFFSET|5.5,95|21"}.
     * Null: the one {@link #humanAimSpot} for every NECTAR, released as soon as it is owed. Placeholders all: no
     * drill has timed a human's release or measured a roll's speed and spread.
     */
    static String[] humanAimRolls;

    /** Each generated Auto's INIT menu, built once ({@link #menuOf}). */
    private static final java.util.Map<Class<?>, org.firstinspires.ftc.teamcode.autokit.AutoOption[]> MENUS =
            new java.util.concurrent.ConcurrentHashMap<>();

    static org.firstinspires.ftc.teamcode.autokit.AutoOption[] menuOf(Class<?> auto) {
        try {
            Class<?> opMode = Class.forName("org.firstinspires.ftc.teamcode.opmodes.auto." + auto.getSimpleName() + "OpMode");
            if (org.firstinspires.ftc.teamcode.opmodes.auto.BuiltAuto.class.isAssignableFrom(opMode)) {
                return ((org.firstinspires.ftc.teamcode.opmodes.auto.BuiltAuto) opMode.getDeclaredConstructor().newInstance()).menu();
            }
        } catch (ClassNotFoundException e) {
            // no OpMode: a stand-in or a draft, with the Endgame row
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(auto.getSimpleName() + "'s OpMode could not be built for its INIT menu", e);
        }
        try {
            return org.firstinspires.ftc.teamcode.autokit.AutoOption.withEndgame(
                    (org.firstinspires.ftc.teamcode.autokit.AutoOption[]) auto.getField("OPTIONS").get(null));
        } catch (ReflectiveOperationException e) {
            return new org.firstinspires.ftc.teamcode.autokit.AutoOption[0];
        }
    }
    /** A request's {@code "launchOneFeedS"}: a LaunchOne's feed time in the simulator, s; NaN leaves the robot's ({@code Bot.launchOneFeedS}). */
    static double launchOneFeedOverrideS = Double.NaN;
    static double humanAimReactS = 0.5;
    /**
     * A request's {@code "guard": false}: the Auto runs without the endgame guard, as a draft's test OpMode does
     * ({@code BuiltAuto.guarded()} false): every card runs, nothing parks for time and no volley is refused for the
     * park. A ball that leaves after 30 s still scores nothing in AUTO.
     */
    static boolean endgameGuard = true;
    static final double HUMAN_AIM_AT_SPOT_IN = 4, HUMAN_AIM_FACING_DEG = 12;
    /** How many aimed NECTAR each side's human has released, and since when the robot has faced the next one's roll. */
    private final int[] aimedEntries = new int[2];
    private final double[] aimFacingSince = {Double.NaN, Double.NaN};
    /** A "short" roll whose fill went all in: that NECTAR, and those after it, take the next setting. */
    private final int[] aimSkip = {0, 0};
    static final double HUMAN_AIM_CLEAR_IN = 12;
    /**
     * A "counted" roll ({@link #humanAimRolls}): the pieces the human player counts into the raised CELL before rolling
     * (a TIP's fill of POLLEN), and how near the release point our robot must be, which from (8, 98.3) is the robot
     * 2.5 in off SCORING_FLOWER_STAGING on its way down the lane. Placeholders: no drill has timed this roll.
     */
    static final int HUMAN_COUNTED_PIECES = 8;
    static final double HUMAN_COUNTED_ROBOT_WITHIN_IN = 42;
    /** A frame-fixed launcher launches once the robot faces the CELL this closely. */
    static double AIM_TOLERANCE_RAD = Math.toRadians(2);
    /** Fire only once the robot is still (under 1 in/s and 2 deg/s): "known positions, no disruption" (mentor, 6 Oct 2026). */
    static boolean fireOnlyWhenStill = false;
    /** BIOBUZZ_AUTO_TURRET_DEG_PER_S: every turret's slew (NaN: each design's own; 0: at once, as before 9 Oct 2026). */
    static double turretSlewOverrideRadPerS = Double.NaN;
    /** The side-of-field aim's hysteresis: the turret switches CELLs this far past the centre line (y 51 and 90.5 for red). */
    static final double TURRET_SWITCH_IN = 19.75;
    /** BIOBUZZ_AUTO_TURRET_TRAVEL_DEG: every turret's travel window (NaN: each design's own; 0: without limit). */
    static double turretTravelOverrideDeg = Double.NaN;
    /** Wound past this between fire steps, a turret with a travel window unwinds to the nearer reading of its bearing. */
    static final double TURRET_UNWIND_RAD = Math.toRadians(200);

    // The webcam CollectSeen drives by (the robot's PieceVisionSubsystem): it looks the way the
    // intake faces and sees loose pieces on the tiles. Placeholders, like the rest of the robot.
    static final double CAMERA_HALF_FOV_RAD = Math.toRadians(35);
    /**
     * How far to the side of the CELL a missing partner aims ({@link #misses}): wide of the CELL's
     * opening and of the HIVE frame from any spot a stand-in fires from.
     */
    static final double MISS_WIDE_IN = 30;

    /** Beyond this from the raised CELL the launcher holds fire: past ~56 in nothing scores (ShotMapTest). */
    static final double MAX_SHOT_RANGE_IN = 60;
    /** How far a corner may reach past a wall's face before it counts as driving into the wall. */
    static final double WALL_SLACK_IN = 0.5;
    static final double CAMERA_RANGE_IN = 60;
    /** A start pose's frame corner this near the perimeter counts as touching the wall. */
    static final double START_WALL_IN = 1.0;
    /**
     * How fast a robot pushes a {@link #pushable} one, as a share of the speed its path asks for: the extra load of a
     * powered-off robot on the tiles. A placeholder (4 Nov 2026) until the robot check in doc/robot-todo.md times a push.
     */
    static final double PUSH_SPEED_FRACTION = 0.5;
    /** Each step of {@link Bot#shove}: how far the pushed robot is moved at a time until the two no longer overlap. */
    static final double PUSH_STEP_IN = 0.05;

    /** CollectSeen stays off the walls this long before AUTO ends, so it never costs LEAVE. */
    static final double WALL_CLEAR_S = 1.5;

    /** How long a reversed intake takes to set down each piece it holds (a guess; time one). */
    static final double SET_DOWN_INTERVAL_S = 0.25;
    /**
     * How fast {@code Outtake} pushes a piece out of the intake's mouth, in/s relative to the robot (a guess:
     * film the reversed intake). With the placeholder rolling friction a POLLEN pushed out at 20 in/s rolls about
     * 5 in on normal tiles and under 2 in on 3x tiles. Not final: StagedPreloadsTest sweeps it.
     */
    static double placeholderOuttakeInPerS = 20;

    /** CollectSeen keeps within this far of where it started, so it does not wander off. */
    static final double COLLECT_RADIUS_IN = 36;
    /**
     * With nothing in view, CollectSeen turns this far to look before giving up (mentor review: a
     * full turn on the spot looked lost, and a webcam already sees 70 deg).
     */
    static final double LOOK_AROUND_RAD = Math.toRadians(90);

    /** What one robot did in a run. */
    static final class RobotResult {
        final String auto;
        int launched;
        /** When this robot's last piece left its launcher, AUTO seconds; NaN if it launched none. */
        double lastShotAt = Double.NaN;
        /** Pieces it launched at a CELL that was not up as they left: preloads wasted on a down CELL. */
        int launchedAtDownCell;
        /** Its Auto has a partner wait (a match-clock {@code AutoOption}), which the partner's last shot sets. */
        boolean hasPartnerWait;
        boolean finished;
        double finishedAt = Double.NaN;
        final List<String> decisions = new ArrayList<>();
        /** The decisions again, each with the time it happened, for reading where the time goes. */
        final List<String> timeline = new ArrayList<>();
        final List<double[]> poses = new ArrayList<>();
        /** Pieces at this robot's intake that were not taken, by why (FieldSim "miss: ..." events, one per piece per 0.3 s). */
        final java.util.Map<String, Integer> misses = new java.util.TreeMap<>();
        /** LEAVE (Competition Manual §10.5.4): not touching the perimeter wall when AUTO ends. */
        boolean leave;
        /** AUTO PARK (§10.5.4): at least partly in the alliance's LOADING ZONE when AUTO ends. */
        boolean park;
        /**
         * When the robot first reached into the other alliance's half, which G402 calls risky in
         * AUTO; NaN if it never did.
         */
        double crossedAt = Double.NaN;
        /**
         * Why its start is not legal, or null: a robot starts touching the perimeter wall, on its own
         * alliance's half (mentor, 3 Oct 2026).
         */
        String illegalStart;
        /** It ran with its camera down ({@link AutoSim#cameraDown}): no HIVE trigger ever fired for it. */
        boolean cameraDown;
        /** When the robot first ran into the HIVE frame's feet, which a real one cannot; NaN if never. */
        double hitHiveAt = Double.NaN;
        /**
         * When the robot first drove a lane against the loop ({@link AutoSim#loop}), and which lane; NaN and null
         * if it never did, or no loop was asked for.
         */
        double againstLoopAt = Double.NaN;
        String againstLoopLane;
        /** When the robot's body first overlapped a FLOWER holder, which a real one cannot; NaN if never. */
        double hitFlowerAt = Double.NaN;
        /** When the robot's outline first reached through a field wall by more than {@link #WALL_SLACK_IN}; NaN if never. */
        double hitWallAt = Double.NaN;
        /** A {@link #pushable} robot: how far it was pushed in all, in, and when the push started and last moved it; NaN if never. */
        double pushedIn;
        double pushStartedAt = Double.NaN;
        double pushEndedAt = Double.NaN;
        /** A robot that pushed one: the seconds it spent pushing, slowed to {@link #PUSH_SPEED_FRACTION}. */
        double pushingS;

        /** The alliance this robot played for: ours, or the opponents' ({@link #alsoRunOpponent}). */
        Alliance alliance;

        RobotResult(String auto) {
            this.auto = auto;
        }

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "%s%s launched %d, %s, LEAVE %s, PARK %s%s", auto, cameraDown ? " (camera down)" : "", launched,
                    finished ? String.format(Locale.ROOT, "finished at %.1f s", finishedAt) : "still running at 30 s",
                    leave ? "yes" : "no", park ? "yes" : "no", (illegalStart == null ? "" : ", ILLEGAL START: " + illegalStart)
                            + (Double.isNaN(crossedAt) ? ""
                            : String.format(Locale.ROOT, ", CROSSES THE CENTRE LINE at %.1f s", crossedAt))
                            + (Double.isNaN(hitHiveAt) ? ""
                            : String.format(Locale.ROOT, ", DRIVES INTO THE HIVE FRAME at %.1f s", hitHiveAt))
                            + (Double.isNaN(hitFlowerAt) ? ""
                            : String.format(Locale.ROOT, ", DRIVES INTO A FLOWER at %.1f s", hitFlowerAt))
                            + (Double.isNaN(hitWallAt) ? ""
                            : String.format(Locale.ROOT, ", DRIVES INTO A WALL at %.1f s", hitWallAt))
                            + (Double.isNaN(pushStartedAt) ? ""
                            : String.format(Locale.ROOT, ", pushed %.1f in from %.1f to %.1f s", pushedIn, pushStartedAt, pushEndedAt))
                            + (pushingS <= 0 ? "" : String.format(Locale.ROOT, ", pushing for %.1f s", pushingS)));
        }
    }

    /** What one run did, for a test or a person to read. */
    static final class Result {
        final String auto;
        final Alliance alliance;
        int launched;
        int scored;
        /** When each TIP completed, including in the transition after AUTO, where they still count. */
        final List<Double> tipsAt = new ArrayList<>();
        /** The other alliance's TIPs, when opponents run ({@link #alsoRunOpponent}); empty otherwise. */
        final List<Double> theirTipsAt = new ArrayList<>();
        /** Whether opponents ran: then {@link #theirAutoPoints()} means something. */
        boolean opponents;
        /** Each robot's own account, in the order they were added. */
        final List<RobotResult> robots = new ArrayList<>();
        /** When two robots first overlapped, which real robots cannot; NaN if they never did. */
        double robotsCollidedAt = Double.NaN;
        /** When robots of the two alliances first overlapped (opponents ran); NaN if they never did. */
        double alliancesCollidedAt = Double.NaN;
        /** Spilled pieces a robot touched before they reached the tiles: G409 fouls. */
        int g409;
        /**
         * Each of our CELL's TIPs, in order: {pieces it spilled, those lying on the other alliance's half
         * {@link #SPILL_LOOK_S} after it started} (for the spill shapes: a right hook's arm is there to keep
         * them on ours). A TIP whose 3 s ran past the end of the log is not listed.
         */
        final List<int[]> tipSpills = new ArrayList<>();
        /**
         * When TELEOP starts: loose pieces on the tiles on the alliance's own half (what a hook keeps there for
         * TELEOP), not counting pieces in a CELL or held.
         */
        int ourHalfLoose;
        /**
         * Each of our CELL's TIPs, in order (whoever caused it): {when it started (s, AUTO time), the pieces in the
         * CELL then, how many of those our robot (the first Auto) picked up after it started, how many the other
         * robot did, seconds from the start to our robot's 4th (NaN if it never had 4)}. "Keep 4": the plan is to
         * pick up 4 of each spill and fire them at the other CELL.
         */
        final List<double[]> tipKeeps = new ArrayList<>();
        /**
         * When TELEOP starts: how far the pieces already in the alliance's raised CELL go toward the
         * next TIP (1 = enough), and how many pieces the alliance's robots hold. AUTO scores only
         * TIPs, LEAVE and PARK, so this is what an Auto's spare seconds can still buy.
         */
        double cellLoad;
        int held;
        // The first robot's, kept here for runs with only one.
        boolean finished;
        double finishedAt = Double.NaN;
        final List<String> decisions;
        final List<String> timeline;
        final List<double[]> poses;

        Result(String auto, Alliance alliance, List<String> autos) {
            this.auto = auto;
            this.alliance = alliance;
            for (String a : autos) robots.add(new RobotResult(a));
            decisions = robots.get(0).decisions;
            timeline = robots.get(0).timeline;
            poses = robots.get(0).poses;
        }

        /** TIPs that count for AUTO: complete before TELEOP starts (§10.5 B). */
        int autoTips() {
            int n = 0;
            for (double t : tipsAt) if (t < AutoKit.AUTO_LENGTH_S + AFTER_S) n++;
            return n;
        }

        /** The head start TELEOP gets, in words. */
        String headStart() {
            return String.format(Locale.ROOT, "TELEOP starts with the raised CELL %.0f%% loaded and %d held", 100 * cellLoad, held);
        }

        /** AUTO points from TIPs, LEAVE and PARK (Table 10-2); CELL and GARDEN points count later. */
        int autoPoints() {
            int points = 20 * autoTips();
            for (RobotResult r : robots) if (r.alliance == alliance) points += (r.leave ? 3 : 0) + (r.park ? 5 : 0);
            return points;
        }

        /** The other alliance's AUTO points, the same way, when opponents ran; 0 otherwise. */
        int theirAutoPoints() {
            int points = 0;
            for (double t : theirTipsAt) if (t < AutoKit.AUTO_LENGTH_S + AFTER_S) points += 20;
            for (RobotResult r : robots) if (r.alliance != alliance) points += (r.leave ? 3 : 0) + (r.park ? 5 : 0);
            return points;
        }

        @Override
        public String toString() {
            StringBuilder tips = new StringBuilder();
            for (double t : tipsAt) tips.append(String.format(Locale.ROOT, " %.1f s", t));
            String head = String.format(Locale.ROOT, "%s %s: launched %d, scored %d, HIVE tipped at%s", auto,
                    alliance, launched, scored, tipsAt.isEmpty() ? " (never)" : tips.toString());
            if (robots.size() == 1) {
                RobotResult r = robots.get(0);
                return head + String.format(Locale.ROOT, "; %s; LEAVE %s, PARK %s; %s",
                        finished ? String.format(Locale.ROOT, "finished at %.1f s", finishedAt) : "still running at 30 s",
                        r.leave ? "yes" : "no", r.park ? "yes" : "no", headStart())
                        + (g409 > 0 ? "; G409: " + g409 + " spilled pieces touched before the tiles" : "");
            }
            StringBuilder out = new StringBuilder(head);
            for (RobotResult r : robots) out.append("; ").append(r);
            out.append(String.format(Locale.ROOT, "; %d AUTO points; %s", autoPoints(), headStart()));
            if (opponents) {
                StringBuilder theirs = new StringBuilder();
                for (double t : theirTipsAt) theirs.append(String.format(Locale.ROOT, " %.1f s", t));
                out.append(String.format(Locale.ROOT, "; %s: %d AUTO points, HIVE tipped at%s", opponent(alliance),
                        theirAutoPoints(), theirTipsAt.isEmpty() ? " (never)" : theirs.toString()));
            }
            if (!Double.isNaN(robotsCollidedAt)) {
                out.append(String.format(Locale.ROOT, "; ROBOTS COLLIDE at %.1f s", robotsCollidedAt));
            }
            if (g409 > 0) out.append("; G409: ").append(g409).append(" spilled pieces touched before the tiles");
            return out.toString();
        }
    }

    private final Alliance alliance;
    private final long seed;
    private final List<Bot> bots = new ArrayList<>();
    /** The robot {@link #speed} and {@link #design} configure: the last one added. */
    private Bot configuring;

    private FieldSim sim;

    /** The field as the last run left it, or as it is now during one: for working out a plan. */
    FieldSim field() {
        return sim;
    }

    /** Extra Metadata-tab entries for the log, such as the commit and .pp the Auto came from. */
    private final java.util.Map<String, String> metadata = new java.util.LinkedHashMap<>();

    /** Adds {@code name}: {@code value} to the log's Metadata tab, to say what this run simulated. */
    AutoSim metadata(String name, String value) {
        metadata.put(name, value);
        return this;
    }

    /** Called once a loop with the field and the time: for working out where pieces go. */
    java.util.function.BiConsumer<FieldSim, Double> observer;
    private double[] partnerPose;
    private double[][] partnerSpots;
    /** On by default: the team's reading of G426/G427 (lab, 10 Oct 2026) is that the human player enters NECTAR during AUTO. */
    private boolean humanNectar = true;
    private final List<Double> nectarDueAt = new ArrayList<>();
    private final List<Double> theirNectarDueAt = new ArrayList<>();
    /** Whether the first bank has gone in: ours, theirs. */
    private final boolean[] bankEntered = new boolean[2];
    private double now;
    private List<double[]> lastArc;
    private int lane;

    /**
     * A card's typical time as the endgame guard plans with it: master's ({@code AutoRegistration}), unless a what-if
     * says the mechanism is faster ({@code BIOBUZZ_SIM_TYPICAL_LAUNCH_ALL}, {@code _PICK_FLOWER}, {@code _GARDEN_GATHER},
     * seconds). A robot whose volley took 1.5 s would have 1.5 in master's constant, so a study that speeds a
     * mechanism up sets its typical time to match, or the guard parks for a volley that would have fitted.
     */
    static double typical(String card, double masters) {
        String v = System.getenv("BIOBUZZ_SIM_TYPICAL_" + card);
        return v == null ? masters : Double.parseDouble(v);
    }

    /**
     * The least a GardenGather takes, seconds: 0, the routine's own drive in, dwell and back out, as master runs them
     * from an Auto ({@code GardenGather.dwellMs} and {@code handOverBackIn} with {@code inAuto}). Until 4 Dec 2026 it
     * stood out master's typical time ({@link AutoRegistration#GARDEN_GATHER_TYPICAL_S}, 3.0 s), a placeholder until an
     * Auto's gather was timed: 19429's R-RightUnderHive gathers then took 1.64 to 1.95 s (logs/2026-12-04-19429-RC,
     * 00:15, 00:26, 00:30; dwell 0.86 s, handed over 1 in out of the corner), and the 3.0 s floor made a GARDEN leg
     * about 2 s slower here than on the robot. The guard still plans with the typical time.
     * {@code BIOBUZZ_SIM_GARDEN_S} sets a floor for a what-if.
     */
    static double gardenGatherMinS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_GARDEN_S", "0"));

    /** How far a SweepRow creeps at most, inches: a row of 4 POLLEN is 11.2 in long, and it starts a few inches short. */
    static final double SWEEP_ROW_REACH_IN = 18;
    /**
     * A SweepRow's creep, in/s. A placeholder: 6 is three quarters of a POLLEN's width (2.8 in) every {@link RobotDesign#intakeIntervalS}
     * (0.35 s, itself a placeholder), so each piece of a touching row is taken as the intake reaches
     * it. {@code BIOBUZZ_SIM_SWEEP_SPEED} sets it. Nobody has timed the robot over a loose row; its GARDEN gathers in
     * practice took 0 to 2 of 4 (issue #508).
     */
    static double sweepRowSpeedInPerS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_SWEEP_SPEED", "6"));

    /**
     * PickNectar's numbers ({@link Bot#pickNectar}). All placeholders: no robot has run the card. How long it looks
     * for a NECTAR before it gives up ({@code BIOBUZZ_SIM_NECTAR_GIVE_UP_S}); how far from where it was called it will
     * drive for one; the drive-in push's top speed, in/s ({@code BIOBUZZ_SIM_NECTAR_SPEED}; the FLOWER push's order of
     * speed, so a loose ball is not knocked away); and how long it stays on a piece it reached but has not taken.
     */
    static double pickNectarGiveUpS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_NECTAR_GIVE_UP_S", "1.0"));
    static double pickNectarReachIn = 30;
    static double pickNectarSpeedInPerS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_NECTAR_SPEED", "30"));
    static double pickNectarDwellS = 0.4;
    /** The longest PickNectar stands waiting for a NECTAR it sees rolling toward it, s ({@code BIOBUZZ_SIM_NECTAR_WAIT_S}). */
    static double pickNectarWaitS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_NECTAR_WAIT_S", "2.5"));
    /** A NECTAR this far outside the LOADING ZONE's tape is still the one dropped there (it rolled), in. */
    static double pickNectarNearZoneIn = 12;
    /** The longest the drive-in runs after a NECTAR that keeps rolling away, s. */
    static double pickNectarChaseS = Double.parseDouble(System.getenv().getOrDefault("BIOBUZZ_SIM_NECTAR_CHASE_S", "1.5"));
    /** How near the LOADING ZONE's edge a robot's frame may be while the human enters a NECTAR (G427.C), in. */
    static final double HUMAN_ZONE_CLEAR_IN = 2;

    /** One robot running {@code autoClass} for {@code alliance}. */
    AutoSim(Class<?> autoClass, Alliance alliance, long seed) {
        this.alliance = alliance;
        this.seed = seed;
        alsoRun(autoClass);
    }

    /**
     * Adds the alliance's other robot, running its own exported Auto on the same field at the same
     * time. {@link #speed} and {@link #design} after this call set up that robot.
     */
    AutoSim alsoRun(Class<?> autoClass) {
        return add(autoClass, alliance);
    }

    /**
     * Adds a robot of the other alliance, running its own exported Auto (drawn for RED, it runs turned half a turn,
     * as it would on blue): a whole match, four robots, with the other alliance's pieces, spills and traffic
     * (mentor, 8 Oct 2026). Up to two. {@link #speed} and {@link #design} after this call set up that robot.
     */
    AutoSim alsoRunOpponent(Class<?> autoClass) {
        return add(autoClass, opponent(alliance));
    }

    private AutoSim add(Class<?> autoClass, Alliance of) {
        int same = 0;
        for (Bot b : bots) if (b.alliance == of) same++;
        if (same == 2) throw new IllegalStateException("an alliance has two robots");
        configuring = new Bot(autoClass, bots.size(), of);
        bots.add(configuring);
        return this;
    }

    /**
     * This robot sets its 4 preloaded POLLEN on the tiles at {@code spots} (RED-drawn), touching its
     * front, instead of carrying them (G304, §10.3.4): a partner leaving them for us to collect.
     */
    AutoSim stagesPreloads(double[][] spots) {
        configuring.stagedPreloads = spots;
        return this;
    }

    /** Sets the drivetrain's top speed and acceleration, in/s and in/s²; it brakes as hard as it accelerates. */
    AutoSim speed(double maxInPerS, double accelInPerS2) {
        return speed(maxInPerS, accelInPerS2, accelInPerS2);
    }

    /**
     * As {@link #speed(double, double)}, braking at {@code decelInPerS2}: the 25 Oct 2026 logs of 20245 (light
     * chassis) show about 63 to 71 in/s² from rest and 48 to 76 in/s² braking at a 77 in/s peak (doc/real-vs-sim-25-oct.md).
     */
    AutoSim speed(double maxInPerS, double accelInPerS2, double decelInPerS2) {
        configuring.drive.maxSpeed = maxInPerS;
        configuring.drive.accel = accelInPerS2;
        configuring.drive.decel = decelInPerS2;
        return this;
    }

    /**
     * Limits this robot's CollectSeen to pieces with x between the two (Pedro inches, drawn for RED
     * like the Auto): how two robots that cannot talk to each other share a spill, by agreeing
     * beforehand who takes which side.
     */
    AutoSim collectZone(double minX, double maxX) {
        configuring.zone = new double[] {minX, maxX};
        return this;
    }

    /**
     * This robot runs with its camera down, as Smart Auto's BACKUP plan does (doc/smart-auto.md: the camera broken
     * or disabled): the HIVE's state is invisible to it, so {@code Tip}, {@code HiveTipped}, {@code LeftCellUp} and
     * {@code RightCellUp} never fire and every wait on them runs to its time limit, and {@code CameraBlind} is true.
     * What the robot feels still works: {@code Empty}, {@code IntakeFull}, {@code LauncherReady}. The start check
     * stays: it is the referee's rule (G304), not the robot's camera. The HIVE still tips when the shots land; the
     * robot just cannot see it, so its TIP count in the result is what the field did, not what it knew.
     */
    AutoSim cameraDown() {
        configuring.cameraDown = true;
        return this;
    }

    /**
     * This robot's Auto starts {@code seconds} after PLAY (a partner that waits on its start, or whose driver
     * presses PLAY late); 0, the default, starts it with the match. The endgame guard still counts from PLAY.
     */
    AutoSim startDelay(double seconds) {
        configuring.startDelayS = Math.max(0, seconds);
        return this;
    }

    /**
     * Seconds between this robot's launch volleys, instead of its design's {@link RobotDesign#shotIntervalS}
     * (a partner that fires slower or faster than we do); NaN for the design's. A 4-piece preload launch takes
     * the spin-up ({@link RobotDesign#spinUpS}) and then three of these.
     */
    AutoSim launchSeconds(double perVolleyS) {
        configuring.launchS = perVolleyS;
        return this;
    }

    /**
     * Seconds this robot stands at a FLOWER with its intake on in PickFlower, full or not, instead of the
     * robot's {@code FlowerPicker.atFlowerCapMs()} (which ends early once it is full); NaN for the robot's. Its drives
     * to and from the FLOWER are at its {@link #speed}.
     */
    AutoSim pickSeconds(double atFlowerS) {
        configuring.pickS = atFlowerS;
        return this;
    }

    /**
     * Every launch of this robot goes wide ({@code "fails": "misses"} in a simulate request): it aims
     * {@link #MISS_WIDE_IN} to the side of the CELL, so nothing it fires lands in one and it causes no
     * TIP, and it otherwise runs its Auto as before, parking on schedule.
     */
    AutoSim misses() {
        configuring.missesWide = true;
        return this;
    }

    /**
     * This robot's first launch volley goes wide, as {@link #misses} sends every one ({@code "fails": "misses preloads"}
     * in a simulate request, for us or for a partner entry): its preloads cause no TIP, and everything it fires
     * afterwards is aimed as usual. For forcing a paired Auto onto its fallback rows.
     */
    AutoSim missesPreloads() {
        return missesVolley(1);
    }

    /**
     * This robot's {@code n}th launch volley (1: its preloads) goes wide, everything else aimed as usual
     * ({@code "misses volley 2"} in a simulate request, for us or for a partner entry): a designed failure case.
     */
    AutoSim missesVolley(int n) {
        if (n < 1) throw new IllegalArgumentException("volleys are counted from 1: " + n);
        configuring.missesVolley = n;
        return this;
    }

    /**
     * The drive team's INIT picks for this robot, by option name, as {@code InitOptions} hands them to the generated
     * Auto: a choice by its name ({@code "Pickup": "GARDEN"}) or a match-clock time in seconds. An option the Auto
     * does not have is ignored.
     */
    AutoSim picks(java.util.Map<String, Object> picks) {
        configuring.picks = picks;
        return this;
    }

    /**
     * Checks every robot of our alliance against a one-way loop ({@code "loop": "clockwise"} in a simulate request):
     * beside the HIVE ({@link #LOOP_FROM_CENTRE_IN} either side of the field's centre line), the lane under the HIVE
     * ({@link #LOOP_LANE_SPLIT_X_IN} and beyond, as drawn for RED) is driven only from the left end to the right, and
     * the outside lane only from the right end to the left. A robot that goes more than {@link #LOOP_SLACK_IN} the
     * other way in a lane is reported ({@link RobotResult#againstLoopAt}); nothing is stopped.
     */
    AutoSim loop(String name) {
        if (name != null && !"clockwise".equals(name)) throw new IllegalArgumentException("the only loop is \"clockwise\": " + name);
        loopCheck = name != null;
        return this;
    }

    /**
     * The seconds the endgame guard plans a volley at: master's {@code AutoRegistration.LAUNCH_ALL_TYPICAL_S}, or a
     * what-if ({@code BIOBUZZ_SIM_VOLLEY_PLANNED_S}) for asking what a shorter volley would let an Auto go for.
     */
    static final double VOLLEY_PLANNED_S = System.getenv("BIOBUZZ_SIM_VOLLEY_PLANNED_S") == null
            ? AutoRegistration.LAUNCH_ALL_TYPICAL_S : Double.parseDouble(System.getenv("BIOBUZZ_SIM_VOLLEY_PLANNED_S"));

    private boolean loopCheck;
    /** The loop's lanes run this far either side of the field's centre line, where the HIVE stands between them. */
    static final double LOOP_FROM_CENTRE_IN = 21.0;
    /** Drawn for RED: a robot centre at this x or beyond is in the lane under the HIVE, nearer the wall in the outside lane. */
    static final double LOOP_LANE_SPLIT_X_IN = 45.0;
    /** Inches a robot may back up in a lane (a path's settle, a turn about a corner) before it counts as against the loop. */
    static final double LOOP_SLACK_IN = 3.0;

    /**
     * The match second this robot's partner wait (its Auto's one match-clock {@code AutoOption}) ends at, as
     * the driver sets it on the D-pad in INIT ({@code InitOptions}): {@code AutoRegistration.partnerWaitUntilS}
     * of the partner's last shot. NaN, the default, leaves the wait as drawn.
     */
    AutoSim partnerWaitUntil(double matchSeconds) {
        configuring.partnerWaitUntilS = matchSeconds;
        return this;
    }

    /**
     * This robot can be pushed (a partner with no Auto, or one that cannot move; {@code "pushable": true} in a simulate
     * request's partner entry). While it is not driving a path, a robot of its alliance that drives into it moves it
     * along with itself instead of overlapping it, and is slowed to {@link #PUSH_SPEED_FRACTION} of its path's speed
     * while they touch. Only translation: the pushed robot keeps its heading (a real one turns when pushed off centre),
     * it slides with no friction of its own beyond that slowdown, and a wall stops it (pinned there, the two overlap
     * and the run reports a collision). Off by default: an overlap is a collision, as it always was. Since it is judged
     * for LEAVE and AUTO PARK where it ends up, a push off the wall and into the LOADING ZONE scores both. LEAVE is
     * ruled: Q&A Q28 (19 Oct 2026), "regardless of how it gets there (so long as no rules are violated)". PARK for a
     * pushed robot is not asked yet; the same reasoning reads the same way.
     */
    AutoSim pushable() {
        configuring.pushable = true;
        return this;
    }

    /** Simulates this robot instead of {@link RobotDesign#standard}. */
    AutoSim design(RobotDesign robot) {
        configuring.design = robot.checked();
        configuring.drive.maxTurn = robot.maxTurnRadPerS;
        return this;
    }

    /**
     * Adds a partner that stands still at {@code pose} (Pedro {x, y, heading}, drawn for RED like
     * the Auto, rotated for BLUE), with its 4 preloaded POLLEN on the tiles at {@code spots}.
     */
    AutoSim partner(double[] pose, double[][] spots) {
        partnerPose = pose;
        partnerSpots = spots;
        return this;
    }

    /**
     * Whether the drive team enters one NECTAR into the LOADING ZONE {@link #HUMAN_DELAY_S} after each
     * TIP of their HIVE, as G426 allows during AUTO (team decision, 10 Oct 2026). On by default; a study
     * turns it off to see what the entry is worth. The mid-zone drop 2 s after the TIP is a placeholder
     * for the drive team's technique (a roll along the wall into a waiting intake, doc/human-nectar.md)
     * until their drill gives real timings.
     */
    AutoSim humanNectar(boolean on) {
        humanNectar = on;
        return this;
    }

    /** One loop's human-player entries for an alliance: {@code due} holds when each owed NECTAR may go in. */
    private void humanEntries(Alliance a, List<Double> due, int side, Result result) {
        if (due.isEmpty() || now < due.get(0)) return;
        if (humanBank > 1 && !bankEntered[side] && due.size() < humanBank) return;  // the human waits for the bank
        if (humanAims) {
            aimedEntry(a, due, side, result);
            return;
        }
        if (!humanRolls) {
            if (robotInZone(a)) return;  // G427.C: its first touch is the tile, never a robot; the human waits
            due.remove(0);
            sim.enterNectar(a);
            bankEntered[side] = true;
            return;
        }
        if (humanCue && !catcherReady(a)) return;  // the human waits for the robot
        if (!releasePathClear(a)) return;  // the delay stretches while a robot is on the release half
        due.remove(0);
        bankEntered[side] = true;
        boolean wide = sim.random.nextDouble() < HUMAN_ROLL_MISS_CHANCE;
        double off = Math.max(2.5, HUMAN_ROLL_OFF_WALL_IN + sim.random.nextGaussian() + (wide ? 6 : 0));
        double speed = Math.max(6, HUMAN_ROLL_SPEED_IN_PER_S + 2 * sim.random.nextGaussian());
        if (sim.enterNectarRolled(a, off, speed)) {
            String text = String.format(Locale.ROOT, "human: NECTAR rolled along the wall, %.1f in off it at %.0f in/s%s",
                    off, speed, wide ? " (wide)" : "");
            for (Bot b : bots) if (b.alliance == a) result.robots.get(b.index).timeline.add(String.format(Locale.ROOT, "%5.2f %s", now, text));
        }
        // The next of a bank follows after a gap.
        if (!due.isEmpty()) due.set(0, Math.max(due.get(0), now + HUMAN_ROLL_GAP_S));
    }

    /**
     * One loop's goal for a turret that keeps to the firing arc ({@link RobotDesign#firingArc}), as the robot's
     * TurretSubsystem steers it: {@code targetRad} is the aim, rad left of forward, {@code yawRad} where the turret
     * points, {@code lastEdgeDeg} the edge it held the loop before (NaN: none). Returns {goal, rad, reached from
     * {@code yawRad} without crossing the robot's back; the edge now held, degrees, or NaN}.
     */
    static double[] arcTurretGoal(double targetRad, double yawRad, double lastEdgeDeg) {
        double targetDeg = Math.toDegrees(targetRad);
        double held = TurretArc.hold(targetDeg, lastEdgeDeg, 0);
        double edge = TurretArc.contains(targetDeg, 0) ? Double.NaN : held;
        return new double[] {yawRad + Math.toRadians(TurretArc.errorDeg(held, Math.toDegrees(yawRad), 0)), edge};
    }

    /** {@link #humanAims}: one owed NECTAR rolled from the zone at the intake of a robot on {@link #humanAimSpot}. */
    private void aimedEntry(Alliance a, List<Double> due, int side, Result result) {
        if (!Double.isNaN(humanAimReleaseAtS) && now < humanAimReleaseAtS) return;
        String spotName = humanAimSpot;
        double[] fromRed = humanAimFrom;
        double rollSpeed = humanAimSpeedInPerS;
        boolean whenFacing = false;
        if (humanAimRolls != null && humanAimRolls.length > 0) {
            String[] roll = humanAimRolls[Math.min(aimedEntries[side] + aimSkip[side], humanAimRolls.length - 1)].split("\\|");
            spotName = roll[0].trim();
            if (roll.length > 1) fromRed = new double[] {Double.parseDouble(roll[1].split(",")[0].trim()), Double.parseDouble(roll[1].split(",")[1].trim())};
            if (roll.length > 2) rollSpeed = Double.parseDouble(roll[2].trim());
            whenFacing = roll.length > 3 && "facing".equals(roll[3].trim());
            // "light": released on the light alone, wherever the calling robot is (the playbook's "as soon as the
            // light starts"), so a robot that calls on its way to the spot has the NECTAR rolling while it drives.
            if (roll.length > 3 && "light".equals(roll[3].trim())) {
                boolean calling = false;
                for (Bot b : bots) calling |= b.alliance == a && b.callingNectar;
                if (!calling) {
                    aimFacingSince[side] = Double.NaN;
                    return;
                }
                if (Double.isNaN(aimFacingSince[side])) aimFacingSince[side] = now;
                if (now - aimFacingSince[side] < humanAimReactS) return;
            }
            // "counted": held until the human player has counted the next TIP's fill into the raised CELL, and our
            // robot has come off the SCORING FLOWER toward the LOADING ZONE. Never rolled if the fill falls short.
            if (roll.length > 3 && "counted".equals(roll[3].trim())) {
                FieldSim.Rocker hive = sim.rocker(a);
                int inCell = 0;
                for (FieldSim.Piece held : sim.pieces) {
                    if (held.where == FieldSim.Where.FIELD && held.cell != null && held.cell.alliance() == hive.alliance) inCell++;
                }
                boolean counted = hive.tipsStarted > aimedEntries[side] + 1
                        || (hive.state() != HiveState.TRANSITION && inCell >= HUMAN_COUNTED_PIECES);
                if (!counted) {
                    aimFacingSince[side] = Double.NaN;  // a ball that bounced out again: not counted
                    return;
                }
                if (Double.isNaN(aimFacingSince[side])) aimFacingSince[side] = now;
                double[] release = forAlliance(fromRed, a == Alliance.RED);
                boolean near = false;
                for (Bot b : bots) {
                    double[] pose = pedro(b.drive.pose);
                    near |= b.alliance == a && Math.hypot(pose[0] - release[0], pose[1] - release[1]) < HUMAN_COUNTED_ROBOT_WITHIN_IN;
                }
                if (!near || now - aimFacingSince[side] < humanAimReactS) return;
            }
            // A fifth field: released no sooner than this long after the TIP (a slow human: the NECTAR comes late).
            if (roll.length > 4 && !roll[4].trim().isEmpty()
                    && now < due.get(0) - HUMAN_ROLL_DELAY_S + Double.parseDouble(roll[4].trim())) return;
            // "short": the human player counts the next TIP's fill and rolls this way only if it fell short (a shot
            // missed), as our robot comes off the SCORING FLOWER: the NECTAR is the piece that finishes the TIP. Fill
            // all in: this NECTAR goes the next setting's way instead.
            if (roll.length > 3 && "short".equals(roll[3].trim())) {
                double[] release = forAlliance(fromRed, a == Alliance.RED);
                boolean near = false;
                for (Bot b : bots) {
                    double[] pose = pedro(b.drive.pose);
                    near |= b.alliance == a && Math.hypot(pose[0] - release[0], pose[1] - release[1]) < HUMAN_COUNTED_ROBOT_WITHIN_IN;
                }
                if (!near) return;
                FieldSim.Rocker hive = sim.rocker(a);
                int inCell = 0;
                for (FieldSim.Piece held : sim.pieces) {
                    if (held.where == FieldSim.Where.FIELD && held.cell != null && held.cell.alliance() == hive.alliance) inCell++;
                }
                boolean filled = hive.tipsStarted > aimedEntries[side] + 1 || hive.state() == HiveState.TRANSITION
                        || inCell >= HUMAN_COUNTED_PIECES;
                if (filled) {
                    aimSkip[side] = 1;
                    return;
                }
            }
        }
        if (whenFacing) {
            double[] want = forAlliance(aimSpot(spotName), a == Alliance.RED);
            boolean facing = false;
            for (Bot b : bots) {
                if (b.alliance != a) continue;
                double[] pose = pedro(b.drive.pose);
                double intake = pose[2] + (b.design.intakeAtBack ? Math.PI : 0);
                facing |= Math.hypot(pose[0] - want[0], pose[1] - want[1]) <= HUMAN_AIM_AT_SPOT_IN
                        && Math.abs(Math.toDegrees(AdvantageScopeFrame.wrap(intake - want[2]))) <= HUMAN_AIM_FACING_DEG
                        && (!b.callsNectar || b.callingNectar);
            }
            if (!facing) {
                aimFacingSince[side] = Double.NaN;
                return;
            }
            if (Double.isNaN(aimFacingSince[side])) aimFacingSince[side] = now;
            if (now - aimFacingSince[side] < humanAimReactS) return;
        }
        double[] from = forAlliance(fromRed, a == Alliance.RED);
        for (Bot b : bots) {
            double[] pose = pedro(b.drive.pose);
            if (Math.hypot(pose[0] - from[0], pose[1] - from[1]) < HUMAN_AIM_CLEAR_IN) return;  // the human waits
        }
        double[] spot = forAlliance(aimSpot(spotName), a == Alliance.RED);
        double reach = RobotDesign.REAL_FRAME_IN / 2;
        for (Bot b : bots) {
            if (b.alliance == a) {
                reach = b.design.frameIn / 2;
                break;
            }
        }
        double tx = spot[0] + (Double.isNaN(spot[2]) ? 0 : reach * Math.cos(spot[2]));
        double ty = spot[1] + (Double.isNaN(spot[2]) ? 0 : reach * Math.sin(spot[2]));
        double off = Math.toRadians(humanAimSpreadDeg) * sim.random.nextGaussian();
        double heading = Math.atan2(ty - from[1], tx - from[0]) + off;
        double speed = Math.max(6, rollSpeed + humanAimSpeedSpreadInPerS * sim.random.nextGaussian());
        due.remove(0);
        bankEntered[side] = true;
        aimedEntries[side]++;
        aimFacingSince[side] = Double.NaN;
        if (sim.enterNectarAimed(a, from, heading, speed)) {
            String text = String.format(Locale.ROOT, "human: NECTAR rolled from (%.1f, %.1f) at %.0f in/s toward %s's intake"
                            + " (%.0f in), %.1f deg off", from[0], from[1], speed, spotName,
                    Math.hypot(tx - from[0], ty - from[1]), Math.toDegrees(off));
            for (Bot b : bots) if (b.alliance == a) result.robots.get(b.index).timeline.add(String.format(Locale.ROOT, "%5.2f %s", now, text));
        }
        if (!due.isEmpty()) due.set(0, Math.max(due.get(0), now + HUMAN_ROLL_GAP_S));
    }

    /** A team spot from TeamCode/autos/spots.json by name, or "x,y[,heading deg]": {x, y, heading rad or NaN}, red. */
    static double[] aimSpot(String spot) {
        String[] parts = spot.split(",");
        if (parts.length >= 2) {
            return new double[] {Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()),
                    parts.length > 2 ? Math.toRadians(Double.parseDouble(parts[2].trim())) : Double.NaN};
        }
        try {
            File file = new File(TeamCodeDir.get(), "autos/spots.json");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> json = (java.util.Map<String, Object>) MiniJson.parse(
                    new String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8));
            @SuppressWarnings("unchecked")
            List<Object> xyh = (List<Object>) ((java.util.Map<String, Object>) json.get("spots")).get(spot);
            if (xyh == null) throw new IllegalArgumentException("no team spot " + spot + " in " + file);
            return new double[] {((Number) xyh.get(0)).doubleValue(), ((Number) xyh.get(1)).doubleValue(),
                    xyh.size() > 2 ? Math.toRadians(((Number) xyh.get(2)).doubleValue()) : Double.NaN};
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** One of the alliance's robots at the catch spot and nearly still (under 2 in/s). */
    private boolean catcherReady(Alliance a) {
        double sx = a == Alliance.BLUE ? FieldSim.FIELD_SIZE_IN - HUMAN_CATCH_SPOT_RED[0] : HUMAN_CATCH_SPOT_RED[0];
        double sy = a == Alliance.BLUE ? FieldSim.FIELD_SIZE_IN - HUMAN_CATCH_SPOT_RED[1] : HUMAN_CATCH_SPOT_RED[1];
        for (Bot b : bots) {
            if (b.alliance != a) continue;
            double[] pose = pedro(b.drive.pose);
            if (Math.hypot(pose[0] - sx, pose[1] - sy) < HUMAN_CUE_RADIUS_IN && b.body.speed() < 2) return true;
        }
        return false;
    }

    /**
     * Whether any robot's frame is in the alliance's LOADING ZONE or within {@link #HUMAN_ZONE_CLEAR_IN} of it. A
     * NECTAR must touch the zone's tile before anything else (G427.C), so the drop waits for the zone to clear
     * (doc/human-player-playbook.md: "never drop while a robot is in the box").
     */
    private boolean robotInZone(Alliance a) {
        double[] zone = FieldSim.loadingZone(a);
        double m = HUMAN_ZONE_CLEAR_IN;
        for (Bot b : bots) {
            if (b.drive == null) continue;
            double[] pose = pedro(b.drive.pose);
            for (double[] c : corners(pose, b.design)) {
                if (c[0] > zone[0] - m && c[0] < zone[1] + m && c[1] > zone[2] - m && c[1] < zone[3] + m) return true;
            }
            for (double x : new double[] {zone[0], zone[1]}) {
                for (double y : new double[] {zone[2], zone[3]}) if (inside(new double[] {x, y}, pose, b.design)) return true;
            }
        }
        return false;
    }

    /** No robot's centre on the release half of the alliance's LOADING ZONE (the end away from the HIVE), 9 in around it. */
    private boolean releasePathClear(Alliance a) {
        double[] zone = FieldSim.loadingZone(a);
        double mid = (zone[2] + zone[3]) / 2;
        double yLo = a == Alliance.BLUE ? zone[2] : mid, yHi = a == Alliance.BLUE ? mid : zone[3];
        for (Bot b : bots) {
            double[] pose = pedro(b.drive.pose);
            if (pose[0] > zone[0] - 9 && pose[0] < zone[1] + 9 && pose[1] > yLo - 9 && pose[1] < yHi + 9) return false;
        }
        return true;
    }

    /** The staged pieces' rings: {@code /Sim/Staged/Ring<i>}, one a piece Outtake pushed out. */
    static final String KEY_STAGED_RING = "/Sim/Staged/Ring";
    private final List<double[]> stagedRings = new ArrayList<>();

    /**
     * A ring on the tiles round each piece {@code Outtake} pushed out (FieldSim#outtaken), while it lies loose on
     * the field (empty once a robot holds it or it is in a CELL), so the layout can pick the staged preloads out
     * of the other POLLEN. Written only when one moves.
     */
    private void putStaged(WpiLog log, long us) throws IOException {
        for (int i = 0; i < sim.outtaken.size(); i++) {
            FieldSim.Piece p = sim.outtaken.get(i);
            double[] ring = new double[0];
            if (p.where == FieldSim.Where.FIELD && p.cell == null) {
                List<double[]> pts = new ArrayList<>();
                for (int k = 0; k <= 12; k++) {
                    double a = 2 * Math.PI * k / 12, r = p.kind.radius + 0.6;
                    pts.add(new double[] {Math.round((p.x + r * Math.cos(a)) * 10) / 10.0,
                            Math.round((p.y + r * Math.sin(a)) * 10) / 10.0, 0.2});
                }
                ring = FieldSim.trajectory(pts);
            }
            if (i >= stagedRings.size()) stagedRings.add(null);
            if (!java.util.Arrays.equals(ring, stagedRings.get(i))) {
                log.putPose3dArray(KEY_STAGED_RING + i, ring, us);
                stagedRings.set(i, ring);
            }
        }
    }

    /** The exported Auto's {@code SOURCE}, without ".pp". */
    static String name(Class<?> autoClass) {
        try {
            String source = (String) autoClass.getField("SOURCE").get(null);
            return source.endsWith(".pp") ? source.substring(0, source.length() - 3) : source;
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(autoClass.getName() + " is not an exported Auto", e);
        }
    }

    /**
     * The match clock at {@code t} seconds after AUTO starts (negative before it), for reading the
     * time in AdvantageScope: {@code /Match/Time}, {@code /Match/AutoTimeLeft} and a {@code /Match/Clock}
     * line such as "AUTO 21.5 s, 8.5 left".
     */
    private static void putClock(WpiLog log, double t) throws IOException {
        long us = Math.round((PRE_ROLL_S + t) * 1e6);
        double auto = AutoKit.AUTO_LENGTH_S;
        double tenths = Math.round(t * 10) / 10.0;
        double left = Math.round(Math.max(0, Math.min(auto, auto - t)) * 10) / 10.0;
        String clock;
        if (t < 0) clock = String.format(Locale.ROOT, "BEFORE AUTO %.1f s", tenths);
        else if (t < auto) clock = String.format(Locale.ROOT, "AUTO %.1f s, %.1f left", tenths, left);
        else if (t <= auto + AFTER_S) clock = String.format(Locale.ROOT, "AFTER AUTO %.1f s (TIPs finishing still count)", tenths);
        else clock = String.format(Locale.ROOT, "DONE %.1f s", tenths);
        log.put("/Match/Time", tenths, us);
        log.put("/Match/AutoTimeLeft", left, us);
        log.put("/Match/Clock", clock, us);
    }

    private String runName() {
        StringBuilder sb = new StringBuilder();
        for (Bot b : bots) sb.append(sb.length() == 0 ? "" : " + ").append(name(b.autoClass));
        return sb.toString();
    }

    Result write(File file) throws IOException {
        file.getParentFile().mkdirs();
        try (WpiLog log = new WpiLog(new WpiLogWriter(
                new BufferedOutputStream(new FileOutputStream(file), 1 << 16),
                "BIOBUZZ simulated Auto: " + runName()))) {
            return write(log);
        }
    }

    Result write(WpiLog log) throws IOException {
        List<String> names = new ArrayList<>();
        for (Bot b : bots) names.add(name(b.autoClass));
        Result result = new Result(runName(), alliance, names);
        for (Bot b : bots) result.robots.get(b.index).alliance = b.alliance;
        for (Bot b : bots) result.opponents |= b.alliance != alliance;
        if (BeldingCalibration.on) HiveCalibration.tipPointInBand = BeldingCalibration.tipPoint(seed);
        HiveCalibration calibration = HiveCalibration.current();
        sim = new FieldSim(HiveAssets.committedStagedPieces(), seed, calibration.fit());
        boolean red = alliance == Alliance.RED;
        // Every robot on the field, in FieldRobot slot order: the ones running Autos, then a
        // partner that stands still. Logged together each loop so AdvantageScope can show them all.
        int ourRobots = 0;
        for (Bot b : bots) if (b.alliance == alliance) ourRobots++;
        if (partnerPose != null && ourRobots > 1) {
            throw new IllegalStateException("an alliance has two robots: a standing partner and two Autos is three");
        }
        int robots = bots.size() + (partnerPose != null ? 1 : 0);
        double[] allRobots = new double[3 * robots];
        String[] what = new String[robots];
        for (Bot b : bots) what[b.index] = name(b.autoClass);
        if (partnerPose != null) {
            double[][] spots = new double[partnerSpots.length][];
            for (int i = 0; i < spots.length; i++) spots[i] = forAlliance(partnerSpots[i], red);
            double[] standing = forAlliance(partnerPose, red);
            sim.stagePartner(alliance, standing, spots);
            System.arraycopy(standing, 0, allRobots, 3 * bots.size(), 3);
            what[bots.size()] = "stands still";
            FieldRobot.slot(bots.size()).putPose(log, standing[0], standing[1], standing[2], 0);
        }

        log.putMetadata("Generator", "AutoSim (TeamCode test sources)");
        log.putMetadata("PoseFrame", AdvantageScopeFrame.DESCRIPTION);
        log.putMetadata("Note", "Simulated robot: Pedro paths on a trapezoid profile, intake on whenever there"
                + " is room, launches aimed at the raised CELL");
        FieldSimLog.putMetadata(log, calibration);
        for (java.util.Map.Entry<String, String> e : metadata.entrySet()) log.putMetadata(e.getKey(), e.getValue());
        FieldRobot.putViewingHint(log, robots, what);
        log.put(AdvantageScopeKeys.ALLIANCE_STATION, AdvantageScopeKeys.allianceStation(red, 1), 0);
        FieldSimLog.putHiveStructure(log);

        Scheduler.reset();
        for (Bot b : bots) b.start(log, result.robots.get(b.index));

        FieldSimLog fieldLog = new FieldSimLog();
        // The robot's insides (held pieces on the transfer's path, the CAD model's moving parts): drawn by
        // RobotInternalsLog from what the simulation did, written once the match is over.
        RobotInternalsLog internals = new RobotInternalsLog(sim, sim.rocker(alliance));
        // The CAD robot has the transfer whether or not the design limits its load by the lane (laneCapacity).
        for (Bot b : bots) internals.track(b.keyPrefix, b.body, b.design, cadModel(b.design.name), cadModel(b.design.name));
        fieldLog.drawsHeld = false;
        // Pre-roll: the field as it starts, disabled, before AUTO begins at PRE_ROLL_S.
        log.put(AdvantageScopeKeys.ENABLED, false, 0);
        log.put(AdvantageScopeKeys.AUTONOMOUS, true, 0);
        log.put(AdvantageScopeKeys.ROBOT_MODE, "disabled", 0);
        for (Bot b : bots) b.putStill(log, 0);
        if (robots > 1) {
            for (Bot b : bots) System.arraycopy(b.prev, 0, allRobots, 3 * b.index, 3);
            FieldRobot.putAll(log, allRobots, 0);
        }
        fieldLog.write(log, sim, 0);
        for (Bot b : bots) internals.record(b.index, false, false, b.turretYaw, 0);
        putClock(log, -PRE_ROLL_S);
        long autoStartUs = Math.round(PRE_ROLL_S * 1e6);
        log.put(AdvantageScopeKeys.ENABLED, true, autoStartUs);
        log.put(AdvantageScopeKeys.ROBOT_MODE, "autonomous", autoStartUs);
        log.putEvent("AUTO starts", autoStartUs);
        int tipsSeen = 0, startsSeen = 0;
        // Our TIPs' spills to count: {when, the pieces that were in our CELLs as the TIP started}.
        List<Object[]> spills = new ArrayList<>();
        // ... and every TIP's pieces, to count who picks them up: {FieldSim time, pieces, counted, Result#tipKeeps row}.
        List<Object[]> keeps = new ArrayList<>();
        boolean scored = false;
        for (long step = 0; step * LOOP_S <= AutoKit.AUTO_LENGTH_S + AFTER_S; step++) {
            now = step * LOOP_S;
            long us = Math.round((PRE_ROLL_S + now) * 1e6);
            if (step % Math.round(CLOCK_STEP_S / LOOP_S) == 0) putClock(log, now);
            if (Math.abs(now - AutoKit.AUTO_LENGTH_S) < LOOP_S / 2) {
                // The robots stop at 30 s, so the log says so (mentor, 4 Oct 2026: AdvantageScope showed
                // AUTO running to 38 s). The field runs on for AFTER_S: a TIP finishing then still counts.
                log.put(AdvantageScopeKeys.ENABLED, false, us);
                log.put(AdvantageScopeKeys.ROBOT_MODE, "disabled", us);
                log.putEvent("AUTO ends (TIPs that finish in the next 8 s still count)", us);
            }
            boolean running = now < AutoKit.AUTO_LENGTH_S;
            if (running) {
                for (Bot b : bots) b.startIfDue(log, us);
                boolean any = false;
                for (Bot b : bots) any |= b.auto.isScheduled();
                if (any) Scheduler.execute();
            }
            if (!running && !scored) {
                // LEAVE and AUTO PARK are judged where the robots are when AUTO ends (§10.5 F).
                scored = true;
                for (Bot b : bots) b.judge(result.robots.get(b.index));
            }
            for (Bot b : bots) b.afterScheduler(log, result.robots.get(b.index), running, us);
            for (Bot b : bots) b.launcher(log, result, us);
            for (Bot b : bots) b.move(log, result.robots.get(b.index), running, step, us);
            if (robots > 1) {
                for (Bot b : bots) System.arraycopy(b.prev, 0, allRobots, 3 * b.index, 3);
                FieldRobot.putAll(log, allRobots, us);
            }
            if (bots.size() > 1 && (Double.isNaN(result.robotsCollidedAt) || (result.opponents && Double.isNaN(result.alliancesCollidedAt)))) {
                for (int i = 0; i < bots.size(); i++) {
                    for (int j = i + 1; j < bots.size(); j++) {
                        Bot a = bots.get(i), b = bots.get(j);
                        boolean across = a.alliance != b.alliance;
                        if (!Double.isNaN(result.robotsCollidedAt) && (!across || !Double.isNaN(result.alliancesCollidedAt))) continue;
                        if (!overlap(a, b)) continue;
                        if (Double.isNaN(result.robotsCollidedAt)) result.robotsCollidedAt = now;
                        if (across && Double.isNaN(result.alliancesCollidedAt)) result.alliancesCollidedAt = now;
                        log.putEvent(String.format(Locale.ROOT, "ROBOTS COLLIDE: robot %d (%s) and robot %d (%s) at the same place at the same time",
                                i + 1, a.alliance, j + 1, b.alliance), us);
                        double[] pa = pedro(a.drive.pose), pb = pedro(b.drive.pose);
                        result.robots.get(a.index).timeline.add(String.format(Locale.ROOT,
                                "%5.2f ROBOTS COLLIDE: at (%.1f, %.1f, %.0f deg), robot %d (%s) at (%.1f, %.1f, %.0f deg)",
                                now, pa[0], pa[1], Math.toDegrees(pa[2]), j + 1, b.alliance, pb[0], pb[1], Math.toDegrees(pb[2])));
                    }
                }
            }

            sim.step(LOOP_S);
            for (String e : sim.drainEvents()) {
                if (e.startsWith("score: ") && e.contains(alliance.name())) result.scored++;
                if (e.startsWith("miss: ")) {  // "miss: <why> <piece> robot <n>"
                    String[] w = e.split(" ");
                    int robot = Integer.parseInt(w[w.length - 1]) - 1;
                    if (robot >= 0 && robot < result.robots.size()) {
                        RobotResult rr = result.robots.get(robot);
                        rr.misses.merge(w[1], 1, Integer::sum);
                        rr.timeline.add(String.format(Locale.ROOT, "%5.2f %s", now, e));
                    }
                }
                if (e.startsWith("G409: ")) {
                    result.g409++;
                    // In the touching robot's timeline too, so a study's timeline shows during which step it happened.
                    int robot = e.charAt(12) - '1';  // "G409: robot N..."
                    if (robot >= 0 && robot < result.robots.size()) {
                        result.robots.get(robot).timeline.add(String.format(Locale.ROOT, "%5.2f %s", now, e));
                    }
                }
                log.putEvent("sim: " + e, us);
            }
            FieldSim.Rocker ours = sim.rocker(alliance);
            if (ours.tipsStarted > startsSeen) {
                startsSeen = ours.tipsStarted;
                List<FieldSim.Piece> inCell = new ArrayList<>();
                for (FieldSim.Piece p : sim.pieces) {
                    if (p.where == FieldSim.Where.FIELD && p.cell != null && p.cell.alliance() == alliance) inCell.add(p);
                }
                spills.add(new Object[] {now + SPILL_LOOK_S, inCell});
                keeps.add(new Object[] {sim.time, inCell, new java.util.HashSet<FieldSim.Piece>(), new double[] {
                        now, inCell.size(), 0, 0, Double.NaN}});
                result.tipKeeps.add((double[]) keeps.get(keeps.size() - 1)[3]);
            }
            for (Object[] k : keeps) {
                double started = (Double) k[0];
                @SuppressWarnings("unchecked")
                List<FieldSim.Piece> spilledPieces = (List<FieldSim.Piece>) k[1];
                @SuppressWarnings("unchecked")
                java.util.Set<FieldSim.Piece> counted = (java.util.Set<FieldSim.Piece>) k[2];
                double[] row = (double[]) k[3];
                for (FieldSim.Piece p : spilledPieces) {
                    if (p.capturedBy == null || !(p.capturedAt >= started) || !counted.add(p)) continue;
                    if (p.capturedBy == bots.get(0).body) {
                        row[2]++;
                        if (row[2] == 4) row[4] = p.capturedAt - started;
                    } else {
                        row[3]++;
                    }
                }
            }
            while (!spills.isEmpty() && now >= (Double) spills.get(0)[0]) {
                @SuppressWarnings("unchecked")
                List<FieldSim.Piece> spilled = (List<FieldSim.Piece>) spills.remove(0)[1];
                int out = 0, other = 0;
                for (FieldSim.Piece p : spilled) {
                    if (p.where == FieldSim.Where.FIELD && p.cell != null) continue;  // stayed in the CELL
                    out++;
                    boolean over = alliance == Alliance.BLUE ? p.x < FieldSim.CENTRE_IN : p.x > FieldSim.CENTRE_IN;
                    if (p.where == FieldSim.Where.FIELD && over) other++;
                }
                result.tipSpills.add(new int[] {out, other});
            }
            if (ours.tips > tipsSeen) {
                tipsSeen = ours.tips;
                result.tipsAt.add(now);
                if (humanNectar) nectarDueAt.add(now + (humanRolls || humanAims ? HUMAN_ROLL_DELAY_S : HUMAN_DELAY_S));
            }
            humanEntries(alliance, nectarDueAt, 0, result);
            if (result.opponents) {
                FieldSim.Rocker theirs = sim.rocker(opponent(alliance));
                if (theirs.tips > result.theirTipsAt.size()) {
                    result.theirTipsAt.add(now);
                    if (humanNectar) theirNectarDueAt.add(now + (humanRolls || humanAims ? HUMAN_ROLL_DELAY_S : HUMAN_DELAY_S));
                }
                humanEntries(opponent(alliance), theirNectarDueAt, 1, result);
            }
            fieldLog.write(log, sim, us);
            for (Bot b : bots) internals.record(b.index, b.spinning || b.firing || b.streaming, b.spinning, b.turretYaw, us);
            putStaged(log, us);
            if (observer != null) observer.accept(sim, now);
        }
        for (Bot b : bots) if (b.alliance == alliance) result.launched += result.robots.get(b.index).launched;
        FieldSim.Rocker ours = sim.rocker(alliance);
        result.cellLoad = Math.max(0, sim.tippingTorque(ours) / sim.physics.holdTorque);
        for (Bot b : bots) result.held += b.body.stored.size();
        for (FieldSim.Piece p : sim.pieces) {
            boolean ourHalf = alliance == Alliance.BLUE ? p.x > FieldSim.CENTRE_IN : p.x < FieldSim.CENTRE_IN;
            if (p.where == FieldSim.Where.FIELD && p.cell == null && p.flower < 0 && ourHalf) result.ourHalfLoose++;
        }
        RobotResult first = result.robots.get(0);
        result.finished = first.finished;
        result.finishedAt = first.finishedAt;
        long end = Math.round((PRE_ROLL_S + AutoKit.AUTO_LENGTH_S + AFTER_S) * 1e6);
        log.putEvent(result.toString(), end);
        // Post-roll: everything stays where it ended, so the end is easy to grab on the timeline.
        double last = AutoKit.AUTO_LENGTH_S + AFTER_S + POST_ROLL_S;
        long lastUs = Math.round((PRE_ROLL_S + last) * 1e6);
        for (Bot b : bots) b.putStill(log, lastUs);
        fieldLog.write(log, sim, lastUs);
        for (Bot b : bots) internals.record(b.index, false, false, b.turretYaw, lastUs);
        internals.write(log);
        putClock(log, last);
        Scheduler.reset();
        return result;
    }

    /** The other alliance: the opponents' (UNKNOWN stays UNKNOWN). */
    static Alliance opponent(Alliance a) {
        return a == Alliance.RED ? Alliance.BLUE : a == Alliance.BLUE ? Alliance.RED : Alliance.UNKNOWN;
    }

    /** Whether two robots' footprints (each at most 18 in square) overlap now. */
    private static boolean overlap(Bot a, Bot b) {
        double[] pa = pedro(a.drive.pose), pb = pedro(b.drive.pose);
        if (Math.hypot(pa[0] - pb[0], pa[1] - pb[1]) > 2 * 0.7072 * 18 + 1) return false;
        for (double[] c : corners(pa, a.design)) if (inside(c, pb, b.design)) return true;
        for (double[] c : corners(pb, b.design)) if (inside(c, pa, a.design)) return true;
        return false;
    }

    /**
     * The robot's footprint as {@link #corners}, plus the intake's front edge where it is wider than
     * the frame (a 24 in catcher sticks out 3 in each side): what can hit the HIVE frame or reach over
     * the centre line (mentor review: a 24 in catcher can't go through the tunnel under the HIVE).
     */
    private static List<double[]> outline(double[] pose, RobotDesign design, double now, double wallsOut, int flapsOnly, double slideOut, boolean flapsFolded) {
        List<double[]> out = corners(pose, design);
        if (design.hasGuides()) {  // the rigid V's free ends
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
            double lx = design.frameIn / 2 + design.guideForwardIn;
            for (int side = -1; side <= 1; side += 2) {
                double ly = side * (design.frameWidthIn / 2 + design.guideOutIn);
                out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
            }
        }
        if (slideOut > 0) {  // the slide intake's head (RobotDesign#slideMaxIn)
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
            double lx = (design.intakeAtBack ? -1 : 1) * (design.frameIn / 2 + design.intakeReachIn + slideOut);
            for (int side = -1; side <= 1; side += 2) {
                double ly = side * design.intakeWidthIn / 2;
                out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
            }
        }
        boolean folded = flapsFolded || (design.flapsAfterStart && now < CATCHER_DEPLOY_S);
        if (design.hasFlaps() && !folded && (!design.flapsDeploy || wallsOut >= 1)) {  // flaps and crossbeam, every 2 in or so
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]), half = design.frameIn / 2, halfW = design.frameWidthIn / 2;
            for (int side = -1; side <= 1; side += 2) {
                if (flapsOnly != 0 ? side != flapsOnly : side > 0 ? !design.flapLeft : !design.flapRight) continue;
                for (double f = 0.25; f <= 1.0001; f += 0.25) {
                    double lx = half + f * design.flapForwardIn, ly = side * (halfW + f * design.flapOutIn);
                    out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
                }
            }
            if (design.flapCrossbeam) {
                double lx = half + design.flapForwardIn, span = halfW + design.flapOutIn;
                for (double f = -1; f <= 1.0001; f += 0.25) {
                    double ly = f * span;
                    out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
                }
            }
        }
        if ((design.sideWallsSlideIn > 0 || design.sideWallsOutIn > 0) && wallsOut > 0) {  // the side walls' front ends
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
            double lx = design.frameIn / 2 + wallsOut * design.sideWallsSlideIn;
            for (int side = -1; side <= 1; side += 2) {
                double ly = side * (design.frameWidthIn / 2 + wallsOut * design.sideWallsOutIn);
                out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
            }
        }
        // It starts folded inside the 18 in start size (R102) and is out within the first second.
        if (design.intakeWidthIn <= design.frameWidthIn || now < CATCHER_DEPLOY_S) return out;
        double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
        double lx = (design.intakeAtBack ? -1 : 1) * design.frameIn / 2, half = design.intakeWidthIn / 2;
        for (int j = -4; j <= 4; j++) {
            double ly = half * j / 4;
            out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
        }
        return out;
    }

    static final double CATCHER_DEPLOY_S = 1.0;

    /** Side walls go out only this close to the HIVE's centre, where a spill lands beside it, and
     * come in once the robot is further. */
    static final double WALLS_NEAR_HIVE_IN = 60;
    /** ... or drives faster than this (it is leaving, and will turn) ... */
    static final double WALLS_DRIVE_OFF_IN_PER_S = 25;
    /** ... or turns faster than this ... */
    static final double WALLS_TURN_RAD_PER_S = 0.3;
    /** ... or this long after going out, when the spill has been gathered or has scattered. */
    static final double WALLS_HOLD_S = 3.0;
    /**
     * A hook (RobotDesign#flapsDeploy) swings down only while the robot is this slow (it may still be
     * sliding to its spot, as the Autos do once the TIP starts) ...
     */
    static final double HOOK_LOWER_IN_PER_S = 25;
    /** ... and not at all if the robot is still faster this long after the TIP starts (the spill is landing). */
    static final double HOOK_LATEST_S = 0.9;
    /**
     * Once the robot has stopped with the hook down, it swings up as soon as the robot drives faster than
     * this: its arm reaches 8-10 in ahead, into where the spill lands.
     */
    static final double HOOK_STILL_IN_PER_S = 3;

    /** Points every inch or so around the edge of a {@code size}-square footprint at {@code pose}. */
    private static List<double[]> edges(double[] pose, double size) {
        List<double[]> out = new ArrayList<>();
        double c = Math.cos(pose[2]), s = Math.sin(pose[2]), half = size / 2;
        int n = (int) Math.ceil(size);
        for (int k = 0; k <= n; k++) {
            double t = -half + size * k / n;
            for (double[] l : new double[][] {{t, -half}, {t, half}, {-half, t}, {half, t}}) {
                out.add(new double[] {pose[0] + l[0] * c - l[1] * s, pose[1] + l[0] * s + l[1] * c});
            }
        }
        return out;
    }

    /** Points around and inside an {@code size}-square footprint at {@code pose}. */
    private static List<double[]> corners(double[] pose, double size) {
        return corners(pose, size, size);
    }

    /** Points around and inside the design's frame ({@link RobotDesign#frameIn} long, {@link RobotDesign#frameWidthIn} wide). */
    private static List<double[]> corners(double[] pose, RobotDesign design) {
        return corners(pose, design.frameIn, design.frameWidthIn);
    }

    private static List<double[]> corners(double[] pose, double length, double width) {
        List<double[]> out = new ArrayList<>();
        double c = Math.cos(pose[2]), s = Math.sin(pose[2]), halfL = length / 2, halfW = width / 2;
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                double lx = halfL * i / 2, ly = halfW * j / 2;
                out.add(new double[] {pose[0] + lx * c - ly * s, pose[1] + lx * s + ly * c});
            }
        }
        return out;
    }

    private static boolean inside(double[] point, double[] pose, RobotDesign design) {
        double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
        double dx = point[0] - pose[0], dy = point[1] - pose[1];
        double lx = dx * c + dy * s, ly = -dx * s + dy * c;
        return Math.abs(lx) < design.frameIn / 2 && Math.abs(ly) < design.frameWidthIn / 2;
    }

    /** The frame's longer side: the square the planners keep clear of the HIVE and FLOWERs. */
    private static double span(RobotDesign design) {
        return Math.max(design.frameIn, design.frameWidthIn);
    }

    /** One robot: its exported Auto, drivetrain, launcher and intake. */
    /**
     * Designs drawn with the CAD's whole-robot model ({@code BIOBUZZ Robot}, the team's robot) rather than
     * {@code BIOBUZZ Robot (designs)}: the real robot and its variants ({@link RobotDesign#real}), and
     * 19429 and 20245 ({@link RobotDesign#robot19429}, {@link RobotDesign#robot20245}).
     */
    static boolean cadModel(String design) {
        return design.startsWith(RobotDesign.REAL) || design.equals(RobotDesign.T19429) || design.equals(RobotDesign.T20245);
    }
    /**
     * The CAD model's turret axis, +Z through here (m; RobotComponents, from cad/advantagescope/Robot_BIOBUZZ/components.json);
     * positive yaw turns left, 0 facing forward. Also where the simulated launcher aims from.
     */
    static final double TURRET_AXIS_X_M = RobotComponents.AXIS_POINT_M[RobotComponents.TURRET][0];
    static final double TURRET_AXIS_Y_M = RobotComponents.AXIS_POINT_M[RobotComponents.TURRET][1];

    /**
     * The CAD model's component poses, as the robot's match log writes them ({@link RobotComponents}, one pose per
     * component, translation m then quaternion w x y z): the turret turned {@code turretYawRad}, and the FLOWER stick
     * swung out {@code down} (0 stowed, 1 out: FlowerStickSubsystem#swingDegrees).
     */
    static double[] cadComponents(double down, double turretYawRad) {
        double[] poses = new double[7 * RobotComponents.COUNT];
        RobotComponents.pose(RobotComponents.TURRET, Math.toDegrees(turretYawRad), poses);
        RobotComponents.pose(RobotComponents.FLOWER_STICK, down * FlowerStickSubsystem.swingDegrees(), poses);
        return poses;
    }

    private final class Bot {
        final Class<?> autoClass;
        final int index;
        final SimDrive drive = new SimDrive();
        RobotDesign design = RobotDesign.real();
        /** The camera is down ({@link AutoSim#cameraDown}): the HIVE's state is invisible to this robot. */
        boolean cameraDown;
        /** Partner timing ({@link AutoSim#startDelay}, {@link AutoSim#launchSeconds}, {@link AutoSim#pickSeconds}). */
        double startDelayS;
        double launchS = Double.NaN;
        double pickS = Double.NaN;
        /** Every launch goes wide ({@link AutoSim#misses}). */
        boolean missesWide;
        /** The launch volley that goes wide, counted from 1 ({@link AutoSim#missesVolley}); 0: none. */
        int missesVolley;
        /** Volleys (LaunchAll) this robot has started. */
        int volleysStarted;
        /** The running volley goes wide: {@link #missesWide}, or the one of {@link #missesVolley}. */
        boolean wideNow;
        /** INIT picks by option name ({@link AutoSim#picks}); null: as drawn. */
        java.util.Map<String, Object> picks;
        /** Inches driven against the loop in the lane the robot is in, and that lane; see {@link AutoSim#loop}. */
        double againstLoopIn;
        int loopLane;

        /**
         * {@code BIOBUZZ_SIM_PRELOADS_MISS=1} or {@code 2}: that robot's first four shots (its preloads) go wide, for
         * "what does the pair do when a preload volley misses" (three-tips study, 11 Nov 2026). Robot 1 is the first
         * Auto of the spec, robot 2 the second.
         */
        boolean preloadsMiss() {
            String v = System.getenv("BIOBUZZ_SIM_PRELOADS_MISS");
            return v != null && !v.isEmpty() && Integer.parseInt(v) == index + 1 && shotsFired < 4;
        }
        /** The partner wait's match second ({@link AutoSim#partnerWaitUntil}); NaN: as drawn. */
        double partnerWaitUntilS = Double.NaN;
        /** This fire step has said it fires at a down CELL. */
        boolean downCellReported;
        /** It can be pushed ({@link AutoSim#pushable}); whether a robot moved it last step. */
        boolean pushable;
        boolean pushedLastStep;
        /** Where it was before this step's drive (x, y, heading): how far a pushing robot moved; null before the first. */
        double[] before;
        /** Its own account in the result, set at {@link #start}. */
        RobotResult own;
        /** Whether the Auto has been scheduled: at PLAY, or {@link #startDelayS} after it. */
        boolean started;
        /** CollectSeen's x range, drawn for RED; null for anywhere. */
        double[] zone;
        /** Where this robot sets its preloads on the tiles, drawn for RED; null to carry them. */
        double[][] stagedPreloads;
        /**
         * The robot's light calls the roll: from its CallNectar until the CatchNectar hold that follows ends, as the
         * robot's indicator flashes. A human rolling "facing" waits for it on a robot whose Auto calls at all
         * ({@link #callsNectar}), as the real one watches the light (doc/human-player-playbook.md), so a robot that
         * stands on the catch spot for another reason (a volley) gets no roll.
         */
        boolean callingNectar;
        /** Whether this robot's Auto has a CallNectar card: without one, "facing" alone cues the roll, as before. */
        boolean callsNectar;
        FieldSim.Bot body;
        Command auto;
        final List<String> pending = new ArrayList<>();
        /** Which robot this is in the log: its keys. */
        final FieldRobot robot;
        String keyPrefix;
        double[] prev;
        Path lastPath;
        boolean spinning;
        double spinStartedAt;
        boolean intakeEnabled = true;
        boolean firing;
        /**
         * When this LaunchAll's feed gate opened, s; NaN while it is shut. The first ball leaves
         * {@link RobotDesign#gateToFirstBallS} later. Opened on the drive in by {@link LaunchApproach}, or by the card.
         */
        double gateOpenAt = Double.NaN;
        /** The drive before a LaunchAll opened the gate on the way in: the volley is under way before its card starts. */
        boolean approachFeeding;
        double activeFeedAt = Double.NaN;
        double activeFeedLimit;
        /** StreamOn: fire whatever is held whenever the launcher is ready, while the intake keeps taking more. */
        boolean streaming;
        /**
         * Where the turret points, rad left of forward (0 home), moved at {@link RobotDesign#turretSlewRadPerS}. Not
         * wrapped: it counts turns, so a travel window ({@link RobotDesign#turretTravelDeg}) can hold it, and the
         * internals log's TurretYawDeg shows how far it has wound.
         */
        double turretYaw;
        /**
         * {@link RobotDesign#firingArc}: the arc edge the turret held the loop before, degrees from forward (NaN: the
         * target was inside), as the robot's TurretSubsystem keeps it ({@link TurretArc#hold}).
         */
        double arcEdgeDeg = Double.NaN;
        /** How often the turret went the long way round to stay inside its window, and the time that took, s. */
        int longWayRound;
        double longWayS;
        /**
         * Which CELL the turret pre-aims at: +1 the high-y end, -1 the low-y end, 0 not yet chosen. The mentor's rule
         * (9 Oct 2026): track the CELL of the end the robot is in, with hysteresis across the HIVE frame's span, where
         * nobody fires: switch to the high end above y 90.5, to the low end below y 51 (centre +-19.75, so blue's
         * turned-around Autos get the same rule); start on the start's end. A launch always goes at the raised CELL.
         */
        int turretCell;
        /** When the turret last came within AIM_TOLERANCE_RAD of its target and stayed there; NaN while off. */
        double aimedSince = Double.NaN;
        /** When the current fire step (LaunchAll or StreamOn) began, and whether its turret wait is in the timeline. */
        double fireStepStart = Double.NaN;
        boolean fireStepReported, farCellReported;
        /** The last side switch: when, and whether the turret has reported arriving since. */
        double crossedAt = Double.NaN;
        boolean crossArrivedReported;
        int shotsFired;
        /** When this robot's last ball left, s; NaN before the first. The throat beam's quiet gap counts from it. */
        double lastShotFiredAt = Double.NaN;
        /** {@link #shotsFired} when the active fire step began. */
        int shotsAtStep;
        int shotTarget;
        double nextShotAt;

        /** The alliance this robot plays for: the run's own, or the other one for an opponent. */
        final Alliance alliance;

        Bot(Class<?> autoClass, int index, Alliance alliance) {
            this.autoClass = autoClass;
            this.index = index;
            this.alliance = alliance;
            this.robot = FieldRobot.slot(index);
        }

        void start(WpiLog log, RobotResult result) throws IOException {
            own = result;
            body = index == 0 ? sim.main : sim.addBot();
            body.design = design;
            if (stagedPreloads == null) {
                sim.preload(body, alliance);
            } else {
                double[][] spots = new double[stagedPreloads.length][];
                for (int i = 0; i < spots.length; i++) spots[i] = forAlliance(stagedPreloads[i], alliance == Alliance.RED);
                sim.stagePreloads(alliance, spots);
                // A robot that sets its preloads down has no use for its intake, which would only
                // pick them straight back up (mentor review).
                intakeEnabled = false;
            }
            keyPrefix = robot.prefix;
            String drawnFor;
            String[] commands;
            String[] triggers;
            Method startPose;
            Method build;
            try {
                drawnFor = (String) autoClass.getField("DRAWN_FOR").get(null);
                commands = (String[]) autoClass.getField("COMMANDS").get(null);
                callsNectar = java.util.Arrays.asList(commands).contains("CallNectar");
                triggers = (String[]) autoClass.getField("TRIGGERS").get(null);
                startPose = autoClass.getMethod("startPose", boolean.class);
                build = autoClass.getMethod("build", AutoKit.class, boolean.class);
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException(autoClass.getName() + " is not an exported Auto", e);
            }
            boolean rotated = !alliance.name().equals(drawnFor);
            String robot = index == 0 ? "" : " (robot " + (index + 1) + ")";
            log.putMetadata("Auto" + (index == 0 ? "" : String.valueOf(index + 1)), result.auto + " ("
                    + autoClass.getSimpleName() + "), drawn for " + drawnFor
                    + (rotated ? ", run rotated for " + alliance : ""));
            log.putMetadata("RobotDesign" + (index == 0 ? "" : String.valueOf(index + 1)), design.toString());
            AutoRegistry registry = registry();
            registry.requireAll(commands, triggers);
            // The drive team's INIT picks, as the robot's InitOptions hands them over: the partner wait, if set.
            final String waitOption = matchSecondsOption(autoClass);
            final double waitUntil = partnerWaitUntilS;
            if (!endgameGuard) pending.add("endgame guard OFF (the request's \"guard\": false): every card runs, no park for time");
            AutoKit kit = new AutoKit(drive, registry, () -> now).trace(pending::add).guard(endgameGuard)
                    // The Endgame row as the request picks it ("picks": {"Endgame": "PARK FIRST"}), else
                    // TIPS FIRST, the robot's default: a volley whose last piece is out by 30 s may take the park's time.
                    .picks(new AutoKit.Picks() {
                @Override public int choice(String option) { return pickedChoice(autoClass, picks, option); }
                @Override public double seconds(String option) {
                    Object picked = picks == null ? null : picks.get(option);
                    if (picked instanceof Number) return ((Number) picked).doubleValue();
                    return option.equals(waitOption) ? waitUntil : Double.NaN;
                }
            });
            if (picks != null) {
                for (java.util.Map.Entry<String, Object> pick : picks.entrySet()) {
                    if (hasOption(autoClass, pick.getKey())) pending.add("INIT pick: " + pick.getKey() + " = " + pick.getValue());
                }
            }
            result.hasPartnerWait = waitOption != null;
            if (waitOption != null && !Double.isNaN(waitUntil)) {
                pending.add(String.format(Locale.ROOT, "partner wait \"%s\" set in INIT to %.1f s on the match clock", waitOption, waitUntil));
            }
            try {
                drive.pose = (Pose) startPose.invoke(null, rotated);
                // An Auto drawn for the real robot (RobotDesign.REAL_FRAME_IN) backed against the wall: a shorter
                // chassis that should start against it too has its start pose set that much further back on the robot.
                if (design.startBackedToWall && design.frameIn < RobotDesign.REAL_FRAME_IN) {
                    Pose p = drive.pose;
                    double back = (RobotDesign.REAL_FRAME_IN - design.frameIn) / 2;
                    drive.pose = new Pose(p.x() - back * Math.cos(p.heading()), p.y() - back * Math.sin(p.heading()), p.heading());
                }
                auto = (Command) build.invoke(null, kit, rotated);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("could not build " + result.auto, e);
            }
            prev = pedro(drive.pose);
            if (design.flapsDeploy && design.flapTowardCentre && design.flapEitherSide) {
                log.putEvent(tag() + "dual hook: an arm each side; the one facing the centre line comes down", index);
            } else if (design.flapsDeploy && design.flapTowardCentre) {
                // A one-armed hook is built with its arm on one side (mentor, 5 Oct 2026): the side that faces
                // the centre line when the robot faces the HIVE from the end of the field it starts at (the same side
                // for both alliances: one runs the Auto rotated half a turn).
                double heading = prev[1] > FieldSim.CENTRE_IN ? 1.5 * Math.PI : 0.5 * Math.PI;
                body.flapsOnly = towardCentre(prev[0], heading);
                log.putEvent(tag() + "hook built with its arm on the " + (body.flapsOnly > 0 ? "left" : "right"), index);
            }
            result.cameraDown = cameraDown;
            log.putEvent("Auto: " + result.auto + robot + " for " + alliance + (rotated ? " (rotated)" : "")
                    + (cameraDown ? ", camera down" : "")
                    + (startDelayS > 0 ? String.format(Locale.ROOT, ", starts %.1f s after PLAY", startDelayS) : ""), index);
            if (startDelayS <= 0) {
                auto.schedule();
                started = true;
            } else {
                pending.add(String.format(Locale.ROOT, "waits %.1f s after PLAY before its first card (partner timing)", startDelayS));
            }
        }

        /** Schedules the Auto once its {@link #startDelayS} has passed. */
        void startIfDue(WpiLog log, long us) throws IOException {
            if (started || now + 1e-9 < startDelayS) return;
            started = true;
            auto.schedule();
            log.putEvent(String.format(Locale.ROOT, "%sstarts at %.2f s", tag(), now), us);
        }

        /** Seconds between launch volleys: the partner timing's, else the design's. */
        double shotIntervalS() {
            return Double.isNaN(launchS) ? design.shotIntervalS : launchS;
        }

        /** Which side of a robot at {@code x} facing {@code heading} faces the centre line: +1 its left, -1 its right. */
        int towardCentre(double x, double heading) {
            return -Math.sin(heading) * (FieldSim.CENTRE_IN - x) > 0 ? 1 : -1;
        }

        /** The first robot's trace lines read as the robot's own match log writes them (AutoTrace); a second as "auto2: ". */
        String tag() {
            return index == 0 ? AutoTrace.EVENT_PREFIX : "auto" + (index + 1) + ": ";
        }

        void afterScheduler(WpiLog log, RobotResult result, boolean running, long us) throws IOException {
            if (running && started && !auto.isScheduled() && !result.finished) {
                result.finished = true;
                result.finishedAt = now;
                log.putEvent(String.format(Locale.ROOT, "%sfinished at %.2f s", tag(), now), us);
            } else if (!running && auto.isScheduled()) {
                auto.cancel();
                log.putEvent(tag() + "still running at 30 s: stopped", us);
                result.decisions.add("still running at 30 s");
            }
            if (!running) {
                spinning = false;
                firing = false;
                streaming = false;
            }
            for (String line : pending) {
                result.decisions.add(line);
                result.timeline.add(String.format(Locale.ROOT, "%5.2f %s (holds %d)", now, line, body.stored.size()));
                log.putEvent(tag() + line, us);
            }
            pending.clear();
        }

        /** While a launch command runs and the launcher is ready, one volley per interval. */
        void launcher(WpiLog log, Result result, long us) throws IOException {
            trackTurret();
            // A LaunchAll with nothing to fire still opens its gate and feeds, where the calibration says so
            // (BeldingCalibration.shortVolleysRunTheFeed): the robot has no way to know it is empty. With the gate
            // beam it opens the gate too, and the beam then ends the feed (emptyStepOver).
            if (firing && feedingAll && body.stored.isEmpty() && (shortVolleyRunsFeed() || gateBeam()) && launcherReady()
                    && Double.isNaN(activeFeedAt) && drive.speedNow <= SimDrive.FIRE_SPEED_IN_PER_S) {
                gateOpenAt = now;
                activeFeedAt = now;
            }
            if (!(firing || streaming) || !launcherReady() || body.stored.isEmpty()) return;
            // LaunchAll and LaunchOne fire as the robot's LaunchCards do: at our CELL at the robot's end of the
            // field (TurretAim.nearEndCell, TurretAimer), up or not, and from any range, once spun up and still;
            // a shot at a down CELL is a wasted preload, there for the results to show. StreamOn, which master's
            // Autos do not use, keeps firing only at the raised CELL.
            FieldSim.Rocker hive = sim.rocker(alliance);
            int aimedEnd = firing ? aimedEnd() : hive.raisedEnd();
            double[] aim = aimedEnd == 0 ? null : hive.aimPointFor(aimedEnd);
            boolean cellDown = hive.raisedEnd() != aimedEnd;
            double yawError = 0;
            if (aim != null && design.launcher == RobotDesign.Launcher.TURRET) {
                // The turret is still swinging to the CELL (RobotDesign#turretSlewRadPerS): fire once it is there.
                yawError = AdvantageScopeFrame.wrap(turretTarget(aim) - turretYaw);
            }
            if (aim != null && design.launcher != RobotDesign.Launcher.TURRET) {
                // A frame-fixed launcher: the drivetrain turns the robot to face the CELL first (or,
                // with slats that flip, to put its back to it, if that is the smaller turn). The bearing is
                // from the launcher's own axis (as the turret's is), not the robot's centre: 2.5 deg out close in.
                double[] at = pedro(drive.pose);
                double[] from = launcherAxis(at);
                double bearing = Math.atan2(aim[1] - from[1], aim[0] - from[0]);
                yawError = AdvantageScopeFrame.wrap(bearing - at[2]);
                if (design.launchesBothWays) {
                    double backError = AdvantageScopeFrame.wrap(bearing + Math.PI - at[2]);
                    boolean back = Math.abs(backError) < Math.abs(yawError);
                    if (back != body.launchingBack) {
                        body.launchingBack = back;
                        nextShotAt = Math.max(nextShotAt, now + design.flipS);
                    }
                    if (back) {
                        yawError = backError;
                        bearing += Math.PI;
                    }
                }
                if (drive.pathDone()) drive.turnToward(bearing, LOOP_S);
            }
            if (aim == null || Math.abs(yawError) >= AIM_TOLERANCE_RAD || now < nextShotAt) return;
            if (fireOnlyWhenStill && (body.speed() > 1 || body.spin() > Math.toRadians(2))) return;
            // Out of range: StreamOn holds fire (mentor review: a robot whose own CELL never rose lobbed its pieces at
            // the far CELL from home). LaunchAll does not: the robot's LaunchCards feeds whatever the range, and it
            // aims at the CELL at its own end now, never the far one.
            double[] here = pedro(drive.pose);
            if (!firing && Math.hypot(aim[0] - here[0], aim[1] - here[1]) > design.launchRangeIn) return;
            // Paths finish while the robot is still braking into their end (SimDrive.JOIN_IN): it fires
            // once nearly stopped, unless it is streaming on purpose.
            // (Not once the gate is open: the robot's feed does not stop for the robot moving.)
            if (!streaming && !design.firesOnTheMove && Double.isNaN(gateOpenAt) && drive.speedNow > SimDrive.FIRE_SPEED_IN_PER_S) return;
            // The next piece is still in the transfer (RobotDesign#transferFeedS): fire once it has arrived.
            if (now < body.stored.get(0).readyAt) return;
            if (firing && Double.isNaN(gateOpenAt)) gateOpenAt = now;
            if (firing && Double.isNaN(activeFeedAt)) activeFeedAt = now;
            // A stalled feed: the gate is open and the feeder runs its set time, but nothing reaches the wheels.
            if (firing && feedJammed) return;
            // The first piece is still on its way from the gate to the wheels.
            if (firing && now < gateOpenAt + design.gateToFirstBallS) return;
            reportTurretWait();
            boolean catapult = design.launcher == RobotDesign.Launcher.CATAPULT;
            int volley = catapult ? FieldSim.ROBOT_CAPACITY : design.launchers;
            boolean dedicated = design.dedicatedLaunchers && !catapult;
            boolean clump = catapult && design.catapultClump;
            if (clump) {
                sim.volleyNoise = new double[] {sim.random.nextGaussian(), sim.random.nextGaussian(), sim.random.nextGaussian()};
                sim.volleyResidual = design.catapultResidual;
            }
            // A catapult throws everything in its cup once a volley starts: LaunchOne on it is a whole
            // volley too (mentor review), but no new volley starts once the command has its count.
            for (int i = 0; i < volley && !body.stored.isEmpty() && (streaming || (catapult && i > 0) || shotsFired < shotTarget); i++) {
                if (dedicated) {
                    // Launcher 0 takes POLLEN, launcher 1 NECTAR: bring that kind to the front, or skip.
                    boolean wantPollen = i == 0;
                    int pick = -1;
                    for (int k = 0; k < body.stored.size() && pick < 0; k++) {
                        if ((body.stored.get(k).kind == FieldSim.Kind.POLLEN) == wantPollen) pick = k;
                    }
                    if (pick < 0) continue;
                    body.stored.add(0, body.stored.remove(pick));
                }
                double side = volley == 1 ? 0 : (i - (volley - 1) / 2.0) * (catapult ? design.catapultSideIn : 6.0);
                if (clump) {
                    // A NECTAR's width apart plus a little, so nothing starts overlapping: 2 by 2, or a
                    // triangle (3 across the bottom of the cup, 1 nested on top).
                    double pitch = 2 * FieldSim.NECTAR_RADIUS_IN + 0.2;
                    if (design.catapultCup == RobotDesign.Cup.TRIANGLE) {
                        side = i < 3 ? (i - 1) * pitch : 0;
                        sim.volleyUpIn = i < 3 ? 0 : pitch * Math.sqrt(3) / 2;
                    } else {
                        side = ((i % 2) - 0.5) * pitch;
                        sim.volleyUpIn = (i / 2) * pitch;
                    }
                }
                double[] from = body.exitPoint(side);
                double shotYaw = yawError;
                if (missesWide || wideNow || preloadsMiss()) {
                    // A missing partner: its shot leaves MISS_WIDE_IN to the side of the CELL at that range.
                    double range = Math.max(1, Math.hypot(aim[0] - from[0], aim[1] - from[1]));
                    shotYaw += Math.atan2(MISS_WIDE_IN, range);
                }
                double[] v = sim.launch(body, aim, shotYaw, side, clump ? 1.0 : catapult ? design.catapultSpread : 1.0);
                if (v == null) break;
                RobotResult rr = result.robots.get(index);
                rr.launched++;
                rr.lastShotAt = now;
                if (cellDown) {
                    rr.launchedAtDownCell++;
                    if (!downCellReported) {
                        downCellReported = true;
                        pending.add(String.format(Locale.ROOT, "LaunchAll fires at the %s CELL, which is not up: those pieces are wasted",
                                aimedEnd > 0 ? "high-end" : "low-end"));
                    }
                }
                if (missesWide && shotsFired == 0) pending.add("misses: every shot goes wide (partner timing)");
                if (wideNow && !missesWide && !wideReported) {
                    wideReported = true;
                    pending.add("misses volley " + missesVolley + ": this volley goes wide (forced fallback)");
                }
                shotsFired++;
                lastShotFiredAt = now;
                lastArc = FieldSim.arc(from, v, aim[2] - 4, 30);
                log.putEvent((index == 0 ? "" : "robot " + (index + 1) + " ") + "launcher: shot "
                        + new String[] {"left", "center", "right"}[lane], us);
                lane = (lane + 1) % 3;
            }
            sim.volleyNoise = null;
            sim.volleyUpIn = 0;
            if (lastArc != null) log.putPose3dArray(FieldSimLog.KEY_SHOT, FieldSim.trajectory(lastArc), us);
            nextShotAt = now + (catapult ? design.spinUpS : shotIntervalS());
        }

        /**
         * One step of the loop check ({@link AutoSim#loop}): {@code dy} is this step's travel along the lanes, field
         * frame. Blue's side is red's turned half a turn, so its lanes and directions turn with it.
         */
        private void loopStep(RobotResult result, double[] pose, double dy) {
            boolean blue = alliance == Alliance.BLUE;
            double x = blue ? FieldSim.FIELD_SIZE_IN - pose[0] : pose[0], y = blue ? FieldSim.FIELD_SIZE_IN - pose[1] : pose[1];
            if (blue) dy = -dy;
            int lane = Math.abs(y - FieldSim.CENTRE_IN) > LOOP_FROM_CENTRE_IN ? 0 : x >= LOOP_LANE_SPLIT_X_IN ? 1 : 2;
            if (lane != loopLane) {
                loopLane = lane;
                againstLoopIn = 0;
            }
            if (lane == 0) return;
            // Under the HIVE: left end (high y) to right end, so y falls. The outside lane: y rises.
            double against = lane == 1 ? dy : -dy;
            againstLoopIn = Math.max(0, againstLoopIn + against);
            if (againstLoopIn > LOOP_SLACK_IN) {
                result.againstLoopAt = now;
                result.againstLoopLane = lane == 1 ? "under the HIVE" : "the outside lane";
                result.timeline.add(String.format(Locale.ROOT, "%5.2f DRIVES AGAINST THE LOOP in %s at (%.1f, %.1f)", now, result.againstLoopLane, pose[0], pose[1]));
            }
        }

        void move(WpiLog log, RobotResult result, boolean running, long step, long us) throws IOException {
            before = pedro(drive.pose);
            if (pushable) shove(log, running, us);
            drive.tick(now);
            double[] pose = pedro(drive.pose);
            double vx = (pose[0] - prev[0]) / LOOP_S, vy = (pose[1] - prev[1]) / LOOP_S;
            double w = AdvantageScopeFrame.wrap(pose[2] - prev[2]) / LOOP_S;
            turnRadPerS = w;
            prev = pose;
            boolean intaking = running && intakeEnabled && !FieldSim.full(body);
            if (design.sideWallsSlideIn > 0 || design.sideWallsOutIn > 0 || design.flapsDeploy) {
                sideWalls(log, pose, Math.hypot(vx, vy), w, running, us);
            }
            if (!Double.isNaN(design.extractorSeatIn)) extractor(log, pose, running, us);
            if (design.catchScheduled) {
                double swing = LOOP_S / design.catchActuateS;
                catchOut = catchWanted ? Math.min(1, catchOut + swing) : Math.max(0, catchOut - swing);
                body.flapsFolded = design.flapsAfterStart && catchOut < 0.5;  // fixed guides stay out
            } else if (design.flapsAfterStart && design.flapsAutoFold) {
                flaps(log, pose, vx, vy, w, us);
            } else {
                body.flapsFolded = design.flapsAfterStart && now < CATCHER_DEPLOY_S;
            }
            if (design.slideMaxIn > 0 && design.catchScheduled) {
                body.slideOut = catchOut * design.slideMaxIn;
            } else if (design.slideMaxIn > 0) {
                slide(log, pose, Math.hypot(vx, vy), w, intaking, us);
            }
            int raised = sim.rocker(alliance).raisedEnd();
            if (raised != lastRaised) {
                lastRaised = raised;
                raisedSince = now;
            }
            body.set(pose[0], pose[1], pose[2], vx, vy, w, intaking);
            if (loopCheck && running && Double.isNaN(result.againstLoopAt)) loopStep(result, pose, vy * LOOP_S);
            if (Double.isNaN(result.hitHiveAt)) {
                for (double[] c : outline(pose, design, now, body.wallsOut, body.flapsOnly, body.slideOut, body.flapsFolded)) {
                    if (FieldSim.inHiveFrame(c[0], c[1])) {
                        result.hitHiveAt = now;
                        log.putEvent(tag() + "drives into the HIVE frame", us);
                result.timeline.add(String.format(Locale.ROOT, "%5.2f drives into the HIVE frame at (%.1f, %.1f) heading %.0f", now, pose[0], pose[1], Math.toDegrees(pose[2])));
                        break;
                    }
                }
            }
            if (Double.isNaN(result.hitFlowerAt) && sim.hitsFlower(pose[0], pose[1], pose[2], design.frameIn, design.frameWidthIn)) {
                result.hitFlowerAt = now;
                log.putEvent(tag() + "drives into a FLOWER", us);
                result.timeline.add(String.format(Locale.ROOT, "%5.2f drives into a FLOWER at (%.1f, %.1f) heading %.0f", now, pose[0], pose[1], Math.toDegrees(pose[2])));
            }
            // The walls (mentor review, 7 Oct 2026: a turn beside a wall swung the corners through it, and nothing said
            // so). The simulator does not stop the robot at a wall; a corner or V tip beyond one by more than the slack
            // (the start touches a wall on purpose) is a problem, like the HIVE frame.
            if (Double.isNaN(result.hitWallAt)) {
                for (double[] c : outline(pose, design, now, body.wallsOut, body.flapsOnly, body.slideOut, body.flapsFolded)) {
                    if (c[0] < -WALL_SLACK_IN || c[0] > FieldSim.FIELD_SIZE_IN + WALL_SLACK_IN
                            || c[1] < -WALL_SLACK_IN || c[1] > FieldSim.FIELD_SIZE_IN + WALL_SLACK_IN) {
                        result.hitWallAt = now;
                        log.putEvent(tag() + "drives into a wall", us);
                        result.timeline.add(String.format(Locale.ROOT, "%5.2f drives into a wall: corner (%.1f, %.1f) at (%.1f, %.1f) heading %.0f",
                                now, c[0], c[1], pose[0], pose[1], Math.toDegrees(pose[2])));
                        break;
                    }
                }
            }
            if (step == 0) result.illegalStart = startProblem(pose);
            if (running && Double.isNaN(result.crossedAt)) {
                for (double[] c : outline(pose, design, now, body.wallsOut, body.flapsOnly, body.slideOut, body.flapsFolded)) {
                    boolean over = alliance == Alliance.BLUE ? c[0] < FieldSim.CENTRE_IN : c[0] > FieldSim.CENTRE_IN;
                    if (over) {
                        result.crossedAt = now;
                        log.putEvent(tag() + "G402: reaches into the other alliance's half", us);
                        result.timeline.add(String.format(Locale.ROOT, "%5.2f G402 corner (%.2f, %.2f), pose (%.2f, %.2f, %.1f deg)", now, c[0], c[1], pose[0], pose[1], Math.toDegrees(pose[2])));
                        break;
                    }
                }
            }

            robot.putPose(log, pose[0], pose[1], pose[2], us);
            if (drive.current != lastPath || step == 0) {
                // Logged on the first loop too, so a robot that never drives still has the key.
                lastPath = drive.current;
                log.putPose2dArray(robot.activePath,
                        lastPath == null ? new double[0] : packed(lastPath), us);
            }
            log.put(keyPrefix + "/Launcher/Spinning", spinning, us);
            log.put(keyPrefix + "/Intake/On", intaking, us);
            if (step % 5 == 0) log.putPose3dArray(keyPrefix + "/Intake/Zone", intakeZone(pose, intaking), us);
            if (step % 10 == 0) result.poses.add(pose);
        }

        /**
         * Where the intake takes a piece (FieldSim.inIntake), as a closed outline on the tiles, for
         * AdvantageScope to draw as a trajectory: its width (24 in for a catcher) and its reach in front
         * of the frame. Empty while the intake is off or full.
         */
        double[] intakeZone(double[] pose, boolean on) {
            if (!on) return new double[0];
            double mouth = design.frameIn / 2 + design.intakeReachIn + body.slideOut, w = design.intakeWidthIn / 2;
            // Drawn for a POLLEN (FieldSim.inIntake): touching the face, or up to 3 in out.
            double reach = design.intakeOnContact ? FieldSim.POLLEN_RADIUS_IN + FieldSim.INTAKE_CONTACT_SLACK_IN : 3;
            double near = mouth - 2, far = mouth + reach, sign = design.intakeAtBack ? -1 : 1;
            double c = Math.cos(pose[2]), sn = Math.sin(pose[2]);
            List<double[]> pts = new ArrayList<>();
            for (double[] k : new double[][] {{near, -w}, {far, -w}, {far, w}, {near, w}, {near, -w}}) {
                double lx = sign * k[0], ly = k[1];
                pts.add(new double[] {pose[0] + lx * c - ly * sn, pose[1] + lx * sn + ly * c, 0.5});
            }
            return FieldSim.trajectory(pts);
        }

        /** Our CELL's TIPs started so far, as the robot's {@code HiveTracker.tipsStarted()} counts them. */
        int wallTipsSeen;
        /** When the last one started; NaN once the walls have answered it. */
        double wallTipAt = Double.NaN;
        double tipStartedAt = Double.NaN;
        /** Which wall the last TIP's spill falls toward: true for the far one (high y). */
        boolean wallSpillHighY;
        /** Whether the walls are going out (true) or in, and when they were last sent out. */
        boolean wallsWanted;
        /** Whether the robot has stopped with its hook down since it last swung down (it lifts on the next move). */
        boolean hookStopped;
        /** Whether the Auto holds the hook down (HookDown, until HookUp): sideWalls' own reasons do not lift it. */
        boolean hookHeld;
        double wallsSentAt = Double.NaN;

        /**
         * The side walls (RobotDesign#sideWallsSlideIn), run by the robot rather than the Auto
         * (mentor, 5 Oct 2026). Out RobotDesign#sideWallsDeployS after our CELL starts to TIP, once the
         * spill is on the tiles (G409), if the robot is near the HIVE and has room; they stay out while
         * it gathers the spill, and come in once it holds 4 (G407), drives off fast or starts to turn
         * (out, the robot is 24 in long; turning, its corners swing over the centre line, and they
         * take RobotDesign#sideWallsTravelS to come in), leaves the HIVE, or
         * {@link #WALLS_HOLD_S} later. They slide at RobotDesign#sideWallsTravelS. Logged as
         * {@code SideWalls/Out} (0 in to 1 out) and as component poses that slide the walls of the
         * {@code BIOBUZZ Robot (side walls)} model.
         */
        void sideWalls(WpiLog log, double[] pose, double speed, double turnRate, boolean running, long us) throws IOException {
            FieldSim.Rocker rocker = sim.rocker(alliance);
            int started = rocker.tipsStarted;
            if (started > wallTipsSeen) {
                wallTipsSeen = started;
                wallTipAt = now;
                tipStartedAt = now;
                // The CELL that was up comes down: its spill falls toward the wall at that end (mid-swing
                // raisedEnd() says neither).
                wallSpillHighY = rocker.fallingEnd() > 0;
            }
            boolean near = Math.hypot(pose[0] - FieldSim.CENTRE_IN, pose[1] - FieldSim.CENTRE_IN) < WALLS_NEAR_HIVE_IN;
            String guides = design.flapsDeploy ? "hook" : "side walls";
            boolean hookWaits = design.flapsDeploy && speed > HOOK_LOWER_IN_PER_S && now - wallTipAt < HOOK_LATEST_S;
            if (!Double.isNaN(wallTipAt) && now - wallTipAt >= design.sideWallsDeployS && !hookWaits) {
                boolean tooLate = design.flapsDeploy && speed > HOOK_LOWER_IN_PER_S;
                wallTipAt = Double.NaN;
                // A hook comes down only where the spill lands: not for a TIP whose spill falls at the other end,
                // nor where its arm would be on the outside, away from the centre line.
                boolean spillHere = !design.flapsDeploy || (pose[1] > FieldSim.CENTRE_IN) == wallSpillHighY;
                if (design.flapEitherSide && body.wallsOut == 0) body.flapsOnly = towardCentre(pose[0], pose[2]);
                boolean armInside = !design.flapTowardCentre || towardCentre(pose[0], pose[2]) == body.flapsOnly;
                if (running && !wallsWanted && near && spillHere && !tooLate && !FieldSim.full(body)) {
                    if (!armInside) {
                        log.putEvent(tag() + "hook stays up: its arm would be on the side away from the centre line", us);
                    } else {
                        wallsWanted = true;
                        hookStopped = false;
                        wallsSentAt = now;
                        log.putEvent(tag() + guides + (design.flapsDeploy ? " down" : " out") + ": our CELL started to TIP "
                                + String.format(java.util.Locale.ROOT, "%.1f", now - tipStartedAt) + " s ago", us);
                    }
                }
            }
            if (wallsWanted) {
                hookStopped |= body.wallsOut >= 1 && speed < HOOK_STILL_IN_PER_S;
                String why = !running ? "AUTO ended"
                        : hookHeld ? null
                        : FieldSim.full(body) ? "holding 4"
                        : !near ? "left the HIVE"
                        : speed > (design.flapsDeploy && hookStopped ? HOOK_STILL_IN_PER_S : WALLS_DRIVE_OFF_IN_PER_S) ? "driving off"
                        // A hook still sliding to its spot may turn a little on the way.
                        : Math.abs(turnRate) > WALLS_TURN_RAD_PER_S && (!design.flapsDeploy || hookStopped) ? "turning"
                        : now - wallsSentAt > WALLS_HOLD_S ? "spill gathered" : null;
                if (why != null) {
                    wallsWanted = false;
                    hookHeld = false;
                    log.putEvent(tag() + guides + (design.flapsDeploy ? " up: " : " in: ") + why, us);
                }
            }
            double step = LOOP_S / design.sideWallsTravelS;
            double before = body.wallsOut;
            body.wallsOut = wallsWanted ? Math.min(1, before + step) : Math.max(0, before - step);
            if (body.wallsOut != before || !wallsLogged) putWalls(log, us);
        }

        boolean wallsLogged;

        /** The slide intake goes out only while the robot drives slower than this ... */
        static final double SLIDE_DRIVE_IN_PER_S = 25;
        /** ... and turns slower than this. */
        static final double SLIDE_TURN_RAD_PER_S = 0.6;

        /**
         * The slide intake (RobotDesign#slideMaxIn), run by the robot: out while it intakes, nearly still, with no FLOWER
         * extractor down, as far as it can go without the head reaching over the centre line (G402), into a wall or the
         * HIVE frame; back otherwise, at RobotDesign#slideSpeedInPerS. Logged as {@code Intake/SlideOut} (in).
         */
        void slide(WpiLog log, double[] pose, double speed, double turnRate, boolean intaking, long us) throws IOException {
            double target = 0;
            if (intaking && now >= CATCHER_DEPLOY_S && speed < SLIDE_DRIVE_IN_PER_S && Math.abs(turnRate) < SLIDE_TURN_RAD_PER_S
                    && body.extractorDown <= 0 && !extractorWanted) {
                for (double e = design.slideMaxIn; e > 0; e -= 0.5) {
                    if (slideClear(pose, e)) {
                        target = e;
                        break;
                    }
                }
            }
            double step = design.slideSpeedInPerS * LOOP_S, before = body.slideOut;
            body.slideOut = before < target ? Math.min(target, before + step) : Math.max(target, before - step);
            if (body.slideOut != before || !slideLogged) {
                slideLogged = true;
                log.put(keyPrefix + "/Intake/SlideOut", body.slideOut, us);
            }
        }

        boolean slideLogged;
        /** RobotDesign#catchScheduled: what the Auto asked for (CatchOut / CatchIn) and how far out they are, 0 to 1. */
        boolean catchWanted;
        double catchOut;
        /** Which CELL is up (FieldSim.Rocker#raisedEnd) and since when: TipOverdue. */
        int lastRaised;
        double raisedSince;
        static final double TIP_OVERDUE_S = 7.0;

        /** Flaps fold for whatever they would reach this soon at the robot's speed and turn rate ... */
        static final double FLAP_LOOKAHEAD_S = 0.4;
        /** ... and come back out once clear for this long. */
        static final double FLAP_UNFOLD_S = 0.3;
        double flapsClearSince = Double.NaN;

        /**
         * Folding flaps (RobotDesign#flapsAfterStart), run by the robot: folded at START, out from CATCHER_DEPLOY_S, and
         * folded again whenever, out, they would reach over the centre line (G402), into a wall or the HIVE frame, now or
         * {@link #FLAP_LOOKAHEAD_S} ahead, or while the FLOWER extractor is down; out again {@link #FLAP_UNFOLD_S} after
         * that clears. A guess at a robot that knows its pose: nothing like it is drawn. Logged as {@code Flaps/Folded}.
         */
        void flaps(WpiLog log, double[] pose, double vx, double vy, double w, long us) throws IOException {
            double[] ahead = {pose[0] + vx * FLAP_LOOKAHEAD_S, pose[1] + vy * FLAP_LOOKAHEAD_S, pose[2] + w * FLAP_LOOKAHEAD_S};
            boolean blocked = now < CATCHER_DEPLOY_S || body.extractorDown > 0 || extractorWanted
                    || flapsReach(pose) || flapsReach(ahead);
            boolean was = body.flapsFolded;
            if (blocked) {
                body.flapsFolded = true;
                flapsClearSince = Double.NaN;
            } else {
                if (Double.isNaN(flapsClearSince)) flapsClearSince = now;
                if (now - flapsClearSince >= FLAP_UNFOLD_S) body.flapsFolded = false;
            }
            if (body.flapsFolded != was || !flapsLogged) {
                flapsLogged = true;
                log.put(keyPrefix + "/Flaps/Folded", body.flapsFolded, us);
            }
        }

        boolean flapsLogged;

        /** Whether the robot at {@code pose} with its flaps out reaches over the centre line, a wall or into the HIVE frame. */
        private boolean flapsReach(double[] pose) {
            for (double[] c : outline(pose, design, now, body.wallsOut, body.flapsOnly, body.slideOut, false)) {
                if (alliance == Alliance.BLUE ? c[0] < FieldSim.CENTRE_IN : c[0] > FieldSim.CENTRE_IN) return true;
                if (c[0] < WALL_SLACK_IN || c[1] < WALL_SLACK_IN || c[0] > FieldSim.FIELD_SIZE_IN - WALL_SLACK_IN
                        || c[1] > FieldSim.FIELD_SIZE_IN - WALL_SLACK_IN) return true;
                if (FieldSim.inHiveFrame(c[0], c[1])) return true;
            }
            return false;
        }

        /** Whether the slide's head, {@code e} out, stays on our half, inside the walls and out of the HIVE frame. */
        private boolean slideClear(double[] pose, double e) {
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
            double lx = (design.intakeAtBack ? -1 : 1) * (design.frameIn / 2 + design.intakeReachIn + e);
            for (double f = -1; f <= 1.0001; f += 0.5) {
                double ly = f * design.intakeWidthIn / 2;
                double x = pose[0] + lx * c - ly * s, y = pose[1] + lx * s + ly * c;
                if (alliance == Alliance.BLUE ? x < FieldSim.CENTRE_IN : x > FieldSim.CENTRE_IN) return false;
                if (x < 0 || y < 0 || x > FieldSim.FIELD_SIZE_IN || y > FieldSim.FIELD_SIZE_IN) return false;
                if (FieldSim.inHiveFrame(x, y)) return false;
            }
            return true;
        }

        /** How far ahead of the face a FLOWER's centre may be for the extractor to come down on the approach. */
        static final double EXTRACTOR_DEPLOY_AHEAD_IN = 18;
        /** How far off the robot's centre line that FLOWER may be. */
        static final double EXTRACTOR_DEPLOY_ASIDE_IN = 6;
        boolean extractorWanted, extractorBlocked;
        /** The robot's turn rate in the last loop, rad/s ({@link #move}): master's stick waits for a steady turn. */
        double turnRadPerS;
        /** Draws each seat's lateral error (RobotDesign#seatErrorIn), apart from the field's random so nothing else moves. */
        private java.util.Random seatErrors;
        /** RobotDesign#fullSenseDelayS / fullSenseMissChance: when this filling began, whether it goes unnoticed. */
        private double fullSince = Double.NaN;
        private boolean fullMissed;
        private java.util.Random fullMisses;

        /** IntakeFull as the robot's sensor sees it: late by fullSenseDelayS, and sometimes not at all. */
        private boolean fullSensed() {
            if (!design.countsPieces || !FieldSim.full(body)) {
                fullSince = Double.NaN;
                return false;
            }
            if (Double.isNaN(fullSince)) {
                fullSince = now;
                if (fullMisses == null) fullMisses = new java.util.Random(seed * 1_000_033L + index);
                fullMissed = fullMisses.nextDouble() < design.fullSenseMissChance;
                if (fullMissed) pending.add("sensor: full not noticed");
            }
            return !fullMissed && now - fullSince >= design.fullSenseDelayS - 1e-9;
        }

        /** How far past the seat a FLOWER may be, and how far aside, for the extractor to count as still on it. */
        static final double EXTRACTOR_SEATED_SLACK_IN = 6;  // the block's tip clear of the FLOWER's footprint before it lifts
        static final double EXTRACTOR_SEATED_ASIDE_IN = 4;
        /**
         * How near a FLOWER's seat the current path's end must be for the extractor to come down on the way there:
         * this much short of the seat (the approach point, where the turn in finishes) to this much past it.
         */
        static final double EXTRACTOR_PATH_END_SHORT_IN = 12;
        static final double EXTRACTOR_PATH_END_PAST_IN = 6;
        /** ... and the path's end heading must point at that FLOWER within this (the row sweep ends near the far FLOWER, facing past it). */
        static final double EXTRACTOR_PATH_END_FACING_DEG = 20;
        /** A FLOWER nearer the face than the seat plus this is under the block's swing: it cannot come down onto it. */
        static final double EXTRACTOR_BLOCKED_PAST_IN = 2;

        /**
         * The FLOWER extractor (RobotDesign#extractorSeatIn), run by the robot rather than the Auto, like the side
         * walls. Down as soon as the path being driven ends at a FLOWER's seat (so it is down before the turn in
         * finishes; mentor review, 7 Oct 2026), or while a FLOWER is ahead of the face (within
         * {@link #EXTRACTOR_DEPLOY_AHEAD_IN}, near the centre line), as long as the robot has room for pieces.
         * Never lifted while a FLOWER is still in its seat zone (it would lift through the FLOWER; the route backs
         * straight out first), and up once clear with nothing ahead, or full, or AUTO over. It swings in
         * RobotDesign#extractorDeployS; a FLOWER gives up pieces only while it is down and seated
         * (FieldSim.inIntake). Logged as {@code Extractor/Down} (0 up to 1 down) and as the CAD model's component
         * pose ({@link #putShape}). A real robot needs the same behaviour, in the Auto or in the subsystem; the
         * generated Autos do not carry an action for it yet.
         */
        void extractor(WpiLog log, double[] pose, boolean running, long us) throws IOException {
            boolean flowerAhead = false, seated = false, pathToFlower = false, inTheWay = false;
            double c = Math.cos(pose[2]), s = Math.sin(pose[2]);
            double face = design.frameIn / 2, seat = face + design.extractorSeatIn;
            double[] end = drive.pathEnd();
            double[] range = design.extractorLateralRange();
            for (double[] flower : sim.flowers) {
                double lx = (flower[0] - pose[0]) * c + (flower[1] - pose[1]) * s;
                double ly0 = -(flower[0] - pose[0]) * s + (flower[1] - pose[1]) * c;
                double ly = ly0 - Math.max(range[0], Math.min(range[1], ly0));  // off the extractor's reach (0 inside it)
                if (design.intakeAtBack) lx = -lx;
                // An extractor off the centre line, or a wide one: where the FLOWER would be for one on the centre line,
                // seen from the path's end, the nearest point of its reach.
                double aside = 0;
                if (end != null) {
                    double ec = Math.cos(end[2]), es = Math.sin(end[2]);
                    aside = Math.max(range[0], Math.min(range[1], -(flower[0] - end[0]) * es + (flower[1] - end[1]) * ec));
                }
                double[] f = end == null || aside == 0 ? flower
                        : new double[] {flower[0] + aside * Math.sin(end[2]), flower[1] - aside * Math.cos(end[2])};
                if (lx > face && lx < face + EXTRACTOR_DEPLOY_AHEAD_IN && Math.abs(ly) < EXTRACTOR_DEPLOY_ASIDE_IN) flowerAhead = true;
                if (lx > face - 1 && lx < seat + EXTRACTOR_SEATED_SLACK_IN && Math.abs(ly) < EXTRACTOR_SEATED_ASIDE_IN) seated = true;
                if (lx > face - 1 && lx < seat + EXTRACTOR_BLOCKED_PAST_IN && Math.abs(ly) < EXTRACTOR_SEATED_ASIDE_IN) inTheWay = true;
                if (end != null) {  // a finished path still counts until the next one starts (no flicker between the two legs in)
                    double beyond = Math.hypot(f[0] - end[0], f[1] - end[1]) - seat;
                    double facing = AdvantageScopeFrame.wrap(Math.atan2(f[1] - end[1], f[0] - end[0]) - end[2]);
                    if (design.intakeAtBack) facing = AdvantageScopeFrame.wrap(facing + Math.PI);
                    if (beyond > -EXTRACTOR_PATH_END_PAST_IN && beyond < EXTRACTOR_PATH_END_SHORT_IN
                            && Math.abs(Math.toDegrees(facing)) < EXTRACTOR_PATH_END_FACING_DEG) pathToFlower = true;
                }
            }
            // Down on the way in whether or not the robot has room (mentor, 7 Oct 2026: deploy it before you get there,
            // then drive into it): the FLOWER's pieces stay in it until a shot makes room (FieldSim.hasRoom).
            // Only a path to a FLOWER brings it down: merely passing one (the far FLOWER at the end of the row sweep)
            // used to drop it and then count it blocked, 7 Oct 2026.
            boolean forFlower = (body.extractorDown > 0 && seated) || (running && pathToFlower);
            boolean want = forFlower;
            // It cannot swing down onto a FLOWER already at the face: the block lands on it. Down only if it was down
            // before the robot got there; otherwise it stays where it is and takes nothing (FieldSim.inIntake).
            boolean blocked = forFlower && inTheWay && body.extractorDown < 1;
            if (blocked != extractorBlocked) {
                extractorBlocked = blocked;
                if (blocked) log.putEvent(tag() + "extractor blocked: at the FLOWER before it was down", us);
            }
            if (want != extractorWanted) {
                extractorWanted = want;
                // this seat's lateral error (RobotDesign#seatErrorIn)
                if (want && design.seatErrorIn > 0) {
                    if (seatErrors == null) seatErrors = new java.util.Random(seed * 1_000_003L + index);
                    body.seatErrorIn = (2 * seatErrors.nextDouble() - 1) * design.seatErrorIn;
                    log.putEvent(tag() + String.format(Locale.ROOT, "seat error %.1f in", body.seatErrorIn), us);
                }
                log.putEvent(tag() + "extractor " + (want ? "down: driving to a FLOWER"
                        : !running ? "up: AUTO ended" : "up: leaving the FLOWER"), us);
            }
            double step = LOOP_S / design.extractorDeployS;
            double before = body.extractorDown;
            body.extractorDown = blocked ? before : want ? Math.min(1, before + step) : Math.max(0, before - step);
            if (body.extractorDown != before) {
                log.put(keyPrefix + "/Extractor/Down", body.extractorDown, us);
                putShape(log, us);
            }
        }

        /** The walls' slide as AdvantageScope component poses: left wall, right wall, robot frame, metres. */
        void putWalls(WpiLog log, long us) throws IOException {
            wallsLogged = true;
            putShape(log, us);
            double x = body.wallsOut * design.sideWallsSlideIn * AdvantageScopeFrame.METERS_PER_INCH;
            double y = body.wallsOut * design.sideWallsOutIn * AdvantageScopeFrame.METERS_PER_INCH;
            log.put(keyPrefix + "/SideWalls/Out", body.wallsOut, us);
            log.putPose3dArray(keyPrefix + "/SideWalls/Components", new double[] {x, y, 0, 1, 0, 0, 0, x, -y, 0, 1, 0, 0, 0}, us);
        }

        /**
         * Which of {@code BIOBUZZ Robot (match shapes)}'s components to show ({@link BodyShape#MATCH}),
         * and how: the chassis (for any design without a shape there, the plain 18 in one) and a hook,
         * swung up as far as it is ({@code SideWalls/Out}: 0 stowed, 1 down).
         */
        void putShape(WpiLog log, long us) throws IOException {
            if (cadModel(design.name)) {
                // The whole-robot model built from the CAD (cad/advantagescope/Robot_BIOBUZZ): the turret turned to the
                // CELL while the launcher is spinning (to the nearest degree, so a still robot writes nothing), and the
                // FLOWER stick swung out as far as the extractor is down.
                double down = body == null ? 0 : body.extractorDown;
                double yaw = Math.toRadians(Math.round(Math.toDegrees(AdvantageScopeFrame.wrap(turretYaw))));
                double key = down + 1000 * yaw;
                if (key == shapeLogged) return;
                shapeLogged = key;
                double[] components = cadComponents(down, yaw);
                log.putPose3dArray(keyPrefix + "/BodyShape/Components", components, us);
                return;
            }
            double out = body == null ? 0 : body.wallsOut;
            if (out == shapeLogged) return;
            shapeLogged = out;
            int side = body == null || body.flapsOnly == 0 ? 1 : body.flapsOnly;
            int hook = design.flapsDeploy ? BodyShape.matchHook(design.name, side) : -1;
            double[] poses = RobotAssets.hookComponent(BodyShape.matchComponent(design.name), hook, 1 - out, design.frameIn);
            // A dual hook: the other one stays stowed.
            if (design.flapsDeploy && design.flapEitherSide) RobotAssets.swing(poses, BodyShape.matchHook(design.name, -side), 1, design.frameIn);
            log.putPose3dArray(keyPrefix + "/BodyShape/Components", poses, us);
        }

        double shapeLogged = -1;

        /** The robot standing where it is, for the disabled time before and after the run. */
        void putStill(WpiLog log, long us) throws IOException {
            putShape(log, us);
            if ((design.sideWallsSlideIn > 0 || design.sideWallsOutIn > 0) && body != null) putWalls(log, us);
            double[] pose = pedro(drive.pose);
            robot.putPose(log, pose[0], pose[1], pose[2], us);
            log.put(keyPrefix + "/Launcher/Spinning", false, us);
            log.put(keyPrefix + "/Intake/On", false, us);
            log.putPose3dArray(keyPrefix + "/Intake/Zone", new double[0], us);
        }

        /**
         * A {@link #pushable} robot that is not driving, overlapped by a robot of its alliance that has already moved this
         * step: moved along that robot's step (or away from its centre, if it only turned) until they no longer overlap,
         * kept inside the field, and the pusher slowed for its next step ({@link AutoSim#PUSH_SPEED_FRACTION}).
         */
        private void shove(WpiLog log, boolean running, long us) throws IOException {
            boolean pushedNow = false;
            if (running && drive.current == null) {
                for (Bot o : bots) {
                    if (o == this || o.alliance != alliance || o.pushable || o.before == null || o.index > index) continue;
                    if (!overlap(o, this)) continue;
                    double[] at = pedro(o.drive.pose), me = pedro(drive.pose);
                    double dx = at[0] - o.before[0], dy = at[1] - o.before[1], step = Math.hypot(dx, dy);
                    if (step < 1e-6) {
                        dx = me[0] - at[0];
                        dy = me[1] - at[1];
                        step = Math.hypot(dx, dy);
                        if (step < 1e-6) continue;
                    }
                    double ux = dx / step, uy = dy / step, limit = Math.max(step, 0.5) + 1;
                    Pose from = drive.pose;
                    for (double moved = 0; moved < limit && overlap(o, this); moved += PUSH_STEP_IN) {
                        Pose p = drive.pose;
                        drive.pose = new Pose(p.x() + ux * PUSH_STEP_IN, p.y() + uy * PUSH_STEP_IN, p.heading());
                    }
                    // A wall stops it: whatever reaches past one comes back, and a pinned robot stays overlapped.
                    double[] q = pedro(drive.pose);
                    double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
                    for (double[] c : corners(q, design)) {
                        minX = Math.min(minX, c[0]);
                        maxX = Math.max(maxX, c[0]);
                        minY = Math.min(minY, c[1]);
                        maxY = Math.max(maxY, c[1]);
                    }
                    double backX = minX < 0 ? -minX : maxX > FieldSim.FIELD_SIZE_IN ? FieldSim.FIELD_SIZE_IN - maxX : 0;
                    double backY = minY < 0 ? -minY : maxY > FieldSim.FIELD_SIZE_IN ? FieldSim.FIELD_SIZE_IN - maxY : 0;
                    drive.pose = new Pose(q[0] + backX, q[1] + backY, q[2]);
                    double moved = Math.hypot(drive.pose.x() - from.x(), drive.pose.y() - from.y());
                    if (moved <= 0) continue;
                    pushedNow = true;
                    own.pushedIn += moved;
                    own.pushEndedAt = now;
                    o.own.pushingS += LOOP_S;
                    o.drive.slow(LOOP_S * (1 - PUSH_SPEED_FRACTION));
                    if (!pushedLastStep) {
                        if (Double.isNaN(own.pushStartedAt)) own.pushStartedAt = now;
                        String line = String.format(Locale.ROOT, "%5.2f pushed by robot %d (%s), from (%.1f, %.1f)",
                                now, o.index + 1, o.alliance, from.x(), from.y());
                        own.timeline.add(line);
                        o.own.timeline.add(String.format(Locale.ROOT, "%5.2f pushes robot %d (%s) at (%.1f, %.1f)",
                                now, index + 1, alliance, from.x(), from.y()));
                        log.putEvent(tag() + "pushed by robot " + (o.index + 1), us);
                    }
                }
            }
            if (pushedLastStep && !pushedNow) {
                own.timeline.add(String.format(Locale.ROOT, "%5.2f the push ends at (%.1f, %.1f): moved %.1f in since %.2f s",
                        now, drive.pose.x(), drive.pose.y(), own.pushedIn, own.pushStartedAt));
            }
            pushedLastStep = pushedNow;
        }

        /** LEAVE and AUTO PARK, from where the robot is as AUTO ends. */
        void judge(RobotResult result) {
            double[] pose = pedro(drive.pose);
            double[] zone = FieldSim.loadingZone(alliance);
            boolean touchesWall = false;
            boolean inZone = false;
            for (double[] c : corners(pose, design)) {
                touchesWall |= c[0] < 0.25 || c[1] < 0.25 || c[0] > FieldSim.FIELD_SIZE_IN - 0.25
                        || c[1] > FieldSim.FIELD_SIZE_IN - 0.25;
                inZone |= c[0] > zone[0] && c[0] < zone[1] && c[1] > zone[2] && c[1] < zone[3];
            }
            result.leave = !touchesWall;
            result.park = inZone;
        }

        // ---- What the Auto may ask for -----------------------------------------------------------

        /** Every command and trigger name the Auto Builder's Autos use, backed by the simulation. */
        private AutoRegistry registry() {
            return new AutoRegistry()
                    .holdTimeLimitsWhile(() -> firing && !Double.isNaN(activeFeedAt))
                    // A volley, with master's typical and last-piece times: the endgame guard goes for
                    // the next one when its last piece can be out before AUTO ends (AutoKit.guarded).
                    .volley("LaunchAll", VOLLEY_PLANNED_S, Math.min(VOLLEY_PLANNED_S, AutoRegistration.LAUNCH_ALL_LAST_PIECE_S),
                            () -> launch(Integer.MAX_VALUE), launchApproach)
                    // The robot's LaunchAllAimed (AimedVolley), fired where the robot parked: no park after it, its
                    // last piece by 30 s. A turret design aims every launch at the CELL at the robot's end already,
                    // and a locked one fires from home, as the robot's falls back to.
                    .parkedVolley("LaunchAllAimed", VOLLEY_PLANNED_S, Math.min(VOLLEY_PLANNED_S, AutoRegistration.LAUNCH_ALL_LAST_PIECE_S),
                            () -> launch(Integer.MAX_VALUE))
                    .command("ShootAll", 3.0, () -> launch(Integer.MAX_VALUE))
                    .command("LaunchOne", 0.5, () -> launch(1))
                    // The robot's LaunchOneAimed: one piece with the turret on the CELL at the robot's end, ending at its
                    // counted shot with LaunchCards.launchOneAimedFeedS its backstop. A robot whose turret cannot aim
                    // (the locked designs) refuses, as the robot's does, and keeps the piece.
                    .command("LaunchOneAimed", LaunchCards.launchOneAimedFeedS, this::launchOneAimed)
                    // The robot's CatchNectar: the intake on until whoever runs the card ends it.
                    .command("CatchNectar", 2.0, this::catchNectar)
                    // The robot's CallNectar: the indicator light only, which the human player watches (callingNectar).
                    .command("CallNectar", 0.1, () -> Commands.instant(() -> callingNectar = true))
                    .command("CollectSeen", 2.0, this::collectSeen)
                    .command("SpinUp", 0.1, () -> Commands.instant(this::spinUp))
                    .command("SpinDown", 0.1, () -> Commands.instant(() -> spinning = false))
                    .command("StreamOn", 0.1, () -> Commands.instant(() -> {
                        spinUp();
                        fireStepBegins();
                        streaming = true;
                        nextShotAt = Math.max(nextShotAt, now);
                    }))
                    .command("StreamOff", 0.1, () -> Commands.instant(() -> streaming = false))
                    .command("IntakeOn", 0.1, () -> Commands.instant(() -> intakeEnabled = true))
                    .command("IntakeOff", 0.1, () -> Commands.instant(() -> intakeEnabled = false))
                    // A flow-through intake's back gate (RobotDesign#flowThrough; a what-if): nothing on another design.
                    .command("GateOpen", 0.1, () -> Commands.instant(() -> body.gateOpen = design.flowThrough))
                    .command("GateClose", 0.1, () -> Commands.instant(() -> body.gateOpen = false))
                    .command("SetDown", 1.5, this::setDown)
                    .command("Outtake", 1.0, this::outtake)
                    // The hook from the Auto (mentor, 5 Oct 2026), next to the TIP-triggered swing in sideWalls:
                    // down until HookUp, whatever the robot does meanwhile; done once it has finished swinging.
                    .command("HookDown", RobotDesign.standard().sideWallsTravelS, () -> hook(true))
                    .command("HookUp", RobotDesign.standard().sideWallsTravelS, () -> hook(false))
                    // RobotDesign#catchScheduled: the flaps (and slide) out for a catch and back in.
                    .command("CatchOut", 1.0, () -> catchCard(true))
                    .command("CatchIn", 1.0, () -> catchCard(false))
                    // The robot's grabs (master's AutoRegistration, typical times and all): the endgame guard never
                    // cuts one, and does not start one unless it and the park fit.
                    .grab("PickFlower", typical("PICK_FLOWER", AutoRegistration.PICK_FLOWER_TYPICAL_S), this::pickFlower, grabApproach)
                    // The robot's PickFlowerLaunch (the super FLOWER pick, SuperFlowerPick): the pick, streaming the
                    // load and the FLOWER's pieces as they come in, a volley with master's planned times.
                    .volley("PickFlowerLaunch", AutoRegistration.PICK_FLOWER_LAUNCH_TYPICAL_S,
                            AutoRegistration.PICK_FLOWER_LAUNCH_LAST_PIECE_S, this::pickFlowerLaunch, grabApproach)
                    .grab("GardenGather", typical("GARDEN_GATHER", AutoRegistration.GARDEN_GATHER_TYPICAL_S), this::gardenGather, grabApproach)
                    // A row of loose pieces on the tiles ahead (a partner's preloads left for us, doc/three-tips.md):
                    // sim only, the robot has no such card.
                    .grab("SweepRow", SWEEP_ROW_REACH_IN / sweepRowSpeedInPerS, this::sweepRow)
                    // Our NECTAR lying in the LOADING ZONE (the human player's drop after a TIP): a grab, so the endgame
                    // guard never cuts it and plans with master's typical time. A placeholder on the robot
                    // (AutoRegistration.PLACEHOLDERS): only the simulator runs it.
                    .grab("PickNectar", typical("PICK_NECTAR", AutoRegistration.PICK_NECTAR_TYPICAL_S), this::pickNectar)
                    .trigger("IntakeFull", this::fullSensed)
                    .trigger("SuperPickAll", () -> superPickAll)
                    // The robot's NectarIn: the lane holds a NECTAR of our own alliance.
                    .trigger("NectarIn", () -> {
                        FieldSim.Kind ours = alliance == Alliance.BLUE ? FieldSim.Kind.BLUE_NECTAR : FieldSim.Kind.RED_NECTAR;
                        for (FieldSim.Piece held : body.stored) if (held.kind == ours) return true;
                        return false;
                    })
                    // What the robot holds is worth 4 POLLEN or more, a NECTAR counting its weight (mentor, 8 Oct 2026:
                    // "2 nectar 1 P ... would have been enough"). Needs a sensor that tells NECTAR from POLLEN.
                    .trigger("HeldWorth4", () -> design.countsPieces
                            && body.stored.stream().mapToDouble(p -> sim.weight(p.kind)).sum() >= 4 - 1e-9)
                    .trigger("LauncherReady", this::launcherReady)
                    .triggerSince("Tip", () -> {
                        FieldSim.Rocker hive = sim.rocker(alliance);
                        int before = hive.tipsStarted - (hive.state() == HiveState.TRANSITION ? 1 : 0);
                        return () -> !cameraDown && hive.tipsStarted > before;
                    })
                    // The alliance's HIVE is no longer as it started the match.
                    .trigger("HiveTipped", () -> !cameraDown && sim.rocker(alliance).state() == HiveState.LEFT_CELL_UP)
                    // Which CELL is up and settled, as HiveTracker reports it: unlike Tip, true for as
                    // long as it lasts, so a long wait can be split into short ones.
                    .trigger("LeftCellUp", () -> !cameraDown && sim.rocker(alliance).state() == HiveState.LEFT_CELL_UP)
                    .trigger("RightCellUp", () -> !cameraDown && sim.rocker(alliance).state() == HiveState.RIGHT_CELL_UP)
                    // The CELL this robot is aimed at is up (master's CellUp, the Simple builder's "Wait for TIP"):
                    // our CELL at the robot's end of the field, true for as long as it is up.
                    .trigger("CellUp", () -> !cameraDown && sim.rocker(alliance).state()
                            == (aimedLeft(alliance, pedro(drive.pose)[1]) ? HiveState.LEFT_CELL_UP : HiveState.RIGHT_CELL_UP))
                    // Master's CellLastSeenUp: the same CELL, last seen up and not seen leaving since. The simulated
                    // HIVE camera sees the HIVE from anywhere (no field of view: it never reads UNSEEN while it works),
                    // so its latest sighting is the HIVE as it is, and this reads as CellUp does; a camera that is
                    // down has seen nothing.
                    .trigger("CellLastSeenUp", () -> !cameraDown && sim.rocker(alliance).state()
                            == (aimedLeft(alliance, pedro(drive.pose)[1]) ? HiveState.LEFT_CELL_UP : HiveState.RIGHT_CELL_UP))
                    // A CELL up this long has not filled on its own (TIP 2 comes 3.6-5.8 s after TIP 1, 60 runs; one short,
                    // 14 s or more): the robot times it from the HIVE camera's state.
                    .trigger("TipOverdue", () -> !cameraDown && sim.rocker(alliance).raisedEnd() != 0 && now - raisedSince >= TIP_OVERDUE_S)
                    .trigger("Empty", () -> design.countsPieces && body.stored.isEmpty())
                    .trigger("CameraBlind", () -> cameraDown)
                    // Always true (master's Always): a wait on it asks only its time, "is it before this on the clock?".
                    .trigger("Always", () -> true);
        }

        /**
         * Spins up if needed and fires up to {@code count} pieces at the raised CELL, a volley per
         * {@link RobotDesign#shotIntervalS}; done when that many have gone or the robot is empty.
         */
        /** A fire step begins (LaunchAll, StreamOn): what the turret report measures from. */
        private void fireStepBegins() {
            fireStepStart = now;
            downCellReported = false;
            fireStepReported = false;
            farCellReported = false;
            if (!Double.isNaN(crossedAt)) {
                pending.add(String.format(Locale.ROOT, "turret: the fire step began %.1f s after the side switch", now - crossedAt));
                crossedAt = Double.NaN;
            }
        }

        private boolean wideReported;

        /** LaunchAll cards this robot has started: the Belding calibration's later volleys run their whole feed. */
        private int launchAllsStarted;

        /** LaunchAll feeds this robot has started: the first takes {@code LaunchCards.firstLaunchAllFeedS}. */
        private int launchAllFeeds;

        /**
         * A LaunchAll's set feed time: the robot's {@code LaunchCards.firstLaunchAllFeedS} for its first
         * volley and {@code LaunchCards.launchAllFeedS} after, or {@code BIOBUZZ_SIM_LAUNCH_ALL_FEED_S} for
         * every volley, for "what would a shorter feed buy" (three-tips study, 11 Nov 2026).
         */
        private double launchAllFeedS(boolean first) {
            String v = System.getenv("BIOBUZZ_SIM_LAUNCH_ALL_FEED_S");
            if (v != null && !v.isEmpty()) return Double.parseDouble(v);
            // The throat beam ends a volley at its last ball, so the set time is only its backstop.
            if (countingThroat()) return LaunchCards.throatBackstopS;
            return first ? LaunchCards.firstLaunchAllFeedS : LaunchCards.launchAllFeedS;
        }

        /**
         * A LaunchOne's feed time: the robot's {@code LaunchCards.launchOneFeedS}, or {@code BIOBUZZ_SIM_LAUNCH_ONE_FEED_S}
         * for a what-if. The robot's 0.5 s (not measured) is shorter than the simulated gate-to-first-ball time
         * ({@link RobotDesign#gateToFirstBallS}, 0.85 s), so a simulated LaunchOne after a drive fires nothing: a study
         * that wants a one-ball launch ending at its counted shot sets this to about 1.2 (a request: {@code "launchOneFeedS"}).
         */
        private double launchOneFeedS() {
            if (!Double.isNaN(launchOneFeedOverrideS)) return launchOneFeedOverrideS;
            String v = System.getenv("BIOBUZZ_SIM_LAUNCH_ONE_FEED_S");
            return v != null && !v.isEmpty() ? Double.parseDouble(v) : LaunchCards.launchOneFeedS;
        }

        /** The throat beam past the gate, which counts each ball ({@code BeamBreakSubsystem.countingThroat()}). */
        private boolean countingThroat() {
            return BeamBreakSubsystem.throatFitted && !BeamBreakSubsystem.throatBehindGate;
        }

        /** The throat beam behind the gate, under the ball that waits there: both robots' ({@code RobotDifferences}). */
        private boolean gateBeam() {
            return BeamBreakSubsystem.throatFitted && BeamBreakSubsystem.throatBehindGate;
        }

        /**
         * Whether a fire step with nothing left to fire is over. Without a throat beam the robot has
         * no way to know it is empty, and the simulator lets it stop at once (its shot counter ending
         * the feed, as {@code LaunchCards} does at its 4th shot). With the counting beam
         * ({@code BeamBreakSubsystem.countingThroat()}) the robot sees the lane run dry the way
         * {@code FeedWatch} does: {@code BeamBreakSubsystem.quietS} after the last ball, or
         * {@code firstBallWithinS} after the gate with no ball at all. With the beam behind the gate
         * ({@code throatBehindGate}) a LaunchAll that did not count its 4th shot ends as
         * {@code FeedWatch.stepBehindGate} ends it: once that beam has been clear {@code gateClearEmptyS}, and the
         * beam clears {@link #GATE_BEAM_CLEAR_TO_SHOT_S} before the last ball's shot (from the gate opening, with
         * no ball at all).
         */
        private boolean emptyStepOver() {
            if (gateBeam() && feedingAll) {
                if (Double.isNaN(activeFeedAt)) return false;  // the gate has not opened yet
                double clearSince = shotsFired == shotsAtStep ? activeFeedAt
                        : Math.max(activeFeedAt, lastShotFiredAt - GATE_BEAM_CLEAR_TO_SHOT_S);
                return now - clearSince >= BeamBreakSubsystem.gateClearEmptyS;
            }
            if (shortVolleyRunsFeed() && feedingAll) return false;  // the set feed time ends it, as on the robot
            if (!countingThroat() || Double.isNaN(activeFeedAt)) return true;
            if (shotsFired == shotsAtStep) return now - activeFeedAt >= BeamBreakSubsystem.firstBallWithinS;
            return now - lastShotFiredAt >= BeamBreakSubsystem.quietS;
        }

        /**
         * Master's LaunchAll approach ({@code LaunchCards}), which AutoKit runs while the path card before a LaunchAll
         * drives, or before the CELL check in front of one: the launcher spins up as the path starts, and the gate
         * opens once the robot is within {@code PathEndSettle.launchWithinIn} of the path's end, within
         * {@code aimToleranceDeg} of its end heading, turning slower than {@code launchTurnDegPerSec}, and spun up.
         * The volley is then under way: the LaunchAll card that follows finishes it, as on the robot.
         */
        private final class LaunchApproach implements AutoRegistry.Approach {
            private Pose end;

            @Override public void started(Pose pathEnd) {
                end = pathEnd;
                spinUp();
            }

            @Override public void approaching(Pose pose, double remainingIn) {
                if (!LaunchCards.launchOnApproach || end == null || approachFeeding || firing || body.stored.isEmpty()) return;
                if (!launcherReady() || !(PathEndSettle.launchWithinIn > 0) || !(remainingIn <= PathEndSettle.launchWithinIn)) return;
                double error = Math.toDegrees(Math.abs(Math.IEEEremainder(pose.heading() - end.heading(), 2 * Math.PI)));
                if (PathEndSettle.aimToleranceDeg > 0 && error > PathEndSettle.aimToleranceDeg) return;
                if (PathEndSettle.launchTurnDegPerSec > 0 && Math.toDegrees(body.spin()) > PathEndSettle.launchTurnDegPerSec) return;
                beginLaunch(Integer.MAX_VALUE);
                approachFeeding = true;
                gateOpenAt = now;
                activeFeedAt = now;
                pending.add(String.format(Locale.ROOT, "LaunchAll opened the gate on the approach, %.1f in from the path end", remainingIn));
            }

            @Override public void cancel() {
                end = null;
                if (!approachFeeding) return;
                approachFeeding = false;
                firing = false;
                gateOpenAt = Double.NaN;
                activeFeedAt = Double.NaN;
                pending.add("LaunchAll did not follow its approach: gate closed");
            }

            @Override public boolean committed() {
                return approachFeeding;
            }
        }

        private final LaunchApproach launchApproach = new LaunchApproach();

        /**
         * A grab's approach: the path before it is handed over {@link AutoSim#GRAB_HAND_OVER_IN} from its end, where
         * the robot's grabs start, not {@link SimDrive#JOIN_IN} short. (The stick's own approach is {@link #extractor}.)
         */
        private final AutoRegistry.Approach grabApproach = new AutoRegistry.Approach() {
            @Override public void started(Pose pathEnd) {
                drive.doneWithinIn = GRAB_HAND_OVER_IN;
            }

            @Override public void approaching(Pose pose, double remainingIn) { }

            @Override public void cancel() {
                drive.doneWithinIn = SimDrive.JOIN_IN;
            }
        };

        /** Whether the fire step under way is a LaunchAll (not a LaunchOne). */
        private boolean feedingAll;

        /**
         * Whether a LaunchAll that holds fewer than four, or nothing, runs its whole set feed instead of ending at its
         * last ball: the robot without a throat beam ({@link BeldingCalibration#shortVolleysRunTheFeed}, measured at
         * Fruitport). Never with the beam fitted, which sees the lane run dry, and never in the best case.
         */
        private boolean shortVolleyRunsFeed() {
            return BeldingCalibration.on && BeldingCalibration.shortVolleysRunTheFeed && !BeldingCalibration.bestCase
                    && !BeamBreakSubsystem.throatFitted;
        }

        /** What a launch card does as it starts, or the approach as it opens the gate on the way in. */
        private void beginLaunch(int count) {
            feedingAll = count == Integer.MAX_VALUE;
            wideNow = missesVolley > 0 && count == Integer.MAX_VALUE && volleysStarted == missesVolley - 1;
            if (count == Integer.MAX_VALUE) volleysStarted++;
            // The Belding counter missed 4th shots and ran the whole feed; a throat beam counts every ball.
            // An event that measured how often the counter missed a ball draws it a volley (BeldingCalibration.wholeFeedChance).
            if (feedLuck == null) feedLuck = new java.util.Random((seed + 7) * 0xD1B54A32D192ED03L + index);
            // Mixed, not seed + index: java.util.Random's first draws from neighbouring seeds are nearly equal, so
            // both robots of a pair would jam in the same runs.
            if (jamLuck == null) jamLuck = new java.util.Random(mix64((seed + 11) * 0xC2B2AE3D27D4EB4FL ^ (index + 1) * 0x9E3779B97F4A7C15L));
            feedJammed = BeldingCalibration.on && count == Integer.MAX_VALUE && !body.stored.isEmpty()
                    && BeldingCalibration.feedJams(jamLuck);
            if (feedJammed) pending.add("feed jam: nothing fed this volley; " + body.stored.size() + " stay in the lane");
            // With the beam behind the gate a volley whose counter misses a ball (any volley, the first included)
            // does not run its whole feed: the beam ends it, gateClearEmptyS after it clears (emptyStepOver).
            boolean wholeFeed = BeldingCalibration.on && count == Integer.MAX_VALUE
                    && (gateBeam() ? BeldingCalibration.gateBeamMiscount(feedLuck)
                        : launchAllsStarted++ > 0 && !BeamBreakSubsystem.throatFitted && BeldingCalibration.wholeFeed(feedLuck));
            shotsAtStep = shotsFired;
            // LaunchOneAimed adds master's NECTAR boost for its range, as LaunchCards does.
            body.boostNectar = aimedOne;
            spinUp();
            fireStepBegins();
            firing = true;
            activeFeedAt = Double.NaN;
            activeFeedLimit = count == Integer.MAX_VALUE ? launchAllFeedS(launchAllFeeds++ == 0)
                    : aimedOne ? LaunchCards.launchOneAimedFeedS : launchOneFeedS();
            nextShotAt = Math.max(nextShotAt, now);
            shotTarget = count == Integer.MAX_VALUE
                    ? (!wholeFeed && Double.isFinite(LaunchCards.launchAllEndAfterShots) && LaunchCards.launchAllEndAfterShots > 0
                        ? shotsFired + (int) Math.ceil(LaunchCards.launchAllEndAfterShots) : Integer.MAX_VALUE)
                    : shotsFired + count;
        }

        /** Whether the fire step under way is a LaunchOneAimed: its feed backstop is the robot's {@code launchOneAimedFeedS}. */
        private boolean aimedOne;

        /** The robot's {@code LaunchCards.launchOneAimed}: one piece, turret-aimed; refused (nothing fed) by a design with no turret. */
        private Command launchOneAimed() {
            if (design.launcher != RobotDesign.Launcher.TURRET) {
                return Commands.instant(() -> pending.add("LaunchOneAimed: not firing, the turret cannot aim; the piece stays in the lane"));
            }
            final Command one = launch(1);
            return new CommandBuilder()
                    .setStart(() -> {
                        aimedOne = true;
                        one.start();
                        aimedOne = false;
                    })
                    .setExecute(one::execute)
                    .setDone(one::done)
                    .setEnd(one::end);
        }

        /** The robot's {@code CatchNectar}: the intake on from the card's start to its end; it never ends by itself. */
        private Command catchNectar() {
            final boolean[] before = new boolean[1];
            return new CommandBuilder()
                    .setStart(() -> {
                        before[0] = intakeEnabled;
                        intakeEnabled = true;
                    })
                    .setDone(() -> false)
                    .setEnd(end -> {
                        intakeEnabled = before[0];
                        callingNectar = false;
                    });
        }

        private Command launch(int count) {
            return new CommandBuilder()
                    .setStart(() -> {
                        // The drive in opened the gate: the volley it began is this card's to finish.
                        if (approachFeeding && count == Integer.MAX_VALUE) {
                            approachFeeding = false;
                            return;
                        }
                        beginLaunch(count);
                    })
                    .setDone(() -> (body.stored.isEmpty() && (shotTarget != Integer.MAX_VALUE || (gateBeam() && feedingAll)) && emptyStepOver())
                            || shotsFired >= shotTarget
                            || (body.stored.isEmpty() && Double.isNaN(activeFeedAt) && !((shortVolleyRunsFeed() || gateBeam()) && feedingAll))
                            || (!Double.isNaN(activeFeedAt) && now - activeFeedAt >= activeFeedLimit))
                    .setEnd(end -> {
                        firing = false;
                        gateOpenAt = Double.NaN;
                        body.boostNectar = false;
                    });
        }

        /**
         * Stages what the robot holds: the intake runs backwards and sets the pieces down in a row
         * across its front, one per {@link #SET_DOWN_INTERVAL_S}, and stays off afterwards (the route
         * turns it back on once clear, or it would take them straight back).
         */
        private Command setDown() {
            final double[] next = new double[1];
            final int[] slot = new int[1];
            return new CommandBuilder()
                    .setStart(() -> {
                        intakeEnabled = false;
                        next[0] = now;
                        slot[0] = 0;
                    })
                    .setExecute(() -> {
                        if (now + 1e-9 >= next[0] && sim.setDown(body, slot[0])) {
                            slot[0]++;
                            next[0] = now + SET_DOWN_INTERVAL_S;
                        }
                    })
                    .setDone(() -> body.stored.isEmpty() && now + 1e-9 >= next[0]);
        }

        /**
         * Stages what the robot holds by pushing it out: the intake runs backwards and pushes the pieces out of its
         * mouth one per {@link #SET_DOWN_INTERVAL_S}, rolling at {@link #placeholderOuttakeInPerS}
         * ({@link FieldSim#outtake}), and stays off afterwards, as SetDown does.
         */
        private Command outtake() {
            final double[] next = new double[1];
            final int[] slot = new int[1];
            return new CommandBuilder()
                    .setStart(() -> {
                        intakeEnabled = false;
                        next[0] = now;
                        slot[0] = 0;
                    })
                    .setExecute(() -> {
                        if (now + 1e-9 >= next[0] && sim.outtake(body, slot[0], placeholderOuttakeInPerS)) {
                            slot[0]++;
                            next[0] = now + SET_DOWN_INTERVAL_S;
                        }
                    })
                    .setDone(() -> body.stored.isEmpty() && now + 1e-9 >= next[0]);
        }

        /**
         * HookDown / HookUp: swings the hook (RobotDesign#flapsDeploy) down and holds it there until HookUp, or
         * lifts it. While the Auto holds it down, none of sideWalls' own reasons lift it (driving, turning, holding
         * 4, 3 s): only HookUp or the end of AUTO. Done when it has finished swinging. On a robot without a hook,
         * it does nothing.
         */
        private Command hook(boolean down) {
            return new CommandBuilder()
                    .setStart(() -> {
                        if (!design.flapsDeploy) {
                            pending.add("no hook on this robot: Hook" + (down ? "Down" : "Up") + " does nothing");
                            return;
                        }
                        hookHeld = down;
                        if (down && !wallsWanted) {
                            hookStopped = false;
                            wallsSentAt = now;
                        }
                        if (wallsWanted != down) pending.add("hook " + (down ? "down" : "up") + ": the Auto asked");
                        wallsWanted = down;
                    })
                    .setDone(() -> !design.flapsDeploy || (down ? body.wallsOut >= 1 : body.wallsOut <= 0));
        }

        private Command catchCard(boolean out) {
            return new CommandBuilder()
                    .setStart(() -> {
                        if (!design.catchScheduled) {
                            pending.add("nothing scheduled to move: Catch" + (out ? "Out" : "In") + " does nothing");
                            return;
                        }
                        if (catchWanted != out) pending.add("catch guides " + (out ? "out" : "in") + ": the Auto asked");
                        catchWanted = out;
                    })
                    // CatchOut starts the swing and goes on (a servo); CatchIn waits until they are in, so a turn can follow.
                    .setDone(() -> !design.catchScheduled || out || catchOut <= 0);
        }

        /**
         * PickFlower, as the robot's {@code FlowerPicker.command} runs it from an Auto: the nearest FLOWER on the
         * robot's own half within {@code maxRangeIn}; a square-up onto that FLOWER's line, facing it, at the distance
         * the Auto's drive stopped (held between {@code minAutoStartIn} and {@code approachStandoffIn}); a push in
         * to {@code FlowerPicker.contactStandoffIn(flower)}, the intake on, a dwell until full or {@code atFlowerCapMs()}, and a drive back to the
         * squared-up spot. It refuses, doing nothing, where the robot does ({@code FlowerPicker.squareUpRefusal}).
         * Rule and numbers are read from FlowerPicker, never copied. Whether pieces come out is the extractor's
         * model ({@link #extractor}), as for a path an Auto draws to a FLOWER. A design with the intake at the back
         * picks backwards: the rule runs on the intake's heading.
         */
        /** Its own stream too: which volleys the shot counter misses a ball of ({@link BeldingCalibration#wholeFeedChance}). */
        private java.util.Random feedLuck;
        /** And which volleys' feeds stall ({@link BeldingCalibration#feedJamChance}), so the other draws stay as they were. */
        private java.util.Random jamLuck;
        /** A 64-bit finaliser (MurmurHash3's), so nearby seeds give unrelated streams. */
        private long mix64(long z) {
            z = (z ^ (z >>> 33)) * 0xFF51AFD7ED558CCDL;
            z = (z ^ (z >>> 33)) * 0xC4CEB9FE1A85EC53L;
            return z ^ (z >>> 33);
        }

        /** This volley's feed stalled: nothing is fed, and the pieces stay in the lane for the next attempt. */
        private boolean feedJammed;

        /**
         * The robot's empty-FLOWER end ({@code DwellWatch}): MASTER's dwell ends {@code FlowerPicker.dwell.dwellEmptyMs}
         * in when nothing has come in since the pick started (the robot reads no intake current spike). FAST and
         * MULTI_PUSH dwell less than that anyway.
         */
        private boolean emptyDwellOver(double dwellFrom, int heldAtStart) {
            double emptyMs = FlowerPicker.dwell.dwellEmptyMs;
            return FlowerPicker.routine == FlowerPicker.Routine.MASTER && emptyMs > 0
                    && body.stored.size() <= heldAtStart && now - dwellFrom >= emptyMs / 1000.0;
        }

        /**
         * The robot's {@code PickFlowerLaunch}, as {@code SuperFlowerPick} and {@code FlowerVolley} run it: the
         * launcher spins up as the card starts and the turret aims on the drive in; the pick pushes in and stays
         * against the FLOWER ({@link FlowerPick}, a staying pick: one push, never a second); the gate opens once the
         * robot is against the FLOWER ({@code FlowerVolley.feedStart} CONTACT), spun up and aimed, or
         * {@code gateWaitMs} after contact whatever; the load goes, {@link RobotDesign#gateToFirstBallS} to the first
         * ball, with the FLOWER's pieces coming in behind it; and the robot stays until {@code FlowerVolley.over}
         * says leave: {@code endAfterShots} counted, {@code feedCapS} of feed, or no shot for {@code quietEndMs}
         * (and at the FLOWER that long). Then the gate shuts and the pick backs out. Every number is read from
         * FlowerVolley, never copied.
         *
         * <p>Until 9 Dec 2026 this was a plain pick with the launcher streaming from the card's start, which took
         * 2.4 s where 20245's first run of it took 6.1 s (logs/2026-12-09-20245-RC, 00:04: in 0.66, gate 0.55 s after
         * contact, seven shots counted over 2.6 s, 1.5 s of quiet at the {@code quietEndMs} of that night, back 0.67),
         * and fired its first balls on the drive in, from a range no speed row covers.
         */
        private Command pickFlowerLaunch() {
            final FlowerPick[] pick = new FlowerPick[1];
            final int[] firedAtStart = new int[1];
            final boolean[] armed = new boolean[1];
            pick[0] = new FlowerPick(() -> flowerVolleyOver(pick[0].contactAt));
            return new CommandBuilder()
                    .setStart(() -> {
                        superPickAll = false;
                        firedAtStart[0] = shotsFired;
                        armed[0] = false;
                        spinUp();
                        pick[0].start();
                    })
                    .setExecute(() -> {
                        if (!armed[0] && pick[0].atFlower()) {
                            armed[0] = true;
                            beginFlowerVolley();
                        }
                        // The gate opens with nothing aboard too, and after gateWaitMs whatever the aim (the
                        // launcher itself still waits for the turret before a piece leaves).
                        if (armed[0] && firing && Double.isNaN(activeFeedAt)
                                && ((body.stored.isEmpty() && launcherReady())
                                    || now - pick[0].contactAt >= FlowerVolley.gateWaitMs / 1000.0)) {
                            gateOpenAt = now;
                            activeFeedAt = now;
                        }
                        pick[0].execute();
                    })
                    .setDone(() -> pick[0].done())
                    .setEnd(end -> {
                        pick[0].end(end);
                        int counted = shotsFired - firedAtStart[0];
                        if (armed[0] && flowerVolleyMiscounted && counted > 0) counted--;
                        if (armed[0]) pending.add(String.format(Locale.ROOT, "PickFlowerLaunch: %d shots counted%s, holds %d", counted,
                                flowerVolleyMiscounted ? " (one missed by the counter)" : "", body.stored.size()));
                        firing = false;
                        gateOpenAt = Double.NaN;
                        activeFeedAt = Double.NaN;
                        superPickAll = FlowerVolley.trustFullCount && FlowerVolley.endAfterShots >= 1
                                && counted >= FlowerVolley.endAfterShots;
                    });
        }

        /** The robot's {@code SuperPickAll}: the last {@link #pickFlowerLaunch()} fired its eight. */
        private boolean superPickAll;

        /** A super pick's feed begins: the gate may open from now, as a launch card's does, up to {@code endAfterShots}. */
        private void beginFlowerVolley() {
            feedingAll = false;
            wideNow = false;
            feedJammed = false;
            aimedOne = false;
            shotsAtStep = shotsFired;
            fireStepBegins();
            firing = true;
            gateOpenAt = Double.NaN;
            activeFeedAt = Double.NaN;
            activeFeedLimit = FlowerVolley.feedCapS;
            nextShotAt = Math.max(nextShotAt, now);
            // The counter misses a ball as often as a LaunchAll's does (never in the best case): the stay then ends
            // on its quiet rule, quietEndMs after the last ball, and the count is not the full eight (SuperPickAll).
            if (feedLuck == null) feedLuck = new java.util.Random((seed + 7) * 0xD1B54A32D192ED03L + index);
            flowerVolleyMiscounted = BeldingCalibration.on
                    && (gateBeam() ? BeldingCalibration.gateBeamMiscount(feedLuck) : BeldingCalibration.wholeFeed(feedLuck));
            shotTarget = FlowerVolley.endAfterShots >= 1 && !flowerVolleyMiscounted
                    ? shotsFired + (int) FlowerVolley.endAfterShots : Integer.MAX_VALUE;
        }

        /** The super pick under way does not count every ball ({@link #beginFlowerVolley}). */
        private boolean flowerVolleyMiscounted;

        /** {@code FlowerVolley.over}: whether a super pick, against its FLOWER since {@code contactAt}, leaves now; it shuts the gate. */
        private boolean flowerVolleyOver(double contactAt) {
            if (Double.isNaN(activeFeedAt)) return false;  // before the gate opens it stays
            int shots = shotsFired - shotsAtStep;
            double quietS = FlowerVolley.quietEndMs / 1000.0;
            double sinceShot = now - (shots > 0 ? Math.max(lastShotFiredAt, activeFeedAt) : activeFeedAt);
            boolean over = (FlowerVolley.endAfterShots >= 1 && shots >= FlowerVolley.endAfterShots && !flowerVolleyMiscounted)
                    || now - activeFeedAt >= FlowerVolley.feedCapS
                    || (quietS > 0 && now - contactAt >= quietS && sinceShot >= quietS);
            if (over) {
                firing = false;
                gateOpenAt = Double.NaN;
            }
            return over;
        }

        private Command pickFlower() {
            final FlowerPick pick = new FlowerPick(null);
            return new CommandBuilder().setStart(pick::start).setExecute(pick::execute).setDone(pick::done).setEnd(pick::end);
        }

        /**
         * The robot's FLOWER pick ({@code FlowerPicker}, {@code GrabRoutine}) from an Auto, phase by phase, on the
         * robot's own numbers:
         * <ul>
         *   <li><b>Line-up</b>: to the square-up pose, unless the robot is already square.</li>
         *   <li><b>In</b>: to the contact pose at {@code push.pushSpeed}. The robot is against the FLOWER once it
         *       gets there; a plain pick's push then waits out {@code push.stallMs}, as the robot's does (every
         *       logged pick "stalled" an inch or two short, the FLOWER holding it), before its dwell is called.</li>
         *   <li><b>Dwell</b>: the routine's cap, counted from contact ({@code FlowerPicker.atFlowerCapMs()}); a full
         *       lane ends it sooner only where the robot's would ({@code autoIgnoresFull} off).</li>
         *   <li><b>Push again</b> (FAST_PLUS): while fewer than {@code FlowerPicker.pushAgainBelowFor(true)} pieces
         *       came in and the lane is not full, it backs off {@code multiPush.multiBackOffIn} at
         *       {@code back.backSpeed}, pushes in again and dwells {@code multiPush.multiLastDwellMs} from contact.
         *       Once.</li>
         *   <li><b>Back</b>: toward where the push began at {@code back.backSpeed}, handed over still rolling
         *       {@code fast.handOverBackIn} out (MASTER backs all the way).</li>
         * </ul>
         * A staying pick ({@code stayOver}, the super pick) pushes once, calls no stall, and its dwell lasts until
         * {@code stayOver} says leave.
         *
         * <p>Checked against both robots' Auto picks of 8 and 9 Dec 2026 ({@code SimStepTimesTest}): a WALL FLOWER
         * pick, already square, took 2.95 to 3.35 s there, always with the second push (in 1.5 s over both pushes,
         * dwell 0.5, back-off 0.4, back 0.65). Until 9 Dec 2026 the pick here was one push that ended
         * {@link SimDrive#JOIN_IN} short of the FLOWER, one dwell and a full-speed drive back: 2.1 s.
         */
        private final class FlowerPick {
            private static final int REFUSED = 0, IN = 1, DWELL = 2, BACK = 3, LINE_UP = 4, TIMED_OUT = 5, BACK_OFF = 6;
            /** Null for a plain pick; a staying pick's "leave now". */
            private final java.util.function.BooleanSupplier stayOver;
            private final double flip = design.intakeAtBack ? Math.PI : 0.0;
            private final double[] flowerAt = new double[2];
            /** Seconds spent: line-up, in, dwell, back-offs, back. */
            private final double[] spent = new double[5];
            private Pose square, contact;
            private int phase, pushes, heldAtStart;
            /** When the robot came against the FLOWER on the push under way. */
            double contactAt = Double.NaN;
            private double phaseFrom, startedAt, speedBefore, backFromX, backFromY;
            private boolean intakeBefore, reachedDwell;

            FlowerPick(java.util.function.BooleanSupplier stayOver) {
                this.stayOver = stayOver;
            }

            /** Against the FLOWER: the dwell of any push. */
            boolean atFlower() {
                return phase == DWELL;
            }

            private double fraction(double f) {
                return f > 0 && f <= 1 ? f : 1;
            }

            void start() {
                heldAtStart = body.stored.size();
                startedAt = phaseFrom = now;
                java.util.Arrays.fill(spent, 0);
                pushes = 0;
                contactAt = Double.NaN;
                speedBefore = drive.maxSpeed;
                drive.doneWithinIn = SimDrive.JOIN_IN;
                double[] at = pedro(drive.pose);
                Pose here = new Pose(at[0], at[1], at[2] + flip); // the intake's heading
                FlowerFieldPoints.Flower flower = null;
                double best = FlowerPicker.lineUp.maxRangeIn;
                double centre = FieldFrame.FIELD_CENTRE_INCHES;
                for (FlowerFieldPoints.Flower f : FlowerFieldPoints.ALL) {
                    double d = Math.hypot(f.x - at[0], f.y - at[1]);
                    if ((at[0] < centre) == (f.x < centre) && d <= best) {
                        best = d;
                        flower = f;
                    }
                }
                String refusal = flower == null
                        ? "no FLOWER on our side within " + (int) FlowerPicker.lineUp.maxRangeIn + " in"
                        : FlowerPicker.squareUpRefusal(flower, here, FlowerPicker.autoSquareUp.autoMaxOffIn, FlowerPicker.autoSquareUp.autoMaxOffDeg);
                if (refusal != null) {
                    phase = REFUSED;
                    pending.add("PickFlower: " + refusal + ": refused");
                    return;
                }
                // Where the robot's Auto pick aims (FlowerPicker.aimedAt): the FLOWER moved along its wall by
                // push.autoWallRightIn (a side-wall FLOWER) or push.autoEndWallRightIn (an end-wall one), held to
                // 4 in either way. The pieces still come from the FLOWER itself: whether a pick off its centre
                // still takes four is the robot's to show, not the simulator's.
                double right = FlowerFieldPoints.onSideWall(flower) ? FlowerPicker.push.autoWallRightIn : FlowerPicker.push.autoEndWallRightIn;
                FlowerFieldPoints.Flower aim = FlowerFieldPoints.shiftedRight(flower,
                        Double.isNaN(right) ? 0.0 : Math.max(-4.0, Math.min(4.0, right)));
                Pose sq = FlowerPicker.squareUpPose(aim, here, FlowerPicker.autoSquareUp.minAutoStartIn, FlowerPicker.lineUp.approachStandoffIn);
                Pose in = FlowerFieldPoints.standoff(aim, FlowerPicker.contactStandoffIn(aim));
                square = new Pose(sq.x(), sq.y(), sq.heading() - flip);
                contact = new Pose(in.x(), in.y(), in.heading() - flip);
                intakeBefore = intakeEnabled;
                flowerAt[0] = flower.x;
                flowerAt[1] = flower.y;
                reachedDwell = false;
                intakeEnabled = true;
                Pose from = new Pose(at[0], at[1], at[2]);
                double turn = Math.abs(Math.IEEEremainder(at[2] - square.heading(), 2 * Math.PI));
                if (Math.hypot(at[0] - square.x(), at[1] - square.y()) <= FlowerPicker.lineUp.atApproachIn
                        && Math.toDegrees(turn) <= FlowerPicker.lineUp.atApproachDeg
                        && Math.hypot(flower.x - at[0], flower.y - at[1]) >= FlowerPicker.autoSquareUp.minAutoStartIn - 0.5) {
                    square = from; // already square: the robot pushes from here and comes back here
                    pushIn(Paths.line(from, contact).linear(from, contact));
                } else {
                    phase = LINE_UP;
                    drive.follow(Paths.line(from, square).linear(from, square));
                }
            }

            /**
             * The push, along {@code path} to the contact pose at {@code push.pushSpeed}. The FLOWER stops the robot,
             * not its brakes (a plain pick's push ends on its stall, short of the pose and still driving), so the
             * path is followed without braking into its end ({@link SimDrive#followInto}).
             */
            private void pushIn(Path path) {
                phase = IN;
                pushes++;
                drive.maxSpeed = speedBefore * fraction(FlowerPicker.push.pushSpeed);
                drive.followInto(path);
            }

            /** Whether the dwell under way, {@code since} s from contact, is over (a plain pick's; a staying pick asks {@link #stayOver}). */
            private boolean dwellOver(double since, double stallS) {
                if (stayOver != null) return stayOver.getAsBoolean();
                if (!Double.isNaN(pickS)) return since >= pickS;
                boolean full = FieldSim.full(body) && !FlowerPicker.autoIgnoresFull;
                if (pushes >= 2) return full || since >= FlowerPicker.multiPush.multiLastDwellMs / 1000.0;
                // The robot's own numbers, by FlowerPicker's routine: one dwell, or MULTI_PUSH's dwells and the
                // moves between them, which a full lane cannot cut before the last. MASTER's counts from its stall call.
                double from = FlowerPicker.routineFor(true) == FlowerPicker.Routine.MASTER ? stallS : 0;
                return (full && since - from >= FlowerPicker.fullEndsAfterMs() / 1000.0
                            && (!BeldingCalibration.on || since - from >= BeldingCalibration.PICK_DWELL_S))
                        || since - from >= FlowerPicker.atFlowerCapMs() / 1000.0
                        || emptyDwellOver(contactAt + from, heldAtStart);
            }

            /** FAST_PLUS's push again, in an Auto: too few came in, the lane is not full, and it has not pushed again yet. */
            private boolean pushesAgain() {
                return stayOver == null && Double.isNaN(pickS) && pushes < 2
                        && FlowerPicker.routineFor(true) == FlowerPicker.Routine.FAST_PLUS
                        && body.stored.size() - heldAtStart < FlowerPicker.pushAgainBelowFor(true) && !FieldSim.full(body);
            }

            void execute() {
                if (phase == LINE_UP && !drive.pathDone() && now - phaseFrom > FlowerPicker.autoSquareUp.autoSquareTimeoutMs / 1000.0) {
                    spent[0] += now - phaseFrom;
                    phase = TIMED_OUT; // the robot's "square-up timed out": no push, nothing picked
                    intakeEnabled = intakeBefore;
                    drive.hold(drive.pose);
                    pending.add("PickFlower: square-up timed out");
                } else if (phase == LINE_UP && drive.pathDone()) {
                    spent[0] += now - phaseFrom;
                    phaseFrom = now;
                    // From where the line-up ended, still rolling: a path from the square pose itself would stop first.
                    double[] at = pedro(drive.pose);
                    pushIn(Paths.line(new Pose(at[0], at[1], at[2]), contact).constant(square.heading()));
                } else if (phase == IN && drive.arrived()) {
                    phase = DWELL;
                    reachedDwell = true;
                    contactAt = now;
                } else if (phase == DWELL) {
                    // A plain pick's push is held short by the FLOWER and the robot calls its stall stallMs later;
                    // the logged "in" holds that wait, so it is counted there.
                    double stallS = stayOver == null ? Math.max(0, FlowerPicker.push.stallMs) / 1000.0 : 0;
                    double since = now - contactAt;
                    if (since < stallS || !dwellOver(since, stallS)) return;
                    spent[1] += contactAt + stallS - phaseFrom;
                    spent[2] += now - (contactAt + stallS);
                    phaseFrom = now;
                    double[] at = pedro(drive.pose);
                    Pose here = new Pose(at[0], at[1], at[2]);
                    double home = Math.hypot(square.x() - at[0], square.y() - at[1]);
                    drive.maxSpeed = speedBefore * fraction(FlowerPicker.back.backSpeed);
                    if (pushesAgain() && home > 1e-6) {
                        phase = BACK_OFF;
                        double off = Math.min(Math.max(0, FlowerPicker.multiPush.multiBackOffIn), home) / home;
                        Pose to = new Pose(at[0] + (square.x() - at[0]) * off, at[1] + (square.y() - at[1]) * off, at[2]);
                        pending.add(String.format(Locale.ROOT, "PickFlower: %d came in, pushing again", body.stored.size() - heldAtStart));
                        drive.follow(Paths.line(here, to).constant(at[2]));
                    } else {
                        phase = BACK;
                        backFromX = at[0];
                        backFromY = at[1];
                        drive.follow(Paths.line(here, square).constant(square.heading()));
                    }
                } else if (phase == BACK_OFF && (drive.arrived()
                        || now - phaseFrom >= FlowerPicker.multiPush.multiBackOffTimeoutMs / 1000.0)) {
                    spent[3] += now - phaseFrom;
                    phaseFrom = now;
                    double[] at = pedro(drive.pose);
                    pushIn(Paths.line(new Pose(at[0], at[1], at[2]), contact).constant(at[2]));
                }
            }

            /** The Back is over: at its end, or handed over still rolling {@code fast.handOverBackIn} out (not MASTER's). */
            private boolean backDone() {
                if (drive.arrived()) return true;
                double handOver = FlowerPicker.routineFor(true) == FlowerPicker.Routine.MASTER ? 0 : FlowerPicker.fast.handOverBackIn;
                double[] at = pedro(drive.pose);
                return handOver > 0 && Math.hypot(at[0] - backFromX, at[1] - backFromY) >= handOver;
            }

            boolean done() {
                return phase == REFUSED || phase == TIMED_OUT || (phase == BACK && backDone());
            }

            void end(EndCondition end) {
                if (phase == REFUSED) return;
                drive.maxSpeed = speedBefore;
                if (phase == BACK) spent[4] += now - phaseFrom;
                // The Belding calibration: of the pieces picked, only as many as that robot's next volley
                // fired there get as far as the launcher (a short pick, a wedge, a jam on the feed side).
                boolean full = BeldingCalibration.on && BeldingCalibration.fullLoads(index);
                if (stayOver == null && (BeldingCalibration.flowerPickFills(index) || full) && end == EndCondition.NATURALLY) {
                    // The roller stick (19429), or every load four (the best case): a pick that reached the FLOWER fills the lane.
                    if (reachedDwell) {
                        int more = sim.topUpFromFlower(body, flowerAt[0], flowerAt[1], 4);
                        if (more > 0) pending.add("PickFlower: " + more + " more taken, "
                                + (full ? "a full load (best case)" : BeldingCalibration.flowerPicksFull
                                ? "a full load (FLOWER picks assumed 4 of 4)" : "the roller stick fills the lane"));
                    }
                }
                // Otherwise the robot keeps every piece the pick collected: pickup, feed and scoring are separate
                // (mentor, 28 Nov 2026). A volley that fires short is a feed jam (BeldingCalibration.feedJamChance)
                // and leaves its pieces in the lane, never a pick that loses them.
                intakeEnabled = intakeBefore;
                if (end != EndCondition.NATURALLY) drive.hold(drive.pose);
                // The robot's own summary line ("Last FLOWER pick: ..."), so a run reads against a match log.
                if (phase != TIMED_OUT) pending.add(String.format(Locale.ROOT,
                        "PickFlower: %.2f s (line-up %.2f, in %.2f, dwell %.2f, back %.2f%s)", now - startedAt,
                        spent[0], spent[1], spent[2], spent[4],
                        pushes > 1 ? String.format(Locale.ROOT, "; %d pushes, back-offs %.2f", pushes, spent[3]) : ""));
            }
        }

        /**
         * GardenGather, as master's {@code GardenGather.command} runs it from an Auto: the nearest GARDEN on the robot's
         * own half within {@code start.maxRangeIn}; the intake on; the press onto the side wall
         * ({@code GardenGather.pressPose}; where that pose lies past the wall the press ends, as the robot's does, on
         * its stall with the frame on the wall, and it is skipped within {@code start.skipWithinIn}); a drive in, at
         * {@code inSpeed} of the top speed, to master's in pose from where the press ended
         * ({@code GardenGather.inPoseFrom}): reached, or where the walls stop it first, ended on its stall
         * ({@code stallMs}) with the nose on the wall; a dwell of master's Auto dwell
         * ({@code GardenGather.dwellMs(true)}), which pushes a drive in that ended short on to the wall
         * ({@link #gardenSeatPose}) and which a full lane ends sooner, {@link #gardenFullLagS()} after the last
         * piece came in; and a drive back, at {@code backSpeed}, to where the press ended, or handed over once
         * {@code GardenGather.handOverBackIn(true)} out of the corner. Every number is read from GardenGather, never
         * copied. Checked against 20245's gather of 9 Dec 2026 ({@code SimStepTimesTest}: 3.04 s; line-up 1.08, in
         * 0.52, dwell 0.87, back 0.53), where the press here used to end the tick it began and the dwell with it. The GARDEN's 4 POLLEN start in a line against the audience wall from the side
         * wall ({@link FieldSim#GARDEN_LENGTH_IN}, the field model's staged pieces); through the drive in and the dwell
         * the mouth takes every one of them it touches at once ({@link FieldSim.Bot#gardenGather}), not one per
         * {@code intakeIntervalS}.
         *
         * <p><b>The corner wheels</b> ({@code CornerWheelSubsystem}, both robots, mentor, 26 Nov 2026; master's gather
         * keeps the FLOWER stick up and lets them rake). The simulator's are {@link FieldSim#rake}: a POLLEN that
         * touches the frame's front in the corner strip beside the mouth stays on that wheel, which rakes one piece at
         * a time inward at {@link RobotDesign#cornerWheelRakeInPerS} and hands it to the mouth, while master's own
         * rules say the wheels spin ({@link FieldSim#cornerWheelsRaking}). So the mouth takes 3 by touch and the right
         * wheel brings in the corner piece (4). <b>Placeholders until a match log or a timed gather measures them</b>
         * ({@code doc/corner-wheels.md}): the rake speed (6.3 in/s, the mentor's clip), where the wheel sits, one piece
         * at a time, and that a piece on a wheel is never lost. The gather line says how many of its pieces came off
         * the wheels.
         */
        /**
         * SweepRow (sim only; doc/three-tips.md): the robot creeps straight ahead with the intake on, over a row of
         * loose pieces lying along its line, until it is full or has gone {@link #SWEEP_ROW_REACH_IN}. The creep is
         * {@link #sweepRowSpeedInPerS}: at driving speed the intake takes the first piece and knocks the rest away,
         * since it takes one piece every {@link RobotDesign#intakeIntervalS}.
         */
        private Command sweepRow() {
            final double[] speedBefore = new double[1];
            final boolean[] intakeBefore = new boolean[1];
            final int[] heldBefore = new int[1];
            final double[] startedAt = new double[1];
            return new CommandBuilder()
                    .setStart(() -> {
                        startedAt[0] = now;
                        speedBefore[0] = drive.maxSpeed;
                        intakeBefore[0] = intakeEnabled;
                        heldBefore[0] = body.stored.size();
                        intakeEnabled = true;
                        drive.maxSpeed = sweepRowSpeedInPerS;
                        double[] at = pedro(drive.pose);
                        Pose from = new Pose(at[0], at[1], at[2]);
                        Pose to = new Pose(at[0] + (SWEEP_ROW_REACH_IN + SimDrive.JOIN_IN) * Math.cos(at[2]),
                                at[1] + (SWEEP_ROW_REACH_IN + SimDrive.JOIN_IN) * Math.sin(at[2]), at[2]);
                        drive.follow(Paths.line(from, to).constant(to));
                    })
                    .setDone(() -> FieldSim.full(body) || drive.pathDone())
                    .setEnd(end -> {
                        drive.maxSpeed = speedBefore[0];
                        intakeEnabled = intakeBefore[0];
                        drive.hold(drive.pose);
                        pending.add(String.format(Locale.ROOT, "SweepRow: took %d in %.1f s, holds %d",
                                body.stored.size() - heldBefore[0], now - startedAt[0], body.stored.size()));
                    });
        }

        /**
         * PickNectar: takes our own NECTAR lying in our LOADING ZONE, the one the human player drops there after a TIP
         * of our HIVE ({@link #humanEntries}; G426.A, G427). A grab, as the robot's would be ({@code GrabRoutine}'s
         * contract): from where the card is called, facing the zone, it drives the intake onto the piece at
         * {@link #pickNectarSpeedInPerS}, stays {@link #pickNectarDwellS} if the piece is not in yet, and drives back
         * to where it started. With no NECTAR of ours in view in the zone it looks for {@link #pickNectarGiveUpS} and
         * gives up; with a full lane it does nothing (G407). "In view" is the webcam's ({@link RobotDesign#cameraRangeIn},
         * {@link RobotDesign#cameraHalfFovDeg}) from the intake's heading: a piece on the tiles in the zone or within
         * {@link #pickNectarNearZoneIn} of it (the simulator's drop often rolls off the tape), no further than
         * {@link #pickNectarReachIn} from where the card began. A piece still rolling is chased: the drive-in is aimed
         * again whenever it has moved 2 in, for {@link #pickNectarChaseS} at most. The intake takes it as it takes any
         * loose piece ({@link RobotDesign#intakeGrabChance}, so some pushes miss and the dwell retries).
         *
         * <p>A NECTAR it sees rolling toward it (the human player's roll at a robot that turned its intake to the
         * zone) it does not chase: it stands with the intake on until the piece is in, for {@link #pickNectarWaitS} at
         * most, and drives for it only if it stops or slows to a creep (under 6 in/s) short of the intake, within reach.
         *
         * <p>Sim only so far: on the robot the name is a placeholder ({@code AutoRegistration.PLACEHOLDERS}) until a
         * webcam-steered grab exists ({@code doc/robot-todo.md}, "Human NECTAR in AUTO"). Every number is a placeholder.
         */
        private Command pickNectar() {
            final Pose[] origin = new Pose[1];
            final FieldSim.Piece[] target = new FieldSim.Piece[1];
            final int[] phase = new int[1];  // 0 done, 1 looking, 2 driving in, 3 driving back
            final double[] startedAt = new double[1], inAt = new double[1], dwellFrom = new double[1], backAt = new double[1];
            final double[] speedBefore = new double[1];
            final boolean[] intakeBefore = new boolean[1];
            final int[] heldBefore = new int[1];
            final String[] outcome = new String[1];
            final double[] aimedAt = new double[2];
            return new CommandBuilder()
                    .setStart(() -> {
                        double[] at = pedro(drive.pose);
                        origin[0] = new Pose(at[0], at[1], at[2]);
                        startedAt[0] = now;
                        heldBefore[0] = body.stored.size();
                        intakeBefore[0] = intakeEnabled;
                        speedBefore[0] = drive.maxSpeed;
                        target[0] = null;
                        outcome[0] = null;
                        dwellFrom[0] = Double.NaN;
                        phase[0] = 1;
                        if (FieldSim.full(body)) {
                            phase[0] = 0;
                            outcome[0] = "lane full, nothing to take";
                        }
                    })
                    .setExecute(() -> {
                        if (phase[0] == 1) {
                            FieldSim.Piece incoming = nectarRollingIn();
                            if (incoming != null) {
                                phase[0] = 4;
                                target[0] = incoming;
                                inAt[0] = now;
                                intakeEnabled = true;
                                return;
                            }
                            target[0] = nectarInZone(origin[0]);
                            if (target[0] != null) {
                                phase[0] = 2;
                                inAt[0] = now;
                                intakeEnabled = true;
                                drive.maxSpeed = Math.min(speedBefore[0], pickNectarSpeedInPerS);
                                aimedAt[0] = target[0].x;
                                aimedAt[1] = target[0].y;
                                driveOnto(target[0]);
                            } else if (now - startedAt[0] >= pickNectarGiveUpS) {
                                phase[0] = 0;
                                outcome[0] = String.format(Locale.ROOT, "no NECTAR of ours seen by the LOADING ZONE, gave up after %.1f s (%s)",
                                        now - startedAt[0], nectarNotSeen);
                            }
                        } else if (phase[0] == 4) {
                            boolean taken = target[0].where == FieldSim.Where.ROBOT && body.stored.contains(target[0]);
                            // Stopped, or down to a creep: it will not reach the intake by itself.
                            boolean stopped = target[0].where == FieldSim.Where.FIELD && Math.hypot(target[0].vx, target[0].vy) < 6;
                            boolean near = Math.hypot(target[0].x - origin[0].x(), target[0].y - origin[0].y()) <= pickNectarReachIn;
                            if (taken || FieldSim.full(body)) {
                                phase[0] = 0;
                                backAt[0] = now;
                            } else if (stopped && near) {  // it stopped short: go and get it
                                phase[0] = 2;
                                drive.maxSpeed = Math.min(speedBefore[0], pickNectarSpeedInPerS);
                                aimedAt[0] = target[0].x;
                                aimedAt[1] = target[0].y;
                                driveOnto(target[0]);
                            } else if (stopped || target[0].where != FieldSim.Where.FIELD || now - inAt[0] >= pickNectarWaitS) {
                                phase[0] = 0;
                                backAt[0] = now;
                                outcome[0] = String.format(Locale.ROOT, "the NECTAR rolling in did not arrive (%s at (%.0f, %.0f) after %.1f s)",
                                        stopped ? "stopped out of reach" : "still rolling", target[0].x, target[0].y, now - inAt[0]);
                            }
                        } else if (phase[0] == 2) {
                            boolean taken = target[0].where == FieldSim.Where.ROBOT && body.stored.contains(target[0]);
                            boolean chasing = now - inAt[0] < pickNectarChaseS && target[0].where == FieldSim.Where.FIELD
                                    && Math.hypot(target[0].x - aimedAt[0], target[0].y - aimedAt[1]) > 2
                                    && Math.hypot(target[0].x - origin[0].x(), target[0].y - origin[0].y()) <= pickNectarReachIn;
                            if (!taken && chasing) {  // it rolled: aim again
                                aimedAt[0] = target[0].x;
                                aimedAt[1] = target[0].y;
                                dwellFrom[0] = Double.NaN;
                                driveOnto(target[0]);
                            }
                            if (!taken && drive.pathDone() && Double.isNaN(dwellFrom[0])) dwellFrom[0] = now;
                            if (taken || FieldSim.full(body) || (!Double.isNaN(dwellFrom[0]) && now - dwellFrom[0] >= pickNectarDwellS)) {
                                if (!taken) outcome[0] = "reached the NECTAR but did not take it";
                                phase[0] = 3;
                                backAt[0] = now;
                                double[] at = pedro(drive.pose);
                                Pose from = new Pose(at[0], at[1], at[2]);
                                drive.follow(Paths.line(from, origin[0]).linear(from, origin[0]));
                            }
                        }
                    })
                    .setDone(() -> phase[0] == 0 || (phase[0] == 3 && drive.pathDone()))
                    .setEnd(end -> {
                        intakeEnabled = intakeBefore[0];
                        drive.maxSpeed = speedBefore[0];
                        if (end != EndCondition.NATURALLY) drive.hold(drive.pose);
                        int took = body.stored.size() - heldBefore[0];
                        if (outcome[0] != null && took == 0) {
                            pending.add("PickNectar: " + outcome[0]);
                        } else {
                            pending.add(String.format(Locale.ROOT, "PickNectar: took %d in %.1f s (looked %.2f, in %.2f, back %.2f), holds %d",
                                    took, now - startedAt[0], inAt[0] - startedAt[0], backAt[0] - inAt[0], now - backAt[0], body.stored.size()));
                        }
                    });
        }

        /** Our own NECTAR on the tiles, in the webcam's view and rolling toward this robot (closing at 3 in/s or more), or null. */
        private FieldSim.Piece nectarRollingIn() {
            if (!design.launchesNectar) return null;
            FieldSim.Kind ours = alliance == Alliance.BLUE ? FieldSim.Kind.BLUE_NECTAR : FieldSim.Kind.RED_NECTAR;
            double[] at = pedro(drive.pose);
            double facing = at[2] + (design.intakeAtBack ? Math.PI : 0);
            for (FieldSim.Piece p : sim.pieces) {
                if (p.kind != ours || p.where != FieldSim.Where.FIELD || p.cell != null || p.flower >= 0) continue;
                if (p.z > FieldSim.NECTAR_RADIUS_IN + 1) continue;
                double dx = at[0] - p.x, dy = at[1] - p.y, d = Math.hypot(dx, dy);
                if (d > design.cameraRangeIn || d < 1e-6) continue;
                if (Math.abs(AdvantageScopeFrame.wrap(Math.atan2(-dy, -dx) - facing)) > Math.toRadians(design.cameraHalfFovDeg)) continue;
                if ((p.vx * dx + p.vy * dy) / d >= 3) return p;
            }
            return null;
        }

        /** Why PickNectar's last look found nothing, for the timeline when it gives up. */
        private String nectarNotSeen = "";

        /** Our own NECTAR on the tiles in or by our LOADING ZONE, in the webcam's view from {@code origin}: the nearest, or null. */
        private FieldSim.Piece nectarInZone(Pose origin) {
            FieldSim.Kind ours = alliance == Alliance.BLUE ? FieldSim.Kind.BLUE_NECTAR : FieldSim.Kind.RED_NECTAR;
            nectarNotSeen = "this robot does not launch NECTAR";
            if (!design.launchesNectar) return null;
            double[] zone = FieldSim.loadingZone(alliance);
            double[] at = pedro(drive.pose);
            double facing = at[2] + (design.intakeAtBack ? Math.PI : 0);
            FieldSim.Piece best = null;
            double bestD = Double.MAX_VALUE, nearestD = Double.MAX_VALUE;
            nectarNotSeen = "none of ours loose on the field";
            for (FieldSim.Piece p : sim.pieces) {
                if (p.kind != ours || p.where != FieldSim.Where.FIELD || p.cell != null || p.flower >= 0) continue;
                double dx = p.x - at[0], dy = p.y - at[1], d = Math.hypot(dx, dy);
                double near = pickNectarNearZoneIn;
                String why = p.x < zone[0] - near || p.x > zone[1] + near || p.y < zone[2] - near || p.y > zone[3] + near
                                ? "not by the LOADING ZONE"
                        : p.z > FieldSim.NECTAR_RADIUS_IN + 1 ? "still falling"
                        : d > design.cameraRangeIn ? "beyond the camera"
                        : Math.hypot(p.x - origin.x(), p.y - origin.y()) > pickNectarReachIn ? "too far from where the card began"
                        : Math.abs(AdvantageScopeFrame.wrap(Math.atan2(dy, dx) - facing)) > Math.toRadians(design.cameraHalfFovDeg)
                                ? "out of the camera's view" : null;
                if (why != null) {
                    if (d < nearestD) {
                        nearestD = d;
                        nectarNotSeen = String.format(Locale.ROOT, "nearest at (%.0f, %.0f): %s", p.x, p.y, why);
                    }
                    continue;
                }
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            return best;
        }

        /**
         * How long after the last piece came in a full lane can end a GARDEN gather's dwell, seconds: the piece's
         * trip from the mouth to the 4th ball's place ({@link RobotDesign#intakeIntervalS}, a placeholder) and the
         * back beam's hold there ({@code ColorSensorSubsystem.intakeBackFullHoldS}). The simulated mouth takes every
         * GARDEN piece it touches at once, so without it a gather's dwell ended the tick it began; the robots'
         * logged Auto dwells ran 0.73 s (19429, 7 Dec 2026, ended on full) and 0.86 to 0.87 s (the cap; 19429 4 Dec,
         * 20245 9 Dec).
         */
        private double gardenFullLagS() {
            return design.intakeIntervalS + ColorSensorSubsystem.intakeBackFullHoldS;
        }

        private Command gardenGather() {
            final double[] startedAt = new double[1];
            final double[] phaseFrom = new double[1];
            // 0 refused, 5 pressing onto the wall, 1 drive in, 2 dwell, 3 back, 4 standing out the least time
            final int[] phase = new int[1];
            final GardenFieldPoints.Garden[] garden = new GardenFieldPoints.Garden[1];
            final Pose[] back = new Pose[1];
            final Pose[] inAt = new Pose[1];
            final Pose[] pressAt = new Pose[1];
            /** Where the drive in ended: a gather hands over {@code handOverBackIn} out from here. */
            final Pose[] inEndAt = new Pose[1];
            final boolean[] intakeBefore = new boolean[1];
            final double[] speedBefore = new double[1];
            final int[] heldBefore = new int[1];
            final int[] rakedBefore = new int[1];
            // A leg's stall: the least distance to its end so far, and when it last got that much closer.
            final double[] closest = new double[1];
            final double[] progressAt = new double[1];
            final double[] phaseS = new double[4];
            // Whether the walls stop the leg under way short of its pose: it then ends on its stall, never on its end.
            final boolean[] wallStops = new boolean[1];
            // The lane's count, and when it last grew: the full signal lags the last piece in (gardenFullLagS).
            final int[] heldLast = new int[1];
            final double[] gainedAt = new double[1];
            final Runnable driveIn = () -> {
                double[] at = pedro(drive.pose);
                back[0] = new Pose(at[0], at[1], at[2]);
                Pose aim = GardenGather.inPoseFrom(garden[0], back[0]);
                inAt[0] = clampToWalls(aim, garden[0]);
                // Only a wall ahead stops the drive in; the side wall the press ended on is beside it.
                double h = garden[0].gather.heading();
                wallStops[0] = (aim.x() - inAt[0].x()) * Math.cos(h) + (aim.y() - inAt[0].y()) * Math.sin(h) > 0.05;
                pending.add(String.format(Locale.ROOT, "GardenGather: drive in %.1f in from (%.1f, %.1f)%s",
                        Math.hypot(inAt[0].x() - at[0], inAt[0].y() - at[1]), at[0], at[1], wallStops[0] ? ", onto the wall" : ""));
                drive.maxSpeed = speedBefore[0] * GardenGather.driveIn.inSpeed;
                phase[0] = 1;
                phaseFrom[0] = now;
                closest[0] = Double.POSITIVE_INFINITY;
                progressAt[0] = now;
                drive.follow(Paths.line(back[0], inAt[0]).linear(back[0], inAt[0]));
            };
            return new CommandBuilder()
                    .setStart(() -> {
                        startedAt[0] = now;
                        double[] at = pedro(drive.pose);
                        garden[0] = nearestGarden(at[0], at[1]);
                        intakeBefore[0] = intakeEnabled;
                        speedBefore[0] = drive.maxSpeed;
                        heldBefore[0] = body.stored.size();
                        heldLast[0] = heldBefore[0];
                        gainedAt[0] = Double.NEGATIVE_INFINITY;
                        rakedBefore[0] = body.rakedIn;
                        drive.doneWithinIn = SimDrive.JOIN_IN;
                        if (garden[0] == null) {
                            phase[0] = 0;
                            drive.hold(drive.pose);
                            pending.add("GardenGather: no GARDEN on our side within " + (int) GardenGather.start.maxRangeIn + " in: refused");
                            return;
                        }
                        intakeEnabled = true;
                        body.gardenGather = true;
                        Pose from = new Pose(at[0], at[1], at[2]);
                        Pose press = GardenGather.pressPose(garden[0], from);
                        pressAt[0] = clampToWalls(press, garden[0]);
                        wallStops[0] = Math.hypot(press.x() - pressAt[0].x(), press.y() - pressAt[0].y()) > 0.05;
                        pending.add(String.format(Locale.ROOT, "GardenGather: from (%.1f, %.1f, %.0f deg), press %.1f in to go%s",
                                at[0], at[1], Math.toDegrees(at[2]), Math.hypot(press.x() - at[0], press.y() - at[1]),
                                wallStops[0] ? String.format(Locale.ROOT, ", the wall %.1f in short of it", Math.hypot(press.x() - pressAt[0].x(), press.y() - pressAt[0].y())) : ""));
                        double turnDeg = Math.abs(Math.toDegrees(AdvantageScopeFrame.wrap(pressAt[0].heading() - at[2])));
                        if (Math.hypot(pressAt[0].x() - at[0], pressAt[0].y() - at[1]) <= GardenGather.start.skipWithinIn
                                && turnDeg <= GardenGather.start.skipWithinDeg) {
                            driveIn.run();
                            return;
                        }
                        phase[0] = 5;
                        phaseFrom[0] = now;
                        closest[0] = Double.POSITIVE_INFINITY;
                        progressAt[0] = now;
                        // The robot arrives still rolling along the wall lane and sheds that before it moves sideways
                        // (20245, 9 Dec 2026: 17 in/s at the gather's start, 0.3 s before the press crept in).
                        double rolling = drive.speedNow;
                        drive.follow(Paths.line(from, pressAt[0]).linear(from, pressAt[0]));
                        drive.slow(rolling / drive.decel);
                    })
                    .setExecute(() -> {
                        if (body.stored.size() > heldLast[0]) gainedAt[0] = now;
                        heldLast[0] = body.stored.size();
                        if (phase[0] == 5) {
                            // Master's press ends on its path's end; where the wall stops it short of its pose (the pose
                            // lies past the wall), on a stall within stallWithinIn; or on its timeout. Never on the
                            // path's early finish (SimDrive.JOIN_IN): the robot's press of 3.4 in took 1.08 s.
                            double left = Math.hypot(drive.pose.x() - pressAt[0].x(), drive.pose.y() - pressAt[0].y());
                            if ((wallStops[0] ? left <= GardenGather.start.stallWithinIn && legStalled(pressAt[0], closest, progressAt, phaseFrom[0])
                                        : drive.arrived())
                                    || now - phaseFrom[0] >= GardenGather.start.timeoutMs / 1000.0) {
                                phaseS[3] = now - phaseFrom[0];
                                driveIn.run();
                            }
                        } else if (phase[0] == 1 && ((wallStops[0] ? legStalled(inAt[0], closest, progressAt, phaseFrom[0]) : drive.arrived())
                                || now - phaseFrom[0] >= GardenGather.driveIn.inTimeoutMs / 1000.0)) {
                            phaseS[0] = now - phaseFrom[0];
                            phase[0] = 2;
                            phaseFrom[0] = now;
                            inEndAt[0] = drive.pose;
                            // A drive in that ends short of the wall (extraDepthIn negative) is seated on it by the
                            // dwell's push (dwell.dwellPushPower): the nose goes on to where the frame meets the walls.
                            Pose seat = gardenSeatPose(garden[0], back[0]);
                            double[] at = pedro(drive.pose);
                            if (GardenGather.dwell.dwellPushPower > 0 && Math.hypot(seat.x() - at[0], seat.y() - at[1]) > 0.05) {
                                Pose from = new Pose(at[0], at[1], at[2]);
                                drive.maxSpeed = speedBefore[0] * Math.min(1, GardenGather.dwell.dwellPushPower);
                                drive.followInto(Paths.line(from, seat).linear(from, seat));
                            }
                        } else if (phase[0] == 2 && ((FieldSim.full(body) && now - gainedAt[0] >= gardenFullLagS())
                                || now - phaseFrom[0] >= GardenGather.dwellMs(true) / 1000.0)) {
                            phaseS[1] = now - phaseFrom[0];
                            body.gardenGather = false;
                            phase[0] = 3;
                            phaseFrom[0] = now;
                            drive.maxSpeed = speedBefore[0] * GardenGather.back.backSpeed;
                            double[] at = pedro(drive.pose);
                            Pose from = new Pose(at[0], at[1], at[2]);
                            drive.follow(Paths.line(from, back[0]).linear(from, back[0]));
                        } else if (phase[0] == 3 && (drive.pathDone() || now - phaseFrom[0] >= GardenGather.back.backTimeoutMs / 1000.0
                                || (GardenGather.handOverBackIn(true) > 0
                                        && Math.hypot(drive.pose.x() - inEndAt[0].x(), drive.pose.y() - inEndAt[0].y())
                                        >= GardenGather.handOverBackIn(true)))) {
                            phaseS[2] = now - phaseFrom[0];
                            phase[0] = 4;
                            drive.hold(drive.pose);
                            intakeEnabled = intakeBefore[0];
                            drive.maxSpeed = speedBefore[0];
                            // Best case (BIOBUZZ_BELDING_ROBOT=full, or _OURS / _PARTNER for one robot): every load is four,
                            // a gather's too.
                            if (BeldingCalibration.on && BeldingCalibration.fullLoads(index)) {
                                int more = sim.topUpFromGarden(body, 2 * FieldSim.GARDEN_LENGTH_IN, 4, BeldingCalibration.bestCase);
                                if (more > 0) pending.add("GardenGather: " + more + " more taken, a full load (best case)");
                            }
                            int left = 0;
                            for (FieldSim.Piece q : sim.pieces) {
                                if (q.where == FieldSim.Where.FIELD && FieldSim.garden(q.x, q.y) != null) left++;
                            }
                            pending.add(String.format(Locale.ROOT, "GardenGather: took %d in %.1f s (routine: press %.2f, in %.2f, dwell %.2f, back %.2f), %d off the corner wheels, holds %d; %d left in the GARDENs",
                                    body.stored.size() - heldBefore[0], now - startedAt[0], phaseS[3], phaseS[0], phaseS[1], phaseS[2],
                                    body.rakedIn - rakedBefore[0], body.stored.size(), left));
                        }
                    })
                    .setDone(() -> phase[0] == 0 || (phase[0] == 4 && now - startedAt[0] >= gardenGatherMinS))
                    .setEnd(end -> {
                        body.gardenGather = false;
                        intakeEnabled = intakeBefore[0];
                        drive.maxSpeed = speedBefore[0];
                        if (end != EndCondition.NATURALLY) drive.hold(drive.pose);
                    });
        }

        /**
         * Whether a GARDEN gather's leg toward {@code in}, begun at {@code legFrom}, has stalled, as the robot calls
         * it ({@code GrabRoutine.stalled}): no more than {@code stallProgressIn} closer in {@code stallMs}, and not in
         * the leg's first {@code 2 * stallMs}. A leg whose pose lies past a wall ends only so: the robot's logged leg
         * includes the {@code stallMs} it waits to see it.
         */
        private boolean legStalled(Pose in, double[] closest, double[] progressAt, double legFrom) {
            double d = Math.hypot(drive.pose.x() - in.x(), drive.pose.y() - in.y());
            if (d < closest[0] - GardenGather.driveIn.stallProgressIn) {
                closest[0] = d;
                progressAt[0] = now;
            }
            // GrabRoutine.stalled: not in a leg's first moments (twice stallMs), then stallMs without progress.
            double stallS = GardenGather.driveIn.stallMs / 1000.0;
            return now - legFrom > 2 * stallS && now - progressAt[0] >= stallS;
        }

        /**
         * Where a gather that drove in from {@code from} (where its press ended) is seated: master's in pose
         * ({@code GardenGather.inPoseFrom}) without its {@code extraDepthIn} held back, moved off the walls so the
         * turned frame meets them: the nose on the audience (or back) wall. A drive in whose own pose lies past the
         * walls stalls there; one that ends short of them is pushed on to here by the dwell.
         */
        private Pose gardenSeatPose(GardenFieldPoints.Garden garden, Pose from) {
            Pose q = GardenGather.inPoseFrom(garden, from);
            double h = garden.gather.heading();
            double shortIn = Math.max(GardenGather.MIN_EXTRA_DEPTH_IN, Math.min(0.0, GardenGather.driveIn.extraDepthIn));
            return clampToWalls(new Pose(q.x() - shortIn * Math.cos(h), q.y() - shortIn * Math.sin(h), q.heading()), garden);
        }

        /** {@code p} moved off the walls by {@code garden}'s corner so the frame, turned as {@code p}, meets them but goes no further. */
        private Pose clampToWalls(Pose p, GardenFieldPoints.Garden garden) {
            double heading = p.heading();
            // How far the turned frame reaches from its centre along x and along y: no closer to a wall than that.
            double halfLength = design.frameIn / 2, halfWidth = design.frameWidthIn / 2;
            double c = Math.abs(Math.cos(heading)), s = Math.abs(Math.sin(heading));
            double reachX = halfLength * c + halfWidth * s, reachY = halfLength * s + halfWidth * c;
            double size = FieldSim.FIELD_SIZE_IN;
            boolean red = garden.gather.x() < FieldFrame.FIELD_CENTRE_INCHES;
            double x = red ? Math.max(p.x(), reachX) : Math.min(p.x(), size - reachX);
            double y = red ? Math.max(p.y(), reachY) : Math.min(p.y(), size - reachY);
            return new Pose(x, y, heading);
        }

        /** The GARDEN an Auto's gather from (x, y) goes for, as master's: the nearest on our half within maxRangeIn, or null. */
        private GardenFieldPoints.Garden nearestGarden(double x, double y) {
            GardenFieldPoints.Garden garden = null;
            double best = GardenGather.start.maxRangeIn;
            double centre = FieldFrame.FIELD_CENTRE_INCHES;
            for (GardenFieldPoints.Garden g : GardenFieldPoints.ALL) {
                double d = Math.hypot(g.gather.x() - x, g.gather.y() - y);
                if ((x < centre) == (g.gather.x() < centre) && d <= best) {
                    best = d;
                    garden = g;
                }
            }
            return garden;
        }

        /**
         * Picks up what the webcam sees: drives the intake onto the nearest loose piece in view, then
         * the next, until full or nothing is left in view (it turns to look around once first).
         * Takes only POLLEN and the alliance's own NECTAR (G408), stays on its own half (G402) and
         * within {@link #COLLECT_RADIUS_IN} of where it started, and leaves pieces under the HIVE
         * alone (G409).
         */
        private Command collectSeen() {
            final double[] origin = new double[3];
            final FieldSim.Piece[] target = new FieldSim.Piece[1];
            final double[] lookedAround = new double[1];
            return new CommandBuilder()
                    .setStart(() -> {
                        double[] at = pedro(drive.pose);
                        origin[0] = at[0];
                        origin[1] = at[1];
                        origin[2] = at[2];
                        target[0] = null;
                        lookedAround[0] = 0;
                    })
                    .setExecute(() -> {
                        if (target[0] != null && target[0].where == FieldSim.Where.FIELD && !drive.pathDone()) return;
                        target[0] = nearestSeen(origin);
                        if (target[0] != null) {
                            driveOnto(target[0]);
                        } else if (drive.pathDone() && lookedAround[0] < Math.toRadians(design.lookAroundDeg) && canTurnHere()) {
                            // Nothing in view: turn on the spot to look around.
                            drive.turnToward(pedro(drive.pose)[2] + 0.6, LOOP_S);
                            lookedAround[0] += Math.min(0.6, design.maxTurnRadPerS * LOOP_S);
                        }
                    })
                    .setDone(() -> FieldSim.full(body)
                            || (target[0] == null && (lookedAround[0] >= Math.toRadians(design.lookAroundDeg) || !canTurnHere())))
                    .setEnd(end -> {
                        drive.hold(drive.pose);
                        if (target[0] == null && !FieldSim.full(body)) pending.add("collect: nothing to chase; " + nearestRejected);
                    });
        }

        /**
         * Whether the robot can turn on the spot here: its corners sweep a circle about 0.71 frames wide,
         * which must stay off the walls, FLOWERs and the HIVE's feet, and on our side of the centre line.
         */
        private boolean canTurnHere() {
            double[] at = pedro(drive.pose);
            double reach = span(design) / Math.sqrt(2);
            if (at[0] < reach + 1 || at[1] < reach + 1 || at[0] > FieldSim.FIELD_SIZE_IN - reach - 1
                    || at[1] > FieldSim.FIELD_SIZE_IN - reach - 1) return false;
            if (sim.hitsFlower(at[0], at[1], 0, 2 * reach)) return false;
            // Nor sweep a corner into the HIVE's feet or over the centre line (G402).
            if (alliance == Alliance.BLUE ? at[0] - reach < FieldSim.CENTRE_IN : at[0] + reach > FieldSim.CENTRE_IN) return false;
            for (int k = 0; k < 36; k++) {
                double a = 2 * Math.PI * k / 36;
                for (double rr = reach / 2; rr <= reach + 1.5; rr += reach / 4) {
                    if (FieldSim.inHiveFrame(at[0] + rr * Math.cos(a), at[1] + rr * Math.sin(a))) return false;
                }
            }
            return true;
        }

        /** Why the nearest loose piece was not chased, for the timeline when CollectSeen finds nothing. */
        private String nearestRejected = "";

        private FieldSim.Piece nearestSeen(double[] origin) {
            double[] at = pedro(drive.pose);
            double facing = at[2] + (design.intakeAtBack ? Math.PI : 0);
            FieldSim.Kind theirs = alliance == Alliance.BLUE ? FieldSim.Kind.RED_NECTAR : FieldSim.Kind.BLUE_NECTAR;
            FieldSim.Piece best = null;
            double bestD = Double.MAX_VALUE, nearestD = Double.MAX_VALUE;
            nearestRejected = "no loose piece on our half";
            for (FieldSim.Piece p : sim.pieces) {
                if (p.where != FieldSim.Where.FIELD || p.flower >= 0 || p.cell != null) continue;
                if (p.kind == theirs || (p.kind != FieldSim.Kind.POLLEN && !design.launchesNectar)) continue;
                if (alliance == Alliance.BLUE ? p.x < FieldSim.CENTRE_IN : p.x > FieldSim.CENTRE_IN) continue;
                double dx = p.x - at[0], dy = p.y - at[1], d = Math.hypot(dx, dy);
                String why = p.z > 4 ? "still in the air" : FieldSim.underHive(p.x, p.y) ? "under the HIVE"
                        : d > design.cameraRangeIn ? "beyond the camera" : Math.hypot(p.x - origin[0], p.y - origin[1]) > design.collectRadiusIn ? "too far from where the collect began"
                        : Math.abs(AdvantageScopeFrame.wrap(Math.atan2(dy, dx) - facing)) > Math.toRadians(design.cameraHalfFovDeg) ? "out of the camera's view"
                        : zone != null && ((alliance == Alliance.BLUE ? FieldSim.FIELD_SIZE_IN - p.x : p.x) < zone[0] || (alliance == Alliance.BLUE ? FieldSim.FIELD_SIZE_IN - p.x : p.x) > zone[1]) ? "outside the collect zone"
                        : approachHitsFrame(p, at, origin[2]) ? "the approach would hit the HIVE frame, a FLOWER or a wall" : null;
                if (why != null) {
                    if (d < nearestD) {
                        nearestD = d;
                        nearestRejected = String.format(Locale.ROOT, "nearest %s %.0f in away at (%.0f, %.0f): %s", FieldSim.name(p.kind), d, p.x, p.y, why);
                    }
                    continue;
                }
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            return best;
        }

        /**
         * Whether driving onto {@code p} would put the robot into the HIVE frame's feet, a FLOWER, over
         * the centre line or through a wall, or against one near the end of AUTO (mentor review: it chased pieces into the
         * far FLOWER and lost LEAVE on the wall). The real CollectSeen needs the same rule.
         */
        private boolean approachHitsFrame(FieldSim.Piece p, double[] at, double originHeading) {
            // Touching the wall costs LEAVE only if the robot still touches it when AUTO ends (§10.5.4):
            // it may drive up to the wall for a piece until the last WALL_CLEAR_S, then stays 1 in off.
            double wall = now < AutoKit.AUTO_LENGTH_S - WALL_CLEAR_S ? 0 : 1;
            double bearing = Math.atan2(p.y - at[1], p.x - at[0]);
            double mouth = design.frameIn / 2 + design.intakeReachIn + body.slideOut;
            double[] end = {p.x - (mouth - 1) * Math.cos(bearing), p.y - (mouth - 1) * Math.sin(bearing),
                    design.intakeAtBack ? bearing + Math.PI : bearing};
            // Sampled every tenth of the way and of the turn (every quarter until 9 Oct 2026, when a chase beside the
            // foot at x 46 clipped the frame between samples, body-designs chat, seed 36).
            for (double f = 0; f <= 1.0001; f += 0.1) {
                double[] mid = {at[0] + (end[0] - at[0]) * f, at[1] + (end[1] - at[1]) * f, end[2]};
                if (sim.hitsFlower(mid[0], mid[1], mid[2], span(design))) return true;
                // 2.5 in clear of the HIVE's feet, along every edge: a spill lands right in front of the foot
                // bars' ends (2 in wide, narrower than corners' spacing), and the robot drifts as it arrives.
                // It turns on the way: try every heading between the one it starts with and the one it ends with.
                double turn = AdvantageScopeFrame.wrap(end[2] - at[2]);
                for (double g = 0; g <= 1.0001; g += 0.1) {
                    double h = at[2] + turn * g;
                    for (double[] c : edges(new double[] {mid[0], mid[1], h}, span(design) + 5)) {
                        if (FieldSim.inHiveFrame(c[0], c[1])) return true;
                    }
                }
                // And from anywhere on the way (the wait can end mid-drive), turn back to the heading it
                // started collecting with: the Auto's next path starts from that heading.
                double back = AdvantageScopeFrame.wrap(originHeading - end[2]);
                for (double g = 0; g <= 1.0001; g += 0.1) {
                    double[] turned = {mid[0], mid[1], end[2] + back * g};
                    for (double[] c : edges(turned, span(design) + 5)) {
                        if (FieldSim.inHiveFrame(c[0], c[1])) return true;
                    }
                    // Its V tips swing as it turns: over the centre line or into a wall (a piece by the centre line,
                    // collected facing east, then the turn north for PARK put the tips across).
                    if (outOfBounds(turned, wall)) return true;
                }
                if (outOfBounds(mid, wall)) return true;
                // The whole outline, a slide's head and the V tips included, clear of the HIVE frame's feet too.
                for (double[] c : outline(mid, design, now, body.wallsOut, body.flapsOnly, body.slideOut, body.flapsFolded)) {
                    if (FieldSim.inHiveFrame(c[0], c[1])) return true;
                }
            }
            return false;
        }

        /**
         * Whether the robot at {@code pose} reaches over the centre line (G402; a spill scatters right up to it) or
         * within {@code wall} of a wall. The whole outline, V tips and flaps included, as the problem checks judge it:
         * the frame's corners alone let it chase a piece by the centre line or the south wall with its tips over.
         */
        private boolean outOfBounds(double[] pose, double wall) {
            for (double[] c : outline(pose, design, now, body.wallsOut, body.flapsOnly, body.slideOut, body.flapsFolded)) {
                if (alliance == Alliance.BLUE ? c[0] < FieldSim.CENTRE_IN : c[0] > FieldSim.CENTRE_IN) return true;
                if (c[0] < wall || c[1] < wall || c[0] > FieldSim.FIELD_SIZE_IN - wall || c[1] > FieldSim.FIELD_SIZE_IN - wall) return true;
            }
            return false;
        }

        /** Why a robot at {@code pose} may not start there, or null: it must touch the wall, on its own half. */
        private String startProblem(double[] pose) {
            boolean touching = false;
            for (double[] c : corners(pose, design)) {
                if (alliance == Alliance.BLUE ? c[0] < FieldSim.CENTRE_IN : c[0] > FieldSim.CENTRE_IN) {
                    return "reaches into the other alliance's half";
                }
                double gap = Math.min(Math.min(c[0], c[1]), Math.min(FieldSim.FIELD_SIZE_IN - c[0], FieldSim.FIELD_SIZE_IN - c[1]));
                if (gap < START_WALL_IN) touching = true;
            }
            return touching ? null : "not touching the wall";
        }

        /** A straight drive that brings the intake's mouth onto {@code p}, facing it. */
        private void driveOnto(FieldSim.Piece p) {
            double[] at = pedro(drive.pose);
            double bearing = Math.atan2(p.y - at[1], p.x - at[0]);
            double heading = design.intakeAtBack ? bearing + Math.PI : bearing;
            double mouth = design.frameIn / 2 + design.intakeReachIn + body.slideOut;
            // An intake that takes on contact (the real robot's) has to bring its face onto the piece, and a path is
            // done SimDrive.JOIN_IN short of its end: the chase aims that much past the piece, so the face is on it
            // while the robot is still rolling (doc/three-tips.md; before, the real robot's chase stopped short).
            double past = design.intakeOnContact ? SimDrive.JOIN_IN + 1 : 0;
            double tx = p.x - (mouth - 1 - past) * Math.cos(bearing), ty = p.y - (mouth - 1 - past) * Math.sin(bearing);
            // Stay on our own half (with room for the corners of a robot turned any way), and inside
            // the walls.
            double half = span(design) / 2, corner = span(design) * Math.sqrt(0.5);
            tx = alliance == Alliance.BLUE ? Math.max(FieldSim.CENTRE_IN + corner, tx) : Math.min(FieldSim.CENTRE_IN - corner, tx);
            tx = Math.max(half + 0.5, Math.min(FieldSim.FIELD_SIZE_IN - half - 0.5, tx));
            ty = Math.max(half + 0.5, Math.min(FieldSim.FIELD_SIZE_IN - half - 0.5, ty));
            Pose from = new Pose(at[0], at[1], at[2]);
            Pose to = new Pose(tx, ty, heading);
            if (Math.hypot(tx - at[0], ty - at[1]) < 0.5) {
                drive.turnToward(heading, LOOP_S);
                return;
            }
            drive.follow(Paths.line(from, to).linear(from, to));
        }

        /**
         * The turret's aim at {@code aim}, rad left of the robot's forward, from the turret's own axis (2 in behind
         * the robot's centre, {@link #TURRET_AXIS_X_M}): from the centre it was up to 3 deg out at the closest firing
         * spots, which the internals log's TurretErrorDeg showed (9 Oct 2026).
         */
        private double turretTarget(double[] aim) {
            double[] at = pedro(drive.pose);
            double[] from = launcherAxis(at);
            return AdvantageScopeFrame.wrap(Math.atan2(aim[1] - from[1], aim[0] - from[0]) - at[2]);
        }

        /** The launcher's axis in the world, for the robot at {@code at}: {@link #TURRET_AXIS_X_M} behind its centre. */
        private double[] launcherAxis(double[] at) {
            double c = Math.cos(at[2]), s = Math.sin(at[2]);
            double ax = TURRET_AXIS_X_M / AdvantageScopeFrame.METERS_PER_INCH, ay = TURRET_AXIS_Y_M / AdvantageScopeFrame.METERS_PER_INCH;
            return new double[] {at[0] + ax * c - ay * s, at[1] + ax * s + ay * c};
        }

        /**
         * One loop of the turret: toward the raised CELL while the flywheels spin (pre-aimed during the drive, as the
         * HiveTracker lets the real one be), home otherwise, the short way round (it is continuous), at the design's
         * slew. A fixed launcher has none.
         */
        private void trackTurret() {
            if (design.launcher != RobotDesign.Launcher.TURRET) return;
            FieldSim.Rocker hive = sim.rocker(alliance);
            double y = pedro(drive.pose)[1];
            if (turretCell == 0) turretCell = y < FieldSim.CENTRE_IN ? -1 : 1;
            int before = turretCell;
            if (y > FieldSim.CENTRE_IN + TURRET_SWITCH_IN) turretCell = 1;
            if (y < FieldSim.CENTRE_IN - TURRET_SWITCH_IN) turretCell = -1;
            if (turretCell != before) {
                pending.add(String.format(Locale.ROOT, "turret: switched to the %s CELL at y %.1f", turretCell > 0 ? "high-end" : "low-end", y));
                crossedAt = now;
                crossArrivedReported = false;
            }
            double[] aim = null;
            if (spinning) {
                double[] raised = hive.aimPoint();
                if (streaming && raised != null) {
                    aim = raised;  // StreamOn goes at the raised CELL wherever it is
                    if (hive.raisedEnd() != turretCell && !farCellReported) {
                        farCellReported = true;
                        pending.add(String.format(Locale.ROOT, "turret: fires at the far CELL (the robot is at the %s end, y %.1f)", turretCell > 0 ? "high" : "low", y));
                    }
                } else {
                    // Pre-aimed, and a LaunchAll: our CELL at the robot's end, up or not (TurretAimer).
                    aim = hive.aimPointFor(turretCell);
                }
            }
            double target = aim == null ? 0 : turretTarget(aim);
            double slew = Double.isNaN(turretSlewOverrideRadPerS) ? design.turretSlewRadPerS
                    : turretSlewOverrideRadPerS <= 0 ? Double.POSITIVE_INFINITY : turretSlewOverrideRadPerS;
            // The nearest angle that reads as the target: the short way round, unless the travel window forbids it,
            // when it is the long way (the other side of the window), which a limited turret has to take.
            double travel = Double.isNaN(turretTravelOverrideDeg) ? design.turretTravelDeg
                    : turretTravelOverrideDeg <= 0 ? Double.NaN : turretTravelOverrideDeg;
            double error = AdvantageScopeFrame.wrap(target - turretYaw);
            double goal = turretYaw + error;
            if (design.firingArc && TurretArc.active()) {
                // The robot's turret (TurretSubsystem, TurretArc): an aim behind the firing arc is held at the arc's
                // edge, the edge it held before while the aim stays behind, and the way to the held aim never
                // crosses the robot's back. Its arc is less than a turn, so it never winds and no travel window
                // applies; an aim outside the arc is never on target, so nothing fires at it (an Auto enforces the arc).
                double[] arc = arcTurretGoal(target, turretYaw, arcEdgeDeg);
                goal = arc[0];
                arcEdgeDeg = arc[1];
            } else if (!Double.isNaN(travel)) {
                double half = Math.toRadians(travel) / 2;
                boolean launching = firing || streaming;
                if (goal > half) goal -= 2 * Math.PI;
                else if (goal < -half) goal += 2 * Math.PI;
                goal = Math.max(-half, Math.min(half, goal));
                // Between fire steps the turret unwinds while it has the slack: once wound past TURRET_UNWIND_RAD it
                // takes the other reading of the same bearing, nearer home, so a wide window is not used up on the
                // drive and the unwind never lands inside a fire step (9 Oct 2026: with 720 deg L-Quals unwound 357
                // deg at N_FIRE and its TIP 2 step timed out; with 393 the edge forced the same unwind on the drive).
                if (!launching && Math.abs(goal) > TURRET_UNWIND_RAD) {
                    double other = goal - Math.copySign(2 * Math.PI, goal);
                    if (Math.abs(other) <= half && Math.abs(other) < Math.abs(goal)) goal = other;
                }
                if (Math.abs(goal - turretYaw) > Math.abs(error) + 1e-9 && Math.abs(error) < Math.PI - 1e-9 && aim != null
                        && Double.isNaN(aimedSince) && !longWayFrom.equals(turretCellAndAim(aim))) {
                    longWayFrom = turretCellAndAim(aim);
                    longWayRound++;
                    double s = Math.abs(goal - turretYaw) / slew;
                    longWayS += Double.isInfinite(slew) ? 0 : s;
                    pending.add(String.format(Locale.ROOT, "turret: the long way round, %.0f deg in %.1f s, to stay inside its %.0f deg window",
                            Math.toDegrees(Math.abs(goal - turretYaw)), Double.isInfinite(slew) ? 0 : s, travel));
                }
            }
            double step = slew * LOOP_S;
            turretYaw = Math.abs(goal - turretYaw) <= step ? goal : turretYaw + Math.copySign(step, goal - turretYaw);
            boolean onTarget = aim != null && Math.abs(AdvantageScopeFrame.wrap(target - turretYaw)) < AIM_TOLERANCE_RAD;
            if (!onTarget) {
                aimedSince = Double.NaN;
            } else if (Double.isNaN(aimedSince)) {
                aimedSince = now;
                if (!Double.isNaN(crossedAt) && !crossArrivedReported) {
                    crossArrivedReported = true;
                    pending.add(String.format(Locale.ROOT, "turret: on target %.2f s after the side switch", now - crossedAt));
                }
            }
        }

        /** Which aim a long way round was last reported for (the CELL end and whether a launch is on), so each is counted once. */
        private String longWayFrom = "";

        private String turretCellAndAim(double[] aim) {
            return turretCell + (firing || streaming ? "L" : "T") + (sim.rocker(alliance).raisedEnd());
        }

        /** A fire step's first shot: how long the step waited for the turret, from its start to the turret settling. */
        private void reportTurretWait() {
            if (fireStepReported || design.launcher != RobotDesign.Launcher.TURRET) return;
            fireStepReported = true;
            double waited = Double.isNaN(fireStepStart) || Double.isNaN(aimedSince) ? 0 : Math.max(0, aimedSince - fireStepStart);
            // With where the robot fires from, so every fire spot can be checked against its end (mentor, 9 Oct 2026).
            double[] at = pedro(drive.pose);
            String where = String.format(Locale.ROOT, " (firing from (%.0f, %.0f) at the %s CELL)", at[0], at[1],
                    sim.rocker(alliance).raisedEnd() > 0 ? "high-end" : "low-end");
            pending.add((waited <= 0.011 ? "turret: on target when the fire step began"
                    : String.format(Locale.ROOT, "turret: the fire step waited %.2f s for the turret", waited)) + where);
        }

        /** The name of the Auto's match-clock option (its partner wait), or null if it has none. */
        /** The index of the choice {@code picks} names for {@code option} in the Auto's OPTIONS; -1: as drawn. */
        private int pickedChoice(Class<?> auto, java.util.Map<String, Object> picks, String option) {
            Object picked = picks == null ? null : picks.get(option);
            // BIOBUZZ_AUTO_ENDGAME="TIPS FIRST": the Endgame row for every Auto with no pick of its own, for a
            // study (AutoStudyTest has no picks) or a replay of an Auto as it ran before 22 Nov 2026.
            if (picked == null && org.firstinspires.ftc.teamcode.autokit.AutoOption.ENDGAME.equals(option)) {
                picked = System.getenv("BIOBUZZ_AUTO_ENDGAME");
            }
            if (!(picked instanceof String)) return -1;
            // The menu BuiltAuto shows: the Auto's OPTIONS, with the Endgame row only where its OpMode has it.
            org.firstinspires.ftc.teamcode.autokit.AutoOption[] menu = menu(auto);
            if (menu == null) return -1;
            boolean endgame = org.firstinspires.ftc.teamcode.autokit.AutoOption.ENDGAME.equals(option);
            for (org.firstinspires.ftc.teamcode.autokit.AutoOption o : menu) {
                if (!o.name.equals(option)) continue;
                int index = o.choices.indexOf(picked);
                if (index < 0) throw new IllegalArgumentException(auto.getSimpleName() + ": \"" + option + "\" has no choice \"" + picked + "\": " + o.choices);
                return index == 0 ? -1 : index;
            }
            // A paired three-TIP Auto has no Endgame row and always runs TIPS FIRST: a request that picks PARK FIRST
            // for it asks for a case the robot cannot run, so it fails; TIPS FIRST is what it runs anyway.
            if (endgame && picks != null && picks.get(option) != null
                    && !org.firstinspires.ftc.teamcode.autokit.AutoOption.TIPS_FIRST.equals(picked)) {
                throw new IllegalArgumentException(auto.getSimpleName() + " has no Endgame row (it always runs TIPS FIRST): drop the \""
                        + option + "\": \"" + picked + "\" pick");
            }
            return -1;
        }

        /**
         * The INIT menu the robot shows for a generated Auto: its OpMode's ({@code BuiltAuto.menu()}, which knows whether it
         * has the Endgame row), else, for a class with no OpMode (a stand-in, a draft), its OPTIONS with the Endgame row.
         * Null when the class has no OPTIONS.
         */
        private org.firstinspires.ftc.teamcode.autokit.AutoOption[] menu(Class<?> auto) {
            return MENUS.computeIfAbsent(auto, AutoSim::menuOf);
        }

        private boolean hasOption(Class<?> auto, String option) {
            try {
                for (org.firstinspires.ftc.teamcode.autokit.AutoOption o
                        : (org.firstinspires.ftc.teamcode.autokit.AutoOption[]) auto.getField("OPTIONS").get(null)) {
                    if (o.name.equals(option)) return true;
                }
            } catch (ReflectiveOperationException e) {
                return false;
            }
            return false;
        }

        private String matchSecondsOption(Class<?> auto) {
            try {
                for (org.firstinspires.ftc.teamcode.autokit.AutoOption o
                        : (org.firstinspires.ftc.teamcode.autokit.AutoOption[]) auto.getField("OPTIONS").get(null)) {
                    if (o.kind == org.firstinspires.ftc.teamcode.autokit.AutoOption.Kind.MATCH_SECONDS) return o.name;
                }
            } catch (NoSuchFieldException e) {
                return null;  // exported before INIT options: nothing to set
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException(auto.getName() + ".OPTIONS is unreadable", e);
            }
            return null;
        }

        /**
         * The CELL a LaunchAll fires at, +1 the high-y end, -1 the low-y end: our CELL at the robot's end of the
         * field, as the robot's TurretAimer picks it (with the turret's hysteresis), or, for a launcher fixed
         * to the frame, the end the robot is in (AutoRegistration.aimedLeft).
         */
        private int aimedEnd() {
            if (design.launcher == RobotDesign.Launcher.TURRET && turretCell != 0) return turretCell;
            return pedro(drive.pose)[1] >= FieldSim.CENTRE_IN ? 1 : -1;
        }

        private void spinUp() {
            if (!spinning) {
                spinning = true;
                spinStartedAt = now;
            }
        }

        private boolean launcherReady() {
            return spinning && now - spinStartedAt >= design.spinUpS;
        }
    }

    // ---- The drivetrain ------------------------------------------------------------------------

    /**
     * Drives Pedro paths on a speed profile: up at {@link #accel} to at most {@link #maxSpeed}, slower
     * where the path turns ({@link AutoSim#TURN_SHARE_RAD_PER_S}), braking at {@link #decel} for a slow
     * stretch ahead and to rest at the end; holds still otherwise.
     */
    static final class SimDrive implements AutoDrive {
        Pose pose = new Pose(0, 0, 0);
        Path current;
        double maxSpeed = MAX_SPEED_IN_PER_S;
        double accel = ACCEL_IN_PER_S2;
        /** Braking, in/s²: the same as {@link #accel} unless {@link AutoSim#speed(double, double, double)} says otherwise. */
        double decel = ACCEL_IN_PER_S2;
        /** Turning is rate-limited too: a path ends when the robot is there and facing its way. */
        double maxTurn = RobotDesign.real().maxTurnRadPerS;
        private double length;
        /** A straight run from where the robot was to where the path starts, if it was elsewhere. */
        private double leadIn;
        private double leadFromX, leadFromY;
        private boolean done = true;
        /**
         * Pedro's follower does not stop dead at the end of a path: it reports the path finished as it
         * brakes into the end, and a path started straight after carries the robot's speed on. So a
         * path is done within this far of its end (and facing its way), the robot keeps braking to the
         * end point if nothing follows, and a following path starts at the speed it had, projected
         * onto the new direction. (Mentor review, 1 Oct 2026: the old dead stop was pessimistic.)
         */
        static final double JOIN_IN = 4.0;
        /**
         * How near its end the path under way is called done, inches: {@link #JOIN_IN}, or a grab's
         * {@link AutoSim#GRAB_HAND_OVER_IN} while the path before a grab drives (the grab's approach sets it, and
         * the grab, or the approach's cancel, puts it back).
         */
        double doneWithinIn = JOIN_IN;
        /** The launcher waits until the robot has nearly stopped, as it did when paths stopped dead. */
        static final double FIRE_SPEED_IN_PER_S = 6.0;
        private double entrySpeed;
        private double speedNow;
        /** Seconds of the current path's profile lost to pushing a robot ({@link #slow}), not yet taken off a tick. */
        private double lostS;
        /** The wheels' share between driving and turning, rad/s: see {@link AutoSim#TURN_SHARE_RAD_PER_S}. */
        double turnShare = TURN_SHARE_RAD_PER_S;
        /** The fastest the robot may go at each {@link #limitStep} inches along the run (lead-in and path), braking included. */
        private double[] limits = new double[0];
        private double limitStep = 1;
        /** Inches along the run so far, and the speed along it. */
        private double travelled, along;
        private double lastTickAt = Double.NaN;
        /** Below this the robot creeps, so a run whose limit falls to zero at its end still gets there. */
        static final double CREEP_IN_PER_S = 2.0;

        /** Holds the profile back by {@code seconds}: a robot pushing another moves slower than its path asks. */
        void slow(double seconds) {
            if (current != null) lostS += seconds;
        }

        /**
         * The run's speed limits ({@link #limits}): {@link #maxSpeed}, lowered where the path's heading
         * changes per inch (up to the last {@link #JOIN_IN}, where the robot finishes its turn at its own
         * rate), then braked back from each slow stretch and from rest at the end.
         */
        private void planLimits(double total) {
            int n = Math.max(2, (int) Math.ceil(total / 0.5));
            limitStep = total / n;
            limits = new double[n + 1];
            double before = Double.NaN;
            for (int i = 0; i <= n; i++) {
                double at = i * limitStep, limit = maxSpeed;
                if (at > leadIn && length > 0 && at < total - JOIN_IN) {
                    double heading = current.get(clamp01(current.curve.parameter(clamp01((at - leadIn) / length)))).heading();
                    if (!Double.isNaN(before) && turnShare > 0) {
                        double perInch = Math.abs(AdvantageScopeFrame.wrap(heading - before)) / limitStep;
                        limit = maxSpeed / (1 + maxSpeed * perInch / turnShare);
                    }
                    before = heading;
                } else if (length > 0 && at <= leadIn) {
                    before = current.get(0).heading();
                }
                limits[i] = limit;
            }
            if (!intoEnd) limits[n] = 0;
            for (int i = n - 1; i >= 0; i--) {
                limits[i] = Math.min(limits[i], Math.sqrt(limits[i + 1] * limits[i + 1] + 2 * decel * limitStep));
            }
        }

        /** The limit {@code s} inches along the run, between its samples. */
        private double limitAt(double s) {
            if (limits.length == 0) return maxSpeed;
            double f = Math.max(0, s / limitStep);
            int i = (int) Math.floor(f);
            if (i >= limits.length - 1) return limits[limits.length - 1];
            return limits[i] + (limits[i + 1] - limits[i]) * (f - i);
        }
        private double dirX, dirY;

        /** The path being planned does not brake into its end ({@link #followInto}). */
        private boolean intoEnd;

        /**
         * Follows {@code path} without braking into its end: something there stops the robot (the FLOWER a pick
         * pushes into, which holds the robot an inch or two short of its pose while it still drives).
         */
        void followInto(Path path) {
            intoEnd = true;
            follow(path);
            intoEnd = false;
        }

        @Override
        public void follow(Path path) {
            // Carry the current speed into the new path, as far as it points the same way.
            Pose a = path.get(0), b = path.get(0.02);
            double tx = b.x() - a.x(), ty = b.y() - a.y(), tn = Math.hypot(tx, ty);
            double sameWay = tn < 1e-9 ? 0 : (dirX * tx + dirY * ty) / tn;
            entrySpeed = Math.max(0, speedNow * sameWay);
            current = path;
            lostS = 0;
            length = path.curve.length();
            // A path that starts away from the robot (the endgame guard's park, cut in early): the
            // follower drives to it first, rather than jumping.
            Pose start = path.get(0);
            leadIn = Math.hypot(start.x() - pose.x(), start.y() - pose.y());
            if (leadIn < 1) leadIn = 0;
            leadFromX = pose.x();
            leadFromY = pose.y();
            if (leadIn > 0) entrySpeed = 0;
            planLimits(leadIn + length);
            travelled = 0;
            this.along = Math.min(entrySpeed, limitAt(0));
            lastTickAt = Double.NaN;
            done = false;
            aimHeading = Double.NaN;
        }

        @Override
        public boolean pathDone() {
            return done;
        }

        /**
         * Whether the robot has come to the end of its path, not merely within {@link #JOIN_IN} of it (or follows
         * none): a grab's short moves (a push into a FLOWER, a 2 in back-off) end there, as the robot's do, where
         * {@link #pathDone()} would call them over before they began.
         */
        boolean arrived() {
            return current == null || travelled >= leadIn + length - 1e-6;
        }

        /** Where the path being followed ends (x, y, heading), or null without one. */
        double[] pathEnd() {
            if (current == null) return null;
            Pose end = current.endPose();
            return new double[] {end.x(), end.y(), end.heading()};
        }

        @Override
        public Pose pose() {
            return pose;
        }

        @Override
        public boolean poseReferenced() {
            return true;
        }

        @Override
        public void hold(Pose target) {
            current = null;
            speedNow = 0;
            done = true;
        }

        void tick(double now) {
            if (current == null) {
                speedNow = 0;
                return;
            }
            double total = leadIn + length;
            if (!Double.isNaN(lastTickAt)) {
                double dt = now - lastTickAt;
                double lost = Math.min(lostS, dt);
                lostS -= lost;
                dt -= lost;
                double cap = Math.min(maxSpeed, limitAt(travelled));
                double next = Math.max(Math.min(along + accel * dt, cap), Math.min(CREEP_IN_PER_S, along + accel * dt));
                travelled = Math.min(total, travelled + 0.5 * (along + next) * dt);
                along = next;
            }
            lastTickAt = now;
            double s = travelled;
            double px = pose.x(), py = pose.y();
            // The profile's last step lands on the length only to rounding: finish within a micro-inch.
            boolean arrived = s >= total - 1e-6;
            if (done && arrived) {
                // Braked to the end with nothing following: stand still, square to the path's end.
                speedNow = 0;
                Pose end = current.get(1);
                // Square to the path's end, unless the launcher has since turned it to aim (mentor
                // review: squaring back undid every aiming turn, so a robot 2.4 deg off never fired).
                double want = Double.isNaN(aimHeading) ? end.heading() : aimHeading;
                pose = new Pose(end.x(), end.y(), turned(pose.heading(), want, maxTurn * LOOP_S));
                return;
            }
            Pose goal;
            if (s < leadIn) {
                Pose start = current.get(0);
                double f = s / leadIn;
                goal = new Pose(leadFromX + (start.x() - leadFromX) * f, leadFromY + (start.y() - leadFromY) * f,
                        start.heading());
            } else {
                double completion = length == 0 || arrived ? 1 : (s - leadIn) / length;
                goal = current.get(clamp01(current.curve.parameter(clamp01(completion))));
            }
            // In the last JOIN_IN the robot turns the rest of the way to the end's heading, at its own turn
            // rate, as Pedro does: Belding's short 180° hops reached their end still turning at 130 to 190°/s.
            double want = total - s <= JOIN_IN ? current.get(1).heading() : goal.heading();
            double heading = turned(pose.heading(), want, maxTurn * LOOP_S);
            pose = new Pose(goal.x(), goal.y(), heading);
            double mx = pose.x() - px, my = pose.y() - py, moved = Math.hypot(mx, my);
            speedNow = moved / LOOP_S;
            if (moved > 1e-9) {
                dirX = mx / moved;
                dirY = my / moved;
            }
            Pose end = current.get(1);
            boolean facing = Math.abs(AdvantageScopeFrame.wrap(end.heading() - heading)) < Math.toRadians(arrived ? 1 : 5);
            if (!done && facing && (arrived || total - s <= doneWithinIn)) done = true;
        }

        /** Turns in place toward {@code target} for {@code dt} seconds (an aim); only while idle. */
        /** The heading the launcher last turned toward since the last path started; NaN if none. */
        double aimHeading = Double.NaN;

        void turnToward(double target, double dt) {
            aimHeading = target;
            pose = new Pose(pose.x(), pose.y(), turned(pose.heading(), target, maxTurn * dt));
        }

        private static double turned(double from, double to, double maxStep) {
            double error = AdvantageScopeFrame.wrap(to - from);
            return from + Math.max(-maxStep, Math.min(maxStep, error));
        }

        private static double clamp01(double v) {
            return Math.max(0, Math.min(1, v));
        }
    }

    /** A RED-drawn {x, y, heading} for this alliance: as is, or turned about the field centre. */
    private static double[] forAlliance(double[] p, boolean red) {
        if (red) return p.clone();
        double[] out = p.clone();
        out[0] = FieldSim.FIELD_SIZE_IN - p[0];
        out[1] = FieldSim.FIELD_SIZE_IN - p[1];
        if (p.length > 2) out[2] = AdvantageScopeFrame.wrap(p[2] + Math.PI);
        return out;
    }

    /** As AutoRegistration.aimedLeft: red's left CELL is at the scoring end, blue's at the audience end. */
    static boolean aimedLeft(Alliance alliance, double y) {
        boolean scoringEnd = y >= FieldSim.CENTRE_IN;
        return alliance == Alliance.BLUE ? !scoringEnd : scoringEnd;
    }

    private static double[] pedro(Pose p) {
        return new double[] {p.x(), p.y(), p.heading()};
    }

    private static double[] packed(Path path) {
        Pose[] samples = VisualizerPath.sample(path, 24);
        double[] out = new double[3 * samples.length];
        for (int i = 0; i < samples.length; i++) {
            out[3 * i] = AdvantageScopeFrame.xMeters(samples[i].x(), samples[i].y());
            out[3 * i + 1] = AdvantageScopeFrame.yMeters(samples[i].x(), samples[i].y());
            out[3 * i + 2] = AdvantageScopeFrame.headingRad(samples[i].heading());
        }
        return out;
    }
}
