package dsa.trees.patterns;

import dsa.trees.foundations.TreeNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Pattern: when paths may go up as well as down, treat the tree as an undirected graph. */
public final class TreeAsGraph {
    private TreeAsGraph() {}

    // region distanceK
    /** 863: values of all nodes at distance k from target. Record parents, then BFS in three directions. */
    public static List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode x = q.poll();
            if (x.left != null) { parent.put(x.left, x); q.add(x.left); }
            if (x.right != null) { parent.put(x.right, x); q.add(x.right); }
        }
        Set<TreeNode> seen = new HashSet<>();
        q.add(target);
        seen.add(target);
        for (int d = 0; d < k && !q.isEmpty(); d++)
            for (int size = q.size(); size > 0; size--) {
                TreeNode x = q.poll();
                for (TreeNode y : new TreeNode[] {x.left, x.right, parent.get(x)})
                    if (y != null && seen.add(y)) q.add(y);
            }
        List<Integer> out = new ArrayList<>();
        for (TreeNode x : q) out.add(x.val);
        return out;
    }
    // endregion distanceK

    // region infection
    /** 2385: minutes for an infection starting at value start to reach every node = eccentricity of start. */
    public static int amountOfTime(TreeNode root, int start) {
        Map<Integer, List<Integer>> adj = new HashMap<>();
        buildAdjacency(root, adj);
        return farthest(adj, start)[1];
    }

    private static void buildAdjacency(TreeNode x, Map<Integer, List<Integer>> adj) {
        adj.computeIfAbsent(x.val, v -> new ArrayList<>());
        for (TreeNode c : new TreeNode[] {x.left, x.right}) {
            if (c == null) continue;
            adj.get(x.val).add(c.val);
            adj.computeIfAbsent(c.val, v -> new ArrayList<>()).add(x.val);
            buildAdjacency(c, adj);
        }
    }

    /** BFS from s: returns {a farthest node, its distance}. */
    static int[] farthest(Map<Integer, List<Integer>> adj, int s) {
        Map<Integer, Integer> dist = new HashMap<>();
        Queue<Integer> q = new ArrayDeque<>();
        q.add(s);
        dist.put(s, 0);
        int far = s;
        while (!q.isEmpty()) {
            int x = q.poll();
            if (dist.get(x) > dist.get(far)) far = x;
            for (int y : adj.get(x)) if (dist.putIfAbsent(y, dist.get(x) + 1) == null) q.add(y);
        }
        return new int[] {far, dist.get(far)};
    }
    // endregion infection

    // region diameter
    /** 1245: diameter of a general tree given as edges: BFS to the farthest node u, then BFS from u. */
    public static int treeDiameter(int[][] edges) {
        if (edges.length == 0) return 0;
        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (int[] e : edges) {
            adj.computeIfAbsent(e[0], v -> new ArrayList<>()).add(e[1]);
            adj.computeIfAbsent(e[1], v -> new ArrayList<>()).add(e[0]);
        }
        int u = farthest(adj, edges[0][0])[0];        // u is an end of some longest path
        return farthest(adj, u)[1];
    }
    // endregion diameter

    // region minHeight
    /** 310: roots that minimise height = centres of the tree. Peel leaves layer by layer until 1 or 2 remain. */
    public static List<Integer> findMinHeightTrees(int n, int[][] edges) {
        if (n == 1) return List.of(0);
        List<Set<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new HashSet<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        List<Integer> leaves = new ArrayList<>();
        for (int i = 0; i < n; i++) if (adj.get(i).size() == 1) leaves.add(i);
        int remaining = n;
        while (remaining > 2) {
            remaining -= leaves.size();
            List<Integer> next = new ArrayList<>();
            for (int leaf : leaves) {
                int nb = adj.get(leaf).iterator().next();
                adj.get(nb).remove(leaf);
                if (adj.get(nb).size() == 1) next.add(nb);
            }
            leaves = next;
        }
        return leaves;
    }
    // endregion minHeight

    // region reroot
    /**
     * 834: for every node, the sum of distances to all other nodes, in O(n) total, by rerooting.
     * Pass 1 (post-order from root 0): size[v] and the answer for the root.
     * Pass 2 (pre-order): moving the root from v to child c brings size[c] nodes 1 closer and n - size[c] nodes 1 farther.
     */
    public static int[] sumOfDistancesInTree(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n], size = new int[n], ans = new int[n];
        parent[0] = -1;
        int head = 0, tail = 0;
        order[tail++] = 0;
        while (head < tail) {                         // BFS order: iterative, safe for deep trees
            int v = order[head++];
            for (int c : adj.get(v)) if (c != parent[v]) { parent[c] = v; order[tail++] = c; }
        }
        int[] depth = new int[n];
        for (int i = 1; i < n; i++) depth[order[i]] = depth[parent[order[i]]] + 1;
        for (int i = n - 1; i >= 0; i--) {            // children before parents
            int v = order[i];
            size[v] += 1;
            if (parent[v] >= 0) size[parent[v]] += size[v];
            ans[0] += depth[v];
        }
        for (int i = 1; i < n; i++) {                 // parents before children
            int c = order[i];
            ans[c] = ans[parent[c]] - size[c] + (n - size[c]);
        }
        return ans;
    }
    // endregion reroot
}
