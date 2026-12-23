package praktikum;

import bsh.Interpreter;
import iweb2.util.config.IWeb2Config;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

// Menjalankan script BeanShell praktikum modul 2, 3, dan 4.
// Argumen 2, 3, atau 4 untuk memilih satu modul; tanpa argumen semua dijalankan.
public class PraktikumAllModulesRunner {

    public static void main(String[] args) throws Exception {
        String filter = args.length > 0 ? args[0].toLowerCase() : "all";

        if ("all".equals(filter) || "2".equals(filter) || "modul2".equals(filter)) {
            runModul2();
        }
        if ("all".equals(filter) || "3".equals(filter) || "modul3".equals(filter)) {
            runModul3();
        }
        if ("all".equals(filter) || "4".equals(filter) || "modul4".equals(filter)) {
            runModul4();
        }
    }

    private static void runModul2() throws Exception {
        System.out.println("==========================================================================");
        System.out.println("  PRAKTIKUM MODUL 2 (WEEK 7): FRAUD DETECTION DENGAN NEURAL NETWORK");
        System.out.println("==========================================================================");

        Interpreter bsh = new Interpreter();
        bsh.source("scripts/modul2_fraud_nn.bsh");

        // Uji noise: ganti nama toko di data uji, lalu evaluasi ulang.
        System.out.println("\n--- Langkah 11: Uji Generalisasi dengan Noise ('BLACK DIAMOND COFFEE' -> 'SOME DUDE') ---");
        File testFile = new File(IWeb2Config.getHome() + "/data/ch05/fraud/test-txns.txt");
        File backupFile = new File(IWeb2Config.getHome() + "/data/ch05/fraud/test-txns-original.txt");
        if (!backupFile.exists()) {
            Files.copy(testFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        String originalContent = new String(Files.readAllBytes(backupFile.toPath()), StandardCharsets.UTF_8);
        String noisyContent = originalContent.replace("BLACK DIAMOND COFFEE", "SOME DUDE");

        try {
            Files.write(testFile.toPath(), noisyContent.getBytes(StandardCharsets.UTF_8));
            bsh.eval("testDS = TransactionLoader.loadTestDataset();");
            bsh.eval("auditor = new FraudErrorEstimator(testDS, nnClone);");
            bsh.eval("auditor.run();");
        } finally {
            // File data uji dikembalikan ke isi asli, juga kalau evaluasinya gagal.
            Files.write(testFile.toPath(), originalContent.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void runModul3() throws Exception {
        System.out.println("\n==========================================================================");
        System.out.println("  PRAKTIKUM MODUL 3 (WEEK 9): CREDIT WORTHINESS EVALUATION (DECISION TREE)");
        System.out.println("==========================================================================");

        Interpreter bsh = new Interpreter();
        bsh.source("scripts/modul3_credit_dt.bsh");
    }

    private static void runModul4() throws Exception {
        System.out.println("\n==========================================================================");
        System.out.println("  PRAKTIKUM MODUL 4 (WEEK 9): CLUSTERING (K-MEANS, ROCK, DBSCAN)");
        System.out.println("==========================================================================");

        Interpreter bsh = new Interpreter();
        bsh.source("scripts/modul4_clustering.bsh");
    }
}
