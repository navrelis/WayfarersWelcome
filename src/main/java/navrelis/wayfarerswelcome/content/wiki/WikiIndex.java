package navrelis.wayfarerswelcome.content.wiki;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import navrelis.wayfarerswelcome.content.Branding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A wiki bundle (docs/wiki-format.md): index.json plus the page files, read from the jar or, for a root starting with
 * {@code config:}, from the config folder (a pack's own wiki; its images are then {@code config:} texture paths too).
 */
public final class WikiIndex {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final String ROOT = "/wayfarerswelcome/wiki/";
    private static final int FORMAT = 1, CACHE = 24;

    /** path: the full classpath path; w, h in pixels. */
    public record Image(String path, int w, int h) {}

    /** A titled run of a hub's pages in its menu; an empty title shows no heading. */
    public record Group(String title, List<String> pages) {}

    /** pages: slugs in the hub's order, the first one is the landing page; groups: the menu's groups (one untitled group of all pages when the bundle has none). */
    public record Section(String name, String icon, List<String> pages, List<Group> groups) {
        public Section {
            if (groups == null || groups.isEmpty()) groups = List.of(new Group("", pages));
        }

        public Section(String name, String icon, List<String> pages) {
            this(name, icon, pages, null);
        }
    }

    public record PageInfo(String slug, String title, String section, int order, String summary, String icon, Image hero) {}

    /** An external address of a mod (CurseForge, wiki, source) with the label of its button. */
    public record Link(String label, String url) {}

    /**
     * modId, file, tags, links and description (the mod's own text, empty when it equals the summary) are empty in a bundle
     * built before they were added.
     */
    public record Mod(String slug, String name, List<String> authors, String category, String type, String environment, String version,
            String summary, boolean custom, boolean key, Image icon, String modId, String file, List<String> tags, List<Link> links,
            String description) {}

    private final String root;
    private WikiSite site = WikiSite.NONE;
    private final List<Section> sections = new ArrayList<>();
    private final List<PageInfo> pages = new ArrayList<>();
    private final List<Mod> mods = new ArrayList<>();
    private final Map<String, PageInfo> pageBySlug = new HashMap<>();
    private final Map<String, Mod> modBySlug = new HashMap<>();
    private final Map<String, WikiDoc> docs = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, WikiDoc> eldest) {
            return size() > CACHE;
        }
    };

    /** Pages that are not files of the bundle (the guide's own pages, see {@link #withPages}): never evicted. */
    private final Map<String, WikiDoc> given = new HashMap<>();
    /** The bundle a {@link #withPages} copy reads its other documents from (sharing its cache), or null. */
    private final WikiIndex base;

    private WikiIndex(String root) {
        this(root, null);
    }

    private WikiIndex(String root, WikiIndex base) {
        this.root = root;
        this.base = base;
    }

    /**
     * This bundle with more pages in front: their own section first, then the bundle's sections; docs holds each new page's
     * document by slug. The bundle itself is not changed.
     */
    public WikiIndex withPages(Section section, List<PageInfo> infos, Map<String, WikiDoc> docs) {
        WikiIndex out = new WikiIndex(root, this);
        out.sections.add(section);
        out.sections.addAll(sections);
        out.pages.addAll(infos);
        out.pages.addAll(pages);
        out.mods.addAll(mods);
        out.pageBySlug.putAll(pageBySlug);
        for (PageInfo p : infos) out.pageBySlug.put(p.slug(), p);
        out.modBySlug.putAll(modBySlug);
        out.site = site;
        out.given.putAll(docs);
        return out;
    }

    /** Whether the jar has a bundle at all: a lookup, nothing is read (the index is a 200 KB parse, see {@link #load()}). */
    public static boolean bundled() {
        return WikiIndex.class.getResource(ROOT + "index.json") != null;
    }

    /** A wiki without pages, sections or home page; it reads no files. */
    public static WikiIndex empty() {
        return new WikiIndex(null);
    }

    /** The bundle in the jar; empty when it is missing or broken (logged). */
    public static WikiIndex load() {
        return load(ROOT);
    }

    /** A bundle at any classpath root (or "config:" root) ending in "/"; empty when index.json is missing or broken (one warning). Never throws. */
    public static WikiIndex load(String root) {
        WikiIndex index = new WikiIndex(root);
        String json = read(root + "index.json");
        if (json == null) {
            LOG.warn("No wiki bundle at {}", root);
            return index;
        }
        try {
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            if (integer(o, "format") != FORMAT) {
                LOG.warn("Wiki bundle at {} has format {}, expected {}; ignored", root, o.get("format"), FORMAT);
                return index;
            }
            for (JsonElement e : array(o, "sections")) {
                JsonObject s = e.getAsJsonObject();
                List<Group> groups = new ArrayList<>();
                for (JsonElement g : array(s, "groups")) groups.add(new Group(string(g.getAsJsonObject(), "title"), strings(g.getAsJsonObject(), "pages")));
                index.sections.add(new Section(string(s, "name"), string(s, "icon"), strings(s, "pages"), groups));
            }
            for (JsonElement e : array(o, "pages")) {
                JsonObject p = e.getAsJsonObject();
                PageInfo info = new PageInfo(string(p, "slug"), string(p, "title"), string(p, "section"), integer(p, "order"),
                        string(p, "summary"), string(p, "icon"), index.image(p.get("hero")));
                index.pages.add(info);
                index.pageBySlug.put(info.slug(), info);
            }
            for (JsonElement e : array(o, "mods")) {
                JsonObject m = e.getAsJsonObject();
                Mod mod = new Mod(string(m, "slug"), string(m, "name"), strings(m, "authors"), string(m, "category"), string(m, "type"),
                        string(m, "environment"), string(m, "version"), string(m, "summary"), bool(m, "custom"), bool(m, "key"), index.image(m.get("icon")),
                        string(m, "mod_id"), string(m, "file"), strings(m, "tags"), links(m), string(m, "description"));
                index.mods.add(mod);
                index.modBySlug.put(mod.slug(), mod);
            }
        } catch (RuntimeException e) {
            LOG.warn("Broken wiki index {}, showing no wiki: {}", root + "index.json", e.toString());
            return new WikiIndex(root);
        }
        String home = read(root + "site.json");
        if (home != null) {
            try {
                index.site = WikiSite.parse(JsonParser.parseString(home).getAsJsonObject(), index::image);
            } catch (RuntimeException e) {
                LOG.warn("Broken wiki home data {}: {}", root + "site.json", e.toString());
            }
        }
        return index;
    }

    /** The home page and the footer (site.json); both null when the bundle has none. */
    public WikiSite site() {
        return site;
    }

    public String root() {
        return root;
    }

    /** The classpath path of a bundle-relative path ("img/x.png"). */
    public String resolve(String path) {
        return root + (path.startsWith("/") ? path.substring(1) : path);
    }

    public List<Section> sections() {
        return sections;
    }

    public List<PageInfo> pages() {
        return pages;
    }

    public List<Mod> mods() {
        return mods;
    }

    public PageInfo page(String slug) {
        return pageBySlug.get(slug);
    }

    public Mod mod(String slug) {
        return modBySlug.get(slug);
    }

    /** The parsed page of a slug ("getting-started", "mods/sodium"), cached; null when there is no such file. */
    public synchronized WikiDoc document(String slug) {
        if (given.containsKey(slug)) return given.get(slug);
        if (base != null) return base.document(slug);
        WikiDoc doc = docs.get(slug);
        if (doc == null && !docs.containsKey(slug)) {
            String text = text(slug);
            doc = text == null ? null : WikiParser.parse(text);
            docs.put(slug, doc);
        }
        return doc;
    }

    /** The raw page file of a slug, or null. */
    public String text(String slug) {
        if (root == null || slug == null || !slug.matches("(mods/)?[a-z0-9-]+")) return null;
        return read(root + "pages/" + slug + ".md");
    }

    private Image image(JsonElement e) {
        if (!(e instanceof JsonObject o) || string(o, "path").isEmpty()) return null;
        return new Image(resolve(string(o, "path")), integer(o, "w"), integer(o, "h"));
    }

    private static String read(String path) {
        if (path.startsWith(Branding.CONFIG_PREFIX)) {
            Path file = Branding.configFile(path);
            try {
                return file != null && Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : null;
            } catch (Exception e) {
                LOG.warn("Unreadable {}: {}", file, e.toString());
                return null;
            }
        }
        try (InputStream in = WikiIndex.class.getResourceAsStream(path)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOG.warn("Unreadable {}: {}", path, e.toString());
            return null;
        }
    }

    private static JsonArray array(JsonObject o, String key) {
        return o.get(key) instanceof JsonArray a ? a : new JsonArray();
    }

    private static String string(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || !e.isJsonPrimitive() ? "" : e.getAsString();
    }

    private static int integer(JsonObject o, String key) {
        try {
            JsonElement e = o.get(key);
            return e == null || !e.isJsonPrimitive() ? 0 : e.getAsInt();
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static boolean bool(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsBoolean();
    }

    private static List<Link> links(JsonObject o) {
        List<Link> out = new ArrayList<>();
        for (JsonElement e : array(o, "links")) {
            if (e instanceof JsonObject l && !string(l, "url").isEmpty()) out.add(new Link(string(l, "label"), string(l, "url")));
        }
        return List.copyOf(out);
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : array(o, key)) if (e.isJsonPrimitive()) out.add(e.getAsString());
        return List.copyOf(out);
    }
}
