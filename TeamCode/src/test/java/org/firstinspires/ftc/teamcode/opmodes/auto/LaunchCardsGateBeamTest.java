package org.firstinspires.ftc.teamcode.opmodes.auto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FeedWatch;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * {@link LaunchCards} with the throat beam <b>behind the gate</b> ({@code BeamBreakSubsystem.throatBehindGate}):
 * it counts nothing, so the volley keeps its shot counter and set time, and also ends once the beam
 * has stayed clear with the lane empty. A ball waiting in it is never a jam. Through Ivy's real
 * scheduler with a fake launcher, feeder and beam, as {@link LaunchCardsThroatTest}.
 */
public class LaunchCardsGateBeamTest {

    private static final double LOOP_S = 0.02;

    private final List<String> log = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();
    private double now;
    /** The beam is broken until this time (the volley's balls passing, touching), clear after it. */
    private double blockedUntil;
    /** Shots the dip detector has counted, from this time on: 4 (NaN: never). */
    private double fourShotsAt = Double.NaN;
    /** One shot counted from this time on (NaN: never), for a volley that has fired but not all. */
    private double oneShotAt = Double.NaN;
    /** A late ball in the beam over [lateFrom, lateUntil) (NaN: none). */
    private double lateFrom = Double.NaN, lateUntil = Double.NaN;
    private FeedWatch.Lane lane;
    /** The gate beam has not seen a ball this OpMode (unplugged, wrong pin): it reports no clear time. */
    private boolean deadBeam;
    private boolean behindGateBefore;
    private LaunchCards cards;

    private double gapBefore, emptyBefore, feedBefore, firstFeedBefore, countedEndBefore;
    private boolean laneClearBefore;
    private double callAtShotBefore;
    private boolean boostPastCountBefore;
    private double holdForNectarBefore;
    /** Our NECTAR is in the lane over [nectarFrom, nectarUntil) (NaN: never). */
    private double nectarFrom = Double.NaN, nectarUntil = Double.NaN;

    @Before
    public void setUp() {
        Scheduler.reset();
        now = 0;
        blockedUntil = 0;
        lane = FeedWatch.Lane.EMPTY;
        deadBeam = false;
        behindGateBefore = BeamBreakSubsystem.throatBehindGate;
        fourShotsAt = Double.NaN;
        oneShotAt = Double.NaN;
        lateFrom = Double.NaN;
        lateUntil = Double.NaN;
        BeamBreakSubsystem.lateBallGapS = 0.15;
        BeamBreakSubsystem.lateBallGraceS = 0.6;
        BeamBreakSubsystem.lateBallMaxS = 1.2;
        gapBefore = BeamBreakSubsystem.stuckGapS;
        emptyBefore = BeamBreakSubsystem.gateClearEmptyS;
        countedEndBefore = BeamBreakSubsystem.countedEndClearS;
        BeamBreakSubsystem.countedEndClearS = 0.3;
        feedBefore = LaunchCards.launchAllFeedS;
        firstFeedBefore = LaunchCards.firstLaunchAllFeedS;
        laneClearBefore = IntakeSubsystem.clearFeedJam;
        IntakeSubsystem.clearFeedJam = true;
        BeamBreakSubsystem.stuckGapS = 1.2;
        BeamBreakSubsystem.gateClearEmptyS = 0.5;
        LaunchCards.gateLeadS = 0.0;
        LaunchCards.launchAllEndAfterShots = 4;
        LaunchCards.launchOnApproach = true;
        LaunchCards.maxSpinUpWaitS = 2.5;
        // The set time stays the volley's backstop with this beam.
        LaunchCards.launchAllFeedS = 3.0;
        LaunchCards.firstLaunchAllFeedS = 3.0;
        PathEndSettle.maxSettleWaitS = 1.0;
        cards = new LaunchCards(
                new LaunchCards.Launcher() {
                    @Override public void spinUp() { }
                    @Override public void spinUpBoosted(double boost) { log.add(at("boost")); }
                    @Override public boolean atSpeed() { return true; }
                    @Override public int shots() {
                        if (!Double.isNaN(fourShotsAt) && now >= fourShotsAt - 1e-9) return 4;
                        return !Double.isNaN(oneShotAt) && now >= oneShotAt - 1e-9 ? 1 : 0;
                    }
                    // No throatBalls(): a beam behind the gate counts nothing (-1, the default).
                    @Override public FeedWatch.Lane lane() { return lane; }
                    @Override public boolean holdsOwnNectar() {
                        return !Double.isNaN(nectarFrom) && now >= nectarFrom - 1e-9 && now < nectarUntil;
                    }
                    @Override public double gateClearS() {
                        if (deadBeam) return -1.0;
                        if (now < blockedUntil) return 0.0;
                        if (!Double.isNaN(lateFrom) && now >= lateFrom - 1e-9) {
                            return now < lateUntil ? 0.0 : now - lateUntil;
                        }
                        return now - blockedUntil;
                    }
                },
                new LaunchCards.Feeder() {
                    @Override public void feed() { log.add(at("feed")); }
                    @Override public void idle() { log.add(at("idle")); }
                    @Override public void reverse() { log.add(at("reverse")); }
                },
                () -> true,
                (end, pose, remainingIn) -> true,
                notes::add,
                () -> now)
                .onCallNectar(() -> log.add(at("light")));
        callAtShotBefore = LaunchCards.callNectarAtShot;
        boostPastCountBefore = LaunchCards.boostPastCount;
        LaunchCards.callNectarAtShot = 1;
        LaunchCards.boostPastCount = true;
        holdForNectarBefore = LaunchCards.holdFeedForNectarS;
        LaunchCards.holdFeedForNectarS = 0.0;
        LaunchCards.nectarHoldQuietS = 0.8;
        LaunchCards.nectarHoldMaxS = 3.0;
        nectarFrom = Double.NaN;
        nectarUntil = Double.NaN;
        LaunchCards.pollenGateClearEmptyS = 0.0;
    }

