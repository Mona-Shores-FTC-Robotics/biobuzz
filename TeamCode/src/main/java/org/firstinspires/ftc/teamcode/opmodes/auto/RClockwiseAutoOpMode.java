package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RClockwiseAuto;

/** Runs {@link RClockwiseAuto}; see its {@code SOURCE} for the drawing. Retired: frozen and @Disabled, so the Driver Station does not list it (mentor, 4 Dec 2026); delete @Disabled to run it again. One half of the Clockwise pair: run it only beside L-Clockwise. */
@Disabled
@Autonomous(name = "R-Clockwise " + RClockwiseAuto.SAVED, group = "Auto")
public class RClockwiseAutoOpMode extends BuiltAuto {
    public RClockwiseAutoOpMode() {
        super(RClockwiseAuto.SOURCE, RClockwiseAuto.COMMANDS, RClockwiseAuto.TRIGGERS, RClockwiseAuto.DRAWN_FOR,
                RClockwiseAuto::startPose, RClockwiseAuto::build, RClockwiseAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
