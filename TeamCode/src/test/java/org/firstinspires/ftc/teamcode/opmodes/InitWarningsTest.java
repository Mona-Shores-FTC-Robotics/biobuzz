package org.firstinspires.ftc.teamcode.opmodes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.localization.StartCheck;
import org.firstinspires.ftc.teamcode.localization.StartPosition;
import org.firstinspires.ftc.teamcode.opmodes.InitWarnings.Kind;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.junit.Test;

/** Each warning the mentor listed (2 Nov 2026), its action, and nothing when all is well. */
public class InitWarningsTest {

    private static final StartPosition RED = new StartPosition("Red test", Alliance.RED, new Pose(50, 10, Math.toRadians(90)));
    private static final StartCheck.Result ON_MARK = StartCheck.evaluate(RED, StartCheck.FIXES_TO_CONFIRM, 50.5, 10);
    private static final StartCheck.Result OFF_MARK = StartCheck.evaluate(RED, StartCheck.FIXES_TO_CONFIRM, 62, 10);

    private final InitWarnings w = new InitWarnings();

    /** All well, but for what each test changes. */
    private void evaluate(String pinpoint, Alliance alliance, Alliance camera, StartCheck.Result start,
                          String cameraProblem, long frames, long ms, double volts) {
        w.evaluate(pinpoint, alliance, camera, start, cameraProblem, frames, ms, volts, 12.0);
    }

