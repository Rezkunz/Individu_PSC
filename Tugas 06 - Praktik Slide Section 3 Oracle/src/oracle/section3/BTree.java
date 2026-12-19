package oracle.section3;

/**
 * Implementasi kelas BTree mengikuti Slide Oracle Academy Lesson 3-3 (Slide 21-30).
 */
public class BTree {
    private Node root;
    private Node currentNode;

    public BTree() {
        root = null;
    }

    public boolean search(int data) {
        return search(root, data);
    }

    private boolean search(Node node, int data) {
        if (node == null) {
            return false;
        }
        if (node.getData() == data) {
            return true;
        }
        if (node.getLeft() != null) {
            if (search(node.getLeft(), data)) {
                return true;
            }
        }
        if (node.getRight() != null) {
            if (search(node.getRight(), data)) {
                return true;
            }
        }
        return false;
    }

    public void printInOrder() {
        if (root != null) {
            root.printInOrder(root);
        }
    }

    public void printInorder() {
        printInOrder();
    }

    public void printPreOrder() {
        if (root != null) {
            root.printPreorder(root);
        }
    }

    public void printPostOrder() {
        if (root != null) {
            root.printPostorder(root);
        }
    }

    public Node getRoot() {
        return root;
    }

    public void setRoot(Node root) {
        this.root = root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public int countNodes() {
        return countNodes(root);
    }

    private int countNodes(Node node) {
        int count = 1;
        if (node == null) {
            return 0;
        } else {
            count += countNodes(node.getLeft());
            count += countNodes(node.getRight());
            return count;
        }
    }

    public void print() {
        if (root != null) {
            root.print();
        }
    }

    public Node getCurrent() {
        return currentNode;
    }

    public void setCurrent(Node node) {
        this.currentNode = node;
    }
}
