package org.firstinspires.ftc.teamcode.autokit;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoublePredicate;
import java.util.function.Supplier;

/**
 * The robot's named commands and triggers: the only names an Auto built in the editor can use.
 *
 * <p>A command is a factory, because a command runs once and an Auto may use the same one several
 * times. It carries its <em>typical</em> time, which the editor's preview uses; on the robot it
 * runs until it finishes or its step's timeout. A trigger is a plain true/false that reads state a
 * subsystem already keeps current; it is only called while a step waits on it, so it must be
 * cheap and must not read hardware itself. A trigger registered with {@link #triggerSince} is
 * about something that <em>happens</em> ("a TIP started"): each wait starts watching it afresh,
 * so it means "since this wait began".
 *
 * <pre>
 * registry.command("LaunchAll", 3.0, () -&gt; robot.launcher.launchAll())
 *         .trigger("IntakeFull", robot.intake::isFull);
 * </pre>
 *
 * <p>{@link #describe()} writes the list for the editor, so nobody types names by hand.
 */
public final class AutoRegistry {

    private final Map<String, Supplier<Command>> commands = new LinkedHashMap<>();
    private final Map<String, Double> typicalSeconds = new LinkedHashMap<>();
    private final Map<String, Supplier<BooleanSupplier>> triggers = new LinkedHashMap<>();
    private final Set<String> grabs = new HashSet<>();
    private final Set<String> parkedVolleys = new HashSet<>();
    private final Map<String, Double> lastPieceSeconds = new LinkedHashMap<>();
    private final Map<String, Approach> approaches = new LinkedHashMap<>();
    /** Triggers registered with {@link #trigger}: true while something is so, not since a wait began. */
    private final Set<String> stateTriggers = new HashSet<>();
    private BooleanSupplier holdTimeLimits = () -> false;
    private DoublePredicate grabTime = seconds -> false;
    private final Set<String> nectarCalls = new HashSet<>();
    private Consumer<Boolean> volleyCallsNectar = on -> { };

    /**
     * What a command does on the drive in to it: while the path card right before the command's
     * card drives, {@link AutoKit} feeds the command's approach the robot's progress, so the command
     * can get ready on the way and need not wait once it starts. A FLOWER pick lowers its stick over
     * the last stretch; a {@code LaunchAll} opens the gate in the last few inches once aimed and at
     * speed, and its card then only finishes the feed. The two stay separate cards: the drive ends
     * where it was drawn, and the command is still the whole command. One object per registered
     * command, reused by every pair in the Auto. Called from the kit's loop: nothing here may block
     * or allocate.
     */
    public interface Approach {
        /** The path card before this command has started driving a path that ends at {@code end}. */
        void started(Pose end);

        /**
         * Once per loop while that path drives: where the robot is and how far, in a straight
         * line, it still has to go to the path's end.
         */
        void approaching(Pose pose, double remainingIn);

        /**
         * The command this prepared for is not going to run now: the guard refused it or parked
         * instead, the path before it was cut short, or another path started first. Put away what
         * {@link #approaching} got ready, if anything.
         */
        void cancel();

        /**
         * Whether what {@link #approaching} started can no longer be taken back without loss: a
         * {@code LaunchAll} whose gate opened on the approach has pieces on their way. A CELL check
         * the approach ran through ({@code AutoKit.firstOf}) then takes its trigger row, which starts
         * with this command, whatever its trigger reads that loop. False by default.
         */
        default boolean committed() {
            return false;
        }
    }

    /**
     * Registers a command.
     *
     * @param typicalS how long it usually takes, in seconds: what the editor's preview shows
     */
    public AutoRegistry command(String name, double typicalS, Supplier<Command> factory) {
        if (factory == null) throw new IllegalArgumentException("Command " + name + " has no factory");
        if (!(typicalS >= 0)) throw new IllegalArgumentException("Command " + name + " needs a typical time >= 0");
        if (commands.put(name, factory) != null) {
            throw new IllegalArgumentException("Command " + name + " is registered twice");
        }
        typicalSeconds.put(name, typicalS);
        return this;
    }

