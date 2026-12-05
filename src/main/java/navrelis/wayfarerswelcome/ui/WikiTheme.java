package navrelis.wayfarerswelcome.ui;

import java.util.Map;
import navrelis.wayfarerswelcome.content.Branding;

/**
 * Colours (ARGB) of the site view: the website's dark theme (nytheria.pages.dev, the dark tokens of its style.css), with the
 * pack's named overrides from welcome.json "colors" ({@link Branding#COLOR_NAMES}) applied. Read the colours through the
 * accessors, e.g. theme.background(), of {@link #site()}. The first block is what the page chrome needs; the second is for
 * WikiLayout's content only; the third the rest of the site look (hero, footer, buttons, boot strip).
 *
 * <p>Shades of a token (hover, deep, soft) that are not an exact function of it keep the site's literal as long as the token
 * is not overridden, and are derived from the token once it is, so one override recolours them all consistently.
 */
record WikiTheme(
        // page chrome
        int background, int surface, int surface2, int surface3, int line, int text, int text2, int muted, int heading, int link, int linkHover,
        int accent, int ember,
        // content: bold and italic text, the stronger rule, code, callouts (ink = title and bar), the blockquote bar
        int strong, int em, int lineStrong, int codeBg, int codeInk, int inlineCodeBg, int tip, int tipBg, int note, int noteBg, int warn, int warnBg,
        int ny, int nyBg, int plum,
        // the rest: bg-2, --ink, brass-hi, the selected row, the search mark, the ember button's shades and text, footer and key
        // texts, the home's ledger labels, the search placeholder, the modal's dim, the game window's first paint
        int backgroundAlt, int ink, int accentHi, int accentSoft, int mark, int emberHover, int emberDeep, int emberHot, int emberShade, int emberText,
        int textSoft, int keyText, int statLabel, int textDim, int placeholder, int dim, int window) {

    private record Cache(Branding branding, WikiTheme theme) {}

    private static volatile Cache cache;

    /** The theme of this run's branding; built again only after {@link Branding#reload()} (no per-frame work). */
    static WikiTheme site() {
        Branding br = Branding.get();
        Cache c = cache;
        if (c == null || c.branding != br) cache = c = new Cache(br, of(br));
        return c.theme;
    }

    /** The website's dark theme with the branding's colour overrides. */
    static WikiTheme of(Branding br) {
        Map<String, Integer> o = br.colors();
        int background = o.getOrDefault("background", 0xFF0B0E1F), backgroundAlt = o.getOrDefault("background_alt", 0xFF11152E),
                ink = o.getOrDefault("background_deep", 0xFF090B1A), surface = o.getOrDefault("surface", 0xFF151A36),
                surface2 = o.getOrDefault("surface_raised", 0xFF1B2145), surface3 = o.getOrDefault("surface_high", 0xFF232A55),
                line = o.getOrDefault("line", 0x1FBBCEF3), text = o.getOrDefault("text", 0xFFE8EBF7), text2 = o.getOrDefault("text_soft", 0xFFC3C9E5),
                muted = o.getOrDefault("text_muted", 0xFF949DC6), heading = o.getOrDefault("heading", 0xFFFFF6DE), link = o.getOrDefault("link", 0xFFFFC861),
                accent = o.getOrDefault("accent", 0xFFE0A324), ember = o.getOrDefault("ember", 0xFFFF9A3C), plum = o.getOrDefault("quote", 0xFFBC71C2);
        boolean deep = o.containsKey("background_deep"), soft = o.containsKey("text_soft"), dimmed = o.containsKey("text_muted"),
                brass = o.containsKey("accent"), fire = o.containsKey("ember"), quote = o.containsKey("quote");
        return new WikiTheme(background, surface, surface2, surface3, line, text, text2, muted, heading, link,
                o.containsKey("link") ? mix(link, 0xFFFFFFFF, 0.45f) : 0xFFFFE29A, accent, ember,
                heading, text2, alpha(line, 0x42), deep ? mix(ink, 0xFF000000, 0.2f) : 0xFF070915, o.containsKey("text") ? text : 0xFFE9ECF8, surface3,
                0xFF8EE3BF, 0xFF12292A, 0xFFA9C8F5, 0xFF16234A, 0xFFFFB68A, 0xFF33191A,
                quote ? mix(plum, 0xFFFFFFFF, 0.5f) : 0xFFE8B6F0, quote ? SiteDraw.over(alpha(plum, 0x33), background) : 0xFF2A1C44, plum,
                backgroundAlt, ink, brass ? mix(accent, 0xFFFFFFFF, 0.35f) : 0xFFFFD852, brass ? SiteDraw.over(alpha(accent, 0x24), surface) : 0xFF2A2546,
                brass ? SiteDraw.over(alpha(accent, 0x73), background) : 0xFF6B5310,
                fire ? mix(ember, 0xFFFFFFFF, 0.15f) : 0xFFFFAD5C, fire ? mix(ember, 0xFF000000, 0.2f) : 0xFFE2622B, fire ? mix(ember, 0xFFFFFFFF, 0.7f) : 0xFFFFF2B8,
                fire ? mix(ember, 0xFF000000, 0.45f) : 0xFF923214, fire ? mix(ember, 0xFF000000, 0.85f) : 0xFF2A1206,
                soft ? text2 : 0xFFAEB5DA, soft ? text2 : 0xFFA9B1D6, soft ? text2 : 0xFFC9D0EE, dimmed ? muted : 0xFF8890B8, dimmed ? muted : 0xFF8A7A60,
                deep ? alpha(mix(ink, 0xFF000000, 0.5f), 0xB8) : 0xB8040610, o.containsKey("background") ? background | 0xFF000000 : Palette.NAVY);
    }

    /** c's colour with alpha a (0..255). */
    static int alpha(int c, int a) {
        return a << 24 | c & 0xFFFFFF;
    }

    /** c moved a fraction f towards to, per channel; opaque. */
    static int mix(int c, int to, float f) {
        int r = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            int a = c >>> shift & 0xFF, b = to >>> shift & 0xFF;
            r |= Math.round(a + (b - a) * f) << shift;
        }
        return r;
    }
}
