package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.junit.Test;

/** Basic Drive's Match-page lines: the operator's two trims (giant), the lane's pieces and the footer. */
public class LaunchTrimLineTest {

    @Test
    public void noTrimIsShownAsZeroGiantAndNotColoured() {
        String line = BasicDriveTeleOp.launchTrimLine(0.0);
        assertEquals(Display.giant("LAUNCH 0", null), line);
        assertTrue(line, line.startsWith("<big><big><big><big><big><b>"));
        assertFalse(line, line.contains("<font"));
    }

    @Test
    public void aTrimIsSignedGreenUpAndRedDown() {
        assertEquals(Display.giant("LAUNCH +50", Display.Level.OK), BasicDriveTeleOp.launchTrimLine(50));
        assertEquals(Display.giant("LAUNCH -25", Display.Level.FAULT), BasicDriveTeleOp.launchTrimLine(-25));
    }

    @Test
    public void aFractionalTrimShowsToATenth() {
        assertEquals(Display.giant("LAUNCH +12.5", Display.Level.OK), BasicDriveTeleOp.launchTrimLine(12.5));
        assertEquals(Display.giant("LAUNCH -15", Display.Level.FAULT), BasicDriveTeleOp.launchTrimLine(-15));
    }

    @Test
    public void holdingCircleMakesBothTrimsStepFiner() {
        assertEquals(25.0, BasicDriveTeleOp.trimStep(false, 25.0, 10.0, 200.0), 0.0);
        assertEquals(10.0, BasicDriveTeleOp.trimStep(true, 25.0, 10.0, 200.0), 0.0);
        assertEquals(1.5, BasicDriveTeleOp.trimStep(false, 1.5, 0.5, 5.0), 0.0);
        assertEquals(0.5, BasicDriveTeleOp.trimStep(true, 1.5, 0.5, 5.0), 0.0);
        // Guarded as the normal step: NaN or negative is no step, and never past the cap.
        assertEquals(0.0, BasicDriveTeleOp.trimStep(true, 25.0, Double.NaN, 200.0), 0.0);
        assertEquals(0.0, BasicDriveTeleOp.trimStep(true, 1.5, -1.0, 5.0), 0.0);
        assertEquals(5.0, BasicDriveTeleOp.trimStep(true, 1.5, 9.0, 5.0), 0.0);
    }

