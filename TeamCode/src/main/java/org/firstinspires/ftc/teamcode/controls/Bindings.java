package org.firstinspires.ftc.teamcode.controls;

import com.pedropathing.ivy.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * One gamepad's button bindings. Every binding carries a label, and the Controls page on the
 * Driver Station is generated from those labels — so the help the drivers see is the bindings
 * that actually run, and cannot drift from them.
 *
 * <pre>{@code
 * driver.note("Left stick", "Drive");
 * driver.when("Y", "Reset heading", () -> gamepad1.y).onPress(robot.drive::resetHeading);
 * operator.when("A", "Fire (hold)", () -> gamepad2.a).whileHeld(robot.launcher.fire());
 * driver.when("RT", "Intake (hold)", () -> gamepad1.right_trigger > 0.5)
 *         .onPress(robot.intake::intake).onRelease(robot.intake::idle);
 * }</pre>
 *
 * <p>Bind in {@code onInit()}. {@code RobotOpMode} polls every binding once per loop after PLAY —
 * never during INIT, when the robot is not allowed to move.
 *
 * <p>Ported from DECODE's {@code GamepadBindings}; the change is the label. DECODE kept a separate
 * hand-written {@code controlsSummary()} list, which nothing kept in step with the real bindings.
 */
public final class Bindings {

    private final String title;
    private final List<Trigger> triggers = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    /** Each label's input and action as the compact page shows them ({@link #compact()}). */
    private final List<String> shortInputs = new ArrayList<>();
    private final List<String> shortActions = new ArrayList<>();
    private boolean compact;

    public Bindings(String title) {
        this.title = title;
    }

    /** Bind {@code condition}, shown on the Controls page as "{@code input} — {@code action}". */
    public Trigger when(String input, String action, BooleanSupplier condition) {
        return when(input, action, input, action, condition);
    }

    /**
     * As {@link #when(String, String, BooleanSupplier)}, with the shorter words the compact page
     * shows ({@link Controls}: {@code Input.shortLabel}, {@code Action.shortLabel}).
     */
    Trigger when(String input, String action, String shortInput, String shortAction, BooleanSupplier condition) {
        Trigger trigger = new Trigger(condition);
        triggers.add(trigger);
        add(input, action, shortInput, shortAction);
        return trigger;
    }

    /**
     * Document an input the OpMode reads itself — a stick, a held modifier — so it still appears
     * on the Controls page. Adds nothing to poll.
     */
    public void note(String input, String action) {
        add(input, action, input, action);
    }

    /** As {@link #note(String, String)}, with the compact page's shorter words. */
    void note(String input, String action, String shortInput, String shortAction) {
        add(input, action, shortInput, shortAction);
    }

    private void add(String input, String action, String shortInput, String shortAction) {
        labels.add(input + " — " + action);
        shortInputs.add(shortInput);
        shortActions.add(shortAction);
    }

    /**
     * Show these bindings on the Controls page in their short words, as many to a row as fit
     * ({@link #pageLines()}): the match TeleOp's, so the whole page fits the Driver Hub's screen.
     */
    public Bindings compact() {
        compact = true;
        return this;
    }

    /**
     * The Controls page's lines for these bindings, in the order bound. Compact: "<b>R2</b> Intake ·
     * <b>L2</b> Unjam", each row as many bindings as fit one screen row ({@link Display#rows}), so
     * binding in pairs (R2 then L2) keeps a pair on its row. Otherwise one "input — action" a row.
     */
    public List<String> pageLines() {
        if (!compact) return labels;
        List<String> lines = new ArrayList<>();
        String row = null;
        for (int i = 0; i < shortInputs.size(); i++) {
            String entry = "<b>" + shortInputs.get(i) + "</b> " + shortActions.get(i);
            if (row != null && Display.rows(row + " · " + entry) <= 1.0) {
                row = row + " · " + entry;
            } else {
                if (row != null) lines.add(row);
                row = entry;
            }
        }
        if (row != null) lines.add(row);
        return lines;
    }

    /** Whether {@link #compact()} was asked for. */
    public boolean isCompact() {
        return compact;
    }

    /** Called once per loop by {@code RobotOpMode}. Index loop: no iterator per loop. */
    public void update() {
        for (int i = 0; i < triggers.size(); i++) {
            triggers.get(i).poll();
        }
    }

    /**
     * Polls only the triggers marked {@link Trigger#duringInit()}. Called every INIT loop by
     * {@code RobotOpMode}, where everything else stays unarmed so a button held through PLAY is
     * not a press and nothing drives before the match.
     */
    public void updateDuringInit() {
        for (int i = 0; i < triggers.size(); i++) {
            Trigger trigger = triggers.get(i);
            if (trigger.duringInit) trigger.poll();
        }
    }

    /**
     * Treat every button as already in its current state, so one held through PLAY — say B, still
     * down from choosing Red in INIT — does not count as a fresh press. Called at PLAY.
     */
    public void prime() {
        for (int i = 0; i < triggers.size(); i++) {
            triggers.get(i).prime();
        }
    }

    public String title() {
        return title;
    }

    /** Every label, in the order bound. */
    public List<String> labels() {
        return labels;
    }

    /** One polled condition and what it does on its edges. */
    public static final class Trigger {
        private final BooleanSupplier condition;
        private boolean last;
        private final List<Runnable> onRise = new ArrayList<>();
        private final List<Runnable> onFall = new ArrayList<>();
        private final List<Command> held = new ArrayList<>();
        private boolean duringInit;

        Trigger(BooleanSupplier condition) {
            this.condition = condition;
        }

        /**
         * Also live during INIT, before PLAY. For setting state with nothing moving: zeroing the
         * turret at its home mark, say. Never for anything that drives a mechanism. The Controls
         * page labels it "(also in INIT)".
         */
        public Trigger duringInit() {
            duringInit = true;
            return this;
        }

        /**
         * Run {@code action} once when pressed. For one-shot calls on a subsystem
         * ({@code robot.drive::resetHeading}) — no command, so nothing competes with the
         * subsystem's own update.
         */
        public Trigger onPress(Runnable action) {
            onRise.add(action);
            return this;
        }

        /**
         * Run {@code action} once when released. With {@link #onPress}, this is how a hold-to-run
         * mechanism is bound without a command ({@code onPress(intake::intake).onRelease(intake::idle)}).
         */
        public Trigger onRelease(Runnable action) {
            onFall.add(action);
            return this;
        }

        /** Schedule {@code command} when pressed; it runs to its own end. */
        public Trigger onTrue(Command command) {
            onRise.add(command::schedule);
            return this;
        }

        /** Run {@code command} while held; cancel it on release. */
        public Trigger whileHeld(Command command) {
            held.add(command);
            onFall.add(command::cancel);
            return this;
        }

        void prime() {
            last = condition.getAsBoolean();
        }

        void poll() {
            boolean now = condition.getAsBoolean();
            if (now && !last) {
                for (int i = 0; i < onRise.size(); i++) onRise.get(i).run();
            }
            if (!now && last) {
                for (int i = 0; i < onFall.size(); i++) onFall.get(i).run();
            }
            if (now) {
                for (int i = 0; i < held.size(); i++) {
                    Command command = held.get(i);
                    if (!command.isScheduled()) command.schedule();
                }
            }
            last = now;
        }
    }
}
