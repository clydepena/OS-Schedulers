package simulator.ui;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

public class CpuBlock {

    private static final int ARC = 8;
    private static final int HATCH_SIZE = 10;
    private static final int LABEL_PADDING = 4;
    private static final int MIN_FONT_SIZE = 11;
    private static final float DIMMED_ALPHA = 0.3f;

    private static final Color HATCH_BACKGROUND = new Color(225, 225, 225);
    private static final Color HATCH_LINE = new Color(185, 185, 185);
    private static final Color HATCH_TEXT = new Color(70, 70, 70);
    private static final Color LABEL_COLOR = Color.WHITE;
    private static final Color HIGHLIGHT_COLOR = new Color(255, 160, 0);
    private static final int HIGHLIGHT_ARC = 12;
    private static final float HIGHLIGHT_STROKE = 3f;
    private static final int BADGE_INSET = 4;
    private static final float BADGE_FONT_SIZE = 9f;

    private final String label;
    private final Color color;
    private boolean dimmed = false;
    private boolean highlighted = false;
    private String badge;
    private int fixedFontSize = 0;

    public CpuBlock(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public static CpuBlock hatched(String label) {
        return new CpuBlock(label, null);
    }

    public void setDimmed(boolean dimmed) {
        this.dimmed = dimmed;
    }

    public String getLabel() {
        return label;
    }

    public void setFontSize(int fontSize) {
        this.fixedFontSize = fontSize;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
    }

    public boolean isHighlighted() {
        return highlighted;
    }

    public void paint(Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = createGraphics(g);
        fill(g2, x, y, width, height);
        drawLabel(g2, x, y, width, height);
        if (badge != null) drawBadge(g2, x, y);
        if (highlighted) drawHighlight(g2, x, y, width, height);
        g2.dispose();
    }

    private void drawBadge(Graphics2D g2, int x, int y) {
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, BADGE_FONT_SIZE));
        g2.setColor(color != null ? LABEL_COLOR : HATCH_TEXT);
        g2.drawString(badge, x + BADGE_INSET, y + BADGE_INSET + g2.getFontMetrics().getAscent() - 2);
    }

    private void drawHighlight(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(HIGHLIGHT_COLOR);
        g2.setStroke(new BasicStroke(HIGHLIGHT_STROKE));
        g2.drawRoundRect(x - 1, y - 1, width + 2, height + 2, HIGHLIGHT_ARC, HIGHLIGHT_ARC);
    }

    public void paintFill(Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = createGraphics(g);
        fill(g2, x, y, width, height);
        g2.dispose();
    }

    private Graphics2D createGraphics(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (dimmed) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, DIMMED_ALPHA));
        }
        return g2;
    }

    private void fill(Graphics2D g2, int x, int y, int width, int height) {
        g2.setPaint(color != null ? color : createHatch());
        g2.fillRoundRect(x, y, width, height, ARC, ARC);
    }

    private void drawLabel(Graphics2D g2, int x, int y, int width, int height) {
        int fontSize = (fixedFontSize > 0) ? fixedFontSize : Math.max(MIN_FONT_SIZE, height / 3);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, (float) fontSize));
        while (fixedFontSize == 0 && fontSize > MIN_FONT_SIZE && g2.getFontMetrics().getStringBounds(label, g2).getWidth() + LABEL_PADDING * 2 > width) {
            fontSize--;
            g2.setFont(g2.getFont().deriveFont((float) fontSize));
        }
        FontMetrics metrics = g2.getFontMetrics();
        Rectangle2D bounds = metrics.getStringBounds(label, g2);
        if (bounds.getWidth() + LABEL_PADDING * 2 > width || bounds.getHeight() > height) return;

        g2.setColor(color != null ? LABEL_COLOR : HATCH_TEXT);
        int textX = x + (width - (int) bounds.getWidth()) / 2;
        int textY = y + (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(label, textX, textY);
    }

    private static Paint createHatch() {
        BufferedImage tile = new BufferedImage(HATCH_SIZE, HATCH_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = tile.createGraphics();
        g2.setColor(HATCH_BACKGROUND);
        g2.fillRect(0, 0, HATCH_SIZE, HATCH_SIZE);
        g2.setColor(HATCH_LINE);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(-1, HATCH_SIZE + 1, HATCH_SIZE + 1, -1);
        g2.drawLine(-1, 1, 1, -1);
        g2.drawLine(HATCH_SIZE - 1, HATCH_SIZE + 1, HATCH_SIZE + 1, HATCH_SIZE - 1);
        g2.dispose();
        return new TexturePaint(tile, new Rectangle(0, 0, HATCH_SIZE, HATCH_SIZE));
    }
}
