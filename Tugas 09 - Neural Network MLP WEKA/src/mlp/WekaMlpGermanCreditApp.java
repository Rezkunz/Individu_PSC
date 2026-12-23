package mlp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import mlp.WekaMlpChartPlotter.ExperimentPoint;
import weka.attributeSelection.CorrelationAttributeEval;
import weka.attributeSelection.InfoGainAttributeEval;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.MultilayerPerceptron;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

// Tugas 9: MLP WEKA pada German Credit (1.000 nasabah, 20 indikator).
public class WekaMlpGermanCreditApp {

    private static final String DATASET_PATH = "data/credit_german_1000.arff";
    private static final String HIDDEN_NEURONS = "8";

    private static class IndicatorRank {
        final String name;
        final String desc;
        final double infoGain;
        final double correlation;

        IndicatorRank(String name, String desc, double infoGain, double correlation) {
            this.name = name;
            this.desc = desc;
            this.infoGain = infoGain;
            this.correlation = correlation;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("======================================================================================");
        System.out.println("  TUGAS 9 - NEURAL NETWORK MLP WEKA PADA DATASET UCI GERMAN CREDIT (1.000 BARIS)");
        System.out.println("======================================================================================");

        DataSource source = new DataSource(DATASET_PATH);
        Instances data = source.getDataSet();
        if (data.classIndex() == -1) {
            data.setClassIndex(data.numAttributes() - 1);
        }

        System.out.println("  Struktur jaringan : 1 hidden layer, 8 neuron");
        System.out.println("  Fungsi aktivasi   : Sigmoid (bawaan WEKA MultilayerPerceptron)");

        printDatasetProfile(data);
        analyzeDeterminingIndicators(data);

        // Ubah satu parameter saja per eksperimen, nilai terbaiknya dipakai di eksperimen berikutnya.
        System.out.println("\n======================================================================================");
        System.out.println("  EKSPERIMEN 1: VARIASI LEARNING RATE (Momentum = 0.20, Epoch = 200, Hidden = '8')");
        System.out.println("======================================================================================");
        double[] learningRates = {0.02, 0.05, 0.10, 0.20, 0.40};
        List<ExperimentPoint> lrPoints = new ArrayList<>();
        double bestLR = 0.05;
        double bestLrAcc = -1.0;

        printTableHeader("Learning Rate");
        for (double lr : learningRates) {
            Evaluation eval = runTenFoldCV(data, HIDDEN_NEURONS, lr, 0.20, 200);
            double acc = eval.pctCorrect();
            printTableRow(String.format("LR = %.2f", lr), lr, 0.20, 200, eval);
            lrPoints.add(new ExperimentPoint(String.format("%.2f", lr), acc, eval.rootMeanSquaredError()));
            if (acc > bestLrAcc) {
                bestLrAcc = acc;
                bestLR = lr;
            }
        }
        System.out.printf("  ==> Learning Rate Terbaik: %.2f (Akurasi = %.2f%%)%n", bestLR, bestLrAcc);

        // Eksperimen 2: Variasi Momentum (pada Learning Rate terbaik, Epoch = 200)
        System.out.println("\n======================================================================================");
        System.out.printf("  EKSPERIMEN 2: VARIASI MOMENTUM (Learning Rate = %.2f, Epoch = 200, Hidden = '8')%n", bestLR);
        System.out.println("======================================================================================");
        double[] momentums = {0.00, 0.10, 0.20, 0.40, 0.70};
        List<ExperimentPoint> momPoints = new ArrayList<>();
        double bestMom = 0.20;
        double bestMomAcc = -1.0;

        printTableHeader("Momentum");
        for (double mom : momentums) {
            Evaluation eval = runTenFoldCV(data, HIDDEN_NEURONS, bestLR, mom, 200);
            double acc = eval.pctCorrect();
            printTableRow(String.format("Mom = %.2f", mom), bestLR, mom, 200, eval);
            momPoints.add(new ExperimentPoint(String.format("%.2f", mom), acc, eval.rootMeanSquaredError()));
            if (acc > bestMomAcc) {
                bestMomAcc = acc;
                bestMom = mom;
            }
        }
        System.out.printf("  ==> Momentum Terbaik: %.2f (Akurasi = %.2f%%)%n", bestMom, bestMomAcc);

        // Eksperimen 3: Variasi Epoch (pada Learning Rate & Momentum terbaik)
        System.out.println("\n======================================================================================");
        System.out.printf("  EKSPERIMEN 3: VARIASI EPOCH (Learning Rate = %.2f, Momentum = %.2f, Hidden = '8')%n",
                bestLR, bestMom);
        System.out.println("======================================================================================");
        int[] epochs = {50, 100, 200, 300, 500};
        List<ExperimentPoint> epochPoints = new ArrayList<>();
        int bestEpoch = 200;
        double bestEpochAcc = -1.0;
        Evaluation bestOverallEval = null;

        printTableHeader("Epoch");
        for (int ep : epochs) {
            Evaluation eval = runTenFoldCV(data, HIDDEN_NEURONS, bestLR, bestMom, ep);
            double acc = eval.pctCorrect();
            printTableRow(String.format("Epoch = %4d", ep), bestLR, bestMom, ep, eval);
            epochPoints.add(new ExperimentPoint(String.valueOf(ep), acc, eval.rootMeanSquaredError()));
            if (acc > bestEpochAcc) {
                bestEpochAcc = acc;
                bestEpoch = ep;
                bestOverallEval = eval;
            }
        }
        System.out.printf("  ==> Epoch Terbaik: %d (Akurasi = %.2f%%)%n", bestEpoch, bestEpochAcc);

        printDetailedBestEvaluation(data, bestLR, bestMom, bestEpoch, bestOverallEval);

        String chartPath = "output/weka_mlp_comparison.png";
        WekaMlpChartPlotter.saveHyperparameterChart(chartPath, lrPoints, momPoints, epochPoints);
        System.out.println("\n[Output Grafik] Grafik eksperimen hyperparameter disimpan ke: " + chartPath);
    }

