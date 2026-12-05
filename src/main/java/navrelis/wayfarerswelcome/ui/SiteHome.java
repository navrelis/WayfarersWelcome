package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSite;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The website's home page (index.html): the hero photo with the logo, pitch and buttons, the numbers ledger, and the trail of
 * beats (text beside a screenshot, the plate, the trailer poster) down a dotted line. CSS px from style.css; the media
 * queries at 860, 720 and 520 px change it the way the site's do. The trailer is a poster that opens the video in the
 * browser (a link hit). Document coordinates start at y 0 under the header.
 */
final class SiteHome extends SiteBlock {
    private static final int WHITE = 0xFFFFFFFF;

    private final WikiSite.Home home;
    private float scale;
    /** The window width the page is laid out for (CSS px): the headings' size follows it. */
    private int windowW;

    SiteHome(WikiSite.Home home) {
        this.home = home;
    }

    /** Lays the page out for a window width, the height of the view under the header and a device scale; bottom is the page's end. */
    void arrange(int w, int viewH, float s) {
        parts.clear();
        hits.clear();
        scale = s;
        windowW = w;
        boolean narrow = w <= 860, phone = w <= 720, tiny = w <= 520;
        int gutter = narrow ? 20 : 24;
        int y = hero(w, viewH, phone, gutter);
        y = numbers(w, y, phone, narrow, gutter);
        y = trail(w, y, narrow, tiny, gutter);
        bottom = y;
    }

    private Font display(Assets.Display role, float size) {
        return Assets.get().display(role, size, scale);
    }

    private Font body(float size, float line) {
        return Assets.get().body(size, size * line, scale);
    }

    // ---------------------------------------------------------------- hero

