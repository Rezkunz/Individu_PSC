package nn.backprop;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import javax.imageio.ImageIO;

/**
 * Tugas 11 (Tugas 2 di Papan):
 * Implementasi algoritma Backpropagation (arsitektur 2-6-1 Sigmoid) dari nol
 * pada dataset non-linear 1.000 baris (data/backprop_xor_1000.csv),
 * menguji variasi Learning Rate (0.005, 0.015, 0.05, 0.15, 0.30),
 * serta memplot grafik penurunan MSE Error per Epoch.
 */
public class BackpropagationApp {

    public static class BackpropResult {
        public final double learningRate;
        public final List<Double> mseHistory;
        public final double accuracy;
        public final int correctCount;
        public final int epochBelow002;

        BackpropResult(double lr, List<Double> hist, double acc, int correct, int epConv) {
            this.learningRate = lr;
            this.mseHistory = hist;
            this.accuracy = acc;
            this.correctCount = correct;
            this.epochBelow002 = epConv;
        }
    }

    private static double sigmoid(double z) {
        return 1.0 / (1.0 + Math.exp(-z));
    }

    private static double sigmoidDerivFromActivation(double a) {
        return a * (1.0 - a);
    }

    public static BackpropResult trainBackprop1000(double[][] X, double[] T, double lr, int epochs) {
        Random rng = new Random(2026);
        int inSize = 2;
        int hidSize = 6;
        double[][] wIH = new double[inSize][hidSize];
        double[] bH = new double[hidSize];
        double[] wHO = new double[hidSize];
        double bO = 0.10;

        for (int j = 0; j < hidSize; j++) {
            for (int i = 0; i < inSize; i++) {
                wIH[i][j] = (rng.nextDouble() - 0.5) * 2.4;
            }
            bH[j] = (rng.nextDouble() - 0.5) * 0.6;
            wHO[j] = (rng.nextDouble() - 0.5) * 2.4;
        }

        List<Double> mseHistory = new ArrayList<>(epochs);
        double[] aH = new double[hidSize];
        int epochReached002 = -1;

        for (int ep = 1; ep <= epochs; ep++) {
            double totalSqError = 0.0;

            for (int p = 0; p < X.length; p++) {
                double[] x = X[p];
                double target = T[p];

                for (int j = 0; j < hidSize; j++) {
                    double netH = bH[j] + x[0] * wIH[0][j] + x[1] * wIH[1][j];
                    aH[j] = sigmoid(netH);
                }
                double netO = bO;
                for (int j = 0; j < hidSize; j++) {
                    netO += aH[j] * wHO[j];
                }
                double y = sigmoid(netO);

                double error = target - y;
                totalSqError += error * error;

                double deltaOut = error * sigmoidDerivFromActivation(y);
                double[] deltaHid = new double[hidSize];
                for (int j = 0; j < hidSize; j++) {
                    deltaHid[j] = (deltaOut * wHO[j]) * sigmoidDerivFromActivation(aH[j]);
                }

                for (int j = 0; j < hidSize; j++) {
                    wHO[j] += lr * deltaOut * aH[j];
                    bH[j] += lr * deltaHid[j];
                    wIH[0][j] += lr * deltaHid[j] * x[0];
                    wIH[1][j] += lr * deltaHid[j] * x[1];
                }
                bO += lr * deltaOut;
            }

            double mse = totalSqError / X.length;
            mseHistory.add(mse);
            if (epochReached002 == -1 && mse <= 0.02) {
                epochReached002 = ep;
            }
        }

        int correct = 0;
        for (int p = 0; p < X.length; p++) {
            double netO = bO;
            for (int j = 0; j < hidSize; j++) {
                double netH = bH[j] + X[p][0] * wIH[0][j] + X[p][1] * wIH[1][j];
                netO += sigmoid(netH) * wHO[j];
            }
            int pred = sigmoid(netO) >= 0.5 ? 1 : 0;
            if (pred == (int) Math.round(T[p])) {
                correct++;
            }
        }

        return new BackpropResult(lr, mseHistory, 100.0 * correct / X.length, correct, epochReached002);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  TUGAS 11 - BACKPROPAGATION & LEARNING RATE (DATASET 1.000 BARIS NON-LINEAR)");
        System.out.println("====================================================================================");

        String csvPath = "data/backprop_xor_1000.csv";
        List<double[]> xList = new ArrayList<>();
        List<Double> tList = new ArrayList<>();
        try (Scanner sc = new Scanner(new File(csvPath), "UTF-8")) {
            sc.nextLine();
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                xList.add(new double[]{Double.parseDouble(p[0]), Double.parseDouble(p[1])});
                tList.add(Double.parseDouble(p[2]));
            }
        }
        double[][] X = xList.toArray(new double[0][]);
        double[] T = new double[tList.size()];
        for (int i = 0; i < T.length; i++) T[i] = tList.get(i);
        System.out.println("Dataset dimuat: " + csvPath + " (" + X.length + " baris data)");

