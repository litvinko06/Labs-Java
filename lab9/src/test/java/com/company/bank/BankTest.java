package com.company.bank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BankTest {

    @Test
    public void testSimpleTransfer() {
        Account a = new Account(1, 100);
        Account b = new Account(2, 50);
        Bank bank = new Bank(new Account[]{a, b});
        assertTrue(bank.transfer(a, b, 30));
        assertEquals(70, a.getBalance());
        assertEquals(80, b.getBalance());
        assertEquals(150, bank.totalBalance());
    }

    @Test
    public void testInsufficientFundsRejected() {
        Account a = new Account(1, 100);
        Account b = new Account(2, 0);
        Bank bank = new Bank(new Account[]{a, b});
        assertFalse(bank.transfer(a, b, 101));
        assertTrue(bank.transfer(a, b, 100));     // рівно весь баланс — можна
        assertEquals(0, a.getBalance());
        assertFalse(bank.transfer(a, b, 1));
    }

    @Test
    public void testSameAccountAndInvalidAmount() {
        Account a = new Account(1, 100);
        Bank bank = new Bank(new Account[]{a});
        assertFalse(bank.transfer(a, a, 10));
        assertEquals(100, a.getBalance());
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(a, a, 0));
        assertThrows(IllegalArgumentException.class, () -> new Account(2, -1));
    }

    /** Класична ситуація для deadlock: два потоки переказують у протилежних напрямках. */
    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    public void testOppositeTransfersDoNotDeadlock() throws InterruptedException {
        Account a = new Account(1, 1_000_000);
        Account b = new Account(2, 1_000_000);
        Bank bank = new Bank(new Account[]{a, b});
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                bank.transfer(a, b, 1);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                bank.transfer(b, a, 1);
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        assertEquals(2_000_000, bank.totalBalance());
    }

    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    public void testTotalPreservedUnderHeavyConcurrency() throws InterruptedException {
        Bank bank = BankSimulation.createBank(100, new Random(1));
        BankSimulation.Result r = BankSimulation.run(bank, 2_000, 100);
        assertEquals(r.totalBefore, r.totalAfter);
        assertFalse(r.anyNegative);
        assertEquals(2_000 * 100, r.successful + r.rejected);
        assertTrue(r.successful > 0);
    }

    /** Мало рахунків — максимальна конкуренція за ті самі замки. */
    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    public void testFewAccountsManyThreads() throws InterruptedException {
        Bank bank = BankSimulation.createBank(3, new Random(2));
        BankSimulation.Result r = BankSimulation.run(bank, 1_000, 200);
        assertEquals(r.totalBefore, r.totalAfter);
        assertFalse(r.anyNegative);
    }
}
