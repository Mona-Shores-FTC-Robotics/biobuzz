package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.subsystems.TurretArc;
import org.junit.Test;

/** The driver's Circle follows the operator's turret mode: AIM fires, LOCKED turns onto the CELL and then fires. */
public class CirclePressTest {

    @Test
    public void circleFollowsTheTurretModeNotTheRobotsConfig() {
        assertEquals(CirclePress.Kind.FIRE, CirclePress.kindFor(false, true));
        assertEquals(CirclePress.Kind.AIM_AND_FIRE, CirclePress.kindFor(false, false));
        // A robot whose turret is locked forward never aims it, whatever the mode says.
        assertEquals(CirclePress.Kind.AIM_AND_FIRE, CirclePress.kindFor(true, true));
        assertEquals(CirclePress.Kind.AIM_AND_FIRE, CirclePress.kindFor(true, false));
    }

    @Test
    public void lettingGoOrHandingBackStopsTheFire() {
        assertTrue(CirclePress.wantsFire(true, CirclePress.Kind.AIM_AND_FIRE, false));
        assertFalse("let go", CirclePress.wantsFire(false, CirclePress.Kind.AIM_AND_FIRE, false));
        assertFalse("a stick took the turn back", CirclePress.wantsFire(true, CirclePress.Kind.AIM_AND_FIRE, true));
        // A plain fire press has no turn to hand back.
        assertTrue(CirclePress.wantsFire(true, CirclePress.Kind.FIRE, true));
        assertFalse(CirclePress.wantsFire(false, CirclePress.Kind.FIRE, false));
    }

    @Test
    public void aimThenFire() {
        FireGates gates = new FireGates();
        double tol = 3.0;
        // Pressed: the launcher spins up as the robot starts to turn, 40° off the CELL. No feed.
        gates.evaluate(true, false, 40.0, tol);
        assertFalse(feed(gates));
        // Turning, at speed now, still 12° off. No feed.
        gates.evaluate(true, true, 12.0, tol);
        assertFalse(feed(gates));
        // On the CELL but the launcher dipped: no feed.
        gates.evaluate(true, false, 1.0, tol);
        assertFalse(feed(gates));
        // On the CELL and at speed: feed.
        gates.evaluate(true, true, -2.5, tol);
        assertTrue(feed(gates));
        // No aim at all (no CELL, no pose): it does not fire blind.
        gates.evaluate(true, true, Double.NaN, tol);
        assertFalse(feed(gates));
    }

    @Test
    public void anotherGateStillHoldsAnAimAndFire() {
        FireGates gates = new FireGates();
        gates.evaluate(true, true, 0.0, 3.0);
        assertFalse("the firing arc, for one", CirclePress.mayFeed(CirclePress.Kind.AIM_AND_FIRE, false,
                gates.verdict(FireGates.Gate.AIM_ON_TARGET), true));
    }

    @Test
    public void aFirePressIsTheOperatorsFire() {
        assertTrue(CirclePress.mayFeed(CirclePress.Kind.FIRE, true, FireGates.Verdict.BLOCK, false));
        assertFalse(CirclePress.mayFeed(CirclePress.Kind.FIRE, false, FireGates.Verdict.PASS, true));
    }

    @Test
    public void squareIsAShotPressOnlyWhereItShootsAnywhere() {
        // Shared (20245): Square faces the HIVE, never a shot press of Circle's kind.
        assertNull(CirclePress.pressButton(false, true, false));
        assertEquals(CirclePress.Button.CIRCLE, CirclePress.pressButton(true, true, false));
        // The Fruitport controls (TeleOpConfig.fruitportControls): Square is the same press, Circle winning a tie.
        assertEquals(CirclePress.Button.SQUARE, CirclePress.pressButton(false, true, true));
        assertEquals(CirclePress.Button.CIRCLE, CirclePress.pressButton(true, true, true));
        assertEquals(CirclePress.Button.CIRCLE, CirclePress.pressButton(true, false, true));
        assertNull(CirclePress.pressButton(false, false, true));
    }

    @Test
    public void aPressLastsWhileItsOwnButtonIsHeld() {
        assertTrue(CirclePress.held(CirclePress.Button.SQUARE, false, true));
        assertTrue("Circle joining a Square press changes nothing", CirclePress.held(CirclePress.Button.SQUARE, true, true));
        assertFalse("Square let go ends it, Circle or not", CirclePress.held(CirclePress.Button.SQUARE, true, false));
        assertTrue(CirclePress.held(CirclePress.Button.CIRCLE, true, false));
        assertFalse(CirclePress.held(CirclePress.Button.CIRCLE, false, true));
        assertFalse(CirclePress.held(null, true, true));
    }

