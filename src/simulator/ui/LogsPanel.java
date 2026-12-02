package simulator.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;

public class LogsPanel extends JPanel {

    private static final int MAX_LINES = 1000;
    private static final int BOTTOM_TOLERANCE = 4;
    private static final int BUTTON_GAP = 4;

    private final StyledDocument document = new DefaultStyledDocument();
    private final LogView mainView = new LogView(document);
    private final JButton clearBtn = new JButton(new ClearIcon());

    private JDialog expandedDialog;
    private LogView expandedView;
    private JButton expandedClearBtn;

    public LogsPanel() {
        init();
    }

    private void init() {
        setLayout(new BorderLayout(0, 2));

        JButton expandBtn = new JButton(new ExpandIcon());
        expandBtn.setToolTipText("Expand logs");
        expandBtn.setMargin(new Insets(1, 1, 1, 1));
        expandBtn.setFocusable(false);
        expandBtn.addActionListener(e -> showExpandedDialog());

        clearBtn.setToolTipText("Clear logs");
        clearBtn.setMargin(new Insets(1, 1, 1, 1));
        clearBtn.setFocusable(false);
        clearBtn.addActionListener(e -> clear());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(clearBtn);
        buttonRow.add(Box.createHorizontalStrut(BUTTON_GAP));
        buttonRow.add(expandBtn);

        document.addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateClearButtons();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateClearButtons();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        updateClearButtons();

        add(buttonRow, BorderLayout.NORTH);
        add(mainView.scrollPane, BorderLayout.CENTER);
    }

    public void addEntry(String text) {
        addEntry(text, null);
    }

    public void addEntry(String text, Color color) {
        addEntry(text, color, false);
    }

    public void addEntry(String text, Color color, boolean bold) {
        SwingUtilities.invokeLater(() -> append(text, color, bold));
    }

    public void clear() {
        SwingUtilities.invokeLater(() -> {
            try {
                document.remove(0, document.getLength());
            } catch (BadLocationException e) {

            }
        });
    }

    private void updateClearButtons() {
        boolean hasLogs = document.getLength() > 0;
        clearBtn.setEnabled(hasLogs);
        if (expandedClearBtn != null) expandedClearBtn.setEnabled(hasLogs);
    }

    private void append(String text, Color color, boolean bold) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        if (color != null) {
            StyleConstants.setForeground(style, color);
        }
        StyleConstants.setBold(style, bold);

        try {
            document.insertString(document.getLength(), text + "\n", style);
            removeOldestLines();
        } catch (BadLocationException e) {

        }

        mainView.followIfNeeded();
        if (expandedView != null) {
            expandedView.followIfNeeded();
        }
    }

    private void removeOldestLines() throws BadLocationException {
        Element lines = document.getDefaultRootElement();
        int excess = lines.getElementCount() - 1 - MAX_LINES;
        if (excess > 0) {
            document.remove(0, lines.getElement(excess).getStartOffset());
        }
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
        expandedView.followNewEntries = true;
        expandedView.followIfNeeded();
    }

    private void createExpandedDialog() {
        expandedView = new LogView(document);
        expandedDialog = new JDialog(getOwnerWindow(), "Logs", Dialog.ModalityType.MODELESS);
        expandedDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> expandedDialog.setVisible(false));

        expandedClearBtn = new JButton("Clear");
        expandedClearBtn.addActionListener(e -> clear());
        updateClearButtons();

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(expandedClearBtn);
        buttonRow.add(Box.createHorizontalStrut(BUTTON_GAP * 2));
        buttonRow.add(closeBtn);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(expandedView.scrollPane, BorderLayout.CENTER);
        content.add(buttonRow, BorderLayout.SOUTH);

        expandedDialog.setContentPane(content);
        expandedDialog.setSize(800, 500);
    }

    private Window getOwnerWindow() {
        return SwingUtilities.getWindowAncestor(this);
    }

    @Override
    public void removeNotify() {
        if (expandedDialog != null) {
            expandedDialog.dispose();
            expandedView.detach();
            expandedDialog = null;
            expandedView = null;
            expandedClearBtn = null;
        }
        super.removeNotify();
    }

    private static class LogView {

        final JTextPane textPane;
        final JScrollPane scrollPane;
        boolean followNewEntries = true;
        private int lastScrollValue = 0;

        LogView(StyledDocument document) {
            textPane = new JTextPane(document);
            textPane.setEditable(false);
            ((DefaultCaret) textPane.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
            scrollPane = new JScrollPane(textPane);
            scrollPane.getVerticalScrollBar().addAdjustmentListener(e -> updateFollowing());
        }

        private void updateFollowing() {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            int value = bar.getValue();
            if (value + bar.getVisibleAmount() >= bar.getMaximum() - BOTTOM_TOLERANCE) {
                followNewEntries = true;
            } else if (value < lastScrollValue) {
                followNewEntries = false;
            }
            lastScrollValue = value;
        }

        void followIfNeeded() {
            if (!followNewEntries) return;
            SwingUtilities.invokeLater(() -> {
                if (!followNewEntries) return;
                scrollPane.validate();
                JScrollBar bar = scrollPane.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            });
        }

        void detach() {
            textPane.setDocument(new DefaultStyledDocument());
        }
    }

    private static class ClearIcon implements Icon {

        private static final int SIZE = 14;

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isEnabled() ? c.getForeground() : Color.GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.translate(x, y);

            g2.drawLine(2, 3, SIZE - 2, 3);
            g2.drawLine(5, 3, 5, 1);
            g2.drawLine(5, 1, SIZE - 5, 1);
            g2.drawLine(SIZE - 5, 1, SIZE - 5, 3);
            g2.drawLine(3, 3, 4, SIZE - 1);
            g2.drawLine(4, SIZE - 1, SIZE - 4, SIZE - 1);
            g2.drawLine(SIZE - 4, SIZE - 1, SIZE - 3, 3);
            g2.drawLine(SIZE / 2, 6, SIZE / 2, SIZE - 3);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}
