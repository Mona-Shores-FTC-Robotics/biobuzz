package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * The simulator's turret keeps to master's firing arc ({@link AutoSim#arcTurretGoal}, {@link RobotDesign#firingArc}),
 * as the robot's TurretSubsystem does: an aim behind the robot is held at the arc's edge, and the turret never turns
 * through the robot's back. Before 28 Nov 2026 it followed the CELL all the way round inside a 720 degree window, and
 * L-NoCross-Nectar's two clockwise turns (215 to 90 at the SCORING FLOWER, then 90 to 290 for the last volley) wound
 * it behind the robot and logged a 342 degree "long way round" that the robot cannot make.
 *
 * <p>Both robots have had no arc since 8 Dec 2026 (180 each side, the shared value), and the simulator then takes the
 * shortest way round as the robot does ({@code TurretArc.active()} false). These tests set a 90 degree arc, the one a
 * robot that needs an arc again would have, so the arc's model stays checked.
 */
public class SimTurretArcTest {

    private double savedLeft;
    private double savedRight;

    @Before
    public void setUp() {
        savedLeft = TurretSubsystem.arcLeftDeg;
        savedRight = TurretSubsystem.arcRightDeg;
        TurretSubsystem.arcLeftDeg = 90.0;
        TurretSubsystem.arcRightDeg = 90.0;
    }

    @After
    public void tearDown() {
        TurretSubsystem.arcLeftDeg = savedLeft;
        TurretSubsystem.arcRightDeg = savedRight;
    }

    private static final double LOOP_S = 0.02;
    private static final double SLEW = Math.toRadians(RobotDesign.TURRET_SERVO_DEG_PER_S);

    /** The aim, degrees left of forward, as the simulator saw it every 0.2 s through those two turns (seed 1). */
    private static final double[] DRAFT_AIMS = {77.4, 78.0, 94.0, 114.0, 153.8, -163.5, -164.4, -166.3, -169.2,
            -169.2, -166.7, -165.9, -98.7, -36.2, 1.1, 1.1, 1.1};

    @Test
    public void theDraftsTurnsKeepTheTurretInsideTheArcAndOffTheBack() {
        assertTrue(RobotDesign.real().firingArc);
        double yaw = Math.toRadians(77.4), edge = Double.NaN, maxAbs = 0, travelled = 0;
        for (double aim : DRAFT_AIMS) {
            for (int i = 0; i < 10; i++) {  // 0.2 s at the loop's 20 ms
                double[] g = AutoSim.arcTurretGoal(Math.toRadians(aim), yaw, edge);
                edge = g[1];
                double step = SLEW * LOOP_S;
                double next = Math.abs(g[0] - yaw) <= step ? g[0] : yaw + Math.copySign(step, g[0] - yaw);
                travelled += Math.abs(next - yaw);
                yaw = next;
                maxAbs = Math.max(maxAbs, Math.abs(Math.toDegrees(yaw)));
            }
        }
        assertTrue("never past the arc's 90 degree edge: " + maxAbs, maxAbs <= 90 + 1e-6);
        assertEquals("ends on the CELL", 1.1, Math.toDegrees(yaw), 0.5);
        // Up to the left edge and back to the CELL: about 90 + 89 degrees, not the 342 the old model logged.
        assertTrue("travelled " + Math.toDegrees(travelled), Math.toDegrees(travelled) < 200);
    }

    @Test
    public void anAimStraightBehindHoldsTheEdgeItHad() {
        double[] g = AutoSim.arcTurretGoal(Math.toRadians(150), Math.toRadians(80), Double.NaN);
        assertEquals(90, Math.toDegrees(g[0]), 1e-9);
        assertEquals(90, g[1], 1e-9);
        // Swinging past straight behind to the right side's back: still the left edge, never across the back.
        g = AutoSim.arcTurretGoal(Math.toRadians(-150), Math.toRadians(90), g[1]);
        assertEquals(90, Math.toDegrees(g[0]), 1e-9);
    }

    @Test
    public void fromOneEdgeToTheOtherGoesRoundTheFront() {
        // Held at the left edge, the aim comes in at the right edge: the turret turns clockwise through 0, not
        // counter-clockwise through 180 (the shorter way, behind the robot).
        double[] g = AutoSim.arcTurretGoal(Math.toRadians(-80), Math.toRadians(90), 90);
        assertEquals(-80, Math.toDegrees(g[0]), 1e-9);
        assertTrue(Double.isNaN(g[1]));
    }
}
