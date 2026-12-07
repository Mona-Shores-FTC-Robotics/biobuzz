package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link HiveFace}: the driver's Square faces the near CELL, camera first, and searches when it sees no tags. */
public class HiveFaceTest {

    private static final double NAN = Double.NaN;
    private static final double OFFSET = 5.0;
    private static final double DONE = 1.5;
    private static final double AFTER = 0.5;
    private static final double SPAN = 45.0;

    private static double step(HiveFace f, double cam, double odo, double heading, double t) {
        return f.update(true, cam, odo, heading, t, OFFSET, DONE, AFTER, SPAN);
    }

    @Test
    public void notHeldTurnsNothing() {
        HiveFace f = new HiveFace();
        assertTrue(Double.isNaN(f.update(false, 10.0, 10.0, 0.0, 0.0, OFFSET, DONE, AFTER, SPAN)));
        assertEquals(HiveFace.Source.NONE, f.source());
    }

    @Test
    public void theCameraFacesTheCellOffsetByTheTagViewAngle() {
        HiveFace f = new HiveFace();
        // The CELL 20° left: turn left until it sits OFFSET left of forward.
        assertEquals(15.0, step(f, 20.0, 30.0, 0.0, 0.0), 1e-9);
        assertEquals(HiveFace.Source.CAMERA, f.source());
        // On it: no turn left to make.
        assertEquals(0.0, step(f, OFFSET, 30.0, 15.0, 0.1), 1e-9);
    }

    @Test
    public void aNegativeOffsetFacesTheOtherWay() {
        HiveFace f = new HiveFace();
        assertEquals(-10.0, f.update(true, -15.0, NAN, 0.0, 0.0, -5.0, DONE, AFTER, SPAN), 1e-9);
    }

    @Test
    public void theTargetWrapsTheShortWayRound() {
        HiveFace f = new HiveFace();
        // The CELL behind on the left, the offset 5° right: 183° left is 177° right.
        assertEquals(-177.0, f.update(true, 178.0, NAN, 0.0, 0.0, -5.0, DONE, AFTER, SPAN), 1e-9);
        assertEquals(-170.0, HiveFace.wrap180(190.0), 1e-9);
        assertEquals(170.0, HiveFace.wrap180(-190.0), 1e-9);
    }

    @Test
    public void odometryTurnsUntilTheCameraTakesOver() {
        HiveFace f = new HiveFace();
        assertEquals(55.0, step(f, NAN, 60.0, 0.0, 0.0), 1e-9);
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
        // Tags come into view part way round: the camera's bearing wins.
        assertEquals(7.0, step(f, 12.0, 14.0, 46.0, 0.3), 1e-9);
        assertEquals(HiveFace.Source.CAMERA, f.source());
    }

    @Test
    public void anOdometryTurnThatEndsWithoutTagsSearches() {
        HiveFace f = new HiveFace();
        step(f, NAN, OFFSET + 0.5, 90.0, 0.0); // on the odometry's target, no tags
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
        step(f, NAN, OFFSET + 0.5, 90.0, AFTER - 0.01);
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
        double e = step(f, NAN, OFFSET + 0.5, 90.0, AFTER + 0.01);
        assertTrue(f.searching());
        // Sweeps left first, SPAN about the heading the search began at.
        assertEquals(SPAN, e, 1e-9);
        // Once searching, the odometry does not take it back: it is what just failed.
        step(f, NAN, 30.0, 100.0, AFTER + 0.1);
        assertTrue(f.searching());
    }

    @Test
    public void stillTurningOnOdometryDoesNotSearch() {
        HiveFace f = new HiveFace();
        for (int i = 0; i < 100; i++) step(f, NAN, 40.0, 0.0, i * 0.1);
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
    }

    @Test
    public void withoutAReferencedPoseItSearchesAtOnceAndSweepsBothWays() {
        HiveFace f = new HiveFace();
        assertEquals(SPAN, step(f, NAN, NAN, 10.0, 0.0), 1e-9);
        assertTrue(f.searching());
        // Reaches the left end: turns back to the right end.
        assertEquals(-2 * SPAN, step(f, NAN, NAN, 10.0 + SPAN, 1.0), 1e-9);
        assertEquals(-SPAN, step(f, NAN, NAN, 10.0, 2.0), 1e-9);
        // Reaches the right end: back left.
        assertEquals(2 * SPAN, step(f, NAN, NAN, 10.0 - SPAN, 3.0), 1e-9);
    }

    @Test
    public void aTagFoundWhileSearchingLocksOn() {
        HiveFace f = new HiveFace();
        step(f, NAN, NAN, 0.0, 0.0);
        assertTrue(f.searching());
        assertEquals(-3.0, step(f, 2.0, NAN, 30.0, 0.5), 1e-9);
        assertEquals(HiveFace.Source.CAMERA, f.source());
    }

    @Test
    public void withNoHeadingItCreepsLeft() {
        HiveFace f = new HiveFace();
        assertTrue(step(f, NAN, NAN, NAN, 0.0) > 0.0);
        assertTrue(f.searching());
    }

    @Test
    public void lettingGoStartsOver() {
        HiveFace f = new HiveFace();
        step(f, NAN, NAN, 0.0, 0.0);
        assertTrue(f.searching());
        f.update(false, NAN, NAN, 0.0, 1.0, OFFSET, DONE, AFTER, SPAN);
        step(f, NAN, 50.0, 0.0, 2.0);
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
    }

    @Test
    public void itFeedsOnlyOnTheCamerasRangeWithTheTurretOnTarget() {
        assertTrue(HiveFace.mayFeed(true, true, true, true));
        assertFalse("no tags yet", HiveFace.mayFeed(true, false, true, true));
        assertFalse("turret not on the CELL", HiveFace.mayFeed(true, true, false, true));
        assertFalse("below launch speed", HiveFace.mayFeed(true, true, true, false));
        assertFalse("turret locked: Circle shoots", HiveFace.mayFeed(false, true, true, true));
    }
}
