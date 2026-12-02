package simulator.ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.text.JTextComponent;

public class NotificationDialog extends JDialog {

    private static final int BODY_WIDTH = 420;
    private static final int MAX_BODY_HEIGHT = 300;

    private final JScrollPane bodyScroll = new JScrollPane() {
        @Override
        public Dimension getPreferredSize() {
            return preferredBodySize();
        }
    };
    private final JButton okBtn = new JButton("OK");

    private JComponent body;
    private Runnable closeCallback;

    public NotificationDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        init();
    }

    private void init() {
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close();
            }
        });

        bodyScroll.setBorder(null);
        setBody("");

        okBtn.addActionListener(e -> close());
        getRootPane().setDefaultButton(okBtn);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(okBtn);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(bodyScroll, BorderLayout.CENTER);
        content.add(buttonRow, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void close() {
        dispose();
        if (closeCallback != null) {
            closeCallback.run();
        }
    }

    public void setBody(String text) {
        JTextPane pane = new JTextPane();
        pane.setEditable(false);
        pane.setText(text);
        setBody(pane);
    }

    public void setBody(JComponent component) {
        body = component;
        bodyScroll.setViewportView(component);
    }

    private Dimension preferredBodySize() {
        if (body instanceof JTextComponent) {
            body.setSize(BODY_WIDTH, Short.MAX_VALUE);
        }
        Dimension size = body.getPreferredSize();
        int height = size.height;
        if (size.width > BODY_WIDTH && !(body instanceof JTextComponent)) {
            height += bodyScroll.getHorizontalScrollBar().getPreferredSize().height;
        }
        return new Dimension(BODY_WIDTH, Math.min(height, MAX_BODY_HEIGHT));
    }

    public void setCloseCallback(Runnable callback) {
        closeCallback = callback;
    }

    public void showDialog() {
        if (body instanceof JTextComponent) {
            ((JTextComponent) body).setCaretPosition(0);
        }

        pack();
        setLocationRelativeTo(getOwner());
        okBtn.requestFocusInWindow();
        setVisible(true);
    }
}
