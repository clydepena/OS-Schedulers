package simulator.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import javax.swing.*;

import simulator.cpuscheduler.CpuSimulationEngine.CpuEvent;
import simulator.cpuscheduler.CpuSimulationEngine.CpuState;

public class CpuGanttChart extends JPanel {

    private static final int UNIT_WIDTH = 32;
    private static final int MARGIN = 14;
    private static final int RIGHT_MARGIN = 34;
    private static final int TAG_HEIGHT = 15;
    private static final int TAG_PADDING = 5;
    private static final int BLOCK_Y = 24;
    private static final int BLOCK_HEIGHT = 70;
    private static final int MARKER_HALF_WIDTH = 5;
    private static final int MARKER_HEIGHT = 8;
    private static final int TICK_HEIGHT = 4;
    private static final int MINOR_TICK_HEIGHT = 2;
    private static final int LABEL_AREA = 16;
    private static final int CHART_HEIGHT = BLOCK_Y + BLOCK_HEIGHT + TICK_HEIGHT + LABEL_AREA;
    private static final int BLOCK_SEPARATOR = 1;
    private static final int CURSOR_WIDTH = 2;
    private static final int SCROLL_LOOKAHEAD = UNIT_WIDTH * 2;
    private static final int FRAME_MILLIS = 16;
    private static final int LABEL_FONT_SIZE = 12;
    private static final int LEGEND_HEIGHT = 20;
    private static final int LEGEND_SWATCH = 12;
    private static final String IDLE_TEXT = "Idle";
    private static final String EMPTY_TEXT = "Run the simulation to see the timeline";
    private static final String PREEMPTION_TEXT = "Preemption";

    private static final Color AXIS_COLOR = new Color(90, 90, 90);
    private static final Color UNIT_LINE_COLOR = new Color(255, 255, 255, 60);
    private static final Color MARKER_COLOR = new Color(200, 50, 50);
    private static final Color CURSOR_COLOR = new Color(30, 30, 30);
    private static final Color MUTED_TEXT_COLOR = new Color(120, 120, 120);

    private static class Segment {
        final int start;
        int end;
        final CpuBlock block;

        Segment(int start, int end, CpuBlock block) {
            this.start = start;
            this.end = end;
            this.block = block;
        }
    }

    private final IntFunction<Color> colorForProcess;
    private final Canvas canvas = new Canvas();
    private final List<Segment> segments = new ArrayList<>();
    private final List<Integer> preemptionTimes = new ArrayList<>();
    private final Timer animator = new Timer(FRAME_MILLIS, e -> updateAnimation());
    private CpuEvent lastEvent;
    private int animationMillis = 0;
    private long animationStart = 0;
    private long pausedElapsedNanos = 0;
    private double progress = 1.0;
    private boolean animationPaused = false;
    private Runnable afterAnimation;
    private Integer viewTime;
    private IntConsumer onTimeSelected = time -> {};
    private BooleanSupplier selectionEnabled = () -> false;

