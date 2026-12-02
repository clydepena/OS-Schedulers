package simulator.scenes;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.*;

import simulator.ui.AlgorithmPicker;

import static simulator.Config.DEFAULT_TICK_MILLIS;
import static simulator.Config.MAX_TICK_MILLIS;
import static simulator.Config.MIN_TICK_MILLIS;

public class SimulatorScene extends Scene {

    private static final int SECTION_GAP = 8;
    private static final String STATUS_DOT = "●";
    private static final Color RUNNING_COLOR = new Color(40, 140, 70);
    private static final Color PAUSED_COLOR = new Color(205, 125, 0);
    private static final Color STOPPED_COLOR = new Color(110, 110, 110);

    private final JLabel titleLabel = new JLabel("Simulator");
    private final AlgorithmPicker algorithmPicker = new AlgorithmPicker();

    private final JButton resetBtn = new JButton("Reset/Clear");
    private final JButton backBtn = new JButton("Back");

    private final JPanel inputSlot = createSlot("Input");
    private final JPanel visualizationSlot = createSlot("Visualization");
    private final JPanel tableSlot = createSlot("Results");
    private final JPanel metricsSlot = createSlot("Metrics");

    private final JButton restartBtn = new JButton("Restart");
    private final JButton playPauseBtn = new JButton("Play");
    private final JButton stepBtn = new JButton("Step");
    private final JButton showResultBtn = new JButton("Show Result");
    private final JLabel speedLabel = new JLabel("Speed");
    private final JSlider speedSlider = new JSlider(MIN_TICK_MILLIS, MAX_TICK_MILLIS, DEFAULT_TICK_MILLIS);
    private final JLabel slowLabel = new JLabel("Slow");
    private final JLabel fastLabel = new JLabel("Fast");
    private final JLabel speedValueLabel = new JLabel();
    private final JLabel statusDotLabel = new JLabel(STATUS_DOT);
    private final JLabel progressLabel = new JLabel("-");
    private IntConsumer speedCallback;

    private boolean playControlsEnabled = true;
    private boolean restartAllowed = true;

    public SimulatorScene() {
        super("Simulator");
        newInit();
    }

    @Override 
    protected void init() {}

