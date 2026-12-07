package dsa.trees.foundations;

/**
 * LeetCode 222, Count Complete Tree Nodes, in O(log^2 n) instead of O(n).
 *
 * Idea: in a complete tree, walk the leftmost and rightmost spines. If they have
 * the same length h, the tree is perfect and has 2^h - 1 nodes (h counted in
 * levels here). Otherwise recurse into both children; at least one of them is
 * perfect and returns after one O(log n) spine walk, so only one path of
 * recursion goes deep: O(log n) levels x O(log n) per level.
 */
public final class CompleteTreeCount {
    private CompleteTreeCount() {}

    // region countNodes
    public static int countNodes(TreeNode root) {
        if (root == null) return 0;
        int leftLevels = 0, rightLevels = 0;
        for (TreeNode n = root; n != null; n = n.left) leftLevels++;
        for (TreeNode n = root; n != null; n = n.right) rightLevels++;
        if (leftLevels == rightLevels) return (1 << leftLevels) - 1; // perfect
        return 1 + countNodes(root.left) + countNodes(root.right);
    }
    // endregion countNodes
}
