package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.ui.GuideView.Rect;
import org.junit.jupiter.api.Test;

class SiteMenuPanelTest {
    private static List<SiteList.Row> pages(int n) {
        List<SiteList.Row> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) rows.add(SiteList.Row.page("p" + i, "Page number " + i));
        return rows;
    }

    private static boolean overlap(Rect a, Rect b) {
        return a.x() < b.right() && b.x() < a.right() && a.y() < b.bottom() && b.y() < a.bottom();
    }

    @Test
    void threeColumnsInsideTheWrapWithoutOverlap() {
        for (float scale : new float[] {1, 1.25f}) {
            for (int w : new int[] {1920, 1600, 1280}) {
                SiteMenuPanel p = SiteMenuPanel.of(pages(32), w, SiteHeader.H, 2000, scale);
                String at = w + "@" + scale;
                assertEquals(new Rect(0, SiteHeader.H, w, p.box.h()), p.box, at + ": full width directly under the header");
                assertEquals(32, p.cells.size());
                TreeSet<Integer> columns = new TreeSet<>();
                int wrap = Math.min(SiteMenuPanel.WRAP, w);
                for (Rect c : p.cells) {
                    columns.add(c.x());
                    assertTrue(c.x() >= (w - wrap) / 2 + SiteMenuPanel.PAD_X && c.right() <= (w + wrap) / 2 - SiteMenuPanel.PAD_X, at + ": inside the wrap " + c);
                    assertTrue(c.h() >= SiteMenuPanel.ROW, at + ": rows are at least 44 high");
                    assertTrue(c.y() >= 1 + SiteMenuPanel.PAD_TOP && c.bottom() <= p.box.h(), at + ": inside the panel " + c);
                }
                assertEquals(3, columns.size(), at + ": three columns");
                int colW = p.cells.get(0).w();
                int[] xs = columns.stream().mapToInt(Integer::intValue).toArray();
                assertEquals(SiteMenuPanel.GAP, xs[1] - xs[0] - colW, at + ": the column gap");
                for (int i = 0; i < p.cells.size(); i++) {
                    for (int j = i + 1; j < p.cells.size(); j++) assertFalse(overlap(p.cells.get(i), p.cells.get(j)), at + ": rows " + i + " and " + j);
                }
                assertEquals(0, p.maxScroll(), at + ": it all fits a tall window");
            }
        }
    }

    @Test
    void theColumnsFillInOrderToTheLeastHeight() {
        SiteMenuPanel p = SiteMenuPanel.of(pages(10), 1920, SiteHeader.H, 2000, 1);
        int[] per = new int[3];
        int lastX = -1, lastY = -1;
        for (Rect c : p.cells) {
            per[c.x() == p.cells.get(0).x() ? 0 : c.x() == p.cells.get(p.cells.size() - 1).x() ? 2 : 1]++;
            assertTrue(c.x() > lastX || c.x() == lastX && c.y() > lastY, "reading order: down a column, then the next column");
            lastX = c.x();
            lastY = c.y();
        }
        assertArrayEquals(new int[] {4, 4, 2}, per, "like CSS columns: as tall as the tallest needs, filled in order");
    }

    @Test
    void groupsStayWholeInOneColumn() {
        List<SiteList.Row> rows = new ArrayList<>();
        for (String g : new String[] {"A", "B", "C"}) {
            rows.add(new SiteList.Row(SiteList.Kind.GROUP, "", g, null, null, ""));
            for (int i = 0; i < 4; i++) rows.add(SiteList.Row.page(g + i, g + " page " + i));
        }
        SiteMenuPanel p = SiteMenuPanel.of(rows, 1920, SiteHeader.H, 2000, 1);
        assertEquals(SiteMenuPanel.TITLE_H, p.cells.get(0).h());
        for (int g = 0; g < 3; g++) {
            int x = p.cells.get(g * 5).x();
            for (int i = 1; i <= 4; i++) assertEquals(x, p.cells.get(g * 5 + i).x(), "a group is not split over columns");
        }
        assertEquals(3, p.cells.stream().map(Rect::x).distinct().count());
    }

    @Test
    void aLongTitleWrapsAndStaysInItsColumn() {
        List<SiteList.Row> rows = List.of(SiteList.Row.page("x", "A very long page title that certainly does not fit on one line of a column of this width, and then some more words"));
        SiteMenuPanel p = SiteMenuPanel.of(rows, 1920, SiteHeader.H, 2000, 1);
        assertTrue(p.cells.get(0).h() > SiteMenuPanel.ROW, "more than one line: " + p.cells.get(0));
        assertTrue(p.cells.get(0).bottom() <= p.box.h());
    }

    @Test
    void aShortWindowScrollsAndKeepsRowsReachable() {
        SiteMenuPanel p = SiteMenuPanel.of(pages(60), 1280, SiteHeader.H, 300, 1);
        assertEquals(300, p.box.h(), "never taller than the room");
        assertTrue(p.maxScroll() > 0);
        assertTrue(p.scrollBy(-3));
        assertTrue(p.scroll > 0);
        p.reveal("p59");
        int y = p.box.y() + p.cells.get(59).y() - p.scroll;
        assertTrue(y >= p.box.y() && y + p.cells.get(59).h() <= p.box.bottom(), "the revealed row is in view");
        Rect c = p.cells.get(59);
        assertEquals("p59", p.rowAt(c.x() + 5, y + 5).slug(), "a click lands on the scrolled row");
    }

    @Test
    void theRealSectionsFitTheirPanels() {
        WikiIndex index = WikiPanel.bundle();
        for (WikiIndex.Section s : index.sections()) {
            List<SiteList.Row> rows = new ArrayList<>();
            for (String slug : s.pages()) if (index.page(slug) != null) rows.add(SiteList.Row.page(slug, index.page(slug).title()));
            SiteMenuPanel p = SiteMenuPanel.of(rows, 1920, SiteHeader.H, 1000, 1);
            for (Rect c : p.cells) assertTrue(c.bottom() <= p.box.h() && c.x() >= 0 && c.right() <= 1920, s.name() + " " + c);
        }
    }

    @Test
    void aSectionKeepsTheSitesHubLabel() {
        assertEquals("Install & server", SiteHeader.label("Server"));
        assertEquals("World", SiteHeader.label("World"));
        assertEquals("Guide", SiteHeader.label("Guide"));
    }
}
