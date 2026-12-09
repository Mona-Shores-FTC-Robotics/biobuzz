package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Each competition robot is a design of its own by team number ({@link RobotDesign#robot19429},
 * {@link RobotDesign#robot20245}): {@link RobotDesign#real()} with that robot's measured transfer, named in a request
 * as "real robot" is. "real robot" itself is unchanged.
 */
public class PerRobotTransferTest {

    @Test
    public void bothRobotsResolveByNameWithTheirOwnTransfer() {
        RobotDesign a = AutoStudyTest.designs().get("19429");
        assertNotNull(a);
        assertEquals(0.57, a.gateToFirstBallS, 1e-9);
        assertEquals(0.30, a.shotIntervalS, 1e-9);
        assertEquals(0.39, a.spinUpS, 1e-9);
        assertEquals(0.90, a.stayIn, 1e-9);
        RobotDesign b = AutoStudyTest.designs().get("20245");
        assertNotNull(b);
        assertEquals(0.70, b.gateToFirstBallS, 1e-9);
        assertEquals(0.28, b.shotIntervalS, 1e-9);
        assertEquals(0.55, b.spinUpS, 1e-9);
        assertEquals(0.90, b.stayIn, 1e-9);
        assertTrue("drawn with the CAD model, as the real robot is", AutoSim.cadModel("19429") && AutoSim.cadModel("20245"));
    }

    @Test
    public void theRealRobotIsUnchanged() {
        RobotDesign real = AutoStudyTest.designs().get(RobotDesign.REAL);
        assertEquals(0.85, real.gateToFirstBallS, 1e-9);
        assertEquals(0.46, real.shotIntervalS, 1e-9);
        assertTrue(Double.isNaN(real.stayIn));
        assertEquals("otherwise the real robot", real.frameIn, AutoStudyTest.designs().get("20245").frameIn, 1e-9);
    }

    @Test
    public void aDesignsShareReplacesTheRowsAndARequestsInRateStillWins() {
        double rows = BeldingCalibration.stayInFraction(36.0);
        assertEquals(rows, BeldingCalibration.stayInFraction(36.0, 0, Double.NaN), 1e-9);
        assertEquals(0.90, BeldingCalibration.stayInFraction(36.0, 0, 0.90), 1e-9);
        assertEquals(0.90, BeldingCalibration.stayInFraction(36.0, 1, 0.90), 1e-9);
        try {
            BeldingCalibration.ourInRate = 0.5;
            assertEquals(0.5, BeldingCalibration.stayInFraction(36.0, 0, 0.90), 1e-9);
            assertEquals("the partner's own", 0.90, BeldingCalibration.stayInFraction(36.0, 1, 0.90), 1e-9);
        } finally {
            BeldingCalibration.ourInRate = Double.NaN;
        }
    }
}
