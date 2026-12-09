package org.firstinspires.ftc.teamcode.autokit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs cards through Ivy's real {@link Scheduler}, one simulated 20 ms loop at a time, against a
 * fake drivetrain that moves a fixed fraction of the current path each loop.
 */
public class AutoKitTest {

    private static final double LOOP_S = 0.02;

    private final List<String> log = new ArrayList<>();
    private final List<String> trace = new ArrayList<>();
    private FakeDrive drive;
    private double now;
    private boolean tipped;
    private boolean blind;
    private boolean full;
    private AutoKit kit;

    @Before
    public void setUp() {
        Scheduler.reset();
        drive = new FakeDrive();
        now = 0;
        AutoRegistry registry = new AutoRegistry()
                .command("ShootAll", 1.0, () -> record("ShootAll"))
                .command("SpinUp", 1.0, () -> record("SpinUp"))
                .command("IntakeOn", 1.0, () -> record("IntakeOn"))
                .command("IntakeOff", 1.0, () -> record("IntakeOff"))
                .trigger("HiveTipped", () -> tipped)
                .trigger("CameraBlind", () -> blind)
                .trigger("IntakeFull", () -> full);
        kit = new AutoKit(drive, registry, () -> now).trace(trace::add).picks(PARK_FIRST);
    }

    private Command record(String name) {
        return Commands.instant(() -> log.add(name));
    }

    /** Runs loops until the command ends or {@code maxSeconds} of simulated time have passed. */
    private void run(Command command, double maxSeconds) {
        command.schedule();
        double end = now + maxSeconds;
        while (now < end) {
            Scheduler.execute();
            drive.tick();
            if (!command.isScheduled()) return;
            now += LOOP_S;
        }
        fail("Still running after " + maxSeconds + " s. Trace: " + trace);
    }

    private static Path line(double x0, double x1) {
        return Paths.line(new Pose(x0, 0, 0), new Pose(x1, 0, 0)).tangent();
    }

    // -------------------------------------------------------------- paths

    /** What the match log hangs off: every path once, and each start and end as it happens. */
    @Test
    public void pathsAreListedOnceEachAndTheWatcherSeesEveryStartAndEnd() {
        Path a = line(0, 10), b = line(10, 20), park = line(20, 30);
        List<String> seen = new ArrayList<>();
        kit.watchPaths(new AutoKit.PathWatcher() {
            @Override public void pathStarted(Path path) { seen.add("start " + name(path)); }
            @Override public void pathEnded(Path path) { seen.add("end " + name(path)); }

            private String name(Path path) {
                return path == a ? "a" : path == b ? "b" : path == park ? "park" : "?";
            }
        });
        Command auto = kit.guarded("Auto", park, 1.0, kit.path("A", a), kit.path("B", b), kit.path("park", park));
        // The cards are built (left to right) before guarded() itself sees the park path again.
        assertEquals("every path once, in the order the cards were built",
                java.util.Arrays.asList(a, b, park), kit.paths());
        assertTrue(seen.isEmpty());
        run(auto, 10);
        assertEquals(java.util.Arrays.asList("start a", "end a", "start b", "end b", "start park", "end park"), seen);
    }

    /** A turn in place (19429's L-NoCross, 4 Dec 2026) is a path under an inch long: its card waits for the turn. */
    @Test
    public void aPathUnderAnInchOnlyTurnsAndIsDoneOnlyOnItsHeading() {
        assertFalse("a drive", AutoKit.turnOnly(line(0, 10)));
        assertTrue("half an inch: a turn in place", AutoKit.turnOnly(line(0, 0.5)));
        assertTrue("4 degrees off: turned", AutoKit.headingWithin(Math.toRadians(94), Math.toRadians(90), 5));
        assertFalse("126 degrees off: not turned", AutoKit.headingWithin(Math.toRadians(-36), Math.toRadians(90), 5));
        assertTrue("across the wrap", AutoKit.headingWithin(Math.toRadians(358), Math.toRadians(2), 5));
    }

