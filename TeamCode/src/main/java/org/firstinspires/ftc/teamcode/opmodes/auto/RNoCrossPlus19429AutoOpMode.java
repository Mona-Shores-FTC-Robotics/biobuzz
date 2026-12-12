package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RNoCrossPlus19429Auto;

/**
 * Runs {@link RNoCrossPlus19429Auto}; see its {@code SOURCE} for the drawing. R-NoCrossPlus without the super
 * FLOWER pick, which fires with the CELL behind the robot and 19429 cannot run (mentor, 12 Dec 2026): its
 * CROSS AND FIX IT leg fires the WALL FLOWER load at LEFT facing the HIVE, picks the SCORING FLOWER, turns its
 * intake to the LOADING ZONE and fires that load at LEFT from there. Either robot may run it.
 */
@Autonomous(name = "R-NoCrossPlus (19429) " + RNoCrossPlus19429Auto.SAVED, group = "Auto")
public class RNoCrossPlus19429AutoOpMode extends BuiltAuto {
    public RNoCrossPlus19429AutoOpMode() {
        super(RNoCrossPlus19429Auto.SOURCE, RNoCrossPlus19429Auto.COMMANDS, RNoCrossPlus19429Auto.TRIGGERS,
                RNoCrossPlus19429Auto.DRAWN_FOR, RNoCrossPlus19429Auto::startPose, RNoCrossPlus19429Auto::build,
                RNoCrossPlus19429Auto.OPTIONS);
    }
}
