import javax.swing.*;
import java.awt.*;

/**
 * Person 3 - Statistics Panel.
 * Bar chart of how often each dice sum (2-12) has come up,
 * compared with the theoretical probability of that sum.
 *
 *  - Bars        : actual share of rolls (%) for each sum
 *  - Gold marks  : expected share (%) = ways / 36
 */
public class SumChartPanel extends JPanel {

    private static final Color BAR = new Color(52, 152, 219);
    private static final Color BAR_LAST = new Color(46, 204, 113);
    private static final Color EXPECTED = new Color(235, 190, 80);
    private static final Color TEXT_GRAY = new Color(170, 182, 195);
    private static final Color GRID = new Color(60, 72, 88);

    private final int[] counts = new int[13]; // index = sum (2..12)
    private int total = 0;
    private int lastSum = 0;

    public SumChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(226, 150));
        setToolTipText("Bars: actual % of rolls. Gold lines: expected % (ways / 36).");
    }

    /** Call once after every roll. */
    public void recordSum(int sum) {
        if (sum < 2 || sum > 12) {
            return;
        }
        counts[sum]++;
        total++;
        lastSum = sum;
        repaint();
    }

    /** Number of ways two dice can make this sum (out of 36). */
    public static int waysToRoll(int sum) {
        return 6 - Math.abs(7 - sum);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(TEXT_GRAY);
        g2.drawString("Sum Distribution (" + total + " rolls)", 2, 12);

        int left = 4;
        int top = 22;
        int bottom = h - 16;
        int chartH = bottom - top;
        int slot = (w - left * 2) / 11;
        int barW = Math.max(4, slot - 5);

        // Scale: the tallest value (actual or expected) fills the chart
        double maxPct = 6 / 36.0 * 100;
        for (int s = 2; s <= 12; s++) {
            if (total > 0) {
                maxPct = Math.max(maxPct, counts[s] * 100.0 / total);
            }
        }

        g2.setColor(GRID);
        g2.drawLine(left, bottom, w - left, bottom);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fm = g2.getFontMetrics();

        for (int s = 2; s <= 12; s++) {
            int x = left + (s - 2) * slot + (slot - barW) / 2;

            // actual bar
            if (total > 0 && counts[s] > 0) {
                double pct = counts[s] * 100.0 / total;
                int barH = (int) Math.round(pct / maxPct * chartH);
                g2.setColor(s == lastSum ? BAR_LAST : BAR);
                g2.fillRoundRect(x, bottom - barH, barW, barH, 4, 4);
            }

            // expected marker
            double expPct = waysToRoll(s) / 36.0 * 100;
            int expY = bottom - (int) Math.round(expPct / maxPct * chartH);
            g2.setColor(EXPECTED);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x - 1, expY, x + barW + 1, expY);

            // label
            String label = String.valueOf(s);
            g2.setColor(s == lastSum ? BAR_LAST : TEXT_GRAY);
            g2.drawString(label, x + (barW - fm.stringWidth(label)) / 2, h - 3);
        }

        g2.dispose();
    }
}
