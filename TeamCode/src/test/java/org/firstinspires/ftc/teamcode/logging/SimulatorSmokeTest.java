package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.opmodes.FlowerPicker;
import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RClockwiseAuto;
import org.firstinspires.ftc.teamcode.opmodes.auto.generated.RSoloAuto;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

/**
 * The simulator still runs master's Autos: one seed of R-Solo on the real robot, the way the
 * Visualizer's Save & Simulate runs a saved Auto ({@link SimRunTest}). It checks that the run starts,
 * finishes and moves the robot, not how well the Auto scores: points are for the simulated log to
 * show, never to fail a merge (mentor decision, 31 Oct 2026). The simulator's other tests are opt-in,
 * so master's CI stays fast.
 */
public class SimulatorSmokeTest {

    @Test
    public void rSoloRunsOnTheRealRobot() throws Exception {
        File log = new File(TeamCodeDir.simLogs(), "smoke-r-solo.wpilog");
        AutoSim.Result r = new AutoSim(RSoloAuto.class, Alliance.RED, 1)
                .design(AutoStudyTest.designs().get(RobotDesign.REAL)).write(log);
        assertTrue(r.toString(), log.length() > 0);
        assertFalse(r.toString(), r.robots.isEmpty());
        assertTrue(r.toString(), r.robots.get(0).leave);

        // The match layout's 3D tabs draw the HIVE from the match log's keys: the simulator writes the
        // same ones, and R-Solo TIPs, so its rockers move.
        WpiLogReader reader = new WpiLogReader(Files.readAllBytes(log.toPath()));
        assertEquals(1, reader.entry(HiveComponents.STRUCTURE_KEY).records.size());
        assertTrue("the HIVE never moved", reader.entry(HiveComponents.KEY).records.size() > 1);
    }
    /**
     * A feed that has started runs past its readiness timeout. It needs two full loads, so it pins the FLOWER pick
     * to MASTER's one long dwell: the simulator's pick takes what arrives within the routine's dwell, and FAST's
     * shorter one (the default since 1 Dec 2026) can bring back fewer than four, which says nothing about feeds.
     */
    @Test
    public void activeFeedOutlivesItsReadinessTimeout() throws Exception {
        FlowerPicker.Routine was = FlowerPicker.routine;
        FlowerPicker.routine = FlowerPicker.Routine.MASTER;
        try {
            File log = new File(TeamCodeDir.simLogs(), "smoke-feed.wpilog");
            AutoSim.Result result = new AutoSim(RClockwiseAuto.class, Alliance.RED, 1)
                    .design(AutoStudyTest.designs().get(RobotDesign.REAL_LOCKED)).write(log);
            assertTrue("Both preload and wallflower feeds must finish: " + result,
                    result.robots.get(0).launched >= 8);
            assertFalse(result.robots.get(0).timeline.toString(), result.robots.get(0).timeline.stream()
                    .anyMatch(line -> line.contains("LaunchAll timed out after 1.0 s")));
        } finally {
            FlowerPicker.routine = was;
        }
    }

}
