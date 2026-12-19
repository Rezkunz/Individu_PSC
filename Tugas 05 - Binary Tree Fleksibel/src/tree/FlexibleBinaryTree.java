package tree;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Struktur data Binary Tree dengan jumlah node fleksibel,
 * mendukung berbagai metode penyisipan, 4 algoritma traversal,
 * dan visualisasi struktur pohon di console.
 */
public class FlexibleBinaryTree {
    private TreeNode root;

    public FlexibleBinaryTree() {
        this.root = null;
    }

    public TreeNode getRoot() {
        return root;
    }

    public void clear() {
        this.root = null;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Menyisipkan node secara Level-Order (Breadth-First) sehingga jumlah node
     * berapa pun akan membentuk Complete Binary Tree yang rapi dari atas ke bawah,
     * kiri ke kanan.
     */
    public void insertLevelOrder(int value) {
        TreeNode newNode = new TreeNode(value);
        if (root == null) {
            root = newNode;
            return;
        }

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode current = queue.poll();
            if (current.getLeft() == null) {
                current.setLeft(newNode);
                return;
            } else {
                queue.offer(current.getLeft());
            }

            if (current.getRight() == null) {
                current.setRight(newNode);
                return;
            } else {
                queue.offer(current.getRight());
            }
        }
    }

    /**
     * Menyisipkan node mengikuti aturan Binary Search Tree (BST):
     * nilai lebih kecil ke cabang kiri, nilai lebih besar/sama ke cabang kanan.
     */
    public void insertBST(int value) {
        root = insertBSTRecursive(root, value);
    }

    private TreeNode insertBSTRecursive(TreeNode current, int value) {
        if (current == null) {
            return new TreeNode(value);
        }
        if (value < current.getData()) {
            current.setLeft(insertBSTRecursive(current.getLeft(), value));
        } else {
            current.setRight(insertBSTRecursive(current.getRight(), value));
        }
        return current;
    }

    /**
     * Menyisipkan node secara manual pada parent tertentu (cabang kiri atau kanan).
     * Mengembalikan true jika berhasil, false jika parent tidak ditemukan atau posisi terisi.
     */
    public boolean insertCustomChild(int parentData, int childData, boolean placeLeft) {
        if (root == null) {
            return false;
        }
        TreeNode parent = findNode(root, parentData);
        if (parent == null) {
            return false;
        }
        if (placeLeft) {
            if (parent.getLeft() != null) {
                return false;
            }
            parent.setLeft(new TreeNode(childData));
        } else {
            if (parent.getRight() != null) {
                return false;
            }
            parent.setRight(new TreeNode(childData));
        }
        return true;
    }

    public void setRootValue(int data) {
        this.root = new TreeNode(data);
    }

    public TreeNode findNode(int target) {
        return findNode(root, target);
    }

    private TreeNode findNode(TreeNode node, int target) {
        if (node == null) {
            return null;
        }
        if (node.getData() == target) {
            return node;
        }
        TreeNode foundLeft = findNode(node.getLeft(), target);
        if (foundLeft != null) {
            return foundLeft;
        }
        return findNode(node.getRight(), target);
    }

    public int countNodes() {
        return countNodesRecursive(root);
    }

    private int countNodesRecursive(TreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + countNodesRecursive(node.getLeft()) + countNodesRecursive(node.getRight());
    }

    public int getHeight() {
        return getHeightRecursive(root);
    }

    private int getHeightRecursive(TreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(getHeightRecursive(node.getLeft()), getHeightRecursive(node.getRight()));
    }

    public List<Integer> getLeafNodes() {
        List<Integer> leaves = new ArrayList<>();
        collectLeaves(root, leaves);
        return leaves;
    }

    private void collectLeaves(TreeNode node, List<Integer> leaves) {
        if (node == null) {
            return;
        }
        if (node.isLeaf()) {
            leaves.add(node.getData());
            return;
        }
        collectLeaves(node.getLeft(), leaves);
        collectLeaves(node.getRight(), leaves);
    }

    // =========================================================================
    // ALGORITMA TREE TRAVERSAL
    // =========================================================================

    /**
     * 1. Pre-Order Traversal: Root -> Left -> Right
     */
    public List<Integer> traversePreOrder() {
        List<Integer> result = new ArrayList<>();
        preOrderRecursive(root, result);
        return result;
    }

    private void preOrderRecursive(TreeNode node, List<Integer> result) {
        if (node == null) {
            return;
        }
        result.add(node.getData());
        preOrderRecursive(node.getLeft(), result);
        preOrderRecursive(node.getRight(), result);
    }

    /**
     * 2. In-Order Traversal: Left -> Root -> Right
     */
    public List<Integer> traverseInOrder() {
        List<Integer> result = new ArrayList<>();
        inOrderRecursive(root, result);
        return result;
    }

    private void inOrderRecursive(TreeNode node, List<Integer> result) {
        if (node == null) {
            return;
        }
        inOrderRecursive(node.getLeft(), result);
        result.add(node.getData());
        inOrderRecursive(node.getRight(), result);
    }

