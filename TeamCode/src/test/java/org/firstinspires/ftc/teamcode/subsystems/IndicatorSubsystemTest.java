package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.subsystems.IndicatorSubsystem.Signal;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.junit.Test;

import com.qualcomm.robotcore.hardware.HardwareMap;

import java.lang.reflect.Proxy;

/** The light shows only what the drive team acts on: the class comment's three rows. */
public class IndicatorSubsystemTest {

    private static final double EPS = 1e-9;

    @Test
    public void anInitWarningFlashesWhite() {
        assertEquals(Signal.CHECK_DRIVER_STATION, IndicatorSubsystem.choose(true, true, false, Alliance.RED));
        assertEquals("a warning outranks a full lane", Signal.CHECK_DRIVER_STATION,
                IndicatorSubsystem.choose(true, true, true, Alliance.BLUE));
        long half = (long) IndicatorSubsystem.FLASH_MS;
        assertEquals(IndicatorSubsystem.WHITE, IndicatorSubsystem.position(Signal.CHECK_DRIVER_STATION, 0), EPS);
        assertEquals(IndicatorSubsystem.OFF, IndicatorSubsystem.position(Signal.CHECK_DRIVER_STATION, half), EPS);
        assertEquals(IndicatorSubsystem.WHITE, IndicatorSubsystem.position(Signal.CHECK_DRIVER_STATION, 2 * half), EPS);
    }

    @Test
    public void warningsShowOnlyBeforePlay() {
        assertEquals(Signal.OFF, IndicatorSubsystem.choose(false, true, false, Alliance.RED));
    }

    @Test
    public void aFullLaneIsGreenAfterPlay() {
        assertEquals(Signal.FULL, IndicatorSubsystem.choose(false, false, true, Alliance.RED));
        assertEquals(IndicatorSubsystem.GREEN, IndicatorSubsystem.position(Signal.FULL, 0), EPS);
        assertEquals("steady", IndicatorSubsystem.GREEN,
                IndicatorSubsystem.position(Signal.FULL, (long) IndicatorSubsystem.FLASH_MS), EPS);
    }

    @Test
    public void aFullLaneDoesNotShowInInit() {
        assertEquals("the preloads are not news", Signal.ALLIANCE_BLUE,
                IndicatorSubsystem.choose(true, false, true, Alliance.BLUE));
    }

    @Test
    public void inInitOtherwiseTheAllianceSteady() {
        assertEquals(Signal.ALLIANCE_RED, IndicatorSubsystem.choose(true, false, false, Alliance.RED));
        assertEquals(Signal.ALLIANCE_BLUE, IndicatorSubsystem.choose(true, false, false, Alliance.BLUE));
        long half = (long) IndicatorSubsystem.FLASH_MS;
        assertEquals(IndicatorSubsystem.RED, IndicatorSubsystem.position(Signal.ALLIANCE_RED, half), EPS);
        assertEquals(IndicatorSubsystem.BLUE, IndicatorSubsystem.position(Signal.ALLIANCE_BLUE, half), EPS);
    }

    @Test
    public void afterPlayOnlyFullShows() {
        assertEquals(Signal.OFF, IndicatorSubsystem.choose(false, false, false, Alliance.RED));
        assertEquals(Signal.OFF, IndicatorSubsystem.choose(false, false, false, Alliance.BLUE));
    }

    @Test
    public void noAllianceIsOff() {
        assertEquals(Signal.OFF, IndicatorSubsystem.choose(true, false, false, Alliance.UNKNOWN));
        assertEquals(IndicatorSubsystem.OFF, IndicatorSubsystem.position(Signal.OFF, 0), EPS);
    }

