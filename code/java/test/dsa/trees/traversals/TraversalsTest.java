package dsa.trees.traversals;

import static dsa.testing.Check.*;

import dsa.trees.foundations.Representations;
import dsa.trees.foundations.TreeBuilder;
import dsa.trees.foundations.TreeMetrics;
import dsa.trees.foundations.TreeNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TraversalsTest {
    public static void main(String[] args) {
        fixed();
        randomised();
        breadthFirst();
        codec();
        reconstruct();
        eulerTour();
        deepTrees();
        maxPathSum();
        System.out.println("TraversalsTest: " + dsa.testing.Check.passed + " checks passed");
    }

    //        1
    //      2   3
    //     4 5    6
    //       7
    static TreeNode sample() {
        return TreeBuilder.fromLevelOrder(1, 2, 3, 4, 5, null, 6, null, null, 7);
    }

    static void fixed() {
        TreeNode t = sample();
        eq(List.of(1, 2, 4, 5, 7, 3, 6), DepthFirst.preorder(t), "pre");
        eq(List.of(4, 2, 7, 5, 1, 3, 6), DepthFirst.inorder(t), "in");
        eq(List.of(4, 7, 5, 2, 6, 3, 1), DepthFirst.postorder(t), "post");
        eq(List.of(), DepthFirst.inorderIterative(null), "empty");
        eq(List.of(), Morris.inorder(null), "morris empty");
    }

    /** Random tree with distinct values 0..n-1 in random positions. */
    static TreeNode random(Random rnd, int n) {
        List<Integer> vals = new ArrayList<>();
        for (int i = 0; i < n; i++) vals.add(i);
        java.util.Collections.shuffle(vals, rnd);
        TreeNode root = null;
        List<TreeNode> nodes = new ArrayList<>();
        for (int v : vals) {
            TreeNode x = new TreeNode(v);
            if (root == null) root = x;
            else {
                while (true) { // attach to a random free slot
                    TreeNode p = nodes.get(rnd.nextInt(nodes.size()));
                    if (rnd.nextBoolean()) { if (p.left == null) { p.left = x; break; } }
                    else if (p.right == null) { p.right = x; break; }
                }
            }
            nodes.add(x);
        }
        return root;
    }

    static void randomised() {
        Random rnd = new Random(42);
        for (int trial = 0; trial < 500; trial++) {
            TreeNode t = random(rnd, rnd.nextInt(40));
            String before = Codec.serialize(t);
            List<Integer> pre = DepthFirst.preorder(t), in = DepthFirst.inorder(t), post = DepthFirst.postorder(t);
            eq(pre, DepthFirst.preorderIterative(t), "pre iterative");
            eq(in, DepthFirst.inorderIterative(t), "in iterative");
            eq(post, DepthFirst.postorderIterative(t), "post iterative");
            eq(post, DepthFirst.postorderByReversal(t), "post by reversal");
            eq(pre, DepthFirst.traverse(t, 0), "unified pre");
            eq(in, DepthFirst.traverse(t, 1), "unified in");
            eq(post, DepthFirst.traverse(t, 2), "unified post");
            eq(in, Morris.inorder(t), "morris in");
            eq(pre, Morris.preorder(t), "morris pre");
            eq(before, Codec.serialize(t), "morris restores the tree");
        }
    }

    static void breadthFirst() {
        TreeNode t = sample();
        eq(List.of(List.of(1), List.of(2, 3), List.of(4, 5, 6), List.of(7)), BreadthFirst.levels(t), "levels");
        eq(List.of(List.of(1), List.of(3, 2), List.of(4, 5, 6), List.of(7)), BreadthFirst.zigzag(t), "zigzag");
        eq(List.of(1, 3, 6, 7), BreadthFirst.rightSideView(t), "right view");
        eq(4, BreadthFirst.maxWidth(t), "width: 4 _ _ 6 at level 2 is 4 slots");
        eq(4, BreadthFirst.maxWidth(TreeBuilder.fromLevelOrder(1, 3, 2, 5, 3, null, 9)), "lc 662 example 1");
        eq(7, BreadthFirst.maxWidth(TreeBuilder.fromLevelOrder(1, 3, 2, 5, null, null, 9, 6, null, 7)), "lc 662 example 2");
        // a chain zig-zagging 70 levels deep would overflow 2^70 without re-basing
        TreeNode chain = new TreeNode(0), cur = chain;
        for (int i = 1; i < 70; i++) cur = (i % 2 == 0) ? (cur.left = new TreeNode(i)) : (cur.right = new TreeNode(i));
        eq(1, BreadthFirst.maxWidth(chain), "deep chain width");
        eq(List.of(List.of(4), List.of(2, 7), List.of(1, 5), List.of(3), List.of(6)), BreadthFirst.verticalOrder(t), "vertical");
        eq(List.of(), BreadthFirst.levels(null), "levels empty");
    }

    static void codec() {
        eq("1,2,#,#,3,4,#,#,5,#,#", Codec.serialize(TreeBuilder.fromLevelOrder(1, 2, 3, null, null, 4, 5)), "format");
        eq("#", Codec.serialize(null), "null");
        eq(null, Codec.deserialize("#"), "null back");
        Random rnd = new Random(7);
        for (int i = 0; i < 300; i++) {
            TreeNode t = random(rnd, rnd.nextInt(50));
            String s = Codec.serialize(t);
            eq(s, Codec.serialize(Codec.deserialize(s)), "round trip");
            eq(2 * TreeMetrics.size(t) + 1, s.split(",").length, "2n+1 tokens");
        }
        throwsAny(() -> Codec.deserialize("1,#"), "truncated");
        throwsAny(() -> Codec.deserialize("1,#,#,#"), "trailing");
    }

    static int[] arr(List<Integer> l) {
        return l.stream().mapToInt(Integer::intValue).toArray();
    }

    static void reconstruct() {
        Random rnd = new Random(11);
        for (int i = 0; i < 300; i++) {
            TreeNode t = random(rnd, rnd.nextInt(40));
            int[] pre = arr(DepthFirst.preorder(t)), in = arr(DepthFirst.inorder(t)), post = arr(DepthFirst.postorder(t));
            String want = Codec.serialize(t);
            eq(want, Codec.serialize(Reconstruct.fromPreIn(pre, in)), "pre+in");
            eq(want, Codec.serialize(Reconstruct.fromPostIn(post, in)), "post+in");
            if (TreeMetrics.isFull(t)) eq(want, Codec.serialize(Reconstruct.fromPrePost(pre, post)), "pre+post on full tree");
        }
        // Ambiguity: these two trees share pre and post order.
        TreeNode a = TreeBuilder.fromLevelOrder(1, 2), b = TreeBuilder.fromLevelOrder(1, null, 2);
        eq(DepthFirst.preorder(a), DepthFirst.preorder(b), "same pre");
        eq(DepthFirst.postorder(a), DepthFirst.postorder(b), "same post");
        isTrue(!Codec.serialize(a).equals(Codec.serialize(b)), "different trees");
    }

    static void eulerTour() {
        int[] parent = {-1, 0, 0, 1, 1, 2, 4};
        List<List<Integer>> children = Representations.childrenFromParentArray(parent);
        EulerTour e = new EulerTour(children, 0);
        eq(7, e.subtreeSize(0), "whole tree");
        eq(4, e.subtreeSize(1), "subtree of 1 = {1,3,4,6}");
        isTrue(e.isAncestor(0, 6) && e.isAncestor(1, 6) && e.isAncestor(4, 6), "ancestors of 6");
        isTrue(!e.isAncestor(2, 6) && !e.isAncestor(6, 1), "non-ancestors");
        isTrue(e.isAncestor(3, 3), "self");
        for (int v = 0; v < 7; v++) eq(v, e.order[e.tin[v]], "order inverse " + v);
    }

    static void deepTrees() {
        TreeNode chain = new TreeNode(0), cur = chain;
        for (int i = 1; i < 200_000; i++) cur = cur.left = new TreeNode(i);
        eq(200_000, DepthFirst.inorderIterative(chain).size(), "iterative in on deep chain");
        eq(200_000, DepthFirst.postorderIterative(chain).size(), "iterative post on deep chain");
        eq(200_000, Morris.inorder(chain).size(), "morris on deep chain");
        eq(200_000, Codec.serialize(chain).split(",").length / 2, "serialise deep chain");
        try {
            DepthFirst.inorder(chain);
            isTrue(false, "expected the recursive version to overflow");
        } catch (StackOverflowError expected) {
            passed++;
        }
    }

    static void maxPathSum() {
        eq(6, new MaxPathSum().maxPathSum(TreeBuilder.fromLevelOrder(1, 2, 3)), "lc 124 ex 1");
        eq(42, new MaxPathSum().maxPathSum(TreeBuilder.fromLevelOrder(-10, 9, 20, null, null, 15, 7)), "lc 124 ex 2");
        eq(-3, new MaxPathSum().maxPathSum(TreeBuilder.fromLevelOrder(-3)), "single negative");
        eq(-1, new MaxPathSum().maxPathSum(TreeBuilder.fromLevelOrder(-2, -1)), "all negative");
    }
}