    @After
    public void restore() {
        BeamBreakSubsystem.stuckGapS = gapBefore;
        BeamBreakSubsystem.gateClearEmptyS = emptyBefore;
        BeamBreakSubsystem.countedEndClearS = countedEndBefore;
        LaunchCards.launchAllFeedS = feedBefore;
        LaunchCards.firstLaunchAllFeedS = firstFeedBefore;
        IntakeSubsystem.clearFeedJam = laneClearBefore;
        LaunchCards.callNectarAtShot = callAtShotBefore;
        LaunchCards.boostPastCount = boostPastCountBefore;
        LaunchCards.holdFeedForNectarS = holdForNectarBefore;
        LaunchCards.pollenGateClearEmptyS = 0.0;
        BeamBreakSubsystem.throatBehindGate = behindGateBefore;
    }

    /** 7 Dec 2026: a dead gate beam keeps a robot's 4 s backstop from becoming every volley's length. */
    @Test
    public void aGateBeamThatNeverSawABallFeedsForTheThinTimesNotTheBackstop() {
        BeamBreakSubsystem.throatBehindGate = true;
        LaunchCards.launchAllFeedS = 4.0;
        LaunchCards.firstLaunchAllFeedS = 4.0;
        deadBeam = true;
        Command first = cards.launchAll();
        double startFirst = now;
        double endFirst = runToEnd(first, 8);
        assertEquals("the preloads: withoutGateBeamFirstFeedS", 2.8, feedLength(startFirst), 2 * LOOP_S + 1e-6);
        log.clear();
        double startLater = now;
        runToEnd(cards.launchAll(), 8);
        assertEquals("a later volley: withoutGateBeamFeedS", 2.4, feedLength(startLater), 2 * LOOP_S + 1e-6);
        assertEquals(true, endFirst > startFirst);
    }

    @Test
    public void aWorkingGateBeamKeepsTheRobotsOwnBackstop() {
        BeamBreakSubsystem.throatBehindGate = true;
        LaunchCards.launchAllFeedS = 4.0;
        LaunchCards.firstLaunchAllFeedS = 4.0;
        blockedUntil = 100;            // a ball held at the gate the whole time: nothing ends it but the set time
        runToEnd(cards.launchAll(), 8);
        assertEquals(4.0, feedLength(0), 2 * LOOP_S + 1e-6);
    }

