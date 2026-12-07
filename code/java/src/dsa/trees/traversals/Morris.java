package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.List;

/**
 * Morris traversal: in-order and pre-order in O(n) time and O(1) extra space,
 * by temporarily pointing each in-order predecessor's null right pointer back
 * to the current node (a "thread"). The tree is restored by the time we finish.
 */
public final class Morris {
    private Morris() {}

    // region inorder
    public static List<Integer> inorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {
                out.add(cur.val);          // nothing on the left: visit, go right
                cur = cur.right;
                continue;
            }
            TreeNode pred = cur.left;      // rightmost node of the left subtree
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) {
                pred.right = cur;          // first arrival: lay the thread, go left
                cur = cur.left;
            } else {
                pred.right = null;         // second arrival via thread: remove it
                out.add(cur.val);          // left subtree done, visit
                cur = cur.right;
            }
        }
        return out;
    }
    // endregion inorder

    // region preorder
    /** Same walk; the only change is visiting on FIRST arrival instead of second. */
    public static List<Integer> preorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {
                out.add(cur.val);
                cur = cur.right;
                continue;
            }
            TreeNode pred = cur.left;
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) {
                out.add(cur.val);          // visit before descending
                pred.right = cur;
                cur = cur.left;
            } else {
                pred.right = null;
                cur = cur.right;
            }
        }
        return out;
    }
    // endregion preorder
}
