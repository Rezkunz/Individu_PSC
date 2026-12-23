package nn.activation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Satu neuron dengan 6 pilihan fungsi aktivasi.
// Aturan belajar: e = y - yHat, W = W + lr*x*e, b = b + lr*e.
public class Neuron2 {

    public enum ActivationType {
        STEP("Step (Threshold)"),
        SIGMOID("Sigmoid"),
        TANH("Tanh"),
        RELU("ReLU"),
        LEAKY_RELU("Leaky ReLU"),
        LINEAR("Linear");

        public final String label;

        ActivationType(String label) {
            this.label = label;
        }

        // Mengubah net (jumlah berbobot) jadi output neuron.
        public double activate(double net) {
            switch (this) {
                case STEP:
                    return net >= 0.0 ? 1.0 : 0.0;
                case SIGMOID:
                    return 1.0 / (1.0 + Math.exp(-clamp(net, -30.0, 30.0)));
                case TANH:
                    // Diskalakan dari [-1, 1] ke [0, 1] untuk target biner {0, 1}
                    return 0.5 * (Math.tanh(clamp(net, -20.0, 20.0)) + 1.0);
                case RELU:
                    // Shifted/clipped ke rentang [0, 1] sekitar titik potong 0
                    return Math.min(1.0, Math.max(0.0, net + 0.5));
                case LEAKY_RELU: {
                    double z = net + 0.5;
                    double out = z >= 0.0 ? z : 0.05 * z;
                    return Math.min(1.2, Math.max(-0.2, out));
                }
                case LINEAR:
                default:
                    return clamp(0.5 + 0.35 * net, -1.0, 2.0);
            }
        }

        // Membatasi nilai agar Math.exp tidak overflow.
        private static double clamp(double v, double lo, double hi) {
            return Math.max(lo, Math.min(hi, v));
        }
    }

    private final double[] weights;
    private double bias;
    private final ActivationType activation;
    private final List<Double> mseHistory = new ArrayList<>();

    public Neuron2(int numInputs, ActivationType activation, double[] initWeights, double initBias) {
        this.weights = Arrays.copyOf(initWeights, numInputs);
        this.bias = initBias;
        this.activation = activation;
    }

    public double computeNet(double[] inputs) {
        double sum = bias;
        for (int i = 0; i < weights.length; i++) {
            sum += inputs[i] * weights[i];
        }
        return sum;
    }

    public double feedforward(double[] inputs) {
        return activation.activate(computeNet(inputs));
    }

    // Output >= 0,5 dianggap kelas 1.
    public int classify(double[] inputs) {
        return feedforward(inputs) >= 0.5 ? 1 : 0;
    }

    public void train(double[][] inputs, double[] targets, double learningRate, int epochs) {
        mseHistory.clear();
        int n = inputs.length;
        // Data besar: lr dibagi (n * 0,05), jadi untuk 1.000 baris lr dibagi 50.
        double effectiveLr = n > 50 ? (learningRate / (n * 0.05)) : learningRate;

        for (int ep = 0; ep < epochs; ep++) {
            double sumSqError = 0.0;
            for (int i = 0; i < n; i++) {
                double yHat = feedforward(inputs[i]);
                double e = targets[i] - yHat; // e = y - y_2 sesuai papan tulis
                sumSqError += e * e;

                for (int j = 0; j < weights.length; j++) {
                    double delta = effectiveLr * inputs[i][j] * e; // delta = lr * x * e
                    weights[j] = weights[j] + delta;               // W = W + delta
                }
                double deltaBias = effectiveLr * e;                // b = b + delta
                bias = bias + deltaBias;
            }
            mseHistory.add(sumSqError / n);
        }
    }

    public double evaluateAccuracy(double[][] inputs, double[] targets) {
        int correct = 0;
        for (int i = 0; i < inputs.length; i++) {
            if (classify(inputs[i]) == (int) Math.round(targets[i])) {
                correct++;
            }
        }
        return 100.0 * correct / inputs.length;
    }

    public List<Double> getMseHistory() {
        return mseHistory;
    }

    public double[] getWeights() {
        return Arrays.copyOf(weights, weights.length);
    }

    public double getBias() {
        return bias;
    }
}
