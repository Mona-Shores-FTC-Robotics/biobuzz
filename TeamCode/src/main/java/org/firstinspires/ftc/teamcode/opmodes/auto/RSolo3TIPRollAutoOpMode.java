package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPRollAuto;

/**
 * Runs the R-Solo-3TIP-Roll draft ({@link RSolo3TIPRollAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Roll (draft) " + RSolo3TIPRollAuto.SAVED, group = "Auto")
public class RSolo3TIPRollAutoOpMode extends BuiltAuto {
    public RSolo3TIPRollAutoOpMode() {
        super(RSolo3TIPRollAuto.SOURCE, RSolo3TIPRollAuto.COMMANDS, RSolo3TIPRollAuto.TRIGGERS, RSolo3TIPRollAuto.DRAWN_FOR,
                RSolo3TIPRollAuto::startPose, RSolo3TIPRollAuto::build, RSolo3TIPRollAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
