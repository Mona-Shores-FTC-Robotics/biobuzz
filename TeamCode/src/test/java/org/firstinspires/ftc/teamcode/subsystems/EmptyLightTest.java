package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The lane-empty white ({@link EmptyLight}): only once a feed or an eject has emptied the lane, and until the next
 * piece comes in (mentor, 7 Dec 2026).
 */
public class EmptyLightTest {

    private static final double ARM_S = 1.5;

    @Test
    public void theGateBeamClearWithTheGateShutNeverTurnsItWhite() {
        EmptyLight light = new EmptyLight();
        // 19429's misaligned gate beam reading clear with balls behind the shut gate, no feed yet.
        for (long t = 0; t <= 20_000; t += 20) light.step(t, false, true, false, ARM_S);
        assertFalse(light.white());
    }

    @Test
    public void aFeedThatEmptiesTheLaneTurnsItWhiteAndItStaysAfterTheGateShuts() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, false, false, ARM_S);       // gate opens, balls still going out
        light.step(1_500, true, true, false, ARM_S);    // the beam clear 0.6 s, the entrance quiet: empty
        assertTrue(light.white());
        light.step(2_000, false, true, false, ARM_S);   // Circle let go
        light.step(30_000, false, false, false, ARM_S); // the beam flickers blocked with the gate shut
        light.step(30_100, false, true, false, ARM_S);
        assertTrue("stays white until a piece comes in", light.white());
    }

    @Test
    public void emptyJustAfterTheDriverLetsGoStillCounts() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, false, false, ARM_S);
        light.step(1_000, false, false, false, ARM_S);  // let go as the last ball left
        light.step(2_000, false, true, false, ARM_S);   // 1.0 s later the beam and entrance agree: empty
        assertTrue(light.white());
    }

    @Test
    public void emptyLongAfterTheFeedDoesNot() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, false, false, ARM_S);
        light.step(1_000, false, false, false, ARM_S);  // balls left behind the shut gate
        light.step(5_000, false, true, false, ARM_S);   // the beam drops out 4 s later
        assertFalse(light.white());
    }

    @Test
    public void aPieceComingInTurnsItOffAndOnlyTheNextFeedBringsItBack() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, true, false, ARM_S);
        light.step(100, false, true, false, ARM_S);
        assertTrue(light.white());
        light.step(10_000, false, true, true, ARM_S);   // the front beam sees a piece
        assertFalse(light.white());
        light.step(20_000, false, true, false, ARM_S);  // it rolled out again, gate shut
        assertFalse("no feed since: stays off", light.white());
        light.step(30_000, true, true, false, ARM_S);   // the next feed
        assertTrue(light.white());
    }

    @Test
    public void streamingPiecesInDuringTheFeedKeepItOff() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, false, true, ARM_S);         // the intake brings a piece in while firing
        light.step(500, true, false, false, ARM_S);
        assertFalse(light.white());
        light.step(2_000, true, true, false, ARM_S);     // all out
        assertTrue(light.white());
    }

    @Test
    public void anEjectArmsItLikeAFeed() {
        EmptyLight light = new EmptyLight();
        light.step(0, true, false, true, ARM_S);         // eject: pieces pass the entrance sensor going out
        light.step(800, false, false, false, ARM_S);
        light.step(1_900, false, true, false, ARM_S);
        assertTrue(light.white());
    }
}
