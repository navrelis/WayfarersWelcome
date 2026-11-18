package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A mod page's DETAILS card (.panel.facts): Type, Runs on, Version, Mod ID, File and Tags, then LINKS as buttons that open
 * the address outside the game. Laid out for a card width in CSS px; positions inside the card are relative to its top left.
 */
final class SiteModDetails {
    /** The card's width in the rail (.page-mod: 740 + 280). */
    static final int WIDTH = 280;
    private static final int PAD_X = 20, PAD_Y = 18, BUTTON_H = 44, BUTTON_GAP = 8, ROW_PAD = 8;

    enum Style { TEXT, CODE, CHIPS }

    /** One dt/dd pair: label (capitals), its style and its lines (CHIPS: one line per tag, the chips are packed at draw time). */
    record Fact(String label, Style style, List<String> lines) {}

    record Button(String label, String url, GuideView.Rect rect) {}

    final List<Fact> facts = new ArrayList<>();
    final List<Button> buttons = new ArrayList<>();
    int width, height;
    private float scale;
    private Font title, dt, dd, code, small, nav;
    private final List<float[]> rows = new ArrayList<>();
    private final List<List<List<String>>> chipRows = new ArrayList<>();
    private int linksY;
    private final WikiIndex.Mod mod;

    SiteModDetails(WikiIndex.Mod mod) {
        this.mod = mod;
    }

    /** Lays the card out for a width and a device scale (CSS px each). */
    void arrange(int w, float s) {
        width = w;
        scale = s;
        Assets a = Assets.get();
        title = a.display(Assets.Display.LABEL, s);
        dt = a.display(Assets.Display.LABEL, 10.88f, s);
        dd = a.body(14.4f, 14.4f * 1.68f, s);
        code = a.body(12.384f, 12.384f * 1.68f, s);
        small = a.body(14.4f, 14.4f * 1.5f, s);
        nav = a.display(Assets.Display.NAV, 16, s);
        facts.clear();
        buttons.clear();
        rows.clear();
        chipRows.clear();
        int inner = w - 2 - 2 * PAD_X;
        add("TYPE", Style.TEXT, List.of(SitePage.typeName(mod.type())));
        add("RUNS ON", Style.TEXT, List.of(SitePage.runsOn(mod.environment()).isEmpty() ? "Unknown" : SitePage.runsOn(mod.environment())));
        if (!mod.version().isEmpty()) add("VERSION", Style.CODE, List.of(mod.version()));
        if (!mod.modId().isEmpty()) add("MOD ID", Style.CODE, List.of(mod.modId()));
        if (!mod.file().isEmpty()) add("FILE", Style.CODE, List.of(mod.file()));
        if (!mod.tags().isEmpty()) add("TAGS", Style.CHIPS, mod.tags());
        float y = 1 + PAD_Y + title.lineHeight + 10;
        for (int i = 0; i < facts.size(); i++) {
            Fact f = facts.get(i);
            List<String> lines = f.style() == Style.CODE ? wrapChars(f.lines().get(0), inner) : f.style() == Style.CHIPS ? List.of() : f.lines();
            List<List<String>> chips = f.style() == Style.CHIPS ? packChips(f.lines(), inner) : List.of();
            float dh = f.style() == Style.CHIPS ? Math.max(dd.lineHeight, chips.size() * 26.8f) : lines.size() * dd.lineHeight;
            float h = ROW_PAD + dt.lineHeight + 2 + dh + ROW_PAD + 1;
            rows.add(new float[] {y, h});
            chipRows.add(f.style() == Style.CHIPS ? chips : List.of(lines));
            y += h;
        }
        y += 16;
        linksY = (int) Math.round(y);
        y += title.lineHeight + 10;
        if (mod.links().isEmpty()) {
            y += SiteDraw.wrap(small, "No external links are known for this entry.", inner, 4).size() * small.lineHeight;
        } else {
            for (WikiIndex.Link l : mod.links()) {
                buttons.add(new Button(l.label(), l.url(), new GuideView.Rect(1 + PAD_X, Math.round(y), inner, BUTTON_H)));
                y += BUTTON_H + BUTTON_GAP;
            }
            y -= BUTTON_GAP;
        }
        height = Math.round(y + PAD_Y + 1);
    }

    private void add(String label, Style style, List<String> lines) {
        facts.add(new Fact(label, style, lines));
    }

    /** A code value broken wherever it must (.break: overflow-wrap anywhere), each line with its 6 px side padding. */
    private List<String> wrapChars(String s, float width) {
        List<String> out = new ArrayList<>();
        int from = 0;
        float room = width - 12;
        while (from < s.length()) {
            int to = from + 1;
            while (to < s.length() && code.width(s.substring(from, to + 1)) <= room) to++;
            out.add(s.substring(from, to));
            from = to;
        }
        return out;
    }

