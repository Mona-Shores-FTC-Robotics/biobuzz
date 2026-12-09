package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem.AtSpeedTimer;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem.ShotDetector;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem.SpinUpForecast;
import org.junit.Test;

/**
 * The pure part of {@link LauncherSubsystem}: what a target and a Panels edit do to each wheel's
 * command, when "at speed" is allowed to say so, and when a silent encoder is called a fault.
 */
public class LauncherSubsystemTest {

    private static final double EPS = 1e-9;
    private static final long MS = 1_000_000L;

    @Test
    public void reverseOnlyWhileTheFeederReversesAndAfterPlay() {
        assertTrue(LauncherSubsystem.reverseFor(FeederSubsystem.State.REVERSE, true));
        assertFalse(LauncherSubsystem.reverseFor(FeederSubsystem.State.REVERSE, false));
        assertFalse(LauncherSubsystem.reverseFor(FeederSubsystem.State.FEED, true));
        assertFalse(LauncherSubsystem.reverseFor(FeederSubsystem.State.IDLE, true));
    }

    @Test
    public void reverseCommandIsBackwardsInEachWheelsOwnSense() {
        assertEquals(-300.0, LauncherSubsystem.reverseCommandFor(300.0, false), EPS);
        assertEquals(300.0, LauncherSubsystem.reverseCommandFor(300.0, true), EPS);
        assertEquals(0.0, LauncherSubsystem.reverseCommandFor(0.0, true), EPS);
        assertEquals(0.0, LauncherSubsystem.reverseCommandFor(-50.0, false), EPS);
        assertEquals(0.0, LauncherSubsystem.reverseCommandFor(Double.NaN, false), EPS);
    }

    @Test
    public void commandIsTheTargetNegatedForAReversedWheel() {
        assertEquals(1000.0, LauncherSubsystem.commandFor(1000.0, false), EPS);
        assertEquals(-1000.0, LauncherSubsystem.commandFor(1000.0, true), EPS);
    }

    @Test
    public void negativeOrNanTargetCommandsNothing() {
        assertEquals(0.0, LauncherSubsystem.commandFor(-300.0, false), EPS);
        assertEquals(0.0, LauncherSubsystem.commandFor(-300.0, true), EPS);
        assertEquals(0.0, LauncherSubsystem.commandFor(Double.NaN, false), EPS);
        assertEquals(0.0, LauncherSubsystem.nonNegative(Double.NaN), EPS);
    }

    @Test
    public void atSpeedWaitsForTheHoldTime() {
        AtSpeedTimer timer = new AtSpeedTimer();
        assertFalse(timer.update(true, 0, 150));
        assertFalse(timer.update(true, 100 * MS, 150));
        assertTrue(timer.update(true, 150 * MS, 150));
        assertTrue(timer.update(true, 900 * MS, 150));
    }

    @Test
    public void leavingToleranceRestartsTheHold() {
        AtSpeedTimer timer = new AtSpeedTimer();
        timer.update(true, 0, 150);
        assertTrue(timer.update(true, 200 * MS, 150));
        assertFalse(timer.update(false, 210 * MS, 150));
        assertFalse(timer.update(true, 220 * MS, 150));
        assertFalse(timer.update(true, 360 * MS, 150));
        assertTrue(timer.update(true, 370 * MS, 150));
    }

    @Test
    public void resetForgetsTheHold() {
        AtSpeedTimer timer = new AtSpeedTimer();
        timer.update(true, 0, 150);
        assertTrue(timer.update(true, 200 * MS, 150));
        timer.reset();
        assertFalse(timer.update(true, 210 * MS, 150));
    }

    @Test
    public void theHoldsRemainderCountsDownFromTheFirstLoopWithin() {
        AtSpeedTimer timer = new AtSpeedTimer();
        assertEquals("not within: the whole hold", 0.150, timer.remainingS(0, 150), EPS);
        timer.update(true, 0, 150);
        assertEquals(0.100, timer.remainingS(50 * MS, 150), EPS);
        assertEquals(0.0, timer.remainingS(400 * MS, 150), EPS);
    }

    // ----------------------------------------------------- the early gate's forecast

    @Test
    public void aForecastNeedsAWholeWindowBeforeItHasARate() {
        SpinUpForecast f = new SpinUpForecast();
        f.update(0, 0);
        f.update(200, 20 * MS);
        assertTrue(Double.isNaN(f.rate()));
        assertEquals(Double.POSITIVE_INFINITY, f.secondsToBand(1600, 200, 60), EPS);
        f.update(400, 60 * MS);
        assertEquals(400 / 0.060, f.rate(), 1e-6);
    }

