package dsa.trees.foundations;

import java.util.Arrays;

/**
 * Implicit (array) representation of a binary tree: no pointers at all.
 *
 *   index i  ->  left child 2i + 1, right child 2i + 2, parent (i - 1) / 2
 *
 * Perfect for complete trees (heaps, segment trees) because there are no gaps.
 * For a skewed tree of n nodes it needs up to 2^n - 1 slots, so it is a bad
 * general-purpose layout.
 */
public class ArrayBinaryTree {
    private Integer[] slots;

    public ArrayBinaryTree(int capacity) {
        slots = new Integer[Math.max(1, capacity)];
    }

    // region indexMath
    public static int left(int i) { return 2 * i + 1; }
    public static int right(int i) { return 2 * i + 2; }
    public static int parent(int i) { return (i - 1) / 2; }
    public static int levelOf(int i) { return 31 - Integer.numberOfLeadingZeros(i + 1); } // floor(log2(i+1))
    // endregion indexMath

    public Integer get(int i) {
        return i < slots.length ? slots[i] : null;
    }

    public void set(int i, Integer value) {
        if (i >= slots.length) slots = Arrays.copyOf(slots, Math.max(i + 1, slots.length * 2));
        slots[i] = value;
    }

    public int capacity() {
        return slots.length;
    }

    // region fromLinked
    /** Copies a linked tree into array form. Space is O(2^(h+1)), not O(n)! */
    public static ArrayBinaryTree fromLinked(TreeNode root) {
        int h = TreeMetrics.height(root);
        ArrayBinaryTree t = new ArrayBinaryTree((1 << (h + 1)) - 1);
        fill(t, root, 0);
        return t;
    }

    private static void fill(ArrayBinaryTree t, TreeNode node, int i) {
        if (node == null) return;
        t.set(i, node.val);
        fill(t, node.left, left(i));
        fill(t, node.right, right(i));
    }
    // endregion fromLinked

    public TreeNode toLinked() {
        return build(0);
    }

    private TreeNode build(int i) {
        Integer v = get(i);
        if (v == null) return null;
        return new TreeNode(v, build(left(i)), build(right(i)));
    }
}
