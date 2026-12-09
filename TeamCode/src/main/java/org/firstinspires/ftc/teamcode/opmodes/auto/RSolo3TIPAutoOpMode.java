package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPAuto;

/**
 * Runs the R-Solo-3TIP draft ({@link RSolo3TIPAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP (draft) " + RSolo3TIPAuto.SAVED, group = "Auto")
public class RSolo3TIPAutoOpMode extends BuiltAuto {
    public RSolo3TIPAutoOpMode() {
        super(RSolo3TIPAuto.SOURCE, RSolo3TIPAuto.COMMANDS, RSolo3TIPAuto.TRIGGERS, RSolo3TIPAuto.DRAWN_FOR,
                RSolo3TIPAuto::startPose, RSolo3TIPAuto::build, RSolo3TIPAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
