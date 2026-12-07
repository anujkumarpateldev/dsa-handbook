package dsa.trees.bst;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

/** LeetCode 173: in-order iterator, O(1) amortised next(), O(h) memory. */
public class BstIterator {
    // region iterator
    private final Deque<TreeNode> stack = new ArrayDeque<>();

    public BstIterator(TreeNode root) {
        pushLeft(root);
    }

    public boolean hasNext() {
        return !stack.isEmpty();
    }

    public int next() {
        if (stack.isEmpty()) throw new NoSuchElementException();
        TreeNode n = stack.pop();
        pushLeft(n.right);           // next smallest keys live in the right subtree's left spine
        return n.val;
    }

    private void pushLeft(TreeNode n) {
        for (; n != null; n = n.left) stack.push(n);
    }
    // endregion iterator
}
