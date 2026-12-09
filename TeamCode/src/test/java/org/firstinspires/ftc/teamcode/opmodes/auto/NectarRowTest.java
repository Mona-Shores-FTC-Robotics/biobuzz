package org.firstinspires.ftc.teamcode.opmodes.auto;

import static org.junit.Assert.assertFalse;

import org.firstinspires.ftc.teamcode.autokit.AutoOption;
import org.junit.Test;

/**
 * No NECTAR row (mentor, 7 Dec 2026: both robots always do NECTAR): every Auto takes the human player's NECTAR as
 * drawn, so no INIT menu offers to turn it off.
 */
public class NectarRowTest {

    private static final BuiltAuto[] AUTOS = {
            new RSoloAutoOpMode(), new LNoCrossAutoOpMode(), new RNoCrossAutoOpMode(), new RLeftUnderHiveAutoOpMode(),
            new LLeftUnderHiveAutoOpMode(), new RRightUnderHiveAutoOpMode(), new LRightUnderHiveAutoOpMode(),
            new RClockwiseAutoOpMode(), new LClockwiseAutoOpMode(),
            new RShootStayAutoOpMode(), new LShootParkLateAutoOpMode(),
            new RTip2ShootStayAutoOpMode(), new RTip2ShootParkAutoOpMode(),
    };

    @Test
    public void noAutoHasANectarRow() {
        for (BuiltAuto auto : AUTOS) {
            for (AutoOption option : auto.menu()) {
                assertFalse(auto.getClass().getSimpleName() + " offers NECTAR in INIT", AutoOption.NECTAR.equals(option.name));
            }
        }
    }
}
