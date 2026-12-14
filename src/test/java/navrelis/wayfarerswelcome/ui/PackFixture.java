package navrelis.wayfarerswelcome.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;

/** A game folder with a "pack_choice", its packs, options.txt and generated 480 x 270 test pictures. */
final class PackFixture {
    static final String[] SCENES = {"inventory", "chest", "buttons", "hotbar"};
    final Path game, config;

    PackFixture(Path game, int options, String... selected) throws Exception {
        this.game = game;
        this.config = game.resolve("config/wayfarerswelcome");
        Files.createDirectories(config.getParent());
        Defaults.copyIfMissing(config, Defaults.ROOT);
        String[][] all = {{"Night Road", "A", "Dark panels under a night sky.", "night_road"}, {"Journal Rounded", "B", "Bright pages with a navy frame.", "journal_rounded"},
                {"Third Look", "C", "A third one.", "third"}, {"Fourth Look", "D", "This one has no pictures at all.", "missing"}};
        StringBuilder block = new StringBuilder();
        Files.createDirectories(game.resolve("resourcepacks"));
        for (int i = 0; i < options; i++) {
            String[] o = all[i];
            block.append(i == 0 ? "" : ",").append("{\"name\":\"" + o[0] + "\",\"pack\":\"file/" + o[1] + ".zip\",\"text\":\"" + o[2] + "\",\"pictures\":\"" + o[3] + "\""
                    + (i == 0 ? ",\"default\":true}" : "}"));
            Files.writeString(game.resolve("resourcepacks/" + o[1] + ".zip"), "");
            if (!o[3].equals("missing")) pictures(o[3], i);
        }
        StringBuilder scenes = new StringBuilder();
        for (String s : SCENES) scenes.append(scenes.isEmpty() ? "" : ",").append("{\"file\":\"" + s + ".png\",\"name\":\"" + Character.toUpperCase(s.charAt(0)) + s.substring(1) + "\"}");
        Path json = config.resolve("welcome.json");
        String text = Files.readString(json).strip();
        Files.writeString(json, text.substring(0, text.length() - 1) + ",\"pack_choice\":{\"id\":\"gui-1\",\"title\":\"Choose your look\","
                + "\"text\":\"You can change this at any time in the guide.\",\"options\":[" + block + "],\"scenes\":[" + scenes + "],\"replaces\":[\"file/Old*.zip\"]}}");
        StringBuilder list = new StringBuilder();
        for (String s : selected) list.append(list.isEmpty() ? "\"" : ",\"").append(s).append('"');
        Files.writeString(game.resolve("options.txt"), "resourcePacks:[" + list + "]\n");
        Branding.reload(config);
    }

    private void pictures(String folder, int option) throws Exception {
        Path dir = config.resolve("pictures/" + folder);
        Files.createDirectories(dir);
        for (int s = 0; s < SCENES.length; s++) {
            BufferedImage img = new BufferedImage(480, 270, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.getHSBColor(option * 0.33f + 0.58f, 0.5f, 0.35f + 0.15f * option));
            g.fillRect(0, 0, 480, 270);
            g.setColor(Color.WHITE);
            for (int i = 0; i <= s; i++) g.fillRect(20 + i * 110, 20, 90, 90);
            for (int x = 0; x < 480; x += 8) g.fillRect(x, 250, 4, 4);
            g.drawRect(0, 0, 479, 269);
            g.dispose();
            ImageIO.write(img, "png", dir.resolve(SCENES[s] + ".png").toFile());
        }
    }

    PlayerState state() {
        return PlayerState.load(config.resolve("player_state.json"));
    }

    /** A guide over this folder; seen: an existing player. */
    GuideView view(GuideView.Mode mode, boolean seen) {
        PlayerState s = state();
        if (seen) {
            s.firstLaunchSeen = true;
            s.voiceLines = false;
            s.save(config.resolve("player_state.json"));
        }
        GuideView.lastSlug = null;
        return new GuideView(mode, Content.load(config));
    }

    static void reset() throws Exception {
        GuideView.newPlayer = false;
        GuideView.lastSlug = null;
        var current = Branding.class.getDeclaredField("current");
        current.setAccessible(true);
        current.set(null, null);
    }
}
