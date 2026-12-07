package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.List;

/** LeetCode 212, Word Search II: find all dictionary words in a letter grid with one shared trie. */
public final class WordSearch {
    private WordSearch() {}

    // region wordsearch
    private static final class Node {
        final Node[] next = new Node[26];
        String word;                                  // set on the node where a word ends
    }

    public static List<String> findWords(char[][] board, String[] words) {
        Node root = new Node();
        for (String w : words) {
            Node x = root;
            for (char ch : w.toCharArray()) {
                int c = ch - 'a';
                if (x.next[c] == null) x.next[c] = new Node();
                x = x.next[c];
            }
            x.word = w;
        }
        List<String> found = new ArrayList<>();
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++) dfs(board, r, c, root, found);
        return found;
    }

    private static void dfs(char[][] b, int r, int c, Node parent, List<String> found) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] == '#') return;
        char ch = b[r][c];
        Node x = parent.next[ch - 'a'];
        if (x == null) return;                        // no word continues this way: prune
        if (x.word != null) { found.add(x.word); x.word = null; }   // report each word once
        b[r][c] = '#';
        dfs(b, r + 1, c, x, found);
        dfs(b, r - 1, c, x, found);
        dfs(b, r, c + 1, x, found);
        dfs(b, r, c - 1, x, found);
        b[r][c] = ch;
    }
    // endregion wordsearch
}
