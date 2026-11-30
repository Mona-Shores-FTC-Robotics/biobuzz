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
}
