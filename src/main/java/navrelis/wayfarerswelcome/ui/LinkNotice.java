package navrelis.wayfarerswelcome.ui;

import java.net.URI;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * "Link copied to your clipboard": the guide never opens a browser, a clicked web link is copied instead and this toast
 * says so. The site's look: a dark pill with a hairline border and a gold dot, bottom centre, for {@link #SHOW} seconds;
 * it rises in and fades out, and a new copy starts it again.
 */
final class LinkNotice {
    static final String TEXT = "Link copied to your clipboard";
    /** Seconds on screen; it rises in over the first RISE and fades out over the last FADE. */
    static final double SHOW = 2.5, RISE = 0.18, FADE = 0.4;
    private static final int H = 36, PAD = 18, DOT = 6, GAP = 10, BOTTOM = 28;

    private double since = Double.NaN;

    /** True for a plain http/https url with a host and no spaces, quotes or control characters. */
    static boolean isCopyableLink(String url) {
        if (url == null || url.isEmpty() || url.length() > 2048) return false;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == 0x7f || c == '"' || c > 0x7e) return false;
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }

    /** A link was copied at now (seconds): show the notice, from the start again if it is already up. */
    void show(double now) {
        since = now;
    }

    boolean visible(double now) {
        double t = now - since;
        return t >= 0 && t < SHOW;
    }

    /** 1 while fully shown, falling to 0 over the last FADE seconds; 0 when not visible. */
    float alpha(double now) {
        if (!visible(now)) return 0;
        return (float) Math.min(1, (SHOW - (now - since)) / FADE);
    }

    void draw(RenderBackend b, int w, int h, double now) {
        float a = alpha(now);
        if (a <= 0) return;
        WikiTheme t = WikiTheme.site();
        Font font = Assets.get().body(14.4f, 14.4f * 1.3f, b.guiScale());
        double in = Math.min(1, (now - since) / RISE);
        float rise = (float) (1 - in) * (float) (1 - in) * 8; // ease-out
        int pw = PAD + DOT + GAP + (int) Math.ceil(font.width(TEXT)) + PAD;
        float s = b.guiScale();
        float x = Math.round((w - pw) / 2f * s) / s, y = Math.round((h - BOTTOM - H + rise) * s) / s;
        int fill = t.surface2();
        for (int i = 3; i >= 1; i--) { // a soft shadow under it, so it floats over the page
            float g = 3 * i;
            SiteDraw.rounded(b, x - g, y - g + 4, pw + 2 * g, H + 2 * g, H / 2f + g, SiteDraw.alpha(0x1E000000, a));
        }
        // the border first, then the fill one screen pixel in; both fade together
        SiteDraw.rounded(b, x, y, pw, H, H / 2f, SiteDraw.alpha(SiteDraw.over(SiteList.lineStrong(t), fill), a));
        float px = 1f / s;
        SiteDraw.rounded(b, x + px, y + px, pw - 2 * px, H - 2 * px, H / 2f - px, SiteDraw.alpha(fill, a));
        SiteDraw.rounded(b, x + PAD, y + (H - DOT) / 2f, DOT, DOT, DOT / 2f, SiteDraw.alpha(t.accent(), a));
        font.drawLeft(b, TEXT, x + PAD + DOT + GAP, y, H, SiteDraw.alpha(t.text(), a));
    }
}
