package simulator.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.text.JTextComponent;

import simulator.cpuscheduler.CpuInputValidator;
import simulator.cpuscheduler.CpuProcess;

public class CpuInputPanel extends JPanel {

    private static final String[] COLUMNS = {"PID", "Arrival Time", "Burst Time", "Priority"};
    private static final int PRIORITY_COLUMN = 3;
    private static final int DEFAULT_PROCESS_COUNT = 1;

    private final SpinnerNumberModel countModel = new SpinnerNumberModel(
        DEFAULT_PROCESS_COUNT, CpuInputValidator.MIN_PROCESSES, CpuInputValidator.MAX_PROCESSES, 1);
    private final JSpinner countSpinner = new JSpinner(countModel);
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);
    private final JTable table = new JTable(model) {
        @Override
        public boolean editCellAt(int row, int column, EventObject event) {
            boolean editing = super.editCellAt(row, column, event);
            if (editing && getEditorComponent() instanceof JTextComponent) {
                ((JTextComponent) getEditorComponent()).selectAll();
            }
            return editing;
        }
    };
    private final TableColumn priorityColumn;
    private final JLabel countLabel = new JLabel("Number of processes:");
    private final JLabel priorityNote = new JLabel("Lower priority number = higher priority");
    private final JLabel timeQuantumLabel = new JLabel("Time quantum:");
    private final JTextField timeQuantumField = new JTextField(4);
    private final JPanel timeQuantumRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JButton loadSampleBtn = new JButton("Load Sample Data");
    private boolean updatingCount = false;

    public CpuInputPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        table.setDefaultRenderer(Object.class, new InputCellRenderer());
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSurrendersFocusOnKeystroke(true);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        priorityColumn = table.getColumnModel().getColumn(PRIORITY_COLUMN);

        countSpinner.addChangeListener(e -> {
            if (!updatingCount) setRowCount(countModel.getNumber().intValue());
        });

        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        countRow.add(countLabel);
        countRow.add(countSpinner);

        timeQuantumRow.add(timeQuantumLabel);
        timeQuantumRow.add(timeQuantumField);
        timeQuantumField.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.add(countRow, BorderLayout.NORTH);
        top.add(timeQuantumRow, BorderLayout.SOUTH);
        setTimeQuantumVisible(false);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(loadSampleBtn);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(priorityNote, BorderLayout.NORTH);
        bottom.add(buttonRow, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        clear();
    }

    public void setPriorityVisible(boolean visible) {
        stopEditing();
        boolean shown = table.getColumnCount() > PRIORITY_COLUMN;
        if (visible && !shown) table.addColumn(priorityColumn);
        if (!visible && shown) table.removeColumn(priorityColumn);
        priorityNote.setVisible(visible);
    }

    public void setTimeQuantumVisible(boolean visible) {
        timeQuantumRow.setVisible(visible);
        revalidate();
        repaint();
    }

    public void setTimeQuantum(int quantum) {
        timeQuantumField.setText(String.valueOf(quantum));
    }

    public String getTimeQuantumText() {
        return timeQuantumField.getText();
    }

    public void setLoadSampleBtnCallback(Runnable callback) {
        for (ActionListener listener : loadSampleBtn.getActionListeners()) {
            loadSampleBtn.removeActionListener(listener);
        }
        loadSampleBtn.addActionListener(e -> callback.run());
    }

    public void setLoadSampleBtnVisible(boolean visible) {
        loadSampleBtn.setVisible(visible);
    }

    public void setInputEnabled(boolean enabled) {
        if (!enabled) stopEditing();
        if (!enabled) table.clearSelection();
        countSpinner.setEnabled(enabled);
        table.setEnabled(enabled);
        table.getTableHeader().setEnabled(enabled);
        table.getTableHeader().setForeground(UIManager.getColor(enabled ? "TableHeader.foreground" : "Label.disabledForeground"));
        countLabel.setEnabled(enabled);
        priorityNote.setEnabled(enabled);
        timeQuantumLabel.setEnabled(enabled);
        timeQuantumField.setEnabled(enabled);
        table.repaint();
        loadSampleBtn.setEnabled(enabled);
    }

    public void setInput(List<CpuProcess> processes) {
        stopEditing();
        model.setRowCount(0);
        for (CpuProcess process : processes) {
            model.addRow(new Object[]{
                String.valueOf(process.getProcessID()),
                String.valueOf(process.getArrivalTime()),
                String.valueOf(process.getBurstTime()),
                process.hasPriority() ? String.valueOf(process.getPriority()) : ""
            });
        }
        setCountSilently(Math.max(CpuInputValidator.MIN_PROCESSES, Math.min(CpuInputValidator.MAX_PROCESSES, processes.size())));
        if (processes.isEmpty()) setRowCount(CpuInputValidator.MIN_PROCESSES);
    }

    public List<String[]> getRows() {
        stopEditing();
        List<String[]> rows = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            String[] values = new String[COLUMNS.length];
            for (int column = 0; column < COLUMNS.length; column++) {
                Object value = model.getValueAt(row, column);
                values[column] = (value == null) ? "" : value.toString();
            }
            rows.add(values);
        }
        return rows;
    }

    public void clear() {
        stopEditing();
        model.setRowCount(0);
        timeQuantumField.setText("");
        setCountSilently(DEFAULT_PROCESS_COUNT);
        setRowCount(DEFAULT_PROCESS_COUNT);
    }

    private void setRowCount(int count) {
        stopEditing();
        while (model.getRowCount() > count) {
            model.removeRow(model.getRowCount() - 1);
        }
        while (model.getRowCount() < count) {
            model.addRow(new Object[]{String.valueOf(getNextPID()), "", "", ""});
        }
    }

    private int getNextPID() {
        int highest = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            Object value = model.getValueAt(row, 0);
            String text = (value == null) ? "" : value.toString().trim();
            if (text.matches("\\d{1,4}")) highest = Math.max(highest, Integer.parseInt(text));
        }
        return highest + 1;
    }

    private void setCountSilently(int count) {
        updatingCount = true;
        countModel.setValue(count);
        updatingCount = false;
    }

    private void stopEditing() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }

    private static class InputCellRenderer extends DefaultTableCellRenderer {

        InputCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            boolean enabled = table.isEnabled();
            setForeground(enabled ? null : UIManager.getColor("Label.disabledForeground"));
            setBackground(enabled ? null : UIManager.getColor("Panel.background"));
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}
