package org.firstinspires.ftc.teamcode.controls;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Which input runs which {@link Action}: the only place a button is chosen. One layout, shared by
 * both teams; the drive team changes it here, and the Driver Station's Controls page and the
 * printed cheat sheet follow.
 *
 * <p>Both people can run the intake (R2) and unjam (L2), the same input on each pad. The operator's
 * R2 toggles the intake; the driver's R2 and either L2 are holds over that toggle, and the driver
 * wins when both press at once ({@link IntakeArbiter}). The driver's R2 also takes in past a full
 * lane, so a false full reading never leaves the driver without an intake.
 *
 * <p><b>The driver owns every shot</b> (mentor, 18 Nov 2026): the driver's Circle fires. The
 * operator has no fire button and no launcher toggle in a match ({@link #BENCH_ONLY}); they keep the
 * launcher's trim, the aim trim and zero (Circle held makes both trims step finer, {@link #MATCH_ONLY}),
 * the turret mode (Triangle held 0.5 s, AIM or LOCKED, which sets what the driver's Circle does;
 * {@link #MATCH_ONLY}), the NECTAR boost (Cross, held: the launch speed plus
 * {@code LauncherSubsystem.nectarBoostTicksPerSecond} for a load of NECTAR, since no sensor can say which the
 * lane holds; {@link #MATCH_ONLY}), the FLOWER stick, and the intake and unjam.
 *
 * <p>The driver's R1 is the heading lock (mentor, 25 Nov 2026), held: the robot snaps to the
 * nearest field cardinal and the left stick drives dead straight along an axis, for the cycle
 * between pickup and launch spot. The turret mode it had (18 to 25 Nov) was never used in a match,
 * so it moved to the operator's Triangle, a hold so a brush does not change what Circle does; a
 * robot whose turret fails still reaches LOCKED there.
 *
 * <p>A layout leaves out what does nothing on this robot, so the Controls page and the cheat
 * sheet show only buttons that work: {@link #NOT_BOUND} always, and {@link #TURRET_ACTIONS} while
 * the turret is locked forward ({@link #layout(Input, boolean)}). Chosen from 93 minutes of Basic
 * Drive on 20245 (1 to 2 Nov 2026): the turret controls never pressed on a locked turret,
 * auto-park pressed five times with nothing built behind it.
 *
 * <p>{@code ControlSchemeTest} checks the layout: no input used twice on one gamepad, every
 * action the OpMode needs present.
 */
public final class ControlScheme {

    private ControlScheme() {
    }

    /** Where the FLOWER pick goes unless {@code TeleOpConfig.flowerPickButton} says otherwise. */
    public static final Input DEFAULT_FLOWER_PICK = Input.CROSS;

    /**
     * Actions no layout binds: auto-park, which is not built. Its code stays, so binding it again
     * is one line here once it does something.
     */
    public static final Set<Action> NOT_BOUND = Collections.unmodifiableSet(EnumSet.of(Action.AUTO_PARK));

    /**
     * Bound only on the bench ({@code Bench: Launch Test}, which runs the operator's layout on one
     * pad, and the base {@link #layout(Input)}): the operator's FIRE (Circle), the bench's setup
     * modifier (Triangle) and the launcher's spin up / idle toggle (Cross; in a match the launcher idles
     * at speed by itself and nobody used the toggle: mentor, 4 Dec 2026). The match TeleOp's layout leaves
     * them out and gives those three inputs to {@link #MATCH_ONLY}, so the cheat sheet never lists a bench
     * button.
     */
    public static final Set<Action> BENCH_ONLY = Collections.unmodifiableSet(EnumSet.of(Action.FIRE, Action.BENCH_SETUP,
            Action.LAUNCHER_TOGGLE));

    /**
     * Bound only in the match layout ({@link #layout(Input, boolean, boolean)}), on an input the
     * bench gives to {@link #BENCH_ONLY}: the operator's fine-trim modifier, Circle, held with L1/R1
     * or the D-pad for smaller trim steps, and the turret mode, Triangle held. The operator's Circle
     * is never a fire in a match. Also the NECTAR boost, Cross held, the bench's launcher toggle.
     */
    public static final Set<Action> MATCH_ONLY = Collections.unmodifiableSet(EnumSet.of(Action.FINE_TRIM,
            Action.TURRET_LOCK, Action.NECTAR_BOOST));

    /**
     * Bound only while the turret is locked forward: the launch trim reset, on D-pad down, the
     * turret's trim reset's button, so the habit carries over (mentor, 7 Nov 2026). With the turret
     * aiming, its trim reset on D-pad down clears the launch trim too.
     */
    public static final Set<Action> LOCKED_TURRET_ONLY = Collections.unmodifiableSet(EnumSet.of(
            Action.LAUNCHER_TRIM_RESET));

    /** The operator's turret controls: left out while the turret is locked forward. */
    public static final Set<Action> TURRET_ACTIONS = Collections.unmodifiableSet(EnumSet.of(
            Action.TURRET_LOCK, Action.TRIM_LEFT, Action.TRIM_RIGHT, Action.TRIM_RESET));

    /**
     * {@link #layout(Input)} without the turret's controls when {@code turretLocked}: what the
     * match TeleOp and the cheat sheet use, so a locked turret's buttons are not offered.
     */
    public static Map<Action, Input> layout(Input flowerPick, boolean turretLocked) {
        return layout(flowerPick, turretLocked, true);
    }

    /**
     * As {@link #layout(Input, boolean)}, also leaving out the go-to-launch-spot button unless
     * {@code launchSpot} ({@code TeleOpConfig.launchSpot}, on while the drivers try it): the match
     * TeleOp's layout. Never the bench's buttons ({@link #BENCH_ONLY}).
     */
    public static Map<Action, Input> layout(Input flowerPick, boolean turretLocked, boolean launchSpot) {
        Map<Action, Input> map = layout(flowerPick);
        for (Action action : BENCH_ONLY) map.remove(action);
        // The operator's Circle, the bench's fire, is the fine-trim modifier in a match.
        map.put(Action.FINE_TRIM, Input.CIRCLE);
        // The operator's Triangle, the bench's setup layer, is the turret mode in a match.
        map.put(Action.TURRET_LOCK, Input.TRIANGLE);
        // The operator's Cross, the bench's launcher toggle, held: the NECTAR boost on the launch speed
        // (mentor, 4 Dec 2026). A hold, so letting go is always the POLLEN speed; kept with a locked turret,
        // which launches NECTAR too.
        map.put(Action.NECTAR_BOOST, Input.CROSS);
        if (turretLocked) {
            for (Action action : TURRET_ACTIONS) map.remove(action);
            map.put(Action.LAUNCHER_TRIM_RESET, Input.DPAD_DOWN);
        }
        if (!launchSpot) map.remove(Action.LAUNCH_SPOT);
        return map;
    }

    /**
     * The inputs, with the FLOWER pick on {@code flowerPick}. The pick may be any face button or
     * D-pad direction; whatever driver action had that input moves to the pick's default
     * ({@link #DEFAULT_FLOWER_PICK}), so the two swap and nothing is lost. Anything else (a stick,
     * a trigger, null) leaves the pick on its default. Every action but {@link #NOT_BOUND},
     * and {@link #LOCKED_TURRET_ONLY}, turret controls included.
     */
    public static Map<Action, Input> layout(Input flowerPick) {
        EnumMap<Action, Input> map = new EnumMap<>(Action.class);
        map.put(Action.DRIVE, Input.LEFT_STICK);
        map.put(Action.TURN, Input.RIGHT_STICK_X);
        map.put(Action.INTAKE, Input.R2);
        map.put(Action.DRIVER_UNJAM, Input.L2);
        map.put(Action.SLOW, Input.L1);
        map.put(Action.FLOWER_PICK, DEFAULT_FLOWER_PICK);
        map.put(Action.CHASSIS_AIM, Input.CIRCLE);
        // Back on Triangle (mentor, 14 Nov 2026), after three days on R1 while Triangle drove to
        // the close launch spots.
        map.put(Action.GARDEN_GATHER, Input.TRIANGLE);
        // Experimental, to try against chassis aim (Circle); TeleOpConfig.launchSpot unbinds it.
        // Square: the nearest launch spot by the tile row the robot is in (LaunchSpots).
        map.put(Action.LAUNCH_SPOT, Input.SQUARE);
        // Pose and heading fixes are occasional, so they sit on the D-pad and leave the face
        // buttons for play.
        map.put(Action.RESET_HEADING, Input.DPAD_UP);
        map.put(Action.RESET_LEFT_CORNER, Input.DPAD_LEFT);
        map.put(Action.RESET_RIGHT_CORNER, Input.DPAD_RIGHT);
        map.put(Action.CAMERA_RELOCALIZE, Input.DPAD_DOWN);
        // The heading lock (mentor, 25 Nov 2026), held. R1 was the turret mode from 18 Nov, never
        // used in a match; that is the operator's Triangle in the match layout now.
        map.put(Action.HEADING_LOCK, Input.R1);

        map.put(Action.OPERATOR_INTAKE, Input.R2);
        map.put(Action.UNJAM, Input.L2);
        // The bench's spin up / idle only (BENCH_ONLY): in a match, the NECTAR boost (MATCH_ONLY).
        map.put(Action.LAUNCHER_TOGGLE, Input.CROSS);
        map.put(Action.LAUNCHER_TRIM_DOWN, Input.L1);
        map.put(Action.LAUNCHER_TRIM_UP, Input.R1);
        // The bench's fire only (BENCH_ONLY): the match layout leaves it out.
        map.put(Action.FIRE, Input.CIRCLE);
        // The bench's setup modifier only (BENCH_ONLY): in a match, the turret mode (MATCH_ONLY).
        map.put(Action.BENCH_SETUP, Input.TRIANGLE);
        map.put(Action.FLOWER_STICK, Input.SQUARE);
        map.put(Action.TRIM_LEFT, Input.DPAD_LEFT);
        map.put(Action.TRIM_RIGHT, Input.DPAD_RIGHT);
        map.put(Action.TRIM_RESET, Input.DPAD_DOWN);
        if (flowerPick != null && flowerPick != DEFAULT_FLOWER_PICK && flowerPick.isFaceOrDpad()) {
            for (Map.Entry<Action, Input> entry : map.entrySet()) {
                if (entry.getKey().pad == Action.Pad.DRIVER && entry.getValue() == flowerPick) {
                    entry.setValue(DEFAULT_FLOWER_PICK);
                }
            }
            map.put(Action.FLOWER_PICK, flowerPick);
        }
        return map;
    }
}
