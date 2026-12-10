package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.localization.GardenFieldPoints;
import org.junit.Test;

/**
 * {@link GardenGather}'s geometry: the press onto the side wall (the button's and an Auto's alike), the
 * drive in's control point and end, and the Auto-only dwell and hand-over.
 */
public class GardenGatherTest {

    private static final double EPS = 1e-9;
    private static final double S = 141.5;

    /**
     * Red: from GARDEN_STAGING (11.5, 22.1) to an In at (8.0, 9.5) facing the audience wall (270°): the
     * control point is (8.0, 22.1), on the wall's line, level with the start.
     */
    @Test
    public void redsControlIsOnTheWallLineLevelWithTheStart() {
        Pose c = GardenGather.wallControl(new Pose(11.5, 22.1, Math.toRadians(270)), new Pose(8.0, 9.5, Math.toRadians(270)));
        assertEquals(8.0, c.x(), EPS);
        assertEquals(22.1, c.y(), EPS);
    }

    /** Blue's GARDEN is red's turned half a turn: the same control point, turned. */
    @Test
    public void bluesIsRedsTurnedHalfATurn() {
        Pose c = GardenGather.wallControl(new Pose(S - 11.5, S - 22.1, Math.toRadians(90)), new Pose(S - 8.0, S - 9.5, Math.toRadians(90)));
        assertEquals(S - 8.0, c.x(), EPS);
        assertEquals(S - 22.1, c.y(), EPS);
    }

    /** A start already on the wall's line puts the control point on the straight line: the In stays straight. */
    @Test
    public void aStartOnTheWallLineStaysStraight() {
        Pose c = GardenGather.wallControl(new Pose(8.0, 20.0, Math.toRadians(270)), new Pose(8.0, 9.5, Math.toRadians(270)));
        assertEquals(8.0, c.x(), EPS);
        assertEquals(20.0, c.y(), EPS);
    }

    /**
     * The press, from red's GARDEN_STAGING (11.5, 22.1): the gather line x 8.5, wallPressIn (2) into the wall
     * is x 6.5, level with the start (12.6 in back, more than minBackIn), facing 270°. Blue's is red's turned
     * half a turn. The button and an Auto's card both use it.
     */
    @Test
    public void thePressGoesOntoTheSideWallLevelWithTheRobot() {
        Pose red = GardenGather.pressPose(GardenFieldPoints.RED, new Pose(11.5, 22.1, Math.toRadians(200)));
        assertEquals(6.5, red.x(), 1e-6);
        assertEquals(22.1, red.y(), 1e-6);
        assertEquals(Math.toRadians(270), red.heading(), 1e-6);
        Pose blue = GardenGather.pressPose(GardenFieldPoints.BLUE, new Pose(S - 11.5, S - 22.1, Math.toRadians(90)));
        assertEquals(S - 6.5, blue.x(), 1e-6);
        assertEquals(S - 22.1, blue.y(), 1e-6);
    }

    /**
     * A robot already close to the corner presses no closer than minBackIn (6) back from the gather pose
     * (y 9.5 + 6 = 15.5), so the drive in has room to run; one far out across the field presses level with it.
     */
    @Test
    public void thePressStaysAtLeastMinBackFromTheCorner() {
        Pose near = GardenGather.pressPose(GardenFieldPoints.RED, new Pose(20.0, 11.0, Math.toRadians(270)));
        assertEquals(6.5, near.x(), 1e-6);
        assertEquals(9.5 + new GardenGather.Start().minBackIn, near.y(), 1e-6);
        Pose far = GardenGather.pressPose(GardenFieldPoints.RED, new Pose(40.0, 35.0, Math.toRadians(0)));
        assertEquals(6.5, far.x(), 1e-6);
        assertEquals(35.0, far.y(), 1e-6);
    }

    /**
     * After the press, the drive in runs along where it stopped: red facing the audience wall (270°, the
     * side wall on the right at x 0), a robot that stopped at x 7.0 against a gather line at x 8.5 shifts
     * the line 1.5 in toward the wall; one that stopped at x 10.0 shifts it 1.5 in away; held to the cap.
     */
    @Test
    public void theDriveInFollowsWhereThePressMetTheWall() {
        Pose g = GardenFieldPoints.RED.gather;
        assertEquals(1.5, GardenGather.wallLineShiftIn(g, new Pose(7.0, 30.0, g.heading()), 4.0), EPS);
        assertEquals(-1.5, GardenGather.wallLineShiftIn(g, new Pose(10.0, 30.0, g.heading()), 4.0), EPS);
        assertEquals(4.0, GardenGather.wallLineShiftIn(g, new Pose(1.0, 30.0, g.heading()), 4.0), EPS);
    }

