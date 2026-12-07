package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.subsystems.LaneTracker;

/**
 * A bench experiment for Bench: Launch Test only (spike, 7 Dec 2026, 20245 hood K): each ball of a volley at its
 * own launch speed, POLLEN plain and NECTAR boosted, from the lane order the colour tracker holds when FIRE is
 * pressed. Off by default; nothing in a match uses it.
 *
 * <p>Why it might work: the wheels come back from a shot's dip in about 0.1 s and a 40 ticks/s change takes
 * about 0.1 to 0.15 s more, while the ball before a NECTAR leaves it 0.38 to 0.50 s ahead (6 Dec 2026 logs,
 * feed 2600). The ball after a NECTAR leaves only 0.18 to 0.30 s behind it, on wheels the NECTAR's own dip
 * has slowed, and on the LAUNCHING DATA sheet (Tests 1 to 3) that POLLEN went in 53 of 72 against 61 of 72
 * after a POLLEN. So a second switch, {@link #nectarPauseS}, stops the feeder for that long once the NECTAR's
 * shot is counted, the gate held open so it never closes onto a ball.
 *
 * <p>How it counts: ball {@code k} of the volley is the one after {@code k} counted launches
 * ({@code launcher.launched()}, the wheels' dips on a robot without the throat beam). A dip the counter misses
 * shifts every later ball's speed by one; the match log has each count, so a bench run shows how often.
 *
 * <p>Pure: no SDK, no allocation per loop.
 */
@Configurable
public final class PerBallSpeed {

    /** On: each ball at its own speed. Off: Launch Test as before. Panels. */
    public static boolean enabled = false;

    /**
     * Seconds the feeder stops once a NECTAR's shot is counted, to space the ball behind it; 0 is no pause.
     * Only with {@link #enabled}. Capped at {@link #MAX_PAUSE_S}. Panels.
     */
    public static double nectarPauseS = 0.0;

    /** A pause longer than this is a typo. */
    static final double MAX_PAUSE_S = 1.0;

    private final boolean[] nectar = new boolean[LaneTracker.SLOTS];
    private final char[] letters = new char[LaneTracker.SLOTS];
    private int balls;
    private int launchedAtStart;
    private int lastLaunched;
    private boolean firing;
    private double pauseUntilS = Double.NaN;

    /** FIRE pressed: takes the lane's order now, front first, and the launch count. */
    public void start(LaneTracker lane, int launched) {
        balls = 0;
        for (int i = 0; i < LaneTracker.SLOTS; i++) {
            LaneTracker.Piece p = lane.slot(i);
            nectar[i] = isNectar(p);
            letters[i] = letter(p);
            if (p != null) balls = i + 1;
        }
        launchedAtStart = launched;
        lastLaunched = launched;
        firing = true;
        pauseUntilS = Double.NaN;
    }

    /** FIRE let go. */
    public void end() {
        firing = false;
        pauseUntilS = Double.NaN;
    }

    public boolean firing() {
        return firing;
    }

    /**
     * One loop while firing: {@code launched} the launch count now. Returns the index of the ball just counted
     * (0 the first), or -1 when none was counted this loop. Starts the pause when that ball was a NECTAR.
     */
    public int step(int launched, double nowS) {
        if (!firing || launched <= lastLaunched) return -1;
        lastLaunched = launched;
        int counted = launched - launchedAtStart - 1;
        if (counted >= 0 && counted < balls && nectar[counted] && pauseS() > 0.0) {
            pauseUntilS = nowS + pauseS();
        }
        return counted;
    }

    /** Index of the next ball to leave, 0 the first; past the order once every ball is counted. */
    public int nextIndex() {
        return lastLaunched - launchedAtStart;
    }

    /**
     * Whether the next ball is a NECTAR: while firing, from the order taken at FIRE; otherwise the lane's front
     * piece now, so the wheels already sit at the first ball's speed when FIRE is pressed.
     */
    public boolean nextIsNectar(LaneTracker lane) {
        if (!firing) return isNectar(lane.slot(0));
        int i = nextIndex();
        return i >= 0 && i < balls && nectar[i];
    }

    /** Whether the feeder is held for the pause after a NECTAR. */
    public boolean pausing(double nowS) {
        return firing && !Double.isNaN(pauseUntilS) && nowS < pauseUntilS;
    }

    /** The order taken at FIRE, front first: P POLLEN, N NECTAR, ? unknown, _ empty. */
    public String order() {
        return new String(letters);
    }

    /** The launch speed for the next ball: {@code plain}, plus {@code boost} for a NECTAR. Pure. */
    static double speedFor(boolean nectar, double plain, double boost) {
        return nectar && boost > 0.0 ? plain + boost : plain;
    }

    /** {@link #nectarPauseS}, guarded: NaN or below 0 is none, never above {@link #MAX_PAUSE_S}. */
    static double pauseS() {
        double s = nectarPauseS;
        return s > 0.0 ? Math.min(s, MAX_PAUSE_S) : 0.0;
    }

    /** Either alliance's NECTAR: the bench may load either, and the reject keeps the other's out of a match. */
    static boolean isNectar(LaneTracker.Piece p) {
        return p == LaneTracker.Piece.RED_NECTAR || p == LaneTracker.Piece.BLUE_NECTAR;
    }

    private static char letter(LaneTracker.Piece p) {
        if (p == null) return '_';
        switch (p) {
            case POLLEN: return 'P';
            case RED_NECTAR:
            case BLUE_NECTAR: return 'N';
            default: return '?';
        }
    }
}
