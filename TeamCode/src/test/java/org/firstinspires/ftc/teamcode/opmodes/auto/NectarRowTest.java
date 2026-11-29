package org.firstinspires.ftc.teamcode.opmodes.auto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.autokit.AutoOption;
import org.junit.Test;

/**
 * The NECTAR row (mentor, 29 Nov 2026): every Auto that takes the human player's NECTAR has it, OFF first (POLLEN
 * only, the default), after its drawn rows and before the Endgame row; no other Auto has it.
 */
public class NectarRowTest {

    private static final BuiltAuto[] WITH_NECTAR = {
            new RSoloAutoOpMode(), new LNoCrossAutoOpMode(), new RLeftUnderHiveAutoOpMode(),
            new LRightUnderHiveAutoOpMode(), new RClockwiseAutoOpMode(), new LClockwiseAutoOpMode(),
    };
    private static final BuiltAuto[] WITHOUT = {
            new RNoCrossAutoOpMode(), new LLeftUnderHiveAutoOpMode(), new RRightUnderHiveAutoOpMode(),
    };

    private static int indexOf(AutoOption[] menu, String name) {
        for (int i = 0; i < menu.length; i++) if (menu[i].name.equals(name)) return i;
        return -1;
    }

    @Test
    public void everyNectarAutoHasTheRowOffFirst() {
        for (BuiltAuto auto : WITH_NECTAR) {
            String name = auto.getClass().getSimpleName();
            AutoOption[] menu = auto.menu();
            int at = indexOf(menu, AutoOption.NECTAR);
            assertTrue(name + " has no NECTAR row", at >= 0);
            assertEquals(name, "[OFF, ON]", menu[at].choices.toString());
            int endgame = indexOf(menu, AutoOption.ENDGAME);
            if (endgame >= 0) assertEquals(name + ": the Endgame row stays last, right after NECTAR", at + 1, endgame);
            else assertEquals(name + ": NECTAR ends the menu", menu.length - 1, at);
        }
    }

    @Test
    public void noOtherAutoHasIt() {
        for (BuiltAuto auto : WITHOUT) {
            assertFalse(auto.getClass().getSimpleName(), indexOf(auto.menu(), AutoOption.NECTAR) >= 0);
        }
    }

    @Test
    public void aMenuWithoutNectarCommandsIsUnchanged() {
        AutoOption[] drawn = {AutoOption.choice("Pickup", "A", "B")};
        assertEquals(1, AutoOption.withNectar(drawn, "LaunchAll", "PickFlower").length);
        assertEquals(2, AutoOption.withNectar(drawn, "LaunchAll", "CatchNectar").length);
    }
}