    @Test
    public void allWellIsNoWarning() {
        evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 13.1);
        assertFalse(w.any());
        assertEquals("none", w.summary());
    }

    @Test
    public void aPinpointFaultSaysReseatTheCables() {
        evaluate("FAULT_Y_POD_NOT_DETECTED", Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 13.1);
        assertTrue(w.has(Kind.PINPOINT));
        assertTrue(w.action(Kind.PINPOINT).contains("reseat the Pinpoint cables"));
    }

    @Test
    public void noAllianceSaysPressXOrB() {
        evaluate(null, Alliance.UNKNOWN, Alliance.UNKNOWN, null, null, 40, 20_000, 13.1);
        assertTrue(w.has(Kind.ALLIANCE));
        assertEquals("press Square for blue, Circle for red", w.action(Kind.ALLIANCE));
    }

    @Test
    public void anAllianceTheCameraDisagreesWithSaysWhichWay() {
        evaluate(null, Alliance.BLUE, Alliance.RED, null, null, 40, 20_000, 13.1);
        assertEquals("BLUE, but camera sees RED start", w.what(Kind.ALLIANCE));
        assertTrue(w.action(Kind.ALLIANCE).startsWith("press Circle for red"));
    }

    @Test
    public void aRobotOnAnotherAutosStartNamesItAndWhereToGo() {
        // L-Simple picked, robot on the red audience start: no alliance, and the reason.
        StartPosition redAudience = new StartPosition("Red audience", Alliance.RED, new Pose(55.6, 7.7, Math.toRadians(90)));
        StartPosition redFar = new StartPosition("Red far wall", Alliance.RED, new Pose(62.3, 133.8, Math.toRadians(270)));
        w.evaluate(null, Alliance.UNKNOWN, Alliance.UNKNOWN, null, null, 40, 20_000, 13.1, 12.0, false, true,
                redAudience, redFar);
        assertTrue(w.has(Kind.WRONG_START));
        assertEquals("On Red audience, not this Auto's start", w.what(Kind.WRONG_START));
        assertEquals("pick the Auto that starts there, or move to Red far wall", w.action(Kind.WRONG_START));
        assertTrue("still no alliance", w.has(Kind.ALLIANCE));
        assertTrue(w.summary().startsWith("No alliance; On Red audience"));
    }

    @Test
    public void aCameraThatSeesNoStartIsNoDisagreement() {
        evaluate(null, Alliance.BLUE, Alliance.UNKNOWN, null, null, 40, 20_000, 13.1);
        assertFalse(w.any());
    }

    @Test
    public void offTheMarkSaysHowFarAndWhere() {
        evaluate(null, Alliance.RED, Alliance.RED, OFF_MARK, null, 40, 20_000, 13.1);
        assertEquals("12 in off the start mark", w.what(Kind.OFF_MARK));
        assertEquals("move robot to start position", w.action(Kind.OFF_MARK));
    }

    @Test
    public void anUnconfirmedStartWithNoTagsInViewIsNoWarning() {
        evaluate(null, Alliance.RED, Alliance.RED, StartCheck.evaluate(RED, 0, Double.NaN, Double.NaN),
                null, 40, 20_000, 13.1);
        assertFalse(w.any());
    }

    @Test
    public void tagsInViewButNoFixOnTheStartMeansTheWrongStart() {
        StartCheck.Result unconfirmed = StartCheck.evaluate(RED, 0, Double.NaN, Double.NaN);
        w.evaluate(null, Alliance.RED, Alliance.RED, unconfirmed, null, 40,
                InitWarnings.START_GRACE_MS - 1, 13.1, 12.0, false, true);
        assertFalse("a moment to confirm first", w.any());
        w.evaluate(null, Alliance.RED, Alliance.RED, unconfirmed, null, 40,
                InitWarnings.START_GRACE_MS, 13.1, 12.0, false, true);
        assertEquals("Not on the Red test start", w.what(Kind.OFF_MARK));
        assertEquals("check the Auto (L or R) and move the robot onto its mark", w.action(Kind.OFF_MARK));
        w.evaluate(null, Alliance.RED, Alliance.RED, unconfirmed, "not answering", 0,
                30_000, 13.1, 12.0, false, true);
        assertFalse("a dead camera is its own warning", w.has(Kind.OFF_MARK));
    }

    @Test
    public void aNamedOtherStartReplacesThePlainNotOnTheStart() {
        // Tags in view, no fix on this Auto's start, and the robot matched another known start:
        // one warning that names it, not two for the same mistake.
        StartCheck.Result unconfirmed = StartCheck.evaluate(RED, 0, Double.NaN, Double.NaN);
        StartPosition redAudience = new StartPosition("Red audience", Alliance.RED, new Pose(55.6, 7.7, Math.toRadians(90)));
        StartPosition redFar = new StartPosition("Red far wall", Alliance.RED, new Pose(62.3, 133.8, Math.toRadians(270)));
        w.evaluate(null, Alliance.RED, Alliance.RED, unconfirmed, null, 40,
                InitWarnings.START_GRACE_MS, 13.1, 12.0, false, true, redAudience, redFar);
        assertTrue(w.has(Kind.WRONG_START));
        assertFalse(w.has(Kind.OFF_MARK));
        assertEquals(1, w.count());
    }

    @Test
    public void aCameraNotAnsweringSaysReplug() {
        evaluate(null, Alliance.RED, Alliance.UNKNOWN, null, "not answering", 0, 1_000, 13.1);
        assertTrue(w.has(Kind.CAMERA_NOT_ANSWERING));
        assertEquals("unplug and replug the Limelight, wait 30 s", w.action(Kind.CAMERA_NOT_ANSWERING));
        assertFalse("one camera warning at a time", w.has(Kind.CAMERA_NO_FRAMES));
    }

    @Test
    public void noFramesWarnsOnlyAfterFifteenSeconds() {
        evaluate(null, Alliance.RED, Alliance.UNKNOWN, null, null, 0, InitWarnings.FIRST_FRAME_GRACE_MS - 1, 13.1);
        assertFalse(w.any());
        evaluate(null, Alliance.RED, Alliance.UNKNOWN, null, null, 0, InitWarnings.FIRST_FRAME_GRACE_MS, 13.1);
        assertTrue(w.has(Kind.CAMERA_NO_FRAMES));
    }

    @Test
    public void aLowBatterySaysSwapIt() {
        evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 11.8);
        assertEquals("Battery 11.8 V", w.what(Kind.BATTERY_LOW));
        assertEquals("swap to a charged battery", w.action(Kind.BATTERY_LOW));
        evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, Double.NaN);
        assertFalse("no voltage sensor is no warning", w.any());
    }

    @Test
    public void severalAreAllListedMostSeriousFirst() {
        evaluate("missing", Alliance.UNKNOWN, Alliance.UNKNOWN, null, "not answering", 0, 20_000, 11.5);
        assertEquals(4, w.count());
        String summary = w.summary();
        assertTrue(summary.indexOf("Pinpoint") < summary.indexOf("No alliance"));
        assertTrue(summary.indexOf("No alliance") < summary.indexOf("Camera"));
        assertTrue(summary.indexOf("Camera") < summary.indexOf("Battery"));
    }

    @Test
    public void aSilentColorSensorSaysWhatChangesForTheDriveTeam() {
        w.evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 13.1, 12.0, true);
        assertTrue(w.has(Kind.COLOR_SENSOR));
        assertEquals("no full light or full hold: watch the intake", w.action(Kind.COLOR_SENSOR));
        w.evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 13.1, 12.0, false);
        assertFalse(w.any());
    }

    @Test
    public void eachEvaluationStartsClean() {
        evaluate("missing", Alliance.UNKNOWN, Alliance.UNKNOWN, null, null, 40, 20_000, 11.5);
        evaluate(null, Alliance.RED, Alliance.RED, ON_MARK, null, 40, 20_000, 13.1);
        assertFalse(w.any());
        assertNull(w.what(Kind.PINPOINT));
    }

    @Test
    public void anUnassignedGamepadIsOneWarningNamingIt() {
        InitWarnings w = new InitWarnings();
        w.gamepads(true, true);
        assertFalse(w.gamepadMissing());
        assertEquals(0, w.count());
        w.gamepads(true, false);
        assertTrue(w.gamepadMissing());
        assertEquals(1, w.count());
        assertEquals("Gamepad 2 (operator) not assigned", w.what(Kind.GAMEPADS));
        // Called again each loop: never counted twice, and gone once both are assigned.
        w.gamepads(false, false);
        assertEquals(1, w.count());
        assertEquals("Gamepads 1 and 2 not assigned", w.what(Kind.GAMEPADS));
        w.gamepads(true, true);
        assertEquals(0, w.count());
        assertFalse(w.gamepadMissing());
    }

    @Test
    public void aLaneSensorTooBrightWhenEmptyIsOneWarningAlsoInTeleOp() {
        InitWarnings w = new InitWarnings();
        w.laneSensor(false, 0.03, 0.05);
        assertFalse(w.teleOpWarning());
        assertEquals(0, w.count());
        w.laneSensor(true, 0.064, 0.05);
        assertTrue(w.teleOpWarning());
        assertEquals(1, w.count());
        assertEquals("Lane sensor reads 0.064 empty, leave level 0.050", w.what(Kind.LANE_SENSOR_EMPTY));
        // Called again each loop: never counted twice, and gone once it reads below the level.
        w.laneSensor(true, 0.066, 0.05);
        assertEquals(1, w.count());
        w.laneSensor(false, 0.03, 0.05);
        assertEquals(0, w.count());
        assertFalse(w.teleOpWarning());
    }

    @Test
    public void aGateBeamThatReadsClearWithThePreloadsInWarnsInAnAutosInit() {
        InitWarnings w = new InitWarnings();
        // 20245, 9 Dec 2026, 19:06 on: the back beam held the 4th preload all INIT, the gate beam read clear all INIT.
        w.gateBeam(true, true, 20_000, 20_000);
        assertTrue(w.has(Kind.GATE_BEAM));
        assertEquals(1, w.count());
        assertEquals("Gate beam reads clear with the preloads in", w.what(Kind.GATE_BEAM));
        assertEquals("push the first ball up to the gate; still clear: reseat the beam's plug", w.action(Kind.GATE_BEAM));
        assertFalse("an Auto's warning only", w.teleOpWarning());
        // Called again each loop: never counted twice, and gone once the beam sees the ball.
        w.gateBeam(true, true, 21_000, 21_000);
        assertEquals(1, w.count());
        w.gateBeam(true, true, 22_000, 0);
        assertEquals("a ball in the gate beam: fine", 0, w.count());
        w.gateBeam(true, true, 0, 22_000);
        assertEquals("no preloads by the back beam: nothing to say about the gate's", 0, w.count());
        w.gateBeam(true, true, InitWarnings.GATE_BEAM_HOLD_MS - 1, 22_000);
        assertEquals("preloads going in by hand: not yet", 0, w.count());
        w.gateBeam(true, true, 22_000, InitWarnings.GATE_BEAM_HOLD_MS - 1);
        assertEquals("a dropout shorter than the hold: not yet", 0, w.count());
        w.gateBeam(true, false, 20_000, 20_000);
        assertEquals("a robot without both beams: no warning", 0, w.count());
        w.gateBeam(false, true, 20_000, 20_000);
        assertEquals("a TeleOp's INIT: its lane is whatever the Auto left", 0, w.count());
    }

    @Test
    public void theTurretsHomeSwitchWarnsWhenTheTurretIsCountedFromOffItsMark() {
        InitWarnings w = new InitWarnings();
        w.turretMark(false, true, "the sweep did not find the magnet", true, false);
        assertEquals("no switch, no warning", 0, w.count());
        w.turretMark(true, true, null, true, false);
        assertEquals("an Auto's INIT found its mark: fine, wherever the hold took it", 0, w.count());
        w.turretMark(true, true, "the sweep did not find the magnet", true, true);
        assertTrue(w.has(Kind.TURRET_MARK));
        assertEquals("Turret: the sweep did not find the magnet", w.what(Kind.TURRET_MARK));
        assertEquals("set the turret on its mark, INIT again", w.action(Kind.TURRET_MARK));
        w.turretMark(true, false, null, false, false);
        assertEquals("a TeleOp to zero at PLAY, off its mark", 1, w.count());
        assertTrue(w.teleOpWarning());
        assertEquals("turn it by hand across its mark: it zeroes itself", w.action(Kind.TURRET_MARK));
        w.turretMark(true, false, null, true, false);
        assertEquals("zeroed (by the switch, by hand or from the Auto): fine", 0, w.count());
        w.turretMark(true, false, null, false, true);
        assertEquals("on its mark: fine", 0, w.count());
        assertFalse(w.teleOpWarning());
    }
}
