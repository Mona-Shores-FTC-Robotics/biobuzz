package org.firstinspires.ftc.teamcode.opmodes;

/**
 * The driver's Square, held (mentor, 7 Dec 2026): turn the chassis to face our near CELL so the
 * Limelight sees its tags, and shoot from where the robot is once the camera has a fresh range and
 * the turret is on the CELL. The driver keeps the left stick; only the heading is taken over. Pure,
 * so a test drives it: the OpMode passes this loop's bearings and heading, and turns the answer
 * into turn power ({@link ChassisAimTurn}).
 *
 * <p>Why: the speed table was measured on the camera's range, and the odometry drifts without
 * anyone seeing it (7 Dec 2026: a shot at 35 in with the robot turned 90° left, camera not on the
 * CELL, was much worse than one straight on). Facing the HIVE gives a fresh camera range for every
 * volley and lets still camera fixes correct the pose. The Limelight is on the chassis, so the
 * robot faces the CELL {@code offsetDeg} off its forward, where it sees at least two of the CELL's
 * tags ({@code TeleOpConfig.squareFaceOffsetDeg}, to be measured).
 *
 * <p>Where the heading comes from, each loop, in order:
 * <ol>
 *   <li><b>Camera</b>: the CELL in view now. The robot locks on its tags, and stays on them while
 *       they stay in view.</li>
 *   <li><b>Odometry</b>: with a referenced pose, the CELL's field point. If the turn ends there
 *       ({@code doneDeg}) and the camera still sees none of its tags for {@code searchAfterS}, the
 *       pose is off: it searches.</li>
 *   <li><b>Search</b>: with no referenced pose, or after an odometry turn that found no tags,
 *       the robot sweeps {@code spanDeg} either side of the heading where the search began until
 *       a tag shows; with no heading at all it creeps left (a full turn finds the HIVE).</li>
 * </ol>
 * Once searching, a press keeps searching until the camera sees the CELL: the odometry is what
 * just failed.
 */
final class HiveFace {

    /** Where this loop's heading target came from. */
    enum Source { NONE, CAMERA, ODOMETRY, SEARCH }

    private boolean searching;
    private double searchCentreDeg = Double.NaN;
    private double searchDir = 1.0;
    /** When the odometry turn ended without the camera on the CELL, seconds; NaN while turning. */
    private double odometryDoneS = Double.NaN;
    private Source source = Source.NONE;
    private double errorDeg = Double.NaN;

    /**
     * One loop.
     *
     * @param held               Square held (and nothing else driving the robot)
     * @param cameraBearingDeg   the CELL's bearing from the robot's forward now, degrees, + left, from
     *                           a fresh camera frame; NaN when the camera does not see it
     * @param odometryBearingDeg the same from a referenced pose and the CELL's field point; NaN without
     * @param headingDeg         the robot's heading, degrees, referenced or not; NaN without a Pinpoint
     * @param nowS               a clock, seconds
     * @param offsetDeg          where the CELL should sit when facing, degrees from forward, + left
     * @param doneDeg            a turn within this is done, degrees
     * @param searchAfterS       an odometry turn done this long with no tags starts the search
     * @param spanDeg            the search sweeps this far either side of where it began, degrees
     * @return how far to turn, degrees, + left (counter-clockwise); NaN for no turn (not held)
     */
    double update(boolean held, double cameraBearingDeg, double odometryBearingDeg, double headingDeg,
                  double nowS, double offsetDeg, double doneDeg, double searchAfterS, double spanDeg) {
        if (!held) {
            reset();
            return errorDeg;
        }
        double offset = Double.isNaN(offsetDeg) ? 0.0 : offsetDeg;
        double done = Double.isNaN(doneDeg) || doneDeg < 0.0 ? 0.0 : doneDeg;
        if (!Double.isNaN(cameraBearingDeg)) {
            searching = false;
            searchCentreDeg = Double.NaN;
            odometryDoneS = Double.NaN;
            source = Source.CAMERA;
            errorDeg = wrap180(cameraBearingDeg - offset);
            return errorDeg;
        }
        if (!searching && !Double.isNaN(odometryBearingDeg)) {
            errorDeg = wrap180(odometryBearingDeg - offset);
            source = Source.ODOMETRY;
            if (Math.abs(errorDeg) > done) {
                odometryDoneS = Double.NaN;
                return errorDeg;
            }
            if (Double.isNaN(odometryDoneS)) odometryDoneS = nowS;
            if (nowS - odometryDoneS < (searchAfterS > 0.0 ? searchAfterS : 0.0)) return errorDeg;
        }
        if (!searching) {
            searching = true;
            searchCentreDeg = headingDeg;
            searchDir = 1.0;
        }
        source = Source.SEARCH;
        double span = Double.isNaN(spanDeg) || spanDeg < 0.0 ? 0.0 : Math.min(spanDeg, 180.0);
        if (Double.isNaN(headingDeg) || Double.isNaN(searchCentreDeg)) {
            // No heading to sweep about: creep left until a tag shows.
            searchCentreDeg = headingDeg;
            errorDeg = 90.0;
            return errorDeg;
        }
        errorDeg = wrap180(searchCentreDeg + searchDir * span - headingDeg);
        if (Math.abs(errorDeg) <= done) {
            searchDir = -searchDir;
            errorDeg = wrap180(searchCentreDeg + searchDir * span - headingDeg);
        }
        return errorDeg;
    }

    private void reset() {
        searching = false;
        searchCentreDeg = Double.NaN;
        searchDir = 1.0;
        odometryDoneS = Double.NaN;
        source = Source.NONE;
        errorDeg = Double.NaN;
    }

    /**
     * Whether a Square press feeds this loop: the turret aims (AIM, not locked forward), the camera
     * has a fresh range to the CELL from two or more of its tags, the turret is on the CELL, and the
     * launcher is at speed. The OpMode's other gates (the firing arc, wrong NECTAR, the match's end)
     * still hold on top.
     */
    static boolean mayFeed(boolean turretAims, boolean cameraRange, boolean turretOnTarget, boolean atSpeed) {
        return turretAims && cameraRange && turretOnTarget && atSpeed;
    }

    Source source() {
        return source;
    }

    /** This loop's turn, degrees, + left; NaN when not held. */
    double errorDeg() {
        return errorDeg;
    }

    /** The press is sweeping for tags. */
    boolean searching() {
        return source == Source.SEARCH;
    }

    static double wrap180(double deg) {
        double d = deg % 360.0;
        if (d > 180.0) d -= 360.0;
        if (d <= -180.0) d += 360.0;
        return d;
    }
}
