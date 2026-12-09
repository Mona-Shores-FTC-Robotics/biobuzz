package org.firstinspires.ftc.teamcode.controls;

/**
 * Everything a person can ask the robot to do in TeleOp, by name. The OpMode asks
 * "is {@link #FIRE} held?", never "is R2 held?"; which input that is lives in one place,
 * {@link ControlScheme}, and so does the text the drivers read for it: {@link #shortLabel} on the
 * Driver Station's Controls page, {@link #description} on the printed cheat sheet and in the drill.
 * A description starting with {@code *} is work in progress: the sheet footnotes it.
 */
public enum Action {
    // Driver, most used first: the Controls page lists them in this order, two to a row, so each
    // pair is one pair of buttons (Circle and Cross, R2 and L2, ...).
    CHASSIS_AIM(Pad.DRIVER, "Shoot",
            "Shoot (hold; with the turret LOCKED, or the CELL out of the turret's reach, the robot turns to aim first;"
                    + " with the Fruitport controls, a Panels switch, the reach is 85\u00b0 either side of forward, and the robot turns the CELL to 80\u00b0)"),
    FLOWER_PICK(Pad.DRIVER, "Pick FLOWER", "Pick FLOWER (hold)"),
    INTAKE(Pad.DRIVER, "Intake past full", "Intake past full (hold; the intake runs by itself until the lane is full)"),
    DRIVER_UNJAM(Pad.DRIVER, "Unjam", "Unjam (hold)"),
    HEADING_LOCK(Pad.DRIVER, "Heading lock", "Heading lock (hold; turns to the nearest 90\u00b0 and drives dead straight)"),
    SLOW(Pad.DRIVER, "Slow", "Slow (hold)"),
    /**
     * The driver's Square. On a robot whose Square shoots anywhere ({@code TeleOpConfig.fruitportControls},
     * a Panels switch) the TeleOp lists it as {@link #SHOOT_ANYWHERE_LABEL} instead; the printed sheet and the
     * drill, made from the shared values, say both.
     */
    FACE_HIVE(Pad.DRIVER, "Face + shoot",
            "*Face HIVE + shoot (hold; turns until the camera sees the CELL, shoots from here;"
                    + " with the Fruitport controls: shoot anywhere, the turret all the way round and the robot never turning for it)"),
    GARDEN_GATHER(Pad.DRIVER, "Corner gather", "*Corner gather (hold)"),
    RESET_HEADING(Pad.DRIVER, "Gyro reset", "Gyro reset (hold 0.5\u00a0s; forward = the way the robot faces)"),
    CAMERA_RELOCALIZE(Pad.DRIVER, "Camera reset", "Camera reset (hold 0.5\u00a0s, robot still; works in INIT too)"),
    RESET_LEFT_CORNER(Pad.DRIVER, "Left corner reset",
            "Left corner + gyro reset (hold 0.5\u00a0s; squared into the corner, intake toward the opponents)"),
    RESET_RIGHT_CORNER(Pad.DRIVER, "Right corner reset",
            "Right corner + gyro reset (hold 0.5\u00a0s; squared into the corner, intake toward the opponents)"),
    DRIVE(Pad.DRIVER, "Drive", "Drive"),
    TURN(Pad.DRIVER, "Turn", "Turn"),
    AUTO_PARK(Pad.DRIVER, "Auto-park", "*Auto-park (hold)"),

    // Operator, most used first, as the driver's.
    LAUNCHER_TRIM_UP(Pad.OPERATOR, "Launch trim up", "Launch trim up"),
    LAUNCHER_TRIM_DOWN(Pad.OPERATOR, "Launch trim down", "Launch trim down"),
    TRIM_LEFT(Pad.OPERATOR, "Aim trim left", "Aim trim left"),
    TRIM_RIGHT(Pad.OPERATOR, "Aim trim right", "Aim trim right"),
    NECTAR_BOOST(Pad.OPERATOR, "NECTAR boost (hold)", "NECTAR boost (hold while a NECTAR load fires; let go for POLLEN)"),
    UNJAM(Pad.OPERATOR, "Unjam (hold)", "Unjam (hold)"),
    /**
     * Held, it changes the step of the next trim press: the launch trim's bigger
     * ({@code TeleOpConfig.launcherTrimFineStepTps}, 25 against 5) and the aim trim's finer
     * ({@code TeleOpConfig.trimFineStepDeg}, 0.5\u00b0 against 1.5\u00b0).
     */
    FINE_TRIM(Pad.OPERATOR, "Big launch / fine aim step (hold)",
            "Trim step (hold: L1/R1 move the launch trim in bigger steps, the D-pad the aim trim in finer)"),
    TRIM_RESET(Pad.OPERATOR, "Reset both trims", "Reset both trims (aim and launch)"),
    LAUNCHER_TRIM_RESET(Pad.OPERATOR, "Reset launch trim", "Reset launch trim"),
    FLOWER_STICK(Pad.OPERATOR, "FLOWER stick", "FLOWER stick out / in"),
    TURRET_LOCK(Pad.OPERATOR, "Turret mode (hold 0.5\u00a0s)",
            "Turret mode (hold 0.5\u00a0s: AIM or LOCKED, 1 buzz AIM, 2 LOCKED; LOCKED, the driver's Circle turns the robot)"),
    /** Changes nothing while {@code TeleOpConfig.intakeAlwaysOn}, so the Controls page and the cheat sheet leave it off then. */
    OPERATOR_INTAKE(Pad.OPERATOR, "Intake (hold)", "Intake (hold)"),
    /** The bench's spin up / idle (Bench: Launch Test); never in the match layout, where the launcher idles at speed by itself. */
    LAUNCHER_TOGGLE(Pad.OPERATOR, "Spin up / idle", "Launcher Spin Up / Idle (Toggle)"),
    /** The bench's fire (Bench: Launch Test); never in the match layout, where the driver's Circle fires. */
    FIRE(Pad.OPERATOR, "Fire (hold)", "Fire (hold; spins up first if idle)");

    /** {@link #FACE_HIVE}'s Controls page label on a robot whose Square shoots anywhere ({@code TeleOpConfig.fruitportControls}). */
    public static final String SHOOT_ANYWHERE_LABEL = "Shoot 360\u00b0";

    /** {@link #FACE_HIVE}'s full text there, as {@link #description}. */
    public static final String SHOOT_ANYWHERE_DESCRIPTION =
            "Shoot 360\u00b0 (hold; Circle with no firing arc: the turret all the way round, the robot never turning for it)";

    /** Which person, and so which gamepad. */
    public enum Pad { DRIVER, OPERATOR }

    public final Pad pad;
    /**
     * What the Driver Station's Controls page shows: a few words, so the page packs two buttons to a
     * row and fits the Driver Hub's screen (mentor, 5 Dec 2026). Whatever a driver must know to use
     * the button without the sheet, "(hold)" included, is here.
     */
    public final String shortLabel;
    /**
     * The full text, for the printed cheat sheet and the Visualizer's drill ({@code controls.json}):
     * a name, then the detail in brackets. The drill shows the part before " (" as the name.
     */
    public final String description;

    Action(Pad pad, String shortLabel, String description) {
        this.pad = pad;
        this.shortLabel = shortLabel;
        this.description = description;
    }
}
