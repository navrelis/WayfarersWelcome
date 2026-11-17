package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The wiki reader's history: pages visited, a position in it, and the scroll each page was left at. Pure. */
final class WikiNav {
    static final int MAX = 64;

    /** anchor: null when the page was opened at its top; scroll: where it was left (GUI pixels). */
    record Entry(String slug, String anchor, int scroll) {}

    private final List<Entry> entries = new ArrayList<>();
    private int at = -1;

    Entry current() {
        return at < 0 ? null : entries.get(at);
    }

    boolean canBack() {
        return at > 0;
    }

    boolean canForward() {
        return at >= 0 && at < entries.size() - 1;
    }

    /**
     * Goes to a page, forgetting what could have been reached by going forward. leaveScroll: the scroll of the page being left.
     * Visiting the page that is already shown with the same anchor adds nothing (false).
     */
    boolean visit(String slug, String anchor, int leaveScroll) {
        remember(leaveScroll);
        Entry cur = current();
        if (cur != null && cur.slug().equals(slug) && Objects.equals(cur.anchor(), anchor)) return false;
        while (entries.size() > at + 1) entries.remove(entries.size() - 1);
        entries.add(new Entry(slug, anchor, 0));
        at++;
        if (entries.size() > MAX) {
            entries.remove(0);
            at--;
        }
        return true;
    }

    /** One step back; the entry reached (with the scroll it was left at), or null at the start. */
    Entry back(int leaveScroll) {
        if (!canBack()) return null;
        remember(leaveScroll);
        return entries.get(--at);
    }

    Entry forward(int leaveScroll) {
        if (!canForward()) return null;
        remember(leaveScroll);
        return entries.get(++at);
    }

    private void remember(int scroll) {
        Entry cur = current();
        if (cur != null) entries.set(at, new Entry(cur.slug(), cur.anchor(), scroll));
    }
}