    /**
     * Belding, 19429 at 13:20, the preloads' spin-up from rest: 280 at 0.06 s, 1000 at 0.15 s, in
     * the band by about 0.26 s. The forecast at 0.15 s says the band is about 0.08 s off.
     */
    @Test
    public void aWheelClimbingFromRestIsForecastIntoTheBand() {
        SpinUpForecast f = new SpinUpForecast();
        f.update(280, 60 * MS);
        f.update(1000, 150 * MS);
        double rate = (1000 - 280) / 0.090;
        assertEquals(rate, f.rate(), 1e-6);
        assertEquals((1540 - 1000) / rate, f.secondsToBand(1600, 1000, 60), 1e-9);
        assertEquals("inside the band", 0.0, f.secondsToBand(1600, 1570, 60), EPS);
    }

    /** A wheel coming down onto a lower target (the next spot's speed) is closing too. */
    @Test
    public void aWheelSlowingOntoALowerTargetIsForecastToo() {
        SpinUpForecast f = new SpinUpForecast();
        f.update(1600, 0);
        f.update(1570, 100 * MS);
        assertEquals((1570 - 1535) / 300.0, f.secondsToBand(1475, 1570, 60), 1e-9);
    }

    /**
     * Belding, 20245 at 14:39: the left wheel overshot to 1720 on a 1594 target and crept down, so
     * the gate waited a second. A wheel past its band and not coming back fast is never due.
     */
    @Test
    public void anOvershootThatIsNotClosingIsNeverDue() {
        SpinUpForecast f = new SpinUpForecast();
        f.update(1720, 0);
        f.update(1720, 100 * MS);
        assertEquals(Double.POSITIVE_INFINITY, f.secondsToBand(1594, 1720, 60), EPS);
        f.update(1500, 200 * MS);   // and a wheel moving away from its band is not due either
        assertEquals(Double.POSITIVE_INFINITY, f.secondsToBand(1594, 1500, 60), EPS);
    }

    @Test
    public void resetForgetsTheRate() {
        SpinUpForecast f = new SpinUpForecast();
        f.update(0, 0);
        f.update(1000, 100 * MS);
        f.reset();
        assertTrue(Double.isNaN(f.rate()));
    }

    @Test
    public void aZeroHoldIsAtSpeedAtOnce() {
        AtSpeedTimer timer = new AtSpeedTimer();
        assertTrue(timer.update(true, 5 * MS, 0));
    }

    @Test
    public void encoderSilentNeedsACommandTimeAndNoMotion() {
        // Commanded long enough and reading nothing: a fault.
        assertTrue(LauncherSubsystem.encoderSilent(1000.0, 0.0, 600.0, 500.0, 20.0));
        assertTrue(LauncherSubsystem.encoderSilent(1000.0, 5.0, 500.0, 500.0, 20.0));
        // Too soon to tell.
        assertFalse(LauncherSubsystem.encoderSilent(1000.0, 0.0, 100.0, 500.0, 20.0));
        // Moving at all clears it.
        assertFalse(LauncherSubsystem.encoderSilent(1000.0, 20.0, 600.0, 500.0, 20.0));
        assertFalse(LauncherSubsystem.encoderSilent(1000.0, -40.0, 600.0, 500.0, 20.0));
        // Not commanded: nothing to fault.
        assertFalse(LauncherSubsystem.encoderSilent(0.0, 0.0, 600.0, 500.0, 20.0));
        assertFalse(LauncherSubsystem.encoderSilent(Double.NaN, 0.0, 600.0, 500.0, 20.0));
    }

    @Test
    public void aWheelsTargetIsTheCommonTargetPlusItsTrim() {
        assertEquals(1000.0, LauncherSubsystem.wheelTarget(1000.0, 0.0), EPS);
        assertEquals(1200.0, LauncherSubsystem.wheelTarget(1000.0, 200.0), EPS);
        assertEquals(800.0, LauncherSubsystem.wheelTarget(1000.0, -200.0), EPS);
    }

    @Test
    public void aTrimCannotTakeAWheelBelowZeroOrPoisonIt() {
        assertEquals(0.0, LauncherSubsystem.wheelTarget(1000.0, -5000.0), EPS);
        assertEquals(1000.0, LauncherSubsystem.wheelTarget(1000.0, Double.NaN), EPS);
        assertEquals(200.0, LauncherSubsystem.wheelTarget(Double.NaN, 200.0), EPS);
    }

