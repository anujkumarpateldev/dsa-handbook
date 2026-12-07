package dsa.trees.specialised;

import java.util.function.IntBinaryOperator;

/**
 * Bottom-up segment tree over any associative operation with an identity (sum, min, max, gcd).
 * Leaves live at t[n..2n-1]; node i has children 2i and 2i+1. Short and fast: the usual choice in contests.
 */
public final class IterativeSegmentTree {
    // region iterative
    private final int n;
    private final int[] t;
    private final IntBinaryOperator op;
    private final int identity;

    public IterativeSegmentTree(int[] a, IntBinaryOperator op, int identity) {
        n = a.length;
        this.op = op;
        this.identity = identity;
        t = new int[2 * n];
        System.arraycopy(a, 0, t, n, n);
        for (int i = n - 1; i >= 1; i--) t[i] = op.applyAsInt(t[2 * i], t[2 * i + 1]);
    }

    public void set(int i, int value) {
        for (t[i += n] = value; i > 1; i >>= 1) t[i >> 1] = op.applyAsInt(t[i], t[i ^ 1]);
    }

    /** op over a[l..r), half-open. */
    public int query(int l, int r) {
        int left = identity, right = identity;        // keep order for non-commutative ops
        for (l += n, r += n; l < r; l >>= 1, r >>= 1) {
            if ((l & 1) == 1) left = op.applyAsInt(left, t[l++]);
            if ((r & 1) == 1) right = op.applyAsInt(t[--r], right);
        }
        return op.applyAsInt(left, right);
    }
    // endregion iterative
}
