package org.firstinspires.ftc.teamcode.logging;

import org.firstinspires.ftc.teamcode.subsystems.CornerWheelRules;
import org.firstinspires.ftc.teamcode.localization.StartPositions;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretAim;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.HiveGeometry;
import org.firstinspires.ftc.teamcode.vision.HiveState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * POLLEN, NECTAR and the two HIVE rockers, simulated so a {@code .wpilog} shows them move the way
 * they would: launched in arcs, bouncing off the tiles, walls, robot and each other, rolling to the
 * back of a raised CELL, tipping the HIVE, and spilling out of the CELL that goes down.
 *
 * <p><b>Where it comes from.</b> The approach is FuelSim's (Team 5000 Hammerheads, MIT licence), as
 * Wavelength 3572 used it in FRC 2026 ({@code wavelength3572/Robot-2026}, {@code util/FuelSim}):
 * point-mass spheres, gravity, restitution and friction, fixed sub-steps, the robot as a moving box
 * and the intake as a capture zone. What is BIOBUZZ's own is the HIVE: each rocker is two open-ended
 * boxes on an axle, built from {@link HiveGeometry} (the Competition Manual) and checked against
 * AdvantageScope's field CAD, and it tips because the pieces in it push it over.
 *
 * <p><b>Frame.</b> Pedro inches, seconds, z up from the tiles. Converted to AdvantageScope's frame
 * only when poses are packed for the log ({@link #pieces}, {@link #hiveComponents}).
 *
 * <p><b>Calibrated, measured and placeholder.</b> Sizes and the HIVE come from the manual and the CAD.
 * What makes a HIVE tip, how long a tip takes, how heavy NECTAR is and how high a piece bounces come
 * from {@link HiveCalibration}: things a team measures on a field, which the simulation is fitted
 * to (see {@link HiveCalibration#fit}). The rest (friction, the robot) are the
 * {@code PLACEHOLDER_} constants below. Nothing here runs on a robot.
 */
final class FieldSim {

    // ---- Measured -----------------------------------------------------------------------------

    static final double GRAVITY_IN_PER_S2 = 386.09;
    static final double FIELD_SIZE_IN = 2 * AdvantageScopeFrame.PEDRO_FIELD_CENTER_IN;
    static final double CENTRE_IN = AdvantageScopeFrame.PEDRO_FIELD_CENTER_IN;

    /** Half the width of AdvantageScope's POLLEN model ({@code model_0.glb}, ±0.0356 m). */
    static final double POLLEN_RADIUS_IN = 1.40;
    /** Half the width of AdvantageScope's NECTAR models ({@code model_1/2.glb}, ±0.046 m). */
    static final double NECTAR_RADIUS_IN = 1.80;

    /** A settled CELL's tilt, and so the rocker's end stops. */
    static final double TILT_RAD = Math.toRadians(HiveGeometry.CELL_TILT_DEG);
    static final double PIVOT_Z_IN = HiveGeometry.PIVOT_AXIS_HEIGHT_IN;
    /** Along the rocker from the axle: a CELL's closed back and its open end. */
    static final double CELL_BACK_IN = HiveGeometry.CELL_SPACING_IN / 2;
    static final double CELL_OPENING_IN = CELL_BACK_IN + HiveGeometry.CELL_DEPTH_IN;
    static final double CELL_HALF_WIDTH_IN = HiveGeometry.OPENING_WIDTH_IN / 2;
    /**
     * A CELL's floor, relative to the axle with the rocker level. Derived from the manual: the
     * raised opening's bottom edge is {@link HiveGeometry#OPENING_BOTTOM_HEIGHT_IN} up. The CAD has
     * it at −1.45 in; this gives −1.34.
     */
    static final double CELL_FLOOR_IN = (HiveGeometry.OPENING_BOTTOM_HEIGHT_IN - PIVOT_Z_IN
            - CELL_OPENING_IN * Math.sin(TILT_RAD)) / Math.cos(TILT_RAD);
    static final double CELL_ROOF_IN = CELL_FLOOR_IN + HiveGeometry.OPENING_HEIGHT_IN;
    /** The red HIVE is on the low-x side (CAD); each is centred half the centre spacing out. */
    static final double RED_HIVE_X_IN = CENTRE_IN - HiveGeometry.HIVE_CENTER_TO_CENTER_IN / 2;
    static final double BLUE_HIVE_X_IN = CENTRE_IN + HiveGeometry.HIVE_CENTER_TO_CENTER_IN / 2;

    /** The HIVE frame's two foot bars, which run along y at its sides (CAD: 2.2 in tall). */
    static final double FOOT_BAR_HALF_SPAN_X_IN = HiveGeometry.FRAME_WIDTH_IN / 2;
    static final double FOOT_BAR_HALF_LENGTH_IN = HiveGeometry.FRAME_DEPTH_IN / 2;
    static final double FOOT_BAR_HALF_WIDTH_IN = 1.0;
    static final double FOOT_BAR_HEIGHT_IN = 2.2;

    /** The simulated robot's box: the real robot's frame ({@link RobotDesign#REAL_FRAME_IN}). */
    static final double ROBOT_SIZE_IN = RobotDesign.REAL_FRAME_IN;
    /** The standard design's intake ({@link RobotDesign#intakeWidthIn}), for planners that aim at it. */
    static final double INTAKE_HALF_WIDTH_IN = 7.0;
    /** Competition Manual G407: a robot may not control more than 4 SCORING ELEMENTS. */
    /** How many pieces a robot holds at once (G407's limit is 4; BIOBUZZ_AUTO_CAPACITY tries another in a study). */
    static int ROBOT_CAPACITY = 4;
    /**
     * The transfer's lane (RobotDesign#laneCapacity; Transfer v3, the transfer chat, 7 Oct 2026): pieces queue nose to
     * tail from a backstop to the intake roller's axle, and one is held once its centre is behind the axle. The
     * backstop is this far behind the axle.
     */
    static final double LANE_LENGTH_IN = 12.43;

    /**
     * Whether {@code bot} has room for one more piece of {@code kind}: at most 4 (G407) and, with the lane, a load fits
     * if its diameters less the last piece's radius come to at most {@link #LANE_LENGTH_IN} (4 POLLEN, 3 NECTAR, or 3
     * NECTAR and a POLLEN; not 5 POLLEN or 4 NECTAR).
     */
    static boolean hasRoom(Bot bot, Kind kind) {
        if (bot.stored.size() >= ROBOT_CAPACITY) return false;
        if (!bot.design.laneCapacity) return true;
        double length = kind.radius;
        for (Piece q : bot.stored) length += 2 * q.kind.radius;
        return length <= LANE_LENGTH_IN;
    }

    /** Whether {@code bot} is full: no room even for a POLLEN, the smallest piece. */
    static boolean full(Bot bot) {
        return !hasRoom(bot, Kind.POLLEN);
    }
    /** Competition Manual §10.3.4: every robot starts the match holding exactly 4 POLLEN. */
    static final int PRELOAD_POLLEN = 4;
    /** How far a rocker must swing off its stop before its TIP counts as started. */
    static final double TIP_STARTED_RAD = Math.toRadians(5);
    /**
     * The dampers at each end of the rocker (mentor review: the TIP looked too fast at the end): in
     * the last few degrees before a stop the swing slows to this fraction. The calibration still
     * makes a whole TIP take its measured time, so the middle of the swing is quicker to match.
     * Placeholders until the TIP is filmed (issue #147).
     */
    static final double PLACEHOLDER_DAMPER_ZONE_RAD = Math.toRadians(6);
    static final double PLACEHOLDER_DAMPER_FACTOR = 0.3;

    // ---- Placeholders: not published, replace with measurements -------------------------------

    static final double PLACEHOLDER_WALL_RESTITUTION = 0.45;
    /**
     * A piece rolling or skipping into the foot of a field wall keeps this much of its speed, not
     * {@link #PLACEHOLDER_WALL_RESTITUTION}. From IMG_2579 (9 Dec 2026, 120 fps, 20245's R-Solo-3TIP run, filmed over
     * the audience wall at the RIGHT end): TIP 1 dumped 3 NECTAR and 3 POLLEN; five reached the audience wall about 2 s
     * after the rocker moved, still skipping at 30 in/s or so, and all five stopped within a few inches of it inside
     * a second (2 NECTAR and 2 POLLEN side by side, in front of where the robot started, and they lay there for the
     * rest of the Auto). At 0.45 a NECTAR left the wall at 15 in/s and, slowing at
     * {@link #FILMED_NECTAR_ROLLING_DECEL_IN_PER_S2}, crossed the field. One film, one wall: low confidence.
     */
    static final double FILMED_WALL_FOOT_RESTITUTION = 0.1;
    /** A piece whose centre is no higher than this above its own radius meets the wall's foot. */
    static final double WALL_FOOT_HEIGHT_IN = 4.0;
    static double wallFootRestitution = FILMED_WALL_FOOT_RESTITUTION;

    static double wallRestitution(Piece p) {
        return bounce(p.z < p.kind.radius + WALL_FOOT_HEIGHT_IN ? wallFootRestitution : PLACEHOLDER_WALL_RESTITUTION);
    }
    static final double PLACEHOLDER_PIECE_RESTITUTION = 0.5;
    static final double PLACEHOLDER_HIVE_RESTITUTION = 0.2;
    /**
     * Restitution off the robot's surfaces (body, flaps and guides unless a design sets its own). 0.4 was measured on
     * the mentor's black lane-bar foam over a hard backing (the lab's drop test, 10 Oct 2026: POLLEN about 0.40,
     * NECTAR about 0.38, one slow-motion drop each); the body's surfaces (polycarbonate, aluminium, printed parts) are
     * assumed equal until measured, so this is a pessimistic placeholder for them, to be split into face and body
     * when Monday's set says they differ. 0.1 was the guess before it.
     */
    static final double ROBOT_RESTITUTION = 0.4;
    /**
     * Fraction of sliding speed lost per second in contact with a surface: a robot, the HIVE, a CELL, a
     * wall. Not on the tiles alone: a piece rolling on the tiles slows only by {@link #FILMED_ROLLING_DECEL_IN_PER_S2}.
     */
    static final double PLACEHOLDER_CONTACT_FRICTION = 2.5;
    /**
     * Rolling resistance on foam tiles: a steady slowing, so a rolling piece stops, in/s². From the
     * World Record match video (6 Oct 2026, YouTube 495akYrSr2U, tripod, 30 fps; doc/rolling.md): two
     * NECTAR from the blue TIP rolled at a steady ~23 in/s for 1.3 s with no slowing the video can
     * show, and the red TIP's NECTAR rolled from where it landed (~42 in out) to the alliance wall
     * within ~1.5 s. At 12 in/s², with contact friction on the tiles as well (before 6 Oct), a piece
     * stopped within ~1 s and ~20 in. 4 is an upper bound from those clips; a lone POLLEN in Team Orange
     * 16409's test Auto video (YouTube CBCioC3x-vc) slowed at about 3 in/s², inside the per-piece spread.
     */
    static final double FILMED_ROLLING_DECEL_IN_PER_S2 = 4.0;
    /**
     * NECTAR rolls freer: about 1.5 in/s² (0–3, five tracks) against POLLEN's 3.9 on the Saline event tiles
     * (doc/saline-piece-physics.md, issue #168). Low confidence; it makes spilled NECTAR reach a wall more often.
     */
    static final double FILMED_NECTAR_ROLLING_DECEL_IN_PER_S2 = 1.5;

    static double rollingDecel(Kind kind) {
        return kind == Kind.POLLEN ? FILMED_ROLLING_DECEL_IN_PER_S2 : FILMED_NECTAR_ROLLING_DECEL_IN_PER_S2;
    }
    /** Height of the simulated robot's body; pieces hit it below this. */
    static final double PLACEHOLDER_ROBOT_HEIGHT_IN = 14.0;
    /** Where a launched piece leaves the robot: forward of centre, and up. */
    static final double PLACEHOLDER_EXIT_FORWARD_IN = 4.0;
    /** Above the robot body ({@link #PLACEHOLDER_ROBOT_HEIGHT_IN}), so a launch clears its own robot. */
    static final double PLACEHOLDER_EXIT_HEIGHT_IN = 17.0;
    /** Shot-to-shot spread: speed as a fraction, and angle in radians, one sigma. */
    static final double PLACEHOLDER_SPEED_SPREAD = 0.015;
    static final double PLACEHOLDER_ANGLE_SPREAD_RAD = Math.toRadians(0.8);

    static final int SUBSTEPS = 20;

    /**
     * For sensitivity checks only: scale the placeholder friction and shot spread, to see whether
     * a conclusion survives the guesses being wrong. 1 is the placeholder itself. frictionScale is slow
     * tiles: it scales the tiles' and field walls' rolling and contact friction, nothing else's (not a
     * CELL's, so it changes how far a spill rolls, not where it lands).
     */
    static double frictionScale = 1;
    /** Scales every bounce (tiles, walls, robots, the HIVE, other pieces), for testing what the guesses change. */
    static double bounceScale = 1;
    /** Scales how fast a loaded rocker swings over, for the same reason. */
    static double swingScale = 1;

    static double bounce(double e) {
        return Math.min(0.95, e * bounceScale);
    }
    static double spreadScale = 1;
    /**
     * How untidy spills are (mentor review: pieces ended up lined against the wall). 1 = the
     * placeholders below, 0 = none. Each piece rolls with its own resistance, the tiles are slightly
     * uneven, and a piece leaving a CELL gets a small random kick and spin. Drawn from its own
     * random stream, so the shots of a seed are unchanged.
     */
    static double spillVariety = 1;
    static final double PLACEHOLDER_ROLL_SPREAD = 0.35;
    /** Under the rolling resistance of nearly every piece, so a slope steers a rolling piece but never keeps it going. */
    static final double PLACEHOLDER_TILE_SLOPE_IN_PER_S2 = 1.5;
    static final double PLACEHOLDER_SPILL_KICK_IN_PER_S = 4.0;
    /**
     * A spilled piece's speed as it leaves the lowered CELL, as a fraction of what it gathered rolling
     * down the CELL's floor (only out of a CELL that is tipping or down: a shot rebounding out of the
     * raised CELL keeps its speed). From the 3 Oct 2026 films (IMG_1957–1960, 120 fps): real pieces
     * pour off the lip and arc out a little, first touching the tiles just under 2 tiles, about 42 in,
     * from the alliance wall (mentor's estimate from the films, 4 Oct; 0.25 before that, from a photo,
     * landed them about 5 in nearer the CELL), about 1.15–1.2 s after the rocker starts to move.
     * Rolling freely (1.0) they land at about 36 in. At 0.6 the simulated first touch is 36–43 in out,
     * median 42, 1.11 s after the TIP starts. {@link SpillLandingTest} checks the fit.
     */
    static final double FILMED_SPILL_EXIT_SCALE = 0.6;
    /**
     * Sideways speed a hard landing on the tiles adds, in a random direction, as a fraction of the
     * landing speed (times 0.5–1.5 at random). Wiffle balls bounce off foam at an angle: in the 3 Oct
     * 2026 films a spill fans out in every direction within half a second of landing and is spread
     * across the field within 3 s, pieces 2–3 ft away 0.4 s after landing. At 0.3 the simulated
     * pieces are 21 in from where they landed after 0.5 s (p90 41), and 3 s after the TIP lie anywhere
     * from the wall to 86 in out. Refitted 6 Oct 2026 to the same films once pieces stopped dragging on
     * the tiles ({@link #FILMED_ROLLING_DECEL_IN_PER_S2}; 0.45 before, against the old drag); {@link SpillLandingTest} prints
     * the spread (BIOBUZZ_BOUNCE_SCATTER reprints the fit). Only landings faster than {@link #BOUNCE_SCATTER_MIN_IN_PER_S}: a rolling piece stays put.
     * Refitted again 7 Oct 2026 once the kick followed the throw ({@link #FILMED_BOUNCE_SCATTER_SPREAD_RAD}): 0.1
     * puts the median piece 24 in from its landing point 0.5 s later (p90 30; the films 24, the event 12–20) and most
     * of the spill within 16 in of the alliance wall 3 s after the TIP, as the event stream shows; 0.3 along the throw
     * sent it 35 in and 43 in out.
     */
    static final double FILMED_BOUNCE_SCATTER = 0.1;
    static double bounceScatter = FILMED_BOUNCE_SCATTER;
    static final double BOUNCE_SCATTER_MIN_IN_PER_S = 30;
    /**
     * The kick's direction: within this many radians of the piece's horizontal velocity (the rocker's throw),
     * not any direction. At Saline nearly every spilled piece headed for the alliance wall, few sideways and
     * fewer back toward the HIVE (doc/saline-piece-physics.md, issue #168); a random direction sent a third of
     * them back. A piece landing without horizontal speed still kicks any way.
     */
    static final double FILMED_BOUNCE_SCATTER_SPREAD_RAD = Math.toRadians(60);
    static double spillExitScale = FILMED_SPILL_EXIT_SCALE;
    /**
     * How long a TIP takes, seconds, drawn afresh for each TIP from this range (mentor, 6 Oct 2026): the
     * videos in doc/tip-timing.md show 0.55-1.15 s, depending on how far past its tipping weight a CELL
     * is loaded, how hard the pieces arrive and where they settle; this is the middle 90% of that.
     * The HIVE is calibrated to {@link HiveCalibration}'s tip time, and each TIP's swing is scaled so a
     * calibration load would take the drawn time. Null: every TIP at the calibrated speed.
     */
    static final double[] FILMED_TIP_SECONDS = {0.58, 1.12};
    static double[] tipSecondsRange = FILMED_TIP_SECONDS;
    /**
     * The dwell: how long a raised CELL whose load is over its tipping weight sits on its stop before the rocker moves,
     * counted from the last piece to land in it, drawn afresh per TIP. Counted from the last piece because that is how
     * the TIP lag is measured (last ball leaves to CELL settled, {@code TeamCode/autos/timing-terms.md}) and how the
     * films show it: the rocker creeps from the moment the last ball lands, and a CELL at its weight that sat still for
     * 7 s went 2.4 s after a partner added three more (M-3, Belding). The length depends on how far past its tipping
     * weight the CELL is, in POLLEN at the load's mean lever: up to {@link #AT_WEIGHT_UP_TO_POLLEN} past it is "at its
     * tipping weight" and draws from {@link #MEASURED_TIP_DWELL_SECONDS}, skewed by {@link #MEASURED_TIP_DWELL_SKEW}
     * toward the short end with a slow tail; from {@link #WELL_PAST_FROM_POLLEN} past it is "well past" and waits
     * {@link #MEASURED_TIP_DWELL_WELL_PAST_S}; in between in proportion. The two bands are the films': four POLLEN on the
     * three NECTAR a raised CELL starts with (1 to 2 POLLEN past, by field) and eight in an empty CELL were at weight,
     * last ball to CELL settled 3.4 to 6.5 s, median 3.9 (13 films); nine or more pieces were well past, 2.2 to 2.5 s
     * (3 films). The values are set so the simulator's last ball to TIP lands on those ({@code TipLagTest}). The
     * {@code Tip} trigger and the robot's HiveTracker see the rocker start to move, so this is a state before the swing,
     * not a longer swing. Null: no dwell. Until 22 Nov 2026 the default was Saline's 0.25 to 3.4 s from the ball that
     * took the CELL over, which with the hits (below) gave a last ball to TIP of about 1 s.
     */
    static final double[] MEASURED_TIP_DWELL_SECONDS = {2.0, 5.1};
    /** The at-weight draw is the range's low end plus its width times a uniform draw to this power: median near the low end, a slow tail. */
    static final double MEASURED_TIP_DWELL_SKEW = 2.6;
    /** The dwell of a CELL well past its tipping weight, seconds. */
    static final double MEASURED_TIP_DWELL_WELL_PAST_S = 1.1;
    /** POLLEN past the tipping weight that still count as at it, and from which a CELL is well past it. */
    static final double AT_WEIGHT_UP_TO_POLLEN = 2.0, WELL_PAST_FROM_POLLEN = 2.5;
    /** The dwell of a CELL well past its tipping weight; a calibration may set its own. */
    static double tipDwellOverloadedS = MEASURED_TIP_DWELL_WELL_PAST_S;
    static double[] tipDwellRange = MEASURED_TIP_DWELL_SECONDS;
    /** Robots' restitution on its own, apart from bounceScale (mentor review). */
    static double robotRestitution = ROBOT_RESTITUTION;

    /** A flap's or guide's restitution: its own (RobotDesign#flapRestitution) or the robot's. */
    static double flapRestitution(RobotDesign d) {
        return Double.isNaN(d.flapRestitution) ? robotRestitution : d.flapRestitution;
    }
    // ---- Air: off unless a run asks for it (AutoSim's launcher aims as if there were none) ---------

    /** AndyMark's masses: POLLEN 0.055 lb, NECTAR 0.091 lb. */
    static final double POLLEN_MASS_KG = 0.0249;
    static final double NECTAR_MASS_KG = 0.0413;
    static final double AIR_DENSITY_KG_PER_M3 = 1.2;
    /**
     * Drag and backspin lift of a 26-hole (indoor) pickleball, which POLLEN and NECTAR are built like:
     * free-flight measurements found C_D ≈ 0.45 and, with backspin, C_L ≈ 0.2 (Tennis Warehouse
     * University, "Pickleball Aerodynamics"). Lift grows to that by a spin number r·ω/v of
     * {@link #LIFT_FULL_SPIN}; topspin pushes down the same way. Not measured on BIOBUZZ pieces.
     */
    static final double PLACEHOLDER_DRAG_COEFFICIENT = 0.45;
    static final double PLACEHOLDER_LIFT_COEFFICIENT = 0.20;
    static final double LIFT_FULL_SPIN = 0.25;

    /** Drag and spin lift on pieces in flight. */
    boolean air;

    static double massKg(Kind kind) {
        return kind == Kind.POLLEN ? POLLEN_MASS_KG : NECTAR_MASS_KG;
    }

    /** Applies drag and spin lift for {@code h} seconds. */
    private static void applyAir(Piece p, double h) {
        double speedIn = Math.sqrt(p.vx * p.vx + p.vy * p.vy + p.vz * p.vz);
        if (speedIn < 1e-6) return;
        double radiusM = p.kind.radius * AdvantageScopeFrame.METERS_PER_INCH;
        double area = Math.PI * radiusM * radiusM;
        // a = (½ ρ C A / m) v², in m/s² for v in m/s; in inches that is k · 0.0254 · v_in².
        double k = 0.5 * AIR_DENSITY_KG_PER_M3 * area / massKg(p.kind) * AdvantageScopeFrame.METERS_PER_INCH;
        double drag = k * PLACEHOLDER_DRAG_COEFFICIENT * speedIn * h;
        p.vx -= drag * p.vx;
        p.vy -= drag * p.vy;
        p.vz -= drag * p.vz;
        // Lift along ω × v.
        double lx = p.wy * p.vz - p.wz * p.vy, ly = p.wz * p.vx - p.wx * p.vz, lz = p.wx * p.vy - p.wy * p.vx;
        double ln = Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (ln < 1e-9) return;
        double w = Math.sqrt(p.wx * p.wx + p.wy * p.wy + p.wz * p.wz);
        double spinNumber = w * p.kind.radius / speedIn;
        double cl = PLACEHOLDER_LIFT_COEFFICIENT * Math.min(1, spinNumber / LIFT_FULL_SPIN);
        double lift = k * cl * speedIn * speedIn * h / ln;
        p.vx += lift * lx;
        p.vy += lift * ly;
        p.vz += lift * lz;
    }

    /** Contacts slower than this do not bounce. */
    static final double RESTING_IN_PER_S = 6.0;

    // ---- State --------------------------------------------------------------------------------

    enum Kind {
        POLLEN(POLLEN_RADIUS_IN),
        RED_NECTAR(NECTAR_RADIUS_IN),
        BLUE_NECTAR(NECTAR_RADIUS_IN);

        final double radius;

        Kind(double radius) {
            this.radius = radius;
        }

        static Kind of(String name) {
            switch (name) {
                case "Pollen": return POLLEN;
                case "Red Nectar": return RED_NECTAR;
                case "Blue Nectar": return BLUE_NECTAR;
                default: throw new IllegalArgumentException("unknown piece " + name);
            }
        }
    }

    enum Where { FIELD, OUTSIDE, ROBOT }

    static final class Piece {
        final Kind kind;
        Where where;
        double x, y, z, vx, vy, vz;
        /** Orientation (Pedro frame), so a rolling piece visibly rolls. */
        double qw = 1, qx, qy, qz;
        double wx, wy, wz;
        /** Index into {@link #flowers} while it is still stacked in a Flower holder, else −1. */
        int flower = -1;
        /** The CELL it is in, or null. */
        HiveCell cell;
        /** This piece's rolling resistance relative to the placeholder (pieces differ; see spillVariety). */
        double rollScale = 1;
        /** An intake that just failed to grab it does not try again before this time. */
        double rejectedUntil = -1;
        /** A miss at an intake is reported once per 0.3 s per piece (events "miss: ..."), not every step. */
        double missLoggedUntil = -1;
        /**
         * The robot that launched it, until the shot is resolved: it scored (no event), or came down on the tiles
         * (event "miss: shot-hive ..." if it hit the HIVE on the way, else "miss: shot-short/long/wide ...").
         */
        Bot shotBy;
        boolean shotHitHive;
        double[] shotFrom, shotAim;
        /** The robot that just launched it, until it has left that robot's outline; else null. */
        Bot launchedBy;
        /**
         * The robot whose corner wheel holds it ({@link FieldSim#rake}), or null: on its left wheel
         * ({@link #rakeSide} +1) or its right (-1), its centre {@link #rakeAsideIn} from the robot's centre line.
         */
        Bot rakedBy;
        int rakeSide;
        double rakeAsideIn;
        /** The robot whose intake last took it, and when (FieldSim time); null and NaN if none has. */
        Bot capturedBy;
        double capturedAt = Double.NaN;
        /** When it has reached the launcher through the transfer ({@link RobotDesign#transferFeedS}); launchable from then. */
        double readyAt = Double.NEGATIVE_INFINITY;
        /**
         * Whether, since it last left a CELL, it has touched something other than a robot: the
         * tiles, a field wall, the HIVE's feet, a parked robot, or a piece that already had. G409
         * lets a robot touch a spilled piece only after that.
         */
        boolean touchedTile = true;
        /**
         * Whether a robot touched it after it left a CELL and before it reached the tiles: what G409
         * forbids for a TIP's spill ("may not catch or deflect ... unless and until that SCORING
         * ELEMENT contacts anything else besides that ROBOT"). See {@link #touchedTile}.
         */
        boolean robotBeforeTile;
        /**
         * Which part of a robot that was, counted apart because a referee may not call a piece that
         * lands on a thin guide (mentor, 5 Oct 2026): a guide (a flap, {@link RobotDesign#flapOutIn},
         * or a side wall, {@link RobotDesign#sideWallsSlideIn}), or the frame. Both can be set.
         */
        boolean flapBeforeTile, frameBeforeTile;

        Piece(Kind kind, Where where, double x, double y, double z) {
            this.kind = kind;
            this.where = where;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    /** One alliance's HIVE: a rocker on the shared axle, with a CELL at each end. */
    static final class Rocker {
        final Alliance alliance;
        final double centreX;
        /** About +x (Pedro); positive raises the high-y (SCORING) end. */
        double angle;
        double rate;
        int tips;
        /** Held on its stop whatever is in it: for fitting the calibration. */
        boolean locked;
        /** Seconds the last completed TIP took, from leaving one stop to reaching the other. */
        double lastTipSeconds = Double.NaN;
        private double tipFrom;
        private double leftStopAt;
        /** This TIP's swing speed against the calibrated one ({@link #tipSecondsRange}). */
        private double swingFactor = 1;
        /** When the load first beat the hold on this stop (NaN: it has not), and this dwell's draw in 0–1. */
        private double dwellFrom = Double.NaN;
        private double dwellDraw;
        /** The most pieces this HIVE's CELLs have held in this dwell: one more restarts it ({@link #tipDwellRange}). */
        private int dwellPieces;
        /**
         * TIPs started: counts up once a rocker has swung {@link #TIP_STARTED_RAD} off its stop,
         * like the robot's {@code HiveTracker.tipsStarted()}; a piece rolling in that lifts it a
         * little does not count.
         */
        int tipsStarted;
        private boolean startCounted;
        /** TIPs a hit started with the load under the holding torque ({@link FieldSim#kick}): the hits made them. */
        int knockedTips;
        private boolean knockedUnder;
        /** Off its stop because of hits (not its load): further hits still count until it is back on a stop. */
        private boolean knockedOff;
        /** The biggest single step a hit has given it, radians. */
        double kickedRad;

        Rocker(Alliance alliance, double centreX) {
            this.alliance = alliance;
            this.centreX = centreX;
            angle = builtAngle();
            tipFrom = angle;
        }

        /** As the CAD has it, which is the match start: each alliance's RIGHT CELL up. */
        double builtAngle() {
            return angleFor(HiveState.RIGHT_CELL_UP);
        }

        /** The red RIGHT CELL is the AUDIENCE (low y) one, the blue one the SCORING one. */
        double angleFor(HiveState state) {
            boolean scoringUp = (alliance == Alliance.BLUE) == (state == HiveState.RIGHT_CELL_UP);
            return scoringUp ? TILT_RAD : -TILT_RAD;
        }

        HiveState state() {
            if (angle >= TILT_RAD - 1e-9) return alliance == Alliance.BLUE ? HiveState.RIGHT_CELL_UP : HiveState.LEFT_CELL_UP;
            if (angle <= -TILT_RAD + 1e-9) return alliance == Alliance.BLUE ? HiveState.LEFT_CELL_UP : HiveState.RIGHT_CELL_UP;
            return HiveState.TRANSITION;
        }

        /** The CELL at the high-y end ({@code end = +1}) or the low-y end ({@code −1}). */
        HiveCell cell(int end) {
            if (alliance == Alliance.RED) return end > 0 ? HiveCell.RED_SCORING : HiveCell.RED_AUDIENCE;
            return end > 0 ? HiveCell.BLUE_SCORING : HiveCell.BLUE_AUDIENCE;
        }

        /** The end that is up now: +1, −1, or 0 mid-tip. */
        /** The end that was raised when the current (or last) swing started: its CELL comes down, and spills that way. */
        int fallingEnd() {
            return tipFrom > 0 ? 1 : -1;
        }

        int raisedEnd() {
            HiveState s = state();
            if (s == HiveState.TRANSITION) return 0;
            return angle > 0 ? 1 : -1;
        }

        /** World (Pedro) → rocker frame {u across, v along, w up from the axle, rocker level}. */
        double[] toLocal(double x, double y, double z) {
            double dy = y - CENTRE_IN, dz = z - PIVOT_Z_IN;
            double c = Math.cos(angle), s = Math.sin(angle);
            return new double[] {x - centreX, dy * c + dz * s, -dy * s + dz * c};
        }

        double[] toWorld(double u, double v, double w) {
            double c = Math.cos(angle), s = Math.sin(angle);
            return new double[] {centreX + u, CENTRE_IN + v * c - w * s, PIVOT_Z_IN + v * s + w * c};
        }

        /** A rocker-frame direction in the world. */
        double[] dirToWorld(double u, double v, double w) {
            double c = Math.cos(angle), s = Math.sin(angle);
            return new double[] {u, v * c - w * s, v * s + w * c};
        }

        /** Which end's CELL the local point is inside, or 0. */
        static int cellAt(double[] local) {
            double v = Math.abs(local[1]);
            boolean inside = Math.abs(local[0]) < CELL_HALF_WIDTH_IN && v > CELL_BACK_IN && v < CELL_OPENING_IN
                    && local[2] > CELL_FLOOR_IN && local[2] < CELL_ROOF_IN;
            return inside ? (local[1] > 0 ? 1 : -1) : 0;
        }

        /** The middle of the raised CELL's opening, in the world, or null mid-tip. */
        double[] openingCentre() {
            int end = raisedEnd();
            if (end == 0) return null;
            return toWorld(0, end * CELL_OPENING_IN, (CELL_FLOOR_IN + CELL_ROOF_IN) / 2);
        }

        /** A point just inside the raised CELL, the best place to aim. */
        double[] aimPoint() {
            int end = raisedEnd();
            if (end == 0) return null;
            return aimPointFor(end);
        }

        /** The same point for the CELL at {@code end} (+1 high y, -1 low y), raised or not: where a turret pre-aims. */
        double[] aimPointFor(int end) {
            return toWorld(0, end * (CELL_OPENING_IN - 2.5), CELL_FLOOR_IN + 0.45 * HiveGeometry.OPENING_HEIGHT_IN);
        }
    }

    final List<Piece> pieces = new ArrayList<>();
    final List<double[]> flowers = new ArrayList<>();
    final Rocker red = new Rocker(Alliance.RED, RED_HIVE_X_IN);
    final Rocker blue = new Rocker(Alliance.BLUE, BLUE_HIVE_X_IN);
    private final Rocker[] rockers = {red, blue};
    final Random random;
    /** Spill and catch variety, apart from {@link #random} so a seed's shots do not change. */
    private final Random variety;
    /** Each TIP's speed ({@link #tipSecondsRange}): its own stream, so the others draw as before. */
    private final Random tipTiming;
    private final Random tipDwell;
    /** A gentle unevenness per 12 in square of tiles: the sideways pull, in/s². */
    private final double[][][] tileSlope = new double[12][12][2];
    private final List<String> events = new ArrayList<>();

    /**
     * A robot on the field, as its caller last placed it: an 18 in box that pushes pieces, an intake
     * that takes them, and the pieces it holds. Several can share a field, each driven by its own
     * caller.
     */
    static final class Bot {
        private boolean present;
        private double x, y, h, vx, vy, w;
        /** How fast the robot is moving, in/s, and turning, rad/s (for firing only when still). */
        double speed() { return Math.hypot(vx, vy); }
        double spin() { return Math.abs(w); }
        private double prevX, prevY, prevH;
        private boolean intaking;
        private double lastCaptureAt = Double.NEGATIVE_INFINITY;
        final List<Piece> stored = new ArrayList<>();
        /**
         * Its mechanisms; the plain {@link RobotDesign#standard} unless the caller sets one. AutoSim always sets
         * one; only the logging desk-check match ({@link SimulatedMatch}) uses this.
         */
        RobotDesign design = RobotDesign.standard();
        /** The shot under way is an Auto's LaunchOneAimed, which adds master's NECTAR boost ({@link #launchTicks}). */
        boolean boostNectar;
        /**
         * How far out its side walls are ({@link RobotDesign#sideWallsSlideIn}), 0 (in) to 1 (out).
         * Its caller moves it; the walls stop pieces only while it is above 0.
         */
        double wallsOut;
        /** A flow-through intake's back gate (RobotDesign#flowThrough): open, a 5th piece pushes the first out the back. */
        boolean gateOpen;
        /** How far down its FLOWER extractor is ({@link RobotDesign#extractorSeatIn}), 0 stowed to 1 down. Its caller moves it. */
        double extractorDown;
        /** This seat's lateral error (RobotDesign#seatErrorIn), drawn by its caller each time the extractor comes down. */
        double seatErrorIn;
        /**
         * Which flap a one-armed design has down now: +1 its left, -1 its right, 0 as its design says.
         * Its caller sets it ({@link RobotDesign#flapTowardCentre}).
         */
        int flapsOnly;
        /** How far its slide intake is out ({@link RobotDesign#slideMaxIn}), in. Its caller moves it. */
        double slideOut;
        /** Its flaps are still folded ({@link RobotDesign#flapsAfterStart}). Its caller sets it. */
        boolean flapsFolded;
        /**
         * A GARDEN gather is pressing the intake onto a GARDEN's row ({@link FieldSim#gardenRow}): a POLLEN of
         * that row the mouth touches is taken at once, with no {@link RobotDesign#intakeIntervalS} and no grab
         * miss. Its caller sets it for the drive in and the dwell.
         */
        boolean gardenGather;
        /**
         * The pieces each corner wheel holds ({@link RobotDesign#cornerWheels}), in the order they touched it: 0 its
         * right wheel, 1 its left. A wheel rakes the first; the rest wait on it.
         */
        @SuppressWarnings("unchecked")
        private final List<Piece>[] onWheel = new List[] {new ArrayList<Piece>(), new ArrayList<Piece>()};
        /** How many pieces its corner wheels have handed to the intake so far. */
        int rakedIn;

        /** How many pieces its corner wheels hold now. */
        int onWheels() {
            return onWheel[0].size() + onWheel[1].size();
        }

        /**
         * Where the robot is this loop. The previous pose and this one are blended across the
         * sub-steps, so a moving robot sweeps pieces instead of jumping over them.
         */
        void set(double x, double y, double heading, double vx, double vy, double omega, boolean intake) {
            if (!present) {
                prevX = x;
                prevY = y;
                prevH = heading;
            } else {
                prevX = this.x;
                prevY = this.y;
                prevH = h;
            }
            present = true;
            this.x = x;
            this.y = y;
            h = heading;
            this.vx = vx;
            this.vy = vy;
            w = omega;
            intaking = intake;
        }

        double[] pose() {
            return new double[] {x, y, h};
        }

        /** Whether its intake is running this loop. */
        boolean intaking() {
            return intaking;
        }

        /** Whether its launcher is set to throw over the back (RobotDesign#launchesBothWays). */
        boolean launchingBack;

        /** Where a launched piece leaves it, {@code sideIn} to its left of the centre line. */
        double[] exitPoint(double sideIn) {
            double toward = launchingBack ? h + Math.PI : h;
            double c = Math.cos(toward), s = Math.sin(toward);
            double ahead = design.exitForwardIn;
            return new double[] {x + ahead * c - sideIn * s, y + ahead * s + sideIn * c, design.exitHeightIn};
        }
    }

    /** Every robot on the field; the first is the one the single-robot methods below act on. */
    final List<Bot> bots = new ArrayList<>();
    final Bot main = addBot();
    /** What {@link #main} holds. */
    final List<Piece> stored = main.stored;
    /** Robots that stand still (a partner that does not move): {x, y, heading} each, 18 in square. */
    final List<double[]> parkedRobots = new ArrayList<>();

    /** Another robot on the field, which its caller places each loop with {@link Bot#set}. */
    Bot addBot() {
        Bot b = new Bot();
        bots.add(b);
        return b;
    }

    /** The physical constants {@link HiveCalibration#fit} chose. */
    static final class Physics {
        /** NECTAR's weight, in POLLEN weights. */
        final double nectarWeight;
        /** What holds a settled HIVE on its stop, in POLLEN-weight inches. */
        final double holdTorque;
        /** How fast the damped rocker swings when pushed by its whole holding torque, rad/s. */
        final double swingRadPerS;
        final double tileRestitution;

        Physics(double nectarWeight, double holdTorque, double swingRadPerS, double tileRestitution) {
            this.nectarWeight = nectarWeight;
            this.holdTorque = holdTorque;
            this.swingRadPerS = swingRadPerS;
            this.tileRestitution = tileRestitution;
        }
    }

    final Physics physics;
    /** Simulated seconds since the start. */
    double time;

    /** The field as it starts, fitted to the current {@link HiveCalibration}. */
    FieldSim(List<HiveAssets.StagedPiece> staged, long seed) {
        this(staged, seed, HiveCalibration.current().fit());
    }

    FieldSim(List<HiveAssets.StagedPiece> staged, long seed, Physics physics) {
        this.physics = physics;
        random = new Random(seed);
        variety = new Random(seed * 7919L + 13);
        tipTiming = new Random(seed * 104729L + 7);
        tipDwell = new Random(seed * 15485863L + 29);
        for (int i = 0; i < tileSlope.length; i++) {
            for (int j = 0; j < tileSlope[i].length; j++) {
                double a = variety.nextDouble() * 2 * Math.PI, m = variety.nextDouble() * PLACEHOLDER_TILE_SLOPE_IN_PER_S2;
                tileSlope[i][j][0] = m * Math.cos(a);
                tileSlope[i][j][1] = m * Math.sin(a);
            }
        }
        for (HiveAssets.StagedPiece s : staged) {
            Piece p = new Piece(Kind.of(s.kind), s.holder.equals("outside") ? Where.OUTSIDE : Where.FIELD, s.x, s.y, s.z);
            if (s.holder.equals("flower")) p.flower = flowerIndex(s.x, s.y);
            p.rollScale = Math.exp(PLACEHOLDER_ROLL_SPREAD * variety.nextGaussian());
            pieces.add(p);
        }
        for (Piece p : pieces) updateCell(p);
        events.clear(); // the NECTAR that starts in each raised CELL was not scored
    }

    private int flowerIndex(double x, double y) {
        for (int i = 0; i < flowers.size(); i++) {
            if (Math.hypot(flowers.get(i)[0] - x, flowers.get(i)[1] - y) < 1.0) return i;
        }
        flowers.add(new double[] {x, y});
        return flowers.size() - 1;
    }

    double weight(Kind kind) {
        return kind == Kind.POLLEN ? 1.0 : physics.nectarWeight;
    }

    /**
     * The pieces in a rocker's CELLs pushing it toward its other stop, in POLLEN-weight inches:
     * each piece's weight times how far it is past the axle, positive toward a TIP.
     */
    double tippingTorque(Rocker r) {
        double torque = 0;
        for (Piece p : pieces) {
            if (p.where == Where.FIELD && p.cell != null && p.cell.alliance() == r.alliance) {
                torque += weight(p.kind) * (p.y - CENTRE_IN);
            }
        }
        return Math.signum(r.angle) * torque;
    }

    /**
     * A piece gently placed in a rocker's raised CELL the way field staff calibrate a HIVE (Event
     * Field Setup Guide §12.2): against the back skin, in the first free spot along it from the
     * CELL wall nearest the field perimeter, and in the next row out once the back row is full.
     * Returns null mid-tip.
     */
    Piece placeInRaisedCell(Rocker r, Kind kind) {
        int end = r.raisedEnd();
        if (end == 0) return null;
        double rad = kind.radius;
        double outward = r.alliance == Alliance.RED ? -1 : 1; // the perimeter side
        for (int row = 0; row < 4; row++) {
            for (double u = CELL_HALF_WIDTH_IN - rad; u >= -(CELL_HALF_WIDTH_IN - rad); u -= 0.1) {
                double v = end * (CELL_BACK_IN + rad + 0.05 + row * 2 * POLLEN_RADIUS_IN);
                double w = CELL_FLOOR_IN + rad + 0.05;
                double[] at = r.toWorld(outward * u, v, w);
                if (free(at, rad)) {
                    Piece p = new Piece(kind, Where.FIELD, at[0], at[1], at[2]);
                    pieces.add(p);
                    updateCell(p);
                    return p;
                }
            }
        }
        throw new IllegalStateException("the CELL is full");
    }

    /**
     * A piece tossed into a rocker's raised CELL: in through the middle of the opening, moving
     * toward the back at {@code speed} in/s. Returns null mid-tip.
     */
    Piece tossIntoRaisedCell(Rocker r, Kind kind, double speed) {
        int end = r.raisedEnd();
        if (end == 0) return null;
        double[] at = r.toWorld(0, end * (CELL_OPENING_IN - kind.radius - 0.5),
                (CELL_FLOOR_IN + CELL_ROOF_IN) / 2);
        double[] v = r.dirToWorld(0, -end * speed, 0);
        Piece p = new Piece(kind, Where.FIELD, at[0], at[1], at[2]);
        p.vx = v[0];
        p.vy = v[1];
        p.vz = v[2];
        pieces.add(p);
        updateCell(p);
        return p;
    }

    private boolean free(double[] at, double rad) {
        for (Piece q : pieces) {
            if (q.where != Where.FIELD) continue;
            double d = Math.sqrt((q.x - at[0]) * (q.x - at[0]) + (q.y - at[1]) * (q.y - at[1])
                    + (q.z - at[2]) * (q.z - at[2]));
            if (d < q.kind.radius + rad + 0.05) return false;
        }
        return true;
    }

    Rocker rocker(Alliance alliance) {
        return alliance == Alliance.BLUE ? blue : red;
    }

    /**
     * Puts {@link #PRELOAD_POLLEN} POLLEN in the robot: those staged outside the field nearest the
     * given wall (x = 0 for red), which is where the field CAD keeps the alliances' preloads.
     */
    void preload(Alliance alliance) {
        preload(main, alliance);
    }

    /** As {@link #preload(Alliance)}, into {@code bot}: the next 4 of the alliance's preloads. */
    void preload(Bot bot, Alliance alliance) {
        double wallX = alliance == Alliance.BLUE ? FIELD_SIZE_IN : 0;
        List<Piece> outside = new ArrayList<>();
        for (Piece p : pieces) {
            if (p.where == Where.OUTSIDE && p.kind == Kind.POLLEN && Math.abs(p.x - wallX) < 10) outside.add(p);
        }
        outside.sort((a, b) -> Double.compare(a.y, b.y));
        for (int i = 0; i < PRELOAD_POLLEN && i < outside.size(); i++) {
            Piece p = outside.get(i);
            p.where = Where.ROBOT;
            bot.stored.add(p);
        }
    }

    /**
     * The partner robot: it stands still at {@code pose} ({x, y, heading}) for the whole run, and
     * its 4 preloaded POLLEN start on the tiles at {@code spots}, which the manual allows as long as
     * they touch it (§10.3.4, G304). Its POLLEN are the alliance's other preloads.
     */
    void stagePartner(Alliance alliance, double[] pose, double[][] spots) {
        parkedRobots.add(pose);
        stagePreloads(alliance, spots);
    }

    /** Puts the next of the alliance's preloaded POLLEN on the tiles at {@code spots}. */
    void stagePreloads(Alliance alliance, double[][] spots) {
        double wallX = alliance == Alliance.BLUE ? FIELD_SIZE_IN : 0;
        int i = 0;
        for (Piece p : pieces) {
            if (i >= spots.length) break;
            if (p.where != Where.OUTSIDE || p.kind != Kind.POLLEN || Math.abs(p.x - wallX) >= 10) continue;
            p.where = Where.FIELD;
            p.x = spots[i][0];
            p.y = spots[i][1];
            p.z = POLLEN_RADIUS_IN;
            i++;
        }
        if (i < spots.length) throw new IllegalStateException("no partner preloads left to stage");
    }

    /**
     * The robot runs its intake backwards and sets one held piece on the tiles, at rest,
     * {@link #PLACEHOLDER_SET_DOWN_ROLL_IN} past its front edge: piece {@code slot} of a row of 4 across the front (slot 0 at the robot's left).
     * Staging pieces for later frees the robot to collect 4 more (G407 counts only what it controls).
     * Returns false if it holds none.
     */
    boolean setDown(Bot bot, int slot) {
        if (bot.stored.isEmpty()) return false;
        Piece p = bot.stored.remove(bot.stored.size() - 1);
        double c = Math.cos(bot.h), s = Math.sin(bot.h);
        double ahead = bot.design.frameIn / 2 + p.kind.radius + PLACEHOLDER_SET_DOWN_ROLL_IN;
        double left = (1.5 - slot) * (2 * POLLEN_RADIUS_IN + 0.2);
        p.where = Where.FIELD;
        p.cell = null;
        p.x = bot.x + ahead * c - left * s;
        p.y = bot.y + ahead * s + left * c;
        p.z = p.kind.radius;
        p.vx = p.vy = p.vz = 0;
        p.wx = p.wy = p.wz = 0;
        events.add("set down: " + name(p.kind) + " (" + bot.stored.size() + " held)");
        return true;
    }

    /** How far a piece the intake sets down rolls clear of the robot's front, in (a guess; film one). */
    static final double PLACEHOLDER_SET_DOWN_ROLL_IN = 1.5;

    /** Every piece an {@link #outtake} pushed out, in order: for following staged pieces through a match. */
    final List<Piece> outtaken = new ArrayList<>();

    /**
     * The robot runs its intake backwards and pushes one held piece out of its mouth, on the tiles just
     * clear of its front edge, rolling forward at about {@code speedInPerS} relative to the robot (each
     * piece ±15%, and ±0.5 in sideways); from there the physics rolls it, so the tiles' friction and
     * anything in front of the robot (a lowered hook) decide where it stops. Pieces leave alternately
     * left and right of centre ({@code slot} even / odd), as two lanes through the intake. Unlike
     * {@link #setDown}, nothing here is placed at rest. Returns false if the robot holds none.
     */
    boolean outtake(Bot bot, int slot, double speedInPerS) {
        if (bot.stored.isEmpty()) return false;
        Piece p = bot.stored.remove(bot.stored.size() - 1);
        double c = Math.cos(bot.h), s = Math.sin(bot.h), sign = bot.design.intakeAtBack ? -1 : 1;
        double ahead = sign * (bot.design.frameIn / 2 + p.kind.radius + 0.1);
        double left = (slot % 2 == 0 ? 1 : -1) * (p.kind.radius + 0.1) + 0.5 * variety.nextGaussian();
        double v = sign * speedInPerS * (1 + 0.15 * variety.nextGaussian());
        p.where = Where.FIELD;
        p.cell = null;
        p.flower = -1;
        p.x = bot.x + ahead * c - left * s;
        p.y = bot.y + ahead * s + left * c;
        p.z = p.kind.radius;
        p.vx = bot.vx + v * c;
        p.vy = bot.vy + v * s;
        p.vz = 0;
        p.wx = p.wy = p.wz = 0;
        p.touchedTile = true;
        outtaken.add(p);
        events.add("outtake: " + name(p.kind) + " (" + bot.stored.size() + " held)");
        return true;
    }

    /** How fast a piece leaves a flow-through robot's back, in/s: it rolls to the wall behind when the robot is near it (a guess). */
    static final double PLACEHOLDER_OUT_BACK_IN_PER_S = 20;

    /**
     * A flow-through robot ({@link RobotDesign#flowThrough}) with its gate open passes its first piece out of the
     * back as another comes in: onto the tiles just behind it, rolling away from it at
     * {@link #PLACEHOLDER_OUT_BACK_IN_PER_S}, so a row settles against the end wall when the robot stands near it.
     */
    void outBack(Bot bot) {
        if (bot.stored.isEmpty()) return;
        Piece p = bot.stored.remove(0);
        double c = Math.cos(bot.h), s = Math.sin(bot.h);
        double behind = -(bot.design.frameIn / 2 + p.kind.radius + 0.1);
        double left = 0.5 * variety.nextGaussian();
        double v = -PLACEHOLDER_OUT_BACK_IN_PER_S * (1 + 0.15 * variety.nextGaussian());
        p.where = Where.FIELD;
        p.cell = null;
        p.flower = -1;
        p.x = bot.x + behind * c - left * s;
        p.y = bot.y + behind * s + left * c;
        p.z = p.kind.radius;
        p.vx = bot.vx + v * c;
        p.vy = bot.vy + v * s;
        p.vz = 0;
        p.wx = p.wy = p.wz = 0;
        p.touchedTile = true;
        outtaken.add(p);
        events.add("out the back: " + name(p.kind) + " (" + bot.stored.size() + " held)");
    }

    /** Whether {@code (x, y)} is under the HIVE frame's footprint (Competition Manual §9.6.1). */
    static boolean underHive(double x, double y) {
        return Math.abs(x - CENTRE_IN) < FOOT_BAR_HALF_SPAN_X_IN && Math.abs(y - CENTRE_IN) < FOOT_BAR_HALF_LENGTH_IN;
    }

    /**
     * A FLOWER holder's footprint radius, in: a tube around a 2.8 in POLLEN. Not published; measure
     * one. The bottom POLLEN comes out of its retrieval opening, so an intake takes it with the
     * robot's front against the tube.
     */
    static final double PLACEHOLDER_FLOWER_RADIUS_IN = 2.35;  // the bracket's half-width (tools/robot-cad/flower.py), 7 Oct 2026

    /** Whether an {@code size}-square robot at {@code (x, y, heading)} overlaps any FLOWER holder. */
    boolean hitsFlower(double x, double y, double heading, double size) {
        return hitsFlower(x, y, heading, size, size);
    }

    /** As above, for a {@code length} (along {@code heading}) by {@code width} footprint. */
    boolean hitsFlower(double x, double y, double heading, double length, double width) {
        double c = Math.cos(heading), s = Math.sin(heading), halfL = length / 2, halfW = width / 2;
        for (double[] f : flowers) {
            double lx = (f[0] - x) * c + (f[1] - y) * s, ly = -(f[0] - x) * s + (f[1] - y) * c;
            double dx = Math.max(0, Math.abs(lx) - halfL), dy = Math.max(0, Math.abs(ly) - halfW);
            if (dx * dx + dy * dy < PLACEHOLDER_FLOWER_RADIUS_IN * PLACEHOLDER_FLOWER_RADIUS_IN) return true;
        }
        return false;
    }

    /**
     * A GARDEN (manual TU03 §9, Figure 9-2): about 23 in by 2 in, inside the tape's outside edge, along the audience
     * wall from the red-side wall for red, and blue's turned half a turn about the centre (the back wall from the
     * blue-side wall). Its 4 POLLEN start in a line in it from that corner (§10.2.A, "contacting the audience or rear
     * perimeter wall"), which the field model's staged pieces put at y 1.48, x 1.48 to 10.15. GARDEN points count only
     * at the end of TELEOP (§10.2.E), so in AUTO the GARDEN is where pieces are, not a score.
     */
    static final double GARDEN_LENGTH_IN = 23.0;
    static final double GARDEN_DEPTH_IN = 2.0;

    /**
     * Whether a piece at (x, y) is still in a GARDEN's row, for {@link Bot#gardenGather}: the GARDEN, and one POLLEN's
     * width beyond it, since a gather's drive in pushes the row about before the mouth reaches it.
     */
    static boolean gardenRow(double x, double y) {
        double pad = 2 * POLLEN_RADIUS_IN;
        if (x >= -pad && x <= GARDEN_LENGTH_IN + pad && y >= -pad && y <= GARDEN_DEPTH_IN + pad) return true;
        double fx = FIELD_SIZE_IN - x, fy = FIELD_SIZE_IN - y;
        return fx >= -pad && fx <= GARDEN_LENGTH_IN + pad && fy >= -pad && fy <= GARDEN_DEPTH_IN + pad;
    }

    /** Whether (x, y) is in a GARDEN, and whose: RED, BLUE or null. */
    static Alliance garden(double x, double y) {
        if (x >= 0 && x <= GARDEN_LENGTH_IN && y >= 0 && y <= GARDEN_DEPTH_IN) return Alliance.RED;
        double fx = FIELD_SIZE_IN - x, fy = FIELD_SIZE_IN - y;
        if (fx >= 0 && fx <= GARDEN_LENGTH_IN && fy >= 0 && fy <= GARDEN_DEPTH_IN) return Alliance.BLUE;
        return null;
    }

    /**
     * Whether a robot footprint point at {@code (x, y)} is in the HIVE frame's feet: the bars along
     * its two sides, the only part a robot under 25.5 in tall cannot drive through.
     */
    static boolean inHiveFrame(double x, double y) {
        return Math.abs(Math.abs(x - CENTRE_IN) - FOOT_BAR_HALF_SPAN_X_IN) < FOOT_BAR_HALF_WIDTH_IN
                && Math.abs(y - CENTRE_IN) < FOOT_BAR_HALF_LENGTH_IN;
    }

    /**
     * The alliance's own LOADING ZONE (Event Field Setup Guide §8.3): red on tile A5 against the
     * x = 0 wall, blue on F2 against the far wall. Returns {xMin, xMax, yMin, yMax}.
     */
    static double[] loadingZone(Alliance alliance) {
        double tile = FIELD_SIZE_IN / 6, depth = 11;
        if (alliance == Alliance.BLUE) return new double[] {FIELD_SIZE_IN - depth, FIELD_SIZE_IN, tile, 2 * tile};
        return new double[] {0, depth, 4 * tile, 5 * tile};
    }

    /**
     * A drive-team member enters one of the alliance's NECTAR from its ALLIANCE AREA: it lands on
     * the tiles in the LOADING ZONE (G427), allowed once for each TIP of their HIVE (G426). Returns
     * false once all 5 are in.
     */
    boolean enterNectar(Alliance alliance) {
        Kind kind = alliance == Alliance.BLUE ? Kind.BLUE_NECTAR : Kind.RED_NECTAR;
        double[] zone = loadingZone(alliance);
        for (Piece p : pieces) {
            if (p.where != Where.OUTSIDE || p.kind != kind) continue;
            double y = (zone[2] + zone[3]) / 2;
            // The next free spot along the zone: toward +y for red, -y for blue, so the field stays a half turn
            // (8 Oct 2026, the 4-robot chat: +y for both made blue's runs differ from red's from the second NECTAR).
            double along = alliance == Alliance.BLUE ? -1 : 1;
            for (double dy = 0; dy < 10; dy += 4) {
                double[] at = {(zone[0] + zone[1]) / 2, y + along * dy, NECTAR_RADIUS_IN + 0.05};
                if (free(at, NECTAR_RADIUS_IN)) {
                    y += along * dy;
                    break;
                }
            }
            p.where = Where.FIELD;
            p.x = (zone[0] + zone[1]) / 2;
            p.y = y;
            p.z = NECTAR_RADIUS_IN + 4; // dropped in, not placed
            p.vx = p.vy = p.vz = 0;
            events.add("human: " + name(kind) + " into the LOADING ZONE");
            return true;
        }
        return false;
    }

    /**
     * The same NECTAR rolled along the wall instead (doc/human-nectar.md, the CAD chat, 9 Oct 2026): released
     * {@code offWallIn} from the alliance wall at the LOADING ZONE's end away from the HIVE, rolling toward the HIVE
     * end at {@code speedInPerS}, where a robot can wait for it with its intake back along the wall. It slows by
     * NECTAR's rolling resistance alone, so a gentle roll stops inside the zone and a brisk one leaves it.
     */
    boolean enterNectarRolled(Alliance alliance, double offWallIn, double speedInPerS) {
        Kind kind = alliance == Alliance.BLUE ? Kind.BLUE_NECTAR : Kind.RED_NECTAR;
        double[] zone = loadingZone(alliance);
        boolean blue = alliance == Alliance.BLUE;
        for (Piece p : pieces) {
            if (p.where != Where.OUTSIDE || p.kind != kind) continue;
            p.where = Where.FIELD;
            p.x = blue ? FIELD_SIZE_IN - offWallIn : offWallIn;
            p.y = blue ? zone[2] + NECTAR_RADIUS_IN + 1 : zone[3] - NECTAR_RADIUS_IN - 1;
            p.z = NECTAR_RADIUS_IN + 0.05;
            p.vx = p.vz = 0;
            p.vy = blue ? speedInPerS : -speedInPerS;
            events.add(String.format(Locale.ROOT, "human: %s rolled along the wall from (%.1f, %.1f) at %.0f in/s",
                    name(kind), p.x, p.y, speedInPerS));
            return true;
        }
        return false;
    }

    /**
     * The same NECTAR rolled across the field instead, aimed at a robot (PR #424's long roll to RIGHT_LAUNCH_OFFSET or
     * RIGHT_LAUNCH_CATCH, 78 to 105 in): released on the tile at {@code from} (inside the LOADING ZONE, G427: its first
     * touch is the zone's tile) rolling along {@code headingRad} at {@code speedInPerS}. It slows by NECTAR's rolling
     * resistance and meets whatever is on its line. Returns false once all 5 are in.
     */
    boolean enterNectarAimed(Alliance alliance, double[] from, double headingRad, double speedInPerS) {
        Kind kind = alliance == Alliance.BLUE ? Kind.BLUE_NECTAR : Kind.RED_NECTAR;
        for (Piece p : pieces) {
            if (p.where != Where.OUTSIDE || p.kind != kind) continue;
            p.where = Where.FIELD;
            p.x = from[0];
            p.y = from[1];
            p.z = NECTAR_RADIUS_IN + 0.05;
            p.vx = speedInPerS * Math.cos(headingRad);
            p.vy = speedInPerS * Math.sin(headingRad);
            p.vz = 0;
            // Rolling, not sliding: spin to match.
            p.wx = -p.vy / NECTAR_RADIUS_IN;
            p.wy = p.vx / NECTAR_RADIUS_IN;
            p.wz = 0;
            events.add(String.format(Locale.ROOT, "human: %s rolled from (%.1f, %.1f) at %.0f in/s, heading %.1f deg",
                    name(kind), p.x, p.y, speedInPerS, Math.toDegrees(headingRad)));
            return true;
        }
        return false;
    }

    /** Messages since the last call: shots scored, tips, spills. */
    List<String> drainEvents() {
        List<String> out = new ArrayList<>(events);
        events.clear();
        return out;
    }

    /** Places {@link #main}; see {@link Bot#set}. */
    void setRobot(double x, double y, double heading, double vx, double vy, double omega, boolean intake) {
        main.set(x, y, heading, vx, vy, omega, intake);
    }

    // ---- Launching ----------------------------------------------------------------------------

    /** A launched piece's backspin, rad/s (a placeholder: the flywheels' grip is unmeasured). */
    static final double LAUNCH_BACKSPIN_RAD_PER_S = 12;

    /** The ballistic launch (no drag) that puts a piece on {@code target}, or null if out of reach. */
    double[] launchVelocity(double[] from, double[] target) {
        return launchVelocity(from, target, 6);
    }

    /**
     * As {@link #launchVelocity(double[], double[])}, with the arc {@code extraPitchDeg} steeper than
     * the flattest one that comes down into the opening.
     */
    double[] launchVelocity(double[] from, double[] target, double extraPitchDeg) {
        return launchVelocityStatic(from, target, extraPitchDeg);
    }

    static double[] launchVelocityStatic(double[] from, double[] target, double extraPitchDeg) {
        double dx = target[0] - from[0], dy = target[1] - from[1];
        double d = Math.hypot(dx, dy), dz = target[2] - from[2];
        if (d < 1e-6) return null;
        // Steep enough to come down into the opening, not up into its lip.
        double pitch = Math.min(Math.toRadians(78), Math.atan(2 * dz / d) + Math.toRadians(extraPitchDeg));
        pitch = Math.max(pitch, Math.toRadians(35));
        double denominator = 2 * Math.cos(pitch) * Math.cos(pitch) * (d * Math.tan(pitch) - dz);
        if (denominator <= 0) return null;
        double speed = Math.sqrt(GRAVITY_IN_PER_S2 * d * d / denominator);
        return new double[] {speed * Math.cos(pitch) * dx / d, speed * Math.cos(pitch) * dy / d, speed * Math.sin(pitch)};
    }

    /** The ballistic launch at a pitch fixed by the launcher, or null if that arc cannot reach. */
    double[] launchVelocityAtPitch(double[] from, double[] target, double pitch) {
        return launchVelocityAtPitchStatic(from, target, pitch);
    }

    static double[] launchVelocityAtPitchStatic(double[] from, double[] target, double pitch) {
        double dx = target[0] - from[0], dy = target[1] - from[1];
        double d = Math.hypot(dx, dy), dz = target[2] - from[2];
        if (d < 1e-6) return null;
        double denominator = 2 * Math.cos(pitch) * Math.cos(pitch) * (d * Math.tan(pitch) - dz);
        if (denominator <= 0) return null;
        double speed = Math.sqrt(GRAVITY_IN_PER_S2 * d * d / denominator);
        return new double[] {speed * Math.cos(pitch) * dx / d, speed * Math.cos(pitch) * dy / d, speed * Math.sin(pitch)};
    }

    // ---- The robot's one launcher setpoint ----------------------------------------------------

    /**
     * Where master's setpoint was tuned (1 Nov 2026, {@code LauncherSubsystem.targetTicksPerSecond}): from RIGHT_START
     * (the red audience start) at the red RIGHT CELL, raised as a match starts. 1575 landed a little short there (3 and
     * 2 of 4), 1625 long (1 of 4), 1595 went 4 of 4 on 4 Nov.
     */
    static final double[] SETPOINT_TUNED_FROM = {StartPositions.RED_AUDIENCE.pose.x(), StartPositions.RED_AUDIENCE.pose.y()};
    /** {@link RobotDesign#setpointPitchDeg}'s placeholder. */
    static final double SETPOINT_PITCH_DEG = 75;
    /**
     * Shot-to-shot spread at the setpoint, speed as a fraction and angle in radians (1 sigma). <b>Placeholders</b>, the
     * same as the ideal-speed launcher's ({@link #PLACEHOLDER_SPEED_SPREAD}, {@link #PLACEHOLDER_ANGLE_SPREAD_RAD}),
     * kept apart so a match log's landing spots (or a bench's, at one distance) can replace them. They cannot make the
     * simulated CELL as strict as the robot's: from RIGHT_START it takes about 1500 to 1650 ticks/s (±5%), where the
     * robot's 1 Nov tuning had 1575 short (3 and 2 of 4) and 1625 long (1 of 4), about ±1.5%. Pieces that hit a real
     * CELL's back or lip too fast bounce out; the simulated CELL keeps most of them.
     */
    static final double SETPOINT_SPEED_SPREAD = PLACEHOLDER_SPEED_SPREAD;
    static final double SETPOINT_ANGLE_SPREAD_RAD = PLACEHOLDER_ANGLE_SPREAD_RAD;
    /** {@code BIOBUZZ_SIM_IDEAL_SPEED=1}: every design fires at the speed its distance needs, as before 4 Nov 2026. */
    static boolean idealSpeed = "1".equals(System.getenv("BIOBUZZ_SIM_IDEAL_SPEED"));
    /** The setpoint the simulation fires at, ticks/s: master's, unless a test sets it. */
    static double setpointTicksPerSecond = Double.NaN;

    static double setpointTicks() {
        return Double.isNaN(setpointTicksPerSecond) ? LauncherSubsystem.targetTicksPerSecond : setpointTicksPerSecond;
    }

    /**
     * The wheel speed a shot from {@code bot} at {@code target} fires at, ticks/s: master's {@link LaunchSpeedTable}
     * for the range when it is on (as the robot's Auto does since 4 Nov 2026), else {@link #setpointTicks()}. The range
     * is the robot's own, from the turret axis to the aim point across the floor ({@link TurretAim#rangeFromFieldIn},
     * as {@code LaunchCards} works it out from the pose); the robot prefers the camera's, which read 2 to 4 in shorter
     * on 4 Nov, so a simulated shot may fire a few ticks/s faster than the robot's at the same spot. A test that sets
     * {@link #setpointTicksPerSecond} fires at that, table or not. While {@link Bot#boostNectar} (an Auto's
     * LaunchOneAimed, as LaunchCards does) master's NECTAR boost for the range is added, POLLEN or not.
     */
    static double launchTicks(Bot bot, double[] target) {
        if (!Double.isNaN(setpointTicksPerSecond) || !LaunchSpeedTable.enabled) return setpointTicks();
        double range = TurretAim.rangeFromFieldIn(bot.x, bot.y, bot.h,
                TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn, target[0], target[1]);
        double boost = bot.boostNectar ? LauncherSubsystem.nectarBoost(range) : 0;
        return LaunchSpeedTable.launchSpeed(range, setpointTicks()) + boost;
    }

    /**
     * The launch at the robot's setpoint: aimed straight at {@code target} across the field, at
     * {@link #setpointTuning}'s pitch and exit speed, the speed scaled by the wheel speed against master's setpoint
     * (the speed table's for the range when it is on, {@link #launchTicks}). So the
     * wheel-speed-to-exit-speed conversion is fitted at one distance (RIGHT_START, where 1595 was tuned), and a
     * different setpoint scales it. Null if the target is where the robot is.
     */
    double[] setpointLaunch(RobotDesign design, double[] from, double[] target) {
        return setpointLaunch(design, from, target, setpointTicks());
    }

    /** As {@link #setpointLaunch(RobotDesign, double[], double[])}, at {@code wheelTicks} (the speed table's, say). */
    double[] setpointLaunch(RobotDesign design, double[] from, double[] target, double wheelTicks) {
        double[] tuned = setpointTuning(design);
        double dx = target[0] - from[0], dy = target[1] - from[1], d = Math.hypot(dx, dy);
        if (d < 1e-6 || tuned == null) return null;
        double speed = tuned[0] * wheelTicks / LauncherSubsystem.targetTicksPerSecond, pitch = tuned[1];
        return new double[] {speed * Math.cos(pitch) * dx / d, speed * Math.cos(pitch) * dy / d, speed * Math.sin(pitch)};
    }

    /** A hood K shot of {@code kind} at {@code wheelTicks} from {@code from}, aimed straight at {@code target}; null if on it. */
    static double[] hoodKLaunch(Kind kind, double[] from, double[] target, double wheelTicks) {
        double dx = target[0] - from[0], dy = target[1] - from[1], d = Math.hypot(dx, dy);
        if (d < 1e-6 || !(wheelTicks > 0)) return null;
        double speed = HoodK.inPerTick(kind) * wheelTicks, pitch = Math.toRadians(HoodK.pitchDeg(kind));
        return new double[] {speed * Math.cos(pitch) * dx / d, speed * Math.cos(pitch) * dy / d, speed * Math.sin(pitch)};
    }

    private static final java.util.Map<String, double[]> SETPOINT_TUNINGS = new java.util.HashMap<>();

    /**
     * {exit speed in/s, pitch rad} for this design's launcher at master's setpoint. The pitch is the design's
     * {@link RobotDesign#setpointPitchDeg} (else its {@link RobotDesign#fixedPitchDeg}, else the arc
     * {@link #launchVelocity(double[], double[], double)} picks from {@link #SETPOINT_TUNED_FROM} onto the red RIGHT
     * CELL's aim point); the speed is the middle of the window of
     * speeds that put a piece in that CELL from there, as 1595 is the middle of the robot's (1575 landed short, 1625
     * long). Worked out once per launcher geometry, with noiseless shots on an empty field.
     */
    static double[] setpointTuning(RobotDesign design) {
        String key = design.exitForwardIn + "/" + design.exitHeightIn + "/" + design.arcExtraPitchDeg + "/" + design.fixedPitchDeg
                + "/" + design.setpointPitchDeg;
        synchronized (SETPOINT_TUNINGS) {
            double[] tuned = SETPOINT_TUNINGS.get(key);
            if (tuned == null && !SETPOINT_TUNINGS.containsKey(key)) {
                tuned = tuneSetpoint(design);
                SETPOINT_TUNINGS.put(key, tuned);
            }
            return tuned;
        }
    }

    private static double[] tuneSetpoint(RobotDesign design) {
        Rocker r = new Rocker(Alliance.RED, RED_HIVE_X_IN);
        double[] aim = r.aimPointFor(r.raisedEnd());
        double x = SETPOINT_TUNED_FROM[0], y = SETPOINT_TUNED_FROM[1];
        double h = Math.atan2(aim[1] - y, aim[0] - x);
        double[] from = {x + design.exitForwardIn * Math.cos(h), y + design.exitForwardIn * Math.sin(h), design.exitHeightIn};
        double pitchDeg = !Double.isNaN(design.setpointPitchDeg) ? design.setpointPitchDeg : design.fixedPitchDeg;
        double[] v = Double.isNaN(pitchDeg)
                ? launchVelocityStatic(from, aim, design.arcExtraPitchDeg)
                : launchVelocityAtPitchStatic(from, aim, Math.toRadians(pitchDeg));
        if (v == null) return null;
        double horizontal = Math.hypot(v[0], v[1]);
        double speed = Math.sqrt(horizontal * horizontal + v[2] * v[2]), pitch = Math.atan2(v[2], horizontal);
        double lo = Double.NaN, hi = Double.NaN;
        for (double f = 0.80; f <= 1.20 + 1e-9; f += 0.0025) {
            if (entersRightCell(from, h, pitch, speed * f)) {
                if (Double.isNaN(lo)) lo = f;
                hi = f;
            }
        }
        if (Double.isNaN(lo)) return new double[] {speed, pitch};
        return new double[] {speed * (lo + hi) / 2, pitch};
    }

    /** A shot counts as in once it is still in the CELL this many 20 ms steps after leaving: 2 s. */
    static final int SHOT_SETTLE_STEPS = 100;

    /** Whether a noiseless POLLEN launched at {@code speed} and {@code pitch} along {@code heading} lands in the red RIGHT CELL. */
    private static boolean entersRightCell(double[] from, double heading, double pitch, double speed) {
        return entersRightCell(Kind.POLLEN, from, heading, pitch, speed);
    }

    /** As {@link #entersRightCell(double[], double, double, double)}, for a piece of {@code kind}. */
    static boolean entersRightCell(Kind kind, double[] from, double heading, double pitch, double speed) {
        FieldSim sim = new FieldSim(new ArrayList<>(), 1, HiveCalibration.current().fit());
        sim.red.locked = true;
        Piece p = new Piece(kind, Where.FIELD, from[0], from[1], from[2]);
        p.vx = speed * Math.cos(pitch) * Math.cos(heading);
        p.vy = speed * Math.cos(pitch) * Math.sin(heading);
        p.vz = speed * Math.sin(pitch);
        p.wx = LAUNCH_BACKSPIN_RAD_PER_S * Math.sin(heading);
        p.wy = -LAUNCH_BACKSPIN_RAD_PER_S * Math.cos(heading);
        sim.pieces.add(p);
        for (int k = 0; k < SHOT_SETTLE_STEPS; k++) {
            sim.step(0.02);
            if (p.z < p.kind.radius + 0.5 && p.cell == null && k > 5) return false;  // on the tiles
        }
        return p.cell != null;
    }

    // ---- Hood K: both robots' launcher from 7 Dec 2026 -----------------------------------------

    /**
     * Hood K (14.5 degrees under 17.5, crease 55 mm under the lip, V3 launch guides, feed 2600), on both robots from
     * 7 Dec 2026. A shot leaves over the turret axis (the hood sits over it) at its piece's height and pitch, at an exit
     * speed proportional to the wheel speed the robot sends. Each piece's pitch and in/s per tick/s are fitted
     * ({@code HoodKTest#fit}) so that the speeds the robot sends on K score in the middle of the simulator's window at
     * each measured range: POLLEN at master's speed table plus the robot offset, NECTAR at that plus master's NECTAR
     * boost (LauncherSubsystem.nectarBoost), both read from master's code at each shot, so a retune there moves the
     * simulation with it. The heights are where each piece's centre is as it leaves K's face, and the spreads the wheel
     * speed's shot-to-shot spread, measured: both below.
     */
    static final class HoodK {
        /**
         * The fitted pitches, degrees. The hood model (the Hood Ballistics page) puts K at 62.9 for POLLEN and 67.9 for
         * NECTAR; the measured speeds want both about 66 to 67.5, POLLEN steeper than the model has it.
         */
        static final double POLLEN_PITCH_DEG = 67.5, NECTAR_PITCH_DEG = 66.0;
        /**
         * The fitted exit speed per tick/s of wheel speed sent, in/s. Fitted 7 Dec 2026 (0.5 degree steps): the middle of
         * the simulated window lands within 10 ticks/s (rms) of what the robot sends at the five ranges, for each piece.
         */
        static final double POLLEN_IN_PER_TICK = 0.12916, NECTAR_IN_PER_TICK = 0.12727;
        /** Each piece's centre as it leaves K's face, in above the floor (hood model: 394 and 356 mm). */
        static final double POLLEN_EXIT_HEIGHT_IN = 394 / 25.4, NECTAR_EXIT_HEIGHT_IN = 356 / 25.4;
        /**
         * Shot-to-shot spread of the wheel speed a piece leaves at, ticks/s (1 sigma): measured over 697 shots on 20245,
         * 3 Dec 2026 (the Hood Ballistics page, section 1). The aim's spread stays the setpoint's placeholder.
         */
        static final double POLLEN_SPREAD_TICKS = 15, NECTAR_SPREAD_TICKS = 27;

        static double pitchDeg(Kind kind) {
            return kind == Kind.POLLEN ? POLLEN_PITCH_DEG : NECTAR_PITCH_DEG;
        }

        static double inPerTick(Kind kind) {
            return kind == Kind.POLLEN ? POLLEN_IN_PER_TICK : NECTAR_IN_PER_TICK;
        }

        static double exitHeightIn(Kind kind) {
            return kind == Kind.POLLEN ? POLLEN_EXIT_HEIGHT_IN : NECTAR_EXIT_HEIGHT_IN;
        }

        static double spreadTicks(Kind kind) {
            return kind == Kind.POLLEN ? POLLEN_SPREAD_TICKS : NECTAR_SPREAD_TICKS;
        }

        /** The turret axis of a robot at (x, y) facing {@code h}, where a hood K shot leaves from. */
        static double[] turretAxis(double x, double y, double h) {
            double f = TurretSubsystem.turretForwardIn, l = TurretSubsystem.turretLeftIn;
            return new double[] {x + f * Math.cos(h) - l * Math.sin(h), y + f * Math.sin(h) + l * Math.cos(h)};
        }

        /**
         * Whether a noiseless {@code kind} leaving hood K at {@code speedInPerS} and {@code pitchDeg}, from a turret axis
         * {@code rangeIn} from the red RIGHT CELL's aim point (on the line toward RIGHT_START, the robot facing the
         * CELL), goes in.
         */
        static boolean enters(Kind kind, double rangeIn, double speedInPerS, double pitchDeg) {
            Rocker r = new Rocker(Alliance.RED, RED_HIVE_X_IN);
            double[] aim = r.aimPointFor(r.raisedEnd());
            double ux = SETPOINT_TUNED_FROM[0] - aim[0], uy = SETPOINT_TUNED_FROM[1] - aim[1], n = Math.hypot(ux, uy);
            double[] from = {aim[0] + rangeIn * ux / n, aim[1] + rangeIn * uy / n, exitHeightIn(kind)};
            return entersRightCell(kind, from, Math.atan2(-uy, -ux), Math.toRadians(pitchDeg), speedInPerS);
        }

        /** The exit speeds, in/s, that put {@code kind} in from {@code rangeIn} at {@code pitchDeg}: {low, high}, or null. */
        static double[] window(Kind kind, double rangeIn, double pitchDeg) {
            double lo = Double.NaN, hi = Double.NaN;
            for (double v = 120; v <= 420; v += 2) {
                if (enters(kind, rangeIn, v, pitchDeg)) {
                    if (Double.isNaN(lo)) lo = v;
                    hi = v;
                } else if (!Double.isNaN(lo)) {
                    break;
                }
            }
            if (Double.isNaN(lo)) return null;
            return new double[] {edge(kind, rangeIn, pitchDeg, lo - 2, lo), edge(kind, rangeIn, pitchDeg, hi + 2, hi)};
        }

        /** Bisects between a speed that misses ({@code out}) and one that scores ({@code in}), to 0.1 in/s. */
        private static double edge(Kind kind, double rangeIn, double pitchDeg, double out, double in) {
            while (Math.abs(out - in) > 0.1) {
                double mid = (out + in) / 2;
                if (enters(kind, rangeIn, mid, pitchDeg)) in = mid; else out = mid;
            }
            return in;
        }
    }

    /** Where a launched piece leaves the robot. */
    double[] exitPoint() {
        return exitPoint(0);
    }

    /** Where a launched piece leaves the robot, {@code sideIn} to its left of the centre line. */
    double[] exitPoint(double sideIn) {
        return main.exitPoint(sideIn);
    }

    /**
     * Launches the robot's next stored piece at {@code target}, with a little shot-to-shot spread.
     * Returns the launch velocity, or null if the robot is empty or the target is out of reach.
     */
    double[] launch(double[] target) {
        return launch(target, 0, 0, 1);
    }

    /**
     * Launches the next stored piece at {@code target} from {@code sideIn} left of the centre line.
     * {@code yawErrorRad} turns the shot off its aim (a frame-fixed launcher not quite facing the
     * CELL), and {@code spreadScaleShot} widens the spread for this shot (a catapult's volley).
     * NECTAR leaves at the design's {@link RobotDesign#nectarSpeedFactor}.
     */
    double[] launch(double[] target, double yawErrorRad, double sideIn, double spreadScaleShot) {
        return launch(main, target, yawErrorRad, sideIn, spreadScaleShot);
    }

    /** As {@link #launch(double[], double, double, double)}, from {@code bot}. */
    double[] launch(Bot bot, double[] target, double yawErrorRad, double sideIn, double spreadScaleShot) {
        List<Piece> stored = bot.stored;
        if (stored.isEmpty()) return null;
        double[] from = bot.exitPoint(sideIn);
        from[2] += volleyUpIn;
        // The Belding calibration: the share of shots that stay in is the matches', by range, not the launcher model's.
        boolean belding = BeldingCalibration.on && bot.design.fixedSetpoint;
        boolean beldingMiss = false;
        if (belding) {
            double range = TurretAim.rangeFromFieldIn(bot.x, bot.y, bot.h,
                    TurretSubsystem.turretForwardIn, TurretSubsystem.turretLeftIn, target[0], target[1]);
            beldingMiss = random.nextDouble() >= BeldingCalibration.stayInFraction(range, bots.indexOf(bot), bot.design.stayIn);
        }
        boolean setpoint = bot.design.fixedSetpoint && !idealSpeed && !belding;
        boolean hoodK = setpoint && bot.design.hoodK;
        Kind next = stored.get(0).kind;
        double hoodKTicks = Double.NaN;
        if (hoodK) {
            // Hood K: from over the turret axis, at the piece's own height, pitch and exit speed.
            double[] axis = HoodK.turretAxis(bot.x, bot.y, bot.h);
            from = new double[] {axis[0], axis[1], HoodK.exitHeightIn(next) + volleyUpIn};
            hoodKTicks = launchTicks(bot, target);
        }
        double[] v = hoodK ? hoodKLaunch(next, from, target, hoodKTicks)
                : setpoint ? setpointLaunch(bot.design, from, target, launchTicks(bot, target))
                : Double.isNaN(bot.design.fixedPitchDeg)
                ? launchVelocity(from, target, bot.design.arcExtraPitchDeg)
                : launchVelocityAtPitch(from, target, Math.toRadians(bot.design.fixedPitchDeg));
        if (v == null) return null;
        double spread = spreadScale * spreadScaleShot * (belding ? BeldingCalibration.HIT_SPREAD : 1);
        double speedSpread = hoodK ? HoodK.spreadTicks(next) / hoodKTicks
                : setpoint ? bot.design.setpointSpeedSpread : PLACEHOLDER_SPEED_SPREAD;
        double angleSpread = setpoint ? bot.design.setpointAngleSpreadRad : PLACEHOLDER_ANGLE_SPREAD_RAD;
        double speed = 1 + speedSpread * spread * noise(0);
        if (beldingMiss) speed *= BeldingCalibration.MISS_SPEED_FACTOR;
        if (!bot.design.dedicatedLaunchers) {
            speed *= stored.get(0).kind == Kind.POLLEN ? bot.design.pollenSpeedFactor : bot.design.nectarSpeedFactor;
        }
        double yaw = yawErrorRad + angleSpread * spread * noise(1);
        double c = Math.cos(yaw), s = Math.sin(yaw);
        double carried = bot.design.compensatesMotion ? 0 : 1;
        double vx = (v[0] * c - v[1] * s) * speed + carried * bot.vx;
        double vy = (v[0] * s + v[1] * c) * speed + carried * bot.vy;
        double vz = v[2] * speed * (1 + angleSpread * spread * noise(2));
        Piece p = stored.remove(0);
        p.where = Where.FIELD;
        p.x = from[0];
        p.y = from[1];
        p.z = from[2];
        p.vx = vx;
        p.vy = vy;
        p.vz = vz;
        // Backspin about the horizontal normal to the line of flight (until 7 Oct 2026 it was wy = -12 in the field
        // frame, which is backspin only for a shot along +x; the body-designs chat's catch).
        double horizontal = Math.hypot(vx, vy);
        p.wx = horizontal > 1e-9 ? LAUNCH_BACKSPIN_RAD_PER_S * vy / horizontal : 0;
        p.wy = horizontal > 1e-9 ? -LAUNCH_BACKSPIN_RAD_PER_S * vx / horizontal : 0;
        p.wz = 0;
        p.launchedBy = bot;
        p.shotBy = bot;
        p.shotHitHive = false;
        p.shotFrom = new double[] {from[0], from[1]};
        p.shotAim = new double[] {target[0], target[1]};
        return new double[] {vx, vy, vz};
    }

    /**
     * A catapult's throw: while set, every piece launched shares these three errors (speed, yaw,
     * pitch, in standard deviations) plus {@link #volleyResidual} of its own, and leaves
     * {@link #volleyUpIn} higher than a single shot (the clump's second layer).
     */
    double[] volleyNoise;
    double volleyResidual = 1;
    double volleyUpIn = 0;

    private double noise(int k) {
        return volleyNoise == null ? random.nextGaussian() : volleyNoise[k] + volleyResidual * random.nextGaussian();
    }

    /** The arc a piece launched with {@code v} from {@code from} follows until it comes down to {@code floorZ}. */
    static List<double[]> arc(double[] from, double[] v, double floorZ, int points) {
        double a = 0.5 * GRAVITY_IN_PER_S2;
        double t = (v[2] + Math.sqrt(v[2] * v[2] + 4 * a * (from[2] - floorZ))) / (2 * a);
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i <= points; i++) {
            double s = t * i / points;
            out.add(new double[] {from[0] + v[0] * s, from[1] + v[1] * s, from[2] + v[2] * s - a * s * s});
        }
        return out;
    }

    // ---- Stepping -----------------------------------------------------------------------------

    private double[][] sub = new double[0][];

    /** Advances everything by {@code dt} seconds (one robot loop). */
    void step(double dt) {
        if (sub.length != bots.size()) sub = new double[bots.size()][3];
        double h = dt / SUBSTEPS;
        for (int k = 1; k <= SUBSTEPS; k++) {
            time += h;
            double f = (double) k / SUBSTEPS;
            int nb = bots.size();
            for (int b = 0; b < nb; b++) {
                Bot bot = bots.get(b);
                sub[b][0] = bot.prevX + (bot.x - bot.prevX) * f;
                sub[b][1] = bot.prevY + (bot.y - bot.prevY) * f;
                sub[b][2] = bot.prevH + AdvantageScopeFrame.wrap(bot.h - bot.prevH) * f;
            }

            for (Rocker r : rockers) stepRocker(r, h);
            for (Piece p : pieces) {
                if (p.where != Where.FIELD || p.rakedBy != null) continue;
                p.vz -= GRAVITY_IN_PER_S2 * h;
                if (air && p.z > p.kind.radius + 0.5) applyAir(p, h);
                p.x += p.vx * h;
                p.y += p.vy * h;
                p.z += p.vz * h;
                integrateSpin(p, h);
            }
            collidePieces();
            for (Piece p : pieces) {
                if (p.where != Where.FIELD) continue;
                if (p.rakedBy != null && rake(p, h)) continue;
                Bot taker = null;
                for (int b = 0; b < nb && taker == null; b++) {
                    Bot bot = bots.get(b);
                    if (!bot.present || !bot.intaking) continue;
                    // The same tests as before 6 Oct 2026, in an order that names why a piece at the intake was
                    // not taken (events "miss: <why> <piece> robot <n>", for tuning the Autos and the intake).
                    if (!inIntake(bot, p, sub[b][0], sub[b][1], sub[b][2])) {
                        String why = nearIntakeMiss(bot, p, sub[b][0], sub[b][1], sub[b][2]);
                        if (why != null && !full(bot)) miss(bot, p, why);
                        continue;
                    }
                    if (bot.design.flowThrough && bot.gateOpen && !hasRoom(bot, p.kind) && canTake(bot, p)) outBack(bot);
                    if (!hasRoom(bot, p.kind)) {
                        miss(bot, p, "full");
                    } else if (!canTake(bot, p)) {
                        miss(bot, p, p.kind != Kind.POLLEN && !bot.design.launchesNectar ? "nectar" : "interval");
                    } else {
                        String why = grabMiss(bot, p);
                        if (why == null) taker = bot;
                        else miss(bot, p, why);
                    }
                }
                if (taker != null) {
                    capture(taker, p);
                    continue;
                }
                for (int b = 0; b < nb && p.rakedBy == null; b++) {
                    Bot bot = bots.get(b);
                    int side = bot.present ? cornerWheelTouch(bot, p, sub[b][0], sub[b][1], sub[b][2]) : 0;
                    if (side == 0) continue;
                    p.rakedBy = bot;
                    p.rakeSide = side;
                    bot.onWheel[side > 0 ? 1 : 0].add(p);
                    events.add("corner wheel: robot " + (b + 1) + "'s " + (side > 0 ? "left" : "right") + " rakes a " + name(p.kind));
                }
                if (p.rakedBy != null && rake(p, 0)) continue;
                boolean contact = false;
                for (Rocker r : rockers) {
                    if (collideRocker(p, r)) {
                        contact = true;
                        if (p.shotBy != null) p.shotHitHive = true;
                    }
                }
                if (collideFootBars(p)) {
                    contact = true;
                    p.touchedTile = true;
                }
                for (int b = 0; b < nb; b++) {
                    if (bots.get(b).present) contact |= collideRobot(bots.get(b), p, sub[b][0], sub[b][1], sub[b][2]);
                }
                for (double[] parked : parkedRobots) {
                    if (collideParked(p, parked)) {
                        contact = true;
                        p.touchedTile = true;
                    }
                }
                // Rolling on the tiles alone slows a piece only by rolling resistance; anything else it touches drags too.
                boolean sliding = contact;
                if (collideField(p)) {  // the tiles or a field wall
                    contact = true;
                    p.touchedTile = true;
                    sliding |= wallHit;
                }
                if (p.flower >= 0) holdInFlower(p);
                if (contact) {
                    applyFriction(p, h, sliding);
                    // Uneven tiles move a rolling piece; one at rest stays put (static friction).
                    if (p.z < p.kind.radius + 0.3 && p.cell == null && spillVariety > 0 && Math.hypot(p.vx, p.vy) > 1) {
                        double[] g = tileSlope[(int) Math.max(0, Math.min(11, p.x / 12))][(int) Math.max(0, Math.min(11, p.y / 12))];
                        p.vx += g[0] * spillVariety * h;
                        p.vy += g[1] * spillVariety * h;
                    }
                }
                updateCell(p);
                if (p.cell != null) {
                    p.touchedTile = false;
                    p.robotBeforeTile = false;
                    p.flapBeforeTile = false;
                    p.frameBeforeTile = false;
                }
            }
        }
    }

    /** A TIP's swing speed against the calibrated one: the calibrated time over one drawn from the range. */
    private double tipSwingFactor() {
        if (tipSecondsRange == null) return 1;
        double t = tipSecondsRange[0] + (tipSecondsRange[1] - tipSecondsRange[0]) * tipTiming.nextDouble();
        return HiveCalibration.calibratedTipSeconds() / t;
    }

    private void stepRocker(Rocker r, double h) {
        if (r.locked) return;
        double hold = physics.holdTorque;
        // The empty rocker is top-heavy, so it leans whichever way it already leans; at a stop that
        // is the holding torque, which the pieces in the raised CELL must beat.
        double torque = hold * Math.sin(r.angle) / Math.sin(TILT_RAD);
        for (Piece p : pieces) {
            if (p.where == Where.FIELD && p.cell != null && p.cell.alliance() == r.alliance) {
                torque -= weight(p.kind) * (p.y - CENTRE_IN);
            }
        }
        double before = r.angle;
        if ((r.angle >= TILT_RAD && torque >= 0) || (r.angle <= -TILT_RAD && torque <= 0)) {
            r.rate = 0;
            r.dwellFrom = Double.NaN;  // the load fell back under the hold (a piece bounced out)
        } else if (dwelling(r, torque)) {
            r.rate = 0;
        } else {
            r.dwellFrom = Double.NaN;
            if (Math.abs(Math.abs(r.angle) - TILT_RAD) < 1e-12) r.swingFactor = tipSwingFactor();  // leaving a stop
            r.rate = torque / hold * physics.swingRadPerS * swingScale * r.swingFactor;
            if (Math.signum(r.rate) == Math.signum(r.angle) && TILT_RAD - Math.abs(r.angle) < PLACEHOLDER_DAMPER_ZONE_RAD) {
                r.rate *= PLACEHOLDER_DAMPER_FACTOR;
            }
            r.angle = Math.max(-TILT_RAD, Math.min(TILT_RAD, r.angle + r.rate * h));
        }
        boolean settledNow = Math.abs(Math.abs(r.angle) - TILT_RAD) < 1e-12;
        boolean wasSettled = Math.abs(Math.abs(before) - TILT_RAD) < 1e-12;
        if (wasSettled && !settledNow) {
            r.tipFrom = before;
            r.leftStopAt = time - h;
            r.startCounted = false;
        }
        if (!settledNow && !r.startCounted && Math.abs(r.angle - r.tipFrom) > TIP_STARTED_RAD) {
            r.tipsStarted++;
            r.startCounted = true;
        }
        if (!wasSettled && settledNow) {
            r.rate = 0;
            boolean knocked = r.knockedUnder;
            r.knockedUnder = false;
            r.knockedOff = false;
            r.dwellFrom = Double.NaN;
            // A rocker that lifts off its stop and settles back (a piece rolling to the back of the
            // CELL) has not tipped.
            if (Math.signum(r.angle) != Math.signum(r.tipFrom)) {
                r.tips++;
                r.lastTipSeconds = time - r.leftStopAt;
                if (knocked) r.knockedTips++;
                events.add(r.alliance + " HIVE tipped: " + r.state() + " (" + r.cell(r.raisedEnd()).clusterName() + " up)"
                        + (knocked ? "; knocked over by the hits, its load under the tipping weight" : ""));
            }
        }
    }

    // ---- The hits: a piece striking a CELL pushes the rocker -------------------------------------

    /**
     * How hard a piece striking a CELL pushes the rocker, against a rocker that took the whole of the angular
     * momentum the hit took from the piece (1). <b>A placeholder</b>, not a measurement: the mentor sees in practice
     * and online videos (4 Nov 2026) that launched pieces sometimes TIP a CELL holding 7 POLLEN or 4 POLLEN + 2 NECTAR
     * (about 7.3 POLLEN weights), under the 7.3 to 8 the Field Setup Guide's placed cases allow. It is set so that a
     * fast 4-ball volley onto about 7 weights tips sometimes and one onto 6.5 or less never does
     * ({@code HiveImpulseTest}), and the Guide's gentle tosses (§12.3) still hold on the 2nd and 7th POLLEN. The
     * Belding Qualifier stream (37 TIPs counted, 9 Nov 2026, PR #519) has
     * no CELL tipped by hits under 7 POLLEN weights: the lightest TIP right after a landing held 7.0, and CELLs tipped
     * with no hit at all on 6.95 to 7.0. So the video cannot fit this number; it agrees with the picture above. 0 turns
     * the hits off. 1 until the launcher fired at its one
     * setpoint (4 Nov 2026); its steeper arc lands harder, so 0.6 gives the same picture.
     *
     * <p><b>Off by default since 22 Nov 2026</b> ({@link #impulseScale} 0): with it on, a hit knocked a CELL off its stop
     * the moment the deciding ball landed, so the simulator's last ball to TIP was about 1 s where the films measure
     * 4.1 s at the CELL's weight, and it tipped CELLs under their weight that no film shows. {@code HiveImpulseTest} and
     * a study that wants the hits set it to this.
     */
    static final double PLACEHOLDER_IMPULSE_SCALE = 0.6;
    static double impulseScale = 0;
    /**
     * Only a piece arriving at least this fast, in/s, counts as a hit: a launched or tossed piece. Slower contacts are
     * a piece settling, rolling, or chattering against a plate, or being carried by the swinging rocker, and the
     * simulation's push-out would otherwise turn them into a stream of small kicks that walk the rocker off its stop.
     */
    static final double HIT_MIN_IN_PER_S = 30;

    /**
     * A piece bouncing off one of {@code r}'s CELL plates, its velocity changed by {@code dvy}, {@code dvz}: the rocker
     * takes the angular momentum about the axle the piece lost (mass × the velocity change × its lever arm, in
     * POLLEN-weight inches² per second), times {@link #impulseScale}. The rocker is the damped one of
     * {@link #stepRocker}: it turns at a speed proportional to the torque on it (the whole holding torque:
     * {@link Physics#swingRadPerS}), so a hit moves it by a step, impulse over damping, and does not set it spinning.
     * Off its stop the holding torque falls with the angle, so a load just under the tipping weight that the hits
     * knock far enough goes on over; a lighter one falls back to its stop, slowly near it
     * ({@link #PLACEHOLDER_DAMPER_FACTOR}), so the hits of a fast volley add up. What counts is the hit's normal
     * part: a piece coming down steeply on a raised CELL's floor, far out from the axle, pushes the CELL down, toward
     * a TIP; a level one sliding to the back skin pushes it up a little. A piece resting or rolling on a plate gives
     * nothing here ({@link #IMPACT_MIN_IN_PER_S}): its weight is the static torque already.
     */
    private void kick(Rocker r, Piece p, double dvy, double dvz) {
        if (r.locked || !(impulseScale > 0)) return;
        // Past level the rocker is tipping anyway; the pieces it carries are not hits.
        boolean pastLevel = Math.abs(Math.abs(r.angle) - TILT_RAD) >= 1e-12 && Math.signum(r.angle) != Math.signum(r.tipFrom);
        if (pastLevel || r.state() == HiveState.TRANSITION && !r.knockedOff) return;
        double dy = p.y - CENTRE_IN, dz = p.z - PIVOT_Z_IN;
        double momentum = -weight(p.kind) * (dy * dvz - dz * dvy);
        double step = impulseScale * momentum / GRAVITY_IN_PER_S2 * physics.swingRadPerS * swingScale / physics.holdTorque;
        double before = r.angle;
        double after = Math.max(-TILT_RAD, Math.min(TILT_RAD, before + step));
        if (after == before) return;
        boolean wasSettled = Math.abs(Math.abs(before) - TILT_RAD) < 1e-12;
        r.angle = after;
        r.knockedOff = true;
        if (wasSettled && Math.abs(Math.abs(after) - TILT_RAD) >= 1e-12) {
            // Knocked off its stop: the swing starts here, as stepRocker would start it.
            r.tipFrom = before;
            r.leftStopAt = time;
            r.startCounted = false;
            r.dwellFrom = Double.NaN;
            r.swingFactor = tipSwingFactor();
            r.knockedUnder = tippingTorque(r) < physics.holdTorque - 1e-9;
        }
        r.kickedRad = Math.max(r.kickedRad, Math.abs(after - before));
    }

    /**
     * Whether a rocker at its stop, with its load past the hold, is still in its dwell ({@link #tipDwellRange}), counted
     * from the last piece to land. {@code torque} is the net push off the stop, POLLEN-weight inches; its size against
     * one POLLEN's at the load's mean lever says how far past the threshold the CELL is.
     */
    private boolean dwelling(Rocker r, double torque) {
        if (tipDwellRange == null || Math.abs(Math.abs(r.angle) - TILT_RAD) >= 1e-12) return false;
        double lever = 0;
        int n = 0;
        for (Piece p : pieces) {
            if (p.where == Where.FIELD && p.cell != null && p.cell.alliance() == r.alliance) {
                lever += Math.abs(p.y - CENTRE_IN);
                n++;
            }
        }
        if (Double.isNaN(r.dwellFrom)) {
            r.dwellFrom = time;
            r.dwellDraw = tipDwell.nextDouble();
            r.dwellPieces = n;
        } else if (n > r.dwellPieces) {
            r.dwellFrom = time;  // another piece landed: the TIP lag counts from the last one
            r.dwellPieces = n;
        }
        lever = n > 0 ? lever / n : (CELL_BACK_IN + CELL_OPENING_IN) / 2;
        double pastPollen = Math.abs(torque) / (weight(Kind.POLLEN) * lever);
        double wellPast = Math.max(0, Math.min(1, (pastPollen - AT_WEIGHT_UP_TO_POLLEN) / (WELL_PAST_FROM_POLLEN - AT_WEIGHT_UP_TO_POLLEN)));
        double atWeight = tipDwellRange[0] + Math.pow(r.dwellDraw, MEASURED_TIP_DWELL_SKEW) * (tipDwellRange[1] - tipDwellRange[0]);
        double dwell = atWeight + (tipDwellOverloadedS - atWeight) * wellPast;
        if (time - r.dwellFrom < dwell) return true;
        events.add(String.format(Locale.ROOT, "%s HIVE over its tipping weight (%.1f POLLEN past) for %.2f s after its last piece; the rocker moves",
                r.alliance, pastPollen, time - r.dwellFrom));
        return false;
    }

    /**
     * Whether a rocker is mid-TIP or sitting over its tipping weight in its dwell: what a caller that wants to see
     * a TIP through (the calibration's settleRocker, tests) waits out before adding the next piece.
     */
    boolean rockerBusy(Rocker r) {
        return r.state() == HiveState.TRANSITION || !Double.isNaN(r.dwellFrom);
    }

    private void collidePieces() {
        for (int i = 0; i < pieces.size(); i++) {
            Piece a = pieces.get(i);
            if (a.where != Where.FIELD || a.rakedBy != null) continue;  // a piece on a corner wheel: FieldSim#rake
            for (int j = i + 1; j < pieces.size(); j++) {
                Piece b = pieces.get(j);
                if (b.where != Where.FIELD || b.rakedBy != null) continue;
                double reach = a.kind.radius + b.kind.radius;
                double dx = b.x - a.x;
                if (dx > reach || dx < -reach) continue;
                double dy = b.y - a.y, dz = b.z - a.z;
                double d2 = dx * dx + dy * dy + dz * dz;
                if (d2 >= reach * reach || d2 < 1e-12) continue;
                double d = Math.sqrt(d2);
                double nx = dx / d, ny = dy / d, nz = dz / d;
                double ma = weight(a.kind), mb = weight(b.kind);
                double push = (reach - d) / (ma + mb);
                a.x -= nx * push * mb;
                a.y -= ny * push * mb;
                a.z -= nz * push * mb;
                b.x += nx * push * ma;
                b.y += ny * push * ma;
                b.z += nz * push * ma;
                // A piece that has touched the tiles passes that on: G409's "anything else".
                if (a.touchedTile && b.cell == null) b.touchedTile = true;
                if (b.touchedTile && a.cell == null) a.touchedTile = true;
                double vn = (b.vx - a.vx) * nx + (b.vy - a.vy) * ny + (b.vz - a.vz) * nz;
                if (vn < 0) {
                    double e = vn > -RESTING_IN_PER_S ? 0 : bounce(PLACEHOLDER_PIECE_RESTITUTION);
                    double j2 = -(1 + e) * vn / (1 / ma + 1 / mb);
                    a.vx -= j2 * nx / ma;
                    a.vy -= j2 * ny / ma;
                    a.vz -= j2 * nz / ma;
                    b.vx += j2 * nx / mb;
                    b.vy += j2 * ny / mb;
                    b.vz += j2 * nz / mb;
                }
            }
        }
    }

    /** Both CELLs of a rocker, as thin double-sided plates: floor, roof, two sides and the back. */
    private boolean collideRocker(Piece p, Rocker r) {
        double[] local = r.toLocal(p.x, p.y, p.z);
        double rad = p.kind.radius;
        // Quick reject: nowhere near this rocker.
        if (Math.abs(local[0]) > CELL_HALF_WIDTH_IN + rad || Math.abs(local[1]) > CELL_OPENING_IN + rad
                || local[2] < CELL_FLOOR_IN - rad || local[2] > CELL_ROOF_IN + rad) {
            return false;
        }
        boolean hit = false;
        double vy0 = p.vy, vz0 = p.vz;
        for (int end = -1; end <= 1; end += 2) {
            double vNear = end * CELL_BACK_IN, vFar = end * CELL_OPENING_IN;
            double vLo = Math.min(vNear, vFar), vHi = Math.max(vNear, vFar);
            // floor and roof: w fixed
            hit |= plate(p, r, 2, CELL_FLOOR_IN, 0, -CELL_HALF_WIDTH_IN, CELL_HALF_WIDTH_IN, 1, vLo, vHi);
            hit |= plate(p, r, 2, CELL_ROOF_IN, 0, -CELL_HALF_WIDTH_IN, CELL_HALF_WIDTH_IN, 1, vLo, vHi);
            // sides: u fixed
            hit |= plate(p, r, 0, -CELL_HALF_WIDTH_IN, 1, vLo, vHi, 2, CELL_FLOOR_IN, CELL_ROOF_IN);
            hit |= plate(p, r, 0, CELL_HALF_WIDTH_IN, 1, vLo, vHi, 2, CELL_FLOOR_IN, CELL_ROOF_IN);
            // back: v fixed
            hit |= plate(p, r, 1, vNear, 0, -CELL_HALF_WIDTH_IN, CELL_HALF_WIDTH_IN, 2, CELL_FLOOR_IN, CELL_ROOF_IN);
        }
        if (hit && Math.sqrt(p.vx * p.vx + vy0 * vy0 + vz0 * vz0) >= HIT_MIN_IN_PER_S) kick(r, p, p.vy - vy0, p.vz - vz0);
        return hit;
    }

    /**
     * A rectangle in the rocker frame: axis {@code fixed} at {@code at}, the other two axes over the
     * given ranges. Pushes the piece out and bounces it off the plate's own motion.
     */
    private boolean plate(Piece p, Rocker r, int fixed, double at, int a1, double lo1, double hi1,
                          int a2, double lo2, double hi2) {
        double[] local = r.toLocal(p.x, p.y, p.z);
        double[] q = local.clone();
        q[fixed] = at;
        q[a1] = Math.max(lo1, Math.min(hi1, local[a1]));
        q[a2] = Math.max(lo2, Math.min(hi2, local[a2]));
        double nx = local[0] - q[0], ny = local[1] - q[1], nz = local[2] - q[2];
        double d = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double rad = p.kind.radius;
        if (d >= rad - CONTACT_IN) return false;
        if (d < 1e-9) {
            nx = ny = nz = 0;
            if (fixed == 0) nx = 1;
            else if (fixed == 1) ny = 1;
            else nz = 1;
            d = 0;
        } else {
            nx /= d;
            ny /= d;
            nz /= d;
        }
        double[] pos = r.toWorld(q[0] + nx * rad, q[1] + ny * rad, q[2] + nz * rad);
        double[] n = r.dirToWorld(nx, ny, nz);
        double[] contact = r.toWorld(q[0], q[1], q[2]);
        // The plate's own velocity at the contact: rotation about the x axis through the pivot.
        double pvy = -r.rate * (contact[2] - PIVOT_Z_IN);
        double pvz = r.rate * (contact[1] - CENTRE_IN);
        p.x = pos[0];
        p.y = pos[1];
        p.z = pos[2];
        bounce(p, n, 0, pvy, pvz, bounce(PLACEHOLDER_HIVE_RESTITUTION));
        return true;
    }

    private boolean collideFootBars(Piece p) {
        boolean hit = false;
        for (int side = -1; side <= 1; side += 2) {
            double cx = CENTRE_IN + side * FOOT_BAR_HALF_SPAN_X_IN;
            hit |= box(p, cx, CENTRE_IN, 0, FOOT_BAR_HALF_WIDTH_IN, FOOT_BAR_HALF_LENGTH_IN, FOOT_BAR_HEIGHT_IN,
                    0, 0, 0, bounce(PLACEHOLDER_HIVE_RESTITUTION));
        }
        return hit;
    }

    private boolean collideRobot(Bot bot, Piece p, double bx, double by, double bh) {
        RobotDesign d = bot.design;
        double half = d.frameIn / 2, halfWidth = d.frameWidthIn / 2;
        if (p.launchedBy == bot) {
            // Its own shot: no contact until the piece has left the robot's outline (seen from above).
            double c = Math.cos(bh), s = Math.sin(bh);
            double lx = (p.x - bx) * c + (p.y - by) * s, ly = -(p.x - bx) * s + (p.y - by) * c;
            double r = p.kind.radius;
            if (Math.abs(lx) < half + r && Math.abs(ly) < halfWidth + r) return false;
            p.launchedBy = null;
        }
        boolean hit = box(p, bx, by, bh, half, halfWidth, 0, d.bodyHeightIn, bot.vx, bot.vy, bot.w,
                bounce(robotRestitution));
        double c = Math.cos(bh), s = Math.sin(bh);
        boolean flap = false;
        if ((d.sideWallsSlideIn > 0 || d.sideWallsOutIn > 0) && bot.wallsOut > 0) {
            // RobotDesign#sideWallsSlideIn / sideWallsOutIn: on each side a solid strip from the top of
            // the door to the top of the wall, and below it the flap, which stops a piece only from inside.
            double t = RobotAssets.WALL_THICKNESS_IN / 2;
            double lx = half - d.sideWallsLengthIn / 2 + bot.wallsOut * d.sideWallsSlideIn;
            double ly = -(p.x - bx) * s + (p.y - by) * c;
            for (int side = -1; side <= 1; side += 2) {
                if (d.sideWallsOnly != 0 && side != d.sideWallsOnly) continue;
                double wy = side * (halfWidth - t + bot.wallsOut * d.sideWallsOutIn);
                double cx = bx + lx * c - wy * s, cy = by + lx * s + wy * c;
                double wvx = bot.vx - bot.w * (cy - by), wvy = bot.vy + bot.w * (cx - bx);
                double hl = d.sideWallsLengthIn / 2;
                flap |= box(p, cx, cy, bh, hl, t, RobotAssets.DOOR_TOP_IN, RobotAssets.WALL_HEIGHT_IN,
                        wvx, wvy, bot.w, bounce(robotRestitution));
                if (d.sideWallsOnly != 0 || Math.abs(ly) < Math.abs(wy)) {  // a single wall is solid to the floor
                    flap |= box(p, cx, cy, bh, hl, t, RobotAssets.DOOR_BOTTOM_IN, RobotAssets.DOOR_TOP_IN,
                            wvx, wvy, bot.w, bounce(robotRestitution));
                }
            }
        }
        if (d.hasGuides()) {  // RobotDesign#guideOutIn: a rigid plate from each front corner, out all match
            double hl = Math.hypot(d.guideOutIn, d.guideForwardIn) / 2, t = RobotDesign.FLAP_THICKNESS_IN / 2;
            for (int side = -1; side <= 1; side += 2) {
                double lx = half + d.guideForwardIn / 2, ly = side * (halfWidth + d.guideOutIn / 2);
                double cx = bx + lx * c - ly * s, cy = by + lx * s + ly * c;
                double fvx = bot.vx - bot.w * (cy - by), fvy = bot.vy + bot.w * (cx - bx);
                flap |= box(p, cx, cy, bh + Math.atan2(side * d.guideOutIn, d.guideForwardIn), hl, t, 0, d.flapHeightIn,
                        fvx, fvy, bot.w, bounce(flapRestitution(d)));
            }
        }
        if (d.hasFlaps() && !bot.flapsFolded && (!d.flapsDeploy || bot.wallsOut >= 1)) {  // folded flaps are inside the frame
            // RobotDesign#flapOutIn: a thin plate from each front corner to its free end, the tiles up.
            double hl = d.flapLengthIn() / 2, t = RobotDesign.FLAP_THICKNESS_IN / 2;
            for (int side = -1; side <= 1; side += 2) {
                if (bot.flapsOnly != 0 ? side != bot.flapsOnly : side > 0 ? !d.flapLeft : !d.flapRight) continue;  // +y: its left
                double lx = half + d.flapForwardIn / 2, ly = side * (halfWidth + d.flapOutIn / 2);
                double cx = bx + lx * c - ly * s, cy = by + lx * s + ly * c;
                double fvx = bot.vx - bot.w * (cy - by), fvy = bot.vy + bot.w * (cx - bx);
                flap |= box(p, cx, cy, bh + Math.atan2(side * d.flapOutIn, d.flapForwardIn), hl, t, 0, d.flapHeightIn,
                        fvx, fvy, bot.w, bounce(flapRestitution(d)));
            }
            if (d.flapCrossbeam) {
                double lx = half + d.flapForwardIn;
                double cx = bx + lx * c, cy = by + lx * s;
                double fvx = bot.vx - bot.w * (cy - by), fvy = bot.vy + bot.w * (cx - bx);
                flap |= box(p, cx, cy, bh, t, halfWidth + d.flapOutIn, 0, d.flapHeightIn, fvx, fvy, bot.w, bounce(flapRestitution(d)));
            }
        }
        if (!Double.isNaN(d.extractorLateralMaxIn) && !Double.isNaN(d.extractorSeatIn) && bot.extractorDown > 0.5) {
            // A wide extractor's bar, down: across the seat line, its span the lateral range plus the seat tolerance.
            double[] range = d.extractorLateralRange();
            double lx = half + (Double.isNaN(d.extractorBarAheadIn) ? d.extractorSeatIn : d.extractorBarAheadIn);
            double ly = (range[0] + range[1]) / 2;
            double cx = bx + lx * c - ly * s, cy = by + lx * s + ly * c;
            double fvx = bot.vx - bot.w * (cy - by), fvy = bot.vy + bot.w * (cx - bx);
            double halfDepth = Double.isNaN(d.extractorBarDepthIn) ? RobotDesign.FLAP_THICKNESS_IN : d.extractorBarDepthIn / 2;
            double halfSpan = Double.isNaN(d.extractorBarHalfSpanIn)
                    ? (range[1] - range[0]) / 2 + RobotDesign.EXTRACTOR_SEAT_TOLERANCE_IN : d.extractorBarHalfSpanIn;
            flap |= box(p, cx, cy, bh, halfDepth, halfSpan, d.extractorBarBottomIn, d.extractorBarHeightIn, fvx, fvy, bot.w,
                    bounce(robotRestitution));
        }
        if ((hit || flap) && !p.touchedTile) {
            p.frameBeforeTile |= hit;
            p.flapBeforeTile |= flap;
            if (!p.robotBeforeTile) {
                p.robotBeforeTile = true;
                // Where: the piece in the field and in the robot's frame (+x ahead of its centre, +y its left), so a
                // log shows which part it hit.
                double dx = p.x - bx, dy = p.y - by;
                events.add(String.format(java.util.Locale.ROOT, "G409: robot %d%s touched a spilled %s before it reached the tiles"
                                + " (piece at x %.1f, y %.1f, %.1f in up, falling %.0f in/s; %.1f in ahead of the robot's centre,"
                                + " %.1f in to its left; robot at x %.1f, y %.1f, heading %.0f deg)",
                        bots.indexOf(bot) + 1, hit ? "" : "'s flap or wall", name(p.kind), p.x, p.y, p.z, -p.vz,
                        dx * Math.cos(bh) + dy * Math.sin(bh), -dx * Math.sin(bh) + dy * Math.cos(bh), bx, by, Math.toDegrees(bh)));
            }
        }
        return hit || flap;
    }

    private boolean collideParked(Piece p, double[] at) {
        double half = ROBOT_SIZE_IN / 2;
        return box(p, at[0], at[1], at[2], half, half, PLACEHOLDER_ROBOT_HEIGHT_IN, 0, 0, 0,
                bounce(robotRestitution));
    }

    /**
     * A box standing on the tiles, centred at {@code (cx, cy)} and turned {@code heading}, moving at
     * {@code (vx, vy)} and turning at {@code omega}.
     */
    private boolean box(Piece p, double cx, double cy, double heading, double halfX, double halfY, double height,
                        double vx, double vy, double omega, double restitution) {
        return box(p, cx, cy, heading, halfX, halfY, 0, height, vx, vy, omega, restitution);
    }

    /** As above, for a box from {@code bottom} up to {@code height} above the tiles. */
    private boolean box(Piece p, double cx, double cy, double heading, double halfX, double halfY, double bottom,
                        double height, double vx, double vy, double omega, double restitution) {
        double c = Math.cos(heading), s = Math.sin(heading);
        double lx = (p.x - cx) * c + (p.y - cy) * s;
        double ly = -(p.x - cx) * s + (p.y - cy) * c;
        double rad = p.kind.radius;
        if (Math.abs(lx) > halfX + rad || Math.abs(ly) > halfY + rad || p.z > height + rad
                || p.z < bottom - rad) return false;
        double qx = Math.max(-halfX, Math.min(halfX, lx));
        double qy = Math.max(-halfY, Math.min(halfY, ly));
        double qz = Math.max(bottom, Math.min(height, p.z));
        double nx = lx - qx, ny = ly - qy, nz = p.z - qz;
        double d = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double depth;
        if (d < 1e-9) {
            // Centre inside the box: out through the nearest face.
            double ex = halfX - Math.abs(lx), ey = halfY - Math.abs(ly), ez = height - p.z;
            if (ex <= ey && ex <= ez) {
                nx = Math.signum(lx) == 0 ? 1 : Math.signum(lx);
                ny = nz = 0;
                depth = ex + rad;
            } else if (ey <= ez) {
                ny = Math.signum(ly) == 0 ? 1 : Math.signum(ly);
                nx = nz = 0;
                depth = ey + rad;
            } else {
                nz = 1;
                nx = ny = 0;
                depth = ez + rad;
            }
        } else {
            if (d >= rad - CONTACT_IN) return false;
            nx /= d;
            ny /= d;
            nz /= d;
            depth = rad - d;
        }
        double wnx = nx * c - ny * s, wny = nx * s + ny * c;
        p.x += wnx * depth;
        p.y += wny * depth;
        p.z += nz * depth;
        double rx0 = p.x - cx, ry0 = p.y - cy;
        bounce(p, new double[] {wnx, wny, nz}, vx - omega * ry0, vy + omega * rx0, 0, restitution);
        return true;
    }

    /**
     * How far into a plate or box a piece must be to touch it. A piece pushed out to exactly its radius
     * sits on a knife edge: rounding in the frame conversions decided whether the next step was a
     * contact (with its sliding friction) or not, and decided it differently for red and blue (8 Oct
     * 2026, {@link FieldSymmetryTest}: a POLLEN rolling along the HIVE's side slowed six times harder
     * on one alliance). Now a piece resting against a surface with no speed into it rolls free on both.
     */
    static final double CONTACT_IN = 1e-6;

    /** Whether the last {@link #collideField} touched a field wall, not just the tiles. */
    private boolean wallHit;

    private boolean collideField(Piece p) {
        double r = p.kind.radius;
        boolean hit = false;
        wallHit = false;
        if (p.z < r) {
            p.z = r;
            p.touchedTile = true;
            if (p.shotBy != null) shotLanded(p);
            if (p.vz < 0) {
                double impact = -p.vz;
                p.vz = impact * bounce(physics.tileRestitution);
                // A holey ball on foam bounces off at an angle (3 Oct 2026 films: a spill fans out fast
                // in every direction from where it lands): part of a hard landing's speed goes sideways.
                if (bounceScatter > 0 && impact > BOUNCE_SCATTER_MIN_IN_PER_S && variety != null) {
                    double a = Math.hypot(p.vx, p.vy) < RESTING_IN_PER_S ? 2 * Math.PI * variety.nextDouble()
                            : Math.atan2(p.vy, p.vx) + (2 * variety.nextDouble() - 1) * FILMED_BOUNCE_SCATTER_SPREAD_RAD;
                    double k = bounceScatter * impact * (0.5 + variety.nextDouble());
                    p.vx += k * Math.cos(a);
                    p.vy += k * Math.sin(a);
                }
            }
            if (Math.abs(p.vz) < 8) p.vz = 0; // settle instead of buzzing
            hit = true;
        }
        if (p.x < r) {
            p.x = r;
            if (p.vx < 0) p.vx = -p.vx * wallRestitution(p);
            hit = true;
            wallHit = true;
        }
        if (p.x > FIELD_SIZE_IN - r) {
            p.x = FIELD_SIZE_IN - r;
            if (p.vx > 0) p.vx = -p.vx * wallRestitution(p);
            hit = true;
            wallHit = true;
        }
        if (p.y < r) {
            p.y = r;
            if (p.vy < 0) p.vy = -p.vy * wallRestitution(p);
            hit = true;
            wallHit = true;
        }
        if (p.y > FIELD_SIZE_IN - r) {
            p.y = FIELD_SIZE_IN - r;
            if (p.vy > 0) p.vy = -p.vy * wallRestitution(p);
            hit = true;
            wallHit = true;
        }
        return hit;
    }

    /** A Flower holder is a tube: what is stacked in it stays over its centre. */
    private void holdInFlower(Piece p) {
        double[] f = flowers.get(p.flower);
        p.x = f[0];
        p.y = f[1];
        p.vx = 0;
        p.vy = 0;
    }

    /** Reflects the piece's velocity relative to a surface moving at {@code (sx, sy, sz)}. */
    private static void bounce(Piece p, double[] n, double sx, double sy, double sz, double restitution) {
        double rx0 = p.vx - sx, ry0 = p.vy - sy, rz0 = p.vz - sz;
        double vn = rx0 * n[0] + ry0 * n[1] + rz0 * n[2];
        if (vn < 0) {
            // A slow contact is a resting one: no bounce, or stacked pieces buzz.
            double k = (1 + (vn > -RESTING_IN_PER_S ? 0 : restitution)) * vn;
            rx0 -= k * n[0];
            ry0 -= k * n[1];
            rz0 -= k * n[2];
        }
        p.vx = rx0 + sx;
        p.vy = ry0 + sy;
        p.vz = rz0 + sz;
    }

    private static void applyFriction(Piece p, double h, boolean sliding) {
        double speed = Math.hypot(p.vx, p.vy);
        double slower = Math.max(0, speed * (1 - (sliding ? PLACEHOLDER_CONTACT_FRICTION * frictionScale * h : 0))
                - rollingDecel(p.kind) * frictionScale * (1 + (p.rollScale - 1) * spillVariety) * h);
        double keep = speed < 1e-9 ? 0 : slower / speed;
        p.vx *= keep;
        p.vy *= keep;
        // Rolling: spin to match the ground speed.
        p.wx = p.vy / p.kind.radius;
        p.wy = -p.vx / p.kind.radius;
        p.wz = 0;
    }

    private static void integrateSpin(Piece p, double h) {
        double w = Math.sqrt(p.wx * p.wx + p.wy * p.wy + p.wz * p.wz);
        if (w < 1e-9) return;
        double half = 0.5 * w * h, s = Math.sin(half) / w;
        double dw = Math.cos(half), dx = p.wx * s, dy = p.wy * s, dz = p.wz * s;
        double nw = dw * p.qw - dx * p.qx - dy * p.qy - dz * p.qz;
        double nx = dw * p.qx + dx * p.qw + dy * p.qz - dz * p.qy;
        double ny = dw * p.qy - dx * p.qz + dy * p.qw + dz * p.qx;
        double nz = dw * p.qz + dx * p.qy - dy * p.qx + dz * p.qw;
        double norm = Math.sqrt(nw * nw + nx * nx + ny * ny + nz * nz);
        p.qw = nw / norm;
        p.qx = nx / norm;
        p.qy = ny / norm;
        p.qz = nz / norm;
    }

    /**
     * Whether the intake may take this piece now: one piece per {@link RobotDesign#intakeIntervalS},
     * NECTAR only if the robot launches it, and out of a FLOWER only the bottom POLLEN, through the
     * retrieval opening, one per {@link RobotDesign#flowerPullS} (Competition Manual §9.7, G418). A GARDEN
     * gather takes its row's POLLEN as the mouth touches them ({@link Bot#gardenGather}).
     */
    private boolean canTake(Bot bot, Piece p) {
        RobotDesign design = bot.design;
        double lastCaptureAt = bot.lastCaptureAt;
        if (p.kind != Kind.POLLEN && !design.launchesNectar) return false;
        if (gardenGathered(bot, p)) return true;
        if (p.flower >= 0) {
            return p.kind == Kind.POLLEN && p.z < RobotDesign.FLOWER_OPENING_HEIGHT_IN
                    && time - lastCaptureAt >= design.flowerPullS;
        }
        return time - lastCaptureAt >= design.intakeIntervalS;
    }

    /**
     * Whether the intake holds on to a piece that reached it (mentor review: catching was perfect).
     * Too fast relative to the robot and it bounces off; otherwise it is kept with the design's grab
     * chance, and one that got away is not tried again for 0.3 s. Pieces in a FLOWER are pulled out
     * by the intake, so always held.
     */
    /** Why {@link #grabs} says no ("rejected", "speed" or "chance"), or null when the intake holds the piece. */
    private String grabMiss(Bot bot, Piece p) {
        if (p.flower >= 0 || gardenGathered(bot, p)) return null;
        if (time < p.rejectedUntil) return "rejected";
        double rel = Math.hypot(p.vx - bot.vx, p.vy - bot.vy);
        if (rel > bot.design.intakeMaxSpeedInPerS) {
            p.rejectedUntil = time + 0.3;
            return "speed";
        }
        if (variety.nextDouble() > bot.design.intakeGrabChance) {
            p.rejectedUntil = time + 0.3;
            return "chance";
        }
        return null;
    }

    /**
     * A piece at the robot's front that {@link #inIntake} does not count: "height" (in front of the mouth
     * but its top above the intake), "beside" (at the front face, outside the mouth's width), else null.
     */
    private String nearIntakeMiss(Bot bot, Piece p, double bx, double by, double bh) {
        RobotDesign design = bot.design;
        if (p.flower >= 0 || p.where != Where.FIELD) return null;
        double c = Math.cos(bh), s = Math.sin(bh);
        double lx = (p.x - bx) * c + (p.y - by) * s;
        double ly = -(p.x - bx) * s + (p.y - by) * c;
        if (design.intakeAtBack) lx = -lx;
        double mouth = design.frameIn / 2 + design.intakeReachIn + bot.slideOut;
        if (!(lx > mouth - 2 && lx < mouth + p.kind.radius + INTAKE_CONTACT_SLACK_IN)) return null;
        if (Math.abs(ly) < design.intakeWidthIn / 2) return p.z + p.kind.radius > design.intakeHeightIn ? "height" : null;
        return Math.abs(ly) < design.frameWidthIn / 2 + p.kind.radius ? "beside" : null;
    }

    /** A shot that came down on the tiles without scoring: why, as a "miss:" event, with where it fell against the aim. */
    private void shotLanded(Piece p) {
        String why;
        if (p.shotHitHive) {
            why = "shot-hive";
        } else {
            double dx = p.shotAim[0] - p.shotFrom[0], dy = p.shotAim[1] - p.shotFrom[1], len = Math.hypot(dx, dy);
            double along = ((p.x - p.shotAim[0]) * dx + (p.y - p.shotAim[1]) * dy) / len;
            double across = Math.abs((p.x - p.shotAim[0]) * -dy + (p.y - p.shotAim[1]) * dx) / len;
            why = across > Math.abs(along) ? "shot-wide" : along < 0 ? "shot-short" : "shot-long";
        }
        events.add("miss: " + why + " " + name(p.kind) + " robot " + (bots.indexOf(p.shotBy) + 1));
        p.shotBy = null;
    }

    private void miss(Bot bot, Piece p, String why) {
        if (time < p.missLoggedUntil) return;
        p.missLoggedUntil = time + 0.3;
        events.add("miss: " + why + " " + name(p.kind) + " robot " + (bots.indexOf(bot) + 1));
    }

    /**
     * A POLLEN of a GARDEN's row at the mouth of a robot gathering it (Bot#gardenGather). Why (19 Nov 2026, 19429,
     * the mentor watching): pressed on the row, the gather took all 4 POLLEN every time, in a 0.15 s dwell; one
     * piece per {@link RobotDesign#intakeIntervalS} (loose pieces, a robot standing still) took about 1.
     */
    private static boolean gardenGathered(Bot bot, Piece p) {
        return bot.gardenGather && p.flower < 0 && p.kind == Kind.POLLEN && gardenRow(p.x, p.y);
    }

    /**
     * A corner wheel's width across the robot, in: the 3.5 in SWYFT Intake Wheel master's robots carry
     * ({@code doc/corner-wheels.md}). <b>Where it sits is assumed</b>, the built wheel's place not being measured:
     * on the frame's front face, from the intake mouth's edge outward, so it covers the corner strip between the
     * mouth and the frame's side (3.15 in on the real robot) and stands 0.35 in past the side.
     */
    static final double CORNER_WHEEL_IN = 3.5;
    /** How far inside the mouth's edge a raked piece's centre is when the wheel has handed it over, in. */
    static final double CORNER_WHEEL_INTO_MOUTH_IN = 0.05;

    /**
     * Whether a robot's corner wheels rake now: it has them, and master's own rules say so
     * ({@code CornerWheelSubsystem.stopFor}, through {@link CornerWheelRules}): the intake taking in, the lane not
     * full, the FLOWER stick up. The simulator has no wrong NECTAR in a lane, so that rule never stops them here.
     */
    static boolean cornerWheelsRaking(Bot bot) {
        return bot.design.cornerWheels && !bot.design.intakeAtBack
                && CornerWheelRules.raking(bot.intaking, full(bot), false, bot.extractorDown > 0);
    }

    /**
     * Which of a robot's raking corner wheels a loose piece on the tiles touches: +1 its left, -1 its right, 0
     * neither. The wheel's face is the frame's front (the mouth's own contact test, moved to the corner strip):
     * the piece against the front face, its centre between the mouth's edge and {@link #CORNER_WHEEL_IN} beyond it.
     * Only a piece lying on the tiles that the intake may take (NECTAR only on a robot that launches it).
     */
    private int cornerWheelTouch(Bot bot, Piece p, double bx, double by, double bh) {
        RobotDesign design = bot.design;
        if (p.flower >= 0 || p.launchedBy == bot || p.cell != null || !cornerWheelsRaking(bot)) return 0;
        if (p.kind != Kind.POLLEN && !design.launchesNectar) return 0;
        // On the tiles: a piece still falling from a CELL is the frame's to meet (G409), not a wheel's.
        if (p.z > p.kind.radius + 0.5 || !p.touchedTile) return 0;
        double c = Math.cos(bh), s = Math.sin(bh);
        double lx = (p.x - bx) * c + (p.y - by) * s;
        double ly = -(p.x - bx) * s + (p.y - by) * c;
        double front = design.frameIn / 2;
        if (!(lx > front - 2 && lx < front + p.kind.radius + INTAKE_CONTACT_SLACK_IN)) return 0;
        double aside = Math.abs(ly) - design.intakeWidthIn / 2;
        if (aside < 0 || aside > CORNER_WHEEL_IN) return 0;
        p.rakeAsideIn = Math.abs(ly);
        return ly > 0 ? 1 : -1;
    }

    /**
     * One step of a piece on a corner wheel ({@link Piece#rakedBy}); false once the wheel has let go of it, and the
     * piece is loose on the tiles again. <b>The model, and what it assumes</b> (placeholders until a match log or
     * a timed gather measures them; {@code doc/corner-wheels.md}):
     *
     * <ul>
     *   <li>A piece that touches a raking wheel stays on it, against the frame's front, and goes with the robot:
     *       it is not pushed ahead, and neither the walls nor the other pieces move it. On the robot the row is
     *       pinned between the wheel and the wall while the wheel works through it; the robot here is not slowed by
     *       it (the gather's times are master's, {@code AutoSim#gardenGather}).</li>
     *   <li>A wheel rakes one piece at a time, the first that touched it, inward at
     *       {@link RobotDesign#cornerWheelRakeInPerS} until its centre is inside the mouth's edge; the rest wait
     *       on the wheel, drawn where they touched it.</li>
     *   <li>At the mouth the intake takes it: at once in a GARDEN gather ({@link Bot#gardenGather}, as the row's
     *       other pieces), else at the intake's pace ({@link RobotDesign#intakeIntervalS}). No grab miss: the wheel
     *       holds it on the roller.</li>
     *   <li>The wheels stopping (master's rules, {@link #cornerWheelsRaking}: intake off, 4 held, stick down)
     *       lets every piece go where it is.</li>
     * </ul>
     */
    private boolean rake(Piece p, double h) {
        Bot bot = p.rakedBy;
        RobotDesign design = bot.design;
        List<Piece> queue = bot.onWheel[p.rakeSide > 0 ? 1 : 0];
        int b = bots.indexOf(bot);
        double c = Math.cos(sub[b][2]), s = Math.sin(sub[b][2]);
        double handOver = design.intakeWidthIn / 2 - CORNER_WHEEL_INTO_MOUTH_IN;
        boolean first = queue.get(0) == p;
        boolean letGo = !cornerWheelsRaking(bot) || (first && p.rakeAsideIn <= handOver && !hasRoom(bot, p.kind));
        if (!letGo && first) p.rakeAsideIn = Math.max(handOver, p.rakeAsideIn - design.cornerWheelRakeInPerS * h);
        double r = p.kind.radius;
        double lx = design.frameIn / 2 + r, ly = p.rakeSide * p.rakeAsideIn;
        p.x = Math.max(r, Math.min(FIELD_SIZE_IN - r, sub[b][0] + lx * c - ly * s));
        p.y = Math.max(r, Math.min(FIELD_SIZE_IN - r, sub[b][1] + lx * s + ly * c));
        p.z = r;
        p.vx = bot.vx;
        p.vy = bot.vy;
        p.vz = 0;
        p.wx = p.wy = p.wz = 0;
        if (letGo) {
            queue.remove(p);
            p.rakedBy = null;
            events.add("corner wheel: robot " + (b + 1) + " lets a " + name(p.kind) + " go");
            return false;
        }
        if (first && p.rakeAsideIn <= handOver
                && (bot.gardenGather || time - bot.lastCaptureAt >= design.intakeIntervalS)) {
            queue.remove(0);
            p.rakedBy = null;
            bot.rakedIn++;
            capture(bot, p);
        }
        return true;
    }

    /** How far off the intake's face a piece still counts as touching it (RobotDesign#intakeOnContact). */
    static final double INTAKE_CONTACT_SLACK_IN = 0.25;

    /** How far {@code ly} lies outside {@code range} ({least, most}); 0 inside it. */
    static double aside(double ly, double[] range) {
        return ly < range[0] ? range[0] - ly : ly > range[1] ? ly - range[1] : 0;
    }

    private boolean inIntake(Bot bot, Piece p, double bx, double by, double bh) {
        RobotDesign design = bot.design;
        double c = Math.cos(bh), s = Math.sin(bh);
        double lx = (p.x - bx) * c + (p.y - by) * s;
        double ly = -(p.x - bx) * s + (p.y - by) * c;
        if (design.intakeAtBack) lx = -lx;
        double mouth = design.frameIn / 2 + design.intakeReachIn + bot.slideOut;
        if (p.flower >= 0 && !Double.isNaN(design.extractorSeatIn)) {
            // The extractor, down and seated on the FLOWER (its centre at the seat, within the tolerance), takes the stack.
            if (bot.extractorDown < 0.95) return false;
            double[] f = flowers.get(p.flower);
            double fx = (f[0] - bx) * c + (f[1] - by) * s, fy = -(f[0] - bx) * s + (f[1] - by) * c;
            if (design.intakeAtBack) fx = -fx;
            double seat = design.frameIn / 2 + design.extractorSeatIn;
            return Math.abs(fx - seat) < RobotDesign.EXTRACTOR_SEAT_TOLERANCE_IN
                    && aside(fy + bot.seatErrorIn, design.extractorLateralRange()) < RobotDesign.EXTRACTOR_SEAT_TOLERANCE_IN && p.z < design.intakeHeightIn;
        }
        if (design.intakeOnContact && p.flower < 0) {
            return lx > mouth - 2 && lx < mouth + p.kind.radius + INTAKE_CONTACT_SLACK_IN
                    && Math.abs(ly) < design.intakeWidthIn / 2 && p.z + p.kind.radius <= design.intakeHeightIn;
        }
        return lx > mouth - 2 && lx < mouth + 3 && Math.abs(ly) < design.intakeWidthIn / 2 && p.z < design.intakeHeightIn;
    }

    /**
     * Best case for a GARDEN gather: the nearest pieces still lying in a GARDEN within {@code withinIn} of the robot
     * go into its lane until it holds {@code upTo} or has no room. Returns how many it took. The gather's own
     * physics takes what the intake touches; this is the "every load is four" what-if, asked for by the caller.
     */
    int topUpFromGarden(Bot bot, double withinIn, int upTo) {
        return topUpFromGarden(bot, withinIn, upTo, false);
    }

    /** {@link #topUpFromGarden(Bot, double, int)}, taking only POLLEN when {@code pollenOnly} (the best case's loads). */
    int topUpFromGarden(Bot bot, double withinIn, int upTo, boolean pollenOnly) {
        int took = 0;
        while (bot.stored.size() < upTo && hasRoom(bot, Kind.POLLEN)) {
            Piece nearest = null;
            double best = withinIn;
            for (Piece q : pieces) {
                if (q.where != Where.FIELD || garden(q.x, q.y) == null) continue;
                if (pollenOnly && q.kind != Kind.POLLEN) continue;
                double d = Math.hypot(q.x - bot.x, q.y - bot.y);
                if (d <= best) {
                    best = d;
                    nearest = q;
                }
            }
            if (nearest == null) break;
            capture(bot, nearest);
            took++;
        }
        return took;
    }

    /**
     * A roller FLOWER stick's pick ({@link BeldingCalibration#rollerStick}): the POLLEN still in the FLOWER at
     * ({@code fx}, {@code fy}), lowest first, go into the lane until it holds {@code upTo} or has no room. Returns how
     * many it took.
     */
    int topUpFromFlower(Bot bot, double fx, double fy, int upTo) {
        int took = 0;
        while (bot.stored.size() < upTo && hasRoom(bot, Kind.POLLEN)) {
            Piece lowest = null;
            for (Piece q : pieces) {
                if (q.where != Where.FIELD || q.flower < 0 || q.kind != Kind.POLLEN) continue;
                double[] f = flowers.get(q.flower);
                if (Math.hypot(f[0] - fx, f[1] - fy) > 3.0) continue;
                if (lowest == null || q.z < lowest.z) lowest = q;
            }
            if (lowest == null) break;
            capture(bot, lowest);
            took++;
        }
        return took;
    }

    private void capture(Bot bot, Piece p) {
        List<Piece> stored = bot.stored;
        bot.lastCaptureAt = time;
        p.capturedBy = bot;
        p.capturedAt = time;
        p.readyAt = time + bot.design.transferFeedS + (bot.slideOut > 0 ? bot.slideOut / bot.design.slideSpeedInPerS : 0);
        p.where = Where.ROBOT;
        p.flower = -1;
        p.cell = null;
        p.vx = p.vy = p.vz = 0;
        p.wx = p.wy = p.wz = 0;
        stored.add(p);
        events.add("intake: " + name(p.kind) + " (" + stored.size() + " held)");
    }

    private void updateCell(Piece p) {
        HiveCell now = null;
        for (Rocker r : rockers) {
            int end = Rocker.cellAt(r.toLocal(p.x, p.y, p.z));
            if (end != 0) now = r.cell(end);
        }
        if (now != p.cell) {
            if (now != null && p.cell == null) {
                events.add("score: " + name(p.kind) + " into " + now.clusterName());
                p.shotBy = null;
            }
            if (now == null && p.cell != null) {
                events.add("spill: " + name(p.kind) + " out of " + p.cell.clusterName());
                if (fromLoweredCell(p.cell)) {
                    p.vx *= spillExitScale;
                    p.vy *= spillExitScale;
                    p.vz *= spillExitScale;
                }
                if (spillVariety > 0 && variety != null) {
                    double k = PLACEHOLDER_SPILL_KICK_IN_PER_S * spillVariety;
                    p.vx += k * variety.nextGaussian();
                    p.vy += k * variety.nextGaussian();
                    p.wz += 6 * spillVariety * variety.nextGaussian();
                }
            }
            p.cell = now;
        }
    }

    /**
     * Whether {@code cell} is not its rocker's raised one: tipping or down, so a piece leaving it is a
     * spill. A shot that rebounds out of the raised CELL keeps its speed.
     */
    private boolean fromLoweredCell(HiveCell cell) {
        for (Rocker r : rockers) {
            if (r.alliance != cell.alliance()) continue;
            int raised = r.raisedEnd();
            return raised == 0 || r.cell(raised) != cell;
        }
        return false;
    }

    /** Pieces in a CELL. */
    int count(HiveCell cell) {
        int n = 0;
        for (Piece p : pieces) if (p.where == Where.FIELD && p.cell == cell) n++;
        return n;
    }

    static String name(Kind k) {
        switch (k) {
            case POLLEN: return "POLLEN";
            case RED_NECTAR: return "red NECTAR";
            default: return "blue NECTAR";
        }
    }

    // ---- For the log --------------------------------------------------------------------------

    /**
     * Pieces of {@code kind} as AdvantageScope Pose3d values (meters, Center/Rotated), packed
     * {@code x, y, z, qw, qx, qy, qz}: those the robot holds ({@code held}, drawn inside it), or all
     * the others. Kept apart so a moving robot does not rewrite every piece on the field each loop.
     */
    /**
     * Where held pieces are drawn, in the CAD's transfer (v3 with the launcher 0.8 in forward, the robot-CAD chat,
     * 7 Oct 2026, cad/transfer/README.md): queued nose to tail from the lane's backstop at X -3.87 along the flat
     * lane, each touching the one ahead, all on the centre line; the lead ball sits between the side feeders under
     * the launch column (X -2.045). Robot frame, inches: {ahead of the centre, up}. The first launched is ball 1; a
     * mixed queue uses each kind's own slot. A drawing only: capacity is {@link #ROBOT_CAPACITY}.
     */
    static final double[][] HELD_POLLEN_IN = {{-2.455, 2.70}, {0.345, 2.70}, {3.145, 2.70}, {5.945, 2.70}};
    static final double[][] HELD_NECTAR_IN = {{-2.045, 3.11}, {1.575, 3.11}, {5.195, 3.11}, {5.945, 2.70}};

    static double[] heldAt(List<Piece> stored, int slot) {
        double[][] slots = stored.get(slot).kind == Kind.POLLEN ? HELD_POLLEN_IN : HELD_NECTAR_IN;
        return slots[Math.min(slot, slots.length - 1)];
    }

    double[] pieces(Kind kind, boolean held) {
        int n = 0;
        for (Piece p : pieces) if (p.kind == kind && (p.where == Where.ROBOT) == held) n++;
        double[] out = new double[7 * n];
        int i = 0;
        for (Piece p : pieces) {
            if (p.kind != kind || (p.where == Where.ROBOT) != held) continue;
            double x = p.x, y = p.y, z = p.z;
            if (p.where == Where.ROBOT) {
                for (Bot bot : bots) {
                    int slot = bot.stored.indexOf(p);
                    if (slot < 0) continue;
                    double[] at = heldAt(bot.stored, slot);
                    x = bot.x + at[0] * Math.cos(bot.h);
                    y = bot.y + at[0] * Math.sin(bot.h);
                    z = at[1];
                }
            }
            // Pedro → Center/Rotated is a quarter turn about z, (x, y, z) → (−y, x, z); a rotation's
            // axis turns with it.
            double qw = p.qw, qx = -p.qy, qy = p.qx, qz = p.qz;
            // Rounded to a millimetre (and the rotation to match), so a piece at rest writes the
            // same value every loop and the log only grows while something moves.
            out[i++] = mm(AdvantageScopeFrame.xMeters(x, y));
            out[i++] = mm(AdvantageScopeFrame.yMeters(x, y));
            out[i++] = mm(z * AdvantageScopeFrame.METERS_PER_INCH);
            out[i++] = Math.round(qw * 1e3) / 1e3;
            out[i++] = Math.round(qx * 1e3) / 1e3;
            out[i++] = Math.round(qy * 1e3) / 1e3;
            out[i++] = Math.round(qz * 1e3) / 1e3;
        }
        return out;
    }

    private static double mm(double meters) {
        return Math.round(meters * 1e3) / 1e3;
    }

    /**
     * The two rockers as component poses for the {@value HiveAssets#ROBOT_NAME} asset placed at the
     * origin: each turned about the axle by how far it is from its as-built angle. Pedro's x axis
     * is Center/Rotated's y axis, so that is a rotation about y through {@code (0, 0, pivot)}.
     */
    double[] hiveComponents() {
        double[] out = new double[7 * HiveComponents.COUNT];
        HiveComponents.pose(HiveComponents.RED, red.angle - red.builtAngle(), out);
        HiveComponents.pose(HiveComponents.BLUE, blue.angle - blue.builtAngle(), out);
        return out;
    }

    /** Points in Pedro inches as Pose3d values with no rotation, for a trajectory. */
    static double[] trajectory(List<double[]> points) {
        double[] out = new double[7 * points.size()];
        int i = 0;
        for (double[] p : points) {
            out[i++] = AdvantageScopeFrame.xMeters(p[0], p[1]);
            out[i++] = AdvantageScopeFrame.yMeters(p[0], p[1]);
            out[i++] = p[2] * AdvantageScopeFrame.METERS_PER_INCH;
            out[i++] = 1;
            out[i++] = 0;
            out[i++] = 0;
            out[i++] = 0;
        }
        return out;
    }
}
