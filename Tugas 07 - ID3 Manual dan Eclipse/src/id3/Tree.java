package id3;

/**
 * Kelas pembungkus pohon keputusan non-biner ID3
 * mengikuti Slide Oracle Academy Section 4-4 (Slide 13).
 */
public class Tree {
    private Node root;

    public Node getRoot() {
        return this.root;
    }

    public void setRoot(Node root) {
        this.root = root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public void print() {
        if (root != null) {
            root.print("", true);
        }
    }
}