    /**
     * A volley drawn right before a NECTAR call, no card between, hears so as it starts, so it can call the NECTAR
     * itself partway through its feed; one with a drive between, or none after it, does not (mentor, 7 Dec 2026).
     */
    @Test
    public void aVolleyDrawnRightBeforeANectarCallIsToldSo() {
        List<Boolean> heard = new ArrayList<>();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .volley("Volley", 0.1, 0.1, () -> record("Volley"))
                .nectarCall("Call", 0.1, () -> record("Call"))
                .onVolleyCallsNectar(heard::add), () -> now).trace(trace::add);
        Path a = line(0, 10);
        run(kit.sequence(
                kit.command("Volley"), kit.command("Call"),
                kit.command("Volley"), kit.path("A", a), kit.command("Call"),
                kit.command("Volley")), 10);
        assertEquals(java.util.Arrays.asList(true, false, false), heard);
        assertEquals("[Volley, Call, Volley, Call, Volley]", log.toString());
    }

    // ------------------------------------------------------------ first of

    /** A command that runs for {@code seconds} of simulated time, logging how it ended. */
    private Command lasting(String name, double seconds) {
        final double[] startedAt = new double[1];
        return new com.pedropathing.ivy.CommandBuilder()
                .setStart(() -> {
                    startedAt[0] = now;
                    log.add(name + " start");
                })
                .setDone(() -> now - startedAt[0] >= seconds)
                .setEnd(end -> log.add(name + " " + end));
    }

    @Test
    public void aWaitWhileACommandRunsStopsTheCommandWhenTheTriggerFires() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 3.0, () -> lasting("LaunchAll", 3.0))
                .command("ShootAll", 0.1, () -> record("ShootAll"))
                .trigger("HiveTipped", () -> now >= 1.0), () -> now).trace(trace::add);
        run(kit.sequence(
                kit.firstOf("Launch and watch", kit.command("LaunchAll"),
                        kit.when("HiveTipped").then(kit.command("ShootAll")),
                        kit.afterMs(4000))), 5);
        assertTrue(log.toString(), log.contains("LaunchAll start"));
        assertTrue(log.toString(), log.contains("LaunchAll INTERRUPTED"));
        assertFalse(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertTrue(log.toString(), log.indexOf("LaunchAll INTERRUPTED") < log.indexOf("ShootAll"));
        assertTrue(trace.toString(), trace.stream().anyMatch(line -> line.contains("HiveTipped after 1.0")));
    }

    /** Mentor, 1 Nov 2026: a step's "at most" guards the wait for spin-up; it never cuts a feed. */
    @Test
    public void anAtMostRowWaitsWhileTimeLimitsAreHeld() {
        // Feeding from the start until the 3 s launch ends.
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .holdTimeLimitsWhile(() -> now < 3.0)
                .command("LaunchAll", 3.0, () -> lasting("LaunchAll", 3.0)), () -> now).trace(trace::add);
        run(kit.firstOf("Fire", kit.command("LaunchAll"), kit.afterMs(1000)), 5);
        assertTrue("the feed ran to its end: " + log, log.contains("LaunchAll NATURALLY"));
        assertFalse(log.toString(), log.contains("LaunchAll INTERRUPTED"));
        assertTrue(trace.toString(), trace.stream().anyMatch(line -> line.contains("1000 ms passed after 3.")));
    }

    @Test
    public void aCommandTimeoutWaitsWhileTimeLimitsAreHeld() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .holdTimeLimitsWhile(() -> now < 3.0)
                .command("LaunchAll", 3.0, () -> lasting("LaunchAll", 3.0)), () -> now).trace(trace::add);
        run(kit.command("LaunchAll", 1.0), 5);
        assertTrue("not cut at 1 s while feeding: " + log, log.contains("LaunchAll NATURALLY"));
    }

    @Test
    public void withNothingHeldAnAtMostRowStillCutsTheCommand() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .holdTimeLimitsWhile(() -> false)
                .command("LaunchAll", 3.0, () -> lasting("LaunchAll", 3.0)), () -> now).trace(trace::add);
        run(kit.firstOf("Fire", kit.command("LaunchAll"), kit.afterMs(1000)), 5);
        assertTrue("cut at the limit: " + log, log.contains("LaunchAll INTERRUPTED"));
    }

    @Test
    public void aWaitGoesOnAfterItsCommandFinishes() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 1.0))
                .trigger("HiveTipped", () -> now >= 2.0), () -> now).trace(trace::add);
        run(kit.firstOf("Launch and watch", kit.command("LaunchAll"),
                kit.when("HiveTipped"),
                kit.afterMs(4000)), 5);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertTrue(trace.toString(), trace.stream().anyMatch(line -> line.contains("HiveTipped after 2.0")));
    }

    @Test
    public void aSinceTriggerIsWatchedFromWhenTheWaitStarts() {
        // Something happens at 0.2 s (before either wait) and again at 1.5 s.
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("ShootAll", 0.1, () -> record("ShootAll"))
                .triggerSince("Tip", () -> {
                    int before = happenings();
                    return () -> happenings() > before;
                }), () -> now).trace(trace::add);
        now = 0.5;
        run(kit.firstOf("First wait", kit.when("Tip").then(kit.command("ShootAll")), kit.afterMs(500)), 2);
        assertFalse("what happened before the wait must not count: " + log, log.contains("ShootAll"));
        run(kit.firstOf("Second wait", kit.when("Tip").then(kit.command("ShootAll")), kit.afterMs(2000)), 3);
        assertTrue("what happened during the wait counts: " + log, log.contains("ShootAll"));
        assertTrue(trace.toString(), trace.stream().anyMatch(line -> line.startsWith("Second wait: Tip")));
    }

    private int happenings() {
        return (now >= 0.2 ? 1 : 0) + (now >= 1.5 ? 1 : 0);
    }

    @Test
    public void decisionTakesTheConditionRowWhenItComesTrueFirst() {
        Command auto = kit.firstOf("Did the HIVE tip?",
                kit.when("HiveTipped").then(kit.command("ShootAll")),
                kit.afterMs(1500).then(kit.command("SpinUp")));
        tipped = true;
        run(auto, 5);
        assertEquals("[ShootAll]", log.toString());
        assertTrue(trace.toString(), trace.contains("Did the HIVE tip?: HiveTipped after 0.00 s"));
    }

    @Test
    public void decisionTakesTheTimeRowWhenNothingHappens() {
        Command auto = kit.firstOf("Did the HIVE tip?",
                kit.when("HiveTipped").then(kit.command("ShootAll")),
                kit.afterMs(1500).then(kit.command("SpinUp")));
        run(auto, 5);
        assertEquals("[SpinUp]", log.toString());
        assertTrue(now >= 1.5 && now < 1.6);
    }

    /** "Give up at 8.5 s": however late the wait starts, it ends at that time on the match clock. */
    @Test
    public void aMatchClockLimitEndsAtThatTimeWhenTheWaitStarted() {
        now = 6.0;
        run(kit.firstOf("Wait for TIP", kit.when("HiveTipped"),
                kit.atMatchSeconds(8.5).then(kit.command("SpinUp"))), 5);
        assertEquals("[SpinUp]", log.toString());
        assertTrue("ended at " + now, now >= 8.5 && now < 8.6);
        assertTrue(trace.toString(), trace.stream().anyMatch(line -> line.startsWith("Wait for TIP: 8.5 s on the match clock after 2.5")));
    }

    /** Arriving after the limit: the wait ends at once, and the time row's cards run. */
    @Test
    public void aMatchClockLimitAlreadyPastEndsTheWaitAtOnce() {
        now = 9.0;
        run(kit.firstOf("Wait for TIP", kit.when("HiveTipped"),
                kit.atMatchSeconds(8.5).then(kit.command("SpinUp"))), 1);
        assertEquals("[SpinUp]", log.toString());
        assertTrue(now < 9.1);
    }

    @Test
    public void theTriggerStillEndsAMatchClockWaitEarly() {
        tipped = true;
        run(kit.firstOf("Wait for TIP", kit.when("HiveTipped").then(kit.command("ShootAll")),
                kit.atMatchSeconds(20)), 1);
        assertEquals("[ShootAll]", log.toString());
    }

    // -------------------------------------------------- a route choice, and shots by camera or timer

    private void pick(String option, int index) {
        kit.picks(new AutoKit.Picks() {
            @Override public int choice(String name) { return name.equals(option) ? index : -1; }
            @Override public double seconds(String name) { return Double.NaN; }
        });
    }

    /** One leg per choice, written one after the other: only the picked leg's cards exist. */
    private Command twoLegs(Path a, Path b, Path park) {
        return kit.guarded("Auto", park, 1.0,
                kit.command("SpinUp"),
                kit.route("Pickup", 0, () -> kit.path("leg A", a)),
                kit.route("Pickup", 0, () -> kit.command("IntakeOn")),
                kit.route("Pickup", 1, () -> kit.path("leg B", b)),
                kit.route("Pickup", 1, () -> kit.command("IntakeOff")),
                kit.command("ShootAll"),
                kit.path("park", park));
    }

    @Test
    public void withNoPickTheFirstLegIsDriven() {
        Path a = line(0, 10), b = line(0, 20), park = line(20, 30);
        run(twoLegs(a, b, park), 10);
        assertEquals("[SpinUp, IntakeOn, ShootAll]", log.toString());
        assertEquals("the leg not driven adds no path to the plan", java.util.Arrays.asList(a, park), kit.paths());
        assertTrue(trace.toString(), trace.contains("path leg A"));
        assertFalse(trace.toString(), trace.contains("path leg B"));
    }

    @Test
    public void thePickedLegIsDrivenAndTheOtherIsNotBuilt() {
        pick("Pickup", 1);
        Path a = line(0, 10), b = line(0, 20), park = line(20, 30);
        run(twoLegs(a, b, park), 10);
        assertEquals("[SpinUp, IntakeOff, ShootAll]", log.toString());
        assertEquals(java.util.Arrays.asList(b, park), kit.paths());
    }

    /** A NECTAR route ({@link AutoOption#NECTAR}, R-Solo's third volley): its OFF leg first, its ON leg second. */
    private Command nectarLegs(Path off, Path on, Path park) {
        return kit.guarded("Auto", park, 1.0,
                kit.route(AutoOption.NECTAR, 0, () -> kit.path("face the HIVE", off)),
                kit.route(AutoOption.NECTAR, 0, () -> kit.command("IntakeOn")),
                kit.route(AutoOption.NECTAR, 1, () -> kit.path("intake to the LOADING ZONE", on)),
                kit.route(AutoOption.NECTAR, 1, () -> kit.command("IntakeOff")),
                kit.command("ShootAll"),
                kit.path("park", park));
    }

    /** A NECTAR route always drives its ON leg: both robots always do NECTAR (mentor, 7 Dec 2026). */
    @Test
    public void aNectarRouteAlwaysDrivesItsOnLeg() {
        Path off = line(0, 10), on = line(0, 20), park = line(20, 30);
        run(nectarLegs(off, on, park), 10);
        assertEquals("[IntakeOff, ShootAll]", log.toString());
        assertEquals(java.util.Arrays.asList(on, park), kit.paths());
    }

    /** A pick of NECTAR, which no menu offers any more, changes nothing. */
    @Test
    public void aNectarPickIsIgnored() {
        pick(AutoOption.NECTAR, 0);
        Path off = line(0, 10), on = line(0, 20), park = line(20, 30);
        run(nectarLegs(off, on, park), 10);
        assertEquals("[IntakeOff, ShootAll]", log.toString());
    }

    /** A card off the route is dropped from a row's cards and a plain sequence too, not run as an empty step. */
    @Test
    public void aCardOffTheRouteIsDroppedFromEveryList() {
        tipped = true;
        run(kit.sequence(
                kit.route("Pickup", 1, () -> kit.command("IntakeOff")),
                kit.firstOf("Tipped?", kit.when("HiveTipped").then(
                        kit.route("Pickup", 1, () -> kit.command("IntakeOff")),
                        kit.route("Pickup", 0, () -> kit.command("ShootAll"))),
                        kit.afterMs(500))), 2);
        assertEquals("[ShootAll]", log.toString());
    }

    /** By the camera a stop is "the CELL is up by this time?": yes when seen, no at the time. */
    @Test
    public void byTheCameraAShotWaitsForTheTriggerAndGivesUpAtItsTime() {
        assertFalse(kit.shotsOnTimer());
        run(kit.firstOf("LEFT up by 1 s",
                kit.shotLimit(1.0).then(kit.command("IntakeOff")),
                kit.shotWhen("HiveTipped", 1.0).then(kit.command("ShootAll"))), 3);
        assertEquals("never seen: the no row at its time", "[IntakeOff]", log.toString());
        assertEquals(1.0, now, LOOP_S + 1e-9);

        log.clear();
        Scheduler.reset();
        now = 0;
        tipped = true;
        run(kit.firstOf("LEFT up by 1 s",
                kit.shotLimit(1.0).then(kit.command("IntakeOff")),
                kit.shotWhen("HiveTipped", 1.0).then(kit.command("ShootAll"))), 3);
        assertEquals("seen at once: the yes row", "[ShootAll]", log.toString());
        assertTrue(now < 0.2);
    }

    /** On the timer the robot cannot see the HIVE: it shoots at its time and takes the yes row only. */
    @Test
    public void onTheTimerAShotFiresAtItsTimeAndOnlyTheYesRow() {
        pick(AutoOption.SHOT_TRIGGER, 1);
        assertTrue(kit.shotsOnTimer());
        tipped = true;  // the camera's answer is not looked at
        run(kit.firstOf("LEFT up by 1 s",
                kit.shotLimit(1.0).then(kit.command("IntakeOff")),
                kit.shotWhen("HiveTipped", 1.0).then(kit.command("ShootAll"))), 3);
        assertEquals("[ShootAll]", log.toString());
        assertEquals("at its time, not when the trigger says", 1.0, now, LOOP_S + 1e-9);
    }

    @Test
    public void withNoPicksEveryOptionIsAsDrawn() {
        assertEquals("LEFT", kit.pick(AutoOption.PARK, "LEFT", "RIGHT"));
        assertEquals(8.5, kit.seconds("Wait for TIP", 8.5), 1e-9);
    }

    @Test
    public void picksChooseTheValueAndTheTime() {
        kit.picks(new AutoKit.Picks() {
            @Override public int choice(String option) { return option.equals(AutoOption.PARK) ? 1 : -1; }
            @Override public double seconds(String option) { return option.equals("Wait for TIP") ? 11 : Double.NaN; }
        });
        assertEquals("RIGHT", kit.pick(AutoOption.PARK, "LEFT", "RIGHT"));
        assertEquals("unknown options stay as drawn", "A", kit.pick("Other", "A", "B"));
        assertEquals(11, kit.seconds("Wait for TIP", 8.5), 1e-9);
        assertEquals(3, kit.seconds("Other", 3), 1e-9);
    }

    @Test
    public void earlierRowWinsWhenTwoAreTrueInTheSameLoop() {
        tipped = true;
        run(kit.firstOf("both", kit.when("HiveTipped").then(kit.command("ShootAll")),
                kit.afterMs(0).then(kit.command("SpinUp"))), 1);
        assertEquals("[ShootAll]", log.toString());
    }

    @Test
    public void aWaitWithoutCardsCarriesOnAfterItsRowFires() {
        Command auto = kit.sequence(
                kit.firstOf("Wait for IntakeFull", kit.when("IntakeFull"), kit.afterMs(800)),
                kit.command("ShootAll"));
        run(auto, 3);
        assertEquals("[ShootAll]", log.toString());
        assertTrue(now >= 0.8);
    }

    // ----------------------------------------------------------- paths

    // ----------------------------------------------------------- endgame guard

    @Test
    public void guardParksBeforeACardWhenTheTimeLeftDoesNotCoverTheParkPath() {
        Path park = line(0, 10);
        now = 27.6; // 2.4 s left; park needs 2 + the margin
        run(kit.guarded("If tipped", park, 2.0,
                kit.command("ShootAll"),
                kit.path("Park", park)), 5);
        String needs = String.format(java.util.Locale.ROOT, "park needs %.1f s: parking now", 2.0 + AutoKit.GUARD_MARGIN_S);
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith(needs)));
        assertFalse("ShootAll must be skipped", log.contains("ShootAll"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /** Practice runs (BuiltAuto.endgameGuard off): every card runs, and the trace says once where it would have parked. */
    @Test
    public void guardOffRunsEveryCardAndTracesWhereItWouldHaveParked() {
        Path park = line(0, 10);
        Path drawnPark = line(0, 20);
        now = 27.6; // 2.4 s left; the guard on would park at once
        run(kit.guard(false).guarded("If tipped", park, 2.0,
                kit.command("ShootAll"),
                kit.path("Park", drawnPark)), 5);
        assertTrue("ShootAll must run: " + log, log.contains("ShootAll"));
        assertEquals(java.util.Collections.singletonList(drawnPark), drive.followed);
        assertEquals(trace.toString(), 1, trace.stream().filter(t -> t.contains("guard OFF")).count());
    }

    @Test
    public void guardCutsARunningCardShortAtTheDeadlineAndParks() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 10.0, () -> lasting("LaunchAll", 10.0))
                .command("ShootAll", 0.1, () -> record("ShootAll"))
                .trigger("HiveTipped", () -> false), () -> now).trace(trace::add);
        Path park = line(0, 10);
        double deadline = AutoKit.AUTO_LENGTH_S - (2.0 + AutoKit.GUARD_MARGIN_S); // 27.0 s
        now = deadline - 5; // the wait would run 5 s past the deadline
        run(kit.guarded("If tipped", park, 2.0,
                kit.firstOf("Wait for Tip", kit.command("LaunchAll", 10.0),
                        kit.when("HiveTipped"),
                        kit.afterMs(10000)),
                kit.command("ShootAll"),
                kit.path("Park", park)), 10);
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("cutting card short")));
        assertTrue("the running card is interrupted: " + log, log.contains("LaunchAll INTERRUPTED"));
        assertFalse("the card after it is skipped: " + log, log.contains("ShootAll"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
        assertEquals("the park starts at the deadline", deadline, drive.followedAt.get(0), 0.03);
    }

    @Test
    public void guardNeverCutsARunningPathButParksAsSoonAsItEnds() {
        Path leg = line(0, 20);
        Path park = line(20, 30);
        drive.stepPerLoop = 0.01; // the leg takes 2 s (100 loops)
        double deadline = AutoKit.AUTO_LENGTH_S - (2.0 + AutoKit.GUARD_MARGIN_S); // 27.0 s
        now = deadline - 1; // the leg starts with 1 s in hand and runs 1 s past the deadline
        run(kit.guarded("Auto", park, 2.0,
                kit.path("Leg", leg),
                kit.command("ShootAll"),
                kit.path("Park", park)), 10);
        assertTrue("no card was cut: " + trace, trace.stream().noneMatch(t -> t.endsWith("cutting card short")));
        assertEquals("the leg, then the park", java.util.Arrays.asList(leg, park), drive.followed);
        assertEquals("the park starts when the leg ends, not at the deadline",
                deadline + 1, drive.followedAt.get(1), 0.05);
        assertFalse("the card after the leg is skipped: " + log, log.contains("ShootAll"));
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("parking now")));
    }

    // ------------------------------------------------- park from the spot, grabs

    /** A spot's own park path: the guard parks along it, and its shorter time lets the robot work longer. */
    @Test
    public void guardParksFromTheSpotTheRobotIsOn() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 10.0, () -> lasting("LaunchAll", 10.0)), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(10, 30);
        now = 20.0;
        run(kit.guarded("Auto", park, 4.0,
                kit.path("to SPOT", toSpot, spotPark, 1.0),
                kit.command("LaunchAll", 10.0),
                kit.path("Park", park)), 15);
        assertEquals("the spot's own park, not the guard's", java.util.Arrays.asList(toSpot, spotPark), drive.followed);
        assertTrue(trace.toString(), trace.contains("parking from the spot the robot is on"));
        double deadline = AutoKit.AUTO_LENGTH_S - (1.0 + AutoKit.GUARD_MARGIN_S); // 28 s, not 25
        assertEquals("the launch runs until the spot's park needs the time", deadline, drive.followedAt.get(1), 0.03);
    }

    /**
     * The Visualizer's "then: park" Wait: each outcome is its own guard, entered on the spot the
     * drive before the wait arrived at. That spot's park (1 s) must survive entering the block, so
     * the launch runs until it needs the time (28 s), not the block's own 4 s park (25 s).
     */
    @Test
    public void aGuardEnteredOnASpotParksFromThatSpot() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 10.0, () -> lasting("LaunchAll", 10.0))
                .trigger("CellUp", () -> true), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(10, 30);
        now = 20.0;
        run(kit.sequence(
                kit.path("to SPOT", toSpot, 1.0, spotPark, 1.0),
                kit.firstOf("Wait for TIP or CELL up",
                        kit.when("CellUp").then(
                                kit.guarded("If CellUp", park, 4.0,
                                        kit.command("LaunchAll", 10.0),
                                        kit.path("Park", park))),
                        kit.afterMs(750))), 15);
        assertEquals("the spot's own park, not the block's", java.util.Arrays.asList(toSpot, spotPark), drive.followed);
        assertTrue(trace.toString(), trace.contains("parking from the spot the robot is on"));
        double deadline = AutoKit.AUTO_LENGTH_S - (1.0 + AutoKit.GUARD_MARGIN_S); // 28 s, not 25
        assertEquals("the launch runs until the spot's park needs the time", deadline, drive.followedAt.get(1), 0.03);
    }

    /** Somewhere no park was drawn from: the guard's own park path again. */
    @Test
    public void aDriveWithNoParkOfItsOwnGoesBackToTheGuardsPark() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 10.0, () -> lasting("LaunchAll", 10.0)), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), spotPark = line(10, 12), onward = line(10, 20), park = line(20, 30);
        now = 20.0;
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to SPOT", toSpot, spotPark, 1.0),
                kit.path("onward", onward),
                kit.command("LaunchAll", 10.0),
                kit.path("Park", park)), 15);
        assertEquals(java.util.Arrays.asList(toSpot, onward, park), drive.followed);
    }

    /**
     * Before it sets off, a drive asks: can I get there and still park from there? 5 s left: the
     * guard's own park (1 s + margin) fits, the drive (3 s) and the park from its spot (2 s) do
     * not, so it does not start, and the guard parks at once rather than launch from here.
     */
    @Test
    public void aDriveThatWouldNotLeaveTimeToParkFromWhereItGoesDoesNotStart() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 1.0)), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(0, 30);
        now = 25.0;
        run(kit.guarded("Auto", park, 1.0,
                kit.path("to SPOT", toSpot, 3.0, spotPark, 2.0),
                kit.command("LaunchAll", 2.0),
                kit.path("Park", park)), 10);
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("not starting to SPOT")));
        assertFalse("nothing runs after a refused drive: " + log, log.contains("LaunchAll start"));
        assertEquals("parks at once", 25.0, drive.followedAt.get(0), 0.05);
    }

    /** The same question with the guard's own park: 5 s left, a 2 s drive and its 1 s park fit. */
    @Test
    public void aDriveThatFitsWithTheParkAfterItStarts() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry(), () -> now).trace(trace::add);
        Path onward = line(0, 10), park = line(10, 30);
        now = 25.0;
        run(kit.guarded("Auto", park, 1.0,
                kit.path("onward", onward, 2.0),
                kit.path("Park", park)), 10);
        assertEquals(java.util.Arrays.asList(onward, park), drive.followed);
    }

    /** A grab that does not fit parks at once too, rather than run the next card from here. */
    @Test
    public void aRefusedGrabParksAtOnce() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 4.0, () -> lasting("PickFlower", 4.0))
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 1.0)), () -> now).trace(trace::add);
        Path park = line(0, 10);
        now = 23.5;
        run(kit.guarded("Auto", park, 2.0,
                kit.command("PickFlower", 8.0),
                kit.command("LaunchAll", 2.0),
                kit.path("Park", park)), 10);
        assertFalse("nothing runs after a refused grab: " + log, log.contains("LaunchAll start"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /** A grab drives the robot off its spot and back: cutting one would strand the robot. */
    @Test
    public void guardNeverCutsAGrab() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 1.0, () -> lasting("PickFlower", 3.0)), () -> now).trace(trace::add);
        Path park = line(0, 10);
        double deadline = AutoKit.AUTO_LENGTH_S - (2.0 + AutoKit.GUARD_MARGIN_S); // 27.0 s
        now = deadline - 1.5; // starts with its typical 1 s and the park in hand, runs 1.5 s past
        run(kit.guarded("Auto", park, 2.0,
                kit.command("PickFlower", 8.0),
                kit.path("Park", park)), 10);
        assertTrue("the grab ran to its end: " + log, log.contains("PickFlower NATURALLY"));
        assertTrue(trace.toString(), trace.stream().noneMatch(t -> t.endsWith("cutting card short")));
        assertEquals("the park starts when the grab ends", deadline + 1.5, drive.followedAt.get(0), 0.05);
    }

    /**
     * A grab that asks for {@code askS} more seconds {@code askAtS} into it, and runs
     * {@code seconds}, plus {@code askS} if it got them: a FLOWER pick pushing again
     * (FlowerPicker.Retry). {@code answer[0]} is what it was told.
     */
    private Command askingGrab(AutoRegistry[] registry, double seconds, double askAtS, double askS, Boolean[] answer) {
        final double[] startedAt = new double[1];
        return new com.pedropathing.ivy.CommandBuilder()
                .setStart(() -> {
                    startedAt[0] = now;
                    answer[0] = null;
                    log.add("PickFlower start");
                })
                .setExecute(() -> {
                    if (answer[0] == null && now - startedAt[0] >= askAtS) answer[0] = registry[0].grantGrabSeconds(askS);
                })
                .setDone(() -> now - startedAt[0] >= seconds + (Boolean.TRUE.equals(answer[0]) ? askS : 0.0))
                .setEnd(end -> log.add("PickFlower " + end));
    }

    /** Time to spare: the grab gets its extra seconds, and its card's timeout moves with them. */
    @Test
    public void aGrabGetsMoreTimeWhenThePlanStillFitsAndItsTimeoutWaits() {
        AutoRegistry[] registry = new AutoRegistry[1];
        Boolean[] answer = new Boolean[1];
        registry[0] = new AutoRegistry().grab("PickFlower", 4.0, () -> askingGrab(registry, 4.0, 1.0, 1.2, answer));
        AutoKit kit = new AutoKit(drive, registry[0], () -> now).trace(trace::add);
        Path park = line(0, 10);
        now = 10.0;
        run(kit.guarded("Auto", park, 2.0,
                kit.command("PickFlower", 4.5),
                kit.path("Park", park)), 15);
        assertEquals(Boolean.TRUE, answer[0]);
        assertTrue("it ran 5.2 s, past its 4.5 s timeout, to its own end: " + log, log.contains("PickFlower NATURALLY"));
        assertTrue(trace.toString(), traced("1.2 s more for the grab, to end by 15.2 s"));
    }

    /** No time to spare: the park after the grab would no longer fit, so no extra seconds. */
    @Test
    public void aGrabGetsNoMoreTimeWhenTheParkWouldNotFitAfterIt() {
        AutoRegistry[] registry = new AutoRegistry[1];
        Boolean[] answer = new Boolean[1];
        registry[0] = new AutoRegistry().grab("PickFlower", 4.0, () -> askingGrab(registry, 4.0, 1.0, 1.2, answer));
        AutoKit kit = new AutoKit(drive, registry[0], () -> now).trace(trace::add);
        Path park = line(0, 10);
        assertFalse("no grab running: nothing to give", registry[0].grantGrabSeconds(1.2));
        now = 22.5; // the grab (4 s), the park (2 s) and the margin (1 s) end at 29.5: it starts
        run(kit.guarded("Auto", park, 2.0,
                kit.command("PickFlower", 4.5),
                kit.path("Park", park)), 15);
        assertEquals(Boolean.FALSE, answer[0]);
        assertTrue(trace.toString(), traced("no 1.2 s more for the grab: the park (2.0 s + 1.0 s margin) would end at 30.7 s"));
        assertEquals("the park starts when the grab's planned 4 s are up", 26.5, drive.followedAt.get(0), 0.05);
    }

    /** Going for a volley: the extra seconds are given only while its last piece is still out by 30 s. */
    @Test
    public void aGrabBeforeAVolleyGetsMoreTimeOnlyWhileTheVolleyStillFits() {
        AutoRegistry[] registry = new AutoRegistry[1];
        Boolean[] answer = new Boolean[1];
        registry[0] = new AutoRegistry().grab("PickFlower", 4.0, () -> askingGrab(registry, 4.0, 1.0, 1.2, answer));
        AutoKit kit = volleyKit(registry[0]);
        Path park = line(0, 10);
        now = 21.5; // the volley's last piece planned at 21.5 + 4 + 4 = 29.5: 1.2 s more would be 30.7
        run(kit.guarded("Auto", park, 2.0,
                kit.command("PickFlower", 4.5),
                kit.command("LaunchAll", 5.0),
                kit.path("Park", park)), 15);
        assertEquals(Boolean.FALSE, answer[0]);
        assertTrue(trace.toString(), traced("no 1.2 s more for the grab: the next volley's last piece would be out at 30.7 s"));
        assertTrue("the volley still fired: " + log, log.contains("LaunchAll start"));
    }

    /** Not started unless the grab's typical time and the park both fit. */
    @Test
    public void aGrabThatWouldNotLeaveTimeToParkDoesNotStart() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("GardenGather", 4.0, () -> lasting("GardenGather", 4.0)), () -> now).trace(trace::add);
        Path park = line(0, 10);
        now = 23.5; // 6.5 s left: the park alone fits (3 s), the gather and the park (7 s) do not
        run(kit.guarded("Auto", park, 2.0,
                kit.command("GardenGather", 8.0),
                kit.path("Park", park)), 10);
        assertFalse("the gather must not start: " + log, log.contains("GardenGather start"));
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("not starting GardenGather")));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    // ------------------------------------------- a volley before the park (4 Nov 2026)

    /**
     * A kit whose LaunchAll is a volley: 4.5 s long, its last piece out 4.0 s in, on the Endgame row's
     * TIPS FIRST (the 4 Nov rule these tests are about: the volley's last piece out by 30 s, the park may go).
     */
    private AutoKit volleyKit(AutoRegistry registry) {
        return new AutoKit(drive, registry
                .volley("LaunchAll", 4.5, 4.0, () -> lasting("LaunchAll", 4.5)), () -> now).trace(trace::add)
                .picks(TIPS_FIRST);
    }

    private boolean traced(String ending) {
        return trace.stream().anyMatch(t -> t.endsWith(ending));
    }

    /**
     * 5 s left: the drive (1 s) and the park from its spot (3.5 s + margin) do not fit, so the old
     * rule would park at once; the drive and the volley's last piece (4 s) do. A TIP is worth more
     * than the park: it goes, fires the whole volley, and no park cuts it.
     */
    @Test
    public void aDriveGoesForTheVolleyWhenItsLastPieceIsOutBeforeTheEnd() {
        AutoKit kit = volleyKit(new AutoRegistry());
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(10, 30);
        now = 25.0;
        run(kit.guarded("Auto", park, 1.0,
                kit.path("to SPOT", toSpot, 1.0, spotPark, 3.5),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue(trace.toString(), traced("going for it, not parking"));
        assertFalse(trace.toString(), traced("not starting to SPOT"));
        assertTrue("the whole volley: " + log, log.contains("LaunchAll NATURALLY"));
        assertTrue(trace.toString(), trace.stream().noneMatch(t -> t.endsWith("cutting card short")));
        assertEquals("the drive, then the last card", java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /** 4.5 s left: the drive and the last piece (5 s) do not fit either, so it parks as before. */
    @Test
    public void aDriveWhoseVolleyWouldBeLateParksAsBefore() {
        AutoKit kit = volleyKit(new AutoRegistry());
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(0, 30);
        now = 25.5;
        run(kit.guarded("Auto", park, 1.0,
                kit.path("to SPOT", toSpot, 1.0, spotPark, 3.5),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue(trace.toString(), traced("not starting to SPOT"));
        assertFalse(trace.toString(), traced("going for it, not parking"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /** A volley that has started with its last piece in time is not cut for the park. */
    @Test
    public void aVolleyWhoseLastPieceFitsIsNotCutForThePark() {
        AutoKit kit = volleyKit(new AutoRegistry());
        Path park = line(0, 10);
        now = 25.5; // last piece out at 29.5; the park (2 s + margin) would cut it at 27.0
        run(kit.guarded("Auto", park, 2.0,
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue("the whole volley: " + log, log.contains("LaunchAll NATURALLY"));
        assertTrue(trace.toString(), traced("going for it, not parking"));
        assertEquals("the park is the last card, after the volley", 30.0, drive.followedAt.get(0), 0.05);
    }

    /** One whose last piece would be out after 30 s is cut for the park, as before. */
    @Test
    public void aVolleyWhoseLastPieceIsTooLateIsCutForThePark() {
        AutoKit kit = volleyKit(new AutoRegistry());
        Path park = line(0, 10);
        now = 26.5; // last piece out at 30.5
        run(kit.guarded("Auto", park, 2.0,
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue(log.toString(), log.contains("LaunchAll INTERRUPTED"));
        assertTrue(trace.toString(), traced("cutting card short"));
        assertEquals("the park starts at the deadline", 27.0, drive.followedAt.get(0), 0.03);
    }

    /** A launch that is feeding (time limits held) is never cut, volley or not: its pieces are on their way. */
    @Test
    public void aFeedingLaunchIsNeverCut() {
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .holdTimeLimitsWhile(() -> now >= 26.5 - 1e-9)
                .command("LaunchAll", 3.0, () -> lasting("LaunchAll", 3.0)), () -> now).trace(trace::add);
        Path park = line(0, 10);
        now = 26.0; // feeding from 26.5; the park's deadline is 27.0
        run(kit.guarded("Auto", park, 2.0,
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue("the feed ran to its end: " + log, log.contains("LaunchAll NATURALLY"));
        assertTrue(trace.toString(), trace.stream().noneMatch(t -> t.endsWith("cutting card short")));
        assertEquals("parks when the launch ends", 29.0, drive.followedAt.get(0), 0.05);
    }

    /**
     * The look-ahead adds every card up to the volley: a grab (3 s typical), a drive (1 s) and a
     * wait's time limit (1 s), then the last piece (4 s): 9 s. With 9 s left it goes, though the
     * grab and the guard's 5.5 s park (+ margin) would not fit.
     */
    @Test
    public void theLookAheadAddsEveryCardUpToTheVolley() {
        AutoKit kit = volleyKit(new AutoRegistry()
                .grab("PickFlower", 3.0, () -> lasting("PickFlower", 1.0))
                .trigger("CellUp", () -> false));
        Path toSpot = line(0, 10), park = line(10, 30);
        now = 21.0;
        run(kit.guarded("Auto", park, 5.5,
                kit.command("PickFlower", 8.0),
                kit.path("to SPOT", toSpot, 1.0),
                kit.firstOf("Wait for TIP or CELL up", kit.when("CellUp"), kit.afterMs(1000)),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 15);
        assertTrue(log.toString(), log.contains("PickFlower NATURALLY"));
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertFalse(trace.toString(), traced("not starting PickFlower"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /** The same cards with 8.9 s left: 9 s does not fit, and the grab and park do not either: it parks. */
    @Test
    public void theLookAheadRefusesWhenTheSumIsJustOver() {
        AutoKit kit = volleyKit(new AutoRegistry()
                .grab("PickFlower", 3.0, () -> lasting("PickFlower", 1.0))
                .trigger("CellUp", () -> false));
        Path toSpot = line(0, 10), park = line(10, 30);
        now = 21.1;
        run(kit.guarded("Auto", park, 5.5,
                kit.command("PickFlower", 8.0),
                kit.path("to SPOT", toSpot, 1.0),
                kit.firstOf("Wait for TIP or CELL up", kit.when("CellUp"), kit.afterMs(1000)),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 15);
        assertTrue(trace.toString(), traced("not starting PickFlower"));
        assertFalse(log.toString(), log.contains("PickFlower start"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /**
     * A hold (a wait with a plain command alongside: "intake on until 25.8 s while CatchNectar") is
     * planned by its time limit, so the look-ahead reaches the checked volley after it: 25.8 + 4.0 =
     * 29.8 s fits, and the robot holds and fires though the guard's park (4.5 s + margin) no longer
     * would (R-Solo-3TIP's NECTAR volley, 9 Dec 2026).
     */
    @Test
    public void aHoldBeforeAVolleyIsPlannedByItsTimeLimit() {
        AutoKit kit = volleyKit(new AutoRegistry()
                .command("CatchNectar", 2.0, () -> lasting("CatchNectar", 20.0))
                .trigger("CellUp", () -> true));
        Path park = line(0, 10);
        now = 25.0;
        run(kit.guarded("Auto", park, 4.5,
                kit.firstOf("Catch both NECTARs", kit.command("CatchNectar"), kit.atMatchSeconds(25.8)),
                kit.firstOf("RIGHT still up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 4.5)), 10);
        assertTrue(trace.toString(), traced("going for it, not parking"));
        assertTrue("the hold ran to its limit: " + log, log.contains("CatchNectar INTERRUPTED"));
        assertTrue("the whole volley: " + log, log.contains("LaunchAll NATURALLY"));
        assertFalse(trace.toString(), traced("parking now"));
    }

    /** The same hold to 26.2 s: its volley's last piece would be out at 30.2 s, so the robot parks at once. */
    @Test
    public void aHoldWhoseVolleyWouldBeLateStillParks() {
        AutoKit kit = volleyKit(new AutoRegistry()
                .command("CatchNectar", 2.0, () -> lasting("CatchNectar", 20.0))
                .trigger("CellUp", () -> true));
        Path park = line(0, 10);
        now = 25.0;
        run(kit.guarded("Auto", park, 4.5,
                kit.firstOf("Catch both NECTARs", kit.command("CatchNectar"), kit.atMatchSeconds(26.2)),
                kit.firstOf("RIGHT still up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 4.5)), 10);
        assertFalse(trace.toString(), traced("going for it, not parking"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /** A grab alongside a wait may ask for more time, so that wait is still not planned: the park rule decides. */
    @Test
    public void aWaitBesideAGrabIsStillNotPlanned() {
        AutoKit kit = volleyKit(new AutoRegistry()
                .grab("GardenGather", 2.0, () -> lasting("GardenGather", 20.0))
                .trigger("CellUp", () -> true));
        Path park = line(0, 10);
        now = 25.0;
        run(kit.guarded("Auto", park, 4.5,
                kit.firstOf("Gather until 25.8 s", kit.command("GardenGather"), kit.atMatchSeconds(25.8)),
                kit.firstOf("RIGHT still up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 4.5)), 10);
        assertFalse(trace.toString(), traced("going for it, not parking"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
    }

    /** A card the guard cannot time (a drive with no time given) ends the look-ahead: the park rule decides. */
    @Test
    public void aCardWithNoTimeEndsTheLookAhead() {
        AutoKit kit = volleyKit(new AutoRegistry());
        Path toSpot = line(0, 10), park = line(0, 30);
        now = 25.5; // 4.5 s left: the volley alone fits, the guard's 4 s park (+ margin) does not
        run(kit.guarded("Auto", park, 4.0,
                kit.path("to SPOT", toSpot),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertFalse(trace.toString(), traced("going for it, not parking"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
    }

    /** Practice runs (guard off) still run every card, and say once where the guard would have parked. */
    @Test
    public void guardOffStillRunsEveryCard() {
        AutoKit kit = volleyKit(new AutoRegistry()).guard(false);
        Path toSpot = line(0, 10), spotPark = line(10, 12), park = line(10, 30);
        now = 25.5;
        run(kit.guarded("Auto", park, 1.0,
                kit.path("to SPOT", toSpot, 1.0, spotPark, 3.5),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
        assertEquals(trace.toString(), 1, trace.stream().filter(t -> t.contains("guard OFF")).count());
    }

    // ------------------------------------- the park after the volley (6 Nov 2026)

    // --------------------------------- a volley fired where the robot parked (19 Nov 2026)

    /**
     * L-UnderHive: the RIGHT-up wait gave up at 22 s, the robot parks at LEFT_PARK (the
     * timed-out row's park), then a check fires LaunchAllAimed if LEFT is up. With parkAfterVolley on
     * a plain volley here would leave "no time to park after it" and the guard would park instead,
     * never asking; a parked volley has its park behind it, so the park drives once and the volley
     * fires.
     */
    @Test
    public void aParkedVolleyAfterTheParkIsNotTradedForAnotherPark() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .parkedVolley("LaunchAllAimed", 2.5, 2.5, () -> lasting("LaunchAllAimed", 2.5))
                .trigger("HiveTipped", () -> tipped));
        Path park = line(0, 40);
        tipped = true;
        now = 22.0;
        run(kit.guarded("Timed out", park, 3.7,
                kit.path("under hive park to LEFT_PARK", park, 3.7),
                kit.firstOf("LEFT up before 26.5 s, otherwise stay",
                        kit.atMatchSeconds(26.5),
                        kit.when("HiveTipped").then(kit.command("LaunchAllAimed")))), 10);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertEquals("the park, once", java.util.Collections.singletonList(park), drive.followed);
        assertTrue(log.toString(), log.contains("LaunchAllAimed start"));
        assertTrue(log.toString(), log.contains("LaunchAllAimed NATURALLY"));
    }

    /** A parked volley whose last piece would be out after 30 s does not start, and nothing parks again. */
    @Test
    public void aParkedVolleyTooLateDoesNotStartAndTheRobotStaysPut() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .parkedVolley("LaunchAllAimed", 2.5, 2.5, () -> lasting("LaunchAllAimed", 2.5))
                .trigger("HiveTipped", () -> tipped));
        Path park = line(0, 40);
        tipped = true;
        now = 27.8;
        run(kit.guarded("Timed out", park, 3.7,
                kit.firstOf("LEFT up before 29 s, otherwise stay",
                        kit.atMatchSeconds(29),
                        kit.when("HiveTipped").then(kit.command("LaunchAllAimed")))), 5);
        assertTrue(trace.toString(), traced("after AUTO ends; staying parked"));
        assertFalse(log.toString(), log.contains("LaunchAllAimed start"));
        assertTrue("nothing drives", drive.followed.isEmpty());
    }

    /**
     * The same LaunchAllAimed drawn where the robot has not parked (L-RightUnderHive's preloads from its
     * NECTAR turn, 28 Nov 2026) is exported as {@code commandAwayFromPark}: an ordinary volley, so on PARK
     * FIRST at 25 s (last piece out 27.5 s, then a 3.7 s park) the guard parks instead; the parked one fires.
     */
    @Test
    public void anAimedVolleyAwayFromAParkStillLeavesTimeToPark() {
        AutoRegistry registry = new AutoRegistry()
                .parkedVolley("LaunchAllAimed", 2.5, 2.5, () -> lasting("LaunchAllAimed", 2.5));
        AutoKit kit = parkKeepingKit(registry);
        Path park = line(0, 40);
        now = 25.0;
        run(kit.guarded("Away", park, 3.7,
                kit.commandAwayFromPark("LaunchAllAimed"),
                kit.path("to LEFT_PARK", park, 3.7)), 10);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("LaunchAllAimed start"));
        assertEquals("it parks", java.util.Collections.singletonList(park), drive.followed);
    }

    /** {@link #volleyKit} on PARK FIRST (picked; TIPS FIRST is the default), its LaunchAll 4.0 s long, as on the robot. */
    private AutoKit parkKeepingKit(AutoRegistry registry) {
        return new AutoKit(drive, registry
                .volley("LaunchAll", 4.0, 4.0, () -> lasting("LaunchAll", 4.0)), () -> now)
                .trace(trace::add).picks(PARK_FIRST);
    }

    /** The drive team's Endgame row on PARK FIRST, and nothing else picked. */
    static final AutoKit.Picks PARK_FIRST = new AutoKit.Picks() {
        @Override public int choice(String option) {
            return AutoOption.ENDGAME.equals(option) ? AutoOption.PARK_FIRST_INDEX : -1;
        }
        @Override public double seconds(String option) { return Double.NaN; }
    };

    /** The drive team's Endgame row on TIPS FIRST (the default), and nothing else picked. */
    static final AutoKit.Picks TIPS_FIRST = new AutoKit.Picks() {
        @Override public int choice(String option) {
            return AutoOption.ENDGAME.equals(option) ? AutoOption.TIPS_FIRST_INDEX : -1;
        }
        @Override public double seconds(String option) { return Double.NaN; }
    };

    /**
     * R-NoCross on 19429, 6 Nov 18:22: the second volley done at 15.5 s, then a drive to the GARDEN
     * (2 s), the gather (5 s typical), a drive back (2 s), the third volley (4 s) and the park
     * (2.9 s + 1 s margin) would end at 32.4 s. The old rule went (the last piece by 28.5 s) and the
     * park was 50 in short at 30 s; this one parks now.
     */
    @Test
    public void aTripWhoseVolleyLeavesNoTimeToParkIsNotBegun() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5)));
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6),
                kit.command("GardenGather", 8.0),
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("GardenGather start"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals("parks from here at once", java.util.Collections.singletonList(park), drive.followed);
        assertEquals(15.5, drive.followedAt.get(0), 0.05);
    }

    /**
     * The removed L-ThreeTip draft's L2 (Git history at 7b09c29): a CELL check that spins up alongside, inside a guarded row, with a drive
     * before it and the park after it. The CELL comes up at 24.5 s, when the volley (4 s) and the
     * park from the spot (3.7 s + margin) no longer fit: the volley must not start.
     */
    @Test
    public void aCheckedVolleyThatComesUpLateInAGuardedRowIsRefused() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .command("SpinUp", 1.0, () -> lasting("SpinUp", 20.0))
                .trigger("CellUp", () -> now >= 24.5));
        Path toSpot = line(0, 10), park = line(10, 40);
        now = 18.0;
        run(kit.guarded("If LeftCellUp", park, 3.7,
                kit.path("to RIGHT_AUTO_HIVE", toSpot, 2.0, park, 3.7),
                kit.firstOf("L2: RIGHT up?", kit.command("SpinUp"),
                        kit.when("CellUp").then(kit.command("LaunchAll", 1)),
                        kit.afterMs(8000)),
                kit.path("to LEFT_PARK", park, 3.7)), 20);
        assertFalse(trace.toString(), log.contains("LaunchAll start"));
        assertTrue(trace.toString(), traced("not starting LaunchAll, no time to park after it"));
    }

    /**
     * R-Clockwise's hold: a bare check whose limit is late (26.4 s), first in a guarded row. At
     * 15.5 s the look-ahead counts it as a volley that fits, as if the CELL were up at once; LEFT
     * comes up at 26 s, when the volley and the park (2.2 s) no longer fit. That earlier "going
     * for it" must not carry the volley past its own check: it does not start, and the robot parks.
     */
    @Test
    public void aCheckThatWaitedIsPlannedAgainWhenItsVolleyStarts() {
        AutoKit kit = parkKeepingKit(new AutoRegistry().trigger("LeftCellUp", () -> now >= 26.0));
        Path park = line(0, 20);
        now = 15.5;
        run(kit.guarded("Timed out", park, 2.2,
                kit.firstOf("LEFT up after L's rescue?",
                        kit.when("LeftCellUp").then(kit.command("LaunchAll", 1)),
                        kit.atMatchSeconds(26.4)),
                kit.firstOf("L has passed: park at 26.4 s", kit.atMatchSeconds(26.4)),
                kit.path("catch park to RIGHT_PARK", park, 2.2)), 20);
        assertFalse(trace.toString(), log.contains("LaunchAll start"));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
        assertTrue("parks as the volley is refused, not at 26.4 s", drive.followedAt.get(0) < 26.1);
    }

    /**
     * A check that spins up alongside counts as its volley in the look-ahead, as a plain check does:
     * at 20.5 s, the drive (2 s) fits with its park, but the volley's last piece (4 s in) and the park
     * (3.7 s) would end at 30.2 s, so the guard parks now rather than drive there first.
     */
    @Test
    public void aCheckThatSpinsUpAlongsideIsPlannedAsItsVolley() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .command("SpinUp", 1.0, () -> lasting("SpinUp", 20.0))
                .trigger("CellUp", () -> true));
        Path toSpot = line(0, 10), park = line(0, 40);
        now = 20.5;
        run(kit.guarded("If LeftCellUp", park, 3.7,
                kit.path("to RIGHT_AUTO_HIVE", toSpot, 2.0, park, 3.7),
                kit.firstOf("L2: RIGHT up?", kit.command("SpinUp"),
                        kit.when("CellUp").then(kit.command("LaunchAll", 1)),
                        kit.afterMs(3000)),
                kit.path("to LEFT_PARK", park, 3.7)), 20);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertEquals("parks from here, without the drive", java.util.Collections.singletonList(park), drive.followed);
    }

    /**
     * The same late trip with the drive team's Endgame on TIPS FIRST, which drives a Priority route's
     * first leg, the third TIP ({@link AutoOption#PRIORITY}): the volley's last piece is out by 30 s,
     * so it goes and fires, and the park takes what time is left.
     */
    @Test
    public void onTipsFirstAPriorityRouteTakesTheTipAndTheVolleyComesBeforeThePark() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5))).picks(TIPS_FIRST);
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.route(AutoOption.PRIORITY, 0, () -> kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.command("GardenGather", 8.0)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.command("LaunchAll")),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.path("to RIGHT_PARK", park, 2.9))), 20);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertTrue(log.toString(), log.contains("LaunchAll start"));
    }

    /**
     * An Auto with no Endgame row ({@link AutoOption#tipsFirstOnly}: the paired three-TIP Autos, mentor, 28 Nov 2026):
     * its INIT menu has no row to answer for the Endgame, so the kit reads it unpicked, which is TIPS FIRST. The same
     * late trip as above then takes a Priority route's TIP leg and fires before the park.
     */
    @Test
    public void withNoEndgameRowTheKitRunsTipsFirst() {
        org.firstinspires.ftc.teamcode.opmodes.auto.InitOptions menu = new org.firstinspires.ftc.teamcode.opmodes.auto.InitOptions(
                AutoOption.tipsFirstOnly(AutoOption.choice("Pickup", "A", "B"), AutoOption.choice(AutoOption.PRIORITY, "THREE_TIP", "PARK")));
        assertEquals("no Endgame row, and no Priority row", -1, menu.choice(AutoOption.ENDGAME));
        assertEquals(-1, menu.choice(AutoOption.PRIORITY));
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5))).picks(menu);
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.route(AutoOption.PRIORITY, 0, () -> kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.command("GardenGather", 8.0)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0)),
                kit.route(AutoOption.PRIORITY, 0, () -> kit.command("LaunchAll")),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.path("to RIGHT_PARK", park, 2.9))), 20);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertTrue(log.toString(), log.contains("LaunchAll start"));
    }

    /**
     * On PARK FIRST (picked), a Priority route drives its second leg, and the park's rule stands: the
     * late trip is not begun. A pick of "Priority" itself (an old menu's) changes nothing: the Endgame row decides.
     */
    @Test
    public void onParkFirstAPriorityRouteTakesTheParkLegAndTheParkStillComesFirst() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5)));
        kit.picks(new AutoKit.Picks() {
            @Override public int choice(String option) {
                if (AutoOption.ENDGAME.equals(option)) return AutoOption.PARK_FIRST_INDEX;
                return AutoOption.PRIORITY.equals(option) ? 0 : -1;
            }
            @Override public double seconds(String option) { return Double.NaN; }
        });
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.route(AutoOption.PRIORITY, 1, () -> kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6)),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.command("GardenGather", 8.0)),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0)),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.command("LaunchAll")),
                kit.route(AutoOption.PRIORITY, 1, () -> kit.path("to RIGHT_PARK", park, 2.9))), 20);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
    }

    /** The same trip 2.5 s sooner fits with its park (29.9 s): it goes, fires and parks. */
    @Test
    public void aTripWhoseVolleyAndParkFitGoes() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5)));
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 13.0;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6),
                kit.command("GardenGather", 8.0),
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals(java.util.Arrays.asList(toGarden, back, park), drive.followed);
    }

    /**
     * The look-ahead's PARK FIRST budget is the volley's last piece out, then the park (mentor, 22 Nov 2026):
     * at 22.0 s a drive (2.0 s), a LaunchAll whose card is 4.0 s but whose last piece is out 2.5 s in, and
     * the park (2.9 s) end at 29.4 s, so it goes. The whole card plus the 1 s margin (31.9 s) refused it.
     */
    @Test
    public void parkFirstBudgetsTheVolleyToItsLastPieceAndThePark() {
        AutoKit kit = lastPieceKit();
        Path toSpot = line(0, 10), park = line(10, 40);
        now = 22.0;
        run(kit.guarded("Auto", park, 2.9,
                kit.path("to RIGHT_AUTO_HIVE", toSpot, 2.0, park, 2.9),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertTrue(log.toString(), log.contains("LaunchAll start"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /** The same trip 1 s later: the last piece and the park would end at 30.4 s, so the guard parks first. */
    @Test
    public void parkFirstStillParksWhenTheLastPieceAndTheParkDoNotFit() {
        AutoKit kit = lastPieceKit();
        Path toSpot = line(0, 10), park = line(10, 40);
        now = 23.0;
        run(kit.guarded("Auto", park, 2.9,
                kit.path("to RIGHT_AUTO_HIVE", toSpot, 2.0, park, 2.9),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertTrue(trace.toString(), traced("its last piece out 2.5 s in, and the park (2.9 s) end at 30.4 s: no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals("parks from here, without the drive", java.util.Collections.singletonList(park), drive.followed);
    }

    /** The same late trip on TIPS FIRST: the last piece is out by 27.5 s, so it goes and fires, and the park may be lost. */
    @Test
    public void tipsFirstGoesForTheVolleyThatLeavesNoPark() {
        AutoKit kit = lastPieceKit().picks(TIPS_FIRST);
        Path toSpot = line(0, 10), park = line(10, 40);
        now = 23.0;
        run(kit.guarded("Auto", park, 2.9,
                kit.path("to RIGHT_AUTO_HIVE", toSpot, 2.0, park, 2.9),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertTrue(log.toString(), log.contains("LaunchAll start"));
    }

    /** A kit on PARK FIRST whose LaunchAll card is 4.0 s, its last piece out 2.5 s in. */
    private AutoKit lastPieceKit() {
        return new AutoKit(drive, new AutoRegistry()
                .volley("LaunchAll", 4.0, 2.5, () -> lasting("LaunchAll", 4.0)), () -> now).trace(trace::add).picks(PARK_FIRST);
    }

    /**
     * R-Solo on 19429, 6 Nov 19:10: at 16.5 s a drive (1.3 s), a FLOWER pick (3.7 s), a drive
     * (1.3 s), the third volley (4 s) and the park (2.1 s + 1 s) end at 29.9 s: it still goes for
     * the third volley, as it did (parked by 28.2 s).
     */
    @Test
    public void rSolosThirdVolleyStillFits() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("PickFlower", 3.7, () -> lasting("PickFlower", 3.2)));
        Path toFlower = line(0, 10), flowerPark = line(10, 30), back = line(10, 0), park = line(0, 30);
        now = 16.5;
        run(kit.guarded("If CellUp", park, 2.1,
                kit.path("to SCORING_FLOWER_STAGING", toFlower, 1.3, flowerPark, 1.9),
                kit.command("PickFlower", 4.5),
                kit.path("to LEFT_LAUNCH_CLOSE", back, 1.3),
                kit.command("LaunchAll"),
                kit.path("to RIGHT_PARK", park, 2.1)), 20);
        assertFalse(trace.toString(), traced("no time to park after it, parking now"));
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals(java.util.Arrays.asList(toFlower, back, park), drive.followed);
    }

    /** A volley about to start whose park would not fit after it is not fired: the robot parks. */
    @Test
    public void aVolleyThatWouldTakeTheParksTimeIsNotFired() {
        AutoKit kit = parkKeepingKit(new AutoRegistry());
        Path park = line(0, 10);
        now = 24.5; // 24.5 + 4.0 + 2.9 + 1.0 = 32.4
        run(kit.guarded("Auto", park, 2.9,
                kit.command("LaunchAll"),
                kit.path("Park", park, 2.9)), 10);
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(24.5, drive.followedAt.get(0), 0.05);
    }

    /**
     * A volley behind a "CELL up?" check counts as a volley: 24.5 + 4.0 + 2.9 + 1.0 = 32.4 s, so
     * the check does not start, nothing is fired and the robot parks.
     */
    @Test
    public void aVolleyBehindACellCheckThatWouldTakeTheParksTimeIsNotFired() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .command("SpinUp", 1.0, () -> lasting("SpinUp", 20.0))
                .trigger("CellUp", () -> true));
        Path park = line(0, 10);
        now = 24.5;
        run(kit.guarded("Auto", park, 2.9,
                kit.firstOf("LEFT CELL back up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 2.9)), 10);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(24.5, drive.followedAt.get(0), 0.05);
    }

    /**
     * R-NoCross's GARDEN trip (see {@link #aTripWhoseVolleyLeavesNoTimeToParkIsNotBegun}) with its
     * third volley behind a check: the trip is still not begun, and the robot parks from here.
     */
    @Test
    public void aTripToACheckedVolleyThatLeavesNoTimeToParkIsNotBegun() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5))
                .trigger("CellUp", () -> true));
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6),
                kit.command("GardenGather", 8.0),
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.firstOf("RIGHT CELL back up?", kit.when("CellUp").then(kit.command("LaunchAll")),
                        kit.atMatchSeconds(22)),
                kit.path("to RIGHT_PARK", park, 2.9)), 20);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("GardenGather start"));
        assertEquals("parks from here at once", java.util.Collections.singletonList(park), drive.followed);
    }

    /**
     * The Visualizer's form of the check, "Wait for CELL up, Otherwise park": the wait is its
     * list's last card and each outcome is a guarded list of its own. R-NoCross's GARDEN trip at
     * 15.5 s is still not begun, since its volley would leave no time to park.
     */
    @Test
    public void aTripToAWaitThatParksEitherWayIsNotBegunWhenItsVolleyLeavesNoPark() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5))
                .trigger("CellUp", () -> true));
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 15.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6),
                kit.command("GardenGather", 8.0),
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.firstOf("RIGHT CELL back up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.9,
                                kit.command("LaunchAll"), kit.path("to RIGHT_PARK", park, 2.9))),
                        kit.atMatchSeconds(22).then(kit.guarded("Timed out", park, 2.9,
                                kit.path("to RIGHT_PARK", park, 2.9))))), 20);
        assertTrue(trace.toString(), traced("no time to park after it, parking now"));
        assertFalse(log.toString(), log.contains("GardenGather start"));
        assertEquals("parks from here at once", java.util.Collections.singletonList(park), drive.followed);
    }

    /** The same Auto 2.5 s sooner: the trip goes, the CELL is up, the volley fires and the robot parks. */
    @Test
    public void aWaitThatParksEitherWayFiresWhenTheCellIsUp() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .grab("GardenGather", 5.0, () -> lasting("GardenGather", 4.5))
                .trigger("CellUp", () -> true));
        Path toGarden = line(0, 10), gardenPark = line(10, 20), back = line(10, 0), park = line(0, 40);
        now = 13.0;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to GARDEN_STAGING", toGarden, 2.0, gardenPark, 2.6),
                kit.command("GardenGather", 8.0),
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.firstOf("RIGHT CELL back up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.9,
                                kit.command("LaunchAll"), kit.path("to RIGHT_PARK", park, 2.9))),
                        kit.atMatchSeconds(22).then(kit.guarded("Timed out", park, 2.9,
                                kit.path("to RIGHT_PARK", park, 2.9))))), 20);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals(java.util.Arrays.asList(toGarden, back, park), drive.followed);
    }

    /** The CELL never comes up: the wait runs to 22 s on the match clock, nothing is fired, and the robot parks. */
    @Test
    public void aWaitThatParksEitherWayFiresNothingAtADownCell() {
        AutoKit kit = parkKeepingKit(new AutoRegistry().trigger("CellUp", () -> false));
        Path back = line(10, 0), park = line(0, 40);
        now = 19.0;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.path("to RIGHT_LAUNCH_CATCH", back, 2.0),
                kit.firstOf("RIGHT CELL back up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.9,
                                kit.command("LaunchAll"), kit.path("to RIGHT_PARK", park, 2.9))),
                        kit.atMatchSeconds(22).then(kit.guarded("Timed out", park, 2.9,
                                kit.path("to RIGHT_PARK", park, 2.9))))), 20);
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(java.util.Arrays.asList(back, park), drive.followed);
        assertEquals("parks when the wait's time is up", 22.0, drive.followedAt.get(1), 0.05);
    }

    /** The CELL comes up too late for the volley and the park: the volley is not fired, and the robot parks. */
    @Test
    public void aWaitThatParksEitherWayDoesNotFireAVolleyThatLeavesNoPark() {
        AutoKit kit = parkKeepingKit(new AutoRegistry().trigger("CellUp", () -> now >= 25.0));
        Path park = line(0, 40);
        now = 21.5;
        run(kit.guarded("If CellUp", park, 2.9,
                kit.firstOf("RIGHT CELL back up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.9,
                                kit.command("LaunchAll"), kit.path("to RIGHT_PARK", park, 2.9))),
                        kit.atMatchSeconds(26).then(kit.guarded("Timed out", park, 2.9,
                                kit.path("to RIGHT_PARK", park, 2.9))))), 20);
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(25.0, drive.followedAt.get(0), 0.05);
    }

    /**
     * A volley deeper in a block, where the look-ahead cannot see it, asks for itself: its last piece
     * out (24.5 + 4.0) and the park (2.9) end at 31.4 s, so it is not fired and the robot parks.
     */
    @Test
    public void aVolleyDeepInABlockThatWouldTakeTheParksTimeIsNotFired() {
        AutoKit kit = parkKeepingKit(new AutoRegistry().trigger("CellUp", () -> true)
                .command("SpinUp", 0.1, () -> lasting("SpinUp", 0.1)));
        Path park = line(0, 10);
        now = 24.5;
        run(kit.guarded("Auto", park, 2.9,
                kit.firstOf("RIGHT CELL up?", kit.when("CellUp").then(kit.command("SpinUp"), kit.command("LaunchAll")),
                        kit.afterMs(750)),
                kit.path("Park", park, 2.9)), 10);
        assertTrue(trace.toString(), traced("not starting LaunchAll, no time to park after it"));
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(24.6, drive.followedAt.get(0), 0.15);
    }

    /** The same check 2.5 s sooner: the volley and the park fit (29.9 s), so it fires, then parks. */
    @Test
    public void aVolleyBehindACellCheckThatFitsIsFired() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()
                .command("SpinUp", 1.0, () -> lasting("SpinUp", 20.0))
                .trigger("CellUp", () -> true));
        Path park = line(0, 10);
        now = 22.0;
        run(kit.guarded("Auto", park, 2.9,
                kit.firstOf("LEFT CELL back up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 2.9)), 10);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals("the park after the volley", 26.0, drive.followedAt.get(0), 0.05);
    }

    /** A CELL that is not up: the check times out, nothing is fired, and the robot parks. */
    @Test
    public void aCellCheckThatTimesOutFiresNothing() {
        AutoKit kit = parkKeepingKit(new AutoRegistry().trigger("CellUp", () -> false));
        Path park = line(0, 10);
        now = 15.0;
        run(kit.guarded("Auto", park, 2.9,
                kit.firstOf("LEFT CELL back up?", kit.when("CellUp").then(kit.command("LaunchAll")), kit.afterMs(750)),
                kit.path("Park", park, 2.9)), 10);
        assertFalse(log.toString(), log.contains("LaunchAll start"));
        assertEquals(15.75, drive.followedAt.get(0), 0.05);
    }

    /** On TIPS FIRST, the 4 Nov rule holds: the same volley is fired, its last piece out by 28.5 s, and the park comes after. */
    @Test
    public void tipsFirstTheVolleyComesFirstAsBefore() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()).picks(TIPS_FIRST);
        Path park = line(0, 10);
        now = 24.5;
        run(kit.guarded("Auto", park, 2.9,
                kit.command("LaunchAll"),
                kit.path("Park", park, 2.9)), 10);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertEquals("the park after the volley", 28.5, drive.followedAt.get(0), 0.05);
    }

    /** The guard off (practice) runs the trip anyway and says once that it would have parked. */
    @Test
    public void guardOffTracesWhereItWouldHaveParkedForTheVolley() {
        AutoKit kit = parkKeepingKit(new AutoRegistry()).guard(false);
        Path park = line(0, 10);
        now = 24.5;
        run(kit.guarded("Auto", park, 2.9,
                kit.command("LaunchAll"),
                kit.path("Park", park, 2.9)), 10);
        assertTrue(log.toString(), log.contains("LaunchAll NATURALLY"));
        assertTrue(trace.toString(), traced("would have parked now"));
    }

    // ------------------------------------------------------------ approaches

    /** A grab's approach that records what the kit tells it. */
    private static final class RecordingApproach implements AutoRegistry.Approach {
        final List<String> seen = new ArrayList<>();
        double lowestRemaining = Double.NaN;

        @Override public void started(Pose end) {
            seen.add(String.format(java.util.Locale.US, "started at (%.0f, %.0f)", end.x(), end.y()));
            lowestRemaining = Double.NaN;
        }

        @Override public void approaching(Pose pose, double remainingIn) {
            if (Double.isNaN(lowestRemaining) || remainingIn < lowestRemaining) lowestRemaining = remainingIn;
            if (seen.size() == 1) seen.add("approaching");
        }

        @Override public void cancel() {
            seen.add("cancelled");
        }
    }

    /**
     * The path card right before a grab card runs the grab's approach while it drives: told where the
     * path ends as it starts, then where the robot is every loop it drives. A path with no grab after
     * it runs none, and the grab itself starts the loop after the path ends, as before.
     */
    @Test
    public void aPathCardBeforeAGrabRunsTheGrabsApproachWhileItDrives() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 1.0, () -> lasting("PickFlower", 0.5), approach)
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 0.5)), () -> now).trace(trace::add);
        Path toSpot = line(0, 20), onward = line(20, 40);
        run(kit.sequence(
                kit.path("to SPOT", toSpot),
                kit.command("PickFlower", 8.0),
                kit.path("onward", onward),
                kit.command("LaunchAll")), 10);
        assertEquals(java.util.Arrays.asList("started at (20, 0)", "approaching"), approach.seen);
        // Ivy asks done() before execute(), so the last call is the loop before the path ends: one
        // fake step (a fifth of the 20 in) short; one 20 ms loop on the robot.
        assertEquals("fed every loop until the path ends", 4.0, approach.lowestRemaining, 1e-9);
        assertEquals("the pick starts when the path ends, as before", 1.0, drive.progressWhen.get("PickFlower start"), 1e-9);
    }

    /** A pair inside a firstOf row pairs too: the rows' cards are a card list like any other. */
    @Test
    public void aPathCardBeforeAGrabInsideARowRunsTheApproach() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 1.0, () -> lasting("PickFlower", 0.5), approach)
                .trigger("HiveTipped", () -> true), () -> now).trace(trace::add);
        run(kit.firstOf("Tipped?", kit.when("HiveTipped").then(
                kit.path("to SPOT", line(0, 20)),
                kit.command("PickFlower", 8.0))), 10);
        assertEquals(java.util.Arrays.asList("started at (20, 0)", "approaching"), approach.seen);
    }

    /** Only a grab right after a path gets an approach; a command between them, or no approach registered, means none. */
    @Test
    public void onlyAGrabRightAfterAPathGetsItsApproachRun() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 1.0, () -> lasting("PickFlower", 0.5), approach)
                .grab("GardenGather", 1.0, () -> lasting("GardenGather", 0.5))
                .command("SpinUp", 0.1, () -> record("SpinUp")), () -> now).trace(trace::add);
        run(kit.sequence(
                kit.path("to SPOT", line(0, 20)),
                kit.command("SpinUp"),
                kit.command("PickFlower", 8.0),
                kit.path("to GARDEN", line(20, 40)),
                kit.command("GardenGather", 8.0)), 10);
        assertTrue("nothing told the approach: " + approach.seen, approach.seen.isEmpty());
    }

    /**
     * The guard refuses the grab after the drive (it and the park no longer fit): the stick the
     * drive lowered must come back up, so the approach is cancelled, and the guard parks.
     */
    @Test
    public void aRefusedGrabCancelsTheApproachTheDriveRan() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .grab("PickFlower", 4.0, () -> lasting("PickFlower", 4.0), approach), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), park = line(10, 20);
        now = 23.5; // 6.5 s left: the 1 s drive and its park fit; the 4 s grab and the park (6 s + margin) do not
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to SPOT", toSpot, 1.0),
                kit.command("PickFlower", 8.0),
                kit.path("Park", park)), 10);
        assertEquals(java.util.Arrays.asList("started at (10, 0)", "approaching", "cancelled"), approach.seen);
        assertFalse("the grab did not start: " + log, log.contains("PickFlower start"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /**
     * Not only grabs: a plain command with an approach (LaunchAll's opens the gate on the way in,
     * mentor 4 Nov 2026) gets it run by the path card before it, and the command starts the loop
     * after the path ends, as before. Its approach is not cancelled when the command takes over.
     */
    @Test
    public void aPathCardBeforeAnyCommandWithAnApproachRunsIt() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 0.5), approach), () -> now).trace(trace::add);
        run(kit.sequence(
                kit.path("to LAUNCH", line(0, 20)),
                kit.command("LaunchAll")), 10);
        assertEquals(java.util.Arrays.asList("started at (20, 0)", "approaching"), approach.seen);
        assertEquals("the launch starts when the path ends", 1.0, drive.progressWhen.get("LaunchAll start"), 1e-9);
    }

    /**
     * The guard parks after the drive instead of starting the command it got ready for: a gate the
     * approach opened must close, so the approach is cancelled. Before 4 Nov 2026 only a refused grab
     * cancelled; a stick lowered for a pick the guard skipped stayed down.
     */
    @Test
    public void theGuardParkingBeforeTheCommandCancelsItsApproach() {
        RecordingApproach approach = new RecordingApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .command("LaunchAll", 1.0, () -> lasting("LaunchAll", 0.5), approach), () -> now).trace(trace::add);
        Path toSpot = line(0, 10), park = line(10, 20);
        now = 26.99; // the drive and the 2 s park fit as it starts; once it ends, the park no longer does
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to LAUNCH", toSpot, 0.0),
                kit.command("LaunchAll"),
                kit.path("Park", park)), 10);
        assertEquals(java.util.Arrays.asList("started at (10, 0)", "approaching", "cancelled"), approach.seen);
        assertFalse("the launch did not start: " + log, log.contains("LaunchAll start"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /** A volley's approach that opens its "gate" on the first loop it is told about, as LaunchCards' does when ready. */
    private static final class GateApproach implements AutoRegistry.Approach {
        final List<String> seen = new ArrayList<>();
        boolean open;

        @Override public void started(Pose end) {
            seen.add(String.format(java.util.Locale.US, "started at (%.0f, %.0f)", end.x(), end.y()));
        }

        @Override public void approaching(Pose pose, double remainingIn) {
            if (!open) seen.add("gate opened");
            open = true;
        }

        @Override public void cancel() {
            seen.add("cancelled");
            open = false;
        }

        @Override public boolean committed() {
            return open;
        }
    }

    /**
     * Every volley after an Auto's first sits behind a CELL check ("Wait for CELL up, then launch;
     * otherwise park"). The drive to it runs the volley's approach through the check (23 Nov 2026):
     * the launcher spins up for the path's end, and the gate may open on the way in while the CELL
     * reads up. The check then takes its trigger row and LaunchAll takes over the open gate.
     */
    @Test
    public void aPathBeforeACellCheckRunsItsVolleysApproachWhileTheCellIsUp() {
        GateApproach approach = new GateApproach();
        boolean[] up = {true};
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .volley("LaunchAll", 1.0, 0.8, () -> lasting("LaunchAll", 0.5), approach)
                .trigger("CellUp", () -> up[0]), () -> now).trace(trace::add);
        Path toSpot = line(0, 20), park = line(20, 40);
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to LAUNCH", toSpot, 1.0),
                kit.firstOf("CELL up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.0, kit.command("LaunchAll"))),
                        kit.afterMs(750).then(kit.guarded("Timed out", park, 2.0, kit.path("Park", park, 2.0))))), 10);
        assertEquals(java.util.Arrays.asList("started at (20, 0)", "gate opened"), approach.seen);
        assertTrue("the volley ran: " + log, log.contains("LaunchAll start"));
        assertTrue(trace.toString(), trace.stream().anyMatch(l -> l.contains("CellUp (gate opened on the approach)")));
    }

    /** The CELL not up on the way in: the gate stays shut, though the launcher spun up for the path's end. */
    @Test
    public void aCellCheckKeepsTheGateShutOnTheApproachWhileTheCellIsDown() {
        GateApproach approach = new GateApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .volley("LaunchAll", 1.0, 0.8, () -> lasting("LaunchAll", 0.5), approach)
                .trigger("CellUp", () -> false), () -> now).trace(trace::add);
        Path toSpot = line(0, 20), park = line(20, 40);
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to LAUNCH", toSpot, 1.0),
                kit.firstOf("CELL up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.0, kit.command("LaunchAll"))),
                        kit.afterMs(750).then(kit.guarded("Timed out", park, 2.0, kit.path("Park", park, 2.0))))), 10);
        assertEquals("spun up for the end, gate never opened, then put away",
                java.util.Arrays.asList("started at (20, 0)", "cancelled"), approach.seen);
        assertFalse("no volley at a CELL not seen up: " + log, log.contains("LaunchAll start"));
        assertEquals(java.util.Arrays.asList(toSpot, park), drive.followed);
    }

    /**
     * The gate opened on the way in with the CELL read up, then the CELL read down for a loop as the
     * check began: the pieces are on their way, so the check still takes its trigger row and the
     * volley's card finishes the feed, rather than the park closing the gate mid-volley.
     */
    @Test
    public void aGateOpenedOnTheApproachCommitsTheCheckToItsVolley() {
        GateApproach approach = new GateApproach();
        boolean[] up = {true};
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .volley("LaunchAll", 1.0, 0.8, () -> lasting("LaunchAll", 0.5), approach)
                .trigger("CellUp", () -> up[0]), () -> now).trace(trace::add);
        Path toSpot = line(0, 20), park = line(20, 40);
        kit.watchPaths(new AutoKit.PathWatcher() {
            @Override public void pathStarted(Path path) { }
            @Override public void pathEnded(Path path) { up[0] = false; }
        });
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to LAUNCH", toSpot, 1.0),
                kit.firstOf("CELL up?",
                        kit.when("CellUp").then(kit.guarded("If CellUp", park, 2.0, kit.command("LaunchAll"))),
                        kit.afterMs(750).then(kit.guarded("Timed out", park, 2.0, kit.path("Park", park, 2.0))))), 10);
        assertEquals(java.util.Arrays.asList("started at (20, 0)", "gate opened"), approach.seen);
        assertTrue("the volley ran: " + log, log.contains("LaunchAll start"));
    }

    /** A check on a "since" trigger (Tip: since the wait began) is not run through: it means nothing on the drive in. */
    @Test
    public void aCheckOnASinceTriggerRunsNoApproach() {
        GateApproach approach = new GateApproach();
        AutoKit kit = new AutoKit(drive, new AutoRegistry()
                .volley("LaunchAll", 1.0, 0.8, () -> lasting("LaunchAll", 0.5), approach)
                .triggerSince("Tip", () -> () -> true), () -> now).trace(trace::add);
        Path toSpot = line(0, 20), park = line(20, 40);
        run(kit.guarded("Auto", park, 2.0,
                kit.path("to LAUNCH", toSpot, 1.0),
                kit.firstOf("TIP?",
                        kit.when("Tip").then(kit.guarded("If Tip", park, 2.0, kit.command("LaunchAll"))),
                        kit.afterMs(750).then(kit.guarded("Timed out", park, 2.0, kit.path("Park", park, 2.0))))), 10);
        assertTrue("nothing told the approach: " + approach.seen, approach.seen.isEmpty());
        assertTrue("the volley ran as before: " + log, log.contains("LaunchAll start"));
    }

    /**
     * #142, inside a block: L-Quals runs most of its Auto as the cards of one firstOf row. A path in
     * the row that is driving at the deadline runs to its end; the row's next path, which would
     * start after the deadline, does not start; the guard parks from where the first one ended.
     */
    @Test
    public void guardNeverCutsAPathInsideABlockAndStartsNoPathThereAfterTheDeadline() {
        Path leg = line(0, 20);
        Path next = line(20, 40);
        Path park = line(20, 30);
        drive.stepPerLoop = 0.01; // a path takes 2 s (100 loops)
        double deadline = AutoKit.AUTO_LENGTH_S - (2.0 + AutoKit.GUARD_MARGIN_S); // 27.0 s
        now = deadline - 1; // the leg starts with 1 s in hand and runs 1 s past the deadline
        tipped = true;
        run(kit.guarded("Auto", park, 2.0,
                kit.firstOf("Left CELL up?",
                        kit.when("HiveTipped").then(
                                kit.path("Leg", leg),
                                kit.path("Next", next),
                                kit.command("ShootAll")),
                        kit.afterMs(7000)),
                kit.path("Park", park)), 10);
        assertEquals("the leg, then the park; never the row's next path", java.util.Arrays.asList(leg, park), drive.followed);
        assertEquals("the park starts when the leg ends", deadline + 1, drive.followedAt.get(1), 0.1);
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("not starting Next")));
        assertFalse("the row's command is skipped: " + log, log.contains("ShootAll"));
    }

    /** #142, inside a block: a wait in a row's cards is cut at the deadline, as at the top level. */
    @Test
    public void guardCutsAWaitInsideABlockAtTheDeadline() {
        Path park = line(0, 10);
        double deadline = AutoKit.AUTO_LENGTH_S - (2.0 + AutoKit.GUARD_MARGIN_S); // 27.0 s
        now = deadline - 5;
        tipped = true;
        run(kit.guarded("Auto", park, 2.0,
                kit.firstOf("Tipped?",
                        kit.when("HiveTipped").then(
                                kit.firstOf("Catch", kit.when("IntakeFull"), kit.afterMs(10000)),
                                kit.command("ShootAll")),
                        kit.afterMs(7000)),
                kit.path("Park", park)), 10);
        assertTrue(trace.toString(), trace.stream().anyMatch(t -> t.endsWith("cutting card short")));
        assertEquals(java.util.Collections.singletonList(park), drive.followed);
        assertEquals("the park starts at the deadline", deadline, drive.followedAt.get(0), 0.03);
        assertFalse(log.toString(), log.contains("ShootAll"));
    }

    @Test
    public void guardNeverCutsTheParkCardShort() {
        Path park = line(0, 10);
        drive.stepPerLoop = 0.001; // a park that would take 20 s
        now = 27; // 3 s left; park needs 2.5 s
        run(kit.guarded("If tipped", park, 2.0, kit.path("Park", park)), 25);
        assertTrue(trace.toString(), trace.stream().noneMatch(t -> t.contains("park needs")));
        assertEquals(1, drive.followed.size());
    }

    @Test
    public void guardRunsEveryCardWhenThereIsTime() {
        Path park = line(0, 10);
        run(kit.guarded("If tipped", park, 2.0, kit.command("ShootAll"), kit.command("SpinUp"),
                kit.path("Park", park)), 5);
        assertEquals("[ShootAll, SpinUp]", log.toString());
        assertEquals(1, drive.followed.size());
    }

    // ----------------------------------------------------------- go-to

    // ----------------------------------------------------------- routine

    // ----------------------------------------------------------- registry

    @Test
    public void registryNamesEveryMissingNameAtOnce() {
        AutoRegistry registry = new AutoRegistry().command("ShootAll", 1.0, () -> record("ShootAll"));
        try {
            registry.requireAll(new String[] {"ShootAll", "SpinUp"}, new String[] {"HiveTipped"});
            fail();
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("command SpinUp, trigger HiveTipped"));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void registryRefusesADuplicateName() {
        new AutoRegistry().command("A", 1.0, () -> record("A")).command("A", 1.0, () -> record("A"));
    }

    @Test
    public void aCommandThatNeverFinishesIsCutOffAtItsTimeout() {
        AutoRegistry registry = new AutoRegistry().command("Stuck", 3.0, () -> Commands.waitUntil(() -> false));
        AutoKit stuck = new AutoKit(drive, registry, () -> now).trace(trace::add);
        run(stuck.command("Stuck", 2.0), 10);
        assertTrue(trace.toString(), trace.contains("command Stuck timed out after 2.0 s"));
        assertEquals(2.0, now, 0.05);
    }

    @Test
    public void aCommandWithoutATimeoutGetsFiveSeconds() {
        AutoRegistry registry = new AutoRegistry().command("Stuck", 3.0, () -> Commands.waitUntil(() -> false));
        AutoKit stuck = new AutoKit(drive, registry, () -> now).trace(trace::add);
        run(stuck.command("Stuck"), 10);
        assertEquals(AutoKit.DEFAULT_TIMEOUT_S, now, 0.05);
    }

    @Test
    public void aCommandThatFinishesIsNotReportedAsTimedOut() {
        run(kit.command("ShootAll", 2.0), 5);
        assertEquals(java.util.Collections.singletonList("ShootAll"), log);
        assertTrue(trace.toString(), trace.stream().noneMatch(line -> line.contains("timed out")));
    }

    @Test
    public void theRegistryDescribesItselfForTheEditor() {
        String json = new AutoRegistry()
                .command("LaunchAll", 3.0, () -> record("LaunchAll"))
                .command("IntakeOn", 0.2, () -> record("IntakeOn"))
                .trigger("IntakeFull", () -> full)
                .describe();
        assertEquals("{\n  \"commands\": [\n"
                + "    {\"name\": \"LaunchAll\", \"typicalS\": 3.0},\n"
                + "    {\"name\": \"IntakeOn\", \"typicalS\": 0.2}\n  ],\n"
                + "  \"triggers\": [\n    \"IntakeFull\"\n  ]\n}\n", json);
    }

    // ----------------------------------------------------------- geometry

    // ----------------------------------------------------------- fake

    /** Moves {@link #stepPerLoop} of the current path each loop; the pose follows the path. */
    private final class FakeDrive implements AutoDrive {
        double stepPerLoop = 0.2;
        double capProgress = 1.0;
        boolean referenced = true;
        final List<Path> followed = new ArrayList<>();
        final List<Double> followedAt = new ArrayList<>();
        final java.util.Map<String, Double> progressWhen = new java.util.HashMap<>();
        private Path current;
        private double progress = 1;
        private Pose pose = new Pose(0, 0, 0);

        void tick() {
            if (current == null) return;
            if (progress < capProgress) progress = Math.min(capProgress, progress + stepPerLoop);
            pose = current.get(Math.min(1, progress));
            for (String name : log) progressWhen.putIfAbsent(name, progress);
        }

        @Override public void follow(Path path) {
            current = path;
            progress = 0;
            followed.add(path);
            followedAt.add(now);
        }

        @Override public boolean pathDone() {
            return current == null || progress >= capProgress;
        }

        @Override public Pose pose() {
            return pose;
        }

        @Override public boolean poseReferenced() {
            return referenced;
        }

        @Override public void hold(Pose pose) {
            current = null;
        }
    }
}
