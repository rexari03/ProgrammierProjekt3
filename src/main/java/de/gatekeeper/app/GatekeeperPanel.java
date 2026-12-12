package de.gatekeeper.app;

import de.gatekeeper.controller.GameController;
import de.gatekeeper.controller.ScreenType;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.TicketValidationService;
import de.gatekeeper.service.ControlCaseCatalog;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.ui.AssetLoader;
import de.gatekeeper.ui.GameView;
import de.gatekeeper.ui.MainMenuView;
import de.gatekeeper.ui.PauseView;
import de.gatekeeper.ui.RulesView;
import de.gatekeeper.ui.SettingsView;
import de.gatekeeper.ui.SoundPlayer;
import de.gatekeeper.ui.StageSelectionView;
import de.gatekeeper.ui.SwingTickScheduler;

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
    private final AssetLoader assetLoader = new AssetLoader();
    private final SoundPlayer soundPlayer;
    private final Runnable onExit;
    private final PauseView pauseView;
    private Component gameView;

    public GatekeeperPanel(Runnable onExit) {
        this.onExit = Objects.requireNonNull(onExit, "onExit");
        this.controller = new GameController(
                new GameSessionService(),
                new ControlCaseCatalog(),
                new TicketValidationService(),
                new SwingTickScheduler());
        this.soundPlayer = new SoundPlayer(assetLoader, controller::isSoundEnabled);
        this.pauseView = new PauseView(assetLoader, this::resumeGame, this::showMainMenu, this::showRules);
        setLayout(cards);

        add(new MainMenuView(
                assetLoader,
                this::showStageSelection,
                this::showRules,
                this::showSettings,
                this::exit),
                MAIN_MENU);
        add(new StageSelectionView(assetLoader, this::startGame, this::showMainMenu), STAGE_SELECTION);
        add(new RulesView(assetLoader, this::closeRules), RULES);
        add(new SettingsView(assetLoader, controller::isSoundEnabled, this::toggleSound, this::closeSettings),
                SETTINGS);
        add(pauseView, PAUSE);
        cards.show(this, MAIN_MENU);
    }

    private void showStageSelection() {
        controller.showScreen(ScreenType.STAGE_SELECTION);
        cards.show(this, STAGE_SELECTION);
    }

    private void showMainMenu() {
        soundPlayer.stopStadiumAmbience();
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
        soundPlayer.stopStadiumAmbience();
        var session = controller.pause();
        if (session != null) {
            pauseView.setStage(session.stage());
        }
        cards.show(this, PAUSE);
    }

    private void resumeGame() {
        controller.resume();
        soundPlayer.startStadiumAmbience();
        cards.show(this, GAME);
    }

    private void toggleSound() {
        controller.toggleSound();
        soundPlayer.syncSoundState();
    }

    private void exit() {
        soundPlayer.close();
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
        pauseView.setStage(stage);
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(
                assetLoader,
                soundPlayer,
                session,
                this::showMainMenu,
                this::showRules,
                this::pauseGame,
                this::toggleSound,
                controller::isSoundEnabled);
        add(gameView, GAME);
        soundPlayer.startStadiumAmbience();
        revalidate();
        cards.show(this, GAME);
    }
}
