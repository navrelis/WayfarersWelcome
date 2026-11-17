package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * Drawing helpers of the website look (wiki mode): rounded boxes and pills, hairlines, chevrons, gradients and wrapped text.
 * Edges are cut per screen pixel, so a curve is as smooth as the window allows and every fill stays on whole screen pixels.
 */
final class SiteDraw {
    /** The dark ink of the hero gradient and the ember button's text (the site's --ink and #2a1206). */
    static final int INK = 0xFF090B1A, EMBER_TEXT = 0xFF2A1206, EMBER_HOVER = 0xFFFFAD5C, BRASS_HI = 0xFFFFD852, ACCENT_SOFT = 0xFF2A2546;

    private SiteDraw() {}

    /** A box with rounded corners of radius r (layout px); r >= h / 2 gives a pill. */
    static void rounded(RenderBackend b, float x, float y, float w, float h, float r, int argb) {
        if (w <= 0 || h <= 0 || argb >>> 24 == 0) return;
        float s = b.guiScale();
        int rows = Math.round(Math.min(r, Math.min(w, h) / 2) * s);
        if (rows <= 0) {
            b.fill(x, y, w, h, argb);
            return;
        }
        float rr = rows / (float) s;
        for (int i = 0; i < rows; i++) {
            // the inset of screen row i (from the top), measured at the row's centre
            double dy = rows - i - 0.5;
            float inset = (float) Math.ceil(rows - Math.sqrt(Math.max(0, (double) rows * rows - dy * dy)) - 0.25) / s;
            float row = 1f / s;
            b.fill(x + inset, y + i * row, w - 2 * inset, row, argb);
            b.fill(x + inset, y + h - (i + 1) * row, w - 2 * inset, row, argb);
        }
        b.fill(x, y + rr, w, h - 2 * rr, argb);
    }

    /** A rounded box with a border of one screen pixel (both colours opaque, or the border shows through the fill). */
    static void framed(RenderBackend b, float x, float y, float w, float h, float r, int fill, int border) {
        float px = 1f / b.guiScale();
        rounded(b, x, y, w, h, r, border);
        rounded(b, x + px, y + px, w - 2 * px, h - 2 * px, Math.max(0, r - px), fill);
    }

    /** One screen pixel high or wide line. */
    static void hline(RenderBackend b, float x, float y, float w, int argb) {
        b.fill(x, y, w, 1f / b.guiScale(), argb);
    }

    static void vline(RenderBackend b, float x, float y, float h, int argb) {
        b.fill(x, y, 1f / b.guiScale(), h, argb);
    }

    /** The colour of top drawn over an opaque bottom (straight alpha), opaque. */
    static int over(int top, int bottom) {
        int a = top >>> 24, r = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            int t = (top >>> shift) & 0xFF, d = (bottom >>> shift) & 0xFF;
            r |= ((t * a + d * (255 - a) + 127) / 255) << shift;
        }
        return r;
    }

    /** argb with its alpha multiplied by a (0..1). */
    static int alpha(int argb, float a) {
        return Math.round((argb >>> 24) * Math.max(0, Math.min(1, a))) << 24 | argb & 0xFFFFFF;
    }

    /** A chevron of size (layout px) centred on cx, cy pointing left, right, up or down; strokes like the site's 2px borders. */
    static void chevron(RenderBackend b, float cx, float cy, float size, char dir, int argb) {
        float s = b.guiScale();
        int n = Math.max(2, Math.round(size * s / 2)); // screen pixels per arm
        int t = Math.max(1, Math.round(s * 1.4f)); // the site's 2px chevron borders, drawn as a diagonal of squares
        float px = 1f / s;
        // in screen pixels: the tip half an arm ahead of the centre, arms going back from it
        int ox = Math.round(cx * s), oy = Math.round(cy * s), back = n / 2;
        for (int i = 0; i < n; i++) {
            int along = back - i, side = i; // along the pointing direction, and across it
            for (int sign = -1; sign <= 1; sign += 2) {
                if (i == 0 && sign > 0) continue; // the tip once
                int dx, dy;
                switch (dir) {
                    case 'l' -> { dx = -along; dy = sign * side; }
                    case 'r' -> { dx = along; dy = sign * side; }
                    case 'u' -> { dx = sign * side; dy = -along; }
                    default -> { dx = sign * side; dy = along; }
                }
                b.fill((ox + dx - t / 2) * px, (oy + dy - t / 2) * px, t * px, t * px, argb);
            }
        }
    }

    /** Fills [x, x + w) x [y0, y1) with a vertical gradient from argb at alpha a0 (top) to a1 (bottom), one screen row each. */
    static void vgradient(RenderBackend b, float x, float y0, float w, float y1, int argb, float a0, float a1) {
        float s = b.guiScale();
        int top = Math.round(y0 * s), bottom = Math.round(y1 * s);
        for (int py = top; py < bottom; py++) {
            float f = bottom - top <= 1 ? 0 : (py - top) / (float) (bottom - top - 1);
            b.fill(x, py / (float) s, w, 1f / s, alpha(argb, a0 + (a1 - a0) * f));
        }
    }

    /** Like {@link #vgradient}, along x: alpha a0 at the left to a1 at the right. */
    static void hgradient(RenderBackend b, float x0, float y, float x1, float h, int argb, float a0, float a1) {
        float s = b.guiScale();
        int left = Math.round(x0 * s), right = Math.round(x1 * s);
        // two screen columns per step, and neighbouring steps of the same 8-bit alpha are one fill (a tall fill per column is slow)
        int start = left, run = 0;
        for (int px = left; px < right; px += 2) {
            float f = right - left <= 1 ? 0 : (px - left) / (float) (right - left - 1);
            int c = alpha(argb, a0 + (a1 - a0) * f);
            if (px > left && c != run) {
                b.fill(start / (float) s, y, (px - start) / (float) s, h, run);
                start = px;
            }
            run = c;
        }
        if (start < right) b.fill(start / (float) s, y, (right - start) / (float) s, h, run);
    }

    /** Words of s wrapped to width; a word wider than the width is cut with "..". At most maxLines lines (the last one cut with "..."). */
    static List<String> wrap(Font font, String s, float width, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        String[] words = s.strip().split("\\s+");
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isEmpty()) continue;
            String next = line.isEmpty() ? word : line + " " + word;
            if (font.width(next) <= width || line.isEmpty()) {
                line.setLength(0);
                line.append(font.width(next) <= width ? next : GuideView.fit(font, next, width));
                continue;
            }
            if (lines.size() == maxLines - 1) {
                lines.add(ellipsis(font, line + " " + word, width));
                return lines;
            }
            lines.add(line.toString());
            line.setLength(0);
            line.append(font.width(word) <= width ? word : GuideView.fit(font, word, width));
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

    private static String ellipsis(Font font, String s, float width) {
        if (font.width(s + "...") <= width) return s + "...";
        while (!s.isEmpty() && font.width(s + "...") > width) s = s.substring(0, s.length() - 1);
        return s.stripTrailing() + "...";
    }

    /** Text with its line top at y, the pen snapped to whole screen pixels. */
    static void text(RenderBackend b, Font font, String s, float x, float y, int argb) {
        float sc = b.guiScale();
        font.draw(b, s, Math.round(x * sc) / (float) sc, Math.round(y * sc) / (float) sc, argb);
    }
}
