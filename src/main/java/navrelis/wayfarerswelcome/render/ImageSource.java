package navrelis.wayfarerswelcome.render;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import navrelis.wayfarerswelcome.content.Branding;

/** Where a {@link RenderBackend#texture} path's bytes come from: "config:branding/logo.png" is a file in the config folder, anything else the jar. */
public final class ImageSource {
    private ImageSource() {}

    /** The image's stream (the caller closes it), or null if missing. */
    public static InputStream open(String path) throws java.io.IOException {
        if (!path.startsWith(Branding.CONFIG_PREFIX)) return ImageSource.class.getResourceAsStream(path);
        Path file = Branding.configFile(path);
        return file != null && Files.isRegularFile(file) ? Files.newInputStream(file) : null;
    }
}
