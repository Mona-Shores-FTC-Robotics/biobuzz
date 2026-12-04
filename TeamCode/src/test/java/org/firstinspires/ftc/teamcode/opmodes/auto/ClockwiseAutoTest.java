package org.firstinspires.ftc.teamcode.opmodes.auto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.autokit.AutoDrive;
import org.firstinspires.ftc.teamcode.autokit.AutoKit;
import org.firstinspires.ftc.teamcode.autokit.AutoOption;
import org.firstinspires.ftc.teamcode.autokit.AutoRegistry;
import org.firstinspires.ftc.teamcode.localization.AutoLaunchSpots;
import org.firstinspires.ftc.teamcode.localization.TeamSpot;
import org.firstinspires.ftc.teamcode.localization.generated.TeamSpots;
import org.firstinspires.ftc.teamcode.opmodes.auto.generated.LClockwiseAuto;
import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RClockwiseAuto;
import org.firstinspires.ftc.teamcode.util.FieldFrame;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Clockwise pair's stops (each robot with one human NECTAR since 28 Nov 2026), as the generated Autos run them: which row each takes and what it
 * does then. Control flow only: every drive takes half a second and every command three, so the
 * times here are not the field's (the simulator has those, {@code TeamCode/autos/clockwise.md}).
 */
public class ClockwiseAutoTest {
    private double now;
    /** When the LEFT CELL is seen up (TIP 1), and when it goes down and the RIGHT comes up (TIP 2). */
    private double firstTip = 5;
    private double secondTip = 12;
    private boolean feeding;
    /** When the human player's NECTAR is in the lane (NectarIn); never unless a test rolls it. */
    private double nectarAt = Double.POSITIVE_INFINITY;
    /** Where the robot stood, along the field's y, when its first LaunchAll began. */
    private double launchedFromY = Double.NaN;
    /** Where each LaunchAll began, in order. */
    private final List<Pose> launchedFrom = new ArrayList<>();
    private final List<String> actions = new ArrayList<>();
    private final Map<String, Double> startedAt = new HashMap<>();
    private final List<String> trace = new ArrayList<>();
    private final Map<String, Integer> choices = new HashMap<>();
    private FakeDrive drive;

    @Before public void reset() {
        Scheduler.reset();
        drive = new FakeDrive();
    }

    private Command lasting(String name, double seconds) {
        double[] began = new double[1];
        return new CommandBuilder()
                .setStart(() -> {
                    began[0] = now;
                    actions.add(name);
                    startedAt.putIfAbsent(name, now);
                    feeding = name.equals("LaunchAll") || name.equals("LaunchAllAimed");
                    if (feeding && Double.isNaN(launchedFromY)) launchedFromY = drive.pose.y();
                    if (feeding) launchedFrom.add(drive.pose);
                })
                .setDone(() -> now - began[0] >= seconds)
                .setEnd(end -> feeding = false);
    }

    private AutoKit kit() {
        AutoRegistry registry = new AutoRegistry().holdTimeLimitsWhile(() -> feeding)
                .command("SpinUp", 0, () -> lasting("SpinUp", 0))
                .command("LaunchAll", 3, () -> lasting("LaunchAll", 3))
                .command("PickFlower", 3, () -> lasting("PickFlower", 3))
                .command("GardenGather", 3, () -> lasting("GardenGather", 3))
                .parkedVolley("LaunchAllAimed", 3, 3, () -> lasting("LaunchAllAimed", 3))
                .command("LaunchOneAimed", 1, () -> lasting("LaunchOneAimed", 1))
                .command("CallNectar", 0, () -> lasting("CallNectar", 0))
                // The intake running for the rolled NECTAR: never ends by itself, a wait ends it.
                .command("CatchNectar", 2, () -> lasting("CatchNectar", Double.POSITIVE_INFINITY))
                .trigger("NectarIn", () -> now >= nectarAt)
                .trigger("LeftCellUp", () -> now >= firstTip && now < secondTip)
                .trigger("RightCellUp", () -> now >= secondTip + 0.7)
                // The CELL at the robot's end, last seen up: this fake camera always sees, so it is that CELL's state.
                .trigger("CellLastSeenUp", () -> drive.pose.y() >= FieldFrame.FIELD_CENTRE_INCHES
                        ? now >= firstTip && now < secondTip : now >= secondTip + 0.7)
                .trigger("Always", () -> true);
        return new AutoKit(drive, registry, () -> now).trace(trace::add).picks(new AutoKit.Picks() {
            // Nothing picked unless a test picks it. The pair has no Endgame row, so it always runs TIPS FIRST.
            // NECTAR ON unless a test turns it off: most of these tests are about the human player's NECTAR.
                    @Override public int choice(String option) {
                        if (option.equals(AutoOption.NECTAR)) return choices.getOrDefault(option, AutoOption.NECTAR_ON_INDEX);
                        return choices.getOrDefault(option, -1);
                    }
            @Override public double seconds(String option) { return Double.NaN; }
        });
    }

