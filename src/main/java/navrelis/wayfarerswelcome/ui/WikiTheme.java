package navrelis.wayfarerswelcome.ui;

/**
 * Colours (ARGB) of a wiki page: the website's dark theme (nytheria.pages.dev, the dark tokens of its style.css). Read the
 * colours through the accessors, e.g. theme.background(). The first block is what the page chrome needs; the second is for
 * WikiLayout's content only.
 */
record WikiTheme(
        // page chrome
        int background, int surface, int surface2, int surface3, int line, int text, int text2, int muted, int heading, int link, int linkHover,
        int accent, int ember,
        // content: bold and italic text, the stronger rule, code, callouts (ink = title and bar), the blockquote bar
        int strong, int em, int lineStrong, int codeBg, int codeInk, int inlineCodeBg, int tip, int tipBg, int note, int noteBg, int warn, int warnBg,
        int ny, int nyBg, int plum) {
    /** The website's dark theme: bg #0b0e1f, surface #151a36, surface-2 #1b2145, surface-3 #232a55, line rgba(187,206,243,.12). */
    static final WikiTheme SITE = new WikiTheme(
            0xFF0B0E1F, 0xFF151A36, 0xFF1B2145, 0xFF232A55, 0x1FBBCEF3, 0xFFE8EBF7, 0xFFC3C9E5, 0xFF949DC6, 0xFFFFF6DE, 0xFFFFC861, 0xFFFFE29A,
            0xFFE0A324, 0xFFFF9A3C,
            0xFFFFF6DE, 0xFFC3C9E5, 0x42BBCEF3, 0xFF070915, 0xFFE9ECF8, 0xFF232A55, 0xFF8EE3BF, 0xFF12292A, 0xFFA9C8F5, 0xFF16234A, 0xFFFFB68A, 0xFF33191A,
            0xFFE8B6F0, 0xFF2A1C44, 0xFFBC71C2);
}
