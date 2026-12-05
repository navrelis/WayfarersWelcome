package navrelis.wayfarerswelcome.ui;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.WelcomeConfig;

/**
 * Routes a link string: a page of the pack's wiki opens in the guide's wiki reader, everything else (any other http/https
 * link) goes to the browser handler. Pure string work, no Minecraft classes.
 * <p>
 * Wiki forms: {@code https://<host>/<slug>.html#anchor} (host: {@link #host()}) (also http, with or without {@code .html}, with the
 * site root, {@code index.html}, or {@code mods/<mod>.html}), a site-absolute {@code /<slug>}, a relative {@code <slug>},
 * {@code <slug>.html}, {@code mods/<mod>.html}, {@code index.html}, {@code #anchor} (same page) and {@code wiki:<slug>#anchor}.
 */
final class WikiLinks {
    /** The wiki host when welcome.json's {@code variables.wiki} has none. */
    static final String DEFAULT_HOST = "nytheria.pages.dev";
    private static Branding hostFor;
    private static String host = DEFAULT_HOST;
    /** The slug of the wiki's start page. */
    static final String INDEX = "index";
    /** Mod pages: slug {@code mods/<mod>}. */
    static final String MODS = "mods/";

    /** slug: "index", a flat page slug, {@code mods/<mod>}, or "" for the page that is open. anchor: without '#', "" if none. */
    record Target(String slug, String anchor) {
        boolean samePage() {
            return slug.isEmpty();
        }
    }

    private static final Pattern PAGE = Pattern.compile("(?:mods/[a-z0-9][a-z0-9._-]*|[a-z0-9][a-z0-9_-]*)");
    private static final Pattern ANCHOR = Pattern.compile("[A-Za-z0-9._~:-]*");

    private WikiLinks() {}

    /** The in-game wiki target of a link, or empty when the link is not a wiki page (it then goes to the browser). */
    static Optional<Target> route(String link) {
        if (link == null) return Optional.empty();
        String s = link.strip();
        if (s.isEmpty()) return Optional.empty();
        String lower = s.toLowerCase(Locale.ROOT);
        boolean absolute = false;
        if (lower.startsWith("wiki:")) {
            s = s.substring(5);
        } else if (lower.startsWith("https://") || lower.startsWith("http://")) {
            s = s.substring(lower.startsWith("https://") ? 8 : 7);
            int end = s.length();
            for (char c : new char[] {'/', '?', '#'}) {
                int i = s.indexOf(c);
                if (i >= 0) end = Math.min(end, i);
            }
            if (!s.substring(0, end).equalsIgnoreCase(host())) return Optional.empty(); // also not user@host or host:port
            s = s.substring(end);
            absolute = true;
        } else {
            String path = s.contains("#") ? s.substring(0, s.indexOf('#')) : s;
            if (path.contains(":") || path.startsWith("//")) return Optional.empty(); // other schemes (mailto:, file:, ...)
        }
        return parse(s, absolute);
    }

    /** The host of welcome.json's {@code variables.wiki} address (read again when the branding is reloaded), else {@link #DEFAULT_HOST}. */
    static synchronized String host() {
        Branding b = Branding.get();
        if (b != hostFor) {
            hostFor = b;
            host = hostOf(b.dir() == null ? null : WelcomeConfig.load(b.dir().resolve("welcome.json")).variables().get("wiki"));
        }
        return host;
    }

    /** The host of an address ("https://wiki.example.com/x" gives "wiki.example.com"), else {@link #DEFAULT_HOST}. */
    static String hostOf(String url) {
        try {
            String h = url == null ? null : URI.create(url.strip()).getHost();
            return h == null || h.isBlank() ? DEFAULT_HOST : h.toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException e) {
            return DEFAULT_HOST;
        }
    }

    /** [path][?query][#anchor]; an empty path is the start page for a full address and the open page otherwise. */
    private static Optional<Target> parse(String s, boolean absolute) {
        String anchor = "";
        int hash = s.indexOf('#');
        if (hash >= 0) {
            anchor = s.substring(hash + 1);
            s = s.substring(0, hash);
        }
        if (!ANCHOR.matcher(anchor).matches()) return Optional.empty();
        int query = s.indexOf('?');
        if (query >= 0) s = s.substring(0, query);
        s = s.toLowerCase(Locale.ROOT).replaceAll("^/+|/+$", "");
        if (s.endsWith(".html")) s = s.substring(0, s.length() - 5);
        if (s.isEmpty()) return hash >= 0 && !absolute ? Optional.of(new Target("", anchor)) : Optional.of(new Target(INDEX, anchor));
        return PAGE.matcher(s).matches() ? Optional.of(new Target(s, anchor)) : Optional.empty();
    }
}
