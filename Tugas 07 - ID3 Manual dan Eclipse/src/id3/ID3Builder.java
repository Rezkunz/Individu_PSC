package id3;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

// Algoritma ID3: pilih atribut dengan information gain terbesar, ulangi di tiap cabang.
public class ID3Builder {

    public enum VerboseMode {
        ALL_STEPS,
        ROOT_ONLY,
        SILENT
    }

    private final VerboseMode verboseMode;

    public ID3Builder(VerboseMode verboseMode) {
        this.verboseMode = verboseMode;
    }

    // Baris pertama CSV adalah nama kolom, kolom terakhir adalah kelas.
    public static List<ArrayList<String>> loadCSV(String filepath) throws FileNotFoundException {
        List<ArrayList<String>> data = new ArrayList<>();
        try (Scanner scan = new Scanner(new File(filepath), "UTF-8")) {
            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                ArrayList<String> row = new ArrayList<>();
                for (String p : parts) {
                    row.add(p.trim());
                }
                data.add(row);
            }
        }
        if (data.size() < 2 || data.get(0).size() < 2) {
            throw new IllegalArgumentException("Dataset CSV tidak valid atau tidak memiliki baris data.");
        }
        return data;
    }

    public static void printArrayList(List<ArrayList<String>> data, int maxRowsToShow) {
        int limit = Math.min(data.size(), maxRowsToShow + 1);
        List<ArrayList<String>> slice = data.subList(0, limit);

        List<Integer> maxColWidths = new ArrayList<>();
        for (ArrayList<String> row : slice) {
            for (int col = 0; col < row.size(); col++) {
                int len = row.get(col).length();
                if (maxColWidths.size() <= col) {
                    maxColWidths.add(len);
                } else if (len > maxColWidths.get(col)) {
                    maxColWidths.set(col, len);
                }
            }
        }

        for (int r = 0; r < slice.size(); r++) {
            ArrayList<String> row = slice.get(r);
            for (int col = 0; col < row.size(); col++) {
                String format = "| %-" + maxColWidths.get(col) + "s ";
                System.out.printf(format, row.get(col));
            }
            System.out.println("|");
            if (r == 0) {
                for (int w : maxColWidths) {
                    System.out.print("+" + "-".repeat(w + 2));
                }
                System.out.println("+");
            }
        }
        if (data.size() > limit) {
            System.out.println("  ... (" + (data.size() - limit) + " baris berikutnya dari total "
                    + (data.size() - 1) + " baris data) ...");
        }
    }

    public Tree buildTree(List<ArrayList<String>> fullTable) {
        List<String> headers = fullTable.get(0);
        List<ArrayList<String>> rows = new ArrayList<>(fullTable.subList(1, fullTable.size()));

        List<Integer> candidateCols = new ArrayList<>();
        for (int i = 0; i < headers.size() - 1; i++) {
            candidateCols.add(i);
        }

        // Kolom kelas tidak ikut jadi kandidat atribut.
        Tree tree = new Tree();
        Node root = buildRecursive(rows, headers, candidateCols, "ROOT", true);
        tree.setRoot(root);
        return tree;
    }

    private Node buildRecursive(
            List<ArrayList<String>> rows,
            List<String> headers,
            List<Integer> availableCols,
            String contextLabel,
            boolean isRoot) {

        boolean show = (verboseMode == VerboseMode.ALL_STEPS)
                || (verboseMode == VerboseMode.ROOT_ONLY && isRoot);

        int targetCol = headers.size() - 1;
        Map<String, Integer> classCounts = countOutcomes(rows, targetCol);
        String majority = getMajorityClass(classCounts);

        // Semua baris satu kelas: jadikan daun.
        if (classCounts.size() == 1) {
            String pureClass = classCounts.keySet().iterator().next();
            if (verboseMode == VerboseMode.ALL_STEPS) {
                System.out.printf("  [%s] Murni 1 kelas (%d baris) -> Daun: %s%n",
                        contextLabel, rows.size(), pureClass);
            }
            Node leaf = new Node(pureClass, NodeType.LEAFNODE);
            leaf.setFallbackClass(pureClass);
            return leaf;
        }

        // Atribut habis: pakai kelas terbanyak.
        if (availableCols.isEmpty()) {
            Node leaf = new Node(majority, NodeType.LEAFNODE);
            leaf.setFallbackClass(majority);
            return leaf;
        }

        double baseEntropy = calculateEntropy(classCounts, rows.size());
        if (show) {
            System.out.println("\n----------------------------------------------------------------------");
            System.out.printf("Konteks Cabang : %s (Jumlah baris = %d, Distribusi = %s)%n",
                    contextLabel, rows.size(), classCounts);
            System.out.printf("Entropy(S)     : %.4f%n", baseEntropy);
        }

        int bestCol = -1;
        double bestGain = -1.0;

        // Gain = entropy sebelum dibagi - rata-rata berbobot entropy sesudahnya.
        for (int col : availableCols) {
            String attrName = headers.get(col);
            Map<String, List<ArrayList<String>>> partitions = partitionByColumn(rows, col);

            double weightedEntropy = 0.0;
            StringBuilder detail = new StringBuilder();

            for (Map.Entry<String, List<ArrayList<String>>> entry : partitions.entrySet()) {
                String val = entry.getKey();
                List<ArrayList<String>> subRows = entry.getValue();
                Map<String, Integer> subCounts = countOutcomes(subRows, targetCol);
                double subEntropy = calculateEntropy(subCounts, subRows.size());
                double weight = (double) subRows.size() / rows.size();
                weightedEntropy += weight * subEntropy;

                if (verboseMode == VerboseMode.ALL_STEPS) {
                    detail.append(String.format("      - %-14s (%3d/%3d) %s -> Entropy = %.4f%n",
                            val, subRows.size(), rows.size(), subCounts, subEntropy));
                }
            }

            double gain = baseEntropy - weightedEntropy;
            if (show) {
                System.out.printf("  * Atribut %-16s : Gain(S, %s) = %.4f - %.4f = %.4f%n",
                        attrName, attrName, baseEntropy, weightedEntropy, gain);
                if (verboseMode == VerboseMode.ALL_STEPS) {
                    System.out.print(detail);
                }
            }

            if (gain > bestGain) {
                bestGain = gain;
                bestCol = col;
            }
        }

        String chosenAttr = headers.get(bestCol);
        if (show) {
            System.out.printf("  ==> Atribut Terpilih: %s (Gain tertinggi = %.4f)%n", chosenAttr, bestGain);
        }

        Node attrNode = new Node(chosenAttr, isRoot ? NodeType.ROOTNODE : NodeType.BRANCH);
        attrNode.setFallbackClass(majority);
        Map<String, List<ArrayList<String>>> bestPartitions = partitionByColumn(rows, bestCol);

        // Atribut yang sudah dipakai tidak dipakai lagi di cabang bawahnya.
        List<Integer> nextCols = new ArrayList<>(availableCols);
        nextCols.remove(Integer.valueOf(bestCol));

        for (Map.Entry<String, List<ArrayList<String>>> entry : bestPartitions.entrySet()) {
            String branchValue = entry.getKey();
            List<ArrayList<String>> subRows = entry.getValue();

            Node valueBranchNode = new Node(branchValue, NodeType.BRANCH);
            valueBranchNode.setFallbackClass(majority);
            Node childDecision = buildRecursive(
                    subRows,
                    headers,
                    nextCols,
                    contextLabel + " -> " + chosenAttr + "=" + branchValue,
                    false
            );
            valueBranchNode.addChild(childDecision);
            attrNode.addChild(valueBranchNode);
        }

        return attrNode;
    }

    // Entropy = -sum(p * log2 p). 0 berarti satu kelas saja.
    public static double calculateEntropy(Map<String, Integer> counts, int total) {
        if (total == 0) {
            return 0.0;
        }
        double entropy = 0.0;
        for (int count : counts.values()) {
            if (count > 0) {
                double p = (double) count / total;
                entropy -= p * (Math.log(p) / Math.log(2.0));
            }
        }
        return entropy;
    }

    private Map<String, Integer> countOutcomes(List<ArrayList<String>> rows, int targetCol) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ArrayList<String> row : rows) {
            String label = row.get(targetCol);
            counts.put(label, counts.getOrDefault(label, 0) + 1);
        }
        return counts;
    }

    private Map<String, List<ArrayList<String>>> partitionByColumn(List<ArrayList<String>> rows, int col) {
        Map<String, List<ArrayList<String>>> map = new LinkedHashMap<>();
        Set<String> distinctValues = new LinkedHashSet<>();
        for (ArrayList<String> row : rows) {
            distinctValues.add(row.get(col));
        }
        for (String val : distinctValues) {
            map.put(val, new ArrayList<>());
        }
        for (ArrayList<String> row : rows) {
            map.get(row.get(col)).add(row);
        }
        return map;
    }

    private String getMajorityClass(Map<String, Integer> counts) {
        String bestLabel = null;
        int max = -1;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                bestLabel = e.getKey();
            }
        }
        return bestLabel;
    }

    // Nilai yang tidak ada di pohon dijawab dengan kelas terbanyak di node itu.
    public static String predict(Tree tree, List<String> headers, List<String> instance) {
        Node current = tree.getRoot();
        while (current != null && current.getType() != NodeType.LEAFNODE) {
            String attrName = current.getData();
            int colIdx = headers.indexOf(attrName);
            if (colIdx < 0) {
                return current.getFallbackClass();
            }
            String val = instance.get(colIdx);

            Node matchedBranch = null;
            for (Node branch : current.getChildren()) {
                if (branch.getData().equals(val)) {
                    matchedBranch = branch;
                    break;
                }
            }
            if (matchedBranch == null || matchedBranch.getChildren().isEmpty()) {
                return current.getFallbackClass();
            }
            current = matchedBranch.getChildren().get(0);
        }
        return current != null ? current.getData() : "UNKNOWN";
    }

    // Tiap jalur dari akar ke daun menjadi satu aturan IF-THEN.
    public static List<String> extractRules(Tree tree, String targetName) {
        List<String> rules = new ArrayList<>();
        if (tree.getRoot() != null) {
            collectRules(tree.getRoot(), new ArrayList<>(), targetName, rules);
        }
        return rules;
    }

    private static void collectRules(Node node, List<String> conditions, String targetName, List<String> out) {
        if (node.getType() == NodeType.LEAFNODE) {
            String condStr = conditions.isEmpty() ? "TRUE" : String.join(" AND ", conditions);
            out.add("IF " + condStr + " THEN " + targetName + " = " + node.getData());
            return;
        }
        String attrName = node.getData();
        for (Node branch : node.getChildren()) {
            List<String> nextCond = new ArrayList<>(conditions);
            nextCond.add("(" + attrName + " = " + branch.getData() + ")");
            for (Node child : branch.getChildren()) {
                collectRules(child, nextCond, targetName, out);
            }
        }
    }

    public static double evaluateAccuracy(Tree tree, List<String> headers, List<ArrayList<String>> rows) {
        int targetCol = headers.size() - 1;
        int correct = 0;
        for (ArrayList<String> row : rows) {
            String actual = row.get(targetCol);
            String predicted = predict(tree, headers, row);
            if (actual.equals(predicted)) {
                correct++;
            }
        }
        return (100.0 * correct) / rows.size();
    }
}
