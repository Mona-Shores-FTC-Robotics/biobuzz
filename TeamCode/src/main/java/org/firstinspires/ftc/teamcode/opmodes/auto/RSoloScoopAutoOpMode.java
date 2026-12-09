package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSoloScoopAuto;

/**
 * Runs {@link RSoloScoopAuto}; see its {@code SOURCE} for the drawing. R-Solo's start and first two stops, the super
 * FLOWER pick for TIP 2, the GARDEN, a look at RIGHT (up: the GARDEN load there, then a scoop of TIP 1's spill along
 * the audience wall and a last volley; not up: the GARDEN load back to LEFT to finish TIP 2). To try on the robot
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
