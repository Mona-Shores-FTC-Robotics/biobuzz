package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RRightUnderHiveAuto;

/**
 * Runs {@link RRightUnderHiveAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * the preloads from the start spot, the GARDEN, then nose first into the corridor under the HIVE so the camera sees
 * whether TIP 1 came, checked at the corridor's foot (R_HIVE_LOOK) where the turn slows it anyway. Seen (LEFT up): on up
 * the corridor, tangential, into the SCORING FLOWER from below and a super FLOWER pick into LEFT (the
 * GARDEN load and the FLOWER's pieces, 8 in one feed). Not seen in 0.6 s: back down to RIGHT_AUTO_HIVE, the GARDEN
 * load at RIGHT if it is still up. The INIT row "Parks" says where we park, as the drive team sees it: RIGHT (the
 * default: after the super pick the WALL FLOWER, then RIGHT_PARK_WALL; the left partner parks LEFT) or LEFT
 * (LEFT_PARK; the partner parks RIGHT). No longer waits for L-RightUnderHive. Its left partners, as stand-ins in
 * TeamCode/autos/partners/: Launch-Park-Large (an 18 in robot, off its start by about 11 s), Launch-Park-Normal
 * (16.5 in or less) and Launch-Park-Small (14 in wide), which sit on their start until 23 s beside the super pick and
 * need the pick 2 in left of centre.
 */
@Autonomous(name = "R-RightUnderHive " + RRightUnderHiveAuto.SAVED, group = "Auto")
public class RRightUnderHiveAutoOpMode extends BuiltAuto {
    public RRightUnderHiveAutoOpMode() {
        super(RRightUnderHiveAuto.SOURCE, RRightUnderHiveAuto.COMMANDS, RRightUnderHiveAuto.TRIGGERS, RRightUnderHiveAuto.DRAWN_FOR,
                RRightUnderHiveAuto::startPose, RRightUnderHiveAuto::build, RRightUnderHiveAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
