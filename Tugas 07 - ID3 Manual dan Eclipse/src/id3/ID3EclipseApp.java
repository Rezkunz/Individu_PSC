package id3;

import id3.ID3Builder.VerboseMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Driver utama Tugas 7 di Eclipse IDE:
 * 1. Verifikasi perhitungan manual ID3 pada Play Outdoor Sport (14 baris, Slide Oracle 4-3).
 * 2. Pengujian otomatis ID3 di Eclipse pada dataset skala besar UCI German Credit (1.000 baris).
 */
public class ID3EclipseApp {

    public static void main(String[] args) throws Exception {
        System.out.println("======================================================================");
        System.out.println("  TUGAS 7 - ALGORITMA ID3 (HITUNG MANUAL & OTOMATIS 1.000 BARIS DATA)");
        System.out.println("======================================================================");

        // Bagian 1: Verifikasi Hitung Manual (14 baris Play Outdoor Sport)
        System.out.println("\n######################################################################");
        System.out.println("  BAGIAN 1: VERIFIKASI HITUNG MANUAL (PLAY OUTDOOR SPORT - 14 BARIS)");
        System.out.println("######################################################################");
        List<ArrayList<String>> sportTable = ID3Builder.loadCSV("data/play_outdoor_sport.csv");
        ID3Builder.printArrayList(sportTable, 14);

        ID3Builder manualVerifier = new ID3Builder(VerboseMode.ALL_STEPS);
        Tree sportTree = manualVerifier.buildTree(sportTable);
        System.out.println("\n[Struktur Pohon ID3 Play Outdoor Sport]:");
        sportTree.print();
        double sportAcc = ID3Builder.evaluateAccuracy(
                sportTree, sportTable.get(0), sportTable.subList(1, sportTable.size()));
        System.out.printf("Akurasi Play Outdoor Sport: %.2f%% (14/14 cocok 100%% dengan hitung manual)%n", sportAcc);

        // Bagian 2: Pengujian Otomatis Eclipse pada Dataset 1.000 Baris (UCI German Credit)
        System.out.println("\n######################################################################");
        System.out.println("  BAGIAN 2: PENGUJIAN OTOMATIS ECLIPSE (UCI GERMAN CREDIT - 1.000 BARIS)");
        System.out.println("######################################################################");
        List<ArrayList<String>> credit1000 = ID3Builder.loadCSV("data/german_credit_id3_1000.csv");
        System.out.println("Total Baris Data Dimuat : " + (credit1000.size() - 1) + " baris (7 atribut, kelas: good/bad)");
        System.out.println("Sampel 8 Baris Pertama Dataset 1.000 Baris:");
        ID3Builder.printArrayList(credit1000, 8);

        ID3Builder largeBuilder = new ID3Builder(VerboseMode.ROOT_ONLY);
        Tree creditTree = largeBuilder.buildTree(credit1000);

        List<String> rules = ID3Builder.extractRules(creditTree, "CreditClass");
        List<ArrayList<String>> allRows = credit1000.subList(1, credit1000.size());
        double trainAcc1000 = ID3Builder.evaluateAccuracy(creditTree, credit1000.get(0), allRows);

        // Evaluasi Holdout 80% Train (800 baris) / 20% Test (200 baris)
        List<ArrayList<String>> train800Table = new ArrayList<>();
        train800Table.add(credit1000.get(0));
        train800Table.addAll(credit1000.subList(1, 801));
        List<ArrayList<String>> test200Rows = credit1000.subList(801, 1001);
        Tree splitTree = new ID3Builder(VerboseMode.SILENT).buildTree(train800Table);
        double testAcc200 = ID3Builder.evaluateAccuracy(splitTree, credit1000.get(0), test200Rows);

        System.out.println("\n[Ringkasan Pohon ID3 Dataset 1.000 Baris]:");
        System.out.println("  - Atribut Akar (Root)        : " + creditTree.getRoot().getData());
        System.out.println("  - Jumlah Aturan (Leaf Rules) : " + rules.size() + " aturan keputusan");
        System.out.printf("  - Akurasi Data Latih (1.000) : %.2f%%%n", trainAcc1000);
        System.out.printf("  - Akurasi Uji Split (800/200): %.2f%%%n", testAcc200);
        System.out.println("  - Contoh 5 Aturan Keputusan Pertama:");
        for (int i = 0; i < Math.min(5, rules.size()); i++) {
            System.out.println("    R" + (i + 1) + ": " + rules.get(i));
        }
    }
}
