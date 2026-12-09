package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSolo3TIPZoneAuto;

/**
 * Runs the R-Solo-3TIP-Zone draft ({@link RSolo3TIPZoneAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-3TIP-Zone (draft) " + RSolo3TIPZoneAuto.SAVED, group = "Auto")
public class RSolo3TIPZoneAutoOpMode extends BuiltAuto {
    public RSolo3TIPZoneAutoOpMode() {
        super(RSolo3TIPZoneAuto.SOURCE, RSolo3TIPZoneAuto.COMMANDS, RSolo3TIPZoneAuto.TRIGGERS, RSolo3TIPZoneAuto.DRAWN_FOR,
                RSolo3TIPZoneAuto::startPose, RSolo3TIPZoneAuto::build, RSolo3TIPZoneAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
