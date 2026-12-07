package org.firstinspires.ftc.teamcode.opmodes;

import org.firstinspires.ftc.teamcode.controls.ControlsExport;
import org.firstinspires.ftc.teamcode.controls.Display;
import org.firstinspires.ftc.teamcode.localization.PinpointTrust;
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The TeleOp's Driver Station Match page as data: every line {@link BasicDriveTeleOp#onLoop} can
 * write there, in its order, each with when it shows and its HTML in the states a driver can reach.
 * {@code CheatSheetTest} writes it to {@code TeamCode/cheat-sheets/match-page.json}, beside
 * {@code controls.json} ({@link ControlsExport}), and fails while the committed copy is stale. The
 * Visualizer's driver drill draws its simulated Driver Station from that file, so the drill shows
 * the robot's own lines and never a copy typed in by hand.
 *
 * <p>Every sample is the real helper's output ({@code BasicDriveTeleOp.launchTrimLine} and the
 * rest), so it lives beside them in this package; they stay package-private. The DS draws
 * {@code <big>} nested: three is huge (about 2x), five giant (about 3x, the trims), two medium.
 *
 * <p>Shared values only, as in {@link ControlsExport}: a robot's {@code RobotDifferences} lines
 * are not applied.
 */
public final class MatchPageExport {

    /** The launch trim's samples: −{@value} … +{@value} ticks/s. */
    static final int LAUNCH_TRIM_SPAN_TPS = 150;
    static final int LAUNCH_TRIM_STEP_TPS = 5;
    /** The aim trim's fine samples: −{@value} … +{@value}°, every half degree. */
    static final double AIM_TRIM_SPAN_DEG = 10.0;
    static final double AIM_TRIM_STEP_DEG = 0.5;
    /** Past the fine span, a loud sample every {@value}° out to ±180. */
    static final int AIM_TRIM_LOUD_STEP_DEG = 5;

    private MatchPageExport() {
    }

    /** One Match-page line: an id, when it shows, and its HTML by state (a list of lines for the readout). */
    static final class Row {
        final String id;
        final String shownWhen;
        final Map<String, Object> samples = new LinkedHashMap<>();

        Row(String id, String shownWhen) {
            this.id = id;
            this.shownWhen = shownWhen;
        }

        Row add(String key, Object html) {
            samples.put(key, html);
            return this;
        }
    }

