package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import org.firstinspires.ftc.teamcode.SimRobotDifferences;
import org.firstinspires.ftc.teamcode.hardware.RobotIdentity;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The simulator's step times against a match log, card by card: the R-Solo-3TIP draft exactly as 20245 ran it on
 * 9 Dec 2026 ({@link RSolo3TIPAsRunAuto}; logs/2026-12-09-20245-RC, 2026-12-09_00-04-24, read with
 * {@code tools/pull-logs/read_logs.py steps}), on 20245's design and {@code RobotDifferences} lines, best case.
 *
 * <p>Before 9 Dec 2026 the simulator reached this Auto's RIGHT CELL check 6.6 s before the robot did (19.9 s
 * against 26.5 s). Where the time was, step by step (simulated, logged):
 * <ul>
 *   <li>the super FLOWER pick, 2.4 against 6.1 s: a plain pick with the launcher streaming, where the robot pushes
 *       in, opens its gate at contact and stays until its eight are counted or the shots stop;</li>
 *   <li>the GARDEN gather, 2.0 against 3.1 s: its press onto the side wall and its dwell each ended the tick they
 *       began;</li>
 *   <li>the WALL FLOWER pick, 2.1 against 3.1 s: no second push (FAST_PLUS), no stall wait;</li>
 *   <li>the three long drives, 0.7 s together;</li>
 *   <li>the preload volley, right by accident: a 1.0 s spin-up for the robot's 0.55, and no tail on a volley
 *       whose counter missed a ball.</li>
 * </ul>
 *
 * <p>Two of the logged lengths are not what the simulator's best case should give, and the table says what it
 * should instead: the logged preload volley counted two of its four and so ended on the gate beam (2.71 s; the
 * three of 20245's preload volleys that counted all four that week took 1.87, 2.00 and 2.21 s), and the logged
 * super pick waited 0.55 s for the turret (it now aims on the drive in, {@code SuperFlowerPick.PRE_AIM_WITHIN_IN})
 * and sat out 1.5 s of quiet after a count of seven ({@code FlowerVolley.quietEndMs} is 800 since, and the best
 * case counts all eight).
 *
 * <p>Opt-in, by a switch of its own ({@code BIOBUZZ_SIM_STEP_TIMES=1}, with {@code --tests '*SimStepTimesTest*'}):
 * it applies a robot's {@code RobotDifferences} lines, which are not undone, so it must not share a JVM run with
 * any test on the shared values, the other opt-in simulator checks included. {@code BIOBUZZ_SIM_STEP_ROBOT=19429}
 * prints the same table on 19429's design and lines without judging it (the log is 20245's).
 */
public class SimStepTimesTest {

    /** {card, logged start s, logged length s, the length expected here s, tolerance s}. */
    private static final Object[][] STEPS = {
            {"command LaunchAllAimed", 0.0, 2.71, 2.03, 0.30},
            {"path to WALL_FLOWER_STAGING", 2.71, 2.05, 2.05, 0.35},
            {"command PickFlower", 4.76, 3.14, 3.14, 0.35},
            {"path WALL_FLOWER to SCORING_FLOWER_STAGING", 7.90, 3.05, 3.05, 0.35},
            {"command PickFlowerLaunch", 10.98, 6.14, 4.03, 0.40},
            {"path SCORING_FLOWER_STAGING to SOLO_GARDEN_WALL (along the wall lane)", 17.12, 4.64, 4.64, 0.40},
            {"command GardenGather", 21.76, 3.11, 3.11, 0.35},
            {"path GARDEN to NECTAR_RIGHT_CATCH", 24.87, 1.66, 1.66, 0.35},
    };

    /** The card whose start is the comparison's end: the RIGHT CELL check, at 26.53 s in the log. */
    private static final String LAST = "wait RIGHT up? (TIP 2 in), facing the HIVE";
    /** When that check should start here: the log's 26.53 s less the two steps' named differences (0.68 and 2.11 s). */
    private static final double LAST_EXPECTED_S = 26.53 - (2.71 - 2.03) - (6.14 - 4.03);
    private static final double LAST_TOLERANCE_S = 0.8;

    @Test
    public void stepTimesMatchTheLog() throws Exception {
        assumeTrue("set BIOBUZZ_SIM_STEP_TIMES=1 to run the simulator's step-time check",
                "1".equals(System.getenv("BIOBUZZ_SIM_STEP_TIMES")));
        String robot = System.getenv().getOrDefault("BIOBUZZ_SIM_STEP_ROBOT", RobotDesign.T20245);
        boolean judged = RobotDesign.T20245.equals(robot);
        SimRobotDifferences.apply(RobotIdentity.fromConfigName("robot_" + robot));
        FruitportCalibration.use();
        BeldingCalibration.bestCase = true;
        BeldingCalibration.on = true;
        BeldingCalibration.apply();
        BeldingCalibration.ourInRate = 1;
        try {
            File log = new File(TeamCodeDir.simLogs(), "step-times-" + robot + ".wpilog");
            AutoSim.Result r = new AutoSim(RSolo3TIPAsRunAuto.class, Alliance.RED, 3)
                    .design(AutoStudyTest.designs().get(robot)).write(log);
            List<String> cards = new ArrayList<>();
            List<Double> starts = new ArrayList<>();
            for (String line : r.robots.get(0).timeline) {
                System.out.println("STEPTL " + line);
                String rest = line.substring(6);
                if (rest.startsWith("path ") || rest.startsWith("command ") || rest.startsWith("wait ")) {
                    cards.add(rest.replaceAll(" \\(holds \\d+\\)$", ""));
                    starts.add(Double.parseDouble(line.substring(0, 5).trim()));
                }
            }
            System.out.println("STEP " + r);
            StringBuilder wrong = new StringBuilder();
            for (Object[] row : STEPS) {
                int i = cards.indexOf(row[0]);
                assertTrue("the simulated run has no card \"" + row[0] + "\": " + cards, i >= 0 && i + 1 < starts.size());
                double start = starts.get(i), length = starts.get(i + 1) - start;
                double logged = (double) row[2], expected = (double) row[3], tolerance = (double) row[4];
                System.out.println(String.format(Locale.ROOT,
                        "STEP %-70s sim %5.2f +%5.2f   log %5.2f +%5.2f   expected %5.2f   off %+5.2f",
                        row[0], start, length, (double) row[1], logged, expected, length - expected));
                if (Math.abs(length - expected) > tolerance) {
                    wrong.append(String.format(Locale.ROOT, "%n  %s: %.2f s here, %.2f s expected (within %.2f)",
                            row[0], length, expected, tolerance));
                }
            }
            int last = cards.indexOf(LAST);
            assertTrue("the simulated run never reaches \"" + LAST + "\": " + cards, last >= 0);
            System.out.println(String.format(Locale.ROOT, "STEP %-70s sim %5.2f          log 26.53          expected %5.2f   off %+5.2f",
                    LAST, starts.get(last), LAST_EXPECTED_S, starts.get(last) - LAST_EXPECTED_S));
            if (!judged) return;
            assertEquals("steps whose simulated length is off the log's:" + wrong, 0, wrong.length());
            assertEquals("when the RIGHT CELL check starts, s", LAST_EXPECTED_S, starts.get(last), LAST_TOLERANCE_S);
        } finally {
            BeldingCalibration.restore();
            BeldingCalibration.bestCase = false;
            BeldingCalibration.ourInRate = Double.NaN;
            FruitportCalibration.restore();
        }
    }
}
