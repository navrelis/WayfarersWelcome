package navrelis.wayfarerswelcome.boot;

import navrelis.wayfarerswelcome.ui.GuideView;
import navrelis.wayfarerswelcome.ui.WelcomeView;

/** The one guide view shared by the early window (stage 1) and the boot overlay (stage 2). */
public final class BootSession {
    private static WelcomeView view;

    private BootSession() {}

    public static synchronized WelcomeView view() {
        if (view == null) view = GuideView.boot();
        return view;
    }

    /** The early window's thread was not joined in time and keeps its view: stage 2 starts from a new one. */
    public static synchronized void replaceView() {
        view = null;
    }
}
