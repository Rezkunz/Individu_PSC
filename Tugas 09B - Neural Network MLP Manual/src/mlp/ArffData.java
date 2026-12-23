package mlp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Pembaca ARFF minimal: atribut numerik (real/numeric) dan nominal, kelas = atribut terakhir. */
public class ArffData {
    public final List<String> names = new ArrayList<>();
    /** null untuk atribut numerik, daftar nilai untuk nominal. */
    public final List<List<String>> nominal = new ArrayList<>();
    public final List<double[]> rows = new ArrayList<>();
    public final List<Integer> labels = new ArrayList<>();
    public List<String> classValues;

    public static ArffData load(String path) throws IOException {
        ArffData d = new ArffData();
        boolean inData = false;
        for (String raw : Files.readAllLines(Paths.get(path), StandardCharsets.ISO_8859_1)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("%")) continue;
            if (inData) {
                d.addRow(tokens(line));
            } else if (line.toLowerCase().startsWith("@attribute")) {
                d.addAttribute(line);
            } else if (line.toLowerCase().startsWith("@data")) {
                inData = true;
            }
        }
        return d;
    }

    private void addAttribute(String line) {
        List<String> t = tokens(line.substring("@attribute".length()).trim().replaceFirst("\\s+", ","));
        String name = t.get(0);
        String rest = line.substring(line.indexOf('{') >= 0 ? line.indexOf('{') : line.length());
        if (rest.startsWith("{")) {
            List<String> vals = tokens(rest.substring(1, rest.lastIndexOf('}')));
            names.add(name);
            nominal.add(vals);
        } else {
            names.add(name);
            nominal.add(null);
        }
    }

    private void addRow(List<String> t) {
        int n = names.size() - 1;
        double[] x = new double[n];
        for (int i = 0; i < n; i++) {
            List<String> vals = nominal.get(i);
            x[i] = vals == null ? Double.parseDouble(t.get(i)) : vals.indexOf(t.get(i));
        }
        classValues = nominal.get(n);
        rows.add(x);
        labels.add(classValues.indexOf(t.get(n)));
    }

    /** Pisah berdasarkan koma, hormati tanda kutip tunggal. */
    private static List<String> tokens(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q = false;
        for (char c : s.toCharArray()) {
            if (c == '\'') q = !q;
            else if (c == ',' && !q) { out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString().trim());
        return out;
    }

    public int size() { return rows.size(); }
}
