package org.firstinspires.ftc.teamcode.opmodes;

/**
 * What one press of the driver's Circle does, decided as it goes down from the turret mode (the
 * operator's Triangle, held; the driver's R1 until 25 Nov 2026), not from the robot's config (mentor,
 * 18 Nov 2026). Pure, so a test drives it.
 *
 * <ul>
 *   <li><b>{@link Kind#FIRE}</b>, the turret AIMing: Circle fires at once (the usual
 *       spin-up, gates and feed). The turret points.</li>
 *   <li><b>{@link Kind#AIM_AND_FIRE}</b>, the turret LOCKED (or a robot whose turret is locked
 *       forward): Circle turns the robot onto the CELL with the chassis aim ({@link ChassisAimTarget},
 *       camera first) and fires from wherever it is. The launcher spins up as the turn starts, and a
 *       feed starts only once the robot is on the CELL ({@link #mayFeed}). Square's volley without
 *       the drive to a spot.</li>
 * </ul>
 * Letting go stops the turn and the feed. A stick moved after the press ({@link FreshSticks})
 * hands the turn back to the driver and ends this press's fire too, until Circle is let go.
 *
 * <p>On a robot whose Square shoots anywhere ({@code TeleOpConfig.fruitportControls}), the
 * driver's Square is the same press ({@link Button#SQUARE}) with no firing arc ({@link #arcDeg}): the
 * turret takes the shortest way round to any aim and the robot never turns for the arc. Circle's
 * press keeps the TeleOp's arc ({@code TeleOpConfig.teleOpArcDeg()}), and turns the CELL into it.
 */
final class CirclePress {

    enum Kind { FIRE, AIM_AND_FIRE }

    /** The button a shot press is on. */
    enum Button { CIRCLE, SQUARE }

    /** No firing arc: the turret's limits at 180 either side ({@code TurretArc}). */
    static final double NO_ARC_DEG = 180.0;

    private CirclePress() {}

    /**
     * The button a new press starts on: Circle when it is down, else Square when it is down on a robot
     * whose Square shoots anywhere ({@code squareShootsAnywhere}); null for none. Circle wins when
     * both go down together.
     */
    static Button pressButton(boolean circle, boolean square, boolean squareShootsAnywhere) {
        if (circle) return Button.CIRCLE;
        return square && squareShootsAnywhere ? Button.SQUARE : null;
    }

    /** Whether the press on {@code button} is still held: its own button, whatever the other does. */
    static boolean held(Button button, boolean circle, boolean square) {
        return button == Button.CIRCLE ? circle : button == Button.SQUARE && square;
    }

    /**
     * The firing arc the TeleOp holds the turret to this loop, degrees either side of the aim trim:
     * none ({@link #NO_ARC_DEG}) for a Square press that shoots anywhere, else {@code teleOpArcDeg}
     * (NaN: the turret's own), and none either for a Circle press whose arc turn gave up
     * ({@code TeleOpConfig.arcTurnGiveUpS}).
     */
    static double arcDeg(Button press, double teleOpArcDeg, boolean arcTurnGaveUp) {
        return press == Button.SQUARE || (press == Button.CIRCLE && arcTurnGaveUp) ? NO_ARC_DEG : teleOpArcDeg;
    }

    /**
     * The arc the turret itself is held to, given the firing arc {@link #arcDeg} gave: none
     * ({@link #NO_ARC_DEG}) where the TeleOp has an arc of its own and the turret tracks past it
     * ({@code TeleOpConfig.turretTracksPastArc}), so the turret stays on the CELL all the way round and
     * the firing arc only gates the feed and turns the robot; else the firing arc. NaN (no TeleOp arc)
     * stays NaN: the turret's own limits are never lifted by it.
     */
    static double holdArcDeg(double firingArcDeg, boolean tracksPastArc) {
        return tracksPastArc && !Double.isNaN(firingArcDeg) ? NO_ARC_DEG : firingArcDeg;
    }

    /** {@link #arcDeg(Button, double, boolean)} with no give-up. */
    static double arcDeg(Button press, double teleOpArcDeg) {
        return arcDeg(press, teleOpArcDeg, false);
    }

    /** The press's kind, from the turret as Circle goes down. */
    static Kind kindFor(boolean turretLockedForward, boolean turretAiming) {
        return !turretLockedForward && turretAiming ? Kind.FIRE : Kind.AIM_AND_FIRE;
    }

    /** Whether the press asks for a shot this loop: held, and for an aim-and-fire press not handed back. */
    static boolean wantsFire(boolean held, Kind kind, boolean handedBack) {
        return held && (kind == Kind.FIRE || !handedBack);
    }

    /**
     * Whether an aim-and-fire press may start a feed: the aim gate passes (on the CELL within the
     * tolerance; an unknown aim is not on it) and the launcher is at speed, whatever the other gates
     * enforce. A plain fire press goes by the enforced gates alone: {@code gatesOpen}.
     */
    static boolean mayFeed(Kind kind, boolean gatesOpen, FireGates.Verdict aim, boolean atSpeed) {
        if (kind == Kind.FIRE) return gatesOpen;
        return gatesOpen && aim == FireGates.Verdict.PASS && atSpeed;
    }
}
