package mlp;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Generator grafik perbandingan hyperparameter Multilayer Perceptron WEKA (Java2D PNG):
 * Panel 1: Variasi Learning Rate (-L)
 * Panel 2: Variasi Momentum (-M)
 * Panel 3: Variasi Epoch (-N)
 */
public class WekaMlpChartPlotter {

    public static class ExperimentPoint {
        public final String paramLabel;
        public final double accuracy;
        public final double rmse;

        public ExperimentPoint(String paramLabel, double accuracy, double rmse) {
            this.paramLabel = paramLabel;
            this.accuracy = accuracy;
            this.rmse = rmse;
        }
    }

    public static void saveHyperparameterChart(
            String outputPath,
            List<ExperimentPoint> lrResults,
            List<ExperimentPoint> momentumResults,
            List<ExperimentPoint> epochResults) throws IOException {

        int width = 1360;
        int height = 520;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(248, 250, 252));
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        g.drawString("Tugas 9 - Pengaruh Learning Rate, Momentum, dan Epoch WEKA MLP (UCI German Credit 1.000 Data)", 28, 34);

        drawPanel(g, 30, 56, 415, 430, "1. Variasi Learning Rate (-L)", "Learning Rate", lrResults, new Color(37, 99, 235));
        drawPanel(g, 472, 56, 415, 430, "2. Variasi Momentum (-M)", "Momentum", momentumResults, new Color(22, 163, 74));
        drawPanel(g, 914, 56, 415, 430, "3. Variasi Epoch (-N)", "Epoch", epochResults, new Color(217, 119, 6));

        g.dispose();
        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }
        ImageIO.write(img, "png", outFile);
    }

    private static void drawPanel(
            Graphics2D g, int x, int y, int w, int h,
            String title, String xAxisTitle,
            List<ExperimentPoint> points, Color lineColor) {

        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(x, y, w, h, 12, 12);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString(title, x + 16, y + 26);

        int px = x + 52;
        int py = y + 48;
        int pw = w - 74;
        int ph = h - 105;

        double minAcc = 65.0;
        double maxAcc = 82.0;
        for (ExperimentPoint pt : points) {
            minAcc = Math.min(minAcc, Math.floor(pt.accuracy - 2.0));
            maxAcc = Math.max(maxAcc, Math.ceil(pt.accuracy + 2.0));
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int ticksY = 5;
        for (int i = 0; i <= ticksY; i++) {
            double val = minAcc + (maxAcc - minAcc) * i / ticksY;
            int gy = py + ph - (int) ((val - minAcc) / (maxAcc - minAcc) * ph);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(px, gy, px + pw, gy);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("%.0f%%", val), px - 36, gy + 4);
        }

        g.setColor(new Color(51, 65, 85));
        g.drawRect(px, py, pw, ph);

        int n = points.size();
        g.setStroke(new BasicStroke(2.4f));
        for (int i = 0; i < n; i++) {
            ExperimentPoint pt = points.get(i);
            int cx = px + (n == 1 ? pw / 2 : (int) ((double) i / (n - 1) * pw));
            int cy = py + ph - (int) ((pt.accuracy - minAcc) / (maxAcc - minAcc) * ph);

            g.setColor(new Color(241, 245, 249));
            g.drawLine(cx, py, cx, py + ph);

            if (i > 0) {
                ExperimentPoint prev = points.get(i - 1);
                int prevX = px + (int) ((double) (i - 1) / (n - 1) * pw);
                int prevY = py + ph - (int) ((prev.accuracy - minAcc) / (maxAcc - minAcc) * ph);
                g.setColor(lineColor);
                g.draw(new Line2D.Double(prevX, prevY, cx, cy));
            }

            g.setColor(lineColor);
            g.fill(new Ellipse2D.Double(cx - 4.5, cy - 4.5, 9, 9));

            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            String valLbl = String.format("%.2f%%", pt.accuracy);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(valLbl, cx - fm.stringWidth(valLbl) / 2, cy - 9);

            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.setColor(new Color(71, 85, 105));
            FontMetrics fmX = g.getFontMetrics();
            g.drawString(pt.paramLabel, cx - fmX.stringWidth(pt.paramLabel) / 2, py + ph + 18);
        }

        g.setStroke(new BasicStroke(1.0f));
        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fmAxis = g.getFontMetrics();
        g.drawString(xAxisTitle + " (Akurasi 10-Fold CV)", px + (pw - fmAxis.stringWidth(xAxisTitle + " (Akurasi 10-Fold CV)")) / 2, py + ph + 40);
    }
}
