package id3;

// Pembungkus yang menyimpan akar pohon.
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
