package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.function.Consumer;

public final class LeaderboardNameEntryView extends JPanel {
    private final Consumer<String> onSubmit;
    private final JLabel stageLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel scoreLabel = new JLabel("", SwingConstants.LEFT);
    private final JTextField nameField = new JTextField(18);
    private final JLabel warningLabel = new JLabel("Bitte gib einen Namen ein.", SwingConstants.CENTER);

    public LeaderboardNameEntryView(AssetLoader assets, Consumer<String> onSubmit, Runnable onCancel) {
        Objects.requireNonNull(assets, "assets");
        this.onSubmit = Objects.requireNonNull(onSubmit, "onSubmit");
        Objects.requireNonNull(onCancel, "onCancel");

        UiControls.configureScreen(this, 14, 16, 24);

        add(UiControls.mockupHeader("Bestenliste", null), BorderLayout.NORTH);
        add(UiControls.wrapCentered(buildCard(assets, onCancel)), BorderLayout.CENTER);

        UiControls.bindEscape(this, "cancel", onCancel);
    }

    public void prepare(GameStage stage, int score) {
        Objects.requireNonNull(stage, "stage");
        stageLabel.setText("Spielstufe: " + stage.getDisplayName());
        scoreLabel.setText("Punkteanzahl: " + score + " Punkte");
        nameField.setText("");
        warningLabel.setVisible(false);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
    }

    private JPanel buildCard(AssetLoader assets, Runnable onCancel) {
        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 24, 36));

        JLabel heading = new JLabel("Neuer Eintrag", SwingConstants.CENTER);
        heading.setFont(PixelTheme.FONT_TITLE);
        heading.setForeground(PixelTheme.TEXT_DARK);

        stageLabel.setFont(PixelTheme.FONT_SUBTITLE);
        stageLabel.setForeground(PixelTheme.TEXT_DARK);

        scoreLabel.setFont(PixelTheme.FONT_SUBTITLE);
        scoreLabel.setForeground(PixelTheme.ACCENT_BLUE);

        JLabel namePrompt = new JLabel("Name:", SwingConstants.LEFT);
        namePrompt.setFont(PixelTheme.FONT_SUBTITLE);
        namePrompt.setForeground(PixelTheme.TEXT_DARK);

        nameField.setFont(PixelTheme.FONT_BUTTON);
        nameField.setForeground(PixelTheme.TEXT_DARK);
        nameField.setBackground(PixelTheme.BG_CARD);
        nameField.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 6, 10));
        nameField.setPreferredSize(new Dimension(380, 46));
        nameField.addActionListener(event -> submit());

        warningLabel.setFont(PixelTheme.FONT_BODY);
        warningLabel.setForeground(PixelTheme.ACCENT_RED);
        warningLabel.setVisible(false);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 16, 0));
        buttons.setOpaque(false);
        JButton submitBtn = UiControls.sizedButton("Eintragen", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 20), 182, 46, this::submit);
        JButton cancelBtn = UiControls.sizedButton("Abbrechen", 'A', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_REJECT, 20), 182, 46, onCancel);
        buttons.add(submitBtn);
        buttons.add(cancelBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        UiControls.addRow(card, gbc, heading, 0, 12);
        UiControls.addRow(card, gbc, stageLabel, 0, 4);
        UiControls.addRow(card, gbc, scoreLabel, 0, 14);
        UiControls.addRow(card, gbc, namePrompt, 0, 4);
        UiControls.addRow(card, gbc, nameField, 0, 8);
        UiControls.addRow(card, gbc, warningLabel, 0, 10);
        UiControls.addRow(card, gbc, buttons, 6, 0);
        return card;
    }

    private void submit() {
        String trimmed = nameField.getText().trim();
        if (trimmed.isEmpty()) {
            warningLabel.setVisible(true);
            revalidate();
            repaint();
            nameField.requestFocusInWindow();
            return;
        }
        warningLabel.setVisible(false);
        onSubmit.accept(trimmed);
    }
}
