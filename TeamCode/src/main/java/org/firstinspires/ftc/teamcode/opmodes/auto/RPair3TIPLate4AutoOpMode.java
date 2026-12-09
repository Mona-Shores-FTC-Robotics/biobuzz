package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RPair3TIPLate4Auto;

/**
 * Runs the R-Pair-3TIP-Late4 draft ({@link RPair3TIPLate4Auto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "R-Pair-3TIP-Late4 (draft) " + RPair3TIPLate4Auto.SAVED, group = "Auto")
public class RPair3TIPLate4AutoOpMode extends BuiltAuto {
    public RPair3TIPLate4AutoOpMode() {
        super(RPair3TIPLate4Auto.SOURCE, RPair3TIPLate4Auto.COMMANDS, RPair3TIPLate4Auto.TRIGGERS, RPair3TIPLate4Auto.DRAWN_FOR,
                RPair3TIPLate4Auto::startPose, RPair3TIPLate4Auto::build, RPair3TIPLate4Auto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
