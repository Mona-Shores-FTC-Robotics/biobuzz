package org.firstinspires.ftc.teamcode.opmodes;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.localization.StartCheck;
import org.firstinspires.ftc.teamcode.localization.StartPosition;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.Locale;

/**
 * What the drive team must fix before PLAY in an Autonomous's INIT: each warning is what is wrong
 * and the one thing to do about it. While there is any, the robot's light flashes white ("read the
 * Driver Station") and the Match page shows them at the top, big, most serious first. The light
 * and the page read this one list, so a flashing light always has its reason on the screen.
 *
 * <p>The mentor's list and wording (2 Nov 2026). Only what a person can fix before PLAY is here:
 * "the pose is not on the field yet", say, is not, since nobody can act on it. A TeleOp's INIT shows
 * only an unassigned gamepad and a lane sensor too bright when empty; otherwise its light is the
 * alliance colour.
 *
 * <p>Pure: {@link #evaluate} takes plain values, so a test can check every row.
 */
public final class InitWarnings {

    /** The warnings, most serious first: the order they are listed in. */
    public enum Kind {
        /** The Auto drives by it: without it, no path is followed. */
        PINPOINT,
        /** The whole Auto runs turned about, or (none) does not move. */
        ALLIANCE,
        /** The robot is on a known start that is not this Auto's: the wrong Auto, or the wrong spot. */
        WRONG_START,
        OFF_MARK,
        /**
         * The turret's home switch ({@code TurretSubsystem.homeSwitch}, on per robot) did not find the mark:
         * an Auto's INIT sweep did not see the magnet (the turret is zeroed where it stood), or a TeleOp
         * will zero it at PLAY with no magnet there. Shown in a TeleOp's INIT too.
         */
        TURRET_MARK,
        CAMERA_NOT_ANSWERING,
        CAMERA_NO_FRAMES,
        BATTERY_LOW,
        /**
         * The colour sensor reads nothing: no "full", so no green light, no full hold and no
         * {@code IntakeFull} (an Auto's waits on it run to their limits). Rarely fixable at the
         * field, but the drive team plays differently knowing it (mentor, 2 Nov 2026).
         */
        COLOR_SENSOR,
        /**
         * The lane sensor reads the empty lane at or above {@code ColorSensorSubsystem.leaveBelow}:
         * a piece is then never seen to leave, and the lane reads full with nothing in it (19429,
         * 16 and 17 Nov 2026, after more ambient light reached the lane). Shown in a TeleOp's INIT
         * too, where practice runs (mentor, 18 Nov 2026).
         */
        LANE_SENSOR_EMPTY,
        /**
         * An Autonomous's INIT, on a robot with the gate beam behind the gate and the intake's back beam: the back
         * beam holds the 4th preload, yet the gate beam reads clear, where the 1st preload waits. The gate beam is
         * dead, unplugged or knocked off its aim. Such a beam ends no feed, so a volley the wheels count short runs
         * to its timer (20245, 9 Dec 2026: the beam read clear from the 19:06 run on with four preloads on it, nothing
         * said so, and three first volleys fed 2.8 s where 1.6 s was the rule).
         */
        GATE_BEAM,
        /**
         * A gamepad is not assigned to its user on the Driver Station (Options + Cross, Options +
         * Circle). The one warning a TeleOp's INIT shows too (mentor, 7 Nov 2026: on 6 Nov 20245's
         * operator pressed nothing in a 191 s practice, and nobody could tell whether the pad was
         * live). One warning naming the pads, so the INIT page still fits one screen.
         */
        GAMEPADS
    }

    /**
     * The camera may see tags this long after INIT without one fix landing on the declared start
     * before that is a warning: the robot is on another start, or the Auto picked is the other
     * side's (an L Auto on the R mark, 2 Nov 2026, said nothing). A fix lands on the right start
     * within a second when the robot is on it.
     */
    public static final long START_GRACE_MS = 10_000;

    /** The camera may take this long after INIT to send its first frame before that is a warning. */
    public static final long FIRST_FRAME_GRACE_MS = 15_000;

    /**
     * The intake's back beam must hold a ball, and the gate beam read clear, this long before {@link Kind#GATE_BEAM}
     * shows, ms: preloads going in by hand pass the back beam before the first one is pushed up to the gate.
     */
    public static final double GATE_BEAM_HOLD_MS = 1000;

    private static final Kind[] KINDS = Kind.values();
    private static final String REPLUG = "unplug and replug the Limelight, wait 30 s";

    private final String[] what = new String[KINDS.length];
    private final String[] action = new String[KINDS.length];
    private int count;

