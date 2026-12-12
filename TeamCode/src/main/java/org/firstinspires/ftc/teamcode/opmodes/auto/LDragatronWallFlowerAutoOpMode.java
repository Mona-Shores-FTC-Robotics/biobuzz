package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LDragatronWallFlowerAuto;

/**
 * Runs {@link LDragatronWallFlowerAuto}; see its {@code SOURCE} for the drawing. Left beside R-DragatronsWithPartner (mentor, 10 Dec 2026): waits facing
 * the HIVE for TIP 1, then the human player's NECTAR and its preloads at LEFT, under the HIVE to the WALL FLOWER, its
 * load at RIGHT from RIGHT_50 if RIGHT is up by 23 s, and a park under the HIVE to LEFT_PARK. It runs without the
 * endgame guard, pieces first (mentor, 12 Dec 2026: for playoffs, where no ranking point rides on the park), so
 * every card runs and nothing parks it for time: only its drawn parks park it, and the Driver Station says so in INIT.
 */
@Autonomous(name = "L-DragatronWallFlower " + LDragatronWallFlowerAuto.SAVED, group = "Auto")
public class LDragatronWallFlowerAutoOpMode extends BuiltAuto {
    public LDragatronWallFlowerAutoOpMode() {
        super(LDragatronWallFlowerAuto.SOURCE, LDragatronWallFlowerAuto.COMMANDS, LDragatronWallFlowerAuto.TRIGGERS, LDragatronWallFlowerAuto.DRAWN_FOR,
                LDragatronWallFlowerAuto::startPose, LDragatronWallFlowerAuto::build, LDragatronWallFlowerAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }

    /** Pieces in before the park: nothing parks it for time, only its drawn parks (mentor, 12 Dec 2026). */
    @Override
    protected boolean guarded() {
        return false;
    }

    /** Its match plan for playoffs, not practice, so the Driver Station shows it as plain status. */
    @Override
    protected boolean piecesFirst() {
        return true;
    }
}
