package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.firstinspires.ftc.teamcode.opmodes.auto.generated.PartnerRLaunchParkAuto;
import org.firstinspires.ftc.teamcode.opmodes.auto.generated.PartnerRBrokenDownAuto;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every Auto's simulation request ({@code TeamCode/sim-requests/<name>.json}) is one the "Simulate Auto"
 * workflow can run: it previews an Auto we run, a draft or a partner stand-in, names a generated class
 * and a robot design the simulator knows, and each {@code partners} entry names a stand-in from
 * {@code TeamCode/autos/partners/} (the curated
 * set the mentor picks per Auto, 3 Nov 2026). A typo would otherwise fail only in the workflow, after the
 * save. The format is {@link SimRunTest}'s, and each request must read as {@link SimRunTest#entries} reads it.
 *
 * <p>Below that, the partner entries without running a simulation: the partner's last shot ({@code lastShotS})
 * and how it fails ({@code fails}), read and checked, and what the simulator derives from the last shot.
 */
public class SimRequestsTest {

    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    @SuppressWarnings("unchecked")
    public void everyRequestNamesAnAutoItsDesignAndRealStandIns() throws Exception {
        File teamCode = TeamCodeDir.get();
        File autos = new File(teamCode, "autos");
        File partners = new File(autos, "partners");
        // Drafts (TeamCode/autos/drafts/, the 3-TIP pairs): a draft's request names its .pp there, and its partner
        // may be the other draft of its pair, so the pair simulates together before either is an Auto we run.
        // A coordinated pair we run (l-<name>.pp and r-<name>.pp, both ours) may likewise name its other half.
        File drafts = new File(autos, "drafts");
        File[] files = new File(teamCode, "sim-requests").listFiles((d, n) -> n.endsWith(".json"));
        assertTrue("TeamCode/sim-requests/ is missing or empty", files != null && files.length > 0);

        Set<String> designs = AutoStudyTest.designs().keySet();
        List<String> problems = new ArrayList<>();
        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - ".json".length());
            Map<String, Object> request;
            try {
                request = (Map<String, Object>) MiniJson.parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            } catch (RuntimeException e) {
                problems.add(file.getName() + ": not JSON (" + e.getMessage() + ")");
                continue;
            }
            // A stand-in's own request previews it alone after a Visualizer edit; it needs no OpMode.
            checkSource(problems, file, request.get("pp"), autos);
            boolean draft = ("TeamCode/autos/drafts/" + name + ".pp").equals(request.get("pp"));
            String spec = (String) request.get("spec");
            if (spec == null || spec.isEmpty()) {
                problems.add(file.getName() + ": no spec");
                continue;
            }
            // Our Auto, then the drive profile; a comma names a partner the old way, which still runs, but the
            // curated partners belong in "partners".
            String ours = spec.split("@")[0].split("\\|")[0];
            if (ours.contains(",")) {
                problems.add(file.getName() + ": spec \"" + spec + "\" names a partner; the curated partners go in \"partners\"");
                ours = ours.split(",")[0];
            }
            if (!generatedExists(ours)) {
                problems.add(file.getName() + ": spec names " + ours + ", which is not a generated Auto");
            }
            checkDesign(problems, file, request.get("design"), designs);
            try {
                SimRunTest.entries(request);  // lastShotS, fails and timing, as a run reads them
            } catch (IllegalArgumentException e) {
                problems.add(file.getName() + ": " + e.getMessage());
            }
            Object list = request.get("partners");
            if (list == null) continue;  // a request with no partner runs is fine: the Auto alone
            if (!(list instanceof List)) {
                problems.add(file.getName() + ": \"partners\" should be a list of entries");
                continue;
            }
            for (Object o : (List<Object>) list) {
                if (!(o instanceof Map)) {
                    problems.add(file.getName() + ": a partners entry is not an object: " + o);
                    continue;
                }
                Map<String, Object> entry = (Map<String, Object>) o;
                Object partner = entry.get("partner");
                if (!(partner instanceof String) || ((String) partner).isEmpty()) {
                    problems.add(file.getName() + ": a partners entry has no \"partner\" class: " + o);
                    continue;
                }
                String partnerClass = (String) partner;
                if (!generatedExists(partnerClass)) {
                    problems.add(file.getName() + ": partner " + partnerClass + " is not a generated Auto");
                    continue;
                }
                // A partner is a stand-in from TeamCode/autos/partners/, never one of the Autos we run.
                String source = (String) Class.forName(AutoStudyTest.PKG + partnerClass).getField("SOURCE").get(null);
                if (!new File(partners, source).isFile() && !(draft && new File(drafts, source).isFile())
                        && !pairHalf(name, source, autos) && !(draft && robotVariantPairHalf(name, source, autos))) {
                    problems.add(file.getName() + ": partner " + partnerClass + " comes from " + source
                            + ", which is not in TeamCode/autos/partners/ (a partner is a stand-in, not an Auto we run)");
                }
                checkDesign(problems, file, entry.get("design"), designs);
                checkEndgame(problems, file, entry, "picks", ours);
                checkEndgame(problems, file, entry, "partnerPicks", partnerClass);
            }
        }
        if (!problems.isEmpty()) fail(String.join("\n", problems));
    }

    /**
     * Whether {@code source} is the other half of the coordinated pair the request {@code name} runs: our
     * {@code l-<x>} with our {@code r-<x>}, or the reverse, or two Autos {@code pairs.json} lists as one pair
     * (L-LeftUnderHiveGarden beside R-LeftUnderHive), both in {@code TeamCode/autos/}.
     */
    static boolean pairHalf(String name, String source, File autos) {
        String other;
        if (name.startsWith("l-")) other = "r-" + name.substring(2);
        else if (name.startsWith("r-")) other = "l-" + name.substring(2);
        else return false;
        if (!new File(autos, source).isFile() || !new File(autos, name + ".pp").isFile()) return false;
        return (other + ".pp").equals(source) || listedPair(name + ".pp", source, autos);
    }

    /** Whether {@code TeamCode/autos/pairs.json} lists {@code a} and {@code b} as one pair's two halves. */
    @SuppressWarnings("unchecked")
    static boolean listedPair(String a, String b, File autos) {
        File pairs = new File(autos, "pairs.json");
        if (!pairs.isFile()) return false;
        try {
            Object doc = MiniJson.parse(new String(Files.readAllBytes(pairs.toPath()), StandardCharsets.UTF_8));
            Object list = doc instanceof Map ? ((Map<String, Object>) doc).get("pairs") : doc;
            if (!(list instanceof List)) return false;
            for (Object pair : (List<Object>) list) {
                if (!(pair instanceof Map)) continue;
                Object files = ((Map<String, Object>) pair).get("files");
                if (files instanceof List && ((List<Object>) files).contains(a) && ((List<Object>) files).contains(b)) {
                    return true;
                }
            }
        } catch (java.io.IOException e) {
            return false;
        }
        return false;
    }

    /**
     * Whether {@code source} is the other half of the pair a draft of a pair half runs beside: the draft
     * named after R-Clockwise with a suffix (as {@code r-clockwise-backwards} was) beside our {@code l-clockwise}, as R-Clockwise is,
     * or an L-LeftUnderHiveGarden trial such as {@code l-left-under-hive-park-shot} beside our {@code r-left-under-hive}.
     */
    static boolean robotVariantPairHalf(String name, String source, File autos) {
        // Any draft named after a pair half, its base and a suffix: r-clockwise-backwards, l-left-under-hive-park-shot.
        for (int dash = name.indexOf('-', 2); dash > 0; dash = name.indexOf('-', dash + 1)) {
            if (pairHalf(name.substring(0, dash), source, autos)) return true;
        }
        return false;
    }

    /** The request names its own existing source in one of the Visualizer's three Auto folders. */
    private static void checkSource(List<String> problems, File request, Object pp, File autos) {
        String name = request.getName().substring(0, request.getName().length() - ".json".length());
        for (String folder : new String[] {"", "drafts/", "partners/"}) {
            String relative = folder + name + ".pp";
            String path = "TeamCode/autos/" + relative;
            if (path.equals(pp)) {
                if (!new File(autos, relative).isFile()) {
                    problems.add(request.getName() + ": there is no " + path);
                }
                return;
            }
        }
        problems.add(request.getName() + ": pp must name " + name
                + ".pp in TeamCode/autos/, drafts/ or partners/, not " + pp);
    }

    @Test
    public void partnerStandInCanBePreviewedAlone() throws Exception {
        File file = new File("partner-push-start.json");
        Map<String, Object> request = entry("pp", "TeamCode/autos/partners/partner-push-start.pp",
                "spec", "PartnerPushStartAuto", "design", RobotDesign.REAL);
        List<String> problems = new ArrayList<>();
        checkSource(problems, file, request.get("pp"), new File(TeamCodeDir.get(), "autos"));
        assertTrue(problems.toString(), problems.isEmpty());
        assertTrue(generatedExists((String) request.get("spec")));
        List<SimRunTest.Entry> runs = SimRunTest.entries(request);
        assertEquals(1, runs.size());
        assertEquals("PartnerPushStartAuto", runs.get(0).spec);
        assertEquals("alone", runs.get(0).name);
        assertNull(runs.get(0).partner);
    }

    @Test
    public void requestUsesItsExplicitSourceFolderEvenWhenNamesOverlap() throws Exception {
        File autos = temporary.newFolder("autos");
        for (String folder : new String[] {"", "drafts/", "partners/"}) {
            File source = new File(autos, folder + "example.pp");
            source.getParentFile().mkdirs();
            assertTrue(source.createNewFile());
            List<String> problems = new ArrayList<>();
            checkSource(problems, new File("example.json"), "TeamCode/autos/" + folder + "example.pp", autos);
            assertTrue(problems.toString(), problems.isEmpty());
        }
    }

    @Test
    public void requestStillRejectsMissingMisnamedAndUnsupportedSources() throws Exception {
        File autos = temporary.newFolder("autos");
        File partners = new File(autos, "partners");
        assertTrue(partners.mkdir());
        assertTrue(new File(partners, "example.pp").createNewFile());
        for (String pp : new String[] {"TeamCode/autos/example.pp", "TeamCode/autos/drafts/example.pp",
                "TeamCode/autos/partners/other.pp", "TeamCode/autos/unknown/example.pp",
                "TeamCode/autos/partners/../partners/example.pp", null}) {
            List<String> problems = new ArrayList<>();
            checkSource(problems, new File("example.json"), pp, autos);
            assertEquals("Should reject " + pp + ": " + problems, 1, problems.size());
        }
    }

    private static Map<String, Object> entry(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static List<SimRunTest.Entry> entries(Map<String, Object> partner) throws Exception {
        Map<String, Object> request = entry("spec", "LNoCrossAuto@50", "partners", new ArrayList<Object>(Arrays.asList(partner)));
        return SimRunTest.entries(request);
    }

    @Test
    public void aLastShotIsReadAndNamesTheFolder() throws Exception {
        List<SimRunTest.Entry> list = entries(entry("partner", "PartnerRLaunchParkAuto", "lastShotS", 8.0));
        assertEquals(2, list.size());
        AutoStudyTest.PartnerTiming t = list.get(1).timing;
        assertEquals(8, t.lastShotS, 1e-9);
        assertNull(t.fails);
        assertEquals("partner-r-launch-park/last8s", list.get(1).folder);
    }

    @Test
    public void missesIsTheOnlyFailure() throws Exception {
        AutoStudyTest.PartnerTiming t = entries(entry("partner", "PartnerRLaunchParkAuto", "lastShotS", 8.0, "fails", "misses")).get(1).timing;
        assertEquals("misses", t.fails);
        try {
            entries(entry("partner", "PartnerRLaunchParkAuto", "fails", "late"));
            fail("\"late\" is not a failure the simulator models");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("still stand-in"));
        }
    }

    /** "pushable": true lets our robot push the stand-in (AutoSim.pushable); anything but a boolean is refused. */
    @Test
    public void pushableIsReadAndChecked() throws Exception {
        AutoStudyTest.PartnerTiming t = entries(entry("partner", "PartnerPushStartAuto", "pushable", true)).get(1).timing;
        assertTrue(t.pushable);
        assertEquals("pushable", t.slug());
        assertTrue(!entries(entry("partner", "PartnerPushStartAuto")).get(1).timing.pushable);
        try {
            entries(entry("partner", "PartnerPushStartAuto", "pushable", "yes"));
            fail("\"yes\" is not a boolean");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("pushable"));
        }
    }

    @Test
    public void aLastShotPastAutoIsRefused() throws Exception {
        try {
            entries(entry("partner", "PartnerRLaunchParkAuto", "lastShotS", 31.0));
            fail();
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("lastShotS"));
        }
    }

    /** At the robot's own interval, starting late by the difference: the last of four leaves at the second asked. */
    @Test
    public void aLateLastShotStartsLateAtTheRobotsInterval() {
        RobotDesign real = RobotDesign.real();
        AutoStudyTest.PartnerTiming t = AutoStudyTest.PartnerTiming.of(null, entry("lastShotS", 12.0));
        t.derive(PartnerRLaunchParkAuto.class, real);
        assertEquals(real.shotIntervalS, t.derivedLaunchS, 1e-9);
        assertEquals(12, t.derivedStartDelayS + real.spinUpS + 3 * t.derivedLaunchS, 1e-9);
    }

    /** Sooner than the robot's own interval allows: from PLAY, faster volleys. */
    @Test
    public void anEarlyLastShotFiresFasterFromPlay() {
        RobotDesign real = RobotDesign.real();
        AutoStudyTest.PartnerTiming t = AutoStudyTest.PartnerTiming.of(null, entry("lastShotS", 2.0));
        t.derive(PartnerRLaunchParkAuto.class, real);
        assertEquals(0, t.derivedStartDelayS, 1e-9);
        assertEquals(2, real.spinUpS + 3 * t.derivedLaunchS, 1e-9);
    }

    /** A raw knob given in "timing" wins over the derivation; a still stand-in derives nothing. */
    @Test
    public void givenKnobsWinAndAStillPartnerDerivesNothing() {
        AutoStudyTest.PartnerTiming t = AutoStudyTest.PartnerTiming.of(entry("launchS", 1.5), entry("lastShotS", 12.0));
        t.derive(PartnerRLaunchParkAuto.class, RobotDesign.real());
        assertEquals(1.5, t.derivedLaunchS, 1e-9);
        AutoStudyTest.PartnerTiming still = AutoStudyTest.PartnerTiming.of(null, entry("lastShotS", 8.0));
        still.derive(PartnerRBrokenDownAuto.class, RobotDesign.real());
        assertTrue(Double.isNaN(still.derivedStartDelayS));
    }

    /** The waits a results row reads: a partner wait that ran out is not a trigger, and CellUp is our first CellUp. */
    @Test
    public void aPartnerWaitReadsAsRunningOutAndCellUpIsFound() {
        List<Object> waits = SimRunTest.waits(Arrays.asList(
                " 1.20 wait Wait for TIP or CELL up",
                "12.00 Wait for TIP or CELL up: 12.0 s on the match clock after 10.80 s",
                "14.00 wait Second",
                "15.50 Second: CellUp after 1.50 s"));
        @SuppressWarnings("unchecked")
        Map<String, Object> first = (Map<String, Object>) waits.get(0);
        assertEquals("12.0 s on the match clock", first.get("outcome"));
        assertEquals(false, first.get("fired"));
        assertEquals(15.5, (Double) SimRunTest.firstCellUp(waits), 1e-9);
    }

    /**
     * A paired three-TIP Auto has no Endgame row and always runs TIPS FIRST (mentor, 28 Nov 2026): a request that picks
     * PARK FIRST for it asks for a case the robot cannot run.
     */
    @SuppressWarnings("unchecked")
    private static void checkEndgame(List<String> problems, File file, Map<String, Object> entry, String key, String autoClass) {
        Object picks = entry.get(key);
        if (!(picks instanceof Map)) return;
        Object endgame = ((Map<String, Object>) picks).get(org.firstinspires.ftc.teamcode.autokit.AutoOption.ENDGAME);
        if (endgame == null || org.firstinspires.ftc.teamcode.autokit.AutoOption.TIPS_FIRST.equals(endgame)) return;
        if (!generatedExists(autoClass)) return;
        try {
            for (org.firstinspires.ftc.teamcode.autokit.AutoOption o : AutoSim.menuOf(Class.forName(AutoStudyTest.PKG + autoClass))) {
                if (o.name.equals(org.firstinspires.ftc.teamcode.autokit.AutoOption.ENDGAME)) return;
            }
        } catch (ClassNotFoundException e) {
            return;
        }
        problems.add(file.getName() + ": \"" + entry.get("name") + "\" picks Endgame " + endgame + " in " + key + " for "
                + autoClass + ", which has no Endgame row (it always runs TIPS FIRST)");
    }

    private static void checkDesign(List<String> problems, File file, Object design, Set<String> designs) {
        if (design != null && !designs.contains(String.valueOf(design))) {
            problems.add(file.getName() + ": design \"" + design + "\" is not one the simulator knows " + designs);
        }
    }

    private static boolean generatedExists(String className) {
        try {
            Class.forName(AutoStudyTest.PKG + className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
