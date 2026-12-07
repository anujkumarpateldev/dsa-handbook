package dsa.trees.heaps;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * d-ary min-heap: each node has up to d children at d*i+1 .. d*i+d.
 * Height is log_d n, so push (sift up) is cheaper; pop (sift down) compares
 * up to d children per level. Counts comparisons for the lesson's experiment.
 */
public class DaryHeap {
    // region dary
    private final int d;
    private int[] a = new int[16];
    private int n;
    public long comparisons;

    public DaryHeap(int d) {
        if (d < 2) throw new IllegalArgumentException("d >= 2");
        this.d = d;
    }

    public void push(int x) {
        if (n == a.length) a = Arrays.copyOf(a, 2 * n);
        int i = n++;
        while (i > 0) {
            int p = (i - 1) / d;
            comparisons++;
            if (a[p] <= x) break;
            a[i] = a[p];
            i = p;
        }
        a[i] = x;
    }

    public int pop() {
        if (n == 0) throw new NoSuchElementException();
        int top = a[0], x = a[--n], i = 0;
        while (true) {
            int first = d * i + 1;
            if (first >= n) break;
            int best = first;
            for (int c = first + 1; c < Math.min(first + d, n); c++) {
                comparisons++;
                if (a[c] < a[best]) best = c;
            }
            comparisons++;
            if (x <= a[best]) break;
            a[i] = a[best];
            i = best;
        }
        if (n > 0) a[i] = x;
        return top;
    }
    // endregion dary

    public int size() {
        return n;
    }
}
