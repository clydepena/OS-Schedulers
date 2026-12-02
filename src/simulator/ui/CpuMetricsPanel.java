package simulator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.*;

import simulator.cpuscheduler.CpuMetrics;

public class CpuMetricsPanel extends JPanel {

    private static final String EMPTY_TEXT = "-";
    private static final int CONTENT_PADDING = 6;

    private final JLabel averageTurnaroundLabel = new JLabel(EMPTY_TEXT);
    private final JLabel averageWaitingLabel = new JLabel(EMPTY_TEXT);
    private final JLabel averageResponseLabel = new JLabel(EMPTY_TEXT);
    private final JLabel totalTimeLabel = new JLabel(EMPTY_TEXT);
    private final JLabel utilizationLabel = new JLabel(EMPTY_TEXT);
    private final JLabel throughputLabel = new JLabel(EMPTY_TEXT);
    private final JLabel preemptionsLabel = new JLabel(EMPTY_TEXT);

    public CpuMetricsPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel totals = new JPanel(new GridLayout(7, 2, 8, 4));
        totals.setOpaque(false);
        addRow(totals, "Average turnaround time:", averageTurnaroundLabel);
        addRow(totals, "Average waiting time:", averageWaitingLabel);
        addRow(totals, "Average response time:", averageResponseLabel);
        addRow(totals, "Total time:", totalTimeLabel);
        addRow(totals, "CPU utilization:", utilizationLabel);
        addRow(totals, "Throughput:", throughputLabel);
        addRow(totals, "Preemptions:", preemptionsLabel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING));
        content.add(totals, BorderLayout.NORTH);
        add(new JScrollPane(content), BorderLayout.CENTER);
    }

    private static void addRow(JPanel panel, String name, JLabel value) {
        panel.add(new JLabel(name));
        panel.add(value);
    }

    public void setMetrics(CpuMetrics metrics) {
        averageTurnaroundLabel.setText(format(metrics.averageTurnaroundTime));
        averageWaitingLabel.setText(format(metrics.averageWaitingTime));
        averageResponseLabel.setText(format(metrics.averageResponseTime));
        totalTimeLabel.setText(String.valueOf(metrics.totalTime));
        utilizationLabel.setText(format(metrics.cpuUtilization) + "%");
        throughputLabel.setText(format(metrics.throughput) + " processes/unit");
        preemptionsLabel.setText(String.valueOf(metrics.preemptions));
    }

    public void clear() {
        for (JLabel label : new JLabel[]{averageTurnaroundLabel, averageWaitingLabel, averageResponseLabel,
                totalTimeLabel, utilizationLabel, throughputLabel, preemptionsLabel}) {
            label.setText(EMPTY_TEXT);
        }
    }

    private static String format(double value) {
        return String.format("%.2f", value);
    }
}
