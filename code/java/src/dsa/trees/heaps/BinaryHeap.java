package dsa.trees.heaps;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Array-based binary min-heap of ints. Heap order: every parent <= its children.
 * Shape: always a complete tree, stored in an array with no gaps (Module 1):
 *   children of i at 2i+1 and 2i+2, parent at (i-1)/2.
 */
public class BinaryHeap {
    // region fields
    private int[] a;
    private int n;

    public BinaryHeap() {
        a = new int[8];
    }
    // endregion fields

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    // region peek
    public int peek() {
        if (n == 0) throw new NoSuchElementException();
        return a[0];
    }
    // endregion peek

    // region push
    /** Add at the end (keeps the shape), then sift up (restores the order). O(log n). */
    public void push(int x) {
        if (n == a.length) a = Arrays.copyOf(a, 2 * n);
        a[n] = x;
        siftUp(n++);
    }

    private void siftUp(int i) {
        int x = a[i];
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a[p] <= x) break;
            a[i] = a[p];          // move the parent down instead of swapping: half the writes
            i = p;
        }
        a[i] = x;
    }
    // endregion push

    // region pop
    /** Remove the root, move the last element to the root (keeps the shape), then sift down. */
    public int pop() {
        if (n == 0) throw new NoSuchElementException();
        int top = a[0];
        a[0] = a[--n];
        if (n > 0) siftDown(a, 0, n);
        return top;
    }

    /** Sift a[i] down within a[0..size). Shared with heapify and heapsort. */
    static void siftDown(int[] a, int i, int size) {
        int x = a[i];
        while (true) {
            int c = 2 * i + 1;                         // left child
            if (c >= size) break;
            if (c + 1 < size && a[c + 1] < a[c]) c++;  // pick the smaller child
            if (x <= a[c]) break;
            a[i] = a[c];
            i = c;
        }
        a[i] = x;
    }
    // endregion pop

    // region heapify
    /**
     * Build a heap from an arbitrary array in O(n): sift down every internal
     * node, from the last one (index n/2 - 1) back to the root.
     */
    public static BinaryHeap heapify(int[] values) {
        BinaryHeap h = new BinaryHeap();
        h.a = Arrays.copyOf(values, Math.max(8, values.length));
        h.n = values.length;
        for (int i = h.n / 2 - 1; i >= 0; i--) siftDown(h.a, i, h.n);
        return h;
    }
    // endregion heapify

    /** Checks heap order over the whole array. */
    public boolean isValid() {
        for (int i = 1; i < n; i++) if (a[(i - 1) / 2] > a[i]) return false;
        return true;
    }

    public int[] toArray() {
        return Arrays.copyOf(a, n);
    }
}
