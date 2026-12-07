package dsa.trees.heaps;

import static dsa.testing.Check.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class HeapsTest {
    public static void main(String[] args) {
        binaryHeap();
        heapifyAndSort();
        dary();
        indexed();
        leftist();
        patterns();
        System.out.println("HeapsTest: " + dsa.testing.Check.passed + " checks passed");
    }

    static void binaryHeap() {
        Random rnd = new Random(1);
        for (int t = 0; t < 100; t++) {
            BinaryHeap h = new BinaryHeap();
            PriorityQueue<Integer> ref = new PriorityQueue<>();
            for (int op = 0; op < 300; op++) {
                if (ref.isEmpty() || rnd.nextInt(3) > 0) {
                    int x = rnd.nextInt(100) - 50;
                    h.push(x);
                    ref.offer(x);
                } else {
                    eq(ref.poll(), h.pop(), "pop");
                }
                isTrue(h.isValid(), "heap order");
                eq(ref.size(), h.size(), "size");
                if (!ref.isEmpty()) eq(ref.peek(), h.peek(), "peek");
            }
        }
        throwsAny(() -> new BinaryHeap().pop(), "empty pop");
    }

    static void heapifyAndSort() {
        Random rnd = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a = new int[rnd.nextInt(60)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(30);
            BinaryHeap h = BinaryHeap.heapify(a);
            isTrue(h.isValid(), "heapify order");
            int[] sorted = a.clone();
            Arrays.sort(sorted);
            int[] drained = new int[a.length];
            for (int i = 0; i < a.length; i++) drained[i] = h.pop();
            eq(Arrays.toString(sorted), Arrays.toString(drained), "drain is sorted");
            int[] b = a.clone();
            HeapSort.sort(b);
            eq(Arrays.toString(sorted), Arrays.toString(b), "heapsort");
        }
        // heapify cost: count sift-down moves on a worst-case (descending) input
        int n = 1 << 16;
        int[] desc = new int[n];
        for (int i = 0; i < n; i++) desc[i] = n - i;
        BinaryHeap h = BinaryHeap.heapify(desc);
        isTrue(h.isValid(), "heapify descending");
    }

    static void dary() {
        Random rnd = new Random(3);
        for (int d = 2; d <= 8; d++) {
            DaryHeap h = new DaryHeap(d);
            PriorityQueue<Integer> ref = new PriorityQueue<>();
            for (int op = 0; op < 2000; op++) {
                if (ref.isEmpty() || rnd.nextInt(3) > 0) {
                    int x = rnd.nextInt(1000);
                    h.push(x);
                    ref.offer(x);
                } else eq(ref.poll(), h.pop(), "d-ary pop d=" + d);
            }
        }
    }

    static void indexed() {
        IndexedMinPQ pq = new IndexedMinPQ(10);
        pq.push(3, 30);
        pq.push(5, 50);
        pq.push(7, 70);
        pq.decreaseKey(7, 10);
        eq(7, pq.pop(), "decreased key comes first");
        throwsAny(() -> pq.decreaseKey(3, 99), "increase rejected");
        eq(3, pq.pop(), "then 3");
        isTrue(!pq.contains(3) && pq.contains(5), "contains");

        // Dijkstra vs Bellman-Ford on random graphs
        Random rnd = new Random(4);
        for (int t = 0; t < 100; t++) {
            int n = 1 + rnd.nextInt(30);
            List<List<int[]>> edges = new ArrayList<>();
            for (int i = 0; i < n; i++) edges.add(new ArrayList<>());
            int m = rnd.nextInt(n * 4);
            List<int[]> all = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                int u = rnd.nextInt(n), v = rnd.nextInt(n), w = rnd.nextInt(20);
                edges.get(u).add(new int[] {v, w});
                all.add(new int[] {u, v, w});
            }
            int[][] adj = new int[n][];
            for (int u = 0; u < n; u++) {
                adj[u] = new int[edges.get(u).size() * 2];
                for (int i = 0; i < edges.get(u).size(); i++) {
                    adj[u][2 * i] = edges.get(u).get(i)[0];
                    adj[u][2 * i + 1] = edges.get(u).get(i)[1];
                }
            }
            long[] bf = new long[n];
            Arrays.fill(bf, Long.MAX_VALUE);
            bf[0] = 0;
            for (int r = 0; r < n; r++)
                for (int[] e : all)
                    if (bf[e[0]] != Long.MAX_VALUE && bf[e[0]] + e[2] < bf[e[1]]) bf[e[1]] = bf[e[0]] + e[2];
            eq(Arrays.toString(bf), Arrays.toString(IndexedMinPQ.dijkstra(adj, 0)), "dijkstra = bellman-ford");
        }
    }

    static void leftist() {
        Random rnd = new Random(5);
        for (int t = 0; t < 100; t++) {
            LeftistHeap a = new LeftistHeap(), b = new LeftistHeap();
            PriorityQueue<Integer> ref = new PriorityQueue<>();
            for (int i = 0; i < 50; i++) { int x = rnd.nextInt(100); a.push(x); ref.offer(x); }
            for (int i = 0; i < 50; i++) { int x = rnd.nextInt(100); b.push(x); ref.offer(x); }
            a.meld(b);
            isTrue(a.isValid(), "leftist property");
            eq(0, b.size(), "other emptied");
            while (!ref.isEmpty()) eq(ref.poll(), a.pop(), "leftist pop");
        }
    }

    static void patterns() {
        eq(5, HeapPatterns.kthLargest(new int[] {3, 2, 1, 5, 6, 4}, 2), "lc 215 ex 1");
        eq(4, HeapPatterns.kthLargest(new int[] {3, 2, 3, 1, 2, 4, 5, 5, 6}, 4), "lc 215 ex 2");
        eq(List.of(1, 2), HeapPatterns.topKFrequent(new int[] {1, 1, 1, 2, 2, 3}, 2), "lc 347");
        eq("[1, 1, 2, 3, 4, 4, 5, 6]", Arrays.toString(HeapPatterns.mergeKSorted(new int[][] {{1, 4, 5}, {1, 3, 4}, {2, 6}, {}})), "lc 23");

        Random rnd = new Random(6);
        HeapPatterns.MedianFinder mf = new HeapPatterns.MedianFinder();
        List<Integer> seen = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            int x = rnd.nextInt(1000) - 500;
            mf.addNum(x);
            seen.add(x);
            List<Integer> s = new ArrayList<>(seen);
            s.sort(null);
            double want = s.size() % 2 == 1 ? s.get(s.size() / 2) : (s.get(s.size() / 2 - 1) + s.get(s.size() / 2)) / 2.0;
            eq(want, mf.findMedian(), "median");
        }

        int[][] closest = HeapPatterns.kClosest(new int[][] {{3, 3}, {5, -1}, {-2, 4}}, 2);
        Arrays.sort(closest, (p, q) -> p[0] - q[0]);
        eq("[[-2, 4], [3, 3]]", Arrays.deepToString(closest), "lc 973");

        eq(2, HeapPatterns.minMeetingRooms(new int[][] {{0, 30}, {5, 10}, {15, 20}}), "lc 253 ex 1");
        eq(1, HeapPatterns.minMeetingRooms(new int[][] {{7, 10}, {2, 4}}), "lc 253 ex 2");
        for (int t = 0; t < 200; t++) {
            int n = rnd.nextInt(20);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int s = rnd.nextInt(50); iv[i] = new int[] {s, s + 1 + rnd.nextInt(20)}; }
            int brute = 0;
            for (int time = 0; time < 80; time++) {
                int c = 0;
                for (int[] m : iv) if (m[0] <= time && time < m[1]) c++;
                brute = Math.max(brute, c);
            }
            eq(brute, HeapPatterns.minMeetingRooms(iv), "rooms vs brute force");
        }

        for (String s : new String[] {"aab", "aaab", "vvvlo", "a", "aabbcc", "aaabbbccc"}) {
            String r = HeapPatterns.reorganizeString(s);
            int[] cnt = new int[26];
            for (char c : s.toCharArray()) cnt[c - 'a']++;
            int max = Arrays.stream(cnt).max().getAsInt();
            boolean possible = max <= (s.length() + 1) / 2;
            eq(possible, !r.isEmpty(), "possible? " + s);
            if (possible) {
                char[] x = r.toCharArray(), y = s.toCharArray();
                Arrays.sort(x);
                Arrays.sort(y);
                isTrue(Arrays.equals(x, y), "same letters " + s);
                for (int i = 1; i < r.length(); i++) isTrue(r.charAt(i) != r.charAt(i - 1), "no adjacent equal " + r);
            }
        }
    }
}
