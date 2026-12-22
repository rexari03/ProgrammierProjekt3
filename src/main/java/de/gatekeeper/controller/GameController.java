package de.gatekeeper.controller;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.DecisionResult;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.GameState;
import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.domain.TerminalRecovery;
import de.gatekeeper.domain.TicketValidationService;
import de.gatekeeper.service.ControlCaseCatalog;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.service.TickScheduler;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

public final class GameController {
    private final GameSessionService sessionService;
    private final ControlCaseCatalog controlCaseCatalog;
    private final TicketValidationService validationService;
    private final TickScheduler tickScheduler;
    private final LongSupplier nanoTime;

    private GameSession currentSession;
    private GameRound currentRound;
    private GameState previousStateBeforePause;
    private DecisionResult lastDecisionResult;
    private RoundResult lastRoundResult;
    private AutoCloseable activeTimerHandle;
    private TerminalRecovery terminalRecovery;
    private Runnable onStateChanged = () -> { };
    private boolean soundEnabled = true;
    private ScreenType currentScreen = ScreenType.MAIN_MENU;
    private ScreenType previousScreen = ScreenType.MAIN_MENU;
    private ScreenType screenBeforePause;

    public GameController(GameSessionService sessionService) {
        this(sessionService, new ControlCaseCatalog(), new TicketValidationService(), TickScheduler.MANUAL);
    }

    public GameController(GameSessionService sessionService,
                          ControlCaseCatalog controlCaseCatalog,
                          TicketValidationService validationService,
                          TickScheduler tickScheduler) {
        this(sessionService, controlCaseCatalog, validationService, tickScheduler, System::nanoTime);
    }

    public GameController(GameSessionService sessionService,
                          ControlCaseCatalog controlCaseCatalog,
                          TicketValidationService validationService,
                          TickScheduler tickScheduler,
                          LongSupplier nanoTime) {
        this.sessionService = Objects.requireNonNull(sessionService, "sessionService");
        this.controlCaseCatalog = Objects.requireNonNull(controlCaseCatalog, "controlCaseCatalog");
        this.validationService = Objects.requireNonNull(validationService, "validationService");
        this.tickScheduler = Objects.requireNonNull(tickScheduler, "tickScheduler");
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime");
    }

    public GameSession startNewGame(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        stopTimer();
        currentSession = sessionService.startSession(stage);
        currentRound = new GameRound(stage, controlCaseCatalog.loadCases(stage));
        currentRound.nextControlCase();
        previousStateBeforePause = null;
        lastDecisionResult = null;
        lastRoundResult = null;
        terminalRecovery = null;
        screenBeforePause = null;
        activeTimerHandle = Objects.requireNonNull(
                tickScheduler.scheduleEverySecond(this::onTimerTick),
                "timerHandle");
        showScreen(ScreenType.GAME);
        triggerTerminalDisruptionIfApplicable();
        return currentSession;
    }

    public GameSession startNewRound(GameStage stage) {
        return startNewGame(stage);
    }

    public Optional<DecisionResult> makeDecision(AdmissionDecision decision) {
        Objects.requireNonNull(decision, "decision");
        if (currentRound == null || currentRound.getState() != GameState.RUNNING
                || currentRound.isCurrentCaseResolved()) {
            return Optional.empty();
        }
        ControlCase activeCase = currentRound.getCurrentControlCase();
        DecisionResult result = validationService.evaluateDecision(
                activeCase, currentRound.getStage(), decision);
        currentRound.applyResult(result);
        lastDecisionResult = result;
        if (currentRound.isOutOfLives()) {
            finishCurrentRound();
        } else {
            showScreen(ScreenType.FEEDBACK);
        }
        onStateChanged.run();
        return Optional.of(result);
    }

    public Optional<ControlCase> goToNextTicket() {
        if (currentRound == null) {
            return Optional.empty();
        }
        if (!currentRound.hasMoreControlCases()) {
            finishCurrentRound();
            onStateChanged.run();
            return Optional.empty();
        }
        ControlCase nextCase = currentRound.nextControlCase();
        showScreen(ScreenType.GAME);
        triggerTerminalDisruptionIfApplicable();
        onStateChanged.run();
        return Optional.of(nextCase);
    }

    public void onTimerTick() {
        if (currentScreen == ScreenType.TERMINAL_DISRUPTION && terminalRecovery != null
                && terminalRecovery.isStarted()) {
            handleRecoveryOutcome(terminalRecovery.tick());
            onStateChanged.run();
            return;
        }
        if (currentRound == null || currentScreen != ScreenType.GAME
                || currentRound.getState() != GameState.RUNNING
                || currentRound.isCurrentCaseResolved()) {
            return;
        }
        currentRound.getTicketTimer().tick();
        if (currentRound.hasTimerExpired() && currentRound.applyTimeout()) {
            if (currentRound.hasMoreControlCases()) {
                currentRound.nextControlCase();
                showScreen(ScreenType.GAME);
                triggerTerminalDisruptionIfApplicable();
            } else {
                finishCurrentRound();
            }
        }
        onStateChanged.run();
    }

    public Optional<GameSession> getCurrentSession() {
        return Optional.ofNullable(currentSession);
    }