    private static void printDatasetProfile(Instances data) {
        int good = 0;
        int bad = 0;
        for (int i = 0; i < data.numInstances(); i++) {
            String cls = data.instance(i).stringValue(data.classIndex());
            if ("good".equals(cls)) {
                good++;
            } else {
                bad++;
            }
        }
        System.out.println("\n[1] PROFIL DATASET SERIUS (1.000 BARIS): UCI Statlog German Credit Risk");
        System.out.println("    - Jumlah Data Nasabah      : " + data.numInstances() + " baris nasabah bank");
        System.out.println("    - Jumlah Indikator Penentu : " + (data.numAttributes() - 1) + " indikator finansial & profil kredit");
        System.out.printf("    - Distribusi Kelas Target  : good = %d (%.1f%%), bad = %d (%.1f%%)%n",
                good, 100.0 * good / data.numInstances(), bad, 100.0 * bad / data.numInstances());
    }

    // Urutkan indikator berdasarkan information gain terhadap kelas good/bad.
    private static void analyzeDeterminingIndicators(Instances data) throws Exception {
        Map<String, String> descriptions = new LinkedHashMap<>();
        descriptions.put("checking_status", "Saldo & status rekening giro aktif");
        descriptions.put("duration", "Durasi tenor pinjaman kredit (bulan)");
        descriptions.put("credit_history", "Riwayat kepatuhan kredit sebelumnya");
        descriptions.put("purpose", "Tujuan penggunaan dana pinjaman");
        descriptions.put("credit_amount", "Besaran pokok pinjaman kredit (DM)");
        descriptions.put("savings_status", "Saldo rekening tabungan/obligasi");
        descriptions.put("employment", "Masa kerja nasabah saat ini");
        descriptions.put("property_magnitude", "Kepemilikan aset agunan utama");
        descriptions.put("age", "Usia pemohon kredit (tahun)");
        descriptions.put("housing", "Status tempat tinggal (sewa/milik)");

        InfoGainAttributeEval igEval = new InfoGainAttributeEval();
        igEval.buildEvaluator(data);

        CorrelationAttributeEval corrEval = new CorrelationAttributeEval();
        corrEval.buildEvaluator(data);

        List<IndicatorRank> ranks = new ArrayList<>();
        for (int i = 0; i < data.numAttributes() - 1; i++) {
            String name = data.attribute(i).name();
            String desc = descriptions.getOrDefault(name, "Indikator profil kredit nasabah");
            ranks.add(new IndicatorRank(
                    name, desc, igEval.evaluateAttribute(i), corrEval.evaluateAttribute(i)));
        }

        ranks.sort(Comparator.comparingDouble((IndicatorRank r) -> r.infoGain).reversed());

        System.out.println("\n[2] TOP 8 INDIKATOR PENENTU RISIKO KREDIT (Diurutkan berdasarkan InfoGain & Korelasi):");
        System.out.println("    +------+--------------------+-----------+------------+------------------------------------------+");
        System.out.println("    | Rank | Indikator Penentu  | InfoGain  |  Korelasi  | Makna Finansial                          |");
        System.out.println("    +------+--------------------+-----------+------------+------------------------------------------+");
        for (int i = 0; i < Math.min(8, ranks.size()); i++) {
            IndicatorRank r = ranks.get(i);
            System.out.printf("    |  #%d  | %-18s |  %6.4f   |   %6.4f   | %-40s |%n",
                    (i + 1), r.name, r.infoGain, r.correlation, r.desc);
        }
        System.out.println("    +------+--------------------+-----------+------------+------------------------------------------+");
        System.out.printf("    Kesimpulan Indikator Utama: '%s', '%s', '%s', dan '%s'%n",
                ranks.get(0).name, ranks.get(1).name, ranks.get(2).name, ranks.get(3).name);
    }

