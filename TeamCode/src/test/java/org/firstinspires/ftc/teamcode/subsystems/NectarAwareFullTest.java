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
        assertFalse(f.step(false, 0, 3, 0, HOLD));
        assertTrue("4 POLLEN: the back beam held", f.step(true, 0, 3, 0, HOLD));
    }

    @Test
    public void threeWithNectarInTheBackBeamWaitsForTheTrackersFourth() {
        NectarAwareFull f = new NectarAwareFull();
        // 2 POLLEN + 1 NECTAR: the 3rd sits in the back beam
        assertFalse(f.step(true, 1, 3, 0, HOLD));
        assertTrue(f.vetoing());
        // the tracker counts the 4th
        assertTrue(f.step(true, 1, 4, 0, HOLD));
        assertFalse(f.vetoing());
    }

    @Test
    public void oneNectarAndTheFrontBeamHeldIsNotEnough() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(true, 1, 3, 5.0, HOLD));
    }

    @Test
    public void twoNectarAndTheFrontBeamHeldIsTheFourth() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse("held too briefly: a piece passing", f.step(true, 2, 3, 0.3, HOLD));
        assertTrue("2 NECTAR: a 4th resting in the front beam", f.step(true, 2, 3, 0.6, HOLD));
    }

    @Test
    public void aNegativeHoldNeverCallsFullByTheFrontBeam() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(true, 2, 3, 10.0, -1));
        assertFalse(f.step(true, 2, 3, 10.0, Double.NaN));
    }

    @Test
    public void theBackBeamClearIsNeverFull() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(false, 2, 4, 10.0, HOLD));
    }
}
