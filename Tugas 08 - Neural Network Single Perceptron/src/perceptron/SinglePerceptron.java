package perceptron;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Implementasi Single Layer Perceptron (Rosenblatt Perceptron) dari nol (from scratch).
 * Aturan pembelajaran:
 *   net = sum(w_i * x_i) + bias
 *   y   = 1 jika net >= 0, selain itu 0 (Step Activation Function)
 *   err = target - y
 *   w_i = w_i + learningRate * err * x_i
 *   b   = b   + learningRate * err
 */
public class SinglePerceptron {
    private final double[] weights;
    private double bias;
    private final double learningRate;
    private final int maxEpochs;
    private final List<Integer> misclassifiedHistory = new ArrayList<>();
    private int epochsRun = 0;
    private boolean converged = false;

    public SinglePerceptron(int inputSize, double learningRate, int maxEpochs, double[] initialWeights, double initialBias) {
        if (initialWeights != null && initialWeights.length == inputSize) {
            this.weights = Arrays.copyOf(initialWeights, inputSize);
        } else {
            this.weights = new double[inputSize];
        }
        this.bias = initialBias;
        this.learningRate = learningRate;
        this.maxEpochs = maxEpochs;
    }

    public double computeNet(double[] x) {
        double sum = bias;
        for (int i = 0; i < weights.length; i++) {
            sum += weights[i] * x[i];
        }
        return sum;
    }

    public int activate(double net) {
        return net >= 0.0 ? 1 : 0;
    }

    public int predict(double[] x) {
        return activate(computeNet(x));
    }

    public void train(double[][] inputs, int[] targets, boolean printStepTable) {
        misclassifiedHistory.clear();
        converged = false;
        epochsRun = 0;

        if (printStepTable && weights.length == 2) {
            System.out.println("  +-------+---------+--------+---------+--------+-------+--------------------+");
            System.out.println("  | Epoch | (x1,x2) | Target | Net (z) | Out(y) | Error | Bobot Baru (w1,w2,b)|");
            System.out.println("  +-------+---------+--------+---------+--------+-------+--------------------+");
        }

        for (int epoch = 1; epoch <= maxEpochs; epoch++) {
            epochsRun = epoch;
            int totalErrors = 0;

            for (int i = 0; i < inputs.length; i++) {
                double[] x = inputs[i];
                int target = targets[i];
                double net = computeNet(x);
                int y = activate(net);
                int error = target - y;

                if (error != 0) {
                    totalErrors++;
                    for (int j = 0; j < weights.length; j++) {
                        weights[j] += learningRate * error * x[j];
                    }
                    bias += learningRate * error;
                }

                if (printStepTable && weights.length == 2) {
                    System.out.printf("  | %5d | (%.0f, %.0f)  |   %2d   | %7.2f |   %2d   |  %2d   | (%5.2f,%5.2f,%5.2f)|%n",
                            epoch, x[0], x[1], target, net, y, error, weights[0], weights[1], bias);
                }
            }

            misclassifiedHistory.add(totalErrors);
            if (totalErrors == 0) {
                converged = true;
                break;
            }
        }

        if (printStepTable && weights.length == 2) {
            System.out.println("  +-------+---------+--------+---------+--------+-------+--------------------+");
        }
    }

    public double evaluateAccuracy(double[][] inputs, int[] targets) {
        int correct = 0;
        for (int i = 0; i < inputs.length; i++) {
            if (predict(inputs[i]) == targets[i]) {
                correct++;
            }
        }
        return (100.0 * correct) / inputs.length;
    }

    public double[] getWeights() {
        return Arrays.copyOf(weights, weights.length);
    }

    public double getBias() {
        return bias;
    }

    public List<Integer> getMisclassifiedHistory() {
        return misclassifiedHistory;
    }

    public int getEpochsRun() {
        return epochsRun;
    }

    public boolean isConverged() {
        return converged;
    }
}
