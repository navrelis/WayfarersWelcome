package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The early window runs on its own thread before Minecraft initialises GLFW. LWJGL's GLFW class is a mixin target of
 * Ixeris (it sends GLFW calls to Minecraft's main thread), so the window's classes must not name it (see {@link Glfw}),
 * and they name no Minecraft class either. Only the OpenGL classes, which need GL11, are left out of the scan. This reads
 * the constant pools of the compiled classes: every class name and descriptor a class can use is a UTF-8 entry there.
 */
class EarlyClassReferencesTest {
    private static final String OWN = "navrelis/wayfarerswelcome/";
    /** Only used on the OpenGL path at Minecraft's main, after Mixin is ready. */
    private static final Set<String> OPENGL_ONLY = Set.of(OWN + "early/GlBackend", OWN + "early/DriverWorkarounds");
    private static final Pattern OWN_CLASS = Pattern.compile("navrelis/wayfarerswelcome/[A-Za-z0-9_/$]+");
    private static final Pattern FORBIDDEN = Pattern.compile("org/lwjgl/opengl/|org/lwjgl/glfw/GLFW(?![A-Za-z0-9_])|net/minecraft/|com/mojang/");

    @Test
    void earlyWindowNamesNoTransformedClass() throws IOException {
        Set<String> seen = new TreeSet<>();
        List<String> problems = new ArrayList<>();
        Deque<String> todo = new ArrayDeque<>(List.of(OWN + "early/EarlyWindow"));
        while (!todo.isEmpty()) {
            String name = todo.pop();
            if (OPENGL_ONLY.contains(name) || !seen.add(name)) continue;
            for (String s : utf8(name)) {
                Matcher forbidden = FORBIDDEN.matcher(s);
                if (forbidden.find()) problems.add(name + " names " + s);
                Matcher own = OWN_CLASS.matcher(s);
                while (own.find()) todo.push(own.group());
            }
        }
        for (String expected : List.of("early/EarlyWindow", "early/Glfw", "ui/GuideView", "audio/Sfx")) {
            assertTrue(seen.contains(OWN + expected), expected + " is reachable (the scan follows references)");
        }
        assertEquals(List.of(), problems);
    }

    /** Run by the language adapter, before the game's libraries (LWJGL, Gson) can be loaded by mods. */
    private static final Set<String> LATE = Set.of(OWN + "early/AwtGuide", OWN + "early/EarlyWindow");
    private static final Pattern NOT_YET = Pattern.compile("org/lwjgl/|com/google/gson/|net/minecraft/|com/mojang/");

    @Test
    void languageAdapterStartNamesNoLibraryThatIsNotThereYet() throws IOException {
        Set<String> seen = new TreeSet<>();
        List<String> problems = new ArrayList<>();
        Deque<String> todo = new ArrayDeque<>(List.of(OWN + "early/EarlyStart"));
        while (!todo.isEmpty()) {
            String name = todo.pop();
            if (LATE.contains(name) || !seen.add(name)) continue;
            for (String s : utf8(name)) {
                if (NOT_YET.matcher(s).find()) problems.add(name + " names " + s);
                Matcher own = OWN_CLASS.matcher(s);
                while (own.find()) todo.push(own.group());
            }
        }
        for (String expected : List.of("early/AwtWindow", "early/EarlyConfig", "early/MiniJson", "early/EarlyState")) {
            assertTrue(seen.contains(OWN + expected), expected + " is reachable (the scan follows references)");
        }
        assertEquals(List.of(), problems);
    }

    @Test
    void scanSeesGlfwAndOpenGlReferences() throws IOException {
        assertTrue(utf8(OWN + "early/GlBackend").stream().anyMatch(s -> FORBIDDEN.matcher(s).find()), "GlBackend names OpenGL");
        assertTrue(FORBIDDEN.matcher("org/lwjgl/glfw/GLFW").find());
        assertTrue(FORBIDDEN.matcher("Lorg/lwjgl/glfw/GLFW$Functions;").find());
        assertTrue(!FORBIDDEN.matcher("org/lwjgl/glfw/GLFWKeyCallback").find());
    }

    /** The UTF-8 constants of a compiled class; empty for names without a class file (packages, string fragments). */
    private static List<String> utf8(String internalName) throws IOException {
        List<String> out = new ArrayList<>();
        try (InputStream raw = EarlyClassReferencesTest.class.getResourceAsStream("/" + internalName + ".class")) {
            if (raw == null) return out;
            DataInputStream in = new DataInputStream(raw);
            assertEquals(0xCAFEBABE, in.readInt());
            in.readUnsignedShort();
            in.readUnsignedShort();
            int count = in.readUnsignedShort();
            for (int i = 1; i < count; i++) {
                int tag = in.readUnsignedByte();
                switch (tag) {
                    case 1 -> out.add(in.readUTF());
                    case 7, 8, 16, 19, 20 -> in.skipNBytes(2);
                    case 15 -> in.skipNBytes(3);
                    case 3, 4, 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                    case 5, 6 -> {
                        in.skipNBytes(8);
                        i++;
                    }
                    default -> throw new IOException("unknown constant pool tag " + tag + " in " + internalName);
                }
            }
        }
        assertNotNull(out);
        return out;
    }
}
