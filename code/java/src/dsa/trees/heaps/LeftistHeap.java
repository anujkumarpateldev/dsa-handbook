package dsa.trees.heaps;

import java.util.NoSuchElementException;

/**
 * Leftist min-heap: a heap-ordered binary tree where, for every node,
 * rank(left) >= rank(right), rank = length of the right spine (null rank = 0).
 * The right spine therefore has at most log2(n + 1) nodes, and two heaps can
 * be merged in O(log n) by walking down their right spines.
 */
public class LeftistHeap {
    // region node
    private static final class Node {
        final int key;
        Node left, right;
        int rank = 1;

        Node(int key) {
            this.key = key;
        }
    }

    private Node root;
    private int size;

    private static int rank(Node n) {
        return n == null ? 0 : n.rank;
    }
    // endregion node

    // region merge
    private static Node merge(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (b.key < a.key) {                 // keep the smaller root on top
            Node t = a;
            a = b;
            b = t;
        }
        a.right = merge(a.right, b);         // merge down the right spine
        if (rank(a.left) < rank(a.right)) {  // restore the leftist property
            Node t = a.left;
            a.left = a.right;
            a.right = t;
        }
        a.rank = rank(a.right) + 1;
        return a;
    }

    /** Moves all of `other`'s elements into this heap in O(log n + log m). */
    public void meld(LeftistHeap other) {
        root = merge(root, other.root);
        size += other.size;
        other.root = null;
        other.size = 0;
    }
    // endregion merge

    // region ops
    public void push(int key) {
        root = merge(root, new Node(key));
        size++;
    }

    public int pop() {
        if (root == null) throw new NoSuchElementException();
        int k = root.key;
        root = merge(root.left, root.right);
        size--;
        return k;
    }
    // endregion ops

    public int peek() {
        if (root == null) throw new NoSuchElementException();
        return root.key;
    }

    public int size() {
        return size;
    }

    public boolean isValid() {
        return check(root) >= 0;
    }

    private int check(Node n) {
        if (n == null) return 0;
        int l = check(n.left), r = check(n.right);
        if (l < 0 || r < 0 || l < r) return -1;
        if (n.left != null && n.left.key < n.key) return -1;
        if (n.right != null && n.right.key < n.key) return -1;
        if (n.rank != r + 1) return -1;
        return n.rank;
    }
}
