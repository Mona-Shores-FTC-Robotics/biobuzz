package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link GateTrain}: how much of the lane's train passed the gate beam during a feed. */
public class GateTrainTest {

    private static final double SPEED = 38.0;   // 20245's feeder while feeding, in/s

    /** Runs 20 ms loops from {@code fromMs} to {@code toMs}; returns whether any loop finished a feed. */
    private static boolean run(GateTrain t, long fromMs, long toMs, boolean open, boolean blocked) {
        boolean finished = false;
        for (long ms = fromMs; ms < toMs; ms += 20) finished |= t.step(ms, open, blocked, SPEED);
        return finished;
    }

    @Test
    public void aTouchingTrainIsMeasuredThroughItsFlickers() {
        GateTrain t = new GateTrain();
        run(t, 0, 100, false, true);                  // a ball waits at the shut gate
        assertFalse(run(t, 100, 500, true, true));    // gate opens, the train moves
        run(t, 500, 540, true, false);                // a 40 ms gap between two balls
        run(t, 540, 1020, true, true);
        run(t, 1020, 2000, true, false);              // the train is through
        assertTrue(run(t, 2000, 2020, false, false)); // gate shut
        assertEquals(0.90, t.blockedS(), 0.03);
        assertEquals(0.90 * SPEED, t.travelIn(), 1.5);
        assertEquals(1, t.trains());
        assertEquals(4, Math.round(t.balls()));
    }

    @Test
    public void aLateBallIsItsOwnTrainAndTheClearStretchBeforeItDoesNotCount() {
        GateTrain t = new GateTrain();
        run(t, 0, 20, false, true);
        run(t, 20, 700, true, true);
        run(t, 700, 1200, true, false);               // half a second of nothing
        run(t, 1200, 1420, true, true);               // one more ball
        run(t, 1420, 1800, true, false);
        assertTrue(run(t, 1800, 1820, false, false));
        assertEquals(0.88, t.blockedS(), 0.04);
        assertEquals(2, t.trains());
    }

    @Test
    public void eachFeedStartsFromNothing() {
        GateTrain t = new GateTrain();
        run(t, 0, 20, false, true);
        run(t, 20, 900, true, true);
        assertTrue(run(t, 900, 920, false, false));
        run(t, 920, 2000, false, false);
        run(t, 2000, 2300, true, true);
        assertTrue(run(t, 2300, 2320, false, true));
        assertEquals(0.28, t.blockedS(), 0.03);
        assertEquals(1, t.trains());
    }

    @Test
    public void aBeamThatNeverBlocksMeasuresNothing() {
        GateTrain t = new GateTrain();
        run(t, 0, 20, false, false);
        run(t, 20, 1500, true, false);
        assertTrue(run(t, 1500, 1520, false, false));
        assertEquals(0.0, t.blockedS(), 1e-9);
        assertEquals(0.0, t.balls(), 1e-9);
        assertEquals(0, t.trains());
    }
}
