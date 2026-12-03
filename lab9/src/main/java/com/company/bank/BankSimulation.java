package com.company.bank;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Task 1. Перевірка Bank.transfer у багатопотоковому середовищі:
 * сума грошей у банку до переказів і після повинна збігатися.
 */
public class BankSimulation {

    public static final int ACCOUNTS = 200;
    public static final int THREADS = 5_000;
    public static final int TRANSFERS_PER_THREAD = 100;
    public static final int MAX_INITIAL_BALANCE = 10_000;
    public static final int MAX_TRANSFER = 1_000;

    /** Результат моделювання. */
    public static final class Result {
        public final long totalBefore;
        public final long totalAfter;
        public final int successful;
        public final int rejected;
        public final boolean anyNegative;
        public final double millis;

        Result(long totalBefore, long totalAfter, int successful, int rejected, boolean anyNegative, double millis) {
            this.totalBefore = totalBefore;
            this.totalAfter = totalAfter;
            this.successful = successful;
            this.rejected = rejected;
            this.anyNegative = anyNegative;
            this.millis = millis;
        }
    }

    public static Bank createBank(int accounts, Random random) {
        Account[] array = new Account[accounts];
        for (int i = 0; i < accounts; i++) {
            array[i] = new Account(i, random.nextInt(MAX_INITIAL_BALANCE + 1));
        }
        return new Bank(array);
    }

    /** Запускає threads потоків, кожен робить transfersPerThread випадкових переказів. */
    public static Result run(Bank bank, int threads, int transfersPerThread) throws InterruptedException {
        long before = bank.totalBalance();
        AtomicInteger successful = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);       // усі потоки стартують одночасно
        CountDownLatch done = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    ThreadLocalRandom random = ThreadLocalRandom.current();
                    for (int i = 0; i < transfersPerThread; i++) {
                        Account from = bank.getAccount(random.nextInt(bank.size()));
                        Account to = bank.getAccount(random.nextInt(bank.size()));
                        int amount = 1 + random.nextInt(MAX_TRANSFER);
                        if (bank.transfer(from, to, amount)) {
                            successful.incrementAndGet();
                        } else {
                            rejected.incrementAndGet();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
            thread.start();
        }
        long startTime = System.nanoTime();
        start.countDown();
        done.await();                                       // чекаємо закінчення всіх переказів
        double millis = (System.nanoTime() - startTime) / 1e6;

        boolean anyNegative = false;
        for (int i = 0; i < bank.size(); i++) {
            anyNegative |= bank.getAccount(i).getBalance() < 0;
        }
        return new Result(before, bank.totalBalance(), successful.get(), rejected.get(), anyNegative, millis);
    }

    public static void main(String[] args) throws InterruptedException {
        Bank bank = createBank(ACCOUNTS, new Random());
        System.out.printf(Locale.US, "Рахунків: %d, потоків: %,d, переказів у кожному потоці: %d%n",
                ACCOUNTS, THREADS, TRANSFERS_PER_THREAD);
        System.out.println("Приклади рахунків: " + bank.getAccount(0) + "; " + bank.getAccount(1)
                + "; " + bank.getAccount(2));

        Result r = run(bank, THREADS, TRANSFERS_PER_THREAD);

        System.out.printf(Locale.US, "Сума в банку до переказів:    %,d%n", r.totalBefore);
        System.out.printf(Locale.US, "Сума в банку після переказів: %,d%n", r.totalAfter);
        System.out.printf(Locale.US, "Виконано переказів: %,d, відхилено (недостатньо коштів або той самий рахунок): %,d%n",
                r.successful, r.rejected);
        System.out.println("Від'ємні баланси: " + (r.anyNegative ? "Є — ПОМИЛКА!" : "немає"));
        System.out.printf(Locale.US, "Час: %.1f мс%n", r.millis);
        System.out.println(r.totalBefore == r.totalAfter
                ? "Суми збігаються — перекази виконано коректно."
                : "ПОМИЛКА: суми не збігаються!");
    }
}
