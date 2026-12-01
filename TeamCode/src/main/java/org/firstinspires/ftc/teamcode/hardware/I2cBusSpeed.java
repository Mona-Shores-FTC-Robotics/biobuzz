package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.hardware.lynx.LynxI2cDeviceSynch;
import com.qualcomm.robotcore.hardware.I2cDeviceSynchDevice;

/**
 * Sets an I2C device's bus to 400 kHz (fast mode) where the SDK allows it: each bus a device of ours sits on is its
 * own, so the speed changes nothing else. Used by the trial switches {@code ColorSensorSubsystem.fastI2c} and
 * {@code DriveSubsystem.pinpointFastI2c} (mentor, 1 Dec 2026: a colour-sensor read costs about 6.6 ms of the loop at
 * the SDK's default speed).
 */
public final class I2cBusSpeed {

    private I2cBusSpeed() {
    }

    /**
     * Sets {@code device}'s bus to 400 kHz and says what happened, for a health line: "I2C 400 kHz", or why not (not an
     * I2C device of the hub, or a client whose speed cannot be set). Never throws: a device left at the SDK's speed
     * still works.
     */
    public static String fast(Object device) {
        if (!(device instanceof I2cDeviceSynchDevice)) return "I2C speed unchanged (not an I2C device)";
        Object client = ((I2cDeviceSynchDevice<?>) device).getDeviceClient();
        if (!(client instanceof LynxI2cDeviceSynch)) return "I2C speed unchanged (its bus cannot be set)";
        ((LynxI2cDeviceSynch) client).setBusSpeed(LynxI2cDeviceSynch.BusSpeed.FAST_400K);
        return "I2C 400 kHz";
    }
}
