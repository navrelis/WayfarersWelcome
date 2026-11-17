package navrelis.wayfarerswelcome.render;

/** What the guide needs to draw itself. Coordinates are GUI pixels. Implementations: Minecraft GuiGraphics, raw GL (early window). */
public interface RenderBackend {
    /** PNG from the jar, e.g. "/wayfarerswelcome/font/atlas.png"; nearest filtering; cached; null if missing. */
    Texture texture(String classpathPath);

    /**
     * The PNG downscaled to exactly pixelW x pixelH screen pixels (area filter); falls back to the full image when not
     * smaller (also for a missing size). Cached per path and size, a small LRU; null if missing.
     */
    default Texture texture(String classpathPath, int pixelW, int pixelH) {
        return texture(classpathPath);
    }

    /** uv 0..1, argb tint. */
    void blit(Texture t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb);

    void fill(float x, float y, float w, float h, int argb);

    void pushScissor(int x, int y, int w, int h);

    void popScissor();

    int guiWidth();

    int guiHeight();

    int guiScale();

    interface Texture {
        int width();

        int height();
    }
}
