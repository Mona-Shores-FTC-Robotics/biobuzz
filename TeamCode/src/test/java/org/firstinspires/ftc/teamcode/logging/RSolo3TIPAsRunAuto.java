package org.firstinspires.ftc.teamcode.logging;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.autokit.AutoKit;
import org.firstinspires.ftc.teamcode.autokit.AutoOption;

/**
 * The R-Solo-3TIP draft exactly as 20245 ran it on 9 Dec 2026 at 00:04 (logs/2026-12-09-20245-RC,
 * 2026-12-09_00-04-24): the Auto Builder's export of r-solo-3tip.pp saved 12-08|11:54PM, copied from
 * {@code opmodes/auto/generated/RSolo3TIPAuto.java} at commit 513970414 of claude/r-solo-3tip-test with only its
 * package and class name changed. A fixture for {@link SimStepTimesTest}, which compares the simulator's step
 * times with that run's log: the draft itself has moved on, and the comparison needs the paths the robot drove.
 * Do not edit, and do not re-export over it.
 */
public final class RSolo3TIPAsRunAuto {

    private RSolo3TIPAsRunAuto() {}

    /** The .pp file this was generated from. */
    public static final String SOURCE = "r-solo-3tip.pp";

    /** When the .pp was saved, Michigan time (empty if unknown); the OpMode's name on the Driver Station ends with it. */
    public static final String SAVED = "12-08|11:54PM";

    /** Registered robot commands this Auto uses; checked when the OpMode initialises. */
    public static final String[] COMMANDS = {"CallNectar", "CatchNectar", "GardenGather", "LaunchAll", "LaunchAllAimed", "PickFlower", "PickFlowerLaunch", "SpinUp"};

    /** Registered robot triggers this Auto uses; checked when the OpMode initialises. */
    public static final String[] TRIGGERS = {"Always", "CellLastSeenUp", "CellUp", "RightCellUp"};

    /** The alliance the Auto was drawn for ("RED" or "BLUE"); the other alliance runs it rotated half a turn about the field centre. */
    public static final String DRAWN_FOR = "RED";

    /** What the drive team may change during INIT, on gamepad 1's D-pad; nothing changed, the Auto runs as drawn. */
    public static final AutoOption[] OPTIONS = {};

    /** Where the robot starts, for the given alliance. */
    public static Pose startPose(boolean rotated) {
        return poses(rotated).of(55.6, 7.7, 90);
    }

    private static PoseFactory poses(boolean rotated) {
        return rotated ? PoseFactory.degrees().mirrorAroundPoint(70.75, 70.75) : PoseFactory.degrees();
    }

