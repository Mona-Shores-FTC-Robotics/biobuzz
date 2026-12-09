package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPDetourAuto;

/**
 * Runs the R-Solo-3TIP-Detour draft ({@link RSolo3TIPDetourAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Detour (draft) " + RSolo3TIPDetourAuto.SAVED, group = "Auto")
public class RSolo3TIPDetourAutoOpMode extends BuiltAuto {
    public RSolo3TIPDetourAutoOpMode() {
        super(RSolo3TIPDetourAuto.SOURCE, RSolo3TIPDetourAuto.COMMANDS, RSolo3TIPDetourAuto.TRIGGERS, RSolo3TIPDetourAuto.DRAWN_FOR,
                RSolo3TIPDetourAuto::startPose, RSolo3TIPDetourAuto::build, RSolo3TIPDetourAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
