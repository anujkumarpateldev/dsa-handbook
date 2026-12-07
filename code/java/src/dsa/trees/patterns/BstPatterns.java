package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.Deque;

/** Pattern: use the BST order. In-order visits keys sorted; bounds passed down prune whole subtrees. */
public final class BstPatterns {
    private BstPatterns() {}

    // region greater
    /** 538 / 1038: replace each key by the sum of all keys greater than or equal to it. Reverse in-order. */
    public static TreeNode convertBST(TreeNode root) {
        int[] running = {0};
        reverseInorder(root, running);
        return root;
    }

    private static void reverseInorder(TreeNode x, int[] running) {
        if (x == null) return;
        reverseInorder(x.right, running);             // larger keys first
        running[0] += x.val;
        x.val = running[0];
        reverseInorder(x.left, running);
    }
    // endregion greater

    // region recover
    /** 99: exactly two nodes of a BST were swapped; swap them back. Find the inversions in the in-order sequence. */
    public static void recoverTree(TreeNode root) {
        TreeNode first = null, second = null, prev = null;
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode x = root;
        while (x != null || !stack.isEmpty()) {
            while (x != null) { stack.push(x); x = x.left; }
            x = stack.pop();
            if (prev != null && prev.val > x.val) {   // an inversion
                if (first == null) first = prev;      // first inversion: the larger one is out of place
                second = x;                           // last inversion: the smaller one is out of place
            }
            prev = x;
            x = x.right;
        }
        int t = first.val; first.val = second.val; second.val = t;
    }
    // endregion recover

    // region fromPreorder
    /** 1008: rebuild a BST from its pre-order sequence in O(n), passing an upper bound down. */
    public static TreeNode bstFromPreorder(int[] pre) {
        int[] i = {0};
        return build(pre, i, Integer.MAX_VALUE);
    }

    private static TreeNode build(int[] pre, int[] i, int bound) {
        if (i[0] == pre.length || pre[i[0]] > bound) return null;   // next key belongs higher up
        TreeNode x = new TreeNode(pre[i[0]++]);
        x.left = build(pre, i, x.val);
        x.right = build(pre, i, bound);
        return x;
    }
    // endregion fromPreorder

    // region closest
    /** 270: the key closest to target (smaller key on ties). One root-to-leaf walk: O(h). */
    public static int closestValue(TreeNode root, double target) {
        int best = root.val;
        for (TreeNode x = root; x != null; x = target < x.val ? x.left : x.right) {
            double d = Math.abs(x.val - target), b = Math.abs(best - target);
            if (d < b || (d == b && x.val < best)) best = x.val;
        }
        return best;
    }
    // endregion closest

    // region twoSum
    /** 653: do two different keys sum to k? Two BST iterators, one ascending and one descending: O(h) space. */
    public static boolean findTarget(TreeNode root, int k) {
        Deque<TreeNode> lo = new ArrayDeque<>(), hi = new ArrayDeque<>();
        pushLeft(root, lo);
        pushRight(root, hi);
        while (!lo.isEmpty() && !hi.isEmpty() && lo.peek() != hi.peek()) {
            int sum = lo.peek().val + hi.peek().val;
            if (sum == k) return true;
            if (sum < k) { TreeNode x = lo.pop(); pushLeft(x.right, lo); }   // next larger
            else { TreeNode x = hi.pop(); pushRight(x.left, hi); }            // next smaller
        }
        return false;
    }

    private static void pushLeft(TreeNode x, Deque<TreeNode> s) { for (; x != null; x = x.left) s.push(x); }

    private static void pushRight(TreeNode x, Deque<TreeNode> s) { for (; x != null; x = x.right) s.push(x); }
    // endregion twoSum

    // region codec
    /** 449: serialise a BST compactly: its pre-order alone determines it, so no null markers are needed. */
    public static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        pre(root, sb);
        return sb.toString().trim();
    }

    private static void pre(TreeNode x, StringBuilder sb) {
        if (x == null) return;
        sb.append(x.val).append(' ');
        pre(x.left, sb);
        pre(x.right, sb);
    }

    public static TreeNode deserialize(String data) {
        if (data.isEmpty()) return null;
        String[] parts = data.split(" ");
        int[] pre = new int[parts.length];
        for (int i = 0; i < parts.length; i++) pre[i] = Integer.parseInt(parts[i]);
        return bstFromPreorder(pre);
    }
    // endregion codec
}
