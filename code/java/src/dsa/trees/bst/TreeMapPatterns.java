package dsa.trees.bst;

import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** Interview problems that are short once you reach for TreeMap / TreeSet. */
public final class TreeMapPatterns {
    private TreeMapPatterns() {}

    // region calendar
    /**
     * LeetCode 729, My Calendar I: accept [start, end) if it overlaps no booking.
     * Only two bookings can conflict: the one starting just before and the one
     * starting just after. O(log n) per call.
     */
    public static final class Calendar {
        private final TreeMap<Integer, Integer> bookings = new TreeMap<>(); // start -> end

        public boolean book(int start, int end) {
            Map.Entry<Integer, Integer> before = bookings.floorEntry(start);
            Map.Entry<Integer, Integer> after = bookings.ceilingEntry(start);
            if (before != null && before.getValue() > start) return false;
            if (after != null && after.getKey() < end) return false;
            bookings.put(start, end);
            return true;
        }
    }
    // endregion calendar

    // region nearbyAlmostDuplicate
    /**
     * LeetCode 220: is there i != j with |i - j| <= k and |a[i] - a[j]| <= t?
     * Keep a sliding window of the last k values in a TreeSet; for each new value
     * the only candidate is ceiling(a[i] - t). O(n log k).
     */
    public static boolean containsNearbyAlmostDuplicate(int[] a, int k, int t) {
        TreeSet<Long> window = new TreeSet<>();
        for (int i = 0; i < a.length; i++) {
            Long c = window.ceiling((long) a[i] - t);
            if (c != null && c <= (long) a[i] + t) return true;
            window.add((long) a[i]);
            if (i >= k) window.remove((long) a[i - k]);
        }
        return false;
    }
    // endregion nearbyAlmostDuplicate

    // region straights
    /**
     * LeetCode 846, Hand of Straights: can the cards be split into runs of
     * groupSize consecutive values? Always start a run at the smallest card left.
     * O(n log n).
     */
    public static boolean isNStraightHand(int[] hand, int groupSize) {
        if (hand.length % groupSize != 0) return false;
        TreeMap<Integer, Integer> count = new TreeMap<>();
        for (int c : hand) count.merge(c, 1, Integer::sum);
        while (!count.isEmpty()) {
            int first = count.firstKey();
            for (int v = first; v < first + groupSize; v++) {
                Integer n = count.get(v);
                if (n == null) return false;
                if (n == 1) count.remove(v);
                else count.put(v, n - 1);
            }
        }
        return true;
    }
    // endregion straights

    // region intervals
    /**
     * LeetCode 352, Data Stream as Disjoint Intervals: keep start -> end of
     * merged intervals. A new value can touch at most the interval ending just
     * before it and the one starting just after it. O(log n) per add.
     */
    public static final class Intervals {
        private final TreeMap<Integer, Integer> map = new TreeMap<>();

        public void add(int v) {
            Map.Entry<Integer, Integer> lo = map.floorEntry(v);
            if (lo != null && lo.getValue() >= v) return;          // already covered
            Map.Entry<Integer, Integer> hi = map.ceilingEntry(v + 1);
            boolean joinLo = lo != null && lo.getValue() == v - 1;
            boolean joinHi = hi != null && hi.getKey() == v + 1;
            if (joinLo && joinHi) {
                map.put(lo.getKey(), hi.getValue());
                map.remove(hi.getKey());
            } else if (joinLo) {
                map.put(lo.getKey(), v);
            } else if (joinHi) {
                map.remove(hi.getKey());
                map.put(v, hi.getValue());
            } else {
                map.put(v, v);
            }
        }

        public int[][] get() {
            int[][] out = new int[map.size()][];
            int i = 0;
            for (Map.Entry<Integer, Integer> e : map.entrySet()) out[i++] = new int[] {e.getKey(), e.getValue()};
            return out;
        }
    }
    // endregion intervals
}
