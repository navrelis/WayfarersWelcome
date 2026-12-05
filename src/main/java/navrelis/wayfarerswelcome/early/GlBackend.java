package navrelis.wayfarerswelcome.early;

import static org.lwjgl.opengl.GL32C.*;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import navrelis.wayfarerswelcome.render.Downscale;
import navrelis.wayfarerswelcome.render.ImageSource;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.lwjgl.opengl.GL;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** RenderBackend in raw OpenGL 3.2 core for the early window: batched textured quads, fills, scissor. */
final class GlBackend implements RenderBackend {
    private static final int FLOATS_PER_VERTEX = 8; // x, y, u, v, r, g, b, a
    private static final int MAX_QUADS = 4096;

    private static final String VERTEX = """
            #version 150
            uniform vec2 uFramebuffer;
            uniform float uScale;
            in vec2 aPos;
            in vec2 aUv;
            in vec4 aColor;
            out vec2 vUv;
            out vec4 vColor;
            void main() {
                vUv = aUv;
                vColor = aColor;
                vec2 p = floor(aPos * uScale + 0.5) / uFramebuffer;
                gl_Position = vec4(p.x * 2.0 - 1.0, 1.0 - p.y * 2.0, 0.0, 1.0);
            }
            """;
    private static final String FRAGMENT = """
            #version 150
            uniform sampler2D uTexture;
            in vec2 vUv;
            in vec4 vColor;
            out vec4 fragColor;
            void main() {
                fragColor = texture(uTexture, vUv) * vColor;
            }
            """;

