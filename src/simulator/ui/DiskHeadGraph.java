package simulator.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class DiskHeadGraph extends JPanel {

    private static final int LEFT = 50, RIGHT = 30, TOP = 45, BOTTOM = 20;
    private static final int LABEL_GAP = 6;
    private static final int FRAME_MILLIS = 16;

    private static final Color AXIS_COLOR = new Color(90, 90, 90);
    private static final Color GRID_COLOR = new Color(230, 230, 230);
    private static final Color PATH_COLOR = new Color(40, 90, 170);
    private static final Color HEAD_COLOR = new Color(220, 80, 40);
    private static final Color JUMP_COLOR = new Color(150, 90, 180);
    private static final Stroke SEEK_STROKE = new BasicStroke(2f);
    private static final Stroke JUMP_STROKE = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 4f}, 0f);

    private final List<Integer> path = new ArrayList<>();
    private final List<int[]> routes = new ArrayList<>();
    private final List<boolean[]> jumps = new ArrayList<>();
    private final Timer animator = new Timer(FRAME_MILLIS, e -> updateAnimation());

    private int diskSize = 200;
    private int expectedSteps = 1;
    private int fixedRowHeight = 0;

    private int animationMillis = 0;
    private long animationStart = 0;
    private double progress = 1.0;
    private boolean animationPaused = false;
    private long pausedElapsedNanos = 0;

    public DiskHeadGraph() {
        setBackground(Color.WHITE);
    }

    public void reset(int diskSize, int initialHead, int expectedSteps) {
        this.diskSize = diskSize;
        this.expectedSteps = expectedSteps;
        path.clear();
        path.add(initialHead);
        routes.clear();
        jumps.clear();
        routes.add(new int[]{initialHead});
        jumps.add(new boolean[0]);
        rowsChanged();
        finishAnimation();
    }

    public void clear() {
        path.clear();
        routes.clear();
        jumps.clear();
        rowsChanged();
        finishAnimation();
    }

    public void setRowCount(int rows) {
        expectedSteps = rows;
        rowsChanged();
        repaint();
    }

    public int getRowCount() {
        return rowCount();
    }

    public void setRowHeight(int pixels) {
        fixedRowHeight = Math.max(0, pixels);
        rowsChanged();
        repaint();
    }

    public int getRowHeight() {
        return fixedRowHeight > 0 ? fixedRowHeight : Math.max(1, plotHeight() / rowCount());
    }

    private void rowsChanged() {
        if (fixedRowHeight > 0) {
            revalidate();
        }
    }

    public void addPosition(int[] route, boolean[] jumpFlags, int durationMillis) {
        addRoute(route, jumpFlags);
        rowsChanged();
        animationMillis = durationMillis;
        animationStart = System.nanoTime();
        animationPaused = false;
        progress = 0.0;
        updateAnimation();
        if (progress < 1.0) {
            animator.restart();
        }
    }

    public void addPosition(int[] route, boolean[] jumpFlags) {
        addRoute(route, jumpFlags);
        rowsChanged();
        finishAnimation();
    }

    private void addRoute(int[] route, boolean[] jumpFlags) {
        path.add(route[route.length - 1]);
        routes.add(route);
        jumps.add(jumpFlags);
    }

    public void finishAnimation() {
        animator.stop();
        animationPaused = false;
        progress = 1.0;
        repaint();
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

    private void updateAnimation() {
        double elapsedMillis = (System.nanoTime() - animationStart) / 1000000.0;
        if (animationMillis <= 0 || elapsedMillis >= animationMillis) {
            finishAnimation();
        } else {
            progress = elapsedMillis / animationMillis;
            repaint();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int height = fixedRowHeight > 0 ? TOP + rowCount() * fixedRowHeight + BOTTOM : 300;
        return new Dimension(500, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawAxis(g2);
        if (!path.isEmpty()) {
            drawPath(g2);
        }
        g2.dispose();
    }

    private void drawAxis(Graphics2D g2) {
        FontMetrics metrics = g2.getFontMetrics();
        int axisY = TOP - 12;
        int bottomY = getHeight() - BOTTOM;
        int[] ticks = {0, diskSize / 4, diskSize / 2, 3 * diskSize / 4, diskSize - 1};

        for (int i = 0; i < ticks.length; i++) {
            if (i > 0 && ticks[i] == ticks[i - 1]) continue;
            int x = xOf(ticks[i]);
            g2.setColor(GRID_COLOR);
            g2.drawLine(x, axisY, x, bottomY);
            g2.setColor(AXIS_COLOR);
            g2.drawLine(x, axisY - 3, x, axisY + 3);
            String label = String.valueOf(ticks[i]);
            g2.drawString(label, x - metrics.stringWidth(label) / 2, axisY - 7);
        }
        g2.setColor(AXIS_COLOR);
        g2.drawLine(xOf(0), axisY, xOf(diskSize - 1), axisY);
    }

    private void drawPath(Graphics2D g2) {
        int last = path.size() - 1;
        boolean animating = last > 0 && progress < 1.0;
        int lastArrived = animating ? last - 1 : last;

        for (int i = 1; i <= lastArrived; i++) {
            drawRoute(g2, i, 1.0);
        }

        int labelEvery = labelInterval(g2);
        for (int i = 0; i <= last; i++) {
            int x = xOf(path.get(i));
            int y = yOf(i);
            g2.setColor(PATH_COLOR);
            g2.fillOval(x - 3, y - 3, 6, 6);
            boolean labeledRow = i % labelEvery == 0;
            if (labeledRow) {
                drawStepLabel(g2, i, y);
            }
            if (labeledRow || i == last) {
                drawCylinderLabel(g2, i, x, y);
            }
        }

        Point head = animating ? drawRoute(g2, last, progress) : new Point(xOf(path.get(last)), yOf(last));
        g2.setColor(HEAD_COLOR);
        g2.fillOval(head.x - 5, head.y - 5, 10, 10);
    }

    private Point drawRoute(Graphics2D g2, int row, double amount) {
        int[] route = routes.get(row);
        boolean[] flags = jumps.get(row);
        int segments = route.length - 1;
        double reached = amount * segments;
        Point end = pointOnRoute(row, 0);
        for (int s = 0; s < segments && s < reached; s++) {
            Point from = pointOnRoute(row, s);
            Point to = pointOnRoute(row, s + 1);
            double part = Math.min(1.0, reached - s);
            end = new Point(from.x + (int) ((to.x - from.x) * part), from.y + (int) ((to.y - from.y) * part));
            g2.setStroke(flags[s] ? JUMP_STROKE : SEEK_STROKE);
            g2.setColor(flags[s] ? JUMP_COLOR : PATH_COLOR);
            g2.drawLine(from.x, from.y, end.x, end.y);
            if (part >= 1.0 && s + 1 < segments) {
                drawWaypoint(g2, to, route[s + 1]);
            }
        }
        g2.setStroke(SEEK_STROKE);
        return end;
    }

    private Point pointOnRoute(int row, int index) {
        int[] route = routes.get(row);
        int fromY = yOf(row - 1);
        int toY = yOf(row);
        return new Point(xOf(route[index]), fromY + (toY - fromY) * index / (route.length - 1));
    }

    private void drawWaypoint(Graphics2D g2, Point point, int cylinder) {
        g2.setStroke(SEEK_STROKE);
        g2.setColor(Color.WHITE);
        g2.fillOval(point.x - 3, point.y - 3, 6, 6);
        g2.setColor(JUMP_COLOR);
        g2.drawOval(point.x - 3, point.y - 3, 6, 6);
        g2.drawString(String.valueOf(cylinder), point.x + LABEL_GAP, point.y + 4);
    }

    private void drawStepLabel(Graphics2D g2, int step, int y) {
        g2.setColor(AXIS_COLOR);
        g2.drawString(step == 0 ? "start" : String.valueOf(step), 8, y + g2.getFontMetrics().getAscent() / 2 - 1);
    }

    private void drawCylinderLabel(Graphics2D g2, int step, int x, int y) {
        String label = String.valueOf(path.get(step));
        int width = g2.getFontMetrics().stringWidth(label);
        int rightX = x + LABEL_GAP;
        int leftX = x - LABEL_GAP - width;

        boolean incomingFromRight = step > 0 && path.get(step - 1) > path.get(step);
        boolean fitsLeft = leftX >= LEFT - LABEL_GAP;
        boolean fitsRight = rightX + width <= getWidth();
        int textX = (incomingFromRight && fitsLeft) || !fitsRight ? leftX : rightX;

        g2.setColor(Color.BLACK);
        g2.drawString(label, textX, y - LABEL_GAP + 2);
    }

    private int labelInterval(Graphics2D g2) {
        return Math.max(1, (int) Math.ceil(g2.getFontMetrics().getHeight() / (double) getRowHeight()));
    }

    private int xOf(int cylinder) {
        int plotWidth = getWidth() - LEFT - RIGHT;
        return LEFT + (int) ((double) cylinder * plotWidth / Math.max(1, diskSize - 1));
    }

    private int yOf(int step) {
        if (fixedRowHeight > 0) {
            return TOP + step * fixedRowHeight;
        }
        return TOP + (int) ((double) step * plotHeight() / rowCount());
    }

    private int plotHeight() {
        return getHeight() - TOP - BOTTOM;
    }

    private int rowCount() {
        return Math.max(1, Math.max(path.size() - 1, expectedSteps));
    }
}
