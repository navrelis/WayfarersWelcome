package navrelis.wayfarerswelcome.content;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** config/wayfarerswelcome/player_state.json */
public final class PlayerState {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final float DEFAULT_SFX_VOLUME = 0.5f;
    static final int DEFAULT_GUIDE_SCALE = 100;

    @SerializedName("first_launch_seen")
    public boolean firstLaunchSeen;
    @SerializedName("auto_continue")
    public boolean autoContinue;
    @SerializedName("last_page")
    public String lastPage = "";
    /** The guide's own sound volume 0..1 and mute switch (settings panel); Minecraft's volume is not touched. */
    @SerializedName("sfx_volume")
    public float sfxVolume = DEFAULT_SFX_VOLUME;
    @SerializedName("sfx_muted")
    public boolean sfxMuted;
    /** The guide size in percent of auto (the display scale, like a browser's zoom): 75, 90, 100 (default, "Auto"), 110, 125, 150. */
    @SerializedName("guide_scale")
    public int guideScale = DEFAULT_GUIDE_SCALE;
    /** The Wayfarer's spoken lines in the boot guide (settings panel); off = the bubble shows its normal text. */
    @SerializedName("voice_lines")
    public boolean voiceLines = true;
    /** The mascot's blips while the speech bubble types (settings panel); off (the default, also when the key is missing) = the bubble still types, silently. */
    @SerializedName("mascot_sounds")
    public boolean mascotSounds;

    /** The pack_choice "id" that was answered and the pack picked for it ("" = kept the setup as it was). */
    @SerializedName("pack_choice_id")
    public String packChoiceId = "";
    @SerializedName("pack_choice")
    public String packChoice = "";

    public static PlayerState load(Path file) {
        try {
            if (Files.isRegularFile(file)) {
                PlayerState s = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), PlayerState.class);
                if (s != null) {
                    if (s.lastPage == null) s.lastPage = "";
                    if (s.packChoiceId == null) s.packChoiceId = "";
                    if (s.packChoice == null) s.packChoice = "";
                    if (Float.isNaN(s.sfxVolume) || s.sfxVolume < 0f || s.sfxVolume > 1f) s.sfxVolume = DEFAULT_SFX_VOLUME;
                    // guide size in percent of auto (75..150); the integer GUI scales of 1.1.0 and before (0..10) become auto
                    if (s.guideScale < 75 || s.guideScale > 150) s.guideScale = DEFAULT_GUIDE_SCALE;
                    return s;
                }
            }
        } catch (Exception e) {
            LOG.warn("Ignoring unreadable {}: {}", file, e.toString());
        }
        return new PlayerState();
    }

    public void save(Path file) {
        try {
            ConfigDir.writeAtomic(file, GSON.toJson(this));
        } catch (Exception e) {
            LOG.warn("Could not write {}: {}", file, e.toString());
        }
    }
}