    /** Tags packed into lines: a 12 px chip each, 6 px apart. */
    private List<List<String>> packChips(List<String> tags, float width) {
        Font f = SiteChip.font(scale);
        List<List<String>> out = new ArrayList<>();
        List<String> line = new ArrayList<>();
        float x = 0;
        for (String t : tags) {
            int w = SiteChip.width(f, t);
            if (!line.isEmpty() && x + w > width) {
                out.add(line);
                line = new ArrayList<>();
                x = 0;
            }
            line.add(t);
            x += w + 6;
        }
        if (!line.isEmpty()) out.add(line);
        return out;
    }

    /** The address of the button at card-relative (x, y), or null. */
    String linkAt(double x, double y) {
        for (Button b : buttons) if (b.rect().contains(x, y)) return b.url();
        return null;
    }

    /** Draws the card with its top left at (x, y); (mx, my): the pointer in the same coordinates. */
    void draw(RenderBackend b, WikiTheme t, float x, float y, double mx, double my) {
        SiteDraw.framed(b, x, y, width, height, 12, t.surface(), SiteDraw.over(t.line(), t.background()));
        float left = x + 1 + PAD_X, inner = width - 2 - 2 * PAD_X;
        title.draw(b, "DETAILS", left, y + 1 + PAD_Y, t.accent());
        Font chip = SiteChip.font(scale);
        for (int i = 0; i < facts.size(); i++) {
            Fact f = facts.get(i);
            float ry = y + rows.get(i)[0], rh = rows.get(i)[1];
            dt.draw(b, f.label(), left, ry + ROW_PAD, t.muted());
            float vy = ry + ROW_PAD + dt.lineHeight + 2;
            switch (f.style()) {
                case TEXT -> dd.draw(b, f.lines().get(0), left, vy, t.text());
                case CODE -> {
                    for (String line : chipRows.get(i).get(0)) {
                        float w = (float) Math.ceil(code.width(line)) + 12;
                        SiteDraw.rounded(b, left, vy + (dd.lineHeight - 16) / 2f, w, 16, 5, t.inlineCodeBg());
                        code.drawLeft(b, line, left + 6, vy + (dd.lineHeight - 16) / 2f, 16, t.text());
                        vy += dd.lineHeight;
                    }
                }
                case CHIPS -> {
                    for (List<String> line : chipRows.get(i)) {
                        float cx = left;
                        for (String tag : line) {
                            int w = SiteChip.width(chip, tag);
                            SiteChip.draw(b, chip, new SiteChip.Chip(tag, t.surface2(), t.line(), t.text2(), null, false), cx, vy, w, SiteChip.H, t.surface());
                            cx += w + 6;
                        }
                        vy += 26.8f;
                    }
                }
            }
            SiteDraw.hline(b, left, ry + rh - 1f / b.guiScale(), inner, SiteDraw.over(t.line(), t.surface()));
        }
        title.draw(b, "LINKS", left, y + linksY, t.accent());
        if (buttons.isEmpty()) {
            float ty = y + linksY + title.lineHeight + 10;
            for (String line : SiteDraw.wrap(small, "No external links are known for this entry.", inner, 4)) {
                small.draw(b, line, left, ty, t.muted());
                ty += small.lineHeight;
            }
        }
        for (Button btn : buttons) {
            GuideView.Rect r = btn.rect();
            boolean hot = r.contains(mx - x, my - y);
            float by = y + r.y();
            SiteDraw.framed(b, x + r.x(), by, r.w(), r.h(), 10, hot ? t.surface2() : t.surface(),
                    hot ? t.accent() : SiteDraw.over(t.lineStrong(), t.surface()));
            externalIcon(b, x + r.x() + 21.5f, by + (r.h() - 14) / 2f, t.heading());
            nav.drawLeft(b, btn.label(), x + r.x() + 21.5f + 14 + 8, by, r.h(), t.heading());
        }
    }

    /** The site's external-link glyph: a box open at the top right with an arrow leaving it, 14 px. */
    static void externalIcon(RenderBackend b, float x, float y, int argb) {
        float s = b.guiScale(), px = Math.max(1f, Math.round(1.5f * s)) / s;
        b.fill(x, y + 4, px, 10, argb);
        b.fill(x, y + 14 - px, 10, px, argb);
        b.fill(x + 10 - px, y + 8, px, 6, argb);
        b.fill(x, y + 4, 5, px, argb);
        // the arrow: a diagonal from the box towards the top right corner, with its head
        int n = Math.round(9 * s);
        for (int i = 0; i < n; i++) {
            float d = i / s;
            b.fill(x + 4 + d, y + 10 - d - px / 2, px, px, argb);
        }
        b.fill(x + 8, y, 6, px, argb);
        b.fill(x + 14 - px, y, px, 6, argb);
    }
}
