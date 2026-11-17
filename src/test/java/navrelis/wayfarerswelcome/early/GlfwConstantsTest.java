package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.lwjgl.glfw.GLFW;
import org.junit.jupiter.api.Test;

/** Glfw's own constant copies match LWJGL 3.3.3's glfw3.h values (inlined at compile time, GLFW is never loaded here). */
class GlfwConstantsTest {
    @Test
    void sameAsLwjgl() {
        assertEquals(GLFW.GLFW_FALSE, Glfw.FALSE);
        assertEquals(GLFW.GLFW_TRUE, Glfw.TRUE);
        assertEquals(GLFW.GLFW_RELEASE, Glfw.RELEASE);
        assertEquals(GLFW.GLFW_PRESS, Glfw.PRESS);
        assertEquals(GLFW.GLFW_ICONIFIED, Glfw.ICONIFIED);
        assertEquals(GLFW.GLFW_RESIZABLE, Glfw.RESIZABLE);
        assertEquals(GLFW.GLFW_VISIBLE, Glfw.VISIBLE);
        assertEquals(GLFW.GLFW_CLIENT_API, Glfw.CLIENT_API);
        assertEquals(GLFW.GLFW_CONTEXT_VERSION_MAJOR, Glfw.CONTEXT_VERSION_MAJOR);
        assertEquals(GLFW.GLFW_CONTEXT_VERSION_MINOR, Glfw.CONTEXT_VERSION_MINOR);
        assertEquals(GLFW.GLFW_OPENGL_FORWARD_COMPAT, Glfw.OPENGL_FORWARD_COMPAT);
        assertEquals(GLFW.GLFW_OPENGL_PROFILE, Glfw.OPENGL_PROFILE);
        assertEquals(GLFW.GLFW_NO_API, Glfw.NO_API);
        assertEquals(GLFW.GLFW_OPENGL_API, Glfw.OPENGL_API);
        assertEquals(GLFW.GLFW_OPENGL_CORE_PROFILE, Glfw.OPENGL_CORE_PROFILE);
        assertEquals(GLFW.GLFW_KEY_V, Glfw.KEY_V);
        assertEquals(GLFW.GLFW_MOD_CONTROL, Glfw.MOD_CONTROL);
    }
}
