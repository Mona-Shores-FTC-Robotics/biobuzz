package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.subsystems.CornerWheelSubsystem.Why;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The corner wheels' stop rules ({@link CornerWheelSubsystem#stopFor}): they rake only after PLAY, while the
 * OpMode's intake takes in, with the lane not reading full (G407), no wrong NECTAR in or going out (G408), and the
 * FLOWER stick up (G418). Nothing moving before PLAY is {@code InitMovesNothingTest}'s.
 */
public class CornerWheelSubsystemTest {

    private boolean fitted;
    private boolean rightServo;
    private double power;
    private boolean leftReversed;
    private boolean rightReversed;
    private boolean spinWithStickDown;

    @Before
    public void remember() {
        fitted = CornerWheelSubsystem.fitted;
        rightServo = CornerWheelSubsystem.rightServo;
        power = CornerWheelSubsystem.power;
        leftReversed = CornerWheelSubsystem.leftReversed;
        rightReversed = CornerWheelSubsystem.rightReversed;
        spinWithStickDown = CornerWheelSubsystem.spinWithStickDown;
    }

    @After
    public void restore() {
        CornerWheelSubsystem.fitted = fitted;
        CornerWheelSubsystem.rightServo = rightServo;
        CornerWheelSubsystem.power = power;
        CornerWheelSubsystem.leftReversed = leftReversed;
        CornerWheelSubsystem.rightReversed = rightReversed;
        CornerWheelSubsystem.spinWithStickDown = spinWithStickDown;
    }

    // ------------------------------------------------------------ the rules, pure

    @Test
    public void rakesOnlyWithEveryRuleClear() {
        assertEquals(Why.RAKING, CornerWheelSubsystem.stopFor(true, true, false, false, false));
    }

    @Test
    public void nothingBeforePlay() {
        assertEquals(Why.BEFORE_PLAY, CornerWheelSubsystem.stopFor(false, true, false, false, false));
    }

    @Test
    public void onlyWhileTheIntakeTakesIn() {
        assertEquals(Why.INTAKE_NOT_TAKING_IN, CornerWheelSubsystem.stopFor(true, false, false, false, false));
    }

    @Test
    public void stopWhenTheLaneReadsFull() {
        assertEquals("the lane reads full", Why.LANE_FULL,
                CornerWheelSubsystem.stopFor(true, true, true, false, false));
    }

    @Test
    public void theDriversR2RakesPastAFullLane() {
        assertTrue("full, no R2", CornerWheelSubsystem.fullStops(true, false, true));
        assertFalse("full, driver's R2", CornerWheelSubsystem.fullStops(true, true, true));
        assertTrue("full, driver's R2, switch off", CornerWheelSubsystem.fullStops(true, true, false));
        assertFalse("not full", CornerWheelSubsystem.fullStops(false, false, true));
        assertEquals("R2 past full never rakes in a wrong NECTAR", Why.WRONG_NECTAR,
                CornerWheelSubsystem.stopFor(true, true, CornerWheelSubsystem.fullStops(true, true, true), true, false));
    }

    @Test
    public void stopWhileAWrongNectarMayBeIn() {
        assertEquals(Why.WRONG_NECTAR, CornerWheelSubsystem.stopFor(true, true, false, true, false));
    }

    @Test
    public void stopWhileTheFlowerStickIsDown() {
        assertEquals(Why.STICK_DOWN, CornerWheelSubsystem.stopFor(true, true, false, false, true));
    }

    @Test
    public void everyStopWinsOverRaking() {
        for (int mask = 0; mask < 32; mask++) {
            boolean started = (mask & 1) != 0;
            boolean takingIn = (mask & 2) != 0;
            boolean full = (mask & 4) != 0;
            boolean wrong = (mask & 8) != 0;
            boolean stick = (mask & 16) != 0;
            boolean rakes = started && takingIn && !full && !wrong && !stick;
            assertEquals("mask " + mask, rakes,
                    CornerWheelSubsystem.stopFor(started, takingIn, full, wrong, stick) == Why.RAKING);
        }
    }

