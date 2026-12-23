package tree;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

// Binary tree dengan jumlah node bebas, 4 traversal, dan cetak diagram.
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

    // Isi dari atas ke bawah, kiri ke kanan, sehingga pohonnya complete.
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

    // Aturan BST: lebih kecil ke kiri, lebih besar atau sama ke kanan.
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

    // Tambah anak di parent tertentu. false bila parent tidak ada atau sisi itu sudah terisi.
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


    // Pre-order: induk, kiri, kanan.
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

    // In-order: kiri, induk, kanan.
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

    // Post-order: kiri, kanan, induk.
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

    // Level-order: per tingkat, memakai antrean.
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


    // Diagram menyamping: cabang kanan tercetak di atas.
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

    // Diagram dari atas ke bawah, hanya untuk tinggi <= 5 karena lebarnya berlipat tiap tingkat.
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

    // Gambar pohon untuk tiap traversal. Angka dalam kurung = urutan node itu dikunjungi.
    // Posisi horizontal node mengikuti urutan in-order, sehingga cabang selalu lurus dengan node.
    public void printTraversalDiagrams() {
        if (root == null) {
            System.out.println("  (Pohon masih kosong)");
            return;
        }
        String[] titles = {
            "Pre-Order   (Root -> Left -> Right)",
            "In-Order    (Left -> Root -> Right)",
            "Post-Order  (Left -> Right -> Root)",
            "Level-Order (Per Level / BFS)"
        };
        List<TreeNode> pre = new ArrayList<>();
        List<TreeNode> in = new ArrayList<>();
        List<TreeNode> post = new ArrayList<>();
        collectOrders(root, pre, in, post);
        List<List<TreeNode>> visits = new ArrayList<>();
        visits.add(pre);
        visits.add(in);
        visits.add(post);
        visits.add(collectLevelNodes());

        Map<TreeNode, Integer> col = new IdentityHashMap<>();
        for (int k = 0; k < in.size(); k++) {
            col.put(in.get(k), k);
        }
        int cell = String.valueOf(in.size()).length() * 2 + 5;
        for (TreeNode n : in) {
            cell = Math.max(cell, String.valueOf(n.getData()).length() + String.valueOf(in.size()).length() + 4);
        }
        if (in.size() * cell > 120) {
            System.out.println("  (Pohon terlalu lebar untuk digambar per traversal, lihat deretan angka di atas)");
            return;
        }

        for (int i = 0; i < titles.length; i++) {
            Map<TreeNode, Integer> order = new IdentityHashMap<>();
            for (int k = 0; k < visits.get(i).size(); k++) {
                order.put(visits.get(i).get(k), k + 1);
            }
            System.out.println("\n  " + (i + 1) + ". " + titles[i] + "   [nilai(urutan kunjungan)]");
            int rows = (getHeight() - 1) * 3 + 1;
            char[][] grid = new char[rows][in.size() * cell + cell];
            for (char[] line : grid) {
                java.util.Arrays.fill(line, ' ');
            }
            placeNumbered(root, 0, grid, order, col, cell);
            for (char[] line : grid) {
                System.out.println("  " + stripTrailingSpaces(new String(line)));
            }
        }
    }

    private void placeNumbered(TreeNode node, int level, char[][] grid,
                               Map<TreeNode, Integer> order, Map<TreeNode, Integer> col, int cell) {
        int row = level * 3;
        String label = node.getData() + "(" + order.get(node) + ")";
        int cx = col.get(node) * cell + cell / 2;
        int start = cx - label.length() / 2;
        for (int k = 0; k < label.length(); k++) {
            grid[row][start + k] = label.charAt(k);
        }
        TreeNode[] kids = {node.getLeft(), node.getRight()};
        int lo = cx;
        int hi = cx;
        for (TreeNode kid : kids) {
            if (kid != null) {
                int kx = col.get(kid) * cell + cell / 2;
                lo = Math.min(lo, kx);
                hi = Math.max(hi, kx);
            }
        }
        if (lo == hi) {
            return;
        }
        for (int x = lo; x <= hi; x++) {
            grid[row + 1][x] = '-';
        }
        grid[row + 1][cx] = '+';
        for (TreeNode kid : kids) {
            if (kid != null) {
                int kx = col.get(kid) * cell + cell / 2;
                grid[row + 1][kx] = '+';
                grid[row + 2][kx] = '|';
                placeNumbered(kid, level + 1, grid, order, col, cell);
            }
        }
    }

    private void collectOrders(TreeNode node, List<TreeNode> pre, List<TreeNode> in, List<TreeNode> post) {
        if (node == null) {
            return;
        }
        pre.add(node);
        collectOrders(node.getLeft(), pre, in, post);
        in.add(node);
        collectOrders(node.getRight(), pre, in, post);
        post.add(node);
    }

    private List<TreeNode> collectLevelNodes() {
        List<TreeNode> result = new ArrayList<>();
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode current = queue.poll();
            result.add(current);
            if (current.getLeft() != null) {
                queue.offer(current.getLeft());
            }
            if (current.getRight() != null) {
                queue.offer(current.getRight());
            }
        }
        return result;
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
