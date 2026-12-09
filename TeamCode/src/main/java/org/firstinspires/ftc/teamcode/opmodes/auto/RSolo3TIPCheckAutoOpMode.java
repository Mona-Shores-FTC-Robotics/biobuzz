package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPCheckAuto;

/**
 * Runs the R-Solo-3TIP-Check draft ({@link RSolo3TIPCheckAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Check (draft) " + RSolo3TIPCheckAuto.SAVED, group = "Auto")
public class RSolo3TIPCheckAutoOpMode extends BuiltAuto {
    public RSolo3TIPCheckAutoOpMode() {
        super(RSolo3TIPCheckAuto.SOURCE, RSolo3TIPCheckAuto.COMMANDS, RSolo3TIPCheckAuto.TRIGGERS, RSolo3TIPCheckAuto.DRAWN_FOR,
                RSolo3TIPCheckAuto::startPose, RSolo3TIPCheckAuto::build, RSolo3TIPCheckAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
