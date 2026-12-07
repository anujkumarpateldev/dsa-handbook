package dsa.trees.specialised;

import java.util.Arrays;

/** LeetCode 315: for each element, count the smaller elements to its right. */
public final class CountSmaller {
    private CountSmaller() {}

    // region countsmaller
    public static int[] countSmaller(int[] nums) {
        // Coordinate compression: map values to ranks 0..m-1 so the Fenwick tree stays small.
        int[] sorted = Arrays.stream(nums).distinct().sorted().toArray();
        FenwickTree seen = new FenwickTree(sorted.length);
        int[] out = new int[nums.length];
        for (int i = nums.length - 1; i >= 0; i--) {   // scan right to left
            int rank = Arrays.binarySearch(sorted, nums[i]);
            out[i] = (int) seen.prefixSum(rank);        // how many seen values have a smaller rank
            seen.add(rank, 1);
        }
        return out;
    }
    // endregion countsmaller
}