    @Test
    public void withoutTheBeamSwitchTheCapNeverApplies() {
        BeamBreakSubsystem.throatBehindGate = false;
        LaunchCards.launchAllFeedS = 4.0;
        LaunchCards.firstLaunchAllFeedS = 4.0;
        assertEquals(4.0, LaunchCards.volleyFeedS(false, false), 1e-9);
        assertEquals(2.4, LaunchCards.volleyFeedS(false, true), 1e-9);
        LaunchCards.launchAllFeedS = 2.0;
        assertEquals("never raises a shorter set time", 2.0, LaunchCards.volleyFeedS(false, true), 1e-9);
    }

    /** From the first "feed" at or after {@code from} to the first "idle" after it, s. */
    private double feedLength(double from) {
        double fed = Double.NaN, idled = Double.NaN;
        for (String e : log) {
            double t = Double.parseDouble(e.substring(e.indexOf('@') + 1));
            if (t < from - 1e-9) continue;
            if (Double.isNaN(fed) && e.startsWith("feed@")) fed = t;
            else if (!Double.isNaN(fed) && e.startsWith("idle@")) { idled = t; break; }
        }
        if (Double.isNaN(fed) || Double.isNaN(idled)) fail("no feed then idle after " + from + ": " + log);
        return idled - fed;
    }

    private String at(String what) {
        return String.format(Locale.US, "%s@%.2f", what, now);
    }

    private double runToEnd(Command command, double maxSeconds) {
        command.schedule();
        double end = now + maxSeconds;
        while (now < end) {
            Scheduler.execute();
            if (!command.isScheduled()) return now;
            now += LOOP_S;
        }
        fail("Still running after " + maxSeconds + " s. Log: " + log + " notes " + notes);
        return Double.NaN;
    }

    private String note(String containing) {
        for (String n : notes) if (n.contains(containing)) return n;
        return null;
    }

    private int count(String prefix) {
        int n = 0;
        for (String e : log) if (e.startsWith(prefix)) n++;
        return n;
    }

    // ------------------------------------------------ a volley drawn right before CallNectar (mentor, 7 Dec 2026)

    @Test
    public void aVolleyBeforeCallNectarTurnsTheLightOnAtItsFirstCountedBall() {
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        runToEnd(cards.launchAll(), 5);
        assertEquals(java.util.Collections.singletonList("light@0.50"), lightsAndBoosts());
        assertNotNull(notes.toString(), note("NECTAR light on, ball 1 counted"));
    }

    @Test
    public void withFewerBallsCountedTheLightComesOnAsTheFeedEnds() {
        cards.volleyCallsNectar(true);
        LaunchCards.callNectarAtShot = 2;
        blockedUntil = 1.6;
        oneShotAt = 0.5;               // one counted, then the lane goes empty
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals(java.util.Collections.singletonList(String.format(Locale.US, "light@%.2f", ended)), lightsAndBoosts());
        assertNotNull(notes.toString(), note("NECTAR light on, the feed ended with 1 counted"));
    }

    @Test
    public void aVolleyNotBeforeCallNectarNeverTouchesTheLightOrTheBoost() {
        cards.volleyCallsNectar(false);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.2;             // counted with a ball still at the gate: it feeds on
        runToEnd(cards.launchAll(), 5);
        assertEquals(java.util.Collections.emptyList(), lightsAndBoosts());
        assertNotNull(notes.toString(), note("counted its last shot with a ball at the gate"));
    }

    @Test
    public void aBallPastTheCountGetsTheNectarBoost() {
        // The human player's NECTAR rolled in early: right behind the 4th POLLEN, at the gate as the 4th is counted.
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.2;
        runToEnd(cards.launchAll(), 5);
        assertEquals(java.util.Arrays.asList("light@0.50", "boost@1.20"), lightsAndBoosts());
        assertNotNull(notes.toString(), note("the ball past the count gets the NECTAR boost"));
    }

    @Test
    public void theBoostPastTheCountHasItsOwnSwitch() {
        LaunchCards.boostPastCount = false;
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.2;
        runToEnd(cards.launchAll(), 5);
        assertEquals(java.util.Collections.singletonList("light@0.50"), lightsAndBoosts());
    }

