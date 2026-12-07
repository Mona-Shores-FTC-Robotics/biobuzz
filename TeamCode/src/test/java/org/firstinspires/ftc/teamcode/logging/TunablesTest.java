package org.firstinspires.ftc.teamcode.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * {@link Tunables#CLASSES} is every {@code @Configurable} class a match OpMode can run with, and
 * nothing else: a source scan, so a new tunable class cannot be left out of the log, and a bench's
 * knobs cannot creep in.
 */
public class TunablesTest {

    private static final Pattern CONFIGURABLE = Pattern.compile("(?m)^@Configurable\\b");

    /** Benches, rigs and diagnostics: their tunables are not a match's. */
    private static final String[] NOT_A_MATCH = {"opmodes/calibration/", "opmodes/DriveMotorCheck.java",
            "opmodes/PartnerNudgeTest.java", "opmodes/LaneFullBench.java",
            "opmodes/PerBallSpeed.java"};

    @Test
    public void everyMatchConfigurableClassIsListedAndNoBenchIs() throws IOException {
        TreeSet<String> annotated = new TreeSet<>();
        for (File file : javaSources(teamCodeRoot())) {
            String code = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            if (!CONFIGURABLE.matcher(code).find()) continue;
            String path = file.getPath().replace('\\', '/');
            boolean bench = false;
            for (String folder : NOT_A_MATCH) {
                if (path.contains(folder)) bench = true;
            }
            if (!bench) annotated.add(file.getName().replace(".java", ""));
        }
        TreeSet<String> listed = new TreeSet<>();
        for (Class<?> cls : Tunables.CLASSES) {
            listed.add(cls.getSimpleName());
        }
        assertEquals("Tunables.CLASSES must be exactly the @Configurable classes outside the benches",
                annotated, listed);
    }

    /**
     * PLAY writes every tunable as metadata in one loop, then the OpMode's own lines. At Belding
     * the tunables alone filled that loop, and the Auto's {@code AutoOptions} line never reached a log.
     */
    @Test
    public void tunablesLeaveRoomInPlaysLoopForTheOpModesMetadata() {
        int count = 0;
        for (Class<?> cls : Tunables.CLASSES) {
            count += Tunables.values(cls).size();
        }
        assertTrue(count + " tunables leave fewer than " + MatchLog.METADATA_HEADROOM
                        + " metadata slots in PLAY's loop: raise MatchLog.MAX_METADATA_PER_LOOP",
                count + MatchLog.METADATA_HEADROOM <= MatchLog.MAX_METADATA_PER_LOOP);
    }

    @SuppressWarnings("unused")
    static class Sample {
        public static double knob = 1.5;
        public static boolean flag = true;
        public static String name = "x";
        public static Thread.State mode = Thread.State.NEW;
        public static final double CONSTANT = 2.0;
        public static Object object = new Object();
        static double packagePrivate = 1.0;
        public double instance = 1.0;
    }

    @Test
    public void onlyPublicStaticNonFinalScalarsAreTunables() throws NoSuchFieldException {
        assertTrue(Tunables.isTunable(Sample.class.getDeclaredField("knob")));
        assertTrue(Tunables.isTunable(Sample.class.getDeclaredField("flag")));
        assertTrue(Tunables.isTunable(Sample.class.getDeclaredField("name")));
        assertTrue(Tunables.isTunable(Sample.class.getDeclaredField("mode")));
        assertFalse(Tunables.isTunable(Sample.class.getDeclaredField("CONSTANT")));
        assertFalse(Tunables.isTunable(Sample.class.getDeclaredField("object")));
        assertFalse(Tunables.isTunable(Sample.class.getDeclaredField("packagePrivate")));
        assertFalse(Tunables.isTunable(Sample.class.getDeclaredField("instance")));
    }

    @SuppressWarnings("unused")
    static class Grouped {
        public static final class Group {
            public double knob = 2.5;
            public boolean flag = true;
            public static double shared = 1.0;
            public final double fixed = 3.0;
        }

        public static Group group = new Group();
        public static double plain = 1.5;
    }

    /** A group's knobs are logged under the group's name; its constants and statics are not knobs. */
    @Test
    public void aGroupsKnobsAreLoggedUnderItsName() {
        TreeSet<String> got = new TreeSet<>();
        for (String[] keyValue : Tunables.values(Grouped.class)) got.add(keyValue[0] + "=" + keyValue[1]);
        TreeSet<String> want = new TreeSet<>();
        want.add("Grouped.plain=1.5");
        want.add("Grouped.group.knob=2.5");
        want.add("Grouped.group.flag=true");
        assertEquals(want, got);
    }

    /** The module's team sources, wherever Gradle runs the test from. */
    private static File teamCodeRoot() {
        String tail = "src/main/java/org/firstinspires/ftc/teamcode";
        File here = new File(tail);
        if (here.isDirectory()) return here;
        File fromRepo = new File("TeamCode", tail);
        assertTrue("cannot find " + tail + " from " + new File(".").getAbsolutePath(), fromRepo.isDirectory());
        return fromRepo;
    }

    private static List<File> javaSources(File dir) {
        List<File> out = new ArrayList<>();
        File[] children = dir.listFiles();
        if (children == null) return out;
        for (File child : children) {
            if (child.isDirectory()) out.addAll(javaSources(child));
            else if (child.getName().endsWith(".java")) out.add(child);
        }
        return out;
    }
}
