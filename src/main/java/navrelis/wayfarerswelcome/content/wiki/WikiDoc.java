package navrelis.wayfarerswelcome.content.wiki;

import java.util.ArrayList;
import java.util.List;

/** A parsed wiki page. */
public record WikiDoc(String title, List<WikiBlock> blocks) {
    /** Every heading in page order, also those inside callouts. */
    public List<WikiBlock.Heading> headings() {
        List<WikiBlock.Heading> out = new ArrayList<>();
        collect(blocks, out);
        return out;
    }

    private static void collect(List<WikiBlock> blocks, List<WikiBlock.Heading> out) {
        for (WikiBlock b : blocks) {
            if (b instanceof WikiBlock.Heading h) out.add(h);
            else if (b instanceof WikiBlock.Callout c) collect(c.blocks(), out);
            else if (b instanceof WikiBlock.Quote q) collect(q.blocks(), out);
        }
    }

    /** The body as plain text, one block per line. */
    public String plainText() {
        StringBuilder sb = new StringBuilder();
        for (WikiBlock b : blocks) text(b, sb, true);
        return sb.toString();
    }

    /** Appends the plain text of a block; spoilers only when withSpoilers. */
    static void text(WikiBlock block, StringBuilder sb, boolean withSpoilers) {
        switch (block) {
            case WikiBlock.Heading h -> line(sb, h.spans());
            case WikiBlock.Paragraph p -> line(sb, p.spans());
            case WikiBlock.ListBlock l -> l.items().forEach(i -> line(sb, i.spans()));
            case WikiBlock.Table t -> {
                line(sb, joinCells(t.header()));
                for (List<List<WikiSpan>> row : t.rows()) line(sb, joinCells(row));
            }
            case WikiBlock.Quote q -> q.blocks().forEach(b -> text(b, sb, withSpoilers));
            case WikiBlock.Code c -> sb.append(c.text()).append('\n');
            case WikiBlock.Rule r -> {}
            case WikiBlock.Callout c -> {
                if (withSpoilers || !c.kind().equals("spoiler")) {
                    sb.append(c.title()).append('\n');
                    c.blocks().forEach(b -> text(b, sb, withSpoilers));
                }
            }
            case WikiBlock.Image i -> sb.append(i.caption().isEmpty() ? i.alt() : i.caption()).append('\n');
        }
    }

    private static List<WikiSpan> joinCells(List<List<WikiSpan>> cells) {
        List<WikiSpan> out = new ArrayList<>();
        for (List<WikiSpan> c : cells) {
            out.addAll(c);
            out.add(new WikiSpan(" ", 0, null));
        }
        return out;
    }

    private static void line(StringBuilder sb, List<WikiSpan> spans) {
        sb.append(plain(spans)).append('\n');
    }

    /** Plain text of spans; a hard break becomes a space. */
    public static String plain(List<WikiSpan> spans) {
        StringBuilder sb = new StringBuilder();
        for (WikiSpan s : spans) sb.append(s.isBreak() ? " " : s.text());
        return sb.toString();
    }
}
