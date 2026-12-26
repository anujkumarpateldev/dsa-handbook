package dsa.basics;

/**
 * The recurrences from the "Deriving complexity" lesson, evaluated directly from their
 * definition with T(1) = 1. The tests compare each one with its closed form.
 */
public final class Recurrences {
    private Recurrences() {}

    // region recurrences
    /** T(n) = T(n/2) + 1. Closed form for n = 2^k: log2(n) + 1. */
    static long halve(long n) {
        return n == 1 ? 1 : halve(n / 2) + 1;
    }

    /** T(n) = T(n/2) + n. Closed form for n = 2^k: 2n - 1. */
    static long halvePlusLinear(long n) {
        return n == 1 ? 1 : halvePlusLinear(n / 2) + n;
    }

    /** T(n) = 2T(n/2) + 1. Closed form for n = 2^k: 2n - 1. */
    static long twoHalves(long n) {
        return n == 1 ? 1 : 2 * twoHalves(n / 2) + 1;
    }

    /** T(n) = 2T(n/2) + n. Closed form for n = 2^k: n log2(n) + n. */
    static long twoHalvesPlusLinear(long n) {
        return n == 1 ? 1 : 2 * twoHalvesPlusLinear(n / 2) + n;
    }

    /** T(n) = 3T(n/2) + n. Closed form for n = 2^k: 3 * 3^k - 2n. */
    static long threeHalvesPlusLinear(long n) {
        return n == 1 ? 1 : 3 * threeHalvesPlusLinear(n / 2) + n;
    }

    /** T(n) = T(n-1) + 1. Closed form: n. */
    static long minusOne(long n) {
        return n == 1 ? 1 : minusOne(n - 1) + 1;
    }

    /** T(n) = T(n-1) + n. Closed form: n(n+1)/2. */
    static long minusOnePlusLinear(long n) {
        return n == 1 ? 1 : minusOnePlusLinear(n - 1) + n;
    }

    /** T(n) = 2T(n-1) + 1. Closed form: 2^n - 1. */
    static long twoMinusOne(long n) {
        return n == 1 ? 1 : 2 * twoMinusOne(n - 1) + 1;
    }
    // endregion recurrences
}
