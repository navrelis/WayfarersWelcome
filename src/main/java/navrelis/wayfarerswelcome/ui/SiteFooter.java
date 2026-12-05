package navrelis.wayfarerswelcome.ui;

import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSite;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The site footer every page ends with (.site-footer, always night): the pixel sky fading in from the page, the logo with a
 * line, the link columns, and the credits, disclaimer and build date under a hairline. CSS px from style.css.
 */
final class SiteFooter extends SiteBlock {

    private final WikiSite.Footer footer;

    SiteFooter(WikiSite.Footer footer) {
        this.footer = footer;
    }

    /** Lays the footer out from document y y0 for a window width; extra: room left at the very bottom (the mascot's, 0 without one). */
    void arrange(int w, float s, int y0, int extra) {
        parts.clear();
        hits.clear();
        Assets a = Assets.get();
        boolean tiny = w <= 520, narrow = w <= 860;
        int gutter = narrow ? 20 : 24;
        int boxW = Math.min(w, 1240), boxX = (w - boxW) / 2, innerW = boxW - 2 * gutter, left = boxX + gutter;
        Font bodyF = a.body(14.72f, 14.72f * Assets.BODY_LINE, s), headF = a.display(Assets.Display.LABEL, 11.84f, s), tagF = a.display(Assets.Display.LABEL, 10.24f, s),
                smallF = a.body(12.8f, 12.8f * Assets.BODY_LINE, s);
        // without a sky picture only a 48 px top padding (the content starts 40 px above the sky's end)
        int skyH = footer.sky() == null ? 88 : Math.round(clamp(140, 0.18f * w, 240));
        int innerTop = y0 + skyH - 40;

        // the brand: logo 260 wide, the line under it
        float brandW = Math.min(380, innerW);
        WikiIndex.Image logo = footer.logo();
        float logoH = logo == null || logo.w() <= 0 ? 0 : 260f * logo.h() / logo.w();
        List<String> tagline = SiteDraw.wrap(bodyF, footer.tagline(), brandW, 8);
        float logoGap = logo == null ? 0 : 14;
        float brandH = logoH + (tagline.isEmpty() ? 0 : logoGap + tagline.size() * bodyF.lineHeight);

        // the columns: side by side with the brand when they fit, else under it (and wrapping)
        int n = footer.columns().size();
        float[] colW = new float[n], colH = new float[n];
        for (int i = 0; i < n; i++) {
            WikiSite.Column c = footer.columns().get(i);
            float cw = headF.width(c.title());
            for (int j = 0; j < c.links().size(); j++) {
                String tag = c.tags().get(j);
                cw = Math.max(cw, bodyF.width(c.links().get(j).label()) + (tag.isEmpty() ? 0 : 6 + tagF.width(tag) + 14));
            }
            colW[i] = cw;
            colH[i] = headF.lineHeight + 10 + c.links().size() * (bodyF.lineHeight + 6);
        }
        float colGap = tiny ? 36 : 56, colsW = 0;
        for (int i = 0; i < n; i++) colsW += colW[i] + (i > 0 ? colGap : 0);
        boolean sideBySide = n > 0 && brandW + 64 + colsW <= innerW;
        float[] cx = new float[n], cy = new float[n]; // x, and y from the columns' top
        float colsTop = sideBySide ? 0 : brandH + 40, innerH = brandH;
        if (sideBySide) {
            float x = left + innerW - colsW;
            for (int i = 0; i < n; i++) {
                cx[i] = x;
                x += colW[i] + colGap;
                innerH = Math.max(innerH, colH[i]);
            }
        } else if (n > 0) {
            float x = left, y = 0, rowH = 0;
            for (int i = 0; i < n; i++) {
                if (x > left && x + colW[i] > left + innerW) {
                    x = left;
                    y += rowH + colGap;
                    rowH = 0;
                }
                cx[i] = x;
                cy[i] = y;
                x += colW[i] + colGap;
                rowH = Math.max(rowH, colH[i]);
            }
            innerH = colsTop + y + rowH;
        }

        // the bottom: credits (with its link), disclaimer, build date
        List<List<Placed>> credits = joinLinks(flow(footer.credits(), smallF, innerW), smallF.width(" "));
        List<String> disclaimer = SiteDraw.wrap(smallF, footer.disclaimer(), innerW, 4);
        int bottomTop = (int) Math.ceil(innerTop + innerH) + 36;
        float creditsY = bottomTop + 1 + 18 + 4;
        float disclaimerY = creditsY + credits.size() * smallF.lineHeight + 4;
        float builtY = disclaimerY + disclaimer.size() * smallF.lineHeight + (disclaimer.isEmpty() ? 0 : 4);
        float by = builtY + (footer.built().isEmpty() ? 0 : smallF.lineHeight + 4);
        int end = (int) Math.ceil(by + 28) + extra;
        bottom = end;

        float firstLink = innerTop + colsTop + headF.lineHeight + 10;
        for (int i = 0; i < n; i++) {
            float ly = firstLink + cy[i];
            for (WikiSite.Link l : footer.columns().get(i).links()) {
                link(l.target(), cx[i], ly + 3, bodyF.width(l.label()), bodyF.lineHeight);
                ly += bodyF.lineHeight + 6;
            }
        }
        for (int i = 0; i < credits.size(); i++) {
            for (Placed p : credits.get(i)) link(p.link(), left + p.x(), creditsY + i * smallF.lineHeight, p.w(), smallF.lineHeight);
        }

        part(y0, end - y0, (b, oy) -> {
            b.fill(0, oy + y0, w, end - y0, theme.ink());
            sky(b, oy + y0, w, skyH);
            if (logo != null) image(b, logo, left, oy + innerTop, 260, logoH, 0, theme.ink(), 0xFFFFFFFF, 0.5f, 0.5f);
            float ty = oy + innerTop + logoH + logoGap;
            for (String line : tagline) {
                SiteDraw.text(b, bodyF, line, left, ty, theme.textSoft());
                ty += bodyF.lineHeight;
            }
            for (int i = 0; i < n; i++) {
                WikiSite.Column c = footer.columns().get(i);
                float docY = innerTop + colsTop + cy[i];
                SiteDraw.text(b, headF, c.title(), cx[i], oy + docY, theme.accent());
                docY += headF.lineHeight + 10;
                for (int j = 0; j < c.links().size(); j++) {
                    String label = c.links().get(j).label();
                    float lw = bodyF.width(label);
                    int color = hot(cx[i], docY + 3, lw, bodyF.lineHeight) ? theme.accentHi() : theme.text();
                    SiteDraw.text(b, bodyF, label, cx[i], oy + docY + 3, color);
                    underline(b, bodyF, cx[i], oy + docY + 3, lw, color);
                    String tag = c.tags().get(j);
                    if (!tag.isEmpty()) { // .promo-tag
                        float tx = cx[i] + lw + 6, th = tagF.lineHeight + 2;
                        float tyy = oy + docY + 3 + (bodyF.lineHeight - th) / 2;
                        outline(b, tx, tyy, tagF.width(tag) + 14, th, 4, 1, WikiTheme.alpha(theme.line(), 0x4D));
                        SiteDraw.text(b, tagF, tag, tx + 7, tyy + 1, theme.keyText());
                    }
                    docY += bodyF.lineHeight + 6;
                }
            }
            SiteDraw.hline(b, boxX, oy + bottomTop, boxW, theme.line());
            for (int i = 0; i < credits.size(); i++) {
                float docY = creditsY + i * smallF.lineHeight;
                for (Placed p : credits.get(i)) {
                    boolean link = p.link() != null;
                    int color = link ? (hot(left + p.x(), docY, p.w(), smallF.lineHeight) ? theme.accentHi() : theme.text()) : theme.textDim();
                    SiteDraw.text(b, smallF, p.text(), left + p.x(), oy + docY, color);
                    if (link) underline(b, smallF, left + p.x(), oy + docY, p.w(), color);
                }
            }
            float dy = oy + disclaimerY;
            for (String line : disclaimer) {
                SiteDraw.text(b, smallF, line, left, dy, theme.textDim());
                dy += smallF.lineHeight;
            }
            if (!footer.built().isEmpty()) SiteDraw.text(b, smallF, footer.built(), left, oy + builtY, theme.textDim());
        });
    }

