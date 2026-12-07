package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.junit.Test;

import java.util.Arrays;

/**
 * The TeleOp's Match page fits one Driver Hub screen with nothing to scroll (mentor, 4 Dec 2026), in
 * its worst case: both trims, the NECTAR boost held, the shot line, an alert with another under it, the longest status
 * line, and the footer. Built from the same helpers {@code onLoop} writes, in its order, and
 * measured with the same counter ({@link Display#rows}) that holds the INIT page to one screen.
 */
public class MatchPageFitsTest {

    @Test
    public void theWorstCaseFitsOneScreen() {
        Display page = new Display(line -> { });
        page.header();
        page.line(BasicDriveTeleOp.aimTrimLine(-12.5));
        page.line(BasicDriveTeleOp.launchTrimLine(-150));
        page.line(BasicDriveTeleOp.nectarBoostLine(0.0));
        page.line(BasicDriveTeleOp.rangeLine(120.0, 2400, 2600));
        String longest = "";
        for (String a : BasicDriveTeleOp.MATCH_ALERTS) if (a.length() > longest.length()) longest = a;
        page.line(BasicDriveTeleOp.matchAlertLine(longest));
        page.line(BasicDriveTeleOp.alsoLine(Arrays.asList(longest, BasicDriveTeleOp.ALERT_TURRET_DROPPED,
                BasicDriveTeleOp.ALERT_TURRET_ZERO)));
        page.line(BasicDriveTeleOp.statusLine(BasicDriveTeleOp.turretModePiece(false),
                BasicDriveTeleOp.launcherPiece(true, true), BasicDriveTeleOp.piecesPiece(4, true)));
        page.line(BasicDriveTeleOp.footerLine(BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 12),
                999.0, 35.0));
        assertTrue("the Match page's worst case takes " + page.linesUsed() + " of " + Display.SCREEN_LINES + " rows",
                page.linesUsed() <= Display.SCREEN_LINES);
    }

    /** The shot line is one medium row at its longest: a three-digit range and four-digit speeds. */
    @Test
    public void theShotLineIsOneRow() {
        assertTrue(Display.rows(BasicDriveTeleOp.rangeLine(120.0, 2400, 2600)) <= Display.BIG_SCALE * Display.BIG_SCALE + 1e-9);
        assertTrue(Display.rows(BasicDriveTeleOp.rangeLine(Double.NaN, Double.NaN, Double.NaN))
                <= Display.BIG_SCALE * Display.BIG_SCALE + 1e-9);
        // Square's, in its place: the camera's range or NO TAGS YET.
        assertTrue(Display.rows(BasicDriveTeleOp.squareRangeLine(true, 120.0, 2400, 2600))
                <= Display.BIG_SCALE * Display.BIG_SCALE + 1e-9);
        assertTrue(Display.rows(BasicDriveTeleOp.squareRangeLine(false, Double.NaN, 2400, 2600))
                <= Display.BIG_SCALE * Display.BIG_SCALE + 1e-9);
    }

    @Test
    public void eachStateLineIsOneRow() {
        for (OurCell.Reading now : OurCell.Reading.values()) {
            for (OurCell.Reading last : OurCell.Reading.values()) {
                for (int age = 0; age <= 8; age++) {
                    String line = OurCell.line(now, last, age);
                    assertTrue(line, Display.rows(line) <= Display.MEDIUM_SCALE + 1e-9);
                }
            }
        }
        String status = BasicDriveTeleOp.statusLine(BasicDriveTeleOp.turretModePiece(false),
                BasicDriveTeleOp.launcherPiece(true, true), BasicDriveTeleOp.piecesPiece(4, true));
        assertTrue(status, Display.rows(status) <= Display.MEDIUM_SCALE + 1e-9);
        String boost = BasicDriveTeleOp.nectarBoostLine(0.0);
        assertTrue(boost, Display.rows(boost) <= Display.MEDIUM_SCALE + 1e-9);
    }
}
