package dsa.trees.bst;

import static dsa.testing.Check.*;

import dsa.trees.foundations.TreeBuilder;
import dsa.trees.foundations.TreeMetrics;
import dsa.trees.foundations.TreeNode;
import dsa.trees.traversals.DepthFirst;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;

public class BstTest {
    public static void main(String[] args) {
        basics();
        randomisedOps();
        validation();
        orderStatistics();
        iterator();
        experiment();
        treeMapPatterns();
        System.out.println("BstTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static TreeNode sample() { //       8
        //                             3     10
        //                           1   6      14
        //                              4 7    13
        return TreeBuilder.fromLevelOrder(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13);
    }

    static void basics() {
        TreeNode t = sample();
        eq(6, BstOps.search(t, 6).val, "search hit");
        eq(null, BstOps.search(t, 5), "search miss");
        eq(1, BstOps.min(t).val, "min");
        eq(14, BstOps.max(t).val, "max");
        eq(4, BstOps.floor(t, 5), "floor 5");
        eq(6, BstOps.ceiling(t, 5), "ceiling 5");
        eq(null, BstOps.floor(t, 0), "floor below min");
        eq(null, BstOps.ceiling(t, 15), "ceiling above max");
        eq(8, BstOps.successor(t, 7).val, "successor 7 -> 8 (go up)");
        eq(10, BstOps.successor(t, 8).val, "successor 8 -> 10 (right subtree min)");
        eq(null, BstOps.successor(t, 14), "successor of max");
        eq(7, BstOps.predecessor(t, 8).val, "predecessor 8");
        eq(6, BstOps.lowestCommonAncestor(t, 4, 7).val, "lca 4 7");
        eq(3, BstOps.lowestCommonAncestor(t, 1, 7).val, "lca 1 7");
        eq(8, BstOps.lowestCommonAncestor(t, 4, 13).val, "lca 4 13");
        eq(3L + 4 + 6 + 7 + 8, BstOps.rangeSum(t, 3, 8), "range sum");
        eq(List.of(3, 4, 6, 7, 8), DepthFirst.inorder(BstOps.trim(sample(), 3, 8)), "trim");
        eq(4, BstOps.kthSmallest(t, 3), "3rd smallest");
        TreeNode b = BstOps.fromSorted(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
        isTrue(BstOps.isValid(b) && TreeMetrics.isBalanced(b), "fromSorted balanced");
    }

    static void randomisedOps() {
        Random rnd = new Random(3);
        for (int trial = 0; trial < 200; trial++) {
            TreeNode root = null;
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 120; op++) {
                int k = rnd.nextInt(60);
                int which = rnd.nextInt(3);
                if (which == 0) {
                    root = BstOps.insert(root, k);
                    ref.add(k);
                } else if (which == 1) {
                    root = BstOps.insertIterative(root, k);
                    ref.add(k);
                } else {
                    root = BstOps.delete(root, k);
                    ref.remove(k);
                }
                if (op % 10 == 0) {
                    isTrue(BstOps.isValid(root), "valid after ops");
                    eq(new ArrayList<>(ref), DepthFirst.inorder(root), "same keys as TreeSet");
                    int x = rnd.nextInt(62) - 1;
                    eq(ref.floor(x), BstOps.floor(root, x), "floor");
                    eq(ref.ceiling(x), BstOps.ceiling(root, x), "ceiling");
                    TreeNode s = BstOps.successor(root, x), p = BstOps.predecessor(root, x);
                    eq(ref.higher(x), s == null ? null : s.val, "successor");
                    eq(ref.lower(x), p == null ? null : p.val, "predecessor");
                    eq(ref.contains(x), BstOps.search(root, x) != null, "search");
                }
            }
        }
    }

    static void validation() {
        // The classic trap: 6 is fine for its parent 15 but violates the root 10.
        TreeNode trap = TreeBuilder.fromLevelOrder(10, 5, 15, null, null, 6, 20);
        isTrue(!BstOps.isValid(trap), "deep violation caught");
        isTrue(!BstOps.isValidInorder(trap), "deep violation caught by inorder");
        isTrue(BstOps.isValid(TreeBuilder.fromLevelOrder(Integer.MAX_VALUE)), "MAX_VALUE key");
        isTrue(BstOps.isValid(TreeBuilder.fromLevelOrder(Integer.MIN_VALUE, null, Integer.MAX_VALUE)), "extreme keys");
        isTrue(!BstOps.isValid(TreeBuilder.fromLevelOrder(2, 2)), "duplicates rejected");
        isTrue(BstOps.isValid(null) && BstOps.isValidInorder(null), "empty");
        Random rnd = new Random(5);
        for (int i = 0; i < 300; i++) {
            TreeNode t = null;
            for (int j = 0; j < 20; j++) t = BstOps.insert(t, rnd.nextInt(100));
            if (rnd.nextBoolean() && t != null) {
                TreeNode victim = t;
                while (victim.left != null && rnd.nextBoolean()) victim = victim.left;
                victim.val += rnd.nextInt(41) - 20;   // maybe break the invariant
            }
            eq(BstOps.isValidInorder(t), BstOps.isValid(t), "both validators agree");
        }
    }

    static void orderStatistics() {
        Random rnd = new Random(9);
        OrderStatisticTree<Integer, String> ost = new OrderStatisticTree<>();
        TreeMap<Integer, String> ref = new TreeMap<>();
        for (int op = 0; op < 5000; op++) {
            int k = rnd.nextInt(500);
            if (rnd.nextInt(3) > 0) {
                ost.put(k, "v" + k);
                ref.put(k, "v" + k);
            } else {
                ost.remove(k);
                ref.remove(k);
            }
            if (op % 50 == 0) {
                eq(ref.size(), ost.size(), "size");
                eq(new ArrayList<>(ref.keySet()), ost.keys(), "keys");
                if (!ref.isEmpty()) {
                    int i = rnd.nextInt(ref.size());
                    eq(new ArrayList<>(ref.keySet()).get(i), ost.select(i), "select");
                    eq(ref.firstKey(), ost.firstKey(), "first");
                }
                int x = rnd.nextInt(520) - 10;
                eq(ref.headMap(x).size(), ost.rank(x), "rank");
                eq(ref.floorKey(x), ost.floorKey(x), "floorKey");
                eq(ref.ceilingKey(x), ost.ceilingKey(x), "ceilingKey");
                eq(ref.get(x), ost.get(x), "get");
                int y = x + rnd.nextInt(100);
                eq(ref.subMap(x, true, y, true).size(), ost.countInRange(x, y), "count in range");
            }
        }
        throwsAny(() -> ost.select(-1), "select out of range");
    }

    static void iterator() {
        BstIterator it = new BstIterator(sample());
        List<Integer> out = new ArrayList<>();
        while (it.hasNext()) out.add(it.next());
        eq(List.of(1, 3, 4, 6, 7, 8, 10, 13, 14), out, "iterator order");
        throwsAny(it::next, "exhausted");
    }

    static void experiment() {
        double avg = RandomBstExperiment.averageRandomHeight(1000, 10, 1);
        // Expected height grows like 4.311 ln n (Reed 2003) but converges slowly: about 21 at n = 1000.
        isTrue(avg > 15 && avg < 30, "random BST height near 21, was " + avg);
        double depth = RandomBstExperiment.averageRandomDepth(1000, 10, 1);
        // Exact expectation: 2(1 + 1/n) H_n - 4, about 11.0 for n = 1000.
        isTrue(Math.abs(depth - 11.0) < 1.0, "average node depth near 11, was " + depth);
    }

    static void treeMapPatterns() {
        TreeMapPatterns.Calendar cal = new TreeMapPatterns.Calendar();
        isTrue(cal.book(10, 20), "book 10-20");
        isTrue(!cal.book(15, 25), "overlap rejected");
        isTrue(cal.book(20, 30), "touching end is fine");
        isTrue(!cal.book(5, 11), "overlaps start");
        isTrue(cal.book(5, 10), "fits before");

        isTrue(TreeMapPatterns.containsNearbyAlmostDuplicate(new int[] {1, 2, 3, 1}, 3, 0), "lc 220 ex 1");
        isTrue(!TreeMapPatterns.containsNearbyAlmostDuplicate(new int[] {1, 5, 9, 1, 5, 9}, 2, 3), "lc 220 ex 2");
        isTrue(TreeMapPatterns.containsNearbyAlmostDuplicate(new int[] {Integer.MIN_VALUE, -1}, 1, Integer.MAX_VALUE), "overflow-safe");
        isTrue(!TreeMapPatterns.containsNearbyAlmostDuplicate(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE}, 1, Integer.MAX_VALUE), "gap of 2^32 - 1 exceeds t");
        Random rnd = new Random(1);
        for (int trial = 0; trial < 300; trial++) {
            int n = rnd.nextInt(30), k = rnd.nextInt(5), t = rnd.nextInt(4);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(40);
            boolean brute = false;
            for (int i = 0; i < n; i++) for (int j = i + 1; j <= Math.min(n - 1, i + k); j++) if (Math.abs(a[i] - a[j]) <= t) brute = true;
            eq(brute, TreeMapPatterns.containsNearbyAlmostDuplicate(a, k, t), "lc 220 vs brute force");
        }

        isTrue(TreeMapPatterns.isNStraightHand(new int[] {1, 2, 3, 6, 2, 3, 4, 7, 8}, 3), "lc 846 ex 1");
        isTrue(!TreeMapPatterns.isNStraightHand(new int[] {1, 2, 3, 4, 5}, 4), "lc 846 ex 2");

        TreeMapPatterns.Intervals iv = new TreeMapPatterns.Intervals();
        for (int v : new int[] {1, 3, 7, 2, 6}) iv.add(v);
        eq("[[1, 3], [6, 7]]", java.util.Arrays.deepToString(iv.get()), "lc 352");
        for (int trial = 0; trial < 100; trial++) {
            TreeMapPatterns.Intervals x = new TreeMapPatterns.Intervals();
            TreeSet<Integer> seen = new TreeSet<>();
            for (int i = 0; i < 40; i++) { int v = rnd.nextInt(50); x.add(v); seen.add(v); }
            List<int[]> want = new ArrayList<>();
            for (int v : seen) {
                if (!want.isEmpty() && want.get(want.size() - 1)[1] == v - 1) want.get(want.size() - 1)[1] = v;
                else want.add(new int[] {v, v});
            }
            eq(java.util.Arrays.deepToString(want.toArray(new int[0][])), java.util.Arrays.deepToString(x.get()), "intervals vs brute force");
        }
    }
}