    @Test
    public void theLightAtABallHasItsOwnSwitch() {
        LaunchCards.callNectarAtShot = 0;
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        runToEnd(cards.launchAll(), 5);
        assertEquals("off: the light waits for the CallNectar card", java.util.Collections.emptyList(), lightsAndBoosts());
    }

    // ------------------------------------------------ a shorter clear time for a volley with no NECTAR (mentor, 9 Dec 2026)

    @Test
    public void aPollenVolleyEndsOnItsOwnShorterClearTime() {
        BeamBreakSubsystem.gateClearEmptyS = 1.2;      // 20245's
        LaunchCards.pollenGateClearEmptyS = 0.7;
        blockedUntil = 1.0;
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("0.7 s after the last ball cleared the gate, not 1.2", 1.7, ended, 0.03);
    }

    @Test
    public void aVolleyWithOurNectarInItKeepsTheLongClearTime() {
        BeamBreakSubsystem.gateClearEmptyS = 1.2;
        LaunchCards.pollenGateClearEmptyS = 0.7;
        blockedUntil = 1.0;
        nectarFrom = 0.0;              // in the lane as the feed starts, launched by 0.6 s
        nectarUntil = 0.6;
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("1.2 s after the last ball cleared the gate", 2.2, ended, 0.03);
    }

    @Test
    public void theShorterClearTimeIsOffShared() {
        BeamBreakSubsystem.gateClearEmptyS = 1.2;
        blockedUntil = 1.0;
        assertEquals(2.2, runToEnd(cards.launchAll(), 5), 0.03);
    }

    // ------------------------------------------------ the feed held open for the roll (mentor, 9 Dec 2026)

    @Test
    public void heldOpenTheNectarGoesOutInTheVolleysOwnFeed() {
        LaunchCards.holdFeedForNectarS = 2.5;
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.96;            // the volley's own end, on the test's 20 ms loop
        nectarFrom = 2.6;              // the roll arrives, and is out of the lane by 3.2 s
        nectarUntil = 3.2;
        double ended = runToEnd(cards.launchAll(), 8);
        assertEquals("0.8 s after the NECTAR was last seen", 4.0, ended, 0.05);
        assertEquals("one feed, one gate", 1, count("feed"));
        assertEquals(java.util.Arrays.asList("light@0.50", "boost@1.96"), lightsAndBoosts());
        assertNotNull(notes.toString(), note("the gate stays open for the NECTAR"));
        assertNotNull(notes.toString(), note("which came through"));
    }

    @Test
    public void heldOpenWithNoNectarItEndsThatLongAfterTheLight() {
        LaunchCards.holdFeedForNectarS = 2.5;
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        double ended = runToEnd(cards.launchAll(), 8);
        assertEquals("2.5 s after the light at 0.5 s", 3.0, ended, 0.05);
        assertNotNull(notes.toString(), note("a NECTAR that never came"));
    }

    @Test
    public void aNectarThatNeverLeavesTheLaneEndsTheHoldAtItsLimit() {
        LaunchCards.holdFeedForNectarS = 2.5;
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        nectarFrom = 2.6;
        nectarUntil = 99;
        double ended = runToEnd(cards.launchAll(), 8);
        assertEquals("3.0 s after the volley's own end", 4.95, ended, 0.05);
    }

    @Test
    public void theHoldIsOffSharedAndOnlyForAVolleyThatCallsTheNectar() {
        cards.volleyCallsNectar(true);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        assertEquals("off: the volley ends at its count", 1.95, runToEnd(cards.launchAll(), 8), 0.05);

        setUp();
        LaunchCards.holdFeedForNectarS = 2.5;
        cards.volleyCallsNectar(false);
        blockedUntil = 1.6;
        oneShotAt = 0.5;
        fourShotsAt = 1.95;
        assertEquals("no CallNectar after it: no hold", 1.95, runToEnd(cards.launchAll(), 8), 0.05);
    }

    private List<String> lightsAndBoosts() {
        List<String> out = new ArrayList<>();
        for (String e : log) if (e.startsWith("light") || e.startsWith("boost")) out.add(e);
        return out;
    }

