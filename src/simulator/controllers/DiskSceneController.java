package simulator.controllers;

import java.awt.BorderLayout;
import java.util.*;
import java.util.stream.*;
import javax.swing.*;
import javax.swing.table.*;
import simulator.*;
import simulator.diskscheduler.*;
import simulator.scenes.*;
import simulator.ui.*;

public class DiskSceneController extends EngineSceneController {

    private final DiskSimulationEngine diskEngine;

    private final DiskHeadGraph headGraph = new DiskHeadGraph();
    private final DiskInputPanel mainInputPanel = new DiskInputPanel();
    private final DiskMetricsPanel metricsPanel = new DiskMetricsPanel();
    private final DefaultTableModel seekStepsModel = new DefaultTableModel(new String[]{"Step", "From", "To", "Movement", "Route"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DiskSceneController(SimulatorApp app, SimulatorScene scene, DiskSimulationEngine engine) {
        super(app, scene, engine);
        this.diskEngine = engine;
        init();
    }

    @Override
    protected void onInit() {
        if (diskEngine.hasAlgorithm()) {
            setStateAlgorithm(diskEngine.getAlgorithm());
        } else {
            setStateNoAlgorithm();
        }
    }

    public void switchAlgorithm(DiskSchedulerAlgorithm algorithm) {
        if (algorithm != diskEngine.getAlgorithm()) {
            diskEngine.setAlgorithm(algorithm);
            clearRun();
        }
        setStateAlgorithm(algorithm);
    }

    private void setStateAlgorithm(DiskSchedulerAlgorithm algorithm) {
        scene.setTitleText("Disk Scheduling:");
        scene.setSelectedAlgorithm(algorithm.getAlgorithmName());
        mainInputPanel.setDirectionVisible(algorithm.requiresDirection());

        DiskState defaultInput = algorithm.getDefaultInput();
        if (defaultInput != null) {
            headGraph.setRowCount(defaultInput.requestQueue.size());
            mainInputPanel.setUseDefaultsBtnVisible(true);
            mainInputPanel.setUseDefaultsBtnCallback(() -> {
                mainInputPanel.setInput(algorithm.getDefaultInput());
            });
        } else {
            headGraph.setRowCount(10);
            mainInputPanel.setUseDefaultsBtnVisible(false);
        }

        setControlsReady(true);
        if (!diskEngine.hasAlgorithm()) {
            diskEngine.setAlgorithm(algorithm);
        }
    }

    private void setStateNoAlgorithm() {
        resetOutputs();
        resetInputs();
        scene.setTitleText("No selected algorithm");
        scene.setSelectedAlgorithm(null);
        setProgress("");
        setControlsReady(false);
        mainInputPanel.setUseDefaultsBtnVisible(false);
        if (diskEngine.hasAlgorithm()) {
            diskEngine.setAlgorithm(null);
        }
    }

    @Override
    protected void onLeaveScene() {
        diskEngine.setAlgorithm(null);
        diskEngine.setInput(null);
    }

    @Override
    protected boolean applyInput() {
        DiskState input = null;
        try {
            DiskStateValidator.DiskValidationResult result = DiskStateValidator.validate(
                mainInputPanel.getHeadText(),
                mainInputPanel.getRequestsText(),
                mainInputPanel.getDirection(),
                mainInputPanel.isDirectionVisible(),
                mainInputPanel.getDiskSizeText()
            );
            if (result.isValid) {
                input = result.input;
            } else {
                showInputErrors(result.errorMessages);
            }
        } catch (Exception e) {
            onError(e);
        }
        diskEngine.setInput(input);
        return input != null;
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
    protected void resetOutputs() {
        headGraph.clear();
        seekStepsModel.setRowCount(0);
        metricsPanel.clear();
    }

    @Override
    protected Runnable onEngineStart() {
        DiskState input = diskEngine.getProcessedInput();
        int diskSize = input.diskSize;
        int initialHead = input.lastHead;
        int requestCount = input.requestQueue.size();

        Logger.info("Initial cylinder -> " + initialHead);

        return () -> headGraph.reset(diskSize, initialHead, requestCount);
    }

    @Override
    protected Runnable onEngineUpdate(boolean instant, int durationMs) {
        int head = diskEngine.getProcessedInput().lastHead;
        List<int[]> movementSequence = diskEngine.getMovementSequence();
        int[] step = movementSequence.get(movementSequence.size() - 1);

        int[] route = diskEngine.getLastRoute();
        boolean[] jumpFlags = diskEngine.getLastJumps();
        String routeText = describeRoute(route, jumpFlags);

        Logger.info("Step " + step[0] + " -> " + head);

        return () -> {
            if (instant) {
                headGraph.addPosition(route, jumpFlags);
            } else {
                headGraph.addPosition(route, jumpFlags, durationMs);
            }
            seekStepsModel.addRow(new Object[]{step[0], step[1], step[2], step[3], routeText});
        };
    }

    private String describeRoute(int[] route, boolean[] jumpFlags) {
        StringBuilder text = new StringBuilder(String.valueOf(route[0]));
        for (int i = 0; i < jumpFlags.length; i++) {
            text.append(jumpFlags[i] ? " jump to " : " -> ").append(route[i + 1]);
        }
        return text.toString();
    }

    @Override
    protected boolean isFinished() {
        DiskState input = diskEngine.getProcessedInput();
        return input != null && input.requestQueue.isEmpty();
    }

    @Override
    protected Runnable onEngineFinished() {
        String sequence = diskEngine.getHeadSequence().stream().map(String::valueOf).collect(Collectors.joining(" -> "));
        int totalMovement = 0;
        for (int[] step : diskEngine.getMovementSequence()) {
            totalMovement += step[3];
        }
        int requests = diskEngine.getRequestCount();
        String total = String.valueOf(totalMovement);
        String average = requests > 0 ? String.valueOf((double) totalMovement / requests) : "0";

        return () -> metricsPanel.setMetrics(sequence, total, average);
    }

    @Override
    protected void onAnimationPause() {
        headGraph.pauseAnimation();
    }

    @Override
    protected void onAnimationResume() {
        headGraph.resumeAnimation();
    }

    @Override
    protected JComponent createInputComponent() {
        return mainInputPanel;
    }

    @Override
    protected JComponent createVisualization() {
        return headGraph;
    }

    @Override
    protected JComponent createMetricsPanel() {
        return metricsPanel;
    }

    @Override
    protected JComponent createResultsPanel() {
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);

        JTable table = new JTable(seekStepsModel);
        table.setDefaultRenderer(Object.class, centered);
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
}