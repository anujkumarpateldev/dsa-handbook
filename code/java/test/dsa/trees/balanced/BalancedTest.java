package dsa.trees.balanced;

import static dsa.testing.Check.*;

import dsa.trees.bst.BstOps;
import dsa.trees.foundations.TreeMetrics;
import dsa.trees.foundations.TreeNode;
import dsa.trees.traversals.DepthFirst;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

public class BalancedTest {
    public static void main(String[] args) {
        rotations();
        dsw();
        avl();
        redBlack();
        treap();
        splay();
        skipList();
        sortedInputHeights();
        System.out.println("BalancedTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }

    static void rotations() {
        Random rnd = new Random(1);
        for (int i = 0; i < 200; i++) {
            TreeNode t = null;
            for (int j = 0; j < 30; j++) t = BstOps.insert(t, rnd.nextInt(100));
            List<Integer> before = DepthFirst.inorder(t);
            if (t.left != null) {
                TreeNode r = Rotations.rotateRight(t);
                eq(before, DepthFirst.inorder(r), "rotateRight keeps in-order");
                isTrue(BstOps.isValid(r), "rotateRight keeps BST");
                t = Rotations.rotateLeft(r);
                eq(before, DepthFirst.inorder(t), "rotateLeft undoes it");
            }
        }
    }

    static void dsw() {
        for (int n = 0; n <= 300; n++) {
            TreeNode chain = null;
            for (int k = 0; k < n; k++) chain = BstOps.insertIterative(chain, k);
            TreeNode b = Rotations.balance(chain);
            eq(n, TreeMetrics.size(b), "dsw size " + n);
            isTrue(BstOps.isValid(b), "dsw BST " + n);
            if (n > 0) eq((int) Math.floor(log2(n)), TreeMetrics.height(b), "dsw minimum height " + n);
        }
    }

    static void avl() {
        Random rnd = new Random(2);
        for (int trial = 0; trial < 60; trial++) {
            AvlTree<Integer> t = new AvlTree<>();
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 400; op++) {
                int k = rnd.nextInt(200);
                if (rnd.nextInt(3) > 0) { t.insert(k); ref.add(k); } else { t.delete(k); ref.remove(k); }
                if (op % 20 == 0) {
                    isTrue(t.isValid(), "AVL invariants");
                    eq(new ArrayList<>(ref), t.keys(), "AVL keys");
                    eq(ref.contains(k), t.contains(k), "AVL contains");
                    if (!ref.isEmpty()) {
                        int i = rnd.nextInt(ref.size());
                        eq(new ArrayList<>(ref).get(i), t.select(i), "AVL select");
                    }
                    int n = ref.size();
                    if (n > 0) isTrue(t.height() <= 1.4405 * log2(n + 2) - 0.3277, "AVL height bound");
                }
            }
        }
    }

    static void redBlack() {
        Random rnd = new Random(3);
        for (int trial = 0; trial < 60; trial++) {
            RedBlackTree<Integer> t = new RedBlackTree<>();
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 400; op++) {
                int k = rnd.nextInt(200);
                if (rnd.nextInt(3) > 0) { t.insert(k); ref.add(k); } else { t.delete(k); ref.remove(k); }
                if (op % 20 == 0) {
                    isTrue(t.isValid(), "RB invariants");
                    eq(new ArrayList<>(ref), t.keys(), "RB keys");
                    eq(ref.size(), t.size(), "RB size");
                    int n = ref.size();
                    if (n > 0) isTrue(t.height() <= 2 * log2(n + 1), "RB height bound");
                }
            }
        }
    }