    @Test
    public void theFooterHasThePinpointTheLoopAndTheRobotsOffset() {
        String ok = BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 0);
        assertEquals("<small>" + ok + " · loop 21 ms</small>", BasicDriveTeleOp.footerLine(ok, 20.6, 0.0));
        assertEquals("<small>" + ok + " · loop -- ms · robot +35</small>", BasicDriveTeleOp.footerLine(ok, Double.NaN, 35.0));
        assertEquals(BasicDriveTeleOp.footerLine(ok, 20.0, 0.0), BasicDriveTeleOp.footerLine(ok, 20.0, Double.NaN));
        assertEquals("one small row", Display.SMALL_SCALE,
                Display.rows(BasicDriveTeleOp.footerLine(BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 12),
                        999.0, -500.0)), 1e-9);
    }

    @Test
    public void thePinpointPieceSaysWhetherItIsWhyTheRobotDrivesOddly() {
        assertEquals(Display.colored("Pinpoint OK", Display.Level.OK),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 0));
        assertEquals(Display.colored("Pinpoint 2 faults", Display.Level.WARN),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 2));
        assertEquals(Display.colored("Pinpoint LOST", Display.Level.FAULT),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.FAULTED, 1));
        assertEquals(Display.colored("Pinpoint NONE", Display.Level.FAULT),
                BasicDriveTeleOp.pinpointPiece(false, PinpointTrust.State.TRUSTED, 0));
    }

    @Test
    public void eachTrimFitsOneGiantRow() {
        // Giant text: one row is GIANT_SCALE ordinary rows; neither trim may wrap onto a second.
        for (int t = -500; t <= 500; t += 5) {
            assertEquals("LAUNCH " + t, Display.GIANT_SCALE, Display.rows(BasicDriveTeleOp.launchTrimLine(t)), 1e-9);
        }
        assertEquals(Display.GIANT_SCALE, Display.rows(BasicDriveTeleOp.launchTrimLine(-97.5)), 1e-9);
        for (int i = -360; i <= 360; i++) {
            double d = i * 0.5;
            assertEquals("AIM " + d, Display.GIANT_SCALE, Display.rows(BasicDriveTeleOp.aimTrimLine(d)), 1e-9);
        }
    }

    @Test
    public void theSpeedLineUnderItIsOneOrdinaryRow() {
        String line = BasicDriveTeleOp.launchSpeedLine(1650);
        assertEquals("launch speed 1650 t/s", line);
        assertEquals(1.0, Display.rows(line), 1e-9);
    }

    @Test
    public void thePiecesAreTheCountGreenWhileTheSensorSeesFull() {
        assertEquals("3 IN", BasicDriveTeleOp.piecesPiece(3, false));
        assertEquals("1 IN", BasicDriveTeleOp.piecesPiece(1, false));
        assertEquals(Display.colored("4 IN", Display.Level.OK), BasicDriveTeleOp.piecesPiece(4, true));
        // A count the sensor disagrees with shows as it is, green: that is how the count gets better.
        assertEquals(Display.colored("3 IN", Display.Level.OK), BasicDriveTeleOp.piecesPiece(3, true));
    }

    @Test
    public void theAimTrimIsNamedApartAndSaysWhichWay() {
        assertEquals(Display.giant("AIM 0", null), BasicDriveTeleOp.aimTrimLine(0.0));
        assertEquals(Display.giant("AIM L 3.0\u00b0", Display.Level.WARN), BasicDriveTeleOp.aimTrimLine(3.0));
        assertEquals(Display.giant("AIM R 1.5\u00b0", Display.Level.WARN), BasicDriveTeleOp.aimTrimLine(-1.5));
    }

    @Test
    public void anAimTrimPastFiveDegreesIsRed() {
        assertEquals(Display.giant("AIM L 5.0\u00b0", Display.Level.WARN), BasicDriveTeleOp.aimTrimLine(5.0));
        assertEquals(Display.giant("AIM L 6.0\u00b0", Display.Level.FAULT), BasicDriveTeleOp.aimTrimLine(6.0));
        assertEquals(Display.giant("AIM R 15.0\u00b0", Display.Level.FAULT), BasicDriveTeleOp.aimTrimLine(-15.0));
    }

    @Test
    public void trimsStopAtTheirCap() {
        // 18 Nov 2026: 20245's aim trim ran to +92.5°. Now a press past the cap stops at it.
        assertEquals(15.0, BasicDriveTeleOp.clampTrim(16.5, 15.0), 1e-9);
        assertEquals(-15.0, BasicDriveTeleOp.clampTrim(-92.5, 15.0), 1e-9);
        assertEquals(13.5, BasicDriveTeleOp.clampTrim(13.5, 15.0), 1e-9);
        assertEquals(150.0, BasicDriveTeleOp.clampTrim(175.0, 150.0), 1e-9);
        assertEquals(-150.0, BasicDriveTeleOp.clampTrim(-160.0, 150.0), 1e-9);
        assertEquals(0.0, BasicDriveTeleOp.clampTrim(1.5, 0.0), 1e-9);
    }

    @Test
    public void aTrimCapIsGuarded() {
        assertEquals(15.0, BasicDriveTeleOp.trimCap(15.0, 15.0, 45.0), 1e-9);
        assertEquals(15.0, BasicDriveTeleOp.trimCap(Double.NaN, 15.0, 45.0), 1e-9);
        assertEquals(15.0, BasicDriveTeleOp.trimCap(-3.0, 15.0, 45.0), 1e-9);
        assertEquals(45.0, BasicDriveTeleOp.trimCap(400.0, 15.0, 45.0), 1e-9);
        assertEquals(0.0, BasicDriveTeleOp.trimCap(0.0, 15.0, 45.0), 1e-9);
        assertEquals(500.0, BasicDriveTeleOp.trimCap(TeleOpConfig.maxLauncherTrimTps, 500.0, 500.0), 1e-9);
        assertEquals(180.0, BasicDriveTeleOp.trimCap(TeleOpConfig.maxAimTrimDeg, 180.0, 180.0), 1e-9);
    }

    @Test
    public void aRedAimTrimSaysTheZeroMayBeOff() {
        assertFalse(BasicDriveTeleOp.aimTrimLoud(0.0));
        assertFalse(BasicDriveTeleOp.aimTrimLoud(-5.0));
        assertFalse(BasicDriveTeleOp.aimTrimLoud(Double.NaN));
        assertTrue(BasicDriveTeleOp.aimTrimLoud(60.0));
        assertTrue(BasicDriveTeleOp.aimTrimLoud(-5.5));
    }

    @Test
    public void theInitPageSaysTheTurretWillTurnAtPlay() {
        assertEquals(null, RobotOpMode.turretOffsetNote(0.0));
        assertEquals("set it on its mark; at PLAY it turns 4.5\u00b0 left and holds (aim offset)",
                RobotOpMode.turretOffsetNote(4.5));
        assertEquals("set it on its mark; at PLAY it turns 2.0\u00b0 right and holds (aim offset)",
                RobotOpMode.turretOffsetNote(-2.0));
    }

    @Test
    public void aRobotsOffsetNoteIsForTheLog() {
        assertEquals("", BasicDriveTeleOp.robotOffsetNote(0.0));
        assertEquals(", robot offset +35", BasicDriveTeleOp.robotOffsetNote(35.0));
    }
}
