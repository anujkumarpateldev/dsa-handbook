package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.List;

/** Lowest common ancestor: the deepest node that has both p and q in its subtree (a node is its own ancestor). */
public final class Lca {
    private Lca() {}

    // region lca
    /** 236: returns p, q, their LCA, or null. If p and q are found in different subtrees, this node is the LCA. */
    public static TreeNode lca(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode l = lca(root.left, p, q), r = lca(root.right, p, q);
        if (l != null && r != null) return root;
        return l != null ? l : r;
    }
    // endregion lca

    // region parentPointers
    /** A node with a parent pointer, as in LeetCode 1650. */
    public static final class PNode {
        public final int val;
        public PNode parent;
        public PNode(int val) { this.val = val; }
    }

    /** 1650: two pointers climb; on reaching the root each jumps to the other start. They meet at the LCA. */
    public static PNode lcaWithParents(PNode p, PNode q) {
        PNode a = p, b = q;
        while (a != b) {
            a = a == null ? q : a.parent;             // both walk depth(p) + depth(q) steps before meeting
            b = b == null ? p : b.parent;
        }
        return a;
    }
    // endregion parentPointers

    // region deepest
    /** 1123 / 865: the LCA of the deepest leaves. Return (depth, candidate) from each subtree. */
    public static TreeNode lcaDeepestLeaves(TreeNode root) { return deep(root).node; }

    private record Deep(int depth, TreeNode node) {}

    private static Deep deep(TreeNode x) {
        if (x == null) return new Deep(0, null);
        Deep l = deep(x.left), r = deep(x.right);
        if (l.depth == r.depth) return new Deep(l.depth + 1, x);   // deepest leaves on both sides
        return l.depth > r.depth ? new Deep(l.depth + 1, l.node) : new Deep(r.depth + 1, r.node);
    }
    // endregion deepest

    // region directions
    /** 2096: shortest path from value s to value t as 'U', 'L', 'R' moves. Root-to-node paths, minus the shared prefix. */
    public static String getDirections(TreeNode root, int s, int t) {
        StringBuilder toS = new StringBuilder(), toT = new StringBuilder();
        find(root, s, toS);
        find(root, t, toT);
        int k = 0;
        while (k < toS.length() && k < toT.length() && toS.charAt(k) == toT.charAt(k)) k++;   // common part: down to the LCA
        return "U".repeat(toS.length() - k) + toT.substring(k);
    }

    private static boolean find(TreeNode x, int v, StringBuilder path) {
        if (x == null) return false;
        if (x.val == v) return true;
        path.append('L');
        if (find(x.left, v, path)) return true;
        path.setCharAt(path.length() - 1, 'R');
        if (find(x.right, v, path)) return true;
        path.setLength(path.length() - 1);
        return false;
    }
    // endregion directions

    // region lifting
    /**
     * Many LCA queries on a fixed tree: binary lifting. up[k][v] is v's 2^k-th ancestor.
     * O(n log n) preprocessing, O(log n) per query. Nodes are 0..n-1, parent[root] = -1.
     */
    public static final class BinaryLifting {
        private final int[][] up;
        private final int[] depth;
        private final int log;

        public BinaryLifting(int[] parent) {
            int n = parent.length;
            log = Math.max(1, 32 - Integer.numberOfLeadingZeros(n));
            up = new int[log][n];
            depth = new int[n];
            List<List<Integer>> kids = new ArrayList<>();
            int root = -1;
            for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
            for (int i = 0; i < n; i++) if (parent[i] < 0) root = i; else kids.get(parent[i]).add(i);
            int[] order = new int[n];                 // BFS order so parents come before children
            int head = 0, tail = 0;
            order[tail++] = root;
            while (head < tail) for (int c : kids.get(order[head++])) order[tail++] = c;
            for (int v : order) {
                up[0][v] = parent[v] < 0 ? v : parent[v];   // the root is its own ancestor
                depth[v] = parent[v] < 0 ? 0 : depth[parent[v]] + 1;
                for (int k = 1; k < log; k++) up[k][v] = up[k - 1][up[k - 1][v]];
            }
        }

        public int kthAncestor(int v, int k) {
            if (k > depth[v]) return -1;
            for (int b = 0; k > 0; b++, k >>= 1) if ((k & 1) == 1) v = up[b][v];
            return v;
        }

        public int lca(int a, int b) {
            if (depth[a] < depth[b]) { int t = a; a = b; b = t; }
            a = kthAncestor(a, depth[a] - depth[b]);  // lift the deeper node to the same depth
            if (a == b) return a;
            for (int k = log - 1; k >= 0; k--)        // jump both while they stay below the LCA
                if (up[k][a] != up[k][b]) { a = up[k][a]; b = up[k][b]; }
            return up[0][a];
        }

        public int distance(int a, int b) { return depth[a] + depth[b] - 2 * depth[lca(a, b)]; }
    }
    // endregion lifting
}
