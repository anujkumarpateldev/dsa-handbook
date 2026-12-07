package dsa.trees.heaps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** The priority-queue patterns that cover most heap interview problems. */
public final class HeapPatterns {
    private HeapPatterns() {}

    // region kthLargest
    /**
     * LeetCode 215. Keep a MIN-heap of the k largest seen so far; its root is the
     * k-th largest. O(n log k) time, O(k) space: works on a stream too.
     */
    public static int kthLargest(int[] a, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int x : a) {
            heap.offer(x);
            if (heap.size() > k) heap.poll();   // drop the smallest of the k + 1
        }
        return heap.peek();
    }
    // endregion kthLargest

    // region topKFrequent
    /** LeetCode 347: count, then top-k by count with a size-k min-heap. O(n log k). */
    public static List<Integer> topKFrequent(int[] a, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int x : a) count.merge(x, 1, Integer::sum);
        PriorityQueue<Map.Entry<Integer, Integer>> heap =
                new PriorityQueue<>((p, q) -> Integer.compare(p.getValue(), q.getValue()));
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            heap.offer(e);
            if (heap.size() > k) heap.poll();
        }
        List<Integer> out = new ArrayList<>();
        while (!heap.isEmpty()) out.add(heap.poll().getKey());
        Collections.reverse(out);                 // most frequent first
        return out;
    }
    // endregion topKFrequent

    // region mergeK
    /**
     * LeetCode 23 (on arrays): k-way merge. The heap holds one cursor per list,
     * ordered by the value under the cursor. O(N log k) for N total elements.
     */
    public static int[] mergeKSorted(int[][] lists) {
        PriorityQueue<int[]> heap = new PriorityQueue<>((p, q) -> Integer.compare(p[0], q[0])); // {value, list, index}
        int total = 0;
        for (int i = 0; i < lists.length; i++) {
            total += lists[i].length;
            if (lists[i].length > 0) heap.offer(new int[] {lists[i][0], i, 0});
        }
        int[] out = new int[total];
        int w = 0;
        while (!heap.isEmpty()) {
            int[] top = heap.poll();
            out[w++] = top[0];
            int list = top[1], next = top[2] + 1;
            if (next < lists[list].length) heap.offer(new int[] {lists[list][next], list, next});
        }
        return out;
    }
    // endregion mergeK

    // region median
    /**
     * LeetCode 295: two heaps. `low` is a max-heap of the smaller half, `high`
     * a min-heap of the larger half; low may hold one extra element.
     * addNum O(log n), findMedian O(1).
     */
    public static final class MedianFinder {
        private final PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());
        private final PriorityQueue<Integer> high = new PriorityQueue<>();

        public void addNum(int x) {
            low.offer(x);
            high.offer(low.poll());               // largest of the low half moves up
            if (high.size() > low.size()) low.offer(high.poll());  // rebalance sizes
        }

        public double findMedian() {
            if (low.size() > high.size()) return low.peek();
            return ((long) low.peek() + high.peek()) / 2.0;
        }
    }
    // endregion median

    // region kClosest
    /** LeetCode 973: max-heap of size k by distance; evict the farthest. O(n log k). */
    public static int[][] kClosest(int[][] points, int k) {
        PriorityQueue<int[]> heap = new PriorityQueue<>((p, q) -> Long.compare(dist(q), dist(p)));
        for (int[] p : points) {
            heap.offer(p);
            if (heap.size() > k) heap.poll();
        }
        return heap.toArray(new int[0][]);
    }

    private static long dist(int[] p) {
        return (long) p[0] * p[0] + (long) p[1] * p[1];
    }
    // endregion kClosest

    // region meetingRooms
    /**
     * LeetCode 253: sort meetings by start; a min-heap holds end times of rooms
     * in use. If the earliest-ending room is free, reuse it. O(n log n).
     */
    public static int minMeetingRooms(int[][] intervals) {
        int[][] byStart = intervals.clone();
        Arrays.sort(byStart, (p, q) -> Integer.compare(p[0], q[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] m : byStart) {
            if (!ends.isEmpty() && ends.peek() <= m[0]) ends.poll();  // a room became free
            ends.offer(m[1]);
        }
        return ends.size();
    }
    // endregion meetingRooms

    // region reorganize
    /**
     * LeetCode 767: no two equal adjacent letters. Greedily place the most
     * frequent remaining letter that differs from the last one placed.
     */
    public static String reorganizeString(String s) {
        int[] count = new int[26];
        for (char c : s.toCharArray()) count[c - 'a']++;
        PriorityQueue<int[]> heap = new PriorityQueue<>((p, q) -> q[1] != p[1] ? q[1] - p[1] : p[0] - q[0]);
        for (int c = 0; c < 26; c++) if (count[c] > 0) heap.offer(new int[] {c, count[c]});
        StringBuilder sb = new StringBuilder();
        int[] held = null;                        // the letter just used waits one turn
        while (!heap.isEmpty()) {
            int[] top = heap.poll();
            sb.append((char) ('a' + top[0]));
            top[1]--;
            if (held != null && held[1] > 0) heap.offer(held);
            held = top;
        }
        return sb.length() == s.length() ? sb.toString() : "";
    }
    // endregion reorganize
}
