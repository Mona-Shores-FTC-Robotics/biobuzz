package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RGardenWallFlowerAuto;

/**
 * Runs {@link RGardenWallFlowerAuto}; see its {@code SOURCE} for the drawing. Two of our volleys at LEFT, either
 * side of a slow left-start partner's own (mentor, 12 Dec 2026): preloads at RIGHT, the GARDEN load at LEFT from
 * LEFT_AUTO_OFFSET, back down for the WALL FLOWER, that load at LEFT too, then the park. It never goes to the
 * SCORING FLOWER, where such a partner stands.
 */
@Autonomous(name = "R-GardenWallFlower " + RGardenWallFlowerAuto.SAVED, group = "Auto")
public class RGardenWallFlowerAutoOpMode extends BuiltAuto {
    public RGardenWallFlowerAutoOpMode() {
        super(RGardenWallFlowerAuto.SOURCE, RGardenWallFlowerAuto.COMMANDS, RGardenWallFlowerAuto.TRIGGERS, RGardenWallFlowerAuto.DRAWN_FOR,
                RGardenWallFlowerAuto::startPose, RGardenWallFlowerAuto::build, RGardenWallFlowerAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
