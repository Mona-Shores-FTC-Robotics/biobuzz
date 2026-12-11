package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RDragatronsWithPartnerAuto;

/**
 * Runs {@link RDragatronsWithPartnerAuto}; see its {@code SOURCE} for the drawing. The right half of the Dragatron pair, beside L-DragatronWallFlower or
 * L-DragatronsScoop (mentor, 10 Dec 2026): preloads at RIGHT, the GARDEN, the GARDEN load at LEFT from
 * DRAG_LEFT_SHOT, the SCORING FLOWER, its load at LEFT if LEFT is still up, else at RIGHT from DRAG_RIGHT_SHOT; park.
 */
@Autonomous(name = "R-DragatronsWithPartner " + RDragatronsWithPartnerAuto.SAVED, group = "Auto")
public class RDragatronsWithPartnerAutoOpMode extends BuiltAuto {
    public RDragatronsWithPartnerAutoOpMode() {
        super(RDragatronsWithPartnerAuto.SOURCE, RDragatronsWithPartnerAuto.COMMANDS, RDragatronsWithPartnerAuto.TRIGGERS, RDragatronsWithPartnerAuto.DRAWN_FOR,
                RDragatronsWithPartnerAuto::startPose, RDragatronsWithPartnerAuto::build, RDragatronsWithPartnerAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