    /**
     * Registers the command that calls the human player's NECTAR (the light). A volley drawn right before it,
     * no card between, is told so as it starts ({@link #volleyCallsNectar}), so it can call the NECTAR itself
     * partway through its feed (mentor, 7 Dec 2026: TIP 2 as early as possible).
     */
    public AutoRegistry nectarCall(String name, double typicalS, Supplier<Command> factory) {
        command(name, typicalS, factory);
        nectarCalls.add(name);
        return this;
    }

    /** Whether {@code name} calls the human player's NECTAR ({@link #nectarCall}). */
    public boolean isNectarCall(String name) {
        return nectarCalls.contains(name);
    }

    /** Who hears, as each volley starts, whether a NECTAR call is drawn right after it. */
    public AutoRegistry onVolleyCallsNectar(Consumer<Boolean> listener) {
        volleyCallsNectar = listener == null ? on -> { } : listener;
        return this;
    }

    /** Told by the kit as a volley starts: whether a NECTAR call ({@link #nectarCall}) is drawn right after it. */
    public void volleyCallsNectar(boolean on) {
        volleyCallsNectar.accept(on);
    }

    /**
     * Registers a grab: a command that drives the robot away from where it is and back there (a
     * FLOWER pick, a GARDEN gather). The endgame guard treats it as it treats a path: it never cuts
     * one short, which would leave the robot somewhere nobody drew a path from, and it does not
     * start one unless {@code typicalS} and the park both still fit.
     */
    public AutoRegistry grab(String name, double typicalS, Supplier<Command> factory) {
        command(name, typicalS, factory);
        grabs.add(name);
        return this;
    }

    /**
     * {@link #command(String, double, Supplier)}, with what the command does on the drive in to it
     * ({@link Approach}): the kit runs it while the path card right before this command's card drives.
     */
    public AutoRegistry command(String name, double typicalS, Supplier<Command> factory, Approach approach) {
        command(name, typicalS, factory);
        if (approach != null) approaches.put(name, approach);
        return this;
    }

    /**
     * {@link #grab(String, double, Supplier)}, with what the grab does on the drive in to it
     * ({@link Approach}): the kit runs it while the path card right before this grab's card drives.
     */
    public AutoRegistry grab(String name, double typicalS, Supplier<Command> factory, Approach approach) {
        grab(name, typicalS, factory);
        if (approach != null) approaches.put(name, approach);
        return this;
    }

    /** The command's {@link Approach}, or null when it has none or {@code name} is not registered. */
    public Approach approach(String name) {
        return approaches.get(name);
    }

    /**
     * While {@code hold} is true, no time limit ends a step: neither a command's timeout nor a
     * "first of" card's "at most" row. The robot's launch cards hold it while the feeder is feeding,
     * so a step's limit only guards the wait for spin-up, and the feed always runs its own set time
     * (mentor, 1 Nov 2026: one number for the feed, not one per step). A trigger row still fires, and
     * the endgame guard still parks.
     */
    public AutoRegistry holdTimeLimitsWhile(BooleanSupplier hold) {
        this.holdTimeLimits = hold == null ? () -> false : hold;
        return this;
    }

    /**
     * Whether the grab now running may take {@code seconds} more than planned: the endgame guard of
     * the {@link AutoKit} built on this registry answers ({@code AutoKit.grantGrabSeconds}), and on a
     * yes the grab's card waits that much longer before its timeout. No when no kit runs it. For a
     * grab's factory to hand its grab (a FLOWER pick's push again after a stall far short).
     */
    public boolean grantGrabSeconds(double seconds) {
        return grabTime.test(seconds);
    }

