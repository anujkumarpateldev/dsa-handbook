package dsa.trees.bst;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * A generic sorted map backed by an (unbalanced) BST whose nodes also store
 * the size of their subtree. The extra field makes rank and select O(h).
 * Module 4 balances it so that h = O(log n).
 */
public class OrderStatisticTree<K extends Comparable<K>, V> {
    // region node
    private static final class Node<K, V> {
        K key;
        V value;
        Node<K, V> left, right;
        int size = 1;                // nodes in this subtree, including itself

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node<K, V> root;

    private static int size(Node<?, ?> n) {
        return n == null ? 0 : n.size;
    }

    private static <K, V> Node<K, V> fix(Node<K, V> n) {
        n.size = 1 + size(n.left) + size(n.right);
        return n;
    }
    // endregion node

    public int size() {
        return size(root);
    }

    public boolean isEmpty() {
        return root == null;
    }

    public V get(K key) {
        Node<K, V> cur = root;
        while (cur != null) {
            int c = key.compareTo(cur.key);
            if (c == 0) return cur.value;
            cur = c < 0 ? cur.left : cur.right;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    // region put
    /** Insert or replace. Sizes are fixed on the way back up the recursion. */
    public void put(K key, V value) {
        if (value == null) throw new IllegalArgumentException("null values not supported");
        root = put(root, key, value);
    }

    private Node<K, V> put(Node<K, V> n, K key, V value) {
        if (n == null) return new Node<>(key, value);
        int c = key.compareTo(n.key);
        if (c < 0) n.left = put(n.left, key, value);
        else if (c > 0) n.right = put(n.right, key, value);
        else n.value = value;
        return fix(n);
    }
    // endregion put

    // region remove
    public void remove(K key) {
        root = remove(root, key);
    }

    private Node<K, V> remove(Node<K, V> n, K key) {
        if (n == null) return null;
        int c = key.compareTo(n.key);
        if (c < 0) {
            n.left = remove(n.left, key);
        } else if (c > 0) {
            n.right = remove(n.right, key);
        } else {
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            // Hibbard deletion: replace n by its successor node.
            Node<K, V> succ = n.right;
            while (succ.left != null) succ = succ.left;
            succ.right = removeMin(n.right);
            succ.left = n.left;
            n = succ;
        }
        return fix(n);
    }

    private Node<K, V> removeMin(Node<K, V> n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
        return fix(n);
    }
    // endregion remove

    // region select
    /** The key with exactly k smaller keys (0-based k-th smallest). O(h). */
    public K select(int k) {
        if (k < 0 || k >= size()) throw new IllegalArgumentException("k out of range: " + k);
        Node<K, V> cur = root;
        while (true) {
            int leftSize = size(cur.left);
            if (k < leftSize) {
                cur = cur.left;
            } else if (k > leftSize) {
                k -= leftSize + 1;           // skip the left subtree and cur itself
                cur = cur.right;
            } else {
                return cur.key;
            }
        }
    }
    // endregion select

    // region rank
    /** Number of keys strictly less than key (key need not be present). O(h). */
    public int rank(K key) {
        int r = 0;
        Node<K, V> cur = root;
        while (cur != null) {
            int c = key.compareTo(cur.key);
            if (c < 0) {
                cur = cur.left;
            } else if (c > 0) {
                r += size(cur.left) + 1;     // everything left of cur, and cur, is smaller
                cur = cur.right;
            } else {
                return r + size(cur.left);
            }
        }
        return r;
    }

    /** Number of keys in [lo, hi]. O(h). */
    public int countInRange(K lo, K hi) {
        if (lo.compareTo(hi) > 0) return 0;
        return rank(hi) - rank(lo) + (containsKey(hi) ? 1 : 0);
    }
    // endregion rank

    public K floorKey(K key) {
        K best = null;
        for (Node<K, V> cur = root; cur != null; ) {
            int c = key.compareTo(cur.key);
            if (c == 0) return cur.key;
            if (c > 0) {
                best = cur.key;
                cur = cur.right;
            } else cur = cur.left;
        }
        return best;
    }

    public K ceilingKey(K key) {
        K best = null;
        for (Node<K, V> cur = root; cur != null; ) {
            int c = key.compareTo(cur.key);
            if (c == 0) return cur.key;
            if (c < 0) {
                best = cur.key;
                cur = cur.left;
            } else cur = cur.right;
        }
        return best;
    }

    public K firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node<K, V> n = root;
        while (n.left != null) n = n.left;
        return n.key;
    }

    public List<K> keys() {
        List<K> out = new ArrayList<>();
        collect(root, out);
        return out;
    }

    private void collect(Node<K, V> n, List<K> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.key);
        collect(n.right, out);
    }

    /** Height in edges, for experiments on random vs sorted insertion. */
    public int height() {
        return height(root);
    }

    private int height(Node<K, V> n) {
        return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right));
    }
}