    /**
     * This loop's warnings, replacing the last loop's.
     *
     * @param pinpointProblem what went wrong with the Pinpoint this INIT (missing, or a fault it
     *                        reported, kept once seen), or null
     * @param alliance        the alliance in use ({@code MatchSetup.alliance()})
     * @param cameraSees      the alliance whose start the camera puts the robot on, or {@code UNKNOWN}
     * @param start           the start check, or null without a declared start
     * @param cameraProblem   why the camera is missing or not answering, or null when it answers
     * @param cameraFrames    frames the camera has sent since INIT
     * @param msSinceInit     time since INIT was pressed
     * @param batteryVolts    the battery at INIT
     * @param lowBatteryVolts below this it is a warning
     */
    public void evaluate(String pinpointProblem, Alliance alliance, Alliance cameraSees,
                         StartCheck.Result start, String cameraProblem, long cameraFrames,
                         long msSinceInit, double batteryVolts, double lowBatteryVolts) {
        evaluate(pinpointProblem, alliance, cameraSees, start, cameraProblem, cameraFrames,
                msSinceInit, batteryVolts, lowBatteryVolts, false);
    }

    /** As above, and {@code colorSensorSilent}: the colour sensor reads all zero (unplugged). */
    public void evaluate(String pinpointProblem, Alliance alliance, Alliance cameraSees,
                         StartCheck.Result start, String cameraProblem, long cameraFrames,
                         long msSinceInit, double batteryVolts, double lowBatteryVolts,
                         boolean colorSensorSilent) {
        evaluate(pinpointProblem, alliance, cameraSees, start, cameraProblem, cameraFrames,
                msSinceInit, batteryVolts, lowBatteryVolts, colorSensorSilent, false);
    }

    /**
     * As above, and {@code tagsInView}: the camera sees enough tags for a fix now. With tags in
     * view and still no fix on the declared start {@link #START_GRACE_MS} after INIT, the robot is
     * not on that start.
     */
    public void evaluate(String pinpointProblem, Alliance alliance, Alliance cameraSees,
                         StartCheck.Result start, String cameraProblem, long cameraFrames,
                         long msSinceInit, double batteryVolts, double lowBatteryVolts,
                         boolean colorSensorSilent, boolean tagsInView) {
        evaluate(pinpointProblem, alliance, cameraSees, start, cameraProblem, cameraFrames,
                msSinceInit, batteryVolts, lowBatteryVolts, colorSensorSilent, tagsInView, null, null);
    }

    /**
     * As above, and the start the camera puts the robot on when it is a known start that is not
     * this Auto's ({@code onOtherStart}, else null), with this Auto's start for the alliance PLAY
     * will use ({@code thisAutosStart}), so the warning says which Auto to pick or where to move.
     * Naming the start replaces the plain "Not on the start": one warning for one mistake.
     */
    public void evaluate(String pinpointProblem, Alliance alliance, Alliance cameraSees,
                         StartCheck.Result start, String cameraProblem, long cameraFrames,
                         long msSinceInit, double batteryVolts, double lowBatteryVolts,
                         boolean colorSensorSilent, boolean tagsInView,
                         StartPosition onOtherStart, StartPosition thisAutosStart) {
        for (int i = 0; i < KINDS.length; i++) {
            what[i] = null;
            action[i] = null;
        }
        count = 0;
        if (pinpointProblem != null) {
            set(Kind.PINPOINT, "Pinpoint: " + pinpointProblem, "reseat the Pinpoint cables, restart");
        }
        if (!known(alliance)) {
            set(Kind.ALLIANCE, "No alliance", "press Square for blue, Circle for red");
        } else if (known(cameraSees) && cameraSees != alliance) {
            set(Kind.ALLIANCE, alliance + ", but camera sees " + cameraSees + " start",
                    "press " + (cameraSees == Alliance.BLUE ? "Square for blue" : "Circle for red")
                            + ", or move to the " + alliance + " start");
        }
        if (onOtherStart != null) {
            set(Kind.WRONG_START, "On " + onOtherStart.name + ", not this Auto's start",
                    "pick the Auto that starts there, or move to "
                            + (thisAutosStart != null ? thisAutosStart.name : "this Auto's start"));
        }
        if (start != null && start.status == StartCheck.Status.OUT_OF_POSITION) {
            set(Kind.OFF_MARK, String.format(Locale.US, "%.0f in off the start mark", start.errorIn),
                    "move robot to start position");
        } else if (onOtherStart == null && start != null && start.status == StartCheck.Status.UNCONFIRMED && tagsInView
                && cameraProblem == null && msSinceInit >= START_GRACE_MS) {
            set(Kind.OFF_MARK, "Not on the " + start.start + " start",
                    "check the Auto (L or R) and move the robot onto its mark");
        }
        if (cameraProblem != null) {
            set(Kind.CAMERA_NOT_ANSWERING, "Camera: " + cameraProblem, REPLUG);
        } else if (cameraFrames == 0 && msSinceInit >= FIRST_FRAME_GRACE_MS) {
            set(Kind.CAMERA_NO_FRAMES, "Camera: no picture after " + (FIRST_FRAME_GRACE_MS / 1000) + " s", REPLUG);
        }
        if (batteryVolts < lowBatteryVolts) {
            set(Kind.BATTERY_LOW, String.format(Locale.US, "Battery %.1f V", batteryVolts),
                    "swap to a charged battery");
        }
        if (colorSensorSilent) {
            set(Kind.COLOR_SENSOR, "Color sensor: no reading",
                    "no full light or full hold: watch the intake");
        }
    }

