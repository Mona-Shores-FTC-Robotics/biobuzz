package org.firstinspires.ftc.teamcode.subsystems;

/**
 * The turret's mark from its recent home-switch passes, as a sliding average (mentor, 29 Nov 2026).
 * One pass is a little off one way when the turret turns counter-clockwise and the other way when it
 * turns clockwise (the switch's hysteresis, and an edge placed behind a moving turret), so the mark is
 * the average of the two directions' averages, each over its last {@link #KEEP} passes, and a run of
 * passes one way does not pull it off. Pure: {@code TurretSubsystem} decides what to add and when to
 * start over (a slip).
 *
 * <p>A zero worth keeping (an Autonomous's INIT sweep, which already averaged a slow pass each way)
 * {@link #seed seeds} both directions, so single passes refine it and never replace it. A zero that
 * was only assumed (PLAY, or an INIT without a sweep) leaves it empty, so the first pass is the mark.
 */
public final class TurretMarkAverage {

    /** Passes kept each way. */
    public static final int KEEP = 5;

    private final double[] ccw = new double[KEEP];
    private final double[] cw = new double[KEEP];
    private int ccwCount;
    private int cwCount;
    private int ccwNext;
    private int cwNext;

    /** Nothing known: the next pass is the mark. */
    public void reset() {
        ccwCount = 0;
        cwCount = 0;
        ccwNext = 0;
        cwNext = 0;
    }

    /** Start over from a mark found both ways (the sweep's): one entry each way. */
    public void seed(double markCounts) {
        reset();
        add(1, markCounts);
        add(-1, markCounts);
    }

    /**
     * One pass's mark, hub counts, unwound to near the current zero.
     *
     * @param direction +1 counter-clockwise, -1 clockwise
     */
    public void add(int direction, double markCounts) {
        if (Double.isNaN(markCounts)) return;
        if (direction > 0) {
            ccw[ccwNext] = markCounts;
            ccwNext = (ccwNext + 1) % KEEP;
            ccwCount = Math.min(KEEP, ccwCount + 1);
        } else {
            cw[cwNext] = markCounts;
            cwNext = (cwNext + 1) % KEEP;
            cwCount = Math.min(KEEP, cwCount + 1);
        }
    }

    /** Whether no pass or seed is held. */
    public boolean isEmpty() {
        return ccwCount == 0 && cwCount == 0;
    }

    /** Passes held: counter-clockwise, then clockwise. */
    public int ccwCount() {
        return ccwCount;
    }

    public int cwCount() {
        return cwCount;
    }

    /** The mark, hub counts: the two directions' averages averaged, or the one there is; NaN when empty. */
    public double markCounts() {
        double a = mean(ccw, ccwCount), b = mean(cw, cwCount);
        if (Double.isNaN(a)) return b;
        if (Double.isNaN(b)) return a;
        return (a + b) / 2.0;
    }

    private static double mean(double[] values, int n) {
        if (n == 0) return Double.NaN;
        double sum = 0.0;
        for (int i = 0; i < n; i++) sum += values[i];
        return sum / n;
    }
}
