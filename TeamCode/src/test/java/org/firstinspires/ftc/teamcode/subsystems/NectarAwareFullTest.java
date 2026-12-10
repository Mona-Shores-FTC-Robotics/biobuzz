package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link NectarAwareFull}: the back beam's full, given what the lane holds (mentor, 8 Dec 2026). */
public class NectarAwareFullTest {

    private static final double HOLD = 0.5;
    private static final double SPOT = 0.3;
    private static final double NO_SPOT = 0.0;

    @Test
    public void pollenOnlyTheBackBeamDecidesAsBefore() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(false, 0, 3, 0, HOLD, NO_SPOT, SPOT));
        assertTrue("4 POLLEN: the back beam held", f.step(true, 0, 3, 0, HOLD, NO_SPOT, SPOT));
    }

    @Test
    public void threeWithNectarInTheBackBeamWaitsForTheTrackersFourth() {
        NectarAwareFull f = new NectarAwareFull();
        // 2 POLLEN + 1 NECTAR: the 3rd sits in the back beam
        assertFalse(f.step(true, 1, 3, 0, HOLD, NO_SPOT, SPOT));
        assertTrue(f.vetoing());
        // the tracker counts the 4th
        assertTrue(f.step(true, 1, 4, 0, HOLD, NO_SPOT, SPOT));
        assertFalse(f.vetoing());
    }

    @Test
    public void oneNectarAndTheFrontBeamHeldIsNotEnough() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(true, 1, 3, 5.0, HOLD, NO_SPOT, SPOT));
    }

    @Test
    public void twoNectarAndTheFrontBeamHeldIsTheFourth() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse("held too briefly: a piece passing", f.step(true, 2, 3, 0.3, HOLD, NO_SPOT, SPOT));
        assertTrue("2 NECTAR: a 4th resting in the front beam", f.step(true, 2, 3, 0.6, HOLD, NO_SPOT, SPOT));
    }

    @Test
    public void aNegativeHoldNeverCallsFullByTheFrontBeam() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(true, 2, 3, 10.0, -1, NO_SPOT, SPOT));
        assertFalse(f.step(true, 2, 3, 10.0, Double.NaN, NO_SPOT, SPOT));
    }

    @Test
    public void theBackBeamClearIsNeverFull() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(false, 2, 4, 10.0, HOLD, NO_SPOT, SPOT));
    }

    @Test
    public void oneNectarAndTheFullSpotHeldIsTheFourth() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse("a ball rolling past the full spot", f.step(true, 1, 3, 0, HOLD, 0.1, SPOT));
        assertTrue("1 NECTAR: a 4th resting under the full spot", f.step(true, 1, 3, 0, HOLD, 0.4, SPOT));
    }

    @Test
    public void twoNectarAndTheFullSpotHeldIsNotEnough() {
        NectarAwareFull f = new NectarAwareFull();
        // 1 POLLEN + 2 NECTAR already reaches the full spot with 3 in
        assertFalse(f.step(true, 2, 3, 0, HOLD, 5.0, SPOT));
    }

    @Test
    public void withoutTheFullSpotSensorOneNectarWaitsForTheTracker() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse(f.step(true, 1, 3, 0, HOLD, Double.NaN, SPOT));
        assertFalse("a negative hold: the full spot is never a witness", f.step(true, 1, 3, 0, HOLD, 5.0, -1));
        assertTrue(f.step(true, 1, 4, 0, HOLD, Double.NaN, SPOT));
    }

    /** 20245, 9 Dec 2026 7:06 p.m.: one NECTAR alone, held at the back beam and under the full spot, is not a full lane. */
    @Test
    public void aLoneNectarIsNotItsOwnFourth() {
        NectarAwareFull f = new NectarAwareFull();
        assertFalse("the NECTAR is the only piece counted", f.step(true, 1, 1, 0, HOLD, 3.0, SPOT));
        assertTrue("a second piece counted: the full spot is a witness again", f.step(true, 1, 2, 0, HOLD, 3.0, SPOT));
    }
}