    /** Neighbouring words of one link become one piece (one hover, one underline across the space), as on the site. */
    private static List<List<Placed>> joinLinks(List<List<Placed>> lines, float space) {
        List<List<Placed>> out = new java.util.ArrayList<>();
        for (List<Placed> line : lines) {
            List<Placed> joined = new java.util.ArrayList<>();
            for (Placed p : line) {
                Placed last = joined.isEmpty() ? null : joined.get(joined.size() - 1);
                if (last != null && p.link() != null && p.link().equals(last.link()) && p.x() - (last.x() + last.w()) <= space + 0.01f) {
                    joined.set(joined.size() - 1, new Placed(last.text() + " " + p.text(), last.x(), last.bold(), last.link(), p.x() + p.w() - last.x()));
                } else joined.add(p);
            }
            out.add(joined);
        }
        return out;
    }

    /** The pixel sky (cover, centre 70%, shown nearest) faded in from the page at the top and out at the bottom: bands of a few device px. */
    private void sky(RenderBackend b, float y, int w, int h) {
        WikiIndex.Image img = footer.sky();
        RenderBackend.Texture t = img == null ? null : Assets.texture(b, img.path());
        if (t == null) return;
        float k = Math.max(w / (float) img.w(), h / (float) img.h()), iw = img.w() * k, ih = img.h() * k;
        float fu = Math.min(1, w / iw), fv = Math.min(1, h / ih), u0 = (1 - fu) / 2, v0 = (1 - fv) * 0.7f;
        float band = 3f / b.guiScale();
        for (float by = 0; by < h; by += band) {
            float f = (by + band / 2) / h, a = f < 0.45f ? f / 0.45f : f <= 0.7f ? 1 : (1 - f) / 0.3f;
            float bh = Math.min(band, h - by);
            int tint = Math.round(255 * Math.max(0, Math.min(1, a))) << 24 | 0xFFFFFF;
            b.blit(t, 0, y + by, w, bh, u0, v0 + fv * by / h, u0 + fu, v0 + fv * (by + bh) / h, tint);
        }
    }
}
