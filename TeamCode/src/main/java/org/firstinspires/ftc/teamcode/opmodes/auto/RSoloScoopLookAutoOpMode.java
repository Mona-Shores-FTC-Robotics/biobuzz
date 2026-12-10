package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSoloScoopLookAuto;

/**
 * Runs the R-Solo-Scoop-Look draft ({@link RSoloScoopLookAuto}; see its {@code SOURCE}) beside R-Solo-Scoop,
 * for an A/B on the robot (mentor, 10 Dec 2026: experiment on the scoop Auto, every other Auto locked). It is
 * R-Solo-Scoop with two legs redrawn so the robot faces the way it drives: on 9 Dec 2026 20245 reached 60 to 67 in/s
 * in TeleOp and never more than 35 to 44 in an Auto, where it drove at an angle to its heading on one diagonal pair of
 * wheels. A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Solo-Scoop-Look (draft) " + RSoloScoopLookAuto.SAVED, group = "Auto")
public class RSoloScoopLookAutoOpMode extends BuiltAuto {
    public RSoloScoopLookAutoOpMode() {
        super(RSoloScoopLookAuto.SOURCE, RSoloScoopLookAuto.COMMANDS, RSoloScoopLookAuto.TRIGGERS,
                RSoloScoopLookAuto.DRAWN_FOR, RSoloScoopLookAuto::startPose, RSoloScoopLookAuto::build,
                RSoloScoopLookAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }

    /** As R-Solo-Scoop's: every card runs, so the log shows what the whole plan takes. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
