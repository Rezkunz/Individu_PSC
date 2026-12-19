package tree;

import java.util.Scanner;

/**
 * Aplikasi utama Tugas 5: Binary Tree dengan jumlah node fleksibel,
 * eksekusi algoritma tree traversal, dan penampilan struktur pohon.
 *
 * Cara menjalankan:
 * - Tanpa argumen (di Eclipse / terminal): menjalankan contoh demonstrasi
 *   lalu masuk ke menu interaktif agar jumlah node N bisa diinput bebas.
 * - Argumen "--demo": menjalankan skenario uji otomatis dengan berbagai ukuran node (N=6, N=10, N=13)
 *   tanpa menunggu input keyboard.
 */
public class FlexibleBinaryTreeApp {

    public static void main(String[] args) {
        printBanner();
        runDemonstrationScenarios();

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            System.out.println("\n[Mode --demo selesai dijalankan]");
            return;
        }

        runInteractiveMenu();
    }

    private static void printBanner() {
        System.out.println("==========================================================================");
        System.out.println("  TUGAS 5 - BINARY TREE DENGAN JUMLAH NODE FLEKSIBEL & TREE TRAVERSAL");
        System.out.println("==========================================================================");
    }

    private static void runDemonstrationScenarios() {
        // Skenario 1: Complete Binary Tree dengan N = 6 node
        FlexibleBinaryTree levelTree = new FlexibleBinaryTree();
        int[] data6 = {10, 20, 30, 40, 50, 60};
        for (int val : data6) {
            levelTree.insertLevelOrder(val);
        }
        displayFullReport("DEMO 1: Level-Order Binary Tree (Fleksibel N = 6 Node)", levelTree);

        // Skenario 2: Binary Search Tree dengan N = 11 node
        FlexibleBinaryTree bstTree = new FlexibleBinaryTree();
        int[] data11 = {50, 30, 75, 20, 40, 65, 85, 15, 35, 70, 95};
        for (int val : data11) {
            bstTree.insertBST(val);
        }
        displayFullReport("DEMO 2: Binary Search Tree Dinamis (Fleksibel N = 11 Node)", bstTree);
    }

    public static void displayFullReport(String title, FlexibleBinaryTree tree) {
        System.out.println("\n--------------------------------------------------------------------------");
        System.out.println("  " + title);
        System.out.println("--------------------------------------------------------------------------");
        System.out.println("Jumlah Node  : " + tree.countNodes());
        System.out.println("Tinggi Pohon : " + tree.getHeight());
        System.out.println("Simpul Daun  : " + tree.getLeafNodes());

        System.out.println("\n[1] Struktur Pohon Vertikal (Top-Down):");
        tree.printTopDownDiagram();

        System.out.println("\n[2] Struktur Pohon Horizontal ([R]=Anak Kanan, [L]=Anak Kiri):");
        tree.printHorizontalDiagram();

        System.out.println("\n[3] Hasil Algoritma Tree Traversal:");
        System.out.println("  - Pre-Order   (Root -> Left -> Right) : "
                + FlexibleBinaryTree.formatSequence(tree.traversePreOrder()));
        System.out.println("  - In-Order    (Left -> Root -> Right) : "
                + FlexibleBinaryTree.formatSequence(tree.traverseInOrder()));
        System.out.println("  - Post-Order  (Left -> Right -> Root) : "
                + FlexibleBinaryTree.formatSequence(tree.traversePostOrder()));
        System.out.println("  - Level-Order (Per Level / BFS)       : "
                + FlexibleBinaryTree.formatSequence(tree.traverseLevelOrder()));
    }

    private static void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        FlexibleBinaryTree customTree = new FlexibleBinaryTree();

        while (true) {
            System.out.println("\n==========================================================================");
            System.out.println("  MENU INTERAKTIF - BUAT BINARY TREE DENGAN JUMLAH NODE FLEKSIBEL");
            System.out.println("==========================================================================");
            System.out.println("  1. Buat Binary Tree Level-Order dengan N node (input jumlah N bebas)");
            System.out.println("  2. Buat Binary Search Tree (BST) dengan N node (input jumlah N bebas)");
            System.out.println("  3. Susun Binary Tree Manual (tentukan Root & posisi Kiri/Kanan tiap node)");
            System.out.println("  4. Tambah 1 node baru ke pohon aktif saat ini");
            System.out.println("  5. Tampilkan Struktur Pohon & Hasil Traversal pohon aktif");
            System.out.println("  0. Keluar");
            System.out.print("Pilih menu [0-5]: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            if ("0".equals(choice)) {
                System.out.println("Program selesai.");
                break;
            } else if ("1".equals(choice) || "2".equals(choice)) {
                boolean isBST = "2".equals(choice);
                int n = readPositiveInt(scanner, "Masukkan jumlah node (N): ");
                if (n <= 0) {
                    continue;
                }
                customTree.clear();
                System.out.print("Input nilai manual (M) atau generate otomatis 1..N (O)? [M/O]: ");
                String mode = scanner.nextLine().trim();

                if ("O".equalsIgnoreCase(mode)) {
                    for (int i = 1; i <= n; i++) {
                        int val = isBST ? ((i * 37) % (n * 10) + 1) : (i * 10);
                        if (isBST) {
                            customTree.insertBST(val);
                        } else {
                            customTree.insertLevelOrder(val);
                        }
                    }
                } else {
                    for (int i = 1; i <= n; i++) {
                        int val = readAnyInt(scanner, "  Nilai node ke-" + i + " dari " + n + ": ");
                        if (isBST) {
                            customTree.insertBST(val);
                        } else {
                            customTree.insertLevelOrder(val);
                        }
                    }
                }
                String label = isBST
                        ? "POHON AKTIF: Binary Search Tree (" + customTree.countNodes() + " Node)"
                        : "POHON AKTIF: Level-Order Binary Tree (" + customTree.countNodes() + " Node)";
                displayFullReport(label, customTree);

            } else if ("3".equals(choice)) {
                int n = readPositiveInt(scanner, "Masukkan total jumlah node (N >= 1): ");
                if (n <= 0) {
                    continue;
                }
                customTree.clear();
                int rootVal = readAnyInt(scanner, "  Masukkan nilai ROOT (node ke-1): ");
                customTree.setRootValue(rootVal);

                int added = 1;
                while (added < n) {
                    System.out.println("\n  Struktur saat ini (" + added + "/" + n + " node):");
                    customTree.printHorizontalDiagram();
                    int parentVal = readAnyInt(scanner, "  Pilih nilai parent untuk node ke-" + (added + 1) + ": ");
                    System.out.print("  Letakkan di cabang Kiri (L) atau Kanan (R)? [L/R]: ");
                    String side = scanner.nextLine().trim();
                    boolean placeLeft = !"R".equalsIgnoreCase(side);
                    int childVal = readAnyInt(scanner, "  Masukkan nilai node baru: ");

                    if (customTree.insertCustomChild(parentVal, childVal, placeLeft)) {
                        added++;
                    } else {
                        System.out.println("  [!] Gagal: parent tidak ditemukan atau cabang tersebut sudah terisi. Coba lagi.");
                    }
                }
                displayFullReport("POHON AKTIF: Custom Binary Tree (" + customTree.countNodes() + " Node)", customTree);

            } else if ("4".equals(choice)) {
                int val = readAnyInt(scanner, "Masukkan nilai node baru: ");
                System.out.print("Sisipkan secara Level-Order (L) atau BST (B)? [L/B]: ");
                String method = scanner.nextLine().trim();
                if ("B".equalsIgnoreCase(method)) {
                    customTree.insertBST(val);
                } else {
                    customTree.insertLevelOrder(val);
                }
                displayFullReport("POHON AKTIF SETELAH TAMBAH NODE (" + customTree.countNodes() + " Node)", customTree);

            } else if ("5".equals(choice)) {
                displayFullReport("POHON AKTIF SAAT INI (" + customTree.countNodes() + " Node)", customTree);
            } else {
                System.out.println("Pilihan tidak dikenali, silakan pilih 0-5.");
            }
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return -1;
            }
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val > 0) {
                    return val;
                }
                System.out.println("  [!] Masukkan bilangan bulat positif (>= 1).");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Input bukan angka yang valid.");
            }
        }
    }

    private static int readAnyInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Input bukan bilangan bulat yang valid.");
            }
        }
    }
}
