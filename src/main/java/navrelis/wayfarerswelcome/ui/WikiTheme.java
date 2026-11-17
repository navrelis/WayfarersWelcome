package navrelis.wayfarerswelcome.ui;

/**
 * Colours (ARGB) and style switch of a wiki page. BOOK is the guide's parchment look; SITE is the website's dark theme
 * (nytheria.pages.dev, dark tokens of its style.css). Read the colours through the accessors, e.g. theme.background().
 */
record WikiTheme(boolean site, int background, int surface, int surface2, int surface3, int line, int text, int text2, int muted,
        int heading, int link, int linkHover, int accent, int ember) {
    /** Exactly the colours the parchment book has always used. */
    static final WikiTheme BOOK = new WikiTheme(false, Palette.PARCHMENT, 0xFFDCCBA6, 0xFFD8C79A, 0xFFC9B080, 0x5A2B2118, Palette.BODY, Palette.BODY,
            0xFF6A5577, Palette.HEADING, Palette.LINK, Palette.LINK_HOVER, Palette.GOLD, Palette.EMPHASIS);

    /** The website's dark theme: bg #0b0e1f, surface #151a36, surface-2 #1b2145, surface-3 #232a55, line rgba(187,206,243,.12). */
    static final WikiTheme SITE = new WikiTheme(true, 0xFF0B0E1F, 0xFF151A36, 0xFF1B2145, 0xFF232A55, 0x1FBBCEF3, 0xFFE8EBF7, 0xFFC3C9E5, 0xFF949DC6,
            0xFFFFF6DE, 0xFFFFC861, 0xFFFFE29A, 0xFFE0A324, 0xFFFF9A3C);
}
