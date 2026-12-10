package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LLeftUnderHiveGardenAuto;

/** Runs {@link LLeftUnderHiveGardenAuto}; see its {@code SOURCE} for the drawing. One half of the LeftUnderHive pair (L goes under the HIVE): run it only beside R-LeftUnderHive. */
@Autonomous(name = "L-LeftUnderHiveGarden " + LLeftUnderHiveGardenAuto.SAVED, group = "Auto")
public class LLeftUnderHiveGardenAutoOpMode extends BuiltAuto {
    public LLeftUnderHiveGardenAutoOpMode() {
        super(LLeftUnderHiveGardenAuto.SOURCE, LLeftUnderHiveGardenAuto.COMMANDS, LLeftUnderHiveGardenAuto.TRIGGERS, LLeftUnderHiveGardenAuto.DRAWN_FOR,
                LLeftUnderHiveGardenAuto::startPose, LLeftUnderHiveGardenAuto::build, LLeftUnderHiveGardenAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
