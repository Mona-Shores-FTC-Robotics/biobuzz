package org.firstinspires.ftc.teamcode.subsystems;

import java.util.Locale;

/**
 * What is in the transfer lane, slot by slot, from one colour sensor at its entrance. Data only:
 * nothing decides anything from it yet. Its guess goes to the match log next to the raw readings,
 * so a session with known loads shows whether it can be trusted.
 *
 * <p>The lane holds {@link #SLOTS} pieces behind the closed gate. The sensor looks down at the
 * entrance, just past the star wheels, which is also the fourth slot. So the tracker never sees a
 * slot; it keeps a queue:
 *
 * <ul>
 *   <li>a piece <b>arriving</b> under the sensor (brightness rises above {@code presentAbove})
 *       while the lane runs inward joins the back, as the colour it shows;</li>
 *   <li>while it stays there, the brightest reading names its colour (a piece at the edge of the
 *       spot reads dimmer than one under it);</li>
 *   <li>a <b>shot</b> takes the front piece;</li>
 *   <li>a piece <b>leaving</b> under the sensor while the lane runs outward (eject, unjam) takes
 *       the back piece;</li>
 *   <li>an OpMode <b>eject</b> ({@link #ejected}) empties the count at once, since it clears the
 *       whole lane;</li>
 *   <li>the gate beam calling the lane <b>empty</b> after a feed ({@link #emptied}) empties the count
 *       too, so a shot the launcher did not count leaves no ghost piece at the front.</li>
 * </ul>
 *
 * <p>Presence has hysteresis: it starts above {@code presentAbove} and ends below
 * {@code leaveBelow}, so a piece wobbling at the threshold counts once. The first reading only
 * sets whether something is already there, so a preload sitting under the sensor at INIT is not
 * counted again. A count that goes past full or below empty is a counting error; it is kept at the
 * limit and counted ({@link #overflows()}, {@link #underflows()}) so a log shows how often.
 *
 * <p>Pure: no SDK, no allocation per loop, so a test can drive it.
 */
public final class LaneTracker {

    /** What a slot holds. NECTAR comes in each alliance's colour. */
    public enum Piece { POLLEN, RED_NECTAR, BLUE_NECTAR, UNKNOWN }

    /** Pieces the lane holds behind the closed gate. */
    public static final int SLOTS = 4;

    /** An Autonomous starts with this many POLLEN loaded (the drive team always loads four). */
    public static final int AUTO_PRELOAD = 4;

    /** slots[0] is the front, the next piece to fire. */
    private final Piece[] slots = new Piece[SLOTS];
    private int count;
    private boolean baselineSet;
    private boolean present;
    /** The back slot is the piece under the sensor now, so its colour may still improve. */
    private boolean namingBack;
    /** An eject emptied the count, so the pieces still leaving past the sensor are not a counting error. */
    private boolean ejecting;
    private double brightest = Double.NEGATIVE_INFINITY;
    private int overflows;
    private int underflows;
    private int ghosts;
    private String event;
    private boolean arrived;

    /** Declare what is loaded, front to back all {@code piece}, before the first reading. */
    public void fill(Piece piece, int n) {
        count = Math.max(0, Math.min(SLOTS, n));
        for (int i = 0; i < SLOTS; i++) slots[i] = i < count ? piece : null;
        namingBack = false;
    }

    /** The OpMode ejects: every held piece is leaving, so the count goes to zero. Call it after {@link #step}, so its event is kept. */
    public void ejected() {
        if (count > 0) event = "lane: ejected, count reset to 0";
        for (int i = 0; i < SLOTS; i++) slots[i] = null;
        count = 0;
        namingBack = false;
        ejecting = true;
    }

    /**
     * The lane is empty by another witness (the gate beam, {@code Robot.laneEmptyByBeam}, once a feed or an eject has
     * let the lane out): any piece still counted is a ghost, so the count goes to zero. A shot the launcher did not
     * count leaves its piece at the front, and every later piece queues behind it: 20245's logs of 8 Dec 2026 still
     * counted pieces after 43 of 94 feeds the gate beam called empty, and dropped 15 real arrivals as "the lane
     * counted full". Call it after {@link #step}, so its event is kept.
     */
    public void emptied() {
        if (count == 0) return;
        event = String.format(Locale.US, "lane: empty by the gate beam, %d counted piece(s) dropped (%s)",
                count, lettersFrontToBack());
        ghosts += count;
        for (int i = 0; i < SLOTS; i++) slots[i] = null;
        count = 0;
        namingBack = false;
    }

