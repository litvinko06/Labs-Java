package com.company.bank;

/**
 * Банківський рахунок. Методи не синхронізовані самі по собі:
 * усі зміни балансу виконуються лише в Bank.transfer під замками обох рахунків.
 */
public class Account {

    private final int id;
    private long balance;

    public Account(int id, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Початковий баланс не може бути від'ємним");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    /** Баланс читається під замком рахунку, щоб бачити останнє записане значення. */
    public long getBalance() {
        synchronized (this) {
            return balance;
        }
    }

    void withdraw(long amount) {
        if (amount > balance) {
            throw new IllegalStateException("Недостатньо коштів на рахунку " + id);
        }
        balance -= amount;
    }

    void deposit(long amount) {
        balance += amount;
    }

    @Override
    public String toString() {
        return "Рахунок #" + id + ": " + getBalance();
    }
}
