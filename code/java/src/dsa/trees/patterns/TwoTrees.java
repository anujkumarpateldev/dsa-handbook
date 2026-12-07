package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pattern: walk two trees (or two parts of one tree) in lockstep, one recursive call per pair of nodes. */
public final class TwoTrees {
    private TwoTrees() {}

    // region same
    /** 100: same shape and values. The base cases carry the logic: both null, one null, values differ. */
    public static boolean isSameTree(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && isSameTree(a.left, b.left) && isSameTree(a.right, b.right);
    }

    /** 101: a tree is symmetric if its left subtree mirrors its right subtree. */
    public static boolean isSymmetric(TreeNode root) { return root == null || mirror(root.left, root.right); }

    private static boolean mirror(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && mirror(a.left, b.right) && mirror(a.right, b.left);
    }

    /** 951: equal up to swapping the children of any nodes. */
    public static boolean flipEquiv(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        if (a.val != b.val) return false;
        return (flipEquiv(a.left, b.left) && flipEquiv(a.right, b.right))
            || (flipEquiv(a.left, b.right) && flipEquiv(a.right, b.left));
    }
    // endregion same

    // region merge
    /** 617: overlay two trees, summing values where both have a node. Reuses nodes of the inputs. */
    public static TreeNode mergeTrees(TreeNode a, TreeNode b) {
        if (a == null) return b;
        if (b == null) return a;
        TreeNode x = new TreeNode(a.val + b.val);
        x.left = mergeTrees(a.left, b.left);
        x.right = mergeTrees(a.right, b.right);
        return x;
    }
    // endregion merge

    // region subtree
    /**
     * 572: is t a subtree of s? Naively O(|s| · |t|). Here O(|s| + |t|): give every distinct subtree shape an
     * integer ID (Merkle-style hashing without collisions), then look for t's ID among s's subtrees.
     */
    public static boolean isSubtree(TreeNode s, TreeNode t) {
        Map<List<Integer>, Integer> ids = new HashMap<>();
        int target = id(t, ids, null);
        List<Integer> all = new ArrayList<>();
        id(s, ids, all);
        return all.contains(target);
    }

    /** ID of x's subtree: equal IDs exactly for identical subtrees. */
    private static int id(TreeNode x, Map<List<Integer>, Integer> ids, List<Integer> all) {
        if (x == null) return 0;
        List<Integer> key = List.of(x.val, id(x.left, ids, all), id(x.right, ids, all));
        int v = ids.computeIfAbsent(key, k -> ids.size() + 1);
        if (all != null) all.add(v);
        return v;
    }

    /** 652: one root of each group of duplicate subtrees, using the same IDs. */
    public static List<TreeNode> findDuplicateSubtrees(TreeNode root) {
        Map<List<Integer>, Integer> ids = new HashMap<>();
        Map<Integer, Integer> count = new HashMap<>();
        List<TreeNode> out = new ArrayList<>();
        dup(root, ids, count, out);
        return out;
    }

    private static int dup(TreeNode x, Map<List<Integer>, Integer> ids, Map<Integer, Integer> count, List<TreeNode> out) {
        if (x == null) return 0;
        List<Integer> key = List.of(x.val, dup(x.left, ids, count, out), dup(x.right, ids, count, out));
        int v = ids.computeIfAbsent(key, k -> ids.size() + 1);
        if (count.merge(v, 1, Integer::sum) == 2) out.add(x);   // report on the second sighting only
        return v;
    }
    // endregion subtree

    // region leafSimilar
    /** 872: same sequence of leaf values, left to right. */
    public static boolean leafSimilar(TreeNode a, TreeNode b) { return leaves(a, new ArrayList<>()).equals(leaves(b, new ArrayList<>())); }

    private static List<Integer> leaves(TreeNode x, List<Integer> out) {
        if (x == null) return out;
        if (x.left == null && x.right == null) out.add(x.val);
        leaves(x.left, out);
        leaves(x.right, out);
        return out;
    }
    // endregion leafSimilar
}
