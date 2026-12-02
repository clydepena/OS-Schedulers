package simulator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

public class CpuTimeControl extends JPanel {

    private static final int TIME_LABEL_WIDTH = 72;
    private static final int STATUS_LABEL_WIDTH = 72;
    private static final int MAX_TICK_COUNT = 10;
    private static final float TIME_FONT_SIZE = 15f;

    private static final Color BOUND_COLOR = new Color(120, 120, 120);
    private static final Color RUNNING_COLOR = new Color(40, 140, 70);
    private static final Color PAUSED_COLOR = new Color(205, 125, 0);
    private static final Color FINISHED_COLOR = new Color(70, 70, 70);

    private final JLabel timeLabel = new JLabel();
    private final JLabel startLabel = new JLabel("0");
    private final JLabel endLabel = new JLabel("0");
    private final JLabel statusLabel = new JLabel("", SwingConstants.RIGHT);
    private final JSlider slider = new JSlider(0, 0, 0);
    private boolean updating = false;

    public CpuTimeControl(IntConsumer onTimeSelected) {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Timeline"));

        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.BOLD, TIME_FONT_SIZE));
        timeLabel.setPreferredSize(new Dimension(TIME_LABEL_WIDTH, timeLabel.getPreferredSize().height));
        statusLabel.setPreferredSize(new Dimension(STATUS_LABEL_WIDTH, statusLabel.getPreferredSize().height));
        startLabel.setForeground(BOUND_COLOR);
        endLabel.setForeground(BOUND_COLOR);
        slider.setOpaque(false);

        JPanel sliderRow = new JPanel(new BorderLayout(6, 0));
        sliderRow.setOpaque(false);
        sliderRow.add(startLabel, BorderLayout.WEST);
        sliderRow.add(slider, BorderLayout.CENTER);
        sliderRow.add(endLabel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        content.add(timeLabel, BorderLayout.WEST);
        content.add(sliderRow, BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.EAST);
        add(content, BorderLayout.CENTER);

        slider.addChangeListener(e -> {
            if (updating) return;
            updateTimeLabel();
            onTimeSelected.accept(slider.getValue());
        });
        clear();
    }

    public void clear() {
        showLive(0);
        setStatus("", FINISHED_COLOR);
    }

    public void showLive(int time) {
        setSlider(time, false);
        timeLabel.setText(String.valueOf(time));
        setStatus("Running", RUNNING_COLOR);
    }

    public void showPaused(int maxTime) {
        setSlider(maxTime, true);
        updateTimeLabel();
        setStatus("Paused", PAUSED_COLOR);
    }

    public void showFinished(int maxTime) {
        setSlider(maxTime, true);
        updateTimeLabel();
        setStatus("Finished", FINISHED_COLOR);
    }

    public void selectTime(int time) {
        slider.setValue(time);
    }

    public boolean isSelectable() {
        return slider.isEnabled();
    }

    private void setSlider(int maxTime, boolean enabled) {
        updating = true;
        slider.setMaximum(maxTime);
        slider.setValue(maxTime);
        slider.setEnabled(enabled);
        slider.setMajorTickSpacing(Math.max(1, maxTime / MAX_TICK_COUNT));
        slider.setPaintTicks(maxTime > 0);
        endLabel.setText(String.valueOf(maxTime));
        updating = false;
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }

    private void updateTimeLabel() {
        timeLabel.setText(slider.getValue() + " / " + slider.getMaximum());
    }
}