    /** The kit built on this registry answers {@link #grantGrabSeconds}. */
    void answerGrabTime(DoublePredicate answer) {
        this.grabTime = answer == null ? seconds -> false : answer;
    }

    /** Whether time limits are held now ({@link #holdTimeLimitsWhile}). */
    public boolean timeLimitsHeld() {
        return holdTimeLimits.getAsBoolean();
    }

    /**
     * Registers a volley: a command that launches what the robot holds (LaunchAll). The endgame
     * guard aims at the next one: before a card starts, if every card from it to the next volley,
     * at their typical times, and then that volley's last piece ({@code lastPieceS} after the volley
     * starts) are done before AUTO ends, the robot goes for the volley and does not park until it
     * has fired, since a TIP is worth more than the park ({@link AutoKit#guarded}).
     *
     * @param lastPieceS seconds from the volley's start to its last piece leaving the robot
     */
    public AutoRegistry volley(String name, double typicalS, double lastPieceS, Supplier<Command> factory) {
        if (!(lastPieceS >= 0)) throw new IllegalArgumentException("Volley " + name + " needs a last-piece time >= 0");
        command(name, typicalS, factory);
        lastPieceSeconds.put(name, lastPieceS);
        return this;
    }

    /**
     * {@link #volley(String, double, double, Supplier)}, with what the volley does on the drive in to it
     * ({@link Approach}): LaunchAll opens the gate near the path's end once aimed and at speed.
     */
    public AutoRegistry volley(String name, double typicalS, double lastPieceS, Supplier<Command> factory,
                               Approach approach) {
        volley(name, typicalS, lastPieceS, factory);
        if (approach != null) approaches.put(name, approach);
        return this;
    }

    /**
     * Registers a volley fired where the robot has already parked (LaunchAllAimed, the turret aimed
     * from the park spot): the park is done, so the endgame guard adds no park after it, but its
     * last piece must still be out before AUTO ends, or it does not start ({@link AutoKit#command}).
     * Otherwise as {@link #volley(String, double, double, Supplier)}.
     */
    public AutoRegistry parkedVolley(String name, double typicalS, double lastPieceS, Supplier<Command> factory,
                                     Approach approach) {
        parkedVolley(name, typicalS, lastPieceS, factory);
        if (approach != null) approaches.put(name, approach);
        return this;
    }

    /** {@link #parkedVolley(String, double, double, Supplier, Approach)} with no approach. */
    public AutoRegistry parkedVolley(String name, double typicalS, double lastPieceS, Supplier<Command> factory) {
        volley(name, typicalS, lastPieceS, factory);
        parkedVolleys.add(name);
        return this;
    }

    /** Whether {@code name} was registered with {@link #parkedVolley}. */
    public boolean isParkedVolley(String name) {
        return parkedVolleys.contains(name);
    }

    /** Whether {@code name} was registered with {@link #volley} (or {@link #parkedVolley}). */
    public boolean isVolley(String name) {
        return lastPieceSeconds.containsKey(name);
    }

    /** Seconds from the volley's start to its last piece out; NaN if {@code name} is not a volley. */
    public double lastPieceSeconds(String name) {
        Double seconds = lastPieceSeconds.get(name);
        return seconds == null ? Double.NaN : seconds;
    }

    /** Whether {@code name} was registered with {@link #grab}. */
    public boolean isGrab(String name) {
        return grabs.contains(name);
    }

    /** The command's typical seconds; throws, naming what is registered, if it is unknown. */
    public double typicalSeconds(String name) {
        Double seconds = typicalSeconds.get(name);
        if (seconds == null) {
            throw new IllegalArgumentException("No command named " + name + ". Registered: " + commands.keySet());
        }
        return seconds;
    }

    /** Registers a trigger that is true while {@code check} is. */
    public AutoRegistry trigger(String name, BooleanSupplier check) {
        if (check == null) throw new IllegalArgumentException("Trigger " + name + " has no check");
        triggerSince(name, () -> check);
        stateTriggers.add(name);
        return this;
    }

