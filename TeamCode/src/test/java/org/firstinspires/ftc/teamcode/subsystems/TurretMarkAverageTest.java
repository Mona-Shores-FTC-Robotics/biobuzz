package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TurretMarkAverageTest {

    @Test
    public void emptyHasNoMarkAndTheFirstPassIsIt() {
        TurretMarkAverage m = new TurretMarkAverage();
        assertTrue(m.isEmpty());
        assertTrue(Double.isNaN(m.markCounts()));
        m.add(1, 100.0);
        assertEquals(100.0, m.markCounts(), 1e-9);
    }

    @Test
    public void theDirectionsAreAveragedSeparatelySoARunOneWayDoesNotPullTheMark() {
        TurretMarkAverage m = new TurretMarkAverage();
        // Counter-clockwise passes read +10 counts, clockwise -10: the mark is 0.
        m.add(1, 10.0);
        m.add(-1, -10.0);
        for (int i = 0; i < 4; i++) m.add(1, 10.0);
        assertEquals(0.0, m.markCounts(), 1e-9);
    }

    @Test
    public void aSeedIsRefinedByPassesAndOnlyTheLastFiveEachWayCount() {
        TurretMarkAverage m = new TurretMarkAverage();
        m.seed(0.0);
        m.add(1, 6.0);
        assertEquals("seed and one pass counter-clockwise, seed clockwise", 1.5, m.markCounts(), 1e-9);
        for (int i = 0; i < TurretMarkAverage.KEEP; i++) {
            m.add(1, 4.0);
            m.add(-1, 2.0);
        }
        assertEquals(TurretMarkAverage.KEEP, m.ccwCount());
        assertEquals(3.0, m.markCounts(), 1e-9);
        m.reset();
        assertTrue(m.isEmpty());
    }
}
