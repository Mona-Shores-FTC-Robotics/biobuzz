package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;
import org.junit.After;
import org.junit.Test;

/** The TeleOp's automatic NECTAR boost: off by default, guarded, and never added to the operator's own boost. */
public class NectarInLaneBoostTest {

    private static final double EPS = 1e-9;
    private final double saved = LauncherSubsystem.nectarInLaneBoostTicksPerSecond;

    @After
    public void restore() {
        LauncherSubsystem.nectarInLaneBoostTicksPerSecond = saved;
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
}
