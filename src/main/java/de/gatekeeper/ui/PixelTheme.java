package de.gatekeeper.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * Zentrales Pixel-Art-Theme (Stadionblau-Palette, Jersey-15-Pixel-Typo, scharfe Rahmen).
 */
final class PixelTheme {
    static final Color BG_DARK = new Color(0x0B, 0x13, 0x2B);
    static final Color BG_PANEL = new Color(0x14, 0x21, 0x3D);
    static final Color BG_SURFACE = new Color(0x1E, 0x29, 0x3B);
    static final Color BG_CARD = new Color(0xF8, 0xFA, 0xFC);
    static final Color BG_CARD_ALT = new Color(0xE2, 0xE8, 0xF0);

    static final Color BORDER_DARK = new Color(0x0F, 0x17, 0x2A);
    static final Color BORDER_ACCENT = new Color(0x38, 0xBD, 0xF8);
    static final Color BORDER_MUTED = new Color(0x47, 0x55, 0x69);

    static final Color TEXT_LIGHT = new Color(0xF8, 0xFA, 0xFC);
    static final Color TEXT_MUTED = new Color(0xCB, 0xD5, 0xE1);
    static final Color TEXT_DARK = new Color(0x0F, 0x17, 0x2A);

    static final Color ACCENT_GREEN = new Color(0x16, 0xA3, 0x4A);
    static final Color ACCENT_RED = new Color(0xDC, 0x26, 0x26);
    static final Color ACCENT_BLUE = new Color(0x25, 0x63, 0xEB);
    static final Color ACCENT_AMBER = new Color(0xF5, 0x9E, 0x0B);

    private static final String JERSEY_FONT_PATH = "/fonts/Jersey15-Regular.ttf";
    private static final Font BASE_FONT = loadBaseFont();

    static final Font FONT_TITLE = font(44f);
    static final Font FONT_HEADING = font(30f);
    static final Font FONT_SUBTITLE = font(24f);
    static final Font FONT_BUTTON = font(22f);
    static final Font FONT_HUD = font(22f);
    static final Font FONT_BODY = font(19f);

    private PixelTheme() {
    }

    static Font font(float size) {
        return BASE_FONT.deriveFont(size);
    }

    private static Font loadBaseFont() {
        try {
            return new AssetLoader().loadFont(JERSEY_FONT_PATH, 16f);
        } catch (RuntimeException ex) {
            return new Font(Font.MONOSPACED, Font.PLAIN, 16);
        }
    }

    static Border pixelBorder(Color outer, Color inner, int padY, int padX) {
        Border frame = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outer, 3),
                BorderFactory.createLineBorder(inner, 2));
        return BorderFactory.createCompoundBorder(
                frame,
                BorderFactory.createEmptyBorder(padY, padX, padY, padX));
    }

    static void styleButton(JButton button, Color bg, Color fg) {
        Color hoverBg = brighten(bg, 22);
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setIconTextGap(10);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(pixelBorder(BORDER_DARK, brighten(bg, 45), 8, 14));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    private static Color brighten(Color c, int delta) {
        return new Color(
                Math.min(255, c.getRed() + delta),
                Math.min(255, c.getGreen() + delta),
                Math.min(255, c.getBlue() + delta));
    }

    /**
     * Zeichnet Pixel-Art-Grafiken (Hintergrund + optionales Charakter-Overlay) scharf per Nearest-Neighbor.
     */
    static final class PixelImagePanel extends JPanel {
        private BufferedImage background;
        private BufferedImage overlay;

        PixelImagePanel(BufferedImage background) {
            this(background, null);
        }

        PixelImagePanel(BufferedImage background, BufferedImage overlay) {
            this.background = Objects.requireNonNull(background, "background");
            this.overlay = overlay;
            setOpaque(false);
        }

        void setImages(BufferedImage background, BufferedImage overlay) {
            this.background = Objects.requireNonNull(background, "background");
            this.overlay = overlay;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            try {
                g2d.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int pw = getWidth();
                int ph = getHeight();
                if (overlay == null) {
                    drawContained(g2d, background, pw, ph);
                } else {
                    g2d.drawImage(background, 0, 0, pw, ph, null);
                    int spriteSize = Math.min((int) (pw * 0.62), (int) (ph * 0.56));
                    int sx = (pw - spriteSize) / 2;
                    int sy = (int) (ph * 0.83) - spriteSize;
                    g2d.drawImage(overlay, sx, Math.max(8, sy), spriteSize, spriteSize, null);
                }
            } finally {
                g2d.dispose();
            }
        }

        private static void drawContained(Graphics2D g2d, BufferedImage img, int pw, int ph) {
            double scale = Math.min((double) pw / img.getWidth(), (double) ph / img.getHeight());
            int w = Math.max(1, (int) Math.round(img.getWidth() * scale));
            int h = Math.max(1, (int) Math.round(img.getHeight() * scale));
            g2d.drawImage(img, (pw - w) / 2, (ph - h) / 2, w, h, null);
        }
    }
}
