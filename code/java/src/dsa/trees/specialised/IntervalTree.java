package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Interval tree as an augmented BST (CLRS 14.3): a treap ordered by (lo, hi), where every node also
 * stores the largest hi in its subtree. Intervals are closed: [lo, hi].
 */
public final class IntervalTree {
    // region node
    public record Interval(int lo, int hi) {
        public Interval {
            if (lo > hi) throw new IllegalArgumentException(lo + " > " + hi);
        }
        public boolean overlaps(int qlo, int qhi) { return lo <= qhi && qlo <= hi; }
    }

    private static final class Node {
        final Interval iv;
        final int priority;
        int max;                                      // largest hi anywhere in this subtree
        Node left, right;
        Node(Interval iv, int priority) { this.iv = iv; this.priority = priority; this.max = iv.hi(); }
    }

    private static void pull(Node x) {
        x.max = x.iv.hi();
        if (x.left != null) x.max = Math.max(x.max, x.left.max);
        if (x.right != null) x.max = Math.max(x.max, x.right.max);
    }
    // endregion node

    private final Random rnd;
    private Node root;
    private int size;
    /** Nodes examined by the last query, to show the pruning at work. */
    public int lastVisited;

    public IntervalTree() { this(new Random(7)); }

    public IntervalTree(Random rnd) { this.rnd = rnd; }

    private static int cmp(Interval a, Interval b) {
        return a.lo() != b.lo() ? Integer.compare(a.lo(), b.lo()) : Integer.compare(a.hi(), b.hi());
    }

    // Treap split and merge keep the tree balanced in expectation; pull() keeps max correct.
    private Node[] split(Node x, Interval key) {     // left: < key, right: >= key
        if (x == null) return new Node[2];
        if (cmp(x.iv, key) < 0) {
            Node[] p = split(x.right, key);
            x.right = p[0];
            pull(x);
            return new Node[] {x, p[1]};
        }
        Node[] p = split(x.left, key);
        x.left = p[1];
        pull(x);
        return new Node[] {p[0], x};
    }

    private Node merge(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (a.priority > b.priority) { a.right = merge(a.right, b); pull(a); return a; }
        b.left = merge(a, b.left);
        pull(b);
        return b;
    }

    public void insert(int lo, int hi) {
        Interval iv = new Interval(lo, hi);
        Node[] p = split(root, iv);
        root = merge(merge(p[0], new Node(iv, rnd.nextInt())), p[1]);
        size++;
    }

    /** Removes one copy of [lo, hi]. */
    public boolean remove(int lo, int hi) {
        Interval iv = new Interval(lo, hi);
        Node[] p = split(root, iv);                   // p[1] starts with iv if present
        Node[] q = split(p[1], new Interval(lo, hi == Integer.MAX_VALUE ? hi : hi + 1));
        boolean found = q[0] != null;
        if (found) { q[0] = merge(q[0].left, q[0].right); size--; }
        root = merge(p[0], merge(q[0], q[1]));
        return found;
    }

    // region any
    /** Some stored interval overlapping [qlo, qhi], or null. O(log n) expected (CLRS INTERVAL-SEARCH). */
    public Interval anyOverlap(int qlo, int qhi) {
        Node x = root;
        lastVisited = 0;
        while (x != null) {
            lastVisited++;
            if (x.iv.overlaps(qlo, qhi)) return x.iv;
            // If the left subtree reaches qlo it either holds an overlap, or nothing to the right can.
            if (x.left != null && x.left.max >= qlo) x = x.left;
            else x = x.right;
        }
        return null;
    }
    // endregion any

    // region all
    /** Every stored interval overlapping [qlo, qhi], sorted by lo. O(k log n) expected for k answers. */
    public List<Interval> allOverlapping(int qlo, int qhi) {
        List<Interval> out = new ArrayList<>();
        lastVisited = 0;
        collect(root, qlo, qhi, out);
        return out;
    }

    private void collect(Node x, int qlo, int qhi, List<Interval> out) {
        if (x == null || x.max < qlo) return;         // everything here ends before the query starts
        lastVisited++;
        collect(x.left, qlo, qhi, out);
        if (x.iv.overlaps(qlo, qhi)) out.add(x.iv);
        if (x.iv.lo() > qhi) return;                  // everything to the right starts after the query
        collect(x.right, qlo, qhi, out);
    }
    // endregion all

    public int size() { return size; }

    public boolean isValid() { return check(root) != Integer.MIN_VALUE - 1L; }

    private long check(Node x) {
        if (x == null) return Integer.MIN_VALUE;
        long l = check(x.left), r = check(x.right);
        if (l == Integer.MIN_VALUE - 1L || r == Integer.MIN_VALUE - 1L) return Integer.MIN_VALUE - 1L;
        long m = Math.max(x.iv.hi(), Math.max(l, r));
        if (m != x.max) return Integer.MIN_VALUE - 1L;
        if (x.left != null && cmp(x.left.iv, x.iv) > 0) return Integer.MIN_VALUE - 1L;
        if (x.right != null && cmp(x.right.iv, x.iv) < 0) return Integer.MIN_VALUE - 1L;
        return m;
    }
}
