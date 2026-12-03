package com.company.bank;

/**
 * Банк з потокобезпечним переказом коштів.
 *
 * Замість неіснуючої в Java конструкції atomic переказ виконується під
 * двома вкладеними блоками synchronized — на обох рахунках.
 *
 * Як уникнуто deadlock: якщо потік 1 переказує A → B і блокує спершу A,
 * а потік 2 переказує B → A і блокує спершу B, обидва чекатимуть одне одного
 * вічно. Тому рахунки завжди блокуються в одному глобальному порядку —
 * за зростанням id, незалежно від напрямку переказу. Тоді циклічного
 * очікування виникнути не може.
 */
public class Bank {

    private final Account[] accounts;

    public Bank(Account[] accounts) {
        this.accounts = accounts.clone();
    }

    /**
     * Переказує amount з рахунку from на рахунок to.
     *
     * @return true, якщо переказ виконано; false, якщо на рахунку from недостатньо коштів
     *         (баланс не може стати від'ємним) або from і to — той самий рахунок
     */
    public boolean transfer(Account from, Account to, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума переказу має бути додатною: " + amount);
        }
        if (from == to) {
            return false;                       // переказ самому собі нічого не змінює
        }
        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() < amount) {   // перевірка всередині замків — без гонки
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            }
        }
    }

    public Account getAccount(int index) {
        return accounts[index];
    }

    public int size() {
        return accounts.length;
    }

    /** Сума грошей на всіх рахунках (викликати, коли перекази завершено). */
    public long totalBalance() {
        long total = 0;
        for (Account a : accounts) {
            total += a.getBalance();
        }
        return total;
    }
}
