package dsa.trees.specialised;

/**
 * Recursive segment tree for range sums with point assignment.
 * Node v covers a[lo..hi]; its children cover the two halves. Stored in an array of size 4n.
 */
public final class SegmentTree {
    // region build
    private final int n;
    private final long[] sum;

    public SegmentTree(long[] a) {
        n = a.length;
        sum = new long[4 * Math.max(1, n)];
        if (n > 0) build(a, 1, 0, n - 1);
    }

    private void build(long[] a, int v, int lo, int hi) {
        if (lo == hi) { sum[v] = a[lo]; return; }
        int mid = (lo + hi) >>> 1;
        build(a, 2 * v, lo, mid);
        build(a, 2 * v + 1, mid + 1, hi);
        sum[v] = sum[2 * v] + sum[2 * v + 1];
    }
    // endregion build

    // region query
    /** Sum of a[l..r], inclusive. O(log n): at most 4 nodes are visited per level. */
    public long query(int l, int r) {
        if (l < 0 || r >= n || l > r) throw new IndexOutOfBoundsException(l + ".." + r);
        return query(1, 0, n - 1, l, r);
    }

    private long query(int v, int lo, int hi, int l, int r) {
        if (r < lo || hi < l) return 0;               // no overlap
        if (l <= lo && hi <= r) return sum[v];        // node lies fully inside the query
        int mid = (lo + hi) >>> 1;                    // partial overlap: ask both children
        return query(2 * v, lo, mid, l, r) + query(2 * v + 1, mid + 1, hi, l, r);
    }
    // endregion query

    // region update
    /** a[i] = value. O(log n): fixes the sums on the root-to-leaf path. */
    public void set(int i, long value) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException(i);
        set(1, 0, n - 1, i, value);
    }

    private void set(int v, int lo, int hi, int i, long value) {
        if (lo == hi) { sum[v] = value; return; }
        int mid = (lo + hi) >>> 1;
        if (i <= mid) set(2 * v, lo, mid, i, value);
        else set(2 * v + 1, mid + 1, hi, i, value);
        sum[v] = sum[2 * v] + sum[2 * v + 1];
    }
    // endregion update

    public int size() { return n; }
}
