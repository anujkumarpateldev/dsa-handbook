package dsa.trees.foundations;

/**
 * The classic binary tree node used throughout the handbook (and by LeetCode).
 * Fields are public on purpose: this is the shape you will write on a whiteboard.
 */
public class TreeNode {
    public int val;
    public TreeNode left;
    public TreeNode right;

    public TreeNode(int val) {
        this.val = val;
    }

    public TreeNode(int val, TreeNode left, TreeNode right) {
        this.val = val;
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "TreeNode(" + val + ")";
    }
}
