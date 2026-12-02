package simulator.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Insets;
import java.awt.Window;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import simulator.Helpers;
import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSimulationEngine.CpuEvent;

public class CpuResultsPanel extends JPanel {

    private static final String EMPTY_TEXT = "-";
    private static final String[] INPUT_COLUMNS = {"Process", "Arrival T", "Burst T"};
    private static final String PRIORITY_COLUMN = "Priority";
    private static final String[] RESULT_COLUMNS = {"Completion T", "Turnaround T", "Waiting T", "Response T"};
    private static final int PID_COLUMN = 0;
    private static final int ARRIVAL_COLUMN = 1;
    private static final String SORT_BY_PID = "Process ID";
    private static final String SORT_BY_ARRIVAL = "Arrival Time";
    private static final String SORT_BY_PRIORITY = "Priority";
    private static final String SORT_BY_COMPLETION = "Completion Time";
    private static final int PRIORITY_SORT_INDEX = 2;
    private static final String[] ORDER_OPTIONS = {"Ascending", "Descending"};
    private static final int PID_BLOCK_INSET = 2;
    private static final int PID_FONT_SIZE = 12;
    private static final int ROW_HEIGHT = 22;
    private static final int DIALOG_WIDTH = 900;
    private static final int DIALOG_HEIGHT = 500;

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<JTable> tables = new ArrayList<>();
    private final JTable table = createTable();
    private final DefaultComboBoxModel<String> sortOptions = new DefaultComboBoxModel<>(new String[]{SORT_BY_PID, SORT_BY_ARRIVAL, SORT_BY_COMPLETION});
    private final JComboBox<String> sortBox = new JComboBox<>(sortOptions);
    private final JComboBox<String> orderBox = new JComboBox<>(ORDER_OPTIONS);
    private final PidRenderer pidRenderer = new PidRenderer();
    private final List<CpuBlock> pidBlocks = new ArrayList<>();
    private final Map<Integer, CpuProcess> processes = new HashMap<>();
    private final Map<Integer, Integer> rows = new HashMap<>();
    private final Map<Integer, Integer> firstCpuTimes = new HashMap<>();
    private int resultColumn = 0;

    private JDialog expandedDialog;
    private JTable expandedTable;

    public CpuResultsPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        sortBox.addActionListener(e -> applySort());
        orderBox.addActionListener(e -> applySort());

        JButton expandBtn = new JButton(new ExpandIcon());
        expandBtn.setToolTipText("Expand results");
        expandBtn.setMargin(new Insets(1, 1, 1, 1));
        expandBtn.setFocusable(false);
        expandBtn.addActionListener(e -> showExpandedDialog());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(expandBtn);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        topRow.add(createSortRow(sortBox, orderBox), BorderLayout.CENTER);
        topRow.add(buttonRow, BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        setColumns(false);
    }

    private JTable createTable() {
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);

