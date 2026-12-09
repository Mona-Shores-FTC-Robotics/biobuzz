package org.firstinspires.ftc.teamcode.opmodes;

/**
 * When the TeleOp's automatic NECTAR boost comes off inside a feed: once the lane's last NECTAR has left, so the
 * POLLEN behind it go at the plain speed ({@code LauncherSubsystem.nectarBoostDropsAfterLast}; mentor, 9 Dec 2026:
 * "if we have PNPP can't we at least save the second two POLLEN").
 *
 * <p>It needs two things the robot has, and neither is the lane's order or the shot counter (20245, 8 Dec 2026:
 * the tracker's order was right in 16 of 55 volleys and the shot counter's count in 17, while the tracker knew a
 * volley held a NECTAR in 33 of 34):
 *
 * <ul>
 *   <li><b>how many</b> of our NECTAR the lane tracker holds as the feed starts;</li>
 *   <li>each NECTAR <b>leaving</b>: the wheels' average falling {@code deepDipTps} or more under their target
 *       ({@code LauncherSubsystem.nectarDipTicksPerSecond}; a NECTAR pulls them 146 to 260 under, a POLLEN 40 to
 *       110).</li>
 * </ul>
 *
 * <p>After as many deep dips as the tracker counted NECTAR, the boost is {@link #dropped()}. The launch speed then
 * falls by the boost while the wheels are still further down than that, so they only recover to it. Every way of
 * being wrong but one leaves the boost on, as before this class:
 *
 * <ul>
 *   <li>the tracker counts no NECTAR (the full spot alone saw it), or more than leave: never dropped;</li>
 *   <li>a piece comes in during the feed (it may be a NECTAR): not dropped, and a drop is undone;</li>
 *   <li>the tracker counts <b>fewer</b> than leave: dropped early, and the next NECTAR goes at the plain speed. Its
 *       own deep dip then puts the boost back for the rest of the feed, so that costs one NECTAR.</li>
 * </ul>
 *
 * <p>A deep dip is counted once: the next needs the wheels back within half of {@code deepDipTps} of the target and
 * {@link #REARM_MS} gone, so the same NECTAR's dip, measured against the lower target after a drop, is not a second.
 *
 * <p>Pure: no SDK, no allocation, so a test drives it.
 */
final class NectarBoostDrop {

    /** A deep dip is over, and the next may count, once the wheels are within this fraction of the deep-dip depth. */
    static final double REARM_FRACTION = 0.5;
    /** And at least this long after it, ms: balls leave no closer than about 140 ms apart. */
    static final long REARM_MS = 120;

    private boolean feeding;
    private int expected;
    private int deepDips;
    private boolean armed;
    private long lastDeepMs;
    private boolean dropped;
    private boolean back;
    private boolean pieceCameIn;
    private boolean justDropped;
    private boolean justBack;

    /**
     * One loop.
     *
     * @param nowMs        the loop's clock, ms
     * @param feeding      a feed whose automatic boost is on is running
     * @param ownNectar    our NECTAR in the lane tracker's slots; read only while not feeding
     * @param pieceArrived a piece came in past the entrance sensor ({@code LaneTracker.pieceArrived})
     * @param deficitTps   the wheels' average under the target in force, ticks per second
     * @param deepDipTps   a NECTAR's dip, ticks per second; NaN or not above 0: nothing is ever dropped
     */
    void step(long nowMs, boolean feeding, int ownNectar, boolean pieceArrived, double deficitTps, double deepDipTps) {
        justDropped = false;
        justBack = false;
        if (!feeding) {
            this.feeding = false;
            expected = Math.max(0, ownNectar);
            dropped = false;
            return;
        }
        boolean on = deepDipTps > 0.0 && !Double.isNaN(deficitTps);
        if (!this.feeding) {
            this.feeding = true;
            deepDips = 0;
            back = false;
            pieceCameIn = false;
            // Wheels not at speed as the feed starts (the at-speed give-up): no dip counts until they are.
            armed = on && deficitTps < REARM_FRACTION * deepDipTps;
            lastDeepMs = nowMs - REARM_MS;
        }
        if (pieceArrived && !pieceCameIn) {
            pieceCameIn = true;
            if (dropped) {
                dropped = false;
                justBack = true;
            }
        }
        if (!on) return;
        if (!armed) {
            if (deficitTps < REARM_FRACTION * deepDipTps && nowMs - lastDeepMs >= REARM_MS) armed = true;
            return;
        }
        if (deficitTps < deepDipTps) return;
        armed = false;
        lastDeepMs = nowMs;
        deepDips++;
        if (dropped) {
            dropped = false;
            back = true;
            justBack = true;
        } else if (!back && !pieceCameIn && expected > 0 && deepDips >= expected) {
            dropped = true;
            justDropped = true;
        }
    }

    /** The lane's last NECTAR has left in this feed: the automatic boost comes off until the feed ends. */
    boolean dropped() {
        return dropped;
    }

    /** True in the loop the boost was dropped, for one log line. */
    boolean justDropped() {
        return justDropped;
    }

    /** True in the loop a drop was undone (a deep dip after it, or a piece coming in), for one log line. */
    boolean justBack() {
        return justBack;
    }

    /** Whether the drop was undone by a piece coming in during the feed, not by a deep dip. */
    boolean pieceCameIn() {
        return pieceCameIn;
    }

    /** Deep dips counted in this feed. */
    int deepDips() {
        return deepDips;
    }

    /** Our NECTAR the tracker held as this feed started. */
    int expected() {
        return expected;
    }
}
