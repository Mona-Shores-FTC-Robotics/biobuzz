package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.subsystems.LaneTracker;
import org.junit.After;
import org.junit.Test;

/** {@link PerBallSpeed}: the next ball's speed through a volley, and the pause after a NECTAR. */
public class PerBallSpeedTest {

    @After
    public void restore() {
        PerBallSpeed.nectarPauseS = 0.0;
    }

    /** A lane holding {@code order}, front first (P POLLEN, R red NECTAR), each piece arriving under the sensor. */
    private static LaneTracker lane(String order) {
        LaneTracker lane = new LaneTracker();
        lane.step(true, 0.0, null, false, false, 1.0, Double.NaN);  // the empty baseline
        for (int i = 0; i < order.length(); i++) {
            LaneTracker.Piece piece = order.charAt(i) == 'R' ? LaneTracker.Piece.RED_NECTAR : LaneTracker.Piece.POLLEN;
            lane.step(true, 2.0, piece, false, false, 1.0, Double.NaN);
            lane.step(true, 0.0, null, false, false, 1.0, Double.NaN);
        }
        assertEquals(order.length(), lane.count());
        return lane;
    }

    @Test
    public void ppnpBoostsOnlyTheThirdBall() {
        LaneTracker lane = lane("PPRP");
        PerBallSpeed p = new PerBallSpeed();
        assertFalse("before FIRE, the front ball", p.nextIsNectar(lane));
        p.start(lane, 10);
        assertEquals("PPNP", p.order());
        boolean[] boosted = new boolean[4];
        for (int ball = 0; ball < 4; ball++) {
            boosted[ball] = p.nextIsNectar(lane);
            assertEquals(ball, p.step(11 + ball, ball));
        }
        assertFalse(boosted[0]);
        assertFalse(boosted[1]);
        assertTrue(boosted[2]);
        assertFalse(boosted[3]);
        assertFalse("past the last ball, plain", p.nextIsNectar(lane));
    }

    @Test
    public void aNectarAtTheFrontIsBoostedBeforeFire() {
        PerBallSpeed p = new PerBallSpeed();
        assertTrue(p.nextIsNectar(lane("RPPP")));
    }

    @Test
    public void thePauseFollowsOnlyANectarsCount() {
        PerBallSpeed.nectarPauseS = 0.3;
        LaneTracker lane = lane("PRPP");
        PerBallSpeed p = new PerBallSpeed();
        p.start(lane, 0);
        p.step(1, 1.0);
        assertFalse("after a POLLEN, no pause", p.pausing(1.1));
        p.step(2, 2.0);
        assertTrue("after the NECTAR", p.pausing(2.2));
        assertFalse("pause over", p.pausing(2.31));
        p.end();
        assertFalse(p.pausing(2.1));
    }

    @Test
    public void noCountNoStep() {
        PerBallSpeed p = new PerBallSpeed();
        p.start(lane("PPPP"), 5);
        assertEquals(-1, p.step(5, 0.0));
        assertEquals(0, p.nextIndex());
    }

    @Test
    public void speedsAndGuards() {
        assertEquals(1650.0, PerBallSpeed.speedFor(true, 1600.0, 50.0), 1e-9);
        assertEquals(1600.0, PerBallSpeed.speedFor(false, 1600.0, 50.0), 1e-9);
        assertEquals(1600.0, PerBallSpeed.speedFor(true, 1600.0, 0.0), 1e-9);
        PerBallSpeed.nectarPauseS = Double.NaN;
        assertEquals(0.0, PerBallSpeed.pauseS(), 1e-9);
        PerBallSpeed.nectarPauseS = 5.0;
        assertEquals(PerBallSpeed.MAX_PAUSE_S, PerBallSpeed.pauseS(), 1e-9);
    }
}
