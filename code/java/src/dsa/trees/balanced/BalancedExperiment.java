package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Height and rotation counts of each balanced tree for sorted and random input.
 * Run: java -cp code/java/build dsa.trees.balanced.BalancedExperiment
 */
public final class BalancedExperiment {
    private BalancedExperiment() {}

    public static void main(String[] args) {
        int n = 1_000_000;
        List<Integer> keys = new ArrayList<>();
        for (int i = 0; i < n; i++) keys.add(i);
        System.out.printf("n = %,d, log2(n) = %.1f%n", n, Math.log(n) / Math.log(2));
        for (String order : new String[] {"sorted", "random"}) {
            if (order.equals("random")) Collections.shuffle(keys, new Random(1));
            AvlTree<Integer> avl = new AvlTree<>();
            RedBlackTree<Integer> rb = new RedBlackTree<>();
            Treap treap = new Treap(1);
            SkipList skip = new SkipList(1);
            long t0 = System.nanoTime();
            for (int k : keys) avl.insert(k);
            long t1 = System.nanoTime();
            for (int k : keys) rb.insert(k);
            long t2 = System.nanoTime();
            for (int k : keys) treap.insert(k);
            long t3 = System.nanoTime();
            for (int k : keys) skip.insert(k);
            long t4 = System.nanoTime();
            System.out.printf("%s input:%n", order);
            System.out.printf("  AVL        height %2d  rotations/insert %.2f  %4d ms%n", avl.height(), (double) avl.rotations / n, (t1 - t0) / 1_000_000);
            System.out.printf("  LLRB       height %2d  rotations/insert %.2f  %4d ms%n", rb.height(), (double) rb.rotations / n, (t2 - t1) / 1_000_000);
            System.out.printf("  Treap      height %2d                         %4d ms%n", treap.height(), (t3 - t2) / 1_000_000);
            System.out.printf("  Skip list  levels %2d                         %4d ms%n", skip.levels(), (t4 - t3) / 1_000_000);
        }
    }
}
