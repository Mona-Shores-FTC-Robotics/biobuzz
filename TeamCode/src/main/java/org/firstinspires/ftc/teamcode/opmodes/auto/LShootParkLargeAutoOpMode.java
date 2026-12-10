package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkLargeAuto;

/**
 * Runs {@link LShootParkLargeAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * the left-start partner to the new R-RightUnderHive, for a robot too big to sit beside its super FLOWER pick (18 in).
 * It fires its preloads (aimed) at "Shoots at" (7.0 s) and leaves at "Leaves at" (10.0 s; simulated, no later than
 * 11 s) for the wall: "Parks" LEFT (y 118, the default, with R-RightUnderHive parking RIGHT) or RIGHT (y 96, with
 * R-RightUnderHive parking LEFT). A volley still feeding at "Leaves at" leaves as it ends, so a slow shooter must
 * start sooner. It is also what we ask such a partner to do.
 */
@Autonomous(name = "L-ShootPark-Large " + LShootParkLargeAuto.SAVED, group = "Auto")
public class LShootParkLargeAutoOpMode extends BuiltAuto {
    public LShootParkLargeAutoOpMode() {
        super(LShootParkLargeAuto.SOURCE, LShootParkLargeAuto.COMMANDS, LShootParkLargeAuto.TRIGGERS,
                LShootParkLargeAuto.DRAWN_FOR, LShootParkLargeAuto::startPose, LShootParkLargeAuto::build,
                LShootParkLargeAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
