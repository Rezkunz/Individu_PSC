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
import java.util.Scanner;
import javax.imageio.ImageIO;
import nn.activation.Neuron2.ActivationType;

// Tugas 10: coba tiap fungsi aktivasi dengan 4 learning rate, lalu gambar error per epoch.
public class Neuron2Demo {

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  TUGAS 10 (TUGAS I DI PAPAN) - NEURON2 DEMO: 6 FUNGSI AKTIVASI & LEARNING RATE");
        System.out.println("====================================================================================");

        // Uji awal pada gerbang AND.
        double[][] andX = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[] andY = {0, 0, 0, 1};
        Neuron2 demoAnd = new Neuron2(2, ActivationType.STEP, new double[]{-0.2, 0.1}, 0.1);
        demoAnd.train(andX, andY, 0.20, 15);
        System.out.println("\n[1] Demo Dasar Neuron2 (Gerbang AND, Aktivasi Step, LR = 0.20):");
        System.out.printf("    Bobot Akhir: w1=%.2f, w2=%.2f, bias=%.2f | Akurasi: %.2f%%%n",
                demoAnd.getWeights()[0], demoAnd.getWeights()[1], demoAnd.getBias(),
                demoAnd.evaluateAccuracy(andX, andY));

        // Eksperimen utama: 6 aktivasi x 4 learning rate pada 1.000 baris.
        String csvPath = "data/neuron2_dataset_1000.csv";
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

        System.out.println("\n[2] Eksperimen Neuron2 pada Dataset 1.000 Baris (" + csvPath + "):");
        System.out.println("    Rumus Update Papan: delta = lr * x * e | W = W + delta | b = b + delta");

        double[] learningRates = {0.02, 0.10, 0.20, 0.40};
        int epochs = 60;
        // Bobot awal sengaja sama untuk semua percobaan supaya bisa dibandingkan.
        double[] initW = {-0.65, -0.45};
        double initB = 0.40;

        Map<String, List<Double>> curvesByActivation = new LinkedHashMap<>();
        Map<String, List<Double>> curvesByLrSigmoid = new LinkedHashMap<>();
        Map<String, double[]> finalMseGrid = new LinkedHashMap<>();
        Map<String, Double> bestAccMap = new LinkedHashMap<>();

        System.out.println("\nTabel MSE Akhir setelah " + epochs + " Epoch (6 Fungsi Aktivasi x 4 Learning Rate):");
        System.out.println("  +--------------------+------------+------------+------------+------------+------------+");
        System.out.println("  | Fungsi Aktivasi    | LR = 0.02  | LR = 0.10  | LR = 0.20  | LR = 0.40  | AkurasiMax |");
        System.out.println("  +--------------------+------------+------------+------------+------------+------------+");

        String bestCombo = "";
        double bestMse = Double.MAX_VALUE;

        for (ActivationType act : ActivationType.values()) {
            double[] rowMse = new double[learningRates.length];
            double maxAcc = 0.0;
            for (int k = 0; k < learningRates.length; k++) {
                double lr = learningRates[k];
                Neuron2 neuron = new Neuron2(2, act, initW, initB);
                neuron.train(X, Y, lr, epochs);
                List<Double> hist = neuron.getMseHistory();
                double lastMse = hist.get(hist.size() - 1);
                double acc = neuron.evaluateAccuracy(X, Y);

                rowMse[k] = lastMse;
                maxAcc = Math.max(maxAcc, acc);

                // Grafik kiri membandingkan aktivasi pada LR 0,20.
                if (Math.abs(lr - 0.20) < 1e-9) {
                    curvesByActivation.put(act.label, hist);
                }
                // Grafik kanan membandingkan learning rate, pakai Tanh.
                if (act == ActivationType.TANH) {
                    curvesByLrSigmoid.put(String.format("Tanh (LR=%.2f)", lr), hist);
                }
                if (lastMse < bestMse) {
                    bestMse = lastMse;
                    bestCombo = act.label + " (LR = " + String.format("%.2f", lr) + ")";
                }
            }
            finalMseGrid.put(act.label, rowMse);
            bestAccMap.put(act.label, maxAcc);
            System.out.printf("  | %-18s | %10.6f | %10.6f | %10.6f | %10.6f |   %6.2f%%  |%n",
                    act.label, rowMse[0], rowMse[1], rowMse[2], rowMse[3], maxAcc);
        }
        System.out.println("  +--------------------+------------+------------+------------+------------+------------+");
        System.out.printf("  ==> Fungsi Aktivasi Error Terkecil: %s (MSE = %.6f)%n", bestCombo, bestMse);

