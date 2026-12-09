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
 *
 * <p><b>Steady on the CELL</b> (mentor, 9 Dec 2026: "it has to be rock solid for the shot"; the robot
 * wiggled after Square was held). The camera never steers the turn directly. Its frames arrive late
 * and are reused for several loops (up to {@code TurretAimer.SIGHTING_FRESH_MS}): 7 Dec 2026, 19429,
 * the same -15.2° came back four loops running while the robot turned, so a turn steered by it
 * overshot and came back. Instead each frame sets a field heading to face, read against the
 * heading the robot had when the frame was taken ({@code cameraHeadingDeg}); the turn then closes
 * on the Pinpoint's heading, which is current every loop. A new frame moves that heading only when
 * it disagrees by more than {@code reaimDeg}, so a degree of camera noise does not move it. A frame
 * lost after the camera has set it keeps the robot on it, rather than switching to the odometry's
 * bearing, which can be a few degrees off. And once inside {@code doneDeg} the robot is settled: it
 * asks for no turn until it is off by more than {@code holdDeg}. The turret takes up what is left.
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
    /** The field heading to face, set from the camera, degrees; NaN until a frame sets it this press. */
    private double targetDeg = Double.NaN;
    /** Within {@code doneDeg} and not yet off by more than {@code holdDeg}: no turn. */
    private boolean settled;

    /**
     * One loop.
     *
     * @param held               Square held (and nothing else driving the robot)
     * @param cameraBearingDeg   the CELL's bearing from the robot's forward, degrees, + left, in a
     *                           fresh camera frame; NaN when the camera does not see it
     * @param cameraHeadingDeg   the robot's heading when that frame was taken, degrees; NaN uses
     *                           {@code headingDeg}
     * @param odometryBearingDeg the same from a referenced pose and the CELL's field point; NaN without
     * @param headingDeg         the robot's heading, degrees, referenced or not; NaN without a Pinpoint
     * @param nowS               a clock, seconds
     * @param offsetDeg          where the CELL should sit when facing, degrees from forward, + left
     * @param doneDeg            a turn within this is done, degrees: the robot is settled
     * @param holdDeg            settled, it turns again only once off by more than this, degrees
     * @param reaimDeg           a new frame moves the heading to face only when it disagrees by more, degrees
     * @param searchAfterS       an odometry turn done this long with no tags starts the search
     * @param spanDeg            the search sweeps this far either side of where it began, degrees
     * @return how far to turn, degrees, + left (counter-clockwise): 0 while settled; NaN for no turn
     *         (not held). {@link #errorDeg()} is the error itself, settled or not.
     */
    double update(boolean held, double cameraBearingDeg, double cameraHeadingDeg, double odometryBearingDeg,
                  double headingDeg, double nowS, double offsetDeg, double doneDeg, double holdDeg,
                  double reaimDeg, double searchAfterS, double spanDeg) {
        if (!held) {
            reset();
            return errorDeg;
        }
        double offset = Double.isNaN(offsetDeg) ? 0.0 : offsetDeg;
        double done = Double.isNaN(doneDeg) || doneDeg < 0.0 ? 0.0 : doneDeg;
        double hold = Double.isNaN(holdDeg) ? done : Math.max(done, holdDeg);
        double reaim = Double.isNaN(reaimDeg) || reaimDeg < 0.0 ? 0.0 : reaimDeg;
        if (!Double.isNaN(cameraBearingDeg)) {
            searching = false;
            searchCentreDeg = Double.NaN;
            odometryDoneS = Double.NaN;
            source = Source.CAMERA;
            double frameHeading = Double.isNaN(cameraHeadingDeg) ? headingDeg : cameraHeadingDeg;
            if (Double.isNaN(headingDeg) || Double.isNaN(frameHeading)) {
                // No Pinpoint: steer on the camera's bearing itself, as before.
                targetDeg = Double.NaN;
                errorDeg = wrap180(cameraBearingDeg - offset);
                return settle(done, hold);
            }
            double want = wrap180(frameHeading + cameraBearingDeg - offset);
            if (Double.isNaN(targetDeg) || Math.abs(wrap180(want - targetDeg)) > reaim) targetDeg = want;
            errorDeg = wrap180(targetDeg - headingDeg);
            return settle(done, hold);
        }
        if (source == Source.CAMERA && !Double.isNaN(targetDeg) && !Double.isNaN(headingDeg)) {
            // The camera set the heading this press and has dropped a frame or lost the tags: stay on it.
            errorDeg = wrap180(targetDeg - headingDeg);
            return settle(done, hold);
        }
        if (!searching && !Double.isNaN(odometryBearingDeg)) {
            errorDeg = wrap180(odometryBearingDeg - offset);
            source = Source.ODOMETRY;
            if (Math.abs(errorDeg) > done) {
                odometryDoneS = Double.NaN;
                return settle(done, hold);
            }
            if (Double.isNaN(odometryDoneS)) odometryDoneS = nowS;
            if (nowS - odometryDoneS < (searchAfterS > 0.0 ? searchAfterS : 0.0)) return settle(done, hold);
        }
        settled = false;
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

    /** The turn for {@link #errorDeg}: none once inside {@code done}, until it is off by more than {@code hold}. */
    private double settle(double done, double hold) {
        double off = Math.abs(errorDeg);
        if (off <= done) settled = true;
        else if (off > hold) settled = false;
        return settled ? 0.0 : errorDeg;
    }

    private void reset() {
        targetDeg = Double.NaN;
        settled = false;
        searching = false;
        searchCentreDeg = Double.NaN;
        searchDir = 1.0;
        odometryDoneS = Double.NaN;
        source = Source.NONE;
        errorDeg = Double.NaN;
    }

    /**
     * Whether a Square press feeds this loop: the turret aims (AIM, not locked forward), the camera
     * has a fresh range to the CELL from two or more of its tags, the turret is on the CELL, the
     * launcher is at speed, and the robot is steady (settled on the CELL and barely turning). The OpMode's other gates (the firing arc, wrong NECTAR, the match's end)
     * still hold on top.
     */
    static boolean mayFeed(boolean turretAims, boolean cameraRange, boolean turretOnTarget, boolean atSpeed,
                           boolean steady) {
        return turretAims && cameraRange && turretOnTarget && atSpeed && steady;
    }

    /** Settled on the CELL: inside {@code doneDeg}, and not since off by more than {@code holdDeg}. */
    boolean settled() {
        return settled;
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
