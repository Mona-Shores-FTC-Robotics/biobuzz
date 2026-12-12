package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossAuto;

/**
 * Runs {@link RNoCrossAuto}; see its {@code SOURCE} for the drawing. Set to wait for the partner's TIP 2 as long
 * as a volley still fits (mentor, 12 Dec 2026, States day 2: a TIP that came just after the wait gave up, and the
 * robot parked with its load). Its wait for TIP 2 starts at {@link #WAIT_FOR_TIP_2_S} in place of the drawing's
 * 20 s, still a row of the INIT menu, and it runs without the endgame guard, which would end that wait at 26.3 s
 * to park; the Driver Station says so in INIT. With no guard there is no Endgame row. A TIP seen by then is
 * fired at; with none the robot parks from there. To cross and fix a TIP 2, run R-NoCross FIX IT, whose wait
 * is the drawing's.
 */
@Autonomous(name = "R-NoCross " + RNoCrossAuto.SAVED, group = "Auto")
public class RNoCrossAutoOpMode extends BuiltAuto {
    /**
     * The match second the wait for TIP 2 gives up: the robot waits spun up on its spot, and its volley's last
     * ball is out about 2.5 s after the CELL reads up, so by 29.5 s; the park from there is 2.7 s, done by 29.7 s.
     */
    static final double WAIT_FOR_TIP_2_S = 27;

    public RNoCrossAutoOpMode() {
        super(RNoCrossAuto.SOURCE, RNoCrossAuto.COMMANDS, RNoCrossAuto.TRIGGERS, RNoCrossAuto.DRAWN_FOR,
                RNoCrossAuto::startPose, RNoCrossAuto::build, RNoCrossAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
        presetSeconds("Wait for TIP or CELL up", WAIT_FOR_TIP_2_S);
    }

    /** No park for time takes a volley's place (mentor, 12 Dec 2026). */
    @Override
    protected boolean guarded() {
        return false;
    }
}