    /**
     * This loop's gamepads, each assigned to its user on the Driver Station or not. Call it every
     * INIT loop, after {@link #evaluate} in an Auto (which clears it with the rest).
     */
    public void gamepads(boolean driverAssigned, boolean operatorAssigned) {
        if (what[Kind.GAMEPADS.ordinal()] != null) {
            what[Kind.GAMEPADS.ordinal()] = null;
            action[Kind.GAMEPADS.ordinal()] = null;
            count--;
        }
        if (driverAssigned && operatorAssigned) return;
        String whatText = !driverAssigned && !operatorAssigned ? "Gamepads 1 and 2 not assigned"
                : !driverAssigned ? "Gamepad 1 (driver) not assigned" : "Gamepad 2 (operator) not assigned";
        String actionText = !driverAssigned && !operatorAssigned
                ? "driver: Options + Cross · operator: Options + Circle"
                : !driverAssigned ? "driver: hold Options, press Cross" : "operator: hold Options, press Circle";
        set(Kind.GAMEPADS, whatText, actionText);
    }

    /**
     * This loop's lane sensor: whether the empty lane reads too bright for its leave level
     * ({@code ColorSensorSubsystem.emptyTooBright()}), with the reading and the level. Call it
     * every INIT loop, Auto or TeleOp, after {@link #evaluate} in an Auto (which clears it with the
     * rest).
     */
    public void laneSensor(boolean emptyTooBright, double alpha, double leaveBelow) {
        if (what[Kind.LANE_SENSOR_EMPTY.ordinal()] != null) {
            what[Kind.LANE_SENSOR_EMPTY.ordinal()] = null;
            action[Kind.LANE_SENSOR_EMPTY.ordinal()] = null;
            count--;
        }
        if (!emptyTooBright) return;
        set(Kind.LANE_SENSOR_EMPTY,
                String.format(Locale.US, "Lane sensor reads %.3f empty, leave level %.3f", alpha, leaveBelow),
                "false FULL likely: raise leaveBelow above it, or fullHoldS off");
    }

    /**
     * This loop's gate beam, in an Autonomous's INIT: the preloads are in by the intake's back beam, and the gate
     * beam reads clear ({@link Kind#GATE_BEAM}). Call it every INIT loop, after {@link #evaluate} in an Auto (which
     * clears it with the rest). A TeleOp's INIT never shows it: its lane is whatever the Auto left.
     *
     * @param autonomous    an Autonomous's INIT
     * @param fitted        the robot has the gate beam behind the gate and the intake's back beam
     * @param backBlockedMs how long the intake's back beam has been broken, ms; 0 while it is clear
     * @param gateClearMs   how long the gate beam has read clear, ms; 0 while a ball is in it (or latched in it)
     */
    public void gateBeam(boolean autonomous, boolean fitted, double backBlockedMs, double gateClearMs) {
        if (what[Kind.GATE_BEAM.ordinal()] != null) {
            what[Kind.GATE_BEAM.ordinal()] = null;
            action[Kind.GATE_BEAM.ordinal()] = null;
            count--;
        }
        if (!autonomous || !fitted) return;
        if (!(backBlockedMs >= GATE_BEAM_HOLD_MS && gateClearMs >= GATE_BEAM_HOLD_MS)) return;
        set(Kind.GATE_BEAM, "Gate beam reads clear with the preloads in",
                "push the first ball up to the gate; still clear: reseat the beam's plug");
    }

    /**
     * This loop's turret home switch, Auto or TeleOp: whether it says the turret is off the mark it is
     * about to be counted from. Call it every INIT loop, after {@link #evaluate} in an Auto.
     *
     * @param fitted          the robot has a home switch
     * @param autonomous      an Autonomous's INIT
     * @param autoMarkProblem in an Autonomous, what is wrong with the mark its INIT zeroed the turret on
     *                        ({@code TurretSubsystem.autoInitMarkProblem()}), or null
     * @param zeroed          any zero is in place (carried from the Auto, by hand, by the switch)
     * @param magnetNow       the switch sees the magnet now
     */
    public void turretMark(boolean fitted, boolean autonomous, String autoMarkProblem, boolean zeroed,
                           boolean magnetNow) {
        if (what[Kind.TURRET_MARK.ordinal()] != null) {
            what[Kind.TURRET_MARK.ordinal()] = null;
            action[Kind.TURRET_MARK.ordinal()] = null;
            count--;
        }
        if (!fitted) return;
        if (autonomous) {
            if (autoMarkProblem != null) {
                set(Kind.TURRET_MARK, "Turret: " + autoMarkProblem,
                        "set the turret on its mark, INIT again");
            }
        } else if (!zeroed && !magnetNow) {
            set(Kind.TURRET_MARK, "Turret off its mark: the home switch sees no magnet",
                    "turn it by hand across its mark: it zeroes itself");
        }
    }

