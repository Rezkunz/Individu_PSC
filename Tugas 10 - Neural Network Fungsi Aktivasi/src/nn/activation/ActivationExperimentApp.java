package nn.activation;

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
 * Tugas 10 (Tugas 1 di Papan):
 * Membandingkan 6 Fungsi Aktivasi (Sigmoid, Tanh, ReLU, Leaky ReLU, ELU, Linear)
 * pada dataset non-linear 1.000 baris (data/pola_nonlinear_1000.csv)
 * dengan variasi Learning Rate (0.01, 0.05, 0.10, 0.25) serta memplot grafik MSE Error.
 */
public class ActivationExperimentApp {

    public enum Activation {
        SIGMOID("Sigmoid"),
        TANH("Tanh"),
        RELU("ReLU"),
        LEAKY_RELU("Leaky ReLU"),
        ELU("ELU"),
        LINEAR("Linear");

        public final String label;
        Activation(String label) { this.label = label; }

        public double forward(double z) {
            switch (this) {
                case SIGMOID:
                    return 1.0 / (1.0 + Math.exp(-clamp(z, -30, 30)));
                case TANH:
                    return Math.tanh(clamp(z, -20, 20));
                case RELU:
                    return Math.max(0.0, z);
                case LEAKY_RELU:
                    return z >= 0.0 ? z : 0.05 * z;
                case ELU:
                    return z >= 0.0 ? z : 0.5 * (Math.exp(clamp(z, -20, 0)) - 1.0);
                case LINEAR:
                default:
                    return clamp(z, -5.0, 5.0);
            }
        }

        public double derivativeFromZ(double z) {
            switch (this) {
                case SIGMOID: {
                    double s = forward(z);
                    return s * (1.0 - s);
                }
                case TANH: {
                    double t = Math.tanh(clamp(z, -20, 20));
                    return 1.0 - t * t;
                }
                case RELU:
                    return z > 0.0 ? 1.0 : 0.0;
                case LEAKY_RELU:
                    return z >= 0.0 ? 1.0 : 0.05;
                case ELU:
                    return z >= 0.0 ? 1.0 : 0.5 * Math.exp(clamp(z, -20, 0));
                case LINEAR:
                default:
                    return (z >= -5.0 && z <= 5.0) ? 1.0 : 0.0;
            }
        }

        private static double clamp(double v, double lo, double hi) {
            return Math.max(lo, Math.min(hi, v));
        }
    }

    static class TrainOutcome {
        final List<Double> mseHistory;
        final double accuracy;

        TrainOutcome(List<Double> hist, double acc) {
            this.mseHistory = hist;
            this.accuracy = acc;
        }
    }

