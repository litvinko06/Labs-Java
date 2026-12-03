package com.company.forkjoin;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

public class ForkJoinSumMain {

    public static final int SIZE = 1_000_000;
    public static final int MAX_VALUE = 100;

    public static int[] createArray(int size, Random random) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(MAX_VALUE + 1);
        }
        return array;
    }

    public static long forkJoinSum(int[] array, ForkJoinPool pool) {
        return pool.invoke(new SumTask(array));
    }

    public static long sequentialSum(int[] array) {
        long sum = 0;
        for (int v : array) {
            sum += v;
        }
        return sum;
    }

    private static final int RUNS = 10;

    public static void main(String[] args) {
        int[] array = createArray(SIZE, new Random());
        // власний пул на всі ядра (спільний commonPool використовує на одне ядро менше)
        ForkJoinPool pool = new ForkJoinPool(Runtime.getRuntime().availableProcessors());

        System.out.printf(Locale.US, "Масив: %,d елементів від 0 до %d%n", array.length, MAX_VALUE);
        System.out.print("Перші 20 елементів:");
        for (int i = 0; i < 20; i++) {
            System.out.print(" " + array[i]);
        }
        System.out.println();
        System.out.println("Потоків у пулі ForkJoin: " + pool.getParallelism());
        System.out.println("Поріг поділу: частини, менші за " + SumTask.THRESHOLD + " елементів, сумуються циклом");

        long parallel = forkJoinSum(array, pool);
        long sequential = sequentialSum(array);
        System.out.printf(Locale.US, "Сума (ForkJoin):     %,d%n", parallel);
        System.out.printf(Locale.US, "Сума (послідовно):   %,d%n", sequential);
        System.out.printf(Locale.US, "Середнє значення:    %.4f%n", (double) parallel / array.length);
        System.out.println(parallel == sequential ? "Результати збігаються." : "ПОМИЛКА: результати різні!");

        for (int i = 0; i < RUNS; i++) {          // «розігрів» JIT-компілятора
            forkJoinSum(array, pool);
            sequentialSum(array);
        }
        System.out.printf(Locale.US, "Середній час за %d запусків: ForkJoin %.2f мс, послідовно %.2f мс%n",
                RUNS, averageMillis(() -> forkJoinSum(array, pool)), averageMillis(() -> sequentialSum(array)));
        pool.shutdown();
    }

    private static double averageMillis(Runnable action) {
        long start = System.nanoTime();
        for (int i = 0; i < RUNS; i++) {
            action.run();
        }
        return (System.nanoTime() - start) / 1e6 / RUNS;
    }
}
