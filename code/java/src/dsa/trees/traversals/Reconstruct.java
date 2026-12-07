package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;
import java.util.HashMap;
import java.util.Map;

/**
 * Rebuild a tree from two traversals (values must be distinct).
 *   pre + in   -> unique (LeetCode 105)
 *   post + in  -> unique (LeetCode 106)
 *   pre + post -> unique only for FULL trees (LeetCode 889)
 */
public final class Reconstruct {
    private Reconstruct() {}

    // region preIn
    public static TreeNode fromPreIn(int[] pre, int[] in) {
        Map<Integer, Integer> where = new HashMap<>();
        for (int i = 0; i < in.length; i++) where.put(in[i], i);
        return preIn(pre, 0, where, 0, in.length - 1);
    }

    /** pre[p] is the root of the subtree whose in-order span is in[lo..hi]. */
    private static TreeNode preIn(int[] pre, int p, Map<Integer, Integer> where, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(pre[p]);
        int mid = where.get(pre[p]);           // root splits the in-order span
        int leftSize = mid - lo;
        root.left = preIn(pre, p + 1, where, lo, mid - 1);
        root.right = preIn(pre, p + 1 + leftSize, where, mid + 1, hi);
        return root;
    }
    // endregion preIn

    // region postIn
    public static TreeNode fromPostIn(int[] post, int[] in) {
        Map<Integer, Integer> where = new HashMap<>();
        for (int i = 0; i < in.length; i++) where.put(in[i], i);
        return postIn(post, post.length - 1, where, 0, in.length - 1);
    }

    /** post[p] (the LAST element of the range) is the root. */
    private static TreeNode postIn(int[] post, int p, Map<Integer, Integer> where, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(post[p]);
        int mid = where.get(post[p]);
        int rightSize = hi - mid;
        root.right = postIn(post, p - 1, where, mid + 1, hi);
        root.left = postIn(post, p - 1 - rightSize, where, lo, mid - 1);
        return root;
    }
    // endregion postIn

    // region prePost
    /**
     * Pre + post: pre[p+1] is the left child's value; find it in post to learn
     * the left subtree's size. If a node has one child we cannot tell left from
     * right, so we choose left; the result is correct for full trees.
     */
    public static TreeNode fromPrePost(int[] pre, int[] post) {
        Map<Integer, Integer> where = new HashMap<>();
        for (int i = 0; i < post.length; i++) where.put(post[i], i);
        return prePost(pre, 0, pre.length - 1, where, 0);
    }

    private static TreeNode prePost(int[] pre, int pLo, int pHi, Map<Integer, Integer> where, int qLo) {
        if (pLo > pHi) return null;
        TreeNode root = new TreeNode(pre[pLo]);
        if (pLo == pHi) return root;
        int leftSize = where.get(pre[pLo + 1]) - qLo + 1;
        root.left = prePost(pre, pLo + 1, pLo + leftSize, where, qLo);
        root.right = prePost(pre, pLo + leftSize + 1, pHi, where, qLo + leftSize);
        return root;
    }
    // endregion prePost
}
