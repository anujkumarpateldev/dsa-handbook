package dsa.trees.specialised;

/**
 * Range add and range sum with two Fenwick trees.
 * Writing a as the prefix sums of a difference array d, prefix(p) = p * sum(d[0..p)) - sum(i * d[i]).
 */
public final class RangeFenwick {
    // region rangefenwick
    private final FenwickTree d, id;
    private final int n;

    public RangeFenwick(int n) {
        this.n = n;
        d = new FenwickTree(n + 1);
        id = new FenwickTree(n + 1);
    }

    private void point(int i, long v) {
        d.add(i, v);
        id.add(i, v * i);
    }

    /** a[l..r] += v. */
    public void add(int l, int r, long v) {
        point(l, v);
        point(r + 1, -v);
    }

    /** a[0] + ... + a[p - 1]. */
    public long prefixSum(int p) { return p * d.prefixSum(p) - id.prefixSum(p); }

    public long rangeSum(int l, int r) { return prefixSum(r + 1) - prefixSum(l); }
    // endregion rangefenwick

    public int size() { return n; }
}
