package org.firstinspires.ftc.teamcode.opmodes.auto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.autokit.AutoOption;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Which Autos have the Endgame row (TIPS FIRST / PARK FIRST) on their INIT menu (mentor, 28 Nov 2026). The paired
 * three-TIP Autos (RightUnderHive, LeftUnderHive, Clockwise) and R-Solo (mentor, 7 Dec 2026: parked by 23.6 s in
 * every simulated case, so the two picks ran the same) have none and always run TIPS FIRST; the NoCross pair keeps
 * it, because the States plan picks PARK FIRST for it in qualifiers
 * ({@code TeamCode/autos/states-partners.json}, {@code doc/drive-coach-checklist.md}). The four sit-still Autos
 * (R-ShootStay, L-ShootParkLate, R-Tip2ShootStay, R-Tip2ShootPark; 9 Dec 2026) have none either: two never park,
 * L-ShootParkLate's volley and park both fit, and R-Tip2ShootPark's wait for TIP 2 ends at 24 s, which is what
 * leaves its park time, so the two picks ran the same in 10 of 10 simulated runs beside a two-TIP partner.
 */
public class EndgameRowTest {

    private static final List<BuiltAuto> TIPS_FIRST_ONLY = Arrays.asList(
            new RRightUnderHiveAutoOpMode(), new LRightUnderHiveAutoOpMode(),
            new RLeftUnderHiveAutoOpMode(), new LLeftUnderHiveAutoOpMode(),
            new RClockwiseAutoOpMode(), new LClockwiseAutoOpMode(), new RSoloAutoOpMode(),
            new RSolo3TIPRollAutoOpMode(), new RSolo3TIPWallAutoOpMode(),
            new RSolo3TIPLeanAutoOpMode(), new RSolo3TIPDetourAutoOpMode(),
            new RSolo3TIPPatrolAutoOpMode(), new RSolo3TIPGardenFirstAutoOpMode(),
            new RSolo3TIPGardenStartAutoOpMode(),
            new RPair3TIPLate4AutoOpMode(), new RPair3TIPLeft4AutoOpMode(),
            new LPair3TIPFirstAutoOpMode(),
            new RSolo3TIPScoopAutoOpMode(), new RSolo3TIPCheckAutoOpMode(),
            new PartnerTestLFireParkAutoOpMode(), new PartnerTestRFireAutoOpMode(),
            new RSolo3TIPScoopLeft2AutoOpMode(),
            new RShootStayAutoOpMode(), new LShootParkLateAutoOpMode(),
            new RTip2ShootStayAutoOpMode(), new RTip2ShootParkAutoOpMode());

    private static final List<BuiltAuto> WITH_ROW = Arrays.asList(
            new RNoCrossAutoOpMode(), new LNoCrossAutoOpMode());

    private static boolean hasRow(BuiltAuto auto, String name) {
        for (AutoOption option : auto.menu()) if (option.name.equals(name)) return true;
        return false;
    }

    @Test
    public void theTipsFirstOnlyAutosHaveNoEndgameRow() {
        for (BuiltAuto auto : TIPS_FIRST_ONLY) {
            String name = auto.getClass().getSimpleName();
            assertFalse(name + " has an Endgame row", hasRow(auto, AutoOption.ENDGAME));
            assertFalse(name + " shows a Priority row", hasRow(auto, AutoOption.PRIORITY));
        }
    }

    @Test
    public void theAutosWithTheEndgameRowEndTheirMenuWithIt() {
        for (BuiltAuto auto : WITH_ROW) {
            AutoOption[] menu = auto.menu();
            AutoOption last = menu[menu.length - 1];
            String name = auto.getClass().getSimpleName();
            assertEquals(name + ": the Endgame row ends the menu", AutoOption.ENDGAME, last.name);
            assertEquals(name, Arrays.asList(AutoOption.TIPS_FIRST, AutoOption.PARK_FIRST), last.choices);
        }
    }

    /** Every Auto OpMode is in one list or the other, so a new one is a decision, not a default. */
    @Test
    public void everyAutoOpModeIsClassified() {
        File dir = new File("src/main/java/org/firstinspires/ftc/teamcode/opmodes/auto");
        assertTrue("run from TeamCode: " + dir.getAbsolutePath(), dir.isDirectory());
        List<String> found = new ArrayList<>();
        for (File file : dir.listFiles()) {
            if (file.getName().endsWith("AutoOpMode.java")) found.add(file.getName().replace(".java", ""));
        }
        List<String> classified = new ArrayList<>();
        for (BuiltAuto auto : TIPS_FIRST_ONLY) classified.add(auto.getClass().getSimpleName());
        for (BuiltAuto auto : WITH_ROW) classified.add(auto.getClass().getSimpleName());
        java.util.Collections.sort(found);
        java.util.Collections.sort(classified);
        assertEquals(classified, found);
    }
}
