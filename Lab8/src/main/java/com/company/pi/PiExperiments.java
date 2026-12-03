package com.company.pi;

import java.util.Locale;


public class PiExperiments {

    public static void main(String[] args) {
        System.out.println("Процесорних ядер доступно: " + Runtime.getRuntime().availableProcessors());

        System.out.println("\n1) Вплив кількості ітерацій (1 потік, зерно 42):");
        System.out.printf("%15s %12s %12s%n", "ітерацій", "π", "похибка");
        for (long n = 1_000; n <= 1_000_000_000L; n *= 10) {
            ParallelMonteCarloPi.Result r = ParallelMonteCarloPi.estimate(1, n, 42);
            System.out.printf(Locale.US, "%,15d %12.7f %12.7f%n", n, r.getPi(), Math.abs(r.getPi() - Math.PI));
        }

        System.out.println("\n2) Вплив кількості потоків на результат (10 000 000 ітерацій, зерно 42):");
        System.out.printf("%8s %12s%n", "потоків", "π");
        for (int t : new int[]{1, 2, 4, 8}) {
            ParallelMonteCarloPi.Result r = ParallelMonteCarloPi.estimate(t, 10_000_000, 42);
            System.out.printf(Locale.US, "%8d %12.7f%n", t, r.getPi());
        }

        System.out.println("\n3) Вплив кількості потоків на час (1 000 000 000 ітерацій):");
        System.out.printf("%8s %12s %10s%n", "потоків", "час, мс", "прискор.");
        ParallelMonteCarloPi.estimate(2, 50_000_000, 1);   // «розігрів» JIT-компілятора
        double base = 0;
        for (int t : new int[]{1, 2, 4, 8}) {
            ParallelMonteCarloPi.Result r = ParallelMonteCarloPi.estimate(t, ParallelMonteCarloPi.ITERATIONS, 42);
            if (t == 1) {
                base = r.getMillis();
            }
            System.out.printf(Locale.US, "%8d %12.1f %9.2fx%n", t, r.getMillis(), base / r.getMillis());
        }
    }
}
