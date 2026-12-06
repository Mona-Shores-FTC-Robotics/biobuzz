package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The log-only shadow FULL and 5th guard: two spots agreeing, steady, while the lane is packed; a 5th apart from FULL. */
public class LaneShadowTest {

    private static final double STEADY = 0.3, PREFEED = 0.5, FIFTH = 0.2, OUT = 0.3;

    private final LaneShadow shadow = new LaneShadow();
    private long now;

    /** Steps every 20 ms, as the loop runs, for {@code ms}. */
    private void run(long ms, boolean gate, boolean spot, boolean front, boolean prefeed, boolean released, boolean empty) {
        for (long end = now + ms; now < end; now += 20) {
            shadow.step(now, gate, spot, front, prefeed, released, empty, STEADY, PREFEED, FIFTH, OUT);
        }
    }

    @Test
    public void bothSpotsSteadyWhilePackedIsFull() {
        run(600, true, true, false, true, false, false);
        assertTrue(shadow.full());
        assertEquals(1, shadow.fulls());
    }

    @Test
    public void aPieceRollingPastTheFullSpotIsNotFull() {
        run(600, true, false, false, true, false, false);
        run(120, true, true, false, true, false, false);   // a piece in transit: about 0.1 s
        run(600, true, false, false, true, false, false);
        assertFalse(shadow.full());
    }

    @Test
    public void aBreakInEitherSpotRestartsTheWait() {
        run(600, true, false, false, true, false, false);
        run(200, true, true, false, true, false, false);
        run(40, false, true, false, true, false, false);    // the gate beam blinks clear
        run(200, true, true, false, true, false, false);
        assertFalse(shadow.full());
        run(120, true, true, false, true, false, false);
        assertTrue(shadow.full());
    }

    @Test
    public void notFullUnlessThePrefeedHasBeenPackingTheLane() {
        run(1000, true, true, false, false, false, false);
        assertFalse(shadow.full());
        run(300, true, true, false, true, false, false);    // packing for 0.3 s only
        assertFalse(shadow.full());
        run(240, true, true, false, true, false, false);
        assertTrue(shadow.full());
    }

    @Test
    public void fullHoldsThroughARattleAndThePrefeedStoppingUntilTheGateOpens() {
        run(600, true, true, false, true, false, false);
        assertTrue(shadow.full());
        run(500, true, false, false, false, false, false);  // the piece rocks off the spot; the prefeed stops for full
        assertTrue(shadow.full());
        run(20, true, true, false, false, true, false);     // the feed gate opens
        assertFalse(shadow.full());
    }

    @Test
    public void anEmptyLaneEndsFull() {
        run(600, true, true, false, true, false, false);
        run(20, false, false, false, true, false, true);
        assertFalse(shadow.full());
    }

    @Test
    public void aFifthNeedsAllThreeSpotsSteadyAndDoesNotNeedFull() {
        run(100, true, true, true, false, false, false);    // no packing, so no FULL
        assertFalse(shadow.fifth());
        run(120, true, true, true, false, false, false);
        assertTrue(shadow.fifth());
        assertFalse(shadow.full());
        assertEquals(1, shadow.fifths());
    }

    @Test
    public void theFrontBeamAloneIsNoFifth() {
        run(1000, false, false, true, true, false, false);
        assertFalse(shadow.fifth());
        assertEquals(0, shadow.fifths());
    }

    @Test
    public void aFifthWouldRunTheIntakeOutForItsTimeOnce() {
        run(220, true, true, true, true, false, false);
        assertTrue(shadow.fifth());
        assertTrue(shadow.wouldRunOut());
        run(400, true, true, true, true, false, false);
        assertFalse(shadow.wouldRunOut());
        assertEquals(1, shadow.fifths());
    }

    @Test
    public void aNegativeOrNaNTimeNeverHolds() {
        assertFalse(LaneShadow.heldFor(0, 10_000, Double.NaN));
        assertFalse(LaneShadow.heldFor(0, 10_000, -1));
        assertFalse(LaneShadow.heldFor(-1, 10_000, 0));
        assertTrue(LaneShadow.heldFor(0, 0, 0));
    }
}
