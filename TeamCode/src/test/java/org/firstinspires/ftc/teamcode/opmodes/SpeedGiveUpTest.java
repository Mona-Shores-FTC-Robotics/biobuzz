package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link SpeedGiveUp}: a held fire waits for launch speed at most its give-up time, then feeds for the rest of the press. */
public class SpeedGiveUpTest {

    @Test
    public void givesUpAfterHalfASecondNotAtSpeed() {
        SpeedGiveUp g = new SpeedGiveUp();
        assertFalse(g.update(true, false, true, 10.0, 0.5));
        assertTrue(g.waiting());
        assertFalse(g.update(true, false, true, 10.49, 0.5));
        assertTrue(g.update(true, false, true, 10.5, 0.5));
        assertTrue("one log line", g.justGaveUp());
        assertTrue("latched for the press, even back at speed", g.update(true, true, true, 10.6, 0.5));
        assertFalse(g.justGaveUp());
        assertFalse("let go: starts over", g.update(false, false, true, 10.7, 0.5));
        assertFalse(g.update(true, false, true, 10.8, 0.5));
    }

    @Test
    public void reachingSpeedRestartsTheClock() {
        SpeedGiveUp g = new SpeedGiveUp();
        assertFalse(g.update(true, false, true, 0.0, 0.5));
        assertFalse(g.update(true, true, true, 0.4, 0.5));
        assertFalse(g.waiting());
        assertFalse(g.update(true, false, true, 0.6, 0.5));
        assertFalse(g.update(true, false, true, 1.0, 0.5));
        assertTrue(g.update(true, false, true, 1.1, 0.5));
    }

    @Test
    public void aPressThatSpunUpFromIdleNeverGivesUp() {
        SpeedGiveUp g = new SpeedGiveUp();
        for (double t = 0.0; t < 5.0; t += 0.1) assertFalse(g.update(true, false, false, t, 0.5));
    }

    @Test
    public void nanOrNegativeWaitsAsLongAsHeld() {
        SpeedGiveUp g = new SpeedGiveUp();
        for (double t = 0.0; t < 5.0; t += 0.1) assertFalse(g.update(true, false, true, t, Double.NaN));
        SpeedGiveUp h = new SpeedGiveUp();
        for (double t = 0.0; t < 5.0; t += 0.1) assertFalse(h.update(true, false, true, t, -1.0));
    }

    @Test
    public void noPressNoWait() {
        SpeedGiveUp g = new SpeedGiveUp();
        assertFalse(g.update(false, false, true, 0.0, 0.5));
        assertFalse(g.waiting());
    }

    @Test
    public void aVolleysDipsNeitherGiveUpNorLight() {
        // 9 Dec 2026, 19429: the feed had started and the dips ran the clock to a give-up mid-volley.
        SpeedGiveUp g = new SpeedGiveUp();
        assertFalse("feeding: not eligible", g.update(true, false, false, 0.0, 0.5));
        assertFalse(g.update(true, false, false, 0.6, 0.5));
        assertFalse(g.gaveUp());
        assertFalse("no light while feeding", SpeedGiveUp.light(true, true, false, true));
        assertTrue("the first ball held for speed lights", SpeedGiveUp.light(true, true, false, false));
        assertFalse("at speed: no light", SpeedGiveUp.light(true, true, true, false));
        assertFalse("not held: no light", SpeedGiveUp.light(false, true, false, false));
        assertFalse("launcher idle: no light", SpeedGiveUp.light(true, false, false, false));
    }
}
