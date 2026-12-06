package org.firstinspires.ftc.teamcode.opmodes;

import org.firstinspires.ftc.teamcode.controls.Display;

import java.util.Locale;

/**
 * The last volley's shots for the TeleOp's Shot page (mentor, 6 Dec 2026: "the 4 shots when I do a
 * volley, the range, LL, RL and F for each shot, in big letters"), so a person tuning the launch speed
 * and the feed reads each ball's numbers off the Driver Station instead of the log. A shot more than
 * {@link #NEW_VOLLEY_GAP_S} after the one before starts a new volley. Each shot keeps the range, each
 * launcher wheel's speed as the ball met it (the last loop before the dip) and the feeder's speed as it
 * was counted, ticks per second. Holds {@link #MAX_SHOTS}; past that the earliest drop off. Arrays
 * made once, nothing allocated per shot.
 */
public final class VolleyShots {

    /** A shot this long after the last one starts a new volley, seconds: shots in a volley are 0.2 to 0.7 s apart. */
    public static final double NEW_VOLLEY_GAP_S = 1.5;
    /** Rows the Shot page shows: four balls a volley, the fifth's row replacing the first's. */
    public static final int MAX_SHOTS = 4;

    private final double[] rangeIn = new double[MAX_SHOTS];
    private final double[] leftTps = new double[MAX_SHOTS];
    private final double[] rightTps = new double[MAX_SHOTS];
    private final double[] feederTps = new double[MAX_SHOTS];
    /** Shots in this volley, the dropped ones included. */
    private int count;
    private double lastShotS = Double.NaN;

    /** One counted shot at {@code nowS} (any clock, seconds). */
    public void shot(double nowS, double range, double left, double right, double feeder) {
        if (Double.isNaN(lastShotS) || nowS - lastShotS > NEW_VOLLEY_GAP_S) count = 0;
        lastShotS = nowS;
        int slot = count % MAX_SHOTS;
        rangeIn[slot] = range;
        leftTps[slot] = left;
        rightTps[slot] = right;
        feederTps[slot] = feeder;
        count++;
    }

    /** Shots in the volley, a fifth ball included. */
    public int count() {
        return count;
    }

    /** Seconds since the last shot at {@code nowS}; NaN before the first. */
    public double agoS(double nowS) {
        return nowS - lastShotS;
    }

    /** Rows held: up to {@link #MAX_SHOTS}. */
    public int rows() {
        return Math.min(count, MAX_SHOTS);
    }

    /** Row {@code i} (0 is the earliest held), "1: 52 L1730 R1725 F2560", medium (about 25 characters fit a medium row); shot numbers from the volley's start. */
    public String row(int i) {
        int first = count - rows();
        int slot = (first + i) % MAX_SHOTS;
        return Display.medium(row(first + i + 1, rangeIn[slot], leftTps[slot], rightTps[slot], feederTps[slot]));
    }

    /** "1: 52 L1730 R1725 F2560": the shot number, range in inches, each wheel and the feeder in ticks/s. Pure. */
    static String row(int shot, double range, double left, double right, double feeder) {
        return shot + ": " + num(range) + " L" + num(left) + " R" + num(right) + " F" + num(feeder);
    }

    /** "VOLLEY · 4 shots · 3 s ago · range L R F" (or "1 shot"): the heading names the rows' columns. Pure. */
    static String heading(int shots, double agoS) {
        return String.format(Locale.US, "VOLLEY · %d %s · %.0f s ago · range L R F", shots, shots == 1 ? "shot" : "shots",
                Math.max(0.0, agoS));
    }

    private static String num(double value) {
        return Double.isNaN(value) ? "--" : String.format(Locale.US, "%.0f", Math.abs(value));
    }
}