    private int hero(int w, int viewH, boolean phone, int gutter) {
        WikiSite.Hero hr = home.hero();
        float vh = viewH + SiteHeader.H;
        int min = phone ? 0 : (int) Math.min(0.88f * vh, 880);
        int innerW = Math.min(820, w - 2 * gutter);
        WikiIndex.Image logo = hr.logo();
        float logoW = Math.min(660, 0.88f * w);
        int logoH = logo == null || logo.w() <= 0 ? 0 : Math.round(logoW * logo.h() / logo.w());
        float ps = clamp(19.2f, 16 + 0.009f * w, 25.6f);
        Font pitchF = body(ps, 1.4f), btnF = display(Assets.Display.NAV, 17.28f), noteF = body(11.84f, 1.2f), installF = body(17, Assets.BODY_LINE),
                metaF = display(Assets.Display.LABEL, 12.48f), creditF = body(11.52f, 1.4f);
        List<String> pitch = SiteDraw.wrap(pitchF, hr.pitch(), Math.min(innerW, pitchF.width("0") * 30), 4);
        String l1 = hr.primary().label(), l2 = hr.secondary().label(), note = hr.secondaryNote();
        int stackH = 12 + btnF.lineHeight + (note.isEmpty() ? 0 : 2 + noteF.lineHeight) + 12 + 3;
        float b1w = btnF.width(l1) + 52 + 3, b2w = Math.max(btnF.width(l2), note.isEmpty() ? 0 : noteF.width(note)) + 52 + 3;
        float b1h = Math.max(54, 12 + btnF.lineHeight + 12 + 3), b2h = Math.max(54, stackH);
        boolean column = phone || b1w + 14 + b2w > innerW;
        float actionsH;
        if (phone) {
            b1w = b2w = Math.min(340, innerW);
            actionsH = b1h + 14 + b2h;
        } else if (column) {
            actionsH = b1h + 14 + b2h;
        } else {
            b1h = b2h = Math.max(b1h, b2h);
            actionsH = b1h;
        }
        float installW = installF.width(hr.install().label()) + 12;
        int installH = 10 + installF.lineHeight + 10;
        List<List<String>> meta = metaLines(metaF, hr.meta(), innerW);
        float content = logoH + 26 + pitch.size() * pitchF.lineHeight + 30 + actionsH + 18 + installH + (meta.isEmpty() ? 0 : 6 + meta.size() * metaF.lineHeight);
        int padTop = phone ? 64 : 72, padBottom = phone ? 72 : 96;
        int heroH = (int) Math.max(min, padTop + content + padBottom);
        float top = padTop + (heroH - padTop - padBottom - content) / 2f;
        float cx = w / 2f;

        float logoY = top, pitchY = logoY + logoH + 26, actionsY = pitchY + pitch.size() * pitchF.lineHeight + 30, installY = actionsY + actionsH + 18,
                metaY = installY + installH + 6;
        float x1, x2, y1, y2;
        if (column) {
            x1 = cx - b1w / 2;
            x2 = cx - b2w / 2;
            y1 = actionsY;
            y2 = actionsY + b1h + 14;
        } else {
            float total = b1w + 14 + b2w;
            x1 = cx - total / 2;
            x2 = x1 + b1w + 14;
            y1 = y2 = actionsY;
        }
        final float fb1w = b1w, fb2w = b2w, fb1h = b1h, fb2h = b2h;
        link(hr.primary().target(), x1, y1, fb1w, fb1h);
        link(hr.secondary().target(), x2, y2, fb2w, fb2h);
        link(hr.install().target(), cx - installW / 2, installY, installW, installH);
        part(0, heroH, (b, oy) -> {
            heroBackdrop(b, oy, w, heroH, hr.image());
            if (logo != null) image(b, logo, cx - logoW / 2, oy + logoY, logoW, logoH, 0, theme.background(), WHITE, 0.5f, 0.5f);
            float ly = oy + pitchY;
            for (String line : pitch) {
                SiteDraw.text(b, pitchF, line, centred(0, w, pitchF.width(line)), ly, theme.heading());
                ly += pitchF.lineHeight;
            }
            // the ember button: an inset 3px shade at the bottom
            boolean hot1 = hot(x1, y1, fb1w, fb1h);
            int ember = hot1 ? theme.emberHover() : theme.ember();
            SiteDraw.rounded(b, x1, oy + y1, fb1w, fb1h, 10, SiteDraw.over(WikiTheme.alpha(theme.emberShade(), 0x73), ember));
            SiteDraw.rounded(b, x1, oy + y1, fb1w, fb1h - 3, 10, ember);
            btnF.drawCentred(b, l1, x1, oy + y1, fb1w, fb1h - 3, theme.emberText(), false);
            // the ghost button over the photo
            boolean hot2 = hot(x2, y2, fb2w, fb2h);
            SiteDraw.rounded(b, x2, oy + y2, fb2w, fb2h, 10, hot2 ? WikiTheme.alpha(theme.ink(), 0x99) : WikiTheme.alpha(theme.ink(), 0x61));
            outline(b, x2, oy + y2, fb2w, fb2h, 10, 1.5f, hot2 ? theme.accentHi() : WikiTheme.alpha(theme.heading(), 0x8C));
            int block = btnF.lineHeight + (note.isEmpty() ? 0 : 2 + noteF.lineHeight);
            float ty = oy + y2 + (fb2h - block) / 2f;
            SiteDraw.text(b, btnF, l2, centred(x2, fb2w, btnF.width(l2)), ty, WHITE);
            if (!note.isEmpty()) SiteDraw.text(b, noteF, note, centred(x2, fb2w, noteF.width(note)), ty + btnF.lineHeight + 2, 0xE0FFFFFF);
            // the install link, underlined, and the meta line
            boolean hot3 = hot(cx - installW / 2, installY, installW, installH);
            String install = hr.install().label();
            float ix = cx - installF.width(install) / 2, iy = oy + installY + 10;
            SiteDraw.text(b, installF, install, ix, iy, hot3 ? WHITE : theme.heading());
            underline(b, installF, ix, iy, installF.width(install), hot3 ? WHITE : theme.heading());
            float my = oy + metaY;
            for (List<String> line : meta) {
                float mx = centred(0, w, metaWidth(metaF, line));
                for (int i = 0; i < line.size(); i++) {
                    if (i > 0) {
                        b.fill(mx + META_GAP / 2 - 1.25f, my + metaF.lineHeight / 2f - 1.25f, 2.5f, 2.5f, WikiTheme.alpha(theme.heading(), 0xE6));
                        mx += META_GAP;
                    }
                    SiteDraw.text(b, metaF, line.get(i), mx, my, WikiTheme.alpha(theme.heading(), 0xE6));
                    mx += metaF.width(line.get(i));
                }
                my += metaF.lineHeight;
            }
            if (!phone && !hr.credit().isEmpty()) {
                SiteDraw.text(b, creditF, hr.credit(), w - 16 - creditF.width(hr.credit()), oy + heroH - 12 - creditF.lineHeight, WikiTheme.alpha(theme.heading(), 0x8C));
            }
        });
        return heroH;
    }

