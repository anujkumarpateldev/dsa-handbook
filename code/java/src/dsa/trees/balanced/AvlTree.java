package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.List;

/**
 * AVL tree (Adelson-Velsky and Landis, 1962): a BST where, at every node, the
 * heights of the two subtrees differ by at most 1. Height <= 1.44 log2(n + 2),
 * so every operation is O(log n) in the worst case.
 */
public class AvlTree<K extends Comparable<K>> {
    // region node
    private static final class Node<K> {
        K key;
        Node<K> left, right;
        int height;          // height in edges; a leaf has 0
        int size = 1;

        Node(K key) {
            this.key = key;
        }
    }

    private Node<K> root;
    /** Rotations performed so far (for experiments and the lesson's table). */
    public long rotations;

    private static int height(Node<?> n) {
        return n == null ? -1 : n.height;
    }

    private static int size(Node<?> n) {
        return n == null ? 0 : n.size;
    }

    private static void update(Node<?> n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
        n.size = 1 + size(n.left) + size(n.right);
    }

    private static int balanceFactor(Node<?> n) {
        return height(n.left) - height(n.right);
    }
    // endregion node

    // region rotate
    private Node<K> rotateRight(Node<K> y) {
        Node<K> x = y.left;
        y.left = x.right;
        x.right = y;
        update(y);           // y is now below x: fix it first
        update(x);
        rotations++;
        return x;
    }

    private Node<K> rotateLeft(Node<K> x) {
        Node<K> y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        rotations++;
        return y;
    }
    // endregion rotate

    // region rebalance
    /**
     * Called on every node on the way back up after an insert or delete.
     *   LL: left child is left-heavy (or even)   -> rotate right
     *   LR: left child is right-heavy            -> rotate left at child, then right
     *   RR and RL are mirror images.
     */
    private Node<K> rebalance(Node<K> n) {
        update(n);
        int bf = balanceFactor(n);
        if (bf > 1) {                                   // left side too tall
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left);   // LR -> LL
            return rotateRight(n);
        }
        if (bf < -1) {                                  // right side too tall
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right); // RL -> RR
            return rotateLeft(n);
        }
        return n;
    }
    // endregion rebalance

    // region insert
    public void insert(K key) {
        root = insert(root, key);
    }

    private Node<K> insert(Node<K> n, K key) {
        if (n == null) return new Node<>(key);
        int c = key.compareTo(n.key);
        if (c < 0) n.left = insert(n.left, key);
        else if (c > 0) n.right = insert(n.right, key);
        else return n;                                  // already present
        return rebalance(n);
    }
    // endregion insert

    // region delete
    public void delete(K key) {
        root = delete(root, key);
    }

    private Node<K> delete(Node<K> n, K key) {
        if (n == null) return null;
        int c = key.compareTo(n.key);
        if (c < 0) n.left = delete(n.left, key);
        else if (c > 0) n.right = delete(n.right, key);
        else {
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node<K> succ = n.right;
            while (succ.left != null) succ = succ.left;
            succ.right = deleteMin(n.right);
            succ.left = n.left;
            n = succ;
        }
        return rebalance(n);
    }

    private Node<K> deleteMin(Node<K> n) {
        if (n.left == null) return n.right;
        n.left = deleteMin(n.left);
        return rebalance(n);
    }
    // endregion delete

    public boolean contains(K key) {
        Node<K> cur = root;
        while (cur != null) {
            int c = key.compareTo(cur.key);
            if (c == 0) return true;
            cur = c < 0 ? cur.left : cur.right;
        }
        return false;
    }

    /** k-th smallest, 0-based, O(log n). */
    public K select(int k) {
        Node<K> cur = root;
        while (cur != null) {
            int l = size(cur.left);
            if (k < l) cur = cur.left;
            else if (k > l) {
                k -= l + 1;
                cur = cur.right;
            } else return cur.key;
        }
        throw new IllegalArgumentException("k out of range");
    }

    public int size() {
        return size(root);
    }

    public int height() {
        return height(root);
    }

    public List<K> keys() {
        List<K> out = new ArrayList<>();
        collect(root, out);
        return out;
    }

    private void collect(Node<K> n, List<K> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.key);
        collect(n.right, out);
    }

    // region check
    /** Verifies BST order, stored heights and sizes, and the AVL balance rule everywhere. */
    public boolean isValid() {
        return check(root, null, null) >= -1;
    }

    private int check(Node<K> n, K lo, K hi) {
        if (n == null) return -1;
        if (lo != null && n.key.compareTo(lo) <= 0) return -2;
        if (hi != null && n.key.compareTo(hi) >= 0) return -2;
        int l = check(n.left, lo, n.key), r = check(n.right, n.key, hi);
        if (l < -1 || r < -1 || Math.abs(l - r) > 1) return -2;
        int h = 1 + Math.max(l, r);
        if (h != n.height || n.size != 1 + size(n.left) + size(n.right)) return -2;
        return h;
    }
    // endregion check
}
