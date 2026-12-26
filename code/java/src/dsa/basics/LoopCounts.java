package dsa.basics;

/**
 * Loop shapes from the "Time complexity" lesson. Each method returns how many times
 * its innermost step ran, so the tests can compare the count with the formula.
 */
public final class LoopCounts {
    private LoopCounts() {}

    // region single
    /** One pass: n steps. */
    static long single(int n) {
        long steps = 0;
        for (int i = 0; i < n; i++) steps++;
        return steps;
    }
    // endregion single

    // region nested
    /** Independent nested loops: n * n steps. */
    static long nested(int n) {
        long steps = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) steps++;
        return steps;
    }
    // endregion nested

    // region triangular
    /** The inner loop depends on i (every pair i < j): n(n-1)/2 steps. */
    static long triangular(int n) {
        long steps = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) steps++;
        return steps;
    }
    // endregion triangular

    // region halving
    /** The variable is halved each time: floor(log2 n) steps. */
    static long halving(int n) {
        long steps = 0;
        for (int i = n; i > 1; i /= 2) steps++;
        return steps;
    }
    // endregion halving

    // region linearithmic
    /** A halving loop inside a linear loop: n * floor(log2 n) steps. */
    static long linearithmic(int n) {
        long steps = 0;
        for (int i = 0; i < n; i++)
            for (int j = n; j > 1; j /= 2) steps++;
        return steps;
    }
    // endregion linearithmic

    // region shrinking
    /** Looks like n log n, but the inner loop shrinks too: n + n/2 + n/4 + ... < 2n steps. */
    static long shrinking(int n) {
        long steps = 0;
        for (int size = n; size > 0; size /= 2)
            for (int j = 0; j < size; j++) steps++;
        return steps;
    }
    // endregion shrinking

    // region harmonic
    /** The inner loop jumps by i: n/1 + n/2 + ... + n/n, about n ln n steps. */
    static long harmonic(int n) {
        long steps = 0;
        for (int i = 1; i <= n; i++)
            for (int j = i; j <= n; j += i) steps++;
        return steps;
    }
    // endregion harmonic

    // region squareRoot
    /** Stops when i * i passes n: floor(sqrt n) steps. */
    static long squareRoot(int n) {
        long steps = 0;
        for (long i = 1; i * i <= n; i++) steps++;
        return steps;
    }
    // endregion squareRoot
}
