package org.firstinspires.ftc.teamcode.hardware;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.junit.Test;

/** The 400 kHz switches: off by default, and the setter leaves anything that is not a hub I2C device alone. */
public class I2cBusSpeedTest {

    @Test
    public void notAnI2cDeviceIsLeftAlone() {
        assertEquals("I2C speed unchanged (not an I2C device)", I2cBusSpeed.fast(new Object()));
    }

    @Test
    public void thePinpointSwitchIsOffByDefault() {
        assertFalse(DriveSubsystem.pinpointFastI2c);
    }
}
