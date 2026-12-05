package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LinkNoticeTest {
    @Test
    void onlyPlainWebLinksAreCopied() {
        assertTrue(LinkNotice.isCopyableLink("https://nytheria.pages.dev"));
        assertTrue(LinkNotice.isCopyableLink("http://example.com/a?b=c"));
        assertTrue(LinkNotice.isCopyableLink("HTTPS://discord.gg/abc"));
        assertFalse(LinkNotice.isCopyableLink("file:///C:/Windows/System32/calc.exe"));
        assertFalse(LinkNotice.isCopyableLink("https://x.com/a b"));
        assertFalse(LinkNotice.isCopyableLink("https://x.com/\"&calc"));
        assertFalse(LinkNotice.isCopyableLink("javascript:alert(1)"));
        assertFalse(LinkNotice.isCopyableLink("https:///nohost"));
        assertFalse(LinkNotice.isCopyableLink("ftp://example.com"));
        assertFalse(LinkNotice.isCopyableLink("https://x.com/" + "a".repeat(2048)));
        assertFalse(LinkNotice.isCopyableLink(""));
        assertFalse(LinkNotice.isCopyableLink(null));
    }

    @Test
    void showsAfterACopyAndGoesAfterItsTime() {
        LinkNotice n = new LinkNotice();
        assertFalse(n.visible(0), "nothing before the first copy");
        assertEquals(0, n.alpha(0));
        n.show(10);
        assertTrue(n.visible(10));
        assertEquals(1, n.alpha(10));
        assertEquals(1, n.alpha(10 + LinkNotice.SHOW - LinkNotice.FADE));
        float fading = n.alpha(10 + LinkNotice.SHOW - LinkNotice.FADE / 2);
        assertTrue(fading > 0.4f && fading < 0.6f, "half way through the fade: " + fading);
        assertFalse(n.visible(10 + LinkNotice.SHOW), "gone after its time");
        assertEquals(0, n.alpha(10 + LinkNotice.SHOW));
    }

    @Test
    void aSecondCopyStartsItAgain() {
        LinkNotice n = new LinkNotice();
        n.show(10);
        n.show(12);
        assertTrue(n.visible(10 + LinkNotice.SHOW + 1), "the second copy restarted the time");
        assertEquals(1, n.alpha(12.5));
        assertFalse(n.visible(12 + LinkNotice.SHOW));
    }
}
