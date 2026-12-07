package dsa.trees.specialised;

/** A binary trie over the bits of non-negative ints, for maximum-XOR queries (LeetCode 421). */
public final class XorTrie {
    // region xor
    private static final int BITS = 31;               // non-negative ints use bits 30..0
    private final int[][] next;
    private int used = 1;                             // node 0 is the root

    public XorTrie(int capacity) {
        next = new int[capacity * BITS + 1][2];
    }

    public void insert(int v) {
        int x = 0;
        for (int b = BITS - 1; b >= 0; b--) {
            int bit = (v >>> b) & 1;
            if (next[x][bit] == 0) next[x][bit] = used++;
            x = next[x][bit];
        }
    }

    /** max over stored w of (v XOR w). Greedy: at each bit, prefer the opposite bit. */
    public int maxXor(int v) {
        int x = 0, best = 0;
        for (int b = BITS - 1; b >= 0; b--) {
            int want = ((v >>> b) & 1) ^ 1;
            if (next[x][want] != 0) { best |= 1 << b; x = next[x][want]; }
            else x = next[x][want ^ 1];
        }
        return best;
    }

    /** LeetCode 421: maximum XOR of two numbers in an array, O(31 n). */
    public static int findMaximumXor(int[] nums) {
        XorTrie t = new XorTrie(nums.length);
        int best = 0;
        t.insert(nums[0]);
        for (int i = 1; i < nums.length; i++) {
            best = Math.max(best, t.maxXor(nums[i]));
            t.insert(nums[i]);
        }
        return best;
    }
    // endregion xor
}
