package dsa.trees.foundations;

import java.math.BigInteger;

/**
 * Closed-form counting results from the "Height and node math" lesson,
 * written as code so they can be checked against brute force in the tests.
 */
public final class TreeMath {
    private TreeMath() {}

    /** Max nodes in a binary tree of height h (edges): 2^(h+1) - 1. */
    public static long maxNodes(int h) {
        return (1L << (h + 1)) - 1;
    }

    /** Max nodes on level d (root is level 0): 2^d. */
    public static long maxNodesAtLevel(int d) {
        return 1L << d;
    }

    /** Minimum possible height of a binary tree with n >= 1 nodes: floor(log2 n). */
    public static int minHeight(int n) {
        if (n < 1) throw new IllegalArgumentException("n must be >= 1");
        return 31 - Integer.numberOfLeadingZeros(n);
    }

    /** Max nodes in a k-ary tree of height h: (k^(h+1) - 1) / (k - 1). */
    public static long maxNodesKary(int k, int h) {
        if (k == 1) return h + 1;
        long p = 1;
        for (int i = 0; i <= h; i++) p *= k;
        return (p - 1) / (k - 1);
    }

    /** Leaves in a full binary tree with i internal nodes: i + 1. */
    public static int leavesInFullTree(int internal) {
        return internal + 1;
    }

    // region catalan
    /**
     * Number of structurally distinct binary trees with n nodes: the Catalan number
     * C(n) = (2n)! / ((n+1)! n!) = binom(2n, n) / (n + 1).
     */
    public static BigInteger catalan(int n) {
        BigInteger c = BigInteger.ONE;
        for (int i = 0; i < n; i++) {
            // C(i+1) = C(i) * 2(2i+1) / (i+2)
            c = c.multiply(BigInteger.valueOf(2L * (2 * i + 1))).divide(BigInteger.valueOf(i + 2));
        }
        return c;
    }

    /** Same count by the recurrence C(n) = sum C(i) * C(n-1-i): pick a root, split the rest. O(n^2). */
    public static long catalanDp(int n) {
        long[] c = new long[n + 1];
        c[0] = 1;
        for (int m = 1; m <= n; m++)
            for (int i = 0; i < m; i++) c[m] += c[i] * c[m - 1 - i];
        return c[n];
    }
    // endregion catalan

    /** Number of distinct labelled trees on n vertices (Cayley's formula): n^(n-2). */
    public static BigInteger cayley(int n) {
        if (n <= 2) return BigInteger.ONE;
        return BigInteger.valueOf(n).pow(n - 2);
    }
}
