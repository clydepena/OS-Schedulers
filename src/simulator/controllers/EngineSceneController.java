package simulator.controllers;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.*;
import javax.swing.*;
import simulator.*;
import simulator.Logger.*;
import simulator.engine.*;
import simulator.scenes.*;
import simulator.ui.*;

public abstract class EngineSceneController implements SimulationEngineListener, LoggerListener {

    protected enum PlayState {
        RUNNING,
        PAUSED,
        STOPPED
    }

    protected final SimulatorApp app;
    protected final SimulatorScene scene;
    protected final SimulationEngine engine;

    private volatile boolean stepOnce = false;
    private volatile boolean stepPause = false;
    private volatile boolean intervalChanged = false;
    private volatile boolean showResults = false;
    private volatile boolean discardResults = false;
    private volatile int pendingIntervalMs;
    private volatile int intervalMs;

    private final LogsPanel logsPanel = new LogsPanel();
    private JComponent inputPanel;
    private JComponent visualizationPanel;
    private JComponent resultsPanel;
    private JComponent metricsPanel;
    private boolean restartAllowed = false;
    private String progressText = "";

    protected EngineSceneController(SimulatorApp app, SimulatorScene scene, SimulationEngine engine) {
        this.app = app;
        this.scene = scene;
        this.engine = engine;
    }

    protected final void init() {
        visualizationPanel = createVisualization();
        inputPanel = wrapWithLogs(createInputComponent());
        resultsPanel = createResultsPanel();
        metricsPanel = createMetricsPanel();
        attach();
    }

    public final void attach() {
        engine.setListener(this);
        intervalMs = scene.getSpeedMillis();
        engine.setUpdateInterval(intervalMs);
        scene.setVisualizationPanel(visualizationPanel);
        scene.setInputPanel(inputPanel);
        scene.setTablePanel(resultsPanel);
        scene.setMetricsPanel(metricsPanel);
        Logger.addListener(this);

        setSceneCallbacks();
        scene.setPlaying(false);
        scene.setAlgorithmPickerEnabled(true);
        onInit();
        scene.setRestartEnabled(restartAllowed);
        scene.setProgressText(progressText);
    }

    public final void detach() {
        Logger.removeListener(this);
    }

    public final void leave() {
        discardResults = true;
        engine.stop();
        onLeaveScene();
        if (!engine.isRunning()) {
            resetOutputs();
        }
        resetInputs();
        Logger.removeListener(this);
    }

    protected final void clearRun() {
        resetOutputs();
        setRestartAllowed(false);
        setProgress("");
    }

    private void setRestartAllowed(boolean allowed) {
        restartAllowed = allowed;
        scene.setRestartEnabled(allowed);
    }

    protected final void setProgress(String text) {
        progressText = text;
        scene.setProgressText(text);
    }

    private void setSceneCallbacks() {
        scene.setBackBtnCallback(() -> app.closeSimulator());
        scene.setPlayPauseBtnCallback(() -> {
            if (!setEngineInput()) return;
            pressPlayPauseBtn();
        });
        scene.setRestartBtnCallback(() -> {
            if (!setEngineInput()) return;
            stepOnce = false;
            stepPause = false;
            showResults = false;
            engine.restart();
        });
        scene.setResetBtnCallback(() -> {
            discardResults = true;
            engine.stop();
            if (!engine.isRunning()) {
                resetOutputs();
                setRestartAllowed(false);
            }
            resetInputs();
            Logger.info("Clearing simulation & inputs");
        });
        scene.setStepBtnCallback(() -> {
            if (!setEngineInput()) return;
            if (!stepOnce) {
                pressPlayPauseBtn();
                stepOnce = true;
            }
        });
        scene.setShowResultBtnCallback(() -> {
            if (!setEngineInput()) return;
            if (!showResults) {
                engine.runInstant();
                showResults = true;
            }
        });
        scene.setSpeedCallback(speedMS -> {
            pendingIntervalMs = speedMS;
            intervalChanged = true;
        });
    }

    @Override
    public final void onUpdate() {
        applyIntervalChange();
        boolean instant = showResults;
        int duration = intervalMs;

        Runnable ui = onEngineUpdate(instant, duration);

        if (stepOnce && isStepComplete()) {
            stepPause = true;
            engine.pause();
            stepOnce = false;
        }

        runOnEdt(ui);
    }