    @Test
    public void squareShootingAnywhereHasNoArcAndCircleKeepsTheTeleOpsArc() {
        // 19429: the TeleOp's arc is 90; Circle keeps it, Square lifts it for its press.
        assertEquals(90.0, CirclePress.arcDeg(CirclePress.Button.CIRCLE, 90.0), 0.0);
        assertEquals(90.0, CirclePress.arcDeg(null, 90.0), 0.0);
        assertEquals(CirclePress.NO_ARC_DEG, CirclePress.arcDeg(CirclePress.Button.SQUARE, 90.0), 0.0);
        // Square's arc is none: the arc turn never starts and no aim is behind it.
        double none = TurretArc.limit(CirclePress.arcDeg(CirclePress.Button.SQUARE, 90.0));
        assertTrue(Double.isNaN(ArcTurn.errorDeg(150.0, 0.0, none, none, 10.0)));
        assertTrue(TurretArc.allowsFeed(170.0, 170.0, 0.0, none, none));
        // Shared (NaN): the turret's own arc.
        assertTrue(Double.isNaN(CirclePress.arcDeg(CirclePress.Button.CIRCLE, Double.NaN)));
    }

    @Test
    public void aCircleWhoseArcTurnGaveUpShootsAnywhere() {
        // TeleOpConfig.arcTurnGiveUpS: once given up, Circle's arc is lifted as Square's is.
        assertEquals(CirclePress.NO_ARC_DEG, CirclePress.arcDeg(CirclePress.Button.CIRCLE, 85.0, true), 0.0);
        assertEquals(85.0, CirclePress.arcDeg(CirclePress.Button.CIRCLE, 85.0, false), 0.0);
        assertEquals(85.0, CirclePress.arcDeg(null, 85.0, true), 0.0);
        assertEquals(1.0, TeleOpConfig.arcTurnGiveUpS, 0.0);
    }

    @Test
    public void theArcGiveUpWaitsOneSecondOutsideTheArc() {
        // The arc turn's give-up is a SpeedGiveUp with "at speed" = "aim inside the arc".
        SpeedGiveUp g = new SpeedGiveUp();
        assertFalse(g.update(true, false, true, 0.0, 1.0));
        assertFalse(g.update(true, false, true, 0.9, 1.0));
        assertTrue(g.update(true, false, true, 1.0, 1.0));
        assertTrue(g.justGaveUp());
        // Given up, it stays so for the press even as the aim comes inside, until let go.
        assertTrue(g.update(true, true, true, 1.1, 1.0));
        assertFalse(g.update(false, true, true, 1.2, 1.0));
        // Coming inside the arc before the second is up starts the clock again.
        assertFalse(g.update(true, false, true, 2.0, 1.0));
        assertFalse(g.update(true, true, true, 2.8, 1.0));
        assertFalse(g.update(true, false, true, 2.9, 1.0));
        assertFalse(g.update(true, false, true, 3.8, 1.0));
        assertTrue(g.update(true, false, true, 3.9, 1.0));
    }

    @Test
    public void fruitportControlsAreOffUntilSwitchedInPanels() {
        // Off: the controls as before (no TeleOp arc, Square faces the HIVE, margin 10).
        assertFalse(TeleOpConfig.fruitportControls);
        assertFalse(TeleOpConfig.squareShootsAnywhere());
        assertTrue(Double.isNaN(TeleOpConfig.teleOpArcDeg()));
        assertEquals(TeleOpConfig.arcTurnMarginDeg, TeleOpConfig.arcTurnMarginDegNow(), 0.0);
        // On: one switch gives all three.
        TeleOpConfig.fruitportControls = true;
        try {
            assertTrue(TeleOpConfig.squareShootsAnywhere());
            assertEquals(85.0, TeleOpConfig.teleOpArcDeg(), 0.0);
            assertEquals(5.0, TeleOpConfig.arcTurnMarginDegNow(), 0.0);
        } finally {
            TeleOpConfig.fruitportControls = false;
        }
    }

    private static boolean feed(FireGates gates) {
        return CirclePress.mayFeed(CirclePress.Kind.AIM_AND_FIRE, gates.enforcedOpen(false, true),
                gates.verdict(FireGates.Gate.AIM_ON_TARGET), gates.verdict(FireGates.Gate.LAUNCHER_AT_SPEED) == FireGates.Verdict.PASS);
    }

    @Test
    public void aTurretThatTracksPastTheArcIsHeldToNoneWhileTheFiringArcStays() {
        // Off: the turret is held to the firing arc, as before.
        assertEquals(65.0, CirclePress.holdArcDeg(65.0, false), 0.0);
        // On: the turret has no arc; the firing arc (arcDeg) is untouched and still gates the feed.
        assertEquals(CirclePress.NO_ARC_DEG, CirclePress.holdArcDeg(65.0, true), 0.0);
        assertEquals(65.0, CirclePress.arcDeg(CirclePress.Button.CIRCLE, 65.0), 0.0);
        // No TeleOp arc: the turret's own limits are never lifted.
        assertTrue(Double.isNaN(CirclePress.holdArcDeg(Double.NaN, true)));
        assertTrue(Double.isNaN(CirclePress.holdArcDeg(Double.NaN, false)));
    }
}
