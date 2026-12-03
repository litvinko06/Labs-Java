package com.company.forkjoin;

import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.ForkJoinPool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SumTaskTest {

    private final ForkJoinPool pool = new ForkJoinPool(4);

    @Test
    public void testMatchesSequentialSum() {
        int[] array = ForkJoinSumMain.createArray(ForkJoinSumMain.SIZE, new Random(1));
        assertEquals(ForkJoinSumMain.sequentialSum(array), ForkJoinSumMain.forkJoinSum(array, pool));
    }

    @Test
    public void testSizesAroundThreshold() {
        Random random = new Random(2);
        for (int size : new int[]{0, 1, 19, 20, 21, 39, 40, 41, 1000, 999_999}) {
            int[] array = ForkJoinSumMain.createArray(size, random);
            assertEquals(ForkJoinSumMain.sequentialSum(array), ForkJoinSumMain.forkJoinSum(array, pool),
                    "size = " + size);
        }
    }

    @Test
    public void testKnownSum() {
        int[] array = new int[100];
        for (int i = 0; i < array.length; i++) {
            array[i] = i + 1;                       // 1 + 2 + ... + 100 = 5050
        }
        assertEquals(5050, ForkJoinSumMain.forkJoinSum(array, pool));
    }

    @Test
    public void testMaxValuesDoNotOverflow() {
        int[] array = new int[ForkJoinSumMain.SIZE];
        java.util.Arrays.fill(array, ForkJoinSumMain.MAX_VALUE);
        assertEquals(100L * ForkJoinSumMain.SIZE, ForkJoinSumMain.forkJoinSum(array, pool));
    }

    @Test
    public void testArrayValuesInRange() {
        int[] array = ForkJoinSumMain.createArray(100_000, new Random(3));
        boolean hasZero = false;
        boolean hasHundred = false;
        for (int v : array) {
            assertTrue(v >= 0 && v <= 100);
            hasZero |= v == 0;
            hasHundred |= v == 100;
        }
        assertTrue(hasZero && hasHundred);        // обидві межі діапазону включені
    }
}
