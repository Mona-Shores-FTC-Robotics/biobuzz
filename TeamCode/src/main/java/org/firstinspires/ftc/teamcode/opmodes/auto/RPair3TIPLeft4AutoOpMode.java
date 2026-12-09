package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RPair3TIPLeft4Auto;

/**
 * Runs the R-Pair-3TIP-Left4 draft ({@link RPair3TIPLeft4Auto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Pair-3TIP-Left4 (draft) " + RPair3TIPLeft4Auto.SAVED, group = "Auto")
public class RPair3TIPLeft4AutoOpMode extends BuiltAuto {
    public RPair3TIPLeft4AutoOpMode() {
        super(RPair3TIPLeft4Auto.SOURCE, RPair3TIPLeft4Auto.COMMANDS, RPair3TIPLeft4Auto.TRIGGERS, RPair3TIPLeft4Auto.DRAWN_FOR,
                RPair3TIPLeft4Auto::startPose, RPair3TIPLeft4Auto::build, RPair3TIPLeft4Auto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
