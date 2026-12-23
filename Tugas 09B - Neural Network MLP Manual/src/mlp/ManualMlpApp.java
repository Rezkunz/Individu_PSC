package mlp;

import java.util.Random;
import mlp.Mlp.Activation;

/** Tugas 9B: MLP tanpa WEKA pada UCI German Credit. Evaluasi 10-fold cross validation. */
public class ManualMlpApp {
    static final String DATASET = "data/credit_german_1000.arff";
    static final int HIDDEN = 8;
    static final long SEED = 42;

    static class Result {
        int tp, fp, tn, fn;
        double rmse;
        double acc() { return 100.0 * (tp + tn) / (tp + fp + tn + fn); }
        double prec() { return tp + fp == 0 ? 0 : (double) tp / (tp + fp); }
        double rec() { return tp + fn == 0 ? 0 : (double) tp / (tp + fn); }
        double f1() { double p = prec(), r = rec(); return p + r == 0 ? 0 : 2 * p * r / (p + r); }
    }

    public static void main(String[] args) throws Exception {
        ArffData data = ArffData.load(DATASET);
        int good = 0;
        for (int l : data.labels) if (l == 0) good++;
        line("=");
        System.out.println("  TUGAS 9B - MLP BUATAN SENDIRI (TANPA WEKA) PADA UCI GERMAN CREDIT");
        line("=");
        System.out.printf("  Data: %d baris, %d atribut. good=%d, bad=%d%n",
                data.size(), data.names.size() - 1, good, data.size() - good);
        System.out.println("  Arsitektur : input (one-hot + z-score) -> " + HIDDEN + " hidden -> 1 output sigmoid");
        System.out.println("  Loss       : binary cross-entropy, SGD + momentum, 10-fold CV");

        // Eksperimen 0: fungsi aktivasi hidden layer
        System.out.println("\n  EKSPERIMEN 0: FUNGSI AKTIVASI HIDDEN (LR=0.05, Mom=0.20, Epoch=100)");
        header("Aktivasi");
        Activation bestAct = Activation.SIGMOID;
        double best = -1;
        for (Activation a : Activation.values()) {
            Result r = crossValidate(data, a, 0.05, 0.20, 100);
            row(a.name(), r);
            if (r.acc() > best) { best = r.acc(); bestAct = a; }
        }
        System.out.printf("  ==> Aktivasi terbaik: %s (%.2f%%)%n", bestAct, best);

        System.out.printf("%n  EKSPERIMEN 1: LEARNING RATE (Aktivasi=%s, Mom=0.20, Epoch=100)%n", bestAct);
        header("Learning Rate");
        double bestLr = 0.05; best = -1;
        for (double lr : new double[] {0.005, 0.01, 0.02, 0.05, 0.1, 0.2}) {
            Result r = crossValidate(data, bestAct, lr, 0.20, 100);
            row(String.format("LR = %.3f", lr), r);
            if (r.acc() > best) { best = r.acc(); bestLr = lr; }
        }
        System.out.printf("  ==> Learning rate terbaik: %.3f (%.2f%%)%n", bestLr, best);

        System.out.printf("%n  EKSPERIMEN 2: MOMENTUM (Aktivasi=%s, LR=%.3f, Epoch=100)%n", bestAct, bestLr);
        header("Momentum");
        double bestMom = 0.2; best = -1;
        for (double m : new double[] {0.0, 0.2, 0.5, 0.8, 0.9}) {
            Result r = crossValidate(data, bestAct, bestLr, m, 100);
            row(String.format("Mom = %.2f", m), r);
            if (r.acc() > best) { best = r.acc(); bestMom = m; }
        }
        System.out.printf("  ==> Momentum terbaik: %.2f (%.2f%%)%n", bestMom, best);

        System.out.printf("%n  EKSPERIMEN 3: EPOCH (Aktivasi=%s, LR=%.3f, Mom=%.2f)%n", bestAct, bestLr, bestMom);
        header("Epoch");
        int bestEp = 100; best = -1; Result bestRes = null;
        for (int ep : new int[] {10, 25, 50, 100, 200, 400}) {
            Result r = crossValidate(data, bestAct, bestLr, bestMom, ep);
            row("Epoch = " + ep, r);
            if (r.acc() > best) { best = r.acc(); bestEp = ep; bestRes = r; }
        }
        System.out.printf("  ==> Epoch terbaik: %d (%.2f%%)%n", bestEp, best);

        System.out.println();
        line("=");
        System.out.printf("  MODEL TERBAIK: %s, hidden=%d, LR=%.3f, Mom=%.2f, Epoch=%d%n",
                bestAct, HIDDEN, bestLr, bestMom, bestEp);
        line("=");
        System.out.printf("  Akurasi %.2f%% | Precision(good) %.4f | Recall(good) %.4f | F1(good) %.4f | RMSE %.4f%n",
                bestRes.acc(), bestRes.prec(), bestRes.rec(), bestRes.f1(), bestRes.rmse);
        System.out.println("\n  Confusion matrix (baris = aktual, kolom = prediksi)");
        System.out.printf("             good    bad%n  good    %6d %6d%n  bad     %6d %6d%n",
                bestRes.tp, bestRes.fn, bestRes.fp, bestRes.tn);
    }

    static Result crossValidate(ArffData data, Activation act, double lr, double mom, int epochs) {
        int n = data.size();
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        Random shuffle = new Random(SEED);
        for (int i = n - 1; i > 0; i--) {
            int k = shuffle.nextInt(i + 1);
            int t = perm[i]; perm[i] = perm[k]; perm[k] = t;
        }
        Result res = new Result();
        double sq = 0;
        for (int fold = 0; fold < 10; fold++) {
            int[] tr = new int[n - n / 10 - (fold < n % 10 ? 1 : 0)];
            int[] te = new int[n - tr.length];
            int a = 0, b = 0;
            for (int i = 0; i < n; i++) {
                if (i % 10 == fold) te[b++] = perm[i]; else tr[a++] = perm[i];
            }
            Preprocessor pre = new Preprocessor(data, tr);
            double[][] X = new double[tr.length][];
            int[] y = new int[tr.length];
            for (int i = 0; i < tr.length; i++) {
                X[i] = pre.transform(data.rows.get(tr[i]));
                y[i] = data.labels.get(tr[i]) == 0 ? 1 : 0; // 1 = good
            }
            Mlp net = new Mlp(pre.dim, HIDDEN, act, lr, mom, SEED + fold);
            Random rnd = new Random(SEED + fold);
            for (int e = 0; e < epochs; e++) net.trainEpoch(X, y, rnd);
            for (int i : te) {
                double p = net.predict(pre.transform(data.rows.get(i)));
                boolean actual = data.labels.get(i) == 0;
                boolean pred = p >= 0.5;
                sq += Math.pow(p - (actual ? 1 : 0), 2);
                if (actual && pred) res.tp++;
                else if (!actual && pred) res.fp++;
                else if (!actual) res.tn++;
                else res.fn++;
            }
        }
        res.rmse = Math.sqrt(sq / n);
        return res;
    }

    static void line(String c) { System.out.println(c.repeat(86)); }

    static void header(String col) {
        System.out.printf("  %-14s | %8s | %9s | %9s | %7s | %7s%n", col, "Akurasi", "Precision", "Recall", "F1", "RMSE");
        System.out.println("  " + "-".repeat(70));
    }

    static void row(String label, Result r) {
        System.out.printf("  %-14s | %7.2f%% | %9.4f | %9.4f | %7.4f | %7.4f%n",
                label, r.acc(), r.prec(), r.rec(), r.f1(), r.rmse);
    }
}
