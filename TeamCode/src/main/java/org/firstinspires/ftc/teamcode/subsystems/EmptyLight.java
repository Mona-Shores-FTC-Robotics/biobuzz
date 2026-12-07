package org.firstinspires.ftc.teamcode.subsystems;

/**
 * When the indicator light shows the lane empty (white): only once a feed or an eject has emptied it, and until the
 * next piece comes in (mentor, 7 Dec 2026). With the gate shut the gate beam only says "a ball waits at the gate",
 * and a beam that drops out (19429's, misaligned, read clear up to 15 s with balls behind the shut gate) must never
 * turn the light white with balls in. So the gate beam's empty ({@code Robot.laneEmptyByBeam}) turns the light white
 * only while the lane is being let out (the feed gate open, or an eject) or for {@link IndicatorSubsystem#emptyArmAfterFeedS}
 * after, the time the beam and the entrance sensor need to settle once the driver lets go of Circle. The light then
 * stays white, gate shut or not, until any sign of a piece in the robot: any beam blocked (the intake's front and
 * back beams, the gate beam) or a piece under the entrance colour sensor. A beam that blocks falsely only puts the
 * light out, the safe way. Nothing here stops the intake or moves the gate: it is the light alone. Pure: no hardware,
 * no allocation.
 */
public final class EmptyLight {

    private boolean wasReleased;
    private long armedUntilMs = Long.MIN_VALUE;
    private boolean white;

    /**
     * One loop.
     *
     * @param nowMs       the loop's clock, ms
     * @param released    the lane is being let out now: the feed gate open, or an eject
     * @param emptyByBeam the gate beam's empty ({@code Robot.laneEmptyByBeam}): its beam clear and the entrance quiet
     * @param newPiece    any sign of a piece in the robot: any beam blocked, or a piece at the entrance sensor
     * @param armAfterS   how long after the lane stops being let out an empty may still turn the light white, s
     */
    public void step(long nowMs, boolean released, boolean emptyByBeam, boolean newPiece, double armAfterS) {
        if (released) {
            armedUntilMs = Long.MAX_VALUE;
        } else if (wasReleased) {
            double s = Double.isNaN(armAfterS) || armAfterS < 0.0 ? 0.0 : armAfterS;
            armedUntilMs = nowMs + Math.round(s * 1000.0);
        }
        wasReleased = released;
        if (newPiece) {
            white = false;
        } else if (emptyByBeam && nowMs < armedUntilMs) {
            white = true;
        }
    }

    /** The light shows the lane empty now. */
    public boolean white() {
        return white;
    }
}
