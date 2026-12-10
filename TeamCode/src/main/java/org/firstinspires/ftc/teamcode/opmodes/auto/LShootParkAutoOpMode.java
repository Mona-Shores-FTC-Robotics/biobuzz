package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkAuto;

/**
 * Runs {@link LShootParkAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026): the
 * left-start partner to the new R-RightUnderHive. It waits on the start spot, fires its preloads (aimed) at a fixed
 * time, then leaves at a fixed time for the alliance wall above the LOADING ZONE, bent clear of the SCORING FLOWER,
 * off the start spot before R-RightUnderHive comes up under the HIVE for its super FLOWER pick. Its INIT row "Park":
 * LEFT_HIGH (the default), high on the wall, with R-RightUnderHive on RIGHT_LOW; or RIGHT_LOW, low on the wall, with
 * R-RightUnderHive on LEFT_HIGH. It is also what we ask a left partner to do.
 */
@Autonomous(name = "L-ShootPark " + LShootParkAuto.SAVED, group = "Auto")
public class LShootParkAutoOpMode extends BuiltAuto {
    public LShootParkAutoOpMode() {
        super(LShootParkAuto.SOURCE, LShootParkAuto.COMMANDS, LShootParkAuto.TRIGGERS, LShootParkAuto.DRAWN_FOR,
                LShootParkAuto::startPose, LShootParkAuto::build, LShootParkAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
