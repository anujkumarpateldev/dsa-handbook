package dsa.trees.bst;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Binary search tree operations on the plain {@link TreeNode} used by LeetCode.
 * Invariant: for every node, all keys in its left subtree are smaller and all
 * keys in its right subtree are larger (keys are distinct).
 * Every operation is O(h); h is O(log n) only if the tree is balanced (Module 4).
 */
public final class BstOps {
    private BstOps() {}

    // region search
    /** Iterative: one comparison per level, O(1) space. */
    public static TreeNode search(TreeNode root, int key) {
        TreeNode cur = root;
        while (cur != null && cur.val != key) cur = key < cur.val ? cur.left : cur.right;
        return cur;
    }
    // endregion search

    // region minMax
    public static TreeNode min(TreeNode root) {
        if (root == null) return null;
        while (root.left != null) root = root.left;
        return root;
    }

    public static TreeNode max(TreeNode root) {
        if (root == null) return null;
        while (root.right != null) root = root.right;
        return root;
    }
    // endregion minMax

    // region floorCeiling
    /** Largest key <= x, or null. Every time we go right, the current node is a candidate. */
    public static Integer floor(TreeNode root, int x) {
        Integer best = null;
        for (TreeNode cur = root; cur != null; ) {
            if (cur.val == x) return x;
            if (cur.val < x) {
                best = cur.val;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return best;
    }

    /** Smallest key >= x, or null. Mirror image of floor. */
    public static Integer ceiling(TreeNode root, int x) {
        Integer best = null;
        for (TreeNode cur = root; cur != null; ) {
            if (cur.val == x) return x;
            if (cur.val > x) {
                best = cur.val;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return best;
    }
    // endregion floorCeiling

    // region insert
    /** Returns the (possibly new) root. Duplicates are ignored. */
    public static TreeNode insert(TreeNode root, int key) {
        if (root == null) return new TreeNode(key);
        if (key < root.val) root.left = insert(root.left, key);
        else if (key > root.val) root.right = insert(root.right, key);
        return root;
    }

    /** Iterative insert: walk down remembering the parent, then hang the new leaf. */
    public static TreeNode insertIterative(TreeNode root, int key) {
        TreeNode node = new TreeNode(key);
        if (root == null) return node;
        TreeNode parent = null, cur = root;
        while (cur != null) {
            parent = cur;
            if (key == cur.val) return root;
            cur = key < cur.val ? cur.left : cur.right;
        }
        if (key < parent.val) parent.left = node;
        else parent.right = node;
        return root;
    }
    // endregion insert

    // region delete
    /**
     * LeetCode 450. Three cases for the node to delete:
     *   0 children: just remove it.
     *   1 child:    splice it out; the child takes its place.
     *   2 children: copy the in-order successor's key here (the minimum of the
     *               right subtree, which has no left child), then delete the
     *               successor from the right subtree: that is case 0 or 1.
     */
    public static TreeNode delete(TreeNode root, int key) {
        if (root == null) return null;
        if (key < root.val) {
            root.left = delete(root.left, key);
        } else if (key > root.val) {
            root.right = delete(root.right, key);
        } else {
            if (root.left == null) return root.right;   // covers 0 and 1 child
            if (root.right == null) return root.left;
            TreeNode succ = min(root.right);
            root.val = succ.val;
            root.right = delete(root.right, succ.val);
        }
        return root;
    }
    // endregion delete

    // region successor
    /**
     * In-order successor of key without parent pointers (LeetCode 285).
     * If the node has a right subtree, it is the minimum there. Otherwise it is
     * the last ancestor where we turned left on the way down. One walk does both.
     */
    public static TreeNode successor(TreeNode root, int key) {
        TreeNode best = null, cur = root;
        while (cur != null) {
            if (key < cur.val) {
                best = cur;          // cur is larger: candidate, look for a smaller one
                cur = cur.left;
            } else {
                cur = cur.right;     // cur <= key: successor must be to the right
            }
        }
        return best;
    }

    public static TreeNode predecessor(TreeNode root, int key) {
        TreeNode best = null, cur = root;
        while (cur != null) {
            if (key > cur.val) {
                best = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return best;
    }
    // endregion successor

    // region validate
    /**
     * LeetCode 98. Each node must lie in an open interval (lo, hi) inherited
     * from its ancestors; checking only parent vs child is the classic bug.
     * Bounds are long so Integer.MIN_VALUE / MAX_VALUE keys work.
     */
    public static boolean isValid(TreeNode root) {
        return isValid(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean isValid(TreeNode n, long lo, long hi) {
        if (n == null) return true;
        if (n.val <= lo || n.val >= hi) return false;
        return isValid(n.left, lo, n.val) && isValid(n.right, n.val, hi);
    }

    /** Alternative: in-order must be strictly increasing. Iterative, so safe on deep trees. */
    public static boolean isValidInorder(TreeNode root) {
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode cur = root;
        Long prev = null;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            cur = stack.pop();
            if (prev != null && cur.val <= prev) return false;
            prev = (long) cur.val;
            cur = cur.right;
        }
        return true;
    }
    // endregion validate

    // region kthSmallest
    /** LeetCode 230: stop the iterative in-order after k pops. O(h + k). */
    public static int kthSmallest(TreeNode root, int k) {
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode cur = root;
        while (true) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            if (stack.isEmpty()) throw new IllegalArgumentException("k > size");
            cur = stack.pop();
            if (--k == 0) return cur.val;
            cur = cur.right;
        }
    }
    // endregion kthSmallest

    // region lca
    /** LeetCode 235: the first node whose key lies between p and q is their LCA. O(h). */
    public static TreeNode lowestCommonAncestor(TreeNode root, int p, int q) {
        int lo = Math.min(p, q), hi = Math.max(p, q);
        TreeNode cur = root;
        while (cur != null) {
            if (hi < cur.val) cur = cur.left;
            else if (lo > cur.val) cur = cur.right;
            else return cur;          // split point
        }
        return null;
    }
    // endregion lca

    // region fromSorted
    /** LeetCode 108: middle element as root gives a height-balanced BST. O(n). */
    public static TreeNode fromSorted(int[] sorted) {
        return build(sorted, 0, sorted.length - 1);
    }

    private static TreeNode build(int[] a, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        return new TreeNode(a[mid], build(a, lo, mid - 1), build(a, mid + 1, hi));
    }
    // endregion fromSorted

    // region rangeSum
    /** LeetCode 938: prune subtrees that cannot intersect [lo, hi]. O(h + m), m = nodes in range. */
    public static long rangeSum(TreeNode root, int lo, int hi) {
        if (root == null) return 0;
        if (root.val < lo) return rangeSum(root.right, lo, hi);
        if (root.val > hi) return rangeSum(root.left, lo, hi);
        return root.val + rangeSum(root.left, lo, hi) + rangeSum(root.right, lo, hi);
    }
    // endregion rangeSum

    // region trim
    /** LeetCode 669: keep only keys in [lo, hi]; whole subtrees fall away at once. */
    public static TreeNode trim(TreeNode root, int lo, int hi) {
        if (root == null) return null;
        if (root.val < lo) return trim(root.right, lo, hi);
        if (root.val > hi) return trim(root.left, lo, hi);
        root.left = trim(root.left, lo, hi);
        root.right = trim(root.right, lo, hi);
        return root;
    }
    // endregion trim
}
