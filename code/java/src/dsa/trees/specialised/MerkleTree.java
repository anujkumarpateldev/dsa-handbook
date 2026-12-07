package dsa.trees.specialised;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

/**
 * Merkle tree over data blocks, shaped as in Certificate Transparency (RFC 9162): the left subtree
 * holds the largest power of two smaller than n leaves. Leaf and inner hashes use different
 * prefixes (0x00 and 0x01) so a leaf can never be passed off as an inner node.
 */
public final class MerkleTree {
    // region hash
    static byte[] sha256(byte prefix, byte[]... parts) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(prefix);
            for (byte[] p : parts) md.update(p);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static byte[] leafHash(byte[] data) { return sha256((byte) 0, data); }

    static byte[] nodeHash(byte[] left, byte[] right) { return sha256((byte) 1, left, right); }
    // endregion hash

    // region build
    private static final class Node {
        final byte[] hash;
        final int lo, hi;                             // covers leaves lo .. hi - 1
        final Node left, right;
        Node(byte[] hash, int lo, int hi, Node left, Node right) {
            this.hash = hash; this.lo = lo; this.hi = hi; this.left = left; this.right = right;
        }
    }

    private final Node root;
    private final int n;

    public MerkleTree(List<byte[]> blocks) {
        if (blocks.isEmpty()) throw new IllegalArgumentException("no blocks");
        n = blocks.size();
        root = build(blocks, 0, n);
    }

    private static Node build(List<byte[]> blocks, int lo, int hi) {
        if (hi - lo == 1) return new Node(leafHash(blocks.get(lo)), lo, hi, null, null);
        int k = Integer.highestOneBit(hi - lo - 1);  // largest power of two < size
        Node l = build(blocks, lo, lo + k), r = build(blocks, lo + k, hi);
        return new Node(nodeHash(l.hash, r.hash), lo, hi, l, r);
    }

    public byte[] root() { return root.hash.clone(); }

    public String rootHex() { return HexFormat.of().formatHex(root.hash); }
    // endregion build

    // region proof
    /** One step of an inclusion proof: a sibling hash and whether it sits on the left. */
    public record Step(byte[] sibling, boolean siblingIsLeft) {}

    /** The sibling hashes from leaf i up to the root: about log2 n of them. */
    public List<Step> proof(int i) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException(i);
        List<Step> path = new ArrayList<>();
        Node x = root;
        while (x.left != null) {
            if (i < x.right.lo) { path.add(new Step(x.right.hash, false)); x = x.left; }
            else { path.add(new Step(x.left.hash, true)); x = x.right; }
        }
        java.util.Collections.reverse(path);          // bottom-up order for the verifier
        return path;
    }

    /** Anyone holding only the root can check that data is in the tree. */
    public static boolean verify(byte[] root, byte[] data, List<Step> proof) {
        byte[] h = leafHash(data);
        for (Step s : proof) h = s.siblingIsLeft() ? nodeHash(s.sibling(), h) : nodeHash(h, s.sibling());
        return MessageDigest.isEqual(h, root);
    }
    // endregion proof

    // region diff
    /**
     * Indexes of blocks that differ between two trees over the same number of blocks, found by
     * descending only into subtrees whose hashes differ (anti-entropy repair in Dynamo and Cassandra).
     * hashesCompared[0] counts the comparisons made.
     */
    public static List<Integer> diff(MerkleTree a, MerkleTree b, int[] hashesCompared) {
        if (a.n != b.n) throw new IllegalArgumentException("different sizes");
        List<Integer> out = new ArrayList<>();
        diff(a.root, b.root, out, hashesCompared);
        return out;
    }

    private static void diff(Node x, Node y, List<Integer> out, int[] count) {
        count[0]++;
        if (Arrays.equals(x.hash, y.hash)) return;    // identical subtrees: skip all their blocks
        if (x.left == null) { out.add(x.lo); return; }
        diff(x.left, y.left, out, count);
        diff(x.right, y.right, out, count);
    }
    // endregion diff

    public int size() { return n; }
}
