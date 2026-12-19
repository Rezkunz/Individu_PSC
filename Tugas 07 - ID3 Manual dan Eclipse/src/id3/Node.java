package id3;

import java.util.ArrayList;
import java.util.List;

/**
 * Simpul pohon non-biner untuk algoritma ID3
 * mengikuti rancangan Slide Oracle Academy Section 4-4 (Slide 7-18).
 */
public class Node {
    private List<Node> children = new ArrayList<>();
    private Node parent;
    private String data;
    private NodeType type;
    private String fallbackClass;

    public Node() {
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

    public void print(String prefix, boolean isTail) {
        String tag = "";
        if (type == NodeType.ROOTNODE) {
            tag = "[ROOT: " + data + "]";
        } else if (type == NodeType.BRANCH) {
            tag = data;
        } else if (type == NodeType.LEAFNODE) {
            tag = "=> " + data;
        } else {
            tag = data;
        }

        System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + tag);
        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "|   "), false);
        }
        if (!children.isEmpty()) {
            children.get(children.size() - 1).print(prefix + (isTail ? "    " : "|   "), true);
        }
    }
}
