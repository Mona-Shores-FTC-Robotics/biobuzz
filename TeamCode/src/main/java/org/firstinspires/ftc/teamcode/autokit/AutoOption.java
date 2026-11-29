package org.firstinspires.ftc.teamcode.autokit;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Something about an Auto the drive team may change during INIT, at the field, without a new
 * export: which PARK spot it ends on, or when a wait gives up on the match clock. A generated Auto
 * lists its options in {@code OPTIONS}; the OpMode shows them on the INIT page and the generated
 * {@code build} reads the drive team's picks through {@link AutoKit#pick} and
 * {@link AutoKit#seconds}, falling back to the drawing's own value when nothing was picked.
 *
 * <p>The Auto Builder writes these. The drawing's value is always the default: an Auto nobody
 * touches in INIT runs exactly as drawn.
 */
public final class AutoOption {

    /** The option that picks the PARK spot (the endgame guard's park and the Auto's last drive). */
    public static final String PARK = "Park";

    /**
     * The one choice between the park and one more TIP, the same row on the INIT menu of R-Solo and
     * the NoCross pair ({@link #withEndgame}: added by the kit, never drawn), set by the drive team per
     * match after talking to the partner (mentor, 22 Nov 2026). The paired three-TIP Autos have no such
     * row and always run TIPS FIRST ({@link #tipsFirstOnly}; mentor, 28 Nov 2026). {@link #TIPS_FIRST}, the default (mentor, 27 Nov
     * 2026): a volley whose last piece is out by 30 s comes first, and the park may be lost.
     * {@link #PARK_FIRST}: the endgame guard goes for a volley only when the park still fits after it,
     * for a qualifier where our AUTO PARK decides SWARM.
     */
    public static final String ENDGAME = "Endgame";
    /** {@link #ENDGAME}'s choices, in order: the default first. */
    public static final String TIPS_FIRST = "TIPS FIRST";
    public static final String PARK_FIRST = "PARK FIRST";
    /** {@link #TIPS_FIRST}'s index among {@link #ENDGAME}'s choices: the first, the default. */
    public static final int TIPS_FIRST_INDEX = 0;
    /** {@link #PARK_FIRST}'s index among {@link #ENDGAME}'s choices. */
    public static final int PARK_FIRST_INDEX = 1;

    /**
     * Whether an Auto takes the human player's NECTAR: a row the kit adds to the INIT menu of every Auto
     * that uses a {@link #NECTAR_COMMANDS NECTAR command} ({@link #withNectar}: never drawn). {@link #NECTAR_OFF},
     * the default until the transfer works on the robot (mentor, 29 Nov 2026), runs the Auto POLLEN only:
     * no CallNectar light, no hold for the roll, no NECTAR shot ({@code AutoKit}). {@link #NECTAR_ON} runs it
     * as drawn.
     *
     * <p>It is also the reserved name of a drawn route choice that follows the row ({@code AutoKit.route}):
     * its first leg, {@link #NECTAR_OFF}, on OFF, its second, {@link #NECTAR_ON}, on ON, so one drawing holds
     * what differs beyond the dropped cards (R-Solo: OFF faces the HIVE for its third volley, ON turns the intake
     * to the LOADING ZONE; mentor, 29 Nov 2026). Like {@link #PRIORITY} it is no row of its own: the drawn choice
     * is left off the menu and the kit's row decides.
     */
    public static final String NECTAR = "NECTAR";
    /** {@link #NECTAR}'s choices, in order: the default first. */
    public static final String NECTAR_OFF = "OFF";
    public static final String NECTAR_ON = "ON";
    /** {@link #NECTAR_ON}'s index among {@link #NECTAR}'s choices. */
    public static final int NECTAR_ON_INDEX = 1;
    /**
     * The commands that exist only for the human player's NECTAR: the light that calls the roll, the
     * intake run while a wait holds for it, and the one-piece shot that fires it. With {@link #NECTAR}
     * OFF the kit drops each, and a wait run alongside CatchNectar is resolved at once as if the
     * NECTAR never came.
     */
    public static final List<String> NECTAR_COMMANDS =
            Collections.unmodifiableList(Arrays.asList("CallNectar", "CatchNectar", "LaunchOneAimed"));

    /**
     * The reserved name of a drawn route choice between a third TIP and the park (R-Clockwise's), the
     * TIP's leg first. It is not a row of its own: {@code AutoKit.route} drives its TIP leg on
     * {@link #TIPS_FIRST} and its park leg on {@link #PARK_FIRST}, so {@link #ENDGAME} decides both
     * the guard and the leg, and {@link #withEndgame} leaves it off the menu.
     */
    public static final String PRIORITY = "Priority";
    /** The option that picks what a stop's shot goes by: the camera's sight of the CELL, or the clock. */
    public static final String SHOT_TRIGGER = "Shot trigger";
    /** {@link #SHOT_TRIGGER}'s choices, the camera first: the drawing's. */
    public static final String CAMERA = "CAMERA";
    public static final String TIMER = "TIMER";

    public enum Kind {
        /** One of a few named choices; the first is the drawing's. */
        CHOICE,
        /**
         * The wait for a TIP: a wait's limit on the match clock, which the drive team moves as
         * it is ("waiting for TIP 1 until 9 s"; "waiting for partner's TIP until 9 s" when the
         * drawing does not say which TIP).
         */
        MATCH_SECONDS,
        /** A time on the match clock the Auto acts on, seconds since it started, set as it is. */
        TIME,
        /** Nothing to change: what this Auto assumes of the partner's, shown so the two robots' settings match. */
        PARTNER
    }

    /** What the generated code asks for it by: {@link #PARK}, or a wait's label. */
    public final String name;
    public final Kind kind;
    /** {@link Kind#CHOICE}: the choices, the drawing's first. Empty otherwise. */
    public final List<String> choices;
    /** {@link Kind#MATCH_SECONDS}, {@link Kind#TIME}: the drawing's time. NaN otherwise. */
    public final double drawnSeconds;
    /**
     * {@link Kind#PARTNER}: the choice option this follows, or null; {@link #choices} then holds
     * what the partner must be set to for each of that option's choices, in its order.
     */
    public final String follows;
    /**
     * {@link Kind#MATCH_SECONDS}: which TIP of the match the wait is for, 1 to 3, as the drawing
     * says; 0 when it does not. The INIT page names it: "waiting for TIP 2".
     */
    public final int tip;

    private AutoOption(String name, Kind kind, List<String> choices, double drawnSeconds) {
        this(name, kind, choices, drawnSeconds, null, 0);
    }

    private AutoOption(String name, Kind kind, List<String> choices, double drawnSeconds, String follows) {
        this(name, kind, choices, drawnSeconds, follows, 0);
    }

    private AutoOption(String name, Kind kind, List<String> choices, double drawnSeconds, String follows, int tip) {
        this.name = name;
        this.kind = kind;
        this.choices = choices;
        this.drawnSeconds = drawnSeconds;
        this.follows = follows;
        this.tip = tip;
    }

    /** What the INIT page calls the TIP a {@link Kind#MATCH_SECONDS} wait is for: "TIP 2", or "partner's TIP". */
    public String tipName() {
        return tip > 0 ? "TIP " + tip : "partner's TIP";
    }

    /** The PARK spot: the drawing's first, then the others the drive team may pick. */
    public static AutoOption park(String drawn, String... others) {
        String[] all = new String[others.length + 1];
        all[0] = drawn;
        System.arraycopy(others, 0, all, 1, others.length);
        return choice(PARK, all);
    }

    /** One of {@code choices}; the first is the drawing's. */
    public static AutoOption choice(String name, String... choices) {
        if (choices.length < 2) throw new IllegalArgumentException(name + " needs at least two choices");
        return new AutoOption(name, Kind.CHOICE, Collections.unmodifiableList(Arrays.asList(choices.clone())), Double.NaN);
    }

    /** A wait's time limit on the match clock, {@code drawnSeconds} as drawn. */
    public static AutoOption matchSeconds(String name, double drawnSeconds) {
        if (!(drawnSeconds >= 0)) throw new IllegalArgumentException(name + ": " + drawnSeconds + " s");
        return new AutoOption(name, Kind.MATCH_SECONDS, Collections.<String>emptyList(), drawnSeconds);
    }

    /** {@link #matchSeconds(String, double)} for a wait whose drawing says which TIP it is for, 1 to 3. */
    public static AutoOption matchSeconds(String name, double drawnSeconds, int tip) {
        if (!(drawnSeconds >= 0)) throw new IllegalArgumentException(name + ": " + drawnSeconds + " s");
        if (tip < 1 || tip > 3) throw new IllegalArgumentException(name + ": TIP " + tip);
        return new AutoOption(name, Kind.MATCH_SECONDS, Collections.<String>emptyList(), drawnSeconds, null, tip);
    }

    /** A time on the match clock the Auto acts on ("T2"), {@code drawnSeconds} as drawn. */
    public static AutoOption time(String name, double drawnSeconds) {
        if (!(drawnSeconds >= 0)) throw new IllegalArgumentException(name + ": " + drawnSeconds + " s");
        return new AutoOption(name, Kind.TIME, Collections.<String>emptyList(), drawnSeconds);
    }

    /** {@link #ENDGAME}: TIPS FIRST (the default) or PARK FIRST. */
    public static AutoOption endgame() {
        return choice(ENDGAME, TIPS_FIRST, PARK_FIRST);
    }

    /**
     * The INIT menu of an Auto whose generated {@code OPTIONS} are {@code drawn}: those, without a
     * {@link #PRIORITY} route choice (it follows {@link #ENDGAME}), then the {@link #ENDGAME} row.
     * What {@code BuiltAuto} shows and the simulator picks from, for an Auto with the row (R-Solo and
     * the NoCross pair); a paired three-TIP Auto has none ({@link #tipsFirstOnly}).
     */
    public static AutoOption[] withEndgame(AutoOption... drawn) {
        List<AutoOption> out = drawnRows(drawn);
        out.add(endgame());
        return out.toArray(new AutoOption[0]);
    }

    /**
     * The INIT menu of an Auto that always runs {@link #TIPS_FIRST} (the paired three-TIP Autos, RightUnderHive,
     * LeftUnderHive and Clockwise; mentor, 28 Nov 2026): {@code drawn} without a {@link #PRIORITY} route choice and
     * with no {@link #ENDGAME} row. Nothing then picks PARK FIRST, so the kit reads the Endgame as unpicked, which
     * is TIPS FIRST, and a {@link #PRIORITY} route drives its TIP leg.
     */
    public static AutoOption[] tipsFirstOnly(AutoOption... drawn) {
        return drawnRows(drawn).toArray(new AutoOption[0]);
    }

    /** {@link #NECTAR}: OFF (the default) or ON. */
    public static AutoOption nectar() {
        return choice(NECTAR, NECTAR_OFF, NECTAR_ON);
    }

    /** Whether an Auto whose generated {@code COMMANDS} are {@code commands} uses one of {@link #NECTAR_COMMANDS}. */
    public static boolean usesNectar(String... commands) {
        for (String command : commands) if (NECTAR_COMMANDS.contains(command)) return true;
        return false;
    }

    /**
     * {@code menu}, with the {@link #NECTAR} row when the Auto uses a NECTAR command: after the drawn rows, before
     * the {@link #ENDGAME} row, which stays last where there is one. Else the same rows.
     */
    public static AutoOption[] withNectar(AutoOption[] menu, String... commands) {
        if (!usesNectar(commands)) return menu;
        List<AutoOption> out = new java.util.ArrayList<>(Arrays.asList(menu));
        int at = !out.isEmpty() && ENDGAME.equals(out.get(out.size() - 1).name) ? out.size() - 1 : out.size();
        out.add(at, nectar());
        return out.toArray(new AutoOption[0]);
    }

    private static List<AutoOption> drawnRows(AutoOption... drawn) {
        List<AutoOption> out = new java.util.ArrayList<>();
        for (AutoOption option : drawn) {
            if (PRIORITY.equals(option.name) || ENDGAME.equals(option.name) || NECTAR.equals(option.name)) continue;
            out.add(option);
        }
        return out;
    }

    /** {@link #SHOT_TRIGGER}: the camera (the drawing's) or the timer. */
    public static AutoOption shotTrigger() {
        return choice(SHOT_TRIGGER, CAMERA, TIMER);
    }

    /**
     * What this Auto assumes of its partner: the Auto the other robot runs ({@code name},
     * "L-Clockwise"), and, for each choice of this Auto's option {@code follows}, what the partner's
     * same option must be set to. Shown on the INIT page; the drive team changes nothing here.
     * {@code partner("L-Clockwise", "Pickup", "GARDEN", "WALL_FLOWER")}: with our Pickup on its
     * first choice the partner's is GARDEN, on its second WALL_FLOWER.
     */
    public static AutoOption partner(String name, String follows, String... partnerSetting) {
        return new AutoOption(name, Kind.PARTNER, Collections.unmodifiableList(Arrays.asList(partnerSetting.clone())),
                Double.NaN, follows);
    }

    @Override
    public String toString() {
        if (kind == Kind.PARTNER) return "partner " + name + (follows == null ? "" : " by " + follows + " " + choices);
        return kind == Kind.CHOICE ? name + " " + choices : name + " at " + drawnSeconds + " s";
    }
}
