package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.function.Consumer;

public final class StageSelectionView extends JPanel {
    public StageSelectionView(Consumer<GameStage> onStageSelected, Runnable onBack) {
        Objects.requireNonNull(onStageSelected, "onStageSelected");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Spielstufe auswählen", SwingConstants.CENTER), BorderLayout.NORTH);

        JPanel stages = new JPanel(new GridLayout(GameStage.values().length, 1, 8, 8));
        for (GameStage stage : GameStage.values()) {
            JButton selectStage = new JButton(stage.getDisplayName());
            selectStage.addActionListener(event -> onStageSelected.accept(stage));
            stages.add(selectStage);
        }
        add(stages, BorderLayout.CENTER);

        JButton back = new JButton("Zurück");
        back.addActionListener(event -> onBack.run());
        add(back, BorderLayout.SOUTH);
    }
}