    /** The rows, in {@code onLoop}'s order. */
    static List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        rows.add(practiceReadout());
        List<Double> aimTrims = aimTrims();
        Row aimTrim = new Row("aimTrim", "Always, unless the turret is locked forward: the operator's aim trim in"
                + " degrees, left positive, giant (keys: the trim to 0.1).");
        for (double d : aimTrims) {
            aimTrim.add(String.format(Locale.ROOT, "%.1f", d), BasicDriveTeleOp.aimTrimLine(d));
        }
        rows.add(aimTrim);
        Row launchTrim = new Row("launchTrim", "Always: the operator's launch-speed trim, in ticks/s, giant (keys are the trim).");
        for (int t = -LAUNCH_TRIM_SPAN_TPS; t <= LAUNCH_TRIM_SPAN_TPS; t += LAUNCH_TRIM_STEP_TPS) {
            launchTrim.add(String.valueOf(t), BasicDriveTeleOp.launchTrimLine(t));
        }
        rows.add(launchTrim);
        rows.add(new Row("nectarBoost", "While the operator holds the NECTAR boost (Cross): the boost in the launch"
                + " speed, ticks/s; \"off\" while LauncherSubsystem.nectarBoostTicksPerSecond is 0.")
                .add("held", BasicDriveTeleOp.nectarBoostLine(LauncherSubsystem.nectarBoost()))
                .add("off", BasicDriveTeleOp.nectarBoostLine(0.0)));
        Row range = new Row("range", "Always, medium: the range to our CELL from the turret, inches (the camera's,"
                + " else the pose's; amber -- with neither), then the last counted shot's launcher target (L) and the"
                + " feeder's speed at that shot (F), ticks/s; -- before a shot or without a feeder encoder (keys: the"
                + " range, \"none\" with neither; \"_shot\" after it with a sample shot).");
        range.add("none", BasicDriveTeleOp.rangeLine(Double.NaN, Double.NaN, Double.NaN));
        for (int in = 30; in <= 80; in += 5) {
            range.add(String.valueOf(in), BasicDriveTeleOp.rangeLine(in, Double.NaN, Double.NaN));
            range.add(in + "_shot", BasicDriveTeleOp.rangeLine(in, 1850, 2000));
        }
        rows.add(range);
        Row square = new Row("squareRange", "In the range line's place while the driver holds Square (face the HIVE"
                + " and shoot): CAMERA and the camera's range, green, once two or more of the CELL's tags are in"
                + " view, else amber NO TAGS YET (Square shoots only on the camera's range); then the last shot's"
                + " speeds as the range line (keys: the range, \"none\" for no tags; \"_shot\" after it with a sample shot).");
        square.add("none", BasicDriveTeleOp.squareRangeLine(false, Double.NaN, Double.NaN, Double.NaN));
        square.add("none_shot", BasicDriveTeleOp.squareRangeLine(false, Double.NaN, 1850, 2000));
        for (int in = 30; in <= 80; in += 5) {
            square.add(String.valueOf(in), BasicDriveTeleOp.squareRangeLine(true, in, Double.NaN, Double.NaN));
            square.add(in + "_shot", BasicDriveTeleOp.squareRangeLine(true, in, 1850, 2000));
        }
        rows.add(square);
        Row alert = new Row("alert", "The alert slot: the first of these that holds, at most one (keys in that"
                + " order). The first six say why a fire button did nothing: the firing arc refused it (AIM, LOCKED),"
                + " outside the arc on a robot whose drivers make the call, wrong NECTAR may be in the lane,"
                + " TeleOpConfig.fullLoadGate, TeleOpConfig.holdFireAtDownCell. The last: an aim trim past "
                + num(BasicDriveTeleOp.AIM_TRIM_LOUD_DEG) + "° either way.");
        for (String a : BasicDriveTeleOp.MATCH_ALERTS) alert.add(a, BasicDriveTeleOp.matchAlertLine(a));
        rows.add(alert);
        Row also = new Row("also", "Under the alert slot while more than one alert holds: the others, in order"
                + " (keys: the others, joined by \" | \").");
        for (String a : BasicDriveTeleOp.MATCH_ALERTS) {
            List<String> two = new ArrayList<>();
            two.add(BasicDriveTeleOp.MATCH_ALERTS[0]);
            two.add(a);
            if (!a.equals(BasicDriveTeleOp.MATCH_ALERTS[0])) also.add(a, BasicDriveTeleOp.alsoLine(two));
        }
        rows.add(also);
        Row status = new Row("status", "Always: the turret mode (AIM or LOCKED; \"-\" on a robot locked forward),"
                + " the launcher (IDLE, SPIN, READY) and the lane tracker's count, green while the sensor reads the"
                + " lane full (keys: mode|launcher|count, \"_full\" after the count while full).");
        String[] modes = {"AIM", "LOCKED", "-"};
        String[] launchers = {"IDLE", "SPIN", "READY"};
        for (String mode : modes) {
            String modePiece = mode.equals("-") ? null : BasicDriveTeleOp.turretModePiece(mode.equals("AIM"));
            for (int l = 0; l < launchers.length; l++) {
                String launcher = BasicDriveTeleOp.launcherPiece(l > 0, l == 2);
                for (int n = 0; n <= 4; n++) {
                    for (boolean full : new boolean[]{false, true}) {
                        status.add(mode + "|" + launchers[l] + "|" + n + (full ? "_full" : ""),
                                BasicDriveTeleOp.statusLine(modePiece, launcher, BasicDriveTeleOp.piecesPiece(n, full)));
                    }
                }
            }
        }
        rows.add(status);
        Row footer = new Row("footer", "Always, small: the Pinpoint's state (OK; CHECK while it reads again"
                + " unconfirmed; LOST; NONE when it is not there; the fault count once it has lost the pose since"
                + " INIT), the last loop's time, which only the robot knows, and a robot's own launch speed offset"
                + " (LaunchSpeedTable.robotOffsetTicksPerSecond, its RobotDifferences line; 20245's +35) (keys: the"
                + " Pinpoint state, \"_robot+35\" with the offset).");
        String[] pinKeys = {"OK", "CHECK", "LOST", "NONE", "1 FAULT"};
        String[] pins = {
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 0),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.CONFIRMING, 0),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.FAULTED, 0),
                BasicDriveTeleOp.pinpointPiece(false, PinpointTrust.State.TRUSTED, 0),
                BasicDriveTeleOp.pinpointPiece(true, PinpointTrust.State.TRUSTED, 1)};
        for (int i = 0; i < pins.length; i++) {
            footer.add(pinKeys[i], BasicDriveTeleOp.footerLine(pins[i], Double.NaN, 0.0));
            footer.add(pinKeys[i] + "_robot+35", BasicDriveTeleOp.footerLine(pins[i], Double.NaN, 35.0));
        }
        rows.add(footer);
        rows.add(new Row("keepHolding", "In the footer's place while a reset (gyro, camera, corner, turret zero) is"
                + " held but not yet for " + num(BasicDriveTeleOp.RESET_HOLD_MS / 1000.0) + " s.")
                .add("holding", BasicDriveTeleOp.keepHoldingLine()));
        return rows;
    }

    /** The aim trim's sample grid, from −180 up. */
    static List<Double> aimTrims() {
        List<Double> out = new ArrayList<>();
        for (int d = -180; d < -AIM_TRIM_SPAN_DEG; d += AIM_TRIM_LOUD_STEP_DEG) out.add((double) d);
        int steps = (int) Math.round(2 * AIM_TRIM_SPAN_DEG / AIM_TRIM_STEP_DEG);
        for (int i = 0; i <= steps; i++) out.add(-AIM_TRIM_SPAN_DEG + i * AIM_TRIM_STEP_DEG);
        for (int d = (int) AIM_TRIM_SPAN_DEG + AIM_TRIM_LOUD_STEP_DEG; d <= 180; d += AIM_TRIM_LOUD_STEP_DEG) out.add((double) d);
        return out;
    }

    /**
     * {@link CycleReadout#show}'s lines at the start and after each of two scripted cycles, run
     * through the real readout at 50 Hz: four pieces in, the fire press, a four-ball feed.
     */
    private static Row practiceReadout() {
        Row row = new Row("practiceReadout", "TeleOpConfig.practiceReadout is on (a practice drill), at the top of the"
                + " page; each sample is the readout's lines, in order, as an array.");
        CycleReadout readout = new CycleReadout(text -> { });
        readout.start(0.0);
        row.add("start", shown(readout));
        double[][] cycles = {
                // piece-in times, the press, the feed's open and close
                {2.0, 3.0, 4.0, 5.0, 7.0, 7.5, 8.5},
                {11.5, 12.0, 13.0, 14.5, 16.0, 16.5, 17.5},
        };
        double dt = 0.02;
        double t = 0.0;
        int lane = 0;
        int launched = 0;
        for (int c = 0; c < cycles.length; c++) {
            double[] k = cycles[c];
            double end = k[6] + 2.0;
            while (t < end - 1e-9) {
                double prev = t;
                t += dt;
                boolean pieceIn = false;
                for (int i = 0; i < 4; i++) if (k[i] > prev && k[i] <= t) pieceIn = true;
                if (pieceIn) lane++;
                boolean press = k[4] > prev && k[4] <= t;
                boolean gate = t >= k[5] && t < k[6];
                for (int b = 0; b < 4; b++) {
                    double shot = k[5] + (k[6] - k[5]) * (b + 0.5) / 4;
                    if (shot > prev && shot <= t) {
                        launched++;
                        lane = Math.max(0, lane - 1);
                    }
                }
                readout.update(t, pieceIn, lane >= 4, press, gate, launched);
            }
            row.add("cycle" + (c + 1), shown(readout));
        }
        return row;
    }

    private static List<String> shown(CycleReadout readout) {
        List<String> lines = new ArrayList<>();
        readout.show(new Display(lines::add));
        return lines;
    }

    /** The file, as JSON text with a newline at the end. */
    public static String json() {
        StringBuilder out = new StringBuilder();
        out.append("{\n");
        out.append("  \"about\": ").append(ControlsExport.quote("Generated by CheatSheetTest from TeamCode"
                + " opmodes/BasicDriveTeleOp's Match page (MatchPageExport); do not edit. The Driver Station's"
                + " Match page in the TeleOp: the header, then rows in the order the TeleOp writes them. Each row"
                + " shows only when its shownWhen holds; a sample is the row's HTML in one state (the practice"
                + " readout's is a list of lines). The DS renders the HTML: <big> 1.25x, <small> 0.8x, <tt>"
                + " monospace; repeated spaces collapse.")).append(",\n");
        out.append("  \"screenLines\": ").append(num(Display.SCREEN_LINES)).append(",\n");
        out.append("  \"charsPerLine\": ").append(num(Display.CHARS_PER_LINE)).append(",\n");
        out.append("  \"ttCharsPerLine\": ").append(num(Display.TT_CHARS_PER_LINE)).append(",\n");
        out.append("  \"boldScale\": ").append(num(Display.BOLD_SCALE)).append(",\n");
        out.append("  \"bigScale\": ").append(num(Display.BIG_SCALE)).append(",\n");
        out.append("  \"smallScale\": ").append(num(Display.SMALL_SCALE)).append(",\n");
        out.append("  \"levels\": {");
        Display.Level[] levels = Display.Level.values();
        for (int i = 0; i < levels.length; i++) {
            out.append(ControlsExport.quote(levels[i].name())).append(": ").append(ControlsExport.quote(levels[i].color()))
                    .append(i + 1 < levels.length ? ", " : "");
        }
        out.append("},\n");
        out.append("  \"header\": ").append(ControlsExport.quote(Display.headerLine(Display.Page.MATCH))).append(",\n");
        out.append("  \"rows\": [\n");
        List<Row> rows = rows();
        for (int r = 0; r < rows.size(); r++) {
            Row row = rows.get(r);
            out.append("    {\"id\": ").append(ControlsExport.quote(row.id))
                    .append(", \"shownWhen\": ").append(ControlsExport.quote(row.shownWhen))
                    .append(", \"samples\": {\n");
            int i = 0;
            for (Map.Entry<String, Object> e : row.samples.entrySet()) {
                out.append("      ").append(ControlsExport.quote(e.getKey())).append(": ").append(value(e.getValue()))
                        .append(++i < row.samples.size() ? ",\n" : "\n");
            }
            out.append("    }}").append(r + 1 < rows.size() ? ",\n" : "\n");
        }
        out.append("  ]\n");
        out.append("}\n");
        return out.toString();
    }

    private static String value(Object v) {
        if (v instanceof String) return ControlsExport.quote((String) v);
        StringBuilder b = new StringBuilder("[");
        List<?> lines = (List<?>) v;
        for (int i = 0; i < lines.size(); i++) {
            b.append(ControlsExport.quote((String) lines.get(i))).append(i + 1 < lines.size() ? ", " : "");
        }
        return b.append(']').toString();
    }

    private static String num(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e9 ? String.format(Locale.ROOT, "%.1f", v) : String.valueOf(v);
    }
}
