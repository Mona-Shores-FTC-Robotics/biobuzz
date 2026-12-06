package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.vision.BiobuzzTags;
import org.firstinspires.ftc.teamcode.vision.CellSighting;
import org.firstinspires.ftc.teamcode.vision.HiveCell;
import org.firstinspires.ftc.teamcode.vision.Vec3;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * The turret aims from the camera only on a sighting that places the row: two or more tags, or one
 * tag when there is no pose to aim from instead (20245, 5 Dec 2026: one tag aimed 7 deg off and the
 * turret twitched as the second tag came and went).
 */
public class TurretAimerSourceTest {

    private static final HiveCell CELL = HiveCell.RED_SCORING;

    private static CellSighting sighting(long captureTimeNs, int... tagIds) {
        List<CellSighting.Member> members = new ArrayList<>();
        for (int tagId : tagIds) {
            members.add(new CellSighting.Member(tagId, new Vec3(54, BiobuzzTags.memberOffset(tagId).x(), 30), 1.0));
        }
        return CellSighting.fromMembers(CELL, members, captureTimeNs);
    }

    @Test
    public void twoTagsAimFromTheCamera() {
        assertTrue(TurretAimer.aimsFromCamera(sighting(System.nanoTime(), 30, 31), true));
        assertTrue(TurretAimer.aimsFromCamera(sighting(System.nanoTime(), 30, 31), false));
    }

    @Test
    public void oneTagWithAPoseAimsFromOdometry() {
        assertFalse(TurretAimer.aimsFromCamera(sighting(System.nanoTime(), 31), true));
    }

    @Test
    public void oneTagWithNoPoseStillAimsFromTheCamera() {
        assertTrue(TurretAimer.aimsFromCamera(sighting(System.nanoTime(), 31), false));
    }

    @Test
    public void aStaleOrMissingSightingIsNotUsed() {
        long stale = System.nanoTime() - 1_000_000_000L;
        assertFalse(TurretAimer.aimsFromCamera(sighting(stale, 30, 31), true));
        assertFalse(TurretAimer.aimsFromCamera(sighting(stale, 31), false));
        assertFalse(TurretAimer.aimsFromCamera(null, false));
    }
}