    /** The meta line's parts are separated by middle dots (a glyph the label face has not): a drawn dot in this much room. */
    private static final float META_GAP = 16;

    /** The meta text split at its dots and flowed into lines of at most width. */
    private static List<List<String>> metaLines(Font f, String text, float width) {
        List<List<String>> lines = new ArrayList<>();
        List<String> line = new ArrayList<>();
        for (String part : text.split("\\s*\\u00B7\\s*")) {
            if (part.isBlank()) continue;
            if (!line.isEmpty() && metaWidth(f, line) + META_GAP + f.width(part) > width) {
                lines.add(line);
                line = new ArrayList<>();
            }
            line.add(part.strip());
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }

    private static float metaWidth(Font f, List<String> line) {
        float w = META_GAP * (line.size() - 1);
        for (String part : line) w += f.width(part);
        return w;
    }

    /** The photo (cover, 50% 62%), the site's two overlays and the glow of the dark centre. */
    private void heroBackdrop(RenderBackend b, int oy, int w, int h, WikiIndex.Image photo) {
        b.fill(0, oy, w, h, theme.ink());
        image(b, photo, 0, oy, w, h, 0, theme.ink(), WHITE, 0.5f, 0.62f);
        SiteDraw.vgradient(b, 0, oy, w, oy + h * 0.38f, theme.ink(), 0.35f, 0);
        SiteDraw.vgradient(b, 0, oy + h * 0.38f, w, oy + h * 0.70f, theme.ink(), 0, 0.2f);
        SiteDraw.vgradient(b, 0, oy + h * 0.70f, w, oy + h, theme.ink(), 0.2f, 1);
        // radial-gradient(ellipse 60% 50% at 50% 45%, rgba(ink, .5), transparent 72%): the ellipse is proportional to the box, so one baked texture serves every size
        RenderBackend.Texture glow = b.texture("wayfarerswelcome:site-home-glow-" + Integer.toHexString(theme.ink()), GLOW_W, GLOW_H, glow(theme.ink()));
        if (glow != null) b.blit(glow, 0, oy, w, h, 0, 0, 1, 1, 0xFFFFFFFF);
    }

    private static final int GLOW_W = 768, GLOW_H = 432;
    private static int[] glowPixels;
    private static int glowInk;

    /** The glow per pixel (ink, alpha .5 in the middle falling linearly to 0 at 72% of the ellipse) with a little noise against the 8-bit steps; baked once per ink. */
    private static int[] glow(int ink) {
        if (glowPixels != null && glowInk == ink) return glowPixels;
        int[] px = new int[GLOW_W * GLOW_H];
        float cx = GLOW_W / 2f, cy = GLOW_H * 0.45f, rx = 0.6f * GLOW_W * 0.72f, ry = 0.5f * GLOW_H * 0.72f;
        for (int y = 0; y < GLOW_H; y++) {
            float ey = (y + 0.5f - cy) / ry;
            for (int x = 0; x < GLOW_W; x++) {
                float ex = (x + 0.5f - cx) / rx, d = (float) Math.sqrt(ex * ex + ey * ey);
                if (d >= 1) continue;
                float noise = ((x * 1973 + y * 9277) * 0x9E3779B1 >>> 24) / 256f;
                px[y * GLOW_W + x] = (int) (127.5f * (1 - d) + noise) << 24 | ink & 0xFFFFFF;
            }
        }
        glowInk = ink;
        return glowPixels = px;
    }

    // ---------------------------------------------------------------- numbers

    private int numbers(int w, int y0, boolean phone, boolean narrow, int gutter) {
        List<WikiSite.Number> ns = home.numbers();
        if (ns.isEmpty()) return y0;
        float size = clamp(32, 22.4f + 0.02f * w, 49.6f);
        Font nF = display(Assets.Display.TITLE, size), lF = display(Assets.Display.LABEL, 12.8f);
        int padX = narrow ? 18 : 28, liH = 10 + nF.lineHeight + 8 + lF.lineHeight + 10;
        float maxW = Math.min(w, 1240) - 2 * gutter;
        int count = ns.size();
        float[] cell = new float[count], px = new float[count], py = new float[count];
        for (int i = 0; i < count; i++) cell[i] = Math.max(nF.width(ns.get(i).value()), lF.width(ns.get(i).label())) + 2 * padX;
        int rows = 0;
        int padBottom = narrow ? 26 : 34;
        if (phone) {
            int cols = Math.max(1, Math.min(count, (int) (maxW / 110)));
            float cw = maxW / cols, left = (w - maxW) / 2;
            rows = (count + cols - 1) / cols;
            for (int i = 0; i < count; i++) {
                cell[i] = cw;
                px[i] = left + (i % cols) * cw;
                py[i] = 8 + (i / cols) * (liH + 4);
            }
        } else {
            int start = 0;
            while (start < count) {
                float used = 0;
                int end = start;
                while (end < count && (end == start || used + cell[end] <= maxW)) used += cell[end++];
                float x = (w - used) / 2;
                for (int i = start; i < end; i++) {
                    px[i] = x;
                    py[i] = 8 + rows * liH;
                    x += cell[i];
                }
                rows++;
                start = end;
            }
        }
        int h = 8 + rows * liH + (phone ? (rows - 1) * 4 : 0) + padBottom + 1;
        part(y0, h, (b, oy) -> {
            b.fill(0, oy + y0, w, h, theme.ink());
            SiteDraw.hline(b, 0, oy + y0 + h - 1f / b.guiScale(), w, WikiTheme.alpha(theme.accent(), 0x40));
            for (int i = 0; i < count; i++) {
                WikiSite.Number n = ns.get(i);
                float x = px[i], y = oy + y0 + py[i];
                String value = n.value();
                float vw = nF.width(value), vx = centred(x, cell[i], vw), vy = y + 10;
                if (value.startsWith("~")) {
                    SiteDraw.text(b, nF, "~", vx, vy, WikiTheme.alpha(theme.accentHi(), 0xCC));
                    SiteDraw.text(b, nF, value.substring(1), vx + nF.width("~") + 2, vy, theme.accentHi());
                } else {
                    SiteDraw.text(b, nF, value, vx, vy, theme.accentHi());
                }
                String label = n.label();
                SiteDraw.text(b, lF, label, centred(x, cell[i], lF.width(label)), y + 10 + nF.lineHeight + 8, theme.statLabel());
                if (!phone && i > 0 && px[i] > px[i - 1]) {
                    diamond(b, x, y + liH / 2f, 9, WikiTheme.alpha(theme.ember(), 0x33));
                    diamond(b, x, y + liH / 2f, 5.7f, theme.accent());
                }
            }
        });
        return y0 + h;
    }

    // ---------------------------------------------------------------- the trail

    private int trail(int w, int y0, boolean narrow, boolean tiny, int gutter) {
        int boxW = Math.min(w, 1240), boxX = (w - boxW) / 2, cw = boxW - 2 * gutter, cx0 = boxX + gutter;
        float bleed = narrow ? 0 : clamp(0, (w - 1240) / 2f + 8, 140);
        int gap = w <= 1140 ? 72 : 112;
        int y = y0 + (narrow ? 64 : 96);
        float lineX = narrow ? boxX + 20 : boxX + boxW / 2f;
        int lineAt = parts.size();
        int beatsTop = y;
        for (WikiSite.Beat beat : home.beats()) {
            if (beat instanceof WikiSite.Story s) {
                y = story(s, y, cx0, cw, gap, bleed, narrow);
            } else if (beat instanceof WikiSite.Plate p) {
                if (tiny || p.image() == null || p.image().w() <= 0) continue;
                float pw = Math.min(800, narrow ? cw - 28 : cw), ph = pw * p.image().h() / p.image().w();
                float px = narrow ? cx0 + 28 : cx0 + (cw - pw) / 2f;
                int py = y - (narrow ? 40 : 48);
                part(py, (int) Math.ceil(ph), (b, oy) -> {
                    RenderBackend.Texture t = Assets.texture(b, p.image().path()); // nearest: the site draws it pixelated
                    if (t != null) b.blit(t, px, oy + py, pw, ph, 0, 0, 1, 1, WHITE);
                });
                y = py + (int) Math.ceil(ph) + (narrow ? 88 : 128);
            } else if (beat instanceof WikiSite.Trailer t) {
                y = trailer(t, w, y, cx0, cw, narrow);
            }
        }
        int end = y + 40;
        // the dotted line: 2px, 5 on and 10 off, at half opacity, under everything else of the trail
        parts.add(lineAt, new Part(y0, end - y0, (b, oy) -> {
            int first = Math.max(0, (from - y0) / 15);
            for (int k = first; y0 + k * 15 < Math.min(end, to); k++) b.fill(lineX - 1, oy + y0 + k * 15, 2, 5, WikiTheme.alpha(theme.accent(), 0x80));
        }));
        return end;
    }

    /** What a beat's text column is made of, laid out for a width: each item at a distance from the top, drawn with its x and document y. */
    private interface Painter {
        void at(RenderBackend b, float x, float y, int oy);
    }

    private record Item(float dy, float h, Painter draw) {}

    private record LinkBox(String target, float dx, float dy, float w, float h) {}

    private final class BeatText {
        final List<Item> items = new ArrayList<>();
        final List<LinkBox> boxes = new ArrayList<>();
        final float width;
        float h, pending;
        boolean first = true;

        BeatText(WikiSite.Story s, float width) {
            this.width = width;
            Font eyebrowF = display(Assets.Display.LABEL, 12.48f), h2F = display(Assets.Display.TITLE, clamp(28.8f, 19.2f + 0.019f * windowW, 44)),
                    pF = body(17.92f, Assets.BODY_LINE), noteF = body(14.72f, 1.5f), stepF = body(16.8f, Assets.BODY_LINE), affF = body(12.8f, Assets.BODY_LINE),
                    btnF = display(Assets.Display.NAV, 16), linkF = display(Assets.Display.NAV, 16);
            if (!s.eyebrow().isEmpty()) {
                String e = s.eyebrow();
                block(0, eyebrowF.lineHeight, 10, (b, x, y, oy) -> SiteDraw.text(b, eyebrowF, e, x, oy + y, theme.accent()));
            }
            List<String> title = SiteDraw.wrap(h2F, s.title(), width, 6);
            block(0, title.size() * h2F.lineHeight, 16, (b, x, y, oy) -> {
                float ty = oy + y;
                for (String line : title) {
                    SiteDraw.text(b, h2F, line, x, ty, theme.heading());
                    ty += h2F.lineHeight;
                }
            });
            for (String p : s.paragraphs()) {
                List<String> lines = SiteDraw.wrap(pF, p, width, 30);
                block(0, lines.size() * pF.lineHeight, 14, (b, x, y, oy) -> lines(b, pF, lines, x, oy + y, theme.text2()));
            }
            if (!s.note().isEmpty()) {
                List<String> lines = SiteDraw.wrap(noteF, s.note(), width - 14 * 2 - 3, 12);
                float bh = lines.size() * noteF.lineHeight + 20, bw = width;
                block(0, bh, 14, (b, x, y, oy) -> {
                    SiteDraw.rounded(b, x, oy + y, bw, bh, 8, theme.accent());
                    SiteDraw.rounded(b, x + 3, oy + y, bw - 3, bh, 8, theme.accentSoft());
                    lines(b, noteF, lines, x + 3 + 14, oy + y + 10, theme.text2());
                });
            }
            if (!s.steps().isEmpty()) {
                Font numF = display(Assets.Display.TITLE, 15.2f);
                float sy = 4;
                for (int i = 0; i < s.steps().size(); i++) {
                    List<List<Placed>> lines = flow(s.steps().get(i), stepF, width - 44);
                    float lh = Math.max(lines.size() * stepF.lineHeight, 30);
                    String n = String.valueOf(i + 1);
                    block(i == 0 ? 4 : 0, lh, 12, (b, x, y, oy) -> {
                        SiteDraw.rounded(b, x, oy + y - 1, 30, 30, 8, theme.accent());
                        numF.drawCentred(b, n, x, oy + y - 1, 30, 30, theme.emberText(), false);
                        float ty = oy + y;
                        for (List<Placed> line : lines) {
                            for (Placed p : line) SiteDraw.text(b, stepF, p.text(), x + 44 + p.x(), ty, p.bold() ? theme.heading() : theme.text2());
                            ty += stepF.lineHeight;
                        }
                    });
                }
            }
            if (!s.links().isEmpty()) links(s.links(), btnF, linkF);
            if (!s.affiliate().isEmpty()) {
                List<String> lines = SiteDraw.wrap(affF, s.affiliate(), width, 6);
                block(14, lines.size() * affF.lineHeight, 0, (b, x, y, oy) -> lines(b, affF, lines, x, oy + y, theme.muted()));
            }
            h += pending; // the last margin stays inside a grid item
        }

        /** An item of height ih with margins: the gap to the previous item is the larger of the two (margins collapse). */
        private void block(float marginTop, float ih, float marginBottom, Painter draw) {
            if (!first) h += Math.max(pending, marginTop);
            else h += marginTop;
            first = false;
            items.add(new Item(h, ih, draw));
            h += ih;
            pending = marginBottom;
        }

        /** The buttons and text links in a row that wraps: gap 14 and 22. */
        private void links(List<WikiSite.Link> links, Font btnF, Font linkF) {
            float[] iw = new float[links.size()], ih = new float[links.size()];
            for (int i = 0; i < iw.length; i++) {
                WikiSite.Link l = links.get(i);
                iw[i] = l.button() ? btnF.width(l.label()) + 43 : linkF.width(l.label()) + 8 + 12;
                ih[i] = l.button() ? 44 : 6 + linkF.lineHeight + 6;
            }
            float[] ix = new float[iw.length], iy = new float[iw.length];
            float x = 0, y = 0, rowH = 0;
            for (int i = 0; i < iw.length; i++) {
                if (x > 0 && x + iw[i] > width) {
                    y += rowH + 14;
                    x = 0;
                    rowH = 0;
                }
                ix[i] = x;
                iy[i] = y;
                rowH = Math.max(rowH, ih[i]);
                x += iw[i] + 22;
            }
            float total = y + rowH, lineH = rowH;
            block(22, total, 0, (b, bx, by, oy) -> {
                for (int i = 0; i < iw.length; i++) {
                    WikiSite.Link l = links.get(i);
                    float lx = bx + ix[i], ly = by + iy[i] + (lineH - ih[i]) / 2;
                    boolean hot = hot(lx, ly, iw[i], ih[i]);
                    if (l.button()) {
                        int ember = hot ? theme.emberHover() : theme.ember();
                        SiteDraw.rounded(b, lx, oy + ly, iw[i], ih[i], 10, SiteDraw.over(WikiTheme.alpha(theme.emberShade(), 0x73), ember));
                        SiteDraw.rounded(b, lx, oy + ly, iw[i], ih[i] - 3, 10, ember);
                        btnF.drawCentred(b, l.label(), lx, oy + ly, iw[i], ih[i] - 3, theme.emberText(), false);
                    } else {
                        int c = hot ? theme.linkHover() : theme.link();
                        SiteDraw.text(b, linkF, l.label(), lx, oy + ly + 6, c);
                        arrow(b, lx + linkF.width(l.label()) + 8 + (hot ? 4 : 0), oy + ly + ih[i] / 2f, c);
                    }
                }
            });
            // the hits sit relative to the column: placed with it
            for (int i = 0; i < iw.length; i++) boxes.add(new LinkBox(links.get(i).target(), ix[i], h - total + iy[i] + (lineH - ih[i]) / 2, iw[i], ih[i]));
        }
    }

    private static void lines(RenderBackend b, Font f, List<String> lines, float x, float y, int argb) {
        for (String line : lines) {
            SiteDraw.text(b, f, line, x, y, argb);
            y += f.lineHeight;
        }
    }

    private int story(WikiSite.Story s, int y, int cx0, int cw, int gap, float bleed, boolean narrow) {
        float colW = narrow ? cw - 28 : (cw - gap) / 2f;
        float textW = narrow ? colW : Math.min(460, colW);
        float beatX = narrow ? cx0 + 28 : cx0;
        BeatText text = new BeatText(s, Math.max(120, textW));
        float mediaW = narrow ? colW : colW + bleed;
        float mediaX = narrow ? beatX : s.flip() ? cx0 + colW + gap : cx0 - bleed;
        float textX = narrow ? beatX : s.flip() ? cx0 + colW - textW : cx0 + colW + gap;
        Media media = media(s, mediaW);
        float rowH = narrow ? media.h + 24 + text.h : Math.max(media.h, text.h);
        float mediaY = narrow ? y : y + (rowH - media.h) / 2, textY = narrow ? y + media.h + 24 : y + (rowH - text.h) / 2;
        for (Item it : text.items) {
            float iy = textY + it.dy();
            part((int) iy, (int) Math.ceil(it.h()) + 1, (b, oy) -> it.draw().at(b, textX, iy, oy));
        }
        for (LinkBox l : text.boxes) link(l.target(), textX + l.dx(), textY + l.dy(), l.w(), l.h());
        media.add(mediaX, mediaY);
        // the ember diamond on the trail, with a ring in the page colour that hides the line
        float dx = narrow ? cx0 : cx0 + cw / 2f, dy = narrow ? y : y + rowH / 2;
        part((int) dy - 26, 52, (b, oy) -> {
            float cy = oy + dy;
            diamond(b, dx, cy, 24, WikiTheme.alpha(theme.ember(), 0x14));
            diamond(b, dx, cy, 21, WikiTheme.alpha(theme.ember(), 0x1E));
            diamond(b, dx, cy, 17, theme.background());
            diamond(b, dx, cy, 9.9f, theme.emberDeep());
            diamond(b, dx, cy + 1, 6.5f, theme.ember());
            diamond(b, dx, cy + 1.5f, 2.5f, theme.emberHot());
        });
        return (int) Math.ceil(y + rowH) + (narrow ? 88 : 128);
    }

    /** The pictures of a beat with the caption under them; h is their height. */
    private final class Media {
        float h;
        Painter draw;

        void add(float x, float y) {
            if (draw == null) return;
            part((int) y, (int) Math.ceil(h) + 1, (b, oy) -> draw.at(b, x, y, oy));
        }
    }

    private Media media(WikiSite.Story s, float w) {
        Media m = new Media();
        List<WikiIndex.Image> imgs = s.images();
        if (imgs.isEmpty()) return m;
        if (imgs.size() == 1) {
            WikiIndex.Image img = imgs.get(0);
            float ih = w * 9 / 16;
            Font capF = body(13.76f, 1.4f);
            List<String> cap = s.caption().isEmpty() ? List.of() : SiteDraw.wrap(capF, s.caption(), w - 28, 4);
            m.h = ih + (cap.isEmpty() ? 0 : 12 + Math.max(2, cap.size() * capF.lineHeight));
            m.draw = (b, x, y, oy) -> {
                image(b, img, x, oy + y, w, ih, 12, theme.background(), WHITE, 0.5f, 0.5f);
                if (cap.isEmpty()) return;
                float cy = oy + y + ih + 12;
                b.fill(x, cy + (capF.lineHeight - 2) / 2f, 18, 2, theme.accent());
                lines(b, capF, cap, x + 28, cy, theme.muted());
            };
            return m;
        }
        // the mosaic: the first picture across, then rows of three; a ninth picture spans two columns
        int n = imgs.size();
        float c3 = (w - 20) / 3, h3 = c3 * 9 / 16, first = w * 9 / 16;
        boolean wide = n == 9;
        int rest = n - 1, rows = (rest + 2) / 3;
        float lastH = wide ? (2 * c3 + 10) * 9 / 16 : h3;
        float[] ry = new float[rows];
        float y = first + 10;
        for (int r = 0; r < rows; r++) {
            ry[r] = y;
            y += (r == rows - 1 ? lastH : h3) + 10;
        }
        m.h = y - 10;
        m.draw = (b, x, yy, oy) -> {
            image(b, imgs.get(0), x, oy + yy, w, first, 12, theme.background(), WHITE, 0.5f, 0.5f);
            for (int i = 1; i < n; i++) {
                int r = (i - 1) / 3, c = (i - 1) % 3;
                float cellH = r == rows - 1 ? lastH : h3, cellW = wide && i == n - 1 ? 2 * c3 + 10 : c3;
                image(b, imgs.get(i), x + c * (c3 + 10), oy + yy + ry[r], cellW, cellH, 8, theme.background(), WHITE, 0.5f, 0.5f);
            }
        };
        return m;
    }

    private int trailer(WikiSite.Trailer t, int w, int y, int cx0, int cw, boolean narrow) {
        Font titleF = display(Assets.Display.TITLE, clamp(25.6f, 19.2f + 0.014f * w, 36.8f)), labelF = display(Assets.Display.NAV, 16.8f),
                noteF = body(12.48f, 1.4f);
        float fw = Math.min(1040, narrow ? cw - 28 : cw), fh = fw * 9 / 16;
        float fx = narrow ? cx0 + 28 : cx0 + (cw - fw) / 2f;
        int titleH = titleF.lineHeight;
        float tw = titleF.width(t.title()), tx = narrow ? fx : centred(cx0, cw, tw);
        float fy = y + titleH + 22;
        part(y, (int) Math.ceil(fy - y + fh) + 1, (b, oy) -> {
            int pad = narrow ? 0 : 18;
            b.fill(tx - pad, oy + y, tw + 2 * pad, titleH, theme.background());
            SiteDraw.text(b, titleF, t.title(), tx, oy + y, theme.heading());
            boolean hot = hot(fx, fy, fw, fh);
            b.fill(fx, oy + fy, fw, fh, theme.ink());
            image(b, t.poster(), fx, oy + fy, fw, fh, 12, theme.background(), hot ? 0xFFCCCCCC : 0xFFB3B3B3, 0.5f, 0.5f);
            float cx = fx + fw / 2, cy = oy + fy + fh / 2;
            disc(b, cx, cy, 56, WikiTheme.alpha(theme.ember(), 0x40));
            disc(b, cx, cy, 46, hot ? theme.emberHover() : theme.ember());
            playTriangle(b, cx - 46 + 36, cy - 46 + 28, 28, 36, theme.emberText());
            float lx = fx + 20, ly = oy + fy + fh - 16 - labelF.lineHeight - (t.note().isEmpty() ? 0 : noteF.lineHeight);
            labelF.draw(b, t.label(), lx, ly, WHITE, true);
            if (!t.note().isEmpty()) noteF.draw(b, t.note(), lx, ly + labelF.lineHeight, 0xCCFFFFFF, true);
        });
        link(t.target(), fx, fy, fw, fh);
        return (int) Math.ceil(fy + fh) + (narrow ? 88 : 128);
    }
}
