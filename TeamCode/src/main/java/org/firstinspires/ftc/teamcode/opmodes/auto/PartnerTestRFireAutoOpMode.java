package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.PartnerTestRFireAuto;

/**
 * One of our robots standing in for a parked partner ({@link PartnerTestRFireAuto}; see its {@code SOURCE}): it sits on
 * its start, fires its four preloads with the turret at the second set in INIT, and nothing else, so the other
 * robot's three-TIP draft can be tried beside it. A test branch only: a stand-in has no OpMode on master.
 */
@Autonomous(name = "Partner test RIGHT: fire on the clock, stay " + PartnerTestRFireAuto.SAVED, group = "Auto")
public class PartnerTestRFireAutoOpMode extends BuiltAuto {
    public PartnerTestRFireAutoOpMode() {
        super(PartnerTestRFireAuto.SOURCE, PartnerTestRFireAuto.COMMANDS, PartnerTestRFireAuto.TRIGGERS, PartnerTestRFireAuto.DRAWN_FOR,
                PartnerTestRFireAuto::startPose, PartnerTestRFireAuto::build, PartnerTestRFireAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
