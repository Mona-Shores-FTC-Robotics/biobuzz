package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The intake's back beam as the full call ({@link ColorSensorSubsystem#beamFull}), the log-only 5th by the two intake
 * beams ({@link FifthByBeams}), and the gate beam's latch ({@link BeamBreakSubsystem#gateLatch}): 19429's bench of
 * 6 Dec 2026.
 */
public class BeamFullAndFifthTest {

    private static BeamBreak beamBrokenFor(long ms) {
        BeamBreak beam = new BeamBreak();
        beam.step(0, false, 2);
        beam.step(1000, true, 2);
        beam.step(1000 + ms, true, 2);
        return beam;
    }

    @Test
    public void aBallPassingTheBackBeamIsNotFullOneRestingThereIs() {
        assertFalse("ball 1 to 3 rolling through, 0.4 s", ColorSensorSubsystem.beamFull(beamBrokenFor(400), 0.5));
        assertTrue("the 4th resting", ColorSensorSubsystem.beamFull(beamBrokenFor(500), 0.5));
        assertFalse("no beam", ColorSensorSubsystem.beamFull(null, 0.5));
        BeamBreak clear = new BeamBreak();
        clear.step(0, false, 2);
        clear.step(5000, false, 2);
        assertFalse("clear", ColorSensorSubsystem.beamFull(clear, 0.5));
        assertTrue("NaN hold: any block", ColorSensorSubsystem.beamFull(beamBrokenFor(0), Double.NaN));
    }

    @Test
    public void aFifthNeedsTheBackFullAndTheFrontHeld() {
        FifthByBeams f = new FifthByBeams();
        f.step(0, false, true, 0.3, 0.3);
        f.step(1000, false, true, 0.3, 0.3);
        assertFalse("the front alone, a ball coming in", f.fifth());
        f.step(2000, true, true, 0.3, 0.3);
        f.step(2200, true, true, 0.3, 0.3);
        assertFalse("the front blocked under 0.3 s", f.fifth());
        f.step(2300, true, true, 0.3, 0.3);
        assertTrue(f.fifth());
        assertTrue(f.fifthRose());
        assertTrue("it would back out now", f.wouldRunOut());
        f.step(2700, true, true, 0.3, 0.3);
        assertFalse("rose once", f.fifthRose());
        assertFalse("the back-out it would have run is over", f.wouldRunOut());
        f.step(2800, true, false, 0.3, 0.3);
        assertFalse("the 5th gone", f.fifth());
    }

    @Test
    public void theGateLatchHoldsABallUntilTheGateOpensOrAnEject() {
        assertFalse("a flicker", BeamBreakSubsystem.gateLatch(false, true, false, true, 100, 200, 0, 30000));
        assertTrue("one ball, 0.2 s", BeamBreakSubsystem.gateLatch(false, true, false, true, 200, 200, 0, 30000));
        assertTrue("held through a 25 s dropout", BeamBreakSubsystem.gateLatch(true, true, false, false, 0, 200, 25000, 30000));
        assertFalse("the escape: clear 30 s", BeamBreakSubsystem.gateLatch(true, true, false, false, 0, 200, 30000, 30000));
        assertTrue("no escape set", BeamBreakSubsystem.gateLatch(true, true, false, false, 0, 200, 99000, Double.NaN));
        assertFalse("the gate opens", BeamBreakSubsystem.gateLatch(true, true, true, true, 5000, 200, 0, 30000));
        assertFalse("switch off", BeamBreakSubsystem.gateLatch(true, false, false, true, 5000, 200, 0, 30000));
    }

    @Test
    public void aQuickFullNeedsABallAtTheGate() {
        assertTrue(ColorSensorSubsystem.beamFull(beamBrokenFor(500),
                ColorSensorSubsystem.backHoldS(true, 0.5, 2.0)));
        assertFalse("the back held 0.5 s, nothing at the gate: a jam, not full", ColorSensorSubsystem.beamFull(beamBrokenFor(500),
                ColorSensorSubsystem.backHoldS(false, 0.5, 2.0)));
        assertTrue("held 2 s: full even with a dead gate beam", ColorSensorSubsystem.beamFull(beamBrokenFor(2000),
                ColorSensorSubsystem.backHoldS(false, 0.5, 2.0)));
    }
}
