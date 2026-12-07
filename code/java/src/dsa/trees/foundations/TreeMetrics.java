package dsa.trees.foundations;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Basic measurements and shape checks for binary trees.
 *
 * Convention used everywhere in this handbook:
 *   height(empty) = -1, height(leaf) = 0   (height counts EDGES)
 *   depth(root)   = 0
 * Some books (and some LeetCode problems, e.g. "Maximum Depth") count NODES
 * instead; that is just height + 1.
 */
public final class TreeMetrics {
    private TreeMetrics() {}

    // region height
    /** Height in edges. O(n) time, O(h) stack. */
    public static int height(TreeNode root) {
        if (root == null) return -1;
        return 1 + Math.max(height(root.left), height(root.right));
    }
    // endregion height

    // region size
    public static int size(TreeNode root) {
        if (root == null) return 0;
        return 1 + size(root.left) + size(root.right);
    }

    public static int countLeaves(TreeNode root) {
        if (root == null) return 0;
        if (root.left == null && root.right == null) return 1;
        return countLeaves(root.left) + countLeaves(root.right);
    }
    // endregion size

    // region depthOf
    /** Depth of the first node whose value equals target, or -1 if absent. O(n). */
    public static int depthOf(TreeNode root, int target) {
        return depthOf(root, target, 0);
    }

    private static int depthOf(TreeNode node, int target, int depth) {
        if (node == null) return -1;
        if (node.val == target) return depth;
        int left = depthOf(node.left, target, depth + 1);
        return left != -1 ? left : depthOf(node.right, target, depth + 1);
    }
    // endregion depthOf

    // region isFull
    /** Full (a.k.a. proper/strict): every node has 0 or 2 children. */
    public static boolean isFull(TreeNode root) {
        if (root == null) return true;
        if ((root.left == null) != (root.right == null)) return false;
        return isFull(root.left) && isFull(root.right);
    }
    // endregion isFull

    // region isComplete
    /**
     * Complete: every level is full except possibly the last, which is filled
     * left to right. BFS insight: once we see the first null, we must never
     * see a non-null node again.
     */
    public static boolean isComplete(TreeNode root) {
        Queue<TreeNode> queue = new java.util.LinkedList<>();
        queue.add(root);
        boolean seenNull = false;
        while (!queue.isEmpty()) {
            TreeNode cur = queue.poll();
            if (cur == null) {
                seenNull = true;
            } else {
                if (seenNull) return false;
                queue.add(cur.left);
                queue.add(cur.right);
            }
        }
        return true;
    }
    // endregion isComplete

    // region isPerfect
    /** Perfect: all internal nodes have 2 children and all leaves share one depth. n = 2^(h+1) - 1. */
    public static boolean isPerfect(TreeNode root) {
        int h = height(root);
        return size(root) == (1 << (h + 1)) - 1;
    }
    // endregion isPerfect

    // region isBalanced
    /**
     * Height-balanced (AVL sense): at every node, |height(left) - height(right)| <= 1.
     * Single post-order pass, O(n): returns height, or Integer.MIN_VALUE as a
     * "not balanced" sentinel so we never recompute heights (the naive version is O(n log n) to O(n^2)).
     */
    public static boolean isBalanced(TreeNode root) {
        return checkedHeight(root) != Integer.MIN_VALUE;
    }

    private static int checkedHeight(TreeNode node) {
        if (node == null) return -1;
        int l = checkedHeight(node.left);
        if (l == Integer.MIN_VALUE) return l;
        int r = checkedHeight(node.right);
        if (r == Integer.MIN_VALUE) return r;
        if (Math.abs(l - r) > 1) return Integer.MIN_VALUE;
        return 1 + Math.max(l, r);
    }
    // endregion isBalanced

    // region heightIterative
    /** Height via BFS level counting. Avoids StackOverflowError on degenerate (list-like) trees. */
    public static int heightIterative(TreeNode root) {
        if (root == null) return -1;
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        int levels = 0;
        while (!queue.isEmpty()) {
            for (int k = queue.size(); k > 0; k--) {
                TreeNode cur = queue.poll();
                if (cur.left != null) queue.add(cur.left);
                if (cur.right != null) queue.add(cur.right);
            }
            levels++;
        }
        return levels - 1;
    }
    // endregion heightIterative
}
