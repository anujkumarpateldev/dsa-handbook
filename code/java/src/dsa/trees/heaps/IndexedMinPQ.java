package dsa.trees.heaps;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Indexed min-priority queue over items 0..capacity-1 (e.g. graph vertices).
 * Besides push/pop it supports decreaseKey(item, key) and contains(item) in
 * O(log n) / O(1), by tracking where each item sits in the heap array.
 * This is what Dijkstra and Prim need.
 */
public class IndexedMinPQ {
    // region fields
    private final int[] heap;     // heap[pos] = item
    private final int[] pos;      // pos[item] = position in heap, or -1
    private final long[] key;     // key[item]
    private int n;
    // endregion fields

    public IndexedMinPQ(int capacity) {
        heap = new int[capacity];
        pos = new int[capacity];
        key = new long[capacity];
        Arrays.fill(pos, -1);
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public boolean contains(int item) {
        return pos[item] != -1;
    }

    public long keyOf(int item) {
        return key[item];
    }

    public void push(int item, long k) {
        if (contains(item)) throw new IllegalArgumentException("already present: " + item);
        key[item] = k;
        heap[n] = item;
        pos[item] = n;
        up(n++);
    }

    // region decreaseKey
    /** Lower an item's key and sift it up. Without `pos` we could not find it in O(1). */
    public void decreaseKey(int item, long k) {
        if (!contains(item)) throw new NoSuchElementException("not present: " + item);
        if (k > key[item]) throw new IllegalArgumentException("key would increase");
        key[item] = k;
        up(pos[item]);
    }
    // endregion decreaseKey

    /** Removes and returns the item with the smallest key. */
    public int pop() {
        if (n == 0) throw new NoSuchElementException();
        int top = heap[0];
        swap(0, --n);
        pos[top] = -1;
        down(0);
        return top;
    }

    private void up(int i) {
        while (i > 0 && key[heap[(i - 1) / 2]] > key[heap[i]]) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    private void down(int i) {
        while (2 * i + 1 < n) {
            int c = 2 * i + 1;
            if (c + 1 < n && key[heap[c + 1]] < key[heap[c]]) c++;
            if (key[heap[i]] <= key[heap[c]]) break;
            swap(i, c);
            i = c;
        }
    }

    private void swap(int i, int j) {
        int t = heap[i];
        heap[i] = heap[j];
        heap[j] = t;
        pos[heap[i]] = i;
        pos[heap[j]] = j;
    }

    // region dijkstra
    /**
     * Single-source shortest paths on a graph with non-negative weights,
     * adjacency given as adj[u] = {v0, w0, v1, w1, ...}. O((V + E) log V).
     */
    public static long[] dijkstra(int[][] adj, int source) {
        int n = adj.length;
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[source] = 0;
        IndexedMinPQ pq = new IndexedMinPQ(n);
        pq.push(source, 0);
        while (!pq.isEmpty()) {
            int u = pq.pop();
            for (int e = 0; e < adj[u].length; e += 2) {
                int v = adj[u][e];
                long nd = dist[u] + adj[u][e + 1];
                if (nd < dist[v]) {
                    dist[v] = nd;
                    if (pq.contains(v)) pq.decreaseKey(v, nd);
                    else pq.push(v, nd);
                }
            }
        }
        return dist;
    }
    // endregion dijkstra
}
