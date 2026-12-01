package org.firstinspires.ftc.teamcode.opmodes.calibration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link BeamSpotTally}: the broken share per count, breaks, flickers and breaks with the lane empty. */
public class BeamSpotTallyTest {

    private static final long FLICKER = 40;

    @Test
    public void sharePerCount() {
        BeamSpotTally t = new BeamSpotTally();
        long now = 0;
        for (int i = 0; i < 100; i++, now += 10) t.step(now, false, 3, FLICKER);   // 3 in: clear
        for (int i = 0; i < 100; i++, now += 10) t.step(now, true, 4, FLICKER);    // 4 in: broken
        assertEquals(0.0, t.brokenShare(3), 0.02);
        assertEquals(1.0, t.brokenShare(4), 0.02);
        assertTrue(Double.isNaN(t.brokenShare(1)));
        assertEquals(1, t.breaks());
        assertEquals(0, t.emptyBreaks());
    }

    @Test
    public void flickerAndEmptyBreaks() {
        BeamSpotTally t = new BeamSpotTally();
        t.step(0, false, 0, FLICKER);
        t.step(10, true, 0, FLICKER);      // a 20 ms break with the lane empty: a flicker, and not a ball
        t.step(30, false, 0, FLICKER);
        assertEquals(1, t.breaks());
        assertEquals(1, t.flickers());
        assertEquals(1, t.emptyBreaks());
        assertEquals(20, t.lastBreakMs());
        t.step(40, true, 1, FLICKER);      // a ball: 150 ms
        t.step(190, false, 1, FLICKER);
        assertEquals(2, t.breaks());
        assertEquals(1, t.flickers());
        assertEquals(20, t.shortestMs());
        assertEquals(150, t.longestMs());
        t.reset();
        assertEquals(0, t.breaks());
        assertEquals(-1, t.longestMs());
    }

    @Test
    public void brokenAtTheFirstReadingIsNoBreak() {
        BeamSpotTally t = new BeamSpotTally();
        t.step(0, true, 0, FLICKER);
        t.step(10, true, 0, FLICKER);
        assertEquals(0, t.breaks());
        assertEquals(10, t.brokenForMs());
    }
}
