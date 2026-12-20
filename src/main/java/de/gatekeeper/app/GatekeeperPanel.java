package de.gatekeeper.app;

import de.gatekeeper.controller.GameController;
import de.gatekeeper.controller.ScreenType;
import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.DecisionResult;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.domain.TicketValidationService;
import de.gatekeeper.service.ControlCaseCatalog;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.service.LeaderboardService;
import de.gatekeeper.service.TickScheduler;
import de.gatekeeper.ui.AssetLoader;
import de.gatekeeper.ui.AssetLoader.SoundEffect;
import de.gatekeeper.ui.BriefingView;
import de.gatekeeper.ui.FeedbackView;
import de.gatekeeper.ui.GameView;
import de.gatekeeper.ui.LeaderboardNameEntryView;
import de.gatekeeper.ui.LeaderboardView;
import de.gatekeeper.ui.MainMenuView;
import de.gatekeeper.ui.PauseView;
import de.gatekeeper.ui.ResultView;
import de.gatekeeper.ui.RulesView;
import de.gatekeeper.ui.SettingsView;
import de.gatekeeper.ui.SoundPlayer;
import de.gatekeeper.ui.StageSelectionView;
import de.gatekeeper.ui.SwingTickScheduler;
import de.gatekeeper.ui.TerminalDisruptionView;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.util.Objects;

public final class GatekeeperPanel extends JPanel {
    public static final String MAIN_MENU = "main-menu";
    public static final String STAGE_SELECTION = "stage-selection";
    public static final String BRIEFING = "briefing";
    public static final String SETTINGS = "settings";
    public static final String RULES = "rules";
    public static final String PAUSE = "pause";
    public static final String GAME = "game";
    public static final String FEEDBACK = "feedback";
    public static final String TERMINAL_DISRUPTION = "terminal-disruption";
    public static final String RESULT = "result";
    public static final String LEADERBOARD = "leaderboard";
    public static final String LEADERBOARD_NAME_ENTRY = "leaderboard-name-entry";

    private final CardLayout cards = new CardLayout();
    private final GameController controller;
    private final LeaderboardService leaderboardService;
    private final AssetLoader assetLoader = new AssetLoader();
    private final SoundPlayer soundPlayer;
    private final Runnable onExit;

    private final PauseView pauseView;
    private final BriefingView briefingView;
    private final FeedbackView feedbackView;
    private final ResultView resultView;
    private final LeaderboardView leaderboardView;
    private final LeaderboardNameEntryView leaderboardNameEntryView;
    private final TerminalDisruptionView terminalDisruptionView;

    private GameView gameView;
    private GameStage lastStage;
    private GameStage pendingBriefingStage = GameStage.OBERLIGA;
    private String returnCardFromLeaderboard = MAIN_MENU;
    private boolean pausedFromFeedback;

    public GatekeeperPanel(Runnable onExit) {
        this(new LeaderboardService(), new SwingTickScheduler(), onExit);
    }

