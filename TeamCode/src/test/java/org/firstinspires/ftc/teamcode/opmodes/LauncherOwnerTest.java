package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.opmodes.LauncherOwner.Effect;
import org.firstinspires.ftc.teamcode.opmodes.LauncherOwner.Owner;
import org.junit.Test;

/** {@link LauncherOwner}: who has the launcher, and so when it spins down. */
public class LauncherOwnerTest {

    @Test
    public void startsIdle() {
        LauncherOwner o = new LauncherOwner();
        assertFalse(o.spinning());
        assertEquals(Owner.NONE, o.owner());
    }

    @Test
    public void squareAloneSpinsUpAndDownWithThePress() {
        LauncherOwner o = new LauncherOwner();
        assertEquals(Effect.SPIN_UP, o.squarePressStarted());
        assertTrue(o.spinning());
        assertEquals(Effect.SPIN_DOWN, o.squarePressEnded(0.0, 0.0));
        assertFalse(o.spinning());
    }

    @Test
    public void preSpunLauncherStaysOnThroughSquareAndIdlesWhenItIsLetGo() {
        LauncherOwner o = new LauncherOwner();
        o.operatorFire(false);
        assertEquals(Effect.KEEP, o.squarePressStarted()); // already at speed: no spin-up wait
        assertTrue(o.spinning());
        assertEquals(Effect.SPIN_DOWN, o.squarePressEnded(0.0, 0.0)); // let go: done shooting
        assertFalse(o.spinning());
    }

    @Test
    public void fireFromIdleSpinsUpAndItStaysUp() {
        LauncherOwner o = new LauncherOwner();
        assertEquals(Effect.SPIN_UP, o.operatorFire(false));
        assertEquals(Owner.OPERATOR, o.owner());
        assertEquals(Effect.KEEP, o.operatorFire(false));
        assertEquals("nothing idles it without Square: no toggle in a match", Effect.KEEP, o.tick(1000.0));
        assertTrue(o.spinning());
    }

    @Test
    public void fireWithUnjamHeldDoesNotSpinUp() {
        LauncherOwner o = new LauncherOwner();
        assertEquals(Effect.KEEP, o.operatorFire(true));
        assertFalse(o.spinning());
    }

    @Test
    public void fireDuringSquareChangesNothingAndLettingGoStillIdles() {
        LauncherOwner o = new LauncherOwner();
        o.squarePressStarted();
        assertEquals(Effect.KEEP, o.operatorFire(false));
        assertEquals(Owner.SQUARE, o.owner());
        assertEquals(Effect.SPIN_DOWN, o.squarePressEnded(0.0, 0.0));
    }

    @Test
    public void squareLetGoKeepsSpinningForAWhileThenIdles() {
        LauncherOwner o = new LauncherOwner();
        o.squarePressStarted();
        assertEquals(Effect.KEEP, o.squarePressEnded(10.0, 3.0));
        assertTrue(o.spinning());
        assertEquals(Owner.LINGER, o.owner());
        assertEquals(Effect.KEEP, o.tick(12.9));
        assertEquals(Effect.SPIN_DOWN, o.tick(13.0));
        assertFalse(o.spinning());
        assertEquals(Effect.KEEP, o.tick(13.1));
    }

    @Test
    public void squareAgainWhileStillSpinningNeedsNoSpinUp() {
        LauncherOwner o = new LauncherOwner();
        o.squarePressStarted();
        o.squarePressEnded(10.0, 3.0);
        assertEquals(Effect.KEEP, o.squarePressStarted());
        assertEquals(Owner.SQUARE, o.owner());
        assertEquals(Effect.KEEP, o.tick(20.0)); // the old deadline does not idle a new press
        assertEquals(Effect.KEEP, o.squarePressEnded(21.0, 3.0));
        assertEquals(Effect.SPIN_DOWN, o.tick(24.0));
    }

    @Test
    public void operatorFireWhileStillSpinningTakesItOver() {
        LauncherOwner o = new LauncherOwner();
        o.squarePressStarted();
        o.squarePressEnded(10.0, 3.0);
        assertEquals(Effect.KEEP, o.operatorFire(false));
        assertEquals(Owner.OPERATOR, o.owner());
        assertEquals(Effect.KEEP, o.tick(20.0)); // the Fire's now: it stays at launch speed
        assertTrue(o.spinning());
    }

    @Test
    public void unjamFireWhileStillSpinningDoesNotTakeItOver() {
        LauncherOwner o = new LauncherOwner();
        o.squarePressStarted();
        o.squarePressEnded(10.0, 3.0);
        assertEquals(Effect.KEEP, o.operatorFire(true));
        assertEquals(Effect.SPIN_DOWN, o.tick(13.0));
    }
}
