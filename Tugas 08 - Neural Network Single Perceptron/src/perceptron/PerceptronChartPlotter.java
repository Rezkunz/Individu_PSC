package perceptron;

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
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Generator visualisasi PNG menggunakan Java2D:
 * Panel kiri  : Grafik jumlah error (misclassified samples) per epoch.
 * Panel kanan : Garis pemisah linear (Decision Boundary) pada dataset 2D.
 */
public class PerceptronChartPlotter {

    public static void saveSummaryChart(
            String outputPath,
            Map<String, List<Integer>> errorHistories,
            double[][] points2D,
            int[] labels2D,
            double[] weights2D,
            double bias2D) throws IOException {

        int width = 1280;
        int height = 560;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(248, 250, 252));
        g.fillRect(0, 0, width, height);

        // Judul utama
        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Tugas 8 - Evaluasi Single Layer Perceptron (Error per Epoch & Decision Boundary)", 36, 36);

        drawErrorPanel(g, 40, 60, 570, 455, errorHistories);
        drawBoundaryPanel(g, 660, 60, 580, 455, points2D, labels2D, weights2D, bias2D);

        g.dispose();
        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }
        ImageIO.write(img, "png", outFile);
    }

    private static void drawErrorPanel(
            Graphics2D g, int x, int y, int w, int h, Map<String, List<Integer>> seriesMap) {

        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(x, y, w, h, 12, 12);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString("A. Konvergensi Error per Epoch", x + 20, y + 28);

        int px = x + 60;
        int py = y + 50;
        int pw = w - 85;
        int ph = h - 105;

        int maxEpoch = 1;
        int maxErr = 1;
        for (List<Integer> hist : seriesMap.values()) {
            maxEpoch = Math.max(maxEpoch, hist.size());
            for (int e : hist) {
                maxErr = Math.max(maxErr, e);
            }
        }

        // Grid garis horizontal
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int e = 0; e <= maxErr; e++) {
            int gy = py + ph - (int) ((double) e / maxErr * ph);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(px, gy, px + pw, gy);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.valueOf(e), px - 22, gy + 4);
        }

        int stepX = Math.max(1, maxEpoch / 8);
        for (int ep = 1; ep <= maxEpoch; ep += stepX) {
            int gx = px + (int) ((double) (ep - 1) / Math.max(1, maxEpoch - 1) * pw);
            g.setColor(new Color(241, 245, 249));
            g.drawLine(gx, py, gx, py + ph);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.valueOf(ep), gx - 4, py + ph + 18);
        }

        g.setColor(new Color(51, 65, 85));
        g.drawRect(px, py, pw, ph);
        g.drawString("Epoch", px + pw / 2 - 15, py + ph + 38);

        Color[] palette = {
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(217, 119, 6),
            new Color(147, 51, 234),
            new Color(220, 38, 38)
        };

        int idx = 0;
        int legendX = px + 10;
        int legendY = py + 14;
        for (Map.Entry<String, List<Integer>> entry : seriesMap.entrySet()) {
            Color c = palette[idx % palette.length];
            List<Integer> hist = entry.getValue();
            g.setColor(c);
            g.setStroke(new BasicStroke(2.3f));

            for (int i = 0; i < hist.size(); i++) {
                int cx = px + (int) ((double) i / Math.max(1, maxEpoch - 1) * pw);
                int cy = py + ph - (int) ((double) hist.get(i) / maxErr * ph);
                g.fill(new Ellipse2D.Double(cx - 3, cy - 3, 6, 6));
                if (i > 0) {
                    int prevX = px + (int) ((double) (i - 1) / Math.max(1, maxEpoch - 1) * pw);
                    int prevY = py + ph - (int) ((double) hist.get(i - 1) / maxErr * ph);
                    g.draw(new Line2D.Double(prevX, prevY, cx, cy));
                }
            }

            // Legend box di pojok kanan atas panel
            int lx = px + pw - 175;
            int ly = legendY + idx * 18;
            g.fillRect(lx, ly - 8, 14, 4);
            g.setColor(new Color(30, 41, 59));
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(entry.getKey(), lx + 20, ly - 2);
            idx++;
        }
        g.setStroke(new BasicStroke(1.0f));
    }

    private static void drawBoundaryPanel(
            Graphics2D g,
            int x, int y, int w, int h,
            double[][] points, int[] labels,
            double[] weights, double bias) {

        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(x, y, w, h, 12, 12);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString("B. Decision Boundary Dataset 1.000 Mahasiswa (x1, x2 in [0,1])", x + 20, y + 28);

        int px = x + 60;
        int py = y + 50;
        int pw = w - 90;
        int ph = h - 105;

        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int tick = 0; tick <= 5; tick++) {
            double val = tick * 0.2;
            int gx = px + (int) (val * pw);
            int gy = py + ph - (int) (val * ph);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(gx, py, gx, py + ph);
            g.drawLine(px, gy, px + pw, gy);

            g.setColor(new Color(71, 85, 105));
            String lbl = String.format("%.1f", val);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, gx - fm.stringWidth(lbl) / 2, py + ph + 18);
            g.drawString(lbl, px - 28, gy + 4);
        }

        g.setColor(new Color(51, 65, 85));
        g.drawRect(px, py, pw, ph);
        g.drawString("x1 (Skor Jam Belajar Ternormalisasi)", px + pw / 2 - 90, py + ph + 38);

        // Gambar garis Decision Boundary: w1*x1 + w2*x2 + b = 0 -> x2 = -(w1*x1 + b) / w2
        if (Math.abs(weights[1]) > 1e-9) {
            g.setClip(px, py, pw, ph);
            double x1Start = 0.0;
            double x2Start = -(weights[0] * x1Start + bias) / weights[1];
            double x1End = 1.0;
            double x2End = -(weights[0] * x1End + bias) / weights[1];

            double sx1 = px + x1Start * pw;
            double sy1 = py + ph - x2Start * ph;
            double sx2 = px + x1End * pw;
            double sy2 = py + ph - x2End * ph;

            g.setColor(new Color(15, 23, 42));
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10.0f, new float[]{8.0f, 6.0f}, 0.0f));
            g.draw(new Line2D.Double(sx1, sy1, sx2, sy2));
            g.setClip(null);
            g.setStroke(new BasicStroke(1.0f));
        }

        // Plot titik data Kelas 0 (Merah) dan Kelas 1 (Hijau) - mendukung 1.000 titik
        double rDot = points.length > 100 ? 3.2 : 6.0;
        for (int i = 0; i < points.length; i++) {
            double cx = px + points[i][0] * pw;
            double cy = py + ph - points[i][1] * ph;
            if (labels[i] == 1) {
                g.setColor(new Color(22, 163, 74, 175));
                g.fill(new Ellipse2D.Double(cx - rDot, cy - rDot, rDot * 2, rDot * 2));
            } else {
                g.setColor(new Color(220, 38, 38, 175));
                g.fill(new Ellipse2D.Double(cx - rDot, cy - rDot, rDot * 2, rDot * 2));
            }
        }

        // Legend dengan kotak latar putih semi-transparan agar tidak tertutup 1.000 titik
        int lx = px + 10;
        int ly = py + 18;
        g.setColor(new Color(255, 255, 255, 232));
        g.fillRoundRect(lx - 6, ly - 13, 255, 58, 8, 8);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(lx - 6, ly - 13, 255, 58, 8, 8);

        g.setColor(new Color(22, 163, 74));
        g.fillOval(lx, ly - 8, 10, 10);
        g.setColor(new Color(30, 41, 59));
        g.drawString("Kelas 1 (Lulus - 500 data)", lx + 16, ly + 1);

        g.setColor(new Color(220, 38, 38));
        g.fillOval(lx, ly + 10, 10, 10);
        g.setColor(new Color(30, 41, 59));
        g.drawString("Kelas 0 (Tidak Lulus - 500 data)", lx + 16, ly + 19);

        g.setColor(new Color(15, 23, 42));
        g.drawString(String.format("Garis: %.2f*x1 + %.2f*x2 + (%.2f) = 0",
                weights[0], weights[1], bias), lx, ly + 38);
    }
}
