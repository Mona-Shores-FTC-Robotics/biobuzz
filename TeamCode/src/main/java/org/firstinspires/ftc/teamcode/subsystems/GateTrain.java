package org.firstinspires.ftc.teamcode.subsystems;

/**
 * Measures, for each feed, how much of the lane's train of balls passed the gate beam behind the gate
 * ({@link BeamBreakSubsystem#throatBehindGate}): the time the beam was blocked while the gate was open, and how far the
 * feeder's surface turned meanwhile. The balls wait there touching, so the beam's pulses do not count them (20245,
 * 8-9 Dec 2026: 2 to 7 pulses for four balls, the gaps between balls one loop long or less), but the train's length
 * does: four preloads were 0.78 to 1.24 s blocked and 29 to 47 in of feeder travel, most near 35 in, and the super FLOWER
 * pick's eight 70 in (mentor, 9 Dec 2026: try the time blocked). A dropout shorter than {@link #MERGE_MS} is a gap
 * between two balls or a flicker, and counts as blocked. A feed runs from the gate opening to its shutting.
 * Log only: nothing acts on it until filmed volleys say how far to trust it. Pure: no hardware, no allocation.
 */
public final class GateTrain {

    /** A clear stretch shorter than this, ms, is inside the train: a gap between touching balls, or a flicker. */
    public static final long MERGE_MS = 120;

    /**
     * Feeder travel per ball while the beam is blocked, inches: 20245's seven Auto volleys of known load, 8-9 Dec 2026
     * (about 35 in for four, 70 in for eight). <b>Not checked against video</b>, and 19429's is not measured.
     */
    public static final double IN_PER_BALL = 8.8;

    private boolean wasOpen;
    private long lastMs = -1;
    private double blockedS;
    private double travelIn;
    private int pulses;
    private boolean inPulse;
    /** The clear stretch since the beam last cleared, not yet known to be a dropout: its length and feeder travel. */
    private long clearMs;
    private double clearIn;
    private boolean pendingClear;

    /**
     * One loop.
     *
     * @param nowMs            a clock, ms
     * @param gateOpen         the feed gate is open and feeding
     * @param blocked          the gate beam is blocked
     * @param feederInPerSec   the feeder's surface speed, inches/s (its size is used)
     * @return true in the loop a feed's numbers are ready: the gate has just shut
     */
    public boolean step(long nowMs, boolean gateOpen, boolean blocked, double feederInPerSec) {
        long dtMs = lastMs < 0 ? 0 : Math.max(0, nowMs - lastMs);
        lastMs = nowMs;
        boolean finished = false;
        if (gateOpen && !wasOpen) {
            blockedS = 0;
            travelIn = 0;
            pulses = 0;
            inPulse = false;
            pendingClear = false;
            clearMs = 0;
            clearIn = 0;
        }
        if (gateOpen && wasOpen) {
            double dIn = Math.abs(feederInPerSec) * dtMs / 1000.0;
            if (Double.isNaN(dIn)) dIn = 0;
            if (blocked) {
                if (pendingClear && clearMs < MERGE_MS) {
                    // The dropout was inside the train: its time and travel count.
                    blockedS += clearMs / 1000.0;
                    travelIn += clearIn;
                } else if (!inPulse || pendingClear) {
                    pulses++;
                }
                pendingClear = false;
                clearMs = 0;
                clearIn = 0;
                inPulse = true;
                blockedS += dtMs / 1000.0;
                travelIn += dIn;
            } else if (inPulse) {
                pendingClear = true;
                clearMs += dtMs;
                clearIn += dIn;
            }
        }
        if (!gateOpen && wasOpen) finished = true;
        wasOpen = gateOpen;
        return finished;
    }

    /** The finished feed's time with the beam blocked, dropouts under {@link #MERGE_MS} included, s. */
    public double blockedS() {
        return blockedS;
    }

    /** The finished feed's feeder travel while the beam was blocked, inches. */
    public double travelIn() {
        return travelIn;
    }

    /** The finished feed's trains: blocked stretches apart by {@link #MERGE_MS} or more (a late ball is its own). */
    public int trains() {
        return pulses;
    }

    /** The finished feed's balls by its travel, {@link #IN_PER_BALL} each: an estimate, with its fraction. */
    public double balls() {
        return travelIn / IN_PER_BALL;
    }
}