    /** What a TeleOp's INIT warns about, with the light flashing: a gamepad, the lane sensor, or the turret's mark. */
    public boolean teleOpWarning() {
        return has(Kind.GAMEPADS) || has(Kind.LANE_SENSOR_EMPTY) || has(Kind.TURRET_MARK);
    }

    /** A gamepad is not assigned: what a TeleOp's INIT warns about, with the light flashing. */
    public boolean gamepadMissing() {
        return has(Kind.GAMEPADS);
    }

    private void set(Kind kind, String whatText, String actionText) {
        what[kind.ordinal()] = whatText;
        action[kind.ordinal()] = actionText;
        count++;
    }

    /** Whether there is anything to fix. */
    public boolean any() {
        return count > 0;
    }

    public int count() {
        return count;
    }

    /** Whether {@code kind} is among them. */
    public boolean has(Kind kind) {
        return what[kind.ordinal()] != null;
    }

    /** What is wrong, or null when {@code kind} is fine. */
    public String what(Kind kind) {
        return what[kind.ordinal()];
    }

    /** What to do about it, or null when {@code kind} is fine. */
    public String action(Kind kind) {
        return action[kind.ordinal()];
    }

    /**
     * The first line of the INIT page, big: the alliance in its colour, and in an Auto the verdict,
     * READY or how many things to fix, with the warnings under it ({@link #describe}). A TeleOp's
     * INIT has no other warnings (mentor, 2 Nov 2026): the alliance, and an unassigned gamepad
     * (7 Nov 2026).
     */
    public void describeTop(Display display, Alliance alliance, boolean autonomous) {
        String who = alliance == Alliance.RED ? "<font color=\"#E53935\">RED ALLIANCE</font>"
                : alliance == Alliance.BLUE ? "<font color=\"#1E88E5\">BLUE ALLIANCE</font>" : "NO ALLIANCE";
        if (!autonomous) {
            display.line("<big><b>" + who + "</b></big>");
            if (gamepadMissing()) display.alert(what(Kind.GAMEPADS), action(Kind.GAMEPADS));
            if (has(Kind.LANE_SENSOR_EMPTY)) {
                display.alert(what(Kind.LANE_SENSOR_EMPTY), action(Kind.LANE_SENSOR_EMPTY));
            }
            if (has(Kind.TURRET_MARK)) {
                display.alert(what(Kind.TURRET_MARK), action(Kind.TURRET_MARK));
            }
            return;
        }
        String verdict = count > 0
                ? "<font color=\"#FFB300\">" + count + " TO FIX</font>"
                : "<font color=\"#4CAF50\">READY</font>";
        display.line("<big><b>" + who + " · " + verdict + "</b></big>");
        describe(display);
    }

    /**
     * Under the INIT page's top line: every warning with its action, most serious first. Nothing
     * with none: the top line already says READY.
     */
    public void describe(Display display) {
        // The page is one screen (Display), with the start's two lines still below the warnings.
        // Every warning is named; actions go with them, most serious first, while they fit.
        double spare = display.left() - START_ROWS;
        for (int i = 0; i < KINDS.length; i++) {
            if (what[i] != null) spare -= Display.rows(Display.alertWhat(what[i]));
        }
        boolean actions = true;
        for (int i = 0; i < KINDS.length; i++) {
            if (what[i] == null) continue;
            double actionRows = Display.rows(Display.alertAction(action[i]));
            // The first action that does not fit ends them all: a less serious warning never keeps
            // its action when a more serious one lost it.
            actions = actions && actionRows <= spare;
            if (actions) {
                display.alert(what[i], action[i]);
                spare -= actionRows;
            } else {
                display.line(Display.alertWhat(what[i]));
            }
        }
    }

    /** Rows the start sentence and its camera note take under the warnings. */
    static final double START_ROWS = 2;

    /** One line for the match log: every warning, most serious first; "none" with none. */
    public String summary() {
        if (count == 0) return "none";
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < KINDS.length; i++) {
            if (what[i] == null) continue;
            if (text.length() > 0) text.append("; ");
            text.append(what[i]);
        }
        return text.toString();
    }

    private static boolean known(Alliance alliance) {
        return alliance == Alliance.RED || alliance == Alliance.BLUE;
    }
}
