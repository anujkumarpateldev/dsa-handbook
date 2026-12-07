package dsa.trees.foundations;

import static dsa.testing.Check.*;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

public class FoundationsTest {
    public static void main(String[] args) {
        builder();
        metrics();
        shapes();
        math();
        arrayLayout();
        representations();
        practice();
        System.out.println("FoundationsTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static void builder() {
        TreeNode t = TreeBuilder.fromLevelOrder(1, 2, 3, null, 5);
        eq(2, t.left.val, "left child");
        eq(5, t.left.right.val, "left.right");
        eq(Arrays.asList(1, 2, 3, null, 5), TreeBuilder.toLevelOrder(t), "round trip");
        eq(null, TreeBuilder.fromLevelOrder(), "empty");
        eq(List.of(), TreeBuilder.toLevelOrder(null), "empty round trip");
    }

    static void metrics() {
        TreeNode t = TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, null, 6, 7);
        eq(3, TreeMetrics.height(t), "height");
        eq(3, TreeMetrics.heightIterative(t), "height iterative");
        eq(-1, TreeMetrics.height(null), "height of empty");
        eq(0, TreeMetrics.height(new TreeNode(9)), "height of leaf");
        eq(7, TreeMetrics.size(t), "size");
        eq(3, TreeMetrics.countLeaves(t), "leaves 7,5,6");
        eq(0, TreeMetrics.depthOf(t, 1), "depth root");
        eq(3, TreeMetrics.depthOf(t, 7), "depth 7");
        eq(-1, TreeMetrics.depthOf(t, 42), "depth missing");

        // Degenerate chain of 100k nodes: recursion would overflow, BFS must not.
        TreeNode chain = new TreeNode(0);
        TreeNode cur = chain;
        for (int i = 1; i < 100_000; i++) cur = cur.right = new TreeNode(i);
        eq(99_999, TreeMetrics.heightIterative(chain), "deep chain height");
    }

