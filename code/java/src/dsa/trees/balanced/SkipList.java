package dsa.trees.balanced;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Skip list (Pugh, 1990): a sorted linked list with extra "express lanes".
 * Each node gets a random level; level i links skip about 2^i nodes.
 * Expected O(log n) search, insert and delete, with simple code and easy
 * lock-free variants (Java's ConcurrentSkipListMap).
 */
public class SkipList {
    private static final int MAX_LEVEL = 32;

    // region node
    private static final class Node {
        final int key;
        final Node[] next;

        Node(int key, int level) {
            this.key = key;
            this.next = new Node[level];
        }
    }

    private final Node head = new Node(Integer.MIN_VALUE, MAX_LEVEL);
    private int level = 1;          // levels currently in use
    private int size;
    private final Random rnd;

    public SkipList(long seed) {
        rnd = new Random(seed);
    }

    /** Level k with probability 2^-k: flip coins until tails. */
    private int randomLevel() {
        int lvl = 1;
        while (lvl < MAX_LEVEL && rnd.nextBoolean()) lvl++;
        return lvl;
    }
    // endregion node

    // region search
    /** Start at the top-left; move right while the next key is smaller, else drop a level. */
    public boolean contains(int key) {
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.next[i] != null && cur.next[i].key < key) cur = cur.next[i];
        }
        cur = cur.next[0];
        return cur != null && cur.key == key;
    }
    // endregion search

    // region insert
    public void insert(int key) {
        Node[] update = new Node[MAX_LEVEL];      // last node before `key` on each level
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.next[i] != null && cur.next[i].key < key) cur = cur.next[i];
            update[i] = cur;
        }
        if (cur.next[0] != null && cur.next[0].key == key) return;
        int lvl = randomLevel();
        for (int i = level; i < lvl; i++) update[i] = head;
        level = Math.max(level, lvl);
        Node n = new Node(key, lvl);
        for (int i = 0; i < lvl; i++) {           // splice into each level's list
            n.next[i] = update[i].next[i];
            update[i].next[i] = n;
        }
        size++;
    }
    // endregion insert

    public void delete(int key) {
        Node[] update = new Node[MAX_LEVEL];
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.next[i] != null && cur.next[i].key < key) cur = cur.next[i];
            update[i] = cur;
        }
        Node target = cur.next[0];
        if (target == null || target.key != key) return;
        for (int i = 0; i < target.next.length; i++) update[i].next[i] = target.next[i];
        while (level > 1 && head.next[level - 1] == null) level--;
        size--;
    }

    public int size() {
        return size;
    }

    public int levels() {
        return level;
    }

    /** Average number of next-pointers per node (expected 2 for p = 1/2). */
    public double pointersPerNode() {
        long total = 0;
        for (Node n = head.next[0]; n != null; n = n.next[0]) total += n.next.length;
        return size == 0 ? 0 : (double) total / size;
    }

    public List<Integer> keys() {
        List<Integer> out = new ArrayList<>();
        for (Node n = head.next[0]; n != null; n = n.next[0]) out.add(n.key);
        return out;
    }

    public boolean isValid() {
        for (int i = 0; i < level; i++) {
            Node prev = null;
            for (Node n = head.next[i]; n != null; n = n.next[i]) {
                if (prev != null && prev.key >= n.key) return false;
                if (n.next.length <= i) return false;
                prev = n;
            }
        }
        return true;
    }
}