    private void run(Command command) {
        command.schedule();
        for (int i = 0; i < 1800 && command.isScheduled(); i++) {
            Scheduler.execute();
            now += 0.02;
        }
        assertFalse("Still running: " + trace, command.isScheduled());
    }

    private long count(String name) {
        return actions.stream().filter(name::equals).count();
    }

    /** R's park, RIGHT_PARK. */
    private void parked(double y) {
        parked(14.5, y);
    }

    /** L's park, LEFT_AIMED_PARK: turned at the LEFT CELL so its camera sees it, deeper in the LOADING ZONE. */
    private void parkedLeft() {
        parked(13.0, 119.0);
    }

    private void parked(double x, double y) {
        assertEquals(x, drive.pose.x(), .01);
        assertEquals(y, drive.pose.y(), .01);
        assertTrue("parked after AUTO: " + now, now < 30);
    }

    private static final String CROSS = "path BACKWARD under the HIVE from the scoring FLOWER to RIGHT_AUTO_FIX_TIP";

    // ---- R-Clockwise -------------------------------------------------------------------------

    /**
     * The normal plan with time to spare (always TIPS FIRST: the pair has no Endgame row): the preloads at RIGHT, the
     * WALL FLOWER load at LEFT turret-aimed from NECTAR_LEFT_CATCH, the SCORING FLOWER, from which R backs straight under
     * the HIVE without looking, fires at RIGHT and parks on RIGHT_PARK once L is up the outside lane (26.0 s).
     */
    @Test public void rightShootsThreeVolleysAndParksRightWhenThereIsTime() {
        run(RClockwiseAuto.build(kit(), false));
        assertEquals("the preloads and the RIGHT volley", 2, count("LaunchAll"));
        assertEquals("the WALL FLOWER load at LEFT", 1, count("LaunchAllAimed"));
        assertEquals(2, count("PickFlower"));
        assertEquals(0, count("GardenGather"));
        assertEquals("it called the NECTAR", 1, count("CallNectar"));
        assertEquals("no NECTAR came", 0, count("LaunchOneAimed"));
        assertTrue("it crossed under the HIVE: " + trace, trace.contains(CROSS));
        assertTrue("not before L is up the lane: " + drive.parkAt, drive.parkAt >= 26.0);
        parked(96.0);
    }

    /**
     * NECTAR OFF, the INIT default (POLLEN only): no light, no hold, no NECTAR shot; R still fires its WALL FLOWER
     * load turret-aimed from NECTAR_LEFT_CATCH, takes the SCORING FLOWER, crosses and parks.
     */
    @Test public void rightRunsPollenOnlyWithNectarOff() {
        choices.put(AutoOption.NECTAR, -1);
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(0, count("CallNectar"));
        assertEquals(0, count("CatchNectar"));
        assertEquals(0, count("LaunchOneAimed"));
        assertEquals("the preloads and the RIGHT volley", 2, count("LaunchAll"));
        assertEquals("the WALL FLOWER load at LEFT", 1, count("LaunchAllAimed"));
        assertEquals(2, count("PickFlower"));
        assertTrue("it crossed under the HIVE: " + trace, trace.contains(CROSS));
        parked(96.0);
    }

    /** NECTAR OFF: L fires its load at RIGHT from NECTAR_RIGHT_CATCH with no light and no hold, then parks. */
    @Test public void leftRunsPollenOnlyWithNectarOff() {
        choices.put(AutoOption.NECTAR, -1);
        nectarAt = 20;
        run(LClockwiseAuto.build(kit(), false));
        assertEquals(0, count("CallNectar"));
        assertEquals(0, count("CatchNectar"));
        assertEquals(0, count("LaunchOneAimed"));
        assertEquals(1, count("LaunchAll"));
        assertEquals(1, count("LaunchAllAimed"));
        parkedLeft();
    }

