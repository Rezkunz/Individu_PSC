package id3;

import java.util.ArrayList;
import java.util.List;

// Node pohon ID3, anaknya bisa lebih dari dua.
public class Node {
    private List<Node> children = new ArrayList<>();
    private Node parent;
    private String data;
    private NodeType type;
    // Kelas terbanyak di node ini, dipakai saat nilai tidak dikenal.
    private String fallbackClass;

    public Node() {
    }

    public Node(String data) {
        setData(data);
    }

    public Node(String data, NodeType type) {
        this.data = data;
        this.type = type;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }

    public NodeType getType() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public String getFallbackClass() {
        return fallbackClass;
    }

    public void setFallbackClass(String fallbackClass) {
        this.fallbackClass = fallbackClass;
    }

    public List<Node> getChildren() {
        return children;
    }

    public void addChild(Node node) {
        node.parent = this;
        this.children.add(node);
    }

    public void removeChildren() {
        children = new ArrayList<>();
    }

    public Node getParent() {
        return parent;
    }

    // Cetak pohon sesuai bentuk di slide Oracle 4-4.
    public void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + data);
        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "|   "), false);
        }
        if (children.size() > 0) {
            children.get(children.size() - 1).print(prefix + (isTail ? "    " : "|   "), true);
        }
    }
}
