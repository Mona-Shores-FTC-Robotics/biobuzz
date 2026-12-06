package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The Shot page's volley rows (mentor, 6 Dec 2026): one per ball, a new volley after a pause. */
public class VolleyShotsTest {

    @Test
    public void aRowIsTheShotRangeWheelsAndFeeder() {
        assertEquals("1: 52 L1730 R1725 F2560", VolleyShots.row(1, 51.6, 1730.2, -1725.0, -2560.0));
        assertEquals("2: -- L-- R-- F--", VolleyShots.row(2, Double.NaN, Double.NaN, Double.NaN, Double.NaN));
    }

    @Test
    public void shotsCloseTogetherAreOneVolleyAndAPauseStartsTheNext() {
        VolleyShots volley = new VolleyShots();
        volley.shot(10.0, 52, 1730, 1725, 2560);
        volley.shot(10.3, 52, 1720, 1720, 2550);
        volley.shot(10.9, 52, 1710, 1715, 2540);
        volley.shot(11.5, 52, 1700, 1705, 2530);
        assertEquals(4, volley.count());
        assertTrue(volley.row(0).contains("1: 52 L1730 R1725 F2560"));
        assertTrue(volley.row(3).contains("4: 52 L1700 R1705 F2530"));

        volley.shot(20.0, 55, 1750, 1750, 2600);
        assertEquals(1, volley.count());
        assertEquals(1, volley.rows());
        assertTrue(volley.row(0).contains("1: 55 L1750"));
    }

    @Test
    public void aFifthBallKeepsTheLastFourRows() {
        VolleyShots volley = new VolleyShots();
        for (int i = 0; i < 5; i++) volley.shot(i * 0.3, 52, 1700 + i, 1700, 2500);
        assertEquals(5, volley.count());
        assertEquals(4, volley.rows());
        assertTrue(volley.row(0).contains("2: 52 L1701"));
        assertTrue(volley.row(3).contains("5: 52 L1704"));
        assertTrue(VolleyShots.heading(5, 2.0).startsWith("VOLLEY · 5 shots · 2 s ago"));
    }
}
