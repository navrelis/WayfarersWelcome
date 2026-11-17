import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Bakes the guide's body font (Inter, SIL OFL 1.1) into one antialiased atlas per screen scale 2..10:
 * src/main/resources/wayfarerswelcome/font/body/body_<s>.png (white glyphs, alpha = coverage) + body_<s>.json (metrics in
 * screen pixels at that scale). Pure Java (JDK only): glyph outlines from the TTF, filled with Java2D's antialiasing at a
 * whole-pixel origin, so every glyph is drawn 1:1 with screen pixels. Scale 1 uses the pixel font (too small for Inter).
 *
 * It also bakes the five Archivo display faces of the wiki (the website's headings, see DISPLAY): font/display/<role>_<s>.png
 * + .json, same format, from the static instances tools/font/source/Archivo-*.ttf (tools/font/make_archivo_instances.py).
 *
 * Run from the repository root: java tools/font/BakeBodyFont.java [--check]
 * --check: bakes in memory and fails unless the committed files are byte-identical.
 */
public class BakeBodyFont {
    static final Path SOURCE = Path.of("tools/font/source");
    static final Path OUT = Path.of("src/main/resources/wayfarerswelcome/font");
    static final int MIN_SCALE = 2, MAX_SCALE = 10;
    /** Display faces are baked up to here (their atlases are big); above, the largest is scaled up like the body face above 10. */
    static final int DISPLAY_MAX_SCALE = 6;
    /** A GUI line is 12 GUI pixels (PageLayout.LINE). */
    static final int LINE = 12;
    /** x-height in screen pixels per GUI scale: a whole number of pixels, about 5.2 GUI pixels (the pixel font has 5). */
    static final double X_HEIGHT_PER_SCALE = 5.2;
    /** Inter Regular thickened by this stroke (in em) reads about like Inter Medium: steadier on the parchment. */
    static final double EMBOLDEN = 0.02;

    /**
     * A display role: file/role name, TTF instance, size relative to the body face, line height relative to its size,
     * letter spacing in em, uppercase (lowercase letters draw as capitals, so the face needs no extra drawing code).
     */
    record Role(String name, String ttf, double size, double line, double tracking, boolean upper) {}

    static final List<Role> DISPLAY = List.of(
            new Role("title", "Archivo-Title.ttf", 2.8, 1.12, 0, false),
            new Role("h2", "Archivo-H2.ttf", 1.6, 1.18, 0, false),
            new Role("h3", "Archivo-H3.ttf", 1.2, 1.25, 0, false),
            new Role("nav", "Archivo-Nav.ttf", 0.9, 1.35, 0.01, false),
            new Role("label", "Archivo-Label.ttf", 0.7, 1.45, 0.12, true));

    public static void main(String[] args) throws Exception {
        boolean check = Arrays.asList(args).contains("--check");
        Font inter = Font.createFont(Font.TRUETYPE_FONT, SOURCE.resolve("Inter-VF.ttf").toFile());
        Map<String, byte[]> files = new LinkedHashMap<>();
        for (int s = MIN_SCALE; s <= MAX_SCALE; s++) bake(inter, s, files);
        files.put("body/OFL.txt", license("OFL-Inter.txt"));
        for (Role r : DISPLAY) {
            Font archivo = Font.createFont(Font.TRUETYPE_FONT, SOURCE.resolve(r.ttf).toFile());
            for (int s = MIN_SCALE; s <= DISPLAY_MAX_SCALE; s++) bakeDisplay(inter, archivo, r, s, files);
        }
        files.put("display/OFL.txt", license("OFL-Archivo.txt"));
        List<String> bad = new ArrayList<>();
        for (Map.Entry<String, byte[]> f : files.entrySet()) {
            Path p = OUT.resolve(f.getKey());
            if (check) {
                if (!Files.exists(p) || !Arrays.equals(Files.readAllBytes(p), f.getValue())) bad.add(p.toString());
            } else {
                Files.createDirectories(p.getParent());
                Files.write(p, f.getValue());
            }
        }
        if (check) {
            for (String dir : new String[] {"body", "display"}) {
                try (var listing = Files.list(OUT.resolve(dir))) {
                    listing.map(p -> dir + "/" + p.getFileName()).filter(n -> !files.containsKey(n)).forEach(n -> bad.add(OUT.resolve(n) + " (not baked)"));
                }
            }
            if (!bad.isEmpty()) {
                System.err.println("Out of date, run java tools/font/BakeBodyFont.java:\n  " + String.join("\n  ", bad));
                System.exit(1);
            }
            System.out.println("OK: " + files.size() + " files up to date");
        } else {
            System.out.println("Wrote " + files.size() + " files to " + OUT);
        }
    }

    /** The characters of the pixel font: ASCII, Latin-1 and the punctuation Markdown pages use. */
    static List<Character> charset() {
        List<Character> cs = new ArrayList<>();
        for (char c = 0x21; c <= 0x7E; c++) cs.add(c);
        for (char c = 0xA0; c <= 0xFF; c++) cs.add(c);
        for (char c : "\u2013\u2014\u2018\u2019\u201C\u201D\u2022\u2026\u20AC".toCharArray()) cs.add(c);
        return cs;
    }

    /** Headings need letters and punctuation only: no Latin-1 symbols (keeps the atlases small). */
    static List<Character> displayCharset() {
        List<Character> cs = new ArrayList<>();
        for (char c : charset()) if (c < 0x80 || c == 0xA0 || c >= 0xC0 && c != 0xD7 && c != 0xF7 || c > 0xFF) cs.add(c);
        return cs;
    }

    record Glyph(char c, BufferedImage image, int xoff, int yoff, double adv) {
        int w() {
            return image == null ? 0 : image.getWidth();
        }

        int h() {
            return image == null ? 0 : image.getHeight();
        }
    }

    /** The body face's size in pixels at a GUI scale. */
    static float bodySize(Font inter, int scale) {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        double xHeightEm = inter.deriveFont(1000f).createGlyphVector(frc, "x").getVisualBounds().getHeight() / 1000;
        return (float) (Math.floor(X_HEIGHT_PER_SCALE * scale) / xHeightEm);
    }

    static void bake(Font inter, int scale, Map<String, byte[]> files) throws Exception {
        float size = bodySize(inter, scale);
        bake(inter, "body/body_" + scale, scale, size, EMBOLDEN * size, LINE * scale, false, 0,
                "Inter (SIL OFL 1.1, see OFL.txt) baked by tools/font/BakeBodyFont.java", charset(), files);
    }

    /** One Archivo role at a GUI scale: size relative to the body face, whole GUI pixels of line height. */
    static void bakeDisplay(Font inter, Font archivo, Role r, int scale, Map<String, byte[]> files) throws Exception {
        float size = (float) (bodySize(inter, scale) * r.size);
        int lineH = (int) Math.ceil(size * r.line / scale) * scale;
        bake(archivo, "display/" + r.name + "_" + scale, scale, size, 0, lineH, r.upper, r.tracking,
                "Archivo (SIL OFL 1.1, see OFL.txt) " + r.name + " face baked by tools/font/BakeBodyFont.java", displayCharset(), files);
    }

    static void bake(Font face, String file, int scale, float size, double stroke, int lineH, boolean upper, double tracking, String comment, List<Character> chars,
            Map<String, byte[]> files) throws Exception {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Font f = face.deriveFont(size);
        double capH = f.createGlyphVector(frc, "H").getVisualBounds().getHeight();
        double descH = f.createGlyphVector(frc, "g").getVisualBounds().getMaxY();
        List<Glyph> glyphs = new ArrayList<>();
        for (char c : chars) glyphs.add(glyph(f, frc, upper && f.canDisplay(Character.toUpperCase(c)) ? Character.toUpperCase(c) : c, c, stroke, size * tracking));
        // capitals and descenders centred in the line, then lowered until no glyph (brackets, accents) starts above the
        // line top, as far as its bottom stays in the line: the guide's scissors cut at line tops
        int baseline = (int) Math.round((lineH + capH - descH) / 2);
        int top = Integer.MAX_VALUE, bottom = Integer.MIN_VALUE;
        for (Glyph g : glyphs) {
            if (g.image == null) continue;
            top = Math.min(top, baseline + g.yoff);
            bottom = Math.max(bottom, baseline + g.yoff + g.h());
        }
        if (top < 0) baseline += Math.max(0, Math.min(-top, lineH - bottom));
        var lm = f.getLineMetrics("Hg", frc);
        int ulThickness = Math.max(1, (int) Math.round(lm.getUnderlineThickness() + stroke));
        int ulOffset = Math.min(baseline + (int) Math.round(lm.getUnderlineOffset()), lineH - ulThickness);
        double space = q(f.createGlyphVector(frc, " ").getGlyphMetrics(0).getAdvance() + stroke + size * tracking);

        // shelf packing in character order, 1 px gap
        int area = 0;
        for (Glyph g : glyphs) area += (g.w() + 1) * (g.h() + 1);
        int width = Integer.highestOneBit((int) Math.ceil(Math.sqrt(area * 1.2)) - 1) << 1;
        int[][] pos = new int[glyphs.size()][];
        int x = 0, y = 0, row = 0;
        for (int i = 0; i < glyphs.size(); i++) {
            Glyph g = glyphs.get(i);
            if (g.image == null) {
                pos[i] = new int[] {0, 0};
                continue;
            }
            if (x + g.w() > width) {
                x = 0;
                y += row + 1;
                row = 0;
            }
            pos[i] = new int[] {x, y};
            x += g.w() + 1;
            row = Math.max(row, g.h());
        }
        BufferedImage atlas = new BufferedImage(width, Math.max(1, y + row), BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < glyphs.size(); i++) {
            BufferedImage im = glyphs.get(i).image;
            if (im == null) continue;
            for (int gy = 0; gy < im.getHeight(); gy++) {
                for (int gx = 0; gx < im.getWidth(); gx++) {
                    int a = im.getRaster().getSample(gx, gy, 0);
                    atlas.setRGB(pos[i][0] + gx, pos[i][1] + gy, a << 24 | 0xFFFFFF);
                }
            }
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"_comment\": \"").append(comment).append("; metrics in screen pixels at GUI scale ").append(scale).append("\",\n");
        json.append("  \"scale\": ").append(scale).append(",\n");
        json.append("  \"size\": ").append(num(q(size))).append(",\n");
        json.append("  \"line_height\": ").append(lineH).append(",\n");
        json.append("  \"ascent\": ").append(baseline).append(",\n");
        json.append("  \"space_advance\": ").append(num(space)).append(",\n");
        json.append("  \"underline_offset\": ").append(ulOffset).append(",\n");
        json.append("  \"underline_thickness\": ").append(ulThickness).append(",\n");
        json.append("  \"glyphs\": {\n");
        for (int i = 0; i < glyphs.size(); i++) {
            Glyph g = glyphs.get(i);
            json.append("    \"").append(escape(g.c)).append("\": {\"x\": ").append(pos[i][0]).append(", \"y\": ").append(pos[i][1])
                    .append(", \"w\": ").append(g.w()).append(", \"h\": ").append(g.h())
                    .append(", \"xoff\": ").append(g.xoff).append(", \"yoff\": ").append(g.image == null ? 0 : baseline + g.yoff).append(", \"adv\": ").append(num(g.adv))
                    .append(i + 1 < glyphs.size() ? "},\n" : "}\n");
        }
        json.append("  }\n}\n");
        files.put(file + ".png", png(atlas));
        files.put(file + ".json", json.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** One glyph at a whole-pixel pen origin: coverage image cropped to its ink (null if none), offsets from the pen and the baseline. */
    static Glyph glyph(Font f, FontRenderContext frc, char outlineOf, char c, double stroke, double tracking) {
        GlyphVector gv = f.createGlyphVector(frc, String.valueOf(outlineOf));
        double adv = q(gv.getGlyphMetrics(0).getAdvance() + stroke + tracking);
        Shape outline = gv.getOutline(0, 0);
        Area ink = new Area(outline);
        if (stroke > 0) ink.add(new Area(new BasicStroke((float) stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(outline)));
        // the stroke grows the glyph by stroke/2 on the left: shift right so the left side bearing stays
        ink.transform(AffineTransform.getTranslateInstance(stroke / 2, 0));
        Rectangle2D r = ink.getBounds2D();
        if (r.isEmpty()) return new Glyph(c, null, 0, 0, adv);
        int x0 = (int) Math.floor(r.getMinX()), y0 = (int) Math.floor(r.getMinY());
        int w = (int) Math.ceil(r.getMaxX()) - x0, h = (int) Math.ceil(r.getMaxY()) - y0;
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        g.translate(-x0, -y0);
        g.fill(ink);
        g.dispose();
        return trim(c, im, x0, y0, adv);
    }

    /** Crops rows and columns without any coverage. */
    static Glyph trim(char c, BufferedImage im, int xoff, int yoff, double adv) {
        int minX = im.getWidth(), minY = im.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < im.getHeight(); y++) {
            for (int x = 0; x < im.getWidth(); x++) {
                if (im.getRaster().getSample(x, y, 0) == 0) continue;
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }
        }
        if (maxX < 0) return new Glyph(c, null, 0, 0, adv);
        return new Glyph(c, im.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1), xoff + minX, yoff + minY, adv);
    }

    /** Rounds to 1/64 pixel, so advances add up exactly in floats. */
    static double q(double v) {
        return Math.round(v * 64) / 64.0;
    }

    static String num(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    static String escape(char c) {
        if (c == '"' || c == '\\') return "\\" + c;
        if (c < 0x20 || c > 0x7E) return String.format("\\u%04X", (int) c);
        return String.valueOf(c);
    }

    static byte[] png(BufferedImage im) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(im, "png", out);
        return out.toByteArray();
    }

    static byte[] license(String name) throws Exception {
        return Files.readAllBytes(SOURCE.resolve(name));
    }
}
