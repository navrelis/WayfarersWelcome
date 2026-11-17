package navrelis.wayfarerswelcome.render;

/** Exact area (box) downscale of ARGB pixels, premultiplied alpha. Pure; no GL, no AWT. */
public final class Downscale {
    private Downscale() {}

    /**
     * The w x h image {@code argb} (row by row, 0xAARRGGBB, straight alpha) resampled to tw x th, each output pixel the
     * exact average of the source area it covers (partial source pixels weighted by overlap). Colour channels are averaged
     * premultiplied by alpha, then un-premultiplied and rounded, so transparent pixels do not darken the result.
     */
    public static int[] area(int[] argb, int w, int h, int tw, int th) {
        if (w < 1 || h < 1 || argb.length < w * h) throw new IllegalArgumentException("bad source " + w + "x" + h);
        if (tw < 1 || th < 1 || tw > w || th > h) throw new IllegalArgumentException("bad target " + tw + "x" + th + " for " + w + "x" + h);
        if (tw == w && th == h) return argb.clone();
        int[] out = new int[tw * th];
        double sx = (double) w / tw, sy = (double) h / th;
        for (int ty = 0; ty < th; ty++) {
            double y0 = ty * sy, y1 = y0 + sy;
            int iy0 = (int) y0, iy1 = Math.min(h, (int) Math.ceil(y1));
            for (int tx = 0; tx < tw; tx++) {
                double x0 = tx * sx, x1 = x0 + sx;
                int ix0 = (int) x0, ix1 = Math.min(w, (int) Math.ceil(x1));
                double a = 0, r = 0, g = 0, b = 0, weight = 0;
                for (int y = iy0; y < iy1; y++) {
                    double wy = Math.min(y + 1, y1) - Math.max(y, y0);
                    for (int x = ix0; x < ix1; x++) {
                        double k = wy * (Math.min(x + 1, x1) - Math.max(x, x0));
                        int p = argb[y * w + x], pa = p >>> 24;
                        double ka = k * pa;
                        a += ka;
                        r += ka * ((p >> 16) & 0xFF);
                        g += ka * ((p >> 8) & 0xFF);
                        b += ka * (p & 0xFF);
                        weight += k;
                    }
                }
                if (a <= 0) continue; // fully transparent
                int oa = clamp(Math.round(a / weight));
                out[ty * tw + tx] = oa << 24 | clamp(Math.round(r / a)) << 16 | clamp(Math.round(g / a)) << 8 | clamp(Math.round(b / a));
            }
        }
        return out;
    }

    private static int clamp(long v) {
        return (int) Math.max(0, Math.min(255, v));
    }
}
