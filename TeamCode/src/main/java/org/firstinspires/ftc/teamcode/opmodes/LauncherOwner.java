package org.firstinspires.ftc.teamcode.opmodes;

/**
 * Who has Basic Drive's launcher, and so when it spins down. Pure: the OpMode asks it what a press
 * does and spins the launcher up or down as told, so a test drives every case.
 *
 * <p>The rules, in the words a drive team uses:
 * <ul>
 *   <li><b>Letting go of Square means "done shooting", a few seconds later.</b> A launch-spot
 *       press that fires ({@code TeleOpConfig.goToSpotAlsoFires}) spins the launcher up if it is
 *       idle, and when the press ends the launcher idles, whoever spun it up (mentor, 7 Nov 2026:
 *       the release is the driver saying the volley is over). It idles
 *       {@code TeleOpConfig.launcherKeepSpinningAfterSquareS} after the press ends, not at once
 *       (#497): at Belding Ultraviolet stopped and restarted the launcher within a second 48
 *       times, and 12 of Infrared's 35 FIRE presses found it below speed. A Square pressed again in
 *       that time finds it at speed; a Fire (the driver's Circle) in that time takes it over, and it
 *       then stays at launch speed.</li>
 *   <li><b>A Fire from idle spins it up, and it stays up.</b> Nothing idles a launcher that a Fire
 *       spun up but a Square press ending: the match layout has no spin up / idle toggle (mentor,
 *       4 Dec 2026; with the idle speed nobody used it). A Fire during a Square volley changes
 *       nothing, and the OpMode holds its feed back, so the volley still waits for the spot, aim and
 *       speed.</li>
 * </ul>
 */
final class LauncherOwner {

    /** {@code LINGER}: a Square press has ended and the launcher is still spinning for a moment. */
    enum Owner { NONE, SPOT, OPERATOR, LINGER }

    /** What the OpMode does to the launcher after a press. */
    enum Effect { SPIN_UP, SPIN_DOWN, KEEP }

    private Owner owner = Owner.NONE;
    private double lingerUntilS;

    Owner owner() {
        return owner;
    }

    /** The launcher is asked for launch speed. */
    boolean spinning() {
        return owner != Owner.NONE;
    }

    /**
     * A Fire, at the press (the driver's Circle; the name is from when the operator fired). From idle it spins up, unless unjam is
     * held (that press feeds nothing); a spinning launcher is left as it is.
     */
    Effect operatorFire(boolean unjamHeld) {
        if (owner == Owner.LINGER && !unjamHeld) owner = Owner.OPERATOR; // the Fire's now: it stays at launch speed
        if (owner != Owner.NONE || unjamHeld) return Effect.KEEP;
        owner = Owner.OPERATOR;
        return Effect.SPIN_UP;
    }

    /** A Square press that fires has started: the launcher is the press's until it ends. */
    Effect spotPressStarted() {
        boolean wasIdle = owner == Owner.NONE;
        owner = Owner.SPOT;
        return wasIdle ? Effect.SPIN_UP : Effect.KEEP;
    }

    /**
     * That press has ended (let go, sticks moved, timed out, pose lost): done shooting. It idles
     * now, or with {@code keepSpinningS} above zero it keeps spinning that long ({@link #tick}).
     *
     * @param nowS          a clock, seconds
     * @param keepSpinningS how long the launcher stays at speed after the press; 0, negative or
     *                      NaN idles it at once
     */
    Effect spotPressEnded(double nowS, double keepSpinningS) {
        if (owner == Owner.NONE) return Effect.KEEP;
        if (keepSpinningS > 0.0) {
            owner = Owner.LINGER;
            lingerUntilS = nowS + keepSpinningS;
            return Effect.KEEP;
        }
        owner = Owner.NONE;
        return Effect.SPIN_DOWN;
    }

    /** Every loop: idles a launcher left spinning after a Square press once its time is up. */
    Effect tick(double nowS) {
        if (owner != Owner.LINGER || nowS < lingerUntilS) return Effect.KEEP;
        owner = Owner.NONE;
        return Effect.SPIN_DOWN;
    }
}
