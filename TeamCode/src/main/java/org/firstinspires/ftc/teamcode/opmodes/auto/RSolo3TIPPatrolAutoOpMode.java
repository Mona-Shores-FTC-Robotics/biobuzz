package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPPatrolAuto;

/**
 * Runs the R-Solo-3TIP-Patrol draft ({@link RSolo3TIPPatrolAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Patrol (draft) " + RSolo3TIPPatrolAuto.SAVED, group = "Auto")
public class RSolo3TIPPatrolAutoOpMode extends BuiltAuto {
    public RSolo3TIPPatrolAutoOpMode() {
        super(RSolo3TIPPatrolAuto.SOURCE, RSolo3TIPPatrolAuto.COMMANDS, RSolo3TIPPatrolAuto.TRIGGERS, RSolo3TIPPatrolAuto.DRAWN_FOR,
                RSolo3TIPPatrolAuto::startPose, RSolo3TIPPatrolAuto::build, RSolo3TIPPatrolAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