    /**
     * One loop.
     *
     * @param fresh        whether the sensor was read this loop; brightness and piece are ignored if not
     * @param brightness   the reading's brightness (the clear channel)
     * @param piece        the reading's colour, from {@link #classify}
     * @param outward      the lane runs toward the intake this loop (eject, unjam)
     * @param shot         the launcher counted a shot this loop
     * @param presentAbove a piece is there above this brightness; NaN turns arrival and leaving off
     * @param leaveBelow   and gone below this; NaN means the same as {@code presentAbove}
     */
    public void step(boolean fresh, double brightness, Piece piece, boolean outward, boolean shot,
                     double presentAbove, double leaveBelow) {
        if (!outward) ejecting = false;
        event = null;
        arrived = false;
        if (shot) {
            if (count > 0) {
                removeFront();
                event = String.format(Locale.US, "lane: shot, %d left", count);
            } else {
                underflows++;
                event = "lane: shot with the lane counted empty (a count was missed)";
            }
        }
        if (!fresh || Double.isNaN(presentAbove) || Double.isNaN(brightness)) return;
        double leave = Double.isNaN(leaveBelow) ? presentAbove : Math.min(leaveBelow, presentAbove);
        boolean now = present ? brightness > leave : brightness > presentAbove;
        if (!baselineSet) {
            baselineSet = true;
            present = now;
            return;
        }
        if (now && !present) {
            if (!outward) {
                arrived = true;
                if (count < SLOTS) {
                    slots[count++] = piece;
                    namingBack = true;
                    brightest = brightness;
                    event = String.format(Locale.US, "lane: %s in, %d in the lane", piece, count);
                } else {
                    overflows++;
                    namingBack = false;
                    event = "lane: a piece arrived with the lane counted full (a count was wrong)";
                }
            }
        } else if (now) {
            if (namingBack && count > 0 && brightness > brightest) {
                slots[count - 1] = piece;
                brightest = brightness;
            }
        } else if (present) {
            namingBack = false;
            brightest = Double.NEGATIVE_INFINITY;
            if (outward) {
                if (count > 0) {
                    slots[--count] = null;
                    event = String.format(Locale.US, "lane: a piece out past the sensor, %d left", count);
                } else if (!ejecting) {
                    underflows++;
                    event = "lane: a piece out past the sensor with the lane counted empty";
                }
            }
        }
        present = now;
    }

    private void removeFront() {
        for (int i = 1; i < count; i++) slots[i - 1] = slots[i];
        slots[--count] = null;
        if (count == 0) namingBack = false;
    }

    /**
     * Which piece a hue is: inside POLLEN's range, red NECTAR's, blue NECTAR's, or none. A range
     * whose min is above its max wraps through 0° (red does). NaN bounds or a NaN hue give UNKNOWN.
     */
    public static Piece classify(double hueDeg, double pollenMin, double pollenMax,
                                 double redMin, double redMax, double blueMin, double blueMax) {
        if (inRange(hueDeg, pollenMin, pollenMax)) return Piece.POLLEN;
        if (inRange(hueDeg, redMin, redMax)) return Piece.RED_NECTAR;
        if (inRange(hueDeg, blueMin, blueMax)) return Piece.BLUE_NECTAR;
        return Piece.UNKNOWN;
    }

    static boolean inRange(double h, double min, double max) {
        if (Double.isNaN(h) || Double.isNaN(min) || Double.isNaN(max)) return false;
        return min <= max ? h >= min && h <= max : h >= min || h <= max;
    }

    /** Pieces counted in the lane. */
    public int count() {
        return count;
    }

    public boolean full() {
        return count >= SLOTS;
    }

    /** Slot {@code i}, 0 the front; null when empty. */
    /**
     * {@code alliance}'s own NECTAR in any slot, as the lane last saw it; no alliance: false. An UNKNOWN piece never counts.
     */
    public boolean holdsOwnNectar(org.firstinspires.ftc.teamcode.util.Alliance alliance) {
        Piece ours = alliance == org.firstinspires.ftc.teamcode.util.Alliance.RED ? Piece.RED_NECTAR
                : alliance == org.firstinspires.ftc.teamcode.util.Alliance.BLUE ? Piece.BLUE_NECTAR : null;
        if (ours == null) return false;
        for (int i = 0; i < SLOTS; i++) if (slot(i) == ours) return true;
        return false;
    }

    /** How many slots hold {@code alliance}'s own NECTAR, as the lane last saw them; no alliance: 0. */
    public int ownNectarCount(org.firstinspires.ftc.teamcode.util.Alliance alliance) {
        Piece ours = alliance == org.firstinspires.ftc.teamcode.util.Alliance.RED ? Piece.RED_NECTAR
                : alliance == org.firstinspires.ftc.teamcode.util.Alliance.BLUE ? Piece.BLUE_NECTAR : null;
        if (ours == null) return 0;
        int n = 0;
        for (int i = 0; i < SLOTS; i++) if (slot(i) == ours) n++;
        return n;
    }

    public Piece slot(int i) {
        return i >= 0 && i < count ? slots[i] : null;
    }

    /** Whether a piece is under the sensor, as of the last fresh reading. */
    public boolean present() {
        return present;
    }

    /** Pieces that arrived with the lane already counted full. */
    public int overflows() {
        return overflows;
    }

    /** Shots or outward pieces with the lane already counted empty. */
    public int underflows() {
        return underflows;
    }

    /** Pieces still counted when another witness called the lane empty ({@link #emptied}). */
    public int ghosts() {
        return ghosts;
    }

    /** This loop's change, for the match log's events; null when nothing changed. */
    public String event() {
        return event;
    }

    /**
     * A piece came in past the sensor in the latest {@link #step}, counted or not (one arriving at a
     * lane counted full is still a piece in): the same moments as the match log's "lane: … in, N in
     * the lane" and "lane: a piece arrived" lines, which {@code read_logs.py cycles} times from.
     */
    public boolean pieceArrived() {
        return arrived;
    }

    /** Front to back, one letter a slot: P POLLEN, R red NECTAR, B blue NECTAR, ? unknown, _ empty. */
    public String lettersFrontToBack() {
        StringBuilder b = new StringBuilder(SLOTS);
        for (int i = 0; i < SLOTS; i++) {
            Piece p = slot(i);
            b.append(p == null ? '_' : p == Piece.POLLEN ? 'P' : p == Piece.RED_NECTAR ? 'R'
                    : p == Piece.BLUE_NECTAR ? 'B' : '?');
        }
        return b.toString();
    }
}
