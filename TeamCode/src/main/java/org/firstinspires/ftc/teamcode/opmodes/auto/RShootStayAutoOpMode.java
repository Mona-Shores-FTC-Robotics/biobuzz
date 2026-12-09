package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RShootStayAuto;

/** Runs {@link RShootStayAuto}; see its {@code SOURCE} for the drawing. */
@Autonomous(name = "R-ShootStay " + RShootStayAuto.SAVED, group = "Auto")
public class RShootStayAutoOpMode extends BuiltAuto {
    public RShootStayAutoOpMode() {
        super(RShootStayAuto.SOURCE, RShootStayAuto.COMMANDS, RShootStayAuto.TRIGGERS, RShootStayAuto.DRAWN_FOR,
                RShootStayAuto::startPose, RShootStayAuto::build, RShootStayAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
