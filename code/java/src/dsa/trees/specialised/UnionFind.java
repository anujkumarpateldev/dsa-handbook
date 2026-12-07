package dsa.trees.specialised;

/**
 * Disjoint-set union over 0..n-1. Each set is a tree whose root is its representative.
 * Both heuristics can be switched off to measure what each one buys.
 */
public final class UnionFind {
    // region uf
    private final int[] parent, rank, size;
    private final boolean byRank, compress;
    private int sets;
    /** Parent links followed by all find calls so far. */
    public long steps;

    public UnionFind(int n) { this(n, true, true); }

    public UnionFind(int n, boolean byRank, boolean compress) {
        parent = new int[n];
        rank = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        sets = n;
        this.byRank = byRank;
        this.compress = compress;
    }

    /** The root of x's tree. With path halving, every other node on the path skips to its grandparent. */
    public int find(int x) {
        while (parent[x] != x) {
            steps++;
            if (compress) parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    /** Merges the sets of a and b; returns false if they were already together. */
    public boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;
        if (byRank) {
            if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }   // attach the shorter tree
            if (rank[ra] == rank[rb]) rank[ra]++;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
        sets--;
        return true;
    }
    // endregion uf

    public boolean connected(int a, int b) { return find(a) == find(b); }

    public int setSize(int x) { return size[find(x)]; }

    public int sets() { return sets; }

    /** Height of the tallest tree right now, in O(n), without compressing anything. */
    public int maxDepth() {
        int n = parent.length;
        int[] depth = new int[n];
        java.util.Arrays.fill(depth, -1);
        int[] stack = new int[n];
        int best = 0;
        for (int i = 0; i < n; i++) {
            int top = 0, x = i;
            while (depth[x] < 0 && parent[x] != x) { stack[top++] = x; x = parent[x]; }
            if (depth[x] < 0) depth[x] = 0;                        // a root
            while (top > 0) { int y = stack[--top]; depth[y] = depth[parent[y]] + 1; }
            best = Math.max(best, depth[i]);
        }
        return best;
    }
}
