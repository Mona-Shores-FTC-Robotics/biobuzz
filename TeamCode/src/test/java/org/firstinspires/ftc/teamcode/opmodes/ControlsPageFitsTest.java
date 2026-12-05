package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Action;
import org.firstinspires.ftc.teamcode.controls.Bindings;
import org.firstinspires.ftc.teamcode.controls.ControlScheme;
import org.firstinspires.ftc.teamcode.controls.Controls;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.controls.Input;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The match TeleOp's Controls page fits one Driver Hub screen ({@link Display#SCREEN_LINES}), in INIT
 * and after PLAY, with the turret aiming or locked and with or without the launch-spot button: a driver
 * looks a button up mid-match and never scrolls (mentor, 5 Dec 2026). Written as {@code RobotOpMode}
 * writes it, from Basic Drive's bindings: every bound action but the sticks, in {@link Action} order
 * (Basic Drive lists them so), compact.
 */
public class ControlsPageFitsTest {

    private final List<String> lines = new ArrayList<>();

    /** The page's height, in screen rows, with the lines kept for a failure's message. */
    private double page(boolean turretLocked, boolean launchSpot, boolean initializing) {
        lines.clear();
        Display display = new Display(lines::add);
        display.nextPage();
        assertEquals(Display.Page.CONTROLS, display.page());
        Bindings driver = new Bindings("DRIVER").compact();
        Bindings operator = new Bindings("OPERATOR").compact();
        Map<Action, Input> layout = ControlScheme.layout(ControlScheme.DEFAULT_FLOWER_PICK, turretLocked, launchSpot);
        Controls controls = new Controls(layout, null, null, driver, operator);
        for (Action action : Action.values()) {
            if (action == Action.DRIVE || action == Action.TURN) continue;
            if (action == Action.OPERATOR_INTAKE && TeleOpConfig.intakeAlwaysOn) continue;
            controls.note(action);
        }
        display.header();
        RobotOpMode.describeControls(display, initializing, driver, operator);
        return display.linesUsed();
    }

    private void assertFits(boolean turretLocked, boolean launchSpot, boolean initializing) {
        double used = page(turretLocked, launchSpot, initializing);
        assertTrue(String.format("turret locked %s, launch spot %s, INIT %s: %.1f rows on a %.0f-row screen:%n%s",
                        turretLocked, launchSpot, initializing, used, Display.SCREEN_LINES, String.join("\n", lines)),
                used <= Display.SCREEN_LINES);
    }

    @Test
    public void everyMatchLayoutFitsOneScreenInInitAndAfterPlay() {
        for (boolean locked : new boolean[] {false, true}) {
            for (boolean spot : new boolean[] {true, false}) {
                for (boolean init : new boolean[] {true, false}) {
                    assertFits(locked, spot, init);
                }
            }
        }
    }

    /** The pairs stay together: each row is one pair of buttons, as the page is meant to read. */
    @Test
    public void theAimingTurretsPageIsPairsOfButtons() {
        page(false, true, false);
        assertTrue(lines.contains("<b>Circle</b> Shoot · <b>Cross</b> Pick FLOWER"));
        assertTrue(lines.contains("<b>R2</b> Intake past full · <b>L2</b> Unjam"));
        assertTrue(lines.contains("<b>R1</b> Heading lock · <b>L1</b> Slow"));
        assertTrue(lines.contains("<b>D←</b> Left corner reset · <b>D→</b> Right corner reset"));
        assertTrue(lines.contains("<b>R1</b> Launch trim up · <b>L1</b> Launch trim down"));
        assertTrue(lines.contains("<b>D←</b> Aim trim left · <b>D→</b> Aim trim right"));
        assertTrue(lines.contains("<b>Cross</b> NECTAR boost (hold) · <b>L2</b> Unjam (hold)"));
    }
}
