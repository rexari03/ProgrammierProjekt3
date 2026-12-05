package de.gatekeeper.app;

import de.gatekeeper.controller.GameController;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.ui.GameView;
import de.gatekeeper.ui.MainMenuView;
import de.gatekeeper.ui.StageSelectionView;

import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.Objects;

public final class GatekeeperPanel extends JPanel {
    private static final String MAIN_MENU = "main-menu";
    private static final String STAGE_SELECTION = "stage-selection";
    private static final String GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final GameController controller;
    private final Runnable onExit;
    private Component gameView;

    public GatekeeperPanel(Runnable onExit) {
        this.onExit = Objects.requireNonNull(onExit, "onExit");
        this.controller = new GameController(new GameSessionService());
        setLayout(cards);

        add(new MainMenuView(this::showStageSelection, this.onExit), MAIN_MENU);
        add(new StageSelectionView(this::startGame, this::showMainMenu), STAGE_SELECTION);
        cards.show(this, MAIN_MENU);
    }

    private void showStageSelection() {
        cards.show(this, STAGE_SELECTION);
    }

    private void showMainMenu() {
        controller.returnToMenu();
        cards.show(this, MAIN_MENU);
    }

    private void startGame(GameStage stage) {
        var session = controller.startNewGame(stage);
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(session, this::showMainMenu);
        add(gameView, GAME);
        revalidate();
        cards.show(this, GAME);
    }
}
