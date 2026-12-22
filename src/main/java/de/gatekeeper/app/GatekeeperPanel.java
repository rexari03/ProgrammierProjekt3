package de.gatekeeper.app;

import de.gatekeeper.logic.GameStage;
import de.gatekeeper.logic.GatekeeperGame;
import de.gatekeeper.logic.GatekeeperGame.RoundResult;
import de.gatekeeper.logic.Leaderboard;
import de.gatekeeper.ui.BriefingView;
import de.gatekeeper.ui.FeedbackView;
import de.gatekeeper.ui.GameView;
import de.gatekeeper.ui.LeaderboardView;
import de.gatekeeper.ui.MainMenuView;
import de.gatekeeper.ui.ResultView;
import de.gatekeeper.ui.RulesView;
import de.gatekeeper.ui.SoundPlayer;
import de.gatekeeper.ui.SoundPlayer.Sound;
import de.gatekeeper.ui.StageSelectionView;
import de.gatekeeper.ui.TerminalDisruptionView;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.util.Objects;

public final class GatekeeperPanel extends JPanel {
    private static final String MAIN_MENU = "main-menu";
    private static final String STAGE_SELECTION = "stage-selection";
    private static final String BRIEFING = "briefing";
    private static final String RULES = "rules";
    private static final String GAME = "game";
    private static final String FEEDBACK = "feedback";
    private static final String DISRUPTION = "disruption";
    private static final String RESULT = "result";
    private static final String LEADERBOARD = "leaderboard";

    private final CardLayout cards = new CardLayout();
    private final GatekeeperGame game = new GatekeeperGame();
    private final Leaderboard leaderboard;
    private final SoundPlayer soundPlayer = new SoundPlayer();
    private final Runnable onExit;
    private final boolean startSwingTimer;
    private final Timer timer;

    private final MainMenuView mainMenuView;
    private final BriefingView briefingView;
    private final FeedbackView feedbackView;
    private final TerminalDisruptionView disruptionView;
    private final ResultView resultView;
    private final LeaderboardView leaderboardView;

    private GameView gameView;
    private GameStage lastStage = GameStage.OBERLIGA;
    private String currentCard = MAIN_MENU;
    private String cardBeforeRules = MAIN_MENU;
    private String returnCardFromLeaderboard = MAIN_MENU;

    public GatekeeperPanel(Runnable onExit) {
        this(new Leaderboard(), true, onExit);
    }

    public GatekeeperPanel(Leaderboard leaderboard, boolean startSwingTimer, Runnable onExit) {
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
        this.startSwingTimer = startSwingTimer;
        this.onExit = Objects.requireNonNull(onExit, "onExit");
        this.timer = new Timer(1000, event -> tickOnce());
        this.game.setOnStateChanged(() -> {
            if (SwingUtilities.isEventDispatchThread()) {
                syncState();
            } else {
                SwingUtilities.invokeLater(this::syncState);
            }
        });

        this.mainMenuView = new MainMenuView(() -> showCard(STAGE_SELECTION), this::openRules,
                soundPlayer::isEnabled, this::toggleSound,
                () -> showLeaderboard(GameStage.OBERLIGA, MAIN_MENU), this::exit);
        this.briefingView = new BriefingView(() -> startGame(lastStage), () -> showCard(STAGE_SELECTION));
        this.feedbackView = new FeedbackView(game::nextTicket, this::openRules, this::pauseGame,
                this::toggleSound, soundPlayer::isEnabled, this::showMainMenu);
        this.disruptionView = new TerminalDisruptionView(game::startTerminalRecovery,
                game::enterRecoveryKey, this::showMainMenu);
        this.resultView = new ResultView(this::submitLeaderboardEntry, () -> startGame(lastStage),
                () -> {
                    RoundResult result = game.getLastResult();
                    showLeaderboard(result != null ? result.stage() : GameStage.OBERLIGA, RESULT);
                }, this::showMainMenu);
        this.leaderboardView = new LeaderboardView(this::showLeaderboardStage,
                () -> showCard(returnCardFromLeaderboard));

        setLayout(cards);
        add(mainMenuView, MAIN_MENU);
        add(new StageSelectionView(this::showBriefing, this::showMainMenu), STAGE_SELECTION);
        add(briefingView, BRIEFING);
        add(new RulesView(this::closeRules), RULES);
        add(feedbackView, FEEDBACK);
        add(disruptionView, DISRUPTION);
        add(resultView, RESULT);
        add(leaderboardView, LEADERBOARD);
        showCard(MAIN_MENU);
    }