    static TrainOutcome trainNetwork(
            double[][] X, double[] Y, Activation hiddenAct, double lr, int epochs) {

        Random rng = new Random(12345);
        int inSize = 2;
        int hidSize = 6;
        double[][] wIH = new double[inSize][hidSize];
        double[] bH = new double[hidSize];
        double[] wHO = new double[hidSize];
        double bO = (rng.nextDouble() - 0.5) * 0.4;

        for (int j = 0; j < hidSize; j++) {
            for (int i = 0; i < inSize; i++) {
                wIH[i][j] = (rng.nextDouble() - 0.5) * 1.4;
            }
            bH[j] = (rng.nextDouble() - 0.5) * 0.4;
            wHO[j] = (rng.nextDouble() - 0.5) * 1.4;
        }

        List<Double> mseHistory = new ArrayList<>(epochs);
        double[] zH = new double[hidSize];
        double[] aH = new double[hidSize];

        for (int ep = 0; ep < epochs; ep++) {
            double sumSqErr = 0.0;
            for (int s = 0; s < X.length; s++) {
                double[] x = X[s];
                double target = Y[s];

                for (int j = 0; j < hidSize; j++) {
                    zH[j] = bH[j] + x[0] * wIH[0][j] + x[1] * wIH[1][j];
                    aH[j] = hiddenAct.forward(zH[j]);
                }
                double zO = bO;
                for (int j = 0; j < hidSize; j++) {
                    zO += aH[j] * wHO[j];
                }
                double yHat = Activation.SIGMOID.forward(zO);

                double err = target - yHat;
                sumSqErr += err * err;

                double dOut = err * Activation.SIGMOID.derivativeFromZ(zO);
                dOut = Math.max(-2.0, Math.min(2.0, dOut));

                double[] dHid = new double[hidSize];
                for (int j = 0; j < hidSize; j++) {
                    dHid[j] = (dOut * wHO[j]) * hiddenAct.derivativeFromZ(zH[j]);
                    dHid[j] = Math.max(-2.0, Math.min(2.0, dHid[j]));
                }

                for (int j = 0; j < hidSize; j++) {
                    wHO[j] += lr * dOut * aH[j];
                    bH[j] += lr * dHid[j];
                    wIH[0][j] += lr * dHid[j] * x[0];
                    wIH[1][j] += lr * dHid[j] * x[1];
                }
                bO += lr * dOut;
            }
            mseHistory.add(sumSqErr / X.length);
        }

        int correct = 0;
        for (int s = 0; s < X.length; s++) {
            double zO = bO;
            for (int j = 0; j < hidSize; j++) {
                double z = bH[j] + X[s][0] * wIH[0][j] + X[s][1] * wIH[1][j];
                zO += hiddenAct.forward(z) * wHO[j];
            }
            int pred = Activation.SIGMOID.forward(zO) >= 0.5 ? 1 : 0;
            if (pred == (int) Math.round(Y[s])) {
                correct++;
            }
        }

        return new TrainOutcome(mseHistory, 100.0 * correct / X.length);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  TUGAS 10 - 6 FUNGSI AKTIVASI & LEARNING RATE (DATASET 1.000 BARIS NON-LINEAR)");
        System.out.println("====================================================================================");

        String csvPath = "data/pola_nonlinear_1000.csv";
        List<double[]> xList = new ArrayList<>();
        List<Double> yList = new ArrayList<>();
        try (Scanner sc = new Scanner(new File(csvPath), "UTF-8")) {
            sc.nextLine();
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                xList.add(new double[]{Double.parseDouble(p[0]), Double.parseDouble(p[1])});
                yList.add(Double.parseDouble(p[2]));
            }
        }

        double[][] X = xList.toArray(new double[0][]);
        double[] Y = new double[yList.size()];
        for (int i = 0; i < Y.length; i++) Y[i] = yList.get(i);
        System.out.println("Dataset dimuat: " + csvPath + " (" + X.length + " baris data)");

        double[] learningRates = {0.01, 0.05, 0.10, 0.25};
        int epochs = 80;

        Map<String, List<Double>> curvesAtRefLR = new LinkedHashMap<>();
        Map<String, double[]> finalMseGrid = new LinkedHashMap<>();
        Map<String, Double> bestAccMap = new LinkedHashMap<>();

        System.out.println("\nTabel MSE Akhir setelah " + epochs + " Epoch pada 1.000 Data (6 Fungsi Aktivasi x 4 LR):");
        System.out.println("  +---------------+------------+------------+------------+------------+------------+");
        System.out.println("  | Aktivasi      | LR = 0.01  | LR = 0.05  | LR = 0.10  | LR = 0.25  | AkurasiMax |");
        System.out.println("  +---------------+------------+------------+------------+------------+------------+");

        String bestCombo = "";
        double bestMse = Double.MAX_VALUE;

        for (Activation act : Activation.values()) {
            double[] rowMse = new double[learningRates.length];
            double maxAcc = 0.0;
            for (int k = 0; k < learningRates.length; k++) {
                double lr = learningRates[k];
                TrainOutcome out = trainNetwork(X, Y, act, lr, epochs);
                double lastMse = out.mseHistory.get(out.mseHistory.size() - 1);
                rowMse[k] = lastMse;
                maxAcc = Math.max(maxAcc, out.accuracy);
                if (Math.abs(lr - 0.10) < 1e-9) {
                    curvesAtRefLR.put(act.label, out.mseHistory);
                }
                if (lastMse < bestMse) {
                    bestMse = lastMse;
                    bestCombo = act.label + " (LR = " + String.format("%.2f", lr) + ")";
                }
            }
            finalMseGrid.put(act.label, rowMse);
            bestAccMap.put(act.label, maxAcc);
            System.out.printf("  | %-13s | %10.6f | %10.6f | %10.6f | %10.6f |   %6.2f%%  |%n",
                    act.label, rowMse[0], rowMse[1], rowMse[2], rowMse[3], maxAcc);
        }
        System.out.println("  +---------------+------------+------------+------------+------------+------------+");
        System.out.printf("  ==> Fungsi Aktivasi Terbaik (1.000 Data): %s dengan MSE = %.6f%n", bestCombo, bestMse);

