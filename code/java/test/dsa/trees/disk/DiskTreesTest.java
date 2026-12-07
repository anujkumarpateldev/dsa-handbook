package dsa.trees.disk;

import static dsa.testing.Check.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;

public class DiskTreesTest {
    public static void main(String[] args) {
        bTree();
        bPlusTree();
        bloom();
        lsm();
        fanout();
        System.out.println("DiskTreesTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static void bTree() {
        Random rnd = new Random(1);
        for (int t = 2; t <= 5; t++) {
            for (int trial = 0; trial < 30; trial++) {
                BTree b = new BTree(t);
                TreeSet<Integer> ref = new TreeSet<>();
                for (int op = 0; op < 500; op++) {
                    int k = rnd.nextInt(300);
                    if (rnd.nextInt(3) > 0) { b.insert(k); ref.add(k); } else { b.delete(k); ref.remove(k); }
                    if (op % 25 == 0) {
                        isTrue(b.isValid(), "B-tree invariants t=" + t);
                        eq(new ArrayList<>(ref), b.keys(), "B-tree keys t=" + t);
                        int q = rnd.nextInt(300);
                        eq(ref.contains(q), b.contains(q), "B-tree contains");
                    }
                }
                for (int k : new ArrayList<>(ref)) b.delete(k);   // delete everything
                isTrue(b.isValid() && b.keys().isEmpty() && b.height() == 0, "emptied");
            }
        }
        // Height for a million keys with t = 100 (up to 199 keys per node).
        BTree big = new BTree(100);
        for (int k = 0; k < 1_000_000; k++) big.insert(k);
        isTrue(big.height() <= 3, "1M keys, t=100: height " + big.height());
        big.nodeReads = 0;
        big.contains(777_777);
        isTrue(big.nodeReads <= 4, "a lookup reads at most 4 nodes");
    }

    static void bPlusTree() {
        Random rnd = new Random(2);
        for (int order = 3; order <= 8; order++) {
            BPlusTree b = new BPlusTree(order);
            TreeMap<Integer, String> ref = new TreeMap<>();
            for (int op = 0; op < 3000; op++) {
                int k = rnd.nextInt(1000);
                if (rnd.nextInt(4) > 0) { b.put(k, "v" + op); ref.put(k, "v" + op); } else { b.remove(k); ref.remove(k); }
                if (op % 50 == 0) {
                    isTrue(b.isValid(), "B+ invariants order=" + order);
                    int q = rnd.nextInt(1000);
                    eq(ref.get(q), b.get(q), "B+ get");
                    int lo = rnd.nextInt(1000), hi = lo + rnd.nextInt(100);
                    eq(new ArrayList<>(ref.subMap(lo, true, hi, true).keySet()), b.rangeKeys(lo, hi), "B+ range");
                }
            }
        }
        BPlusTree big = new BPlusTree(256);
        for (int k = 0; k < 1_000_000; k++) big.put(k, "x");
        isTrue(big.height() <= 3, "1M keys, order 256: height " + big.height());
        big.nodeReads = 0;
        eq(1000, big.rangeKeys(500_000, 500_999).size(), "range of 1000");
        // Sequential inserts split leaves in half, so each leaf holds about 128 keys:
        // the descent (height + 1 nodes) plus about 1000 / 128 + 1 leaves.
        isTrue(big.nodeReads <= big.height() + 1 + 1000 / 128 + 3, "range reads descent + a few leaves: " + big.nodeReads);
    }

    static void bloom() {
        int n = 10_000;
        BloomFilter f = new BloomFilter(n, 0.01);
        for (int i = 0; i < n; i++) f.add(i * 2);
        for (int i = 0; i < n; i++) isTrue(f.mightContain(i * 2), "no false negatives");
        int fp = 0, trials = 100_000;
        for (int i = 0; i < trials; i++) if (f.mightContain(1_000_001 + 2 * i)) fp++;
        double rate = (double) fp / trials;
        isTrue(rate < 0.02, "false-positive rate near 1%, was " + rate);
        isTrue(f.hashCount() == 7, "k = 7 for 1%");
        isTrue(Math.abs(f.bitCount() / (double) n - 9.585) < 0.01, "about 9.6 bits per key");
    }

    static void lsm() {
        Random rnd = new Random(3);
        LsmTree lsm = new LsmTree(64, 4);
        Map<Integer, String> ref = new HashMap<>();
        for (int op = 0; op < 20_000; op++) {
            int k = rnd.nextInt(2000);
            int which = rnd.nextInt(10);
            if (which < 6) { lsm.put(k, "v" + op); ref.put(k, "v" + op); }
            else if (which < 7) { lsm.delete(k); ref.remove(k); }
            else eq(ref.get(k), lsm.get(k), "LSM get");
        }
        for (int k = 0; k < 2000; k++) eq(ref.get(k), lsm.get(k), "LSM final get");
        isTrue(lsm.runCount() < 4, "compaction keeps run count below fanout");
        isTrue(lsm.writeAmplification() > 1.0, "write amplification > 1: " + lsm.writeAmplification());
        lsm.compact();
        eq(1, lsm.runCount(), "full compaction leaves one run");
        for (int k = 0; k < 2000; k++) eq(ref.get(k), lsm.get(k), "after compaction");

        // Bloom filters let lookups for missing keys skip almost every run.
        LsmTree fresh = new LsmTree(1000, 100);
        for (int k = 0; k < 20_000; k++) fresh.put(k, "x");      // 20 runs, no compaction yet
        for (int k = 100_000; k < 101_000; k++) fresh.get(k);
        isTrue(fresh.runsSkippedByBloom > 19_000 && fresh.runsProbed < 1_000, "bloom skips runs: probed " + fresh.runsProbed);
    }

    static void fanout() {
        eq(512, FanoutMath.fanout(8192, 8, 8), "8 KB page, 8-byte key, 8-byte pointer");
        eq(4, FanoutMath.levels(1_000_000_000L, 512), "a billion keys in 4 levels");
        eq(3, FanoutMath.levels(100_000_000L, 512), "100M keys in 3 levels");
        eq(30, FanoutMath.levels(1_000_000_000L, 2), "a binary tree needs 30");
    }
}
