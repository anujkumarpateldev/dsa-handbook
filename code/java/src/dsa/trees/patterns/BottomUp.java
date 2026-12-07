package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;

/**
 * Pattern: collect information up. Each call returns a summary of its subtree; the parent combines
 * its children's summaries. The answer is often a different quantity, updated in a field on the way.
 */
public final class BottomUp {
    private BottomUp() {}

    // region diameter
    /** 543: the number of edges on the longest path between any two nodes. */
    public static int diameter(TreeNode root) {
        int[] best = {0};
        depth(root, best);
        return best[0];
    }

    /** Returns: height in nodes of x's subtree. Updates: the longest path that bends at x. */
    private static int depth(TreeNode x, int[] best) {
        if (x == null) return 0;
        int l = depth(x.left, best), r = depth(x.right, best);
        best[0] = Math.max(best[0], l + r);           // path through x uses both arms
        return 1 + Math.max(l, r);                    // a parent can extend only one arm
    }
    // endregion diameter

    // region univalue
    /** 687: edges on the longest path where every node has the same value. */
    public static int longestUnivaluePath(TreeNode root) {
        int[] best = {0};
        arm(root, best);
        return best[0];
    }

    /** Returns: the longest same-valued downward arm starting at x, in edges. */
    private static int arm(TreeNode x, int[] best) {
        if (x == null) return 0;
        int l = arm(x.left, best), r = arm(x.right, best);
        int left = x.left != null && x.left.val == x.val ? l + 1 : 0;
        int right = x.right != null && x.right.val == x.val ? r + 1 : 0;
        best[0] = Math.max(best[0], left + right);
        return Math.max(left, right);
    }
    // endregion univalue

    // region zigzag
    /** 1372: longest zigzag path (alternating left and right moves), in edges. */
    public static int longestZigZag(TreeNode root) {
        int[] best = {0};
        zig(root, best);
        return best[0];
    }

    /** Returns {longest zigzag starting at x going left first, ... going right first}. */
    private static int[] zig(TreeNode x, int[] best) {
        if (x == null) return new int[] {-1, -1};
        int[] l = zig(x.left, best), r = zig(x.right, best);
        int goLeft = 1 + l[1];                        // step left, then the child must go right
        int goRight = 1 + r[0];
        best[0] = Math.max(best[0], Math.max(goLeft, goRight));
        return new int[] {goLeft, goRight};
    }
    // endregion zigzag

    // region coins
    /**
     * 979: n nodes hold n coins in total; one move passes a coin along an edge. Minimum moves so every node
     * has one coin. Each edge must carry exactly |excess of the subtree below it| coins.
     */
    public static int distributeCoins(TreeNode root) {
        int[] moves = {0};
        excess(root, moves);
        return moves[0];
    }

    /** Returns: coins in x's subtree minus nodes in it (positive: surplus to send up). */
    private static int excess(TreeNode x, int[] moves) {
        if (x == null) return 0;
        int l = excess(x.left, moves), r = excess(x.right, moves);
        moves[0] += Math.abs(l) + Math.abs(r);
        return x.val + l + r - 1;
    }
    // endregion coins

    // region tilt
    /** 563: sum over nodes of |sum(left subtree) - sum(right subtree)|. */
    public static int findTilt(TreeNode root) {
        int[] tilt = {0};
        sum(root, tilt);
        return tilt[0];
    }

    private static int sum(TreeNode x, int[] tilt) {
        if (x == null) return 0;
        int l = sum(x.left, tilt), r = sum(x.right, tilt);
        tilt[0] += Math.abs(l - r);
        return x.val + l + r;
    }
    // endregion tilt
}
