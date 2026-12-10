package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkNormalAuto;

/**
 * Runs {@link LShootParkNormalAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * the left-start partner to the new R-RightUnderHive, for a robot of 16.5 in or less. It sits on the start spot, fires
 * its preloads (aimed) at "Shoots at" (7.0 s), stays there while R-RightUnderHive makes its super FLOWER pick beside it,
 * and leaves at "Leaves at" (23.0 s) for the wall: "Parks" LEFT (y 118, the default, with R-RightUnderHive parking
 * RIGHT) or RIGHT (y 96, round a robot parked high, with R-RightUnderHive parking LEFT). It fits beside the super pick
 * only with the pick 2 in left of centre ({@code FlowerPicker.push.autoEndWallRightIn} -2: 17.6 in of room; centred
 * there are 15.6, doc/robot-todo.md row 15). It is also what we ask such a partner to do.
 */
@Autonomous(name = "L-ShootPark-Normal " + LShootParkNormalAuto.SAVED, group = "Auto")
public class LShootParkNormalAutoOpMode extends BuiltAuto {
    public LShootParkNormalAutoOpMode() {
        super(LShootParkNormalAuto.SOURCE, LShootParkNormalAuto.COMMANDS, LShootParkNormalAuto.TRIGGERS,
                LShootParkNormalAuto.DRAWN_FOR, LShootParkNormalAuto::startPose, LShootParkNormalAuto::build,
                LShootParkNormalAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
