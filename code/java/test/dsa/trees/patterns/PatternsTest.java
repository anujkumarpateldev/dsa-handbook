package dsa.trees.patterns;

import static dsa.testing.Check.*;

import dsa.trees.foundations.TreeBuilder;
import dsa.trees.foundations.TreeNode;
import dsa.trees.traversals.BreadthFirst;
import dsa.trees.traversals.DepthFirst;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class PatternsTest {
    static final Random RND = new Random(2026);

    public static void main(String[] args) {
        topDown();
        bottomUp();
        treeDp();
        levelOrder();
        bstPatterns();
        twoTrees();
        lca();
        treeAsGraph();
        System.out.println("PatternsTest: " + dsa.testing.Check.passed + " checks passed");
    }

    // ---------- helpers ----------

    /** A random binary tree with n nodes and values in [lo, hi]. */
    static TreeNode random(int n, int lo, int hi) {
        if (n == 0) return null;
        int left = RND.nextInt(n);
        TreeNode x = new TreeNode(lo + RND.nextInt(hi - lo + 1));
        x.left = random(left, lo, hi);
        x.right = random(n - 1 - left, lo, hi);
        return x;
    }

    /** A random tree whose values are 0..n-1, each used once. */
    static TreeNode randomDistinct(int n) {
        TreeNode t = random(n, 0, 0);
        List<Integer> vals = new ArrayList<>();
        for (int i = 0; i < n; i++) vals.add(i);
        Collections.shuffle(vals, RND);
        int[] i = {0};
        relabel(t, vals, i);
        return t;
    }

    static void relabel(TreeNode x, List<Integer> vals, int[] i) {
        if (x == null) return;
        x.val = vals.get(i[0]++);
        relabel(x.left, vals, i);
        relabel(x.right, vals, i);
    }

    static List<TreeNode> nodes(TreeNode root) {
        List<TreeNode> out = new ArrayList<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            TreeNode x = q.poll();
            out.add(x);
            if (x.left != null) q.add(x.left);
            if (x.right != null) q.add(x.right);
        }
        return out;
    }

    static Map<TreeNode, TreeNode> parents(TreeNode root) {
        Map<TreeNode, TreeNode> p = new IdentityHashMap<>();
        for (TreeNode x : nodes(root)) {
            if (x.left != null) p.put(x.left, x);
            if (x.right != null) p.put(x.right, x);
        }
        return p;
    }

    /** Root-to-leaf paths as node lists. */
    static List<List<TreeNode>> rootLeafPaths(TreeNode root) {
        List<List<TreeNode>> out = new ArrayList<>();
        if (root == null) return out;
        Map<TreeNode, TreeNode> p = parents(root);
        for (TreeNode x : nodes(root))
            if (x.left == null && x.right == null) {
                List<TreeNode> path = new ArrayList<>();
                for (TreeNode y = x; y != null; y = p.get(y)) path.add(y);
                Collections.reverse(path);
                out.add(path);
            }
        return out;
    }

    /** Nodes on the path between a and b (inclusive), via ancestor lists. */
    static List<TreeNode> pathBetween(TreeNode a, TreeNode b, Map<TreeNode, TreeNode> p) {
        List<TreeNode> up = new ArrayList<>();
        for (TreeNode y = a; y != null; y = p.get(y)) up.add(y);
        List<TreeNode> fromB = new ArrayList<>();
        TreeNode y = b;
        while (!up.contains(y)) { fromB.add(y); y = p.get(y); }
        List<TreeNode> path = new ArrayList<>(up.subList(0, up.indexOf(y) + 1));
        Collections.reverse(fromB);
        path.addAll(fromB);
        return path;
    }

    static int dist(TreeNode a, TreeNode b, Map<TreeNode, TreeNode> p) { return pathBetween(a, b, p).size() - 1; }

    // ---------- top-down ----------

    static void topDown() {
        TreeNode ex = TreeBuilder.fromLevelOrder(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1);
        isTrue(TopDown.hasPathSum(ex, 22), "112 example");
        eq(List.of(List.of(5, 4, 11, 2), List.of(5, 8, 4, 5)), TopDown.pathSum(ex, 22), "113 example");
        eq(25, TopDown.sumNumbers(TreeBuilder.fromLevelOrder(1, 2, 3)), "129 example");
        eq(4, TopDown.goodNodes(TreeBuilder.fromLevelOrder(3, 1, 4, 3, null, 1, 5)), "1448 example");
        eq(7, TopDown.maxAncestorDiff(TreeBuilder.fromLevelOrder(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13)), "1026 example");
        eq("dba", TopDown.smallestFromLeaf(TreeBuilder.fromLevelOrder(0, 1, 2, 3, 4, 3, 4)), "988 example");
        eq(3, TopDown.pathSumIII(TreeBuilder.fromLevelOrder(10, 5, -3, 3, 2, null, 11, 3, -2, null, 1), 8), "437 example");
        isTrue(!TopDown.hasPathSum(null, 0), "112 empty tree");

        for (int trial = 0; trial < 400; trial++) {
            TreeNode t = random(1 + RND.nextInt(25), -5, 9);
            List<List<TreeNode>> paths = rootLeafPaths(t);
            int target = RND.nextInt(30) - 5;
            List<List<Integer>> want = new ArrayList<>();
            for (List<TreeNode> path : paths) {
                int s = path.stream().mapToInt(x -> x.val).sum();
                if (s == target) want.add(path.stream().map(x -> x.val).toList());
            }
            eq(!want.isEmpty(), TopDown.hasPathSum(t, target), "112 brute");
            List<List<Integer>> got113 = new ArrayList<>(TopDown.pathSum(t, target));
            want.sort(java.util.Comparator.comparing(Object::toString));
            got113.sort(java.util.Comparator.comparing(Object::toString));
            eq(want, got113, "113 brute (any order)");
            // 437: every downward path = every (ancestor, descendant) pair.
            Map<TreeNode, TreeNode> p = parents(t);
            int count = 0, good = 0, maxDiff = 0;
            for (TreeNode x : nodes(t)) {
                int s = 0, maxAbove = Integer.MIN_VALUE;
                for (TreeNode y = x; y != null; y = p.get(y)) {
                    s += y.val;
                    if (s == target) count++;
                    if (y != x) { maxAbove = Math.max(maxAbove, y.val); maxDiff = Math.max(maxDiff, Math.abs(y.val - x.val)); }
                }
                if (x.val >= maxAbove) good++;
            }
            eq(count, TopDown.pathSumIII(t, target), "437 brute");
            eq(good, TopDown.goodNodes(t), "1448 brute");
            eq(maxDiff, TopDown.maxAncestorDiff(t), "1026 brute");
            TreeNode digits = random(1 + RND.nextInt(12), 0, 9);
            int sum = 0;
            for (List<TreeNode> path : rootLeafPaths(digits)) { int v = 0; for (TreeNode y : path) v = v * 10 + y.val; sum += v; }
            eq(sum, TopDown.sumNumbers(digits), "129 brute");
            TreeNode letters = random(1 + RND.nextInt(15), 0, 3);
            String best = null;
            for (List<TreeNode> path : rootLeafPaths(letters)) {
                StringBuilder sb = new StringBuilder();
                for (int i = path.size() - 1; i >= 0; i--) sb.append((char) ('a' + path.get(i).val));
                if (best == null || sb.toString().compareTo(best) < 0) best = sb.toString();
            }
            eq(best, TopDown.smallestFromLeaf(letters), "988 brute");
        }
    }

    // ---------- bottom-up ----------

    static void bottomUp() {
        eq(3, BottomUp.diameter(TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5)), "543 example");
        eq(2, BottomUp.longestUnivaluePath(TreeBuilder.fromLevelOrder(5, 4, 5, 1, 1, null, 5)), "687 example");
        eq(3, BottomUp.longestZigZag(TreeBuilder.fromLevelOrder(1, null, 1, 1, 1, null, null, 1, 1, null, 1, null, null, null, 1)), "1372 example");
        eq(2, BottomUp.distributeCoins(TreeBuilder.fromLevelOrder(3, 0, 0)), "979 example");
        eq(3, BottomUp.distributeCoins(TreeBuilder.fromLevelOrder(0, 3, 0)), "979 example 2");
        eq(15, BottomUp.findTilt(TreeBuilder.fromLevelOrder(4, 2, 9, 3, 5, null, 7)), "563 example");
        eq(0, BottomUp.diameter(null), "543 empty");

        for (int trial = 0; trial < 300; trial++) {
            TreeNode t = random(1 + RND.nextInt(20), 0, 2);
            List<TreeNode> all = nodes(t);
            Map<TreeNode, TreeNode> p = parents(t);
            int diam = 0, uni = 0;
            for (TreeNode a : all)
                for (TreeNode b : all) {
                    List<TreeNode> path = pathBetween(a, b, p);
                    diam = Math.max(diam, path.size() - 1);
                    if (path.stream().allMatch(x -> x.val == a.val)) uni = Math.max(uni, path.size() - 1);
                }
            eq(diam, BottomUp.diameter(t), "543 brute");
            eq(uni, BottomUp.longestUnivaluePath(t), "687 brute");
            int zz = 0;
            for (TreeNode a : all)
                for (boolean goLeft : new boolean[] {true, false}) {
                    int len = 0;
                    boolean dir = goLeft;
                    for (TreeNode x = a; ; dir = !dir) {
                        TreeNode nx = dir ? x.left : x.right;
                        if (nx == null) break;
                        x = nx;
                        len++;
                    }
                    zz = Math.max(zz, len);
                }
            eq(zz, BottomUp.longestZigZag(t), "1372 brute");
            int tilt = 0;
            for (TreeNode a : all) tilt += Math.abs(subtreeSum(a.left) - subtreeSum(a.right));
            eq(tilt, BottomUp.findTilt(t), "563 brute");
        }
        // 979 on random coin layouts: moves are at least the max |excess| of any subtree and the sum formula holds.
        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + RND.nextInt(12);
            TreeNode t = random(n, 0, 0);
            List<TreeNode> all = nodes(t);
            for (int c = 0; c < n; c++) all.get(RND.nextInt(n)).val++;
            int moves = 0;
            for (TreeNode a : all) if (a != t) moves += Math.abs(subtreeSum(a) - nodes(a).size());
            eq(moves, BottomUp.distributeCoins(t), "979 per-edge flow");
        }
    }

    static int subtreeSum(TreeNode x) { return x == null ? 0 : x.val + subtreeSum(x.left) + subtreeSum(x.right); }

    // ---------- tree DP ----------

    static void treeDp() {
        eq(7, TreeDp.rob(TreeBuilder.fromLevelOrder(3, 2, 3, null, 3, null, 1)), "337 example");
        eq(9, TreeDp.rob(TreeBuilder.fromLevelOrder(3, 4, 5, 1, 3, null, 1)), "337 example 2");
        eq(1, TreeDp.minCameraCover(TreeBuilder.fromLevelOrder(0, 0, null, 0, 0)), "968 example");
        eq(2, TreeDp.minCameraCover(TreeBuilder.fromLevelOrder(0, 0, null, 0, null, 0, null, null, 0)), "968 example 2");
        eq(20, TreeDp.maxSumBST(TreeBuilder.fromLevelOrder(1, 4, 3, 2, 4, 2, 5, null, null, null, null, null, null, 4, 6)), "1373 example");
        eq(0, TreeDp.maxSumBST(TreeBuilder.fromLevelOrder(-4, -2, -5)), "1373 all negative");
        eq(3, TreeDp.longestPath(new int[] {-1, 0, 0, 1, 1, 2}, "abacbe"), "2246 example");
        eq(3, TreeDp.longestPath(new int[] {-1, 0, 0, 0}, "aabc"), "2246 example 2");

        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + RND.nextInt(13);
            TreeNode t = random(n, 0, 9);
            List<TreeNode> all = nodes(t);
            Map<TreeNode, TreeNode> p = parents(t);
            int bestRob = 0, bestCams = Integer.MAX_VALUE;
            for (int mask = 0; mask < 1 << n; mask++) {
                Set<TreeNode> chosen = Collections.newSetFromMap(new IdentityHashMap<>());
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) chosen.add(all.get(i));
                boolean independent = chosen.stream().noneMatch(x -> chosen.contains(p.get(x)));
                if (independent) bestRob = Math.max(bestRob, chosen.stream().mapToInt(x -> x.val).sum());
                boolean covered = all.stream().allMatch(x -> chosen.contains(x) || chosen.contains(p.get(x))
                    || chosen.contains(x.left) || chosen.contains(x.right));
                if (covered) bestCams = Math.min(bestCams, chosen.size());
            }
            eq(bestRob, TreeDp.rob(t), "337 brute");
            eq(bestCams, TreeDp.minCameraCover(t), "968 brute");
            TreeNode b = random(1 + RND.nextInt(15), -3, 6);
            int bestBst = 0;
            for (TreeNode x : nodes(b)) {
                List<Integer> in = DepthFirst.inorder(x);
                boolean sorted = true;
                for (int i = 1; i < in.size(); i++) if (in.get(i - 1) >= in.get(i)) sorted = false;
                if (sorted) bestBst = Math.max(bestBst, subtreeSum(x));
            }
            eq(bestBst, TreeDp.maxSumBST(b), "1373 brute");
            // 2246 on a random general tree.
            int m = 1 + RND.nextInt(12);
            int[] parent = new int[m];
            parent[0] = -1;
            for (int i = 1; i < m; i++) parent[i] = RND.nextInt(i);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < m; i++) sb.append((char) ('a' + RND.nextInt(3)));
            String s = sb.toString();
            int best = 1;
            for (int a = 0; a < m; a++)
                for (int c = 0; c < m; c++) {
                    List<Integer> path = generalPath(parent, a, c);
                    boolean ok = true;
                    for (int i = 1; i < path.size(); i++) if (s.charAt(path.get(i)) == s.charAt(path.get(i - 1))) ok = false;
                    if (ok) best = Math.max(best, path.size());
                }
            eq(best, TreeDp.longestPath(parent, s), "2246 brute");
        }
    }

    static List<Integer> generalPath(int[] parent, int a, int b) {
        List<Integer> up = new ArrayList<>();
        for (int y = a; y >= 0; y = parent[y]) up.add(y);
        List<Integer> fromB = new ArrayList<>();
        int y = b;
        while (!up.contains(y)) { fromB.add(y); y = parent[y]; }
        List<Integer> path = new ArrayList<>(up.subList(0, up.indexOf(y) + 1));
        Collections.reverse(fromB);
        path.addAll(fromB);
        return path;
    }

    // ---------- level order ----------

    static void levelOrder() {
        eq(List.of(1, 3, 9), LevelOrder.largestValues(TreeBuilder.fromLevelOrder(1, 3, 2, 5, 3, null, 9)), "515 example");
        eq(15, LevelOrder.deepestLeavesSum(TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, null, 6, 7, null, null, null, null, 8)), "1302 example");
        eq(2, LevelOrder.maxLevelSum(TreeBuilder.fromLevelOrder(1, 7, 0, 7, -8, null, null)), "1161 example");
        isTrue(LevelOrder.isEvenOddTree(TreeBuilder.fromLevelOrder(1, 10, 4, 3, null, 7, 9, 12, 8, 6, null, null, 2)), "1609 example");
        isTrue(!LevelOrder.isEvenOddTree(TreeBuilder.fromLevelOrder(5, 4, 2, 3, 3, 7)), "1609 example 2");
        for (int trial = 0; trial < 300; trial++) {
            TreeNode t = random(1 + RND.nextInt(40), -20, 20);
            List<List<Integer>> levels = BreadthFirst.levels(t);
            List<Integer> maxes = new ArrayList<>();
            int bestLevel = 1;
            long bestSum = Long.MIN_VALUE;
            for (int i = 0; i < levels.size(); i++) {
                maxes.add(Collections.max(levels.get(i)));
                long s = levels.get(i).stream().mapToLong(v -> v).sum();
                if (s > bestSum) { bestSum = s; bestLevel = i + 1; }
            }
            eq(maxes, LevelOrder.largestValues(t), "515 brute");
            eq(levels.get(levels.size() - 1).stream().mapToInt(v -> v).sum(), LevelOrder.deepestLeavesSum(t), "1302 brute");
            eq(bestLevel, LevelOrder.maxLevelSum(t), "1161 brute");
            // 117: build a parallel Node tree, connect, then read each level through next pointers.
            LevelOrder.Node root = copy(t);
            LevelOrder.connect(root);
            List<List<Integer>> viaNext = new ArrayList<>();
            LevelOrder.Node start = root;
            while (start != null) {
                List<Integer> row = new ArrayList<>();
                for (LevelOrder.Node x = start; x != null; x = x.next) row.add(x.val);
                LevelOrder.Node nextStart = null;           // the next level starts at the leftmost child
                for (LevelOrder.Node x = start; x != null && nextStart == null; x = x.next) nextStart = x.left != null ? x.left : x.right;
                viaNext.add(row);
                start = nextStart;
            }
            eq(levels, viaNext, "117 next pointers");
        }
    }

    static LevelOrder.Node copy(TreeNode x) {
        if (x == null) return null;
        LevelOrder.Node y = new LevelOrder.Node(x.val);
        y.left = copy(x.left);
        y.right = copy(x.right);
        return y;
    }

    // ---------- BST ----------

    static TreeNode randomBst(int n) {
        TreeNode root = null;
        for (int v : RND.ints(0, 1000).distinct().limit(n).toArray()) root = dsa.trees.bst.BstOps.insert(root, v);
        return root;
    }

    static void bstPatterns() {
        TreeNode g = BstPatterns.convertBST(TreeBuilder.fromLevelOrder(4, 1, 6, 0, 2, 5, 7, null, null, null, 3, null, null, null, 8));
        eq(Arrays.asList(30, 36, 21, 36, 35, 26, 15, null, null, null, 33, null, null, null, 8), TreeBuilder.toLevelOrder(g), "538 example");
        TreeNode bad = TreeBuilder.fromLevelOrder(1, 3, null, null, 2);
        BstPatterns.recoverTree(bad);
        eq(Arrays.asList(3, 1, null, null, 2), TreeBuilder.toLevelOrder(bad), "99 example");
        eq(Arrays.asList(8, 5, 10, 1, 7, null, 12), TreeBuilder.toLevelOrder(BstPatterns.bstFromPreorder(new int[] {8, 5, 1, 7, 10, 12})), "1008 example");
        eq(4, BstPatterns.closestValue(TreeBuilder.fromLevelOrder(4, 2, 5, 1, 3), 3.714286), "270 example");
        isTrue(BstPatterns.findTarget(TreeBuilder.fromLevelOrder(5, 3, 6, 2, 4, null, 7), 9), "653 example");
        isTrue(!BstPatterns.findTarget(TreeBuilder.fromLevelOrder(5, 3, 6, 2, 4, null, 7), 28), "653 example 2");
        isTrue(!BstPatterns.findTarget(TreeBuilder.fromLevelOrder(1), 2), "653 one node cannot pair with itself");
        eq("", BstPatterns.serialize(null), "449 empty");
        eq(null, BstPatterns.deserialize(""), "449 empty back");

        for (int trial = 0; trial < 300; trial++) {
            int n = 1 + RND.nextInt(40);
            TreeNode t = randomBst(n);
            List<Integer> in = DepthFirst.inorder(t);
            // 1008 and 449 round trips
            List<Integer> pre = DepthFirst.preorder(t);
            TreeNode rebuilt = BstPatterns.bstFromPreorder(pre.stream().mapToInt(v -> v).toArray());
            eq(TreeBuilder.toLevelOrder(t), TreeBuilder.toLevelOrder(rebuilt), "1008 round trip");
            eq(TreeBuilder.toLevelOrder(t), TreeBuilder.toLevelOrder(BstPatterns.deserialize(BstPatterns.serialize(t))), "449 round trip");
            // 270 and 653
            double target = RND.nextDouble() * 1100 - 50;
            int closest = in.get(0);
            for (int v : in) if (Math.abs(v - target) < Math.abs(closest - target)) closest = v;
            eq(closest, BstPatterns.closestValue(t, target), "270 brute");
            int k = RND.nextBoolean() ? in.get(RND.nextInt(n)) + in.get(RND.nextInt(n)) : RND.nextInt(2000);
            boolean pair = false;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (in.get(i) + in.get(j) == k) pair = true;
            eq(pair, BstPatterns.findTarget(t, k), "653 brute");
            // 99: swap two random nodes' values, recover, compare
            if (n >= 2) {
                List<TreeNode> all = nodes(t);
                TreeNode a = all.get(RND.nextInt(n)), b = all.get(RND.nextInt(n));
                while (b == a) b = all.get(RND.nextInt(n));
                int tmp = a.val; a.val = b.val; b.val = tmp;
                BstPatterns.recoverTree(t);
                eq(in, DepthFirst.inorder(t), "99 recovered");
            }
            // 538
            List<Integer> want = new ArrayList<>();
            for (int v : in) { int s = 0; for (int w : in) if (w >= v) s += w; want.add(s); }
            eq(want, DepthFirst.inorder(BstPatterns.convertBST(t)), "538 brute");
        }
    }

    // ---------- two trees ----------

    static TreeNode clone(TreeNode x) { return x == null ? null : new TreeNode(x.val, clone(x.left), clone(x.right)); }

    static TreeNode mirrorOf(TreeNode x) { return x == null ? null : new TreeNode(x.val, mirrorOf(x.right), mirrorOf(x.left)); }

    static TreeNode randomFlips(TreeNode x) {
        if (x == null) return null;
        TreeNode l = randomFlips(x.left), r = randomFlips(x.right);
        return RND.nextBoolean() ? new TreeNode(x.val, l, r) : new TreeNode(x.val, r, l);
    }

    static void twoTrees() {
        isTrue(TwoTrees.isSymmetric(TreeBuilder.fromLevelOrder(1, 2, 2, 3, 4, 4, 3)), "101 example");
        isTrue(!TwoTrees.isSymmetric(TreeBuilder.fromLevelOrder(1, 2, 2, null, 3, null, 3)), "101 example 2");
        eq(Arrays.asList(3, 4, 5, 5, 4, null, 7), TreeBuilder.toLevelOrder(TwoTrees.mergeTrees(
            TreeBuilder.fromLevelOrder(1, 3, 2, 5), TreeBuilder.fromLevelOrder(2, 1, 3, null, 4, null, 7))), "617 example");
        isTrue(TwoTrees.isSubtree(TreeBuilder.fromLevelOrder(3, 4, 5, 1, 2), TreeBuilder.fromLevelOrder(4, 1, 2)), "572 example");
        isTrue(!TwoTrees.isSubtree(TreeBuilder.fromLevelOrder(3, 4, 5, 1, 2, null, null, null, null, 0), TreeBuilder.fromLevelOrder(4, 1, 2)), "572 example 2");
        isTrue(TwoTrees.leafSimilar(TreeBuilder.fromLevelOrder(3, 5, 1, 6, 2, 9, 8, null, null, 7, 4),
            TreeBuilder.fromLevelOrder(3, 5, 1, 6, 7, 4, 2, null, null, null, null, null, null, 9, 8)), "872 example");
        List<TreeNode> dups = TwoTrees.findDuplicateSubtrees(TreeBuilder.fromLevelOrder(1, 2, 3, 4, null, 2, 4, null, null, 4));
        Set<List<Integer>> shapes = new HashSet<>();
        for (TreeNode d : dups) shapes.add(TreeBuilder.toLevelOrder(d));
        eq(Set.of(List.of(2, 4), List.of(4)), shapes, "652 example");

        for (int trial = 0; trial < 300; trial++) {
            TreeNode a = random(RND.nextInt(15), 0, 2);
            TreeNode same = clone(a);
            isTrue(TwoTrees.isSameTree(a, same), "100 clone");
            isTrue(TwoTrees.flipEquiv(a, randomFlips(a)), "951 flips");
            isTrue(TwoTrees.isSymmetric(new TreeNode(0, clone(a), mirrorOf(a))), "101 built symmetric");
            TreeNode b = random(RND.nextInt(15), 0, 2);
            eq(DepthFirst.preorder(a).equals(DepthFirst.preorder(b)) && TreeBuilder.toLevelOrder(a).equals(TreeBuilder.toLevelOrder(b)),
                TwoTrees.isSameTree(a, b), "100 vs serialisation");
            TreeNode s = random(1 + RND.nextInt(20), 0, 1), t = random(1 + RND.nextInt(4), 0, 1);
            boolean naive = false;
            for (TreeNode x : nodes(s)) if (TwoTrees.isSameTree(x, t)) naive = true;
            eq(naive, TwoTrees.isSubtree(s, t), "572 naive");
            // 652 brute: group subtrees by serialisation
            Map<String, Integer> seen = new HashMap<>();
            for (TreeNode x : nodes(s)) seen.merge(dsa.trees.traversals.Codec.serialize(x), 1, Integer::sum);
            Set<String> want = new HashSet<>();
            seen.forEach((k, v) -> { if (v > 1) want.add(k); });
            Set<String> got = new HashSet<>();
            for (TreeNode d : TwoTrees.findDuplicateSubtrees(s)) got.add(dsa.trees.traversals.Codec.serialize(d));
            eq(want, got, "652 brute");
            eq(want.size(), TwoTrees.findDuplicateSubtrees(s).size(), "652 one per group");
        }
    }

    // ---------- LCA ----------

    static void lca() {
        TreeNode ex = TreeBuilder.fromLevelOrder(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        Map<Integer, TreeNode> byVal = new HashMap<>();
        for (TreeNode x : nodes(ex)) byVal.put(x.val, x);
        eq(3, Lca.lca(ex, byVal.get(5), byVal.get(1)).val, "236 example");
        eq(5, Lca.lca(ex, byVal.get(5), byVal.get(4)).val, "236 ancestor of itself");
        eq(2, Lca.lcaDeepestLeaves(ex).val, "1123 example");
        eq("UURL", Lca.getDirections(TreeBuilder.fromLevelOrder(5, 1, 2, 3, null, 6, 4), 3, 6), "2096 example");
        eq("L", Lca.getDirections(TreeBuilder.fromLevelOrder(2, 1), 2, 1), "2096 example 2");

        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + RND.nextInt(40);
            TreeNode t = randomDistinct(n);
            List<TreeNode> all = nodes(t);
            Map<TreeNode, TreeNode> p = parents(t);
            // parent-pointer copy and parent array by value
            Map<TreeNode, Lca.PNode> pn = new IdentityHashMap<>();
            for (TreeNode x : all) pn.put(x, new Lca.PNode(x.val));
            int[] parentArr = new int[n];
            for (TreeNode x : all) {
                pn.get(x).parent = p.containsKey(x) ? pn.get(p.get(x)) : null;
                parentArr[x.val] = p.containsKey(x) ? p.get(x).val : -1;
            }
            Lca.BinaryLifting bl = new Lca.BinaryLifting(parentArr);
            for (int q = 0; q < 20; q++) {
                TreeNode a = all.get(RND.nextInt(n)), b = all.get(RND.nextInt(n));
                List<TreeNode> path = pathBetween(a, b, p);
                // the LCA is the shallowest node on the path
                TreeNode want = path.get(0);
                for (TreeNode x : path) if (depthOf(x, p) < depthOf(want, p)) want = x;
                eq(want, Lca.lca(t, a, b), "236 brute");
                eq(want.val, Lca.lcaWithParents(pn.get(a), pn.get(b)).val, "1650 brute");
                eq(want.val, bl.lca(a.val, b.val), "binary lifting lca");
                eq(path.size() - 1, bl.distance(a.val, b.val), "binary lifting distance");
                eq(path.size() - 1, Lca.getDirections(t, a.val, b.val).length(), "2096 length");
                int k = RND.nextInt(n);
                TreeNode anc = a;
                for (int i = 0; i < k && anc != null; i++) anc = p.get(anc);
                eq(anc == null ? -1 : anc.val, bl.kthAncestor(a.val, k), "kth ancestor");
            }
            // 2096: replaying the moves from s reaches t
            TreeNode s = all.get(RND.nextInt(n)), d = all.get(RND.nextInt(n));
            TreeNode cur = s;
            for (char c : Lca.getDirections(t, s.val, d.val).toCharArray()) cur = c == 'U' ? p.get(cur) : c == 'L' ? cur.left : cur.right;
            eq(d, cur, "2096 replay");
            // 1123 brute: deepest leaves, then their common ancestor
            int maxDepth = all.stream().mapToInt(x -> depthOf(x, p)).max().orElseThrow();
            TreeNode acc = null;
            for (TreeNode x : all) if (depthOf(x, p) == maxDepth) acc = acc == null ? x : Lca.lca(t, acc, x);
            eq(acc, Lca.lcaDeepestLeaves(t), "1123 brute");
        }
        // Binary lifting on a long path stays fast and correct.
        int n = 100_000;
        int[] chain = new int[n];
        chain[0] = -1;
        for (int i = 1; i < n; i++) chain[i] = i - 1;
        Lca.BinaryLifting bl = new Lca.BinaryLifting(chain);
        eq(12_345, bl.lca(12_345, 99_999), "lifting on a path");
        eq(87_654, bl.distance(12_345, 99_999), "lifting distance on a path");
    }

    static int depthOf(TreeNode x, Map<TreeNode, TreeNode> p) {
        int d = 0;
        for (TreeNode y = p.get(x); y != null; y = p.get(y)) d++;
        return d;
    }

    // ---------- tree as graph ----------

    static void treeAsGraph() {
        TreeNode ex = TreeBuilder.fromLevelOrder(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        TreeNode five = ex.left;
        List<Integer> got = new ArrayList<>(TreeAsGraph.distanceK(ex, five, 2));
        Collections.sort(got);
        eq(List.of(1, 4, 7), got, "863 example");
        eq(4, TreeAsGraph.amountOfTime(TreeBuilder.fromLevelOrder(1, 5, 3, null, 4, 10, 6, 9, 2), 3), "2385 example");
        eq(2, TreeAsGraph.treeDiameter(new int[][] {{0, 1}, {0, 2}}), "1245 example");
        eq(4, TreeAsGraph.treeDiameter(new int[][] {{0, 1}, {1, 2}, {2, 3}, {1, 4}, {4, 5}}), "1245 example 2");
        eq(List.of(1), TreeAsGraph.findMinHeightTrees(4, new int[][] {{1, 0}, {1, 2}, {1, 3}}), "310 example");
        eq(Set.of(3, 4), new HashSet<>(TreeAsGraph.findMinHeightTrees(6, new int[][] {{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}})), "310 example 2");
        eq(List.of(8, 12, 6, 10, 10, 10), Arrays.stream(TreeAsGraph.sumOfDistancesInTree(6, new int[][] {{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}})).boxed().toList(), "834 example");

        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + RND.nextInt(30);
            TreeNode t = randomDistinct(n);
            List<TreeNode> all = nodes(t);
            Map<TreeNode, TreeNode> p = parents(t);
            TreeNode target = all.get(RND.nextInt(n));
            int k = RND.nextInt(6);
            Set<Integer> want = new HashSet<>();
            int ecc = 0;
            for (TreeNode x : all) {
                int d = dist(target, x, p);
                if (d == k) want.add(x.val);
                ecc = Math.max(ecc, d);
            }
            eq(want, new HashSet<>(TreeAsGraph.distanceK(t, target, k)), "863 brute");
            eq(ecc, TreeAsGraph.amountOfTime(t, target.val), "2385 brute");
            // general trees as edge lists
            int m = 1 + RND.nextInt(25);
            int[] parent = new int[m];
            parent[0] = -1;
            int[][] edges = new int[m - 1][];
            for (int i = 1; i < m; i++) { parent[i] = RND.nextInt(i); edges[i - 1] = RND.nextBoolean() ? new int[] {i, parent[i]} : new int[] {parent[i], i}; }
            int[][] d = new int[m][m];
            for (int a = 0; a < m; a++) for (int b = 0; b < m; b++) d[a][b] = generalPath(parent, a, b).size() - 1;
            int diam = 0, bestHeight = Integer.MAX_VALUE;
            int[] sums = new int[m];
            List<Integer> centres = new ArrayList<>();
            for (int a = 0; a < m; a++) {
                int h = 0;
                for (int b = 0; b < m; b++) { diam = Math.max(diam, d[a][b]); h = Math.max(h, d[a][b]); sums[a] += d[a][b]; }
                if (h < bestHeight) { bestHeight = h; centres.clear(); }
                if (h == bestHeight) centres.add(a);
            }
            eq(diam, TreeAsGraph.treeDiameter(edges), "1245 brute");
            eq(new HashSet<>(centres), new HashSet<>(TreeAsGraph.findMinHeightTrees(m, edges)), "310 brute");
            eq(Arrays.stream(sums).boxed().toList(), Arrays.stream(TreeAsGraph.sumOfDistancesInTree(m, edges)).boxed().toList(), "834 brute");
        }
        // Rerooting handles a deep path without recursion.
        int n = 200_000;
        int[][] path = new int[n - 1][];
        for (int i = 1; i < n; i++) path[i - 1] = new int[] {i - 1, i};
        long expect = (long) (n - 1) * n / 2;
        eq((int) expect, TreeAsGraph.sumOfDistancesInTree(n, path)[0] , "834 on a long path");
    }
}
