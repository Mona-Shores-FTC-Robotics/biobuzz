package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSoloScoopAuto;

/**
 * Runs {@link RSoloScoopAuto}; see its {@code SOURCE} for the drawing. R-Solo's start and first two stops, the super
 * FLOWER pick for TIP 2, the GARDEN, then the GARDEN load at RIGHT, a scoop of TIP 1's spill along the audience wall
 * and a last volley. No camera look at RIGHT: from the spot off the GARDEN the camera has one of RIGHT's tags in
 * frame, the HIVE needs two, and on 9 Dec (18:46, 18:54) the look read "not up" with TIP 2 in and sent the GARDEN
 * load back to a LEFT that was down. TIP 2's save is the human player's NECTAR in the lane. To try on the robot
 * beside R-Solo (mentor, 9 Dec 2026). It runs without the endgame guard, so every card runs and nothing parks it for
 * time: the Driver Station says so in INIT.
 */
@Autonomous(name = "R-Solo-Scoop " + RSoloScoopAuto.SAVED, group = "Auto")
public class RSoloScoopAutoOpMode extends BuiltAuto {
    public RSoloScoopAutoOpMode() {
        super(RSoloScoopAuto.SOURCE, RSoloScoopAuto.COMMANDS, RSoloScoopAuto.TRIGGERS, RSoloScoopAuto.DRAWN_FOR,
                RSoloScoopAuto::startPose, RSoloScoopAuto::build, RSoloScoopAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }

    /** To try its whole plan, the scoop and its last volley included (mentor, 9 Dec 2026). */
    @Override
    protected boolean guarded() {
        return false;
    }
}