    @Test
    public void theFiringArcIsOrangeAfterPlay() {
        assertEquals(Signal.OUTSIDE_ARC, IndicatorSubsystem.choose(false, false, false, Alliance.RED, true, false));
        assertEquals(IndicatorSubsystem.ORANGE, IndicatorSubsystem.position(Signal.OUTSIDE_ARC, 0), EPS);
        assertEquals("a full lane outranks the steady orange", Signal.FULL,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, true, false));
        assertEquals("a fire held there outranks a full lane", Signal.FIRING_OUTSIDE_ARC,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, true, true));
        long half = (long) IndicatorSubsystem.FLASH_MS;
        assertEquals(IndicatorSubsystem.ORANGE, IndicatorSubsystem.position(Signal.FIRING_OUTSIDE_ARC, 0), EPS);
        assertEquals(IndicatorSubsystem.OFF, IndicatorSubsystem.position(Signal.FIRING_OUTSIDE_ARC, half), EPS);
        assertEquals("not in INIT", Signal.ALLIANCE_RED, IndicatorSubsystem.choose(true, false, false, Alliance.RED, true, true));
        assertEquals("inside the arc, off", Signal.OFF, IndicatorSubsystem.choose(false, false, false, Alliance.RED, false, true));
    }

    @Test
    public void theArcTurnPulseIsSolidOrangeOverAFullLane() {
        assertEquals(Signal.ARC_TURN, IndicatorSubsystem.choose(false, false, false, Alliance.RED, false, false, true));
        assertEquals("the pulse outranks a full lane's green", Signal.ARC_TURN,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, false, false, true));
        assertEquals("a fire held outside the arc outranks the pulse", Signal.FIRING_OUTSIDE_ARC,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, true, true, true));
        assertEquals("not in INIT", Signal.ALLIANCE_RED,
                IndicatorSubsystem.choose(true, false, true, Alliance.RED, false, false, true));
        long half = (long) IndicatorSubsystem.FLASH_MS;
        assertEquals("solid, not flashing", IndicatorSubsystem.ORANGE,
                IndicatorSubsystem.position(Signal.ARC_TURN, half), EPS);
    }

    @Test
    public void theNectarWaitFlashesTheAllianceColourFasterNearItsEnd() {
        assertEquals(Signal.NECTAR_CUE_RED,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, false, false, false, true));
        assertEquals(Signal.NECTAR_CUE_BLUE,
                IndicatorSubsystem.choose(false, false, false, Alliance.BLUE, false, false, false, true));
        assertEquals("never in INIT", Signal.ALLIANCE_RED,
                IndicatorSubsystem.choose(true, false, false, Alliance.RED, false, false, false, true));
        assertEquals("off: as before", Signal.FULL,
                IndicatorSubsystem.choose(false, false, true, Alliance.RED, false, false, false, false));
        long slow = (long) IndicatorSubsystem.FLASH_MS;
        long fast = (long) IndicatorSubsystem.NECTAR_FAST_FLASH_MS;
        long late = (long) IndicatorSubsystem.NECTAR_FAST_AFTER_MS;
        assertEquals(IndicatorSubsystem.RED, IndicatorSubsystem.position(Signal.NECTAR_CUE_RED, 0, 0), EPS);
        assertEquals("2 Hz early", IndicatorSubsystem.RED,
                IndicatorSubsystem.position(Signal.NECTAR_CUE_RED, fast, fast), EPS);
        assertEquals(IndicatorSubsystem.OFF, IndicatorSubsystem.position(Signal.NECTAR_CUE_RED, slow, slow), EPS);
        assertEquals("4 Hz late", IndicatorSubsystem.OFF,
                IndicatorSubsystem.position(Signal.NECTAR_CUE_BLUE, fast, late), EPS);
        assertEquals(IndicatorSubsystem.BLUE, IndicatorSubsystem.position(Signal.NECTAR_CUE_BLUE, 2 * fast, late), EPS);
        assertEquals("under 5 Hz", true, IndicatorSubsystem.NECTAR_FAST_FLASH_MS >= 100);
    }

    @Test
    public void theNectarCueComesOnAtTheCallAndGoesOutWithTheHold() {
        HardwareMap map = new HardwareMap(null, null) {
            @Override public <T> T get(Class<? extends T> type, String name) {
                return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                        (proxy, method, args) -> null));
            }
        };
        IndicatorSubsystem light = new IndicatorSubsystem(map);
        assertEquals(false, light.nectarCueOn());
        light.nectarCue(true);
        assertEquals("CallNectar: on at the turn", true, light.nectarCueOn());
        light.nectarHold();
        assertEquals(true, light.nectarCueOn());
        light.nectarCue(false);
        assertEquals("the hold's end", false, light.nectarCueOn());
        double max = IndicatorSubsystem.NECTAR_CUE_MAX_MS;
        try {
            IndicatorSubsystem.NECTAR_CUE_MAX_MS = 0;
            light.nectarCue(true);
            assertEquals("a skipped hold: out by itself", false, light.nectarCueOn());
        } finally {
            IndicatorSubsystem.NECTAR_CUE_MAX_MS = max;
        }
    }

    @Test
    public void anEmptyLaneByTheGateBeamIsSteadyWhiteOnlyWhereTheLightWouldBeOff() {
        Alliance red = Alliance.RED;
        assertEquals(Signal.EMPTY, IndicatorSubsystem.choose(false, false, false, red, false, false, false, false, true));
        assertEquals(Signal.OFF, IndicatorSubsystem.choose(false, false, false, red, false, false, false, false, false));
        // Everything else outranks it, and INIT ignores it.
        assertEquals(Signal.OUTSIDE_ARC, IndicatorSubsystem.choose(false, false, false, red, true, false, false, false, true));
        assertEquals(Signal.ARC_TURN, IndicatorSubsystem.choose(false, false, false, red, false, false, true, false, true));
        assertEquals(Signal.NECTAR_CUE_RED, IndicatorSubsystem.choose(false, false, false, red, false, false, false, true, true));
        assertEquals(Signal.ALLIANCE_RED, IndicatorSubsystem.choose(true, false, false, red, false, false, false, false, true));
        // Steady, not flashing.
        assertEquals(IndicatorSubsystem.WHITE, IndicatorSubsystem.position(Signal.EMPTY, 0), EPS);
        assertEquals(IndicatorSubsystem.WHITE, IndicatorSubsystem.position(Signal.EMPTY, 251), EPS);
    }

    @Test
    public void aFireNotAtSpeedFlashesPurpleUnderTheArc() {
        Alliance red = Alliance.RED;
        assertEquals(Signal.FIRE_NOT_AT_SPEED,
                IndicatorSubsystem.choose(false, false, true, red, false, false, false, true, true, true));
        assertEquals("the arc flash outranks it", Signal.FIRING_OUTSIDE_ARC,
                IndicatorSubsystem.choose(false, false, false, red, true, true, false, false, false, true));
        assertEquals("the arc turn pulse outranks it", Signal.ARC_TURN,
                IndicatorSubsystem.choose(false, false, false, red, false, false, true, false, false, true));
        assertEquals("never in INIT", Signal.ALLIANCE_RED,
                IndicatorSubsystem.choose(true, false, false, red, false, false, false, false, false, true));
        assertEquals("off: unchanged", Signal.FULL,
                IndicatorSubsystem.choose(false, false, true, red, false, false, false, false, false, false));
        long half = (long) IndicatorSubsystem.FLASH_MS;
        assertEquals(IndicatorSubsystem.PURPLE, IndicatorSubsystem.position(Signal.FIRE_NOT_AT_SPEED, 0), EPS);
        assertEquals(IndicatorSubsystem.OFF, IndicatorSubsystem.position(Signal.FIRE_NOT_AT_SPEED, half), EPS);
    }
}