    private void newInit() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        setRestartEnabled(false);
    }

    @Override 
    public JPanel createHeader() {
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f));

        speedSlider.setInverted(true);
        speedSlider.addChangeListener(e -> {
            updateSpeedValue();
            if (speedCallback != null) speedCallback.accept(speedSlider.getValue());
        });
        speedValueLabel.setText(formatSpeed(MAX_TICK_MILLIS));
        speedValueLabel.setPreferredSize(speedValueLabel.getPreferredSize());
        updateSpeedValue();

        slowLabel.setForeground(STOPPED_COLOR);
        fastLabel.setForeground(STOPPED_COLOR);
        progressLabel.setFont(progressLabel.getFont().deriveFont(Font.BOLD));
        setStatusColor(STOPPED_COLOR);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(resetBtn);
        controls.add(createDivider());
        controls.add(restartBtn);
        controls.add(playPauseBtn);
        controls.add(stepBtn);
        controls.add(showResultBtn);
        controls.add(createDivider());
        controls.add(speedLabel);
        controls.add(slowLabel);
        controls.add(speedSlider);
        controls.add(fastLabel);
        controls.add(speedValueLabel);
        controls.add(createDivider());
        controls.add(statusDotLabel);
        controls.add(progressLabel);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.add(controls, BorderLayout.WEST);
        toolbar.add(backBtn, BorderLayout.EAST);

        JPanel line = new JPanel(new BorderLayout());
        line.setBorder(BorderFactory.createEmptyBorder(SECTION_GAP, 0, 0, 0));
        line.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(0, SECTION_GAP));
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, SECTION_GAP, 0));
        titleRow.add(titleLabel);
        titleRow.add(algorithmPicker);

        header.add(titleRow, BorderLayout.NORTH);
        header.add(toolbar, BorderLayout.CENTER);
        header.add(line, BorderLayout.SOUTH);
        return header;
    }

    private static JSeparator createDivider() {
        JSeparator divider = new JSeparator(SwingConstants.VERTICAL);
        divider.setPreferredSize(new Dimension(2, 24));
        return divider;
    }

    private void updateSpeedValue() {
        speedValueLabel.setText(formatSpeed(speedSlider.getValue()));
    }

    private static String formatSpeed(int millis) {
        return millis + " ms/tick";
    }

    private void setStatusColor(Color color) {
        statusDotLabel.setForeground(color);
        progressLabel.setForeground(color);
    }

    @Override 
    public JComponent createContent() {
        JPanel results = new JPanel(new GridLayout(1, 2, 10, 0));
        results.add(tableSlot);
        results.add(metricsSlot);

        JSplitPane output = new JSplitPane(JSplitPane.VERTICAL_SPLIT, visualizationSlot, results);
        output.setResizeWeight(0.7);
        output.setBorder(null);

        JSplitPane content = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputSlot, output);
        content.setResizeWeight(0.25);
        content.setBorder(null);
        return content;
    }

    private static JPanel createSlot(String title) {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setBorder(BorderFactory.createTitledBorder(title));
        slot.setPreferredSize(new Dimension(0, 0));
        return slot;
    }

    @Override
    public void onAttach() {

    }

    @Override
    public void onDetach() {

    }

    @Override
    public void destroy() {

    }

    public void setTitleText(String title) {
        titleLabel.setText(title);
    }

    public void setAlgorithmOptions(List<String> cpuAlgorithms, List<String> diskAlgorithms) {
        algorithmPicker.setAlgorithms(cpuAlgorithms, diskAlgorithms);
    }

    public void setSelectedAlgorithm(String algorithmName) {
        algorithmPicker.setSelectedAlgorithm(algorithmName);
        algorithmPicker.setVisible(algorithmName != null);
    }

    public void setAlgorithmChangeCallback(Consumer<String> callback) {
        algorithmPicker.setSelectionCallback(callback);
    }

    public void setAlgorithmPickerEnabled(boolean enabled) {
        algorithmPicker.setEnabled(enabled);
    }

    public void setInputPanel(JComponent panel) {
        setSlotContent(inputSlot, panel);
    }

    public void setVisualizationPanel(JComponent panel) {
        setSlotContent(visualizationSlot, panel);
    }

    public void setTablePanel(JComponent panel) {
        setSlotContent(tableSlot, panel);
    }

    public void setMetricsPanel(JComponent panel) {
        setSlotContent(metricsSlot, panel);
    }

    private void setSlotContent(JPanel slot, JComponent panel) {
        slot.removeAll();
        if (panel != null) {
            slot.add(panel, BorderLayout.CENTER);
        }
        slot.revalidate();
        slot.repaint();
    }

    public void setResetBtnCallback(Runnable callback) {
        setOneListener(resetBtn, callback);
    }

    public void setBackBtnCallback(Runnable callback) {
        setOneListener(backBtn, callback);
    }

    public void setRestartBtnCallback(Runnable callback) {
        setOneListener(restartBtn, callback);
    }

    public void setPlayPauseBtnCallback(Runnable callback) {
        setOneListener(playPauseBtn, callback);
    }

    public void setStepBtnCallback(Runnable callback) {
        setOneListener(stepBtn, callback);
    }

    public void setShowResultBtnCallback(Runnable callback) {
        setOneListener(showResultBtn, callback);
    }

    public int getSpeedMillis() {
        return speedSlider.getValue();
    }

    public void setSpeedCallback(IntConsumer callback) {
        speedCallback = callback;
    }

    public void setRestartEnabled(boolean enabled) {
        restartAllowed = enabled;
        restartBtn.setEnabled(playControlsEnabled && restartAllowed);
    }

    public void setPlayControlsEnabled(boolean enabled) {
        playControlsEnabled = enabled;
        resetBtn.setEnabled(enabled);
        restartBtn.setEnabled(enabled && restartAllowed);
        playPauseBtn.setEnabled(enabled);
        stepBtn.setEnabled(enabled);
        showResultBtn.setEnabled(enabled);
        speedLabel.setEnabled(enabled);
        slowLabel.setEnabled(enabled);
        fastLabel.setEnabled(enabled);
        speedValueLabel.setEnabled(enabled);
        speedSlider.setEnabled(enabled);
        statusDotLabel.setEnabled(enabled);
        progressLabel.setEnabled(enabled);
    }

    public void setPlaying(boolean playing) {
        playPauseBtn.setText(playing ? "Pause" : "Play");
        setStatusColor(playing ? RUNNING_COLOR : STOPPED_COLOR);
    }

    public void setPaused() {
        playPauseBtn.setText("Resume");
        setStatusColor(PAUSED_COLOR);
    }

    public void setProgressText(String text) {
        progressLabel.setText(text);
        statusDotLabel.setVisible(text != null && !text.isEmpty());
    }

    private void setOneListener(JButton btn, Runnable callback) {
        ActionListener[] listeners = btn.getActionListeners();
        for (ActionListener listener : listeners) {
            btn.removeActionListener(listener);
        }
        btn.addActionListener(e -> {
            callback.run();
        });
    }
}
