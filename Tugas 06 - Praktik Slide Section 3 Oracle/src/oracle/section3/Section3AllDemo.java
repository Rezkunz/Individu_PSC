package oracle.section3;

/**
 * Runner gabungan untuk menjalankan seluruh praktik kode Slide Section 3 Oracle
 * (3-1 Binary Trees, 3-2 Recursion, dan 3-3 Tree Traversal) sekaligus.
 */
public class Section3AllDemo {
    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("  TUGAS 6 - PRAKTIK KODE SLIDE ORACLE ACADEMY SECTION 3 (LENGKAP)");
        System.out.println("======================================================================\n");

        RecursionPractice.main(args);

        System.out.println("\n======================================================================");
        System.out.println("  ORACLE SECTION 3-1 & 3-3: NodeDriver");
        System.out.println("======================================================================");
        NodeDriver.main(args);

        System.out.println("\n======================================================================");
        System.out.println("  ORACLE SECTION 3-3: TreeDriver (BTree)");
        System.out.println("======================================================================");
        TreeDriver.main(args);
    }
}
