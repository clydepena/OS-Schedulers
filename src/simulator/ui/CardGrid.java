package simulator.ui;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;

public class CardGrid extends JPanel {

    public CardGrid(int minCardWidth, int gap) {
        super(new GridLayout(0, 1, gap, gap));
        setBorder(BorderFactory.createEmptyBorder(gap, gap, gap, gap));
        Runnable updateColumns = () -> {
            int availableWidth = getWidth() - (gap * 2);
            if (availableWidth <= 0) return;
    
            int cols = Math.max(1, (availableWidth + gap) / (minCardWidth + gap));
            GridLayout layout = (GridLayout) getLayout();
    
            if (layout.getColumns() != cols) {
                layout.setColumns(cols);
            }
            revalidate();
            repaint();
        };
    
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateColumns.run();
            }
        });
    
        addContainerListener(new ContainerAdapter() {
            @Override
            public void componentAdded(ContainerEvent e) {
                updateColumns.run();
            }
    
            @Override
            public void componentRemoved(ContainerEvent e) {
                updateColumns.run();
            }
        });
    }
}