    @Test
    public void rpmReusesTheIntakesRule() {
        assertEquals(60.0, IntakeSubsystem.rpm(28.0, 28.0), EPS);
        assertEquals(Double.NaN, IntakeSubsystem.rpm(28.0, Double.NaN), EPS);
    }

    // ---------------------------------------------------------------- shots from the speed dip

    private static final double TARGET = 1500.0;
    private static final double DIP = 150.0;

    /** The detector's clock, ms: each loop below is one ~40 ms loop, as logged. */
    private long nowMs;

    /** One loop of the detector at the two wheels' speeds, tolerance 60. */
    private boolean pair(ShotDetector d, double target, double left, double right, boolean gateOpen,
                         double dip) {
        nowMs += 40;
        boolean within = Math.abs(left - target) <= 60.0 && Math.abs(right - target) <= 60.0;
        return d.update(target, left, target, right, within, gateOpen, target, dip, nowMs);
    }

    /** One loop of the detector at a measured speed, both wheels the same, tolerance 60. */
    private boolean at(ShotDetector d, double measured) {
        return pair(d, TARGET, measured, measured, true, DIP);
    }

    /**
     * A detector whose wheels have held {@code target} for 200 ms, as they have before a feed: the
     * level is seeded only once they have held it for {@code ShotDetector.SEED_HOLD_MS}.
     */
    private ShotDetector settled(double target) {
        ShotDetector d = new ShotDetector();
        settle(d, target);
        return d;
    }

    /** Five loops (200 ms) at {@code target}, gate shut. */
    private void settle(ShotDetector d, double target) {
        for (int i = 0; i < 5; i++) pair(d, target, target, target, false, DIP);
    }

    @Test
    public void aDipFromAtSpeedThatRecoversIsOneShot() {
        ShotDetector d = settled(TARGET);
        at(d, 1500); at(d, 1490);                 // at speed: armed
        assertFalse(at(d, 1300));                 // the piece hits: dip starts
        assertFalse(at(d, 1150));                 // bottom
        assertFalse(at(d, 1400));                 // recovering, not yet within
        assertTrue(d.inDip());
        assertTrue(at(d, 1460));                  // back within tolerance: counted now
        assertEquals(1, d.shots());
        assertEquals(350.0, d.lastDipTicksPerSecond(), EPS);
        assertEquals(TARGET, d.lastTargetTicksPerSecond(), EPS);
        assertTrue(d.justCounted());
        assertFalse(at(d, 1500));
        assertFalse(d.justCounted());
        assertEquals(1, d.shots());
    }

    @Test
    public void aTargetLoweredThroughADipKeepsTheDipAndSeesTheNextOne() {
        // The NECTAR boost dropped as the lane's last NECTAR leaves (retargetThroughDip): 1500 down to 1420.
        ShotDetector d = settled(TARGET);
        at(d, 1500);
        assertFalse(at(d, 1340));                                   // the NECTAR hits
        assertFalse(at(d, 1290));
        assertTrue(d.inDip());
        d.keepLevelThroughNextRetarget();
        assertFalse(pair(d, 1420, 1300, 1300, true, DIP));          // the target drops mid-dip
        assertTrue("still the same dip", d.inDip());
        assertFalse(pair(d, 1420, 1360, 1360, true, DIP));
        assertTrue("back at the lower target: the NECTAR is counted", pair(d, 1420, 1410, 1410, true, DIP));
        assertEquals(1, d.shots());
        for (int i = 0; i < 5; i++) pair(d, 1420, 1420, 1420, true, DIP);
        assertFalse(pair(d, 1420, 1260, 1260, true, DIP));          // the POLLEN behind it
        assertFalse(pair(d, 1420, 1250, 1250, true, DIP));
        assertTrue(pair(d, 1420, 1410, 1410, true, DIP));
        assertEquals(2, d.shots());
    }

    @Test
    public void aTargetLoweredPlainlyThroughADipLosesIt() {
        // Why retargetThroughDip exists: a big retarget starts the detector afresh.
        ShotDetector d = settled(TARGET);
        at(d, 1500);
        at(d, 1340);
        at(d, 1290);
        assertFalse(pair(d, 1420, 1300, 1300, true, DIP));
        assertFalse(d.inDip());
        assertFalse(pair(d, 1420, 1410, 1410, true, DIP));
        assertEquals(0, d.shots());
    }

