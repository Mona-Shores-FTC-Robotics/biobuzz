package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.hardware.RobotIdentity;

import java.util.List;

/**
 * The simulator's way to run as one robot: a sim request's {@code "robot"} applies that robot's
 * {@link RobotDifferences} lines ({@code SimRunTest}), with no active config. Test code only.
 */
public final class SimRobotDifferences {

    private SimRobotDifferences() {
    }

    /** Applies {@code robot}'s lines and returns their reasons. */
    public static List<String> apply(RobotIdentity robot) {
        if (robot == null) throw new IllegalArgumentException("a sim request's \"robot\" is 19429 or 20245");
        return RobotDifferences.applyForSimulation(robot);
    }
}
