package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * The three depth-first orders, each written recursively and iteratively.
 * The iterative versions use an explicit stack on the heap, so they cannot
 * overflow the JVM thread stack on deep (degenerate) trees.
 */
public final class DepthFirst {
    private DepthFirst() {}

    // region recursive
    public static List<Integer> preorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        pre(root, out);
        return out;
    }

    private static void pre(TreeNode n, List<Integer> out) {
        if (n == null) return;
        out.add(n.val);      // visit
        pre(n.left, out);    // left
        pre(n.right, out);   // right
    }

    public static List<Integer> inorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        in(root, out);
        return out;
    }

    private static void in(TreeNode n, List<Integer> out) {
        if (n == null) return;
        in(n.left, out);
        out.add(n.val);
        in(n.right, out);
    }

    public static List<Integer> postorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        post(root, out);
        return out;
    }

    private static void post(TreeNode n, List<Integer> out) {
        if (n == null) return;
        post(n.left, out);
        post(n.right, out);
        out.add(n.val);
    }
    // endregion recursive

    // region preorderIterative
    /** Pop, visit, push right then left (so left is popped first). */
    public static List<Integer> preorderIterative(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        if (root == null) return out;
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            out.add(n.val);
            if (n.right != null) stack.push(n.right);
            if (n.left != null) stack.push(n.left);
        }
        return out;
    }
    // endregion preorderIterative

    // region inorderIterative
    /** Go left as far as possible, pushing the path; pop, visit, then turn right. */
    public static List<Integer> inorderIterative(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            cur = stack.pop();
            out.add(cur.val);
            cur = cur.right;
        }
        return out;
    }
    // endregion inorderIterative

    // region postorderIterative
    /**
     * One stack plus a `prev` pointer. A node on top of the stack is visited
     * only when its right subtree is empty or was the last thing we visited.
     */
    public static List<Integer> postorderIterative(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode cur = root, prev = null;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            TreeNode top = stack.peek();
            if (top.right != null && top.right != prev) {
                cur = top.right;          // right subtree not done yet
            } else {
                stack.pop();
                out.add(top.val);
                prev = top;
            }
        }
        return out;
    }
    // endregion postorderIterative

    // region postorderReversed
    /** Trick: root-right-left pre-order, reversed, is left-right-root post-order. */
    public static List<Integer> postorderByReversal(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        if (root == null) return out;
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            out.add(n.val);
            if (n.left != null) stack.push(n.left);
            if (n.right != null) stack.push(n.right);
        }
        Collections.reverse(out);
        return out;
    }
    // endregion postorderReversed

    // region unified
    /**
     * One template for all three orders: push a node twice, once "to expand"
     * and once "to visit". Changing the push order changes the traversal.
     * Order codes: 0 = pre, 1 = in, 2 = post.
     */
    public static List<Integer> traverse(TreeNode root, int order) {
        List<Integer> out = new ArrayList<>();
        Deque<Object[]> stack = new ArrayDeque<>();
        if (root != null) stack.push(new Object[] {root, false});
        while (!stack.isEmpty()) {
            Object[] top = stack.pop();
            TreeNode n = (TreeNode) top[0];
            if ((boolean) top[1]) {
                out.add(n.val);
                continue;
            }
            // Push in reverse of the desired order: the stack flips it.
            if (order == 2) stack.push(new Object[] {n, true});
            if (n.right != null) stack.push(new Object[] {n.right, false});
            if (order == 1) stack.push(new Object[] {n, true});
            if (n.left != null) stack.push(new Object[] {n.left, false});
            if (order == 0) stack.push(new Object[] {n, true});
        }
        return out;
    }
    // endregion unified
}