    @Test
    public void keepingTheLevelIsForOneUpdateOnly() {
        ShotDetector d = settled(TARGET);
        d.keepLevelThroughNextRetarget();
        at(d, 1500);                                                // no retarget this update: the ask is spent
        at(d, 1340);
        assertTrue(d.inDip());
        pair(d, 1420, 1300, 1300, true, DIP);
        assertFalse("a later big retarget starts afresh, as ever", d.inDip());
    }

    @Test
    public void spinUpIsNotAShot() {
        ShotDetector d = new ShotDetector();
        for (double v : new double[] {0, 300, 800, 1200, 1400}) assertFalse(at(d, v));
        assertFalse(at(d, 1480));
        assertEquals(0, d.shots());
        assertFalse(d.inDip());
    }

    @Test
    public void aWobbleInsideTheThresholdIsNotAShot() {
        ShotDetector d = new ShotDetector();
        at(d, 1500);
        assertFalse(at(d, 1400));                 // 100 below: out of tolerance, under the dip threshold
        assertFalse(at(d, 1470));
        assertEquals(0, d.shots());
    }

    @Test
    public void twoDipsAreTwoShotsAndBothWheelsMustDip() {
        ShotDetector d = settled(TARGET);
        at(d, 1500);
        at(d, 1200); assertTrue(at(d, 1500));
        // Right wheel alone drops: not a dip.
        assertFalse(pair(d, TARGET, 1500, 1250, true, DIP));
        assertFalse(d.inDip());
        assertFalse(pair(d, TARGET, 1500, 1480, true, DIP));
        assertEquals(1, d.shots());
        at(d, 1500); at(d, 1500);                 // at speed until the next ball, as a feed is
        // Both past the threshold, unevenly: a dip, recorded at the slower wheel's depth.
        assertFalse(pair(d, TARGET, 1300, 1250, true, DIP));
        assertTrue(pair(d, TARGET, 1480, 1490, true, DIP));
        assertEquals(2, d.shots());
        assertEquals(250.0, d.lastDipTicksPerSecond(), EPS);
    }

    @Test
    public void aDipThatNeverRecoversIsNotCountedAndResetDropsIt() {
        ShotDetector d = settled(TARGET);
        at(d, 1500);
        at(d, 1000); at(d, 900);
        assertTrue(d.inDip());
        d.reset();                                // spin-down, or a target change
        assertFalse(d.inDip());
        assertEquals(0, d.shots());
        // Not armed after a reset: a return to speed is not a shot, and once settled the next dip is.
        assertFalse(at(d, 1500));
        settle(d, TARGET);
        at(d, 1200); assertTrue(at(d, 1500));
        assertEquals(1, d.shots());
    }

    // The dip shapes of the match log of 4 Nov 2026 (20245, 00:02 Basic Drive), target 1595,
    // threshold 60 (below each wheel's level) and tolerance 60 as on the robot, one sample per
    // ~40 ms loop as logged.
    private static final double LOG_TARGET = 1595.0;
    private static final double LOG_DIP = 60.0;

    /** One loop at the log's settings: the two wheels' speeds and whether the gate is open. */
    private boolean logged(ShotDetector d, double left, double right, boolean gateOpen) {
        return pair(d, LOG_TARGET, left, right, gateOpen, LOG_DIP);
    }

    /** Drives a shape through the detector, both wheels the same speed; returns the shots counted. */
    private int sameOnBoth(ShotDetector d, boolean gateOpen, double... speeds) {
        int before = d.shots();
        for (double v : speeds) logged(d, v, v, gateOpen);
        return d.shots() - before;
    }

    @Test
    public void theIntakesSlowSagWithTheGateShutIsNotAShot() {
        // 62.95 s, 1660.15 s, 1695.55 s: a NECTAR stalls the intake, gate shut, feeder unloaded, and
        // both wheels sag 80–100 together over about 0.3 s and come back.
        ShotDetector d = new ShotDetector();
        assertEquals(0, sameOnBoth(d, false, 1600, 1595, 1580, 1560, 1540, 1520, 1500, 1495, 1510, 1540, 1570, 1590));
        assertFalse(d.inDip());
        // The 1509 s shape: the gate shut 0.2 s before, the same slow sag.
        assertEquals(0, sameOnBoth(d, false, 1600, 1580, 1560, 1540, 1520, 1540, 1560, 1580, 1600));
        assertEquals(0, d.shots());
    }

