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

    @SerializedName("first_launch_seen")
    public boolean firstLaunchSeen;
    @SerializedName("auto_continue")
    public boolean autoContinue;
    @SerializedName("last_page")
    public String lastPage = "";

    public static PlayerState load(Path file) {
        try {
            if (Files.isRegularFile(file)) {
                PlayerState s = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), PlayerState.class);
                if (s != null) {
                    if (s.lastPage == null) s.lastPage = "";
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
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOG.warn("Could not write {}: {}", file, e.toString());
        }
    }
}
