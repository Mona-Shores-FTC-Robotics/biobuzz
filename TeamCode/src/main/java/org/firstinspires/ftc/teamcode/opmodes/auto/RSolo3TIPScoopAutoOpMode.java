package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPScoopAuto;

/**
 * Runs the R-Solo-3TIP-Scoop draft ({@link RSolo3TIPScoopAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Scoop (draft) " + RSolo3TIPScoopAuto.SAVED, group = "Auto")
public class RSolo3TIPScoopAutoOpMode extends BuiltAuto {
    public RSolo3TIPScoopAutoOpMode() {
        super(RSolo3TIPScoopAuto.SOURCE, RSolo3TIPScoopAuto.COMMANDS, RSolo3TIPScoopAuto.TRIGGERS, RSolo3TIPScoopAuto.DRAWN_FOR,
                RSolo3TIPScoopAuto::startPose, RSolo3TIPScoopAuto::build, RSolo3TIPScoopAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
