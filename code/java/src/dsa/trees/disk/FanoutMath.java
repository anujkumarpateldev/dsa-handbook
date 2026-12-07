package dsa.trees.disk;

/** Back-of-the-envelope sizing for B+ tree indexes. */
public final class FanoutMath {
    private FanoutMath() {}

    // region fanout
    /** Entries that fit in one page: page bytes / (key bytes + pointer bytes). */
    public static int fanout(int pageBytes, int keyBytes, int pointerBytes) {
        return pageBytes / (keyBytes + pointerBytes);
    }

    /** Levels needed so that fanout^levels >= n (levels = height + 1). */
    public static int levels(long n, int fanout) {
        int levels = 1;
        double capacity = fanout;
        while (capacity < n) {
            capacity *= fanout;
            levels++;
        }
        return levels;
    }
    // endregion fanout
}
