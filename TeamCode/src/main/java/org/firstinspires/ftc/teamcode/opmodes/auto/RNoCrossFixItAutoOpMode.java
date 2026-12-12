package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossAuto;

/**
 * Runs {@link RNoCrossAuto}, the same drawing as R-NoCross, for a match where we mean to fix the partner's
 * TIP 2 ourselves (mentor, 12 Dec 2026, beside a partner running its own L-NoCross): the {@code if no TIP 2}
 * row starts on CROSS AND FIX IT, and it runs without the endgame guard, so nothing parks the robot for time
 * in place of the fix's volley. The Driver Station says so in INIT. With no guard there is no Endgame row.
 * The fix still fires only at a LEFT CELL it sees up when it gets there.
 */
@Autonomous(name = "R-NoCross FIX IT (no guard) " + RNoCrossAuto.SAVED, group = "Auto")
public class RNoCrossFixItAutoOpMode extends BuiltAuto {
    /** {@code if no TIP 2}'s second choice, as the drawing lists them: WAIT FOR PARTNER, CROSS AND FIX IT. */
    static final int CROSS_AND_FIX_IT = 1;

    public RNoCrossFixItAutoOpMode() {
        super(RNoCrossAuto.SOURCE, RNoCrossAuto.COMMANDS, RNoCrossAuto.TRIGGERS, RNoCrossAuto.DRAWN_FOR,
                RNoCrossAuto::startPose, RNoCrossAuto::build, RNoCrossAuto.OPTIONS,
                Endgame.TIPS_FIRST_ONLY);
        presetOption("if no TIP 2", CROSS_AND_FIX_IT);
    }

    /** The fix's volley is the point of this OpMode: no park for time takes its place (mentor, 12 Dec 2026). */
    @Override
    protected boolean guarded() {
        return false;
    }
}
