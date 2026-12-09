package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.autokit.AutoRegistry;
import org.firstinspires.ftc.teamcode.controls.MatchSetup;
import org.firstinspires.ftc.teamcode.opmodes.FlowerPicker;
import org.firstinspires.ftc.teamcode.opmodes.FlowerVolley;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

/**
 * An Auto's {@code PickFlowerLaunch}, the super FLOWER pick (mentor, 9 Dec 2026): from the SCORING FLOWER's pick
 * spot with a load aboard, the pick goes in, stick down, and stays against the FLOWER while the turret, aimed at the
 * CELL at the robot's end, fires the load and the FLOWER's pieces stream in behind it: eight in one feed, the robot
 * never moving off the FLOWER. Then the pick backs out, stick up, as any pick.
 *
 * <p>The pick and the gate are {@link FlowerVolley}'s (fire all eight); the turret is {@link AimedVolley}'s, the
 * same aim as {@code LaunchAllAimed}. The intake obeys the full lane, as the driver's does in the TeleOp: with the
 * load aboard it holds, and once the feed starts emptying the lane it runs (the staying pick never takes in past
 * full; its approach is {@code FlowerPicker.approachKeepingFull}). The wrong-NECTAR gate rule is the feed gate's own
 * ({@code FeedGateSubsystem}), whoever feeds.
 *
 * <p>It does not start, and the card ends at once with the load kept, without a referenced pose or an alliance
 * ({@link AimedVolley#refusal()}), or where {@link FlowerVolley} refuses (no FLOWER in reach on our side, or one
 * whose CELL is too far off square: only the SCORING FLOWER is in). A turret that cannot aim fires nothing: it would
 * point at nobody's choice from a FLOWER.
 */
final class SuperFlowerPick {

    private SuperFlowerPick() {}

    /**
     * The card. {@code feeding} is set while the gate is open, so the Auto's time limits wait for the feed
     * ({@code AutoRegistry.holdTimeLimitsWhile}), as a {@code LaunchAll}'s do.
     *
     * @param matchSeconds seconds since the Auto's PLAY, NaN before it
     * @param countedAll   set as the card ends: the launcher counted all eight ({@code SuperPickAll}); false from
     *                     the card's start, and after a card that did not start
     */
    static Command command(Robot robot, MatchSetup setup, DoubleSupplier matchSeconds, Consumer<String> note,
                           boolean[] feeding, boolean[] countedAll) {
        final AimedVolley aim = new AimedVolley(robot, setup, matchSeconds);
        final FlowerVolley volley = new FlowerVolley(robot, text -> {
            if (note != null) note.accept(text);
        });
        final boolean[] refused = new boolean[1];
        return new CommandBuilder()
                .setStart(() -> {
                    refused[0] = false;
                    feeding[0] = false;
                    countedAll[0] = false;
                    aim.start();
                    String why = aim.refusal();
                    if (why == null && !aim.aim()) why = "the turret cannot aim at the CELL from the FLOWER";
                    if (why == null) why = volley.start(alliance(setup), 0.0);
                    if (why != null) {
                        refused[0] = true;
                        if (note != null) note.accept("PickFlowerLaunch: not starting, " + why + "; the load stays aboard");
                    }
                })
                .setExecute(() -> {
                    if (refused[0]) return;
                    aim.aim();
                    volley.update();
                    // FlowerVolley opens the gate once; the feeder is kept feeding while it stays open (as Basic Drive does).
                    feeding[0] = volley.feeding();
                    if (feeding[0]) robot.feeder.feed();
                })
                .setDone(() -> refused[0] || !volley.active())
                .setEnd(end -> {
                    feeding[0] = false;
                    countedAll[0] = !refused[0] && volley.countedAll();
                    if (volley.active()) volley.cancel();
                    aim.done();
                    if (note != null && !refused[0]) note.accept("PickFlowerLaunch: " + volley.line());
                });
    }

    /**
     * The drive in aims the turret from this far out, inches from the drive's end in a straight line: far enough
     * that the turret is round before the robot is against the FLOWER (it took 1.3 s from the card's start, and
     * the gate waited 0.55 s on it after contact: 20245, 9 Dec 2026, R-Solo-3TIP 00-04-24), near enough that the
     * robot is at the FLOWER's end of the field, so the CELL the aim picks is the one the volley fires at.
     */
    static final double PRE_AIM_WITHIN_IN = 36.0;

    /**
     * The card's approach: the stick down over the last stretch with the intake obeying the full lane
     * ({@link FlowerPicker#approachKeepingFull}), and the turret aimed at the CELL over the last
     * {@link #PRE_AIM_WITHIN_IN}, so the gate need not wait for it at the FLOWER. The card then aims on from where
     * the turret is. An approach whose card does not run takes the turret home again.
     */
    static AutoRegistry.Approach approach(Robot robot, MatchSetup setup, DoubleSupplier matchSeconds,
                                          Consumer<String> note) {
        final AutoRegistry.Approach stick = FlowerPicker.approachKeepingFull(robot, note);
        final AimedVolley aim = new AimedVolley(robot, setup, matchSeconds);
        return new AutoRegistry.Approach() {
            private boolean aiming;

            @Override public void started(Pose end) {
                stick.started(end);
                aiming = false;
            }

            @Override public void approaching(Pose pose, double remainingIn) {
                stick.approaching(pose, remainingIn);
                if (remainingIn > PRE_AIM_WITHIN_IN) return;
                if (!aiming) {
                    aiming = true;
                    aim.start();
                    if (note != null) note.accept("PickFlowerLaunch: turret aiming on the drive in");
                }
                aim.aim();
            }

            @Override public void cancel() {
                stick.cancel();
                if (!aiming) return;
                aiming = false;
                aim.done();
            }
        };
    }

    private static Alliance alliance(MatchSetup setup) {
        Alliance alliance = setup == null ? null : setup.alliance();
        return alliance == null ? Alliance.UNKNOWN : alliance;
    }
}
