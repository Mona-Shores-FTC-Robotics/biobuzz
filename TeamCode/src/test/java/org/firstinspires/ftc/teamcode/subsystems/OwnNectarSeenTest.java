package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link OwnNectarSeen}: our NECTAR seen at the full spot, a second witness for the automatic boost. */
public class OwnNectarSeenTest {

    private static final double ABOVE = 0.3;

    @Test
    public void redNectarRollingPastIsSeenAndPollenIsNot() {
        OwnNectarSeen s = new OwnNectarSeen();
        assertFalse("POLLEN at 94", s.step(true, 0.9, 94, ABOVE, 330, 42, false));
        assertTrue("red NECTAR at 28", s.step(true, 0.9, 28, ABOVE, 330, 42, false));
        assertTrue("kept after it has rolled on", s.step(true, 0.04, 150, ABOVE, 330, 42, false));
    }

    @Test
    public void theBandWrapsThroughZero() {
        assertTrue(OwnNectarSeen.inBand(350, 330, 42));
        assertTrue(OwnNectarSeen.inBand(10, 330, 42));
        assertFalse(OwnNectarSeen.inBand(94, 330, 42));
        assertTrue(OwnNectarSeen.inBand(220, 180, 270));
        assertFalse(OwnNectarSeen.inBand(28, 180, 270));
        assertFalse("no alliance", OwnNectarSeen.inBand(28, Double.NaN, Double.NaN));
    }

    @Test
    public void aDimOrStaleReadingCountsForNothing() {
        OwnNectarSeen s = new OwnNectarSeen();
        assertFalse("too dim: a piece's edge", s.step(true, 0.2, 28, ABOVE, 330, 42, false));
        assertFalse("not a new reading", s.step(false, 0.9, 28, ABOVE, 330, 42, false));
    }

    @Test
    public void theLaneLetOutClearsItOnceItEnds() {
        OwnNectarSeen s = new OwnNectarSeen();
        s.step(true, 0.9, 28, ABOVE, 330, 42, false);
        assertTrue("kept through the feed", s.step(true, 0.04, 150, ABOVE, 330, 42, true));
        assertFalse("cleared as the gate shuts", s.step(true, 0.04, 150, ABOVE, 330, 42, false));
    }
}
