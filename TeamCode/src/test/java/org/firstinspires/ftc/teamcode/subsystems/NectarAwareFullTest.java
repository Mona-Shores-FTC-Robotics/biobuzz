package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link NectarAwareFull}: the back beam's full, given what the lane holds (mentor, 8 Dec 2026). */
public class NectarAwareFullTest {

    private static final double HOLD = 0.5;

    @Test
    public void pollenOnlyTheBackBeamDecidesAsBefore() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(false, 0, 3, 3, 0, false, HOLD));
        assertTrue("4 POLLEN: the back beam held", f.step(true, 0, 3, 3, 0, false, HOLD));
    }

    @Test
    public void threeWithNectarInTheBackBeamIsNotFull() {
        NectarAwareFull f = new NectarAwareFull();
        f.step(false, 0, 0, 0, 0, false, HOLD);             // empty lane
        // 1 POLLEN + 2 NECTAR: three in by the front beam, the 3rd sits in the back beam
        assertFalse(f.step(true, 2, 3, 3, 0, false, HOLD));
        assertTrue(f.vetoing());
        // the 4th comes in past the front beam
        assertTrue(f.step(true, 2, 3, 4, 0, false, HOLD));
        assertFalse(f.vetoing());
    }

    @Test
    public void theTrackerCountingFourIsEnough() {
        NectarAwareFull f = new NectarAwareFull();
        f.step(false, 0, 0, 0, 0, false, HOLD);
        assertTrue(f.step(true, 1, 4, 2, 0, false, HOLD));
    }

    @Test
    public void twoNectarAndTheFrontBeamHeldIsTheFourth() {
        NectarAwareFull f = new NectarAwareFull();
        f.step(false, 0, 0, 0, 0, false, HOLD);
        assertFalse("1 NECTAR: the front beam held is not enough", f.step(true, 1, 3, 3, 0.8, false, HOLD));
        assertTrue("2 NECTAR: a 4th resting in the front beam", f.step(true, 2, 3, 3, 0.6, false, HOLD));
    }

    @Test
    public void piecesLeftAfterAFeedCountTowardTheFour() {
        NectarAwareFull f = new NectarAwareFull();
        f.step(false, 0, 0, 0, 0, false, HOLD);
        f.step(false, 0, 2, 10, 0, true, HOLD);             // feeding, pieces streaming in and out
        f.step(false, 1, 2, 12, 0, false, HOLD);            // gate shut: the tracker holds 2
        assertFalse(f.step(true, 1, 3, 13, 0, false, HOLD)); // one more in: 3
        assertTrue(f.step(true, 1, 3, 14, 0, false, HOLD));  // and another: 4
    }

    @Test
    public void anEjectStartsTheCountAgain() {
        NectarAwareFull f = new NectarAwareFull();
        f.step(false, 0, 0, 0, 0, false, HOLD);
        f.step(false, 1, 3, 3, 0, false, HOLD);
        f.step(false, 0, 0, 3, 0, true, HOLD);              // eject
        f.step(false, 0, 0, 3, 0, false, HOLD);
        assertFalse(f.step(true, 1, 2, 6, 0, false, HOLD)); // 3 in since: not 4
        assertTrue(f.step(true, 1, 2, 7, 0, false, HOLD));
    }
}
