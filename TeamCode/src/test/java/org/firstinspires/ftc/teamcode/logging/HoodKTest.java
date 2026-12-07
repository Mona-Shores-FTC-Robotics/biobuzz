package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.junit.Test;

import java.util.Locale;

/**
 * The simulator's hood K launcher ({@link FieldSim.HoodK}) against what the robots measured on K (7 Dec 2026): from
 * each of the five ranges the mentor shot, the speed the robot sends (master's table plus the +65 robot offset, and
 * for NECTAR the boost on top) is inside the simulator's window of speeds that score.
 *
 * <p>Opt-in, like every simulator test but the smoke test: {@code BIOBUZZ_SIM_CHECKS=1}. {@code BIOBUZZ_SIM_HOODK_FIT=1}
 * refits the pitches and speeds and prints them.
 */
public class HoodKTest {

    /** The five ranges measured on K, in from the turret axis to the CELL. */
    static final double[] RANGES = {35, 40, 46, 53, 60};
    /** What the robot sends for POLLEN from {@code rangeIn}: master's table plus its robot offset (+65 on K). */
    static double sentPollen(double rangeIn) {
        return LaunchSpeedTable.launchSpeed(rangeIn, LauncherSubsystem.targetTicksPerSecond);
    }

    static double sent(FieldSim.Kind kind, double rangeIn) {
        return sentPollen(rangeIn) + (kind == FieldSim.Kind.POLLEN ? 0 : LauncherSubsystem.nectarBoost(rangeIn));
    }

    /** Each measured range's sent speed is inside the simulated window, at least {@code MARGIN} ticks/s from either edge. */
    static final double MARGIN = 50;

    @Test
    public void theSpeedsTheRobotsSendOnKScore() {
        assumeTrue("set BIOBUZZ_SIM_CHECKS=1 to run the simulator's launcher checks", "1".equals(System.getenv("BIOBUZZ_SIM_CHECKS")));
        for (FieldSim.Kind kind : new FieldSim.Kind[] {FieldSim.Kind.POLLEN, FieldSim.Kind.RED_NECTAR}) {
            for (double range : RANGES) {
                double[] w = FieldSim.HoodK.window(kind, range, FieldSim.HoodK.pitchDeg(kind));
                assertNotNull(kind + " has no window at " + range + " in", w);
                double c = FieldSim.HoodK.inPerTick(kind), lo = w[0] / c, hi = w[1] / c, t = sent(kind, range);
                System.out.println(String.format(Locale.ROOT, "HoodKTest %s %.0f in: sends %.0f, scores %.0f to %.0f",
                        kind, range, t, lo, hi));
                assertTrue(kind + " at " + range + " in sends " + t + ", the window " + lo + " to " + hi,
                        t >= lo + MARGIN && t <= hi - MARGIN);
            }
        }
    }

    @Test
    public void fit() {
        assumeTrue("BIOBUZZ_SIM_HOODK_FIT=1 refits hood K", "1".equals(System.getenv("BIOBUZZ_SIM_HOODK_FIT")));
        for (FieldSim.Kind kind : new FieldSim.Kind[] {FieldSim.Kind.POLLEN, FieldSim.Kind.RED_NECTAR}) {
            double bestErr = Double.POSITIVE_INFINITY, bestPitch = Double.NaN, bestC = Double.NaN;
            for (double pitch = 60; pitch <= 74; pitch += 0.5) {
                double[] mids = new double[RANGES.length], widths = new double[RANGES.length];
                double sum = 0, sumSq = 0;
                boolean ok = true;
                for (int i = 0; i < RANGES.length && ok; i++) {
                    double[] w = FieldSim.HoodK.window(kind, RANGES[i], pitch);
                    if (w == null) { ok = false; break; }
                    mids[i] = (w[0] + w[1]) / 2;
                    widths[i] = w[1] - w[0];
                    double t = sent(kind, RANGES[i]);
                    sum += mids[i] * t;
                    sumSq += t * t;
                }
                if (!ok) { System.out.println(String.format(Locale.ROOT, "HoodK %s pitch %.0f: a range with no window", kind, pitch)); continue; }
                double c = sum / sumSq, err = 0;
                StringBuilder row = new StringBuilder();
                for (int i = 0; i < RANGES.length; i++) {
                    double need = mids[i] / c, t = sent(kind, RANGES[i]);
                    err += (need - t) * (need - t);
                    row.append(String.format(Locale.ROOT, " %.0fin:%.0f/%.0f(w%.0f)", RANGES[i], need, t, widths[i] / c));
                }
                err = Math.sqrt(err / RANGES.length);
                System.out.println(String.format(Locale.ROOT, "HoodK %s pitch %.1f c %.5f rms %.1f%s", kind, pitch, c, err, row));
                if (err < bestErr) { bestErr = err; bestPitch = pitch; bestC = c; }
            }
            System.out.println(String.format(Locale.ROOT, "HoodK BEST %s pitch %.1f in/s per tick %.5f rms %.1f ticks/s",
                    kind, bestPitch, bestC, bestErr));
        }
    }
}
