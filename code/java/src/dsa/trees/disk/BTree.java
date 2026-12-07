package dsa.trees.disk;

import java.util.ArrayList;
import java.util.List;

/**
 * B-tree of minimum degree t (CLRS chapter 18). Every node except the root
 * holds between t-1 and 2t-1 keys; an internal node with k keys has k+1
 * children; all leaves are at the same depth. With t in the hundreds a node
 * fills one disk page and the height for billions of keys is 3 or 4.
 * `nodeReads` counts node visits, standing in for disk page reads.
 */
public class BTree {
    // region node
    static final class Node {
        int n;                  // number of keys in use
        final int[] keys;
        final Node[] child;
        boolean leaf = true;

        Node(int t) {
            keys = new int[2 * t - 1];
            child = new Node[2 * t];
        }
    }

    private final int t;
    private Node root;
    public long nodeReads;

    public BTree(int t) {
        if (t < 2) throw new IllegalArgumentException("t >= 2");
        this.t = t;
        root = new Node(t);
    }
    // endregion node

    // region search
    /** At each node, find the first key >= k (binary search in a real system), then descend. */
    public boolean contains(int k) {
        Node x = root;
        while (true) {
            nodeReads++;
            int i = 0;
            while (i < x.n && k > x.keys[i]) i++;
            if (i < x.n && k == x.keys[i]) return true;
            if (x.leaf) return false;
            x = x.child[i];
        }
    }
    // endregion search

    // region insert
    /**
     * Single pass down the tree: split every full node we meet BEFORE entering
     * it, so there is always room to push a median up. The tree grows only when
     * the root splits, which is why all leaves stay at the same depth.
     */
    public void insert(int k) {
        if (contains(k)) return;
        Node r = root;
        if (r.n == 2 * t - 1) {
            Node s = new Node(t);
            s.leaf = false;
            s.child[0] = r;
            root = s;
            splitChild(s, 0);
        }
        insertNonFull(root, k);
    }

    /** Split full child y = x.child[i] around its median, which moves up into x. */
    private void splitChild(Node x, int i) {
        Node y = x.child[i];
        Node z = new Node(t);
        z.leaf = y.leaf;
        z.n = t - 1;
        System.arraycopy(y.keys, t, z.keys, 0, t - 1);           // upper half of keys
        if (!y.leaf) System.arraycopy(y.child, t, z.child, 0, t); // and children
        y.n = t - 1;
        for (int j = x.n; j > i; j--) x.child[j + 1] = x.child[j];
        x.child[i + 1] = z;
        for (int j = x.n - 1; j >= i; j--) x.keys[j + 1] = x.keys[j];
        x.keys[i] = y.keys[t - 1];                                // median moves up
        x.n++;
        for (int j = t - 1; j < 2 * t - 1; j++) y.child[j + 1] = null;
    }

    private void insertNonFull(Node x, int k) {
        while (!x.leaf) {
            int i = x.n - 1;
            while (i >= 0 && k < x.keys[i]) i--;
            i++;
            if (x.child[i].n == 2 * t - 1) {
                splitChild(x, i);
                if (k > x.keys[i]) i++;
            }
            x = x.child[i];
        }
        int i = x.n - 1;
        while (i >= 0 && k < x.keys[i]) {
            x.keys[i + 1] = x.keys[i];
            i--;
        }
        x.keys[i + 1] = k;
        x.n++;
    }
    // endregion insert

    // region delete
    /**
     * CLRS single-pass delete: before descending into a child, make sure it has
     * at least t keys (borrow from a sibling or merge with one), so removing a
     * key never leaves a node below the minimum.
     */
    public void delete(int k) {
        delete(root, k);
        if (root.n == 0 && !root.leaf) root = root.child[0];    // tree shrinks at the root
    }

    private void delete(Node x, int k) {
        int i = 0;
        while (i < x.n && k > x.keys[i]) i++;
        if (i < x.n && x.keys[i] == k) {
            if (x.leaf) {                                        // case 1: key in a leaf
                for (int j = i; j < x.n - 1; j++) x.keys[j] = x.keys[j + 1];
                x.n--;
            } else if (x.child[i].n >= t) {                      // case 2a: use predecessor
                int pred = maxKey(x.child[i]);
                x.keys[i] = pred;
                delete(x.child[i], pred);
            } else if (x.child[i + 1].n >= t) {                  // case 2b: use successor
                int succ = minKey(x.child[i + 1]);
                x.keys[i] = succ;
                delete(x.child[i + 1], succ);
            } else {                                             // case 2c: merge and recurse
                merge(x, i);
                delete(x.child[i], k);
            }
            return;
        }
        if (x.leaf) return;                                      // not present
        boolean last = i == x.n;
        if (x.child[i].n == t - 1) fill(x, i);                   // case 3: ensure >= t keys
        if (last && i > x.n) delete(x.child[i - 1], k);          // the last child was merged left
        else delete(x.child[i], k);
    }

