package dsa.basics;

import static dsa.testing.Check.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class BasicsTest {
    public static void main(String[] args) {
        loops();
        recurrences();
        recursion();
        problems();
        growth();
        System.out.println("BasicsTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static long log2(long n) {
        return 63 - Long.numberOfLeadingZeros(n);
    }

    static void loops() {
        for (int n : new int[] {1, 2, 3, 7, 8, 100, 1000, 1024}) {
            eq((long) n, LoopCounts.single(n), "single " + n);
            eq((long) n * n, LoopCounts.nested(n), "nested " + n);
            eq((long) n * (n - 1) / 2, LoopCounts.triangular(n), "triangular " + n);
            eq(log2(n), LoopCounts.halving(n), "halving " + n);
            eq(n * log2(n), LoopCounts.linearithmic(n), "linearithmic " + n);
            eq((long) Math.sqrt(n), LoopCounts.squareRoot(n), "sqrt " + n);
            long s = LoopCounts.shrinking(n);
            isTrue(s >= n && s < 2L * n, "shrinking stays below 2n for " + n);
            double h = LoopCounts.harmonic(n);
            isTrue(h <= n * (Math.log(n) + 1) && h >= n * Math.log(n) - n, "harmonic is about n ln n for " + n);
        }
        // Figures quoted in the lesson.
        eq(499_500L, LoopCounts.triangular(1000), "triangular 1000");
        eq(1_994L, LoopCounts.shrinking(1000), "shrinking 1000");
        eq(7_069L, LoopCounts.harmonic(1000), "harmonic 1000");
    }

    static void recurrences() {
        for (int k = 0; k <= 12; k++) {
            long n = 1L << k;
            eq((long) k + 1, Recurrences.halve(n), "halve " + n);
            eq(2 * n - 1, Recurrences.halvePlusLinear(n), "halvePlusLinear " + n);
            eq(2 * n - 1, Recurrences.twoHalves(n), "twoHalves " + n);
            eq(n * k + n, Recurrences.twoHalvesPlusLinear(n), "twoHalvesPlusLinear " + n);
            eq(3 * (long) Math.pow(3, k) - 2 * n, Recurrences.threeHalvesPlusLinear(n), "threeHalves " + n);
        }
        for (long n = 1; n <= 20; n++) {
            eq(n, Recurrences.minusOne(n), "minusOne " + n);
            eq(n * (n + 1) / 2, Recurrences.minusOnePlusLinear(n), "minusOnePlusLinear " + n);
            eq((1L << n) - 1, Recurrences.twoMinusOne(n), "twoMinusOne " + n);
        }
    }

    static void recursion() {
        eq(1L, Recursion.factorial(0), "0!");
        eq(120L, Recursion.factorial(5), "5!");
        throwsAny(() -> Recursion.factorial(-1), "negative factorial");
        int[] a = {3, 1, 4, 1, 5};
        eq(14L, Recursion.sum(a, 0), "sum");
        eq(14L, Recursion.sumIterative(a), "sum iterative");
        int[] sorted = {1, 3, 5, 7, 9, 11};
        for (int i = 0; i < sorted.length; i++)
            eq(i, Recursion.binarySearch(sorted, sorted[i], 0, sorted.length - 1), "binary search hit");
        eq(-1, Recursion.binarySearch(sorted, 4, 0, sorted.length - 1), "binary search miss");
        eq(-1, Recursion.binarySearch(new int[0], 4, 0, -1), "binary search empty");
        eq(1024.0, Recursion.power(2, 10), "2^10");
        eq(243.0, Recursion.power(3, 5), "3^5");
        eq(1.0, Recursion.power(7, 0), "7^0");
        for (int n = 0; n <= 20; n++) {
            long f = Recursion.fibIterative(n);
            eq(f, Recursion.fibNaive(n), "fib naive " + n);
            eq(f, Recursion.fibMemo(n, new long[n + 1]), "fib memo " + n);
            eq(2 * Recursion.fibIterative(n + 1) - 1, Recursion.fibCalls(n), "fib calls " + n);
            eq((1L << n) - 1, Recursion.hanoi(n, 'A', 'C', 'B'), "hanoi " + n);
        }
        eq(9L, Recursion.fibCalls(4), "fib(4) makes 9 calls");
        eq(12_586_269_025L, Recursion.fibIterative(50), "fib 50");
        eq(List.of(List.of(), List.of(2), List.of(1), List.of(1, 2)), Recursion.subsets(new int[] {1, 2}), "subsets order");
        eq(1024, new HashSet<>(Recursion.subsets(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9})).size(), "2^10 subsets");
    }

    static void problems() {
        Random rnd = new Random(7);
        for (int t = 0; t < 300; t++) {
            int[] a = rnd.ints(1 + rnd.nextInt(12), -10, 11).toArray();
            boolean dup = ProblemExamples.hasDuplicateBrute(a);
            eq(dup, ProblemExamples.hasDuplicateSort(a), "duplicate sort");
            eq(dup, ProblemExamples.hasDuplicateSet(a), "duplicate set");
            int best = ProblemExamples.maxSubArrayCubic(a);
            eq(best, ProblemExamples.maxSubArrayQuadratic(a), "max subarray quadratic");
            eq(best, ProblemExamples.maxSubArrayKadane(a), "max subarray kadane");
            int[] expected = a.clone();
            Arrays.sort(expected);
            ProblemExamples.mergeSort(a, new int[a.length], 0, a.length);
            isTrue(Arrays.equals(expected, a), "merge sort");
        }
        eq(6, ProblemExamples.maxSubArrayKadane(new int[] {-2, 1, -3, 4, -1, 2, 1, -5, 4}), "LeetCode 53 sample");
        eq(3, ProblemExamples.longestUniqueSubstring("abcabcbb"), "LeetCode 3 sample 1");
        eq(1, ProblemExamples.longestUniqueSubstring("bbbbb"), "LeetCode 3 sample 2");
        eq(3, ProblemExamples.longestUniqueSubstring("pwwkew"), "LeetCode 3 sample 3");
        eq(0, ProblemExamples.longestUniqueSubstring(""), "LeetCode 3 empty");
        eq(4, ProblemExamples.minEatingSpeed(new int[] {3, 6, 7, 11}, 8), "LeetCode 875 sample 1");
        eq(30, ProblemExamples.minEatingSpeed(new int[] {30, 11, 23, 4, 20}, 5), "LeetCode 875 sample 2");
        eq(23, ProblemExamples.minEatingSpeed(new int[] {30, 11, 23, 4, 20}, 6), "LeetCode 875 sample 3");
    }

    static void growth() {
        for (int n = 1; n <= 2000; n++) {
            isTrue(ProblemExamples.copiesWhenDoubling(n) < 2L * n, "doubling copies fewer than 2n for " + n);
            eq((long) n * (n - 1) / 2, ProblemExamples.copiesWhenGrowingByOne(n), "growing by one " + n);
        }
        eq(1_023L, ProblemExamples.copiesWhenDoubling(1000), "doubling 1000");
        eq(499_500L, ProblemExamples.copiesWhenGrowingByOne(1000), "by one 1000");
    }
}
