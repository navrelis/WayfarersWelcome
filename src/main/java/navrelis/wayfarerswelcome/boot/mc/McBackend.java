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
import java.util.HashMap;
import java.util.Map;
import navrelis.wayfarerswelcome.render.RenderBackend;
import navrelis.wayfarerswelcome.ui.GuiScale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RenderBackend on top of a GuiGraphics: our own GUI scale (GuiScale.pick) applied through the pose, textures read from
 * the jar into DynamicTextures (not the resource manager, which is mid-reload during boot), quads batched per texture.
 * Render thread only.
 */
public final class McBackend implements RenderBackend {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final Map<String, Tex> TEXTURES = new HashMap<>();

    private record Tex(int id, int width, int height, DynamicTexture texture) implements Texture {}

    private GuiGraphics graphics;
    private int scale, width, height, framebufferHeight;
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private BufferBuilder buffer;
    private int bufferTexture; // -1 = untextured fills

    /** Starts a frame; every call until end() draws in our GUI pixels. */
    public void begin(GuiGraphics g) {
        Window win = Minecraft.getInstance().getWindow();
        graphics = g;
        framebufferHeight = win.getHeight();
        scale = GuiScale.pick(win.getWidth(), win.getHeight());
        width = win.getWidth() / scale;
        height = win.getHeight() / scale;
        g.flush();
        g.pose().pushPose();
        float k = (float) (scale / win.getGuiScale());
        g.pose().scale(k, k, 1);
        RenderSystem.disableDepthTest();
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
        if (TEXTURES.containsKey(path)) return TEXTURES.get(path);
        Tex t = null;
        try (InputStream in = McBackend.class.getResourceAsStream(path)) {
            if (in != null) {
                NativeImage image = NativeImage.read(in);
                DynamicTexture texture = new DynamicTexture(image); // uploads now, nearest filtering
                t = new Tex(texture.getId(), image.getWidth(), image.getHeight(), texture);
            }
        } catch (Exception e) {
            LOG.warn("Could not load {}: {}", path, e.toString());
        }
        TEXTURES.put(path, t);
        return t;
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
    public void pushScissor(int x, int y, int w, int h) {
        flush();
        int[] r = {x * scale, y * scale, (x + w) * scale, (y + h) * scale};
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
    public int guiScale() {
        return scale;
    }
}