        String outPng = "output/activation_error_plot.png";
        saveChart(outPng, curvesAtRefLR, finalMseGrid, bestAccMap, epochs);
        System.out.println("\n[Output Grafik] Disimpan ke: " + outPng);
    }

    private static void saveChart(
            String outPath,
            Map<String, List<Double>> curves,
            Map<String, double[]> mseGrid,
            Map<String, Double> bestAccMap,
            int epochs) throws Exception {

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
        g.drawString("Tugas 10 - Perbandingan 6 Fungsi Aktivasi & Learning Rate (Dataset 1.000 Baris)", 48, 52);

        int p1x = 48, p1y = 80, p1w = 1564, p1h = 580;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p1x, p1y, p1w, p1h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p1x, p1y, p1w, p1h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString("A. Grafik Penurunan MSE Error per Epoch pada 1.000 Data (LR = 0.10)", p1x + 28, p1y + 38);

        int gx = p1x + 90, gy = p1y + 64, gw = p1w - 360, gh = p1h - 130;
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
        for (int ep = 0; ep <= epochs; ep += 10) {
            int xx = gx + (int) ((double) ep / epochs * gw);
            g.setColor(new Color(241, 245, 249));
            g.drawLine(xx, gy, xx, gy + gh);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.valueOf(ep), xx - 10, gy + gh + 26);
        }
        g.setColor(new Color(51, 65, 85));
        g.drawRect(gx, gy, gw, gh);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Epoch (1.000 Baris Data / Epoch)", gx + gw / 2 - 110, gy + gh + 52);

        Color[] colors = {
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(234, 88, 12),
            new Color(147, 51, 234),
            new Color(13, 148, 136),
            new Color(220, 38, 38)
        };

        int idx = 0;
        for (Map.Entry<String, List<Double>> e : curves.entrySet()) {
            Color c = colors[idx % colors.length];
            List<Double> hist = e.getValue();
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
            int ly = gy + 30 + idx * 46;
            g.fillRoundRect(lx, ly - 10, 26, 8, 4, 4);
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString(e.getKey(), lx + 36, ly - 1);
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("MSE Akhir: %.5f", hist.get(hist.size() - 1)), lx + 36, ly + 18);
            idx++;
        }
        g.setStroke(new BasicStroke(1.0f));

        int p2x = 48, p2y = 690, p2w = 1564, p2h = 465;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p2x, p2y, p2w, p2h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p2x, p2y, p2w, p2h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString("B. Tabel MSE Akhir & Akurasi Klasifikasi (1.000 Baris Data) pada Variasi Learning Rate", p2x + 28, p2y + 38);

        int tx = p2x + 36, ty = p2y + 66;
        int[] colW = {250, 235, 235, 235, 235, 300};
        String[] headers = {"Fungsi Aktivasi", "LR = 0.01", "LR = 0.05", "LR = 0.10", "LR = 0.25", "Akurasi Terbaik (1.000 Data)"};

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
        for (Map.Entry<String, double[]> entry : mseGrid.entrySet()) {
            int ry = ty + (rIdx + 1) * rowH;
            double[] vals = entry.getValue();
            double bestAcc = bestAccMap.get(entry.getKey());

            curX = tx;
            for (int c = 0; c < colW.length; c++) {
                g.setColor(rIdx % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                if (c >= 1 && c <= 4 && vals[c - 1] < 0.01) {
                    g.setColor(new Color(220, 252, 231));
                }
                g.fillRect(curX, ry, colW[c], rowH);
                g.setColor(new Color(203, 213, 225));
                g.drawRect(curX, ry, colW[c], rowH);

                if (c == 0) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 17));
                    g.setColor(colors[rIdx % colors.length]);
                    g.drawString(entry.getKey(), curX + 16, ry + 33);
                } else if (c <= 4) {
                    double v = vals[c - 1];
                    g.setFont(new Font("Monospaced", v < 0.01 ? Font.BOLD : Font.PLAIN, 17));
                    g.setColor(v < 0.01 ? new Color(21, 128, 61) : new Color(30, 41, 59));
                    g.drawString(String.format("%.6f", v), curX + 16, ry + 33);
                } else {
                    g.setFont(new Font("SansSerif", Font.BOLD, 16));
                    g.setColor(bestAcc >= 95.0 ? new Color(21, 128, 61) : new Color(185, 28, 28));
                    g.drawString(String.format("%.2f%% (%d/1000)", bestAcc, Math.round(bestAcc * 10)), curX + 16, ry + 33);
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
