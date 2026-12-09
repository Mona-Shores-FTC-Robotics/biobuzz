package org.firstinspires.ftc.teamcode.logging;

import org.firstinspires.ftc.teamcode.SimRobotDifferences;
import org.firstinspires.ftc.teamcode.hardware.RobotIdentity;
import org.firstinspires.ftc.teamcode.opmodes.FlowerPicker;
import org.firstinspires.ftc.teamcode.opmodes.auto.LaunchCards;
import org.firstinspires.ftc.teamcode.subsystems.BeamBreakSubsystem;

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One request from the Visualizer's "Save & Simulate": an Auto on one robot design, over several seeds, through
 * {@link AutoStudyTest#run} exactly as a study runs it, alone and then beside each partner stand-in the request
 * lists, each at its timing. The "Simulate Auto" workflow writes {@code request.json} into a folder and runs this;
 * it reads back {@code result.json} and the seeds' {@code .wpilog}s from the same folder.
 *
 * <pre>
 * BIOBUZZ_SIM_RUN=/path/to/folder ./gradlew :TeamCode:testDebugUnitTest --tests '*SimRunTest*' --rerun
 * </pre>
 * {@code request.json}:
 * <pre>
 * {"spec": "RSoloAuto@50", "design": "real robot", "seeds": [1, 2, …, 10], "alliance": "RED",
 *  "partnerSeeds": [1, 2, 3, 4, 5],
 *  "partners": [
 *    {"name": "last shot at 8 s", "partner": "PartnerRLaunchParkAuto", "lastShotS": 8},
 *    {"name": "misses, said 8 s", "partner": "PartnerRLaunchParkAuto", "lastShotS": 8, "fails": "misses"},
 *    {"name": "dead on its start, said 8 s", "partner": "PartnerRBrokenDownAuto", "lastShotS": 8},
 *    {"name": "a study", "partner": "PartnerLLaunchParkAuto",
 *     "timing": {"startDelayS": 1.5, "speed": 40, "launchS": 0.8, "pickS": 4}}
 *  ],
 *  "metadata": {"SourceCommit": "…"}}
 * </pre>
 * Only {@code spec} is required: our Auto and its drive profile ({@code @50}: top speed in in/s; see
 * {@link AutoStudyTest#profile}). Each {@code partners} entry is one more run of the whole seed list with that
 * stand-in (a generated class in {@code opmodes/auto/generated}, its {@code .pp} in {@code TeamCode/autos/partners/})
 * beside us. The simulator acts as our driver: {@code lastShotS} is the partner's answer to "when does your last
 * preload leave?", which times the stand-in's launch and sets our Auto's partner wait as the driver would in INIT
 * ({@link AutoStudyTest.PartnerTiming#derive}). A partner fails in one of two ways, and nothing in between:
 * {@code "fails": "misses"} (every shot wide, no TIP; it carries on and parks) or dead on its start (a still
 * stand-in, {@code PartnerRBrokenDownAuto} or {@code PartnerLBrokenDownAuto}, with {@code lastShotS} still setting our wait).
 * {@code "pushable": true} lets our robot push a partner that is not driving ({@link AutoSim#pushable}: a partner with no
 * Auto that we move off the wall and into the LOADING ZONE); without it, touching one is a collision.
 * {@code "humanAimRolls"} has the human player roll each NECTAR a TIP earns at a robot
 * ({@link AutoSim#humanAimRolls}: {@code "spot | from | speed | facing"} per NECTAR, {@code ;} between; {@code light} in place of
 * {@code facing} rolls it as soon as our robot's light calls, wherever the robot is) instead of
 * dropping it mid-zone, and {@code "launchOneFeedS"} sets a LaunchOne's feed in the simulator (a one-ball launch that
 * ends at its counted shot needs about 1.2; the robot's 0.5 s is not measured). Placeholders both, for the NECTAR study.
 * {@code "guard": false} runs the Auto without the endgame guard ({@link AutoSim#endgameGuard}), as a draft's test OpMode does.
 * {@code "calibration": "fruitport"} is the Fruitport Qualifier's calibration ({@link FruitportCalibration}) in
 * place of Belding's. With either calibration, {@code "ourInRate"} and {@code "partnerInRate"} (0 to 1) set the share of
 * each robot's launched pieces that stay in, from any range, in place of Belding's rows
 * ({@link BeldingCalibration#ourInRate}): 0.92 is our robots' from the AUTO launch spots (mentor, 19 Nov 2026), and
 * {@code "tipDwellS"} (seconds or [least, most]) the dwell before every TIP, for a slow-swing case. A fail, ours
 * ({@code "oursFails"}) or a partner's ({@code "fails"}), may also be {@code "misses volley N"}: only its Nth volley
 * goes wide, counted from 1 ({@code "misses preloads"} is volley 1). {@code "scenario": "best"} is the best case in one
 * switch ({@link BeldingCalibration#bestCase}, mentor, 19 Nov 2026): the calibration's HIVEs and TIP dwell, every FLOWER
 * pick and GARDEN gather four POLLEN on every robot, every shot in, every volley ending at its fourth shot; then each
 * failure is an entry of its own. {@code "throatBeam": true} runs our robot with the throat beam fitted
 * ({@code BeamBreakSubsystem.throatFitted}): each volley ends at its last ball, 0.9 s after it when fewer than four
 * went, with {@code LaunchCards.throatBackstopS} its backstop, and the Belding counter's missed 4th shots gone.
 * {@code timing} is the raw override for studies ({@link AutoStudyTest.PartnerTiming}: a start delay, a drive
 * speed, seconds per launch volley, seconds at a FLOWER; each optional, and each wins over what {@code lastShotS}
 * derives). An entry may name its own {@code seeds}; otherwise it runs
 * the request's {@code partnerSeeds}, else its {@code seeds}. {@code design} is our robot; an entry's {@code design}
 * is the partner's (ours by default). The older {@code spec} with a comma ({@code "Ours,PartnerAuto@50"}) and
 * {@code partnerDesign}/{@code partnerSpeed} still run as before, as the first entry.
 *
 * <p>{@code result.json} is the first entry's result as it always was ({@code runs}, one per seed), plus
 * {@code entries}: one row per run of every entry ({@link #row}: points, our launches, the TIPs and when, the
 * partner's last shot and our first CellUp, how our first wait ended and when, the first robot collision, whether
 * we parked), with each partner entry's folder.
 * Each partner entry's full result and logs are in that folder, {@code <partner .pp name>/<timing name>/}
 * ({@code partner-l-launch-park/fires-at-5-s/result.json}). The {@code metadata} entries go on every log's
 * Metadata tab, with the run's spec, designs, partner, timing and seed.
 */
public class SimRunTest {

    /** FlowerPicker.push.autoEndWallRightIn as the code has it, kept so an entry's "pickEndWallRightIn" lasts only its own runs. */
    private static Double pickEndWallRightBase;


    static final String DEFAULT_DESIGN = RobotDesign.REAL;

    /** A request's picks with an entry's on top, key by key; null when neither has any. */
    @SuppressWarnings("unchecked")
    static Map<String, Object> merged(Object requestPicks, Map<String, Object> entryPicks) {
        if (!(requestPicks instanceof Map)) return entryPicks;
        if (entryPicks == null) return (Map<String, Object>) requestPicks;
        Map<String, Object> out = new java.util.LinkedHashMap<>((Map<String, Object>) requestPicks);
        out.putAll(entryPicks);
        return out;
    }

    @Test
    public void run() throws Exception {
        String folder = System.getenv("BIOBUZZ_SIM_RUN");
        if (folder == null) return;
        File dir = new File(folder);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("designs", new ArrayList<>(AutoStudyTest.designs().keySet()));
        // "calibration": "belding" in the request: the Belding Qualifier's shots, dwell and HIVEs (BeldingCalibration);
        // "fruitport": the Fruitport Qualifier's in their place, Belding's where Fruitport has none (FruitportCalibration).
        boolean beldingBefore = BeldingCalibration.on;
        boolean fruitportBefore = FruitportCalibration.on;
        boolean throatBefore = BeamBreakSubsystem.throatFitted;
        boolean approachBefore = LaunchCards.launchOnApproach;
        double tipPointBefore = HiveCalibration.tipPointInBand;
        try {
            Map<String, Object> request = request(dir);
            // "robot": "19429" or "20245": that robot's RobotDifferences lines, applied before anything else, so the run
            // uses its own values (its GARDEN gather's dwell and hand-over, its feed times) and not only the shared ones.
            // Both robots in a pair run with them. Without it, the shared values, as before.
            Object robot = request.get("robot");
            if (robot != null) {
                RobotIdentity identity = RobotIdentity.fromConfigName("robot_" + robot);
                SimRobotDifferences.apply(identity);
                out.put("robot", robot);
            }
            Object calibration = request.get("calibration");
            if ("belding".equals(calibration)) {
                BeldingCalibration.on = true;
            } else if ("fruitport".equals(calibration)) {
                FruitportCalibration.use();
            } else if (calibration != null) {
                throw new IllegalArgumentException("calibration is \"belding\", \"fruitport\" or absent: " + calibration);
            }
            // "scenario": "best": the calibration's HIVEs, with every load four POLLEN, every shot in and every volley
            // ending at its fourth shot (BeldingCalibration.bestCase).
            Object scenario = request.get("scenario");
            if (scenario != null && !"best".equals(scenario)) throw new IllegalArgumentException("scenario is \"best\" or absent: " + scenario);
            BeldingCalibration.bestCase = "best".equals(scenario);
            if (BeldingCalibration.bestCase) {
                BeldingCalibration.on = true;
                out.put("scenario", "best");
            }
            BeldingCalibration.dwellOverride = dwell(request.get("tipDwellS"));
            // "humanAimRolls": the human player rolls each owed NECTAR at a robot instead of dropping it mid-zone,
            // "spot | from | speed | facing" per NECTAR with ";" between (AutoSim.humanAimRolls; placeholders all).
            // "launchOneFeedS": a LaunchOne's feed in the simulator, for a one-ball launch that ends at its shot.
            if (request.get("humanAimRolls") instanceof String) {
                AutoStudyTest.requestHumanAimRolls = (String) request.get("humanAimRolls");
                out.put("humanAimRolls", AutoStudyTest.requestHumanAimRolls);
            }
            // "guard": false runs the Auto without the endgame guard, as a draft's test OpMode does.
            if (Boolean.FALSE.equals(request.get("guard"))) {
                AutoSim.endgameGuard = false;
                out.put("guard", false);
            }
            if (request.get("launchOneFeedS") instanceof Number) {
                AutoSim.launchOneFeedOverrideS = ((Number) request.get("launchOneFeedS")).doubleValue();
                out.put("launchOneFeedS", AutoSim.launchOneFeedOverrideS);
            }
            // "throatBeam": true: our robot with the throat beam fitted (BeamBreakSubsystem.throatFitted), its
            // volleys ending at their last ball rather than the feed timer.
            if (Boolean.TRUE.equals(request.get("throatBeam"))) {
                BeamBreakSubsystem.throatFitted = true;
                out.put("throatBeam", true);
            }
            // "launchOnApproach": false: master's LaunchCards.launchOnApproach off, every gate opening only once the
            // robot has settled after the path (an A/B of the approach, PR #723).
            if (Boolean.FALSE.equals(request.get("launchOnApproach"))) {
                LaunchCards.launchOnApproach = false;
                out.put("launchOnApproach", false);
            }
            if (BeldingCalibration.on) {
                BeldingCalibration.apply();
                out.put("calibration", FruitportCalibration.on ? "fruitport" : "belding");
                // "ourInRate" / "partnerInRate": a robot's share of launched pieces that stay in, in place of Belding's.
                BeldingCalibration.ourInRate = inRate(request.get("ourInRate"));
                BeldingCalibration.partnerInRate = inRate(request.get("partnerInRate"));
                // "feedJamChance": the chance a LaunchAll's feed stalls, its pieces kept (0 until calibrated).
                if (request.get("feedJamChance") instanceof Number) {
                    BeldingCalibration.feedJamChance = ((Number) request.get("feedJamChance")).doubleValue();
                    out.put("feedJamChance", BeldingCalibration.feedJamChance);
                }
                if (BeldingCalibration.bestCase) {
                    if (Double.isNaN(BeldingCalibration.ourInRate)) BeldingCalibration.ourInRate = 1;
                    if (Double.isNaN(BeldingCalibration.partnerInRate)) BeldingCalibration.partnerInRate = 1;
                }
            }
            runAll(request, dir, out);
        } catch (Throwable t) {
            out.put("error", describe(t));
            throw t;
        } finally {
            BeldingCalibration.restore();
            BeldingCalibration.ourInRate = Double.NaN;
            BeldingCalibration.dwellOverride = null;
            AutoStudyTest.requestHumanAimRolls = null;
            AutoSim.launchOneFeedOverrideS = Double.NaN;
            AutoSim.endgameGuard = true;
            BeldingCalibration.partnerInRate = Double.NaN;
            BeldingCalibration.feedJamChance = 0;
            if (!fruitportBefore) FruitportCalibration.restore();
            BeldingCalibration.on = beldingBefore;
            BeamBreakSubsystem.throatFitted = throatBefore;
            LaunchCards.launchOnApproach = approachBefore;
            BeldingCalibration.bestCase = false;
            HiveCalibration.tipPointInBand = tipPointBefore;
            write(dir, out);
        }
    }

    /** A request's TIP dwell: seconds or [least, most], null when absent. */
    static double[] dwell(Object value) {
        if (value == null) return null;
        if (value instanceof Number) {
            double s = ((Number) value).doubleValue();
            return new double[] {s, s};
        }
        java.util.List<?> pair = (java.util.List<?>) value;
        double[] r = {((Number) pair.get(0)).doubleValue(), ((Number) pair.get(1)).doubleValue()};
        if (!(r[0] > 0 && r[1] >= r[0])) throw new IllegalArgumentException("tipDwellS is seconds or [least, most]: " + value);
        return r;
    }

    /** A request's in-rate: a number from 0 to 1, or NaN when absent. */
    static double inRate(Object value) {
        if (value == null) return Double.NaN;
        double rate = ((Number) value).doubleValue();
        if (!(rate >= 0 && rate <= 1)) throw new IllegalArgumentException("an in-rate is from 0 to 1, not " + value);
        return rate;
    }

    private static void write(File dir, Map<String, Object> result) throws Exception {
        dir.mkdirs();
        Files.write(new File(dir, "result.json").toPath(), MiniJson.write(result).getBytes(StandardCharsets.UTF_8));
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> request(File dir) throws Exception {
        String text = new String(Files.readAllBytes(new File(dir, "request.json").toPath()), StandardCharsets.UTF_8);
        return (Map<String, Object>) MiniJson.parse(text);
    }

    /** One run of the seed list: our Auto alone, or beside a partner stand-in at a timing. */
    static final class Entry {
        /** The row's name: "alone", else the request's {@code name}, else the timing's own words. */
        final String name;
        /** The spec as {@link AutoStudyTest#run} reads it: ours, or {@code Ours,Partner@speed}. */
        final String spec;
        /** The partner's generated class ({@code PartnerLLaunchParkAuto}), or null alone. */
        final String partner;
        final RobotDesign partnerDesign;
        final String partnerDesignName;
        final double partnerSpeed;
        final AutoStudyTest.PartnerTiming timing;
        final Map<String, Object> timingJson;
        final List<Object> seeds;
        /** Where its result and logs go, under the request's folder: "" for the first entry. */
        final String folder;
        /** {@code "oursFails": "misses preloads"}: our own first volley goes wide ({@link AutoSim#missesPreloads}); null: it works. */
        String oursFails;
        /** {@code "picks"}, {@code "partnerPicks"}: the INIT picks for this entry's runs, ours and the partner's; null: the request's, else as drawn. */
        Map<String, Object> picks;
        /** This entry's own human rolls ({@code "humanAimRolls"}); null: the request's. */
        String humanAimRolls;
        /** {@code "pickEndWallRightIn"}: FlowerPicker.push.autoEndWallRightIn for this entry's runs (negative left); null: the code's. */
        Double pickEndWallRightIn;
        Map<String, Object> partnerPicks;
        /** {@code "ourLaunchS"}: a what-if, seconds between our own shots; null: the design's. */
        Object ourLaunchS;

        Entry(String name, String spec, String partner, RobotDesign partnerDesign, String partnerDesignName, double partnerSpeed,
              AutoStudyTest.PartnerTiming timing, Map<String, Object> timingJson, List<Object> seeds, String folder) {
            this.name = name;
            this.spec = spec;
            this.partner = partner;
            this.partnerDesign = partnerDesign;
            this.partnerDesignName = partnerDesignName;
            this.partnerSpeed = partnerSpeed;
            this.timing = timing;
            this.timingJson = timingJson;
            this.seeds = seeds;
            this.folder = folder;
        }
    }

    @SuppressWarnings("unchecked")
    static List<Entry> entries(Map<String, Object> request) throws Exception {
        String spec = (String) request.get("spec");
        if (spec == null || spec.isEmpty()) throw new IllegalArgumentException("request.json has no spec");
        String partnerName = (String) request.get("partnerDesign");
        RobotDesign partner = partnerName == null ? null : design(partnerName);
        double partnerSpeed = request.get("partnerSpeed") == null ? Double.NaN : ((Number) request.get("partnerSpeed")).doubleValue();
        List<Object> seeds = request.get("seeds") == null ? defaultSeeds() : (List<Object>) request.get("seeds");
        List<Object> partnerSeeds = request.get("partnerSeeds") == null ? seeds : (List<Object>) request.get("partnerSeeds");
        List<Entry> out = new ArrayList<>();
        // The first entry: the spec as given (alone, or with the older comma partner).
        String[] at = spec.split("@");
        String ours = at[0].split("\\|")[0];
        boolean alone = !ours.contains(",");
        out.add(new Entry(alone ? "alone" : ours.substring(ours.indexOf(',') + 1), spec, null, partner, partnerName, partnerSpeed,
                null, null, seeds, ""));
        Object list = request.get("partners");
        if (list == null) return out;
        if (!(list instanceof List)) throw new IllegalArgumentException("\"partners\" must be a list of entries");
        String profile = at.length > 1 ? "@" + at[1] : "";
        String base = ours.split(",")[0];
        for (Object o : (List<Object>) list) {
            if (!(o instanceof Map)) throw new IllegalArgumentException("a partners entry is not an object: " + o);
            Map<String, Object> e = (Map<String, Object>) o;
            String cls = (String) e.get("partner");
            if (cls == null || cls.isEmpty()) throw new IllegalArgumentException("a partners entry has no \"partner\" class");
            Class<?> type;
            try {
                type = Class.forName(AutoStudyTest.PKG + cls);
            } catch (ClassNotFoundException x) {
                throw new IllegalArgumentException("no partner stand-in named \"" + cls + "\" in opmodes/auto/generated", x);
            }
            Map<String, Object> timingJson = e.get("timing") instanceof Map ? (Map<String, Object>) e.get("timing") : null;
            AutoStudyTest.PartnerTiming timing = AutoStudyTest.PartnerTiming.of(timingJson, e);
            String name = e.get("name") instanceof String && !((String) e.get("name")).isEmpty() ? (String) e.get("name") : timing.slug();
            String designName = e.get("design") instanceof String ? (String) e.get("design") : partnerName;
            List<Object> own = e.get("seeds") instanceof List ? (List<Object>) e.get("seeds") : partnerSeeds;
            String folder = source(type) + "/" + slug(name);
            for (Entry seen : out) {
                if (seen.folder.equals(folder)) {
                    throw new IllegalArgumentException("two partners entries share the folder \"" + folder + "\": give one a different name");
                }
            }
            // "ourSpeed": our own drive profile for this entry (a pair with our robot the slow one).
            String ourProfile = e.get("ourSpeed") instanceof Number ? "@" + ((Number) e.get("ourSpeed")).doubleValue()
                    : e.get("ourSpeed") instanceof String ? "@" + e.get("ourSpeed") : profile;
            Entry made = new Entry(name, base + "," + cls + ourProfile, cls, designName == null ? null : design(designName), designName,
                    partnerSpeed, timing, timingJson, own, folder);
            Object oursFails = e.get("oursFails");
            if (oursFails != null && AutoStudyTest.missedVolley(oursFails) < 1) {
                throw new IllegalArgumentException("\"oursFails\" is \"misses preloads\", \"misses volley N\" or absent: " + oursFails);
            }
            made.oursFails = (String) oursFails;
            if (e.get("picks") instanceof Map) made.picks = (Map<String, Object>) e.get("picks");
            // An entry's own "humanAimRolls" replaces the request's for it: "none" is the mid-zone drop (no roll).
            if (e.get("humanAimRolls") instanceof String) made.humanAimRolls = (String) e.get("humanAimRolls");
            // An entry's "pickEndWallRightIn": an Auto's pick at an end-wall FLOWER that far to the robot's right of its centre.
            if (e.get("pickEndWallRightIn") instanceof Number) made.pickEndWallRightIn = ((Number) e.get("pickEndWallRightIn")).doubleValue();
            made.ourLaunchS = e.get("ourLaunchS");
            if (e.get("partnerPicks") instanceof Map) made.partnerPicks = (Map<String, Object>) e.get("partnerPicks");
            out.add(made);
        }
        return out;
    }

    /** The partner's {@code .pp} name without the extension ({@code partner-l-launch-park}), else its class name. */
    static String source(Class<?> type) {
        try {
            String s = (String) type.getField("SOURCE").get(null);
            return s.endsWith(".pp") ? s.substring(0, s.length() - 3) : s;
        } catch (ReflectiveOperationException e) {
            return type.getSimpleName();
        }
    }

    /** A folder name from a timing's name: lower case letters and digits, runs of anything else as one dash. */
    static String slug(String name) {
        String s = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return s.isEmpty() ? "default" : s;
    }

    @SuppressWarnings("unchecked")
    private static void runAll(Map<String, Object> request, File dir, Map<String, Object> out) throws Exception {
        String designName = request.get("design") == null ? DEFAULT_DESIGN : (String) request.get("design");
        RobotDesign design = design(designName);
        Alliance alliance = "BLUE".equals(request.get("alliance")) ? Alliance.BLUE : Alliance.RED;
        List<Entry> entries = entries(request);
        List<Object> table = new ArrayList<>();
        Map<String, String> given = new LinkedHashMap<>();
        if (request.get("metadata") instanceof Map) {
            for (Map.Entry<String, Object> e : ((Map<String, Object>) request.get("metadata")).entrySet()) {
                if (e.getValue() != null) given.put(e.getKey(), String.valueOf(e.getValue()));
            }
        }
        for (Entry entry : entries) {
            boolean first = entry.folder.isEmpty();
            File folder = first ? dir : new File(dir, entry.folder);
            Map<String, Object> result = first ? out : new LinkedHashMap<>();
            if (!first) result.put("designs", out.get("designs"));
            result.put("spec", entry.spec);
            result.put("design", designName);
            result.put("partnerDesign", entry.partnerDesignName);
            result.put("alliance", alliance.name());
            Map<String, Object> summary = summary(entry);
            result.put("entry", summary);
            List<Object> runs = new ArrayList<>();
            result.put("runs", runs);
            List<Object> rows = new ArrayList<>();
            summary.put("rows", rows);
            if (first) out.put("entries", table);
            table.add(summary);
            // What this run simulated, on each log's Metadata tab, so a log can be matched to the Auto (and the
            // commit) a real match ran: the request's own entries, then the run's settings.
            Map<String, String> metadata = new LinkedHashMap<>(given);
            metadata.put("SimSpec", entry.spec);
            metadata.put("SimDesign", designName);
            metadata.put("SimPartnerDesign", entry.partnerDesignName == null ? "same as ours" : entry.partnerDesignName);
            metadata.put("SimPartner", entry.partner == null ? "none" : entry.partner);
            metadata.put("SimPartnerTiming", entry.timing == null ? "none" : entry.name + " (" + entry.timing.slug() + ")");
            double points = 0;
            boolean done = false;
            try {
                for (Object s : entry.seeds) {
                    double value = ((Number) s).doubleValue();
                    if (value != Math.rint(value)) throw new IllegalArgumentException("seed " + value + " is not a whole number");
                    long seed = (long) value;
                    String log = "seed-" + seed + ".wpilog";
                    metadata.put("SimSeed", String.valueOf(seed));
                    AutoStudyTest.loop = request.get("loop") instanceof String ? (String) request.get("loop") : null;
                    String requestRolls = request.get("humanAimRolls") instanceof String ? (String) request.get("humanAimRolls") : null;
                    String rolls = entry.humanAimRolls != null ? entry.humanAimRolls : requestRolls;
                    AutoStudyTest.requestHumanAimRolls = rolls == null || "none".equals(rolls) ? null : rolls;
                    if (pickEndWallRightBase == null) pickEndWallRightBase = FlowerPicker.push.autoEndWallRightIn;
                    FlowerPicker.push.autoEndWallRightIn = entry.pickEndWallRightIn != null ? entry.pickEndWallRightIn : pickEndWallRightBase;
                    // The request's picks, then the entry's on top (an entry's Pickup, the request's NECTAR ON).
                    AutoStudyTest.picks = merged(request.get("picks"), entry.picks);
                    AutoStudyTest.partnerPicks = merged(request.get("partnerPicks"), entry.partnerPicks);
                    Object launchS = entry.ourLaunchS != null ? entry.ourLaunchS : request.get("ourLaunchS");
                    AutoStudyTest.oursLaunchS = launchS instanceof Number ? ((Number) launchS).doubleValue() : Double.NaN;
                    AutoStudyTest.oursFails = entry.oursFails != null ? entry.oursFails
                            : first && request.get("oursFails") instanceof String ? (String) request.get("oursFails") : null;
                    AutoSim.Result r = AutoStudyTest.run(entry.spec, design, entry.partnerDesign, entry.partnerSpeed, entry.timing,
                            seed, alliance, metadata, new File(folder, log));
                    System.out.println("SIMRUN " + entry.name + " seed " + seed + ": " + r);
                    runs.add(describe(r, seed, log));
                    rows.add(row(r, seed, log));
                    points += r.autoPoints();
                }
                done = true;
            } finally {
                AutoStudyTest.loop = null;
                AutoStudyTest.picks = null;
                AutoStudyTest.partnerPicks = null;
                AutoStudyTest.oursFails = null;
                AutoStudyTest.oursLaunchS = Double.NaN;
                // Our partner wait, only for an Auto that has one: the last shot sets nothing on any other.
                boolean hasWait = false;
                for (Object row : rows) hasWait |= Boolean.TRUE.equals(((Map<?, ?>) row).get("hasPartnerWait"));
                if (!hasWait) summary.put("partnerWaitUntilS", null);
                if (entry.timing != null) {
                    summary.put("partnerDelayS", time(entry.timing.derivedStartDelayS));
                    summary.put("partnerLaunchS", time(entry.timing.derivedLaunchS));
                }
                summary.put("runs", (double) runs.size());
                summary.put("meanPoints", runs.isEmpty() ? null : points / runs.size());
                if (!done) {
                    // The run stopped early: the publish step must not take what is there for a finished run.
                    summary.put("error", "stopped after " + runs.size() + " of " + entry.seeds.size() + " seeds");
                    result.put("error", summary.get("error"));
                }
                if (!first) write(folder, result);
            }
        }
    }

    private static Map<String, Object> summary(Entry entry) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", entry.name);
        m.put("folder", entry.folder);
        m.put("spec", entry.spec);
        m.put("partner", entry.partner);
        m.put("partnerSource", entry.partner == null ? null : entry.folder.substring(0, entry.folder.indexOf('/')) + ".pp");
        m.put("timing", entry.timingJson);
        m.put("timingSlug", entry.timing == null ? null : entry.timing.slug());
        boolean said = entry.timing != null && !Double.isNaN(entry.timing.lastShotS);
        m.put("lastShotS", said ? entry.timing.lastShotS : null);
        m.put("partnerWaitUntilS", said ? org.firstinspires.ftc.teamcode.opmodes.auto.AutoRegistration.partnerWaitUntilS(entry.timing.lastShotS) : null);
        m.put("fails", entry.timing == null ? null : entry.timing.fails);
        m.put("pushable", entry.timing != null && entry.timing.pushable);
        m.put("oursFails", entry.oursFails);
        m.put("picks", entry.picks);
        m.put("partnerPicks", entry.partnerPicks);
        return m;
    }

    private static List<Object> defaultSeeds() {
        List<Object> seeds = new ArrayList<>();
        for (int s = 1; s <= 10; s++) seeds.add((double) s);
        return seeds;
    }

    private static RobotDesign design(String name) {
        RobotDesign d = AutoStudyTest.designs().get(name);
        if (d == null) throw new IllegalArgumentException("no robot design named \"" + name + "\"");
        return d;
    }

    /**
     * One line of the results table for a run: AUTO points, our launches (and the partner's, and how many of either
     * went at a down CELL), the TIPs and when, when the partner's last shot left and when our CellUp first fired (the
     * lag between them, seed by seed), how our Auto's first wait ended ({@link #waits}), the first robot collision and
     * when, and whether we (and the partner) parked.
     */
    /**
     * The SWARM RP's threshold, the alliance's LEAVE + PARK points over the match (BIOBUZZ manual TU10, Table 10-3:
     * 16 at a qualifier and at a Regional Championship, which Team Update 10 of 19 Nov 2026 confirms for the
     * Michigan State Championship).
     */
    static final int SWARM_THRESHOLD_POINTS = 16;
    /** An end-of-match PARK (Table 10-2), each robot's. */
    static final int END_PARK_POINTS = 5;

    /**
     * What the alliance's AUTO LEAVE and PARK points ({@code autoLeavePark}) leave the SWARM RP needing from the
     * end of the match: "safe with one end PARK missed", "needs both end PARKs", or "out of reach" (not even
     * both end PARKs make it). Our AUTO PARK decides it whenever it moves a run from the second to the first,
     * or from the third to the second.
     */
    static String swarm(int autoLeavePark) {
        if (autoLeavePark + END_PARK_POINTS >= SWARM_THRESHOLD_POINTS) return "safe with one end PARK missed";
        if (autoLeavePark + 2 * END_PARK_POINTS >= SWARM_THRESHOLD_POINTS) return "needs both end PARKs";
        return "out of reach";
    }

    static Map<String, Object> row(AutoSim.Result r, long seed, String log) {
        Map<String, Object> m = new LinkedHashMap<>();
        AutoSim.RobotResult ours = r.robots.get(0);
        // The partner is our alliance's other robot; with "Ours|Opponent" robot 2 is an opponent, not a partner.
        AutoSim.RobotResult partner = r.robots.size() > 1 && r.robots.get(1).alliance == ours.alliance ? r.robots.get(1) : null;
        m.put("seed", (double) seed);
        m.put("log", log);
        m.put("points", (double) r.autoPoints());
        m.put("launched", (double) ours.launched);
        m.put("partnerLaunched", partner == null ? null : (double) partner.launched);
        m.put("launchedAtDownCell", (double) ours.launchedAtDownCell);
        m.put("partnerLaunchedAtDownCell", partner == null ? null : (double) partner.launchedAtDownCell);
        m.put("partnerLastShotAt", partner == null ? null : time(partner.lastShotAt));
        List<Object> tips = new ArrayList<>();
        for (double t : r.tipsAt) tips.add(t);
        m.put("tipsAt", tips);
        m.put("autoTips", (double) r.autoTips());
        List<Object> waits = waits(ours.timeline);
        m.put("wait", waits.isEmpty() ? null : waits.get(0));
        m.put("firstCellUpAt", firstCellUp(waits));
        m.put("hasPartnerWait", ours.hasPartnerWait);
        m.put("waits", waits);
        m.put("robotsCollidedAt", time(r.robotsCollidedAt));
        m.put("parked", ours.park);
        m.put("partnerParked", partner == null ? null : partner.park);
        m.put("partnerLeave", partner == null ? null : partner.leave);
        // The SWARM RP from what AUTO left it: the alliance's LEAVE and AUTO PARK points, and what the end of the
        // match still needs (swarm()), so a report shows what a lost park costs beyond its 5 points.
        int autoLeavePark = 0;
        for (AutoSim.RobotResult robot : r.robots) {
            if (robot.alliance == ours.alliance) autoLeavePark += (robot.leave ? 3 : 0) + (robot.park ? 5 : 0);
        }
        m.put("autoLeaveParkPoints", (double) autoLeavePark);
        m.put("swarm", swarm(autoLeavePark));
        // A pushable partner ("pushable": true): how far we moved it, and the seconds we spent pushing.
        m.put("partnerPushedIn", partner == null || Double.isNaN(partner.pushStartedAt) ? null : partner.pushedIn);
        m.put("pushingS", ours.pushingS > 0 ? ours.pushingS : null);
        m.put("finishedAt", ours.finished ? ours.finishedAt : null);
        m.put("partnerFinishedAt", partner == null || !partner.finished ? null : partner.finishedAt);
        m.put("g409", (double) r.g409);
        // For a paired Auto: TIPs complete by 30 s (the count above also takes one that completes in the transition),
        // each robot into the HIVE frame, and each robot against the request's loop.
        int by30 = 0;
        for (double t : r.tipsAt) if (t < org.firstinspires.ftc.teamcode.autokit.AutoKit.AUTO_LENGTH_S) by30++;
        m.put("tipsBy30", (double) by30);
        m.put("hitHiveAt", time(ours.hitHiveAt));
        m.put("partnerHitHiveAt", partner == null ? null : time(partner.hitHiveAt));
        m.put("crossedAt", time(ours.crossedAt));
        m.put("partnerCrossedAt", partner == null ? null : time(partner.crossedAt));
        m.put("againstLoopAt", time(ours.againstLoopAt));
        m.put("againstLoopLane", ours.againstLoopLane);
        m.put("partnerAgainstLoopAt", partner == null ? null : time(partner.againstLoopAt));
        m.put("partnerAgainstLoopLane", partner == null ? null : partner.againstLoopLane);
        return m;
    }

    private static final Pattern WAIT_STARTS = Pattern.compile("^\\s*(\\d+\\.\\d+) wait (.+?)(?: \\(holds \\d+\\))?$");
    private static final Pattern WAIT_ENDS = Pattern.compile("^\\s*(\\d+\\.\\d+) (.+?): (.+?) after (\\d+\\.\\d+) s(?: \\(holds \\d+\\))?$");
    private static final Pattern TIME_ROW = Pattern.compile("^\\d+ ms passed$|^\\d+\\.\\d s on the match clock$");

    /** When our first wait ended on CellUp (AutoKit's trace: the row "CellUp"), AUTO seconds; null if none did. */
    static Object firstCellUp(List<Object> waits) {
        for (Object o : waits) {
            @SuppressWarnings("unchecked")
            Map<String, Object> w = (Map<String, Object>) o;
            if ("CellUp".equals(w.get("outcome"))) return w.get("at");
        }
        return null;
    }

    /**
     * Every "Wait for …" card a robot ran, from its timeline (AutoKit's trace: {@code wait <label>}, then
     * {@code <label>: <row> after <s> s}): {@code label}, {@code startedAt}, {@code outcome} (the trigger that fired,
     * or "timed out"), {@code fired} (true when a trigger did), {@code after} (seconds waited) and {@code at}
     * (the match second it ended); a wait still open when AUTO ended has no end.
     */
    static List<Object> waits(List<String> timeline) {
        List<Object> out = new ArrayList<>();
        List<Map<String, Object>> open = new ArrayList<>();
        for (String line : timeline) {
            Matcher start = WAIT_STARTS.matcher(line);
            if (start.matches()) {
                Map<String, Object> w = new LinkedHashMap<>();
                w.put("label", start.group(2));
                w.put("startedAt", Double.parseDouble(start.group(1)));
                w.put("outcome", null);
                w.put("fired", null);
                w.put("after", null);
                w.put("at", null);
                open.add(w);
                out.add(w);
                continue;
            }
            Matcher end = WAIT_ENDS.matcher(line);
            if (!end.matches()) continue;
            for (int i = open.size() - 1; i >= 0; i--) {
                Map<String, Object> w = open.get(i);
                if (!w.get("label").equals(end.group(2))) continue;
                boolean timedOut = TIME_ROW.matcher(end.group(3)).matches();
                // A match-clock limit (AutoKit.atMatchSeconds), the partner wait the driver sets in INIT.
                boolean partnerWait = end.group(3).endsWith(" on the match clock");
                w.put("outcome", partnerWait ? end.group(3) : timedOut ? "timed out" : end.group(3));
                w.put("fired", !timedOut);
                w.put("after", Double.parseDouble(end.group(4)));
                w.put("at", Double.parseDouble(end.group(1)));
                open.remove(i);
                break;
            }
        }
        return out;
    }

    private static Map<String, Object> describe(AutoSim.Result r, long seed, String log) {
        Map<String, Object> run = new LinkedHashMap<>();
        run.put("seed", (double) seed);
        run.put("log", log);
        run.put("points", (double) r.autoPoints());
        run.put("autoTips", (double) r.autoTips());
        List<Object> tips = new ArrayList<>();
        for (double t : r.tipsAt) tips.add(t);
        run.put("tipsAt", tips);
        run.put("launched", (double) r.launched);
        run.put("scored", (double) r.scored);
        run.put("cellLoad", r.cellLoad);
        run.put("held", (double) r.held);
        run.put("robotsCollidedAt", time(r.robotsCollidedAt));
        run.put("g409", (double) r.g409);
        List<Object> robots = new ArrayList<>();
        for (AutoSim.RobotResult robot : r.robots) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("auto", robot.auto);
            m.put("launched", (double) robot.launched);
            m.put("finishedAt", robot.finished ? robot.finishedAt : null);
            m.put("leave", robot.leave);
            m.put("park", robot.park);
            m.put("illegalStart", robot.illegalStart);
            m.put("crossedAt", time(robot.crossedAt));
            m.put("hitHiveAt", time(robot.hitHiveAt));
            m.put("hitFlowerAt", time(robot.hitFlowerAt));
            m.put("pushedIn", Double.isNaN(robot.pushStartedAt) ? null : robot.pushedIn);
            m.put("pushStartedAt", time(robot.pushStartedAt));
            m.put("pushEndedAt", time(robot.pushEndedAt));
            m.put("pushingS", robot.pushingS > 0 ? robot.pushingS : null);
            m.put("waits", waits(robot.timeline));
            m.put("timeline", new ArrayList<Object>(robot.timeline));
            robots.add(m);
        }
        run.put("robots", robots);
        run.put("summary", r.toString());
        return run;
    }

    /** NaN ("never") as null, which JSON can carry. */
    private static Object time(double t) {
        return Double.isNaN(t) ? null : t;
    }

    private static String describe(Throwable t) {
        StringBuilder b = new StringBuilder(String.valueOf(t.getMessage() == null ? t : t.getMessage()));
        for (Throwable c = t.getCause(); c != null && c != c.getCause(); c = c.getCause()) {
            if (c.getMessage() != null) b.append(": ").append(c.getMessage());
        }
        return b.toString();
    }
}
