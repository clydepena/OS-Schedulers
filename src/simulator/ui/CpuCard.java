package simulator.ui;

import java.awt.*;
import javax.swing.*;

public class CpuCard extends JPanel {

    private static final int PADDING = 8;
    private static final int INNER_PADDING = 10;
    private static final int BAR_HEIGHT = 8;
    private static final int FRAME_MILLIS = 16;
    private static final int HIGHLIGHT_MILLIS = 400;
    private static final int HIGHLIGHT_ARC = 12;
    private static final float HIGHLIGHT_STROKE = 3f;
    private static final float NAME_FONT_SIZE = 20f;
    private static final Color PROCESS_TEXT_COLOR = Color.WHITE;
    private static final Color BAR_FILL_COLOR = Color.WHITE;
    private static final Color BAR_TRACK_COLOR = new Color(255, 255, 255, 90);
    private static final Color HIGHLIGHT_COLOR = new Color(255, 160, 0);

    private static final String IDLE_TEXT = "Idle";
    private static final String DONE_TEXT = "All processes done";

    private static class View {
        final CpuBlock block;
        final boolean showingProcess;
        final int burstTime;
        final int remainingTime;
        final String message;

        View(CpuBlock block, boolean showingProcess, int burstTime, int remainingTime, String message) {
            this.block = block;
            this.showingProcess = showingProcess;
            this.burstTime = burstTime;
            this.remainingTime = remainingTime;
            this.message = message;
        }
    }

    private final Timer animator = new Timer(FRAME_MILLIS, e -> updateAnimation());
    private View live = createStateView(IDLE_TEXT);
    private View preview;
    private boolean previewing = false;

    private int animationMillis = 0;
    private boolean highlighting = false;
    private long animationStart = 0;
    private long pausedElapsedNanos = 0;
    private boolean animationPaused = false;
    private double barProgress = 0.0;
    private float highlightAlpha = 0f;

    public CpuCard() {
        setBorder(BorderFactory.createTitledBorder("CPU"));
    }

    public void showProcess(CpuBlock processBlock, int burstTime, int remainingTime, String message, int durationMillis) {
        show(new View(processBlock, true, burstTime, remainingTime, message), durationMillis);
    }

    public void showIdle() {
        show(createStateView(IDLE_TEXT), 0);
    }

    public void showDone() {
        show(createStateView(DONE_TEXT), 0);
    }

    public void beginPreview() {
        previewing = true;
    }

    public void endPreview() {
        previewing = false;
        preview = null;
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

    private static View createStateView(String text) {
        return new View(CpuBlock.hatched(text), false, 0, 0, null);
    }

    private void show(View view, int durationMillis) {
        if (previewing) {
            preview = view;
            repaint();
            return;
        }

        boolean changed = !view.block.getLabel().equals(live.block.getLabel()) || view.message != null;
        live = view;
        animationMillis = durationMillis;
        highlighting = view.showingProcess && durationMillis > 0 && changed;
        animationStart = System.nanoTime();
        animationPaused = false;
        barProgress = 0.0;
        highlightAlpha = highlighting ? 1f : 0f;

        if (view.showingProcess && durationMillis > 0) {
            animator.restart();
        } else {
            animator.stop();
        }
        repaint();
    }

    private void updateAnimation() {
        double elapsedMillis = (System.nanoTime() - animationStart) / 1000000.0;
        barProgress = Math.min(1.0, elapsedMillis / animationMillis);
        highlightAlpha = highlighting ? (float) Math.max(0.0, 1.0 - elapsedMillis / HIGHLIGHT_MILLIS) : 0f;
        if (barProgress >= 1.0 && highlightAlpha <= 0f) {
            animator.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Insets insets = getInsets();
        g.setColor(Color.WHITE);
        g.fillRect(insets.left, insets.top, getWidth() - insets.left - insets.right, getHeight() - insets.top - insets.bottom);

        View view = (preview != null) ? preview : live;
        int x = insets.left + PADDING;
        int y = insets.top + PADDING;
        int width = getWidth() - insets.left - insets.right - PADDING * 2;
        int height = getHeight() - insets.top - insets.bottom - PADDING * 2;

        if (view.showingProcess) {
            view.block.paintFill(g, x, y, width, height);
            paintProcessDetails(g, view, x, y, width, height);
            if (preview == null && highlightAlpha > 0f) {
                paintHighlight(g, x, y, width, height);
            }
        } else {
            view.block.paint(g, x, y, width, height);
        }
    }

    private void paintProcessDetails(Graphics g, View view, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int innerX = x + INNER_PADDING;
        int innerWidth = width - INNER_PADDING * 2;
        int ran = view.burstTime - view.remainingTime;

        g2.setColor(PROCESS_TEXT_COLOR);
        Font baseFont = g2.getFont();
        g2.setFont(baseFont.deriveFont(Font.BOLD, NAME_FONT_SIZE));
        int nameBaseline = y + INNER_PADDING + g2.getFontMetrics().getAscent();
        g2.drawString(view.block.getLabel(), innerX, nameBaseline);

        int nameDescent = g2.getFontMetrics().getDescent();
        g2.setFont(baseFont);
        if (view.message != null) {
            g2.drawString(view.message, innerX, nameBaseline + nameDescent + g2.getFontMetrics().getAscent());
        }

        int barY = y + height - INNER_PADDING - BAR_HEIGHT;
        g2.drawString("ran " + ran + " of " + view.burstTime + " · " + view.remainingTime + " left", innerX, barY - 6);

        g2.setColor(BAR_TRACK_COLOR);
        g2.fillRoundRect(innerX, barY, innerWidth, BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);
        g2.setColor(BAR_FILL_COLOR);
        double shownRan = ran + ((preview == null) ? barProgress : 0.0);
        int filled = (int) (innerWidth * Math.min(1.0, shownRan / Math.max(1, view.burstTime)));
        g2.fillRoundRect(innerX, barY, filled, BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);
        g2.dispose();
    }

    private void paintHighlight(Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, highlightAlpha));
        g2.setColor(HIGHLIGHT_COLOR);
        g2.setStroke(new BasicStroke(HIGHLIGHT_STROKE));
        g2.drawRoundRect(x - 1, y - 1, width + 2, height + 2, HIGHLIGHT_ARC, HIGHLIGHT_ARC);
        g2.dispose();
    }
}
