package com.banking.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates unique, human-readable account numbers.
 *
 * <p>Format: {@code ACC} followed by a zero-padded 7-digit sequence.
 * Example: {@code ACC0000001}, {@code ACC0000002}, …
 *
 * <p>{@link AtomicInteger} makes the counter thread-safe without
 * the overhead of a full synchronized block.
 */
public class AccountNumberGenerator {

    private static final AtomicInteger counter = new AtomicInteger(0);

    /**
     * Returns a unique account number for the current session.
     *
     * <p>For a production system the counter would be seeded from the
     * database maximum on start-up.  Call {@link #seed(int)} once after
     * opening the pool.
     */
    public static String generate() {
        int next = counter.incrementAndGet();
        return String.format("ACC%07d", next);
    }

    /**
     * Seeds the counter from the highest existing account id so that
     * numbers never repeat across restarts.
     */
    public static void seed(int highestExistingNumber) {
        counter.set(highestExistingNumber);
    }

    private AccountNumberGenerator() {}
}