    static void shapes() {
        TreeNode perfect = TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, 6, 7);
        TreeNode complete = TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, 6);
        TreeNode full = TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5);
        TreeNode gap = TreeBuilder.fromLevelOrder(1, 2, 3, null, 5);
        TreeNode chain = TreeBuilder.fromLevelOrder(1, 2, null, 3);

        isTrue(TreeMetrics.isPerfect(perfect) && TreeMetrics.isComplete(perfect) && TreeMetrics.isFull(perfect), "perfect is all three");
        isTrue(TreeMetrics.isComplete(complete) && !TreeMetrics.isFull(complete) && !TreeMetrics.isPerfect(complete), "complete only");
        isTrue(TreeMetrics.isFull(full) && TreeMetrics.isComplete(full), "full and complete");
        isTrue(!TreeMetrics.isComplete(gap) && !TreeMetrics.isFull(gap), "gap is neither");
        isTrue(TreeMetrics.isBalanced(gap), "gap is balanced");
        isTrue(!TreeMetrics.isBalanced(chain), "chain of 3 is not balanced");
        isTrue(TreeMetrics.isPerfect(null) && TreeMetrics.isComplete(null) && TreeMetrics.isBalanced(null), "empty tree");

        // Full but not complete
        TreeNode fullNotComplete = TreeBuilder.fromLevelOrder(1, 2, 3, null, null, 4, 5);
        isTrue(TreeMetrics.isFull(fullNotComplete) && !TreeMetrics.isComplete(fullNotComplete), "full, not complete");
    }

    static void math() {
        eq(1L, TreeMath.maxNodes(0), "maxNodes(0)");
        eq(15L, TreeMath.maxNodes(3), "maxNodes(3)");
        eq(8L, TreeMath.maxNodesAtLevel(3), "level 3");
        eq(0, TreeMath.minHeight(1), "minHeight 1");
        eq(2, TreeMath.minHeight(7), "minHeight 7");
        eq(3, TreeMath.minHeight(8), "minHeight 8");
        eq(40L, TreeMath.maxNodesKary(3, 3), "ternary h=3");
        eq(4L, TreeMath.maxNodesKary(1, 3), "unary chain");
        for (int n = 0; n <= 20; n++)
            eq(BigInteger.valueOf(TreeMath.catalanDp(n)), TreeMath.catalan(n), "catalan " + n);
        eq(BigInteger.valueOf(42), TreeMath.catalan(5), "C5");
        eq(BigInteger.valueOf(16), TreeMath.cayley(4), "cayley 4");

        // Brute force: min height over all shapes = floor(log2 n); every full tree has i+1 leaves.
        for (int n = 1; n <= 64; n++) {
            TreeNode t = TreeBuilder.fromLevelOrder(range(n)); // complete tree = minimum height
            eq(TreeMath.minHeight(n), TreeMetrics.height(t), "complete tree height n=" + n);
        }
        TreeNode full = TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, null, null, 6, 7);
        int internal = TreeMetrics.size(full) - TreeMetrics.countLeaves(full);
        eq(TreeMath.leavesInFullTree(internal), TreeMetrics.countLeaves(full), "L = I + 1");
    }

    static void arrayLayout() {
        eq(1, ArrayBinaryTree.left(0), "left(0)");
        eq(2, ArrayBinaryTree.right(0), "right(0)");
        eq(2, ArrayBinaryTree.parent(5), "parent(5)");
        eq(2, ArrayBinaryTree.parent(6), "parent(6)");
        eq(0, ArrayBinaryTree.levelOf(0), "level(0)");
        eq(2, ArrayBinaryTree.levelOf(6), "level(6)");
        eq(3, ArrayBinaryTree.levelOf(7), "level(7)");
        for (int i = 1; i < 1000; i++) {
            int p = ArrayBinaryTree.parent(i);
            isTrue(ArrayBinaryTree.left(p) == i || ArrayBinaryTree.right(p) == i, "parent/child inverse " + i);
        }

        TreeNode t = TreeBuilder.fromLevelOrder(1, 2, 3, null, 5);
        ArrayBinaryTree a = ArrayBinaryTree.fromLinked(t);
        eq(7, a.capacity(), "capacity 2^(h+1)-1");
        eq(null, a.get(3), "gap slot");
        eq(5, a.get(4), "slot 4");
        eq(TreeBuilder.toLevelOrder(t), TreeBuilder.toLevelOrder(a.toLinked()), "array round trip");
    }

    static void representations() {
        int[] parent = {-1, 0, 0, 1, 1, 2};
        eq(0, Representations.rootOf(parent), "root");
        eq(List.of(3, 4), Representations.childrenFromParentArray(parent).get(1), "children of 1");
        throwsAny(() -> Representations.rootOf(new int[] {-1, -1}), "forest");

        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}};
        eq(Arrays.toString(parent), Arrays.toString(Representations.parentArrayFromEdges(6, edges, 0)), "edges to parent array");
        throwsAny(() -> Representations.parentArrayFromEdges(4, new int[][] {{0, 1}, {2, 3}}, 0), "wrong edge count");
        throwsAny(() -> Representations.parentArrayFromEdges(4, new int[][] {{0, 1}, {1, 0}, {2, 3}}, 0), "disconnected");

        NaryNode root = new NaryNode(1).add(
                new NaryNode(2).add(new NaryNode(5), new NaryNode(6)),
                new NaryNode(3),
                new NaryNode(4).add(new NaryNode(7)));
        TreeNode b = Representations.toLeftChildRightSibling(root);
        eq(2, b.left.val, "first child");
        eq(3, b.left.right.val, "sibling");
        eq(4, b.left.right.right.val, "sibling 2");
        eq(5, b.left.left.val, "grandchild");
        eq(6, b.left.left.right.val, "grandchild sibling");
        NaryNode back = Representations.fromLeftChildRightSibling(b);
        eq(3, back.children.size(), "round trip child count");
        eq(7, back.children.get(2).children.get(0).val, "round trip deep");
    }

    static void practice() {
        eq(0, CompleteTreeCount.countNodes(null), "count empty");
        for (int n = 1; n <= 300; n++)
            eq(n, CompleteTreeCount.countNodes(TreeBuilder.fromLevelOrder(range(n))), "count complete n=" + n);
    }

    static Integer[] range(int n) {
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        return a;
    }
}
