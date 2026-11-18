import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.TextAttribute;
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
import java.util.zip.Deflater;

/**
 * Bakes the guide's fonts as one high-resolution master atlas per face: the body font (Inter, SIL OFL 1.1) as
 * src/main/resources/wayfarerswelcome/font/body/body.alpha + body.json, and the five Archivo display faces of the site (see
 * DISPLAY) as font/display/<role>.alpha + .json (<face>.alpha: zlib-compressed coverage bytes; metrics in master pixels: em size, ascent,
 * descent, glyph offsets from the pen origin and the baseline, advances, kerning pairs). At run time the guide area-resamples a master
 * to the exact device pixel size it needs (ui/Face.java), with every glyph's pen origin and baseline on a whole device pixel.
 * Advances and kerning are the font's own (its GPOS kerning, through Java2D's HarfBuzz), so text is as wide as in a browser; the body
 * also has the advances of Inter's display optical size, which ui/Face interpolates per size like a browser's font-optical-sizing.
 * Pure Java (JDK only); the static instances come from tools/font/make_inter_instances.py and make_archivo_instances.py.
 *
 * Run from the repository root: java tools/font/BakeBodyFont.java [--check]
 * --check: bakes in memory and fails unless the committed files are byte-identical.
 */
public class BakeBodyFont {
    static final Path SOURCE = Path.of("tools/font/source");
    static final Path OUT = Path.of("src/main/resources/wayfarerswelcome/font");
    /** The body master's em size in pixels: about 3x the site's 17px body at 125 %, so the run-time box filter has detail to work with. */
    static final int BODY_SIZE = 72;
    /** Inter Regular thickened by this stroke (in em; the ink only, advances stay) reads about like a browser's Inter 400 on a dark page. */
    static final double EMBOLDEN = 0.02;
    /** The optical sizes (CSS px) of tools/font/source/Inter-Text.ttf and Inter-Display.ttf. */
    static final int OPSZ_TEXT = 14, OPSZ_DISPLAY = 32;

    /** A display face: file/role name, TTF instance, master em size in pixels, letter spacing in em, uppercase (lowercase letters draw as capitals). */
    record Role(String name, String ttf, int size, double tracking, boolean upper) {}

    static final List<Role> DISPLAY = List.of(
            new Role("title", "Archivo-Title.ttf", 160, -0.005, false),
            new Role("h2", "Archivo-H2.ttf", 112, -0.005, false),
            new Role("h3", "Archivo-H3.ttf", 80, -0.005, false),
            new Role("nav", "Archivo-Nav.ttf", 64, 0, false),
            new Role("label", "Archivo-Label.ttf", 56, 0.16, true));

