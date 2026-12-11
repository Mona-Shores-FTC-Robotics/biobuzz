package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LDragatronsScoopAuto;

/**
 * Runs {@link LDragatronsScoopAuto}; see its {@code SOURCE} for the drawing. Left beside R-DragatronsWithPartner (mentor, 10 Dec 2026): as
 * L-DragatronWallFlower to TIP 1's NECTAR, then under the HIVE to sweep TIP 1's spill along the audience wall.
 */
@Autonomous(name = "L-DragatronsScoop " + LDragatronsScoopAuto.SAVED, group = "Auto")
public class LDragatronsScoopAutoOpMode extends BuiltAuto {
    public LDragatronsScoopAutoOpMode() {
        super(LDragatronsScoopAuto.SOURCE, LDragatronsScoopAuto.COMMANDS, LDragatronsScoopAuto.TRIGGERS, LDragatronsScoopAuto.DRAWN_FOR,
                LDragatronsScoopAuto::startPose, LDragatronsScoopAuto::build, LDragatronsScoopAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
