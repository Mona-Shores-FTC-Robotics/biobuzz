package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Action;
import org.firstinspires.ftc.teamcode.controls.ControlScheme;
import org.firstinspires.ftc.teamcode.controls.Input;
import org.firstinspires.ftc.teamcode.subsystems.LaunchSpeedTable;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * The pure parts of {@link LaunchTest}: the launch-speed trim and the facts about the operator
 * layout the bench leans on. The buttons themselves are read from {@link ControlScheme} at runtime,
 * so there is no second layout here to keep in step.
 */
public class LaunchTestTest {

    private static final double EPS = 1e-9;

    @Test
    public void theTurretModeIsTheBenchsTriangleAndNoMatchButton() {
        Map<Action, Input> bench = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        Map<Action, Input> match = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, false);
        assertEquals(Input.TRIANGLE, bench.get(LaunchTest.TURRET_MODE));
        // Off the match pads: students held it by accident (mentor, 10 Dec 2026).
        assertNull(match.get(LaunchTest.TURRET_MODE));
    }

    @Test
    public void noTwoBenchActionsShareAButton() {
        // Gamepad 1 stands in for both pads, so the bench's actions must not collide on it.
        Map<Action, Input> layout = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        Map<Input, Action> seen = new HashMap<>();
        for (Action action : LaunchTest.NORMAL_LAYER) {
            Action other = seen.put(layout.get(action), action);
            assertNull(action + " shares " + layout.get(action) + " with " + other, other);
        }
    }

    @Test
    public void everyNormalLayerActionIsAnOperatorButton() {
        Map<Action, Input> layout = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        for (Action action : LaunchTest.NORMAL_LAYER) {
            assertEquals(action + " is not an operator action", Action.Pad.OPERATOR, action.pad);
            Input input = layout.get(action);
            assertTrue(action + " must be a button, not a stick", input != null && !input.isStick());
        }
    }

    @Test
    public void theRangeLineSaysWhereItCameFromAndNeverShowsAStaleRange() {
        assertEquals("RANGE 55 in (camera)", LaunchTest.rangeLine(-1.2, 54.6, "camera"));
        assertEquals("RANGE 61 in (odometry)", LaunchTest.rangeLine(3.0, 61.2, "odometry"));
        assertEquals("RANGE -- (no alliance chosen)", LaunchTest.rangeLine(Double.NaN, 54.6, "no alliance chosen"));
        assertEquals("RANGE -- (camera)", LaunchTest.rangeLine(0.0, Double.NaN, "camera"));
    }

    @Test
    public void theTrimStepIsGuardedLikeBasicDrives() {
        assertEquals(25.0, LaunchTest.trimStep(25.0, 200.0), EPS);
        assertEquals(200.0, LaunchTest.trimStep(5000.0, 200.0), EPS);
        assertEquals(0.0, LaunchTest.trimStep(-25.0, 200.0), EPS);
        assertEquals(0.0, LaunchTest.trimStep(Double.NaN, 200.0), EPS);
    }

    @Test
    public void aStepMovesTheTrimEitherWay() {
        assertEquals(50.0, LaunchTest.trimmed(0.0, 50.0, 1525.0), EPS);
        assertEquals(-50.0, LaunchTest.trimmed(0.0, -50.0, 1525.0), EPS);
        assertEquals(0.0, LaunchTest.trimmed(50.0, -50.0, 1525.0), EPS);
    }

    @Test
    public void theTrimNeverTakesTheLaunchSpeedBelowZero() {
        assertEquals(-1525.0, LaunchTest.trimmed(-1500.0, -50.0, 1525.0), EPS);
        assertEquals(0.0, LaunchTest.launchSpeedFor(1525.0, -1525.0), EPS);
        assertEquals(0.0, LaunchTest.trimmed(0.0, -50.0, Double.NaN), EPS);
        assertEquals(0.0, LaunchTest.trimmed(0.0, -50.0, -10.0), EPS);
    }

    @Test
    public void theLaunchSpeedIsTheConfiguredSpeedPlusTheTrim() {
        assertEquals(1575.0, LaunchTest.launchSpeedFor(1525.0, 50.0), EPS);
        assertEquals(1475.0, LaunchTest.launchSpeedFor(1525.0, -50.0), EPS);
        assertEquals(50.0, LaunchTest.launchSpeedFor(Double.NaN, 50.0), EPS);
    }

    @Test
    public void theBaseIsTheMatchSpeedForTheRange() {
        double offset = LaunchSpeedTable.robotOffsetTicksPerSecond;
        try {
            LaunchSpeedTable.robotOffsetTicksPerSecond = 195.0;
            // The same speed Basic Drive fires at from that range, robot offset and all.
            assertEquals(LaunchSpeedTable.launchSpeed(52.0, 1595.0), LaunchTest.baseSpeed(52.0, 1595.0), EPS);
            // No range: the configured speed plus the robot's offset, as in a match.
            assertEquals(1595.0 + 195.0, LaunchTest.baseSpeed(Double.NaN, 1595.0), EPS);
        } finally {
            LaunchSpeedTable.robotOffsetTicksPerSecond = offset;
        }
    }

    @Test
    public void theBaseSaysWhereItCameFrom() {
        assertEquals("table at 52 in, robot +195", LaunchTest.baseNote(52.0, 195.0));
        assertEquals("no range: configured, robot +195", LaunchTest.baseNote(Double.NaN, 195.0));
    }
}
