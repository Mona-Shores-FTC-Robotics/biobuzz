package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RRightUnderHiveAuto;

/**
 * Runs {@link RRightUnderHiveAuto}; see its {@code SOURCE} for the drawing. StatesAutoExperiment (mentor, 10 Dec 2026):
 * the preloads from the start spot, the GARDEN, then nose first into the corridor under the HIVE so the camera sees
 * whether TIP 1 came, checked at the corridor's foot (R_HIVE_LOOK) where the turn slows it anyway. Seen (LEFT up): on up
 * the corridor, tangential, into the SCORING FLOWER from below and a super FLOWER pick into LEFT (the
 * GARDEN load and the FLOWER's pieces, 8 in one feed). Not seen in 0.6 s: back down to RIGHT_AUTO_HIVE, the GARDEN
 * load at RIGHT if it is still up. The INIT row "Park" says where we park: RIGHT_LOW (the default: after the super
 * pick the WALL FLOWER, then low on the wall at RIGHT_PARK_WALL; the left partner parks high, L-ShootPark LEFT_HIGH)
 * or LEFT_HIGH (high on the wall at LEFT_PARK; the partner parks low, L-ShootPark RIGHT_LOW). No longer waits for
 * L-RightUnderHive; a left partner must be off its start spot by about 10 s.
 */
@Autonomous(name = "R-RightUnderHive " + RRightUnderHiveAuto.SAVED, group = "Auto")
public class RRightUnderHiveAutoOpMode extends BuiltAuto {
    public RRightUnderHiveAutoOpMode() {
        super(RRightUnderHiveAuto.SOURCE, RRightUnderHiveAuto.COMMANDS, RRightUnderHiveAuto.TRIGGERS, RRightUnderHiveAuto.DRAWN_FOR,
                RRightUnderHiveAuto::startPose, RRightUnderHiveAuto::build, RRightUnderHiveAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
