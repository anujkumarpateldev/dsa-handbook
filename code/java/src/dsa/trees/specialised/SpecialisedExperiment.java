package dsa.trees.specialised;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Numbers quoted in the Module 7 lessons. Run: java dsa.trees.specialised.SpecialisedExperiment */
public final class SpecialisedExperiment {
    public static void main(String[] args) {
        unionFind();
        kdTree();
        merkle();
        suffix();
    }

    static void unionFind() {
        int n = 1 << 20;
        boolean[][] variants = {{false, false}, {true, false}, {false, true}, {true, true}};
        String[] names = {"neither", "union by rank", "path halving", "both"};
        for (String workload : new String[] {"chain", "rounds"}) {
            System.out.println("Union-find, n = " + n + ", " + workload + " unions, then random finds: parent links per find");
            for (int v = 0; v < 4; v++) {
                UnionFind uf = new UnionFind(n, variants[v][0], variants[v][1]);
                if (workload.equals("chain")) {
                    for (int i = 1; i < n; i++) uf.union(i, i - 1);          // a new node on top each time
                } else {
                    for (int step = 1; step < n; step *= 2)                  // merge equal-sized sets pairwise
                        for (int i = 0; i + step < n; i += 2 * step) uf.union(i + step, i);
                }
                int depth = uf.maxDepth();
                uf.steps = 0;
                Random rnd = new Random(1);
                int finds = v == 0 && workload.equals("chain") ? 2_000 : n;   // the naive chain is too slow for n finds
                for (int i = 0; i < finds; i++) uf.find(rnd.nextInt(n));
                System.out.printf("  %-14s max depth after unions %8d, links per find %10.2f%n", names[v], depth, uf.steps / (double) finds);
            }
        }
    }

    static void kdTree() {
        System.out.println("k-d tree nearest neighbour, uniform random points: nodes visited per query");
        for (int n : new int[] {1_000, 10_000, 100_000, 1_000_000}) {
            Random rnd = new Random(2);
            List<Point> pts = new ArrayList<>();
            for (int i = 0; i < n; i++) pts.add(new Point(rnd.nextDouble(), rnd.nextDouble()));
            KdTree t = new KdTree(pts);
            long visited = 0;
            int q = 1000;
            for (int i = 0; i < q; i++) { t.nearest(new Point(rnd.nextDouble(), rnd.nextDouble())); visited += t.lastVisited; }
            System.out.printf("  n = %,9d  height %2d  visited %.1f%n", n, t.height(), visited / (double) q);
        }
    }

    static void merkle() {
        int n = 1 << 20;
        List<byte[]> a = new ArrayList<>(), b = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            a.add(("block-" + i).getBytes(StandardCharsets.UTF_8));
            b.add(("block-" + i).getBytes(StandardCharsets.UTF_8));
        }
        b.set(123_456, "changed".getBytes(StandardCharsets.UTF_8));
        b.set(987_654, "changed too".getBytes(StandardCharsets.UTF_8));
        MerkleTree ta = new MerkleTree(a), tb = new MerkleTree(b);
        int[] cmp = {0};
        List<Integer> d = MerkleTree.diff(ta, tb, cmp);
        System.out.println("Merkle diff of " + n + " blocks with 2 changed: found " + d + " with " + cmp[0] + " hash comparisons");
        System.out.println("Inclusion proof length for n = " + n + ": " + ta.proof(5).size() + " hashes");
    }

    static void suffix() {
        Random rnd = new Random(3);
        System.out.println("Suffix trie nodes vs suffix array entries, random text over {a,b,c,d}");
        for (int n : new int[] {100, 1000, 4000}) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('a' + rnd.nextInt(4)));
            System.out.printf("  n = %5d  trie nodes %,10d  array entries %,6d%n", n, new SuffixTrie(sb.toString()).nodeCount(), n);
        }
    }
}