    @Test
    public void powerIsClampedAndStoppedIsAPlainZero() {
        assertEquals(1.0, CornerWheelSubsystem.powerFor(true, 1.0, false), 0.0);
        assertEquals(-1.0, CornerWheelSubsystem.powerFor(true, 1.0, true), 0.0);
        assertEquals(1.0, CornerWheelSubsystem.powerFor(true, 7.0, false), 0.0);
        assertEquals(0.5, CornerWheelSubsystem.powerFor(true, 0.5, false), 0.0);
        assertEquals(0.0, CornerWheelSubsystem.powerFor(true, Double.NaN, false), 0.0);
        assertEquals(0.0, CornerWheelSubsystem.powerFor(true, -1.0, true), 0.0);
        double stopped = CornerWheelSubsystem.powerFor(false, 1.0, true);
        assertEquals("never -0", Double.doubleToRawLongBits(0.0), Double.doubleToRawLongBits(stopped));
    }

    @Test
    public void theTwoWheelsTurnOppositeWaysByDefault() {
        CornerWheelSubsystem.leftReversed = false;
        CornerWheelSubsystem.rightReversed = true;
        assertTrue(CornerWheelSubsystem.powerFor(true, 1.0, CornerWheelSubsystem.leftReversed)
                * CornerWheelSubsystem.powerFor(true, 1.0, CornerWheelSubsystem.rightReversed) < 0);
    }

    // ------------------------------------------------------------ the subsystem, on fakes

    @Test
    public void eachStopWritesZeroToBothServos() {
        CornerWheelSubsystem.fitted = true;
        CornerWheelSubsystem.rightServo = true;
        Fakes fakes = new Fakes(DeviceNames.CORNER_WHEEL_LEFT, DeviceNames.CORNER_WHEEL_RIGHT);
        CornerWheelSubsystem wheels = new CornerWheelSubsystem(fakes.map);
        boolean[] takingIn = {true};
        boolean[] full = {false};
        boolean[] wrong = {false};
        boolean[] stick = {false};
        wheels.watch(() -> takingIn[0], () -> full[0], () -> wrong[0], () -> stick[0]);
        wheels.initialize();
        wheels.start();

        wheels.update();
        assertEquals(Why.RAKING, wheels.why());
        assertTrue(fakes.last(DeviceNames.CORNER_WHEEL_LEFT) != 0.0);
        assertTrue(fakes.last(DeviceNames.CORNER_WHEEL_RIGHT) != 0.0);

        full[0] = true;
        assertStopped(wheels, fakes, Why.LANE_FULL);
        full[0] = false;
        wrong[0] = true;
        assertStopped(wheels, fakes, Why.WRONG_NECTAR);
        wrong[0] = false;
        stick[0] = true;
        // With the stick down the wheels rake (spinWithStickDown, on); off, the stick stops them.
        CornerWheelSubsystem.spinWithStickDown = true;
        wheels.update();
        assertEquals(Why.RAKING, wheels.why());
        assertTrue(fakes.last(DeviceNames.CORNER_WHEEL_LEFT) != 0.0);
        CornerWheelSubsystem.spinWithStickDown = false;
        assertStopped(wheels, fakes, Why.STICK_DOWN);
        stick[0] = false;
        takingIn[0] = false;
        assertStopped(wheels, fakes, Why.INTAKE_NOT_TAKING_IN);

        takingIn[0] = true;
        wheels.update();
        assertEquals("all clear again: raking again", Why.RAKING, wheels.why());

        wheels.stop();
        assertEquals(0.0, fakes.last(DeviceNames.CORNER_WHEEL_LEFT), 0.0);
        assertEquals(0.0, fakes.last(DeviceNames.CORNER_WHEEL_RIGHT), 0.0);
    }

    @Test
    public void unwiredItNeverRakes() {
        CornerWheelSubsystem.fitted = true;
        Fakes fakes = new Fakes(DeviceNames.CORNER_WHEEL_LEFT, DeviceNames.CORNER_WHEEL_RIGHT);
        CornerWheelSubsystem wheels = new CornerWheelSubsystem(fakes.map);
        wheels.initialize();
        wheels.start();
        wheels.update();
        assertEquals(Why.INTAKE_NOT_TAKING_IN, wheels.why());
        assertEquals(0.0, fakes.last(DeviceNames.CORNER_WHEEL_LEFT), 0.0);
    }

