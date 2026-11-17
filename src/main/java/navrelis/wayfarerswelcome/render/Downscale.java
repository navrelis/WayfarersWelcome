package navrelis.wayfarerswelcome.render;

/** Resampling of ARGB pixels, premultiplied alpha: an exact area (box) filter when shrinking, bilinear when growing. Pure; no GL, no AWT. */
public final class Downscale {
    private Downscale() {}

    /**
     * The w x h image {@code argb} (row by row, 0xAARRGGBB, straight alpha) resampled to tw x th, each output pixel the
     * exact average of the source area it covers (partial source pixels weighted by overlap). Colour channels are averaged
     * premultiplied by alpha, then un-premultiplied and rounded, so transparent pixels do not darken the result.
     */
    public static int[] area(int[] argb, int w, int h, int tw, int th) {
        if (tw > w || th > h) throw new IllegalArgumentException("bad target " + tw + "x" + th + " for " + w + "x" + h);
        return resample(argb, w, h, tw, th);
    }

    /**
     * The image resampled to any tw x th, each axis on its own: an axis that shrinks (or keeps its size) uses the exact area
     * filter of {@link #area}, an axis that grows is interpolated linearly between pixel centres (edges clamped). Alpha is
     * premultiplied as in {@link #area}. Same size: a copy.
     */
    public static int[] resample(int[] argb, int w, int h, int tw, int th) {
        if (w < 1 || h < 1 || argb.length < w * h) throw new IllegalArgumentException("bad source " + w + "x" + h);
        if (tw < 1 || th < 1) throw new IllegalArgumentException("bad target " + tw + "x" + th + " for " + w + "x" + h);
        if (tw == w && th == h) return argb.clone();
        Taps tx = taps(w, tw), ty = taps(h, th);
        // premultiplied channels a, r*a, g*a, b*a; rows first (w -> tw), then columns (h -> th)
        double[] rows = new double[4 * tw * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < tw; x++) {
                double a = 0, r = 0, g = 0, b = 0;
                for (int k = tx.start[x]; k < tx.start[x + 1]; k++) {
                    int p = argb[y * w + tx.index[k]];
                    double pa = (p >>> 24) * tx.weight[k];
                    a += pa;
                    r += pa * ((p >> 16) & 0xFF);
                    g += pa * ((p >> 8) & 0xFF);
                    b += pa * (p & 0xFF);
                }
                int o = 4 * (y * tw + x);
                rows[o] = a;
                rows[o + 1] = r;
                rows[o + 2] = g;
                rows[o + 3] = b;
            }
        }
        int[] out = new int[tw * th];
        for (int y = 0; y < th; y++) {
            for (int x = 0; x < tw; x++) {
                double a = 0, r = 0, g = 0, b = 0;
                for (int k = ty.start[y]; k < ty.start[y + 1]; k++) {
                    int o = 4 * (ty.index[k] * tw + x);
                    double wk = ty.weight[k];
                    a += wk * rows[o];
                    r += wk * rows[o + 1];
                    g += wk * rows[o + 2];
                    b += wk * rows[o + 3];
                }
                if (a <= 0) continue; // fully transparent
                out[y * tw + x] = clamp(Math.round(a)) << 24 | clamp(Math.round(r / a)) << 16 | clamp(Math.round(g / a)) << 8 | clamp(Math.round(b / a));
            }
        }
        return out;
    }

    /** Source taps of one axis: output i reads index[start[i] .. start[i + 1]) with weights summing to 1. */
    private record Taps(int[] start, int[] index, double[] weight) {}

    private static Taps taps(int n, int tn) {
        int[] start = new int[tn + 1];
        int max = tn <= n ? tn * ((int) Math.ceil((double) n / tn) + 1) : 2 * tn;
        int[] index = new int[max];
        double[] weight = new double[max];
        int k = 0;
        double s = (double) n / tn;
        for (int t = 0; t < tn; t++) {
            start[t] = k;
            if (tn <= n) { // area: the overlap of each source pixel with [t * s, (t + 1) * s)
                double x0 = t * s, x1 = x0 + s;
                for (int i = (int) x0, end = Math.min(n, (int) Math.ceil(x1)); i < end; i++) {
                    double overlap = Math.min(i + 1, x1) - Math.max(i, x0);
                    if (overlap <= 0) continue;
                    index[k] = i;
                    weight[k++] = overlap / s;
                }
            } else { // bilinear between the two nearest source pixel centres
                double c = Math.max(0, Math.min(n - 1, (t + 0.5) * s - 0.5));
                int i0 = (int) Math.floor(c), i1 = Math.min(n - 1, i0 + 1);
                double f = c - i0;
                index[k] = i0;
                weight[k++] = 1 - f;
                if (f > 0 && i1 != i0) {
                    index[k] = i1;
                    weight[k++] = f;
                }
            }
        }
        start[tn] = k;
        return new Taps(start, index, weight);
    }

    private static int clamp(long v) {
        return (int) Math.max(0, Math.min(255, v));
    }
}