    static void treap() {
        Random rnd = new Random(4);
        for (int trial = 0; trial < 60; trial++) {
            Treap t = new Treap(trial);
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 400; op++) {
                int k = rnd.nextInt(200);
                int which = rnd.nextInt(10);
                if (which < 6) { t.insert(k); ref.add(k); }
                else if (which < 9) { t.delete(k); ref.remove(k); }
                else { int hi = k + rnd.nextInt(20); t.deleteRange(k, hi); ref.subSet(k, true, hi, true).clear(); }
                if (op % 20 == 0) {
                    isTrue(t.isValid(), "treap invariants");
                    eq(new ArrayList<>(ref), t.keys(), "treap keys");
                    eq(ref.size(), t.size(), "treap size");
                }
            }
        }
    }

    static void splay() {
        Random rnd = new Random(5);
        for (int trial = 0; trial < 60; trial++) {
            SplayTree t = new SplayTree();
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 400; op++) {
                int k = rnd.nextInt(200);
                int which = rnd.nextInt(3);
                if (which == 0) { t.insert(k); ref.add(k); eq(k, t.rootKey(), "inserted key is root"); }
                else if (which == 1) { t.delete(k); ref.remove(k); }
                else {
                    eq(ref.contains(k), t.contains(k), "splay contains");
                    if (ref.contains(k)) eq(k, t.rootKey(), "accessed key is root");
                }
                if (op % 20 == 0) {
                    eq(new ArrayList<>(ref), t.keys(), "splay keys");
                    eq(ref.size(), t.size(), "splay size");
                }
            }
        }
        // Sequential access theorem: accessing every key in order costs O(n) rotations in total,
        // even starting from a chain (Tarjan proved a bound of about 10.8n).
        double perKeySmall = sequentialRotationsPerKey(1000), perKeyLarge = sequentialRotationsPerKey(4000);
        isTrue(perKeyLarge < 10.8, "O(n) total rotations, per key " + perKeyLarge);
        isTrue(perKeyLarge < perKeySmall * 1.25, "per-key cost does not grow with n: " + perKeySmall + " vs " + perKeyLarge);
    }

    static double sequentialRotationsPerKey(int n) {
        SplayTree t = new SplayTree();
        for (int k = 0; k < n; k++) t.insert(k);
        eq(n - 1, t.height(), "sorted inserts make a chain");
        t.rotations = 0;
        for (int k = 0; k < n; k++) t.contains(k);
        return (double) t.rotations / n;
    }

    static void skipList() {
        Random rnd = new Random(6);
        for (int trial = 0; trial < 60; trial++) {
            SkipList s = new SkipList(trial);
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 400; op++) {
                int k = rnd.nextInt(200);
                if (rnd.nextInt(3) > 0) { s.insert(k); ref.add(k); } else { s.delete(k); ref.remove(k); }
                if (op % 20 == 0) {
                    isTrue(s.isValid(), "skip list sorted on every level");
                    eq(new ArrayList<>(ref), s.keys(), "skip list keys");
                    eq(ref.contains(k), s.contains(k), "skip list contains");
                }
            }
        }
        SkipList big = new SkipList(1);
        for (int k = 0; k < 100_000; k++) big.insert(k);
        isTrue(Math.abs(big.pointersPerNode() - 2.0) < 0.05, "about 2 pointers per node, was " + big.pointersPerNode());
        isTrue(big.levels() >= 14 && big.levels() <= 24, "about log2(n) levels, was " + big.levels());
    }

    static void sortedInputHeights() {
        int n = 100_000;
        AvlTree<Integer> avl = new AvlTree<>();
        RedBlackTree<Integer> rb = new RedBlackTree<>();
        Treap tr = new Treap(7);
        for (int k = 0; k < n; k++) { avl.insert(k); rb.insert(k); tr.insert(k); }
        isTrue(avl.isValid() && rb.isValid(), "valid after sorted inserts");
        isTrue(avl.height() <= 1.4405 * log2(n + 2), "AVL sorted height " + avl.height());
        isTrue(rb.height() <= 2 * log2(n + 1), "RB sorted height " + rb.height());
        isTrue(tr.height() < 4 * log2(n), "treap sorted height " + tr.height());
        System.out.printf("Sorted inserts, n=%d: AVL h=%d (%d rotations), LLRB h=%d (%d rotations), treap h=%d%n",
                n, avl.height(), avl.rotations, rb.height(), rb.rotations, tr.height());
    }
}
