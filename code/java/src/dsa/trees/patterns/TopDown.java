package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pattern: pass information down. Each call receives what it needs from its ancestors as parameters. */
public final class TopDown {
    private TopDown() {}

    // region hasPathSum
    /** 112: is there a root-to-leaf path whose values sum to target? Pass the remaining sum down. */
    public static boolean hasPathSum(TreeNode root, int target) {
        if (root == null) return false;
        int rest = target - root.val;
        if (root.left == null && root.right == null) return rest == 0;
        return hasPathSum(root.left, rest) || hasPathSum(root.right, rest);
    }
    // endregion hasPathSum

    // region pathSum
    /** 113: all root-to-leaf paths summing to target. One shared path list, undone on the way back (backtracking). */
    public static List<List<Integer>> pathSum(TreeNode root, int target) {
        List<List<Integer>> out = new ArrayList<>();
        collect(root, target, new ArrayList<>(), out);
        return out;
    }

    private static void collect(TreeNode x, int rest, List<Integer> path, List<List<Integer>> out) {
        if (x == null) return;
        path.add(x.val);
        rest -= x.val;
        if (x.left == null && x.right == null && rest == 0) out.add(new ArrayList<>(path));   // copy: path keeps changing
        collect(x.left, rest, path, out);
        collect(x.right, rest, path, out);
        path.remove(path.size() - 1);
    }
    // endregion pathSum

    // region sumNumbers
    /** 129: each root-to-leaf path spells a number; return their sum. Pass the number built so far. */
    public static int sumNumbers(TreeNode root) { return sumNumbers(root, 0); }

    private static int sumNumbers(TreeNode x, int prefix) {
        if (x == null) return 0;
        int cur = prefix * 10 + x.val;
        if (x.left == null && x.right == null) return cur;
        return sumNumbers(x.left, cur) + sumNumbers(x.right, cur);
    }
    // endregion sumNumbers

    // region goodNodes
    /** 1448: count nodes with no larger value on the path from the root. Pass the maximum so far. */
    public static int goodNodes(TreeNode root) { return goodNodes(root, Integer.MIN_VALUE); }

    private static int goodNodes(TreeNode x, int maxAbove) {
        if (x == null) return 0;
        int good = x.val >= maxAbove ? 1 : 0;
        int m = Math.max(maxAbove, x.val);
        return good + goodNodes(x.left, m) + goodNodes(x.right, m);
    }
    // endregion goodNodes

    // region maxAncestorDiff
    /** 1026: max |a - b| where a is an ancestor of b. Pass the min and max seen on the path. */
    public static int maxAncestorDiff(TreeNode root) { return diff(root, root.val, root.val); }

    private static int diff(TreeNode x, int lo, int hi) {
        if (x == null) return hi - lo;
        lo = Math.min(lo, x.val);
        hi = Math.max(hi, x.val);
        return Math.max(diff(x.left, lo, hi), diff(x.right, lo, hi));
    }
    // endregion maxAncestorDiff

    // region smallestFromLeaf
    /** 988: lexicographically smallest string read from a leaf up to the root (values 0..25 are letters). */
    public static String smallestFromLeaf(TreeNode root) {
        String[] best = {null};
        smallest(root, new StringBuilder(), best);
        return best[0];
    }

    private static void smallest(TreeNode x, StringBuilder path, String[] best) {
        if (x == null) return;
        path.append((char) ('a' + x.val));
        if (x.left == null && x.right == null) {
            String s = new StringBuilder(path).reverse().toString();   // compare whole strings at leaves only
            if (best[0] == null || s.compareTo(best[0]) < 0) best[0] = s;
        }
        smallest(x.left, path, best);
        smallest(x.right, path, best);
        path.setLength(path.length() - 1);
    }
    // endregion smallestFromLeaf

    // region pathSumIII
    /**
     * 437: number of downward paths (any start, any end) summing to target, in O(n).
     * Pass down a map of prefix sums on the current root path, like subarray-sum-equals-k on an array.
     */
    public static int pathSumIII(TreeNode root, int target) {
        Map<Long, Integer> seen = new HashMap<>();
        seen.put(0L, 1);                              // the empty prefix, so paths may start at the root
        return count(root, 0L, target, seen);
    }

    private static int count(TreeNode x, long sum, int target, Map<Long, Integer> seen) {
        if (x == null) return 0;
        sum += x.val;
        int here = seen.getOrDefault(sum - target, 0);   // paths ending at x
        seen.merge(sum, 1, Integer::sum);
        here += count(x.left, sum, target, seen) + count(x.right, sum, target, seen);
        seen.merge(sum, -1, Integer::sum);            // leave the path: undo
        return here;
    }
    // endregion pathSumIII
}
