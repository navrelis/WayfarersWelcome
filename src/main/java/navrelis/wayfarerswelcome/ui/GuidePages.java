package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import navrelis.wayfarerswelcome.content.Block;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Inline;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;

/**
 * The owner's guide pages (config/wayfarerswelcome/pages/*.md, PageParser's subset) as wiki pages: a "Guide" section in front
 * of the bundle's sections, slugs {@code guide/<id>}, the menu names from the pages' tabs. A page's leading "# " heading
 * becomes its title in the hero; "# " and "## " headings are the site's section headings; "> " lines a note box without a
 * title; ::tip:: a tip box with the given tip; ::ram-check:: a box with the allocated memory and its verdict. A link to a wiki
 * page the wiki does not have (any page when the pack shows no wiki) is plain text; web addresses stay links (copied on click).
 */
final class GuidePages {
    static final String SECTION = "Guide", PREFIX = "guide/";

    private GuidePages() {}

    static String slug(Page p) {
        return PREFIX + p.id();
    }

    static WikiIndex index(Content content, WikiIndex bundle, List<Span> tip) {
        return index(content, bundle, tip, null);
    }

    /** The bundle with the guide's pages in front. tip: the tip a ::tip:: shows (null: none); choice: the title of the pack choice page (null: none). */
    static WikiIndex index(Content content, WikiIndex bundle, List<Span> tip, String choice) {
        List<String> slugs = new ArrayList<>();
        List<WikiIndex.PageInfo> infos = new ArrayList<>();
        Map<String, WikiDoc> docs = new LinkedHashMap<>();
        Predicate<String> known = s -> bundle.page(s) != null || s.startsWith(WikiLinks.MODS) && bundle.mod(s.substring(WikiLinks.MODS.length())) != null;
        for (Page p : content.pages()) {
            String slug = slug(p);
            WikiDoc doc = doc(p, content, tip, known);
            slugs.add(slug);
            infos.add(new WikiIndex.PageInfo(slug, p.tab(), SECTION, p.order(), "", "", null));
            docs.put(slug, doc);
        }
        if (choice != null) { // the page itself is drawn by PackPage
            slugs.add(PackPage.SLUG);
            infos.add(new WikiIndex.PageInfo(PackPage.SLUG, choice, SECTION, Integer.MAX_VALUE, "", "", null));
            docs.put(PackPage.SLUG, new WikiDoc(choice, List.of()));
        }
        return bundle.withPages(new WikiIndex.Section(SECTION, "", List.copyOf(slugs)), infos, docs);
    }

    /** One page as a wiki document; its title is the leading "# " heading's text, else the page's title. known: the wiki slugs a link may open. */
    static WikiDoc doc(Page p, Content content, List<Span> tip, Predicate<String> known) {
        List<Block> blocks = p.blocks();
        String title = p.title();
        int from = 0;
        if (!blocks.isEmpty() && blocks.get(0) instanceof Block.Heading h && h.level() == 1) {
            title = Inline.plain(h.spans()).strip();
            from = 1;
        }
        List<WikiBlock> out = new ArrayList<>();
        List<WikiBlock.Item> items = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (Block b : blocks.subList(from, blocks.size())) {
            if (b instanceof Block.Bullet bl) {
                items.add(new WikiBlock.Item(0, false, 0, -1, spans(bl.spans(), known)));
                continue;
            }
            if (!items.isEmpty()) {
                out.add(new WikiBlock.ListBlock(List.copyOf(items)));
                items.clear();
            }
            switch (b) {
                case Block.Heading h -> out.add(new WikiBlock.Heading(2, id(Inline.plain(h.spans()), ids), spans(h.spans(), known)));
                case Block.Paragraph para -> out.add(new WikiBlock.Paragraph(spans(para.spans(), known)));
                case Block.Callout c -> out.add(new WikiBlock.Callout("note", "", List.of(new WikiBlock.Paragraph(spans(c.spans(), known)))));
                case Block.Tip t -> {
                    if (tip != null) out.add(new WikiBlock.Callout("tip", "Tip", List.of(new WikiBlock.Paragraph(spans(tip, known)))));
                }
                case Block.RamCheck r -> out.add(ramCheck(content));
                case Block.Bullet bl -> {}
            }
        }
        if (!items.isEmpty()) out.add(new WikiBlock.ListBlock(List.copyOf(items)));
        return new WikiDoc(title, out);
    }

    /** The allocated memory against the pack's recommendation (Runtime.maxMemory() is a little under -Xmx: 5 % slack). */
    private static WikiBlock ramCheck(Content content) {
        float allocated = Content.allocatedGb();
        float recommended = content.ramNumber("ram_recommended_gb", 10), minimum = content.ramNumber("ram_minimum_gb", 8);
        String kind, verdict;
        if (allocated >= recommended * 0.95f) {
            kind = "tip";
            verdict = "That is enough. You are all set.";
        } else if (allocated >= minimum * 0.95f) {
            kind = "note";
            verdict = "This works, but more memory runs smoother.";
        } else {
            kind = "warning";
            verdict = "Too little. Raise the memory in your launcher.";
        }
        String text = "Recommended " + content.variables().getOrDefault("ram_recommended_gb", "10") + " GB, minimum "
                + content.variables().getOrDefault("ram_minimum_gb", "8") + " GB. " + verdict;
        return new WikiBlock.Callout(kind, String.format(Locale.ROOT, "Allocated: %.1f GB", allocated),
                List.of(new WikiBlock.Paragraph(List.of(new WikiSpan(text, 0, null)))));
    }

    /** A heading's anchor: lower case words joined by '-', unique in the page. */
    private static String id(String text, Set<String> ids) {
        String base = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (base.isEmpty()) base = "section";
        String id = base;
        for (int n = 2; !ids.add(id); n++) id = base + "-" + n;
        return id;
    }

    static List<WikiSpan> spans(List<Span> spans, Predicate<String> known) {
        List<WikiSpan> out = new ArrayList<>();
        for (Span s : spans) {
            int flags = (s.bold() ? WikiSpan.BOLD : 0) | (s.italic() ? WikiSpan.ITALIC : 0) | (s.key() ? WikiSpan.KEY : 0);
            out.add(new WikiSpan(s.text(), flags, link(s.link(), known)));
        }
        return out;
    }

    /** Web addresses as they are; a relative wiki address ("troubleshooting", "/mods/sodium.html") as a wiki: link, or null (plain text) when the wiki has no such page. */
    private static String link(String link, Predicate<String> known) {
        if (link == null || link.startsWith("https://") || link.startsWith("http://")) return link;
        var target = WikiLinks.route(link).filter(t -> !t.samePage());
        if (target.isPresent() && !known.test(target.get().slug())) return null;
        return target.map(t -> "wiki:" + t.slug() + (t.anchor().isEmpty() ? "" : "#" + t.anchor())).orElse(link);
    }
}
