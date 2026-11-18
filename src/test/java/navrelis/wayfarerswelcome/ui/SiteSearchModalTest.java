package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.ui.GuideView.Rect;
import org.junit.jupiter.api.Test;

class SiteSearchModalTest {
    private static List<SiteList.Row> results(int n) {
        List<SiteList.Row> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) rows.add(new SiteList.Row(SiteList.Kind.RESULT, "p" + i, "Page " + i, "Guides", null, i % 2 == 0 ? "PAGE" : "MOD"));
        return rows;
    }

    private static SiteSearchModal modal(int n, int w, int h) {
        SiteSearchModal m = new SiteSearchModal();
        m.setRows(results(n), "page");
        m.layout(w, h);
        return m;
    }

    @Test
    void thePanelIs680WideCentredTenPercentFromTheTop() {
        SiteSearchModal m = modal(3, 1920, 1080);
        assertEquals(new Rect(620, 108, 680, SiteSearchModal.BAR + 3 * SiteSearchModal.ROW + 2 * SiteSearchModal.LIST_PAD + SiteSearchModal.FOOTER), m.panel);
        assertEquals(new Rect(620, 108 + SiteSearchModal.BAR, 680, 3 * SiteSearchModal.ROW + 12), m.list);
        assertEquals(SiteSearchModal.INPUT_H, m.input.h());
        assertFalse(m.compact);
    }

    @Test
    void theListIsCappedAt76PercentAndScrolls() {
        SiteSearchModal m = modal(30, 1920, 1080);
        assertEquals(1080 * 76 / 100, m.panel.h());
        assertTrue(m.maxScroll() > 0);
        assertEquals(m.panel.bottom() - SiteSearchModal.FOOTER, m.list.bottom());
    }

    @Test
    void anEmptyQueryIsJustTheBarAndTheHint() {
        SiteSearchModal m = new SiteSearchModal();
        m.setRows(List.of(), "");
        m.layout(1280, 720);
        assertEquals(SiteSearchModal.BAR + SiteSearchModal.FOOTER, m.panel.h());
        assertEquals(0, m.list.h());
        assertNull(m.selectedRow());
        m.move(1);
        assertEquals(0, m.selected());
    }

    @Test
    void narrowWindowsUseTheGuttersAndDropTheHint() {
        SiteSearchModal m = modal(30, 360, 640);
        assertTrue(m.compact);
        assertEquals(8, m.panel.x());
        assertEquals(344, m.panel.w());
        assertEquals(12, m.panel.y());
        assertEquals(640 - 24, m.panel.h(), "the panel keeps 12 px at the bottom");
        assertEquals(m.panel.bottom(), m.list.bottom(), "no hint line");
        assertEquals(680, modal(3, 721, 600).panel.w());
        assertFalse(modal(3, 721, 600).compact);
        assertTrue(modal(3, 720, 600).compact, "720 and less is the site's small layout");
    }

    @Test
    void arrowsWrapAndKeepTheSelectionInView() {
        SiteSearchModal m = modal(30, 1280, 720);
        m.move(-1);
        assertEquals(29, m.selected());
        assertEquals(m.maxScroll(), m.scroll(), "the last row is at the bottom");
        m.move(1);
        assertEquals(0, m.selected());
        assertEquals(0, m.scroll());
        for (int i = 0; i < 8; i++) m.move(1);
        int y = m.rowY(m.selected());
        assertTrue(y >= m.list.y() && y + SiteSearchModal.ROW <= m.list.bottom(), "row 8 fully in the list");
        assertEquals("p8", m.selectedRow().slug());
    }

    @Test
    void aNewQueryStartsAtTheTop() {
        SiteSearchModal m = modal(30, 1280, 720);
        m.move(-1);
        m.setRows(results(30), "pag");
        m.layout(1280, 720);
        assertEquals(0, m.selected());
        assertEquals(0, m.scroll());
        m.move(3);
        m.setRows(results(30), "pag"); // the same query again: the selection stays
        assertEquals(3, m.selected());
    }

    @Test
    void theMouseSelectsOnlyWhenItMoves() {
        SiteSearchModal m = modal(5, 1280, 720);
        int x = m.panel.x() + 50, y2 = m.rowY(2) + 5;
        m.pointer(x, y2);
        assertEquals(2, m.selected());
        m.move(1);
        m.pointer(x, y2); // it rests: the keys win
        assertEquals(3, m.selected());
        m.pointer(x, m.rowY(0) + 5);
        assertEquals(0, m.selected());
        m.pointer(5, 5); // outside the rows: nothing changes
        assertEquals(0, m.selected());
        assertEquals("p4", m.click(x, m.rowY(4) + 5).slug());
        assertEquals(4, m.selected());
        assertNull(m.click(x, m.panel.y() + 5), "the bar is not a row");
        assertTrue(m.outside(0, 0));
        assertFalse(m.outside(x, m.panel.y() + 5));
    }

    @Test
    void anInfoRowIsNotSelectable() {
        SiteSearchModal m = new SiteSearchModal();
        m.setRows(List.of(new SiteList.Row(SiteList.Kind.INFO, "", "No results for \"zz\".", "Check the spelling or try a shorter word.", null, "")), "zz");
        m.layout(1280, 720);
        assertEquals(0, m.count());
        assertNull(m.selectedRow());
        assertNull(m.click(m.panel.x() + 50, m.list.y() + 20));
        assertTrue(m.list.h() > 0);
    }

    @Test
    void marksCoverEveryQueryWordInTheText() {
        assertEquals(List.of("0-3"), flat(SiteSearchModal.marks("Waystones", "way")));
        assertEquals(List.of("0-3", "4-8"), flat(SiteSearchModal.marks("Way back", "back way")), "in text order");
        assertEquals(List.of("1-3"), flat(SiteSearchModal.marks("The Wayfarer", "he w")), "the one-letter word marks nothing");
    }

    @Test
    void marksMergeOverlapsAndSkipShortWords() {
        assertEquals(List.of("0-4"), flat(SiteSearchModal.marks("Waystones", "way ays")), "overlapping hits are one mark");
        assertEquals(List.of(), flat(SiteSearchModal.marks("Waystones", "w")));
        assertEquals(List.of(), flat(SiteSearchModal.marks("Waystones", "")));
    }

    private static List<String> flat(List<int[]> marks) {
        return marks.stream().map(m -> m[0] + "-" + m[1]).toList();
    }
}
