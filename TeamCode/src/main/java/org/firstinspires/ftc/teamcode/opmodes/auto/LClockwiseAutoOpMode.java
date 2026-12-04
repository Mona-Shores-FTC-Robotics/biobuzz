package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LClockwiseAuto;

/** Runs {@link LClockwiseAuto}; see its {@code SOURCE} for the drawing. Retired: frozen and @Disabled, so the Driver Station does not list it (mentor, 4 Dec 2026); delete @Disabled to run it again. One half of the Clockwise pair: run it only beside R-Clockwise. */
@Disabled
@Autonomous(name = "L-Clockwise " + LClockwiseAuto.SAVED, group = "Auto")
public class LClockwiseAutoOpMode extends BuiltAuto {
    public LClockwiseAutoOpMode() {
        super(LClockwiseAuto.SOURCE, LClockwiseAuto.COMMANDS, LClockwiseAuto.TRIGGERS, LClockwiseAuto.DRAWN_FOR,
                LClockwiseAuto::startPose, LClockwiseAuto::build, LClockwiseAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
