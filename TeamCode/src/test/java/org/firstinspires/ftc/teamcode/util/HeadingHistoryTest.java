package org.firstinspires.ftc.teamcode.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link HeadingHistory}: the heading at a past moment, between loops and across ±180°. */
public class HeadingHistoryTest {

    private static final long MS = 1_000_000L;

    @Test
    public void emptyIsNaN() {
        assertTrue(Double.isNaN(new HeadingHistory(8).at(0)));
    }

    @Test
    public void betweenTwoLoopsItInterpolates() {
        HeadingHistory h = new HeadingHistory(8);
        h.record(0, 10.0);
        h.record(20 * MS, 20.0);
        h.record(40 * MS, 30.0);
        assertEquals(15.0, h.at(10 * MS), 1e-9);
        assertEquals(27.5, h.at(35 * MS), 1e-9);
        assertEquals("after the newest: the newest", 30.0, h.at(100 * MS), 1e-9);
        assertEquals("before the oldest: the oldest", 10.0, h.at(-5 * MS), 1e-9);
    }

    @Test
    public void itInterpolatesTheShortWayAcross180() {
        HeadingHistory h = new HeadingHistory(8);
        h.record(0, 170.0);
        h.record(20 * MS, -170.0);
        assertEquals(180.0, Math.abs(h.at(10 * MS)), 1e-9);
    }

    @Test
    public void itKeepsOnlyTheLastSamples() {
        HeadingHistory h = new HeadingHistory(4);
        for (int i = 0; i < 10; i++) h.record(i * 20 * MS, i);
        assertEquals("the oldest kept is the 7th", 6.0, h.at(0), 1e-9);
        assertEquals(8.5, h.at(170 * MS), 1e-9);
    }

    @Test
    public void aNaNHeadingForgetsTheHistory() {
        HeadingHistory h = new HeadingHistory(4);
        h.record(0, 10.0);
        h.record(20 * MS, Double.NaN);
        assertTrue(Double.isNaN(h.at(0)));
    }
}