    /**
     * Whether {@code name} was registered with {@link #trigger}: true while something is so (a CELL
     * is up), so it reads the same on the drive to a wait as in the wait. One registered with
     * {@link #triggerSince} is about what happens after a wait starts, and is not.
     */
    public boolean isStateTrigger(String name) {
        return stateTriggers.contains(name);
    }

    /**
     * Registers a trigger about something that happens. When a wait starts, {@code startWatching}
     * is called once and returns the check that wait uses: it can note where things stand now and
     * say "true" once they have moved on. Called when a wait starts, never per loop.
     */
    public AutoRegistry triggerSince(String name, Supplier<BooleanSupplier> startWatching) {
        if (startWatching == null) throw new IllegalArgumentException("Trigger " + name + " has no check");
        if (triggers.put(name, startWatching) != null) {
            throw new IllegalArgumentException("Trigger " + name + " is registered twice");
        }
        return this;
    }

    /** A new instance of the command; throws, naming what is registered, if it is unknown. */
    public Command command(String name) {
        Supplier<Command> factory = commands.get(name);
        if (factory == null) {
            throw new IllegalArgumentException("No command named " + name + ". Registered: " + commands.keySet());
        }
        return factory.get();
    }

    /**
     * The trigger's check for a wait that starts now; throws, naming what is registered, if it is
     * unknown. Call it when the wait starts, and {@link #requireTrigger} when the Auto is built.
     */
    public BooleanSupplier watch(String name) {
        return startWatching(name).get();
    }

    /** Throws, naming what is registered, if there is no trigger {@code name}. */
    public void requireTrigger(String name) {
        startWatching(name);
    }

    private Supplier<BooleanSupplier> startWatching(String name) {
        Supplier<BooleanSupplier> factory = triggers.get(name);
        if (factory == null) {
            throw new IllegalArgumentException("No trigger named " + name + ". Registered: " + triggers.keySet());
        }
        return factory;
    }

    /**
     * Fails, naming every missing name at once, if an Auto uses anything not registered. Call it at
     * init with a generated Auto's {@code COMMANDS} and {@code TRIGGERS}, so a typo stops the
     * OpMode before the match rather than halfway through it.
     */
    public void requireAll(String[] commandNames, String[] triggerNames) {
        List<String> missing = new ArrayList<>();
        for (String name : commandNames) if (!commands.containsKey(name)) missing.add("command " + name);
        for (String name : triggerNames) if (!triggers.containsKey(name)) missing.add("trigger " + name);
        if (!missing.isEmpty()) {
            throw new IllegalStateException("This Auto uses names the robot has not registered: "
                    + String.join(", ", missing));
        }
    }

    /**
     * The list for the editor, as JSON:
     * {@code {"commands": [{"name": "LaunchAll", "typicalS": 3.0}], "triggers": ["IntakeFull"]}}.
     * Names keep their registration order.
     */
    public String describe() {
        StringBuilder out = new StringBuilder("{\n  \"commands\": [");
        String sep = "\n";
        for (Map.Entry<String, Double> entry : typicalSeconds.entrySet()) {
            out.append(sep).append(String.format(Locale.US, "    {\"name\": %s, \"typicalS\": %s}",
                    quote(entry.getKey()), number(entry.getValue())));
            sep = ",\n";
        }
        out.append(commands.isEmpty() ? "],\n" : "\n  ],\n");
        out.append("  \"triggers\": [");
        sep = "\n";
        for (String name : triggers.keySet()) {
            out.append(sep).append("    ").append(quote(name));
            sep = ",\n";
        }
        out.append(triggers.isEmpty() ? "]\n}\n" : "\n  ]\n}\n");
        return out.toString();
    }

    private static String number(double value) {
        return value == Math.rint(value) ? String.format(Locale.US, "%.1f", value) : Double.toString(value);
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
