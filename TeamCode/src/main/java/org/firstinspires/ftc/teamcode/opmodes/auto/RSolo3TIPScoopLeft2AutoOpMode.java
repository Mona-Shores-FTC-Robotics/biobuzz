package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPScoopLeft2Auto;

/**
 * Runs the R-Solo-3TIP-Scoop-Left2 draft ({@link RSolo3TIPScoopLeft2Auto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "3TIP-B Scoop 2 in left, partner fires LEFT (draft) " + RSolo3TIPScoopLeft2Auto.SAVED, group = "Auto")
public class RSolo3TIPScoopLeft2AutoOpMode extends BuiltAuto {
    public RSolo3TIPScoopLeft2AutoOpMode() {
        super(RSolo3TIPScoopLeft2Auto.SOURCE, RSolo3TIPScoopLeft2Auto.COMMANDS, RSolo3TIPScoopLeft2Auto.TRIGGERS, RSolo3TIPScoopLeft2Auto.DRAWN_FOR,
                RSolo3TIPScoopLeft2Auto::startPose, RSolo3TIPScoopLeft2Auto::build, RSolo3TIPScoopLeft2Auto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
