package navrelis.wayfarerswelcome.ui;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.render.Downscale;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * Software RenderBackend for tests: draws into a framebuffer-sized image with the guide's GUI scale (nearest sampling,
 * scissor, alpha blend) and records layout problems: draws outside the window margin (the background excepted) and
 * draws that do not start and end on whole screen pixels.
 */
final class ImageBackend implements RenderBackend {
    private record Tex(String path, BufferedImage image) implements Texture {
        public int width() {
            return image.getWidth();
        }

        public int height() {
            return image.getHeight();
        }
    }

    final BufferedImage image;
    final int scale, width, height, margin;
    final List<String> problems = new ArrayList<>();
    /** False: only check, do not draw (fast warm-up frames). */
    boolean raster = true;
    private final Map<String, Tex> textures = new HashMap<>();
    private final Map<String, Tex> scaled = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Tex> eldest) {
            return size() > 48;
        }
    };
    private final Deque<int[]> scissors = new ArrayDeque<>();

    ImageBackend(int framebufferWidth, int framebufferHeight, int margin) {
        image = new BufferedImage(framebufferWidth, framebufferHeight, BufferedImage.TYPE_INT_ARGB);
        scale = GuiScale.pick(framebufferWidth, framebufferHeight);
        width = framebufferWidth / scale;
        height = framebufferHeight / scale;
        this.margin = margin;
    }

    /** Seeds a texture that is not on the classpath. */
    void register(String path, BufferedImage img) {
        textures.put(path, new Tex(path, img));
    }

    @Override
    public Texture texture(String path) {
        return textures.computeIfAbsent(path, p -> {
            try (InputStream in = ImageBackend.class.getResourceAsStream(p)) {
                return in == null ? null : new Tex(p, ImageIO.read(in));
            } catch (Exception e) {
                return null;
            }
        });
    }

    @Override
    public Texture texture(String path, int pixelW, int pixelH) {
        if (!(texture(path) instanceof Tex full)) return null;
        if (pixelW >= full.width() && pixelH >= full.height()) return full;
        int tw = Math.max(1, Math.min(pixelW, full.width())), th = Math.max(1, Math.min(pixelH, full.height()));
        return scaled.computeIfAbsent(path + "@" + tw + "x" + th, k -> {
            int[] argb = Downscale.area(full.image.getRGB(0, 0, full.width(), full.height(), null, 0, full.width()), full.width(), full.height(), tw, th);
            BufferedImage out = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
            out.setRGB(0, 0, tw, th, argb, 0, tw);
            return new Tex(path, out);
        });
    }

    @Override
    public void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        Tex tex = (Tex) t;
        draw(tex.path, x, y, w, h, (fx, fy) -> {
            int tx = Math.min(tex.width() - 1, Math.max(0, (int) Math.floor((u0 + fx * (u1 - u0)) * tex.width())));
            int ty = Math.min(tex.height() - 1, Math.max(0, (int) Math.floor((v0 + fy * (v1 - v0)) * tex.height())));
            return multiply(tex.image.getRGB(tx, ty), argb);
        });
    }

    @Override
    public void fill(float x, float y, float w, float h, int argb) {
        draw("fill", x, y, w, h, (fx, fy) -> argb);
    }

    private interface Shader {
        int color(double fx, double fy);
    }

    private void draw(String what, float x, float y, float w, float h, Shader shader) {
        for (float v : new float[] {x, y, x + w, y + h}) {
            if (Math.abs(v * scale - Math.round(v * scale)) > 1e-3) {
                problems.add(what + " not on whole screen pixels: " + x + "," + y + " " + w + "x" + h);
                break;
            }
        }
        int x0 = Math.round(x * scale), y0 = Math.round(y * scale), x1 = Math.round((x + w) * scale), y1 = Math.round((y + h) * scale);
        int cx0 = Math.max(x0, 0), cy0 = Math.max(y0, 0), cx1 = Math.min(x1, image.getWidth()), cy1 = Math.min(y1, image.getHeight());
        int[] sc = scissors.peek();
        if (sc != null) {
            cx0 = Math.max(cx0, sc[0]);
            cy0 = Math.max(cy0, sc[1]);
            cx1 = Math.min(cx1, sc[2]);
            cy1 = Math.min(cy1, sc[3]);
        }
        if (cx0 >= cx1 || cy0 >= cy1) return;
        int m = margin * scale;
        if (!what.endsWith("background.png") && (cx0 < m || cy0 < m || cx1 > width * scale - m || cy1 > height * scale - m)) {
            problems.add(what + " outside the margin: " + x + "," + y + " " + w + "x" + h);
        }
        if (!raster) return;
        for (int py = cy0; py < cy1; py++) {
            for (int px = cx0; px < cx1; px++) {
                int src = shader.color((px + 0.5 - x0) / (x1 - x0), (py + 0.5 - y0) / (y1 - y0));
                image.setRGB(px, py, blend(src, image.getRGB(px, py)));
            }
        }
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
    public void pushScissor(int x, int y, int w, int h) {
        int[] r = {x * scale, y * scale, (x + w) * scale, (y + h) * scale};
        int[] top = scissors.peek();
        if (top != null) r = new int[] {Math.max(r[0], top[0]), Math.max(r[1], top[1]), Math.min(r[2], top[2]), Math.min(r[3], top[3])};
        scissors.push(r);
    }

    @Override
    public void popScissor() {
        scissors.pop();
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
