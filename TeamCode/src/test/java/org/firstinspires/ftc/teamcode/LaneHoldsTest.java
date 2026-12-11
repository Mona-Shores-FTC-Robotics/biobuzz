package org.firstinspires.ftc.teamcode;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.subsystems.FeedWatch;
import org.junit.Test;

/** What {@link Robot#laneHolds} calls a lane that still holds a piece, for ending a feed on the gate beam. */
public class LaneHoldsTest {

    /** 20245, 11 Dec 2026, R-Solo's preloads: entrance quiet, gate beam clear, a ball waiting in the back beam. */
    @Test
    public void aBallInTheBackBeamIsTheLaneHolding() {
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(false, true, false, true, true, 3));
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(false, true, false, false, false, 0));
    }

    @Test
    public void withTheGateBeamTheEntranceDecidesAndTheCountDoesNot() {
        assertEquals(FeedWatch.Lane.EMPTY, Robot.laneHolds(false, false, false, true, true, 3));
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(false, false, false, true, false, 0));
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(false, false, true, true, true, 0));
    }

    @Test
    public void withoutTheGateBeamTheCountDecides() {
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(false, false, false, false, false, 1));
        assertEquals(FeedWatch.Lane.EMPTY, Robot.laneHolds(false, false, false, false, false, 0));
        assertEquals(FeedWatch.Lane.HOLDS, Robot.laneHolds(true, false, false, false, false, 0));
    }
}
