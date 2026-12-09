package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RTip2ShootParkAuto;

/** Runs {@link RTip2ShootParkAuto}; see its {@code SOURCE} for the drawing. */
@Autonomous(name = "R-Tip2ShootPark " + RTip2ShootParkAuto.SAVED, group = "Auto")
public class RTip2ShootParkAutoOpMode extends BuiltAuto {
    public RTip2ShootParkAutoOpMode() {
        super(RTip2ShootParkAuto.SOURCE, RTip2ShootParkAuto.COMMANDS, RTip2ShootParkAuto.TRIGGERS, RTip2ShootParkAuto.DRAWN_FOR,
                RTip2ShootParkAuto::startPose, RTip2ShootParkAuto::build, RTip2ShootParkAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
