package com.company.pi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ParallelMonteCarloPiTest {

    @Test
    public void testEstimateIsCloseToPi() {
        ParallelMonteCarloPi.Result r = ParallelMonteCarloPi.estimate(4, 20_000_000, 7);
        assertEquals(Math.PI, r.getPi(), 0.002);
        assertEquals(20_000_000, r.getIterations());
        assertEquals(4, r.getThreads());
    }

    @Test
    public void testSameSeedAndThreadsGiveSameResult() {
        long a = ParallelMonteCarloPi.estimate(3, 1_000_000, 42).getInside();
        long b = ParallelMonteCarloPi.estimate(3, 1_000_000, 42).getInside();
        assertEquals(a, b);
    }

    @Test
    public void testRemainderIsDistributed() {
        // 10 точок на 3 потоки: 4 + 3 + 3 — жодна точка не губиться
        long expected = 0;
        for (int t = 0; t < 3; t++) {
            try {
                expected += ParallelMonteCarloPi.countInside(t == 0 ? 4 : 3, 5 + t).call();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        }
        assertEquals(expected, ParallelMonteCarloPi.estimate(3, 10, 5).getInside());
    }

    @Test
    public void testMoreThreadsThanIterations() {
        ParallelMonteCarloPi.Result r = ParallelMonteCarloPi.estimate(8, 3, 1);
        assertTrue(r.getInside() >= 0 && r.getInside() <= 3);
    }

    @Test
    public void testInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> ParallelMonteCarloPi.estimate(0, 100, 1));
        assertThrows(IllegalArgumentException.class, () -> ParallelMonteCarloPi.estimate(2, 0, 1));
    }

    @Test
    public void testOutputFormat() {
        String text = ParallelMonteCarloPi.format(ParallelMonteCarloPi.estimate(2, 1_000_000, 1));
        String[] lines = text.split("\\R");
        assertEquals(4, lines.length);
        assertTrue(lines[0].matches("PI is 3\\.\\d{5}"));
        assertEquals("THREADS 2", lines[1]);
        assertEquals("ITERATIONS 1,000,000", lines[2]);
        assertTrue(lines[3].matches("TIME \\d+\\.\\d{2}ms"));
    }
}