    @Test
    public void oneWheelDippingWithTheGateShutIsNotAShot() {
        // 207.38 s and 207.91 s: the left wheel alone fell about 200, the right unchanged, gate shut.
        ShotDetector d = new ShotDetector();
        logged(d, 1595, 1595, false);
        for (double left : new double[] {1520, 1430, 1395, 1440, 1520, 1570, 1600}) logged(d, left, 1595, false);
        logged(d, 1595, 1595, false);
        for (double left : new double[] {1500, 1375, 1420, 1500, 1580}) logged(d, left, 1595, false);
        assertEquals(0, d.shots());
        assertFalse(d.inDip());
    }

    @Test
    public void aFedShotsSharpDipIsStillOneShot() {
        // A real shot: gate open, both wheels fall 150–200 within a loop or two and recover.
        ShotDetector d = settled(LOG_TARGET);
        assertEquals(1, sameOnBoth(d, true, 1600, 1595, 1440, 1400, 1470, 1530, 1580, 1600));
        assertEquals(195.0, d.lastDipTicksPerSecond(), EPS);
        sameOnBoth(d, true, 1595, 1600, 1595, 1590);   // at speed between the shots
        // The most uneven real shot in the log (1677.13 s): left 160, right 240 down. Still one.
        logged(d, 1435, 1355, true);
        logged(d, 1500, 1460, true);
        logged(d, 1590, 1600, true);
        assertEquals(2, d.shots());
        assertEquals(240.0, d.lastDipTicksPerSecond(), EPS);
    }

    /** Drives (left, right) pairs through the detector with the gate open; returns the shots counted. */
    private int fed(ShotDetector d, double... leftRight) {
        int before = d.shots();
        for (int i = 0; i < leftRight.length; i += 2) logged(d, leftRight[i], leftRight[i + 1], true);
        return d.shots() - before;
    }

    @Test
    public void theWheelsWobblingWhileABallPressesOnThemIsNotAShot() {
        // 134.31–135.48 s, gate open, feeder current climbing 2.3 → 6.7 A: the left sags while the
        // right holds, then the right while the left holds. Three shots were counted here.
        ShotDetector d = new ShotDetector();
        assertEquals(0, fed(d, 1620, 1580, 1600, 1600, 1580, 1620, 1560, 1620,
                1520, 1620, 1540, 1620, 1540, 1600, 1560, 1600,
                1580, 1560, 1600, 1540, 1600, 1520, 1600, 1540,
                1580, 1500, 1580, 1480, 1560, 1500, 1560, 1520, 1560, 1540,
                1600, 1560, 1620, 1600, 1620, 1620, 1580, 1640, 1600, 1660, 1580, 1640));
        assertFalse(d.inDip());
        // 135.52 s: the ball is taken, both wheels 280 down at once. One shot.
        assertEquals(1, fed(d, 1320, 1400, 1300, 1320, 1380, 1360, 1460, 1420, 1540, 1480, 1620, 1560));
        assertEquals(295.0, d.lastDipTicksPerSecond(), EPS);
    }

    @Test
    public void theShallowSagBeforeAFedShotIsNotAShot() {
        // 1701.15 s and 1701.22 s (target 1620 there; here 25 lower): feeder loaded at 6 A, the wheels
        // hover 60 and 80 under target and two shots were counted. Then the real one at 1701.64 s.
        // The level is the hover's (the first rule seeded it on the hover's first loop; now the wheels
        // hold it for ShotDetector.SEED_ANYWAY_MS, since the hover is past the seed band).
        ShotDetector d = new ShotDetector();
        for (int i = 0; i < 14; i++) pair(d, LOG_TARGET, 1575, 1555, false, LOG_DIP);
        assertEquals(0, fed(d, 1575, 1555, 1555, 1555, 1535, 1515, 1555, 1535,
                1555, 1535, 1555, 1515, 1575, 1535, 1595, 1575, 1595, 1595));
        assertEquals(1, fed(d, 1555, 1555, 1395, 1395, 1435, 1415, 1475, 1475, 1515, 1495, 1575, 1555));
    }

    @Test
    public void aDipThatStartsWithTheGateOpenCountsEvenIfItShutsBeforeRecovery() {
        ShotDetector d = settled(LOG_TARGET);
        logged(d, 1595, 1595, true);
        logged(d, 1420, 1410, true);              // the piece hits with the gate open
        logged(d, 1450, 1450, false);             // the driver lets go: the gate shuts mid-dip
        assertTrue(logged(d, 1580, 1590, false)); // recovered: still the fed piece's shot
        assertEquals(1, d.shots());
    }

