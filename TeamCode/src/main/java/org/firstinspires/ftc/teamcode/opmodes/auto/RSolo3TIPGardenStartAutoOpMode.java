package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPGardenStartAuto;

/**
 * Runs the R-Solo-3TIP-GardenStart draft ({@link RSolo3TIPGardenStartAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "3TIP-C GardenStart, partner fires RIGHT (draft) " + RSolo3TIPGardenStartAuto.SAVED, group = "Auto")
public class RSolo3TIPGardenStartAutoOpMode extends BuiltAuto {
    public RSolo3TIPGardenStartAutoOpMode() {
        super(RSolo3TIPGardenStartAuto.SOURCE, RSolo3TIPGardenStartAuto.COMMANDS, RSolo3TIPGardenStartAuto.TRIGGERS, RSolo3TIPGardenStartAuto.DRAWN_FOR,
                RSolo3TIPGardenStartAuto::startPose, RSolo3TIPGardenStartAuto::build, RSolo3TIPGardenStartAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
