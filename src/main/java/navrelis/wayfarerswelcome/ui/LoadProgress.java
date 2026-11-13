package navrelis.wayfarerswelcome.ui;

/** fraction 0..1, or -1 = indeterminate. */
public record LoadProgress(Stage stage, float fraction, String label) {
    public enum Stage { EARLY, RESOURCES, DONE }
}