        double[] learningRates = {0.005, 0.015, 0.05, 0.15, 0.30};
        int epochs = 100;
        Map<String, BackpropResult> results = new LinkedHashMap<>();

        for (double lr : learningRates) {
            BackpropResult res = trainBackprop1000(X, T, lr, epochs);
            results.put(String.format("LR = %.3f", lr), res);
        }

        System.out.println("\nRingkasan Konvergensi Backpropagation pada 1.000 Data (" + epochs + " Epoch):");
        System.out.println("  +------------+------------+------------------+---------------------------+");
        System.out.println("  | Learn Rate | MSE Akhir  | Epoch (MSE<=0.02)| Akurasi Klasifikasi       |");
        System.out.println("  +------------+------------+------------------+---------------------------+");
        for (BackpropResult r : results.values()) {
            double finalMse = r.mseHistory.get(r.mseHistory.size() - 1);
            String epStr = r.epochBelow002 > 0 ? ("Epoch " + r.epochBelow002) : "Belum (<0.02)";
            System.out.printf("  |   %6.3f   | %10.6f | %-16s | %6.2f%% (%4d/1000 benar) |%n",
                    r.learningRate, finalMse, epStr, r.accuracy, r.correctCount);
        }
        System.out.println("  +------------+------------+------------------+---------------------------+");

