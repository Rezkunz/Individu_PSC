package mlp;

import java.util.Random;

/**
 * MLP buatan sendiri: 1 hidden layer, 1 output sigmoid (probabilitas kelas positif),
 * loss binary cross-entropy, backpropagation SGD dengan momentum.
 */
public class Mlp {
    public enum Activation {
        SIGMOID, TANH, RELU;

        double f(double z) {
            switch (this) {
                case SIGMOID: return 1.0 / (1.0 + Math.exp(-z));
                case TANH: return Math.tanh(z);
                default: return z > 0 ? z : 0;
            }
        }

        /** Turunan dinyatakan lewat output a = f(z). */
        double df(double a) {
            switch (this) {
                case SIGMOID: return a * (1 - a);
                case TANH: return 1 - a * a;
                default: return a > 0 ? 1 : 0;
            }
        }
    }

    private final int in, hid;
    private final Activation act;
    private final double lr, momentum;
    private final double[][] w1, v1;   // [hid][in]
    private final double[] b1, vb1;
    private final double[] w2, v2;     // [hid]
    private double b2, vb2;
    private final double[] h;          // aktivasi hidden terakhir

    public Mlp(int in, int hid, Activation act, double lr, double momentum, long seed) {
        this.in = in; this.hid = hid; this.act = act; this.lr = lr; this.momentum = momentum;
        Random r = new Random(seed);
        w1 = new double[hid][in]; v1 = new double[hid][in];
        b1 = new double[hid]; vb1 = new double[hid];
        w2 = new double[hid]; v2 = new double[hid];
        h = new double[hid];
        // He untuk ReLU, Xavier untuk sigmoid/tanh
        double s1 = Math.sqrt((act == Activation.RELU ? 2.0 : 1.0) / in);
        double s2 = Math.sqrt(1.0 / hid);
        for (int j = 0; j < hid; j++) {
            for (int i = 0; i < in; i++) w1[j][i] = r.nextGaussian() * s1;
            w2[j] = r.nextGaussian() * s2;
        }
    }

    public double predict(double[] x) {
        double z2 = b2;
        for (int j = 0; j < hid; j++) {
            double z = b1[j];
            for (int i = 0; i < in; i++) z += w1[j][i] * x[i];
            h[j] = act.f(z);
            z2 += w2[j] * h[j];
        }
        return 1.0 / (1.0 + Math.exp(-z2));
    }

    /** Satu epoch SGD (urutan diacak). Mengembalikan rata-rata cross-entropy. */
    public double trainEpoch(double[][] X, int[] y, Random rnd) {
        int n = X.length;
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int k = rnd.nextInt(i + 1);
            int t = order[i]; order[i] = order[k]; order[k] = t;
        }
        double loss = 0;
        for (int idx : order) {
            double[] x = X[idx];
            double p = predict(x);
            double target = y[idx];
            loss += -(target * Math.log(p + 1e-12) + (1 - target) * Math.log(1 - p + 1e-12));

            double d2 = p - target; // dL/dz2 untuk sigmoid + cross-entropy
            for (int j = 0; j < hid; j++) {
                double d1 = d2 * w2[j] * act.df(h[j]);
                v2[j] = momentum * v2[j] - lr * d2 * h[j];
                for (int i = 0; i < in; i++) {
                    v1[j][i] = momentum * v1[j][i] - lr * d1 * x[i];
                    w1[j][i] += v1[j][i];
                }
                vb1[j] = momentum * vb1[j] - lr * d1;
                b1[j] += vb1[j];
                w2[j] += v2[j];
            }
            vb2 = momentum * vb2 - lr * d2;
            b2 += vb2;
        }
        return loss / n;
    }
}
