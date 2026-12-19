package oracle.section3;

/**
 * Implementasi kelas Node mengikuti Slide Oracle Academy:
 * - Lesson 3-1: Binary Trees (properti data, left, right, getter & setter)
 * - Lesson 3-3: Tree Traversal (printPreorder, printPostorder, printInorder, dan print diagram)
 */
public class Node {
    int data;
    Node left;
    Node right;

    public Node(int data) {
        this.data = data;
        left = null;
        right = null;
    }

    public void setLeft(Node node) {
        if (left == null) {
            left = node;
        }
    }

    public void setRight(Node node) {
        if (right == null) {
            right = node;
        }
    }

    public Node getLeft() {
        return left;
    }

    public Node getRight() {
        return right;
    }

    public int getData() {
        return data;
    }

    public void setData(int data) {
        this.data = data;
    }

    // Lesson 3-3 Slide 10: Pre-order Traversal
    public void printPreorder(Node node) {
        if (node == null) {
            return;
        }
        System.out.print(node.data + " ");
        printPreorder(node.left);
        printPreorder(node.right);
    }

    // Lesson 3-3 Slide 11: Post-order Traversal
    public void printPostorder(Node node) {
        if (node == null) {
            return;
        }
        printPostorder(node.left);
        printPostorder(node.right);
        System.out.print(node.data + " ");
    }

    // Lesson 3-3 Slide 12: In-order Traversal
    public void printInorder(Node node) {
        if (node == null) {
            return;
        }
        printInorder(node.left);
        System.out.print(node.data + " ");
        printInorder(node.right);
    }

    // Alias untuk kompatibilitas penulisan huruf besar O di slide 26 (printInOrder)
    public void printInOrder(Node node) {
        printInorder(node);
    }

    // Lesson 3-3 Slide 18: Tree Diagram Print Method
    public String print() {
        return this.print("", true, "");
    }

    // Lesson 3-3 Slide 19: Tree Diagram Overloaded Method
    public String print(String prefix, boolean isTail, String sb) {
        if (right != null) {
            right.print(prefix + (isTail ? "|   " : "    "), false, sb);
        }
        System.out.println(prefix + (isTail ? "\\-- " : "/-- ") + data);
        if (left != null) {
            left.print(prefix + (isTail ? "    " : "|   "), true, sb);
        }
        return sb;
    }
}
