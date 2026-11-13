package navrelis.wayfarerswelcome.content;

/** A run of inline text with one style. link is null when the run is not a link. */
public record Span(String text, boolean bold, boolean italic, boolean key, String link) {
    public static Span plain(String text) {
        return new Span(text, false, false, false, null);
    }
}
