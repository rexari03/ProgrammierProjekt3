package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.ImageIcon;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lädt und cached Bild- und Audio-Ressourcen aus dem Klassenpfad.
 */
public final class AssetLoader {
    public enum ImageAsset {
        FAN_CASUAL_01("fans/fan_casual_01.png"),
        FAN_CASUAL_02("fans/fan_casual_02.png"),
        FAN_SUPPORTER_03("fans/fan_supporter_03.png"),
        FAN_JERSEY_04("fans/fan_jersey_04.png"),
        FAN_CAP_05("fans/fan_cap_05.png"),
        FAN_SENIOR_06("fans/fan_senior_06.png"),
        FAN_BEANIE_07("fans/fan_beanie_07.png"),
        FAN_SCARF_08("fans/fan_scarf_08.png"),
        FAN_VIP_09("fans/fan_vip_09.png"),
        TECHNICIAN_SUSPICIOUS("fans/technician_suspicious.png"),
        TICKET_PAPER("tickets/paper_ticket_template.png"),
        TICKET_SMARTPHONE("tickets/smartphone_ticket_template.png"),
        TICKET_SECURITY_BADGE("tickets/security_badge_template.png"),
        MENU_BANNER("ui/menu_banner.png"),
        ICON_PLAY("ui/icon_play.png"),
        ICON_RULES("ui/icon_rules.png"),
        ICON_SETTINGS("ui/icon_settings.png"),
        ICON_PAUSE("ui/icon_pause.png"),
        ICON_EXIT("ui/icon_exit.png"),
        ICON_CLOCK("ui/icon_clock.png"),
        ICON_ALLOW("ui/icon_allow.png"),
        ICON_REJECT("ui/icon_reject.png"),
        ICON_HEART_FULL("ui/icon_heart_full.png"),
        ICON_HEART_EMPTY("ui/icon_heart_empty.png"),
        ICON_SOUND_ON("ui/icon_sound_on.png"),
        ICON_SOUND_OFF("ui/icon_sound_off.png"),
        ICON_USB_WARNING("ui/icon_usb_warning.png"),
        HOLOGRAM_SEAL("ui/hologram_seal.png");

        private final String relativePath;

        ImageAsset(String relativePath) {
            this.relativePath = relativePath;
        }

        public String path() {
            return "/images/" + relativePath;
        }
    }

    public enum SoundEffect {
        SCAN_OK,
        SCAN_ERROR,
        GLITCH_ALERT,
        STADIUM_LOOP;

        public String path() {
            return "/audio/" + name().toLowerCase(Locale.ROOT) + ".wav";
        }
    }

    private final Map<String, BufferedImage> imageCache = new ConcurrentHashMap<>();
    private final Map<String, Font> fontCache = new ConcurrentHashMap<>();

    public Font loadFont(String resourcePath, float size) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        if (!Float.isFinite(size) || size <= 0f) {
            throw new IllegalArgumentException("Schriftgröße muss positiv sein");
        }
        Font baseFont = fontCache.computeIfAbsent(resourcePath, AssetLoader::readFont);
        return baseFont.deriveFont(size);
    }

    public BufferedImage loadImage(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        return imageCache.computeIfAbsent(resourcePath, AssetLoader::readImage);
    }

    public BufferedImage load(ImageAsset asset) {
        return loadImage(Objects.requireNonNull(asset, "asset").path());
    }

    public BufferedImage loadStageBackground(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        return loadImage("/images/stages/" + stage.name().toLowerCase(Locale.ROOT) + "_gate.png");
    }

    public ImageIcon loadIcon(ImageAsset asset, int size) {
        return loadIcon(asset, size, size);
    }

    public ImageIcon loadIcon(ImageAsset asset, int width, int height) {
        return new ImageIcon(scaleNearestNeighbor(load(asset), width, height));
    }

    public ImageIcon loadStageThumbnail(GameStage stage, int width, int height) {
        return new ImageIcon(scaleNearestNeighbor(loadStageBackground(stage), width, height));
    }

    /**
     * Skaliert Pixel-Art verlustfrei mit Nearest-Neighbor-Interpolation.
     */
    public static BufferedImage scaleNearestNeighbor(BufferedImage source, int width, int height) {
        Objects.requireNonNull(source, "source");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Zielmaße müssen positiv sein");
        }
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        try {
            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(source, 0, 0, width, height, null);
        } finally {
            g2d.dispose();
        }
        return scaled;
    }

    public AudioInputStream openAudioStream(SoundEffect effect) {
        Objects.requireNonNull(effect, "effect");
        URL url = AssetLoader.class.getResource(effect.path());
        if (url == null) {
            throw new IllegalStateException("Fehlende Audio-Ressource: " + effect.path());
        }
        try {
            return AudioSystem.getAudioInputStream(url);
        } catch (UnsupportedAudioFileException | IOException ex) {
            throw new IllegalStateException("Audio-Ressource nicht lesbar: " + effect.path(), ex);
        }
    }

    private static Font readFont(String resourcePath) {
        try (InputStream stream = AssetLoader.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Fehlende Schriftart-Ressource: " + resourcePath);
            }
            Font baseFont = Font.createFont(Font.TRUETYPE_FONT, stream);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);
            return baseFont;
        } catch (FontFormatException | IOException ex) {
            throw new IllegalStateException("Schriftart-Ressource nicht lesbar: " + resourcePath, ex);
        }
    }

    private static BufferedImage readImage(String resourcePath) {
        try (InputStream stream = AssetLoader.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Fehlende Bild-Ressource: " + resourcePath);
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Ungültiges Bildformat: " + resourcePath);
            }
            return image;
        } catch (IOException ex) {
            throw new IllegalStateException("Bild-Ressource nicht lesbar: " + resourcePath, ex);
        }
    }
}
