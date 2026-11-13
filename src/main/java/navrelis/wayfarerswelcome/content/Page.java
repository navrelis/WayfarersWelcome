package navrelis.wayfarerswelcome.content;

import java.util.List;

/** A guide page. wayfarer is empty when the page has no mascot line; mascot is the animation name. */
public record Page(String id, String title, String tab, int order, List<Span> wayfarer, String mascot, List<Block> blocks) {}
