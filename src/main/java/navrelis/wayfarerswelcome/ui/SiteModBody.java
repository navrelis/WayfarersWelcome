package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * What a mod page shows under its article text (style.css .official, .mentions, .related): "Description from the mod" when
 * it differs from the summary, "Mentioned in" as pill links, and "More from <category>" as a grid of up to six cards of
 * the same category (most shared tags first, then in-depth guides, then by name), each opening that mod's page.
 */
final class SiteModBody extends SiteBlock {
    /** A page that mentions the mod: its title and link target ("wiki:slug"). */
    record Mention(String title, String target) {}

    /** The site's grid: auto-fill minmax(230px, 1fr), gap 14; a card pads 16 and gaps 10. */
    static final int MIN_CARD = 230, GAP = 14, CARD_PAD = 16, MAX_CARDS = 6;
    private final WikiIndex index;
    private final WikiIndex.Mod mod;
    private final List<Mention> mentions;
    private final WikiTheme t = WikiTheme.site();

    SiteModBody(WikiIndex index, WikiIndex.Mod mod, List<Mention> mentions) {
        this.index = index;
        this.mod = mod;
        this.mentions = mentions;
    }

    /** The cards of "More from <category>": same category, not this mod, at most six. */
    static List<WikiIndex.Mod> related(WikiIndex index, WikiIndex.Mod mod) {
        Set<String> tags = new HashSet<>(mod.tags());
        return index.mods().stream().filter(m -> m.category().equals(mod.category()) && !m.slug().equals(mod.slug()))
                .sorted(Comparator.<WikiIndex.Mod>comparingLong(m -> -m.tags().stream().filter(tags::contains).count())
                        .thenComparing(m -> !m.key()).thenComparing(m -> m.name().toLowerCase(Locale.ROOT)))
                .limit(MAX_CARDS).toList();
    }

    /** The number of entries in the mod's category (this one included). */
    static long inCategory(WikiIndex index, WikiIndex.Mod mod) {
        return index.mods().stream().filter(m -> m.category().equals(mod.category())).count();
    }

    /** Lays the sections out in the column [x, x + w) from document y y0 (the first section's top). */
    void arrange(int x, int w, int y0, float s) {
        parts.clear();
        hits.clear();
        Assets a = Assets.get();
        Font h2 = a.display(Assets.Display.H2, 21.6f, s), body = a.body(s), chipFont = a.body(14.4f, 14.4f * 1.68f, s);
        float y = y0;
        if (!mod.description().isEmpty()) {
            float top = y;
            List<String> lines = SiteDraw.wrap(body, mod.description(), w, 12);
            heading(h2, "Description from the mod", x, top);
            float ty = top + h2.lineHeight + 17;
            part((int) top, (int) Math.ceil(ty - top + lines.size() * body.lineHeight), (b, oy) -> {
                float ly = oy + ty;
                for (String line : lines) {
                    SiteDraw.text(b, body, line, x, ly, t.text2());
                    ly += body.lineHeight;
                }
            });
            y = ty + lines.size() * body.lineHeight + 44;
        }
        if (!mentions.isEmpty()) {
            heading(h2, "Mentioned in", x, y);
            float cy = y + h2.lineHeight + 12, cx = 0, rowH = Math.round(chipFont.lineHeight + 14f);
            List<float[]> boxes = new ArrayList<>();
            for (Mention m : mentions) {
                float cw = (float) Math.ceil(chipFont.width(m.title())) + 30;
                if (cx > 0 && cx + cw > w) {
                    cx = 0;
                    cy += rowH + 8;
                }
                boxes.add(new float[] {x + cx, cy, cw});
                link(m.target(), x + cx, cy, cw, rowH);
                cx += cw + 8;
            }
            float bottom = cy + rowH;
            part((int) y, (int) Math.ceil(bottom - y) + 1, (b, oy) -> {
                for (int i = 0; i < boxes.size(); i++) {
                    float[] r = boxes.get(i);
                    boolean hot = hot(r[0], r[1], r[2], rowH);
                    SiteDraw.framed(b, r[0], oy + r[1], r[2], rowH, rowH / 2f, t.surface(), hot ? t.accent() : SiteDraw.over(t.lineStrong(), t.background()));
                    chipFont.drawLeft(b, mentions.get(i).title(), r[0] + 15, oy + r[1], rowH, hot ? t.heading() : t.text2());
                }
            });
            y = bottom + 44;
        }
        arrangeRelated(x, w, y, s, h2);
    }

    private void heading(Font h2, String text, float x, float top) {
        part((int) top, h2.lineHeight + 1, (b, oy) -> SiteDraw.text(b, h2, text, x, oy + top, t.heading()));
    }

