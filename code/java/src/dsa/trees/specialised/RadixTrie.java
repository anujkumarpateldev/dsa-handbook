package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * A compressed (radix, Patricia-style) trie: chains of single-child nodes are merged
 * into one edge labelled with a whole string. Node count is at most 2n for n words.
 */
public final class RadixTrie {
    // region radix
    static final class Node {
        final TreeMap<Character, Edge> edges = new TreeMap<>();   // keyed by first character
        boolean end;
    }

    record Edge(String label, Node to) {}

    private final Node root = new Node();
    private int size;

    public boolean insert(String word) {
        Node x = root;
        int i = 0;
        while (true) {
            if (i == word.length()) {
                if (x.end) return false;
                x.end = true;
                size++;
                return true;
            }
            Edge e = x.edges.get(word.charAt(i));
            if (e == null) {                          // no edge starts with this character
                Node leaf = new Node();
                leaf.end = true;
                x.edges.put(word.charAt(i), new Edge(word.substring(i), leaf));
                size++;
                return true;
            }
            int common = commonPrefix(e.label(), word, i);
            if (common == e.label().length()) {       // whole edge matches: go down it
                x = e.to();
                i += common;
                continue;
            }
            // Split the edge: x --label[0..common)--> mid --label[common..)--> old child.
            Node mid = new Node();
            mid.edges.put(e.label().charAt(common), new Edge(e.label().substring(common), e.to()));
            x.edges.put(word.charAt(i), new Edge(e.label().substring(0, common), mid));
            x = mid;
            i += common;
        }
    }

    public boolean contains(String word) {
        Node x = root;
        int i = 0;
        while (i < word.length()) {
            Edge e = x.edges.get(word.charAt(i));
            if (e == null || !word.startsWith(e.label(), i)) return false;
            i += e.label().length();
            x = e.to();
        }
        return x.end;
    }

    private static int commonPrefix(String label, String word, int from) {
        int k = 0;
        while (k < label.length() && from + k < word.length() && label.charAt(k) == word.charAt(from + k)) k++;
        return k;
    }
    // endregion radix

    public int size() { return size; }

    public int nodeCount() {
        int[] n = {0};
        count(root, n);
        return n[0];
    }

    private void count(Node x, int[] n) {
        n[0]++;
        for (Edge e : x.edges.values()) count(e.to(), n);
    }

    public List<String> words() {
        List<String> out = new ArrayList<>();
        dfs(root, "", out);
        return out;
    }

    private void dfs(Node x, String s, List<String> out) {
        if (x.end) out.add(s);
        for (Edge e : x.edges.values()) dfs(e.to(), s + e.label(), out);
    }
}
