package dsa.trees.heaps;

/** In-place, O(n log n) worst case, not stable. */
public final class HeapSort {
    private HeapSort() {}

    // region sort
    /**
     * Ascending sort with a MAX-heap: build it in O(n), then repeatedly swap the
     * maximum to the end of the array and shrink the heap by one.
     */
    public static void sort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDownMax(a, i, n);
        for (int end = n - 1; end > 0; end--) {
            int t = a[0];
            a[0] = a[end];
            a[end] = t;               // largest remaining goes to its final place
            siftDownMax(a, 0, end);
        }
    }

    private static void siftDownMax(int[] a, int i, int size) {
        int x = a[i];
        while (true) {
            int c = 2 * i + 1;
            if (c >= size) break;
            if (c + 1 < size && a[c + 1] > a[c]) c++;
            if (x >= a[c]) break;
            a[i] = a[c];
            i = c;
        }
        a[i] = x;
    }
    // endregion sort
}