    public Optional<GameRound> getCurrentRound() {
        return Optional.ofNullable(currentRound);
    }

    public Optional<ControlCase> getCurrentControlCase() {
        return Optional.ofNullable(currentRound).map(GameRound::getCurrentControlCase);
    }

    public Optional<DecisionResult> getLastDecisionResult() {
        return Optional.ofNullable(lastDecisionResult);
    }

    public Optional<RoundResult> getLastRoundResult() {
        return Optional.ofNullable(lastRoundResult);
    }

    public Optional<TerminalRecovery> getTerminalRecovery() {
        return Optional.ofNullable(terminalRecovery);
    }

    public void startTerminalRecovery() {
        if (currentScreen == ScreenType.TERMINAL_DISRUPTION && terminalRecovery != null
                && !terminalRecovery.isStarted()) {
            terminalRecovery.start();
            onStateChanged.run();
        }
    }

    public void enterRecoveryKey(char key) {
        if (currentScreen == ScreenType.TERMINAL_DISRUPTION && terminalRecovery != null
                && terminalRecovery.isStarted()) {
            handleRecoveryOutcome(terminalRecovery.input(key));
            onStateChanged.run();
        }
    }

    public void setOnStateChanged(Runnable onStateChanged) {
        this.onStateChanged = Objects.requireNonNull(onStateChanged, "onStateChanged");
    }

    public void returnToMenu() {
        stopTimer();
        currentSession = null;
        currentRound = null;
        previousStateBeforePause = null;
        lastDecisionResult = null;
        lastRoundResult = null;
        terminalRecovery = null;
        screenBeforePause = null;
        showScreen(ScreenType.MAIN_MENU);
    }

    public GameSession pause() {
        if (currentScreen != ScreenType.PAUSE) {
            screenBeforePause = currentScreen == ScreenType.FEEDBACK ? ScreenType.FEEDBACK : ScreenType.GAME;
        }
        if (currentSession != null) {
            previousStateBeforePause = currentSession.state();
            currentSession = currentSession.pause();
        }
        if (currentRound != null && currentRound.getState() == GameState.RUNNING) {
            currentRound.pause();
        }
        showScreen(ScreenType.PAUSE);
        return currentSession;
    }

    public GameSession resume() {
        if (currentSession != null) {
            currentSession = previousStateBeforePause == null
                    ? currentSession.resume()
                    : currentSession.resume(previousStateBeforePause);
            previousStateBeforePause = null;
        }
        if (currentRound != null && currentRound.getState() == GameState.PAUSED) {
            currentRound.resume();
        }
        ScreenType target = screenBeforePause != null ? screenBeforePause : ScreenType.GAME;
        screenBeforePause = null;
        showScreen(target);
        return currentSession;
    }

    public boolean toggleSound() {
        soundEnabled = !soundEnabled;
        return soundEnabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void showScreen(ScreenType screen) {
        Objects.requireNonNull(screen, "screen");
        if (screen != currentScreen
                && (screen == ScreenType.RULES
                || screen == ScreenType.SETTINGS
                || screen == ScreenType.PAUSE)) {
            previousScreen = currentScreen;
        }
        currentScreen = screen;
    }

    public void openSettings() {
        showScreen(ScreenType.SETTINGS);
    }

    public void openRules() {
        showScreen(ScreenType.RULES);
    }

    public void closeRules() {
        showScreen(previousScreen);
    }

    public void closeSettings() {
        showScreen(previousScreen);
    }

    public ScreenType getCurrentScreen() {
        return currentScreen;
    }

    public ScreenType getPreviousScreen() {
        return previousScreen;
    }

    public void quitGame() {
        returnToMenu();
    }

    private void finishCurrentRound() {
        stopTimer();
        terminalRecovery = null;
        screenBeforePause = null;
        if (currentRound != null && !currentRound.isFinished()) {
            lastRoundResult = currentRound.finish();
        }
        if (currentSession != null && currentSession.state() != GameState.FINISHED) {
            currentSession = currentSession.finish();
        }
        showScreen(ScreenType.RESULT);
    }

    private void triggerTerminalDisruptionIfApplicable() {
        if (currentRound.beginTerminalDisruptionIfApplicable()) {
            currentSession = currentSession.simulateTerminalDisruption();
            terminalRecovery = new TerminalRecovery(nanoTime);
            showScreen(ScreenType.TERMINAL_DISRUPTION);
        }
    }

    private void handleRecoveryOutcome(TerminalRecovery.Outcome outcome) {
        if (outcome == TerminalRecovery.Outcome.FAILED) {
            currentRound.applyTerminalRecoveryFailure();
            if (currentRound.isOutOfLives()) {
                finishCurrentRound();
            }
        } else if (outcome == TerminalRecovery.Outcome.COMPLETED) {
            currentRound.restoreTerminal();
            currentSession = currentSession.restoreTerminal();
            terminalRecovery = null;
            showScreen(ScreenType.GAME);
        }
    }

    private void stopTimer() {
        if (activeTimerHandle != null) {
            try {
                activeTimerHandle.close();
            } catch (Exception ignored) {
                // Shutdown cleanup should not break controller transitions.
            } finally {
                activeTimerHandle = null;
            }
        }
    }
}