    @Test
    public void aGateShutDipDoesNotSpoilTheNextFedShot() {
        ShotDetector d = settled(LOG_TARGET);
        logged(d, 1595, 1595, false);
        sameOnBoth(d, false, 1540, 1500, 1510, 1590);   // the intake's sag: ignored
        assertEquals(1, sameOnBoth(d, true, 1600, 1420, 1470, 1590));
    }

    @Test
    public void wheelsSettledApartStillCountTheirDip() {
        // R-Solo 11-04 10:43PM, 4 Nov 2026 23:41, the first volley's third shot (22.58–22.96 s),
        // target 1580: the left sits about 20 over, the right about 20 under. The left only fell to
        // 1520, 60 below target, so measured from target this shot was missed; the video shows it.
        ShotDetector d = new ShotDetector();
        int before = d.shots();
        for (double[] lr : new double[][] {
                {1600, 1560}, {1600, 1560}, {1600, 1540}, {1580, 1540}, {1580, 1560}, {1580, 1540},
                {1600, 1540}, {1600, 1560}, {1600, 1560}, {1600, 1560}, {1600, 1560}, {1600, 1560},
                {1580, 1560}, {1580, 1540}, {1580, 1540}, {1580, 1540}, {1560, 1520}, {1540, 1480},
                {1520, 1480}, {1540, 1500}, {1560, 1520}, {1600, 1540}, {1620, 1540}}) {
            pair(d, 1580, lr[0], lr[1], true, LOG_DIP);
        }
        assertEquals(1, d.shots() - before);
    }

    @Test
    public void aWheelTouchingToleranceMidDipIsStillOneShot() {
        // 4 Nov 21:05, 5.19–5.27 s: one dip, broken by a single loop back inside tolerance.
        ShotDetector d = new ShotDetector();
        for (int i = 0; i < 8; i++) pair(d, 1607, 1630, 1600, true, LOG_DIP);
        assertEquals(1, fedAt(d, 1607, 1560, 1540, 1580, 1560, 1540, 1520, 1560, 1540, 1600, 1580, 1620, 1600));
        // The next ball, 0.35 s later, is a shot of its own.
        for (int i = 0; i < 6; i++) pair(d, 1607, 1630, 1600, true, LOG_DIP);
        assertEquals(1, fedAt(d, 1607, 1540, 1500, 1560, 1540, 1620, 1600));
    }

    /** Drives (left, right) pairs at {@code target} with the gate open; returns the shots counted. */
    private int fedAt(ShotDetector d, double target, double... leftRight) {
        int before = d.shots();
        for (int i = 0; i < leftRight.length; i += 2) pair(d, target, leftRight[i], leftRight[i + 1], true, LOG_DIP);
        return d.shots() - before;
    }

    @Test
    public void theLevelWaitsForTheWheelsToHoldTheTarget() {
        // Within tolerance but still falling onto the target: no level yet, so no dip can start.
        ShotDetector d = new ShotDetector();
        for (double v : new double[] {1550, 1530, 1510}) pair(d, TARGET, v, v, true, DIP);
        assertFalse(pair(d, TARGET, 1340, 1340, true, DIP));
        assertFalse(d.inDip());
        // Held near the target for the seed hold: the next dip is a shot.
        settle(d, TARGET);
        at(d, 1200);
        assertTrue(at(d, 1500));
        assertEquals(1, d.shots());
    }

    @Test
    public void wheelsSettledOffTargetStillSeedTheLevelInTime() {
        // Both wheels 30 under target, past the seed band, but held within tolerance: after
        // ShotDetector.SEED_ANYWAY_MS the level is seeded where they are and a dip counts.
        ShotDetector d = new ShotDetector();
        for (int i = 0; i < 14; i++) pair(d, TARGET, 1470, 1470, true, DIP);
        at(d, 1250);
        assertTrue(at(d, 1470));
        assertEquals(1, d.shots());
    }

    @Test
    public void deficitIsTheSlowerWheelsShortfall() {
        assertEquals(300.0, LauncherSubsystem.deficit(1500, 1400, 1500, 1200), EPS);
        assertEquals(-20.0, LauncherSubsystem.deficit(1500, 1520, 1500, 1530), EPS);
        assertEquals(250.0, LauncherSubsystem.deficit(1500, 1250, 1600, 1600), EPS);
    }
}
