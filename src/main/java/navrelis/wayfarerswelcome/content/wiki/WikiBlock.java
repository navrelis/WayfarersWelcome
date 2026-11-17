package navrelis.wayfarerswelcome.content.wiki;

import java.util.List;

/** One block of a wiki page (docs/wiki-format.md, section 3.2). */
public sealed interface WikiBlock {
    /** level 2..4; id is the anchor. */
    record Heading(int level, String id, List<WikiSpan> spans) implements WikiBlock {}

    record Paragraph(List<WikiSpan> spans) implements WikiBlock {}

    /** A run of list items, nesting given per item. */
    record ListBlock(List<Item> items) implements WikiBlock {}

    /** depth 0..2; number is the shown number of an ordered item (0 for a bullet); task -1 none, 0 open, 1 done. */
    record Item(int depth, boolean ordered, int number, int task, List<WikiSpan> spans) {}

    enum Align { LEFT, CENTER, RIGHT }

    /** Every row has exactly align.size() cells. */
    record Table(List<Align> align, List<List<WikiSpan>> header, List<List<List<WikiSpan>>> rows) implements WikiBlock {}

    record Quote(List<WikiBlock> blocks) implements WikiBlock {}

    record Code(String text) implements WikiBlock {}

    record Rule() implements WikiBlock {}

    /** kind: tip, note, warning, lore or spoiler; title never empty. */
    record Callout(String kind, String title, List<WikiBlock> blocks) implements WikiBlock {}

    /** path relative to the bundle root ("img/shots/a.png"); width and height in pixels; caption may be empty. */
    record Image(String path, int width, int height, String alt, String caption) implements WikiBlock {}
}