    private final int program, vao, vbo, uFramebuffer, uScale;
    private final GlTexture white;
    private final FloatBuffer vertices = MemoryUtil.memAllocFloat(MAX_QUADS * 6 * FLOATS_PER_VERTEX);
    private final Map<String, GlTexture> textures = new HashMap<>();
    private final List<GlTexture> owned = new ArrayList<>();
    /** Resampled copies, least recently used first; the eldest is deleted from the GPU past 48 (this thread owns the context). */
    private final Map<String, GlTexture> scaled = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, GlTexture> eldest) {
            if (size() <= 48) return false;
            flush();
            GlTexture t = eldest.getValue();
            if (current == t) current = null;
            owned.remove(t);
            glDeleteTextures(t.id);
            return true;
        }
    };
    /** Textures made from pixels (text atlases, one per size), least recently used first; the eldest is deleted from the GPU past 64. */
    private final Map<String, GlTexture> keyed = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, GlTexture> eldest) {
            if (size() <= 64) return false;
            flush();
            GlTexture t = eldest.getValue();
            if (current == t) current = null;
            owned.remove(t);
            glDeleteTextures(t.id);
            return true;
        }
    };
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private GlTexture current;
    private int fbWidth, fbHeight, guiWidth, guiHeight;
    private float scale = 1;

    /** Needs the window's GL context current on this thread. */
    GlBackend() {
        GL.createCapabilities();
        program = glCreateProgram();
        int vs = shader(GL_VERTEX_SHADER, VERTEX), fs = shader(GL_FRAGMENT_SHADER, FRAGMENT);
        glAttachShader(program, vs);
        glAttachShader(program, fs);
        glBindAttribLocation(program, 0, "aPos");
        glBindAttribLocation(program, 1, "aUv");
        glBindAttribLocation(program, 2, "aColor");
        glBindFragDataLocation(program, 0, "fragColor");
        glLinkProgram(program);
        glDeleteShader(vs);
        glDeleteShader(fs);
        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader link failed: " + glGetProgramInfoLog(program));
        }
        uFramebuffer = glGetUniformLocation(program, "uFramebuffer");
        uScale = glGetUniformLocation(program, "uScale");
        glUseProgram(program);
        glUniform1i(glGetUniformLocation(program, "uTexture"), 0);

        vao = glGenVertexArrays();
        vbo = glGenBuffers();
        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        int stride = FLOATS_PER_VERTEX * 4;
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, stride, 0L);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 8L);
        glEnableVertexAttribArray(2);
        glVertexAttribPointer(2, 4, GL_FLOAT, false, stride, 16L);

        ByteBuffer pixel = MemoryUtil.memAlloc(4).putInt(0, 0xFFFFFFFF);
        try {
            white = upload(1, 1, pixel);
        } finally {
            MemoryUtil.memFree(pixel);
        }
    }

    private static int shader(int type, String source) {
        int s = glCreateShader(type);
        glShaderSource(s, source);
        glCompileShader(s);
        if (glGetShaderi(s, GL_COMPILE_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader compile failed: " + glGetShaderInfoLog(s));
        }
        return s;
    }

    /** Starts a frame for the given framebuffer size. */
    void begin(int framebufferWidth, int framebufferHeight) {
        fbWidth = framebufferWidth;
        fbHeight = framebufferHeight;
        scale = EarlyConfig.guiScale(fbWidth, fbHeight);
        guiWidth = EarlyConfig.guiSize(fbWidth, scale);
        guiHeight = EarlyConfig.guiSize(fbHeight, scale);
        scissors.clear();
        glViewport(0, 0, fbWidth, fbHeight);
        glDisable(GL_SCISSOR_TEST);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glEnable(GL_BLEND);
        glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
        glClearColor(0f, 0f, 0f, 1f);
        glClear(GL_COLOR_BUFFER_BIT);
        glUseProgram(program);
        glUniform2f(uFramebuffer, fbWidth, fbHeight);
        glUniform1f(uScale, scale);
        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glActiveTexture(GL_TEXTURE0);
        current = null;
    }

    /** Draws what is still batched. */
    void end() {
        flush();
    }

    void close() {
        for (GlTexture t : owned) glDeleteTextures(t.id);
        owned.clear();
        textures.clear();
        scaled.clear();
        keyed.clear();
        glDeleteBuffers(vbo);
        glDeleteVertexArrays(vao);
        glDeleteProgram(program);
        MemoryUtil.memFree(vertices);
        GL.setCapabilities(null);
    }

    @Override
    public Texture texture(String classpathPath) {
        if (textures.containsKey(classpathPath)) return textures.get(classpathPath);
        GlTexture t = null;
        try (InputStream in = ImageSource.open(classpathPath)) {
            if (in != null) t = load(in.readAllBytes());
        } catch (Exception e) {
            t = null;
        }
        textures.put(classpathPath, t);
        return t;
    }

    @Override
    public Texture texture(String key, int w, int h, int[] argb) {
        GlTexture hit = keyed.get(key);
        if (hit != null) return hit;
        ByteBuffer out = MemoryUtil.memAlloc(argb.length * 4);
        try {
            for (int p : argb) out.put((byte) (p >> 16)).put((byte) (p >> 8)).put((byte) p).put((byte) (p >>> 24));
            GlTexture t = upload(w, h, out.flip());
            keyed.put(key, t);
            return t;
        } finally {
            MemoryUtil.memFree(out);
        }
    }

    @Override
    public Texture texture(String classpathPath, int pixelW, int pixelH) {
        if (!(texture(classpathPath) instanceof GlTexture full)) return null;
        if (pixelW == full.width && pixelH == full.height) return full;
        int tw = Math.max(1, pixelW), th = Math.max(1, pixelH);
        String key = classpathPath + "@" + tw + "x" + th;
        GlTexture t = scaled.get(key);
        if (t != null) return t;
        try (InputStream in = ImageSource.open(classpathPath)) {
            if (in != null) t = loadScaled(in.readAllBytes(), tw, th);
        } catch (Exception e) {
            t = null;
        }
        if (t == null) return full;
        scaled.put(key, t);
        return t;
    }

    /** The PNG resampled to tw x th, uploaded as its own texture. */
    private GlTexture loadScaled(byte[] png, int tw, int th) {
        ByteBuffer encoded = MemoryUtil.memAlloc(png.length).put(png).flip();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            ByteBuffer rgba = STBImage.stbi_load_from_memory(encoded, w, h, c, 4);
            if (rgba == null) return null;
            int[] argb = new int[w.get(0) * h.get(0)];
            try {
                for (int i = 0; i < argb.length; i++) {
                    int r = rgba.get(4 * i) & 0xFF, g = rgba.get(4 * i + 1) & 0xFF, b = rgba.get(4 * i + 2) & 0xFF, a = rgba.get(4 * i + 3) & 0xFF;
                    argb[i] = a << 24 | r << 16 | g << 8 | b;
                }
            } finally {
                STBImage.stbi_image_free(rgba);
            }
            int[] small = Downscale.resample(argb, w.get(0), h.get(0), tw, th);
            ByteBuffer out = MemoryUtil.memAlloc(small.length * 4);
            try {
                for (int p : small) out.put((byte) (p >> 16)).put((byte) (p >> 8)).put((byte) p).put((byte) (p >>> 24));
                return upload(tw, th, out.flip());
            } finally {
                MemoryUtil.memFree(out);
            }
        } finally {
            MemoryUtil.memFree(encoded);
        }
    }

    private GlTexture load(byte[] png) {
        ByteBuffer encoded = MemoryUtil.memAlloc(png.length).put(png).flip();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            ByteBuffer pixels = STBImage.stbi_load_from_memory(encoded, w, h, c, 4);
            if (pixels == null) return null;
            try {
                return upload(w.get(0), h.get(0), pixels);
            } finally {
                STBImage.stbi_image_free(pixels);
            }
        } finally {
            MemoryUtil.memFree(encoded);
        }
    }

    private GlTexture upload(int width, int height, ByteBuffer rgba) {
        flush();
        int id = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, id);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, rgba);
        current = null;
        GlTexture t = new GlTexture(id, width, height);
        owned.add(t);
        return t;
    }

    @Override
    public void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        if (!(t instanceof GlTexture gl)) return;
        quad(gl, x, y, w, h, u0, v0, u1, v1, argb);
    }

    @Override
    public void fill(float x, float y, float w, float h, int argb) {
        quad(white, x, y, w, h, 0, 0, 1, 1, argb);
    }

    private void quad(GlTexture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        if (w <= 0 || h <= 0) return;
        if (t != current || vertices.remaining() < 6 * FLOATS_PER_VERTEX) {
            flush();
            current = t;
        }
        float a = (argb >>> 24) / 255f, r = ((argb >> 16) & 0xFF) / 255f, g = ((argb >> 8) & 0xFF) / 255f, b = (argb & 0xFF) / 255f;
        float x1 = x + w, y1 = y + h;
        vertex(x, y, u0, v0, r, g, b, a);
        vertex(x, y1, u0, v1, r, g, b, a);
        vertex(x1, y1, u1, v1, r, g, b, a);
        vertex(x, y, u0, v0, r, g, b, a);
        vertex(x1, y1, u1, v1, r, g, b, a);
        vertex(x1, y, u1, v0, r, g, b, a);
    }

    private void vertex(float x, float y, float u, float v, float r, float g, float b, float a) {
        vertices.put(x).put(y).put(u).put(v).put(r).put(g).put(b).put(a);
    }

    private void flush() {
        int floats = vertices.position();
        if (floats == 0 || current == null) {
            vertices.clear();
            return;
        }
        vertices.flip();
        glBindTexture(GL_TEXTURE_2D, current.id);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STREAM_DRAW);
        glDrawArrays(GL_TRIANGLES, 0, floats / FLOATS_PER_VERTEX);
        vertices.clear();
    }

    @Override
    public void pushScissor(float x, float y, float w, float h) {
        int x0 = Math.round(x * scale), y0 = Math.round(y * scale), x1 = Math.round((x + Math.max(0, w)) * scale), y1 = Math.round((y + Math.max(0, h)) * scale);
        int[] top = scissors.peek();
        if (top != null) {
            x0 = Math.max(x0, top[0]);
            y0 = Math.max(y0, top[1]);
            x1 = Math.min(x1, top[2]);
            y1 = Math.min(y1, top[3]);
        }
        scissors.push(new int[] {x0, y0, Math.max(x0, x1), Math.max(y0, y1)});
        applyScissor();
    }

    @Override
    public void popScissor() {
        if (scissors.isEmpty()) return;
        scissors.pop();
        applyScissor();
    }

    private void applyScissor() {
        flush();
        int[] s = scissors.peek();
        if (s == null) {
            glDisable(GL_SCISSOR_TEST);
            return;
        }
        glEnable(GL_SCISSOR_TEST);
        glScissor(s[0], fbHeight - s[3], s[2] - s[0], s[3] - s[1]);
    }

    @Override
    public int guiWidth() {
        return guiWidth;
    }

    @Override
    public int guiHeight() {
        return guiHeight;
    }

    @Override
    public float guiScale() {
        return scale;
    }

    private record GlTexture(int id, int width, int height) implements Texture {}
}
