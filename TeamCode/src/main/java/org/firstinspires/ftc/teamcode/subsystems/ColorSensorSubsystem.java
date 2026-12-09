package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.hardware.DeviceNames;
import org.firstinspires.ftc.teamcode.hardware.I2cBusSpeed;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * The REV Color Sensor V3 in the transfer: what colour is in front of it, and how bright. Its
 * numbers go to the match log ({@code /ColorSensor/*}) and the Robot page. Two things are decided from
 * it: whether the lane is full (below), and the NECTAR gate ({@link NectarReject}): whether the piece
 * at the entrance is one to spit out (the other alliance's NECTAR, or any piece of no sure colour),
 * and whether one may still be in the lane, which keeps the feed gate shut
 * ({@link #wrongNectarMayBeIn()}). Its colours are otherwise data only. A glitch reading (any channel
 * at {@link #maxPlausibleChannel}) decides nothing.
 *
 * <p>It is an I2C device, so every read is a round trip to the hub that the bulk cache does not
 * cover: the colour block only. Its proximity side (IR distance) is never read: "full" goes by
 * brightness, and a second transaction per read cost about as much again (2 Nov 2026, p50 5.2 ms of
 * every loop with both). A read of the colour block alone is 3 to 9 ms (20245's logs, 3–4 Nov
 * 2026), so it is never read every loop; {@code /Loop/Subsystem/ColorSensorSubsystemMs} shows what
 * a read costs. It moves nothing, so it reads in INIT too: the preloads are in front of it before
 * PLAY.
 *
 * <h2>When it reads</h2>
 *
 * <p>Every {@link #readEveryMs} while something can move a piece under it ({@link #pieceCanMove}):
 * the roller or the stars taking in or backing out, the prefeed running, the feeder feeding or
 * reversing, or a shot just counted. Every {@link #readIdleEveryMs} otherwise, which includes the
 * intake <b>holding a full lane</b> ({@code IntakeSubsystem.holdingForFull()}: the stars and a slow
 * roller press on a lane with no room, so the piece under the sensor stays). The robot spends a
 * large part of TeleOp full and driving to a launch spot (up to half of some 3 Nov sessions), and
 * reads there decided nothing. The slow read still catches a piece that rolls back out while
 * holding, within {@link #readIdleEveryMs}. The moment something can move a piece again (a feed, a
 * shot, an eject, the intake taking in) it reads in that same loop rather than waiting out the
 * slow interval, so "full" clears as soon as the piece has gone.
 *
 * <p>Between reads every answer here ({@link #full()}, the lane, the colours) is as of the last
 * reading, never a guess, and says so: {@link #readAgeMs()} is how old it is, and
 * {@link #watching()} says which rate is running (the Robot page shows both, the match log
 * {@code /ColorSensor/Watching}).
 *
 * <p>It says whether the lane is <b>full</b> ({@link #full()}, {@link LaneFull}): a piece held under
 * it for {@link #fullHoldS} while the intake takes in, and nothing else: the lane tracker's count
 * plays no part (until 5 Nov 2026 a count of 4 cut the hold to 0.3 s, and on a fresh battery the
 * shot count missed shots, so the count stuck at 4 and a single piece reaching the sensor ended a
 * FLOWER pick as full). The indicator's green, the intake's roller
 * stop and the Autos' {@code IntakeFull} all read that one signal.
 *
 * <p>It also keeps {@link LaneTracker}: what it thinks is in the lane, slot by slot, from pieces
 * arriving under it, shots, and ejects. Data only, logged as {@code /Lane/*}: a count drifts on any
 * missed event, so nothing decides anything from it (mentor, 2 Nov 2026). Its thresholds
 * ({@link #presentAbove}, {@link #leaveBelow}, the hue ranges) come from one bench reading of each
 * piece on robot 20245, 2 Nov 2026, with the sensor at slot 3. The sensor is now at slot 4, the
 * entrance, where full has been seen to work; the numbers still want confirming there
 * ({@code doc/robot-todo.md}), and logs will refine them.
 *
 * <p>The colour is the SDK's normalised reading at the sensor's default gain, unchanged, plus its
 * hue and saturation. Hue and saturation do not depend on the gain or on how far the ball is; the
 * raw numbers and the distance do. No threshold or classification here until a log says where one
 * belongs.
 */
@Configurable
public class ColorSensorSubsystem implements Subsystem {

    /**
     * How often to read the sensor, ms. 50 (20 a second) sees a ball that passes in a tenth of a
     * second at least once and costs a fraction of reading every loop. 0 reads every loop.
     */
    public static int readEveryMs = 50;

    /**
     * How often to read while nothing can move a piece under the sensor ({@link #pieceCanMove}):
     * everything stopped, or the intake only holding a full lane. Then a reading refreshes the
     * screens and catches a piece placed by hand (the preloads in INIT) or one rolling back out of
     * a full lane. 250 sees one within a quarter second. Never faster than {@link #readEveryMs}.
     * (From the closed #366, 2 Nov 2026.)
     */
    public static int readIdleEveryMs = 250;

    /**
     * A piece is under the sensor above this brightness (the clear channel, {@link #alpha()}). NaN
     * turns arrivals off. Brightness, not distance: the proximity reading is IR reflectance, and a
     * POLLEN reflects so little that it read 44 mm against an empty lane's 54 (NECTAR 18). Measured
     * on 20245, 2 Nov 2026, as mounted at the entrance: empty 0.014 to 0.020 (steady), POLLEN at
     * rest 0.155 to 0.45, NECTAR 0.29 to 0.97; a piece pushed right up to it reads up to 0.99. 0.10
     * keeps clear of the dimmest POLLEN; replaying that session, 0.15 split one hold into two.
     */
    public static double presentAbove = 0.10;
    /** And has gone below this brightness (hysteresis). NaN: the same as {@link #presentAbove}. */
    public static double leaveBelow = 0.05;
    /**
     * POLLEN's hue range, degrees (min above max wraps through 0). Bench, 2 Nov 2026: 73° to 94° at
     * rest, saturation about 0.7 (it falls to 0.35 when pressed against the sensor; the hue holds).
     * The low end is from the Belding logs (7 Nov 2026, 17 matches), no longer midway to red
     * NECTAR's bench reading: a POLLEN seen dimly (brightness under 0.2) read 44° to 55°, and one at
     * 46° was spat out as red NECTAR (20245, Q31, on blue), while real red NECTAR read up to 40°.
     * The gap is narrow and rests on a few pieces: check it against the next logs.
     */
    public static double pollenHueMin = 43;
    public static double pollenHueMax = 130;
    /**
     * A piece held under the sensor this long while the intake takes in means the lane is full,
     * seconds ({@link LaneFull}). Negative or NaN: never full. Full is there to say "you're full,
     * go" quickly while the robot intakes facing away from the drivers (mentor, 2 Nov 2026).
     *
     * <p>From 20245's experimental logs of 1 Nov 2026 (sensor at slot 3, before the dead-zone fix,
     * at {@link #presentAbove} 0.10 / {@link #leaveBelow} 0.05): a piece passing with the intake
     * running was under the sensor for 0.3 to 1.0 s; a parked one for 11 s or more. Normal-play
     * logs will tighten it (likely 0.6 to 0.8 s): every full on and off is a match-log event with
     * the dwell and the lane tracker's count.
     *
     * <p>A false full does not mend itself: the prefeed stops and the roller drops to its hold power
     * ({@code PrefeedSubsystem.stopWhenFull}), so a piece that only paused under the sensor stays
     * until a shot or an unjam moves it. At slot 4, the entrance, a piece held there almost always
     * means the lane really is full; still, tighten this only from logs, and if false fulls stick
     * at an event, turn {@code stopWhenFull} off first.
     */
    public static double fullHoldS = 1.0;

    /**
     * The second colour sensor, over the 4th ball's resting place, the full spot ({@code DeviceNames.LANE_COLOR_SENSOR}), calls the lane full instead of
     * the entrance's (mentor, 1 Dec 2026: 19429's entrance full was wrong both ways in the 29 Nov Autos; try the full spot
     * and see how often it is right). The entrance sensor keeps everything else: colours, the lane count, the NECTAR
     * reject, the dwell log; its own full stays computed and logged ({@link #entranceFull()}, {@code /Lane/EntranceFull})
     * beside the full spot's ({@code /Lane/FullSpotFull}) so a log compares them. A lane beam, if fitted, must still agree.
     * Off (the shared value): one sensor, as before. A {@code RobotDifferences} line turns it on; the constructor
     * then looks the sensor up and fails loudly without it. Read once, at construction: a Panels flip takes the next INIT.
     */
    public static boolean fullSpotCallsFull = false;

    /**
     * With {@link #fullSpotCallsFull} on: the lane is also full when the entrance sensor holds a piece {@link #fullHoldS}
     * while taking in, whatever the full spot says (mentor, 2 Dec 2026). Where the 4th piece rests decides which sensor
     * sees it: on 19429's bench of 1 Dec, 4 in by hand, the full spot called it and the entrance never did; in its R-Solo
     * runs after a FLOWER pick the 4th rested under the entrance, and the full spot read nothing (one run never went
     * green). Just before 11 volleys after a pick: the full spot FULL at 3 of 8 real 4s, the entrance 5 of 8, either one
     * 6 of 8; none of the three ever FULL with fewer than 4, nor on the bench. Off (the shared value): the full spot alone.
     */
    public static boolean fullSpotOrEntranceFull = false;

    /**
     * The intake's back beam ({@code BeamBreakSubsystem.intakeBackFitted}), where the 4th ball rests, calls the lane full
     * instead of the colour sensors: blocked for {@link #intakeBackFullHoldS} (mentor, 6 Dec 2026). 19429's Basic Drive of
     * 6 Dec 20:42, balls fed one at a time: balls 1 to 3 blip it 0.15 to 0.4 s as they roll through, the 4th holds it
     * blocked 2 to 18 s until the gate opens, while the full-spot sensor dropped FULL about 8 times in 30 s with the ball
     * still. The colour sensors keep colours, the lane count, the NECTAR reject and their own logged full. A lane beam,
     * if fitted, must still agree, and {@link #fullHoldsUntilFeed} holds it as it holds the sensors'. Off (the shared
     * value): the colour sensors call full. A {@code RobotDifferences} line turns it on; {@code Robot} then fails loudly
     * without the beam. Read at construction: a Panels flip takes the next INIT.
     */
    public static boolean intakeBackCallsFull = false;

    /**
     * How long the back beam must stay blocked for full ({@link #intakeBackCallsFull}), seconds. 0.5: longer than any ball
     * passing it (0.4 s at most on 19429's bench of 6 Dec 2026), far shorter than a 4th ball resting there (2 s and up).
     */
    public static double intakeBackFullHoldS = 0.5;

    /**
     * With {@link #intakeBackCallsFull} on: the back beam calls full after {@link #intakeBackFullHoldS} only with a ball
     * latched at the gate ({@code BeamBreakSubsystem.latchGateBall}); without one it must hold {@link #intakeBackFullNoGateS}
     * (mentor, 6 Dec 2026: a ball at the back of the intake with nothing at the gate is a jam, not a full lane). On 19429's
     * bench of 6 Dec 2026 20:42 the latch was set at 62 of 62 back-beam fulls, the live gate beam at about 30. Off (the
     * shared value): the back beam alone. Needs the gate latch on; a dead gate beam only makes full slower.
     */
    public static boolean fullNeedsGateBall = false;

    /** The back beam's hold for full with no ball latched at the gate ({@link #fullNeedsGateBall}), seconds. */
    public static double intakeBackFullNoGateS = 2.0;

    /**
     * With {@link #intakeBackCallsFull} on: the colour sensors' own full also calls full, a backup for a beam unplugged or
     * knocked out of line (mentor, 6 Dec 2026). On 19429's bench of 6 Dec 2026 20:42 the full-spot sensor called full only
     * with the back beam already held by a 4th, never with fewer (as on its bench of 2 Dec). Its flicker does no harm here:
     * the beam holds full, and {@link #fullHoldsUntilFeed} holds a full the sensor called. Off (the shared value): the beam
     * alone; a robot whose colour sensors never see the 4th ball (20245's entrance sensor) leaves it off.
     */
    public static boolean colourBacksUpBeam = false;

    /**
     * With {@link #intakeBackCallsFull} on: full by what the lane holds ({@link NectarAwareFull}; mentor, 8 Dec 2026). With
     * NECTAR in the tracker's slots the back beam's full needs a sign of a 4th piece too (the tracker counting 4, or with 2
     * NECTAR the intake's front beam held {@link #nectarFrontHoldS}; never the front beam's own count, which counts too
     * many; or with exactly 1 NECTAR the full spot sensor held on a ball {@link #nectarFullSpotHoldS}, where
     * {@link #fullSpotCallsFull} reads it): three pieces with NECTAR among them already reach the back beam. POLLEN only: the
     * back beam alone, as before. Needs the intake's front beam; {@code Robot} fails loudly without it. Off (the shared value): the back beam alone, whatever the lane holds.
     */
    public static boolean nectarAwareFull = false;

    /** {@link #nectarAwareFull}: how long the front beam must hold for a 2-NECTAR stack's 4th, seconds. */
    public static double nectarFrontHoldS = 0.5;

    /**
     * {@link #nectarAwareFull}: how long the full spot sensor must see a ball for a 1-NECTAR stack's 4th, seconds (a ball
     * rolling past is shorter). NaN or negative: the full spot is never a witness.
     */
    public static double nectarFullSpotHoldS = 0.3;

    /**
     * The log-only 5th by the intake beams ({@code /Lane/FifthBeams}): the back beam full as {@link #intakeBackFullHoldS}
     * and the front beam blocked this long too, seconds. On 19429's bench of 6 Dec 2026 the front beam was never blocked
     * over 0.15 s alone, only with a 4th resting at the back: a 5th in the intake, held up to 18 s (G407: more than 4 is a
     * foul). Nothing acts on it; {@code /Lane/FifthBeamsWouldOut} says when a back-out would have run.
     */
    public static double fifthFrontHoldS = 0.3;

    /**
     * Once full, the lane stays full until the feed gate opens or an eject runs, whatever the sensors say after
     * (mentor, 2 Dec 2026). A piece leaves the lane only through the gate or an eject, so a full lane cannot empty
     * by itself; but a piece can roll off the sensor that called it. 19429's R-Solo of 1 Dec 22:10: the entrance
     * called full at 8.67 s, the 4th piece rolled off it as the robot drove back at 8.92 s, full cleared (the light
     * went out, the intake ran again) until the full spot called it at 9.99 s. What first calls full is unchanged.
     * The hold also lets go once neither colour sensor sees a piece at all (mentor, 3 Dec 2026): 19429's R-Solo of
     * 3 Dec 17:59 re-latched full from a piece stuck at the entrance as a volley ended, then held it with both
     * sensors empty through the whole next FLOWER pick, the intake stopped, and the third volley fired nothing.
     * "Neither sees a piece" means for {@link #fullReleaseEmptyS} on end, never one reading: 19429's Bench: Lane Full
     * of 4 Dec 2026 21:01 had the 4th piece rattling under the full spot with the intake running, its brightness jumping
     * between 0.5 and 0.02 several times a second, and each dip dropped full for a moment; an emptied lane read a
     * flat 0.00 for seconds.
     * Off (the shared value): full follows the sensors. Read every loop.
     */
    public static boolean fullHoldsUntilFeed = false;

    /**
     * {@link #fullHoldsUntilFeed}'s hold lets go on empty sensors only once neither has seen a piece for this long,
     * seconds (mentor, 4 Dec 2026: FULL flickered on 19429 with 4 in). A rattling piece's dips last about 0.1 s.
     */
    public static double fullReleaseEmptyS = 0.5;

    /**
     * Run the colour sensors' I2C buses at 400 kHz instead of the SDK's default (mentor, 1 Dec 2026: a read costs about
     * 6.6 ms of the loop at the default, {@code read_logs.py loopcost}; Brushland's docs for a compatible sensor say fast
     * mode saves a few ms a read, and the Color Sensor V3 supports it). <b>Off</b> (the shared value): the SDK's speed, as
     * before. A trial switch: compare {@code loopcost} with it off and on, then a {@code RobotDifferences} line or the
     * shared value. Set once, at construction: a Panels flip takes the next INIT. Each sensor has a bus of its own, so it
     * changes nothing else; {@link #health()} says whether the speed was set.
     */
    public static boolean fastI2c = false;

    /**
     * The full spot's full: a piece held under it this long while the intake takes in, seconds ({@link LaneFull}, as
     * {@link #fullHoldS}). Not measured at the full spot: a piece passing it, or a third piece resting there with room for a
     * fourth, may hold it this long too (the layering the mentor saw). Bench: Lane Full scores it.
     */
    public static double fullSpotFullHoldS = 1.0;

    /**
     * The full spot's presence and leave brightness ({@link #presentAbove}, {@link #leaveBelow} for the entrance). 19429's
     * Basic Drive of 1 Dec 2026 00:34, four loads: the empty lane read 0.002 to 0.006, a ball rolling past 0.02 to
     * 0.055, a ball resting there 0.10 to 0.25 with dips to 0.06 (the entrance reads a ball at 1.00: the full spot sees it
     * far dimmer). So present above 0.08, clear of a passing ball, and gone below 0.04, under the dips.
     */
    public static double fullSpotPresentAbove = 0.08;
    public static double fullSpotLeaveBelow = 0.04;

    /**
     * With the lane beam fitted ({@code BeamBreakSubsystem.laneFitted}), {@link #fullHoldS}'s place:
     * the entrance hold that, with the beam broken for {@link #laneBeamHoldS}, is full. Shorter,
     * because the beam rules out the false fulls the long hold was guarding against. 0.3 s: a piece
     * passing the entrance is under the sensor a median 0.29 s (19429) to 0.42 s (20245), and a
     * piece cannot pass the entrance once the beam's place ahead of it is filled, so the hold only
     * has to outlast one reading's jitter. <b>Not measured on a beam</b>: bench it.
     */
    public static double fullHoldWithBeamS = 0.3;

    /**
     * How long the lane beam must have been broken for "full", seconds. 0.3: longer than a piece
     * takes to pass it (120 to 250 ms at lane speed, #505), so it means a piece is sitting there:
     * the lane packed up to the beam behind the gate.
     */
    public static double laneBeamHoldS = 0.3;

    /**
     * The log-only shadow FULL ({@link LaneShadow}, {@code /Lane/FullV2}): the gate beam and the full spot both seeing a
     * piece without a break this long, seconds. Longer than a piece rolling past (about 0.1 s at lane speed) and the
     * beams' one-loop blips (39 to 49 % of their gaps under 40 ms, 4 Dec 2026). Nothing acts on it.
     */
    public static double shadowSteadyS = 0.3;

    /** The shadow FULL also needs the prefeed running in this long, seconds: the lane packed before it is judged. */
    public static double shadowPrefeedRunS = 0.5;

    /** The log-only 5th guard ({@code /Lane/FifthV2}): gate beam, full spot and the intake's front beam together, seconds. */
    public static double shadowFifthSteadyS = 0.2;

    /** How long the 5th guard would run the intake out, seconds; logged ({@code /Lane/FifthV2WouldOut}), never done. */
    public static double shadowFifthOutS = 0.3;

    /**
     * Red NECTAR's hue range, degrees; it wraps through 0. Bench, 2 Nov 2026: 9° to 22°, saturation
     * 0.76. In the Belding matches it read mostly 10° to 24°, and 33° to 39° for a piece the lane
     * logged as red NECTAR (19429, the 16:39 playoff; a second run of 35° to 40° readings in its
     * 14:41 match looks the same), so the top is 42, not the 35 first proposed: 35 would have
     * kept those as POLLEN. It was 47 until 10 Nov 2026 ({@link #pollenHueMin} says why).
     */
    public static double redNectarHueMin = 330;
    public static double redNectarHueMax = 42;
    /**
     * The empty lane's hue range, degrees, for {@link #emptyTooBright()} only: the lane's own
     * grey-green with nothing in front of the sensor. 19429, 14 to 17 Nov 2026, with and without
     * the black bottom plate: 137° to 148° at saturation about 0.46 to 0.50, whatever the
     * brightness. Kept clear of {@link #pollenHueMax}: a preload half in view read 119°.
     */
    public static double emptyHueMin = 132;
    public static double emptyHueMax = 170;

    /** Blue NECTAR's hue range, degrees. Bench, 2 Nov 2026: 212° to 232°, saturation 0.62 to 0.88. */
    public static double blueNectarHueMin = 180;
    public static double blueNectarHueMax = 270;

    /**
     * The full spot sensor, where {@link #fullSpotCallsFull} reads it, is a second witness for our own NECTAR in the
     * TeleOp's automatic boost ({@link OwnNectarSeen}): one reading at {@link #fullSpotNectarAbove} or brighter in our
     * NECTAR's hue band ({@link #redNectarHueMin} to {@link #redNectarHueMax}, or the blue ones) since the lane was last let
     * out, beside the tracker's {@code holdsOwnNectar}. It only adds a NECTAR, never removes one. Off (the shared value):
     * the tracker alone. A robot whose full spot sits on the path in turns it on in {@code RobotDifferences}.
     */
    public static boolean fullSpotWitnessesNectar = false;

    /**
     * The gate beam's empty, once a feed or an eject has let the lane out ({@code EmptyLight}'s white), empties the lane
     * tracker's count ({@link LaneTracker#emptied}). The tracker loses a piece only per shot the launcher counts, and that
     * count runs under: on 20245 on 8 Dec 2026 the tracker still counted pieces after 43 of 94 feeds the beam called
     * empty, so the next load queued behind ghosts and its order was wrong (a NECTAR in the right slot 25 times of 50;
     * replayed with this reset, 35). On for both robots; a robot with no gate beam never gets the signal. Off: the
     * tracker as before.
     */
    public static boolean emptyResetsLane = true;

    /** {@link #fullSpotWitnessesNectar}: the brightness a full spot reading needs before its hue counts. */
    public static double fullSpotNectarAbove = 0.3;

    /**
     * Whether a wrong piece at the entrance is spat out ({@link NectarReject}): the other alliance's
     * NECTAR, or a piece the reading is not sure of. The roller, the stars and the prefeed reverse for
     * {@link #rejectBurstS}, the whole lane, the prefeed only until the piece has passed back out past
     * this sensor ({@code PrefeedSubsystem.holdOnceRejectedOut}). Off: colours are logged only, and the feed gate is never
     * held shut. Read every loop, so a Panels edit applies at once.
     */
    public static boolean rejectEnemyNectar = true;

    /**
     * Whether the reject spits out <b>both</b> NECTAR colours, ours too, so the robot keeps only
     * POLLEN. Off, shared (mentor, 7 Dec 2026: both robots always do NECTAR): only the other alliance's
     * NECTAR. Needs {@link #rejectEnemyNectar} on. A robot locked out of NECTAR flips it in
     * {@code RobotDifferences}. Read every loop.
     */
    public static boolean rejectAllNectar = false;

    /**
     * How long one reject burst runs, seconds. <b>Not yet measured:</b> 0.5 is a guess at long
     * enough for the roller at {@code IntakeSubsystem.outPower} to throw one piece clear of the
     * robot. Too short and the roller takes it straight back in (another burst follows); too long
     * only costs intake time. Set from a robot ({@code doc/robot-todo.md}).
     */
    public static double rejectBurstS = 0.5;

    /**
     * The roller's power during a reject burst, 0 to 1; the stars run at {@code IntakeSubsystem.starsPower}.
     * 1.0, not the eject's {@code IntakeSubsystem.outPower} (0.6): at 0.6 a burst on 20245 left a
     * NECTAR at the mouth, and it rolled back in (5 Nov 2026). Lower it if pieces fly too far.
     */
    public static double rejectRollerPower = 1.0;

    /**
     * Fresh readings in a row, each a wrong piece ({@link NectarReject#judge}), before a burst
     * starts. 1: the sensor makes a new reading only about every 100 ms, so at the 50 ms read rate
     * two in a row were most often the same reading twice (Fruitport, 21 Nov 2026), and a NECTAR
     * passing the entrance is under the sensor for 0.13 s (20245, Q-28). With the glitches dropped
     * ({@link #maxPlausibleChannel}) one reading is enough, and a false one costs a POLLEN at most.
     */
    public static int rejectAfterReadings = 1;

    /**
     * A reading with any colour channel at or above this is not of a real piece and is dropped
     * ({@link NectarReject#plausible}): no lane, full or reject decision sees it. Fruitport, 21 Nov
     * 2026: real pieces never read a channel above 0.19 (8030 readings at brightness over 0.5), while
     * 20245 read 92 glitches at brightness 1.00 with red at 1.0, two of which (red 1, green 0, blue
     * 0, hue 0°) fired a red NECTAR reject on BLUE in Q-20. NaN: only the brightness test (1.00).
     */
    public static double maxPlausibleChannel = 0.5;

    /**
     * A hue this many degrees from the other alliance's NECTAR range is that NECTAR too: an
     * uncertain piece is treated as wrong (mentor, 22 Nov 2026). The gap that matters is red NECTAR's
     * top ({@link #redNectarHueMax}, 42°, real red read up to 40° at Belding) against POLLEN's bottom
     * ({@link #pollenHueMin}, 43°, a dim POLLEN read 44° to 55°): on BLUE, 5 rejects a POLLEN read at
     * 47° or below. Not used for our own NECTAR, which is 170° from the other colour.
     */
    public static double rejectDoubtDeg = 5;

    /**
     * A dim reading from this brightness up, in or near the other alliance's NECTAR colour, is a
     * wrong NECTAR just off the sensor's spot ({@link NectarReject.Sighting#WRONG_FAINT}). The empty
     * lane read 0.006 to 0.012 on 20245 at Fruitport; in Q-11 the red NECTAR that was launched read
     * 0.018 to 0.022 inside the lane after the bursts. NaN: no faint sightings.
     */
    public static double rejectFaintAbove = 0.015;

    /**
     * A faint sighting needs at least this saturation: the empty lane read 0.33 to 0.42 on 20245
     * and 0.46 to 0.50 lit on 19429 (at a grey-green hue, never near either NECTAR); the faint red
     * NECTAR in Q-11 0.50 to 0.73.
     */
    public static double rejectFaintMinSaturation = 0.45;

    /**
     * How long after a bright wrong reading a faint one still counts, seconds; while the lane is
     * suspect it always does. A faint reading alone never makes the lane suspect: an empty lane on
     * 20245 once read 0.02 to 0.03 at a blue hue (5 Nov 2026).
     */
    public static double rejectFaintWindowS = 3.0;

    /**
     * Whether the feed gate stays shut while a wrong NECTAR may be in the lane
     * ({@link #wrongNectarMayBeIn()}). Off: the bursts only, as before 22 Nov 2026, when 20245
     * launched a red NECTAR on BLUE (Fruitport Q-11). Read every loop.
     */
    public static boolean shutGateOnWrongNectar = true;

    /**
     * After a wrong NECTAR was seen leaving the entrance while the lane ran outward, the sensor must
     * read clean this long before the lane is clear again, seconds. Q-28 (20245 on RED): the burst
     * carried a BLUE NECTAR off the spot in 0.4 s and the lane stayed clean.
     */
    public static double wrongNectarClearS = 1.0;

    /**
     * The lane running outward this long with no bright wrong reading (the driver's eject) clears a
     * suspect lane, seconds: long enough to carry anything in the lane out past the sensor.
     * <b>Not measured:</b> 1.0 is a guess at a full lane's eject; bench it ({@code doc/robot-todo.md}).
     * Above {@link #rejectBurstS}, so a burst alone never clears it this way.
     */
    public static double wrongNectarEjectClearS = 1.0;

    /**
     * After each burst, how long the roller and the stars stay stopped so the piece rolls clear,
     * seconds. The intake is asked to take in almost all the time (biobuzz#456), so with no hold-off
     * the roller would take the piece straight back. <b>Not yet measured:</b> 0.3 is a guess.
     * 0 turns it off.
     */
    public static double rejectHoldOffS = 0.3;

    /**
     * The backstop: more than this many bursts within {@link #rejectWindowS} and the reject stops
     * until the sensor sees something other than the wrong NECTAR. A piece wedged where a burst
     * cannot clear it then does not run the intake backwards for the rest of the match. 0: no cap.
     */
    public static int rejectMaxBursts = 3;
    /** The window for {@link #rejectMaxBursts}, seconds. */
    public static double rejectWindowS = 3.0;

    private final NormalizedColorSensor sensor;
    private final LauncherSubsystem launcher;
    private final IntakeSubsystem intake;
    private final PrefeedSubsystem prefeed;
    private final FeederSubsystem feeder;
    private final LaneTracker lane = new LaneTracker();
    /** {@link #laneEmptied()} was called since the last update. */
    private boolean laneEmptied;
    private final LaneFull laneFull = new LaneFull();
    /** The full-spot sensor ({@link #fullSpotCallsFull}); null while it is off. */
    private final NormalizedColorSensor fullSpotSensor;
    private final LaneFull fullSpotLaneFull = new LaneFull();
    /** The feed gate is open: it ends a held full ({@link #fullHoldsUntilFeed}). Never, until {@link #releaseFullWhile}. */
    private BooleanSupplier feeding = () -> false;
    /** The lane called full and has not fed or ejected since ({@link #fullHoldsUntilFeed}). */
    private boolean fullHeld;
    /** When a colour sensor last saw a piece, ms; {@link Long#MIN_VALUE} before the first ({@link #fullReleaseEmptyS}). */
    private long pieceLastSeenMs = Long.MIN_VALUE;
    private float fullSpotRed;
    private float fullSpotGreen;
    private float fullSpotBlue;
    private float fullSpotAlpha;
    private boolean fullSpotPlausible = true;
    /** The entrance was read last loop: the full spot reads this loop, so no loop pays for two I2C reads. */
    private boolean fullSpotDue;
    /** Whether the latest {@link #update()} read the full spot. */
    private boolean fullSpotFresh;
    private double fullSpotHue = Double.NaN;
    private double fullSpotSaturation = Double.NaN;
    /**
     * What the full spot makes of the piece under it, judged as the entrance's reject would ({@link NectarReject#judge}, at
     * the full spot's own presence level, no faint sightings). <b>Log only</b> (mentor, 1 Dec 2026): nothing acts on it until
     * a bench with red and blue NECTAR at the full spot shows it separates them.
     */
    private NectarReject.Sighting fullSpotSighting = NectarReject.Sighting.NOTHING;
    private final OwnNectarSeen fullSpotOwnNectar = new OwnNectarSeen();
    /** The lane beam ({@code BeamBreakSubsystem.lane()}); null while none is fitted, and full is the colour sensor's alone. */
    private BeamBreak laneBeam;
    /** The intake's back beam when it calls full ({@link #intakeBackCallsFull}); null otherwise. */
    private BeamBreak intakeBackBeam;
    /** The intake's front beam, for {@link #nectarAwareFull}; null otherwise. */
    private BeamBreak intakeFrontBeam;
    private final NectarAwareFull nectarAware = new NectarAwareFull();
    /** {@link #nectarAwareFull}'s verdict this loop: the back beam's full, given what the lane holds. */
    private boolean nectarAwareFullNow;
    /** A ball latched at the gate ({@link #fullNeedsGateBall}); null when not asked. */
    private BooleanSupplier gateBall;
    private final NectarReject reject = new NectarReject();
    /** Our alliance, for which NECTAR to reject; UNKNOWN (never rejects) until {@link #alliance} is called. */
    private Alliance alliance = Alliance.UNKNOWN;
    private LaneTracker.Piece lastPiece = LaneTracker.Piece.UNKNOWN;
    /** Whether the latest reading could be of a real piece ({@link #maxPlausibleChannel}). */
    private boolean plausible = true;
    /** Readings dropped as implausible since init. */
    private long implausible;

    private long lastReadNs;
    private long lastUpdateNs;
    private boolean everRead;
    private boolean fresh;
    /** Whether the last {@link #update()} found that a piece could move under the sensor. */
    private boolean watching;
    private float red;
    private float green;
    private float blue;
    private float alpha;
    private double hueDeg = Double.NaN;
    private double saturation = Double.NaN;
    private String atInit;
    /** Since when, ms, every fresh reading has looked like a lit empty lane ({@link #emptyReadsAboveLeave}); -1 while not. */
    private long brightEmptySinceMs = -1;

    /**
     * How long the empty lane must read at or above {@link #leaveBelow} before
     * {@link #emptyTooBright()} says so, ms: four slow (idle) readings, so a piece passing the edge
     * of the sensor never trips it.
     */
    static final long BRIGHT_EMPTY_HOLD_MS = 1000;

    /**
     * @param hardwareMap the sensor is {@link DeviceNames#COLOR_SENSOR}
     * @param launcher    read for its shots; updated before this subsystem
     * @param intake      read for running outward; updated before this subsystem
     * @param prefeed     read for running outward; updated before this subsystem
     * @param feeder      read for feeding or reversing, when pieces move; updated before this subsystem
     */
    public ColorSensorSubsystem(HardwareMap hardwareMap, LauncherSubsystem launcher,
                                IntakeSubsystem intake, PrefeedSubsystem prefeed, FeederSubsystem feeder) {
        this.launcher = launcher;
        this.intake = intake;
        this.prefeed = prefeed;
        this.feeder = feeder;
        sensor = hardwareMap.get(NormalizedColorSensor.class, DeviceNames.COLOR_SENSOR);
        if (fullSpotCallsFull) {
            fullSpotSensor = hardwareMap.tryGet(NormalizedColorSensor.class, DeviceNames.LANE_COLOR_SENSOR);
            if (fullSpotSensor == null) {
                throw new IllegalStateException("ColorSensorSubsystem.fullSpotCallsFull is on, but the active configuration has"
                        + " no colour sensor \"" + DeviceNames.LANE_COLOR_SENSOR + "\". Add <RevColorSensorV3 name=\""
                        + DeviceNames.LANE_COLOR_SENSOR + "\" port=\"3\" bus=\"3\" /> to the robot's XML (full TeamCode"
                        + " install, Activate), or turn the switch off in RobotDifferences.");
            }
        } else {
            fullSpotSensor = null;
        }
        busSpeed = fastI2c ? fastBus(sensor) + (fullSpotSensor != null ? ", the full spot " + fastBus(fullSpotSensor) : "") : null;
    }

    /** What {@link #fastI2c} did at construction, for {@link #health()}; null with it off. */
    private final String busSpeed;

    /** Sets a colour sensor's bus to 400 kHz and says what happened ({@link I2cBusSpeed#fast}). */
    static String fastBus(Object sensor) {
        return I2cBusSpeed.fast(sensor);
    }

    /** One read, so {@link #health()} can say what the sensor answered. Not in the loop. */
    @Override
    public void initialize() {
        read(System.nanoTime());
        readFullSpot();
        lastUpdateNs = lastReadNs;
        watching = false;
        atInit = allZero()
                ? "reads all zero: unplugged, or not on the bus robot_<name>.xml gives it"
                : String.format(Locale.US, "answering: %s, gain %.1f", summary(), sensor.getGain());
        if (fullSpotSensor != null) {
            atInit += fullSpotAllZero()
                    ? "; the full spot (" + fullSpotRole() + ") reads all zero: unplugged, or not on its bus"
                    : String.format(Locale.US, "; the full spot (%s) answering, brightness %.3f", fullSpotRole(), fullSpotAlpha);
        }
        if (busSpeed != null) atInit += "; " + busSpeed;
    }

    @Override
    public void start() {
    }

    @Override
    public void update() {
        long now = System.nanoTime();
        lastUpdateNs = now;
        // A piece out of the lane: the throat beam's ball when one is fitted, else a counted dip.
        boolean shot = launcher.launchedThisLoop();
        // A reject's hold-off stops everything, but the piece may roll back under the sensor:
        // keep the fast rate (5 Nov 2026, the slow rate missed one rolling back in).
        boolean canMove = pieceCanMove(intake.state(), intake.starsState(), intake.holdingForFull(),
                prefeed.state(), feeder.state(), shot) || reject.phase() != NectarReject.Phase.IDLE;
        fresh = readDue(everRead, (now - lastReadNs) / 1_000_000L, canMove, watching,
                readEveryMs, readIdleEveryMs);
        watching = canMove;
        // One I2C read a loop (1 Dec 2026: two in one loop slowed 19429's loop from 20 to 31 ms and the
        // drive felt laggy): the full spot reads the loop after the entrance, and the entrance waits a loop if
        // both fall due together.
        fullSpotFresh = false;
        if (fullSpotDue) {
            readFullSpot();
            fullSpotFresh = true;
            fullSpotDue = false;
            fresh = false;
        } else if (fresh && fullSpotSensor != null) {
            fullSpotDue = true;
        }
        if (fresh) {
            read(now);
            plausible = NectarReject.plausible(red, green, blue, alpha, maxPlausibleChannel);
            if (!plausible) implausible++;
        }
        // A glitch reading is logged (fresh) but decides nothing: as if not read.
        boolean usable = fresh && plausible;
        // The lane runs outward when the stars do, whatever the roller does.
        boolean outward = intake.starsState() == IntakeSubsystem.State.OUT
                || prefeed.state() == PrefeedSubsystem.State.OUT;
        LaneTracker.Piece piece = LaneTracker.classify(hueDeg, pollenHueMin, pollenHueMax,
                redNectarHueMin, redNectarHueMax, blueNectarHueMin, blueNectarHueMax);
        if (usable) lastPiece = piece;
        lane.step(usable, alpha, piece, outward, shot, presentAbove, leaveBelow);
        // The OpMode's own eject (driver or operator unjam) clears the whole lane; a NECTAR reject does not.
        boolean ejecting = intake.requested() == IntakeSubsystem.State.OUT;
        if (ejecting) {
            lane.ejected();
            laneFull.clear();
        }
        // The gate beam called the lane empty after a feed (RobotOpMode): what the tracker still counts is ghosts.
        if (laneEmptied) {
            laneEmptied = false;
            if (emptyResetsLane) lane.emptied();
        }
        // Seen above leaveBelow, not presentAbove: a NECTAR at the edge of the spot still counts.
        double seenAbove = Double.isNaN(leaveBelow) ? presentAbove : Math.min(leaveBelow, presentAbove);
        NectarReject.Sighting sighting = usable
                ? NectarReject.judge(hueDeg, saturation, alpha, alliance, rejectAllNectar, seenAbove,
                        rejectFaintAbove, rejectFaintMinSaturation, rejectDoubtDeg, pollenHueMin, pollenHueMax,
                        redNectarHueMin, redNectarHueMax, blueNectarHueMin, blueNectarHueMax)
                : NectarReject.Sighting.NOTHING;
        reject.step(now / 1_000_000L, usable, sighting, outward, rejectEnemyNectar, rejectAfterReadings,
                rejectBurstS * 1000.0, rejectHoldOffS * 1000.0, rejectMaxBursts, rejectWindowS * 1000.0,
                rejectFaintWindowS * 1000.0, wrongNectarClearS * 1000.0, wrongNectarEjectClearS * 1000.0);
        if (usable) {
            long nowMs = now / 1_000_000L;
            if (!emptyReadsAboveLeave(alpha, hueDeg, presentAbove, leaveBelow, emptyHueMin, emptyHueMax)) {
                brightEmptySinceMs = -1;
            } else if (brightEmptySinceMs < 0) {
                brightEmptySinceMs = nowMs;
            }
        }
        if (usable) {
            // Full is the sensor alone: a piece held under it for fullHoldS. With fullHoldS off
            // (NaN or negative), full is off.
            laneFull.step(now / 1_000_000L, alpha, intake.requested() == IntakeSubsystem.State.IN,
                    presentAbove, leaveBelow, (laneBeam == null ? fullHoldS : fullHoldWithBeamS) * 1000.0);
        }
        if (fullSpotSensor != null) {
            if (ejecting) fullSpotLaneFull.clear();
            // Read the loop after the entrance sensor, at its rate: a piece that can move under one can under the other.
            if (fullSpotFresh) {
                fullSpotSighting = fullSpotPlausible
                        ? NectarReject.judge(fullSpotHue, fullSpotSaturation, fullSpotAlpha, alliance, rejectAllNectar,
                                fullSpotPresentAbove, Double.NaN, Double.NaN, rejectDoubtDeg, pollenHueMin, pollenHueMax,
                                redNectarHueMin, redNectarHueMax, blueNectarHueMin, blueNectarHueMax)
                        : NectarReject.Sighting.NOTHING;
            }
            if (fullSpotWitnessesNectar) {
                double hueMin = alliance == Alliance.RED ? redNectarHueMin : alliance == Alliance.BLUE ? blueNectarHueMin : Double.NaN;
                double hueMax = alliance == Alliance.RED ? redNectarHueMax : alliance == Alliance.BLUE ? blueNectarHueMax : Double.NaN;
                fullSpotOwnNectar.step(fullSpotFresh && fullSpotPlausible, fullSpotAlpha, fullSpotHue, fullSpotNectarAbove,
                        hueMin, hueMax, ejecting || feeding.getAsBoolean());
            }
            if (fullSpotFresh && fullSpotPlausible) {
                fullSpotLaneFull.step(now / 1_000_000L, fullSpotAlpha, intake.requested() == IntakeSubsystem.State.IN,
                        fullSpotPresentAbove, fullSpotLeaveBelow, fullSpotFullHoldS * 1000.0);
            }
        }
        long nowMs = now / 1_000_000L;
        if (nectarAwareFull && intakeBackBeam != null) {
            nectarAwareFullNow = nectarAware.step(beamFull(intakeBackBeam, backHoldS(gateBall == null || gateBall.getAsBoolean(),
                            intakeBackFullHoldS, intakeBackFullNoGateS)), nectarInLane(), lane.count(),
                    intakeFrontBeam == null ? 0.0 : intakeFrontBeam.blockedForMs() / 1000.0, nectarFrontHoldS,
                    fullSpotSensor == null ? Double.NaN : fullSpotLaneFull.presentForMs() / 1000.0, nectarFullSpotHoldS);
        }
        boolean presentNow = anyPiecePresent();
        if (presentNow) pieceLastSeenMs = nowMs;
        fullHeld = holdFull(fullHeld, sensorsFull(), fullHoldsUntilFeed, ejecting || feeding.getAsBoolean(),
                seenWithin(presentNow, pieceLastSeenMs, nowMs, fullReleaseEmptyS));
    }

    /**
     * The lane is full: a piece held under the sensor ({@link LaneFull}), as of the last reading;
     * with the lane beam fitted, and the beam broken for {@link #laneBeamHoldS} too
     * ({@link #fullWithBeam}). The indicator's green, the intake's hold and the Autos'
     * {@code IntakeFull} all read this.
     */
    public boolean full() {
        return fullWithBeam(colourFull(), laneBeam, laneBeamHoldS);
    }

    /**
     * The colour sensors' own full, whatever the lane beam says: the full spot's with {@link #fullSpotCallsFull} on (or the
     * entrance's too, with {@link #fullSpotOrEntranceFull}), else the entrance's. For the match log, to compare with
     * the beam.
     */
    public boolean colourFull() {
        return sensorsFull() || fullHeld;
    }

    /** The sensors' full now, without {@link #fullHoldsUntilFeed}'s hold. */
    private boolean sensorsFull() {
        if (intakeBackBeam != null && (nectarAwareFull ? nectarAwareFullNow : beamFull(intakeBackBeam,
                backHoldS(gateBall == null || gateBall.getAsBoolean(), intakeBackFullHoldS, intakeBackFullNoGateS)))) return true;
        if (intakeBackBeam != null && !colourBacksUpBeam) return false;
        return colourSensorsFull();
    }

    /** The colour sensors' full: the full spot's where it is fitted (or the entrance's too), else the entrance's. */
    private boolean colourSensorsFull() {
        if (fullSpotSensor == null) return laneFull.full();
        return fullSpotLaneFull.full() || (fullSpotOrEntranceFull && laneFull.full());
    }

    /** Either colour sensor sees a piece under it now: the entrance's, or the full spot's where it is fitted. */
    private boolean anyPiecePresent() {
        return laneFull.present() || (fullSpotSensor != null && fullSpotLaneFull.present())
                || (intakeBackBeam != null && intakeBackBeam.blocked());
    }

    /**
     * Full by a beam where the 4th ball rests: blocked, and for {@code holdS} (NaN or negative: as 0, any block). A
     * null beam is never full. Pure, so a test can check it.
     */
    static double backHoldS(boolean ballAtGate, double holdS, double noGateHoldS) {
        return ballAtGate ? holdS : noGateHoldS;
    }

    /**
     * Ask whether a ball is latched at the gate before the back beam calls full quickly ({@link #fullNeedsGateBall});
     * null: never asked. Wired once by {@code Robot}.
     */
    public void ballAtGate(BooleanSupplier latched) {
        this.gateBall = latched;
    }

    public static boolean beamFull(BeamBreak beam, double holdS) {
        if (beam == null || !beam.blocked()) return false;
        return beam.blockedForMs() >= (holdS > 0 ? holdS * 1000.0 : 0.0);
    }

    /**
     * Call full by the intake's back beam from now on ({@link #intakeBackCallsFull}); null keeps the colour sensors.
     * Wired once by {@code Robot}, which updates the beams before this subsystem.
     */
    public void intakeBackBeam(BeamBreak beam) {
        this.intakeBackBeam = beam;
    }

    /** The intake's front beam, for {@link #nectarAwareFull}; null keeps the back beam alone. Wired once by {@code Robot}. */
    public void intakeFrontBeam(BeamBreak beam) {
        this.intakeFrontBeam = beam;
    }

    /** NECTAR pieces (either alliance's) in the tracker's slots. */
    private int nectarInLane() {
        int n = 0;
        for (int i = 0; i < LaneTracker.SLOTS; i++) {
            LaneTracker.Piece p = lane.slot(i);
            if (p == LaneTracker.Piece.RED_NECTAR || p == LaneTracker.Piece.BLUE_NECTAR) n++;
        }
        return n;
    }

    /** {@link #nectarAwareFull}'s state, for the match log; null while it is off. */
    public NectarAwareFull nectarAware() {
        return nectarAwareFull && intakeBackBeam != null ? nectarAware : null;
    }

    /** Whether the intake's back beam calls full ({@link #intakeBackBeam}). */
    public boolean usesIntakeBackBeam() {
        return intakeBackBeam != null;
    }

    /**
     * {@link #fullHoldsUntilFeed}'s hold, one step: held from the first full until a feed, an eject, or both colour
     * sensors empty.
     *
     * @param held        held as of the last step
     * @param sensorsFull the sensors call full now
     * @param on          the switch
     * @param released    the feed gate is open, or an eject runs, this step
     * @param anyPresent  a colour sensor saw a piece within {@link #fullReleaseEmptyS}; none lets the hold go
     */
    static boolean holdFull(boolean held, boolean sensorsFull, boolean on, boolean released, boolean anyPresent) {
        if (!on || released) return false;
        return sensorsFull || (held && anyPresent);
    }

    /**
     * A piece is seen now, or was within {@code windowS} of {@code nowMs}. Never before the first sighting
     * ({@link Long#MIN_VALUE}); a window that is NaN or not positive is "now" only.
     */
    static boolean seenWithin(boolean presentNow, long lastSeenMs, long nowMs, double windowS) {
        if (presentNow) return true;
        if (lastSeenMs == Long.MIN_VALUE || !(windowS > 0)) return false;
        return nowMs - lastSeenMs < windowS * 1000.0;
    }

    /** What opens the feed gate, which ends a held full ({@link #fullHoldsUntilFeed}). {@code Robot} wires it once. */
    public void releaseFullWhile(BooleanSupplier feeding) {
        this.feeding = feeding;
    }

    /** The entrance sensor's full, whichever sensor calls it: for the log and the bench, to compare with the full spot's. */
    public boolean entranceFull() {
        return laneFull.full();
    }

    /**
     * What the full-spot sensor does: "calls full"; "1-NECTAR witness" where the back beam calls full by what the lane holds
     * ({@link #nectarAwareFull}); or "logged only" where the intake's back beam calls full and the colour sensors do not back
     * it up ({@link #intakeBackCallsFull} on, {@link #colourBacksUpBeam} off).
     */
    public static String fullSpotRole() {
        if (intakeBackCallsFull && nectarAwareFull) return "1-NECTAR witness";
        return intakeBackCallsFull && !colourBacksUpBeam ? "logged only" : "calls full";
    }

    /** Whether the full-spot sensor is read ({@link #fullSpotCallsFull}, and the sensor found at construction). */
    public boolean usesFullSpot() {
        return fullSpotSensor != null;
    }

    /** The full spot's full detector, or null while it is off ({@link #fullSpotCallsFull}). */
    public LaneFull fullSpotLaneFull() {
        return fullSpotSensor == null ? null : fullSpotLaneFull;
    }

    /** The full spot's latest brightness (its clear channel); NaN while it is off. */
    public double fullSpotAlpha() {
        return fullSpotSensor == null ? Double.NaN : fullSpotAlpha;
    }

    /** The full spot's latest reading, red, green, blue: for the match log. */
    public float fullSpotRed() {
        return fullSpotRed;
    }

    public float fullSpotGreen() {
        return fullSpotGreen;
    }

    public float fullSpotBlue() {
        return fullSpotBlue;
    }

    /**
     * Full by the colour sensor and the lane beam together: with no beam ({@code null}), the colour
     * sensor's alone; with one, both must agree, the beam broken for {@code beamHoldS} (NaN or
     * negative: as 0, any break).
     *
     * <p>Why both (Fruitport, 21 Nov 2026, 15 match logs): the colour sensor read FULL 37 s a match
     * on 19429 and 29 s on 20245. Judged by what the next feed fired, 20 s a match of 19429's (0.8 s
     * of 20245's) was a piece held at the entrance with two or fewer ahead of it: the intake stopped
     * with room for two. A beam where the third piece sits refuses every one of those; with three
     * ahead the lane really is full. Pure, so a test can check it.
     */
    static boolean fullWithBeam(boolean colourFull, BeamBreak beam, double beamHoldS) {
        if (!colourFull) return false;
        if (beam == null) return true;
        double holdMs = beamHoldS > 0 ? beamHoldS * 1000.0 : 0.0;
        return beam.blocked() && beam.blockedForMs() >= holdMs;
    }

    /**
     * Decide full with the lane beam from now on ({@code BeamBreakSubsystem.lane()}); null keeps the
     * colour sensor alone. Wired once by {@code Robot}, which updates the beam before this subsystem.
     */
    public void laneBeam(BeamBreak beam) {
        this.laneBeam = beam;
    }

    /** Whether full needs the lane beam to agree ({@link #laneBeam}). */
    public boolean usesLaneBeam() {
        return laneBeam != null;
    }

    /**
     * Whether the lane, with no piece under the sensor, reads at or above {@link #leaveBelow}, and
     * has for {@link #BRIGHT_EMPTY_HOLD_MS}: a piece that comes in is then never seen to leave, so
     * the lane reads full after one second of intake with nothing in it. It happened on 19429 from
     * 16 Nov 2026, when more ambient light reached the lane: the empty lane read 0.034 before and
     * 0.055 to 0.085 after, against a leaveBelow of 0.05, and the presence latched for whole runs.
     * An INIT warning ({@code InitWarnings.Kind.LANE_SENSOR_EMPTY}) reads it.
     */
    public boolean emptyTooBright() {
        return brightEmptySinceMs >= 0 && lastReadNs / 1_000_000L - brightEmptySinceMs >= BRIGHT_EMPTY_HOLD_MS;
    }

    /**
     * Whether one reading looks like an empty lane too bright for {@link #leaveBelow}: at or above
     * the leave level, in the empty lane's grey-green ({@link #emptyHueMin} to {@link #emptyHueMax}).
     * Colour, not a brightness band: a preload sitting half in view of the sensor in an Auto's INIT
     * read 0.096, between the leave and presence levels, at a hue of 119° (19429, 17 Nov 2026, with
     * the plate), and is a piece, not a lit empty lane. Pure, so a test can check it.
     */
    static boolean emptyReadsAboveLeave(double alpha, double hueDeg, double presentAbove, double leaveBelow,
                                        double emptyHueMin, double emptyHueMax) {
        if (Double.isNaN(alpha) || Double.isNaN(presentAbove)) return false;
        double leave = Double.isNaN(leaveBelow) ? presentAbove : Math.min(leaveBelow, presentAbove);
        return alpha >= leave && LaneTracker.inRange(hueDeg, emptyHueMin, emptyHueMax);
    }

    /** The full detector itself, for the match log's dwell of each piece. */
    public LaneFull laneFull() {
        return laneFull;
    }

    /** Our alliance, for which NECTAR to reject. {@code RobotOpMode} sets it at PLAY, from {@code setup.alliance()}. */
    public void alliance(Alliance ours) {
        alliance = ours == null ? Alliance.UNKNOWN : ours;
    }

    /**
     * Whether the other alliance's NECTAR is being spat out ({@link NectarReject}), as of the last
     * update. The intake reads it and reverses the roller and the stars; the prefeed follows them out.
     */
    public boolean rejecting() {
        return reject.rejecting();
    }

    /**
     * Whether a wrong NECTAR may be in the lane ({@link NectarReject#suspect()}) and the feed gate
     * must stay shut ({@link #shutGateOnWrongNectar}). {@code FeedGateSubsystem} reads it.
     */
    public boolean wrongNectarMayBeIn() {
        return shutGateOnWrongNectar && reject.suspect();
    }

    /** Whether the latest reading could be of a real piece; a glitch decides nothing ({@link #maxPlausibleChannel}). */
    public boolean plausible() {
        return plausible;
    }

    /** Readings dropped as glitches since init ({@link #maxPlausibleChannel}). */
    public long implausibleReadings() {
        return implausible;
    }

    /** Whether the hold-off after a burst is running: the intake keeps the roller and stars stopped. */
    public boolean holdingOffAfterReject() {
        return reject.holdingOff();
    }

    /** The reject itself, for the match log's bursts. */
    public NectarReject reject() {
        return reject;
    }

    /**
     * A reject burst is running and its wrong piece has already passed back out past this sensor: the lane behind it
     * need not back out any further ({@code PrefeedSubsystem.holdOnceRejectedOut}).
     */
    public boolean rejectedPieceOut() {
        return reject.rejecting() && reject.wrongPieceSeenLeaving();
    }

    /** The colour of the latest reading ({@link LaneTracker#classify}), for the match log. */
    public LaneTracker.Piece lastPiece() {
        return lastPiece;
    }

    /**
     * The lane is empty by the gate beam, after a feed or an eject let it out ({@code EmptyLight}'s white): with
     * {@link #emptyResetsLane} on, the tracker's count goes to zero at the next {@link #update()}. Called by
     * {@code RobotOpMode} while that holds and the tracker still counts a piece.
     */
    public void laneEmptied() {
        laneEmptied = true;
    }

    /** What it thinks is in the lane. Data only: never decide anything from it. */
    public LaneTracker lane() {
        return lane;
    }

    /**
     * Whether a piece can move under the sensor this loop, so it is read every {@link #readEveryMs}
     * (class comment, "When it reads"): a shot just counted, the feeder feeding or reversing (the
     * gate open, or the lane backing out), the prefeed running, or the roller or the stars turning,
     * unless all they do is hold a full lane ({@code holdingForFull}: pressed on a lane with no
     * room, the piece under the sensor stays). The feeder's standby (its wheels turning behind the
     * shut gate) is not a feed: its state stays IDLE. Pure, so a test can check it.
     */
    static boolean pieceCanMove(IntakeSubsystem.State roller, IntakeSubsystem.State stars, boolean holdingForFull,
                                PrefeedSubsystem.State prefeed, FeederSubsystem.State feeder,
                                boolean shotJustDetected) {
        if (shotJustDetected) return true;
        if (feeder != FeederSubsystem.State.IDLE) return true;
        if (prefeed != PrefeedSubsystem.State.IDLE) return true;
        if (holdingForFull) return false;
        return roller != IntakeSubsystem.State.IDLE || stars != IntakeSubsystem.State.IDLE;
    }

    /**
     * Whether to read this loop: the first time; at once when a piece can move and could not last
     * loop (a feed, a shot, an eject or the intake starting), so nothing waits out the slow
     * interval; otherwise once {@link #readIntervalMs} has passed since the last read. Pure.
     */
    static boolean readDue(boolean everRead, long sinceLastReadMs, boolean canMove, boolean couldMoveLastLoop,
                           int readEveryMs, int readIdleEveryMs) {
        if (!everRead) return true;
        if (canMove && !couldMoveLastLoop) return true;
        return sinceLastReadMs >= readIntervalMs(canMove, readEveryMs, readIdleEveryMs);
    }

    /**
     * How long between reads, ms: {@code readEveryMs} while a piece can move under the sensor,
     * else {@code readIdleEveryMs}, never faster than the first. Negatives read as 0 (every loop).
     * Pure, so a test can check it.
     */
    static long readIntervalMs(boolean laneMoving, int readEveryMs, int readIdleEveryMs) {
        long moving = Math.max(0, readEveryMs);
        return laneMoving ? moving : Math.max(moving, readIdleEveryMs);
    }

    private void read(long now) {
        NormalizedRGBA c = sensor.getNormalizedColors();
        red = c.red;
        green = c.green;
        blue = c.blue;
        alpha = c.alpha;
        hueDeg = hueDegrees(red, green, blue);
        saturation = saturation(red, green, blue);
        lastReadNs = now;
        everRead = true;
    }

    private void readFullSpot() {
        if (fullSpotSensor == null) return;
        NormalizedRGBA s = fullSpotSensor.getNormalizedColors();
        fullSpotRed = s.red;
        fullSpotGreen = s.green;
        fullSpotBlue = s.blue;
        fullSpotAlpha = s.alpha;
        fullSpotHue = hueDegrees(fullSpotRed, fullSpotGreen, fullSpotBlue);
        fullSpotSaturation = saturation(fullSpotRed, fullSpotGreen, fullSpotBlue);
        fullSpotPlausible = NectarReject.plausible(fullSpotRed, fullSpotGreen, fullSpotBlue, fullSpotAlpha, maxPlausibleChannel);
    }

    /** The full spot's latest hue, degrees (NaN with no colour), and saturation: for the match log. */
    public double fullSpotHueDegrees() {
        return fullSpotHue;
    }

    public double fullSpotSaturation() {
        return fullSpotSaturation;
    }

    /**
     * Our own NECTAR seen at the full spot since the lane was last let out ({@link #fullSpotWitnessesNectar}); false while
     * that is off or there is no full spot sensor. The TeleOp's automatic boost takes it beside the tracker.
     */
    public boolean fullSpotSawOwnNectar() {
        return fullSpotWitnessesNectar && fullSpotSensor != null && fullSpotOwnNectar.seen();
    }

    /** What the full spot makes of its piece ({@link #fullSpotSighting}): log only, nothing acts on it. */
    public NectarReject.Sighting fullSpotSighting() {
        return fullSpotSighting;
    }

    /** The colour the full spot's latest reading classifies as ({@link LaneTracker#classify}), for the match log. */
    public LaneTracker.Piece fullSpotPiece() {
        return LaneTracker.classify(fullSpotHue, pollenHueMin, pollenHueMax, redNectarHueMin, redNectarHueMax,
                blueNectarHueMin, blueNectarHueMax);
    }

    /** Whether the latest {@link #update()} read the full-spot sensor; the log writes only fresh readings. */
    public boolean fullSpotFresh() {
        return fullSpotFresh;
    }

    @Override
    public void stop() {
    }

    /** Whether the latest {@link #update()} read the sensor; the log writes only fresh readings. */
    public boolean fresh() {
        return fresh;
    }

    /**
     * Whether the latest {@link #update()} read at the fast rate, {@link #readEveryMs}, because a
     * piece could move under the sensor ({@link #pieceCanMove}); false while it reads every
     * {@link #readIdleEveryMs}, when every answer here may be up to that old.
     */
    public boolean watching() {
        return watching;
    }

    /** How old the reading behind every answer here is, ms, as of the latest {@link #update()}; NaN before the first. */
    public double readAgeMs() {
        return everRead ? (lastUpdateNs - lastReadNs) / 1e6 : Double.NaN;
    }

    public float red() {
        return red;
    }

    public float green() {
        return green;
    }

    public float blue() {
        return blue;
    }

    /** The clear channel: total light, colour or not. */
    public float alpha() {
        return alpha;
    }

    /** Hue, 0 to 360°: 0 red, 120 green, 240 blue. NaN for no colour at all (grey or dark). */
    public double hueDegrees() {
        return hueDeg;
    }

    /** Saturation, 0 (grey) to 1 (pure colour). */
    public double saturation() {
        return saturation;
    }

    @Override
    public String health() {
        return atInit;
    }

    /**
     * Whether the robot keeps our own NECTAR: always, on both robots and in every OpMode (mentor, 7 Dec 2026), unless
     * {@link #rejectAllNectar} is on. The other alliance's is rejected either way.
     */
    public boolean keepsOwnNectar() {
        return !rejectAllNectar;
    }

    @Override
    public void describe(Display display) {
        display.status("Color sensor", allZero() ? Display.Level.WARN : Display.Level.OK,
                allZero() ? "reads all zero: unplugged?" : summary());
        if (fullSpotSensor != null) {
            display.status("Full-spot sensor", fullSpotAllZero() ? Display.Level.WARN : Display.Level.OK, fullSpotAllZero()
                    ? "reads all zero: unplugged?"
                    : String.format(Locale.US, (intakeBackBeam != null ? "logged" : "calls full") + " · brightness %.3f · %s · entrance alone would say %s",
                    fullSpotAlpha, fullSpotLaneFull.full() ? "FULL" : fullSpotLaneFull.present()
                            ? String.format(Locale.US, "piece held %.0f ms", fullSpotLaneFull.heldWhileIntakingMs()) : "nothing",
                    laneFull.full() ? "FULL" : "not full"));
        }
        display.status("Lane", Display.Level.OK,
                (full() ? (intakeBackBeam != null ? "FULL (the intake's back beam)"
                        : fullSpotSensor != null ? "FULL (the full-spot sensor)"
                        : laneBeam == null ? "FULL (a piece held under the sensor)" : "FULL (sensor and lane beam)")
                        : colourFull() ? "room: a piece held at the entrance, lane beam clear"
                        : laneFull.present() ? String.format(Locale.US, "piece under the sensor, %.0f ms",
                                laneFull.heldWhileIntakingMs())
                        : "room")
                        + String.format(Locale.US, " · read %.0f ms ago, every %d ms (%s)", readAgeMs(),
                        watching ? readEveryMs : readIdleEveryMs,
                        watching ? "a piece can move" : "nothing moving"));
        display.status("NECTAR", Display.Level.OK, keepsOwnNectar()
                ? "ours kept, the other alliance's spat out" : "POLLEN only: both NECTAR colours spat out");
        if (reject.rejecting() || reject.holdingOff()) {
            display.status("Reject", Display.Level.WARN, reject.rejecting()
                    ? "spitting out a wrong NECTAR" : "letting the rejected NECTAR roll clear");
        } else if (reject.gaveUp()) {
            display.status("Reject", Display.Level.WARN, "gave up after " + rejectMaxBursts
                    + " bursts: the wrong NECTAR may still be in");
        }
        if (wrongNectarMayBeIn()) {
            display.status("Feed gate", Display.Level.WARN,
                    "SHUT: a wrong NECTAR may be in the lane. Eject (unjam) to clear it");
        }
        display.status("Lane (count, log only)", Double.isNaN(presentAbove) ? Display.Level.WARN : Display.Level.OK,
                lane.lettersFrontToBack() + " front to back, " + lane.count() + " in"
                        + (Double.isNaN(presentAbove) ? "; presentAbove not set: counts shots only" : ""));
    }

    /**
     * Whether the sensor reads all zero: unplugged, or not on the bus its XML gives it. Then the
     * lane is never full, so an Auto's INIT warns ({@code InitWarnings}).
     */
    public boolean silent() {
        return allZero() || (fullSpotSensor != null && fullSpotAllZero());
    }

    private boolean fullSpotAllZero() {
        return fullSpotRed == 0f && fullSpotGreen == 0f && fullSpotBlue == 0f && fullSpotAlpha == 0f;
    }

    private boolean allZero() {
        return red == 0f && green == 0f && blue == 0f && alpha == 0f;
    }

    private String summary() {
        return String.format(Locale.US, "R %.3f G %.3f B %.3f A %.3f, hue %.0f°, sat %.2f",
                red, green, blue, alpha, hueDeg, saturation);
    }

    /**
     * The hue of an RGB colour, 0 to 360°, the standard HSV formula. Pure, so a test can check it.
     * NaN when the three are equal: grey has no hue.
     */
    static double hueDegrees(double r, double g, double b) {
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double span = max - min;
        if (!(span > 0)) return Double.NaN;
        double h;
        if (max == r) {
            h = (g - b) / span;
        } else if (max == g) {
            h = 2.0 + (b - r) / span;
        } else {
            h = 4.0 + (r - g) / span;
        }
        h *= 60.0;
        return h < 0 ? h + 360.0 : h;
    }

    /** HSV saturation, 0 to 1. 0 for black. Pure, so a test can check it. */
    static double saturation(double r, double g, double b) {
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        return max > 0 ? (max - min) / max : 0.0;
    }
}