    /** The human player's NECTAR comes in while LEFT is still up: R fires it at LEFT before the SCORING FLOWER. */
    @Test public void rightFiresTheNectarAtLeftWhenItComesIn() {
        firstTip = 5;
        secondTip = 20;
        nectarAt = 14;
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(1, count("LaunchOneAimed"));
        assertTrue("after the aimed volley: " + startedAt, startedAt.get("LaunchOneAimed") > startedAt.get("LaunchAllAimed"));
        assertEquals(2, count("PickFlower"));
        parked(96.0);
    }

    /** The NECTAR never comes: the hold ends at 16.2 s and R goes on to the SCORING FLOWER with nothing lost. */
    @Test public void rightGivesUpOnTheNectarAt16() {
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(0, count("LaunchOneAimed"));
        assertTrue(trace.toString(), trace.contains("path to SCORING_FLOWER_STAGING"));
        assertTrue("the SCORING FLOWER after the hold: " + actions, actions.lastIndexOf("PickFlower") > actions.indexOf("CatchNectar"));
    }

    /**
     * TIP 2 never comes: R has crossed blind, so it waits at RIGHT_AUTO_FIX_TIP for RIGHT until 25.5 s
     * and then parks with its load. (L's park shot is what finishes TIP 2 then.)
     */
    @Test public void rightParksWithItsLoadAtTheRightEndWhenRightNeverComesUp() {
        secondTip = Double.POSITIVE_INFINITY;
        run(RClockwiseAuto.build(kit(), false));
        assertTrue(trace.toString(), trace.contains(CROSS));
        assertEquals("the preloads", 1, count("LaunchAll"));
        assertEquals("the first load", 1, count("LaunchAllAimed"));
        assertTrue("not before 25.5 s: " + drive.parkAt, drive.parkAt >= 25.5);
        parked(96.0);
    }

    @Test public void rightTakesTheGardenWhenPicked() {
        choices.put("Pickup", 1);
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(1, count("GardenGather"));
        assertEquals("only the SCORING FLOWER", 1, count("PickFlower"));
        assertTrue(trace.toString(), trace.contains("path outside lane BACKWARD from the GARDEN to NECTAR_LEFT_CATCH"));
        assertFalse(trace.toString(), trace.contains("path to WALL_FLOWER_STAGING"));
        parked(96.0);
    }

    /** R2 "no": LEFT is not up by 15.5 s, so R moves to its hold, keeps its load (LEFT never comes up) and parks after L has passed. */
    @Test public void rightParksWithItsLoadWhenLeftNeverComesUp() {
        firstTip = secondTip = Double.POSITIVE_INFINITY;
        run(RClockwiseAuto.build(kit(), false));
        assertEquals("the preloads only", 1, count("LaunchAll"));
        assertEquals(0, count("LaunchAllAimed"));
        assertEquals(1, count("PickFlower"));
        assertTrue(trace.toString(), trace.contains("path NECTAR_LEFT_CATCH to LEFT_CLOCKWISE_HOLD"));
        assertTrue("not before L has passed: " + drive.parkAt, drive.parkAt >= 26.8);
        parked(96.0);
    }

    /** R2 "no", then L's rescue tips LEFT up late: R fires its load at LEFT from the hold, then parks. */
    @Test public void rightFiresAtLeftFromTheHoldWhenLeftComesUpLate() {
        firstTip = 18;
        secondTip = Double.POSITIVE_INFINITY;
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(1, count("LaunchAllAimed"));
        assertTrue("from the hold, after 15.5 s: " + startedAt, startedAt.get("LaunchAllAimed") >= 18);
        parked(96.0);
    }

    /** After a late first LEFT volley there is no time for the SCORING FLOWER: R parks from the catch spot. */
    @Test public void rightSkipsTheScoringFlowerAfter17_6() {
        firstTip = 15.0;
        secondTip = Double.POSITIVE_INFINITY;
        run(RClockwiseAuto.build(kit(), false));
        assertEquals(1, count("LaunchAllAimed"));
        assertEquals("the WALL FLOWER only", 1, count("PickFlower"));
        assertTrue(trace.toString(), trace.contains("path catch park to RIGHT_PARK"));
        parked(96.0);
    }

    // ---- L-Clockwise -------------------------------------------------------------------------

    @Test public void leftShootsAtLeftThenGathersAndShootsAtRightAndLeaves() {
        run(LClockwiseAuto.build(kit(), false));
        assertEquals(1, count("LaunchAll"));
        assertEquals("the GARDEN load at RIGHT, from NECTAR_RIGHT_CATCH", 1, count("LaunchAllAimed"));
        assertFalse(trace.toString(), trace.contains("path under the HIVE to RIGHT_AUTO_FIX_TIP"));
        assertEquals(1, count("GardenGather"));
        assertEquals(1, count("CallNectar"));
        assertTrue("it waited for TIP 1", startedAt.get("LaunchAll") >= firstTip);
        assertTrue("not before R has left the scoring FLOWER: " + drive.parkAt, drive.parkAt >= 22.7);
        parkedLeft();
    }

