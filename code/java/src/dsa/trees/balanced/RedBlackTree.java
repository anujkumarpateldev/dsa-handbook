package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.List;

/**
 * Left-leaning red-black tree (Sedgewick, 2008). A red link glues a node to its
 * parent to form a 3-node of a 2-3 tree; red links always lean left. Invariants:
 *   1. No node has two red links touching it (no red node has a red child).
 *   2. Every path from the root to a null link has the same number of black links.
 *   3. Red links lean left.
 * Height <= 2 log2(n + 1).
 */
public class RedBlackTree<K extends Comparable<K>> {
    private static final boolean RED = true, BLACK = false;

    // region node
    private static final class Node<K> {
        K key;
        Node<K> left, right;
        boolean color;       // color of the link from the parent
        int size = 1;

        Node(K key) {
            this.key = key;
            this.color = RED; // new nodes join an existing node: red link
        }
    }

    private Node<K> root;
    public long rotations;

    private static boolean isRed(Node<?> n) {
        return n != null && n.color == RED;
    }

    private static int size(Node<?> n) {
        return n == null ? 0 : n.size;
    }
    // endregion node

    // region primitives
    private Node<K> rotateLeft(Node<K> h) {
        Node<K> x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = 1 + size(h.left) + size(h.right);
        rotations++;
        return x;
    }

    private Node<K> rotateRight(Node<K> h) {
        Node<K> x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = 1 + size(h.left) + size(h.right);
        rotations++;
        return x;
    }

    /** Split a temporary 4-node: both children red -> push the red link up. */
    private void flipColors(Node<K> h) {
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }

    /** Restore the invariants on the way up. */
    private Node<K> fixUp(Node<K> h) {
        if (isRed(h.right) && !isRed(h.left)) h = rotateLeft(h);      // right-leaning red
        if (isRed(h.left) && isRed(h.left.left)) h = rotateRight(h);  // two reds in a row
        if (isRed(h.left) && isRed(h.right)) flipColors(h);           // 4-node
        h.size = 1 + size(h.left) + size(h.right);
        return h;
    }
    // endregion primitives

    // region insert
    public void insert(K key) {
        root = insert(root, key);
        root.color = BLACK;
    }

    private Node<K> insert(Node<K> h, K key) {
        if (h == null) return new Node<>(key);
        int c = key.compareTo(h.key);
        if (c < 0) h.left = insert(h.left, key);
        else if (c > 0) h.right = insert(h.right, key);
        return fixUp(h);
    }
    // endregion insert

    // region delete
    /** Delete pushes a red link down the search path so we never remove a lone black node. */
    public void delete(K key) {
        if (!contains(key)) return;
        if (!isRed(root.left) && !isRed(root.right)) root.color = RED;
        root = delete(root, key);
        if (root != null) root.color = BLACK;
    }

    private Node<K> moveRedLeft(Node<K> h) {
        flipColors(h);
        if (isRed(h.right.left)) {
            h.right = rotateRight(h.right);
            h = rotateLeft(h);
            flipColors(h);
        }
        return h;
    }

    private Node<K> moveRedRight(Node<K> h) {
        flipColors(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flipColors(h);
        }
        return h;
    }

    private Node<K> deleteMin(Node<K> h) {
        if (h.left == null) return null;
        if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
        h.left = deleteMin(h.left);
        return fixUp(h);
    }

    private Node<K> delete(Node<K> h, K key) {
        if (key.compareTo(h.key) < 0) {
            if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
            h.left = delete(h.left, key);
        } else {
            if (isRed(h.left)) h = rotateRight(h);
            if (key.compareTo(h.key) == 0 && h.right == null) return null;
            if (!isRed(h.right) && !isRed(h.right.left)) h = moveRedRight(h);
            if (key.compareTo(h.key) == 0) {
                Node<K> m = h.right;
                while (m.left != null) m = m.left;
                h.key = m.key;
                h.right = deleteMin(h.right);
            } else {
                h.right = delete(h.right, key);
            }
        }
        return fixUp(h);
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

    public int size() {
        return size(root);
    }

    public int height() {
        return height(root);
    }

    private int height(Node<K> n) {
        return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right));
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
    public boolean isValid() {
        return !isRed(root) && isBst(root, null, null) && noRedRight(root) && noDoubleRed(root)
                && blackHeight(root) >= 0 && sizesOk(root);
    }

    private boolean isBst(Node<K> n, K lo, K hi) {
        if (n == null) return true;
        if (lo != null && n.key.compareTo(lo) <= 0) return false;
        if (hi != null && n.key.compareTo(hi) >= 0) return false;
        return isBst(n.left, lo, n.key) && isBst(n.right, n.key, hi);
    }

    private boolean noRedRight(Node<K> n) {
        return n == null || (!isRed(n.right) && noRedRight(n.left) && noRedRight(n.right));
    }

    private boolean noDoubleRed(Node<K> n) {
        if (n == null) return true;
        if (isRed(n) && isRed(n.left)) return false;
        return noDoubleRed(n.left) && noDoubleRed(n.right);
    }

    /** Black links on every root-to-null path, or -1 if they differ. */
    private int blackHeight(Node<K> n) {
        if (n == null) return 0;
        int l = blackHeight(n.left), r = blackHeight(n.right);
        if (l < 0 || r < 0 || l != r) return -1;
        return l + (isRed(n) ? 0 : 1);
    }

    private boolean sizesOk(Node<K> n) {
        return n == null || (n.size == 1 + size(n.left) + size(n.right) && sizesOk(n.left) && sizesOk(n.right));
    }
    // endregion check
}
