package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPLeanAuto;

/**
 * Runs the R-Solo-3TIP-Lean draft ({@link RSolo3TIPLeanAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Lean (draft) " + RSolo3TIPLeanAuto.SAVED, group = "Auto")
public class RSolo3TIPLeanAutoOpMode extends BuiltAuto {
    public RSolo3TIPLeanAutoOpMode() {
        super(RSolo3TIPLeanAuto.SOURCE, RSolo3TIPLeanAuto.COMMANDS, RSolo3TIPLeanAuto.TRIGGERS, RSolo3TIPLeanAuto.DRAWN_FOR,
                RSolo3TIPLeanAuto::startPose, RSolo3TIPLeanAuto::build, RSolo3TIPLeanAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
