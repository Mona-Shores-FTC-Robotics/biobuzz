package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossPlusAuto;

/**
 * Runs {@link RNoCrossPlusAuto}; see its {@code SOURCE} for the drawing. Its name on the Driver Station says
 * "20245 only": it ends on the super FLOWER pick, which 19429 cannot run (mentor, 12 Dec 2026), and nothing in
 * the code stops that robot's drive team from choosing it.
 */
@Autonomous(name = "R-NoCrossPlus (20245 only) " + RNoCrossPlusAuto.SAVED, group = "Auto")
public class RNoCrossPlusAutoOpMode extends BuiltAuto {
    public RNoCrossPlusAutoOpMode() {
        super(RNoCrossPlusAuto.SOURCE, RNoCrossPlusAuto.COMMANDS, RNoCrossPlusAuto.TRIGGERS, RNoCrossPlusAuto.DRAWN_FOR,
                RNoCrossPlusAuto::startPose, RNoCrossPlusAuto::build, RNoCrossPlusAuto.OPTIONS);
    }
}
