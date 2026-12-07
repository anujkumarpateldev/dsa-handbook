package dsa.trees.traversals;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Entry/exit timestamps from one DFS over a rooted tree (nodes 0..n-1, child lists).
 *   - u is an ancestor of v  iff  tin[u] <= tin[v] && tout[v] <= tout[u]
 *   - the subtree of v is exactly the nodes with tin in [tin[v], tout[v]]
 * This turns subtree queries into range queries over an array (Module 7).
 */
public final class EulerTour {
    public final int[] tin;
    public final int[] tout;
    /** order[t] = node with entry time t. */
    public final int[] order;

    // region build
    public EulerTour(List<List<Integer>> children, int root) {
        int n = children.size();
        tin = new int[n];
        tout = new int[n];
        order = new int[n];
        int[] next = new int[n];               // next child index to explore, per node
        Deque<Integer> stack = new ArrayDeque<>();
        int timer = 0;
        stack.push(root);
        tin[root] = timer;
        order[timer++] = root;
        while (!stack.isEmpty()) {
            int u = stack.peek();
            if (next[u] < children.get(u).size()) {
                int v = children.get(u).get(next[u]++);
                tin[v] = timer;
                order[timer++] = v;
                stack.push(v);
            } else {
                tout[u] = timer - 1;           // last entry time inside u's subtree
                stack.pop();
            }
        }
    }
    // endregion build

    // region queries
    public boolean isAncestor(int u, int v) {
        return tin[u] <= tin[v] && tout[v] <= tout[u];
    }

    public int subtreeSize(int v) {
        return tout[v] - tin[v] + 1;
    }
    // endregion queries
}
