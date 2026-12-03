package com.company.pi;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


public class ParallelMonteCarloPi {

    public static final long ITERATIONS = 1_000_000_000L;
    public static final long DEFAULT_SEED = 42L;

    public static final class Result {
        private final double pi;
        private final long inside;
        private final long iterations;
        private final int threads;
        private final double millis;

        Result(double pi, long inside, long iterations, int threads, double millis) {
            this.pi = pi;
            this.inside = inside;
            this.iterations = iterations;
            this.threads = threads;
            this.millis = millis;
        }

        public double getPi() {
            return pi;
        }

        public long getInside() {
            return inside;
        }

        public long getIterations() {
            return iterations;
        }

        public int getThreads() {
            return threads;
        }

        public double getMillis() {
            return millis;
        }
    }

    public static Result estimate(int threads, long iterations, long seed) {
        if (threads < 1) {
            throw new IllegalArgumentException("Кількість потоків має бути не менше 1: " + threads);
        }
        if (iterations < 1) {
            throw new IllegalArgumentException("Кількість ітерацій має бути не менше 1: " + iterations);
        }
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        long start = System.nanoTime();
        try {
            List<Future<Long>> parts = new ArrayList<>();
            long perThread = iterations / threads;
            long remainder = iterations % threads;     // залишок розподіляємо по одній точці на перші потоки
            for (int t = 0; t < threads; t++) {
                long count = perThread + (t < remainder ? 1 : 0);
                parts.add(pool.submit(countInside(count, seed + t)));
            }
            long inside = 0;
            for (Future<Long> part : parts) {
                inside += part.get();                  // чекаємо завершення кожного потоку
            }
            double millis = (System.nanoTime() - start) / 1_000_000.0;
            return new Result(4.0 * inside / iterations, inside, iterations, threads, millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Обчислення перервано", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Помилка в робочому потоці", e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    static Callable<Long> countInside(long count, long seed) {
        return () -> {
            SplittableRandom random = new SplittableRandom(seed);
            long inside = 0;
            for (long i = 0; i < count; i++) {
                double x = random.nextDouble();
                double y = random.nextDouble();
                if (x * x + y * y <= 1.0) {
                    inside++;
                }
            }
            return inside;
        };
    }

    public static String format(Result r) {
        return String.format(Locale.US, "PI is %.5f%nTHREADS %d%nITERATIONS %,d%nTIME %.2fms",
                r.getPi(), r.getThreads(), r.getIterations(), r.getMillis());
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Використання: java com.company.pi.ParallelMonteCarloPi <кількість потоків>");
            return;
        }
        int threads;
        try {
            threads = Integer.parseInt(args[0].trim());
        } catch (NumberFormatException e) {
            System.out.println("Кількість потоків має бути цілим числом: " + args[0]);
            return;
        }
        if (threads < 1 || threads > 1024) {
            System.out.println("Кількість потоків має бути від 1 до 1024.");
            return;
        }
        System.out.println(format(estimate(threads, ITERATIONS, DEFAULT_SEED)));
    }
}
