package dsa.testing;

import java.util.Objects;

/** A tiny dependency-free assertion helper so tests run with plain `java`. */
public final class Check {
    private Check() {}

    public static int passed = 0;

    public static void eq(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual))
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + actual + ">");
        passed++;
    }

    public static void isTrue(boolean cond, String what) {
        if (!cond) throw new AssertionError(what);
        passed++;
    }

    public static void throwsAny(Runnable r, String what) {
        try {
            r.run();
        } catch (RuntimeException expected) {
            passed++;
            return;
        }
        throw new AssertionError(what + ": expected an exception");
    }
}