    private int maxKey(Node x) {
        while (!x.leaf) x = x.child[x.n];
        return x.keys[x.n - 1];
    }

    private int minKey(Node x) {
        while (!x.leaf) x = x.child[0];
        return x.keys[0];
    }

    private void fill(Node x, int i) {
        if (i > 0 && x.child[i - 1].n >= t) borrowFromLeft(x, i);
        else if (i < x.n && x.child[i + 1].n >= t) borrowFromRight(x, i);
        else if (i < x.n) merge(x, i);
        else merge(x, i - 1);
    }

    private void borrowFromLeft(Node x, int i) {
        Node c = x.child[i], s = x.child[i - 1];
        for (int j = c.n - 1; j >= 0; j--) c.keys[j + 1] = c.keys[j];
        if (!c.leaf) for (int j = c.n; j >= 0; j--) c.child[j + 1] = c.child[j];
        c.keys[0] = x.keys[i - 1];                               // parent key comes down
        if (!c.leaf) c.child[0] = s.child[s.n];
        x.keys[i - 1] = s.keys[s.n - 1];                         // sibling's max goes up
        s.child[s.n] = null;
        c.n++;
        s.n--;
    }

    private void borrowFromRight(Node x, int i) {
        Node c = x.child[i], s = x.child[i + 1];
        c.keys[c.n] = x.keys[i];
        if (!c.leaf) c.child[c.n + 1] = s.child[0];
        x.keys[i] = s.keys[0];
        for (int j = 1; j < s.n; j++) s.keys[j - 1] = s.keys[j];
        if (!s.leaf) for (int j = 1; j <= s.n; j++) s.child[j - 1] = s.child[j];
        s.child[s.n] = null;
        c.n++;
        s.n--;
    }

    /** Merge child i, key i and child i+1 into one node with 2t-1 keys. */
    private void merge(Node x, int i) {
        Node c = x.child[i], s = x.child[i + 1];
        c.keys[t - 1] = x.keys[i];
        System.arraycopy(s.keys, 0, c.keys, t, s.n);
        if (!c.leaf) System.arraycopy(s.child, 0, c.child, t, s.n + 1);
        c.n += s.n + 1;
        for (int j = i + 1; j < x.n; j++) x.keys[j - 1] = x.keys[j];
        for (int j = i + 2; j <= x.n; j++) x.child[j - 1] = x.child[j];
        x.child[x.n] = null;
        x.n--;
    }
    // endregion delete

    public int height() {
        int h = 0;
        for (Node x = root; !x.leaf; x = x.child[0]) h++;
        return h;
    }

    public List<Integer> keys() {
        List<Integer> out = new ArrayList<>();
        collect(root, out);
        return out;
    }

    private void collect(Node x, List<Integer> out) {
        for (int i = 0; i < x.n; i++) {
            if (!x.leaf) collect(x.child[i], out);
            out.add(x.keys[i]);
        }
        if (!x.leaf) collect(x.child[x.n], out);
    }

    // region check
    /** Key counts within bounds, keys sorted and separated correctly, all leaves at one depth. */
    public boolean isValid() {
        return check(root, Long.MIN_VALUE, Long.MAX_VALUE, true) >= 0;
    }

    private int check(Node x, long lo, long hi, boolean isRoot) {
        if (x.n > 2 * t - 1 || (!isRoot && x.n < t - 1)) return -1;
        for (int i = 0; i < x.n; i++) {
            if (x.keys[i] <= lo || x.keys[i] >= hi) return -1;
            if (i > 0 && x.keys[i - 1] >= x.keys[i]) return -1;
        }
        if (x.leaf) return 0;
        int depth = -2;
        for (int i = 0; i <= x.n; i++) {
            if (x.child[i] == null) return -1;
            long l = i == 0 ? lo : x.keys[i - 1], h = i == x.n ? hi : x.keys[i];
            int d = check(x.child[i], l, h, false);
            if (d < 0 || (depth != -2 && d != depth)) return -1;
            depth = d;
        }
        return depth + 1;
    }
    // endregion check
}
