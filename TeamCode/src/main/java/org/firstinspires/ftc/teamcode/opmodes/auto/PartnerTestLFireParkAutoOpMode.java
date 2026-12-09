package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.PartnerTestLFireParkAuto;

/**
 * One of our robots standing in for a parked partner ({@link PartnerTestLFireParkAuto}; see its {@code SOURCE}): it sits on
 * its start, fires its four preloads with the turret at the second set in INIT, and nothing else, so the other
 * robot's three-TIP draft can be tried beside it. A test branch only: a stand-in has no OpMode on master.
 */
@Autonomous(name = "Partner test LEFT: fire on the clock, park 27 s " + PartnerTestLFireParkAuto.SAVED, group = "Auto")
public class PartnerTestLFireParkAutoOpMode extends BuiltAuto {
    public PartnerTestLFireParkAutoOpMode() {
        super(PartnerTestLFireParkAuto.SOURCE, PartnerTestLFireParkAuto.COMMANDS, PartnerTestLFireParkAuto.TRIGGERS, PartnerTestLFireParkAuto.DRAWN_FOR,
                PartnerTestLFireParkAuto::startPose, PartnerTestLFireParkAuto::build, PartnerTestLFireParkAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
