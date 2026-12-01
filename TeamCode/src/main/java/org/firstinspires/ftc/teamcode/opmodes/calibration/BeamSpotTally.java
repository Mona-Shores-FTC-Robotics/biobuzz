package org.firstinspires.ftc.teamcode.opmodes.calibration;

/**
 * What {@link BeamSpotBench} measures at one candidate spot for a beam: for each number of balls the
 * person says are in the lane (0 to 4), the share of the time the beam was broken; every break, its
 * shortest and longest; flickers (breaks too short to be a ball); and breaks with the lane empty
 * (something other than a ball crossing it: a wheel, the stick, a wire).
 *
 * <p>Pure: no SDK, no allocation per step, so a test can drive it.
 */
public final class BeamSpotTally {

    /** The lane holds four. */
    public static final int MAX_IN = 4;

    private final long[] brokenMs = new long[MAX_IN + 1];
    private final long[] totalMs = new long[MAX_IN + 1];
    private boolean hasLast;
    private boolean broken;
    private long lastMs;
    private long brokenSinceMs;
    private int breaks;
    private int flickers;
    private int emptyBreaks;
    private long shortestMs = -1;
    private long longestMs = -1;
    private long lastBreakMs = -1;
    private boolean breakEndedThisStep;

    /** Back to nothing measured: a new spot. */
    public void reset() {
        for (int n = 0; n <= MAX_IN; n++) {
            brokenMs[n] = 0;
            totalMs[n] = 0;
        }
        hasLast = false;
        breaks = 0;
        flickers = 0;
        emptyBreaks = 0;
        shortestMs = -1;
        longestMs = -1;
        lastBreakMs = -1;
        breakEndedThisStep = false;
    }

    /**
     * One reading.
     *
     * @param nowMs      a monotonic clock, ms
     * @param brokenNow  the beam is broken in this reading
     * @param truth      balls in the lane, as the person says (clamped to 0..4)
     * @param flickerMs  a break shorter than this is a flicker, not a ball
     */
    public void step(long nowMs, boolean brokenNow, int truth, long flickerMs) {
        int n = Math.max(0, Math.min(MAX_IN, truth));
        breakEndedThisStep = false;
        if (hasLast) {
            long dt = Math.max(0, nowMs - lastMs);
            totalMs[n] += dt;
            if (broken) brokenMs[n] += dt;
        }
        if (brokenNow && !(hasLast && broken)) {
            brokenSinceMs = nowMs;
            if (hasLast) {
                breaks++;
                if (n == 0) emptyBreaks++;
            }
        } else if (!brokenNow && hasLast && broken) {
            long length = nowMs - brokenSinceMs;
            lastBreakMs = length;
            breakEndedThisStep = true;
            if (length < flickerMs) flickers++;
            if (shortestMs < 0 || length < shortestMs) shortestMs = length;
            if (length > longestMs) longestMs = length;
        }
        broken = brokenNow;
        lastMs = nowMs;
        hasLast = true;
    }

    /** Share of the time at {@code n} in that the beam was broken, 0 to 1; NaN before any time at {@code n}. */
    public double brokenShare(int n) {
        return totalMs[n] == 0 ? Double.NaN : (double) brokenMs[n] / totalMs[n];
    }

    /** Seconds spent at {@code n} in. */
    public double secondsAt(int n) {
        return totalMs[n] / 1000.0;
    }

    /** Breaks that began since the reset (the beam was clear, then broken). */
    public int breaks() {
        return breaks;
    }

    /** Breaks shorter than the flicker length: noise, not a ball. */
    public int flickers() {
        return flickers;
    }

    /** Breaks that began with the lane empty (0 in): something other than a ball. */
    public int emptyBreaks() {
        return emptyBreaks;
    }

    /** The shortest and longest finished break, ms; -1 before the first. */
    public long shortestMs() {
        return shortestMs;
    }

    public long longestMs() {
        return longestMs;
    }

    /** The last finished break's length, ms; -1 before the first. */
    public long lastBreakMs() {
        return lastBreakMs;
    }

    /** The last step ended a break. */
    public boolean breakEndedThisStep() {
        return breakEndedThisStep;
    }

    /** The beam is broken, as of the last reading. */
    public boolean broken() {
        return broken;
    }

    /** How long the beam has been broken, ms; 0 while clear. */
    public long brokenForMs() {
        return hasLast && broken ? lastMs - brokenSinceMs : 0;
    }
}
