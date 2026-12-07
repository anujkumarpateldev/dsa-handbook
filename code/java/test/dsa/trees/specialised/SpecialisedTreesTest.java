package dsa.trees.specialised;

import static dsa.testing.Check.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

public class SpecialisedTreesTest {
    public static void main(String[] args) {
        trie();
        radixTrie();
        xorTrie();
        wordSearch();
        segmentTrees();
        fenwick();
        countSmaller();
        intervalTree();
        calendar();
        kdTree();
        quadTree();
        merkle();
        unionFind();
        unionFindPatterns();
        suffixArray();
        System.out.println("SpecialisedTreesTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static String randomWord(Random rnd, int alphabet, int maxLen) {
        int len = 1 + rnd.nextInt(maxLen);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append((char) ('a' + rnd.nextInt(alphabet)));
        return sb.toString();
    }

    static void trie() {
        Trie t = new Trie();
        for (String w : List.of("car", "card", "care", "cat", "dog")) isTrue(t.insert(w), "insert " + w);
        isTrue(!t.insert("car"), "duplicate");
        isTrue(t.contains("car") && !t.contains("ca") && t.startsWith("ca") && !t.startsWith("cb"), "search");
        eq(4, t.countPrefix("ca"), "countPrefix");
        eq(List.of("car", "card", "care"), t.complete("car", 10), "complete");
        eq(List.of("car", "card"), t.complete("c", 2), "complete limit");
        eq(List.of(), t.complete("x", 5), "complete miss");
        throwsAny(() -> t.insert("Car"), "only a-z");

        Random rnd = new Random(1);
        for (int trial = 0; trial < 20; trial++) {
            Trie tr = new Trie();
            TreeSet<String> ref = new TreeSet<>();
            for (int op = 0; op < 600; op++) {
                String w = randomWord(rnd, 3, 6);
                if (rnd.nextInt(3) > 0) eq(ref.add(w), tr.insert(w), "insert result");
                else eq(ref.remove(w), tr.delete(w), "delete result");
                String q = randomWord(rnd, 3, 4);
                eq(ref.contains(q), tr.contains(q), "contains");
                long expect = ref.stream().filter(s -> s.startsWith(q)).count();
                eq((int) expect, tr.countPrefix(q), "countPrefix");
                eq(expect > 0, tr.startsWith(q), "startsWith");
            }
            eq(ref.size(), tr.size(), "size");
            eq(new ArrayList<>(ref), tr.complete("", Integer.MAX_VALUE), "all words sorted");
            // Node count equals the number of distinct prefixes (including the empty one).
            Set<String> prefixes = new HashSet<>();
            for (String w : ref) for (int i = 0; i <= w.length(); i++) prefixes.add(w.substring(0, i));
            prefixes.add("");
            eq(prefixes.size(), tr.nodeCount(), "nodes = distinct prefixes after deletes");
        }
    }

    static void radixTrie() {
        RadixTrie r = new RadixTrie();
        for (String w : List.of("romane", "romanus", "romulus", "rubens", "ruber", "rubicon", "rubicundus")) r.insert(w);
        isTrue(r.contains("romulus") && !r.contains("rom") && !r.contains("rubic"), "radix contains");
        isTrue(r.nodeCount() <= 2 * r.size(), "radix nodes <= 2n");
        r.insert("rom");
        isTrue(r.contains("rom"), "insert at split point");
        Random rnd = new Random(2);
        for (int trial = 0; trial < 30; trial++) {
            RadixTrie t = new RadixTrie();
            TreeSet<String> ref = new TreeSet<>();
            Trie plain = new Trie();
            for (int i = 0; i < 300; i++) {
                String w = randomWord(rnd, 4, 10);
                eq(ref.add(w), t.insert(w), "radix insert");
                plain.insert(w);
                String q = randomWord(rnd, 4, 6);
                eq(ref.contains(q), t.contains(q), "radix contains random");
            }
            eq(new ArrayList<>(ref), t.words(), "radix words");
            isTrue(t.nodeCount() <= 2 * t.size() + 1, "radix node bound");
            isTrue(t.nodeCount() < plain.nodeCount(), "radix smaller than plain trie");
        }
    }

    static void xorTrie() {
        eq(28, XorTrie.findMaximumXor(new int[] {3, 10, 5, 25, 2, 8}), "421 example");
        eq(127, XorTrie.findMaximumXor(new int[] {14, 70, 53, 83, 49, 91, 36, 80, 92, 51, 66, 70}), "421 example 2");
        Random rnd = new Random(3);
        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + rnd.nextInt(40);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(Integer.MAX_VALUE);
            int best = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) best = Math.max(best, a[i] ^ a[j]);
            eq(best, XorTrie.findMaximumXor(a), "max xor brute");
        }
    }

    static void wordSearch() {
        char[][] board = {
            {'o', 'a', 'a', 'n'}, {'e', 't', 'a', 'e'}, {'i', 'h', 'k', 'r'}, {'i', 'f', 'l', 'v'},
        };
        List<String> got = WordSearch.findWords(board, new String[] {"oath", "pea", "eat", "rain"});
        eq(Set.of("oath", "eat"), new HashSet<>(got), "212 example");
        eq(2, got.size(), "no duplicates");
        eq(List.of(), WordSearch.findWords(new char[][] {{'a', 'b'}, {'c', 'd'}}, new String[] {"abcb"}), "no reuse of a cell");
    }

    static void segmentTrees() {
        Random rnd = new Random(4);
        for (int trial = 0; trial < 40; trial++) {
            int n = 1 + rnd.nextInt(60);
            long[] a = new long[n];
            int[] ai = new int[n];
            for (int i = 0; i < n; i++) { a[i] = rnd.nextInt(201) - 100; ai[i] = (int) a[i]; }
            SegmentTree st = new SegmentTree(a);
            IterativeSegmentTree mn = new IterativeSegmentTree(ai, Math::min, Integer.MAX_VALUE);
            IterativeSegmentTree sum = new IterativeSegmentTree(ai, Integer::sum, 0);
            LazySegmentTree lz = new LazySegmentTree(n);
            long[] b = new long[n];                       // reference for the lazy tree
            for (int op = 0; op < 200; op++) {
                int l = rnd.nextInt(n), r = l + rnd.nextInt(n - l);
                switch (rnd.nextInt(3)) {
                    case 0 -> {
                        int i = rnd.nextInt(n), v = rnd.nextInt(201) - 100;
                        a[i] = v; ai[i] = v;
                        st.set(i, v); mn.set(i, v); sum.set(i, v);
                    }
                    case 1 -> {
                        long v = rnd.nextInt(21) - 10;
                        lz.add(l, r, v);
                        for (int i = l; i <= r; i++) b[i] += v;
                    }
                    default -> {}
                }
                long s = 0, s2 = 0;
                int m = Integer.MAX_VALUE;
                for (int i = l; i <= r; i++) { s += a[i]; m = Math.min(m, ai[i]); s2 += b[i]; }
                eq(s, st.query(l, r), "segment sum");
                eq((int) s, sum.query(l, r + 1), "iterative sum");
                eq(m, mn.query(l, r + 1), "iterative min");
                eq(s2, lz.query(l, r), "lazy sum");
            }
        }
        throwsAny(() -> new SegmentTree(new long[] {1, 2}).query(1, 0), "bad range");
        // Non-commutative operation: string-like concatenation encoded as base-10 digits keeps order.
        int[] digits = {1, 2, 3, 4, 5};
        IterativeSegmentTree cat = new IterativeSegmentTree(digits, (x, y) -> y == 0 ? x : x * (int) Math.pow(10, (int) Math.log10(y) + 1) + y, 0);
        eq(2345, cat.query(1, 5), "order preserved");
    }

    static void fenwick() {
        Random rnd = new Random(5);
        for (int trial = 0; trial < 40; trial++) {
            int n = 1 + rnd.nextInt(80);
            long[] a = new long[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(10);
            FenwickTree f = new FenwickTree(a);
            FenwickTree g = new FenwickTree(n);
            for (int i = 0; i < n; i++) g.add(i, a[i]);
            RangeFenwick rf = new RangeFenwick(n);
            long[] b = new long[n];
            for (int op = 0; op < 150; op++) {
                int i = rnd.nextInt(n);
                long d = rnd.nextInt(10);
                a[i] += d; f.add(i, d); g.add(i, d);
                int l = rnd.nextInt(n), r = l + rnd.nextInt(n - l);
                long v = rnd.nextInt(21) - 10;
                rf.add(l, r, v);
                for (int k = l; k <= r; k++) b[k] += v;
                int ql = rnd.nextInt(n), qr = ql + rnd.nextInt(n - ql);
                long s = 0, s2 = 0;
                for (int k = ql; k <= qr; k++) { s += a[k]; s2 += b[k]; }
                eq(s, f.rangeSum(ql, qr), "fenwick range");
                eq(s, g.rangeSum(ql, qr), "fenwick built by adds");
                eq(s2, rf.rangeSum(ql, qr), "range fenwick");
                long target = rnd.nextInt(1 + (int) f.prefixSum(n)) + 1;
                int expect = 0;
                long run = 0;
                while (expect < n && run + a[expect] < target) run += a[expect++];
                eq(expect, f.lowerBound(target), "lowerBound");
            }
        }
    }

    static void countSmaller() {
        eq(List.of(2, 1, 1, 0), box(CountSmaller.countSmaller(new int[] {5, 2, 6, 1})), "315 example");
        Random rnd = new Random(6);
        for (int trial = 0; trial < 100; trial++) {
            int n = rnd.nextInt(50);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(21) - 10;
            int[] want = new int[n];
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (a[j] < a[i]) want[i]++;
            eq(box(want), box(CountSmaller.countSmaller(a)), "315 brute");
        }
    }

    static List<Integer> box(int[] a) { return Arrays.stream(a).boxed().toList(); }

    static void intervalTree() {
        Random rnd = new Random(7);
        for (int trial = 0; trial < 30; trial++) {
            IntervalTree t = new IntervalTree(new Random(trial));
            List<IntervalTree.Interval> ref = new ArrayList<>();
            for (int op = 0; op < 300; op++) {
                int lo = rnd.nextInt(1000), hi = lo + rnd.nextInt(50);
                if (rnd.nextInt(4) > 0 || ref.isEmpty()) { t.insert(lo, hi); ref.add(new IntervalTree.Interval(lo, hi)); }
                else {
                    IntervalTree.Interval victim = ref.remove(rnd.nextInt(ref.size()));
                    isTrue(t.remove(victim.lo(), victim.hi()), "remove present");
                }
                int qlo = rnd.nextInt(1000), qhi = qlo + rnd.nextInt(30);
                List<IntervalTree.Interval> want = ref.stream().filter(iv -> iv.overlaps(qlo, qhi))
                    .sorted((x, y) -> x.lo() != y.lo() ? Integer.compare(x.lo(), y.lo()) : Integer.compare(x.hi(), y.hi())).toList();
                eq(want, t.allOverlapping(qlo, qhi), "all overlapping");
                IntervalTree.Interval any = t.anyOverlap(qlo, qhi);
                if (want.isEmpty()) eq(null, any, "no overlap");
                else isTrue(any != null && any.overlaps(qlo, qhi), "some overlap");
            }
            isTrue(t.isValid(), "interval invariants");
            eq(ref.size(), t.size(), "interval size");
            isTrue(!t.remove(5000, 5001), "remove absent");
        }
        // Pruning: 100k disjoint short intervals, a small query visits few nodes.
        IntervalTree big = new IntervalTree();
        for (int i = 0; i < 100_000; i++) big.insert(10 * i, 10 * i + 5);
        eq(2, big.allOverlapping(500_003, 500_012).size(), "two hits");
        isTrue(big.lastVisited < 200, "query visits few nodes: " + big.lastVisited);
        big.anyOverlap(500_003, 500_004);
        isTrue(big.lastVisited < 100, "any overlap is logarithmic: " + big.lastVisited);
        throwsAny(() -> new IntervalTree.Interval(5, 1), "lo > hi");
    }

    static void calendar() {
        MyCalendar c = new MyCalendar();
        isTrue(c.book(10, 20), "book 10-20");
        isTrue(!c.book(15, 25), "clash");
        isTrue(c.book(20, 30), "touching is fine");
        isTrue(!c.book(5, 11), "clash on the left");
        isTrue(c.book(5, 10), "fits before");
        Random rnd = new Random(8);
        for (int trial = 0; trial < 50; trial++) {
            MyCalendar cal = new MyCalendar();
            List<int[]> ref = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                int s = rnd.nextInt(500), e = s + 1 + rnd.nextInt(30);
                boolean ok = ref.stream().noneMatch(b -> b[0] < e && s < b[1]);
                if (ok) ref.add(new int[] {s, e});
                eq(ok, cal.book(s, e), "calendar brute");
            }
        }
    }

    static List<Point> randomPoints(Random rnd, int n, boolean grid) {
        List<Point> pts = new ArrayList<>();
        for (int i = 0; i < n; i++)
            pts.add(grid ? new Point(rnd.nextInt(20), rnd.nextInt(20)) : new Point(rnd.nextDouble() * 100, rnd.nextDouble() * 100));
        return pts;
    }

    static Set<Point> brute(List<Point> pts, Rect r) {
        Set<Point> s = new HashSet<>();
        for (Point p : pts) if (r.contains(p)) s.add(p);
        return s;
    }

    static void kdTree() {
        Random rnd = new Random(9);
        for (int trial = 0; trial < 40; trial++) {
            boolean grid = trial % 2 == 0;                // grids create many equal coordinates
            List<Point> pts = randomPoints(rnd, 1 + rnd.nextInt(300), grid);
            KdTree t = new KdTree(pts);
            eq(pts.size(), t.size(), "kd size");
            for (int q = 0; q < 50; q++) {
                Point p = new Point(rnd.nextDouble() * 100 - 5, rnd.nextDouble() * 100 - 5);
                double best = pts.stream().mapToDouble(x -> x.dist2(p)).min().orElseThrow();
                eq(best, t.nearest(p).dist2(p), "kd nearest");
                double x0 = rnd.nextDouble() * 100, y0 = rnd.nextDouble() * 100;
                Rect r = grid ? new Rect(rnd.nextInt(20), rnd.nextInt(20), rnd.nextInt(20) + 3, rnd.nextInt(20) + 3)
                              : new Rect(x0, y0, x0 + 20, y0 + 20);
                eq(pts.stream().filter(r::contains).count(), (long) t.range(r).size(), "kd range count with duplicates");
                eq(brute(pts, r), new HashSet<>(t.range(r)), "kd range set");
            }
        }
        List<Point> many = randomPoints(new Random(10), 100_000, false);
        KdTree big = new KdTree(many);
        isTrue(big.height() <= 17, "balanced height " + big.height());
        big.nearest(new Point(50, 50));
        isTrue(big.lastVisited < 200, "nearest visits few nodes: " + big.lastVisited);
    }

    static void quadTree() {
        Random rnd = new Random(11);
        for (int trial = 0; trial < 30; trial++) {
            QuadTree q = new QuadTree(new Rect(0, 0, 100, 100));
            List<Point> pts = randomPoints(rnd, 1 + rnd.nextInt(400), trial % 3 == 0);
            for (Point p : pts) q.insert(p);
            eq(pts.size(), q.size(), "quad size");
            for (int k = 0; k < 40; k++) {
                double x0 = rnd.nextDouble() * 100, y0 = rnd.nextDouble() * 100;
                Rect r = new Rect(x0, y0, x0 + rnd.nextDouble() * 30, y0 + rnd.nextDouble() * 30);
                List<Point> got = q.query(r);
                eq(brute(pts, r).size(), (int) got.stream().distinct().count(), "quad distinct");
                eq(pts.stream().filter(r::contains).count(), (long) got.size(), "quad count with duplicates");
            }
        }
        QuadTree q = new QuadTree(new Rect(0, 0, 1, 1));
        for (int i = 0; i < 50; i++) q.insert(new Point(0.5, 0.5));   // duplicates must not split forever
        eq(50, q.query(new Rect(0.4, 0.4, 0.6, 0.6)).size(), "duplicates kept");
        throwsAny(() -> q.insert(new Point(2, 2)), "outside bounds");
        QuadTree big = new QuadTree(new Rect(0, 0, 100, 100));
        for (Point p : randomPoints(new Random(12), 100_000, false)) big.insert(p);
        big.query(new Rect(10, 10, 11, 11));
        isTrue(big.visited < 100, "small query visits few nodes: " + big.visited);
    }

    static List<byte[]> blocks(int n, String tag) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add((tag + i).getBytes(StandardCharsets.UTF_8));
        return out;
    }

    static void merkle() {
        // Hand-computed shape for 3 leaves: root = H(1 || H(1 || h0 || h1) || h2).
        List<byte[]> three = blocks(3, "b");
        byte[] h0 = MerkleTree.leafHash(three.get(0)), h1 = MerkleTree.leafHash(three.get(1)), h2 = MerkleTree.leafHash(three.get(2));
        isTrue(Arrays.equals(MerkleTree.nodeHash(MerkleTree.nodeHash(h0, h1), h2), new MerkleTree(three).root()), "3-leaf shape");
        for (int n = 1; n <= 70; n++) {
            List<byte[]> bl = blocks(n, "x");
            MerkleTree t = new MerkleTree(bl);
            byte[] root = t.root();
            for (int i = 0; i < n; i++) {
                List<MerkleTree.Step> p = t.proof(i);
                isTrue(p.size() <= 32 - Integer.numberOfLeadingZeros(Math.max(1, n - 1)) , "proof length ~ log n");
                isTrue(MerkleTree.verify(root, bl.get(i), p), "proof verifies");
                isTrue(!MerkleTree.verify(root, "forged".getBytes(StandardCharsets.UTF_8), p), "forged data fails");
            }
            // Changing any block changes the root, and diff finds exactly the changed blocks.
            Random rnd = new Random(n);
            List<byte[]> other = new ArrayList<>(bl);
            Set<Integer> changed = new TreeSet<>();
            int k = rnd.nextInt(Math.min(n, 4) + 1);
            while (changed.size() < k) changed.add(rnd.nextInt(n));
            for (int i : changed) other.set(i, ("changed" + i).getBytes(StandardCharsets.UTF_8));
            MerkleTree u = new MerkleTree(other);
            eq(changed.isEmpty(), Arrays.equals(root, u.root()), "root changes iff data changes");
            int[] cmp = {0};
            eq(new ArrayList<>(changed), MerkleTree.diff(t, u, cmp), "diff finds changed blocks");
        }
        // A leaf hash cannot pose as an inner node: domain separation.
        List<byte[]> two = blocks(2, "y");
        MerkleTree t2 = new MerkleTree(two);
        byte[] concat = new byte[64];
        System.arraycopy(MerkleTree.leafHash(two.get(0)), 0, concat, 0, 32);
        System.arraycopy(MerkleTree.leafHash(two.get(1)), 0, concat, 32, 32);
        isTrue(!Arrays.equals(t2.root(), new MerkleTree(List.of(concat)).root()), "second-preimage guard");
        // Diff cost is logarithmic per changed block.
        List<byte[]> a = blocks(1 << 14, "z"), b = new ArrayList<>(a);
        b.set(9999, new byte[] {1});
        int[] cmp = {0};
        eq(List.of(9999), MerkleTree.diff(new MerkleTree(a), new MerkleTree(b), cmp), "single diff");
        isTrue(cmp[0] <= 2 * 14 + 1, "diff compares about 2 log n hashes: " + cmp[0]);
        eq(64, new MerkleTree(a).rootHex().length(), "hex root");
    }

    static void unionFind() {
        Random rnd = new Random(13);
        boolean[][] variants = {{true, true}, {true, false}, {false, true}, {false, false}};
        for (boolean[] v : variants) {
            int n = 200;
            UnionFind uf = new UnionFind(n, v[0], v[1]);
            int[] label = new int[n];                     // brute force: relabel on every union
            for (int i = 0; i < n; i++) label[i] = i;
            int sets = n;
            for (int op = 0; op < 2000; op++) {
                int a = rnd.nextInt(n), b = rnd.nextInt(n);
                if (rnd.nextBoolean()) {
                    boolean merged = label[a] != label[b];
                    if (merged) { int old = label[b]; for (int i = 0; i < n; i++) if (label[i] == old) label[i] = label[a]; sets--; }
                    eq(merged, uf.union(a, b), "union result");
                } else eq(label[a] == label[b], uf.connected(a, b), "connected");
                eq(sets, uf.sets(), "set count");
                int x = rnd.nextInt(n);
                int sz = 0;
                for (int i = 0; i < n; i++) if (label[i] == label[x]) sz++;
                eq(sz, uf.setSize(x), "set size");
            }
        }
        // Union by rank keeps depth <= log2 n even without compression.
        UnionFind r = new UnionFind(1 << 12, true, false);
        for (int i = 1; i < 1 << 12; i++) r.union(i, i - 1);
        isTrue(r.maxDepth() <= 12, "rank depth bound " + r.maxDepth());
        UnionFind naive = new UnionFind(1 << 12, false, false);
        for (int i = 1; i < 1 << 12; i++) naive.union(i, i - 1);
        eq((1 << 12) - 1, naive.maxDepth(), "naive builds a path");
    }

    static void unionFindPatterns() {
        eq(List.of(2, 3), box(UnionFindPatterns.redundantConnection(new int[][] {{1, 2}, {1, 3}, {2, 3}})), "684 example");
        eq(List.of(1, 4), box(UnionFindPatterns.redundantConnection(new int[][] {{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}})), "684 example 2");
        List<List<String>> merged = UnionFindPatterns.accountsMerge(List.of(
            List.of("John", "johnsmith@mail.com", "john_newyork@mail.com"),
            List.of("John", "johnsmith@mail.com", "john00@mail.com"),
            List.of("Mary", "mary@mail.com"),
            List.of("John", "johnnybravo@mail.com")));
        Set<List<String>> got = new HashSet<>(merged);
        eq(Set.of(
            List.of("John", "john00@mail.com", "john_newyork@mail.com", "johnsmith@mail.com"),
            List.of("Mary", "mary@mail.com"),
            List.of("John", "johnnybravo@mail.com")), got, "721 example");
        eq(List.of(1, 1, 2, 3), UnionFindPatterns.numIslands2(3, 3, new int[][] {{0, 0}, {0, 1}, {1, 2}, {2, 1}}), "305 example");
        eq(List.of(1, 1, 2, 1), UnionFindPatterns.numIslands2(3, 3, new int[][] {{0, 0}, {0, 0}, {0, 2}, {0, 1}}), "305 repeat and join");
    }

    static void suffixArray() {
        SuffixArray b = new SuffixArray("banana");
        eq(List.of(5, 3, 1, 0, 4, 2), box(b.sa()), "banana SA");
        eq(List.of(0, 1, 3, 0, 0, 2), box(b.lcp()), "banana LCP");
        eq("ana", b.longestRepeated(), "1044 banana");
        eq("", new SuffixArray("abcd").longestRepeated(), "1044 none");
        eq(2, b.count("ana"), "overlapping occurrences");
        eq(0, b.count("nab"), "absent");
        eq(15L, b.distinctSubstrings(), "banana distinct substrings");
        eq(0, new SuffixArray("").sa().length, "empty");
        Random rnd = new Random(14);
        for (int trial = 0; trial < 150; trial++) {
            String s = randomWord(rnd, 1 + rnd.nextInt(3), 60);
            SuffixArray sa = new SuffixArray(s);
            List<String> suffixes = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) suffixes.add(s.substring(i));
            List<String> sorted = new ArrayList<>(suffixes);
            sorted.sort(null);
            int[] arr = sa.sa();
            List<String> fromSa = new ArrayList<>();
            for (int i : arr) fromSa.add(s.substring(i));
            eq(sorted, fromSa, "SA sorted");
            Set<String> subs = new HashSet<>();
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) subs.add(s.substring(i, j));
            eq((long) subs.size(), sa.distinctSubstrings(), "distinct substrings");
            String best = "";
            for (String x : subs) if (x.length() > best.length() && s.indexOf(x) != s.lastIndexOf(x)) best = x;
            eq(best.length(), sa.longestRepeated().length(), "longest repeated length");
            isTrue(best.isEmpty() || s.indexOf(sa.longestRepeated()) != s.lastIndexOf(sa.longestRepeated()), "repeated really repeats");
            SuffixTrie st = new SuffixTrie(s);
            eq(subs.size() + 1, st.nodeCount(), "suffix trie nodes = distinct substrings + root");
            for (int q = 0; q < 10; q++) {
                String p = randomWord(rnd, 3, 4);
                int occ = 0;
                for (int i = 0; i + p.length() <= s.length(); i++) if (s.startsWith(p, i)) occ++;
                eq(occ, sa.count(p), "count occurrences");
                eq(occ > 0, st.containsSubstring(p), "suffix trie substring");
            }
        }
    }
}