    private void arrangeRelated(int x, int w, float y0, float s, Font h2) {
        List<WikiIndex.Mod> cards = related(index, mod);
        heading(h2, "More from " + mod.category(), x, y0);
        float y = y0 + h2.lineHeight + 22.4f;
        if (cards.isEmpty()) {
            Font body = Assets.get().body(s);
            float ty = y;
            part((int) y0, (int) Math.ceil(ty - y0 + body.lineHeight) + 1, (b, oy) -> SiteDraw.text(b, body, "No other entries in this category.", x, oy + ty, t.muted()));
            bottom = (int) Math.ceil(ty + body.lineHeight + 17);
            return;
        }
        Assets a = Assets.get();
        Font name = a.body(16.32f, 20.4f, s), author = a.body(12.8f, 12.8f * 1.68f, s), summary = a.body(14.4f, 21.6f, s), chipFont = SiteChip.font(s);
        int cols = Math.max(1, (w + GAP) / (MIN_CARD + GAP));
        float cw = (w - GAP * (cols - 1)) / (float) cols, inner = cw - 2 - 2 * CARD_PAD;
        float rowTop = y;
        for (int from = 0; from < cards.size(); from += cols) {
            List<WikiIndex.Mod> row = cards.subList(from, Math.min(cards.size(), from + cols));
            List<Card> laid = new ArrayList<>();
            float rowH = 0;
            for (WikiIndex.Mod m : row) {
                Card c = new Card(m, summary, chipFont, inner);
                laid.add(c);
                rowH = Math.max(rowH, c.height);
            }
            float top = rowTop, rh = rowH;
            for (int i = 0; i < laid.size(); i++) {
                Card c = laid.get(i);
                float cx = x + i * (cw + GAP);
                link("wiki:mods/" + c.mod.slug(), cx, top, cw, rh);
                part((int) top - 2, (int) Math.ceil(rh) + 3, (b, oy) -> drawCard(b, oy, c, cx, top, cw, rh, name, author, summary, chipFont));
            }
            rowTop += rowH + GAP;
        }
        float end = rowTop - GAP;
        float ly = end + 22.4f;
        Font body = a.body(s);
        long n = inCategory(index, mod);
        String more = "All " + n + " entries in " + mod.category();
        part((int) end, (int) Math.ceil(ly + body.lineHeight - end) + 1, (b, oy) -> {
            boolean hot = hot(x, ly, body.width(more) + 20, body.lineHeight);
            SiteDraw.text(b, body, more, x, oy + ly + 1, hot ? t.linkHover() : t.link());
            arrow(b, x + body.width(more) + 8, oy + ly + 1 + body.lineHeight / 2f, hot ? t.linkHover() : t.link());
        });
        link(SiteChip.categoryLink(mod.category()), x, ly, body.width(more) + 20, body.lineHeight);
        bottom = (int) Math.ceil(ly + body.lineHeight);
    }

    /** One related card laid out: its summary lines, chips (with their rows) and height. */
    private final class Card {
        final WikiIndex.Mod mod;
        final List<String> summary;
        final List<SiteChip.Chip> chips;
        final List<List<SiteChip.Chip>> chipRows = new ArrayList<>();
        final float height;

        Card(WikiIndex.Mod mod, Font summaryFont, Font chipFont, float inner) {
            this.mod = mod;
            summary = SiteDraw.wrap(summaryFont, mod.summary().isBlank() ? "No description available." : mod.summary(), inner, 3);
            chips = SiteChip.of(mod, t, false);
            List<SiteChip.Chip> line = new ArrayList<>();
            float x = 0;
            for (SiteChip.Chip c : chips) {
                int cw = SiteChip.width(chipFont, c.text());
                if (!line.isEmpty() && x + cw > inner) {
                    chipRows.add(line);
                    line = new ArrayList<>();
                    x = 0;
                }
                line.add(c);
                x += cw + 6;
            }
            if (!line.isEmpty()) chipRows.add(line);
            height = 1 + CARD_PAD + 48 + 10 + summary.size() * summaryFont.lineHeight + 10 + chipRows.size() * SiteChip.H + (chipRows.size() - 1) * 6 + CARD_PAD + 1;
        }
    }

    private void drawCard(RenderBackend b, int oy, Card c, float x, float top, float w, float h, Font name, Font author, Font summary, Font chipFont) {
        boolean hot = hot(x, top, w, h);
        float y = oy + top;
        SiteDraw.framed(b, x, y, w, h, 12, t.surface(), SiteDraw.over(hot ? t.lineStrong() : t.line(), t.background()));
        float ix = x + 1 + CARD_PAD, iy = y + 1 + CARD_PAD;
        SiteDraw.rounded(b, ix, iy, 48, 48, 10, t.surface2());
        RenderBackend.Texture tex = c.mod.icon() == null ? null : Assets.texture(b, c.mod.icon().path());
        if (tex != null) {
            b.blit(tex, ix, iy, 48, 48, 0, 0, 1, 1, Palette.WHITE);
        } else {
            Assets.get().display(Assets.Display.H2, 24, b.guiScale()).drawCentred(b, c.mod.name().isEmpty() ? "?" : c.mod.name().substring(0, 1).toUpperCase(Locale.ROOT), ix, iy, 48, 48, t.accent(), false);
        }
        float tx = ix + 48 + 12, tw = w - 2 - 2 * CARD_PAD - 60;
        boolean by = !c.mod.authors().isEmpty();
        float block = name.lineHeight + (by ? author.lineHeight : 0), ty = iy + (48 - block) / 2f;
        name.draw(b, GuideView.fit(name, c.mod.name(), tw), tx, Math.round(ty), hot ? t.link() : t.heading());
        if (by) author.draw(b, GuideView.fit(author, "by " + String.join(", ", c.mod.authors()), tw), tx, Math.round(ty) + name.lineHeight, t.muted());
        float sy = iy + 48 + 10;
        for (String line : c.summary) {
            summary.draw(b, line, ix, sy, t.text2());
            sy += summary.lineHeight;
        }
        float cy = y + h - 1 - CARD_PAD - (c.chipRows.size() * SiteChip.H + (c.chipRows.size() - 1) * 6);
        for (List<SiteChip.Chip> row : c.chipRows) {
            float cx = ix;
            for (SiteChip.Chip chip : row) {
                int cw = SiteChip.width(chipFont, chip.text());
                SiteChip.draw(b, chipFont, chip, cx, cy, cw, SiteChip.H, t.surface());
                cx += cw + 6;
            }
            cy += SiteChip.H + 6;
        }
    }
}
