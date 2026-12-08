package org.firstinspires.ftc.teamcode.subsystems;

/**
 * Whether a colour sensor has seen our own NECTAR go by since the lane was last let out: a second witness, beside the
 * lane tracker, for the TeleOp's automatic NECTAR boost ({@link ColorSensorSubsystem#fullSpotWitnessesNectar}; mentor,
 * 8 Dec 2026). 20245's full spot sits on the path in, so every piece rolls under it: in the 7 Dec benches and Basic Drive
 * it agreed with the entrance sensor on all 74 pieces it read (44 POLLEN at hue 91 to 100, 30 red NECTAR at 20 to 43, read
 * at brightness 0.3 or more) and missed 3 NECTAR that went by too fast. It only ever adds a NECTAR: one reading in our
 * NECTAR's hue band, bright enough to be a piece, sets it; the lane let out (the feed gate open or an eject) clears it once
 * that ends, so the volley it boosted keeps its speed. Pure: no hardware, no allocation.
 */
public final class OwnNectarSeen {

    private boolean seen;
    private boolean wasReleased;

    /**
     * One loop.
     *
     * @param fresh       a new reading this loop
     * @param brightness  the reading's brightness (alpha)
     * @param hueDeg      its hue, degrees
     * @param above       a piece is bright enough to judge above this; NaN: never
     * @param hueMin      our NECTAR's hue band's low end, degrees (it may wrap through 0: min above max)
     * @param hueMax      its high end; NaN at either end: never (no alliance)
     * @param released    the lane is being let out now: the feed gate open, or an eject
     * @return whether our NECTAR has been seen since the lane was last let out
     */
    public boolean step(boolean fresh, double brightness, double hueDeg, double above, double hueMin, double hueMax,
                        boolean released) {
        if (wasReleased && !released) seen = false;
        wasReleased = released;
        if (fresh && brightness >= above && inBand(hueDeg, hueMin, hueMax)) seen = true;
        return seen;
    }

    /** Our NECTAR seen since the lane was last let out. */
    public boolean seen() {
        return seen;
    }

    /** Whether {@code hue} is in the band, which wraps through 0 when {@code min} is above {@code max}. */
    static boolean inBand(double hue, double min, double max) {
        if (Double.isNaN(hue) || Double.isNaN(min) || Double.isNaN(max)) return false;
        return min <= max ? hue >= min && hue <= max : hue >= min || hue <= max;
    }
}
