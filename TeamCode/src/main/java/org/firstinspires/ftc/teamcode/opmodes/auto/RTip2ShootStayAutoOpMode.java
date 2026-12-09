package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RTip2ShootStayAuto;

/** Runs {@link RTip2ShootStayAuto}; see its {@code SOURCE} for the drawing. */
@Autonomous(name = "R-Tip2ShootStay " + RTip2ShootStayAuto.SAVED, group = "Auto")
public class RTip2ShootStayAutoOpMode extends BuiltAuto {
    public RTip2ShootStayAutoOpMode() {
        super(RTip2ShootStayAuto.SOURCE, RTip2ShootStayAuto.COMMANDS, RTip2ShootStayAuto.TRIGGERS, RTip2ShootStayAuto.DRAWN_FOR,
                RTip2ShootStayAuto::startPose, RTip2ShootStayAuto::build, RTip2ShootStayAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
