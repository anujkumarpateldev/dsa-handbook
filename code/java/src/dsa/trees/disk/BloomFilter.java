package dsa.trees.disk;

import java.util.BitSet;

/**
 * Bloom filter: a bit array plus k hash functions. "No" answers are always
 * right; "maybe" answers are wrong with probability about (1 - e^(-kn/m))^k.
 * LSM trees keep one per SSTable so most lookups skip files that cannot hold the key.
 */
public class BloomFilter {
    // region bloom
    private final BitSet bits;
    private final int m;      // bits
    private final int k;      // hash functions

    /** Sized for n keys at false-positive rate p: m = -n ln p / (ln 2)^2, k = (m/n) ln 2. */
    public BloomFilter(int n, double p) {
        m = Math.max(64, (int) Math.ceil(-n * Math.log(p) / (Math.log(2) * Math.log(2))));
        k = Math.max(1, (int) Math.round((double) m / Math.max(1, n) * Math.log(2)));
        bits = new BitSet(m);
    }

    /** Kirsch-Mitzenmacher: k hashes from two, h1 + i * h2. */
    private int index(int key, int i) {
        long h = mix(key);
        int h1 = (int) h, h2 = (int) (h >>> 32) | 1;
        return Math.floorMod(h1 + i * h2, m);
    }

    private static long mix(long z) {   // SplitMix64 finaliser
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    public void add(int key) {
        for (int i = 0; i < k; i++) bits.set(index(key, i));
    }

    public boolean mightContain(int key) {
        for (int i = 0; i < k; i++) if (!bits.get(index(key, i))) return false;
        return true;
    }
    // endregion bloom

    public int bitCount() {
        return m;
    }

    public int hashCount() {
        return k;
    }
}
