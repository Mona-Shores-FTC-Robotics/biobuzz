package org.firstinspires.ftc.teamcode.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class ControlSchemeTest {

    @Test
    public void noInputDoesTwoThingsOnOneGamepad() {
        for (Input pick : Input.values()) {
            Map<String, Action> seen = new HashMap<>();
            for (Map.Entry<Action, Input> entry : ControlScheme.layout(pick).entrySet()) {
                String key = entry.getKey().pad + "/" + entry.getValue();
                Action other = seen.put(key, entry.getKey());
                assertNull("pick on " + pick + ": " + key + " is both " + other + " and " + entry.getKey(), other);
            }
        }
    }

    @Test
    public void everyActionIsBoundButTheOnesLeftOut() {
        Map<Action, Input> layout = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        for (Action action : Action.values()) {
            boolean bound = !ControlScheme.NOT_BOUND.contains(action) && !ControlScheme.LOCKED_TURRET_ONLY.contains(action)
                    && !ControlScheme.MATCH_ONLY.contains(action);
            assertEquals(action.toString(), bound, layout.containsKey(action));
        }
    }

    @Test
    public void theLaunchTrimResetIsDpadDownLikeTheTurretsTrimReset() {
        Map<Action, Input> locked = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, true);
        Map<Action, Input> unlocked = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, false);
        assertEquals(Input.DPAD_DOWN, locked.get(Action.LAUNCHER_TRIM_RESET));
        assertEquals(Input.DPAD_DOWN, unlocked.get(Action.TRIM_RESET));
        assertFalse("an aiming turret's trim reset does both", unlocked.containsKey(Action.LAUNCHER_TRIM_RESET));
    }

    @Test
    public void noInputDoesTwoThingsOnOneGamepadInTheMatchLayouts() {
        for (boolean locked : new boolean[]{true, false}) {
            Map<String, Action> seen = new HashMap<>();
            for (Map.Entry<Action, Input> entry : ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, locked).entrySet()) {
                String key = entry.getKey().pad + "/" + entry.getValue();
                Action other = seen.put(key, entry.getKey());
                assertNull("turret locked " + locked + ": " + key + " is both " + other + " and " + entry.getKey(), other);
            }
        }
    }

    @Test
    public void aLockedTurretsControlsAreLeftOutAndAnUnlockedOnesKept() {
        Map<Action, Input> locked = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, true);
        Map<Action, Input> unlocked = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, false);
        for (Action action : ControlScheme.TURRET_ACTIONS) {
            assertFalse(action + " offered on a locked turret", locked.containsKey(action));
            // The turret mode is bench-only (mentor, 10 Dec 2026): in no match layout.
            if (ControlScheme.BENCH_ONLY.contains(action)) continue;
            assertTrue(action + " missing on an aiming turret", unlocked.containsKey(action));
        }
        int turretInMatch = 0;
        for (Action action : ControlScheme.TURRET_ACTIONS) if (!ControlScheme.BENCH_ONLY.contains(action)) turretInMatch++;
        assertEquals("nothing else changes",
                unlocked.size() - turretInMatch + ControlScheme.LOCKED_TURRET_ONLY.size(), locked.size());
    }

    @Test
    public void theHiveShotIsTheDriversSquare() {
        for (boolean locked : new boolean[] {true, false}) {
            assertEquals(Input.SQUARE, ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, locked).get(Action.FACE_HIVE));
        }
        // Moving the FLOWER pick onto Square swaps the HIVE shot onto Cross.
        Map<Action, Input> swapped = ControlScheme.layout(Input.SQUARE);
        assertEquals(Input.CROSS, swapped.get(Action.FACE_HIVE));
    }

    @Test
    public void gatherGardenIsOnTheDriversTriangle() {
        assertEquals(Input.TRIANGLE, ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK).get(Action.GARDEN_GATHER));
    }

    @Test
    public void intakeAndUnjamAreTheSameInputOnBothPads() {
        Map<Action, Input> layout = ControlScheme.layout(null);
        assertEquals(layout.get(Action.INTAKE), layout.get(Action.OPERATOR_INTAKE));
        assertEquals(layout.get(Action.DRIVER_UNJAM), layout.get(Action.UNJAM));
    }

    @Test
    public void sticksAreOnlyForDrivingAndButtonsNeverAreSticks() {
        for (Map.Entry<Action, Input> entry : ControlScheme.layout(null).entrySet()) {
            boolean drive = entry.getKey() == Action.DRIVE || entry.getKey() == Action.TURN;
            assertEquals(entry.getKey().toString(), drive, entry.getValue().isStick());
        }
    }

    @Test
    public void shareOptionsTouchpadAndPsCannotBeBound() {
        for (Input input : Input.values()) {
            String name = input.name() + " " + input.label;
            for (String forbidden : new String[]{"SHARE", "BACK", "OPTIONS", "START", "TOUCHPAD", "GUIDE", "PS"}) {
                assertFalse(input + " looks like " + forbidden, name.toUpperCase().matches(".*\\b" + forbidden + "\\b.*"));
            }
        }
    }

    @Test
    public void theDriverOwnsEveryShot() {
        for (boolean locked : new boolean[] {true, false}) {
            Map<Action, Input> match = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, locked);
            assertFalse("the operator has no fire button in a match", match.containsKey(Action.FIRE));
            assertEquals(Input.CIRCLE, match.get(Action.CHASSIS_AIM));
            for (Map.Entry<Action, Input> entry : match.entrySet()) {
                if (entry.getKey().pad == Action.Pad.OPERATOR && entry.getValue() == Input.CIRCLE) {
                    assertEquals("the operator's Circle is only the fine-trim modifier", Action.FINE_TRIM, entry.getKey());
                }
            }
        }
        // The bench keeps it: Bench: Launch Test runs the operator's layout on one pad.
        assertEquals(Input.CIRCLE, ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK).get(Action.FIRE));
    }

    @Test
    public void theNectarBoostIsTheOperatorsCrossInAMatchAndTheLauncherToggleIsTheBenchs() {
        assertEquals(Action.Pad.OPERATOR, Action.NECTAR_BOOST.pad);
        for (boolean locked : new boolean[] {true, false}) {
            {
                Map<Action, Input> match = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, locked);
                assertEquals("a locked turret launches NECTAR too", Input.CROSS, match.get(Action.NECTAR_BOOST));
                assertFalse("no spin up / idle toggle in a match", match.containsKey(Action.LAUNCHER_TOGGLE));
                for (Map.Entry<Action, Input> entry : match.entrySet()) {
                    if (entry.getKey().pad != Action.Pad.OPERATOR) continue;
                    if (entry.getValue() == Input.CROSS) assertEquals(Action.NECTAR_BOOST, entry.getKey());
                    assertFalse("the operator's D-pad up is unbound: " + entry.getKey(), entry.getValue() == Input.DPAD_UP);
                }
            }
        }
        // The bench keeps its toggle on Cross and has no boost: Bench: Launch Test runs the operator's layout.
        Map<Action, Input> bench = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        assertEquals(Input.CROSS, bench.get(Action.LAUNCHER_TOGGLE));
        assertFalse(bench.containsKey(Action.NECTAR_BOOST));
    }

    @Test
    public void theOperatorsCircleIsTheFineTrimModifierAndNeverAFire() {
        for (boolean locked : new boolean[] {true, false}) {
            {
                Map<Action, Input> match = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, locked);
                assertEquals(Input.CIRCLE, match.get(Action.FINE_TRIM));
                assertFalse(match.containsKey(Action.FIRE));
                // No input twice on one pad in the match layout either.
                Map<String, Action> seen = new java.util.HashMap<>();
                for (Map.Entry<Action, Input> entry : match.entrySet()) {
                    String key = entry.getKey().pad + "/" + entry.getValue();
                    Action other = seen.put(key, entry.getKey());
                    assertNull(key + " is both " + other + " and " + entry.getKey(), other);
                }
            }
        }
        // The bench has no fine trim: its Circle is its fire.
        assertFalse(ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK).containsKey(Action.FINE_TRIM));
    }

    @Test
    public void theTurretModeIsOnlyTheBenchsTriangleAndR1IsTheHeadingLock() {
        assertEquals(Action.Pad.OPERATOR, Action.TURRET_LOCK.pad);
        assertEquals(Action.Pad.DRIVER, Action.HEADING_LOCK.pad);
        {
            // No turret mode in a match: students held it by accident (mentor, 10 Dec 2026).
            Map<Action, Input> aiming = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, false);
            assertFalse(aiming.containsKey(Action.TURRET_LOCK));
            assertFalse("the operator's Triangle does nothing in a match", operatorHas(aiming, Input.TRIANGLE));
            assertEquals(Input.R1, aiming.get(Action.HEADING_LOCK));
            // A turret locked forward by config: the same. The lock stays.
            Map<Action, Input> locked = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, true);
            assertFalse(locked.containsKey(Action.TURRET_LOCK));
            assertEquals(Input.R1, locked.get(Action.HEADING_LOCK));
        }
        // The bench's Triangle is the turret mode too (Bench: Launch Test, mentor, 5 Dec 2026).
        Map<Action, Input> bench = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK);
        assertEquals(Input.TRIANGLE, bench.get(Action.TURRET_LOCK));
    }

    private static boolean operatorHas(Map<Action, Input> layout, Input input) {
        for (Map.Entry<Action, Input> e : layout.entrySet()) {
            if (e.getKey().pad == Action.Pad.OPERATOR && e.getValue() == input) return true;
        }
        return false;
    }

    @Test
    public void movingTheFlowerPickSwapsItWithWhatWasThere() {
        Map<Action, Input> layout = ControlScheme.layout(Input.TRIANGLE);
        assertEquals(Input.TRIANGLE, layout.get(Action.FLOWER_PICK));
        assertEquals(Input.CROSS, layout.get(Action.GARDEN_GATHER));
        // The operator's buttons are the operator's: moving the driver's pick never touches them.
        Map<Action, Input> onCircle = ControlScheme.layout(Input.CIRCLE);
        assertEquals(Input.CIRCLE, onCircle.get(Action.FIRE));
        assertEquals(Input.CROSS, onCircle.get(Action.CHASSIS_AIM));
    }

    @Test
    public void aFlowerPickThatIsNotAFaceButtonOrDpadStaysOnItsDefault() {
        for (Input bad : new Input[]{Input.R2, Input.L1, Input.LEFT_STICK, null}) {
            Map<Action, Input> layout = ControlScheme.layout(bad);
            assertEquals(ControlScheme.DEFAULT_FLOWER_PICK, layout.get(Action.FLOWER_PICK));
            assertEquals(Input.R2, layout.get(Action.INTAKE));
        }
    }
}
