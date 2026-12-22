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
    private final SettingsView settingsView;

    private GameView gameView;
    private GameStage lastStage;
    private GameStage pendingBriefingStage = GameStage.OBERLIGA;
    private String returnCardFromLeaderboard = MAIN_MENU;

    public GatekeeperPanel(Runnable onExit) {
        this(new LeaderboardService(), new SwingTickScheduler(), onExit);
    }

    public GatekeeperPanel(LeaderboardService leaderboardService, TickScheduler tickScheduler, Runnable onExit) {
        this.leaderboardService = Objects.requireNonNull(leaderboardService, "leaderboardService");
        Objects.requireNonNull(tickScheduler, "tickScheduler");
        this.onExit = Objects.requireNonNull(onExit, "onExit");

        this.controller = new GameController(new GameSessionService(), new ControlCaseCatalog(),
                new TicketValidationService(), tickScheduler);
        this.controller.setOnStateChanged(() -> invokeOnEdt(this::syncStateFromController));

        this.soundPlayer = new SoundPlayer(assetLoader, controller::isSoundEnabled);
        this.settingsView = new SettingsView(assetLoader, controller::isSoundEnabled, this::toggleSound, () -> {
            controller.closeSettings();
            cards.show(this, controller.getCurrentScreen().cardName());
        });
        this.terminalDisruptionView = new TerminalDisruptionView(assetLoader,
                controller::startTerminalRecovery, controller::enterRecoveryKey, this::showMainMenu);
        this.pauseView = new PauseView(assetLoader, this::resumeGame, this::showMainMenu, this::showRules);
        this.briefingView = new BriefingView(assetLoader,
                () -> startGame(pendingBriefingStage), () -> navigate(ScreenType.STAGE_SELECTION));
        this.feedbackView = new FeedbackView(assetLoader, controller::goToNextTicket, this::showRules,
                this::pauseGame, this::toggleSound, controller::isSoundEnabled, this::showMainMenu);
        this.resultView = new ResultView(assetLoader,
                () -> { if (lastStage != null) startGame(lastStage); },
                this::openLeaderboardEntry, this::openLeaderboardFromResult, this::showMainMenu);
        this.leaderboardView = new LeaderboardView(assetLoader, this::showLeaderboardStage,
                () -> navigate(RESULT.equals(returnCardFromLeaderboard) ? ScreenType.RESULT : ScreenType.MAIN_MENU));
        this.leaderboardNameEntryView = new LeaderboardNameEntryView(assetLoader,
                this::submitLeaderboardEntry, () -> navigate(ScreenType.RESULT));

        setLayout(cards);
        add(new MainMenuView(assetLoader, () -> navigate(ScreenType.STAGE_SELECTION), this::showRules,
                this::showSettings, () -> showLeaderboard(GameStage.OBERLIGA, MAIN_MENU), this::exit), MAIN_MENU);
        add(new StageSelectionView(assetLoader, this::showBriefing, this::showMainMenu), STAGE_SELECTION);
        add(briefingView, BRIEFING);
        add(new RulesView(assetLoader, this::closeRules), RULES);
        add(settingsView, SETTINGS);
        add(pauseView, PAUSE);
        add(feedbackView, FEEDBACK);
        add(terminalDisruptionView, TERMINAL_DISRUPTION);
        add(resultView, RESULT);
        add(leaderboardView, LEADERBOARD);
        add(leaderboardNameEntryView, LEADERBOARD_NAME_ENTRY);
        cards.show(this, MAIN_MENU);
    }

    private void showBriefing(GameStage stage) {
        pendingBriefingStage = Objects.requireNonNull(stage, "stage");
        briefingView.prepare(stage);
        cards.show(this, BRIEFING);
    }

    private void navigate(ScreenType screen) {
        controller.showScreen(screen);
        cards.show(this, screen.cardName());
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
        settingsView.syncSound();
        controller.openSettings();
        cards.show(this, SETTINGS);
    }

    private void closeRules() {
        controller.closeRules();
        ScreenType current = controller.getCurrentScreen();
        if (current == ScreenType.FEEDBACK || current == ScreenType.GAME) {
            syncStateFromController();
            return;
        }
        cards.show(this, current.cardName());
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
        syncStateFromController();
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
        var session = controller.startNewGame(stage);
        pauseView.setStage(stage);
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(assetLoader, session, this::handleDecision, this::showMainMenu,
                this::showRules, this::pauseGame, this::toggleSound, controller::isSoundEnabled);
        add(gameView, GAME);
        soundPlayer.startStadiumAmbience();
        revalidate();
        syncStateFromController();
    }

    private void handleDecision(AdmissionDecision decision) {
        controller.makeDecision(decision).ifPresent(result ->
                soundPlayer.playEffect(result.decisionCorrect() ? SoundEffect.SCAN_OK : SoundEffect.SCAN_ERROR));
    }

    private void openLeaderboardFromResult() {
        GameStage stage = controller.getLastRoundResult().map(RoundResult::stage).orElse(GameStage.OBERLIGA);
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

    private void showLeaderboardStage(GameStage stage) {
        leaderboardView.showStage(stage, leaderboardService.getEntries(stage));
    }

    private void showLeaderboard(GameStage stage, String returnCard) {
        returnCardFromLeaderboard = returnCard;
        showLeaderboardStage(stage);
        navigate(ScreenType.LEADERBOARD);
    }

    private void syncStateFromController() {
        switch (controller.getCurrentScreen()) {
            case GAME -> {
                if (gameView != null) {
                    GameRound round = controller.getCurrentRound().orElse(null);
                    ControlCase controlCase = controller.getCurrentControlCase().orElse(null);
                    if (round != null && controlCase != null) {
                        gameView.updateFromState(round, controlCase);
                    }
                }
                cards.show(this, GAME);
            }
            case FEEDBACK -> {
                GameRound round = controller.getCurrentRound().orElse(null);
                DecisionResult result = controller.getLastDecisionResult().orElse(null);
                if (round != null && result != null) {
                    feedbackView.update(round, result);
                    cards.show(this, FEEDBACK);
                }
            }
            case TERMINAL_DISRUPTION -> {
                if (!terminalDisruptionView.isVisible()) {
                    soundPlayer.playEffect(SoundEffect.GLITCH_ALERT);
                }
                controller.getCurrentRound().ifPresent(round ->
                        controller.getTerminalRecovery().ifPresent(recovery ->
                                terminalDisruptionView.update(round, recovery)));
                cards.show(this, TERMINAL_DISRUPTION);
            }
            case RESULT -> {
                soundPlayer.stopStadiumAmbience();
                controller.getLastRoundResult().ifPresent(result -> {
                    int timedOut = controller.getCurrentRound().map(GameRound::getTimedOutCases).orElse(0);
                    boolean qualified = leaderboardService.isQualified(result.stage(), result.totalScore());
                    resultView.update(result, timedOut, qualified);
                    cards.show(this, RESULT);
                });
            }
            default -> { }
        }
    }

    private static void invokeOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
