package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WikiNavTest {
    @Test
    void startsEmpty() {
        WikiNav nav = new WikiNav();
        assertNull(nav.current());
        assertFalse(nav.canBack());
        assertFalse(nav.canForward());
        assertNull(nav.back(0));
        assertNull(nav.forward(0));
    }

    @Test
    void backAndForwardKeepTheScrollOfEachPage() {
        WikiNav nav = new WikiNav();
        nav.visit("a", null, 0);
        nav.visit("b", "x", 40); // left a at 40
        nav.visit("c", null, 90); // left b at 90
        assertEquals("c", nav.current().slug());
        WikiNav.Entry b = nav.back(15); // left c at 15
        assertEquals("b", b.slug());
        assertEquals(90, b.scroll());
        assertEquals("x", b.anchor());
        assertEquals(40, nav.back(90).scroll());
        assertFalse(nav.canBack());
        assertTrue(nav.canForward());
        assertEquals(90, nav.forward(40).scroll());
        assertEquals(15, nav.forward(90).scroll());
        assertNull(nav.forward(15));
    }

    @Test
    void aNewVisitDropsTheForwardPages() {
        WikiNav nav = new WikiNav();
        nav.visit("a", null, 0);
        nav.visit("b", null, 0);
        nav.back(0);
        assertTrue(nav.canForward());
        nav.visit("c", null, 0);
        assertFalse(nav.canForward());
        assertEquals("a", nav.back(0).slug());
    }

    @Test
    void visitingTheShownPageAgainAddsNothing() {
        WikiNav nav = new WikiNav();
        assertTrue(nav.visit("a", null, 0));
        assertFalse(nav.visit("a", null, 25));
        assertFalse(nav.canBack());
        assertEquals(25, nav.current().scroll(), "the scroll is still remembered");
        assertTrue(nav.visit("a", "heading", 25), "another anchor of the same page is a new stop");
        assertEquals(25, nav.back(0).scroll());
    }

    @Test
    void historyIsCapped() {
        WikiNav nav = new WikiNav();
        for (int i = 0; i < WikiNav.MAX + 10; i++) nav.visit("p" + i, null, 0);
        int steps = 0;
        while (nav.back(0) != null) steps++;
        assertEquals(WikiNav.MAX - 1, steps);
        assertEquals("p10", nav.current().slug());
    }
}
