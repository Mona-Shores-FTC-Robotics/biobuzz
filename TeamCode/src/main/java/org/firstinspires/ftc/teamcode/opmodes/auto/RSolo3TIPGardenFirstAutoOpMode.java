package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPGardenFirstAuto;

/**
 * Runs the R-Solo-3TIP-GardenFirst draft ({@link RSolo3TIPGardenFirstAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-GardenFirst (draft) " + RSolo3TIPGardenFirstAuto.SAVED, group = "Auto")
public class RSolo3TIPGardenFirstAutoOpMode extends BuiltAuto {
    public RSolo3TIPGardenFirstAutoOpMode() {
        super(RSolo3TIPGardenFirstAuto.SOURCE, RSolo3TIPGardenFirstAuto.COMMANDS, RSolo3TIPGardenFirstAuto.TRIGGERS, RSolo3TIPGardenFirstAuto.DRAWN_FOR,
                RSolo3TIPGardenFirstAuto::startPose, RSolo3TIPGardenFirstAuto::build, RSolo3TIPGardenFirstAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
