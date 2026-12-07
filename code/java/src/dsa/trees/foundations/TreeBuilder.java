package dsa.trees.foundations;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Converts between a linked tree and the LeetCode-style level-order array,
 * e.g. [1, 2, 3, null, 5]. Missing children are written as null, and
 * children of null nodes are NOT written (unlike the heap/array layout).
 */
public final class TreeBuilder {
    private TreeBuilder() {}

    // region fromLevelOrder
    /** Builds a tree from a level-order array. O(n) time, O(w) extra space (w = max width). */
    public static TreeNode fromLevelOrder(Integer... values) {
        if (values.length == 0 || values[0] == null) return null;
        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        int i = 1;
        while (!queue.isEmpty() && i < values.length) {
            TreeNode cur = queue.poll();
            if (values[i] != null) {
                cur.left = new TreeNode(values[i]);
                queue.add(cur.left);
            }
            i++;
            if (i < values.length && values[i] != null) {
                cur.right = new TreeNode(values[i]);
                queue.add(cur.right);
            }
            i++;
        }
        return root;
    }
    // endregion fromLevelOrder

    /** Inverse of {@link #fromLevelOrder}: trailing nulls are trimmed. */
    public static List<Integer> toLevelOrder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Queue<TreeNode> queue = new LinkedList<>(); // LinkedList allows null elements
        queue.add(root);
        while (!queue.isEmpty()) {
            TreeNode cur = queue.poll();
            if (cur == null) {
                out.add(null);
                continue;
            }
            out.add(cur.val);
            queue.add(cur.left);
            queue.add(cur.right);
        }
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }

    /** Pretty-prints a tree sideways (root on the left) for debugging. */
    public static String draw(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        Deque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[] {root, 0});
        while (!stack.isEmpty()) {
            Object[] top = stack.pop();
            TreeNode n = (TreeNode) top[0];
            int d = (int) top[1];
            if (n == null) continue;
            stack.push(new Object[] {n.left, d + 1});
            sb.append("    ".repeat(d)).append(n.val).append('\n');
            stack.push(new Object[] {n.right, d + 1});
        }
        return sb.toString();
    }
}
