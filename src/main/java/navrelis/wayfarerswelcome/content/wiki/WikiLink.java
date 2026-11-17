package navrelis.wayfarerswelcome.content.wiki;

/** A link target: a wiki page (slug, optional anchor) or an external address (url). */
public record WikiLink(String slug, String anchor, String url) {
    /** "wiki:slug", "wiki:slug#anchor", "http(s)://..."; null for anything else. */
    public static WikiLink parse(String target) {
        if (target == null) return null;
        if (target.startsWith("https://") || target.startsWith("http://")) return new WikiLink(null, null, target);
        if (!target.startsWith("wiki:")) return null;
        String rest = target.substring(5);
        int hash = rest.indexOf('#');
        String slug = hash < 0 ? rest : rest.substring(0, hash);
        String anchor = hash < 0 || hash == rest.length() - 1 ? null : rest.substring(hash + 1);
        return slug.isEmpty() ? null : new WikiLink(slug, anchor, null);
    }

    public boolean external() {
        return url != null;
    }
}
