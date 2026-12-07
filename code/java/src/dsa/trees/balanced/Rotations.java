package dsa.trees.balanced;

import dsa.trees.foundations.TreeNode;

/**
 * The one primitive behind every balanced BST. A rotation changes the shape
 * locally (three pointers) while keeping in-order, and therefore the BST
 * invariant, unchanged.
 *
 *        y                         x
 *       / \     rotateRight(y)    / \
 *      x   C    ------------->   A   y
 *     / \       <-------------      / \
 *    A   B      rotateLeft(x)      B   C
 *
 * In-order is A x B y C on both sides.
 */
public final class Rotations {
    private Rotations() {}

    // region rotations
    /** Returns the new subtree root (x). The caller must re-link it to y's old parent. */
    public static TreeNode rotateRight(TreeNode y) {
        TreeNode x = y.left;
        y.left = x.right;      // B moves from x to y
        x.right = y;
        return x;
    }

    public static TreeNode rotateLeft(TreeNode x) {
        TreeNode y = x.right;
        x.right = y.left;      // B moves from y to x
        y.left = x;
        return y;
    }
    // endregion rotations

    // region dsw
    /**
     * Day-Stout-Warren: rebalance any BST in O(n) time and O(1) extra space.
     * Phase 1 rotates right until the tree is a right-going "vine" (sorted list).
     * Phase 2 compresses the vine with rounds of left rotations.
     */
    public static TreeNode balance(TreeNode root) {
        TreeNode pseudo = new TreeNode(0, null, root);   // dummy parent simplifies re-linking
        int n = treeToVine(pseudo);
        int m = (1 << (31 - Integer.numberOfLeadingZeros(n + 1))) - 1; // largest 2^k - 1 <= n
        compress(pseudo, n - m);                                    // make the bottom level
        for (; m > 1; m /= 2) compress(pseudo, m / 2);
        return pseudo.right;
    }

    private static int treeToVine(TreeNode pseudo) {
        int size = 0;
        TreeNode tail = pseudo, rest = tail.right;
        while (rest != null) {
            if (rest.left == null) {
                tail = rest;
                rest = rest.right;
                size++;
            } else {
                rest = rotateRight(rest);
                tail.right = rest;
            }
        }
        return size;
    }

    private static void compress(TreeNode pseudo, int count) {
        TreeNode scanner = pseudo;
        for (int i = 0; i < count; i++) {
            scanner.right = rotateLeft(scanner.right);
            scanner = scanner.right;
        }
    }
    // endregion dsw
}
