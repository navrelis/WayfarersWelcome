package navrelis.wayfarerswelcome.boot.mc;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import navrelis.wayfarerswelcome.render.Downscale;
import navrelis.wayfarerswelcome.render.ImageSource;
import navrelis.wayfarerswelcome.render.ImageCache;
import navrelis.wayfarerswelcome.render.RenderBackend;
import navrelis.wayfarerswelcome.ui.GuiScale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RenderBackend on top of a GuiGraphics: our own GUI scale (GuiScale.pick) applied through the pose, textures read from
 * the jar into DynamicTextures (not the resource manager, which is mid-reload during boot), quads batched per texture.
 * Render thread only.
 */
public final class McBackend implements RenderBackend {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    /** Full images (page pictures, mod icons, the background): past 32 the least recently drawn are closed at a frame's start (ImageCache). */
    private static final ImageCache<Tex> TEXTURES = new ImageCache<>(32, t -> t.texture.close());

    /** Resampled copies, least recently used first; the eldest is closed (GL texture freed) past 48. Closing is only safe once no batched quad uses it. */
    private static final Map<String, Tex> SCALED = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Tex> eldest) {
            if (size() <= 48) return false;
            eldest.getValue().texture.close();
            return true;
        }
    };

    /** Textures made from pixels (text atlases, one per size), least recently used first; the eldest is closed past 64, like SCALED. */
    private static final Map<String, Tex> KEYED = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Tex> eldest) {
            if (size() <= 64) return false;
            eldest.getValue().texture.close();
            return true;
        }
    };

    private record Tex(int id, int width, int height, DynamicTexture texture) implements Texture {}

    private GuiGraphics graphics;
    private int width, height, framebufferHeight;
    private float scale = 1;
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private BufferBuilder buffer;
    private int bufferTexture; // -1 = untextured fills

    /** Starts a frame; every call until end() draws in our GUI pixels. */
    public void begin(GuiGraphics g) {
        Window win = Minecraft.getInstance().getWindow();
        TEXTURES.startFrame();
        graphics = g;
        framebufferHeight = win.getHeight();
        GuiScale.setContentScale(contentScale(win));
        scale = GuiScale.pick(win.getWidth(), win.getHeight());
        width = GuiScale.size(win.getWidth(), scale);
        height = GuiScale.size(win.getHeight(), scale);
        g.flush();
        g.pose().pushPose();
        float k = (float) (scale / win.getGuiScale());
        g.pose().scale(k, k, 1);
        RenderSystem.disableDepthTest();
    }

    /** The window's content scale (the monitor's display scale), 0 if GLFW cannot tell. */
    private static float contentScale(Window win) {
        float[] x = new float[1], y = new float[1];
        GLFW.glfwGetWindowContentScale(win.getWindow(), x, y);
        return x[0];
    }

    public void end() {
        flush();
        if (!scissors.isEmpty()) {
            scissors.clear();
            RenderSystem.disableScissor();
        }
        graphics.pose().popPose();
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics = null;
    }

    /** Minecraft GUI coordinate (as passed to screens) to our GUI coordinate. */
    public double fromMinecraftGui(double v) {
        Window win = Minecraft.getInstance().getWindow();
        return v * win.getGuiScale() / GuiScale.pick(win.getWidth(), win.getHeight());
    }

    /** Window (cursor) coordinate to our GUI coordinate. */
    public static double fromWindow(double v, boolean vertical) {
        Window win = Minecraft.getInstance().getWindow();
        double toFramebuffer = vertical ? (double) win.getHeight() / win.getScreenHeight() : (double) win.getWidth() / win.getScreenWidth();
        return v * toFramebuffer / GuiScale.pick(win.getWidth(), win.getHeight());
    }

    @Override
    public Texture texture(String path) {
        return TEXTURES.get(path, McBackend::read);
    }

    private static Tex read(String path) {
        Tex t = null;
        try (InputStream in = ImageSource.open(path)) {
            if (in != null) {
                NativeImage image = NativeImage.read(in);
                DynamicTexture texture = new DynamicTexture(image); // uploads now, nearest filtering
                t = new Tex(texture.getId(), image.getWidth(), image.getHeight(), texture);
            }
        } catch (Exception e) {
            LOG.warn("Could not load {}: {}", path, e.toString());
        }
        return t;
    }

    @Override
    public Texture texture(String path, int pixelW, int pixelH) {
        if (!(texture(path) instanceof Tex full)) return null;
        if (pixelW == full.width && pixelH == full.height) return full;
        int tw = Math.max(1, pixelW), th = Math.max(1, pixelH);
        String key = path + "@" + tw + "x" + th;
        Tex t = SCALED.get(key);
        if (t != null) return t;
        NativeImage source = full.texture.getPixels();
        if (source == null) return full;
        int[] argb = new int[full.width * full.height];
        for (int y = 0; y < full.height; y++) {
            for (int x = 0; x < full.width; x++) {
                int abgr = source.getPixelRGBA(x, y);
                argb[y * full.width + x] = abgr & 0xFF00FF00 | (abgr & 0xFF) << 16 | abgr >> 16 & 0xFF;
            }
        }
        int[] small = Downscale.resample(argb, full.width, full.height, tw, th);
        t = upload(small, tw, th);
        if (SCALED.size() >= 48) flush(); // quads already batched may still use the one about to be closed
        SCALED.put(key, t);
        return t;
    }

    @Override
    public Texture texture(String key, int w, int h, int[] argb) {
        Tex t = KEYED.get(key);
        if (t != null) return t;
        t = upload(argb, w, h);
        if (KEYED.size() >= 64) flush(); // quads already batched may still use the one about to be closed
        KEYED.put(key, t);
        return t;
    }

    private static Tex upload(int[] argb, int w, int h) {
        NativeImage image = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = argb[y * w + x];
                image.setPixelRGBA(x, y, p & 0xFF00FF00 | (p & 0xFF) << 16 | p >> 16 & 0xFF);
            }
        }
        DynamicTexture texture = new DynamicTexture(image); // uploads now, nearest filtering
        return new Tex(texture.getId(), w, h, texture);
    }

    @Override
    public void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        start(((Tex) t).id);
        Matrix4f m = graphics.pose().last().pose();
        buffer.addVertex(m, x, y, 0).setUv(u0, v0).setColor(argb);
        buffer.addVertex(m, x, y + h, 0).setUv(u0, v1).setColor(argb);
        buffer.addVertex(m, x + w, y + h, 0).setUv(u1, v1).setColor(argb);
        buffer.addVertex(m, x + w, y, 0).setUv(u1, v0).setColor(argb);
    }

    @Override
    public void fill(float x, float y, float w, float h, int argb) {
        start(-1);
        Matrix4f m = graphics.pose().last().pose();
        buffer.addVertex(m, x, y, 0).setColor(argb);
        buffer.addVertex(m, x, y + h, 0).setColor(argb);
        buffer.addVertex(m, x + w, y + h, 0).setColor(argb);
        buffer.addVertex(m, x + w, y, 0).setColor(argb);
    }

    private void start(int texture) {
        if (buffer != null && bufferTexture == texture) return;
        flush();
        bufferTexture = texture;
        buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, texture < 0 ? DefaultVertexFormat.POSITION_COLOR : DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private void flush() {
        if (buffer == null) return;
        MeshData mesh = buffer.build();
        buffer = null;
        if (mesh == null) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        if (bufferTexture < 0) {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
        } else {
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, bufferTexture);
        }
        BufferUploader.drawWithShader(mesh);
    }

    @Override
    public void pushScissor(float x, float y, float w, float h) {
        flush();
        int[] r = {Math.round(x * scale), Math.round(y * scale), Math.round((x + w) * scale), Math.round((y + h) * scale)};
        int[] top = scissors.peek();
        if (top != null) r = new int[] {Math.max(r[0], top[0]), Math.max(r[1], top[1]), Math.min(r[2], top[2]), Math.min(r[3], top[3])};
        scissors.push(r);
        apply(r);
    }

    @Override
    public void popScissor() {
        flush();
        scissors.pop();
        if (scissors.isEmpty()) RenderSystem.disableScissor();
        else apply(scissors.peek());
    }

    private void apply(int[] r) {
        RenderSystem.enableScissor(r[0], framebufferHeight - r[3], Math.max(0, r[2] - r[0]), Math.max(0, r[3] - r[1]));
    }

    @Override
    public int guiWidth() {
        return width;
    }

    @Override
    public int guiHeight() {
        return height;
    }

    @Override
    public float guiScale() {
        return scale;
    }
}
