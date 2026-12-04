package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** A launch speed changed in Panels reaches a spinning launcher at once (18 Nov 2026). */
public class LaunchSpeedResendTest {

    @Test
    public void aChangedSpeedIsResentWhileSpinning() {
        assertTrue(BasicDriveTeleOp.resendLaunchSpeed(true, false, 1575.0, 1600.0));
        assertTrue(BasicDriveTeleOp.resendLaunchSpeed(true, false, 1575.0, 1574.5));
    }

    @Test
    public void theSameSpeedIsNotResent() {
        // Once sent, the next loop finds it equal: one send, one log line per change.
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, false, 1600.0, 1600.0));
    }

    @Test
    public void idleOrStoppedIsLeftAlone() {
        // The idle speed is not the launch speed: the change waits for the next spin-up.
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(false, false, Double.NaN, 1600.0));
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(false, false, 1575.0, 1600.0));
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, false, Double.NaN, 1600.0));
    }

    @Test
    public void notDuringAFeed() {
        // As the speed table: a setpoint that moves mid-volley would re-arm at speed and the shot count.
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, true, 1575.0, 1600.0));
    }

    @Test
    public void theNectarBoostGoesThroughAFeed() {
        // The operator's hold, pressed or let go mid-volley: the target moves at once (4 Dec 2026).
        assertTrue(BasicDriveTeleOp.resendLaunchSpeed(true, true, 1685.0, 1575.0, true));
        assertTrue(BasicDriveTeleOp.resendLaunchSpeed(true, true, 1575.0, 1685.0, true));
        // Nothing else does, and a boost of 0 moves no speed, so nothing is sent.
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, true, 1575.0, 1600.0, false));
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, true, 1575.0, 1575.0, true));
        assertFalse("idle stays idle", BasicDriveTeleOp.resendLaunchSpeed(false, false, Double.NaN, 1685.0, true));
    }

    @Test
    public void theNectarBoostLineAndTheFireNoteSayWhatIsHeld() {
        assertTrue(BasicDriveTeleOp.nectarBoostLine(110.0).contains("NECTAR BOOST +110"));
        assertTrue("a boost of 0 says the button does nothing", BasicDriveTeleOp.nectarBoostLine(0.0).contains("NECTAR BOOST 0: OFF"));
        org.junit.Assert.assertEquals("no NECTAR boost", BasicDriveTeleOp.nectarBoostNote(false, 0.0));
        org.junit.Assert.assertEquals("NECTAR boost held +110", BasicDriveTeleOp.nectarBoostNote(true, 110.0));
        org.junit.Assert.assertEquals("NECTAR boost held +0", BasicDriveTeleOp.nectarBoostNote(true, 0.0));
    }

    @Test
    public void aNaNSpeedIsNeverSent() {
        assertFalse(BasicDriveTeleOp.resendLaunchSpeed(true, false, 1575.0, Double.NaN));
    }
}
