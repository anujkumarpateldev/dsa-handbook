package dsa.trees.foundations;

import java.util.ArrayList;
import java.util.List;

/** Converters between the tree representations covered in Module 1. */
public final class Representations {
    private Representations() {}

    // region parentArray
    /**
     * Parent-array representation: parent[v] is v's parent, -1 for the root.
     * Compact (one int per node) and the basis of Union-Find, but finding
     * children needs a scan, so we invert it once into child lists. O(n).
     */
    public static List<List<Integer>> childrenFromParentArray(int[] parent) {
        List<List<Integer>> children = new ArrayList<>();
        for (int i = 0; i < parent.length; i++) children.add(new ArrayList<>());
        for (int v = 0; v < parent.length; v++)
            if (parent[v] != -1) children.get(parent[v]).add(v);
        return children;
    }

    public static int rootOf(int[] parent) {
        int root = -1;
        for (int v = 0; v < parent.length; v++) {
            if (parent[v] == -1) {
                if (root != -1) throw new IllegalArgumentException("more than one root: forest, not a tree");
                root = v;
            }
        }
        if (root == -1) throw new IllegalArgumentException("no root: there is a cycle");
        return root;
    }
    // endregion parentArray

    // region edgeList
    /**
     * Edge list (undirected, as given in most graph-style tree problems) to a
     * parent array, rooting the tree at `root` with an iterative DFS.
     * Checks the tree property: connected and exactly n - 1 edges.
     */
    public static int[] parentArrayFromEdges(int n, int[][] edges, int root) {
        if (edges.length != n - 1) throw new IllegalArgumentException("a tree on n nodes has n - 1 edges");
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        int[] parent = new int[n];
        java.util.Arrays.fill(parent, -2); // -2 = unvisited
        parent[root] = -1;
        java.util.ArrayDeque<Integer> stack = new java.util.ArrayDeque<>();
        stack.push(root);
        int seen = 1;
        while (!stack.isEmpty()) {
            int u = stack.pop();
            for (int v : adj.get(u)) {
                if (parent[v] == -2) {
                    parent[v] = u;
                    seen++;
                    stack.push(v);
                }
            }
        }
        if (seen != n) throw new IllegalArgumentException("graph is not connected");
        return parent;
    }
    // endregion edgeList

    // region lcrs
    /**
     * Left-child right-sibling: any general tree becomes a binary tree.
     *   binary.left  = first child
     *   binary.right = next sibling
     * Used by file systems, compilers (ASTs) and some heaps (pairing heap)
     * to give every node a fixed size of two pointers.
     */
    public static TreeNode toLeftChildRightSibling(NaryNode root) {
        if (root == null) return null;
        TreeNode b = new TreeNode(root.val);
        TreeNode prev = null;
        for (NaryNode child : root.children) {
            TreeNode cur = toLeftChildRightSibling(child);
            if (prev == null) b.left = cur;
            else prev.right = cur;
            prev = cur;
        }
        return b;
    }

    public static NaryNode fromLeftChildRightSibling(TreeNode b) {
        if (b == null) return null;
        NaryNode n = new NaryNode(b.val);
        for (TreeNode c = b.left; c != null; c = c.right) n.children.add(fromLeftChildRightSibling(c));
        return n;
    }
    // endregion lcrs
}
