package navrelis.wayfarerswelcome.content;

import java.util.List;

/** One block of a page body. */
public sealed interface Block {
    record Heading(int level, List<Span> spans) implements Block {}

    record Paragraph(List<Span> spans) implements Block {}

    record Bullet(List<Span> spans) implements Block {}

    record Callout(List<Span> spans) implements Block {}

    record RamCheck() implements Block {}

    record Tip() implements Block {}
}
