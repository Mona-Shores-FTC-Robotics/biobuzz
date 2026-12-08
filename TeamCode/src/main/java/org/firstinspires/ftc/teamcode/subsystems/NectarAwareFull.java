package org.firstinspires.ftc.teamcode.subsystems;

/**
 * Full by what the lane holds, for a robot whose intake back beam calls full ({@link ColorSensorSubsystem#nectarAwareFull};
 * mentor, 8 Dec 2026). A NECTAR (3.62 in) is longer than a POLLEN (2.80 in), so three pieces with NECTAR among them can
 * already reach the back beam: on 20245, 3 POLLEN never held it in the 5 Dec all-orders logs (0 of 19), 2 POLLEN + 1 NECTAR
 * did 7 of 13, 1 POLLEN + 2 NECTAR 12 of 14. So:
 * <ul>
 *   <li>No NECTAR in the lane (the tracker's slots): the back beam's full stands, as before.</li>
 *   <li>NECTAR in the lane: the back beam's full stands only with a sign of a 4th piece: the tracker counts 4; or the
 *       intake's front beam has seen 4 pieces come in since the lane was last let out (counting from what the tracker held
 *       then, so pieces streamed in during a feed are not lost); or, with 2 or more NECTAR, the front beam held
 *       {@link ColorSensorSubsystem#nectarFrontHoldS} (a 4-stack with 2 NECTAR reaches it: 23 of 25 on 20245, 5 to 7 Dec).</li>
 * </ul>
 * A NECTAR the tracker misses leaves the back beam's full as it was; a NECTAR it imagines asks for a 4th, which the front
 * beam's count still gives. Pure: no hardware, no allocation.
 */
public final class NectarAwareFull {

    private boolean wasReleased;
    private int base;
    private int frontPassesAtBase;
    private boolean started;
    /** Why the last step said what it said: 0 back beam clear, 1 no NECTAR, 2 tracker 4, 3 front count 4, 4 front held, 5 waiting. */
    private int why = 1;
    private int lastCount, lastSeen;

    /**
     * One loop.
     *
     * @param backFull     the back beam's own full (blocked its hold time)
     * @param nectar       NECTAR pieces in the tracker's slots
     * @param trackerCount pieces the tracker counts in the lane
     * @param frontPasses  the front beam's pieces so far (a running count)
     * @param frontHeldS   how long the front beam has been blocked now, s (0 when clear)
     * @param released     the lane is being let out now: the feed gate open, or an eject
     * @param frontHoldS   the front beam's hold for a 2-NECTAR stack's 4th, s; NaN or negative: never
     * @return whether the lane is full
     */
    public boolean step(boolean backFull, int nectar, int trackerCount, int frontPasses, double frontHeldS,
                        boolean released, double frontHoldS) {
        if (!started || (wasReleased && !released)) {
            base = Math.max(0, trackerCount);
            frontPassesAtBase = frontPasses;
            started = true;
        }
        if (released) {
            base = 0;
            frontPassesAtBase = frontPasses;
        }
        wasReleased = released;
        if (!backFull) {
            why = 0;
            return false;
        }
        if (nectar <= 0) {
            why = 1;
            return true;
        }
        int seen = base + Math.max(0, frontPasses - frontPassesAtBase);
        if (trackerCount >= 4) {
            why = 2;
            return true;
        }
        if (seen >= 4) {
            why = 3;
            return true;
        }
        if (nectar >= 2 && frontHoldS >= 0 && frontHeldS >= frontHoldS) {
            why = 4;
            return true;
        }
        why = 5;
        lastCount = trackerCount;
        lastSeen = seen;
        return false;
    }

    /** Why the last step said what it said, for the log (allocates: call it on a change, not every loop). */
    public String reason() {
        switch (why) {
            case 0: return "the back beam clear";
            case 1: return "no NECTAR: the back beam";
            case 2: return "NECTAR in: the tracker counts 4";
            case 3: return "NECTAR in: 4 pieces in by the front beam";
            case 4: return "2 NECTAR in: the front beam held";
            default: return String.format(java.util.Locale.US,
                    "NECTAR in, the back beam blocked: waiting for a 4th (%d counted, %d by the front beam)", lastCount, lastSeen);
        }
    }

    /** True while NECTAR is in, the back beam blocked, and no 4th seen: the back beam alone would have called full. */
    public boolean vetoing() {
        return why == 5;
    }
}
