package dsa.basics;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Solutions analysed in the "Worked examples from real problems" lesson. */
public final class ProblemExamples {
    private ProblemExamples() {}

    // region duplicateBrute
    /** LeetCode 217, compare every pair. Time O(n^2), space O(1). */
    static boolean hasDuplicateBrute(int[] a) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                if (a[i] == a[j]) return true;
        return false;
    }
    // endregion duplicateBrute

    // region duplicateSort
    /** Sort, then equal values are neighbours. Time O(n log n), space O(n) for the copy. */
    static boolean hasDuplicateSort(int[] a) {
        int[] b = a.clone();
        Arrays.sort(b);
        for (int i = 1; i < b.length; i++)
            if (b[i] == b[i - 1]) return true;
        return false;
    }
    // endregion duplicateSort

    // region duplicateSet
    /** Remember what was seen. Time O(n) expected, space O(n). */
    static boolean hasDuplicateSet(int[] a) {
        Set<Integer> seen = new HashSet<>();
        for (int x : a)
            if (!seen.add(x)) return true;
        return false;
    }
    // endregion duplicateSet

    // region maxSubArrayCubic
    /** LeetCode 53, add up every subarray from scratch. Time O(n^3). */
    static int maxSubArrayCubic(int[] a) {
        int best = a[0];
        for (int i = 0; i < a.length; i++)
            for (int j = i; j < a.length; j++) {
                int sum = 0;
                for (int k = i; k <= j; k++) sum += a[k];
                best = Math.max(best, sum);
            }
        return best;
    }
    // endregion maxSubArrayCubic

    // region maxSubArrayQuadratic
    /** Extend the previous sum instead of recomputing it. Time O(n^2). */
    static int maxSubArrayQuadratic(int[] a) {
        int best = a[0];
        for (int i = 0; i < a.length; i++) {
            int sum = 0;
            for (int j = i; j < a.length; j++) {
                sum += a[j];
                best = Math.max(best, sum);
            }
        }
        return best;
    }
    // endregion maxSubArrayQuadratic

    // region maxSubArrayKadane
    /** Kadane: best sum ending here either extends the last one or starts again. Time O(n). */
    static int maxSubArrayKadane(int[] a) {
        int best = a[0], endingHere = a[0];
        for (int i = 1; i < a.length; i++) {
            endingHere = Math.max(a[i], endingHere + a[i]);
            best = Math.max(best, endingHere);
        }
        return best;
    }
    // endregion maxSubArrayKadane

    // region longestUnique
    /** LeetCode 3. Both ends of the window only move right, so at most 2n moves in total. */
    static int longestUniqueSubstring(String s) {
        Set<Character> window = new HashSet<>();
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            while (window.contains(s.charAt(right))) window.remove(s.charAt(left++));
            window.add(s.charAt(right));
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
    // endregion longestUnique

    // region mergeSort
    /** LeetCode 912. Sorts a[lo..hi) using tmp as scratch space. */
    static void mergeSort(int[] a, int[] tmp, int lo, int hi) {
        if (hi - lo < 2) return;
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, tmp, lo, mid);        // T(n/2)
        mergeSort(a, tmp, mid, hi);        // T(n/2)
        int i = lo, j = mid;               // merge: O(n)
        for (int k = lo; k < hi; k++)
            tmp[k] = j == hi || (i < mid && a[i] <= a[j]) ? a[i++] : a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo);
    }
    // endregion mergeSort

    // region koko
    /** LeetCode 875. Binary search on the answer: log(max pile) checks of O(n) each. */
    static int minEatingSpeed(int[] piles, int hours) {
        int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
        while (lo < hi) {
            int speed = lo + (hi - lo) / 2;
            long needed = 0;
            for (int p : piles) needed += (p + (long) speed - 1) / speed;   // round up
            if (needed <= hours) hi = speed;
            else lo = speed + 1;
        }
        return lo;
    }
    // endregion koko

    // region copies
    /** Elements copied while appending n items to an array that doubles when full (from capacity 1). */
    static long copiesWhenDoubling(int n) {
        long copies = 0;
        int capacity = 1;
        for (int size = 0; size < n; size++)
            if (size == capacity) {
                copies += size;
                capacity *= 2;
            }
        return copies;
    }

    /** The same, but growing by one slot each time. */
    static long copiesWhenGrowingByOne(int n) {
        long copies = 0;
        int capacity = 1;
        for (int size = 0; size < n; size++)
            if (size == capacity) {
                copies += size;
                capacity++;
            }
        return copies;
    }
    // endregion copies
}
