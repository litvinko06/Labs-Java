package com.company.lambda;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PerfectNumbersTest {

    private static long bruteForceSum(long n) {
        long sum = 0;
        for (long i = 1; i < n; i++) {
            if (n % i == 0) {
                sum += i;
            }
        }
        return sum;
    }

    @Test
    public void testSumOfProperDivisors() {
        assertEquals(0, PerfectNumbers.SUM_OF_PROPER_DIVISORS.applyAsLong(1));
        assertEquals(1, PerfectNumbers.SUM_OF_PROPER_DIVISORS.applyAsLong(13));   // просте
        assertEquals(16, PerfectNumbers.SUM_OF_PROPER_DIVISORS.applyAsLong(12));
        assertEquals(4, PerfectNumbers.SUM_OF_PROPER_DIVISORS.applyAsLong(9));    // корінь один раз
    }

    @Test
    public void testSumMatchesBruteForce() {
        for (long n = 1; n <= 2000; n++) {
            assertEquals(bruteForceSum(n), PerfectNumbers.SUM_OF_PROPER_DIVISORS.applyAsLong(n), "n = " + n);
        }
    }

    @Test
    public void testIsPerfect() {
        assertTrue(PerfectNumbers.IS_PERFECT.test(6));
        assertTrue(PerfectNumbers.IS_PERFECT.test(28));
        assertTrue(PerfectNumbers.IS_PERFECT.test(496));
        assertTrue(PerfectNumbers.IS_PERFECT.test(8128));
        assertFalse(PerfectNumbers.IS_PERFECT.test(1));
        assertFalse(PerfectNumbers.IS_PERFECT.test(12));
        assertFalse(PerfectNumbers.IS_PERFECT.test(8127));
    }

    @Test
    public void testFindPerfectNumbers() {
        assertArrayEquals(new long[]{}, PerfectNumbers.findPerfectNumbers(1));
        assertArrayEquals(new long[]{}, PerfectNumbers.findPerfectNumbers(5));
        assertArrayEquals(new long[]{6}, PerfectNumbers.findPerfectNumbers(6));
        assertArrayEquals(new long[]{6, 28, 496, 8128}, PerfectNumbers.findPerfectNumbers(10_000));
        assertArrayEquals(new long[]{6, 28, 496, 8128}, PerfectNumbers.findPerfectNumbers(PerfectNumbers.MAX_LIMIT));
        assertThrows(IllegalArgumentException.class, () -> PerfectNumbers.findPerfectNumbers(0));
    }

    @Test
    public void testDecomposition() {
        assertEquals("6 = 1 + 2 + 3", PerfectNumbers.DECOMPOSITION.apply(6));
        assertEquals("28 = 1 + 2 + 4 + 7 + 14", PerfectNumbers.DECOMPOSITION.apply(28));
    }

    @Test
    public void testLimitValidation() {
        assertTrue(PerfectNumbers.IS_VALID_LIMIT.test("1"));
        assertTrue(PerfectNumbers.IS_VALID_LIMIT.test(" 10000 "));
        assertTrue(PerfectNumbers.IS_VALID_LIMIT.test("1000000"));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test("0"));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test("-5"));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test("1000001"));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test("abc"));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test(""));
        assertFalse(PerfectNumbers.IS_VALID_LIMIT.test(null));
    }
}
