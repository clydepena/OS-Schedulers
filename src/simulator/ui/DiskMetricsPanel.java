package simulator.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class DiskMetricsPanel extends JPanel {

    private static final String EMPTY_TEXT = "-";

    private final JTextArea seekSequenceArea = new JTextArea(EMPTY_TEXT);
    private final JLabel totalMovementLabel = new JLabel(EMPTY_TEXT);
    private final JLabel averageSeekLabel = new JLabel(EMPTY_TEXT);

    public DiskMetricsPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        seekSequenceArea.setEditable(false);
        seekSequenceArea.setLineWrap(true);
        seekSequenceArea.setWrapStyleWord(true);

        JPanel totals = new JPanel(new GridLayout(2, 2, 8, 4));
        totals.add(new JLabel("Total head movement:"));
        totals.add(totalMovementLabel);
        totals.add(new JLabel("Average seek distance:"));
        totals.add(averageSeekLabel);

        add(new JLabel("Seek sequence:"), BorderLayout.NORTH);
        add(new JScrollPane(seekSequenceArea), BorderLayout.CENTER);
        add(totals, BorderLayout.SOUTH);
    }

    public void setMetrics(String seekSequence, String totalMovement, String averageSeek) {
        seekSequenceArea.setText(seekSequence);
        totalMovementLabel.setText(totalMovement);
        averageSeekLabel.setText(averageSeek);
    }

    public void clear() {
        setMetrics(EMPTY_TEXT, EMPTY_TEXT, EMPTY_TEXT);
    }
}