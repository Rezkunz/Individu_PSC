package mlp;

/** Numerik di-standardisasi (z-score), nominal di-one-hot. Statistik hanya dari data latih. */
public class Preprocessor {
    private final ArffData meta;
    private final double[] mean, std;
    private final int[] offset;
    public final int dim;

    public Preprocessor(ArffData meta, int[] trainIdx) {
        this.meta = meta;
        int n = meta.names.size() - 1;
        mean = new double[n];
        std = new double[n];
        offset = new int[n];
        int d = 0;
        for (int j = 0; j < n; j++) {
            offset[j] = d;
            if (meta.nominal.get(j) == null) {
                double s = 0;
                for (int i : trainIdx) s += meta.rows.get(i)[j];
                mean[j] = s / trainIdx.length;
                double v = 0;
                for (int i : trainIdx) v += Math.pow(meta.rows.get(i)[j] - mean[j], 2);
                std[j] = Math.max(Math.sqrt(v / trainIdx.length), 1e-9);
                d++;
            } else {
                d += meta.nominal.get(j).size();
            }
        }
        dim = d;
    }

    public double[] transform(double[] raw) {
        double[] x = new double[dim];
        for (int j = 0; j < raw.length; j++) {
            if (meta.nominal.get(j) == null) x[offset[j]] = (raw[j] - mean[j]) / std[j];
            else x[offset[j] + (int) raw[j]] = 1.0;
        }
        return x;
    }
}
