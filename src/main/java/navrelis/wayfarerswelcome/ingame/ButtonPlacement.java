package navrelis.wayfarerswelcome.ingame;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Where the "Wayfarer's Guide" button goes on the title and pause screen, as a pure function over the other widgets'
 * rectangles so it can be unit tested. It never overlaps another widget unless the screen has no free spot at all.
 *
 * <ol>
 *   <li>If the widgets contain a row of small square buttons (a modpack's Discord, wiki, bug icons: at least two of the
 *       same size on one line, each at most {@value #ROW_GAP} px from the next), a square icon button of the same size
 *       goes at the right end of the lowest such row, with the row's gap, else at its left end, whatever the free space
 *       below.</li>
 *   <li>Default: one gap below the lowest widget, lined up with the lowest wide button (200 wide, centred otherwise).</li>
 *   <li>If that overlaps small square buttons the first rule did not take as a row, a square icon button of the same
 *       size goes at the end of their line, with its gap.</li>
 *   <li>Otherwise the free spot nearest to the default: under any widget, or above the topmost one.</li>
 *   <li>Last resort: the default.</li>
 * </ol>
 */
public final class ButtonPlacement {
    public static final int TEXT_W = 200;
    public static final int H = 20;
    static final int MIN_MATCH_W = 150;
    static final int GAP = 4;
    static final int BOTTOM_MARGIN = 12;
    static final int MAX_ICON = 24;
    static final int ROW_GAP = 8;

    public record Box(int x, int y, int w, int h) {
        int right() {
            return x + w;
        }

        int bottom() {
            return y + h;
        }

        boolean overlaps(Box o) {
            return x < o.right() && o.x < right() && y < o.bottom() && o.y < bottom();
        }
    }

    /** The button's rectangle; icon = a square icon button with a tooltip instead of the text button. */
    public record Result(Box box, boolean icon) {}

    private ButtonPlacement() {
    }

    /** widgets: the visible widgets of the screen, without the guide button. */
    public static Result place(List<Box> widgets, int screenW, int screenH) {
        List<Box> iconRow = lowestIconRow(widgets);
        if (iconRow != null) {
            Box left = iconRow.get(0), right = iconRow.get(iconRow.size() - 1);
            int gap = Math.max(1, right.x() - iconRow.get(iconRow.size() - 2).right());
            for (Box c : new Box[] {new Box(right.right() + gap, right.y(), right.w(), right.h()),
                    new Box(left.x() - gap - left.w(), left.y(), left.w(), left.h())}) {
                if (free(c, widgets, screenW, screenH)) return new Result(c, true);
            }
        }

        Box lowest = null; // the lowest full-height button (not the copyright text), the widest if several share the bottom
        int bottom = 0;
        for (Box b : widgets) {
            bottom = Math.max(bottom, b.bottom());
            if (b.h() >= H && (lowest == null || b.bottom() > lowest.bottom() || b.bottom() == lowest.bottom() && b.w() > lowest.w())) {
                lowest = b;
            }
        }
        boolean wide = lowest != null && lowest.w() >= MIN_MATCH_W;
        int w = wide ? lowest.w() : TEXT_W;
        int x = wide ? lowest.x() : screenW / 2 - w / 2;
        Box def = new Box(x, Math.min(bottom + GAP, screenH - H - BOTTOM_MARGIN), w, H);
        List<Box> hit = widgets.stream().filter(def::overlaps).toList();
        if (hit.isEmpty()) return new Result(def, false);

        if (hit.stream().allMatch(ButtonPlacement::smallSquare)) {
            Box first = hit.get(0);
            List<Box> row = widgets.stream().filter(b -> smallSquare(b) && b.y() == first.y() && b.h() == first.h())
                    .sorted(Comparator.comparingInt(Box::x)).toList();
            Box left = row.get(0), right = row.get(row.size() - 1);
            int gap = row.size() > 1 ? Math.max(1, row.get(row.size() - 1).x() - row.get(row.size() - 2).right()) : GAP;
            for (Box c : new Box[] {new Box(right.right() + gap, right.y(), right.w(), right.h()),
                    new Box(left.x() - gap - left.w(), left.y(), left.w(), left.h())}) {
                if (free(c, widgets, screenW, screenH)) return new Result(c, true);
            }
        }

        List<Integer> ys = new ArrayList<>();
        int top = Integer.MAX_VALUE;
        for (Box b : widgets) {
            ys.add(b.bottom() + GAP);
            top = Math.min(top, b.y());
        }
        ys.add(top - GAP - H);
        Box best = null;
        for (int y : ys) {
            Box c = new Box(def.x(), y, def.w(), H);
            if (free(c, widgets, screenW, screenH)
                    && (best == null || Math.abs(c.y() - def.y()) < Math.abs(best.y() - def.y()))) {
                best = c;
            }
        }
        return new Result(best != null ? best : def, false);
    }

    /** The lowest run of at least two same-size small squares on one line with gaps of 0..ROW_GAP, sorted by x; null if none. */
    private static List<Box> lowestIconRow(List<Box> widgets) {
        List<Box> sorted = widgets.stream().filter(ButtonPlacement::smallSquare)
                .sorted(Comparator.comparingInt(Box::y).thenComparingInt(Box::w).thenComparingInt(Box::x)).toList();
        List<Box> best = null, run = new ArrayList<>();
        for (int i = 0; i <= sorted.size(); i++) {
            Box b = i < sorted.size() ? sorted.get(i) : null;
            Box last = run.isEmpty() ? null : run.get(run.size() - 1);
            if (b == null || last != null && !(last.y() == b.y() && last.w() == b.w() && b.x() - last.right() >= 0 && b.x() - last.right() <= ROW_GAP)) {
                if (run.size() >= 2 && (best == null || run.get(0).y() >= best.get(0).y())) best = run;
                run = new ArrayList<>();
            }
            if (b != null) run.add(b);
        }
        return best;
    }

    private static boolean smallSquare(Box b) {
        return b.w() == b.h() && b.w() <= MAX_ICON;
    }

    private static boolean free(Box c, List<Box> widgets, int screenW, int screenH) {
        return c.x() >= 0 && c.y() >= 0 && c.right() <= screenW && c.bottom() <= screenH && widgets.stream().noneMatch(c::overlaps);
    }
}
