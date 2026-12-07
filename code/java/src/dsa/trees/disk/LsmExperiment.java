package dsa.trees.disk;

import java.util.Random;

/**
 * Write and read amplification of the mini LSM tree for different fan-outs.
 * Run: java -cp code/java/build dsa.trees.disk.LsmExperiment
 */
public final class LsmExperiment {
    private LsmExperiment() {}

    public static void main(String[] args) {
        int n = 1_000_000;
        System.out.println("fanout  write-amp  avg runs at read  runs probed/get  skipped by bloom/get");
        for (int fanout : new int[] {2, 4, 8, 16}) {
            LsmTree lsm = new LsmTree(10_000, fanout);
            Random rnd = new Random(1);
            long runsSeen = 0;
            for (int i = 0; i < n; i++) {
                lsm.put(rnd.nextInt(n), "v");
                if (i % 100 == 0) runsSeen += lsm.runCount();
            }
            int gets = 100_000;
            for (int i = 0; i < gets; i++) lsm.get(rnd.nextInt(2 * n));   // half are misses
            System.out.printf("%6d %10.2f %17.2f %16.2f %20.2f%n", fanout, lsm.writeAmplification(),
                    runsSeen / (n / 100.0), (double) lsm.runsProbed / gets, (double) lsm.runsSkippedByBloom / gets);
        }
    }
}
