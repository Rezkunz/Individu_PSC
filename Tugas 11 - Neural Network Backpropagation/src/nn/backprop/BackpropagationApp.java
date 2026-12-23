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

// Tugas 11: backpropagation jaringan 2-6-1 pada data XOR.
// Membandingkan learning rate dan fungsi aktivasi hidden layer.
public class BackpropagationApp {

    public enum HiddenActivation {
        SIGMOID("Sigmoid"),
        TANH("Tanh"),
        RELU("ReLU"),
        LEAKY_RELU("Leaky ReLU"),
        ELU("ELU");

        public final String label;

        HiddenActivation(String label) {
            this.label = label;
        }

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
                default:
                    return z >= 0.0 ? z : 0.5 * (Math.exp(clamp(z, -20, 0)) - 1.0);
            }
        }

        // Turunan dipakai untuk menghitung seberapa besar bobot dikoreksi.
        public double derivative(double z) {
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
                default:
                    return z >= 0.0 ? 1.0 : 0.5 * Math.exp(clamp(z, -20, 0));
            }
        }

        private static double clamp(double v, double lo, double hi) {
            return Math.max(lo, Math.min(hi, v));
        }
    }

    public static class BackpropResult {
        public final String label;
        public final HiddenActivation activation;
        public final double learningRate;
        public final List<Double> mseHistory;
        public final double accuracy;
        public final int correctCount;
        public final int epochBelow002;

        BackpropResult(String label, HiddenActivation act, double lr, List<Double> hist,
                       double acc, int correct, int epConv) {
            this.label = label;
            this.activation = act;
            this.learningRate = lr;
            this.mseHistory = hist;
            this.accuracy = acc;
            this.correctCount = correct;
            this.epochBelow002 = epConv;
        }
    }

    private static double sigmoid(double z) {
        return 1.0 / (1.0 + Math.exp(-Math.max(-30, Math.min(30, z))));
    }

    // Melatih jaringan dan mengembalikan riwayat MSE serta akurasinya.
    public static BackpropResult trainBackprop1000(
            double[][] X, double[] T, HiddenActivation hiddenAct, double xiLr, int epochs) {

        Random rng = new Random(2026);
        int inSize = 2;
        int hidSize = 6;
        double[][] wIH = new double[inSize][hidSize];
        double[] bH = new double[hidSize];
        double[] wHO = new double[hidSize];
        double bO = 0.10;

        for (int j = 0; j < hidSize; j++) {
            for (int i = 0; i < inSize; i++) {
                wIH[i][j] = (rng.nextDouble() - 0.5) * 2.2;
            }
            bH[j] = (rng.nextDouble() - 0.5) * 0.5;
            wHO[j] = (rng.nextDouble() - 0.5) * 2.2;
        }

        // Bobot diperbarui per sampel, jadi langkahnya diperkecil menjadi 0,25 x xi.
        double stepLr = xiLr * 0.25;

        List<Double> mseHistory = new ArrayList<>(epochs);
        double[] zH = new double[hidSize];
        double[] aH = new double[hidSize];
        int epochReached002 = -1;

        for (int ep = 1; ep <= epochs; ep++) {
            double totalSqError = 0.0;

            for (int p = 0; p < X.length; p++) {
                double[] x = X[p];
                double target = T[p];

                // Maju: input -> hidden -> output.
                for (int j = 0; j < hidSize; j++) {
                    zH[j] = bH[j] + x[0] * wIH[0][j] + x[1] * wIH[1][j];
                    aH[j] = hiddenAct.forward(zH[j]);
                }
                double netO = bO;
                for (int j = 0; j < hidSize; j++) {
                    netO += aH[j] * wHO[j];
                }
                double y = sigmoid(netO);

                // Mundur: error output dibagi ke neuron hidden sesuai bobotnya.
                double error = target - y;
                totalSqError += error * error;

                double deltaOut = error * (y * (1.0 - y));
                // Gradien dibatasi agar bobot tidak meledak.
                deltaOut = Math.max(-2.0, Math.min(2.0, deltaOut));

                double[] deltaHid = new double[hidSize];
                for (int j = 0; j < hidSize; j++) {
                    deltaHid[j] = (deltaOut * wHO[j]) * hiddenAct.derivative(zH[j]);
                    deltaHid[j] = Math.max(-2.0, Math.min(2.0, deltaHid[j]));
                }

                // Perbarui bobot dan bias.
                for (int j = 0; j < hidSize; j++) {
                    wHO[j] += stepLr * deltaOut * aH[j];
                    bH[j] += stepLr * deltaHid[j];
                    wIH[0][j] += stepLr * deltaHid[j] * x[0];
                    wIH[1][j] += stepLr * deltaHid[j] * x[1];
                }
                bO += stepLr * deltaOut;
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
                double z = bH[j] + X[p][0] * wIH[0][j] + X[p][1] * wIH[1][j];
                netO += hiddenAct.forward(z) * wHO[j];
            }
            int pred = sigmoid(netO) >= 0.5 ? 1 : 0;
            if (pred == (int) Math.round(T[p])) {
                correct++;
            }
        }

        String lbl = String.format("xi = %.2f (%s)", xiLr, hiddenAct.label);
        return new BackpropResult(lbl, hiddenAct, xiLr, mseHistory,
                100.0 * correct / X.length, correct, epochReached002);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  TUGAS 11 (TUGAS II PAPAN) - BACKPROPAGATION: AKTIVASI & LEARNING RATE (1.000 DATA)");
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
        System.out.println("Dataset dimuat: " + csvPath + " (" + X.length + " baris data non-linear)");

        int epochs = 100;

        // Eksperimen A: Variasi Learning Rate xi (0.05, 0.10, 0.20, 0.40, 0.60) pada Aktivasi Sigmoid
        double[] learningRates = {0.05, 0.10, 0.20, 0.40, 0.60};
        Map<String, BackpropResult> lrResults = new LinkedHashMap<>();
        System.out.println("\n[A] Variasi Learning Rate xi pada Backpropagation Sigmoid (termasuk xi=0.2 & xi=0.4):");
        System.out.println("  +------------+------------+------------------+---------------------------+");
        System.out.println("  |   xi (LR)  | MSE Akhir  | Epoch (MSE<=0.02)| Akurasi Klasifikasi       |");
        System.out.println("  +------------+------------+------------------+---------------------------+");
        for (double lr : learningRates) {
            BackpropResult res = trainBackprop1000(X, T, HiddenActivation.SIGMOID, lr, epochs);
            lrResults.put(String.format("xi = %.2f", lr), res);
            double finalMse = res.mseHistory.get(res.mseHistory.size() - 1);
            String epStr = res.epochBelow002 > 0 ? ("Epoch " + res.epochBelow002) : "Belum (<0.02)";
            System.out.printf("  |    %5.2f   | %10.6f | %-16s | %6.2f%% (%4d/1000 benar) |%n",
                    lr, finalMse, epStr, res.accuracy, res.correctCount);
        }
        System.out.println("  +------------+------------+------------------+---------------------------+");

        // Eksperimen B: Variasi Activation Function pada Backpropagation (xi = 0.20)
        Map<String, BackpropResult> actResults = new LinkedHashMap<>();
        System.out.println("\n[B] Variasi Activation Function pada Backpropagation (xi = 0.20, 100 Epoch):");
        System.out.println("  +---------------+------------+------------------+---------------------------+");
        System.out.println("  | Aktivasi      | MSE Akhir  | Epoch (MSE<=0.02)| Akurasi Klasifikasi       |");
        System.out.println("  +---------------+------------+------------------+---------------------------+");
        for (HiddenActivation act : HiddenActivation.values()) {
            BackpropResult res = trainBackprop1000(X, T, act, 0.20, epochs);
            actResults.put(act.label, res);
            double finalMse = res.mseHistory.get(res.mseHistory.size() - 1);
            String epStr = res.epochBelow002 > 0 ? ("Epoch " + res.epochBelow002) : "Belum (<0.02)";
            System.out.printf("  | %-13s | %10.6f | %-16s | %6.2f%% (%4d/1000 benar) |%n",
                    act.label, finalMse, epStr, res.accuracy, res.correctCount);
        }
        System.out.println("  +---------------+------------+------------------+---------------------------+");

        String outPng = "output/backprop_lr_error_plot.png";
        saveChart(outPng, lrResults, actResults, epochs);
        System.out.println("\n[Output Grafik] Disimpan ke: " + outPng);
    }

    private static void saveChart(
            String outPath,
            Map<String, BackpropResult> lrResults,
            Map<String, BackpropResult> actResults,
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
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.drawString("Tugas 11 (Tugas II Papan) - Backpropagation: Variasi Aktivasi & Learning Rate (1.000 Data)", 44, 50);

        // Panel Kiri Atas: Kurva Error vs Epoch untuk Variasi Learning Rate (xi = 0.05..0.60, termasuk 0.20 & 0.40)
        drawPanel(g, 44, 76, 770, 585,
                "A. Grafik Error (epsilon) vs t untuk Variasi xi (0.05 - 0.60)", lrResults, epochs);

        // Panel Kanan Atas: Kurva Error vs Epoch untuk 5 Activation Function pada Backpropagation (xi = 0.20)
        drawPanel(g, 846, 76, 770, 585,
                "B. Grafik Error Backpropagation 5 Fungsi Aktivasi (xi = 0.20)", actResults, epochs);

        // Panel Bawah: Tabel Ringkasan Learning Rate
        int p2x = 44, p2y = 686, p2w = 1572, p2h = 472;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p2x, p2y, p2w, p2h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p2x, p2y, p2w, p2h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("C. Tabel Evaluasi MSE Akhir & Kecepatan Konvergensi Backpropagation (1.000 Baris Data)", p2x + 28, p2y + 36);

        int tx = p2x + 36, ty = p2y + 64;
        int[] colW = {230, 250, 290, 380, 345};
        String[] headers = {"Learning Rate (xi)", "MSE Akhir", "Capai MSE <= 0.02", "Akurasi (1.000 Data)", "Interpretasi Konvergensi"};
        int rowH = 58;

        g.setColor(new Color(241, 245, 249));
        g.fillRect(tx, ty, 1495, rowH);
        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        int curX = tx;
        for (int c = 0; c < headers.length; c++) {
            g.drawRect(curX, ty, colW[c], rowH);
            g.drawString(headers[c], curX + 14, ty + 35);
            curX += colW[c];
        }

        Color[] colors = {
            new Color(220, 38, 38),
            new Color(234, 88, 12),
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(147, 51, 234)
        };

        int rIdx = 0;
        for (BackpropResult r : lrResults.values()) {
            int ry = ty + (rIdx + 1) * rowH;
            double finalMse = r.mseHistory.get(r.mseHistory.size() - 1);

            curX = tx;
            for (int c = 0; c < colW.length; c++) {
                g.setColor(rIdx % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                if (c == 1 && finalMse < 0.015) {
                    g.setColor(new Color(220, 252, 231));
                }
                g.fillRect(curX, ry, colW[c], rowH);
                g.setColor(new Color(203, 213, 225));
                g.drawRect(curX, ry, colW[c], rowH);

                if (c == 0) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 17));
                    g.setColor(colors[rIdx % colors.length]);
                    g.drawString(String.format("xi = %.2f", r.learningRate), curX + 14, ry + 35);
                } else if (c == 1) {
                    g.setFont(new Font("Monospaced", Font.BOLD, 17));
                    g.setColor(finalMse < 0.02 ? new Color(21, 128, 61) : new Color(185, 28, 28));
                    g.drawString(String.format("%.6f", finalMse), curX + 14, ry + 35);
                } else if (c == 2) {
                    g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                    g.setColor(new Color(30, 41, 59));
                    g.drawString(r.epochBelow002 > 0 ? ("Epoch ke-" + r.epochBelow002) : "Belum tercapai", curX + 14, ry + 35);
                } else if (c == 3) {
                    g.setFont(new Font("Monospaced", Font.BOLD, 16));
                    g.setColor(r.accuracy >= 98.0 ? new Color(21, 128, 61) : new Color(30, 41, 59));
                    g.drawString(String.format("%.2f%% (%d/1000 benar)", r.accuracy, r.correctCount), curX + 14, ry + 35);
                } else {
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    String note = finalMse > 0.05 ? "Lambat (butuh epoch > 100)"
                            : (r.epochBelow002 < 55 ? "Turun tajam & sangat cepat" : "Konvergen stabil");
                    g.setColor(finalMse > 0.05 ? new Color(185, 28, 28) : new Color(21, 128, 61));
                    g.drawString(note, curX + 14, ry + 35);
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

    private static void drawPanel(
            Graphics2D g, int px, int py, int pw, int ph,
            String title, Map<String, BackpropResult> map, int epochs) {

        g.setColor(Color.WHITE);
        g.fillRoundRect(px, py, pw, ph, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(px, py, pw, ph, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(title, px + 22, py + 34);

        int gx = px + 68, gy = py + 58, gw = pw - 255, gh = ph - 118;
        double maxY = 0.28;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int t = 0; t <= 4; t++) {
            double val = maxY * t / 4.0;
            int yy = gy + gh - (int) (val / maxY * gh);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(gx, yy, gx + gw, yy);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("%.2f", val), gx - 42, yy + 5);
        }
        for (int ep = 0; ep <= epochs; ep += 20) {
            int xx = gx + (int) ((double) ep / epochs * gw);
            g.setColor(new Color(241, 245, 249));
            g.drawLine(xx, gy, xx, gy + gh);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.valueOf(ep), xx - 8, gy + gh + 22);
        }
        g.setColor(new Color(51, 65, 85));
        g.drawRect(gx, gy, gw, gh);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Epoch (t)", gx + gw / 2 - 30, gy + gh + 44);

        Color[] colors = {
            new Color(220, 38, 38),
            new Color(234, 88, 12),
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(147, 51, 234)
        };

        int idx = 0;
        for (Map.Entry<String, BackpropResult> e : map.entrySet()) {
            Color c = colors[idx % colors.length];
            List<Double> hist = e.getValue().mseHistory;
            g.setColor(c);
            g.setStroke(new BasicStroke(2.9f));
            for (int i = 1; i < hist.size(); i++) {
                double v0 = Math.min(maxY, hist.get(i - 1));
                double v1 = Math.min(maxY, hist.get(i));
                double x0 = gx + (double) (i - 1) / (epochs - 1) * gw;
                double y0 = gy + gh - (v0 / maxY) * gh;
                double x1 = gx + (double) i / (epochs - 1) * gw;
                double y1 = gy + gh - (v1 / maxY) * gh;
                g.draw(new Line2D.Double(x0, y0, x1, y1));
            }
            int lx = gx + gw + 16;
            int ly = gy + 28 + idx * 62;
            g.fillRoundRect(lx, ly - 9, 20, 7, 3, 3);
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString(e.getKey(), lx + 26, ly - 1);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("MSE: %.5f", hist.get(hist.size() - 1)), lx + 26, ly + 17);
            idx++;
        }
        g.setStroke(new BasicStroke(1.0f));
    }
}
