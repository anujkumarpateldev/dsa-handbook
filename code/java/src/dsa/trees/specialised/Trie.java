package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.List;

/**
 * A trie (prefix tree) over lowercase letters a to z.
 * Each node has up to 26 children; a word is a path from the root to a node marked as an end.
 */
public final class Trie {
    // region node
    static final class Node {
        final Node[] next = new Node[26];
        boolean end;          // a word ends here
        int pass;             // number of words whose path passes through this node
    }

    private final Node root = new Node();
    private int nodes = 1;
    // endregion node

    // region insert
    /** Adds a word. Returns false if it was already present. O(L) for a word of length L. */
    public boolean insert(String word) {
        if (contains(word)) return false;
        Node x = root;
        x.pass++;
        for (int i = 0; i < word.length(); i++) {
            int c = index(word.charAt(i));
            if (x.next[c] == null) { x.next[c] = new Node(); nodes++; }
            x = x.next[c];
            x.pass++;
        }
        x.end = true;
        return true;
    }
    // endregion insert

    // region search
    /** The node reached by following prefix, or null if the path breaks. */
    private Node walk(String prefix) {
        Node x = root;
        for (int i = 0; i < prefix.length() && x != null; i++) x = x.next[index(prefix.charAt(i))];
        return x;
    }

    public boolean contains(String word) {
        Node x = walk(word);
        return x != null && x.end;
    }

    public boolean startsWith(String prefix) {
        Node x = walk(prefix);
        return x != null && x.pass > 0;
    }

    /** How many stored words start with prefix. O(L) thanks to the pass counters. */
    public int countPrefix(String prefix) {
        Node x = walk(prefix);
        return x == null ? 0 : x.pass;
    }
    // endregion search

    // region delete
    /** Removes a word, pruning nodes that no word passes through any more. */
    public boolean delete(String word) {
        if (!contains(word)) return false;
        Node x = root;
        x.pass--;
        for (int i = 0; i < word.length(); i++) {
            int c = index(word.charAt(i));
            Node child = x.next[c];
            if (--child.pass == 0) {           // nothing else uses this branch: cut it off
                nodes -= countNodes(child);
                x.next[c] = null;
                return true;
            }
            x = child;
        }
        x.end = false;
        return true;
    }
    // endregion delete

    // region complete
    /** Up to limit stored words starting with prefix, in alphabetical order (pre-order DFS). */
    public List<String> complete(String prefix, int limit) {
        List<String> out = new ArrayList<>();
        Node x = walk(prefix);
        if (x != null && x.pass > 0) collect(x, new StringBuilder(prefix), out, limit);
        return out;
    }

    private void collect(Node x, StringBuilder sb, List<String> out, int limit) {
        if (out.size() >= limit) return;
        if (x.end) out.add(sb.toString());
        for (int c = 0; c < 26; c++) {
            if (x.next[c] == null) continue;
            sb.append((char) ('a' + c));
            collect(x.next[c], sb, out, limit);
            sb.setLength(sb.length() - 1);
        }
    }
    // endregion complete

    public int size() { return root.pass; }

    public int nodeCount() { return nodes; }

    private static int countNodes(Node x) {
        int n = 1;
        for (Node c : x.next) if (c != null) n += countNodes(c);
        return n;
    }

    private static int index(char ch) {
        if (ch < 'a' || ch > 'z') throw new IllegalArgumentException("only a-z supported: " + ch);
        return ch - 'a';
    }
}