    @Test
    public void theVolleyEndsOnceTheGateHasStayedClearWithTheLaneEmpty() {
        blockedUntil = 1.6;            // four balls through, touching; the last one clears the beam at 1.6 s
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("0.5 s after the last ball cleared the gate, before the 3.0 s set time", 2.1, ended, 0.03);
        assertNotNull(notes.toString(), note("ended: nothing at the gate"));
        assertNotNull(notes.toString(), note("gate beam behind the gate"));
        assertEquals(0, count("reverse"));
    }

    @Test
    public void theFourthCountedShotStillEndsItFirst() {
        blockedUntil = 1.6;
        fourShotsAt = 1.95;
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("the gate clear 0.35 s by then: the count ends it", 1.95, ended, 0.03);
        assertNotNull(notes.toString(), note("ended at the last counted shot"));
    }

    @Test
    public void aCountedFourthShotWithABallStillAtTheGateFeedsOn() {
        // 19429, 1 Dec 2026: the counter reached 4 with the 4th ball still waiting at the gate.
        blockedUntil = 1.6;
        fourShotsAt = 1.2;
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("fed on until the gate had been clear gateClearEmptyS", 1.6 + BeamBreakSubsystem.gateClearEmptyS,
                ended, 0.03);
        assertNotNull(notes.toString(), note("counted its last shot with a ball at the gate"));
        assertNotNull(notes.toString(), note("ended at the last counted shot"));
    }

    @Test
    public void aCountedFourthShotJustAfterTheGateClearsWaitsForThatBallToReachTheWheels() {
        blockedUntil = 1.6;
        fourShotsAt = 1.7;             // 0.1 s after the gate cleared: the last ball is still on its way
        lane = FeedWatch.Lane.HOLDS;   // so only the held count ends it, not the empty lane
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals(1.6 + BeamBreakSubsystem.gateClearEmptyS, ended, 0.03);
        assertNotNull(notes.toString(), note("ended at the last counted shot"));
    }

    @Test
    public void aLateBallAtTheGateGetsItsTimeBeforeTheTimerEndsTheFeed() {
        // 19429, 1 Dec 22:28: 3 out, then a 4th ball reached the gate just before the set time.
        blockedUntil = 1.2;
        oneShotAt = 0.5;
        lane = FeedWatch.Lane.HOLDS;   // the late ball was seen at the entrance: no empty-lane end
        lateFrom = 2.8;
        lateUntil = 2.9;
        double ended = runToEnd(cards.launchAll(), 6);
        assertEquals("the 3.0 s timer waited until 0.6 s after the late ball reached the gate", 3.4, ended, 0.03);
        assertNotNull(notes.toString(), note("a ball reached the gate late"));
        assertNotNull(notes.toString(), note("for a late ball"));
    }

    @Test
    public void aStuckBallWithNothingFiredKeepsItsTimer() {
        blockedUntil = 1.0;            // clear, then blocked again, but no shot out: not a late ball
        lane = FeedWatch.Lane.HOLDS;
        lateFrom = 2.8;
        lateUntil = 99;
        double ended = runToEnd(cards.launchAll(), 6);
        assertEquals(3.0, ended, 0.03);
    }

    @Test
    public void nothingWaitingAndTheLaneEmptyEndsSoon() {
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals(0.5, ended, 0.03);
        assertNotNull(note("nothing at the gate"));
    }

    @Test
    public void aBallSittingInTheBeamIsNeverAJam() {
        blockedUntil = 99;             // a ball that never leaves: no unjam, the set time ends the card
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals(3.0, ended, 0.03);
        assertEquals("no HELD verdict behind the gate", 0, count("reverse"));
        assertNotNull(notes.toString(), note("ended at its 3.0 s timer"));
    }

    @Test
    public void aClearGateWithTheLaneHoldingIsTheLanesJamAndTheFeedGoesOn() {
        lane = FeedWatch.Lane.HOLDS;
        double ended = runToEnd(cards.launchAll(), 5);
        assertEquals("not empty: the set time ends it", 3.0, ended, 0.03);
        assertEquals("one jam, one handler: the feeder does not back out", 0, count("reverse"));
        assertNotNull(notes.toString(), note("left to the lane's jam clear"));
    }
}
