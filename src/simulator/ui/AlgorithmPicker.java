package simulator.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

public class AlgorithmPicker extends JPanel {

    public static final String CPU_HEADER = "CPU SCHEDULING";
    public static final String DISK_HEADER = "DISK SCHEDULING";

    private static final float NAME_FONT_SIZE = 20f;
    private static final float HEADER_FONT_SIZE = 11f;
    private static final int GAP = 10;
    private static final Color HEADER_COLOR = new Color(120, 120, 120);

    private final JLabel nameLabel = new JLabel();
    private final JButton changeBtn = new JButton("Change ▾");
    private final List<String> cpuAlgorithms = new ArrayList<>();
    private final List<String> diskAlgorithms = new ArrayList<>();
    private String selectedAlgorithm;
    private Consumer<String> selectionCallback;

    public AlgorithmPicker() {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, NAME_FONT_SIZE));
        changeBtn.setFocusable(false);
        changeBtn.setToolTipText("Choose another algorithm");
        changeBtn.addActionListener(e -> createMenu().show(changeBtn, 0, changeBtn.getHeight()));

        add(nameLabel);
        add(Box.createHorizontalStrut(GAP));
        add(changeBtn);
    }

    public void setSelectionCallback(Consumer<String> callback) {
        selectionCallback = callback;
    }

    public void setAlgorithms(List<String> cpuNames, List<String> diskNames) {
        cpuAlgorithms.clear();
        cpuAlgorithms.addAll(cpuNames);
        diskAlgorithms.clear();
        diskAlgorithms.addAll(diskNames);
    }

    public void setSelectedAlgorithm(String name) {
        selectedAlgorithm = name;
        nameLabel.setText((name == null) ? "" : name);
    }

    public String getSelectedAlgorithm() {
        return selectedAlgorithm;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        changeBtn.setEnabled(enabled);
    }

    private JPopupMenu createMenu() {
        JPopupMenu menu = new JPopupMenu();
        addGroup(menu, CPU_HEADER, cpuAlgorithms);
        addGroup(menu, DISK_HEADER, diskAlgorithms);
        return menu;
    }

    private void addGroup(JPopupMenu menu, String header, List<String> algorithms) {
        if (algorithms.isEmpty()) return;
        if (menu.getComponentCount() > 0) menu.addSeparator();

        JLabel headerLabel = new JLabel(header);
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, HEADER_FONT_SIZE));
        headerLabel.setForeground(HEADER_COLOR);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 2, 8));
        menu.add(headerLabel);

        for (String algorithm : algorithms) {
            boolean current = algorithm.equals(selectedAlgorithm);
            JMenuItem item = new JMenuItem(algorithm, new CheckIcon(current));
            if (current) item.setFont(item.getFont().deriveFont(Font.BOLD));
            item.addActionListener(e -> {
                if (!algorithm.equals(selectedAlgorithm) && selectionCallback != null) {
                    selectionCallback.accept(algorithm);
                }
            });
            menu.add(item);
        }
    }

    private static class CheckIcon implements Icon {

        private static final int SIZE = 12;

        private final boolean visible;

        CheckIcon(boolean visible) {
            this.visible = visible;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            if (!visible) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getForeground());
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x + 2, y + SIZE / 2, x + SIZE / 2 - 1, y + SIZE - 3);
            g2.drawLine(x + SIZE / 2 - 1, y + SIZE - 3, x + SIZE - 1, y + 2);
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
