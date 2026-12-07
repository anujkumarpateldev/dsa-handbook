package dsa.trees.specialised;

import java.util.HashMap;
import java.util.Map;

/** Naive suffix trie: insert every suffix into a trie. Θ(n²) nodes in the worst case, used only to compare sizes. */
public final class SuffixTrie {
    // region suffixtrie
    private static final class Node { final Map<Character, Node> next = new HashMap<>(); }

    private final Node root = new Node();
    private int nodes = 1;

    public SuffixTrie(String s) {
        for (int i = 0; i < s.length(); i++) {
            Node x = root;
            for (int j = i; j < s.length(); j++) {
                Node y = x.next.get(s.charAt(j));
                if (y == null) { y = new Node(); x.next.put(s.charAt(j), y); nodes++; }
                x = y;
            }
        }
    }

    /** Is p a substring? Every substring is a prefix of some suffix. O(m). */
    public boolean containsSubstring(String p) {
        Node x = root;
        for (int i = 0; i < p.length() && x != null; i++) x = x.next.get(p.charAt(i));
        return x != null;
    }
    // endregion suffixtrie

    public int nodeCount() { return nodes; }
}
