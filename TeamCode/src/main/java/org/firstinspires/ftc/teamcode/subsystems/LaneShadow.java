package org.firstinspires.ftc.teamcode.subsystems;

/**
 * A second lane FULL and a 5th-piece guard, <b>log only</b> (mentor, 6 Dec 2026): nothing reads them to act. They run
 * beside today's FULL ({@link ColorSensorSubsystem#full()}) so practice and match logs can score them before any switch
 * lets them decide. The design is the lane FULL placement report of 6 Dec 2026: a false FULL costs far more than a missed
 * one, so FULL here needs two independent signals agreeing, steady, while the lane is being packed; and a 5th piece
 * (G407: a robot may not control more than 4) is watched apart from FULL, so a missed FULL cannot let one in unseen.
 *
 * <ul>
 *   <li><b>Full</b> rises once the gate beam (behind the feed gate: the lead piece is there) and the full-spot sensor
 *   (19429's full-spot colour sensor, over the 4th piece's place) have both seen a piece without a break for
 *   {@code steadyS}, while the prefeed has been running in for {@code prefeedRunS}. It holds until the feed gate opens,
 *   an eject runs, or the lane reads empty.</li>
 *   <li><b>Fifth</b> is the gate beam, the full spot and the fifth spot (the intake's front beam, past where four
 *   POLLEN end) all seeing a piece without a break for {@code fifthSteadyS}. When it rises the guard <i>would</i> run
 *   the intake out for {@code fifthOutS}; here it only counts and says so.</li>
 * </ul>
 *
 * <p>Beams and sensors are read as presence only, never counted (19429, 5 Dec 2026: the beams' edge counts were 2 to 3
 * times the shots). Pure: no hardware, no allocation; the caller passes this loop's readings.
 */
public final class LaneShadow {

    private long bothSinceMs = -1;
    private long prefeedSinceMs = -1;
    private long fifthSinceMs = -1;
    private boolean full;
    private boolean fifth;
    private boolean fullRose;
    private boolean fifthRose;
    private long wouldRunOutUntilMs = Long.MIN_VALUE;
    private long lastMs;
    private int fulls;
    private int fifths;

    /**
     * One loop.
     *
     * @param nowMs        the loop's clock, ms
     * @param gateBlocked  the gate beam (behind the feed gate) sees a piece
     * @param spotPresent  the full-spot sensor sees a piece
     * @param fifthBlocked the fifth spot (the intake's front beam) sees a piece
     * @param prefeedIn    the prefeed is running in (not stopped, not reversing)
     * @param released     the feed gate is open to feed, or an eject runs: what ends a FULL
     * @param laneEmpty    the lane reads empty (the gate beam clear long enough, nothing at the entrance)
     * @param steadyS      gate beam and full spot together, without a break, for FULL, s
     * @param prefeedRunS  the prefeed running in, without a break, for FULL, s
     * @param fifthSteadyS the three together, without a break, for a 5th, s
     * @param fifthOutS    how long the guard would run the intake out, s
     */
    public void step(long nowMs, boolean gateBlocked, boolean spotPresent, boolean fifthBlocked, boolean prefeedIn,
                     boolean released, boolean laneEmpty, double steadyS, double prefeedRunS, double fifthSteadyS,
                     double fifthOutS) {
        lastMs = nowMs;
        bothSinceMs = gateBlocked && spotPresent ? (bothSinceMs < 0 ? nowMs : bothSinceMs) : -1;
        prefeedSinceMs = prefeedIn ? (prefeedSinceMs < 0 ? nowMs : prefeedSinceMs) : -1;
        boolean all3 = gateBlocked && spotPresent && fifthBlocked;
        fifthSinceMs = all3 ? (fifthSinceMs < 0 ? nowMs : fifthSinceMs) : -1;

        boolean fullNow = heldFor(bothSinceMs, nowMs, steadyS) && heldFor(prefeedSinceMs, nowMs, prefeedRunS);
        boolean wasFull = full;
        if (released || laneEmpty) {
            full = false;
        } else {
            full = full || fullNow;
        }
        fullRose = full && !wasFull;
        if (fullRose) fulls++;

        boolean wasFifth = fifth;
        fifth = heldFor(fifthSinceMs, nowMs, fifthSteadyS);
        fifthRose = fifth && !wasFifth;
        if (fifthRose) {
            fifths++;
            wouldRunOutUntilMs = nowMs + Math.round(Math.max(0, fifthOutS) * 1000);
        }
    }

    /** True once {@code sinceMs} (-1: not now) is at least {@code s} seconds before {@code nowMs}; NaN or negative: never. */
    static boolean heldFor(long sinceMs, long nowMs, double s) {
        if (sinceMs < 0 || !(s >= 0)) return false;
        return nowMs - sinceMs >= s * 1000.0;
    }

    /** The shadow FULL, as of the last step. */
    public boolean full() {
        return full;
    }

    /** The shadow FULL rose this step. */
    public boolean fullRose() {
        return fullRose;
    }

    /** Three spots have held a piece long enough to call a 5th, as of the last step. */
    public boolean fifth() {
        return fifth;
    }

    /** A 5th was called this step: the guard would start running the intake out now. */
    public boolean fifthRose() {
        return fifthRose;
    }

    /** The guard would be running the intake out now (for {@code fifthOutS} after a 5th). */
    public boolean wouldRunOut() {
        return lastMs < wouldRunOutUntilMs;
    }

    /** Shadow FULLs since this object was made. */
    public int fulls() {
        return fulls;
    }

    /** 5ths called since this object was made. */
    public int fifths() {
        return fifths;
    }
}
