package org.firstinspires.ftc.teamcode.subsystems;

/**
 * Measures, for each volley, how long the last ball takes from clearing the gate beam (behind the gate,
 * {@link BeamBreakSubsystem#throatBehindGate}) to its wheel dip: the number {@link BeamBreakSubsystem#gateClearEmptyS}
 * must stay above, so an Auto never ends a feed with a ball still on its way (mentor, 8 Dec 2026: 20245's went to 1.2 s
 * after two 4-NECTAR volleys took 0.82 and 0.68 s; watch it, and shave it if the logs allow). A volley runs from the gate
 * opening until it has been shut {@link #AFTER_CLOSE_MS}, a gate opened again inside that window continuing it. Log only:
 * nothing acts on it. Pure: no hardware, no allocation.
 */
public final class GateClearToDip {

    /** How long after the gate shuts a ball already past it may still reach the wheels, ms. */
    public static final long AFTER_CLOSE_MS = 2000;

    private boolean active;
    private boolean wasOpen;
    private boolean wasBlocked;
    private long closedAtMs;
    private int shotsAtStart;
    private int lastShots;
    private long lastClearMs;
    private long lastDipMs;
    private boolean sawClear;
    private boolean sawDip;
    private int dips;
    private double gapS = Double.NaN;

    /**
     * One loop.
     *
     * @param nowMs     the loop's clock, ms
     * @param gateOpen  the feed gate is open
     * @param blocked   the gate beam is blocked now
     * @param shots     the launcher's dip count so far ({@code LauncherSubsystem.shots()})
     * @return true in the loop a volley's measurement is finished: read {@link #gapS()} and {@link #dips()}
     */
    public boolean step(long nowMs, boolean gateOpen, boolean blocked, int shots) {
        boolean finished = false;
        if (gateOpen && !wasOpen && !active) {
            active = true;
            shotsAtStart = shots;
            lastShots = shots;
            sawClear = false;
            sawDip = false;
            dips = 0;
        }
        if (active) {
            if (wasBlocked && !blocked) {
                lastClearMs = nowMs;
                sawClear = true;
            }
            if (shots > lastShots) {
                lastDipMs = nowMs;
                sawDip = true;
                dips = shots - shotsAtStart;
            }
            if (!gateOpen && wasOpen) closedAtMs = nowMs;
            if (!gateOpen && nowMs - closedAtMs >= AFTER_CLOSE_MS) {
                active = false;
                if (sawClear && sawDip) {
                    gapS = (lastDipMs - lastClearMs) / 1000.0;
                    finished = true;
                }
            }
        }
        lastShots = shots;
        wasOpen = gateOpen;
        wasBlocked = blocked;
        return finished;
    }

    /** The finished volley's last gate-beam clear to last wheel dip, s; negative if the last dip came before it. */
    public double gapS() {
        return gapS;
    }

    /** The finished volley's wheel dips. */
    public int dips() {
        return dips;
    }
}
