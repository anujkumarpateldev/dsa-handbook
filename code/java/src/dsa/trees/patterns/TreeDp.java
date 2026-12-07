package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.List;

/** Tree dynamic programming: return a small vector of answers per node, one per "state" of that node. */
public final class TreeDp {
    private TreeDp() {}

    // region rob
    /** 337: max sum of chosen nodes with no parent and child both chosen. */
    public static int rob(TreeNode root) {
        int[] r = robStates(root);
        return Math.max(r[0], r[1]);
    }

    /** Returns {best if x is NOT robbed, best if x IS robbed}. */
    private static int[] robStates(TreeNode x) {
        if (x == null) return new int[] {0, 0};
        int[] l = robStates(x.left), r = robStates(x.right);
        int skip = Math.max(l[0], l[1]) + Math.max(r[0], r[1]);   // children are free to choose
        int take = x.val + l[0] + r[0];                           // children must be skipped
        return new int[] {skip, take};
    }
    // endregion rob

    // region cameras
    /** 968: fewest cameras so that every node is watched; a camera watches its node, parent and children. */
    public static int minCameraCover(TreeNode root) {
        int[] cams = {0};
        if (cover(root, cams) == NEEDS) cams[0]++;    // nobody above the root can help it
        return cams[0];
    }

    private static final int NEEDS = 0, HAS_CAMERA = 1, COVERED = 2;

    /** Greedy from the leaves up: place a camera only at the parent of an unwatched node. */
    private static int cover(TreeNode x, int[] cams) {
        if (x == null) return COVERED;                // null children need nothing
        int l = cover(x.left, cams), r = cover(x.right, cams);
        if (l == NEEDS || r == NEEDS) { cams[0]++; return HAS_CAMERA; }
        if (l == HAS_CAMERA || r == HAS_CAMERA) return COVERED;
        return NEEDS;                                 // leave it to the parent: covers more nodes
    }
    // endregion cameras

    // region maxSumBst
    /** 1373: maximum key sum of any subtree that is a BST (0 if all are negative). */
    public static int maxSumBST(TreeNode root) {
        int[] best = {0};
        bst(root, best);
        return best[0];
    }

    /** Returns {isBst (1/0), min, max, sum} for x's subtree. */
    private static int[] bst(TreeNode x, int[] best) {
        if (x == null) return new int[] {1, Integer.MAX_VALUE, Integer.MIN_VALUE, 0};
        int[] l = bst(x.left, best), r = bst(x.right, best);
        if (l[0] == 1 && r[0] == 1 && l[2] < x.val && x.val < r[1]) {
            int sum = l[3] + r[3] + x.val;
            best[0] = Math.max(best[0], sum);
            return new int[] {1, Math.min(l[1], x.val), Math.max(r[2], x.val), sum};
        }
        return new int[] {0, 0, 0, 0};
    }
    // endregion maxSumBst

    // region differentAdjacent
    /**
     * 2246: a general tree given by parent[] (parent[0] = -1) and a letter per node; the longest path
     * (in nodes) where adjacent nodes have different letters. Track the two best arms per node.
     */
    public static int longestPath(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);
        int[] arm = new int[n];
        int best = 1;
        // parent[i] < i is not guaranteed, so get a post-order without recursion (n can be 10^5).
        int[] order = new int[n];
        int head = 0, tail = 0;
        order[tail++] = 0;
        while (head < tail) for (int c : kids.get(order[head++])) order[tail++] = c;   // BFS order
        for (int k = n - 1; k >= 0; k--) {            // reverse BFS: children before parents
            int x = order[k], top1 = 0, top2 = 0;
            for (int c : kids.get(x)) {
                if (s.charAt(c) == s.charAt(x)) continue;
                if (arm[c] > top1) { top2 = top1; top1 = arm[c]; }
                else if (arm[c] > top2) top2 = arm[c];
            }
            arm[x] = 1 + top1;
            best = Math.max(best, 1 + top1 + top2);
        }
        return best;
    }
    // endregion differentAdjacent
}
