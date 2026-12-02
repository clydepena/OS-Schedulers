package simulator.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.*;

public class CpuQueueCard extends JPanel {

    private static final int BLOCK_SIZE = 44;
    private static final int GAP = 6;
    private static final int PADDING = 8;
    private static final int SCROLL_UNIT = BLOCK_SIZE + GAP;
    private static final int FRAME_MILLIS = 16;
    private static final double ENTER_START_SCALE = 0.4;
    private static final Color EMPTY_TEXT_COLOR = new Color(120, 120, 120);

    private final BlocksView blocksView = new BlocksView();
    private final List<CpuBlock> blocks = new ArrayList<>();
    private final String emptyText;
    private final boolean numbered;

    private final Timer animator = new Timer(FRAME_MILLIS, e -> updateAnimation());
    private final Map<String, Point> startPositions = new HashMap<>();
    private final Set<String> enteringBlocks = new HashSet<>();
    private int animationMillis = 0;
    private long animationStart = 0;
    private long pausedElapsedNanos = 0;
    private double progress = 1.0;
    private boolean animationPaused = false;

    public CpuQueueCard(String title, String emptyText) {
        this(title, emptyText, false);
    }

    public CpuQueueCard(String title, String emptyText, boolean numbered) {
        super(new BorderLayout());
        this.emptyText = emptyText;
        this.numbered = numbered;
        setBorder(BorderFactory.createTitledBorder(title));

        JScrollPane scrollPane = new JScrollPane(
            blocksView,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setTitle(String title) {
        setBorder(BorderFactory.createTitledBorder(title));
        repaint();
    }

    public void setBlocks(List<CpuBlock> newBlocks) {
        setBlocks(newBlocks, 0);
    }

    public void setBlocks(List<CpuBlock> newBlocks, int animationMillis) {
        Map<String, Point> previousPositions = getVisualPositions();
        blocks.clear();
        blocks.addAll(newBlocks);
        for (int i = 0; numbered && i < blocks.size(); i++) {
            blocks.get(i).setBadge(String.valueOf(i + 1));
        }
        blocksView.revalidate();
        startAnimation(previousPositions, animationMillis);
        blocksView.repaint();
        SwingUtilities.invokeLater(this::scrollToHighlighted);
    }

    public void pauseAnimation() {
        if (!animator.isRunning()) return;
        animator.stop();
        pausedElapsedNanos = System.nanoTime() - animationStart;
        animationPaused = true;
    }

    public void resumeAnimation() {
        if (!animationPaused) return;
        animationPaused = false;
        animationStart = System.nanoTime() - pausedElapsedNanos;
        animator.restart();
    }

    private Map<String, Point> getVisualPositions() {
        Map<String, Point> positions = new HashMap<>();
        for (int i = 0; i < blocks.size(); i++) {
            positions.put(blocks.get(i).getLabel(), getVisualPosition(i));
        }
        return positions;
    }

    private Point getVisualPosition(int index) {
        Point slot = getSlot(index);
        Point start = startPositions.get(blocks.get(index).getLabel());
        if (start == null || !animator.isRunning() && !animationPaused) return slot;
        double t = getEasedProgress();
        return new Point(
            (int) Math.round(start.x + (slot.x - start.x) * t),
            (int) Math.round(start.y + (slot.y - start.y) * t)
        );
    }

    private Point getSlot(int index) {
        int columns = blocksView.getColumns();
        return new Point(
            PADDING + (index % columns) * (BLOCK_SIZE + GAP),
            PADDING + (index / columns) * (BLOCK_SIZE + GAP)
        );
    }

    private double getEasedProgress() {
        return progress * (2.0 - progress);
    }

    private void startAnimation(Map<String, Point> previousPositions, int animationMillis) {
        animator.stop();
        animationPaused = false;
        startPositions.clear();
        enteringBlocks.clear();
        progress = 1.0;
        if (animationMillis <= 0) return;

        boolean changed = false;
        for (int i = 0; i < blocks.size(); i++) {
            String label = blocks.get(i).getLabel();
            Point previous = previousPositions.get(label);
            if (previous == null) {
                enteringBlocks.add(label);
                changed = true;
            } else {
                startPositions.put(label, previous);
                changed |= !previous.equals(getSlot(i));
            }
        }
        if (!changed) return;

        this.animationMillis = animationMillis;
        animationStart = System.nanoTime();
        progress = 0.0;
        animator.restart();
    }

    private void updateAnimation() {
        double elapsedMillis = (System.nanoTime() - animationStart) / 1000000.0;
        progress = Math.min(1.0, elapsedMillis / animationMillis);
        if (progress >= 1.0) {
            animator.stop();
        }
        blocksView.repaint();
    }

    private void scrollToHighlighted() {
        for (int i = 0; i < blocks.size(); i++) {
            if (blocks.get(i).isHighlighted()) {
                int y = PADDING + (i / blocksView.getColumns()) * (BLOCK_SIZE + GAP);
                blocksView.scrollRectToVisible(new Rectangle(0, y, 1, BLOCK_SIZE));
                return;
            }
        }
    }

    public void clear() {
        setBlocks(new ArrayList<>());
    }

    private class BlocksView extends JComponent implements Scrollable {

        BlocksView() {
            setOpaque(true);
            setBackground(Color.WHITE);
        }

        private int getColumns() {
            int width = (getParent() != null) ? getParent().getWidth() : getWidth();
            return Math.max(1, (width - PADDING * 2 + GAP) / (BLOCK_SIZE + GAP));
        }

        @Override
        public Dimension getPreferredSize() {
            int rows = (blocks.size() + getColumns() - 1) / getColumns();
            int height = PADDING * 2 + rows * BLOCK_SIZE + Math.max(0, rows - 1) * GAP;
            return new Dimension(BLOCK_SIZE + PADDING * 2, height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());

            if (blocks.isEmpty()) {
                g.setColor(EMPTY_TEXT_COLOR);
                g.drawString(emptyText, PADDING, PADDING + g.getFontMetrics().getAscent());
                return;
            }

            for (int i = 0; i < blocks.size(); i++) {
                CpuBlock block = blocks.get(i);
                Point position = getVisualPosition(i);
                int size = BLOCK_SIZE;
                if (enteringBlocks.contains(block.getLabel()) && progress < 1.0) {
                    size = (int) Math.round(BLOCK_SIZE * (ENTER_START_SCALE + (1.0 - ENTER_START_SCALE) * getEasedProgress()));
                    position.translate((BLOCK_SIZE - size) / 2, (BLOCK_SIZE - size) / 2);
                }
                block.paint(g, position.x, position.y, size, size);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return SCROLL_UNIT;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
