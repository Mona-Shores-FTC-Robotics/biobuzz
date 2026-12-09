package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * {@link NectarBoostDrop}: the automatic NECTAR boost comes off inside a feed once as many deep dips have passed as
 * the lane tracker counted NECTAR, and every doubt leaves it on.
 */
public class NectarBoostDropTest {

    /** {@code LauncherSubsystem.nectarDipTicksPerSecond} as shipped. */
    private static final double DEEP = 140.0;
    /** One loop, ms. */
    private static final long LOOP = 25;

    private final NectarBoostDrop drop = new NectarBoostDrop();
    private long nowMs = 1000;

    /** One loop outside a feed, the tracker holding {@code ownNectar} of ours. */
    private void idle(int ownNectar) {
        nowMs += LOOP;
        drop.step(nowMs, false, ownNectar, false, 0.0, DEEP);
    }

    /** One feeding loop with the wheels {@code deficit} under their target. */
    private void feed(double deficit) {
        nowMs += LOOP;
        drop.step(nowMs, true, 0, false, deficit, DEEP);
    }

    /** A POLLEN's dip (20245, 8 Dec 2026: 40 to 110 under), then back at speed. */
    private void pollen() {
        for (double d : new double[] {40, 90, 100, 80, 50, 20, -10, 0, 0, 0}) feed(d);
    }

    /** A NECTAR's dip (146 to 260 under), then back at speed. */
    private void nectar() {
        for (double d : new double[] {110, 180, 210, 80, 20, -20, -10, 0, 0, 0}) feed(d);
    }

    @Test
    public void pnppDropsAtTheNectarAndStaysDroppedForThePollenBehindIt() {
        idle(1);
        feed(0);
        pollen();
        assertFalse("the POLLEN ahead of the NECTAR goes boosted, as before", drop.dropped());
        feed(110);
        assertFalse("not yet a NECTAR's depth", drop.dropped());
        feed(180);
        assertTrue("the lane's one NECTAR is leaving", drop.dropped());
        assertTrue("one log line", drop.justDropped());
        feed(210);
        assertFalse(drop.justDropped());
        for (double d : new double[] {80, 20, -20, 0, 0}) feed(d);
        pollen();
        pollen();
        assertTrue("both POLLEN behind it at the plain speed", drop.dropped());
        assertEquals(1, drop.deepDips());
        idle(0);
        assertFalse("the feed is over: the next one decides afresh", drop.dropped());
    }

    @Test
    public void twoNectarDropOnlyAfterTheSecond() {
        idle(2);
        feed(0);
        nectar();
        assertFalse("one of two out", drop.dropped());
        pollen();
        assertFalse(drop.dropped());
        nectar();
        assertTrue(drop.dropped());
        assertEquals(2, drop.deepDips());
    }

    @Test
    public void noCountFromTheTrackerNeverDrops() {
        // The full spot alone saw the NECTAR: the boost is on, and nobody knows how many.
        idle(0);
        feed(0);
        nectar();
        pollen();
        assertFalse(drop.dropped());
    }

    @Test
    public void aTrackerThatCountsMoreNectarThanLeaveKeepsTheBoost() {
        idle(3);
        feed(0);
        nectar();
        nectar();
        pollen();
        assertFalse("a ghost NECTAR in the count: as before this class", drop.dropped());
    }

    @Test
    public void aNectarAfterTheDropPutsTheBoostBackForTheRestOfTheFeed() {
        // The tracker counted one and two leave: the second goes at the plain speed, and says so by its dip.
        idle(1);
        feed(0);
        nectar();
        assertTrue(drop.dropped());
        feed(120);
        feed(190);
        assertFalse("another deep dip: the count was short", drop.dropped());
        assertTrue(drop.justBack());
        assertFalse(drop.pieceCameIn());
        for (double d : new double[] {60, 0, 0, 0, 0, 0}) feed(d);
        nectar();
        pollen();
        assertFalse("never dropped again in this feed", drop.dropped());
    }

    @Test
    public void aPieceComingInDuringTheFeedKeepsTheBoost() {
        idle(1);
        feed(0);
        nowMs += LOOP;
        drop.step(nowMs, true, 0, true, 0.0, DEEP);
        nectar();
        assertFalse("it may be a NECTAR: shooting while intaking is as before", drop.dropped());
    }

    @Test
    public void aPieceComingInAfterTheDropUndoesIt() {
        idle(1);
        feed(0);
        nectar();
        assertTrue(drop.dropped());
        nowMs += LOOP;
        drop.step(nowMs, true, 0, true, 0.0, DEEP);
        assertFalse(drop.dropped());
        assertTrue(drop.justBack());
        assertTrue(drop.pieceCameIn());
    }

    @Test
    public void theSameDipMeasuredFromTheLowerTargetIsNotASecondNectar() {
        // 20245's deepest NECTAR dips were 260 under; with +100 dropped the same dip reads 160 under the new target.
        idle(1);
        feed(0);
        feed(150);
        assertTrue(drop.dropped());
        feed(260 - 100);
        feed(250 - 100);
        assertTrue("still the one dip", drop.dropped());
        assertEquals(1, drop.deepDips());
        for (double d : new double[] {40, 0, -10, 0, 0}) feed(d);
        pollen();
        assertTrue(drop.dropped());
    }

    @Test
    public void wheelsNotAtSpeedAsTheFeedStartsCountNoDip() {
        // The at-speed give-up feeds with the wheels low: that is not a NECTAR.
        idle(1);
        feed(300);
        feed(250);
        feed(180);
        assertFalse(drop.dropped());
        assertEquals(0, drop.deepDips());
        for (double d : new double[] {60, 20, 0, 0, 0, 0}) feed(d);
        nectar();
        assertTrue("once at speed, the NECTAR's dip counts", drop.dropped());
    }

    @Test
    public void noDipDepthIsOff() {
        idle(1);
        nowMs += LOOP;
        drop.step(nowMs, true, 0, false, 0.0, Double.NaN);
        nowMs += LOOP;
        drop.step(nowMs, true, 0, false, 500.0, Double.NaN);
        assertFalse(drop.dropped());
        nowMs += LOOP;
        drop.step(nowMs, true, 0, false, 500.0, 0.0);
        assertFalse(drop.dropped());
    }

    @Test
    public void aLoggedPpnpVolleyDropsAtItsNectar() {
        // 20245, 8 Dec 2026, 18:27 Basic Drive, the volley at 199.0 s (tracker PPBP, target 1652): the wheels'
        // average each loop from the first POLLEN to the last, as logged.
        double target = 1652;
        double[] average = {
                1660, 1650, 1610, 1560, 1550, 1570, 1600, 1630, 1660, 1680, 1670, 1630, 1590, 1600, 1610, 1650, 1660,
                1680, 1660, 1680, 1680, 1660, 1660, 1660, 1670, 1670, 1670, 1670, 1650, 1660,
                1540, 1470, 1440, 1570, 1630, 1670, 1680, 1680, 1670, 1650, 1610, 1580, 1600, 1630, 1660, 1660};
        idle(1);
        int droppedAt = -1;
        for (int i = 0; i < average.length; i++) {
            feed(target - average[i]);
            if (drop.justDropped()) droppedAt = i;
        }
        assertEquals("at the NECTAR's second loop, 1470", 31, droppedAt);
        assertTrue("the POLLEN behind it goes at the plain speed", drop.dropped());
        assertEquals(1, drop.deepDips());
    }
}
