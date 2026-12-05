package navrelis.wayfarerswelcome.render;

/**
 * What the guide needs to draw itself. Coordinates are layout pixels (the website's CSS px); {@link #guiScale} device pixels
 * each, every edge at {@code Math.round(v * scale)}. Implementations: Minecraft GuiGraphics and raw GL (early window).
 */
public interface RenderBackend {
    /** PNG from the jar, e.g. "/wayfarerswelcome/font/atlas.png", or from the config folder ("config:branding/logo.png", {@link ImageSource}); nearest filtering; cached; null if missing. */
    Texture texture(String classpathPath);

    /**
     * The PNG resampled to exactly pixelW x pixelH screen pixels ({@link Downscale#resample}: area filter per axis when
     * shrinking, bilinear when growing); the full image at its own size. Cached per path and size, a small LRU; null if missing.
     */
    default Texture texture(String classpathPath, int pixelW, int pixelH) {
        return texture(classpathPath);
    }

    /** A texture made from argb pixels (row by row), cached under key: the pixels are read only the first time. */
    Texture texture(String key, int width, int height, int[] argb);

    /** uv 0..1, argb tint. */
    void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb);

    void fill(float x, float y, float w, float h, int argb);

    /** Clips to the device pixels whose rounded edges lie inside x, y, w, h (and inside the scissor below). */
    void pushScissor(float x, float y, float w, float h);

    void popScissor();

    /** The window in layout pixels, rounded up. */
    int guiWidth();

    int guiHeight();

    /** Device pixels per layout pixel ({@code ui.GuiScale.pick}). */
    float guiScale();

    interface Texture {
        int width();

        int height();
    }
}
