package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkSmallAuto;

/**
 * Runs {@link LShootParkSmallAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * L-ShootPark-Normal for a robot about 14 in wide. It sits on the start spot, fires its preloads (aimed) at "Shoots at"
 * (7.0 s), stays there while R-RightUnderHive makes its super FLOWER pick beside it, and leaves at "Leaves at" (23.0 s)
 * for the wall: "Parks" LEFT (y 118, the default) or RIGHT (y 96). Beside the super pick centred it is about 0.1 in
 * from touching in the preview, so it still wants the pick 2 in left of centre ({@code FlowerPicker.push.autoEndWallRightIn}
 * -2), as L-ShootPark-Normal does; there it has about 2 in to spare.
 */
@Autonomous(name = "L-ShootPark-Small " + LShootParkSmallAuto.SAVED, group = "Auto")
public class LShootParkSmallAutoOpMode extends BuiltAuto {
    public LShootParkSmallAutoOpMode() {
        super(LShootParkSmallAuto.SOURCE, LShootParkSmallAuto.COMMANDS, LShootParkSmallAuto.TRIGGERS,
                LShootParkSmallAuto.DRAWN_FOR, LShootParkSmallAuto::startPose, LShootParkSmallAuto::build,
                LShootParkSmallAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