        JTable newTable = new JTable(model);
        newTable.setDefaultRenderer(Object.class, centered);
        newTable.setRowHeight(ROW_HEIGHT);
        newTable.getTableHeader().setReorderingAllowed(false);
        ResultsSorter sorter = new ResultsSorter(model);
        sorter.setSortsOnUpdates(true);
        newTable.setRowSorter(sorter);
        tables.add(newTable);
        if (model.getColumnCount() > 0) {
            newTable.getColumnModel().getColumn(PID_COLUMN).setCellRenderer(pidRenderer);
            applySort();
        }
        return newTable;
    }

    private static JPanel createSortRow(JComboBox<String> sortBox, JComboBox<String> orderBox) {
        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        sortRow.add(new JLabel("Sort by:"));
        sortRow.add(sortBox);
        sortRow.add(new JLabel("Order:"));
        sortRow.add(orderBox);
        return sortRow;
    }

    private void showExpandedDialog() {
        if (expandedDialog == null) {
            createExpandedDialog();
        }
        if (expandedDialog.isVisible()) {
            expandedDialog.toFront();
            return;
        }
        expandedDialog.setLocationRelativeTo(getOwnerWindow());
        expandedDialog.setVisible(true);
    }

    private void createExpandedDialog() {
        expandedTable = createTable();
        expandedDialog = new JDialog(getOwnerWindow(), "Results", Dialog.ModalityType.MODELESS);
        expandedDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> expandedDialog.setVisible(false));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(closeBtn);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(createSortRow(new JComboBox<>(sortBox.getModel()), new JComboBox<>(orderBox.getModel())), BorderLayout.NORTH);
        content.add(new JScrollPane(expandedTable), BorderLayout.CENTER);
        content.add(buttonRow, BorderLayout.SOUTH);

        expandedDialog.setContentPane(content);
        expandedDialog.setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
    }

    private Window getOwnerWindow() {
        return SwingUtilities.getWindowAncestor(this);
    }

    @Override
    public void removeNotify() {
        if (expandedDialog != null) {
            expandedDialog.dispose();
            expandedTable.setRowSorter(null);
            tables.remove(expandedTable);
            expandedDialog = null;
            expandedTable = null;
        }
        super.removeNotify();
    }

    public void setProcesses(List<CpuProcess> inputProcesses, boolean showPriority) {
        clear();
        setColumns(showPriority);

        List<CpuProcess> sorted = new ArrayList<>(inputProcesses);
        sorted.sort(Comparator.comparingInt(CpuProcess::getProcessID));
        for (int i = 0; i < sorted.size(); i++) {
            CpuProcess process = sorted.get(i);
            List<Object> row = new ArrayList<>();
            row.add(process.getProcessID());
            row.add(process.getArrivalTime());
            row.add(process.getBurstTime());
            if (showPriority) row.add(process.hasPriority() ? (Object) process.getPriority() : EMPTY_TEXT);
            row.addAll(Collections.nCopies(RESULT_COLUMNS.length, EMPTY_TEXT));

            processes.put(process.getProcessID(), process);
            rows.put(process.getProcessID(), model.getRowCount());
            model.addRow(row.toArray());

            CpuBlock block = new CpuBlock(process.getProcessName(), Helpers.getColorSegment(i, sorted.size()));
            block.setFontSize(PID_FONT_SIZE);
            pidBlocks.add(block);
        }
    }

    public void update(CpuEvent event) {
        CpuProcess running = event.runningProcess;
        if (running != null) {
            firstCpuTimes.putIfAbsent(running.getProcessID(), running.getFirstCpuTime());
        }
        for (int processID : event.finishedPIDs) {
            Integer row = rows.remove(processID);
            if (row != null) fillRow(row, processes.get(processID), event.time);
        }
    }

    public void clear() {
        model.setRowCount(0);
        pidBlocks.clear();
        processes.clear();
        rows.clear();
        firstCpuTimes.clear();
    }

    private void fillRow(int row, CpuProcess process, int completionTime) {
        int turnaroundTime = completionTime - process.getArrivalTime();
        int waitingTime = turnaroundTime - process.getBurstTime();
        int responseTime = firstCpuTimes.get(process.getProcessID()) - process.getArrivalTime();

        model.setValueAt(completionTime, row, resultColumn);
        model.setValueAt(turnaroundTime, row, resultColumn + 1);
        model.setValueAt(waitingTime, row, resultColumn + 2);
        model.setValueAt(responseTime, row, resultColumn + 3);
    }

    private void setColumns(boolean showPriority) {
        List<String> columns = new ArrayList<>();
        for (String column : INPUT_COLUMNS) columns.add(column);
        if (showPriority) columns.add(PRIORITY_COLUMN);
        resultColumn = columns.size();
        for (String column : RESULT_COLUMNS) columns.add(column);
        model.setColumnIdentifiers(columns.toArray());
        for (JTable view : tables) {
            view.getColumnModel().getColumn(PID_COLUMN).setCellRenderer(pidRenderer);
        }
        setPrioritySortOption(showPriority);
        applySort();
    }

    private void setPrioritySortOption(boolean available) {
        boolean listed = sortOptions.getIndexOf(SORT_BY_PRIORITY) >= 0;
        if (available && !listed) {
            sortOptions.insertElementAt(SORT_BY_PRIORITY, PRIORITY_SORT_INDEX);
        } else if (!available && listed) {
            if (SORT_BY_PRIORITY.equals(sortOptions.getSelectedItem())) sortOptions.setSelectedItem(SORT_BY_PID);
            sortOptions.removeElement(SORT_BY_PRIORITY);
        }
    }

    private void applySort() {
        int sortColumn = getSortColumn();
        boolean descending = orderBox.getSelectedIndex() == 1;
        List<RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new RowSorter.SortKey(sortColumn, descending ? SortOrder.DESCENDING : SortOrder.ASCENDING));
        if (sortColumn != PID_COLUMN) keys.add(new RowSorter.SortKey(PID_COLUMN, SortOrder.ASCENDING));

        for (JTable view : tables) {
            ResultsSorter sorter = (ResultsSorter) view.getRowSorter();
            for (int column = 0; column < model.getColumnCount(); column++) {
                sorter.setComparator(column, createComparator(column == sortColumn && descending));
            }
            sorter.setSortKeys(keys);
            sorter.sort();
        }
    }

    private int getSortColumn() {
        Object selected = sortOptions.getSelectedItem();
        if (SORT_BY_ARRIVAL.equals(selected)) return ARRIVAL_COLUMN;
        if (SORT_BY_PRIORITY.equals(selected)) return INPUT_COLUMNS.length;
        if (SORT_BY_COMPLETION.equals(selected)) return resultColumn;
        return PID_COLUMN;
    }

    private static Comparator<Object> createComparator(boolean descending) {
        return (first, second) -> {
            boolean firstKnown = first instanceof Integer;
            boolean secondKnown = second instanceof Integer;
            if (firstKnown != secondKnown) return (firstKnown != descending) ? -1 : 1;
            if (!firstKnown) return 0;
            return Integer.compare((Integer) first, (Integer) second);
        };
    }

    private static class ResultsSorter extends TableRowSorter<TableModel> {

        ResultsSorter(TableModel model) {
            super(model);
        }

        @Override
        public void toggleSortOrder(int column) {
        }
    }

    private class PidRenderer extends JComponent implements TableCellRenderer {

        private CpuBlock block;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(table.getBackground());
            int modelRow = table.convertRowIndexToModel(row);
            block = (modelRow < pidBlocks.size()) ? pidBlocks.get(modelRow) : null;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (block == null) return;
            block.paint(g, PID_BLOCK_INSET, PID_BLOCK_INSET, getWidth() - PID_BLOCK_INSET * 2, getHeight() - PID_BLOCK_INSET * 2);
        }
    }
}
