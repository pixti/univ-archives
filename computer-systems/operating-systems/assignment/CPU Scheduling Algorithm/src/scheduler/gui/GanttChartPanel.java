package scheduler.gui;

import scheduler.model.GanttSegment;
import scheduler.model.ScheduleResult;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseEvent;

/**
 * 간트차트를 막대 그래프로 그리는 패널. 시간이 길면 가로 스크롤된다.
 */
public class GanttChartPanel extends JPanel implements Scrollable {

    /** 프로세스별 색상 (입력 순서 기준) */
    static final Color[] PALETTE = {
            new Color(0x4E79A7), new Color(0xF28E2B), new Color(0x59A14F),
            new Color(0xE15759), new Color(0x9C6ADE), new Color(0x76B7B2),
    };
    private static final Color IDLE_COLOR = new Color(0xD0D0D0);

    private static final int MARGIN_X = 20;
    private static final int MARGIN_TOP = 12;
    private static final int BAR_HEIGHT = 44;
    private static final int MIN_UNIT = 9;     // 단위 시간당 최소 픽셀

    private ScheduleResult result;

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setToolTipText("");
    }

    public void setResult(ScheduleResult result) {
        this.result = result;
        revalidate();
        repaint();
    }

    public static Color colorOf(int order) {
        return PALETTE[order % PALETTE.length];
    }

    private int totalTime() {
        return result == null ? 0 : result.endTime() - result.startTime();
    }

    private double unitWidth() {
        int total = totalTime();
        if (total == 0) {
            return MIN_UNIT;
        }
        return Math.max(MIN_UNIT, (getWidth() - 2.0 * MARGIN_X) / total);
    }

    private int xOf(int time) {
        return MARGIN_X + (int) Math.round((time - result.startTime()) * unitWidth());
    }

    @Override
    public Dimension getPreferredSize() {
        int width = MARGIN_X * 2 + totalTime() * MIN_UNIT;
        int labelHeight = getFontMetrics(getFont()).getHeight();
        return new Dimension(Math.max(width, 300), MARGIN_TOP + BAR_HEIGHT + labelHeight + 14);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (result == null || result.gantt().isEmpty()) {
            g.setColor(Color.GRAY);
            g.drawString("Select an algorithm and press [Run] (알고리즘을 선택하고 [실행]을 누르세요)", MARGIN_X, MARGIN_TOP + BAR_HEIGHT / 2);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Font nameFont = getFont().deriveFont(Font.BOLD);
        Font timeFont = getFont().deriveFont(getFont().getSize2D() - 1);

        for (GanttSegment s : result.gantt()) {
            int x1 = xOf(s.start());
            int x2 = xOf(s.end());
            if (s.isIdle()) {
                g2.setColor(IDLE_COLOR);
                g2.fillRect(x1, MARGIN_TOP, x2 - x1, BAR_HEIGHT);
                g2.setColor(Color.GRAY);
                Shape oldClip = g2.getClip();
                g2.clipRect(x1, MARGIN_TOP, x2 - x1, BAR_HEIGHT);
                for (int hx = x1 - BAR_HEIGHT; hx < x2; hx += 8) {   // 빗금
                    g2.drawLine(hx, MARGIN_TOP + BAR_HEIGHT, hx + BAR_HEIGHT, MARGIN_TOP);
                }
                g2.setClip(oldClip);
            } else {
                g2.setColor(colorOf(s.process().order()));
                g2.fillRect(x1, MARGIN_TOP, x2 - x1, BAR_HEIGHT);
            }
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(x1, MARGIN_TOP, x2 - x1, BAR_HEIGHT);

            g2.setFont(nameFont);
            FontMetrics fm = g2.getFontMetrics();
            String label = s.label();
            if (fm.stringWidth(label) + 4 <= x2 - x1) {
                g2.setColor(s.isIdle() ? Color.DARK_GRAY : Color.WHITE);
                g2.drawString(label, x1 + (x2 - x1 - fm.stringWidth(label)) / 2,
                        MARGIN_TOP + (BAR_HEIGHT + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        // 시간 눈금: 겹치는 라벨은 생략하되 마지막 종료 시각은 항상 표시
        g2.setFont(timeFont);
        g2.setColor(Color.BLACK);
        FontMetrics fm = g2.getFontMetrics();
        int baseline = MARGIN_TOP + BAR_HEIGHT + fm.getAscent() + 4;
        int lastRight = Integer.MIN_VALUE;
        int count = result.gantt().size();
        for (int i = 0; i <= count; i++) {
            int t = i < count ? result.gantt().get(i).start() : result.endTime();
            String text = String.valueOf(t);
            int x = xOf(t) - fm.stringWidth(text) / 2;
            boolean isLast = i == count;
            if (x > lastRight + 3 || isLast) {
                g2.drawLine(xOf(t), MARGIN_TOP + BAR_HEIGHT, xOf(t), MARGIN_TOP + BAR_HEIGHT + 3);
                g2.drawString(text, x, baseline);
                lastRight = x + fm.stringWidth(text);
            }
        }
        g2.dispose();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (result == null) {
            return null;
        }
        for (GanttSegment s : result.gantt()) {
            if (e.getX() >= xOf(s.start()) && e.getX() < xOf(s.end())
                    && e.getY() >= MARGIN_TOP && e.getY() <= MARGIN_TOP + BAR_HEIGHT) {
                return s.label() + " : " + s.start() + " ~ " + s.end() + " (" + s.length() + ")";
            }
        }
        return null;
    }

    // ---- Scrollable: 창이 충분히 넓으면 폭에 맞춰 늘리고, 좁으면 가로 스크롤 ----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return MIN_UNIT * 2;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.HORIZONTAL ? visibleRect.width : visibleRect.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() == null || getParent().getWidth() >= getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return true;
    }
}
