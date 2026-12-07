package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Pattern: process the tree one level at a time with a queue, reading the level size before each pass. */
public final class LevelOrder {
    private LevelOrder() {}

    // region template
    /** 515: the largest value in each row. The template: size = queue.size(), then exactly size polls. */
    public static List<Integer> largestValues(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            int size = q.size(), best = Integer.MIN_VALUE;
            for (int i = 0; i < size; i++) {
                TreeNode x = q.poll();
                best = Math.max(best, x.val);
                if (x.left != null) q.add(x.left);
                if (x.right != null) q.add(x.right);
            }
            out.add(best);
        }
        return out;
    }
    // endregion template

    // region deepest
    /** 1302: sum of the values on the deepest level: the last level's sum. */
    public static int deepestLeavesSum(TreeNode root) {
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int sum = 0;
        while (!q.isEmpty()) {
            sum = 0;                                  // restart for each level; the last one wins
            for (int size = q.size(); size > 0; size--) {
                TreeNode x = q.poll();
                sum += x.val;
                if (x.left != null) q.add(x.left);
                if (x.right != null) q.add(x.right);
            }
        }
        return sum;
    }
    // endregion deepest

    // region maxLevelSum
    /** 1161: the smallest level number (root = 1) with the largest sum. */
    public static int maxLevelSum(TreeNode root) {
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int level = 0, bestLevel = 1;
        long best = Long.MIN_VALUE;
        while (!q.isEmpty()) {
            level++;
            long sum = 0;
            for (int size = q.size(); size > 0; size--) {
                TreeNode x = q.poll();
                sum += x.val;
                if (x.left != null) q.add(x.left);
                if (x.right != null) q.add(x.right);
            }
            if (sum > best) { best = sum; bestLevel = level; }
        }
        return bestLevel;
    }
    // endregion maxLevelSum

    // region connect
    /** A node with a next pointer, as in LeetCode 116 and 117. */
    public static final class Node {
        public int val;
        public Node left, right, next;
        public Node(int val) { this.val = val; }
    }

    /**
     * 117: point each node's next at the node to its right on the same level, in O(1) extra space.
     * Walk the current level through the next pointers already set, and link the level below as you go.
     */
    public static Node connect(Node root) {
        Node levelStart = root;
        while (levelStart != null) {
            Node dummy = new Node(0), tail = dummy;   // builds the next level's linked list
            for (Node x = levelStart; x != null; x = x.next) {
                if (x.left != null) { tail.next = x.left; tail = tail.next; }
                if (x.right != null) { tail.next = x.right; tail = tail.next; }
            }
            levelStart = dummy.next;
        }
        return root;
    }
    // endregion connect

    // region evenOdd
    /** 1609: even levels strictly increasing odd values, odd levels strictly decreasing even values. */
    public static boolean isEvenOddTree(TreeNode root) {
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        for (int level = 0; !q.isEmpty(); level++) {
            boolean even = level % 2 == 0;
            int prev = even ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            for (int size = q.size(); size > 0; size--) {
                TreeNode x = q.poll();
                if (even && (x.val % 2 == 0 || x.val <= prev)) return false;
                if (!even && (x.val % 2 == 1 || x.val >= prev)) return false;
                prev = x.val;
                if (x.left != null) q.add(x.left);
                if (x.right != null) q.add(x.right);
            }
        }
        return true;
    }
    // endregion evenOdd
}
