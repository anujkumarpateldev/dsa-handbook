package dsa.trees.bst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Measures the height of BSTs built from random vs sorted insertion orders.
 * Run: java -cp build dsa.trees.bst.RandomBstExperiment
 */
public final class RandomBstExperiment {
    private RandomBstExperiment() {}

    // region experiment
    /** Average height over `trials` BSTs built by inserting 0..n-1 in random order. */
    public static double averageRandomHeight(int n, int trials, long seed) {
        Random rnd = new Random(seed);
        List<Integer> keys = new ArrayList<>();
        for (int i = 0; i < n; i++) keys.add(i);
        long total = 0;
        for (int t = 0; t < trials; t++) {
            Collections.shuffle(keys, rnd);
            OrderStatisticTree<Integer, Boolean> tree = new OrderStatisticTree<>();
            for (int k : keys) tree.put(k, true);
            total += tree.height();
        }
        return (double) total / trials;
    }

    /** Average node depth (= average successful-search cost - 1) over random insertion orders. */
    public static double averageRandomDepth(int n, int trials, long seed) {
        Random rnd = new Random(seed);
        List<Integer> keys = new ArrayList<>();
        for (int i = 0; i < n; i++) keys.add(i);
        double total = 0;
        for (int t = 0; t < trials; t++) {
            Collections.shuffle(keys, rnd);
            dsa.trees.foundations.TreeNode root = null;
            for (int k : keys) root = BstOps.insertIterative(root, k);
            total += (double) depthSum(root, 0) / n;
        }
        return total / trials;
    }

    private static long depthSum(dsa.trees.foundations.TreeNode n, int d) {
        return n == null ? 0 : d + depthSum(n.left, d + 1) + depthSum(n.right, d + 1);
    }
    // endregion experiment

    public static void main(String[] args) {
        System.out.println("      n  log2(n)  avg depth (random)  avg height (random)  height (sorted)");
        for (int n : new int[] {100, 1_000, 10_000}) {
            System.out.printf("%7d %8.1f %19.1f %20.1f %16d%n", n, Math.log(n) / Math.log(2),
                    averageRandomDepth(n, 20, 1), averageRandomHeight(n, 20, 1), n - 1);
        }
    }
}