    /** L's NECTAR comes in with RIGHT still up: L fires it at RIGHT, then parks. */
    @Test public void leftFiresTheNectarAtRightWhenItComesIn() {
        nectarAt = 20;
        run(LClockwiseAuto.build(kit(), false));
        assertEquals(1, count("LaunchOneAimed"));
        parkedLeft();
    }

    /**
     * L1 "no": LEFT is not up by T1. A CELL is scored only from its own end, so L crosses under the HIVE and
     * shoots its preloads at RIGHT from the right end. There is no time for a pickup after that: it waits for R
     * to park from the left spot, then parks.
     */
    @Test public void leftCrossesAndShootsAtRightFromTheRightEndWhenLeftIsNotUp() {
        firstTip = secondTip = Double.POSITIVE_INFINITY;
        run(LClockwiseAuto.build(kit(), false));
        assertTrue(trace.toString(), trace.contains("path under the HIVE to RIGHT_AUTO_FIX_TIP"));
        assertEquals("the preloads only", 1, count("LaunchAll"));
        assertTrue("not before T1, and only after the crossing", startedAt.get("LaunchAll") >= 9.5 + 0.5);
        assertTrue("it shot from the RIGHT end of the field: " + launchedFromY, launchedFromY < 70.75);
        assertEquals(0, count("GardenGather"));
        assertEquals(0, count("PickFlower"));
        assertTrue("not before TLr: " + drive.parkAt, drive.parkAt >= 22.5);
        parkedLeft();
    }

    @Test public void leftTakesTheWallFlowerWhenPickedAndWaitsForRToPass() {
        choices.put("Pickup", 1);
        run(LClockwiseAuto.build(kit(), false));
        assertEquals(1, count("PickFlower"));
        assertEquals(0, count("GardenGather"));
        assertTrue("not before TF: " + startedAt.get("PickFlower"), startedAt.get("PickFlower") >= 14.0);
        parkedLeft();
    }

    /**
     * L2 "no": RIGHT is not up by T4 (22 s), so L parks on LEFT_AIMED_PARK and, LEFT being still up, fires its
     * load at LEFT from there with the turret (LaunchAllAimed) to finish TIP 2. It waited facing the HIVE, so it
     * first makes its turn to the catch heading (0.3 s on the robot, a path's 0.5 s here), where the park was drawn
     * from, and then parks at once.
     */
    @Test public void leftParksAndFiresAtLeftFromItsParkWhenRightIsNotUpByT4() {
        secondTip = 25;
        run(LClockwiseAuto.build(kit(), false));
        assertEquals("the preloads only", 1, count("LaunchAll"));
        assertEquals("the park shot", 1, count("LaunchAllAimed"));
        assertTrue("after the turn, then at once: " + drive.parkAt, drive.parkAt >= 22.0 && drive.parkAt < 23.0);
        assertTrue("after the park: " + startedAt.get("LaunchAllAimed"), startedAt.get("LaunchAllAimed") > drive.parkAt);
        parkedLeft();
    }

    // ---- the launch spots are the Autos' own -----------------------------------------------

    private void shotFrom(int volley, String name, Pose spot) {
        Pose from = launchedFrom.get(volley);
        assertEquals(name + " x", spot.x(), from.x(), 0.05);
        assertEquals(name + " y", spot.y(), from.y(), 0.05);
    }

    private void shotFrom(int volley, AutoLaunchSpots.Spot spot) {
        shotFrom(volley, spot.name(), spot.red);
    }

    private void shotFrom(int volley, TeamSpot spot) {
        shotFrom(volley, spot.name, spot.pose());
    }

    private void again() {
        reset();
        launchedFrom.clear();
        actions.clear();
        trace.clear();
        startedAt.clear();
        now = 0;
    }