    public GatekeeperPanel(LeaderboardService leaderboardService,
                           TickScheduler tickScheduler,
                           Runnable onExit) {
        this.leaderboardService = Objects.requireNonNull(leaderboardService, "leaderboardService");
        Objects.requireNonNull(tickScheduler, "tickScheduler");
        this.onExit = Objects.requireNonNull(onExit, "onExit");

        this.controller = new GameController(
                new GameSessionService(),
                new ControlCaseCatalog(),
                new TicketValidationService(),
                tickScheduler);
        this.controller.setOnStateChanged(() -> invokeOnEdt(this::syncStateFromController));

        this.soundPlayer = new SoundPlayer(assetLoader, controller::isSoundEnabled);
        this.terminalDisruptionView = new TerminalDisruptionView(
                controller::startTerminalRecovery, controller::enterRecoveryKey, this::showMainMenu);
        this.pauseView = new PauseView(assetLoader, this::resumeGame, this::showMainMenu, this::showRules);
        this.briefingView = new BriefingView(assetLoader,
                () -> startGame(pendingBriefingStage),
                this::showStageSelection);
        this.feedbackView = new FeedbackView(
                assetLoader,
                this::handleNextTicket,
                this::showRules,
                this::pauseGame,
                this::toggleSound,
                controller::isSoundEnabled,
                this::showMainMenu);
        this.resultView = new ResultView(
                assetLoader,
                this::playAgain,
                this::openLeaderboardEntry,
                this::openLeaderboardFromResult,
                this::showMainMenu);
        this.leaderboardView = new LeaderboardView(
                assetLoader,
                this::showLeaderboardStage,
                this::closeLeaderboard);
        this.leaderboardNameEntryView = new LeaderboardNameEntryView(
                assetLoader,
                this::submitLeaderboardEntry,
                this::cancelLeaderboardEntry);

        setLayout(cards);
        add(new MainMenuView(
                assetLoader,
                this::showStageSelection,
                this::showRules,
                this::showSettings,
                this::openLeaderboardFromMenu,
                this::exit),
                MAIN_MENU);
        add(new StageSelectionView(assetLoader, this::showBriefing, this::showMainMenu), STAGE_SELECTION);
        add(briefingView, BRIEFING);
        add(new RulesView(assetLoader, this::closeRules), RULES);
        add(new SettingsView(assetLoader, controller::isSoundEnabled, this::toggleSound, this::closeSettings),
                SETTINGS);
        add(pauseView, PAUSE);
        add(feedbackView, FEEDBACK);
        add(terminalDisruptionView, TERMINAL_DISRUPTION);
        add(resultView, RESULT);
        add(leaderboardView, LEADERBOARD);
        add(leaderboardNameEntryView, LEADERBOARD_NAME_ENTRY);
        cards.show(this, MAIN_MENU);
    }

    private void showStageSelection() {
        navigate(ScreenType.STAGE_SELECTION);
    }

    private void showBriefing(GameStage stage) {
        pendingBriefingStage = Objects.requireNonNull(stage, "stage");
        briefingView.prepare(stage);
        cards.show(this, BRIEFING);
    }

    private void navigate(ScreenType screen) {
        controller.showScreen(screen);
        cards.show(this, screenName(screen));
    }

    private void showMainMenu() {
        soundPlayer.stopStadiumAmbience();
        pausedFromFeedback = false;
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
        if (controller.getCurrentScreen() == ScreenType.FEEDBACK) {
            showFeedbackFromController();
            return;
        }
        if (controller.getCurrentScreen() == ScreenType.GAME) {
            syncGameViewFromController();
        }
        cards.show(this, screenName(controller.getCurrentScreen()));
    }

    private void closeSettings() {
        controller.closeSettings();
        cards.show(this, screenName(controller.getCurrentScreen()));
    }

    private void pauseGame() {
        soundPlayer.stopStadiumAmbience();
        pausedFromFeedback = controller.getCurrentScreen() == ScreenType.FEEDBACK;
        var session = controller.pause();
        if (session != null) {
            pauseView.setStage(session.stage());
        }
        cards.show(this, PAUSE);
    }