    @Test
    public void oneServoOnlyAsksForTheLeft() {
        CornerWheelSubsystem.fitted = true;
        CornerWheelSubsystem.rightServo = false;
        Fakes fakes = new Fakes(DeviceNames.CORNER_WHEEL_LEFT);
        CornerWheelSubsystem wheels = new CornerWheelSubsystem(fakes.map);
        assertTrue(wheels.present());
        assertEquals(Collections.singletonList(DeviceNames.CORNER_WHEEL_LEFT), fakes.askedFor);
    }

    @Test
    public void notFittedAsksForNothing() {
        CornerWheelSubsystem.fitted = false;
        Fakes fakes = new Fakes(DeviceNames.CORNER_WHEEL_LEFT, DeviceNames.CORNER_WHEEL_RIGHT);
        CornerWheelSubsystem wheels = new CornerWheelSubsystem(fakes.map);
        assertTrue(fakes.askedFor.isEmpty());
        assertEquals("corner wheels not fitted", wheels.health());
    }

    @Test
    public void fittedWithoutTheServoFailsLoudly() {
        CornerWheelSubsystem.fitted = true;
        CornerWheelSubsystem.rightServo = true;
        Fakes fakes = new Fakes(DeviceNames.CORNER_WHEEL_LEFT);
        try {
            new CornerWheelSubsystem(fakes.map);
            fail("a switch on with no servo in the config must not run without it");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(DeviceNames.CORNER_WHEEL_RIGHT));
        }
    }

    @Test
    public void checkHardwareKnowsTheSwitches() {
        CornerWheelSubsystem.fitted = true;
        CornerWheelSubsystem.rightServo = false;
        assertTrue(CornerWheelSubsystem.fitted(DeviceNames.CORNER_WHEEL_LEFT));
        assertEquals(false, CornerWheelSubsystem.fitted(DeviceNames.CORNER_WHEEL_RIGHT));
        assertTrue(DeviceNames.COMPETITION_OPTIONAL.containsAll(DeviceNames.CORNER_WHEELS));
    }

    private static void assertStopped(CornerWheelSubsystem wheels, Fakes fakes, Why why) {
        wheels.update();
        assertEquals(why, wheels.why());
        assertEquals(why.label, 0.0, fakes.last(DeviceNames.CORNER_WHEEL_LEFT), 0.0);
        assertEquals(why.label, 0.0, fakes.last(DeviceNames.CORNER_WHEEL_RIGHT), 0.0);
    }

    /** CR servos that remember their last power, behind a map that answers only {@code tryGet}. */
    private static final class Fakes {
        final Map<String, Double> power = new HashMap<>();
        final List<String> askedFor = new ArrayList<>();
        final Map<String, CRServo> servos = new HashMap<>();
        final HardwareMap map = new HardwareMap(null, null) {
            @Override
            public <T> T tryGet(Class<? extends T> type, String name) {
                askedFor.add(name);
                CRServo servo = servos.get(name);
                return servo == null ? null : type.cast(servo);
            }
        };

        Fakes(String... names) {
            for (String name : names) {
                servos.put(name, (CRServo) Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[] {CRServo.class}, (proxy, method, args) -> {
                            if (method.getName().equals("setPower")) power.put(name, (Double) args[0]);
                            Class<?> t = method.getReturnType();
                            if (t == double.class) return 0.0;
                            if (t == int.class) return 0;
                            if (t == boolean.class) return false;
                            return null;
                        }));
            }
        }

        double last(String name) {
            Double p = power.get(name);
            assertTrue(name + " was never written", p != null);
            return p;
        }
    }

    /** The wheels rake with the stick down (mentor, 1 Dec 2026); with the switch off, the stick stops them. */
    @Test
    public void spinWithStickDownKeepsThemRaking() {
        assertTrue(CornerWheelSubsystem.stickStops(true, false));
        assertFalse(CornerWheelSubsystem.stickStops(true, true));
        assertFalse(CornerWheelSubsystem.stickStops(false, false));
        assertTrue("on by default", CornerWheelSubsystem.spinWithStickDown);
    }
}
