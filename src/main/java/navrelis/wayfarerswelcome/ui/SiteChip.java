package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The site's .chip and .badge.cat (style.css): 12 px text, padding 1 x 9 and a 1 px border in a pill, not capitals. A mod's
 * chips are its category, its type, where it runs, "Made for Nytheria" and "In-depth guide", in that order.
 */
final class SiteChip {
    /** The pill's height (12 px x 1.65 + 2 + 2) and the category badge's minimum height in a mod header (cards: the same as a chip). */
    static final int H = 24, BADGE_H = 32;
    private static final int PAD = 10;

    /** A chip: its text, colours (border 0 for none) and the link it opens (null for none). */
    record Chip(String text, int fill, int border, int ink, String target, boolean badge) {}

    private SiteChip() {}

    static Font font(float scale) {
        return Assets.get().body(12, 12 * 1.65f, scale);
    }

    static int width(Font f, String text) {
        return (int) Math.ceil(f.width(text)) + 2 * PAD;
    }

    /** The chips of a mod; the category badge links to the category on the mod list. */
    static List<Chip> of(WikiIndex.Mod m, WikiTheme t, boolean badgeLink) {
        List<Chip> out = new ArrayList<>();
        if (!m.category().isBlank()) {
            out.add(new Chip(m.category(), SiteDraw.ACCENT_SOFT, 0, t.heading(), badgeLink ? categoryLink(m.category()) : null, true));
        }
        out.add(new Chip(SitePage.typeName(m.type()), t.surface2(), t.line(), t.text2(), null, false));
        String env = SitePage.runsOn(m.environment());
        if (!env.isEmpty()) {
            out.add(new Chip(env, t.surface2(), t.line(), "client".equals(m.environment()) ? t.note() : "server".equals(m.environment()) ? t.warn() : t.text2(), null, false));
        }
        String madeFor = "Made for " + Branding.get().packName();
        if (m.custom() && !madeFor.equals(m.category())) out.add(new Chip(madeFor, t.nyBg(), 0, t.ny(), null, false));
        if (m.key()) out.add(new Chip("In-depth guide", t.tipBg(), 0, t.tip(), null, false));
        return out;
    }

    /** The link target of a category's section on the mod list ("wiki:mods#performance"). */
    static String categoryLink(String category) {
        return "wiki:mods#" + category.toLowerCase(Locale.ROOT).replace("&", " and ").replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    /** Draws a chip in a box of height h (at least H) over ground (the colour behind it, for the translucent border). */
    static void draw(RenderBackend b, Font f, Chip c, float x, float y, float w, float h, int ground) {
        int border = c.border() == 0 ? c.fill() : SiteDraw.over(c.border(), ground);
        SiteDraw.framed(b, x, y, w, h, h / 2f, c.fill(), border);
        f.drawLeft(b, c.text(), x + PAD, y, h, c.ink());
    }
}
