package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Interview problems solved with union-find. */
public final class UnionFindPatterns {
    private UnionFindPatterns() {}

    // region redundant
    /** LeetCode 684: the edge that closes a cycle in a graph that was a tree plus one edge. */
    public static int[] redundantConnection(int[][] edges) {
        UnionFind uf = new UnionFind(edges.length + 1);
        for (int[] e : edges) if (!uf.union(e[0], e[1])) return e;   // already connected: cycle
        throw new IllegalArgumentException("no cycle");
    }
    // endregion redundant

    // region accounts
    /** LeetCode 721: merge accounts that share an email. Union emails, then group by root. */
    public static List<List<String>> accountsMerge(List<List<String>> accounts) {
        Map<String, Integer> id = new HashMap<>();
        Map<String, String> owner = new HashMap<>();
        for (List<String> acc : accounts)
            for (int i = 1; i < acc.size(); i++) {
                id.putIfAbsent(acc.get(i), id.size());
                owner.put(acc.get(i), acc.get(0));
            }
        UnionFind uf = new UnionFind(id.size());
        for (List<String> acc : accounts)
            for (int i = 2; i < acc.size(); i++) uf.union(id.get(acc.get(1)), id.get(acc.get(i)));
        Map<Integer, TreeSet<String>> groups = new HashMap<>();
        for (String email : id.keySet()) groups.computeIfAbsent(uf.find(id.get(email)), k -> new TreeSet<>()).add(email);
        List<List<String>> out = new ArrayList<>();
        for (TreeSet<String> g : groups.values()) {
            List<String> row = new ArrayList<>();
            row.add(owner.get(g.first()));
            row.addAll(g);
            out.add(row);
        }
        return out;
    }
    // endregion accounts

    // region islands
    /** LeetCode 305: number of islands after each land cell is added, in O(k α(mn)). */
    public static List<Integer> numIslands2(int m, int n, int[][] positions) {
        UnionFind uf = new UnionFind(m * n);
        boolean[] land = new boolean[m * n];
        int islands = 0;
        List<Integer> out = new ArrayList<>();
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] p : positions) {
            int cell = p[0] * n + p[1];
            if (!land[cell]) {
                land[cell] = true;
                islands++;
                for (int[] d : dirs) {
                    int r = p[0] + d[0], c = p[1] + d[1];
                    if (r >= 0 && c >= 0 && r < m && c < n && land[r * n + c] && uf.union(cell, r * n + c)) islands--;
                }
            }
            out.add(islands);
        }
        return out;
    }
    // endregion islands
}