    /**
     * The drive in's end from a press that stopped at x 7.0: the gather pose (8.5, 9.5) moved 1.5 in toward
     * the side wall (x 7.0), extraDepthIn (-3) short (y 12.5), turned intoCornerDeg (1) clockwise.
     */
    @Test
    public void theDriveInEndsOnThePressLineShortOfTheWall() {
        Pose in = GardenGather.inPoseFrom(GardenFieldPoints.RED, new Pose(7.0, 22.1, Math.toRadians(270)));
        assertEquals(7.0, in.x(), 1e-6);
        assertEquals(9.5 - new GardenGather.DriveIn().extraDepthIn, in.y(), 1e-6);
        assertEquals(Math.toRadians(270 - new GardenGather.DriveIn().intoCornerDeg), in.heading(), 1e-6);
    }

    /** extraDepthIn may end the drive in short of the gather pose, down to its floor; NaN is 0. */
    @Test
    public void extraDepthMayBeNegativeToItsFloor() {
        double was = GardenGather.driveIn.extraDepthIn;
        try {
            GardenGather.driveIn.extraDepthIn = -3.5;
            assertEquals(-3.5, GardenGather.extraDepthIn(), EPS);
            GardenGather.driveIn.extraDepthIn = -50.0;
            assertEquals(GardenGather.MIN_EXTRA_DEPTH_IN, GardenGather.extraDepthIn(), EPS);
            GardenGather.driveIn.extraDepthIn = Double.NaN;
            assertEquals(0.0, GardenGather.extraDepthIn(), EPS);
        } finally {
            GardenGather.driveIn.extraDepthIn = was;
        }
    }

    /** The GARDEN: the nearest in range, on the robot's half in an Auto, either for the button. */
    @Test
    public void nearestGardenFollowsTheGathersOwnRule() {
        assertEquals(GardenFieldPoints.RED, GardenGather.nearest(11.5, 22.1, true));
        assertEquals(GardenFieldPoints.BLUE, GardenGather.nearest(130.0, 119.4, true));
        assertEquals("out of range (maxRangeIn 45)", null, GardenGather.nearest(60.0, 60.0, true));
    }

    /**
     * The drive back is done where it stands once it has stalled: 14 Nov's two slow back outs crept
     * an inch short for 1.5 and 2.8 s. Not in its first moments, and not while it still gets closer.
     */
    @Test
    public void theBackOutEndsWhenItStallsShort() {
        assertEquals("stalled for 0.5 s, 1.4 s in", true, GrabRoutine.backStalled(1400, 500, 400));
        assertEquals("still getting closer", false, GrabRoutine.backStalled(600, 50, 400));
        assertEquals("the path's first moments, ramping up", false, GrabRoutine.backStalled(500, 450, 400));
        assertEquals("off", false, GrabRoutine.backStalled(3000, 2500, 0));
    }

    /** The hand-over: an Auto's when set, never the button's. */
    @Test
    public void anAutoGatherHandsOverOnlyWhenSet() {
        double before = GardenGather.back.autoHandOverBackIn;
        try {
            GardenGather.back.autoHandOverBackIn = 0.0;
            assertEquals("off by default: backs all the way", 0.0, GardenGather.handOverBackIn(true), EPS);
            GardenGather.back.autoHandOverBackIn = 1.0;
            assertEquals("an Auto's gather hands over", 1.0, GardenGather.handOverBackIn(true), EPS);
            assertEquals("the button's gather never does", 0.0, GardenGather.handOverBackIn(false), EPS);
            GardenGather.back.autoHandOverBackIn = -3.0;
            assertEquals("a negative value is off", 0.0, GardenGather.handOverBackIn(true), EPS);
        } finally {
            GardenGather.back.autoHandOverBackIn = before;
        }
    }

