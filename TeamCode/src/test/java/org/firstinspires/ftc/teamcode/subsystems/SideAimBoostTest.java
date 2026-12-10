package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** {@link LauncherSubsystem#sideAimBoost(double)}: the launch speed added while the turret aims well to the side. */
public class SideAimBoostTest {

    private double boost;
    private double above;

    @Before
    public void save() {
        boost = LauncherSubsystem.sideAimBoostTicksPerSecond;
        above = LauncherSubsystem.sideAimAboveDeg;
        LauncherSubsystem.sideAimBoostTicksPerSecond = 50.0;
        LauncherSubsystem.sideAimAboveDeg = 40.0;
    }

    @After
    public void restore() {
        LauncherSubsystem.sideAimBoostTicksPerSecond = boost;
        LauncherSubsystem.sideAimAboveDeg = above;
    }

    @Test
    public void onlyPastTheAngleEitherSide() {
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(0.0), 0.0);
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(40.0), 0.0);
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(-40.0), 0.0);
        assertEquals(50.0, LauncherSubsystem.sideAimBoost(40.5), 0.0);
        assertEquals(50.0, LauncherSubsystem.sideAimBoost(-75.0), 0.0);
    }

    @Test
    public void aWoundTurretIsWrapped() {
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(370.0), 0.0);
        assertEquals(50.0, LauncherSubsystem.sideAimBoost(300.0), 0.0);
    }

    @Test
    public void offForNoAimOrNoBoost() {
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(Double.NaN), 0.0);
        LauncherSubsystem.sideAimBoostTicksPerSecond = 0.0;
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(90.0), 0.0);
        LauncherSubsystem.sideAimBoostTicksPerSecond = Double.NaN;
        assertEquals(0.0, LauncherSubsystem.sideAimBoost(90.0), 0.0);
    }
}
