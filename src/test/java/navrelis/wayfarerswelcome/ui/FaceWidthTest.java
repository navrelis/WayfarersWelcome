package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Text widths against the website's: Chrome's widths (CSS px, the same at device scale 1 and 1.25) of the same strings in the
 * site's Inter woff2 ("cv11", "ss01", kerning, optical size auto) and Archivo woff2 (each role's weight, width and letter spacing),
 * measured with headless Chrome. Our faces must be within 0.5 %, or paragraphs wrap at other words than on the site.
 */
class FaceWidthTest {
    private static final String[] TEXTS = {"Wayfarer's Welcome guides you through the first nights.",
            "Press [K] to open the quest book; 12 chapters, 340 quests.", "Café, naïve façade: Ærøskøbing — “quoted” text… done."};
    private static final float[] SIZES = {14.4f, 16, 17, 18.88f};
    /** Chrome, per size and text. */
    private static final float[][] BODY = {{383.422f, 399.609f, 385.828f}, {422.609f, 440.406f, 425.062f}, {446.766f, 465.594f, 449.281f},
            {491.234f, 512f, 493.828f}};
    private static final String TITLE = "Getting Started with Nytheria";
    /** Chrome, per role (at its default size): TEXTS[0], TITLE. */
    private static final float[][] DISPLAY = {{1950.922f, 1033.906f}, {943.922f, 498.859f}, {560.688f, 293.672f}, {386.547f, 200.25f},
            {433.266f, 228.641f}};
    private static final float TOLERANCE = 0.005f;

    @Test
    void bodyIsAsWideAsInChrome() {
        for (float scale : new float[] {1, 1.25f}) {
            for (int i = 0; i < SIZES.length; i++) {
                Font f = Assets.get().body(SIZES[i], SIZES[i] * Assets.BODY_LINE, scale);
                for (int j = 0; j < TEXTS.length; j++) check("body " + SIZES[i] + " px @" + scale, TEXTS[j], f.width(TEXTS[j]), BODY[i][j]);
            }
        }
    }

    @Test
    void displayFacesAreAsWideAsInChrome() {
        for (float scale : new float[] {1, 1.25f}) {
            for (Assets.Display role : Assets.Display.values()) {
                Font f = Assets.get().display(role, scale);
                String[] texts = {TEXTS[0], TITLE};
                for (int j = 0; j < texts.length; j++) check(role + " @" + scale, texts[j], f.width(texts[j]), DISPLAY[role.ordinal()][j]);
            }
        }
    }

    private static void check(String what, String text, float ours, float chrome) {
        float d = (ours - chrome) / chrome;
        System.out.printf("%-22s %8.2f %8.2f %+6.2f %%  %s%n", what, ours, chrome, d * 100, text);
        assertTrue(Math.abs(d) <= TOLERANCE, what + " \"" + text + "\": " + ours + " CSS px, Chrome " + chrome);
    }
}
