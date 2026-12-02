package simulator.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.StringJoiner;
import javax.swing.*;

import simulator.diskscheduler.DiskState;
import simulator.diskscheduler.HeadDirection;

public class DiskInputPanel extends JPanel {

    private static final int DEFAULT_DISK_SIZE = 200;

    private final JTextArea requestsArea = new JTextArea(5, 20);
    private final JTextField headField = new JTextField(8);
    private final JTextField diskSizeField = new JTextField(8);
    private final JLabel directionLabel = new JLabel("Initial direction:");
    private final JComboBox<HeadDirection> directionBox = new JComboBox<>(HeadDirection.values());
    private final JButton useDefaultsBtn = new JButton("Load Sample Data");

    public DiskInputPanel() {
        init();
        clear();
    }

    private void init() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        requestsArea.setLineWrap(true);
        requestsArea.setWrapStyleWord(true);
        requestsArea.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        requestsArea.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);

        add(new JLabel("Request queue (separate with commas or spaces):"), BorderLayout.NORTH);
        add(new JScrollPane(requestsArea, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(useDefaultsBtn);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(createFieldsPanel(), BorderLayout.CENTER);
        bottom.add(buttonRow, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createFieldsPanel() {
        JPanel fields = new JPanel(new GridBagLayout());
        addRow(fields, 0, new JLabel("Initial head:"), headField);
        addRow(fields, 1, new JLabel("Disk size (cylinders):"), diskSizeField);
        addRow(fields, 2, directionLabel, directionBox);
        return fields;
    }

    private void addRow(JPanel panel, int row, JComponent label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(2, 0, 2, 8);
        c.anchor = GridBagConstraints.WEST;
        panel.add(label, c);

        c.insets = new Insets(2, 0, 2, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        panel.add(field, c);
    }

    public void setDirectionVisible(boolean visible) {
        directionLabel.setVisible(visible);
        directionBox.setVisible(visible);
    }

    public boolean isDirectionVisible() {
        return directionBox.isVisible();
    }

    public void setUseDefaultsBtnCallback(Runnable callback) {
        for (ActionListener listener : useDefaultsBtn.getActionListeners()) {
            useDefaultsBtn.removeActionListener(listener);
        }
        useDefaultsBtn.addActionListener(e -> callback.run());
    }

    public void setUseDefaultsBtnVisible(boolean visible) {
        useDefaultsBtn.setVisible(visible);
    }

    public void setInputEnabled(boolean enabled) {
        setEnabledRecursively(this, enabled);
    }

    private void setEnabledRecursively(Container container, boolean enabled) {
        for (Component component : container.getComponents()) {
            if (component instanceof JScrollBar) continue;
            component.setEnabled(enabled);
            if (component instanceof Container) {
                setEnabledRecursively((Container) component, enabled);
            }
        }
    }

    public void setInput(DiskState input) {
        StringJoiner requests = new StringJoiner(", ");
        for (int cylinder : input.requestQueue) {
            requests.add(String.valueOf(cylinder));
        }
        setRequestsText(requests.toString());
        setHeadText(String.valueOf(input.lastHead));
        setDiskSizeText(String.valueOf(input.diskSize));
        setDirection(input.headDirection);
    }

    public void setRequestsText(String text) {
        requestsArea.setText(text);
        requestsArea.setCaretPosition(0);
    }

    public void setHeadText(String text) {
        headField.setText(text);
    }

    public void setDiskSizeText(String text) {
        diskSizeField.setText(text);
    }

    public void setDirection(HeadDirection direction) {
        directionBox.setSelectedItem(direction);
    }

    public void clear() {
        requestsArea.setText("");
        headField.setText("");
        diskSizeField.setText(String.valueOf(DEFAULT_DISK_SIZE));
        directionBox.setSelectedItem(HeadDirection.Higher);
    }

    public String getRequestsText() {
        return requestsArea.getText();
    }

    public String getHeadText() {
        return headField.getText();
    }

    public String getDiskSizeText() {
        return diskSizeField.getText();
    }

    public HeadDirection getDirection() {
        return (HeadDirection) directionBox.getSelectedItem();
    }
}