    private void resumeGame() {
        controller.resume();
        soundPlayer.startStadiumAmbience();
        if (pausedFromFeedback) {
            pausedFromFeedback = false;
            controller.showScreen(ScreenType.FEEDBACK);
            showFeedbackFromController();
            return;
        }
        syncGameViewFromController();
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

    private void startGame(GameStage stage) {
        lastStage = stage;
        pausedFromFeedback = false;
        var session = controller.startNewGame(stage);
        pauseView.setStage(stage);
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(
                assetLoader,
                session,
                this::handleDecision,
                this::showMainMenu,
                this::showRules,
                this::pauseGame,
                this::toggleSound,
                controller::isSoundEnabled);
        add(gameView, GAME);
        syncGameViewFromController();
        soundPlayer.startStadiumAmbience();
        revalidate();
        syncStateFromController();
    }

    private void handleDecision(AdmissionDecision decision) {
        var maybeResult = controller.makeDecision(decision);
        if (maybeResult.isEmpty()) {
            return;
        }
        DecisionResult result = maybeResult.get();
        soundPlayer.playEffect(result.decisionCorrect() ? SoundEffect.SCAN_OK : SoundEffect.SCAN_ERROR);
        if (controller.getCurrentScreen() == ScreenType.RESULT) {
            showResultFromController();
        } else {
            showFeedbackFromController();
        }
    }

    private void handleNextTicket() {
        var nextCase = controller.goToNextTicket();
        if (nextCase.isPresent()) {
            syncStateFromController();
        } else if (controller.getCurrentScreen() == ScreenType.RESULT) {
            showResultFromController();
        }
    }

    private void playAgain() {
        if (lastStage != null) {
            startGame(lastStage);
        }
    }

    private void openLeaderboardFromMenu() {
        showLeaderboard(GameStage.OBERLIGA, MAIN_MENU);
    }

    private void openLeaderboardFromResult() {
        GameStage stage = controller.getLastRoundResult()
                .map(RoundResult::stage)
                .orElse(GameStage.OBERLIGA);
        showLeaderboard(stage, RESULT);
    }

    private void openLeaderboardEntry() {
        controller.getLastRoundResult().ifPresent(result -> {
            leaderboardNameEntryView.prepare(result.stage(), result.totalScore());
            navigate(ScreenType.LEADERBOARD_NAME_ENTRY);
        });
    }

    private void submitLeaderboardEntry(String playerName) {
        controller.getLastRoundResult().ifPresent(result -> {
            leaderboardService.addEntry(result.stage(), playerName, result.totalScore());
            int timedOut = controller.getCurrentRound().map(GameRound::getTimedOutCases).orElse(0);
            resultView.update(result, timedOut, false);
            showLeaderboard(result.stage(), RESULT);
        });
    }

    private void cancelLeaderboardEntry() {
        navigate(ScreenType.RESULT);
    }

    private void showLeaderboard(GameStage stage, String returnCard) {
        returnCardFromLeaderboard = returnCard;
        showLeaderboardStage(stage);
        navigate(ScreenType.LEADERBOARD);
    }

    private void showLeaderboardStage(GameStage stage) {
        leaderboardView.showStage(stage, leaderboardService.getEntries(stage));
    }

    private void closeLeaderboard() {
        navigate(RESULT.equals(returnCardFromLeaderboard) ? ScreenType.RESULT : ScreenType.MAIN_MENU);
    }

    private void syncStateFromController() {
        switch (controller.getCurrentScreen()) {
            case GAME -> {
                syncGameViewFromController();
                cards.show(this, GAME);
            }
            case FEEDBACK -> showFeedbackFromController();
            case TERMINAL_DISRUPTION -> {
                if (!terminalDisruptionView.isVisible()) {
                    soundPlayer.playEffect(SoundEffect.GLITCH_ALERT);
                }
                controller.getCurrentRound().ifPresent(round ->
                        controller.getTerminalRecovery().ifPresent(recovery ->
                                terminalDisruptionView.update(round, recovery)));
                cards.show(this, TERMINAL_DISRUPTION);
            }
            case RESULT -> showResultFromController();
            default -> {
            }
        }
    }

    private void syncGameViewFromController() {
        if (gameView == null) {
            return;
        }
        GameRound round = controller.getCurrentRound().orElse(null);
        ControlCase controlCase = controller.getCurrentControlCase().orElse(null);
        if (round != null && controlCase != null) {
            gameView.updateFromState(round, controlCase);
        }
    }

    private void showFeedbackFromController() {
        GameRound round = controller.getCurrentRound().orElse(null);
        DecisionResult result = controller.getLastDecisionResult().orElse(null);
        if (round != null && result != null) {
            feedbackView.update(round, result);
            cards.show(this, FEEDBACK);
        }
    }

    private void showResultFromController() {
        soundPlayer.stopStadiumAmbience();
        RoundResult result = controller.getLastRoundResult().orElse(null);
        if (result == null) {
            return;
        }
        int timedOut = controller.getCurrentRound().map(GameRound::getTimedOutCases).orElse(0);
        boolean qualified = leaderboardService.isQualified(result.stage(), result.totalScore());
        resultView.update(result, timedOut, qualified);
        cards.show(this, RESULT);
    }

    private String screenName(ScreenType screen) {
        return switch (screen) {
            case MAIN_MENU -> MAIN_MENU;
            case STAGE_SELECTION -> STAGE_SELECTION;
            case SETTINGS -> SETTINGS;
            case RULES -> RULES;
            case PAUSE -> PAUSE;
            case GAME -> GAME;
            case FEEDBACK -> FEEDBACK;
            case TERMINAL_DISRUPTION -> TERMINAL_DISRUPTION;
            case RESULT -> RESULT;
            case LEADERBOARD -> LEADERBOARD;
            case LEADERBOARD_NAME_ENTRY -> LEADERBOARD_NAME_ENTRY;
            default -> MAIN_MENU;
        };
    }

    private static void invokeOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