    @Override
    public final void onStart() {
        discardResults = false;
        applyIntervalChange();

        Logger.info("Simulating algorithm...");
        Runnable ui = onEngineStart();

        SwingUtilities.invokeLater(() -> {
            setInputEnabled(false);
            resetOutputs();
            if (ui != null) ui.run();
            scene.setPlaying(true);
            scene.setAlgorithmPickerEnabled(false);
            setRestartAllowed(true);
            setProgress("Simulating algorithm...");
        });
    }

    @Override
    public final void onStop() {
        boolean finished = isFinished();
        Runnable metrics = finished ? onEngineFinished() : null;

        showResults = false;
        stepOnce = false;
        stepPause = false;

        SwingUtilities.invokeLater(() -> {
            boolean showMetrics = finished && !discardResults;
            if (showMetrics) {
                if (metrics != null) metrics.run();
            } else {
                resetOutputs();
            }
            setInputEnabled(true);
            scene.setPlaying(false);
            scene.setAlgorithmPickerEnabled(true);
            setRestartAllowed(showMetrics);
            setProgress("Simulation stopped");
        });

        Logger.info("Simulation stopped");
    }

    @Override
    public final void onPause() {
        boolean freezeLine = !stepPause;
        stepPause = false;

        SwingUtilities.invokeLater(() -> {
            if (freezeLine) {
                onAnimationPause();
            } else {
                onStepPause();
            }
            scene.setPaused();
            setProgress("Simulation paused");
        });

        Logger.info("Simulation paused");
    }

    @Override
    public final void onResume() {
        SwingUtilities.invokeLater(() -> {
            onAnimationResume();
            scene.setPlaying(true);
            setProgress("Simulating algorithm...");
        });

        Logger.info("Simulation resumed");
    }

    @Override
    public final void onError(Throwable error) {
        Logger.error(error.getMessage());
        app.notifyErrorDialog(error);
    }

    @Override
    public final void onLog(LogEntry entry) {
        logsPanel.addEntry(entry.printString, Logger.colorFor(entry), entry.logLevel == Logger.LogLevel.FATAL);
    }

    protected void showInputErrors(List<String> messages) {
        StringBuilder builder = new StringBuilder();
        for (String message : messages) {
            builder.append(message).append("\n");
        }
        String fullMessage = builder.toString();
        Logger.error(fullMessage);
        app.notifyDialog("Invalid input(s)!", fullMessage, null);
    }

    protected void setControlsReady(boolean ready) {
        setInputEnabled(ready);
        scene.setPlayControlsEnabled(ready);
    }

    protected PlayState getPlayState() {
        if (engine.isRunning()) {
            if (engine.isPaused()) {
                return PlayState.PAUSED;
            }
            return PlayState.RUNNING;
        }
        return PlayState.STOPPED;
    }

    protected abstract void onInit();
    protected abstract JComponent createInputComponent();
    protected abstract JComponent createVisualization();
    protected abstract JComponent createResultsPanel();
    protected abstract JComponent createMetricsPanel();
    protected abstract boolean applyInput();
    protected abstract void resetOutputs();
    protected abstract void resetInputs();
    protected abstract void setInputEnabled(boolean enabled);
    protected abstract void onLeaveScene();
    protected abstract Runnable onEngineUpdate(boolean instant, int durationMs);
    protected abstract Runnable onEngineStart();
    protected abstract boolean isFinished();
    protected abstract Runnable onEngineFinished();

    protected boolean isStepComplete() {
        return true;
    }

    protected void onAnimationPause() {

    }

    protected void onAnimationResume() {

    }

    protected void onStepPause() {

    }

    private boolean setEngineInput() {
        return getPlayState() != PlayState.STOPPED || applyInput();
    }

    private void pressPlayPauseBtn() {
        switch (getPlayState()) {
            case RUNNING: engine.pause(); break;
            case PAUSED: engine.resume(); break;
            case STOPPED: engine.start(); break;
            default: break;
        }
    }

    private void applyIntervalChange() {
        if (!intervalChanged) return;
        intervalChanged = false;
        intervalMs = pendingIntervalMs;
        engine.setUpdateInterval(intervalMs);
    }

    private JComponent wrapWithLogs(JComponent inputComponent) {
        logsPanel.setBorder(BorderFactory.createTitledBorder("Logs"));
        logsPanel.setPreferredSize(new Dimension(0, 260));
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(inputComponent, BorderLayout.CENTER);
        panel.add(logsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private static void runOnEdt(Runnable ui) {
        if (ui != null) {
            SwingUtilities.invokeLater(ui);
        }
    }
}
