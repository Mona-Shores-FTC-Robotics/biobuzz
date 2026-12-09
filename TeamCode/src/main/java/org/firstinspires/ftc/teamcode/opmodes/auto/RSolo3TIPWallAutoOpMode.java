package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPWallAuto;

/**
 * Runs the R-Solo-3TIP-Wall draft ({@link RSolo3TIPWallAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Wall (draft) " + RSolo3TIPWallAuto.SAVED, group = "Auto")
public class RSolo3TIPWallAutoOpMode extends BuiltAuto {
    public RSolo3TIPWallAutoOpMode() {
        super(RSolo3TIPWallAuto.SOURCE, RSolo3TIPWallAuto.COMMANDS, RSolo3TIPWallAuto.TRIGGERS, RSolo3TIPWallAuto.DRAWN_FOR,
                RSolo3TIPWallAuto::startPose, RSolo3TIPWallAuto::build, RSolo3TIPWallAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
