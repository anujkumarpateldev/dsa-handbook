package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Treap = tree + heap (Seidel and Aragon, 1989). Each node gets a random
 * priority; the tree is a BST by key and a max-heap by priority. The shape is
 * then exactly the BST you would get by inserting keys in decreasing priority
 * order, i.e. a random BST, whatever order the keys really arrive in.
 * Expected O(log n) for everything, with split and merge as the core operations.
 */
public class Treap {
    // region node
    private static final class Node {
        int key;
        final int priority;
        Node left, right;
        int size = 1;

        Node(int key, int priority) {
            this.key = key;
            this.priority = priority;
        }
    }

    private Node root;
    private final Random rnd;

    public Treap(long seed) {
        rnd = new Random(seed);
    }

    private static int size(Node n) {
        return n == null ? 0 : n.size;
    }

    private static Node fix(Node n) {
        n.size = 1 + size(n.left) + size(n.right);
        return n;
    }
    // endregion node

    // region splitMerge
    /** Splits n into (keys < key, keys >= key). Returns {left, right}. */
    private static Node[] split(Node n, int key) {
        if (n == null) return new Node[] {null, null};
        if (n.key < key) {
            Node[] r = split(n.right, key);
            n.right = r[0];
            return new Node[] {fix(n), r[1]};
        } else {
            Node[] l = split(n.left, key);
            n.left = l[1];
            return new Node[] {l[0], fix(n)};
        }
    }

    /** Merges two treaps where every key in a is smaller than every key in b. */
    private static Node merge(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (a.priority > b.priority) {
            a.right = merge(a.right, b);
            return fix(a);
        } else {
            b.left = merge(a, b.left);
            return fix(b);
        }
    }
    // endregion splitMerge

    // region ops
    public void insert(int key) {
        if (contains(key)) return;
        Node[] parts = split(root, key);
        root = merge(merge(parts[0], new Node(key, rnd.nextInt())), parts[1]);
    }

    public void delete(int key) {
        Node[] a = split(root, key);         // a[1] has keys >= key
        Node[] b = split(a[1], key + 1);     // b[0] has exactly key (if present)
        root = merge(a[0], b[1]);
    }

    /** Remove every key in [lo, hi] in expected O(log n), whatever the range size. */
    public void deleteRange(int lo, int hi) {
        Node[] a = split(root, lo);
        Node[] b = split(a[1], hi + 1);
        root = merge(a[0], b[1]);
    }
    // endregion ops

    public boolean contains(int key) {
        Node cur = root;
        while (cur != null) {
            if (key == cur.key) return true;
            cur = key < cur.key ? cur.left : cur.right;
        }
        return false;
    }

    public int size() {
        return size(root);
    }

    public int height() {
        return height(root);
    }

    private int height(Node n) {
        return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right));
    }

    public List<Integer> keys() {
        List<Integer> out = new ArrayList<>();
        collect(root, out);
        return out;
    }

    private void collect(Node n, List<Integer> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.key);
        collect(n.right, out);
    }

    public boolean isValid() {
        return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean valid(Node n, long lo, long hi) {
        if (n == null) return true;
        if (n.key <= lo || n.key >= hi) return false;
        if (n.left != null && n.left.priority > n.priority) return false;
        if (n.right != null && n.right.priority > n.priority) return false;
        if (n.size != 1 + size(n.left) + size(n.right)) return false;
        return valid(n.left, lo, n.key) && valid(n.right, n.key, hi);
    }
}
