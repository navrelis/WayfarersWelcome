package navrelis.wayfarerswelcome.ui;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * A small pack mascot for tests: the Wayfarer's sheet with red and blue swapped (a blue-cloaked traveller) and the jar's
 * mascot.json, written into a config folder's mascot/ with welcome.json set to "mascot": "custom".
 */
final class TestMascot {
    private TestMascot() {}

    /** Writes mascot/mascot.png + mascot.json (extra: JSON members added at the top, e.g. "\"voice_lines\": {...},") and sets the mode. */
    static Path write(Path config, String extra) throws Exception {
        Path dir = Files.createDirectories(config.resolve("mascot"));
        BufferedImage sheet;
        try (InputStream in = TestMascot.class.getResourceAsStream(GuideView.MASCOT)) {
            sheet = ImageIO.read(in);
        }
        BufferedImage out = new BufferedImage(sheet.getWidth(), sheet.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < sheet.getHeight(); y++) {
            for (int x = 0; x < sheet.getWidth(); x++) {
                int c = sheet.getRGB(x, y);
                out.setRGB(x, y, c & 0xFF00FF00 | (c & 0xFF) << 16 | (c >> 16) & 0xFF);
            }
        }
        ImageIO.write(out, "png", dir.resolve("mascot.png").toFile());
        String json;
        try (InputStream in = TestMascot.class.getResourceAsStream(Assets.ROOT + "textures/mascot/mascot.json")) {
            json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Files.writeString(dir.resolve("mascot.json"), json.replaceFirst("\\{", "{" + extra));
        mode(config, "custom");
        return dir;
    }

    /** Sets welcome.json's "mascot" key. */
    static void mode(Path config, String mode) throws Exception {
        Path wj = config.resolve("welcome.json");
        String s = Files.readString(wj).replaceAll(",?\\s*\"mascot\"\\s*:\\s*\"[a-z]*\"", "");
        Files.writeString(wj, s.replaceFirst("\\{", "{\n  \"mascot\": \"" + mode + "\","));
    }

    /** A 16-bit PCM mono 44100 Hz WAV: a soft 440 Hz tone of this many seconds. */
    static void wav(Path file, double seconds) throws Exception {
        int n = (int) (44100 * seconds);
        ByteBuffer b = ByteBuffer.allocate(44 + 2 * n).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + 2 * n).put("WAVE".getBytes(StandardCharsets.US_ASCII));
        b.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short) 1).putShort((short) 1).putInt(44100).putInt(88200).putShort((short) 2).putShort((short) 16);
        b.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(2 * n);
        for (int i = 0; i < n; i++) b.putShort((short) (Math.sin(i * 2 * Math.PI * 440 / 44100) * 3000));
        Files.write(file, b.array());
    }
}
