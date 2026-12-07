package dsa.trees.specialised;

/**
 * Fenwick tree (binary indexed tree) for prefix sums. Internally 1-indexed:
 * tree[i] holds the sum of a[i - lowbit(i) + 1 .. i], where lowbit(i) = i & -i.
 * The public API is 0-indexed.
 */
public final class FenwickTree {
    // region fenwick
    private final long[] tree;

    public FenwickTree(int n) { tree = new long[n + 1]; }

    /** O(n) build: each node pushes its total to the one node that covers it next. */
    public FenwickTree(long[] a) {
        this(a.length);
        for (int i = 1; i <= a.length; i++) {
            tree[i] += a[i - 1];
            int parent = i + (i & -i);
            if (parent <= a.length) tree[parent] += tree[i];
        }
    }

    /** a[i] += delta. Climb to every node whose range contains i. */
    public void add(int i, long delta) {
        for (i++; i < tree.length; i += i & -i) tree[i] += delta;
    }

    /** a[0] + ... + a[i - 1]. Strip the lowest set bit until nothing is left. */
    public long prefixSum(int i) {
        long s = 0;
        for (; i > 0; i -= i & -i) s += tree[i];
        return s;
    }

    /** a[l] + ... + a[r], inclusive. */
    public long rangeSum(int l, int r) { return prefixSum(r + 1) - prefixSum(l); }
    // endregion fenwick

    // region lowerbound
    /**
     * Smallest i such that a[0] + ... + a[i] >= target, assuming all a[i] >= 0;
     * returns size() if no prefix reaches it. Binary lifting: O(log n), no binary search over prefixSum.
     */
    public int lowerBound(long target) {
        int pos = 0;
        for (int step = Integer.highestOneBit(tree.length - 1); step > 0; step >>= 1) {
            int next = pos + step;
            if (next < tree.length && tree[next] < target) {
                pos = next;
                target -= tree[next];
            }
        }
        return pos;                                   // pos is 1-indexed "last below", so 0-indexed answer
    }
    // endregion lowerbound

    public int size() { return tree.length - 1; }
}
