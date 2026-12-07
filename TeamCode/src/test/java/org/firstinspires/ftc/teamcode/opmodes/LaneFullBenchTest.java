package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link LaneFullBench}'s verdict: FULL at 4 and only at 4. */
public class LaneFullBenchTest {

    @Test
    public void fullIsRightOnlyAtFour() {
        assertTrue(LaneFullBench.verdictRight(4, true));
        assertFalse(LaneFullBench.verdictRight(4, false));
        for (int n = 1; n < 4; n++) {
            assertTrue(LaneFullBench.verdictRight(n, false));
            assertFalse(LaneFullBench.verdictRight(n, true));
        }
    }

    @Test
    public void aFifthsBackOutRunsItsMinimumThenUntilTheFrontClears() {
        assertTrue("the minimum, front clear", LaneFullBench.backingOut(100, false, 0.3, 1.0));
        assertFalse("past the minimum, front clear", LaneFullBench.backingOut(300, false, 0.3, 1.0));
        assertTrue("past the minimum, front still blocked", LaneFullBench.backingOut(600, true, 0.3, 1.0));
        assertFalse("never past the maximum", LaneFullBench.backingOut(1000, true, 0.3, 1.0));
        assertFalse("not started", LaneFullBench.backingOut(-1, true, 0.3, 1.0));
    }
}
