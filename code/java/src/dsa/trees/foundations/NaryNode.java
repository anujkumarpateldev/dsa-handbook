package dsa.trees.foundations;

import java.util.ArrayList;
import java.util.List;

/** A general (rooted, ordered) tree node with any number of children. */
public class NaryNode {
    public int val;
    public List<NaryNode> children = new ArrayList<>();

    public NaryNode(int val) {
        this.val = val;
    }

    public NaryNode add(NaryNode... kids) {
        children.addAll(List.of(kids));
        return this;
    }
}
