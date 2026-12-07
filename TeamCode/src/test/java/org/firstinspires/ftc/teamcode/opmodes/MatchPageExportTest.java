package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * {@link MatchPageExport}: the Match page's helpers write what {@code onLoop} wrote before they were
 * pulled out, and every line they can write on the drill's grid is among the export's samples.
 */
public class MatchPageExportTest {

    /** The status line's pieces and the alert slot's texts, as the one-screen page has them (4 Dec 2026). */
    @Test
    public void theStatusLineAndTheAlerts() {
        assertEquals(Display.medium(Display.colored("AIM", Display.Level.OK) + " \u00b7 "
                        + Display.colored("READY", Display.Level.OK) + " \u00b7 " + Display.colored("4 IN", Display.Level.OK)),
                BasicDriveTeleOp.statusLine(BasicDriveTeleOp.turretModePiece(true), BasicDriveTeleOp.launcherPiece(true, true),
                        BasicDriveTeleOp.piecesPiece(4, true)));
        assertEquals(Display.medium("IDLE \u00b7 2 IN"),
                BasicDriveTeleOp.statusLine(null, BasicDriveTeleOp.launcherPiece(false, true), BasicDriveTeleOp.piecesPiece(2, false)));
        assertEquals(Display.colored("LOCKED", Display.Level.WARN), BasicDriveTeleOp.turretModePiece(false));
        assertEquals(Display.colored("SPIN", Display.Level.WARN), BasicDriveTeleOp.launcherPiece(true, false));
        assertEquals(Display.huge("SQUARE: AIM TURRET", Display.Level.WARN), BasicDriveTeleOp.matchAlertLine("SQUARE: AIM TURRET"));
        String[] alerts = {"TURN ROBOT TO FIRE", "WAIT: OUT OF ARC", "OUT OF ARC: MAY HIT", "WRONG NECTAR: EJECT",
                "WAITING FOR 4", "OUR CELL IS DOWN", "FEED STUCK: UNJAM", "TURRET: TOGGLE AIM", "NO PINPOINT",
                "INTAKE OFF", "ROBOT-CENTRIC", "SQUARE: AIM TURRET", "FLOWER STICK OUT", "TURRET ZERO OFF?"};
        assertEquals(java.util.Arrays.asList(alerts), java.util.Arrays.asList(BasicDriveTeleOp.MATCH_ALERTS));
        for (String a : alerts) {
            assertEquals(a + " fits one huge row", Display.HUGE_SCALE, Display.rows(BasicDriveTeleOp.matchAlertLine(a)), 1e-9);
        }
        assertEquals(null, BasicDriveTeleOp.alsoLine(java.util.Collections.singletonList("INTAKE OFF")));
        assertEquals(Display.small("also: INTAKE OFF \u00b7 TURRET ZERO OFF?", Display.Level.WARN),
                BasicDriveTeleOp.alsoLine(java.util.Arrays.asList("WAITING FOR 4", "INTAKE OFF", "TURRET ZERO OFF?")));
        assertEquals("Keep holding (0.5 s) to reset…", BasicDriveTeleOp.KEEP_HOLDING);
        assertEquals("<small>Keep holding (0.5 s) to reset…</small>", BasicDriveTeleOp.keepHoldingLine());
        assertEquals("<b>MATCH</b>  <small>(1/4 · Share (Back) for next page)</small>", Display.headerLine(Display.Page.MATCH));
    }

    @Test
    public void everyHelperLineIsASample() {
        Set<String> samples = new HashSet<>();
        for (MatchPageExport.Row row : MatchPageExport.rows()) {
            for (Object v : row.samples.values()) {
                if (v instanceof String) samples.add((String) v);
            }
        }
        List<String> lines = new ArrayList<>();
        for (String mode : new String[]{null, BasicDriveTeleOp.turretModePiece(true), BasicDriveTeleOp.turretModePiece(false)}) {
            for (boolean spinning : new boolean[]{true, false}) {
                for (boolean atSpeed : new boolean[]{true, false}) {
                    for (int n = 0; n <= 4; n++) {
                        for (boolean full : new boolean[]{true, false}) {
                            lines.add(BasicDriveTeleOp.statusLine(mode, BasicDriveTeleOp.launcherPiece(spinning, atSpeed),
                                    BasicDriveTeleOp.piecesPiece(n, full)));
                        }
                    }
                }
            }
        }
        lines.add(BasicDriveTeleOp.keepHoldingLine());
        for (String a : BasicDriveTeleOp.MATCH_ALERTS) lines.add(BasicDriveTeleOp.matchAlertLine(a));
        for (int t = -150; t <= 150; t += 5) lines.add(BasicDriveTeleOp.launchTrimLine(t));
        for (double d : MatchPageExport.aimTrims()) lines.add(BasicDriveTeleOp.aimTrimLine(d));
        for (int i = -20; i <= 20; i++) lines.add(BasicDriveTeleOp.aimTrimLine(i * 0.5));
        lines.add(BasicDriveTeleOp.aimTrimLine(-180.0));
        lines.add(BasicDriveTeleOp.aimTrimLine(180.0));
        List<String> pins = new ArrayList<>();
        pins.add(BasicDriveTeleOp.pinpointPiece(false, PinpointTrust.State.TRUSTED, 0));
        for (PinpointTrust.State s : PinpointTrust.State.values()) pins.add(BasicDriveTeleOp.pinpointPiece(true, s, 0));
        pins.add(BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 1));
        for (String pin : pins) {
            lines.add(BasicDriveTeleOp.footerLine(pin, Double.NaN, 0.0));
            lines.add(BasicDriveTeleOp.footerLine(pin, Double.NaN, 35.0));
        }
        lines.add(BasicDriveTeleOp.rangeLine(Double.NaN, Double.NaN, Double.NaN));
        for (int in = 30; in <= 80; in += 5) lines.add(BasicDriveTeleOp.rangeLine(in, Double.NaN, Double.NaN));
        lines.add(BasicDriveTeleOp.squareRangeLine(false, Double.NaN, Double.NaN, Double.NaN));
        lines.add(BasicDriveTeleOp.squareRangeLine(false, 42.0, Double.NaN, Double.NaN));
        for (int in = 30; in <= 80; in += 5) lines.add(BasicDriveTeleOp.squareRangeLine(true, in, Double.NaN, Double.NaN));
        for (String line : lines) assertTrue("match-page.json has no sample " + line, samples.contains(line));
    }

    @Test
    public void practiceReadoutTimesBothCycles() {
        MatchPageExport.Row readout = null;
        for (MatchPageExport.Row row : MatchPageExport.rows()) if (row.id.equals("practiceReadout")) readout = row;
        assertTrue(readout != null && readout.samples.containsKey("cycle2"));
        String two = String.valueOf(readout.samples.get("cycle2"));
        assertTrue(two, two.contains("CYCLE") || two.contains("cycle best"));
    }
}