    /** Builds the whole Auto. Call once, at init; schedule the result at start. */
    public static Command build(AutoKit kit, boolean rotated) {
        PoseFactory p = poses(rotated);

        // Named points (x, y in inches, heading in degrees, Pedro field frame).
        Pose rightStart = p.of(55.6, 7.7, 90);
        Pose wallFlowerStaging = p.of(23.1, 47.2, 180);
        Pose scoringFlowerStaging = p.of(47.2, 119.3, 90);
        Pose rightParkWall = p.of(14.5, 92.5, 270);
        Pose nectarRightCatch = p.of(32.1, 17, 109);
        Pose nectarRightCatchApproach = p.of(32.1, 16.4, 85);
        Pose soloGardenWall = p.of(10.5, 18, 270);
        Pose rightAutoHive = p.of(59.2, 20.9, 96.1);

        // Other poses the paths need (control points, unnamed endpoints).
        Pose wallFlowerStagingParkControl1 = p.of(18, 62, 0);
        Pose wallFlowerStagingParkControl2 = p.of(14.5, 74, 0);
        Pose wallFlowerStagingParkSegment1Start = p.of(14.5, 92.5, 180);
        Pose wallFlowerToScoringFlowerStagingControl1 = p.of(26, 70, 0);
        Pose wallFlowerToScoringFlowerStagingControl2 = p.of(28, 100, 0);
        Pose scoringFlowerStagingParkControl1 = p.of(38, 121, 0);
        Pose scoringFlowerStagingParkControl2 = p.of(32.5, 106, 0);
        Pose scoringFlowerStagingParkControl3 = p.of(32.5, 86, 0);
        Pose scoringFlowerStagingParkControl4 = p.of(32.5, 76, 0);
        Pose scoringFlowerStagingParkControl5 = p.of(32.5, 72, 0);
        Pose scoringFlowerStagingParkControl6 = p.of(14.5, 70, 0);
        Pose scoringFlowerStagingParkControl7 = p.of(14.5, 80, 0);
        Pose scoringFlowerStagingParkSegment1Start = p.of(14.5, 92.5, 90);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl1 = p.of(32, 112, 0);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl2 = p.of(26, 95, 0);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl3 = p.of(26, 60, 0);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl4 = p.of(24, 38, 0);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl5 = p.of(12, 30, 0);
        Pose scoringFlowerStagingToSoloGardenWallAlongTheWallLaneSegment1Start = p.of(10.5, 18, 90);
        Pose gardenStagingToRightParkWallControl1 = p.of(28, 30, 0);
        Pose gardenStagingToRightParkWallControl2 = p.of(30, 45, 0);
        Pose gardenStagingToRightParkWallControl3 = p.of(16, 62, 0);
        Pose gardenStagingToRightParkWallControl4 = p.of(14, 72, 0);
        Pose gardenToNectarRightCatchControl1 = p.of(22, 18, 0);
        Pose nectarRightCatchToRightParkWallControl1 = p.of(30, 40, 0);
        Pose nectarRightCatchToRightParkWallControl2 = p.of(16, 62, 0);
        Pose nectarRightCatchToRightParkWallControl3 = p.of(14, 72, 0);
        Pose nectarRightCatchToRightParkWallSegment1Start = p.of(14.5, 92.5, 85);
        Pose nectarRightCatchToRightParkWall_2Control1 = p.of(30, 40, 0);
        Pose nectarRightCatchToRightParkWall_2Control2 = p.of(16, 62, 0);
        Pose nectarRightCatchToRightParkWall_2Control3 = p.of(14, 72, 0);
        Pose nectarRightCatchToRightParkWall_2Segment1Start = p.of(14.5, 92.5, 109);
        Pose nectarRightCatchToRightParkWall_3Control1 = p.of(30, 40, 0);
        Pose nectarRightCatchToRightParkWall_3Control2 = p.of(16, 62, 0);
        Pose nectarRightCatchToRightParkWall_3Control3 = p.of(14, 72, 0);
        Pose nectarRightCatchToRightParkWall_3Segment1Start = p.of(14.5, 92.5, 109);
        Pose nectarRightCatchToRightParkWall_4Control1 = p.of(30, 40, 0);
        Pose nectarRightCatchToRightParkWall_4Control2 = p.of(16, 62, 0);
        Pose nectarRightCatchToRightParkWall_4Control3 = p.of(14, 72, 0);
        Pose nectarRightCatchToRightParkWall_4Segment1Start = p.of(14.5, 92.5, 85);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateControl1 = p.of(60, 114, 0);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateControl2 = p.of(64, 98, 0);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateControl3 = p.of(64, 72, 0);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateControl4 = p.of(57, 40, 0);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateSegment1Start = p.of(59.2, 20.9, 90);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateSegment1End = p.of(59.2, 20.9, -90);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateSegment2Heading = p.of(59.2, 20.9, -90);
        Pose scoringFlowerStagingToRightAutoHiveTip1LateSegment3Start = p.of(59.2, 20.9, -90);
        Pose toRightParkWallControl1 = p.of(30, 40, 0);
        Pose toRightParkWallControl2 = p.of(16, 62, 0);
        Pose toRightParkWallControl3 = p.of(14, 72, 0);
        Pose toRightParkWallSegment1Start = p.of(14.5, 92.5, 96.1);
        Pose toRightParkWall_2Control1 = p.of(30, 40, 0);
        Pose toRightParkWall_2Control2 = p.of(16, 62, 0);
        Pose toRightParkWall_2Control3 = p.of(14, 72, 0);
        Pose toRightParkWall_2Segment1Start = p.of(14.5, 92.5, 96.1);

        // Paths, written as the stock Visualizer export writes them.
        Path toWallFlowerStaging = Paths.line(rightStart, wallFlowerStaging).linear(rightStart, wallFlowerStaging);
        Path wallFlowerStagingPark = Paths.curve(wallFlowerStaging, wallFlowerStagingParkControl1, wallFlowerStagingParkControl2, rightParkWall).heading(Interpolator.piecewise().until(0.4, Interpolator.linear(wallFlowerStagingParkSegment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path wallFlowerToScoringFlowerStaging = Paths.curve(wallFlowerStaging, wallFlowerToScoringFlowerStagingControl1, wallFlowerToScoringFlowerStagingControl2, scoringFlowerStaging).linear(wallFlowerStaging, scoringFlowerStaging);
        Path scoringFlowerStagingPark = Paths.curve(scoringFlowerStaging, scoringFlowerStagingParkControl1, scoringFlowerStagingParkControl2, scoringFlowerStagingParkControl3, scoringFlowerStagingParkControl4, scoringFlowerStagingParkControl5, scoringFlowerStagingParkControl6, scoringFlowerStagingParkControl7, rightParkWall).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(scoringFlowerStagingParkSegment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path scoringFlowerStagingToSoloGardenWallAlongTheWallLane = Paths.curve(scoringFlowerStaging, scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl1, scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl2, scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl3, scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl4, scoringFlowerStagingToSoloGardenWallAlongTheWallLaneControl5, soloGardenWall).heading(Interpolator.piecewise().until(0.15, Interpolator.linear(scoringFlowerStagingToSoloGardenWallAlongTheWallLaneSegment1Start, soloGardenWall)).until(1, Interpolator.constant(soloGardenWall)));
        Path gardenStagingToRightParkWall = Paths.curve(soloGardenWall, gardenStagingToRightParkWallControl1, gardenStagingToRightParkWallControl2, gardenStagingToRightParkWallControl3, gardenStagingToRightParkWallControl4, rightParkWall).heading(Interpolator.piecewise().until(0.3, Interpolator.linear(rightParkWall, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path gardenToNectarRightCatch = Paths.curve(soloGardenWall, gardenToNectarRightCatchControl1, nectarRightCatchApproach).linear(soloGardenWall, nectarRightCatchApproach);
        Path nectarRightCatchToRightParkWall = Paths.curve(nectarRightCatchApproach, nectarRightCatchToRightParkWallControl1, nectarRightCatchToRightParkWallControl2, nectarRightCatchToRightParkWallControl3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(nectarRightCatchToRightParkWallSegment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path nectarRightCatchTurnTheIntakeToTheLoadingZone = Paths.line(nectarRightCatchApproach, nectarRightCatch).linear(nectarRightCatchApproach, nectarRightCatch);
        Path nectarRightCatchToRightParkWallPath = Paths.curve(nectarRightCatch, nectarRightCatchToRightParkWall_2Control1, nectarRightCatchToRightParkWall_2Control2, nectarRightCatchToRightParkWall_2Control3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(nectarRightCatchToRightParkWall_2Segment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path nectarRightCatchToRightParkWallPath2 = Paths.curve(nectarRightCatch, nectarRightCatchToRightParkWall_3Control1, nectarRightCatchToRightParkWall_3Control2, nectarRightCatchToRightParkWall_3Control3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(nectarRightCatchToRightParkWall_3Segment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path nectarRightCatchToRightParkWallPath3 = Paths.curve(nectarRightCatchApproach, nectarRightCatchToRightParkWall_4Control1, nectarRightCatchToRightParkWall_4Control2, nectarRightCatchToRightParkWall_4Control3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(nectarRightCatchToRightParkWall_4Segment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path scoringFlowerStagingToRightAutoHiveTip1Late = Paths.curve(scoringFlowerStaging, scoringFlowerStagingToRightAutoHiveTip1LateControl1, scoringFlowerStagingToRightAutoHiveTip1LateControl2, scoringFlowerStagingToRightAutoHiveTip1LateControl3, scoringFlowerStagingToRightAutoHiveTip1LateControl4, rightAutoHive).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(scoringFlowerStagingToRightAutoHiveTip1LateSegment1Start, scoringFlowerStagingToRightAutoHiveTip1LateSegment1End)).until(0.8, Interpolator.constant(scoringFlowerStagingToRightAutoHiveTip1LateSegment2Heading)).until(1, Interpolator.linear(scoringFlowerStagingToRightAutoHiveTip1LateSegment3Start, rightAutoHive)));
        Path toRightParkWall = Paths.curve(rightAutoHive, toRightParkWallControl1, toRightParkWallControl2, toRightParkWallControl3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(toRightParkWallSegment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));
        Path toRightParkWallPath = Paths.curve(rightAutoHive, toRightParkWall_2Control1, toRightParkWall_2Control2, toRightParkWall_2Control3, rightParkWall).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(toRightParkWall_2Segment1Start, rightParkWall)).until(1, Interpolator.constant(rightParkWall)));

        return kit.sequence(
                kit.guarded("Auto", scoringFlowerStagingPark, 2.9,
                        kit.command("SpinUp"),
                        kit.commandAwayFromPark("LaunchAllAimed"),
                        kit.path("to WALL_FLOWER_STAGING", toWallFlowerStaging, 2.1, wallFlowerStagingPark, 2),
                        kit.command("PickFlower", 4.5),
                        kit.path("WALL_FLOWER to SCORING_FLOWER_STAGING", wallFlowerToScoringFlowerStaging, 2.6, scoringFlowerStagingPark, 2.9),
                        kit.firstOf("Super FLOWER pick, blind (Always): TIP 1 assumed in",
                                kit.when("Always").then(
                                        kit.guarded("If Always", nectarRightCatchToRightParkWallPath3, 2.7,
                                                kit.command("PickFlowerLaunch", 8),
                                                kit.path("SCORING_FLOWER_STAGING to SOLO_GARDEN_WALL (along the wall lane)", scoringFlowerStagingToSoloGardenWallAlongTheWallLane, 3.6, gardenStagingToRightParkWall, 2.7),
                                                kit.command("GardenGather", 5.5),
                                                kit.path("GARDEN to NECTAR_RIGHT_CATCH", gardenToNectarRightCatch, 1.5, nectarRightCatchToRightParkWall, 2.7),
                                                kit.firstOf("RIGHT up? (TIP 2 in), facing the HIVE",
                                                        kit.when("RightCellUp").then(
                                                                kit.guarded("If RightCellUp", nectarRightCatchToRightParkWallPath2, 2.7,
                                                                        kit.path("NECTAR_RIGHT_CATCH: turn the intake to the LOADING ZONE", nectarRightCatchTurnTheIntakeToTheLoadingZone, 0.3),
                                                                        kit.commandAwayFromPark("LaunchAllAimed"),
                                                                        kit.command("CallNectar"),
                                                                        kit.firstOf("Catch both NECTARs: intake on until 27.4 s", kit.command("CatchNectar"),
                                                                                kit.atMatchSeconds(27.4)),
                                                                        kit.firstOf("RIGHT still up? (fire the NECTARs at RIGHT)",
                                                                                kit.when("CellLastSeenUp").then(
                                                                                        kit.guarded("If CellLastSeenUp", nectarRightCatchToRightParkWallPath, 2.7,
                                                                                                kit.commandAwayFromPark("LaunchAllAimed"),
                                                                                                kit.path("NECTAR_RIGHT_CATCH to RIGHT_PARK_WALL", nectarRightCatchToRightParkWallPath, 2.7))),
                                                                                kit.afterMs(750).then(
                                                                                        kit.guarded("Timed out", nectarRightCatchToRightParkWallPath2, 2.7,
                                                                                                kit.path("NECTAR_RIGHT_CATCH to RIGHT_PARK_WALL", nectarRightCatchToRightParkWallPath2, 2.7)))))),
                                                        kit.afterMs(750).then(
                                                                kit.guarded("Timed out", nectarRightCatchToRightParkWallPath3, 2.7,
                                                                        kit.path("NECTAR_RIGHT_CATCH to RIGHT_PARK_WALL", nectarRightCatchToRightParkWallPath3, 2.7)))))),
                                kit.afterMs(750).then(
                                        kit.guarded("Timed out", toRightParkWallPath, 2.9,
                                                kit.path("SCORING_FLOWER_STAGING to RIGHT_AUTO_HIVE (TIP 1 late)", scoringFlowerStagingToRightAutoHiveTip1Late, 3.7),
                                                kit.firstOf("RIGHT CELL still up?",
                                                        kit.when("CellUp").then(
                                                                kit.guarded("If CellUp", toRightParkWall, 2.9,
                                                                        kit.command("LaunchAll"),
                                                                        kit.path("to RIGHT_PARK_WALL", toRightParkWall, 2.9))),
                                                        kit.afterMs(750).then(
                                                                kit.guarded("Timed out", toRightParkWallPath, 2.9,
                                                                        kit.path("to RIGHT_PARK_WALL", toRightParkWallPath, 2.9)))))))));
    }
}
