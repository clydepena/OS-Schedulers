package simulator.ui;

import java.awt.*;
import javax.swing.Icon;

class ExpandIcon implements Icon {

    private static final int SIZE = 14;

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? c.getForeground() : Color.GRAY);
        g2.setStroke(new BasicStroke(1.5f));
        g2.translate(x, y);

        int low = 2, high = SIZE - 3, head = 4;
        g2.drawLine(low, high, high, low);
        g2.drawLine(high, low, high - head, low);
        g2.drawLine(high, low, high, low + head);
        g2.drawLine(low, high, low + head, high);
        g2.drawLine(low, high, low, high - head);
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
