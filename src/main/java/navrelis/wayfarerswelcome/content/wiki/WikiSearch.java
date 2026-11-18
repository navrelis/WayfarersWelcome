package navrelis.wayfarerswelcome.content.wiki;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Ranked full-text search over titles, summaries, headings and body text (spoilers left out, like the site). All text is
 * lowercased once when built; a query is split into words and every word must match somewhere (as a word prefix or, for
 * less, inside a word). Pure and allocation-light enough to run on every keystroke over the whole bundle.
 */
public final class WikiSearch {
    /** anchor and heading: the best matching section, both null for a hit in the title or summary; snippet: one line around the hit. */
    public record Result(String slug, String title, String anchor, String heading, String snippet) {}

    /** One searchable page: sections in page order; the first has a null anchor (text before the first heading). */
    public record Entry(String slug, String title, String summary, List<Section> sections) {}

    public record Section(String anchor, String heading, String text) {}

    private record Text(String original, String lower) {
        static Text of(String s) {
            char[] c = s.toCharArray();
            for (int i = 0; i < c.length; i++) c[i] = Character.isLetterOrDigit(c[i]) ? Character.toLowerCase(c[i]) : ' ';
            return new Text(s, " " + new String(c) + " ");
        }
    }

    private record Prepared(Entry entry, int position, Text title, Text summary, Text[] headings, Text[] bodies) {}

    private static final int SNIPPET = 90;
    private final List<Prepared> entries = new ArrayList<>();

    public WikiSearch(List<Entry> entries) {
        for (Entry e : entries) {
            Text[] headings = new Text[e.sections().size()], bodies = new Text[e.sections().size()];
            for (int i = 0; i < headings.length; i++) {
                Section s = e.sections().get(i);
                headings[i] = Text.of(s.heading() == null ? "" : s.heading());
                bodies[i] = Text.of(s.text());
            }
            this.entries.add(new Prepared(e, this.entries.size(), Text.of(e.title()), Text.of(e.summary()), headings, bodies));
        }
    }

    /** Every page and mod page of a bundle (pages first, in index order). Reads each page once. */
    public static WikiSearch of(WikiIndex index) {
        List<Entry> entries = new ArrayList<>();
        for (WikiIndex.PageInfo p : index.pages()) entries.add(entry(p.slug(), p.title(), p.summary(), index.document(p.slug())));
        for (WikiIndex.Mod m : index.mods()) {
            String slug = "mods/" + m.slug();
            String text = index.text(slug);
            String summary = m.summary() + " " + String.join(" ", m.authors()) + " " + m.category();
            entries.add(entry(slug, m.name(), summary, text == null ? null : WikiParser.parse(text)));
        }
        return new WikiSearch(entries);
    }

    /** A search entry from a parsed page (doc may be null: title and summary only). */
    public static Entry entry(String slug, String title, String summary, WikiDoc doc) {
        List<Section> sections = new ArrayList<>();
        String anchor = null, heading = null;
        StringBuilder text = new StringBuilder();
        if (doc != null) {
            for (WikiBlock b : doc.blocks()) {
                if (b instanceof WikiBlock.Heading h) {
                    sections.add(new Section(anchor, heading, text.toString()));
                    anchor = h.id();
                    heading = WikiDoc.plain(h.spans());
                    text.setLength(0);
                } else {
                    WikiDoc.text(b, text, false);
                }
            }
        }
        sections.add(new Section(anchor, heading, text.toString()));
        return new Entry(slug, title, summary == null ? "" : summary, sections);
    }

    /** At most max results, best first; empty for a blank query. */
    public List<Result> search(String query, int max) {
        List<String> terms = new ArrayList<>();
        for (String t : Text.of(query).lower().trim().split(" +")) if (!t.isEmpty()) terms.add(t);
        if (terms.isEmpty() || max <= 0) return List.of();
        record Hit(Prepared p, int score, int section, boolean inBody) {}
        List<Hit> hits = new ArrayList<>();
        for (Prepared p : entries) {
            int total = 0;
            int[] sectionScore = new int[p.headings.length];
            boolean all = true;
            for (String term : terms) {
                int title = score(p.title, term, 100, 40);
                int summary = score(p.summary, term, 12, 4);
                int best = 0;
                for (int i = 0; i < p.headings.length; i++) {
                    int s = score(p.headings[i], term, 30, 10) + Math.min(10, count(p.bodies[i], term) * 2);
                    sectionScore[i] += s;
                    best = Math.max(best, s);
                }
                if (title + summary + best == 0) {
                    all = false;
                    break;
                }
                total += title + summary + best;
            }
            if (!all) continue;
            if (p.title.lower().trim().equals(String.join(" ", terms))) total += 100;
            int section = 0;
            for (int i = 1; i < sectionScore.length; i++) if (sectionScore[i] > sectionScore[section]) section = i;
            boolean titleHit = terms.stream().allMatch(t -> score(p.title, t, 2, 2) > 0 || score(p.summary, t, 2, 2) > 0); // 2: a word prefix scores 1 + 1, not 0
            hits.add(new Hit(p, total, section, !titleHit && sectionScore[section] > 0));
        }
        hits.sort(Comparator.comparingInt((Hit h) -> -h.score).thenComparingInt(h -> h.p.position));
        List<Result> out = new ArrayList<>();
        for (Hit h : hits.subList(0, Math.min(max, hits.size()))) {
            Section s = h.p.entry.sections().get(h.section);
            String snippet;
            if (h.inBody) snippet = snippet(h.p.bodies[h.section], terms.get(0));
            else snippet = h.p.entry.summary().isEmpty() ? snippet(h.p.bodies[0], terms.get(0)) : cut(h.p.entry.summary());
            out.add(h.inBody && s.anchor() != null ? new Result(h.p.entry.slug(), h.p.entry.title(), s.anchor(), s.heading(), snippet)
                    : new Result(h.p.entry.slug(), h.p.entry.title(), null, null, snippet));
        }
        return out;
    }

    /** Whole word: word; word prefix: word / 2; inside a word: inside; else 0. */
    private static int score(Text t, String term, int word, int inside) {
        String s = t.lower();
        int i = s.indexOf(" " + term);
        if (i < 0) return s.indexOf(term) >= 0 ? inside : 0;
        if (s.contains(" " + term + " ")) return word;
        return word / 2 + inside / 2;
    }

    /** Word-prefix occurrences, at most 5. */
    private static int count(Text t, String term) {
        String s = t.lower(), needle = " " + term;
        int n = 0;
        for (int i = s.indexOf(needle); i >= 0 && n < 5; i = s.indexOf(needle, i + needle.length())) n++;
        return n;
    }

    private static String snippet(Text t, String term) {
        int i = t.lower().indexOf(" " + term);
        if (i < 0) i = Math.max(0, t.lower().indexOf(term) - 1);
        String s = t.original();
        int start = Math.max(0, i - SNIPPET / 3);
        while (start > 0 && start > i - SNIPPET / 2 && s.charAt(start - 1) != ' ' && s.charAt(start - 1) != '\n') start--;
        String out = s.substring(start, Math.min(s.length(), start + SNIPPET)).replace('\n', ' ').strip();
        return (start > 0 ? "..." : "") + cut(out);
    }

    private static String cut(String s) {
        s = s.replace('\n', ' ').strip();
        if (s.length() <= SNIPPET) return s;
        int space = s.lastIndexOf(' ', SNIPPET);
        return s.substring(0, space > SNIPPET / 2 ? space : SNIPPET) + "...";
    }
}
