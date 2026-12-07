package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 297: serialise a binary tree to a string and back.
 * Format: pre-order with "#" for null, comma separated. "1,2,#,#,3,4,#,#,5,#,#"
 * Every node contributes one token and every null one token: 2n + 1 tokens.
 */
public final class Codec {
    private Codec() {}

    // region serialize
    public static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        Deque<TreeNode> stack = new ArrayDeque<>();
        // ArrayDeque forbids nulls, so we handle null children inline.
        if (root == null) return "#";
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            if (n == NULL) {
                sb.append("#,");
                continue;
            }
            sb.append(n.val).append(',');
            stack.push(n.right == null ? NULL : n.right);
            stack.push(n.left == null ? NULL : n.left);
        }
        sb.setLength(sb.length() - 1);
        return sb.toString();
    }

    /** Sentinel standing in for null on the stack. */
    private static final TreeNode NULL = new TreeNode(0);
    // endregion serialize

    // region deserialize
    public static TreeNode deserialize(String data) {
        String[] tokens = data.split(",");
        int[] pos = {0};
        TreeNode root = build(tokens, pos);
        if (pos[0] != tokens.length) throw new IllegalArgumentException("trailing tokens");
        return root;
    }

    /** Pre-order with null markers is self-delimiting: the recursion knows when each subtree ends. */
    private static TreeNode build(String[] tokens, int[] pos) {
        if (pos[0] >= tokens.length) throw new IllegalArgumentException("truncated input");
        String t = tokens[pos[0]++];
        if (t.equals("#")) return null;
        TreeNode n = new TreeNode(Integer.parseInt(t));
        n.left = build(tokens, pos);
        n.right = build(tokens, pos);
        return n;
    }
    // endregion deserialize
}
