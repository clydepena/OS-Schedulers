package simulator.controllers;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

import simulator.Logger;
import simulator.SimulatorApp;
import simulator.cpuscheduler.CpuInputValidator;
import simulator.cpuscheduler.CpuMetrics;
import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.CpuSimulationEngine;
import simulator.cpuscheduler.CpuSimulationEngine.CpuEvent;
import simulator.cpuscheduler.CpuSimulationEngine.CpuState;
import simulator.scenes.SimulatorScene;
import simulator.ui.CpuInputPanel;
import simulator.ui.CpuMetricsPanel;
import simulator.ui.CpuResultsPanel;
import simulator.ui.CpuStatePanel;

public class CpuSceneController extends EngineSceneController {

    private final CpuSimulationEngine cpuEngine;
    private final CpuStatePanel cpuState = new CpuStatePanel();
    private final CpuResultsPanel cpuResults = new CpuResultsPanel();
    private final CpuMetricsPanel cpuMetrics = new CpuMetricsPanel();
    private final CpuInputPanel mainInputPanel = new CpuInputPanel();
    private boolean timelinePaused = false;

    public CpuSceneController(SimulatorApp app, SimulatorScene scene, CpuSimulationEngine engine) {
        super(app, scene, engine);
        this.cpuEngine = engine;
        init();
    }

    @Override
    protected void onInit() {
        if (cpuEngine.hasAlgorithm()) {
            setStateAlgorithm(cpuEngine.getAlgorithm());
        } else {
            setStateNoAlgorithm();
        }
    }

    public void switchAlgorithm(CpuSchedulerAlgorithm algorithm) {
        if (algorithm != cpuEngine.getAlgorithm()) {
            cpuEngine.setAlgorithm(algorithm);
            clearRun();
        }
        setStateAlgorithm(algorithm);
    }

    private void setStateAlgorithm(CpuSchedulerAlgorithm algorithm) {
        scene.setTitleText("CPU Scheduling:");
        scene.setSelectedAlgorithm(algorithm.getAlgorithmName());
        mainInputPanel.setPriorityVisible(algorithm.requiresPriority());
        mainInputPanel.setTimeQuantumVisible(algorithm.requiresTimeQuantum());
        cpuState.setReadyQueueTitle(algorithm.requiresTimeQuantum() ? "Ready Queue (in order joined)" : "Ready Queue (by arrival time)");

        List<CpuProcess> sampleInput = algorithm.getDefaultInput();
        mainInputPanel.setLoadSampleBtnVisible(sampleInput != null && !sampleInput.isEmpty());
        mainInputPanel.setLoadSampleBtnCallback(() -> {
            mainInputPanel.setInput(algorithm.getDefaultInput());
            if (algorithm.requiresTimeQuantum()) {
                mainInputPanel.setTimeQuantum(algorithm.getDefaultTimeQuantum());
            }
        });

        setControlsReady(true);
    }

    private void setStateNoAlgorithm() {
        resetOutputs();
        resetInputs();
        scene.setTitleText("No selected algorithm");
        scene.setSelectedAlgorithm(null);
        setProgress("");
        setControlsReady(false);
        mainInputPanel.setLoadSampleBtnVisible(false);
    }

    @Override
    protected JComponent createInputComponent() {
        return mainInputPanel;
    }

    @Override
    protected JComponent createVisualization() {
        return cpuState;
    }

    @Override
    protected JComponent createResultsPanel() {
        return cpuResults;
    }

    @Override
    protected JComponent createMetricsPanel() {
        return cpuMetrics;
    }

    @Override
    protected boolean applyInput() {
        List<CpuProcess> input = null;
        int timeQuantum = 0;
        try {
            CpuSchedulerAlgorithm algorithm = cpuEngine.getAlgorithm();
            CpuInputValidator.CpuValidationResult result = CpuInputValidator.validate(
                mainInputPanel.getRows(),
                algorithm.requiresPriority(),
                algorithm.requiresTimeQuantum(),
                mainInputPanel.getTimeQuantumText()
            );
            if (result.isValid) {
                input = result.input;
                timeQuantum = result.timeQuantum;
            } else {
                showInputErrors(result.errorMessages);
            }
        } catch (Exception e) {
            onError(e);
        }
        cpuEngine.setInitialInput(input, timeQuantum);
        return input != null;
    }

    @Override
    protected void resetOutputs() {
        timelinePaused = false;
        cpuState.clear();
        cpuResults.clear();
        cpuMetrics.clear();
    }

    @Override
    protected void resetInputs() {
        mainInputPanel.clear();
    }

    @Override
    protected void setInputEnabled(boolean enabled) {
        mainInputPanel.setInputEnabled(enabled);
    }

    @Override
    protected void onLeaveScene() {
        cpuEngine.setAlgorithm(null);
        cpuEngine.setInitialInput(null);
    }

    @Override
    protected Runnable onEngineStart() {
        List<Integer> processIDs = new ArrayList<>(cpuEngine.processPool.keySet());
        List<CpuProcess> processes = new ArrayList<>();
        for (CpuProcess process : cpuEngine.processPool.values()) {
            processes.add(process.clone());
        }
        boolean showPriority = cpuEngine.getAlgorithm().requiresPriority();

        return () -> {
            cpuState.startRun(processIDs);
            cpuResults.setProcesses(processes, showPriority);
        };
    }

    @Override
    protected Runnable onEngineUpdate(boolean instant, int durationMs) {
        CpuEvent event = getLatestEvent();
        Logger.info(event.toString());

        return () -> {
            if (instant) returnToLive();
            cpuState.showEvent(event, instant ? 0 : durationMs);
            cpuResults.update(event);
        };
    }

    @Override
    protected boolean isFinished() {
        return !cpuEngine.timeSequence.isEmpty() && getLatestEvent().state == CpuState.DONE;
    }

    @Override
    protected Runnable onEngineFinished() {
        CpuEvent event = getLatestEvent();
        CpuMetrics metrics = CpuMetrics.from(cpuEngine.finishedPool, cpuEngine.timeSequence);

        return () -> {
            returnToLive();
            cpuState.showEvent(event);
            cpuResults.update(event);
            cpuMetrics.setMetrics(metrics);
        };
    }

    @Override
    protected void onAnimationPause() {
        timelinePaused = true;
        cpuState.pauseAnimation();
    }

    @Override
    protected void onStepPause() {
        timelinePaused = true;
        cpuState.showPaused();
    }

    @Override
    protected void onAnimationResume() {
        timelinePaused = false;
        cpuState.resumeAnimation();
    }

    private void returnToLive() {
        if (timelinePaused) onAnimationResume();
    }

    private CpuEvent getLatestEvent() {
        return cpuEngine.timeSequence.get(cpuEngine.timeSequence.size() - 1);
    }
}