        String outPng = "output/activation_error_plot.png";
        saveChart(outPng, curvesByActivation, curvesByLrSigmoid, finalMseGrid, bestAccMap, epochs);
        System.out.println("\n[Output Grafik] Disimpan ke: " + outPng);
    }

    // Menyimpan grafik error dan tabel MSE akhir ke PNG.
    private static void saveChart(
            String outPath,
            Map<String, List<Double>> actCurves,
            Map<String, List<Double>> lrCurves,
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
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.drawString("Tugas 10 (Neuron2 Demo) - 6 Fungsi Aktivasi & Variasi Learning Rate (1.000 Data)", 44, 50);

        // Panel Kiri Atas: 6 Fungsi Aktivasi pada LR = 0.20
        drawCurvePanel(g, 44, 76, 770, 585,
                "A. Grafik Error (MSE) 6 Fungsi Aktivasi (LR = 0.20)", actCurves, epochs, 0.55);

        // Panel Kanan Atas: Pengaruh Variasi Learning Rate (0.02, 0.10, 0.20, 0.40) sesuai sketsa papan
        drawCurvePanel(g, 846, 76, 770, 585,
                "B. Pengaruh Variasi Learning Rate terhadap Penurunan Error", lrCurves, epochs, 0.55);

        // Panel Bawah: Tabel MSE Akhir 6 Fungsi Aktivasi x 4 Learning Rate
        int p2x = 44, p2y = 686, p2w = 1572, p2h = 472;
        g.setColor(Color.WHITE);
        g.fillRoundRect(p2x, p2y, p2w, p2h, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(p2x, p2y, p2w, p2h, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("C. Tabel MSE Akhir Neuron2 Demo (delta = lr * x * e, W = W + delta, b = b + delta) pada 1.000 Data", p2x + 28, p2y + 36);

        int tx = p2x + 36, ty = p2y + 62;
        int[] colW = {270, 230, 230, 230, 230, 305};
        String[] headers = {"Fungsi Aktivasi", "LR = 0.02", "LR = 0.10", "LR = 0.20", "LR = 0.40", "Akurasi Terbaik (1.000 Data)"};

        Color[] colors = {
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(234, 88, 12),
            new Color(147, 51, 234),
            new Color(13, 148, 136),
            new Color(220, 38, 38)
        };

        int rowH = 54;
        g.setColor(new Color(241, 245, 249));
        g.fillRect(tx, ty, 1495, rowH);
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
                if (c >= 1 && c <= 4 && vals[c - 1] < 0.015) {
                    g.setColor(new Color(220, 252, 231));
                }
                g.fillRect(curX, ry, colW[c], rowH);
                g.setColor(new Color(203, 213, 225));
                g.drawRect(curX, ry, colW[c], rowH);

                if (c == 0) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 16));
                    g.setColor(colors[rIdx % colors.length]);
                    g.drawString(entry.getKey(), curX + 14, ry + 33);
                } else if (c <= 4) {
                    double v = vals[c - 1];
                    g.setFont(new Font("Monospaced", v < 0.015 ? Font.BOLD : Font.PLAIN, 16));
                    g.setColor(v < 0.015 ? new Color(21, 128, 61) : new Color(30, 41, 59));
                    g.drawString(String.format("%.6f", v), curX + 14, ry + 33);
                } else {
                    g.setFont(new Font("SansSerif", Font.BOLD, 16));
                    g.setColor(bestAcc >= 98.0 ? new Color(21, 128, 61) : new Color(30, 41, 59));
                    g.drawString(String.format("%.2f%% (%d/1000)", bestAcc, Math.round(bestAcc * 10)), curX + 14, ry + 33);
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

    private static void drawCurvePanel(
            Graphics2D g, int px, int py, int pw, int ph,
            String title, Map<String, List<Double>> curves, int epochs, double maxY) {

        g.setColor(Color.WHITE);
        g.fillRoundRect(px, py, pw, ph, 16, 16);
        g.setColor(new Color(203, 213, 225));
        g.drawRoundRect(px, py, pw, ph, 16, 16);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(title, px + 22, py + 34);

        int gx = px + 68, gy = py + 58, gw = pw - 265, gh = ph - 118;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int t = 0; t <= 5; t++) {
            double val = maxY * t / 5.0;
            int yy = gy + gh - (int) (val / maxY * gh);
            g.setColor(new Color(226, 232, 240));
            g.drawLine(gx, yy, gx + gw, yy);
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("%.2f", val), gx - 42, yy + 5);
        }
        for (int ep = 0; ep <= epochs; ep += 15) {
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
            int ly = gy + 24 + idx * 54;
            g.fillRoundRect(lx, ly - 9, 20, 7, 3, 3);
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.drawString(e.getKey(), lx + 26, ly - 1);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(new Color(71, 85, 105));
            g.drawString(String.format("MSE: %.5f", hist.get(hist.size() - 1)), lx + 26, ly + 16);
            idx++;
        }
        g.setStroke(new BasicStroke(1.0f));
    }
}
