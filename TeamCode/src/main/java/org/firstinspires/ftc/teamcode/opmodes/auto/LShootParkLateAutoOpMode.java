package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LShootParkLateAuto;

/** Runs {@link LShootParkLateAuto}; see its {@code SOURCE} for the drawing. */
@Autonomous(name = "L-ShootParkLate " + LShootParkLateAuto.SAVED, group = "Auto")
public class LShootParkLateAutoOpMode extends BuiltAuto {
    public LShootParkLateAutoOpMode() {
        super(LShootParkLateAuto.SOURCE, LShootParkLateAuto.COMMANDS, LShootParkLateAuto.TRIGGERS, LShootParkLateAuto.DRAWN_FOR,
                LShootParkLateAuto::startPose, LShootParkLateAuto::build, LShootParkLateAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
    }
}
