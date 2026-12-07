package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** The TeleOp's automatic NECTAR boost: off by default, guarded, and never added to the operator's own boost. */
public class NectarInLaneBoostTest {

    private static final double EPS = 1e-9;
    private final double saved = LauncherSubsystem.nectarInLaneBoostTicksPerSecond;
    private final double savedHeld = LauncherSubsystem.nectarBoostTicksPerSecond;

    private final double[] savedRows = {
            LauncherSubsystem.nectarBoostRow1RangeIn, LauncherSubsystem.nectarBoostRow1TicksPerSecond,
            LauncherSubsystem.nectarBoostRow2RangeIn, LauncherSubsystem.nectarBoostRow2TicksPerSecond,
            LauncherSubsystem.nectarBoostRow3RangeIn, LauncherSubsystem.nectarBoostRow3TicksPerSecond,
            LauncherSubsystem.nectarBoostRow4RangeIn, LauncherSubsystem.nectarBoostRow4TicksPerSecond,
            LauncherSubsystem.nectarBoostRow5RangeIn, LauncherSubsystem.nectarBoostRow5TicksPerSecond};

    private final double savedCap = LaunchSpeedTable.capRangeIn;

    /** No range cap unless a test sets one, so the rows' own ends are what is tested. */
    @Before
    public void noCap() {
        LaunchSpeedTable.capRangeIn = Double.NaN;
    }

    @After
    public void restore() {
        LaunchSpeedTable.capRangeIn = savedCap;
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = saved;
        LauncherSubsystem.nectarBoostTicksPerSecond = savedHeld;
        LauncherSubsystem.nectarBoostRow1RangeIn = savedRows[0];
        LauncherSubsystem.nectarBoostRow1TicksPerSecond = savedRows[1];
        LauncherSubsystem.nectarBoostRow2RangeIn = savedRows[2];
        LauncherSubsystem.nectarBoostRow2TicksPerSecond = savedRows[3];
        LauncherSubsystem.nectarBoostRow3RangeIn = savedRows[4];
        LauncherSubsystem.nectarBoostRow3TicksPerSecond = savedRows[5];
        LauncherSubsystem.nectarBoostRow4RangeIn = savedRows[6];
        LauncherSubsystem.nectarBoostRow4TicksPerSecond = savedRows[7];
        LauncherSubsystem.nectarBoostRow5RangeIn = savedRows[8];
        LauncherSubsystem.nectarBoostRow5TicksPerSecond = savedRows[9];
    }

    private static void rows(double r1, double b1, double r2, double b2, double r3, double b3, double r4, double b4) {
        LauncherSubsystem.nectarBoostRow1RangeIn = r1;
        LauncherSubsystem.nectarBoostRow1TicksPerSecond = b1;
        LauncherSubsystem.nectarBoostRow2RangeIn = r2;
        LauncherSubsystem.nectarBoostRow2TicksPerSecond = b2;
        LauncherSubsystem.nectarBoostRow3RangeIn = r3;
        LauncherSubsystem.nectarBoostRow3TicksPerSecond = b3;
        LauncherSubsystem.nectarBoostRow4RangeIn = r4;
        LauncherSubsystem.nectarBoostRow4TicksPerSecond = b4;
        LauncherSubsystem.nectarBoostRow5TicksPerSecond = Double.NaN;
    }

