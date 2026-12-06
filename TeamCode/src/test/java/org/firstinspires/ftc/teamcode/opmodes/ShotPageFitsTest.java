package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.junit.Test;

/** The TeleOp's Shot page fits one Driver Hub screen in its fullest case (mentor, 5 Dec 2026). */
public class ShotPageFitsTest {

    @Test
    public void theFullestShotPageFitsOneScreen() {
        Display page = new Display(line -> { });
        page.header();
        page.line(Display.huge("RANGE 120 in", (Display.Level) null));
        page.line(BasicDriveTeleOp.turretErrorLine("TURRET", -12.5, Display.HUGE_NESTING));
        VolleyShots volley = new VolleyShots();
        for (int i = 0; i < 5; i++) volley.shot(i * 0.3, 120.0, 2400, 2400, 2600);
        page.section(VolleyShots.heading(volley.count(), 125.0));
        for (int i = 0; i < volley.rows(); i++) {
            assertTrue("a volley row wraps: " + volley.row(i), Display.rows(volley.row(i)) <= Display.MEDIUM_SCALE + 1e-9);
            page.line(volley.row(i));
        }
        assertTrue("the last shot's line wraps", Display.rows(BasicDriveTeleOp.lastShotSummary(-12.5, 2400, 400)) <= 1.0);
        page.line(BasicDriveTeleOp.lastShotSummary(-12.5, 2400, 400));
        page.line(BasicDriveTeleOp.lastShotTrims(-150, -12.5, 12.4));
        assertTrue("the Shot page takes " + page.linesUsed() + " of " + Display.SCREEN_LINES + " rows",
                page.linesUsed() <= Display.SCREEN_LINES);
    }

    @Test
    public void theErrorIsColouredBySize() {
        assertTrue(BasicDriveTeleOp.turretErrorLine("TURRET", 1.0, 3).contains(Display.Level.OK.color()));
        assertTrue(BasicDriveTeleOp.turretErrorLine("TURRET", -2.0, 3).contains(Display.Level.WARN.color()));
        assertTrue(BasicDriveTeleOp.turretErrorLine("TURRET", 4.0, 3).contains(Display.Level.FAULT.color()));
        assertTrue(BasicDriveTeleOp.turretErrorLine("TURRET", Double.NaN, 3).contains("--"));
    }
}
