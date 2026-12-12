package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossPlusAuto;

/** Runs {@link RNoCrossPlusAuto}; see its {@code SOURCE} for the drawing. */
@Autonomous(name = "R-NoCrossPlus " + RNoCrossPlusAuto.SAVED, group = "Auto")
public class RNoCrossPlusAutoOpMode extends BuiltAuto {
    public RNoCrossPlusAutoOpMode() {
        super(RNoCrossPlusAuto.SOURCE, RNoCrossPlusAuto.COMMANDS, RNoCrossPlusAuto.TRIGGERS, RNoCrossPlusAuto.DRAWN_FOR,
                RNoCrossPlusAuto::startPose, RNoCrossPlusAuto::build, RNoCrossPlusAuto.OPTIONS);
    }
}