    @Test
    public void byRangeStraightLinesBetweenRowsAndHeldPastTheEnds() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0;
        rows(40, 100, 45, 100, 50, 60, 62, 20);
        assertEquals(100.0, LauncherSubsystem.nectarInLaneBoost(42.0), EPS);
        assertEquals(80.0, LauncherSubsystem.nectarInLaneBoost(47.5), EPS);
        assertEquals(40.0, LauncherSubsystem.nectarInLaneBoost(56.0), EPS);
        assertEquals(100.0, LauncherSubsystem.nectarInLaneBoost(36.0), EPS);
        assertEquals(20.0, LauncherSubsystem.nectarInLaneBoost(66.0), EPS);
    }

    @Test
    public void offStaysOffAndTheFlatNumberCoversNoRange() {
        rows(40, 100, 45, 100, 50, 60, 62, 20);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 0.0;
        assertEquals(0.0, LauncherSubsystem.nectarInLaneBoost(50.0), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 70.0;
        assertEquals(70.0, LauncherSubsystem.nectarInLaneBoost(Double.NaN), EPS);
        assertEquals(70.0, LauncherSubsystem.nectarInLaneBoost(200.0), EPS);
        rows(Double.NaN, 100, Double.NaN, 100, Double.NaN, 60, Double.NaN, 20);
        assertEquals(70.0, LauncherSubsystem.nectarInLaneBoost(50.0), EPS);
    }

    @Test
    public void offUnlessSetAndGuardedAgainstTypos() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 0.0;
        assertEquals(0.0, LauncherSubsystem.nectarInLaneBoost(), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = Double.NaN;
        assertEquals(0.0, LauncherSubsystem.nectarInLaneBoost(), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = -25.0;
        assertEquals(0.0, LauncherSubsystem.nectarInLaneBoost(), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 25.0;
        assertEquals(25.0, LauncherSubsystem.nectarInLaneBoost(), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 2500.0;
        assertEquals(LauncherSubsystem.MAX_NECTAR_BOOST_TPS, LauncherSubsystem.nectarInLaneBoost(), EPS);
    }

    @Test
    public void theBiggerBoostWinsAndTheyNeverAdd() {
        assertEquals(25.0, BasicDriveTeleOp.boostFor(0.0, 25.0), EPS);
        assertEquals(100.0, BasicDriveTeleOp.boostFor(100.0, 25.0), EPS);
        assertEquals(100.0, BasicDriveTeleOp.boostFor(100.0, 0.0), EPS);
        assertEquals(0.0, BasicDriveTeleOp.boostFor(0.0, 0.0), EPS);
    }

    @Test
    public void theButtonMatchesWhatTheAutomaticBoostWouldBe() {
        rows(40, 100, 45, 100, 50, 60, 62, 20);
        LauncherSubsystem.nectarBoostTicksPerSecond = 100.0;
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0;
        for (double r : new double[] {38, 42, 47.5, 50, 56, 62, 70}) {
            assertEquals(LauncherSubsystem.nectarInLaneBoost(r), LauncherSubsystem.nectarBoost(r), EPS);
            assertEquals(LauncherSubsystem.nectarInLaneBoost(r), BasicDriveTeleOp.boostFor(
                    LauncherSubsystem.nectarBoost(r), LauncherSubsystem.nectarInLaneBoost(r)), EPS);
        }
        assertEquals(20.0, LauncherSubsystem.nectarBoost(62.0), EPS);
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 0.0;
        assertEquals(60.0, LauncherSubsystem.nectarBoost(50.0), EPS);
        assertEquals(100.0, LauncherSubsystem.nectarBoost(Double.NaN), EPS);
        LauncherSubsystem.nectarBoostTicksPerSecond = 0.0;
        assertEquals(0.0, LauncherSubsystem.nectarBoost(50.0), EPS);
    }

    @Test
    public void pastTheCapTheBoostIsTheCapsBoost() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0;
        LauncherSubsystem.nectarBoostTicksPerSecond = 100.0;
        rows(40, 80, 45, 70, 50, 60, 62, 20);
        LaunchSpeedTable.capRangeIn = 60.0;
        double atCap = 60.0 + (20.0 - 60.0) * (10.0 / 12.0);
        assertEquals(atCap, LauncherSubsystem.nectarInLaneBoost(60.0), 1e-9);
        assertEquals(atCap, LauncherSubsystem.nectarInLaneBoost(62.0), 1e-9);
        assertEquals("a far bad pose too", atCap, LauncherSubsystem.nectarInLaneBoost(200.0), 1e-9);
        assertEquals(atCap, LauncherSubsystem.nectarBoost(70.0), 1e-9);
        assertEquals("closer is untouched", 60.0, LauncherSubsystem.nectarInLaneBoost(50.0), 1e-9);
    }

    @Test
    public void rowsEndingShortOfTheCapHoldTheirLastBoostOutToIt() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0;
        rows(40, 80, 45, 70, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
        LauncherSubsystem.nectarBoostRow5RangeIn = 35.0;
        LauncherSubsystem.nectarBoostRow5TicksPerSecond = 100.0;
        LaunchSpeedTable.capRangeIn = 60.0;
        assertEquals(100.0, LauncherSubsystem.nectarInLaneBoost(35.0), EPS);
        assertEquals(75.0, LauncherSubsystem.nectarInLaneBoost(42.5), EPS);
        assertEquals(70.0, LauncherSubsystem.nectarInLaneBoost(53.0), EPS);
        assertEquals("past the rows' trust margin, the cap holds the last row", 70.0, LauncherSubsystem.nectarInLaneBoost(58.0), EPS);
        assertEquals(70.0, LauncherSubsystem.nectarInLaneBoost(200.0), EPS);
        assertEquals("a close bad pose still takes the flat number", 100.0, LauncherSubsystem.nectarInLaneBoost(10.0), EPS);
        LaunchSpeedTable.capRangeIn = Double.NaN;
        assertEquals("no cap: far past the rows is not believed", 100.0, LauncherSubsystem.nectarInLaneBoost(58.0), EPS);
    }

    @Test
    public void aFifthRowMayGoBeforeTheFirst() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = 100.0;
        rows(40, 80, 45, 70, 50, 60, 62, 20);
        LauncherSubsystem.nectarBoostRow5RangeIn = 35.0;
        LauncherSubsystem.nectarBoostRow5TicksPerSecond = 100.0;
        assertEquals(100.0, LauncherSubsystem.nectarInLaneBoost(35.0), EPS);
        assertEquals(90.0, LauncherSubsystem.nectarInLaneBoost(37.5), EPS);
        assertEquals(80.0, LauncherSubsystem.nectarInLaneBoost(40.0), EPS);
        assertEquals(100.0, LauncherSubsystem.nectarInLaneBoost(30.0), EPS);
    }
}
