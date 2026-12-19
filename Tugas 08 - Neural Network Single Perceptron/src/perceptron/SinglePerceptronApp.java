package perceptron;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Aplikasi utama Tugas 8: Neural Network Single Layer Perceptron.
 * Memuat dataset eksternal 1.000 baris (data/kelulusan_mahasiswa_1000.csv)
 * serta menguji gerbang logika linear (AND, OR) dan batas non-linear (XOR).
 */
public class SinglePerceptronApp {

    public static void main(String[] args) throws Exception {
        System.out.println("==========================================================================");
        System.out.println("  TUGAS 8 - NEURAL NETWORK SINGLE PERCEPTRON (DATASET 1.000 BARIS)");
        System.out.println("==========================================================================");

        // 1. Muat Dataset 1.000 Baris Kelulusan Mahasiswa
        String csvPath = "data/kelulusan_mahasiswa_1000.csv";
        List<double[]> featList = new ArrayList<>();
        List<Integer> labelList = new ArrayList<>();
        try (Scanner sc = new Scanner(new File(csvPath), "UTF-8")) {
            sc.nextLine(); // lewati header
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                featList.add(new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])});
                labelList.add(Integer.parseInt(parts[2]));
            }
        }

        int n = featList.size();
        double[][] studentInputs = featList.toArray(new double[0][]);
        int[] studentTargets = new int[n];
        int posCount = 0;
        for (int i = 0; i < n; i++) {
            studentTargets[i] = labelList.get(i);
            if (studentTargets[i] == 1) posCount++;
        }

        System.out.println("\n[1] DATASET UTAMA: " + csvPath);
        System.out.printf("    Jumlah Data  : %d baris (Lulus = %d, Tidak Lulus = %d)%n",
                n, posCount, n - posCount);

        // Pelatihan pada 1.000 baris data
        SinglePerceptron studentNet = new SinglePerceptron(2, 0.15, 30, new double[]{0.10, -0.10}, 0.05);
        studentNet.train(studentInputs, studentTargets, false);

        // Evaluasi juga dengan Split 800 Train / 200 Test
        double[][] train800X = Arrays.copyOfRange(studentInputs, 0, 800);
        int[] train800Y = Arrays.copyOfRange(studentTargets, 0, 800);
        double[][] test200X = Arrays.copyOfRange(studentInputs, 800, 1000);
        int[] test200Y = Arrays.copyOfRange(studentTargets, 800, 1000);
        SinglePerceptron splitNet = new SinglePerceptron(2, 0.15, 30, new double[]{0.10, -0.10}, 0.05);
        splitNet.train(train800X, train800Y, false);

        double[] w2d = studentNet.getWeights();
        System.out.printf("    Status       : %s pada Epoch ke-%d%n",
                studentNet.isConverged() ? "KONVERGEN (Error = 0)" : "BELUM KONVERGEN",
                studentNet.getEpochsRun());
        System.out.printf("    Error/Epoch  : %s%n", studentNet.getMisclassifiedHistory());
        System.out.printf("    Bobot Akhir  : w1 = %.4f, w2 = %.4f, bias = %.4f%n",
                w2d[0], w2d[1], studentNet.getBias());
        System.out.printf("    Akurasi Full (1.000 baris)     : %.2f%%%n",
                studentNet.evaluateAccuracy(studentInputs, studentTargets));
        System.out.printf("    Akurasi Uji Split (800/200)    : %.2f%%%n",
                splitNet.evaluateAccuracy(test200X, test200Y));

        // 2. Pengujian Referensi Gerbang Logika (AND, OR, XOR)
        double[][] gateInputs = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        Map<String, List<Integer>> histories = new LinkedHashMap<>();
        histories.put("1.000 Data (LR=0.15)", studentNet.getMisclassifiedHistory());

        SinglePerceptron andNet = runGate("GERBANG AND", gateInputs, new int[]{0, 0, 0, 1}, 0.2, 15, true);
        histories.put("AND (LR=0.2)", andNet.getMisclassifiedHistory());

        SinglePerceptron orNet = runGate("GERBANG OR", gateInputs, new int[]{0, 1, 1, 1}, 0.2, 15, false);
        histories.put("OR (LR=0.2)", orNet.getMisclassifiedHistory());

        SinglePerceptron xorNet = runGate("GERBANG XOR (Non-Linear)", gateInputs, new int[]{0, 1, 1, 0}, 0.2, 15, false);
        histories.put("XOR - NonLinear", xorNet.getMisclassifiedHistory());

        String chartPath = "output/perceptron_summary.png";
        PerceptronChartPlotter.saveSummaryChart(
                chartPath, histories, studentInputs, studentTargets, w2d, studentNet.getBias());
        System.out.println("\n[Output Grafik] Visualisasi 1.000 titik disimpan ke: " + chartPath);
    }

    private static SinglePerceptron runGate(
            String title, double[][] inputs, int[] targets, double lr, int maxEpochs, boolean printSteps) {
        System.out.println("\n--------------------------------------------------------------------------");
        System.out.println("  " + title + " (Learning Rate = " + lr + ")");
        System.out.println("--------------------------------------------------------------------------");
        SinglePerceptron net = new SinglePerceptron(2, lr, maxEpochs, new double[]{0.0, 0.0}, 0.0);
        net.train(inputs, targets, printSteps);
        double[] w = net.getWeights();
        System.out.printf("  Status: %s (Epoch: %d) | Bobot: (%.2f, %.2f, b=%.2f) | Akurasi: %.2f%%%n",
                net.isConverged() ? "KONVERGEN" : "TIDAK KONVERGEN",
                net.getEpochsRun(), w[0], w[1], net.getBias(), net.evaluateAccuracy(inputs, targets));
        return net;
    }
}
