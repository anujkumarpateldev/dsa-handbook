package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;

/** LeetCode 124: "return one thing up, record another globally". */
public final class MaxPathSum {
    // region maxPathSum
    private int best;

    public int maxPathSum(TreeNode root) {
        best = Integer.MIN_VALUE;
        down(root);
        return best;
    }

    /** Best sum of a path that starts at n and goes down (possibly just n). */
    private int down(TreeNode n) {
        if (n == null) return 0;
        int l = Math.max(0, down(n.left));
        int r = Math.max(0, down(n.right));
        best = Math.max(best, n.val + l + r);   // path that bends at n
        return n.val + Math.max(l, r);          // path that continues to the parent
    }
    // endregion maxPathSum
}
