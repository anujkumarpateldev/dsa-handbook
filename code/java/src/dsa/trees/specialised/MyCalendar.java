package dsa.trees.specialised;

import java.util.Map;
import java.util.TreeMap;

/** LeetCode 729: book half-open intervals [start, end) with no double booking, using a TreeMap. */
public final class MyCalendar {
    // region calendar
    private final TreeMap<Integer, Integer> booked = new TreeMap<>();   // start -> end

    public boolean book(int start, int end) {
        // Stored intervals do not overlap each other, so only the neighbours can clash.
        Map.Entry<Integer, Integer> before = booked.floorEntry(start);
        Map.Entry<Integer, Integer> after = booked.ceilingEntry(start);
        if (before != null && before.getValue() > start) return false;
        if (after != null && after.getKey() < end) return false;
        booked.put(start, end);
        return true;
    }
    // endregion calendar
}
