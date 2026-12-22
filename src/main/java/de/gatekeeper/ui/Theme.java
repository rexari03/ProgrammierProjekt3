package de.gatekeeper.ui;

import de.gatekeeper.logic.EverydaySafetyAdvice;
import de.gatekeeper.logic.GameStage;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

final class Theme {
    record HeaderBar(JPanel panel, JLabel title) {
    }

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
    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Font> FONT_CACHE = new ConcurrentHashMap<>();
    private static final Font BASE_FONT = loadBaseFont();

    static final Font FONT_TITLE = font(44f);
    static final Font FONT_HEADING = font(30f);
    static final Font FONT_SUBTITLE = font(24f);
    static final Font FONT_BUTTON = font(22f);
    static final Font FONT_HUD = font(22f);
    static final Font FONT_BODY = font(19f);

    private Theme() {
    }

    static Font font(float size) {
        return BASE_FONT.deriveFont(size);
    }

    static Font loadFont(String resourcePath, float size) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        if (!Float.isFinite(size) || size <= 0f) {
            throw new IllegalArgumentException("Schriftgröße muss positiv sein");
        }
        return FONT_CACHE.computeIfAbsent(resourcePath, Theme::readFont).deriveFont(size);
    }

    static BufferedImage loadImage(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        return IMAGE_CACHE.computeIfAbsent(resourcePath, Theme::readImage);
    }

    static BufferedImage stageBackground(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        return loadImage("/images/stages/" + stage.name().toLowerCase(Locale.ROOT) + "_gate.png");
    }

    static ImageIcon icon(String resourcePath, int size) {
        return new ImageIcon(scaleNearestNeighbor(loadImage(resourcePath), size, size));
    }

    static BufferedImage scaleNearestNeighbor(BufferedImage source, int width, int height) {
        Objects.requireNonNull(source, "source");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Zielmaße müssen positiv sein");
        }
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(source, 0, 0, width, height, null);
        } finally {
            g2d.dispose();
        }
        return scaled;
    }

    static Border pixelBorder(Color outer, Color inner, int padY, int padX) {
        Border frame = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outer, 3), BorderFactory.createLineBorder(inner, 2));
        return BorderFactory.createCompoundBorder(frame, BorderFactory.createEmptyBorder(padY, padX, padY, padX));
    }

    static void styleButton(JButton button, Color bg, Color fg) {
        Color hoverBg = brighten(bg, 22);
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(true);
        button.setIconTextGap(10);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(pixelBorder(BORDER_DARK, brighten(bg, 45), 8, 14));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(bg); }
        });
    }

    static void configureScreen(JPanel panel, int gap, int padY, int padX) {
        panel.setBackground(BG_DARK);
        panel.setLayout(new BorderLayout(gap, gap));
        panel.setBorder(BorderFactory.createEmptyBorder(padY, padX, padY, padX));
    }

    static JLabel label(String text, Font font, Color color) {
        return label(text, font, color, SwingConstants.CENTER);
    }

    static JLabel label(String text, Font font, Color color, int align) {
        JLabel label = new JLabel(text, align);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static JPanel transparentPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel cardPanel(LayoutManager layout, Color bg, Color accentBorder) {
        return cardPanel(layout, bg, accentBorder, 12, 14);
    }

    static JPanel cardPanel(LayoutManager layout, Color bg, Color accentBorder, int padY, int padX) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(bg);
        panel.setBorder(pixelBorder(BORDER_DARK, accentBorder, padY, padX));
        return panel;
    }

    static GridBagConstraints gbc(int x, int y, double wx, int fill, Insets insets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = wx;
        c.fill = fill;
        c.insets = insets;
        return c;
    }

    static JButton button(String text, char mnemonic, Color bg, ImageIcon icon, Runnable action) {
        JButton button = new JButton(text, icon);
        button.setMnemonic(mnemonic);
        if (action != null) {
            button.addActionListener(event -> action.run());
        }
        styleButton(button, bg, TEXT_LIGHT);
        return button;
    }

    static JButton sizedButton(String text, char mnemonic, Color bg, ImageIcon icon,
                               int width, int height, Runnable action) {
        JButton button = button(text, mnemonic, bg, icon, action);
        button.setPreferredSize(new Dimension(width, height));
        return button;
    }

    static JButton compactButton(String text, char mnemonic, Color bg, ImageIcon icon,
                                 String tooltip, Runnable action) {
        JButton button = button(text, mnemonic, bg, icon, action);
        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }
        button.setIconTextGap(6);
        button.setBorder(pixelBorder(BORDER_DARK, BORDER_ACCENT, 6, 10));
        return button;
    }

    static HeaderBar header(String centerTitle, JComponent rightComponent) {
        JPanel bar = cardPanel(new BorderLayout(12, 0), BG_PANEL, BORDER_ACCENT, 8, 12);
        JLabel badge = label("GateKeeper", FONT_HEADING, TEXT_LIGHT, SwingConstants.LEFT);
        badge.setBackground(BG_SURFACE);
        badge.setOpaque(true);
        badge.setBorder(pixelBorder(BORDER_DARK, BORDER_ACCENT, 4, 10));
        bar.add(badge, BorderLayout.WEST);
        JLabel title = label(centerTitle == null ? "" : centerTitle, FONT_HEADING, TEXT_LIGHT);
        bar.add(title, BorderLayout.CENTER);
        if (rightComponent != null) {
            bar.add(rightComponent, BorderLayout.EAST);
        }
        return new HeaderBar(bar, title);
    }

    static JLabel timeBox(int initialSeconds) {
        JLabel box = label(formatTime(initialSeconds), FONT_HUD, ACCENT_AMBER);
        box.setIcon(icon("/images/ui/icon_clock.png", 20));
        box.setBackground(BG_SURFACE);
        box.setOpaque(true);
        box.setIconTextGap(8);
        box.setBorder(pixelBorder(BORDER_DARK, BORDER_ACCENT, 4, 10));
        return box;
    }

    static String formatTime(int seconds) {
        int safe = Math.max(0, seconds);
        return String.format("Zeit: %02d:%02d", safe / 60, safe % 60);
    }

    static JPanel backFooter(Runnable onBack) {
        JPanel footer = transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.add(button("Zurück", 'Z', ACCENT_BLUE, icon("/images/ui/icon_exit.png", 22), onBack));
        return footer;
    }

    static JPanel safetyPanel() {
        JPanel panel = cardPanel(new BorderLayout(0, 8), BG_CARD_ALT, ACCENT_AMBER, 8, 12);
        panel.add(label(EverydaySafetyAdvice.TITLE, FONT_SUBTITLE, TEXT_DARK), BorderLayout.NORTH);
        JPanel actions = transparentPanel(new GridLayout(1, EverydaySafetyAdvice.actions().size(), 10, 0));
        for (String action : EverydaySafetyAdvice.actions()) {
            JLabel entry = label(htmlBlock(action, 135, true), FONT_BODY, TEXT_DARK);
            entry.setAlignmentY(Component.CENTER_ALIGNMENT);
            actions.add(entry);
        }
        panel.add(actions, BorderLayout.CENTER);
        return panel;
    }

    static JPanel wrapCentered(JComponent component) {
        JPanel wrap = transparentPanel(new GridBagLayout());
        wrap.add(component);
        return wrap;
    }

    static GridBagConstraints columnGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    static void addRow(JPanel panel, GridBagConstraints gbc, JComponent component, int top, int bottom) {
        gbc.insets = new Insets(top, 0, bottom, 0);
        panel.add(component, gbc);
        gbc.gridy++;
    }

    static JScrollPane verticalScrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(new VerticalScrollPanel(content));
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    static void bindEscape(JComponent component, String actionKey, Runnable action) {
        bindKey(component, "ESCAPE", actionKey, action);
    }

    static void bindKey(JComponent component, String keyStroke, String actionKey, Runnable action) {
        Objects.requireNonNull(action, "action");
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        component.getActionMap().put(actionKey, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { action.run(); }
        });
    }

    static String htmlBlock(String plainText, int widthPx, boolean centered) {
        String style = (centered ? "text-align:center; " : "") + (widthPx > 0 ? "width:" + widthPx + "px;" : "");
        return "<html><div style='" + style + "'>" + escapeHtml(plainText) + "</div></html>";
    }

    static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static <T> T loadResource(String path, String label, ResourceReader<T> reader) {
        try (InputStream stream = Theme.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Fehlende " + label + "-Ressource: " + path);
            }
            return reader.read(stream);
        } catch (FontFormatException | IOException ex) {
            throw new IllegalStateException(label + "-Ressource nicht lesbar: " + path, ex);
        }
    }

    @FunctionalInterface
    private interface ResourceReader<T> {
        T read(InputStream stream) throws IOException, FontFormatException;
    }

    private static Color brighten(Color c, int delta) {
        return new Color(Math.min(255, c.getRed() + delta), Math.min(255, c.getGreen() + delta),
                Math.min(255, c.getBlue() + delta));
    }

    private static Font loadBaseFont() {
        try {
            return loadFont(JERSEY_FONT_PATH, 16f);
        } catch (RuntimeException ex) {
            return new Font(Font.MONOSPACED, Font.PLAIN, 16);
        }
    }

    private static Font readFont(String resourcePath) {
        return loadResource(resourcePath, "Schriftart", stream -> {
            Font baseFont = Font.createFont(Font.TRUETYPE_FONT, stream);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);
            return baseFont;
        });
    }

    private static BufferedImage readImage(String resourcePath) {
        return loadResource(resourcePath, "Bild", stream -> {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Ungültiges Bildformat: " + resourcePath);
            }
            return image;
        });
    }

    static final class PixelImagePanel extends JPanel {
        private BufferedImage background;
        private BufferedImage overlay;

        PixelImagePanel(BufferedImage background) { this(background, null); }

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
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int pw = getWidth();
                int ph = getHeight();
                if (overlay == null) {
                    double scale = Math.min((double) pw / background.getWidth(), (double) ph / background.getHeight());
                    int w = Math.max(1, (int) Math.round(background.getWidth() * scale));
                    int h = Math.max(1, (int) Math.round(background.getHeight() * scale));
                    g2d.drawImage(background, (pw - w) / 2, (ph - h) / 2, w, h, null);
                } else {
                    g2d.drawImage(background, 0, 0, pw, ph, null);
                    int spriteSize = Math.min((int) (pw * 0.62), (int) (ph * 0.56));
                    g2d.drawImage(overlay, (pw - spriteSize) / 2, Math.max(8, (int) (ph * 0.83) - spriteSize),
                            spriteSize, spriteSize, null);
                }
            } finally {
                g2d.dispose();
            }
        }
    }

    private static final class VerticalScrollPanel extends JPanel implements Scrollable {
        private VerticalScrollPanel(JComponent content) {
            super(new BorderLayout());
            setOpaque(false);
            add(content, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 48; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
