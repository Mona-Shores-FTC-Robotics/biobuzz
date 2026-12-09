package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LPair3TIPFirstAuto;

/**
 * Runs the L-Pair-3TIP-First draft ({@link LPair3TIPFirstAuto}; see its {@code SOURCE}) for a test on the robot.
 * A test branch only: a draft has no competition OpMode on master.
 */
@Autonomous(name = "L-Pair-3TIP-First (draft) " + LPair3TIPFirstAuto.SAVED, group = "Auto")
public class LPair3TIPFirstAutoOpMode extends BuiltAuto {
    public LPair3TIPFirstAutoOpMode() {
        super(LPair3TIPFirstAuto.SOURCE, LPair3TIPFirstAuto.COMMANDS, LPair3TIPFirstAuto.TRIGGERS, LPair3TIPFirstAuto.DRAWN_FOR,
                LPair3TIPFirstAuto::startPose, LPair3TIPFirstAuto::build, LPair3TIPFirstAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** A draft under test: every card runs, so the log shows what the whole plan takes. Never on master. */
    @Override
    protected boolean guarded() {
        return false;
    }
}
