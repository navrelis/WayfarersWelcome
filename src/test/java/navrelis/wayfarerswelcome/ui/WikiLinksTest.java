package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import navrelis.wayfarerswelcome.ui.WikiLinks.Target;
import org.junit.jupiter.api.Test;

class WikiLinksTest {
    private static Optional<Target> t(String slug, String anchor) {
        return Optional.of(new Target(slug, anchor));
    }

    @Test
    void siteAddressesOpenInTheGame() {
        assertEquals(t("waystones", ""), WikiLinks.route("https://nytheria.pages.dev/waystones.html"));
        assertEquals(t("waystones", "crafting"), WikiLinks.route("https://nytheria.pages.dev/waystones.html#crafting"));
        assertEquals(t("waystones", ""), WikiLinks.route("http://nytheria.pages.dev/waystones"));
        assertEquals(t("bosses-other", "x"), WikiLinks.route("HTTPS://Nytheria.Pages.Dev/Bosses-Other.html?utm=1#x"));
        assertEquals(t("waystones", ""), WikiLinks.route("https://nytheria.pages.dev/waystones/"));
    }

    @Test
    void siteRootIsTheIndex() {
        assertEquals(t("index", ""), WikiLinks.route("https://nytheria.pages.dev"));
        assertEquals(t("index", ""), WikiLinks.route("https://nytheria.pages.dev/"));
        assertEquals(t("index", ""), WikiLinks.route("https://nytheria.pages.dev/index.html"));
        assertEquals(t("index", "start"), WikiLinks.route("https://nytheria.pages.dev/#start"));
        assertEquals(t("index", ""), WikiLinks.route("index.html"));
        assertEquals(t("index", ""), WikiLinks.route("wiki:"));
    }

    @Test
    void modPages() {
        assertEquals(t("mods/waystones", ""), WikiLinks.route("mods/waystones.html"));
        assertEquals(t("mods/waystones", ""), WikiLinks.route("/mods/waystones"));
        assertEquals(t("mods/additional-lights", "a"), WikiLinks.route("https://nytheria.pages.dev/mods/additional-lights.html#a"));
        assertEquals(t("mods/waystones", ""), WikiLinks.route("wiki:mods/waystones"));
    }

    @Test
    void relativeAndWikiForms() {
        assertEquals(t("faq", ""), WikiLinks.route("/faq"));
        assertEquals(t("faq", ""), WikiLinks.route("faq"));
        assertEquals(t("faq", "how-do-i"), WikiLinks.route("faq.html#how-do-i"));
        assertEquals(t("faq", "how-do-i"), WikiLinks.route("wiki:faq#how-do-i"));
        assertEquals(t("faq", ""), WikiLinks.route("WIKI:faq"));
        assertEquals(t("", "section"), WikiLinks.route("#section"));
        assertTrue(WikiLinks.route("#section").get().samePage());
        assertFalse(WikiLinks.route("faq").get().samePage());
    }

    @Test
    void everythingElseStaysInTheBrowser() {
        assertEquals(Optional.empty(), WikiLinks.route("https://www.curseforge.com/minecraft/modpacks/nytheria"));
        assertEquals(Optional.empty(), WikiLinks.route("http://example.com/waystones.html"));
        assertEquals(Optional.empty(), WikiLinks.route("https://nytheria.pages.dev.evil.com/faq"));
        assertEquals(Optional.empty(), WikiLinks.route("https://evil.com/?https://nytheria.pages.dev/faq"));
        assertEquals(Optional.empty(), WikiLinks.route("https://user@nytheria.pages.dev/faq"));
        assertEquals(Optional.empty(), WikiLinks.route("https://nytheria.pages.dev:8080/faq"));
        assertEquals(Optional.empty(), WikiLinks.route("https://discord.gg/abc"));
    }

    @Test
    void notLinksAtAll() {
        assertEquals(Optional.empty(), WikiLinks.route(null));
        assertEquals(Optional.empty(), WikiLinks.route(""));
        assertEquals(Optional.empty(), WikiLinks.route("   "));
        assertEquals(Optional.empty(), WikiLinks.route("mailto:info@example.com"));
        assertEquals(Optional.empty(), WikiLinks.route("file:///etc/passwd"));
        assertEquals(Optional.empty(), WikiLinks.route("//nytheria.pages.dev/faq"));
        assertEquals(Optional.empty(), WikiLinks.route("../secret"));
        assertEquals(Optional.empty(), WikiLinks.route("a/b/c"));
        assertEquals(Optional.empty(), WikiLinks.route("faq#bad anchor"));
    }
}
