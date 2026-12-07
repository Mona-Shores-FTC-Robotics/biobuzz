package org.firstinspires.ftc.teamcode.subsystems;

/**
 * A 5th piece by the intake's two beams, <b>log only</b> (mentor, 6 Dec 2026): nothing reads it to act. The back beam
 * held by a 4th ball resting there ({@link ColorSensorSubsystem#intakeBackFullHoldS}) and the front beam blocked
 * {@link ColorSensorSubsystem#fifthFrontHoldS} too: a 5th in the intake (G407: a robot may not control more than 4).
 * On 19429's bench of 6 Dec 2026 the front beam was never blocked over 0.15 s alone, only with a 4th at the back,
 * where {@link LaneShadow}'s 5th, which also needs the full-spot sensor, caught 2 of 6. When it rises a back-out
 * <i>would</i> run the intake out for {@link ColorSensorSubsystem#shadowFifthOutS}; here it only says so, until a
 * log checked against video shows it is never wrong. Pure: no hardware, no allocation.
 */
public final class FifthByBeams {

    private long frontSinceMs = -1;
    private boolean fifth;
    private boolean fifthRose;
    private long wouldRunOutUntilMs = Long.MIN_VALUE;
    private long lastMs;

    /**
     * One loop.
     *
     * @param nowMs        the loop's clock, ms
     * @param backFull     the back beam held by a resting ball ({@link ColorSensorSubsystem#beamFull})
     * @param frontBlocked the front beam sees a piece now
     * @param frontHoldS   the front beam blocked this long, with the back full, for a 5th, s; NaN or negative: never
     * @param outS         how long a back-out would run the intake out, s
     */
    public void step(long nowMs, boolean backFull, boolean frontBlocked, double frontHoldS, double outS) {
        lastMs = nowMs;
        boolean both = backFull && frontBlocked;
        frontSinceMs = both ? (frontSinceMs < 0 ? nowMs : frontSinceMs) : -1;
        boolean was = fifth;
        fifth = frontSinceMs >= 0 && frontHoldS >= 0 && nowMs - frontSinceMs >= frontHoldS * 1000.0;
        fifthRose = fifth && !was;
        if (fifthRose) wouldRunOutUntilMs = nowMs + Math.round(Math.max(0.0, outS) * 1000.0);
    }

    /** A 5th is in the intake now. */
    public boolean fifth() {
        return fifth;
    }

    /** The 5th rose this step. */
    public boolean fifthRose() {
        return fifthRose;
    }

    /** A back-out would be running the intake out now (it never does). */
    public boolean wouldRunOut() {
        return lastMs < wouldRunOutUntilMs;
    }
}