    public void tickOnce() {
        if (GAME.equals(currentCard) || DISRUPTION.equals(currentCard)) {
            game.tick();
        }
    }

    private void showCard(String card) {
        currentCard = card;
        cards.show(this, card);
    }

    private void showBriefing(GameStage stage) {
        lastStage = Objects.requireNonNull(stage, "stage");
        briefingView.prepare(stage);
        showCard(BRIEFING);
    }

    private void startGame(GameStage stage) {
        lastStage = Objects.requireNonNull(stage, "stage");
        if (gameView != null) {
            remove(gameView);
        }
        gameView = new GameView(stage,
                decision -> game.makeDecision(decision).ifPresent(result ->
                        soundPlayer.playEffect(result.correct() ? Sound.SCAN_OK : Sound.SCAN_ERROR)),
                this::showMainMenu, this::openRules, this::pauseGame,
                () -> { soundPlayer.startAmbience(); game.resume(); },
                this::toggleSound, soundPlayer::isEnabled);
        add(gameView, GAME);
        revalidate();
        soundPlayer.startAmbience();
        if (startSwingTimer) {
            timer.start();
        }
        game.startRound(stage);
    }

    private void pauseGame() {
        soundPlayer.stopAmbience();
        game.pause();
    }

    private void openRules() {
        cardBeforeRules = currentCard;
        showCard(RULES);
    }

    private void closeRules() {
        if (GAME.equals(cardBeforeRules) || FEEDBACK.equals(cardBeforeRules)) {
            syncState();
        } else {
            showCard(cardBeforeRules);
        }
    }

    private void toggleSound() {
        soundPlayer.toggle();
        mainMenuView.syncSound();
    }

    private void showMainMenu() {
        timer.stop();
        soundPlayer.stopAmbience();
        game.abortToMenu();
        if (gameView != null) {
            remove(gameView);
            gameView = null;
        }
        mainMenuView.syncSound();
        showCard(MAIN_MENU);
        revalidate();
        repaint();
    }

    private void submitLeaderboardEntry(String playerName) {
        RoundResult result = game.getLastResult();
        if (result == null) {
            return;
        }
        leaderboard.addEntry(result.stage(), playerName, result.totalScore());
        resultView.update(result, false);
        showLeaderboard(result.stage(), RESULT);
    }

    private void showLeaderboardStage(GameStage stage) {
        leaderboardView.showStage(stage, leaderboard.getEntries(stage));
    }

    private void showLeaderboard(GameStage stage, String returnCard) {
        returnCardFromLeaderboard = returnCard;
        showLeaderboardStage(stage);
        showCard(LEADERBOARD);
    }

    private void syncState() {
        switch (game.getState()) {
            case RUNNING, PAUSED -> {
                if (gameView != null) {
                    gameView.updateFromState(game);
                    showCard(GAME);
                }
            }
            case FEEDBACK -> {
                feedbackView.update(game);
                showCard(FEEDBACK);
            }
            case TERMINAL_DISRUPTED -> {
                if (!DISRUPTION.equals(currentCard)) {
                    soundPlayer.playEffect(Sound.GLITCH_ALERT);
                }
                disruptionView.update(game);
                showCard(DISRUPTION);
            }
            case FINISHED -> {
                timer.stop();
                soundPlayer.stopAmbience();
                RoundResult result = game.getLastResult();
                if (result != null) {
                    resultView.update(result, leaderboard.isQualified(result.stage(), result.totalScore()));
                    showCard(RESULT);
                }
            }
            case IDLE -> { }
        }
    }

    private void exit() {
        timer.stop();
        soundPlayer.close();
        game.abortToMenu();
        onExit.run();
    }
}
