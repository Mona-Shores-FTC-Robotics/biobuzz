package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RRightUnderHiveAuto;

/**
 * Runs {@link RRightUnderHiveAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * the preloads from the start spot, the GARDEN, then nose first into the corridor under the HIVE so the camera sees
 * whether TIP 1 came. Seen (LEFT up): on up the corridor to the SCORING FLOWER and a super FLOWER pick into LEFT (the
 * GARDEN load and the FLOWER's pieces, 8 in one feed), then park. Not seen in 0.6 s: back down to RIGHT_AUTO_HIVE,
 * the GARDEN load at RIGHT if it is still up, then park. No longer waits for L-RightUnderHive; a partner must be off
 * the left start by about 10 s and park on the wall at y 110 or above.
 */
@Autonomous(name = "R-RightUnderHive " + RRightUnderHiveAuto.SAVED, group = "Auto")
public class RRightUnderHiveAutoOpMode extends BuiltAuto {
    public RRightUnderHiveAutoOpMode() {
        super(RRightUnderHiveAuto.SOURCE, RRightUnderHiveAuto.COMMANDS, RRightUnderHiveAuto.TRIGGERS, RRightUnderHiveAuto.DRAWN_FOR,
                RRightUnderHiveAuto::startPose, RRightUnderHiveAuto::build, RRightUnderHiveAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
