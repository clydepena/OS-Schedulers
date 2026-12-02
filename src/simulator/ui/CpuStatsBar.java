package simulator.ui;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class CpuStatsBar extends JPanel {

    private static final int STAT_COUNT = 6;

    private final JLabel timeLabel = new JLabel();
    private final JLabel completedLabel = new JLabel();
    private final JLabel busyLabel = new JLabel();
    private final JLabel idleLabel = new JLabel();
    private final JLabel utilizationLabel = new JLabel();
    private final JLabel preemptionsLabel = new JLabel();

    public CpuStatsBar() {
        super(new GridLayout(1, STAT_COUNT, 8, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        add(timeLabel);
        add(completedLabel);
        add(busyLabel);
        add(idleLabel);
        add(utilizationLabel);
        add(preemptionsLabel);
        update(0, 0, 0, 0, 0, 0);
    }

    public void update(int time, int completed, int total, int busy, int idle, int preemptions) {
        timeLabel.setText("<html><font size='+1'>Time <b>" + time + "</b></font></html>");
        completedLabel.setText(stat("Completed", completed + " / " + total));
        busyLabel.setText(stat("Busy", String.valueOf(busy)));
        idleLabel.setText(stat("Idle", String.valueOf(idle)));
        utilizationLabel.setText(stat("CPU", formatUtilization(busy, time)));
        preemptionsLabel.setText(stat("Preempt", String.valueOf(preemptions)));
    }

    private static String stat(String name, String value) {
        return "<html>" + name + " <b>" + value + "</b></html>";
    }

    private static String formatUtilization(int busy, int time) {
        if (time == 0) return "-";
        return String.format("%.2f%%", busy * 100.0 / time);
    }
}
