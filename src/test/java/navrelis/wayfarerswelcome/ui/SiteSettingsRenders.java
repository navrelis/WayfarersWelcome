package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.ui.SiteSettings.Control;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Offline renders of the website-style settings card, in game and at boot, with and without the mouse over a switch, at GUI
 * scale 2 and 4 (and 1 in a 240 px wide window); the boot renders are muted and at Auto size. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_SETTINGS_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*SiteSettingsRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_SETTINGS_RENDERS", matches = ".+")
class SiteSettingsRenders {
    @Test
    void render() throws Exception {
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_SETTINGS_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : new int[][] {{1280, 720, 100}, {1920, 1080, 125}, {240, 320, 100}, {440, 600, 100}}) {
                for (boolean boot : new boolean[] {false, true}) {
                    GuiScale.setContentScale(s[2] / 100f);
                    PlayerState st = new PlayerState();
                    st.sfxVolume = 0.5f;
                    st.voiceLines = false;
                    st.sfxMuted = boot; // the boot renders show the muted look, the in-game ones the normal one
                    st.guideScale = GuiScale.AUTO;
                    SiteSettings card = new SiteSettings(st, out.resolve("state.json"));
                    for (boolean hover : new boolean[] {false, true}) {
                        ImageBackend b = new ImageBackend(s[0], s[1], 0);
                        b.fill(0, 0, b.width, b.height, WikiTheme.site().background());
                        SiteDraw.hline(b, 0, SiteHeader.H - 1f / b.scale, b.width, SiteDraw.over(WikiTheme.site().line(), WikiTheme.site().background()));
                        GuideView.Rect r = card.layout(b.width - SiteHeader.GUTTER, SiteHeader.H + 6, SitePage.Fonts.of(b.scale, b.width), boot);
                        GuideView.Rect pill = card.box(Control.VOICE);
                        card.draw(b, WikiTheme.site(), hover ? pill.x() + 4 : -1, hover ? pill.y() + 4 : -1);
                        problems.addAll(b.problems);
                        assertEquals(b.width - SiteHeader.GUTTER, r.right());
                        ImageIO.write(b.image, "png", out.resolve("settings_" + s[0] + "x" + s[1] + "_s" + s[2] + (boot ? "_boot" : "_game")
                                + (hover ? "_hover" : "") + ".png").toFile());
                    }
                }
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
