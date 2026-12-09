package org.firstinspires.ftc.teamcode.util;

/**
 * The robot's heading over the last second or so, so a camera frame taken a few loops ago can be
 * read against the heading the robot had when it was taken, not the one it has now. Fixed-size
 * arrays, filled once per loop: nothing is allocated after construction.
 */
public final class HeadingHistory {

    private final long[] timeNs;
    private final double[] headingDeg;
    private int next;
    private int size;

    /** Keeps the last {@code capacity} samples (64 is about 1.5 s at the TeleOp's loop). */
    public HeadingHistory(int capacity) {
        timeNs = new long[Math.max(2, capacity)];
        headingDeg = new double[timeNs.length];
    }

    /** Forgets every sample. */
    public void clear() {
        next = 0;
        size = 0;
    }

    /** This loop's heading, degrees, at {@code nowNs} (System.nanoTime). A NaN heading clears the history. */
    public void record(long nowNs, double deg) {
        if (Double.isNaN(deg)) {
            clear();
            return;
        }
        timeNs[next] = nowNs;
        headingDeg[next] = deg;
        next = (next + 1) % timeNs.length;
        if (size < timeNs.length) size++;
    }

    /**
     * The heading at {@code atNs}, degrees, interpolated between the samples either side of it
     * (across ±180°); the oldest sample for a time before them all, the newest for one after. NaN
     * with no samples.
     */
    public double at(long atNs) {
        if (size == 0) return Double.NaN;
        int newest = (next - 1 + timeNs.length) % timeNs.length;
        if (atNs >= timeNs[newest]) return headingDeg[newest];
        for (int k = 1; k < size; k++) {
            int older = (newest - k + timeNs.length) % timeNs.length;
            int newer = (older + 1) % timeNs.length;
            if (atNs >= timeNs[older]) {
                long span = timeNs[newer] - timeNs[older];
                double f = span <= 0 ? 1.0 : (atNs - timeNs[older]) / (double) span;
                double d = wrap180(headingDeg[newer] - headingDeg[older]);
                return wrap180(headingDeg[older] + f * d);
            }
        }
        return headingDeg[(newest - size + 1 + timeNs.length) % timeNs.length];
    }

    private static double wrap180(double deg) {
        double d = deg % 360.0;
        if (d > 180.0) d -= 360.0;
        if (d <= -180.0) d += 360.0;
        return d;
    }
}
