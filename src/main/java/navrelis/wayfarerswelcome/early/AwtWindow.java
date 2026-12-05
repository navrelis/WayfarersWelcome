package navrelis.wayfarerswelcome.early;

import java.awt.AlphaComposite;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 1 from the language adapter ({@link EarlyStart}): a plain Java (AWT) window, seconds after mod discovery, long
 * before Minecraft's main. Nothing of LWJGL or Gson can be loaded that early, so the window is AWT, drawn on the CPU.
 * <ul>
 * <li>Until our preLaunch has run it shows a splash (the pack's logo and a moving bar) drawn with Java2D; it touches no
 * class that uses Gson, because a class whose Gson reference failed to resolve stays broken for the rest of the run.
 * <li>From then on ({@link EarlyState#guideAllowed()}) it shows the guide itself through {@link AwtGuide} and
 * {@link SoftBackend}, in the same window.
 * </ul>
 * It has no OpenGL context, so it loads no graphics driver: Sodium's driver workarounds still come before the process's
 * first OpenGL context. Java2D's Direct3D pipeline is switched off (unless the player set it) for the same reason.
 * At the hand-over ({@link EarlyWindow#handoff()}, right before Minecraft initialises GLFW) the thread ends and the frame is
 * disposed. If this window fails, the OpenGL window opens instead ({@link EarlyState#releaseAwt}).
 * <p>
 * Threads: the render thread owns the frame image, the splash and the guide; AWT's event thread only queues input.
 * This class names no LWJGL, Gson or Minecraft class (see EarlyClassReferencesTest).
 */
final class AwtWindow {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    /** The site's night background, its gold accent and a quiet track for the bar. */
    static final int BACKGROUND = 0xFF0B0E1F, ACCENT = 0xFFFFC861, TRACK = 0xFF1B2145;
    /** Same files as {@link EarlyWindow#ICONS}, named again so this class never loads that one. */
    private static final String[] ICONS = {"window_icon_16.png", "window_icon_32.png", "window_icon_48.png", "window_icon_128.png"};
    private static final int[] ICON_SIZES = {16, 32, 48, 128};
    private static final String JAR_TEXTURES = "/assets/wayfarerswelcome/textures/";
    /** Larger images than this are not drawn by the splash (like Branding's limit). */
    private static final int MAX_IMAGE_PX = 1024;
    private static final long FRAME_NANOS = 1_000_000_000L / 30;
    static final String TITLE = "Nytheria";

    /** Input from AWT's event thread, in device pixels, already in GLFW's numbering. */
    record Event(Kind kind, double a, double b, String text) {}

    enum Kind { MOVE, PRESS, RELEASE, SCROLL, KEY, CHAR, PASTE }

    private final int[] size;
    private final Path config;
    private final Queue<Event> events = new ConcurrentLinkedQueue<>();
    private volatile boolean closeRequested;
    private volatile double deviceScale = 1;
    private Frame frame;
    private Canvas canvas;
    private BufferedImage logo, wordmark;

    private AwtWindow(int[] size, Path config) {
        this.size = size;
        this.config = config;
    }

    /** Language adapter: starts the window thread. False if AWT cannot show a window here or another window is up. */
    static boolean start(int[] size, Path config) {
        if (System.getProperty("sun.java2d.d3d") == null) System.setProperty("sun.java2d.d3d", "false");
        if (GraphicsEnvironment.isHeadless()) {
            LOG.info("Early start: AWT is headless here, the early window opens at Minecraft's main");
            return false;
        }
        AwtWindow w = new AwtWindow(size, config);
        Thread t = new Thread(w::run, "Wayfarers Welcome early window");
        t.setDaemon(true);
        if (!EarlyState.claimAwt(t)) return false;
        t.start();
        return true;
    }

    private void run() {
        boolean exit = false, failed = false;
        try {
            EventQueue.invokeAndWait(this::open);
            exit = loop();
        } catch (Throwable t) {
            failed = true;
            if (!EarlyState.awtStopped()) LOG.warn("Early window (AWT) failed, the OpenGL early window opens instead", t);
        } finally {
            close();
        }
        if (exit) {
            LOG.info("Early window closed by the player, exiting");
            System.exit(0);
        }
        if (failed && EarlyState.releaseAwt(Thread.currentThread())) EarlyWindow.openAfterAwt();
    }

    /** AWT's event thread: the frame, centred, at Minecraft's window size in device pixels. */
    private void open() {
        String title = title(config);
        frame = new Frame(title);
        frame.setBackground(new Color(BACKGROUND));
        List<Image> icons = icons(config);
        if (!icons.isEmpty()) frame.setIconImages(icons);
        canvas = new Canvas();
        canvas.setBackground(new Color(BACKGROUND));
        canvas.setIgnoreRepaint(true);
        canvas.setFocusTraversalKeysEnabled(false);
        double scale = frame.getGraphicsConfiguration().getDefaultTransform().getScaleX();
        deviceScale = scale > 0 ? scale : 1;
        canvas.setPreferredSize(new Dimension((int) Math.round(size[0] / deviceScale), (int) Math.round(size[1] / deviceScale)));
        frame.add(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeRequested = true;
            }
        });
        listen(canvas);
        frame.setVisible(true);
        canvas.createBufferStrategy(2);
        canvas.requestFocus();
    }

    /** Returns true if the player closed the window. */
    private boolean loop() throws Exception {
        logo = image(config, "branding/logo.png", DEFAULT_LOGO);
        wordmark = config != null && Files.isRegularFile(config.resolve("branding/logo.png")) && !Files.isRegularFile(config.resolve("branding/wordmark.png"))
                ? null : image(config, "branding/wordmark.png", DEFAULT_WORDMARK);
        BufferStrategy strategy = canvas.getBufferStrategy();
        BufferedImage image = null;
        AwtGuide guide = null;
        long begin = System.nanoTime(), last = begin;
        boolean shown = false;
        while (!EarlyState.awtStopped()) {
            if (closeRequested) return true;
            long now = System.nanoTime();
            float delta = (now - last) / 1e9f;
            last = now;
            int cw = canvas.getWidth(), ch = canvas.getHeight();
            if (cw <= 0 || ch <= 0 || (frame.getExtendedState() & Frame.ICONIFIED) != 0) {
                events.clear();
                Thread.sleep(50);
                continue;
            }
            double scale = canvas.getGraphicsConfiguration().getDefaultTransform().getScaleX();
            deviceScale = scale > 0 ? scale : 1;
            int fw = Math.max(1, (int) Math.round(cw * deviceScale)), fh = Math.max(1, (int) Math.round(ch * deviceScale));
            if (image == null || image.getWidth() != fw || image.getHeight() != fh) image = new BufferedImage(fw, fh, BufferedImage.TYPE_INT_RGB);
            if (guide == null && EarlyState.guideAllowed()) {
                guide = AwtGuide.create();
                LOG.info("Early window: the guide replaces the splash, {} ms after the window opened", (System.nanoTime() - begin) / 1_000_000);
            }
            if (guide != null) {
                for (Event e; (e = events.poll()) != null; ) guide.input(e);
                guide.render(image, (float) deviceScale, delta);
            } else {
                events.clear();
                splash(image, (now - begin) / 1e9);
            }
            present(strategy, image);
            if (!shown) {
                shown = true;
                EarlyState.markAwtShown(System.currentTimeMillis());
                LOG.info("Early window open ({}x{}, AWT)", size[0], size[1]);
            }
            Thread.sleep(sleepMillis(System.nanoTime() - now));
        }
        return false;
    }

    /** At least 5 ms per frame, so a slow frame never keeps a core busy while the mods load; else the rest of 1/30 s. */
    static long sleepMillis(long frameNanos) {
        return Math.max(5, (FRAME_NANOS - frameNanos) / 1_000_000L);
    }

    /** The default images, as constants so this class never loads Branding (which uses Gson). */
    private static final String DEFAULT_LOGO = "/assets/wayfarerswelcome/textures/brand_mark.png",
            DEFAULT_WORDMARK = "/assets/wayfarerswelcome/textures/wordmark.png";

    /** The mark's height for a frame size, in device pixels; the wordmark is {@link #MARK_RATIO} of it. */
    static int logoHeight(int fw, int fh) {
        return (int) Math.round(Math.max(40, Math.min(fh * 0.16, fw * 0.12)));
    }

    static final double MARK_RATIO = 0.42;

    /**
     * The image at about this height: area-averaged when it is bigger (the 400 px mark), a whole-number nearest-texel
     * enlargement when it is smaller (pixel-art wordmark), so it stays crisp. Null in, null out.
     */
    static BufferedImage fit(BufferedImage src, int height) {
        if (src == null) return null;
        int h = Math.max(1, height), w;
        Image scaled;
        if (src.getHeight() > h) {
            w = Math.max(1, (int) Math.round((double) src.getWidth() * h / src.getHeight()));
            scaled = src.getScaledInstance(w, h, Image.SCALE_AREA_AVERAGING);
        } else {
            int k = Math.max(1, h / src.getHeight());
            w = src.getWidth() * k;
            h = src.getHeight() * k;
            scaled = src.getScaledInstance(w, h, Image.SCALE_REPLICATE);
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        try {
            g.drawImage(scaled, 0, 0, null);
        } finally {
            g.dispose();
        }
        return out;
    }

    /** The splash: the fitted mark and wordmark side by side, fading in, centred, and a bar sweeping under them. */
    static void splash(BufferedImage image, BufferedImage logo, BufferedImage wordmark, double seconds) {
        int fw = image.getWidth(), fh = image.getHeight();
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(new Color(BACKGROUND, true));
            g.fillRect(0, 0, fw, fh);
            int h = Math.max(logo == null ? 0 : logo.getHeight(), wordmark == null ? 0 : wordmark.getHeight());
            if (h == 0) h = logoHeight(fw, fh);
            int logoW = logo == null ? 0 : logo.getWidth(), markW = wordmark == null ? 0 : wordmark.getWidth();
            int gap = logo != null && wordmark != null ? (int) Math.round(h * 0.22) : 0;
            int x = (fw - (logoW + gap + markW)) / 2, cy = (int) Math.round(fh * 0.46);
            float fade = (float) Math.max(0, Math.min(1, seconds / 0.45));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));
            if (logo != null) g.drawImage(logo, x, cy - logo.getHeight() / 2, null);
            if (wordmark != null) g.drawImage(wordmark, x + logoW + gap, cy - wordmark.getHeight() / 2, null);
            g.setComposite(AlphaComposite.SrcOver);
            int barW = (int) Math.round(Math.min(fw * 0.34, h * 3.2)), barH = Math.max(2, (int) Math.round(h / 40.0));
            int bx = (fw - barW) / 2, by = cy + h / 2 + (int) Math.round(h * 0.42);
            g.setColor(new Color(TRACK, true));
            g.fillRect(bx, by, barW, barH);
            double t = (seconds % 1.6) / 1.6, ease = 0.5 - 0.5 * Math.cos(Math.PI * t);
            int segW = barW * 3 / 10, sx = bx - segW + (int) Math.round(ease * (barW + segW));
            g.setClip(bx, by, barW, barH);
            g.setColor(new Color(ACCENT, true));
            g.fillRect(sx, by, segW, barH);
        } finally {
            g.dispose();
        }
    }

    private int fittedFor = -1;
    private BufferedImage logoFit, wordmarkFit;

    private void splash(BufferedImage image, double seconds) {
        int h = logoHeight(image.getWidth(), image.getHeight());
        if (h != fittedFor) {
            fittedFor = h;
            logoFit = fit(logo, h);
            wordmarkFit = fit(wordmark, (int) Math.round(h * MARK_RATIO));
        }
        splash(image, logoFit, wordmarkFit, seconds);
    }

    /** Copies the frame image 1:1 to the screen (no Java2D scaling: the image is already in device pixels). */
    private static void present(BufferStrategy strategy, BufferedImage image) {
        do {
            do {
                Graphics2D g = (Graphics2D) strategy.getDrawGraphics();
                try {
                    g.setTransform(new AffineTransform());
                    g.drawImage(image, 0, 0, null);
                } finally {
                    g.dispose();
                }
            } while (strategy.contentsRestored());
            strategy.show();
        } while (strategy.contentsLost());
        Toolkit.getDefaultToolkit().sync();
    }

    private void close() {
        Frame f = frame;
        if (f == null) return;
        try {
            f.dispose();
        } catch (Throwable t) {
            LOG.debug("Early window (AWT): dispose failed", t);
        }
    }

    // ---- input: AWT's event thread queues, the render thread hands it to the guide ----

    private void listen(Canvas c) {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                events.add(new Event(Kind.MOVE, e.getX() * deviceScale, e.getY() * deviceScale, null));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                c.requestFocus();
                mouseMoved(e);
                int b = button(e.getButton());
                if (b >= 0) events.add(new Event(Kind.PRESS, b, 0, null));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mouseMoved(e);
                int b = button(e.getButton());
                if (b >= 0) events.add(new Event(Kind.RELEASE, b, 0, null));
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                events.add(new Event(Kind.SCROLL, -e.getPreciseWheelRotation(), 0, null));
            }
        };
        c.addMouseListener(mouse);
        c.addMouseMotionListener(mouse);
        c.addMouseWheelListener(mouse);
        c.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int mods = mods(e.getModifiersEx());
                if (e.getKeyCode() == KeyEvent.VK_V && (mods & 2) != 0) {
                    String text = clipboard();
                    if (text != null) events.add(new Event(Kind.PASTE, 0, 0, text));
                    return;
                }
                int key = glfwKey(e.getKeyCode(), e.getKeyLocation());
                if (key >= 0) events.add(new Event(Kind.KEY, key, mods, null));
            }

            @Override
            public void keyTyped(KeyEvent e) {
                char ch = e.getKeyChar();
                if (ch == KeyEvent.CHAR_UNDEFINED || ch < 32 || ch == 127) return;
                if ((e.getModifiersEx() & (InputEvent.CTRL_DOWN_MASK | InputEvent.META_DOWN_MASK)) != 0
                        && (e.getModifiersEx() & InputEvent.ALT_GRAPH_DOWN_MASK) == 0) return;
                events.add(new Event(Kind.CHAR, ch, 0, null));
            }
        });
    }

    private static String clipboard() {
        try {
            Object data = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            return data instanceof String s ? s : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** AWT's mouse button to GLFW's: left 0, right 1, middle 2; others -1. */
    static int button(int awt) {
        return switch (awt) {
            case MouseEvent.BUTTON1 -> 0;
            case MouseEvent.BUTTON3 -> 1;
            case MouseEvent.BUTTON2 -> 2;
            default -> -1;
        };
    }

    /** AWT's extended modifiers to GLFW's mod bits (shift 1, control 2, alt 4, super 8). */
    static int mods(int ex) {
        int m = 0;
        if ((ex & InputEvent.SHIFT_DOWN_MASK) != 0) m |= 1;
        if ((ex & InputEvent.CTRL_DOWN_MASK) != 0) m |= 2;
        if ((ex & InputEvent.ALT_DOWN_MASK) != 0) m |= 4;
        if ((ex & InputEvent.META_DOWN_MASK) != 0) m |= 8;
        return m;
    }

    /** AWT's key code to GLFW's, for the keys the guide uses; -1 for the rest. */
    static int glfwKey(int vk, int location) {
        if ((vk >= KeyEvent.VK_A && vk <= KeyEvent.VK_Z) || (vk >= KeyEvent.VK_0 && vk <= KeyEvent.VK_9)) return vk; // same codes
        return switch (vk) {
            case KeyEvent.VK_SPACE -> 32;
            case KeyEvent.VK_ESCAPE -> 256;
            case KeyEvent.VK_ENTER -> location == KeyEvent.KEY_LOCATION_NUMPAD ? 335 : 257;
            case KeyEvent.VK_TAB -> 258;
            case KeyEvent.VK_BACK_SPACE -> 259;
            case KeyEvent.VK_INSERT -> 260;
            case KeyEvent.VK_DELETE -> 261;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_KP_RIGHT -> 262;
            case KeyEvent.VK_LEFT, KeyEvent.VK_KP_LEFT -> 263;
            case KeyEvent.VK_DOWN, KeyEvent.VK_KP_DOWN -> 264;
            case KeyEvent.VK_UP, KeyEvent.VK_KP_UP -> 265;
            case KeyEvent.VK_PAGE_UP -> 266;
            case KeyEvent.VK_PAGE_DOWN -> 267;
            case KeyEvent.VK_HOME -> 268;
            case KeyEvent.VK_END -> 269;
            default -> -1;
        };
    }

    // ---- branding without Gson (Branding itself is only loaded once Gson can be) ----

    /** welcome.json's "window_title", else its variables.pack_name, else Nytheria. */
    static String title(Path config) {
        try {
            Path file = config == null ? null : config.resolve("welcome.json");
            if (file != null && Files.isRegularFile(file)) {
                String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                if (text.startsWith("﻿")) text = text.substring(1);
                if (MiniJson.parse(text) instanceof Map<?, ?> o) {
                    if (o.get("window_title") instanceof String s && !s.isBlank()) return s;
                    if (o.get("variables") instanceof Map<?, ?> v && v.get("pack_name") instanceof String s && !s.isBlank()) return s;
                }
            }
        } catch (Exception e) {
            LOG.debug("Early window (AWT): no title from welcome.json", e);
        }
        return TITLE;
    }

    /** branding/icon_*.png from the config folder if any, else the jar's window icons. */
    private static List<Image> icons(Path config) {
        List<Image> own = new ArrayList<>(), jar = new ArrayList<>();
        for (int i = 0; i < ICON_SIZES.length; i++) {
            BufferedImage o = config == null ? null : read(config.resolve("branding/icon_" + ICON_SIZES[i] + ".png"));
            if (o != null) own.add(o);
            BufferedImage j = image(null, null, JAR_TEXTURES + ICONS[i]);
            if (j != null) jar.add(j);
        }
        return own.isEmpty() ? jar : own;
    }

    /** The config folder's file if it is a readable image, else the jar's; null if neither. */
    private static BufferedImage image(Path config, String own, String jar) {
        if (config != null && own != null) {
            BufferedImage o = read(config.resolve(own));
            if (o != null) return o;
        }
        try (InputStream in = AwtWindow.class.getResourceAsStream(jar)) {
            return in == null ? null : limit(ImageIO.read(in));
        } catch (Exception e) {
            return null;
        }
    }

    private static BufferedImage read(Path file) {
        if (!Files.isRegularFile(file)) return null;
        try (InputStream in = Files.newInputStream(file)) {
            return limit(ImageIO.read(in));
        } catch (Exception e) {
            return null;
        }
    }

    private static BufferedImage limit(BufferedImage i) {
        return i == null || i.getWidth() > MAX_IMAGE_PX || i.getHeight() > MAX_IMAGE_PX ? null : i;
    }
}
