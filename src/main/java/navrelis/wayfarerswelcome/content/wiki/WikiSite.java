package navrelis.wayfarerswelcome.content.wiki;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The website's home page and footer (site.json of the bundle, docs/wiki-format.md section 8): the hero, the numbers ledger,
 * the beats of the trail, and the footer every page ends with. Targets are link targets as in pages ("wiki:slug" or an
 * https address); an unreadable file gives an empty home (no hero) and no footer.
 */
public record WikiSite(Home home, Footer footer) {
    public static final WikiSite NONE = new WikiSite(null, null);

    /** A link: label, target ("wiki:slug", "wiki:slug#id" or https), button: drawn as an ember button, else as a text link. */
    public record Link(String label, String target, boolean button) {}

    /** One piece of inline text: bold and/or a link target (null: none). */
    public record Run(String text, boolean bold, String link) {}

    /** note: the small line under the label of the second button. */
    public record Hero(WikiIndex.Image image, WikiIndex.Image logo, String pitch, Link primary, Link secondary, String secondaryNote, Link install,
            String meta, String credit) {}

    public record Number(String value, String label) {}

    /** One thing on the trail. */
    public sealed interface Beat permits Story, Plate, Trailer {}

    /** A beat: text with an image (images: one, or the nine of the dimensions mosaic), flip: the picture on the right. */
    public record Story(String id, boolean flip, String eyebrow, String title, List<String> paragraphs, String note, List<List<Run>> steps,
            List<Link> links, String affiliate, List<WikiIndex.Image> images, String caption) implements Beat {}

    /** A picture between two beats. */
    public record Plate(WikiIndex.Image image) implements Beat {}

    /** The trailer: a poster with a play button that opens target in the browser; note: the small line under the label. */
    public record Trailer(String title, WikiIndex.Image poster, String label, String note, String target) implements Beat {}

    public record Home(Hero hero, List<Number> numbers, List<Beat> beats) {}

    public record Column(String title, List<Link> links, List<String> tags) {}

    public record Footer(WikiIndex.Image logo, WikiIndex.Image sky, String tagline, List<Column> columns, List<Run> credits, String disclaimer, String built) {}

    static WikiSite parse(JsonObject o, Function<JsonElement, WikiIndex.Image> image) {
        Home home = null;
        Footer footer = null;
        if (o.get("home") instanceof JsonObject h) {
            JsonObject hero = object(h, "hero");
            Hero hr = new Hero(image.apply(hero.get("image")), image.apply(hero.get("logo")), string(hero, "pitch"), link(object(hero, "primary")),
                    link(object(hero, "secondary")), string(object(hero, "secondary"), "note"), link(object(hero, "install")), string(hero, "meta"),
                    string(hero, "credit"));
            List<Number> numbers = new ArrayList<>();
            for (JsonElement e : array(h, "numbers")) {
                JsonObject n = e.getAsJsonObject();
                numbers.add(new Number(string(n, "n"), string(n, "label")));
            }
            List<Beat> beats = new ArrayList<>();
            for (JsonElement e : array(h, "beats")) beats.add(beat(e.getAsJsonObject(), image));
            home = new Home(hr, List.copyOf(numbers), List.copyOf(beats));
        }
        if (o.get("footer") instanceof JsonObject f) {
            List<Column> columns = new ArrayList<>();
            for (JsonElement e : array(f, "columns")) {
                JsonObject c = e.getAsJsonObject();
                List<Link> links = new ArrayList<>();
                List<String> tags = new ArrayList<>();
                for (JsonElement l : array(c, "links")) {
                    links.add(link(l.getAsJsonObject()));
                    tags.add(string(l.getAsJsonObject(), "tag"));
                }
                columns.add(new Column(string(c, "title"), List.copyOf(links), List.copyOf(tags)));
            }
            footer = new Footer(image.apply(f.get("logo")), image.apply(f.get("sky")), string(f, "tagline"), List.copyOf(columns), runs(array(f, "credits")),
                    string(f, "disclaimer"), string(f, "built"));
        }
        return new WikiSite(home, footer);
    }

    private static Beat beat(JsonObject b, Function<JsonElement, WikiIndex.Image> image) {
        String kind = string(b, "kind");
        if (kind.equals("plate")) return new Plate(image.apply(b.get("image")));
        if (kind.equals("trailer")) {
            return new Trailer(string(b, "title"), image.apply(b.get("image")), string(b, "label"), string(b, "note"), string(b, "target"));
        }
        List<String> paragraphs = new ArrayList<>();
        for (JsonElement e : array(b, "paragraphs")) paragraphs.add(e.getAsString());
        List<List<Run>> steps = new ArrayList<>();
        for (JsonElement e : array(b, "steps")) steps.add(runs(e.getAsJsonArray()));
        List<Link> links = new ArrayList<>();
        for (JsonElement e : array(b, "links")) links.add(link(e.getAsJsonObject()));
        List<WikiIndex.Image> images = new ArrayList<>();
        for (JsonElement e : array(b, "images")) {
            WikiIndex.Image i = image.apply(e);
            if (i != null) images.add(i);
        }
        return new Story(string(b, "id"), bool(b, "flip"), string(b, "eyebrow"), string(b, "title"), List.copyOf(paragraphs), string(b, "note"),
                List.copyOf(steps), List.copyOf(links), string(b, "affiliate"), List.copyOf(images), string(b, "caption"));
    }

    private static List<Run> runs(JsonArray a) {
        List<Run> out = new ArrayList<>();
        for (JsonElement e : a) {
            JsonObject r = e.getAsJsonObject();
            out.add(new Run(string(r, "t"), bool(r, "b"), r.get("link") != null && r.get("link").isJsonPrimitive() ? r.get("link").getAsString() : null));
        }
        return List.copyOf(out);
    }

    private static Link link(JsonObject o) {
        return new Link(string(o, "label"), string(o, "target"), bool(o, "button"));
    }

    private static JsonObject object(JsonObject o, String key) {
        return o.get(key) instanceof JsonObject x ? x : new JsonObject();
    }

    private static JsonArray array(JsonObject o, String key) {
        return o.get(key) instanceof JsonArray a ? a : new JsonArray();
    }

    private static String string(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || !e.isJsonPrimitive() ? "" : e.getAsString();
    }

    private static boolean bool(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsBoolean();
    }
}
