package dsa.trees.specialised;

import java.util.Arrays;

/**
 * Suffix array by prefix doubling, with Kasai's LCP array.
 * sa[i] is the start of the i-th smallest suffix; lcp[i] is the longest common prefix of
 * suffixes sa[i - 1] and sa[i] (lcp[0] = 0).
 */
public final class SuffixArray {
    // region build
    private final String s;
    private final int[] sa;
    private final int[] lcp;

    public SuffixArray(String s) {
        this.s = s;
        int n = s.length();
        Integer[] order = new Integer[n];
        int[] rank = new int[n], tmp = new int[n];
        for (int i = 0; i < n; i++) { order[i] = i; rank[i] = s.charAt(i); }
        // After round k, suffixes are sorted by their first 2^k characters.
        for (int k = 1; n > 0; k <<= 1) {
            final int len = k;
            final int[] r = rank;
            java.util.Comparator<Integer> byPair = (a, b) -> {
                if (r[a] != r[b]) return Integer.compare(r[a], r[b]);
                int ra = a + len < n ? r[a + len] : -1, rb = b + len < n ? r[b + len] : -1;
                return Integer.compare(ra, rb);
            };
            Arrays.sort(order, byPair);
            tmp[order[0]] = 0;
            for (int i = 1; i < n; i++) tmp[order[i]] = tmp[order[i - 1]] + (byPair.compare(order[i - 1], order[i]) < 0 ? 1 : 0);
            System.arraycopy(tmp, 0, rank, 0, n);
            if (rank[order[n - 1]] == n - 1) break;   // all ranks distinct: fully sorted
        }
        sa = new int[n];
        for (int i = 0; i < n; i++) sa[i] = order[i];
        lcp = kasai(s, sa);
    }
    // endregion build

    // region kasai
    /** O(n): walking suffixes in text order, the LCP drops by at most 1 each step. */
    static int[] kasai(String s, int[] sa) {
        int n = s.length();
        int[] rank = new int[n], lcp = new int[n];
        for (int i = 0; i < n; i++) rank[sa[i]] = i;
        int h = 0;
        for (int i = 0; i < n; i++) {
            if (rank[i] == 0) { h = 0; continue; }
            int j = sa[rank[i] - 1];                  // the suffix just before i in sorted order
            while (i + h < n && j + h < n && s.charAt(i + h) == s.charAt(j + h)) h++;
            lcp[rank[i]] = h;
            if (h > 0) h--;
        }
        return lcp;
    }
    // endregion kasai

    // region search
    /** Number of occurrences of p in s: the suffixes starting with p form one block. O(m log n). */
    public int count(String p) {
        return upper(p) - lower(p);
    }

    private int lower(String p) {                     // first suffix >= p
        int lo = 0, hi = sa.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (compare(sa[mid], p) < 0) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    private int upper(String p) {                     // first suffix that is > p and does not start with p
        int lo = 0, hi = sa.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (compare(sa[mid], p) <= 0) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /** Compares the suffix at i, cut to p's length, with p. */
    private int compare(int i, String p) {
        int m = Math.min(p.length(), s.length() - i);
        for (int k = 0; k < m; k++) {
            int d = s.charAt(i + k) - p.charAt(k);
            if (d != 0) return d;
        }
        return m == p.length() ? 0 : -1;              // a shorter suffix sorts before p
    }
    // endregion search

    // region repeated
    /** LeetCode 1044: the longest substring that occurs at least twice: the largest LCP value. */
    public String longestRepeated() {
        int best = 0, at = 0;
        for (int i = 1; i < lcp.length; i++) if (lcp[i] > best) { best = lcp[i]; at = sa[i]; }
        return s.substring(at, at + best);
    }

    /** Number of distinct non-empty substrings: all prefixes of all suffixes, minus the shared ones. */
    public long distinctSubstrings() {
        long n = s.length(), total = n * (n + 1) / 2;
        for (int v : lcp) total -= v;
        return total;
    }
    // endregion repeated

    public int[] sa() { return sa.clone(); }

    public int[] lcp() { return lcp.clone(); }
}
