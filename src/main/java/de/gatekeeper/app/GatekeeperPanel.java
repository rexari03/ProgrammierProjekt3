package de.gatekeeper.app;

import de.gatekeeper.controller.GameController;
import de.gatekeeper.controller.ScreenType;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.ui.GameView;
import de.gatekeeper.ui.MainMenuView;
import de.gatekeeper.ui.PauseView;
import de.gatekeeper.ui.RulesView;
import de.gatekeeper.ui.SettingsView;
import de.gatekeeper.ui.StageSelectionView;

import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.Objects;

public final class GatekeeperPanel extends JPanel {
    public static final String MAIN_MENU = "main-menu";
    public static final String STAGE_SELECTION = "stage-selection";
    public static final String SETTINGS = "settings";
    public static final String RULES = "rules";
    public static final String PAUSE = "pause";
    public static final String GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final GameController controller;
    private final Runnable onExit;
    private Component gameView;

    public GatekeeperPanel(Runnable onExit) {
        this.onExit = Objects.requireNonNull(onExit, "onExit");
        this.controller = new GameController(new GameSessionService());
        setLayout(cards);

        add(new MainMenuView(
                this::showStageSelection,
                this::showRules,
                this::showSettings,
                this::exit),
                MAIN_MENU);
        add(new StageSelectionView(this::startGame, this::showMainMenu), STAGE_SELECTION);
        add(new RulesView(this::closeRules), RULES);
        add(new SettingsView(controller::isSoundEnabled, controller::toggleSound, this::closeSettings), SETTINGS);
        add(new PauseView(this::resumeGame, this::showMainMenu, this::showRules), PAUSE);
        cards.show(this, MAIN_MENU);
    }

    private void showStageSelection() {
        controller.showScreen(ScreenType.STAGE_SELECTION);
        cards.show(this, STAGE_SELECTION);
    }

    private void showMainMenu() {
        controller.returnToMenu();
        if (gameView != null) {
            remove(gameView);
            gameView = null;
        }
        cards.show(this, MAIN_MENU);
        revalidate();
        repaint();
    }

    private void showRules() {
        controller.openRules();
        cards.show(this, RULES);
    }

    private void showSettings() {
        controller.openSettings();
        cards.show(this, SETTINGS);
    }

    private void closeRules() {
        controller.closeRules();
        cards.show(this, screenName(controller.getCurrentScreen()));
    }

    private void closeSettings() {
        controller.closeSettings();
        cards.show(this, screenName(controller.getCurrentScreen()));
    }

    private void pauseGame() {
        controller.pause();
        cards.show(this, PAUSE);
    }

    private void resumeGame() {
        controller.resume();
        cards.show(this, GAME);
    }

    private void exit() {
        controller.quitGame();
        onExit.run();
    }

    private String screenName(ScreenType screen) {
        return switch (screen) {
            case MAIN_MENU -> MAIN_MENU;
            case STAGE_SELECTION -> STAGE_SELECTION;
            case SETTINGS -> SETTINGS;
            case RULES -> RULES;
            case PAUSE -> PAUSE;
            case GAME -> GAME;
            default -> MAIN_MENU;
        };
    }

    private void startGame(GameStage stage) {
        var session = controller.startNewGame(stage);
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(
                session,
                this::showMainMenu,
                this::showRules,
                this::pauseGame,
                controller::toggleSound,
                controller::isSoundEnabled);
        add(gameView, GAME);
        revalidate();
        cards.show(this, GAME);
    }
}