    /**
     * 3. Post-Order Traversal: Left -> Right -> Root
     */
    public List<Integer> traversePostOrder() {
        List<Integer> result = new ArrayList<>();
        postOrderRecursive(root, result);
        return result;
    }

    private void postOrderRecursive(TreeNode node, List<Integer> result) {
        if (node == null) {
            return;
        }
        postOrderRecursive(node.getLeft(), result);
        postOrderRecursive(node.getRight(), result);
        result.add(node.getData());
    }

    /**
     * 4. Level-Order Traversal (Breadth-First): Kunjungan per level dari atas ke bawah.
     */
    public List<Integer> traverseLevelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode current = queue.poll();
            result.add(current.getData());
            if (current.getLeft() != null) {
                queue.offer(current.getLeft());
            }
            if (current.getRight() != null) {
                queue.offer(current.getRight());
            }
        }
        return result;
    }

    // =========================================================================
    // VISUALISASI STRUKTUR POHON
    // =========================================================================

    /**
     * Menampilkan struktur pohon secara horizontal (cabang kanan di atas, cabang kiri di bawah)
     * lengkap dengan penanda [ROOT], [R], dan [L]. Cocok untuk jumlah node berapa pun.
     */
    public void printHorizontalDiagram() {
        if (root == null) {
            System.out.println("  (Pohon masih kosong)");
            return;
        }
        printHorizontalRecursive(root, "", true, "ROOT");
    }

    private void printHorizontalRecursive(TreeNode node, String prefix, boolean isTail, String role) {
        if (node.getRight() != null) {
            printHorizontalRecursive(
                node.getRight(),
                prefix + (isTail ? "|   " : "    "),
                false,
                "R"
            );
        }
        String connector = "ROOT".equals(role) ? "\\-- " : (isTail ? "\\-- " : "/-- ");
        System.out.println(prefix + connector + "[" + role + "] " + node.getData());
        if (node.getLeft() != null) {
            printHorizontalRecursive(
                node.getLeft(),
                prefix + (isTail ? "    " : "|   "),
                true,
                "L"
            );
        }
    }

    /**
     * Menampilkan struktur pohon secara vertikal (top-down pyramid) untuk tinggi <= 5,
     * sehingga bentuk hierarki akar ke daun langsung terlihat jelas.
     */
    public void printTopDownDiagram() {
        if (root == null) {
            System.out.println("  (Pohon masih kosong)");
            return;
        }
        int height = getHeight();
        if (height > 5) {
            System.out.println("  (Tinggi pohon = " + height + " > 5, gunakan diagram horizontal di atas agar tetap rapi)");
            return;
        }

        int maxCols = (1 << height) * 2;
        List<TreeNode> currentLevel = new ArrayList<>();
        currentLevel.add(root);

        for (int level = 0; level < height; level++) {
            int slots = 1 << level;
            int cellWidth = maxCols / slots;
            StringBuilder nodeLine = new StringBuilder();
            StringBuilder branchLine = new StringBuilder();

            List<TreeNode> nextLevel = new ArrayList<>();
            for (TreeNode node : currentLevel) {
                if (node != null) {
                    String val = String.valueOf(node.getData());
                    nodeLine.append(centerText(val, cellWidth));
                    nextLevel.add(node.getLeft());
                    nextLevel.add(node.getRight());

                    if (level < height - 1) {
                        String leftArm = node.getLeft() != null ? "/" : " ";
                        String rightArm = node.getRight() != null ? "\\" : " ";
                        int armOffset = Math.max(1, cellWidth / 4);
                        branchLine.append(buildBranchCell(cellWidth, armOffset, leftArm, rightArm));
                    }
                } else {
                    nodeLine.append(" ".repeat(cellWidth));
                    nextLevel.add(null);
                    nextLevel.add(null);
                    if (level < height - 1) {
                        branchLine.append(" ".repeat(cellWidth));
                    }
                }
            }

            System.out.println(stripTrailingSpaces(nodeLine.toString()));
            if (level < height - 1) {
                String branches = stripTrailingSpaces(branchLine.toString());
                if (!branches.isEmpty()) {
                    System.out.println(branches);
                }
            }
            currentLevel = nextLevel;
        }
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int leftPad = (width - text.length()) / 2;
        int rightPad = width - text.length() - leftPad;
        return " ".repeat(leftPad) + text + " ".repeat(rightPad);
    }

    private String buildBranchCell(int width, int offset, String leftArm, String rightArm) {
        char[] chars = new char[width];
        for (int i = 0; i < width; i++) {
            chars[i] = ' ';
        }
        int center = width / 2;
        int leftPos = Math.max(0, center - offset);
        int rightPos = Math.min(width - 1, center + offset);
        chars[leftPos] = leftArm.charAt(0);
        chars[rightPos] = rightArm.charAt(0);
        return new String(chars);
    }

    private String stripTrailingSpaces(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == ' ') {
            end--;
        }
        return s.substring(0, end);
    }

    public static String formatSequence(List<Integer> values) {
        if (values.isEmpty()) {
            return "(kosong)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(values.get(i));
        }
        return sb.toString();
    }
}
