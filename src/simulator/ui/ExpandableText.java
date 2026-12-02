package simulator.ui;

import java.awt.*;
import javax.swing.*;

public class ExpandableText extends JPanel {

    private final JButton toggleBtn = new JButton("Show Details");
    private final JScrollPane textScroll;

    public ExpandableText(String text) {
        super(new BorderLayout(0, 6));

        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setCaretPosition(0);

        textScroll = new JScrollPane(textArea);
        textScroll.setPreferredSize(new Dimension(400, 160));
        textScroll.setVisible(false);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.add(toggleBtn);

        add(buttonRow, BorderLayout.NORTH);
        add(textScroll, BorderLayout.CENTER);

        toggleBtn.addActionListener(e -> toggle());
    }

    private void toggle() {
        boolean expanded = !textScroll.isVisible();
        textScroll.setVisible(expanded);
        toggleBtn.setText(expanded ? "Hide Details" : "Show Details");

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.pack();
        }
    }
}