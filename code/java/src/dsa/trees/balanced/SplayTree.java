package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.List;

/**
 * Splay tree (Sleator and Tarjan, 1985). No balance information at all: every
 * access rotates the accessed node to the root ("splaying"). Any sequence of m
 * operations costs O(m log n) in total (amortised O(log n) each), and recently
 * or frequently used keys stay near the top.
 */
public class SplayTree {
    private static final class Node {
        int key;
        Node left, right;

        Node(int key) {
            this.key = key;
        }
    }

    private Node root;
    private int size;
    public long rotations;

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        rotations++;
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        rotations++;
        return y;
    }

    // region splay
    /**
     * Brings the node with `key` (or the last node on its search path) to the
     * root of subtree h, using zig-zig and zig-zag steps two levels at a time.
     */
    private Node splay(Node h, int key) {
        if (h == null) return null;
        if (key < h.key) {
            if (h.left == null) return h;
            if (key < h.left.key) {                       // zig-zig (left-left)
                h.left.left = splay(h.left.left, key);
                h = rotateRight(h);                       // rotate the grandparent first
            } else if (key > h.left.key) {                // zig-zag (left-right)
                h.left.right = splay(h.left.right, key);
                if (h.left.right != null) h.left = rotateLeft(h.left);
            }
            return h.left == null ? h : rotateRight(h);
        } else if (key > h.key) {
            if (h.right == null) return h;
            if (key > h.right.key) {                      // zig-zig (right-right)
                h.right.right = splay(h.right.right, key);
                h = rotateLeft(h);
            } else if (key < h.right.key) {               // zig-zag (right-left)
                h.right.left = splay(h.right.left, key);
                if (h.right.left != null) h.right = rotateRight(h.right);
            }
            return h.right == null ? h : rotateLeft(h);
        }
        return h;
    }
    // endregion splay

    // region ops
    public boolean contains(int key) {
        root = splay(root, key);
        return root != null && root.key == key;
    }

    public void insert(int key) {
        if (root == null) {
            root = new Node(key);
            size = 1;
            return;
        }
        root = splay(root, key);
        if (root.key == key) return;
        Node n = new Node(key);
        if (key < root.key) {                             // root becomes n's right child
            n.left = root.left;
            n.right = root;
            root.left = null;
        } else {
            n.right = root.right;
            n.left = root;
            root.right = null;
        }
        root = n;
        size++;
    }

    public void delete(int key) {
        if (root == null) return;
        root = splay(root, key);
        if (root.key != key) return;
        if (root.left == null) {
            root = root.right;
        } else {
            Node right = root.right;
            root = splay(root.left, key);                 // max of left subtree comes to its root
            root.right = right;                           // it has no right child: attach
        }
        size--;
    }
    // endregion ops

    public int rootKey() {
        return root.key;
    }

    public int size() {
        return size;
    }

    public int height() {
        return height(root);
    }

    private int height(Node n) {
        if (n == null) return -1;
        // iterative would be safer, but splay trees in tests stay small or get splayed shallow
        return 1 + Math.max(height(n.left), height(n.right));
    }

    public List<Integer> keys() {
        List<Integer> out = new ArrayList<>();
        java.util.ArrayDeque<Node> st = new java.util.ArrayDeque<>();
        Node cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) {
                st.push(cur);
                cur = cur.left;
            }
            cur = st.pop();
            out.add(cur.key);
            cur = cur.right;
        }
        return out;
    }
}