        String outPng = "output/backprop_lr_error_plot.png";
        saveChart(outPng, results, epochs);
        System.out.println("\n[Output Grafik] Disimpan ke: " + outPng);
    }

    private static void saveChart(
            String outPath, Map<String, BackpropResult> results, int epochs) throws Exception {

        int width = 1660;
        int height = 1200;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(248, 250, 252));
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 27));
        g.drawString("Tugas 11 - Backpropagation Neural Network (2-6-1) pada Dataset 1.000 Baris", 48, 52);

        int p1x = 48, p1y = 80, p1w = 1564, p1h = 620;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p1x, p1y, p1w, p1h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p1x, p1y, p1w, p1h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString("A. Kurva Konvergensi MSE Error Backpropagation (1.000 Baris Data, 5 Nilai Learning Rate)", p1x + 28, p1y + 38);

        int gx = p1x + 90, gy = p1y + 64, gw = p1w - 370, gh = p1h - 130;
        double maxY = 0.28;
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        for (int t = 0; t <= 4; t++) {
            double val = maxY * t / 4.0;
            int yy = gy + gh - (int) (val / maxY * gh);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(gx, yy, gx + gw, yy);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("%.2f", val), gx - 50, yy + 5);
        }
        for (int ep = 0; ep <= epochs; ep += 20) {
            int xx = gx + (int) ((double) ep / epochs * gw);
            g.setColor(new Color(241, 245, 249));
            g.drawLine(xx, gy, xx, gy + gh);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.valueOf(ep), xx - 10, gy + gh + 26);
        }
        g.setColor(new Color(51, 65, 85));
        g.drawRect(gx, gy, gw, gh);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Epoch Pelatihan (1.000 Baris Data / Epoch)", gx + gw / 2 - 140, gy + gh + 52);

        Color[] colors = {
            new Color(220, 38, 38),
            new Color(234, 88, 12),
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(147, 51, 234)
        };

        int idx = 0;
        for (Map.Entry<String, BackpropResult> e : results.entrySet()) {
            Color c = colors[idx % colors.length];
            List<Double> hist = e.getValue().mseHistory;
            g.setColor(c);
            g.setStroke(new BasicStroke(3.2f));
            for (int i = 1; i < hist.size(); i++) {
                double v0 = Math.min(maxY, hist.get(i - 1));
                double v1 = Math.min(maxY, hist.get(i));
                double x0 = gx + (double) (i - 1) / (epochs - 1) * gw;
                double y0 = gy + gh - (v0 / maxY) * gh;
                double x1 = gx + (double) i / (epochs - 1) * gw;
                double y1 = gy + gh - (v1 / maxY) * gh;
                g.draw(new Line2D.Double(x0, y0, x1, y1));
            }
            int lx = gx + gw + 26;
            int ly = gy + 36 + idx * 60;
            g.fillRoundRect(lx, ly - 10, 26, 8, 4, 4);
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font("SansSerif", Font.BOLD, 17));
            g.drawString(e.getKey(), lx + 36, ly - 1);
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("MSE Akhir: %.5f", hist.get(hist.size() - 1)), lx + 36, ly + 20);
            idx++;
        }
        g.setStroke(new BasicStroke(1.0f));

        int p2x = 48, p2y = 726, p2w = 1564, p2h = 430;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p2x, p2y, p2w, p2h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p2x, p2y, p2w, p2h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString("B. Tabel Evaluasi MSE Akhir & Akurasi Klasifikasi (1.000 Baris Data Non-Linear)", p2x + 28, p2y + 38);

        int tx = p2x + 36, ty = p2y + 64;
        int[] colW = {230, 250, 290, 380, 340};
        String[] headers = {"Learning Rate", "MSE Akhir", "Capai MSE <= 0.02", "Akurasi pada 1.000 Data", "Interpretasi Konvergensi"};
        int rowH = 54;

        g.setColor(new Color(241, 245, 249));
        g.fillRect(tx, ty, 1490, rowH);
        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        int curX = tx;
        for (int c = 0; c < headers.length; c++) {
            g.drawRect(curX, ty, colW[c], rowH);
            g.drawString(headers[c], curX + 14, ty + 33);
            curX += colW[c];
        }

        int rIdx = 0;
        for (BackpropResult r : results.values()) {
            int ry = ty + (rIdx + 1) * rowH;
            double finalMse = r.mseHistory.get(r.mseHistory.size() - 1);

            curX = tx;
            for (int c = 0; c < colW.length; c++) {
                g.setColor(rIdx % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                if (c == 1 && finalMse < 0.01) {
                    g.setColor(new Color(220, 252, 231));
                }
                g.fillRect(curX, ry, colW[c], rowH);
                g.setColor(new Color(203, 213, 225));
                g.drawRect(curX, ry, colW[c], rowH);

                if (c == 0) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 17));
                    g.setColor(colors[rIdx % colors.length]);
                    g.drawString(String.format("LR = %.3f", r.learningRate), curX + 14, ry + 33);
                } else if (c == 1) {
                    g.setFont(new Font("Monospaced", Font.BOLD, 17));
                    g.setColor(finalMse < 0.02 ? new Color(21, 128, 61) : new Color(185, 28, 28));
                    g.drawString(String.format("%.6f", finalMse), curX + 14, ry + 33);
                } else if (c == 2) {
                    g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                    g.setColor(new Color(30, 41, 59));
                    g.drawString(r.epochBelow002 > 0 ? ("Epoch ke-" + r.epochBelow002) : "Belum tercapai", curX + 14, ry + 33);
                } else if (c == 3) {
                    g.setFont(new Font("Monospaced", Font.BOLD, 16));
                    g.setColor(r.accuracy >= 95.0 ? new Color(21, 128, 61) : new Color(30, 41, 59));
                    g.drawString(String.format("%.2f%% (%d/1000 benar)", r.accuracy, r.correctCount), curX + 14, ry + 33);
                } else {
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    String note = finalMse > 0.05 ? "Terlalu lambat (underfit)"
                            : (r.epochBelow002 < 35 ? "Konvergensi sangat cepat" : "Konvergen stabil");
                    g.setColor(finalMse > 0.05 ? new Color(185, 28, 28) : new Color(21, 128, 61));
                    g.drawString(note, curX + 14, ry + 33);
                }
                curX += colW[c];
            }
            rIdx++;
        }

        g.dispose();
        File f = new File(outPath);
        if (f.getParentFile() != null && !f.getParentFile().exists()) {
            f.getParentFile().mkdirs();
        }
        ImageIO.write(img, "png", f);
    }
}
