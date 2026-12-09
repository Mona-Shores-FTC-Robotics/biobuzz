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
    private static final double HOLD = 3.0;
    private static final double REAIM = 2.0;

    /** One loop, the camera's frame taken at the heading the robot has now. */
    private static double step(HiveFace f, double cam, double odo, double heading, double t) {
        return f.update(true, cam, heading, odo, heading, t, OFFSET, DONE, HOLD, 0.0, AFTER, SPAN);
    }

    /** One loop with the frame taken at {@code frameHeading}, and the re-aim band. */
    private static double step(HiveFace f, double cam, double frameHeading, double heading, double t, double reaim) {
        return f.update(true, cam, frameHeading, NAN, heading, t, OFFSET, DONE, HOLD, reaim, AFTER, SPAN);
    }

    @Test
    public void notHeldTurnsNothing() {
        HiveFace f = new HiveFace();
        assertTrue(Double.isNaN(f.update(false, 10.0, 0.0, 10.0, 0.0, 0.0, OFFSET, DONE, HOLD, REAIM, AFTER, SPAN)));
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
        assertEquals(-10.0, f.update(true, -15.0, 0.0, NAN, 0.0, 0.0, -5.0, DONE, HOLD, REAIM, AFTER, SPAN), 1e-9);
    }

    @Test
    public void theTargetWrapsTheShortWayRound() {
        HiveFace f = new HiveFace();
        // The CELL behind on the left, the offset 5° right: 183° left is 177° right.
        assertEquals(-177.0, f.update(true, 178.0, 0.0, NAN, 0.0, 0.0, -5.0, DONE, HOLD, REAIM, AFTER, SPAN), 1e-9);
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
        f.update(false, NAN, NAN, NAN, 0.0, 1.0, OFFSET, DONE, HOLD, REAIM, AFTER, SPAN);
        step(f, NAN, 50.0, 0.0, 2.0);
        assertEquals(HiveFace.Source.ODOMETRY, f.source());
    }

    @Test
    public void itFeedsOnlyOnTheCamerasRangeWithTheTurretOnTarget() {
        assertTrue(HiveFace.mayFeed(true, true, true, true, true));
        assertFalse("no tags yet", HiveFace.mayFeed(true, false, true, true, true));
        assertFalse("turret not on the CELL", HiveFace.mayFeed(true, true, false, true, true));
        assertFalse("below launch speed", HiveFace.mayFeed(true, true, true, false, true));
        assertFalse("turret locked: Circle shoots", HiveFace.mayFeed(false, true, true, true, true));
        assertFalse("still turning, not settled", HiveFace.mayFeed(true, true, true, true, false));
    }

    /**
     * 7 Dec 2026, 19429: the same frame came back four loops running while the robot turned. Read against
     * the heading it was taken at, a repeated frame keeps the same field heading, and the turn left shrinks
     * as the Pinpoint's heading closes on it, instead of saying "15° to go" until the next frame.
     */
    @Test
    public void aRepeatedFrameDoesNotOvershoot() {
        HiveFace f = new HiveFace();
        // The CELL 20° left in a frame taken at heading 0: face 15.
        assertEquals(15.0, step(f, 20.0, 0.0, 0.0, 0.00, 0.0), 1e-9);
        // The same frame again, the robot now at 8° and then 14°: 7° and then 1° (inside DONE) to go.
        assertEquals(7.0, step(f, 20.0, 0.0, 8.0, 0.03, 0.0), 1e-9);
        assertEquals(0.0, step(f, 20.0, 0.0, 14.0, 0.06, 0.0), 1e-9);
        assertTrue(f.settled());
    }

    /** A degree of camera noise does not move the heading it faces; a real change past the re-aim band does. */
    @Test
    public void cameraNoiseInsideTheReaimBandIsIgnored() {
        HiveFace f = new HiveFace();
        step(f, OFFSET, 0.0, 0.0, 0.0, REAIM); // facing: target 0
        assertTrue(f.settled());
        assertEquals("1.5° of noise: still settled", 0.0, step(f, OFFSET + 1.5, 0.0, 0.0, 0.1, REAIM), 1e-9);
        assertEquals("-1.5° the other way", 0.0, step(f, OFFSET - 1.5, 0.0, 0.0, 0.2, REAIM), 1e-9);
        assertEquals("the CELL really 4° further left: turn", 4.0, step(f, OFFSET + 4.0, 0.0, 0.0, 0.3, REAIM), 1e-9);
    }

    /** Settled, it does not turn for an error inside HOLD; past HOLD it turns back until inside DONE again. */
    @Test
    public void settledItHoldsUntilOffByMoreThanHold() {
        HiveFace f = new HiveFace();
        step(f, OFFSET, 0.0, 0.0, 0.0, REAIM);
        assertTrue(f.settled());
        // The driver's strafe drags the heading 2.5° off: inside HOLD, no turn.
        assertEquals(0.0, step(f, NAN, NAN, -2.5, 0.1, REAIM), 1e-9);
        assertEquals(2.5, f.errorDeg(), 1e-9);
        // 3.5° off: past HOLD, turn back.
        assertEquals(3.5, step(f, NAN, NAN, -3.5, 0.2, REAIM), 1e-9);
        assertFalse(f.settled());
        // 2° off on the way back: not yet inside DONE, still turning.
        assertEquals(2.0, step(f, NAN, NAN, -2.0, 0.3, REAIM), 1e-9);
        assertEquals(0.0, step(f, NAN, NAN, -1.0, 0.4, REAIM), 1e-9);
        assertTrue(f.settled());
    }

    /** A frame lost after the camera set the heading keeps the robot on it, not on the odometry's bearing. */
    @Test
    public void aLostFrameHoldsTheCamerasHeading() {
        HiveFace f = new HiveFace();
        step(f, 10.0, 0.0, 0.0, 0.0, REAIM); // face 5
        // No frame, the odometry 3° away from the camera: the camera's heading stays.
        assertEquals(2.0, f.update(true, NAN, NAN, 11.0, 3.0, 0.1, OFFSET, DONE, HOLD, REAIM, AFTER, SPAN), 1e-9);
        assertEquals(HiveFace.Source.CAMERA, f.source());
        assertFalse(f.searching());
    }
}
