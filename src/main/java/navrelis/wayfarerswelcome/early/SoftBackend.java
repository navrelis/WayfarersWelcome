package navrelis.wayfarerswelcome.early;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import navrelis.wayfarerswelcome.render.Downscale;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * RenderBackend that draws into an ARGB int array at framebuffer size, for the early window before any OpenGL may exist
 * (shown with {@link Gdi}). Same maths as the tests' image backend: edges at {@code Math.round(v * scale)}, the nearest
 * texel at each pixel centre, tint multiplied per channel, SRC_ALPHA blend, scissor on the same rounded edges.
 */
public final class SoftBackend implements RenderBackend {
    private final Map<String, SoftTexture> textures = new HashMap<>();
    /** Resampled copies, least recently used first; the GC frees evicted ones. */
    private final Map<String, SoftTexture> scaled = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, SoftTexture> eldest) {
            return size() > 48;
        }
    };
    /** Textures made from pixels (text atlases, one per size), least recently used first; the GC frees evicted ones. */
    private final Map<String, SoftTexture> keyed = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, SoftTexture> eldest) {
            return size() > 64;
        }
    };
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private int[] pixels = new int[0];
    private int[] columns = new int[0], rows = new int[0];
    private int width, height, guiWidth, guiHeight;
    private float scale = 1;

    /** Starts a frame: opaque black, the GUI scale for this size, no scissor. */
    public void begin(int framebufferWidth, int framebufferHeight) {
        width = framebufferWidth;
        height = framebufferHeight;
        scale = EarlyConfig.guiScale(width, height);
        guiWidth = EarlyConfig.guiSize(width, scale);
        guiHeight = EarlyConfig.guiSize(height, scale);
        if (pixels.length != width * height) pixels = new int[width * height];
        if (columns.length < width) columns = new int[width];
        if (rows.length < height) rows = new int[height];
        Arrays.fill(pixels, 0xFF000000);
        scissors.clear();
    }

    /** The frame, row by row, top row first. */
    public int[] pixels() {
        return pixels;
    }

    @Override
    public Texture texture(String classpathPath) {
        if (textures.containsKey(classpathPath)) return textures.get(classpathPath);
        SoftTexture t = null;
        try (InputStream in = SoftBackend.class.getResourceAsStream(classpathPath)) {
            if (in != null) t = decode(in.readAllBytes());
        } catch (Exception e) {
            t = null;
        }
        textures.put(classpathPath, t);
        return t;
    }

    @Override
    public Texture texture(String classpathPath, int pixelW, int pixelH) {
        if (!(texture(classpathPath) instanceof SoftTexture full)) return null;
        if (pixelW == full.width && pixelH == full.height) return full;
        int tw = Math.max(1, pixelW), th = Math.max(1, pixelH);
        return scaled.computeIfAbsent(classpathPath + "@" + tw + "x" + th, k -> new SoftTexture(tw, th, Downscale.resample(full.argb, full.width, full.height, tw, th)));
    }

    @Override
    public Texture texture(String key, int w, int h, int[] argb) {
        return keyed.computeIfAbsent(key, k -> new SoftTexture(w, h, argb));
    }

    private static SoftTexture decode(byte[] png) {
        ByteBuffer encoded = MemoryUtil.memAlloc(png.length).put(png).flip();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            ByteBuffer rgba = STBImage.stbi_load_from_memory(encoded, w, h, c, 4);
            if (rgba == null) return null;
            try {
                int[] argb = new int[w.get(0) * h.get(0)];
                for (int i = 0; i < argb.length; i++) {
                    int r = rgba.get(4 * i) & 0xFF, g = rgba.get(4 * i + 1) & 0xFF, b = rgba.get(4 * i + 2) & 0xFF, a = rgba.get(4 * i + 3) & 0xFF;
                    argb[i] = a << 24 | r << 16 | g << 8 | b;
                }
                return new SoftTexture(w.get(0), h.get(0), argb);
            } finally {
                STBImage.stbi_image_free(rgba);
            }
        } finally {
            MemoryUtil.memFree(encoded);
        }
    }

    @Override
    public void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        if (!(t instanceof SoftTexture tex)) return;
        int x0 = Math.round(x * scale), y0 = Math.round(y * scale), x1 = Math.round((x + w) * scale), y1 = Math.round((y + h) * scale);
        int[] clip = clip(x0, y0, x1, y1);
        if (clip == null) return;
        for (int px = clip[0]; px < clip[2]; px++) {
            double fx = (px + 0.5 - x0) / (x1 - x0);
            columns[px] = Math.min(tex.width - 1, Math.max(0, (int) Math.floor((u0 + fx * (u1 - u0)) * tex.width)));
        }
        for (int py = clip[1]; py < clip[3]; py++) {
            double fy = (py + 0.5 - y0) / (y1 - y0);
            rows[py] = Math.min(tex.height - 1, Math.max(0, (int) Math.floor((v0 + fy * (v1 - v0)) * tex.height)));
        }
        boolean tinted = argb != 0xFFFFFFFF;
        for (int py = clip[1]; py < clip[3]; py++) {
            int src = rows[py] * tex.width, dst = py * width;
            for (int px = clip[0]; px < clip[2]; px++) {
                int c = tex.argb[src + columns[px]];
                if (tinted) c = multiply(c, argb);
                pixels[dst + px] = blend(c, pixels[dst + px]);
            }
        }
    }

    @Override
    public void fill(float x, float y, float w, float h, int argb) {
        int[] clip = clip(Math.round(x * scale), Math.round(y * scale), Math.round((x + w) * scale), Math.round((y + h) * scale));
        if (clip == null || argb >>> 24 == 0) return;
        if (argb >>> 24 == 255) {
            for (int py = clip[1]; py < clip[3]; py++) java.util.Arrays.fill(pixels, py * width + clip[0], py * width + clip[2], argb);
            return;
        }
        // the same arithmetic as blend(), with the source's part hoisted out of the pixel loop
        int a = argb >>> 24, ia = 255 - a, sr = ((argb >>> 16) & 0xFF) * a, sg = ((argb >>> 8) & 0xFF) * a, sb = (argb & 0xFF) * a;
        for (int py = clip[1]; py < clip[3]; py++) {
            int dst = py * width;
            for (int px = clip[0]; px < clip[2]; px++) {
                int d = pixels[dst + px];
                pixels[dst + px] = 0xFF000000 | ((sr + ((d >>> 16) & 0xFF) * ia) / 255) << 16 | ((sg + ((d >>> 8) & 0xFF) * ia) / 255) << 8
                        | (sb + (d & 0xFF) * ia) / 255;
            }
        }
    }

    /** The screen pixel rectangle {x0, y0, x1, y1} inside the frame and the scissor, or null if empty. */
    private int[] clip(int x0, int y0, int x1, int y1) {
        int cx0 = Math.max(x0, 0), cy0 = Math.max(y0, 0), cx1 = Math.min(x1, width), cy1 = Math.min(y1, height);
        int[] sc = scissors.peek();
        if (sc != null) {
            cx0 = Math.max(cx0, sc[0]);
            cy0 = Math.max(cy0, sc[1]);
            cx1 = Math.min(cx1, sc[2]);
            cy1 = Math.min(cy1, sc[3]);
        }
        return cx0 >= cx1 || cy0 >= cy1 ? null : new int[] {cx0, cy0, cx1, cy1};
    }

    private static int multiply(int a, int b) {
        int r = 0;
        for (int shift = 0; shift < 32; shift += 8) r |= (((a >>> shift) & 0xFF) * ((b >>> shift) & 0xFF) / 255) << shift;
        return r;
    }

    private static int blend(int src, int dst) {
        int a = src >>> 24;
        if (a == 255) return src;
        if (a == 0) return dst;
        int r = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            int s = (src >>> shift) & 0xFF, d = (dst >>> shift) & 0xFF;
            r |= ((s * a + d * (255 - a)) / 255) << shift;
        }
        return r;
    }

    @Override
    public void pushScissor(float x, float y, float w, float h) {
        int[] r = {Math.round(x * scale), Math.round(y * scale), Math.round((x + w) * scale), Math.round((y + h) * scale)};
        int[] top = scissors.peek();
        if (top != null) r = new int[] {Math.max(r[0], top[0]), Math.max(r[1], top[1]), Math.min(r[2], top[2]), Math.min(r[3], top[3])};
        scissors.push(r);
    }

    @Override
    public void popScissor() {
        if (!scissors.isEmpty()) scissors.pop();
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

    private record SoftTexture(int width, int height, int[] argb) implements Texture {}
}
