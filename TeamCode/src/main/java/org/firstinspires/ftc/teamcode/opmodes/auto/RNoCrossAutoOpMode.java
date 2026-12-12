package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossAuto;

/**
 * Runs {@link RNoCrossAuto}; see its {@code SOURCE} for the drawing. Set to wait for the partner's TIP 2 to the
 * end of AUTO (mentor, 12 Dec 2026, States day 2: a TIP that came just after the wait gave up, and the robot
 * parked with its load; with no TIP 2 we would rather hold the load on the spot than park). Its wait for TIP 2
 * starts at {@link #WAIT_FOR_TIP_2_S} in place of the drawing's 20 s, still a row of the INIT menu, and it runs
 * without the endgame guard, which would end that wait at 26.3 s to park; the Driver Station says so in INIT.
 * With no guard there is no Endgame row. A TIP seen is fired at (one read up after about 27.5 s is still
 * feeding as AUTO ends), then the robot gathers the GARDEN and fires that load at RIGHT whenever the CELL is
 * back up, to the end of AUTO; with no TIP it ends AUTO spun up on its spot. On WAIT FOR PARTNER it never
 * parks (the drawing has no park after the GARDEN volley). To cross and fix a TIP 2 the drive team picks
 * CROSS AND FIX IT on the {@code if no TIP 2} row and moves the wait earlier: the crossing, its volley and
 * its park take about 7.6 s as planned, so 22 s or earlier parks, and by 24 s the volley is still out by 30 s.
 */
@Autonomous(name = "R-NoCross " + RNoCrossAuto.SAVED, group = "Auto")
public class RNoCrossAutoOpMode extends BuiltAuto {
    /** The match second the wait for TIP 2 gives up: the end of AUTO, so it never does, and nothing parks. */
    static final double WAIT_FOR_TIP_2_S = InitOptions.LATEST_WAIT_S;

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
