package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RDragatronsCornerAuto;

/**
 * Runs {@link RDragatronsCornerAuto}; see its {@code SOURCE} for the drawing. R-Dragatrons beside a partner that
 * only parks, its 4 POLLEN staged by the scoring-table corner (mentor, 10 Dec 2026): preloads at RIGHT, LEFT from
 * LEFT_AUTO_OFFSET once TIP 1 is in, the partner's POLLEN by CornerGather, the super FLOWER pick, a park in the
 * LOADING ZONE for the human player's NECTAR; with TIP 1 missed, back down reversed to fix it at RIGHT first.
 */
@Autonomous(name = "R-DragatronsCorner " + RDragatronsCornerAuto.SAVED, group = "Auto")
public class RDragatronsCornerAutoOpMode extends BuiltAuto {
    public RDragatronsCornerAutoOpMode() {
        super(RDragatronsCornerAuto.SOURCE, RDragatronsCornerAuto.COMMANDS, RDragatronsCornerAuto.TRIGGERS, RDragatronsCornerAuto.DRAWN_FOR,
                RDragatronsCornerAuto::startPose, RDragatronsCornerAuto::build, RDragatronsCornerAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
