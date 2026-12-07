package dsa.trees.traversals;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/** Level-order traversal and the common problems built on it. */
public final class BreadthFirst {
    private BreadthFirst() {}

    // region levels
    /** LeetCode 102. The inner loop runs exactly once per node on the current level. */
    public static List<List<Integer>> levels(TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        if (root == null) return out;
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            int width = queue.size();          // freeze the level size
            List<Integer> level = new ArrayList<>(width);
            for (int i = 0; i < width; i++) {
                TreeNode n = queue.poll();
                level.add(n.val);
                if (n.left != null) queue.add(n.left);
                if (n.right != null) queue.add(n.right);
            }
            out.add(level);
        }
        return out;
    }
    // endregion levels

    // region zigzag
    /** LeetCode 103: reverse every other level. O(n) total. */
    public static List<List<Integer>> zigzag(TreeNode root) {
        List<List<Integer>> out = levels(root);
        for (int i = 1; i < out.size(); i += 2) Collections.reverse(out.get(i));
        return out;
    }
    // endregion zigzag

    // region rightSideView
    /** LeetCode 199: the last node of each level. */
    public static List<Integer> rightSideView(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        for (List<Integer> level : levels(root)) out.add(level.get(level.size() - 1));
        return out;
    }
    // endregion rightSideView

    // region maxWidth
    /**
     * LeetCode 662: width counts the gaps between the leftmost and rightmost
     * node, so we label nodes with their heap index (Module 1). Indices are
     * re-based at each level so they stay small and never overflow.
     */
    public static int maxWidth(TreeNode root) {
        if (root == null) return 0;
        Queue<TreeNode> nodes = new ArrayDeque<>();
        Queue<Long> idx = new ArrayDeque<>();
        nodes.add(root);
        idx.add(0L);
        int best = 0;
        while (!nodes.isEmpty()) {
            int width = nodes.size();
            long first = idx.peek(), lastK = 0;
            for (int i = 0; i < width; i++) {
                TreeNode n = nodes.poll();
                long k = idx.poll() - first;       // position within this level
                lastK = k;
                if (n.left != null) { nodes.add(n.left); idx.add(2 * k + 1); }
                if (n.right != null) { nodes.add(n.right); idx.add(2 * k + 2); }
            }
            best = Math.max(best, (int) (lastK + 1));
        }
        return best;
    }
    // endregion maxWidth

    // region verticalOrder
    /**
     * Vertical order (LeetCode 314 style): column = 0 at root, -1 going left,
     * +1 going right. BFS guarantees top-to-bottom order within a column.
     */
    public static List<List<Integer>> verticalOrder(TreeNode root) {
        Map<Integer, List<Integer>> byColumn = new TreeMap<>();
        if (root == null) return new ArrayList<>();
        Queue<TreeNode> nodes = new LinkedList<>();
        Queue<Integer> cols = new LinkedList<>();
        nodes.add(root);
        cols.add(0);
        while (!nodes.isEmpty()) {
            TreeNode n = nodes.poll();
            int c = cols.poll();
            byColumn.computeIfAbsent(c, k -> new ArrayList<>()).add(n.val);
            if (n.left != null) { nodes.add(n.left); cols.add(c - 1); }
            if (n.right != null) { nodes.add(n.right); cols.add(c + 1); }
        }
        return new ArrayList<>(byColumn.values());
    }
    // endregion verticalOrder
}
