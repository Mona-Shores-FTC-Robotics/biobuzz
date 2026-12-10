package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootHideParkAuto;

/**
 * Runs {@link LShootHideParkAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * a left-start partner that fires its preloads (aimed) from the start at "Shoots at" (7.0 s), drives straight down under
 * the HIVE to L_HIVE_HIDE (60.5, 80) and sits there, then leaves at "Leaves at" (27.0 s) for the wall: "Parks" LEFT
 * (y 118, the default) or RIGHT (y 96). It hides in the corridor R-RightUnderHive drives up when TIP 1 lands, so it is
 * not a partner for that Auto; beside R-NoCross, R-LeftUnderHive and R-Solo-Scoop it is clear when it parks LEFT.
 */
@Autonomous(name = "L-ShootHidePark " + LShootHideParkAuto.SAVED, group = "Auto")
public class LShootHideParkAutoOpMode extends BuiltAuto {
    public LShootHideParkAutoOpMode() {
        super(LShootHideParkAuto.SOURCE, LShootHideParkAuto.COMMANDS, LShootHideParkAuto.TRIGGERS,
                LShootHideParkAuto.DRAWN_FOR, LShootHideParkAuto::startPose, LShootHideParkAuto::build,
                LShootHideParkAuto.OPTIONS, Endgame.TIPS_FIRST_ONLY);
    }
}
