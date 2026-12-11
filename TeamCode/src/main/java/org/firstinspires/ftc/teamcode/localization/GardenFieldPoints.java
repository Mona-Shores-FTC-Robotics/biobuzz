package org.firstinspires.ftc.teamcode.localization;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.util.FieldFrame;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Where a robot gathers from each GARDEN, in Pedro's field frame (inches, radians).
 *
 * <p><b>Red's gather pose is from 20245's size (30 Oct 2026):</b> facing the audience wall, the
 * robot's centre is 8 in behind its front and the nose 1.5 in beyond that, so y 9.5 puts the nose
 * at the wall; x 8.5 leaves the side 0.4 in off the red-side wall (8.1 in from centre to side). The
 * gather runs down that side wall into the corner ({@code opmodes/GardenGather}), the wall on the
 * robot's right. An Auto drives to the team spot ({@code TeamCode/autos/spots.json}) GARDEN_STAGING,
 * (11.5, 22.1), and its Garden gather card starts from there; the gather pose is this class's, not a
 * spot. Blue's is red's turned half a turn about the field centre, as the field is (manual Figure 9-2).
 */
public final class GardenFieldPoints {

    /** One GARDEN: where the robot's centre is while it gathers, facing the audience (blue: far) wall. */
    public static final class Garden {
        public final String name;
        public final Pose gather;

        Garden(String name, Pose gather) {
            this.name = name;
            this.gather = gather;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "%s (%.1f, %.1f)", name, gather.x(), gather.y());
        }
    }

    private static final double C = FieldFrame.FIELD_CENTRE_INCHES;

    /** Red's GARDEN, by the audience wall on the red side. */
    public static final Garden RED = new Garden("red GARDEN",
            new Pose(8.5, 9.5, Math.toRadians(270)));
    /** {@link #RED} turned 180° about the centre. */
    public static final Garden BLUE = new Garden("blue GARDEN", turned(RED.gather));

    /** Both. */
    public static final List<Garden> ALL = Collections.unmodifiableList(Arrays.asList(RED, BLUE));

    /**
     * Red's scoring-table corner, where an Auto's corner gather ({@code GardenGather.cornerCommand}, the
     * {@code CornerGather} card) takes the POLLEN a partner left there: red's GARDEN pose turned a quarter turn, so
     * the robot faces the alliance wall (nose at it, centre 9.5 in out) with the scoring-table wall on its right, its
     * side 0.4 in off it. Not a GARDEN: nothing grows there (mentor, 10 Dec 2026: R-Dragatrons' partner sets its 4
     * preloads down between it and the alliance wall).
     */
    public static final Garden RED_SCORING_CORNER = new Garden("red scoring-table corner",
            new Pose(9.5, FieldFrame.FIELD_SIZE_INCHES - 8.5, Math.toRadians(180)));
    /** {@link #RED_SCORING_CORNER} turned 180° about the centre. */
    public static final Garden BLUE_SCORING_CORNER = new Garden("blue scoring-table corner", turned(RED_SCORING_CORNER.gather));

    /** Both scoring-table corners: the corner gather's places, never a GARDEN gather's. */
    public static final List<Garden> CORNERS =
            Collections.unmodifiableList(Arrays.asList(RED_SCORING_CORNER, BLUE_SCORING_CORNER));

    private GardenFieldPoints() {
    }

    /** The GARDEN whose gather pose is nearest (x, y) and within {@code maxRangeIn}, or null. */
    public static Garden nearest(double x, double y, double maxRangeIn) {
        Garden best = null;
        double bestRange = maxRangeIn;
        for (Garden g : ALL) {
            double range = Math.hypot(g.gather.x() - x, g.gather.y() - y);
            if (range <= bestRange) {
                best = g;
                bestRange = range;
            }
        }
        return best;
    }

    private static Pose turned(Pose p) {
        return new Pose(2 * C - p.x(), 2 * C - p.y(), p.heading() + Math.PI);
    }
}
