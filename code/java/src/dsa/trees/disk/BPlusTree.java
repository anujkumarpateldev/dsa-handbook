package dsa.trees.disk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * B+ tree mapping int keys to String values. Differences from a B-tree:
 *   - all keys and values live in the LEAVES; internal nodes hold only copies
 *     of keys ("separators") to guide the search;
 *   - leaves are linked left to right, so a range scan is one descent plus a
 *     sequential walk along the leaves.
 * Delete removes from the leaf without merging (as PostgreSQL does; empty
 * pages are reclaimed later), so leaves may become underfull but searches stay correct.
 */
public class BPlusTree {
    // region node
    private abstract static class Node {
        int n;
        int[] keys;
    }

    private static final class Inner extends Node {
        Node[] child;

        Inner(int order) {
            keys = new int[order];          // one spare slot simplifies splitting
            child = new Node[order + 1];
        }
    }

    private static final class Leaf extends Node {
        String[] vals;
        Leaf next;                          // the leaf chain used by range scans

        Leaf(int order) {
            keys = new int[order];
            vals = new String[order];
        }
    }

    private final int order;                // max keys per node
    private Node root;
    public long nodeReads;

    public BPlusTree(int order) {
        if (order < 3) throw new IllegalArgumentException("order >= 3");
        this.order = order;
        root = new Leaf(order);
    }
    // endregion node

    // region search
    /** Separator rule: keys >= keys[i] go to child i + 1. */
    private Leaf findLeaf(int k) {
        Node x = root;
        nodeReads++;
        while (x instanceof Inner in) {
            int i = 0;
            while (i < in.n && k >= in.keys[i]) i++;
            x = in.child[i];
            nodeReads++;
        }
        return (Leaf) x;
    }

    public String get(int k) {
        Leaf leaf = findLeaf(k);
        int i = Arrays.binarySearch(leaf.keys, 0, leaf.n, k);
        return i >= 0 ? leaf.vals[i] : null;
    }
    // endregion search

    // region range
    /** All entries with lo <= key <= hi, in key order: one descent, then follow `next`. */
    public List<Integer> rangeKeys(int lo, int hi) {
        List<Integer> out = new ArrayList<>();
        for (Leaf leaf = findLeaf(lo); leaf != null; leaf = leaf.next) {
            nodeReads++;
            for (int i = 0; i < leaf.n; i++) {
                if (leaf.keys[i] > hi) return out;
                if (leaf.keys[i] >= lo) out.add(leaf.keys[i]);
            }
        }
        return out;
    }
    // endregion range

    // region insert
    public void put(int k, String v) {
        Object[] split = insert(root, k, v);
        if (split != null) {                              // root split: grow by one level
            Inner r = new Inner(order);
            r.keys[0] = (int) split[0];
            r.child[0] = root;
            r.child[1] = (Node) split[1];
            r.n = 1;
            root = r;
        }
    }

    /** Returns null, or {separatorKey, newRightNode} when x had to split. */
    private Object[] insert(Node x, int k, String v) {
        if (x instanceof Leaf leaf) {
            int i = Arrays.binarySearch(leaf.keys, 0, leaf.n, k);
            if (i >= 0) {
                leaf.vals[i] = v;                         // overwrite
                return null;
            }
            i = -i - 1;
            System.arraycopy(leaf.keys, i, leaf.keys, i + 1, leaf.n - i);
            System.arraycopy(leaf.vals, i, leaf.vals, i + 1, leaf.n - i);
            leaf.keys[i] = k;
            leaf.vals[i] = v;
            leaf.n++;
            if (leaf.n < order) return null;
            Leaf right = new Leaf(order);                 // split the full leaf in half
            int mid = leaf.n / 2;
            right.n = leaf.n - mid;
            System.arraycopy(leaf.keys, mid, right.keys, 0, right.n);
            System.arraycopy(leaf.vals, mid, right.vals, 0, right.n);
            Arrays.fill(leaf.vals, mid, leaf.n, null);
            leaf.n = mid;
            right.next = leaf.next;
            leaf.next = right;
            return new Object[] {right.keys[0], right};  // COPY the first right key up
        }
        Inner in = (Inner) x;
        int i = 0;
        while (i < in.n && k >= in.keys[i]) i++;
        Object[] split = insert(in.child[i], k, v);
        if (split == null) return null;
        System.arraycopy(in.keys, i, in.keys, i + 1, in.n - i);
        System.arraycopy(in.child, i + 1, in.child, i + 2, in.n - i);
        in.keys[i] = (int) split[0];
        in.child[i + 1] = (Node) split[1];
        in.n++;
        if (in.n < order) return null;
        Inner right = new Inner(order);                   // split an inner node
        int mid = in.n / 2;
        int up = in.keys[mid];                            // MOVE the middle key up
        right.n = in.n - mid - 1;
        System.arraycopy(in.keys, mid + 1, right.keys, 0, right.n);
        System.arraycopy(in.child, mid + 1, right.child, 0, right.n + 1);
        Arrays.fill(in.child, mid + 1, in.n + 1, null);
        in.n = mid;
        return new Object[] {up, right};
    }
    // endregion insert

    public void remove(int k) {
        Leaf leaf = findLeaf(k);
        int i = Arrays.binarySearch(leaf.keys, 0, leaf.n, k);
        if (i < 0) return;
        System.arraycopy(leaf.keys, i + 1, leaf.keys, i, leaf.n - i - 1);
        System.arraycopy(leaf.vals, i + 1, leaf.vals, i, leaf.n - i - 1);
        leaf.n--;
        leaf.vals[leaf.n] = null;
    }

    public int height() {
        int h = 0;
        for (Node x = root; x instanceof Inner in; x = in.child[0]) h++;
        return h;
    }

    /** Leaf-chain order must equal sorted order, and all leaves are at the same depth. */
    public boolean isValid() {
        return leafDepth(root, 0) >= 0 && chainSorted();
    }

    private int leafDepth(Node x, int d) {
        if (x instanceof Leaf) return d;
        Inner in = (Inner) x;
        int depth = -1;
        for (int i = 0; i <= in.n; i++) {
            int c = leafDepth(in.child[i], d + 1);
            if (c < 0 || (depth >= 0 && c != depth)) return -1;
            depth = c;
        }
        return depth;
    }

    private boolean chainSorted() {
        Node x = root;
        while (x instanceof Inner in) x = in.child[0];
        long prev = Long.MIN_VALUE;
        for (Leaf l = (Leaf) x; l != null; l = l.next)
            for (int i = 0; i < l.n; i++) {
                if (l.keys[i] <= prev) return false;
                prev = l.keys[i];
            }
        return true;
    }
}
