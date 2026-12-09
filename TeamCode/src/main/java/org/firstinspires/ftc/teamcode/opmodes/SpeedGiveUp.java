package org.firstinspires.ftc.teamcode.opmodes;

/**
 * The at-speed gate's give-up ({@link TeleOpConfig#atSpeedGiveUpS}): a driver's fire held with the
 * launcher spinning but not at launch speed waits for it at most that long, then feeds anyway, for
 * the rest of the press. Mentor, 8 Dec 2026: on 7 Dec 2026 both robots' right flywheel stalled
 * (7-9 A) with the turret about 30-150 degrees left, mostly during pickups, and overshot its speed
 * for 6 s or more after; the at-speed gate then held Circle with nothing happening, 28 s without a
 * shot in one 19429 TeleOp. Half a second is long enough for a normal volley's dips to recover and
 * short enough that the robot never sits there.
 *
 * <p>The clock counts only while the press is <b>eligible</b> (the launcher was already spinning, not
 * spun up from idle by this press: that one always waits for speed) and not at speed; reaching speed
 * resets it, so each dip gets its own half second. Once it gives up, the press feeds until let go.
 * Speed only gates a feed's start ({@code FeederSubsystem.requestFor}: a held button keeps feeding), so
 * the TeleOp counts a press as eligible only until the feeder runs (mentor, 9 Dec 2026: a volley's dips
 * ran the clock, "gave up" mid-volley to no effect and flashed the light orange while every ball went).
 *
 * <p>The arc turn's give-up ({@link TeleOpConfig#arcTurnGiveUpS}) is a second instance, "at speed"
 * there being "the aim inside the firing arc".
 *
 * <p>Pure: no SDK, no allocation, so a test drives it.
 */
final class SpeedGiveUp {

    private double slowSinceS = Double.NaN;
    private boolean gaveUp;
    private boolean justGaveUp;

    /**
     * One loop.
     *
     * @param fireHeld the driver's fire is held this loop
     * @param atSpeed  the launcher is at launch speed
     * @param eligible the give-up applies: the at-speed gate is enforced and the launcher was spinning before this press
     * @param nowS     a clock, seconds
     * @param giveUpS  how long the press waits for speed; NaN or negative: as long as held
     * @return the press has given up waiting for speed, and feeds without it
     */
    boolean update(boolean fireHeld, boolean atSpeed, boolean eligible, double nowS, double giveUpS) {
        justGaveUp = false;
        if (!fireHeld) {
            slowSinceS = Double.NaN;
            gaveUp = false;
            return false;
        }
        if (gaveUp) return true;
        if (!eligible || atSpeed) {
            slowSinceS = Double.NaN;
            return false;
        }
        if (Double.isNaN(slowSinceS)) slowSinceS = nowS;
        if (!Double.isNaN(giveUpS) && giveUpS >= 0.0 && nowS - slowSinceS >= giveUpS) {
            gaveUp = true;
            justGaveUp = true;
        }
        return gaveUp;
    }

    /** This press has given up waiting for speed. */
    boolean gaveUp() {
        return gaveUp;
    }

    /** It gave up this loop: the one log line. */
    boolean justGaveUp() {
        return justGaveUp;
    }

    /**
     * The robot's orange flash for speed: a held fire, the launcher spinning, not at speed, and the feeder
     * not running, which is the only time anything waits for speed. Once feeding, a dip shows nothing.
     */
    static boolean light(boolean fireHeld, boolean spinning, boolean atSpeed, boolean feeding) {
        return fireHeld && spinning && !atSpeed && !feeding;
    }

    /** The press is waiting for speed this loop (held, eligible, not at speed, not given up). */
    boolean waiting() {
        return !gaveUp && !Double.isNaN(slowSinceS);
    }
}
