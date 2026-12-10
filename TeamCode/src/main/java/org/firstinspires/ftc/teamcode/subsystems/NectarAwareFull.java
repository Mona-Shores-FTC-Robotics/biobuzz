package org.firstinspires.ftc.teamcode.subsystems;

/**
 * Full by what the lane holds, for a robot whose intake back beam calls full ({@link ColorSensorSubsystem#nectarAwareFull};
 * mentor, 8 Dec 2026). A NECTAR (3.62 in) is longer than a POLLEN (2.80 in), so three pieces with NECTAR among them can
 * already reach the back beam: on 20245, 3 POLLEN never held it in the 5 Dec all-orders logs (0 of 19), 2 POLLEN + 1 NECTAR
 * did 7 of 13, 1 POLLEN + 2 NECTAR 12 of 14. So:
 * <ul>
 *   <li>No NECTAR in the lane (the tracker's slots): the back beam's full stands, as before.</li>
 *   <li>NECTAR in the lane: the back beam's full stands only with a sign of a 4th piece: the tracker counts 4; or, with 2 or
 *       more NECTAR, the intake's front beam held {@link ColorSensorSubsystem#nectarFrontHoldS} (a 4-stack with 2 NECTAR
 *       reaches it: 20 of 21 on 20245, 5 to 7 Dec); or, with exactly 1 NECTAR, the full spot sensor (a colour sensor past the
 *       back beam toward the intake) held on a ball {@link ColorSensorSubsystem#nectarFullSpotHoldS}: on 20245's 7 Dec bench it
 *       saw the 4th in every load of four and nothing with 3 pieces and 1 NECTAR in any order (PPN, PNP, NPP; it does see a
 *       ball with 1 POLLEN + 2 NECTAR, so it is no witness there). It also caught a 4th the tracker missed.</li>
 *       Never with that NECTAR the only piece the tracker counts: the ball the full spot sees is then the NECTAR itself
 *       (20245's R-Solo-Scoop, 9 Dec 2026 7:06 p.m.: one NECTAR alone called full 0.5 s after it came in, the intake
 *       stopped with it at the back beam, and its shot reached the wheels after the feed had ended).</li>
 * </ul>
 * The front beam's own count of pieces in is not used: replayed over 20245's 5 to 7 Dec loads it counted too many (a ball
 * rocking in the beam), and left 36 of 64 NECTAR false fulls; the tracker's count left 2. With 1 NECTAR neither the front
 * beam nor the entrance sensor resting on a piece tells 3 from 4 (a piece at rest 35 of 67 loads of 3, 31 of 81 of 4).
 * A NECTAR the tracker misses leaves the back beam's full as it was; a NECTAR it imagines asks for a 4th, which the
 * tracker's count still gives. Pure: no hardware, no allocation.
 */
public final class NectarAwareFull {

    /** Why the last step said what it said: 0 back beam clear, 1 no NECTAR, 2 tracker 4, 4 front held, 5 waiting, 6 full spot. */
    private int why = 1;
    private int lastCount;

    /**
     * One loop.
     *
     * @param backFull     the back beam's own full (blocked its hold time)
     * @param nectar       NECTAR pieces in the tracker's slots
     * @param trackerCount pieces the tracker counts in the lane
     * @param frontHeldS   how long the intake's front beam has been blocked now, s (0 when clear)
     * @param frontHoldS   the front beam's hold for a 2-NECTAR stack's 4th, s; NaN or negative: never
     * @param spotHeldS    how long the full spot sensor has seen a ball now, s (0 when it sees none; NaN without the sensor)
     * @param spotHoldS    the full spot's hold for a 1-NECTAR stack's 4th, s; NaN or negative: never
     * @return whether the lane is full
     */
    public boolean step(boolean backFull, int nectar, int trackerCount, double frontHeldS, double frontHoldS,
                        double spotHeldS, double spotHoldS) {
        if (!backFull) {
            why = 0;
            return false;
        }
        if (nectar <= 0) {
            why = 1;
            return true;
        }
        if (trackerCount >= 4) {
            why = 2;
            return true;
        }
        if (nectar >= 2 && frontHoldS >= 0 && frontHeldS >= frontHoldS) {
            why = 4;
            return true;
        }
        // With the NECTAR the only piece counted, the ball at the full spot is that NECTAR on its way in, not a 4th.
        if (nectar == 1 && trackerCount >= 2 && spotHoldS >= 0 && spotHeldS >= spotHoldS) {
            why = 6;
            return true;
        }
        why = 5;
        lastCount = trackerCount;
        return false;
    }

    /** Why the last step said what it said, for the log (allocates: call it on a change, not every loop). */
    public String reason() {
        switch (why) {
            case 0: return "the back beam clear";
            case 1: return "no NECTAR: the back beam";
            case 2: return "NECTAR in: the tracker counts 4";
            case 4: return "2 NECTAR in: the front beam held";
            case 6: return "1 NECTAR in: the full spot sees the 4th";
            default: return "NECTAR in, the back beam blocked: waiting for a 4th (" + lastCount + " counted)";
        }
    }

    /** True while NECTAR is in, the back beam blocked, and no 4th seen: the back beam alone would have called full. */
    public boolean vetoing() {
        return why == 5;
    }
}
