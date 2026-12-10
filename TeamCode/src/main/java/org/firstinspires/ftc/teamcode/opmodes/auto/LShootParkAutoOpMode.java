package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkAuto;

/**
 * Runs {@link LShootParkAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026): the
 * left-start partner to the new R-RightUnderHive. It waits on the start spot, fires its preloads (aimed) at a fixed
 * time, then leaves at a fixed time for the alliance wall above the LOADING ZONE, bent clear of the SCORING FLOWER,
 * off the start spot before R-RightUnderHive comes up under the HIVE for its super FLOWER pick. Its INIT row "Parks":
 * LEFT (the default, y 118) with R-RightUnderHive parking RIGHT; or RIGHT (y 96) with R-RightUnderHive parking LEFT.
 * Two INIT times: "Shoots at" (7.0 s, after TIP 1 is surely in) and "Leaves at" (10.0 s; simulated, it must be off the
 * start spot by 11.5 s; a volley still feeding then leaves as it ends). It is also what we ask a left partner to do.
 */
@Autonomous(name = "L-ShootPark " + LShootParkAuto.SAVED, group = "Auto")
public class LShootParkAutoOpMode extends BuiltAuto {
    public LShootParkAutoOpMode() {
        super(LShootParkAuto.SOURCE, LShootParkAuto.COMMANDS, LShootParkAuto.TRIGGERS, LShootParkAuto.DRAWN_FOR,
                LShootParkAuto::startPose, LShootParkAuto::build, LShootParkAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