    public static void main(String[] args) throws Exception {
        boolean check = Arrays.asList(args).contains("--check");
        Font inter = Font.createFont(Font.TRUETYPE_FONT, SOURCE.resolve("Inter-Text.ttf").toFile());
        Font interDisplay = Font.createFont(Font.TRUETYPE_FONT, SOURCE.resolve("Inter-Display.ttf").toFile());
        Map<String, byte[]> files = new LinkedHashMap<>();
        bake(inter, interDisplay, "body/body", BODY_SIZE, EMBOLDEN * BODY_SIZE, false, 0,
                "Inter (SIL OFL 1.1, see OFL.txt) master baked by tools/font/BakeBodyFont.java; opsz " + OPSZ_TEXT + ", the *_display advances at opsz "
                        + OPSZ_DISPLAY, charset(), files);
        files.put("body/OFL.txt", license("OFL-Inter.txt"));
        for (Role r : DISPLAY) {
            Font archivo = Font.createFont(Font.TRUETYPE_FONT, SOURCE.resolve(r.ttf).toFile());
            bake(archivo, null, "display/" + r.name, r.size, 0, r.upper, r.tracking,
                    "Archivo (SIL OFL 1.1, see OFL.txt) " + r.name + " master baked by tools/font/BakeBodyFont.java", displayCharset(), files);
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
        for (String dir : new String[] {"body", "display"}) {
            try (var listing = Files.list(OUT.resolve(dir))) {
                for (Path p : listing.toList()) {
                    if (files.containsKey(dir + "/" + p.getFileName())) continue;
                    if (check) bad.add(p + " (not baked)");
                    else Files.delete(p);
                }
            }
        }
        if (check) {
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
        for (char c : "–—‘’“”•…€".toCharArray()) cs.add(c);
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

    /**
     * One master: em size in pixels, glyph offsets from the pen origin and the baseline, advances, kerning. display (or null): the same
     * font at its display optical size, whose advances go in as adv_display and space_advance_display.
     */
    static void bake(Font face, Font display, String file, int size, double stroke, boolean upper, double tracking, String comment,
            List<Character> chars, Map<String, byte[]> files) throws Exception {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Font f = face.deriveFont((float) size), fd = display == null ? null : display.deriveFont((float) size);
        List<Character> outlines = new ArrayList<>();
        for (char c : chars) outlines.add(upper && f.canDisplay(Character.toUpperCase(c)) ? Character.toUpperCase(c) : c);
        List<Glyph> glyphs = new ArrayList<>();
        for (int i = 0; i < chars.size(); i++) glyphs.add(glyph(f, frc, outlines.get(i), chars.get(i), stroke, size * tracking));
        var lm = f.getLineMetrics("Hg", frc);
        double space = q(advance(f, frc, ' ') + size * tracking);

        // shelf packing in character order, 2 px gap (the run-time box filter reads a pixel past the ink)
        int area = 0;
        for (Glyph g : glyphs) area += (g.w() + 2) * (g.h() + 2);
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
                y += row + 2;
                row = 0;
            }
            pos[i] = new int[] {x, y};
            x += g.w() + 2;
            row = Math.max(row, g.h());
        }
        int height = Math.max(1, y + row);
        byte[] alpha = new byte[width * height];
        for (int i = 0; i < glyphs.size(); i++) {
            BufferedImage im = glyphs.get(i).image;
            if (im == null) continue;
            for (int gy = 0; gy < im.getHeight(); gy++) {
                for (int gx = 0; gx < im.getWidth(); gx++) alpha[(pos[i][1] + gy) * width + pos[i][0] + gx] = (byte) im.getRaster().getSample(gx, gy, 0);
            }
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"_comment\": \"").append(comment).append("; metrics in master pixels, yoff from the baseline\",\n");
        json.append("  \"size\": ").append(size).append(",\n");
        json.append("  \"width\": ").append(width).append(",\n  \"height\": ").append(height).append(",\n");
        json.append("  \"ascent\": ").append(num(q(lm.getAscent()))).append(",\n");
        json.append("  \"descent\": ").append(num(q(lm.getDescent()))).append(",\n");
        json.append("  \"space_advance\": ").append(num(space)).append(",\n");
        if (fd != null) {
            json.append("  \"opsz\": [").append(OPSZ_TEXT).append(", ").append(OPSZ_DISPLAY).append("],\n");
            json.append("  \"space_advance_display\": ").append(num(q(advance(fd, frc, ' ') + size * tracking))).append(",\n");
        }
        json.append("  \"underline_offset\": ").append(num(q(lm.getUnderlineOffset()))).append(",\n");
        json.append("  \"underline_thickness\": ").append(num(q(lm.getUnderlineThickness() + stroke))).append(",\n");
        json.append("  \"glyphs\": {\n");
        for (int i = 0; i < glyphs.size(); i++) {
            Glyph g = glyphs.get(i);
            json.append("    \"").append(escape(g.c)).append("\": {\"x\": ").append(pos[i][0]).append(", \"y\": ").append(pos[i][1])
                    .append(", \"w\": ").append(g.w()).append(", \"h\": ").append(g.h())
                    .append(", \"xoff\": ").append(g.xoff).append(", \"yoff\": ").append(g.yoff).append(", \"adv\": ").append(num(g.adv));
            if (fd != null) json.append(", \"adv_display\": ").append(num(q(advance(fd, frc, outlines.get(i)) + size * tracking)));
            json.append(i + 1 < glyphs.size() ? "},\n" : "}\n");
        }
        json.append("  },\n  \"kerning\": {");
        String sep = "\n";
        for (Map.Entry<String, Double> k : kerning(f, frc, chars, outlines).entrySet()) {
            json.append(sep).append("    \"").append(k.getKey()).append("\": ").append(num(k.getValue()));
            sep = ",\n";
        }
        json.append("\n  }\n}\n");
        files.put(file + ".alpha", deflate(alpha));
        files.put(file + ".json", json.toString().getBytes(StandardCharsets.UTF_8));
    }

    static double advance(Font f, FontRenderContext frc, char c) {
        return f.createGlyphVector(frc, String.valueOf(c)).getGlyphMetrics(0).getAdvance();
    }

    /**
     * The font's kerning between every two characters (drawn as their outline characters): master pixels rounded to 1/64, zero pairs
     * left out; each key is the two characters, JSON-escaped.
     */
    static Map<String, Double> kerning(Font f, FontRenderContext frc, List<Character> chars, List<Character> outlines) {
        Font kf = f.deriveFont(Map.of(TextAttribute.KERNING, TextAttribute.KERNING_ON));
        Map<String, Double> out = new LinkedHashMap<>();
        for (int i = 0; i < chars.size(); i++) {
            for (int j = 0; j < chars.size(); j++) {
                char[] pair = {outlines.get(i), outlines.get(j)};
                double k = q(kf.layoutGlyphVector(frc, pair, 0, 2, Font.LAYOUT_LEFT_TO_RIGHT).getGlyphPosition(1).getX()
                        - f.layoutGlyphVector(frc, pair, 0, 2, Font.LAYOUT_LEFT_TO_RIGHT).getGlyphPosition(1).getX());
                if (k != 0) out.put(escape(chars.get(i)) + escape(chars.get(j)), k);
            }
        }
        return out;
    }

    /** One glyph at a whole-pixel pen origin: coverage image cropped to its ink (null if none), offsets from the pen and the baseline. */
    static Glyph glyph(Font f, FontRenderContext frc, char outlineOf, char c, double stroke, double tracking) {
        GlyphVector gv = f.createGlyphVector(frc, String.valueOf(outlineOf));
        double adv = q(gv.getGlyphMetrics(0).getAdvance() + tracking);
        Shape outline = gv.getOutline(0, 0);
        Area ink = new Area(outline);
        // the stroke grows the outline by stroke/2 on every side, around the same centre: the advance stays the font's
        if (stroke > 0) ink.add(new Area(new BasicStroke((float) stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(outline)));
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

    /** The coverage bytes (row by row), zlib-compressed: java.util.zip reads them in every host, no image decoder needed. */
    static byte[] deflate(byte[] data) {
        Deflater d = new Deflater(Deflater.BEST_COMPRESSION);
        d.setInput(data);
        d.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        while (!d.finished()) out.write(buf, 0, d.deflate(buf));
        d.end();
        return out.toByteArray();
    }

    static byte[] license(String name) throws Exception {
        return Files.readAllBytes(SOURCE.resolve(name));
    }
}
