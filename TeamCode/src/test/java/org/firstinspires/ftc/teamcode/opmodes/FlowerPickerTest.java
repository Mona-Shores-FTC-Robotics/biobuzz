package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.localization.FlowerFieldPoints;

import org.junit.Test;

/** The pick's geometry: how far along the line into a FLOWER, how far off it, and the guards. */
public class FlowerPickerTest {

    private static final double EPS = 1e-9;

    /** An Auto's WALL pick aims to the robot's right of the FLOWER: +y on red's WALL FLOWER (facing -x), -y on blue's. */
    @Test
    public void autoWallPickAimsRight() {
        double was = FlowerPicker.push.autoWallRightIn;
        try {
            FlowerPicker.push.autoWallRightIn = 1.5;
            FlowerFieldPoints.Flower red = FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, true);
            assertEquals(FlowerFieldPoints.RED_WALL.x, red.x, EPS);
            assertEquals(FlowerFieldPoints.RED_WALL.y + 1.5, red.y, EPS);
            FlowerFieldPoints.Flower blue = FlowerPicker.aimedAt(FlowerFieldPoints.BLUE_WALL, true);
            assertEquals(FlowerFieldPoints.BLUE_WALL.y - 1.5, blue.y, EPS);
            assertSame("the button never moves", FlowerFieldPoints.RED_WALL, FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, false));
            // Left is a negative number, and it is honoured (it used to read as 0): -y on red's WALL FLOWER.
            FlowerPicker.push.autoWallRightIn = -1.5;
            assertEquals(FlowerFieldPoints.RED_WALL.y - 1.5, FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, true).y, EPS);
            FlowerPicker.push.autoWallRightIn = Double.NaN;
            assertSame("NaN is the centre", FlowerFieldPoints.RED_WALL, FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, true));
            FlowerPicker.push.autoWallRightIn = 40;
            assertEquals("a typo is held to the limit", FlowerFieldPoints.RED_WALL.y + FlowerPicker.MAX_OFF_CENTRE_IN,
                    FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, true).y, EPS);
            assertSame("an end-wall FLOWER has its own number, 0", FlowerFieldPoints.RED_SCORING,
                    FlowerPicker.aimedAt(FlowerFieldPoints.RED_SCORING, true));
        } finally {
            FlowerPicker.push.autoWallRightIn = was;
        }
    }

    /** An Auto's pick at red's SCORING FLOWER (facing +y) aims left of it with a negative number: -x, away from the HIVE. */
    @Test
    public void autoEndWallPickAimsByItsOwnNumber() {
        double was = FlowerPicker.push.autoEndWallRightIn;
        try {
            FlowerPicker.push.autoEndWallRightIn = -1.0;
            FlowerFieldPoints.Flower red = FlowerPicker.aimedAt(FlowerFieldPoints.RED_SCORING, true);
            assertEquals(FlowerFieldPoints.RED_SCORING.x - 1.0, red.x, EPS);
            assertEquals(FlowerFieldPoints.RED_SCORING.y, red.y, EPS);
            assertSame("the button never moves", FlowerFieldPoints.RED_SCORING, FlowerPicker.aimedAt(FlowerFieldPoints.RED_SCORING, false));
            assertSame("a side-wall FLOWER keeps its own number", FlowerFieldPoints.RED_WALL.name,
                    FlowerPicker.aimedAt(FlowerFieldPoints.RED_WALL, true).name);
        } finally {
            FlowerPicker.push.autoEndWallRightIn = was;
        }
    }

    /** Full on fewer than 4 counted keeps the intake past full a while; a counted 4, no full, or no count does not. */
    @Test
    public void fullUnderFourGetsGrace() {
        assertEquals(0.8, FlowerPicker.fullGraceS(true, 3, 0.8), EPS);
        assertEquals(0.8, FlowerPicker.fullGraceS(true, 0, 0.8), EPS);
        assertEquals("a counted 4 is full", 0.0, FlowerPicker.fullGraceS(true, 4, 0.8), EPS);
        assertEquals("not full: nothing to wait out", 0.0, FlowerPicker.fullGraceS(false, 3, 0.8), EPS);
        assertEquals("no count", 0.0, FlowerPicker.fullGraceS(true, -1, 0.8), EPS);
        assertEquals("off", 0.0, FlowerPicker.fullGraceS(true, 3, 0.0), EPS);
    }

    /** Each FLOWER's push depth comes from its own wall's number: side wall or end wall. */
    @Test
    public void standoffIsPerWall() {
        double side = FlowerPicker.push.contactStandoffIn, end = FlowerPicker.push.endWallStandoffIn;
        try {
            FlowerPicker.push.contactStandoffIn = 10.0;
            FlowerPicker.push.endWallStandoffIn = 9.0;
            assertEquals(10.0, FlowerPicker.contactStandoffIn(FlowerFieldPoints.RED_WALL), EPS);
            assertEquals(10.0, FlowerPicker.contactStandoffIn(FlowerFieldPoints.BLUE_WALL), EPS);
            assertEquals(9.0, FlowerPicker.contactStandoffIn(FlowerFieldPoints.RED_SCORING), EPS);
            assertEquals(9.0, FlowerPicker.contactStandoffIn(FlowerFieldPoints.BLUE_AUDIENCE), EPS);
            assertEquals("no FLOWER: the side wall's", 10.0, FlowerPicker.contactStandoffIn(null), EPS);
        } finally {
            FlowerPicker.push.contactStandoffIn = side;
            FlowerPicker.push.endWallStandoffIn = end;
        }
    }

    /** Facing +y at the contact point (10, 20): a robot 5 in short is -5 along, 3 in beyond is +3. */
    @Test
    public void alongTrackIsNegativeBeforeTheContactPoint() {
        double h = Math.PI / 2;
        assertEquals(-5.0, FlowerPicker.alongTrackIn(10, 15, 10, 20, h), EPS);
        assertEquals(3.0, FlowerPicker.alongTrackIn(10, 23, 10, 20, h), EPS);
        assertEquals("sideways does not count as along", -5.0, FlowerPicker.alongTrackIn(14, 15, 10, 20, h), EPS);
    }

    /** Facing +y, the robot's left is -x: a robot at x 8 is 2 in left of the line through x 10. */
    @Test
    public void lateralIsPositiveToTheLeft() {
        double h = Math.PI / 2;
        assertEquals(2.0, FlowerPicker.lateralIn(8, 15, 10, 20, h), EPS);
        assertEquals(-2.0, FlowerPicker.lateralIn(12, 15, 10, 20, h), EPS);
        assertEquals(0.0, FlowerPicker.lateralIn(10, 5, 10, 20, h), EPS);
    }

    /** Facing -x (the red WALL FLOWER's way): +y is to the robot's right. */
    @Test
    public void lateralFollowsTheHeading() {
        assertEquals(-3.0, FlowerPicker.lateralIn(20, 50, 15, 47, Math.PI), EPS);
    }

    @Test
    public void wrapTakesTheShortWayRound() {
        assertEquals(-Math.PI / 2, FlowerPicker.wrapRad(3 * Math.PI / 2), EPS);
        assertEquals(Math.PI, FlowerPicker.wrapRad(-Math.PI), EPS);
        assertEquals(0.1, FlowerPicker.wrapRad(0.1 + 4 * Math.PI), 1e-9);
    }

    @Test
    public void clampGuardsPanelsTypos() {
        assertEquals(0.25, FlowerPicker.clamp(3.0, 0.25), EPS);
        assertEquals(-0.25, FlowerPicker.clamp(-3.0, 0.25), EPS);
        assertEquals(0.1, FlowerPicker.clamp(0.1, 0.25), EPS);
        assertEquals("NaN asks for nothing", 0.0, FlowerPicker.clamp(Double.NaN, 0.25), EPS);
        assertEquals("a bad limit asks for nothing", 0.0, FlowerPicker.clamp(0.1, Double.NaN), EPS);
        assertEquals(0.0, FlowerPicker.clamp(0.1, -1.0), EPS);
    }

    @Test
    public void negativeAndNanDistancesAndTimesReadAsZero() {
        assertEquals(0.0, FlowerPicker.nn(-4.0), EPS);
        assertEquals(0.0, FlowerPicker.nn(Double.NaN), EPS);
        assertEquals(12.0, FlowerPicker.nn(12.0), EPS);
    }

    /** An Auto's drive leaves the robot at the pick spot: close enough skips the approach path. */
    @Test
    public void atPoseNeedsBothPlaceAndHeading() {
        com.pedropathing.math.Pose spot = new com.pedropathing.math.Pose(26.71, 47.36, Math.PI);
        assertEquals(true, FlowerPicker.atPose(new com.pedropathing.math.Pose(27.5, 47.0, Math.PI - 0.05), spot, 1.5, 5.0));
        assertEquals("too far", false, FlowerPicker.atPose(new com.pedropathing.math.Pose(29.0, 47.36, Math.PI), spot, 1.5, 5.0));
        assertEquals("turned", false, FlowerPicker.atPose(new com.pedropathing.math.Pose(26.71, 47.36, Math.PI - 0.2), spot, 1.5, 5.0));
        assertEquals("the short way round", true, FlowerPicker.atPose(new com.pedropathing.math.Pose(26.71, 47.36, -Math.PI + 0.02), spot, 1.5, 5.0));
    }

    @Test
    public void speedFractionsStayBetweenSlowAndFull() {
        assertEquals(0.35, FlowerPicker.unitFraction(0.35), EPS);
        assertEquals(1.0, FlowerPicker.unitFraction(3.0), EPS);
        assertEquals("a typo drives slowly, it does not stop", 0.05, FlowerPicker.unitFraction(0.0), EPS);
        assertEquals(0.05, FlowerPicker.unitFraction(Double.NaN), EPS);
    }

    /** An Auto's pick squares up on the FLOWER's line at the distance its drive stopped, held to 18–24 in. */
    @Test
    public void squareUpLandsOnTheFlowersLineAtTheSameDistance() {
        FlowerFieldPoints.Flower wall = FlowerFieldPoints.RED_WALL; // (2.71, 47.36), facing -x
        // 19.5 in out, 4 in to one side and 10° turned: squares to 19.5 in out, on the line, facing it.
        Pose spot = new Pose(22.21, 51.36, Math.PI - Math.toRadians(10));
        assertNull(FlowerPicker.squareUpRefusal(wall, spot, 12, 30));
        Pose square = FlowerPicker.squareUpPose(wall, spot, 18, 24);
        assertEquals(22.21, square.x(), EPS);
        assertEquals(47.36, square.y(), EPS);
        assertEquals(Math.PI, square.heading(), EPS);
        // Too close is pulled back to 18 (the stick swings down clear there); too far comes in to 24.
        assertEquals(20.71, FlowerPicker.squareUpPose(wall, new Pose(14.71, 47.36, Math.PI), 18, 24).x(), EPS);
        assertEquals(26.71, FlowerPicker.squareUpPose(wall, new Pose(40.0, 47.36, Math.PI), 18, 24).x(), EPS);
    }

    /**
     * The drive in to a pick lowers the stick over its last lowerWithinIn (18 in), but never with the
     * robot closer to the FLOWER than the stick swings down clear (minAutoStartIn less 0.5 in).
     */
    @Test
    public void theDriveInLowersTheStickOverItsLastStretchWhereTheStickSwingsClear() {
        FlowerFieldPoints.Flower wall = FlowerFieldPoints.RED_WALL; // (2.71, 47.36), facing -x
        Pose farOut = new Pose(60.0, 47.36, Math.PI);   // 57 in from the FLOWER
        Pose nearSpot = new Pose(22.21, 47.36, Math.PI); // 19.5 in out, where the Autos draw their pick spots
        assertEquals("still 30 in from the drive's end: not yet", false, FlowerPicker.lowerOnApproach(wall, farOut, 30.0));
        assertEquals("18 in from the end, well out: now", true, FlowerPicker.lowerOnApproach(wall, farOut, 18.0));
        assertEquals("at the spot itself, 19.5 in out: yes", true, FlowerPicker.lowerOnApproach(wall, nearSpot, 0.0));
        assertEquals("17 in from the FLOWER: too close for the swing", false,
                FlowerPicker.lowerOnApproach(wall, new Pose(19.71, 47.36, Math.PI), 2.0));
        assertEquals("17.6 in: within the 0.5 in of slack", true,
                FlowerPicker.lowerOnApproach(wall, new Pose(20.31, 47.36, Math.PI), 2.0));
    }

    /** The approach picks the FLOWER the pick will: the nearest in range, on the robot's half in an Auto. */
    @Test
    public void nearestFlowerFollowsThePicksOwnRule() {
        assertEquals(FlowerFieldPoints.RED_WALL, FlowerPicker.nearest(26.7, 47.4, true));
        assertEquals("out of range", null, FlowerPicker.nearest(70.0, 20.0, true));
        // From (60, 20) the blue AUDIENCE FLOWER is 38 in away, across the centre line.
        assertEquals("an Auto never crosses the centre line", null, FlowerPicker.nearest(60.0, 20.0, true));
        assertEquals("the button may", FlowerFieldPoints.BLUE_AUDIENCE, FlowerPicker.nearest(60.0, 20.0, false));
    }

    /** A spot far off the line, turned away, or past the FLOWER is a drawing error: the card refuses. */
    @Test
    public void squareUpRefusesASpotThatIsNotRoughlyLinedUp() {
        FlowerFieldPoints.Flower wall = FlowerFieldPoints.RED_WALL;
        assertNotNull("13 in off the line", FlowerPicker.squareUpRefusal(wall, new Pose(22.21, 60.36, Math.PI), 12, 30));
        assertNotNull("35° turned", FlowerPicker.squareUpRefusal(wall,
                new Pose(22.21, 47.36, Math.PI - Math.toRadians(35)), 12, 30));
        assertNull("29° the short way round", FlowerPicker.squareUpRefusal(wall,
                new Pose(22.21, 47.36, -Math.PI + Math.toRadians(29)), 12, 30));
        assertNotNull("behind the FLOWER", FlowerPicker.squareUpRefusal(wall, new Pose(1.0, 47.36, Math.PI), 12, 30));
        // The red SCORING FLOWER faces +y: its line runs along x = 47.36.
        assertNull(FlowerPicker.squareUpRefusal(FlowerFieldPoints.RED_SCORING, new Pose(47.36, 119.0, Math.PI / 2), 12, 30));
    }

    /** An Auto may not cross the centre line (x = 70.75), so it only grabs on its own half. */
    @Test
    public void ownHalfIsTheSameSideOfTheCentreLine() {
        assertEquals(true, FlowerPicker.ownHalf(55.0, 2.71));
        assertEquals("red's robot, blue's GARDEN", false, FlowerPicker.ownHalf(59.87, 132.0));
        assertEquals(true, FlowerPicker.ownHalf(100.0, 138.79));
        assertEquals(false, FlowerPicker.ownHalf(100.0, 47.36));
    }

    /** Letting go means done only once the pieces are being taken, and only on the button. */
    @Test
    public void lettingGoFinishesOnlyFromTheDwellOn() {
        for (GrabRoutine.Phase phase : GrabRoutine.Phase.values()) {
            boolean dwellOrBack = phase == GrabRoutine.Phase.DWELL || phase == GrabRoutine.Phase.BACK_OFF
                    || phase == GrabRoutine.Phase.SWEEP || phase == GrabRoutine.Phase.BACK;
            assertEquals(phase.toString(), dwellOrBack, GrabRoutine.releaseFinishes(phase, true));
            assertEquals("an Auto's card cut short always stops: " + phase, false,
                    GrabRoutine.releaseFinishes(phase, false));
        }
    }

    /** The push waits for the robot to slow after the line-up; an unknown speed does not hold it. */
    @Test
    public void settledIsSlowerThanTheLimit() {
        assertEquals(true, GrabRoutine.settled(1.5, 2.0));
        assertEquals(false, GrabRoutine.settled(2.0, 2.0));
        assertEquals(false, GrabRoutine.settled(11.5, 2.0));
        assertEquals("no follower speed", true, GrabRoutine.settled(Double.NaN, 2.0));
        assertEquals("a Panels typo never waits forever", false, GrabRoutine.settled(0.5, -1.0));
    }

    @Test
    public void fastPlusIsTheDefaultAndMasterStaysOneDwellLong() {
        assertEquals("FAST_PLUS on both robots (mentor, 6 Dec 2026)", FlowerPicker.Routine.FAST_PLUS,
                FlowerPicker.routine);
        assertEquals(6.0, FlowerPicker.stick.retractAfterBackIn, EPS);
        assertEquals(16.0, FlowerPicker.retractAfterBackInFor(true), EPS);
        assertEquals(2.0, FlowerPicker.multiPush.multiBackOffIn, EPS);
        assertEquals("an Auto's pick keeps taking in past full", true, FlowerPicker.autoIgnoresFull);
        FlowerPicker.Routine was = FlowerPicker.routine;
        FlowerPicker.routine = FlowerPicker.Routine.MASTER;
        try {
            assertEquals(FlowerPicker.dwell.dwellMs, FlowerPicker.atFlowerCapMs(), EPS);
            assertEquals("a full lane ends the one dwell at once", 0.0, FlowerPicker.fullEndsAfterMs(), EPS);
            assertEquals(1, FlowerPicker.pushesInUse());
        } finally {
            FlowerPicker.routine = was;
        }
    }

    @Test
    public void anAutoRunsItsOwnRoutineAndTheButtonKeepsTheShared() {
        assertEquals("shared: Autos run the button's routine", FlowerPicker.AutoRoutine.SAME_AS_BUTTON,
                FlowerPicker.autoRoutine);
        assertEquals(FlowerPicker.routine, FlowerPicker.routineFor(true));
        FlowerPicker.AutoRoutine was = FlowerPicker.autoRoutine;
        FlowerPicker.autoRoutine = FlowerPicker.AutoRoutine.MASTER;
        try {
            assertEquals(FlowerPicker.Routine.MASTER, FlowerPicker.routineFor(true));
            assertEquals("the button keeps the shared routine", FlowerPicker.routine, FlowerPicker.routineFor(false));
            assertEquals("an Auto's plan reads the Auto's routine", FlowerPicker.dwell.dwellMs,
                    FlowerPicker.atFlowerCapMs(), EPS);
        } finally {
            FlowerPicker.autoRoutine = was;
        }
    }

    @Test
    public void aClearedPanelsFieldRunsMaster() {
        FlowerPicker.Routine was = FlowerPicker.routine;
        FlowerPicker.routine = null;
        try {
            assertEquals(FlowerPicker.Routine.MASTER, FlowerPicker.routineInUse());
            assertEquals(FlowerPicker.dwell.dwellMs, FlowerPicker.atFlowerCapMs(), EPS);
        } finally {
            FlowerPicker.routine = was;
        }
    }

    @Test
    public void fastStaysItsOwnShorterDwellAndHandsOverWithTheStickClear() {
        FlowerPicker.Routine was = FlowerPicker.routine;
        FlowerPicker.routine = FlowerPicker.Routine.FAST;
        try {
            assertEquals("an Auto's pick is planned on its own dwell", FlowerPicker.fast.autoFastDwellMs,
                    FlowerPicker.atFlowerCapMs(), EPS);
            assertEquals("the button keeps its own", FlowerPicker.fast.fastDwellMs, FlowerPicker.fastDwellMsFor(false), EPS);
            double autoWas = FlowerPicker.fast.autoFastDwellMs;
            FlowerPicker.fast.autoFastDwellMs = 0;
            assertEquals("0: the button's dwell in an Auto too", FlowerPicker.fast.fastDwellMs,
                    FlowerPicker.fastDwellMsFor(true), EPS);
            FlowerPicker.fast.autoFastDwellMs = autoWas;
            assertEquals(true, FlowerPicker.fast.autoFastDwellMs < FlowerPicker.dwell.dwellMs);
            assertEquals(1, FlowerPicker.pushesInUse());
            // The stick is clear of the FLOWER 10 in back (1 Dec 2026); it may stay down further to catch a late piece.
            assertEquals("never handed over with the stick still in the FLOWER", true,
                    FlowerPicker.fast.handOverBackIn >= 10.0);
        } finally {
            FlowerPicker.routine = was;
        }
    }

    @Test
    public void fastPlusPlansAsFastAndAsksForItsPushAgainAsItHappens() {
        FlowerPicker.Routine was = FlowerPicker.routine;
        FlowerPicker.routine = FlowerPicker.Routine.FAST_PLUS;
        try {
            assertEquals("planned as FAST: one push, FAST's dwell in an Auto", FlowerPicker.fast.autoFastDwellMs,
                    FlowerPicker.atFlowerCapMs(), EPS);
            assertEquals(1, FlowerPicker.pushesInUse());
            assertEquals("a full lane ends the one dwell at once", 0.0, FlowerPicker.fullEndsAfterMs(), EPS);
            assertEquals("the push again asks the guard for real seconds", true,
                    FlowerPicker.fastPlus.pushAgainExtraS > 0.5 && FlowerPicker.fastPlus.pushAgainExtraS < 3.0);
            assertEquals("its back-off is a real move", true, FlowerPicker.multiPush.multiBackOffIn >= 1.0);
        } finally {
            FlowerPicker.routine = was;
        }
        assertEquals("an Auto may run it on its own", FlowerPicker.Routine.FAST_PLUS,
                FlowerPicker.AutoRoutine.FAST_PLUS.routine);
    }

    @Test
    public void anAutoKeepsTheStickDownToItsOwnDistanceAndTheButtonKeepsItsOwn() {
        double button = FlowerPicker.stick.retractAfterBackIn;
        double auto = FlowerPicker.stick.autoRetractAfterBackIn;
        try {
            FlowerPicker.stick.retractAfterBackIn = 6.0;
            FlowerPicker.stick.autoRetractAfterBackIn = 12.0;
            assertEquals(12.0, FlowerPicker.retractAfterBackInFor(true), EPS);
            assertEquals("the button pick is unchanged", 6.0, FlowerPicker.retractAfterBackInFor(false), EPS);
            FlowerPicker.stick.autoRetractAfterBackIn = Double.NaN;
            assertEquals("a cleared Panels field falls back to the button's", 6.0, FlowerPicker.retractAfterBackInFor(true), EPS);
            FlowerPicker.stick.autoRetractAfterBackIn = -1.0;
            assertEquals(6.0, FlowerPicker.retractAfterBackInFor(true), EPS);
        } finally {
            FlowerPicker.stick.retractAfterBackIn = button;
            FlowerPicker.stick.autoRetractAfterBackIn = auto;
        }
    }

    @Test
    public void multiPushStaysItsDwellsAndTheMovesBetweenAndIsNoLongerThanMaster() {
        FlowerPicker.Routine was = FlowerPicker.routine;
        int count = FlowerPicker.multiPush.multiPushCount;
        FlowerPicker.routine = FlowerPicker.Routine.MULTI_PUSH;
        try {
            double move = FlowerPicker.MULTI_PUSH_MOVE_MS;
            assertEquals(2, FlowerPicker.pushesInUse());
            assertEquals(FlowerPicker.multiPush.multiFirstDwellMs + move + FlowerPicker.multiPush.multiLastDwellMs, FlowerPicker.atFlowerCapMs(), EPS);
            assertEquals("full ends only the last dwell", FlowerPicker.multiPush.multiFirstDwellMs + move, FlowerPicker.fullEndsAfterMs(), EPS);
            assertEquals("at the FLOWER no longer than MASTER's dwell and its 0.27 s stall wait", true,
                    FlowerPicker.atFlowerCapMs() <= FlowerPicker.dwell.dwellMs + 270);
            assertEquals("the stick stays down through the back-off", true,
                    FlowerPicker.multiPush.multiBackOffIn < FlowerPicker.stick.retractAfterBackIn);
            FlowerPicker.multiPush.multiPushCount = 9;
            assertEquals("a typo is held to three pushes", 3, FlowerPicker.pushesInUse());
            FlowerPicker.multiPush.multiPushCount = 0;
            assertEquals("and never under two", 2, FlowerPicker.pushesInUse());
        } finally {
            FlowerPicker.routine = was;
            FlowerPicker.multiPush.multiPushCount = count;
        }
    }

    @Test
    public void anAutosFastPlusPushesAgainUntilFourArrivedTheButtonOnlyWhenNoneDid() {
        int saved = FlowerPicker.fastPlus.autoPushAgainBelowPieces;
        try {
            assertEquals("the button: only when nothing came in", 1, FlowerPicker.pushAgainBelowFor(false));
            assertEquals("an Auto: the same, from 9 Dec 2026 (it stays longer in place of pushing again)", 1,
                    FlowerPicker.pushAgainBelowFor(true));
            FlowerPicker.fastPlus.autoPushAgainBelowPieces = 4;
            assertEquals("the number is still an Auto's to raise", 4, FlowerPicker.pushAgainBelowFor(true));
            FlowerPicker.fastPlus.autoPushAgainBelowPieces = 0;
            assertEquals("a Panels typo never turns the push again off", 1, FlowerPicker.pushAgainBelowFor(true));
        } finally {
            FlowerPicker.fastPlus.autoPushAgainBelowPieces = saved;
        }
    }
}
