package dsa.trees.heaps;

import java.util.Random;

/**
 * Comparison counts for d-ary heaps under a Dijkstra-like workload
 * (many pushes, fewer pops). Run: java -cp code/java/build dsa.trees.heaps.HeapExperiment
 */
public final class HeapExperiment {
    private HeapExperiment() {}

    // region experiment
    public static long comparisons(int d, int pushes, int pops, long seed) {
        Random rnd = new Random(seed);
        DaryHeap h = new DaryHeap(d);
        for (int i = 0; i < pushes; i++) h.push(rnd.nextInt());
        for (int i = 0; i < pops; i++) h.pop();
        return h.comparisons;
    }
    // endregion experiment

    public static void main(String[] args) {
        int n = 1_000_000;
        System.out.println(" d   push n, pop n     push 4n, pop n");
        for (int d : new int[] {2, 3, 4, 8, 16}) {
            System.out.printf("%2d %12.2f %18.2f%n", d,
                    comparisons(d, n, n, 1) / (2.0 * n), comparisons(d, 4 * n, n, 1) / (5.0 * n));
        }
    }
}