    /**
     * Every volley of the pair is from a start, an Auto launch spot ({@link AutoLaunchSpots}) or, turret-aimed, a NECTAR
     * catch spot. R fires its preloads from the right HIVE spot, moving up to it as it spins up, its second load from
     * NECTAR_LEFT_CATCH, and after crossing under the HIVE from the fix-TIP spot straight below the lane; L moves up to the
     * left HIVE spot and fires its second load from NECTAR_RIGHT_CATCH.
     */
    @Test public void everyVolleyIsFromAStartOrAnAutoLaunchSpot() {
        run(RClockwiseAuto.build(kit(), false));
        shotFrom(0, AutoLaunchSpots.Spot.RIGHT_AUTO_HIVE);
        shotFrom(1, TeamSpots.NECTAR_LEFT_CATCH);
        shotFrom(2, AutoLaunchSpots.Spot.RIGHT_AUTO_FIX_TIP);
        again();
        run(LClockwiseAuto.build(kit(), false));
        shotFrom(0, AutoLaunchSpots.Spot.LEFT_AUTO_HIVE);
        shotFrom(1, TeamSpots.NECTAR_RIGHT_CATCH);
    }

    @Test public void theRescueVolleysAreFromTheirSpotsToo() {
        firstTip = 18;
        secondTip = Double.POSITIVE_INFINITY;
        run(RClockwiseAuto.build(kit(), false));
        shotFrom(1, "LEFT_CLOCKWISE_HOLD", new Pose(58.5, 120.45, Math.toRadians(205)));
        again();
        firstTip = secondTip = Double.POSITIVE_INFINITY;
        run(LClockwiseAuto.build(kit(), false));
        shotFrom(0, AutoLaunchSpots.Spot.RIGHT_AUTO_FIX_TIP);
    }

    // ---- both alliances ----------------------------------------------------------------------

    /** Blue's side is red's turned half a turn about the field's centre: the parks turn with it. */
    @Test public void bothBuildForBlueAndParkOnBluesSpots() {
        run(RClockwiseAuto.build(kit(), true));
        assertEquals(141.5 - 14.5, drive.pose.x(), .01);
        assertEquals(141.5 - 96.0, drive.pose.y(), .01);
    }

    /**
     * The whole INIT menu: the pickup on each, and L's one time (the wait for TIP 1). No Endgame row: the pair always
     * runs TIPS FIRST (mentor, 28 Nov 2026), and R has no Priority route or partner wait of its own any more.
     */
    @Test public void theMenusAreThePickupAndLsOneTime() {
        assertEquals(1, RClockwiseAuto.OPTIONS.length);
        assertEquals("Pickup", RClockwiseAuto.OPTIONS[0].name);
        assertEquals("[WALL_FLOWER, GARDEN]", RClockwiseAuto.OPTIONS[0].choices.toString());
        AutoOption[] r = new RClockwiseAutoOpMode().menu();
        assertEquals(2, r.length);
        assertEquals("Pickup", r[0].name);
        // Each takes a human NECTAR, so the kit adds the NECTAR row, OFF first (POLLEN only, the default).
        assertEquals(AutoOption.NECTAR, r[1].name);
        assertEquals("[OFF, ON]", r[1].choices.toString());
        AutoOption[] l = new LClockwiseAutoOpMode().menu();
        assertEquals(3, l.length);
        assertEquals(AutoOption.NECTAR, l[2].name);
        assertEquals(AutoOption.Kind.MATCH_SECONDS, l[0].kind);
        assertEquals("Pickup", l[1].name);
        // R on its first pickup needs L on L's first: the two lists pair in order.
        assertEquals("[GARDEN, WALL_FLOWER]", l[1].choices.toString());
    }

    private final class FakeDrive implements AutoDrive {
        Pose pose = RClockwiseAuto.startPose(false);
        double doneAt;
        double parkAt = -1;
        /** A spot the robot reaches no sooner than a time: the field's drive, where a test needs it. */
        private double lateX = Double.NaN, lateY, lateAt;

        void arriveAt(double x, double y, double at) {
            lateX = x;
            lateY = y;
            lateAt = at;
        }

        @Override public void follow(Path path) {
            pose = path.endPose();
            // RIGHT_PARK (x 14.5) or L's LEFT_AIMED_PARK (x 13.0), on either alliance's side.
            if (Math.abs(pose.x() - 14.5) < .01 || Math.abs(pose.x() - 127) < .01
                    || Math.abs(pose.x() - 13.0) < .01 || Math.abs(pose.x() - 128.5) < .01) parkAt = now;
            doneAt = now + 0.5;
            if (Math.abs(pose.x() - lateX) < .01 && Math.abs(pose.y() - lateY) < .01) doneAt = Math.max(doneAt, lateAt);
        }
        @Override public boolean pathDone() { return now >= doneAt; }
        @Override public Pose pose() { return pose; }
        @Override public boolean poseReferenced() { return true; }
        @Override public void hold(Pose p) { pose = p; }
    }
}