    @Test
    public void anAutoGatherDwellsItsOwnTimeOnlyWhenSet() {
        double before = GardenGather.dwell.autoDwellMs;
        try {
            GardenGather.dwell.autoDwellMs = 0;
            assertEquals("off by default", GardenGather.dwell.dwellMs, GardenGather.dwellMs(true), EPS);
            GardenGather.dwell.autoDwellMs = 500;
            assertEquals("an Auto's gather", 500, GardenGather.dwellMs(true), EPS);
            assertEquals("the button's gather keeps dwellMs", GardenGather.dwell.dwellMs, GardenGather.dwellMs(false), EPS);
        } finally {
            GardenGather.dwell.autoDwellMs = before;
        }
    }
    /** Red's sweep: 24 in along the audience wall away from the side wall, half an inch off it, facing it. */
    @Test
    public void redsSweepRunsAlongTheAudienceWallAwayFromTheSideWall() {
        Pose e = GardenGather.sweepEnd(GardenFieldPoints.RED);
        assertEquals(32.5, e.x(), 1e-6);
        assertEquals(10.0, e.y(), 1e-6);
        assertEquals(GardenFieldPoints.RED.gather.heading(), e.heading(), 1e-9);
    }

    /** Blue's sweep is red's turned half a turn. */
    @Test
    public void bluesSweepIsRedsTurned() {
        Pose e = GardenGather.sweepEnd(GardenFieldPoints.BLUE);
        assertEquals(S - 32.5, e.x(), 1e-6);
        assertEquals(S - 10.0, e.y(), 1e-6);
    }

    @Test
    public void noLengthMeansNoSweep() {
        double before = GardenGather.sweep.lengthIn;
        try {
            GardenGather.sweep.lengthIn = 0;
            assertEquals(null, GardenGather.sweepEnd(GardenFieldPoints.RED));
        } finally {
            GardenGather.sweep.lengthIn = before;
        }
    }

    /** The button's press from far up the wall ends near the corner; an Auto's stays level with the robot. */
    @Test
    public void theButtonsPressEndsNearTheCornerFromFarUpTheWall() {
        Pose g = GardenFieldPoints.RED.gather;
        Pose from = new Pose(30.0, 40.0, Math.toRadians(270));
        Pose button = GardenGather.pressPose(GardenFieldPoints.RED, from, 10.0);
        Pose auto = GardenGather.pressPose(GardenFieldPoints.RED, from);
        assertEquals("10 in back from the gather pose", g.y() + 10.0, button.y(), 1e-6);
        assertEquals("level with the robot", 40.0, auto.y(), 1e-6);
        assertEquals("the same wall line", auto.x(), button.x(), 1e-9);
    }

    @Test
    public void theButtonsPressNeverEndsCloserThanMinBack() {
        Pose g = GardenFieldPoints.RED.gather;
        Pose button = GardenGather.pressPose(GardenFieldPoints.RED, new Pose(30.0, 40.0, 0), 2.0);
        assertEquals(g.y() + GardenGather.start.minBackIn, button.y(), 1e-6);
    }

    /** A positive sweep angle turns the robot CCW (red: 270° to 275°); the end point does not move. */
    @Test
    public void theSweepAngleTurnsTheRobotNotTheEnd() {
        double before = GardenGather.sweep.angleDeg;
        try {
            Pose square = GardenGather.sweepEnd(GardenFieldPoints.RED);
            GardenGather.sweep.angleDeg = 5.0;
            Pose angled = GardenGather.sweepEnd(GardenFieldPoints.RED);
            assertEquals(square.x(), angled.x(), 1e-9);
            assertEquals(square.y(), angled.y(), 1e-9);
            assertEquals(Math.toRadians(275), angled.heading(), 1e-9);
            GardenGather.sweep.angleDeg = 40.0;
            assertEquals("held to 15", Math.toRadians(285), GardenGather.sweepEnd(GardenFieldPoints.RED).heading(), 1e-9);
        } finally {
            GardenGather.sweep.angleDeg = before;
        }
    }

    /** An Auto's gather ignores a full lane with the switch on; the button's never does. */
    @Test
    public void onlyAnAutosGatherIgnoresFull() {
        boolean was = GardenGather.dwell.autoIgnoresFull;
        try {
            GardenGather.dwell.autoIgnoresFull = true;
            org.junit.Assert.assertTrue(GardenGather.ignoresFull(true));
            org.junit.Assert.assertFalse(GardenGather.ignoresFull(false));
            GardenGather.dwell.autoIgnoresFull = false;
            org.junit.Assert.assertFalse(GardenGather.ignoresFull(true));
        } finally {
            GardenGather.dwell.autoIgnoresFull = was;
        }
    }
}
