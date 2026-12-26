package dsa.basics;

import java.util.ArrayList;
import java.util.List;

/** Examples from the "Recursive programming" lesson. */
public final class Recursion {
    private Recursion() {}

    // region factorial
    static long factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("n must be >= 0");
        if (n <= 1) return 1;              // base case: the answer is known
        return n * factorial(n - 1);       // smaller input, then combine
    }
    // endregion factorial

    // region sum
    /** Sum of a[i..]. Time O(n), and O(n) stack because no frame can finish early. */
    static long sum(int[] a, int i) {
        if (i == a.length) return 0;
        return a[i] + sum(a, i + 1);
    }

    /** The same work as a loop. Time O(n), space O(1). */
    static long sumIterative(int[] a) {
        long total = 0;
        for (int x : a) total += x;
        return total;
    }
    // endregion sum

    // region binarySearch
    /** Index of target in the sorted range a[lo..hi], or -1. */
    static int binarySearch(int[] a, int target, int lo, int hi) {
        if (lo > hi) return -1;            // empty range
        int mid = lo + (hi - lo) / 2;      // O(1) work
        if (a[mid] == target) return mid;
        if (a[mid] < target)               // then search only one half
            return binarySearch(a, target, mid + 1, hi);
        return binarySearch(a, target, lo, mid - 1);
    }
    // endregion binarySearch

    // region power
    /** x^n for n >= 0 by squaring: x^n = (x^(n/2))^2, times x when n is odd. */
    static double power(double x, int n) {
        if (n == 0) return 1;
        double half = power(x, n / 2);     // one call, result used twice
        return n % 2 == 0 ? half * half : half * half * x;
    }
    // endregion power

    // region fibNaive
    static long fibNaive(int n) {
        if (n < 2) return n;
        return fibNaive(n - 1) + fibNaive(n - 2);
    }

    /** How many calls fibNaive(n) makes, including itself. */
    static long fibCalls(int n) {
        if (n < 2) return 1;
        return 1 + fibCalls(n - 1) + fibCalls(n - 2);
    }
    // endregion fibNaive

    // region fibMemo
    /** Each n is computed once and then looked up. Time O(n), space O(n). */
    static long fibMemo(int n, long[] memo) {
        if (n < 2) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    /** Only the last two values are ever needed. Time O(n), space O(1). */
    static long fibIterative(int n) {
        long prev = 0, cur = 1;
        for (int i = 0; i < n; i++) {
            long next = prev + cur;
            prev = cur;
            cur = next;
        }
        return prev;
    }
    // endregion fibMemo

    // region hanoi
    /** Moves n discs between pegs and returns the number of moves: 2^n - 1. */
    static long hanoi(int n, char from, char to, char spare) {
        if (n == 0) return 0;
        long moves = hanoi(n - 1, from, spare, to);    // clear the way
        moves++;                                       // move the largest disc
        return moves + hanoi(n - 1, spare, to, from);  // put the rest back on top
    }
    // endregion hanoi

    // region subsets
    /** LeetCode 78. At each index choose: leave a[i] out, or put it in. */
    static List<List<Integer>> subsets(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        subsets(a, 0, new ArrayList<>(), out);
        return out;
    }

    private static void subsets(int[] a, int i, List<Integer> chosen, List<List<Integer>> out) {
        if (i == a.length) {
            out.add(new ArrayList<>(chosen));      // copying costs up to n
            return;
        }
        subsets(a, i + 1, chosen, out);            // without a[i]
        chosen.add(a[i]);
        subsets(a, i + 1, chosen, out);            // with a[i]
        chosen.remove(chosen.size() - 1);          // undo before returning
    }
    // endregion subsets
}