    public CpuGanttChart(IntFunction<Color> colorForProcess) {
        super(new BorderLayout());
        this.colorForProcess = colorForProcess;
        setBorder(BorderFactory.createTitledBorder("Gantt Chart"));

        JScrollPane scrollPane = new JScrollPane(
            canvas,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setBorder(null);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(UNIT_WIDTH);
        add(new Legend(), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setTimeSelection(IntConsumer onTimeSelected, BooleanSupplier selectionEnabled) {
        this.onTimeSelected = onTimeSelected;
        this.selectionEnabled = selectionEnabled;
    }

    public void addEvent(CpuEvent event) {
        addEvent(event, 0);
    }

    public void addEvent(CpuEvent event, int durationMillis) {
        if (event.state == CpuState.DONE) return;

        if (event.isSameBlock(lastEvent)) {
            segments.get(segments.size() - 1).end = event.time + 1;
        } else {
            segments.add(new Segment(event.time, event.time + 1, createBlock(event)));
        }
        if (event.preemptedPID != -1) {
            preemptionTimes.add(event.time);
        }
        lastEvent = event;
        refresh();
        startAnimation(durationMillis);
    }

    public void clear() {
        segments.clear();
        preemptionTimes.clear();
        lastEvent = null;
        viewTime = null;
        afterAnimation = null;
        animator.stop();
        animationPaused = false;
        progress = 1.0;
        refresh();
    }

    public void setViewTime(int time) {
        viewTime = time;
        canvas.repaint();
        scrollToCursor();
    }

    public void clearViewTime() {
        viewTime = null;
        canvas.repaint();
        scrollToCursor();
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

    public void runAfterAnimation(Runnable action) {
        if (animator.isRunning() || animationPaused) {
            afterAnimation = action;
        } else {
            action.run();
        }
    }

    private void startAnimation(int durationMillis) {
        animationMillis = durationMillis;
        animationStart = System.nanoTime();
        animationPaused = false;
        progress = 0.0;
        updateAnimation();
        if (progress < 1.0) {
            animator.restart();
        }
    }

    private void updateAnimation() {
        double elapsedMillis = (System.nanoTime() - animationStart) / 1000000.0;
        if (animationMillis <= 0 || elapsedMillis >= animationMillis) {
            finishAnimation();
        } else {
            progress = elapsedMillis / animationMillis;
            canvas.repaint();
            scrollToCursor();
        }
    }

    private void finishAnimation() {
        animator.stop();
        animationPaused = false;
        progress = 1.0;
        canvas.repaint();
        SwingUtilities.invokeLater(this::scrollToCursor);

        if (afterAnimation != null) {
            Runnable action = afterAnimation;
            afterAnimation = null;
            action.run();
        }
    }

    private double getLiveTime() {
        return (lastEvent == null) ? 0 : lastEvent.time + progress;
    }

    private double getCursorTime() {
        return (viewTime != null) ? viewTime : getLiveTime();
    }

    private void scrollToCursor() {
        canvas.scrollRectToVisible(new Rectangle(timeToX(getCursorTime()), 0, SCROLL_LOOKAHEAD, 1));
    }

    private CpuBlock createBlock(CpuEvent event) {
        CpuBlock block = (event.state == CpuState.IDLE)
            ? CpuBlock.hatched(IDLE_TEXT)
            : new CpuBlock(event.runningProcess.getProcessName(), colorForProcess.apply(event.runningProcess.getProcessID()));
        block.setFontSize(LABEL_FONT_SIZE);
        return block;
    }

    private void refresh() {
        canvas.revalidate();
        canvas.repaint();
    }

    private int getEndTime() {
        return segments.isEmpty() ? 0 : segments.get(segments.size() - 1).end;
    }

    private static int timeToX(double time) {
        return MARGIN + (int) Math.round(time * UNIT_WIDTH);
    }

    private static int xToTime(int x) {
        return Math.max(0, (x - MARGIN) / UNIT_WIDTH);
    }

    private class Canvas extends JComponent {

        Canvas() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setToolTipText("");

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    selectTime(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    selectTime(e);
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(selectionEnabled.getAsBoolean() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private void selectTime(MouseEvent e) {
            if (selectionEnabled.getAsBoolean()) {
                onTimeSelected.accept(xToTime(e.getX()));
            }
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int time = xToTime(e.getX());
            for (Segment segment : segments) {
                if (e.getX() >= MARGIN && time >= segment.start && time < segment.end) {
                    int duration = segment.end - segment.start;
                    return segment.block.getLabel() + " · " + segment.start + " → " + segment.end
                        + " · " + duration + (duration == 1 ? " unit" : " units");
                }
            }
            return null;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(timeToX(getEndTime()) + RIGHT_MARGIN, CHART_HEIGHT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (segments.isEmpty()) {
                g.setColor(MUTED_TEXT_COLOR);
                g.drawString(EMPTY_TEXT, MARGIN, BLOCK_Y + BLOCK_HEIGHT / 2);
                return;
            }

            if (viewTime == null) {
                paintSegments(g, false);
            } else {
                int cursorX = timeToX(viewTime);
                Graphics past = g.create();
                past.clipRect(0, 0, cursorX, getHeight());
                paintSegments(past, false);
                past.dispose();

                Graphics future = g.create();
                future.clipRect(cursorX, 0, getWidth() - cursorX, getHeight());
                paintSegments(future, true);
                future.dispose();
            }

            paintUnitLines(g);
            paintAxis(g);
            for (Segment segment : segments) {
                paintTimeLabel(g, segment.start);
            }
            if (progress >= 1.0) {
                paintTimeLabel(g, getEndTime());
            }
            paintPreemptionMarkers(g);
            paintCursor(g, getCursorTime());
        }

        private void paintSegments(Graphics g, boolean dimmed) {
            double liveTime = getLiveTime();
            for (Segment segment : segments) {
                int x = timeToX(segment.start);
                int width = timeToX(Math.min(segment.end, liveTime)) - x - BLOCK_SEPARATOR;
                segment.block.setDimmed(dimmed);
                segment.block.paint(g, x, BLOCK_Y, Math.max(0, width), BLOCK_HEIGHT);
            }
        }

        private void paintUnitLines(Graphics g) {
            g.setColor(UNIT_LINE_COLOR);
            double liveTime = getLiveTime();
            for (int time = 1; time < liveTime; time++) {
                int x = timeToX(time);
                g.drawLine(x, BLOCK_Y, x, BLOCK_Y + BLOCK_HEIGHT);
            }
        }

        private void paintAxis(Graphics g) {
            int axisY = BLOCK_Y + BLOCK_HEIGHT;
            g.setColor(AXIS_COLOR);
            g.drawLine(timeToX(0), axisY, timeToX(getLiveTime()), axisY);
            for (int time = 0; time <= getLiveTime(); time++) {
                int x = timeToX(time);
                g.drawLine(x, axisY, x, axisY + MINOR_TICK_HEIGHT);
            }
        }

        private void paintCursor(Graphics g, double cursorTime) {
            int x = timeToX(cursorTime);
            g.setColor(CURSOR_COLOR);
            g.fillRect(x - CURSOR_WIDTH / 2, TAG_HEIGHT, CURSOR_WIDTH, BLOCK_Y + BLOCK_HEIGHT + TICK_HEIGHT - TAG_HEIGHT);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics metrics = g2.getFontMetrics();
            String text = "t = " + (int) Math.floor(cursorTime);
            int tagWidth = metrics.stringWidth(text) + TAG_PADDING * 2;
            int tagX = Math.max(0, x - tagWidth / 2);
            g2.setColor(CURSOR_COLOR);
            g2.fillRoundRect(tagX, 0, tagWidth, TAG_HEIGHT, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString(text, tagX + TAG_PADDING, (TAG_HEIGHT - metrics.getHeight()) / 2 + metrics.getAscent());
            g2.dispose();
        }

        private void paintTimeLabel(Graphics g, int time) {
            int x = timeToX(time);
            int tickTop = BLOCK_Y + BLOCK_HEIGHT;
            g.setColor(AXIS_COLOR);
            g.drawLine(x, tickTop, x, tickTop + TICK_HEIGHT);

            FontMetrics metrics = g.getFontMetrics();
            String text = String.valueOf(time);
            g.drawString(text, x - metrics.stringWidth(text) / 2, tickTop + TICK_HEIGHT + metrics.getAscent());
        }

        private void paintPreemptionMarkers(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MARKER_COLOR);
            for (int time : preemptionTimes) {
                int x = timeToX(time);
                g2.fillPolygon(
                    new int[] {x - MARKER_HALF_WIDTH, x + MARKER_HALF_WIDTH, x},
                    new int[] {BLOCK_Y - MARKER_HEIGHT, BLOCK_Y - MARKER_HEIGHT, BLOCK_Y},
                    3
                );
            }
            g2.dispose();
        }
    }

    private static class Legend extends JComponent {

        private static final int ITEM_GAP = 16;
        private static final int TEXT_GAP = 5;
        private final CpuBlock idleSwatch = CpuBlock.hatched("");

        Legend() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(0, LEGEND_HEIGHT));
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());

            FontMetrics metrics = g.getFontMetrics();
            int centerY = getHeight() / 2;
            int textY = centerY - metrics.getHeight() / 2 + metrics.getAscent();

            int x = getWidth() - MARGIN - metrics.stringWidth(IDLE_TEXT);
            g.setColor(MUTED_TEXT_COLOR);
            g.drawString(IDLE_TEXT, x, textY);
            x -= TEXT_GAP + LEGEND_SWATCH;
            idleSwatch.paintFill(g, x, centerY - LEGEND_SWATCH / 2, LEGEND_SWATCH, LEGEND_SWATCH);

            x -= ITEM_GAP + metrics.stringWidth(PREEMPTION_TEXT);
            g.setColor(MUTED_TEXT_COLOR);
            g.drawString(PREEMPTION_TEXT, x, textY);
            x -= TEXT_GAP + LEGEND_SWATCH;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MARKER_COLOR);
            g2.fillPolygon(
                new int[] {x + 1, x + LEGEND_SWATCH - 1, x + LEGEND_SWATCH / 2},
                new int[] {centerY - 4, centerY - 4, centerY + 4},
                3
            );
            g2.dispose();
        }
    }
}
