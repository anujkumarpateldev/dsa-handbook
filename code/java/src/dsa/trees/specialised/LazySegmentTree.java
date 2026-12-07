package dsa.trees.specialised;

/**
 * Segment tree with lazy propagation: add a value to every element of a range, and ask for
 * range sums, both in O(log n). A pending add is stored on a node and pushed to its children
 * only when a later operation needs to go below it.
 */
public final class LazySegmentTree {
    // region lazy
    private final int n;
    private final long[] sum;
    private final long[] pending;                     // add still owed to every element below v

    public LazySegmentTree(int n) {
        this.n = n;
        sum = new long[4 * Math.max(1, n)];
        pending = new long[4 * Math.max(1, n)];
    }

    private void apply(int v, int lo, int hi, long add) {
        sum[v] += add * (hi - lo + 1);
        pending[v] += add;
    }

    private void push(int v, int lo, int hi) {
        if (pending[v] == 0) return;
        int mid = (lo + hi) >>> 1;
        apply(2 * v, lo, mid, pending[v]);
        apply(2 * v + 1, mid + 1, hi, pending[v]);
        pending[v] = 0;
    }

    /** a[l..r] += add. */
    public void add(int l, int r, long add) { add(1, 0, n - 1, l, r, add); }

    private void add(int v, int lo, int hi, int l, int r, long add) {
        if (r < lo || hi < l) return;
        if (l <= lo && hi <= r) { apply(v, lo, hi, add); return; }   // stop here, owe the children
        push(v, lo, hi);
        int mid = (lo + hi) >>> 1;
        add(2 * v, lo, mid, l, r, add);
        add(2 * v + 1, mid + 1, hi, l, r, add);
        sum[v] = sum[2 * v] + sum[2 * v + 1];
    }

    /** Sum of a[l..r]. */
    public long query(int l, int r) { return query(1, 0, n - 1, l, r); }

    private long query(int v, int lo, int hi, int l, int r) {
        if (r < lo || hi < l) return 0;
        if (l <= lo && hi <= r) return sum[v];
        push(v, lo, hi);
        int mid = (lo + hi) >>> 1;
        return query(2 * v, lo, mid, l, r) + query(2 * v + 1, mid + 1, hi, l, r);
    }
    // endregion lazy
}