    // Akurasi diukur dengan 10-fold cross validation. Seed tetap agar hasilnya bisa diulang.
    private static Evaluation runTenFoldCV(
            Instances data, String hiddenLayers, double lr, double momentum, int epochs) throws Exception {

        // Fungsi aktivasi: Sigmoid, 1 / (1 + e^-net). Ini bawaan WEKA MultilayerPerceptron
        // (kelas weka.classifiers.functions.neural.SigmoidUnit) dan tidak bisa dipilih lewat setter.
        MultilayerPerceptron mlp = new MultilayerPerceptron();
        mlp.setHiddenLayers(hiddenLayers);
        mlp.setLearningRate(lr);
        mlp.setMomentum(momentum);
        mlp.setTrainingTime(epochs);
        mlp.setSeed(42);

        Evaluation eval = new Evaluation(data);
        eval.crossValidateModel(mlp, data, 10, new Random(42));
        return eval;
    }

    private static void printTableHeader(String variedCol) {
        System.out.printf("  +----------------+-------+-------+-------+----------+--------+--------+--------+---------+%n");
        System.out.printf("  | %-14s |  LR   |  Mom  | Epoch | Akurasi  | Kappa  |  RMSE  |   F1   | ROC-AUC |%n", variedCol);
        System.out.printf("  +----------------+-------+-------+-------+----------+--------+--------+--------+---------+%n");
    }

    private static void printTableRow(String label, double lr, double mom, int epoch, Evaluation eval) {
        System.out.printf("  | %-14s | %5.2f | %5.2f | %5d | %7.2f%% | %6.4f | %6.4f | %6.4f |  %6.4f |%n",
                label, lr, mom, epoch,
                eval.pctCorrect(),
                eval.kappa(),
                eval.rootMeanSquaredError(),
                eval.weightedFMeasure(),
                eval.weightedAreaUnderROC());
    }

    private static void printDetailedBestEvaluation(
            Instances data, double bestLR, double bestMom, int bestEpoch, Evaluation bestEval) {

        System.out.println("\n======================================================================================");
        System.out.printf("  RINGKASAN MODEL OPTIMAL (1.000 DATA): Hidden='%s', LR=%.2f, Momentum=%.2f, Epoch=%d%n",
                HIDDEN_NEURONS, bestLR, bestMom, bestEpoch);
        System.out.println("======================================================================================");
        System.out.printf("  Correctly Classified Instances : %.0f / %d (%.4f%%)%n",
                bestEval.correct(), data.numInstances(), bestEval.pctCorrect());
        System.out.printf("  Kappa Statistic                : %.4f%n", bestEval.kappa());
        System.out.printf("  Root Mean Squared Error (RMSE) : %.4f%n", bestEval.rootMeanSquaredError());
        System.out.printf("  Weighted F1-Score / ROC-AUC    : %.4f / %.4f%n",
                bestEval.weightedFMeasure(), bestEval.weightedAreaUnderROC());
        try {
            System.out.println("\n" + bestEval.toMatrixString("  Confusion Matrix (10-Fold CV pada 1.000 Nasabah):"));
        } catch (Exception ignored) {
        }
    }
}
