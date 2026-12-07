package dsa.trees.disk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * A miniature log-structured merge tree (int keys, String values).
 *   - Writes go to an in-memory sorted memtable (a red-black tree here; a skip list in RocksDB).
 *   - When the memtable is full it is flushed as an immutable sorted run ("SSTable").
 *   - Reads check the memtable, then runs from newest to oldest; a Bloom filter
 *     per run skips runs that cannot contain the key.
 *   - Deletes write a tombstone. Compaction k-way merges runs, keeping only the
 *     newest version of each key and dropping tombstones at the last level.
 * Size-tiered policy: when `fanout` runs exist, merge them all into one.
 * Counters measure write amplification and read amplification.
 */
public class LsmTree {
    private static final String TOMBSTONE = "\u0000<deleted>";

    // region run
    /** An immutable sorted run: what an SSTable file holds. */
    static final class Run {
        final int[] keys;
        final String[] vals;
        final BloomFilter bloom;

        Run(int[] keys, String[] vals) {
            this.keys = keys;
            this.vals = vals;
            bloom = new BloomFilter(keys.length, 0.01);
            for (int k : keys) bloom.add(k);
        }

        /** Binary search: the sorted file lets us find a key without an index per entry. */
        String find(int key) {
            int lo = 0, hi = keys.length - 1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                if (keys[mid] == key) return vals[mid];
                if (keys[mid] < key) lo = mid + 1;
                else hi = mid - 1;
            }
            return null;
        }
    }
    // endregion run

    private final int memtableLimit;
    private final int fanout;
    private TreeMap<Integer, String> memtable = new TreeMap<>();
    private final List<Run> runs = new ArrayList<>();   // oldest first

    public long entriesWrittenByUser;
    public long entriesWrittenToDisk;                   // flushes + compactions
    public long runsProbed;                             // runs binary-searched by get()
    public long runsSkippedByBloom;

    public LsmTree(int memtableLimit, int fanout) {
        this.memtableLimit = memtableLimit;
        this.fanout = fanout;
    }

    // region write
    public void put(int key, String value) {
        memtable.put(key, value);
        entriesWrittenByUser++;
        if (memtable.size() >= memtableLimit) flush();
    }

    public void delete(int key) {
        put(key, TOMBSTONE);                            // a delete is just a write
    }

    private void flush() {
        int n = memtable.size();
        int[] k = new int[n];
        String[] v = new String[n];
        int i = 0;
        for (Map.Entry<Integer, String> e : memtable.entrySet()) {
            k[i] = e.getKey();
            v[i++] = e.getValue();
        }
        runs.add(new Run(k, v));                        // sequential write of a sorted file
        entriesWrittenToDisk += n;
        memtable = new TreeMap<>();
        if (runs.size() >= fanout) compact();
    }
    // endregion write

    // region read
    public String get(int key) {
        String v = memtable.get(key);
        if (v == null) {
            for (int r = runs.size() - 1; r >= 0 && v == null; r--) {  // newest first
                Run run = runs.get(r);
                if (!run.bloom.mightContain(key)) {
                    runsSkippedByBloom++;
                    continue;
                }
                runsProbed++;
                v = run.find(key);
            }
        }
        return v == null || v.equals(TOMBSTONE) ? null : v;
    }
    // endregion read

    // region compact
    /** k-way merge of all runs (Module 5); for duplicate keys the newest run wins. */
    public void compact() {
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) ->
                a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(b[1], a[1])); // {key, run, index}
        for (int r = 0; r < runs.size(); r++)
            if (runs.get(r).keys.length > 0) heap.add(new int[] {runs.get(r).keys[0], r, 0});
        List<Integer> keys = new ArrayList<>();
        List<String> vals = new ArrayList<>();
        Integer last = null;
        while (!heap.isEmpty()) {
            int[] top = heap.poll();
            Run run = runs.get(top[1]);
            if (last == null || top[0] != last) {       // first time we see this key: newest version
                last = top[0];
                String v = run.vals[top[2]];
                if (!v.equals(TOMBSTONE)) {             // everything is merged, so tombstones can go
                    keys.add(top[0]);
                    vals.add(v);
                }
            }
            if (top[2] + 1 < run.keys.length) heap.add(new int[] {run.keys[top[2] + 1], top[1], top[2] + 1});
        }
        runs.clear();
        int[] k = keys.stream().mapToInt(Integer::intValue).toArray();
        runs.add(new Run(k, vals.toArray(new String[0])));
        entriesWrittenToDisk += k.length;
    }
    // endregion compact

    public int runCount() {
        return runs.size();
    }

    public double writeAmplification() {
        return entriesWrittenByUser == 0 ? 0 : (double) entriesWrittenToDisk / entriesWrittenByUser;
    }
}
