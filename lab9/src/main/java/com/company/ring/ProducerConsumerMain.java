package com.company.ring;

/**
 * Task 2. Виробники і споживачі з двома кільцевими буферами.
 *  - 5 потоків-демонів генерують рядки в перший буфер;
 *  - 2 потоки-демони перекладають рядки з першого буфера в другий;
 *  - основний потік вичитує і друкує 100 повідомлень із другого буфера.
 * Коли main завершується, JVM зупиняє потоки-демони, і програма закінчує роботу.
 */
public class ProducerConsumerMain {

    public static final int PRODUCERS = 5;
    public static final int TRANSLATORS = 2;
    public static final int MESSAGES_TO_PRINT = 100;
    public static final int BUFFER_CAPACITY = 10;

    public static void main(String[] args) throws InterruptedException {
        RingBuffer<String> first = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> second = new RingBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCERS; i++) {
            startDaemon(producer(i, first), "Виробник-" + i);
        }
        for (int i = 1; i <= TRANSLATORS; i++) {
            startDaemon(translator(PRODUCERS + i, first, second), "Перекладач-" + i);
        }

        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            System.out.printf("%3d. %s%n", i, second.take());
        }
        System.out.println("Основний потік вичитав " + MESSAGES_TO_PRINT
                + " повідомлень і завершується; потоки-демони зупиняться разом з ним.");
    }

    /** Потік № number безкінечно генерує повідомлення в буфер. */
    static Runnable producer(int number, RingBuffer<String> out) {
        return () -> {
            try {
                for (int message = 1; ; message++) {
                    out.put("Потік № " + number + " згенерував повідомлення " + message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    /** Потік № number перекладає рядки з буфера in у буфер out. */
    static Runnable translator(int number, RingBuffer<String> in, RingBuffer<String> out) {
        return () -> {
            try {
                while (true) {
                    String original = in.take();
                    out.put("Потік № " + number + " переклав повідомлення «" + original + "»");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    private static void startDaemon(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);    // інакше JVM чекала б на ці безкінечні потоки і програма не завершилася б
        thread.start();
    }
}
