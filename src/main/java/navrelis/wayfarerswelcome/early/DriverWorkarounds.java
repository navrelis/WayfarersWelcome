package navrelis.wayfarerswelcome.early;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Sodium changes the process environment (the command line on Windows) only around Minecraft's glfwCreateWindow so
 * that the NVIDIA and AMD OpenGL drivers do not apply their Minecraft profiles. The early window creates the first GL
 * context of the process, which is when the driver loads, so it must be created inside the same change. Without
 * Sodium there is nothing to do.
 */
final class DriverWorkarounds {
    private static final String[] CLASSES = {
        "net.caffeinemc.mods.sodium.client.compatibility.workarounds.nvidia.NvidiaWorkarounds",
        "net.caffeinemc.mods.sodium.client.compatibility.workarounds.amd.AmdWorkarounds",
    };

    private final Method[] apply = new Method[CLASSES.length];
    private final Method[] undo = new Method[CLASSES.length];

    private DriverWorkarounds() {}

    /** Null if Sodium is absent; throws if Sodium is present but its workarounds cannot be found. */
    static DriverWorkarounds find() throws ReflectiveOperationException {
        if (!FabricLoader.getInstance().isModLoaded("sodium")) return null;
        DriverWorkarounds w = new DriverWorkarounds();
        for (int i = 0; i < CLASSES.length; i++) {
            Class<?> c = Class.forName(CLASSES[i], true, DriverWorkarounds.class.getClassLoader());
            w.apply[i] = c.getMethod("applyEnvironmentChanges");
            w.undo[i] = c.getMethod("undoEnvironmentChanges");
        }
        return w;
    }

    void apply() throws ReflectiveOperationException {
        for (Method m : apply) m.invoke(null);
    }

    void undo() throws ReflectiveOperationException {
        for (Method m : undo) m.invoke(null);
    }
}
