package com.company.ring;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RingBufferTest {

    @Test
    public void testFifoAndWrapAround() throws InterruptedException {
        RingBuffer<Integer> buffer = new RingBuffer<>(3);
        assertTrue(buffer.isEmpty());
        for (int round = 0; round < 5; round++) {      // індекси кілька разів проходять коло
            buffer.put(1);
            buffer.put(2);
            buffer.put(3);
            assertTrue(buffer.isFull());
            assertEquals(3, buffer.size());
            assertEquals(1, buffer.take());
            assertEquals(2, buffer.take());
            assertEquals(3, buffer.take());
            assertTrue(buffer.isEmpty());
        }
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testTakeWaitsForData() throws InterruptedException {
        RingBuffer<String> buffer = new RingBuffer<>(2);
        String[] received = new String[1];
        Thread consumer = new Thread(() -> {
            try {
                received[0] = buffer.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        consumer.start();
        Thread.sleep(200);
        assertTrue(consumer.isAlive());                 // чекає, бо буфер порожній
        buffer.put("дані");
        consumer.join();
        assertEquals("дані", received[0]);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testPutWaitsForSpace() throws InterruptedException {
        RingBuffer<Integer> buffer = new RingBuffer<>(1);
        buffer.put(1);
        AtomicBoolean added = new AtomicBoolean(false);
        Thread producer = new Thread(() -> {
            try {
                buffer.put(2);
                added.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();
        Thread.sleep(200);
        assertFalse(added.get());                       // чекає, бо буфер повний
        assertEquals(1, buffer.take());
        producer.join();
        assertTrue(added.get());
        assertEquals(2, buffer.take());
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void testManyProducersAndConsumersLoseNothing() throws InterruptedException {
        RingBuffer<Integer> buffer = new RingBuffer<>(5);
        int producers = 4;
        int perProducer = 10_000;
        Set<Integer> received = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[producers + 3];
        for (int p = 0; p < producers; p++) {
            int base = p * perProducer;
            threads[p] = new Thread(() -> {
                try {
                    for (int i = 0; i < perProducer; i++) {
                        buffer.put(base + i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        int total = producers * perProducer;
        int[] perConsumer = {13_334, 13_333, 13_333};   // разом — рівно total
        for (int c = 0; c < 3; c++) {
            int count = perConsumer[c];
            threads[producers + c] = new Thread(() -> {
                try {
                    for (int i = 0; i < count; i++) {
                        assertTrue(received.add(buffer.take()));   // жодного дубліката
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        assertEquals(total, received.size());           // жодного загубленого
        assertTrue(buffer.isEmpty());
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    public void testProducerConsumerPipeline() throws InterruptedException {
        RingBuffer<String> first = new RingBuffer<>(10);
        RingBuffer<String> second = new RingBuffer<>(10);
        for (int i = 1; i <= 5; i++) {
            Thread t = new Thread(ProducerConsumerMain.producer(i, first));
            t.setDaemon(true);
            t.start();
        }
        for (int i = 6; i <= 7; i++) {
            Thread t = new Thread(ProducerConsumerMain.translator(i, first, second));
            t.setDaemon(true);
            t.start();
        }
        Set<String> producersSeen = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String s = second.take();
            assertTrue(s.matches("Потік № [67] переклав повідомлення «Потік № [1-5] згенерував повідомлення \\d+»"), s);
            producersSeen.add(s.replaceAll(".*«Потік № (\\d).*", "$1"));
        }
        assertFalse(producersSeen.isEmpty());
    }

    @Test
    public void testInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new RingBuffer<String>(0));
        assertThrows(IllegalArgumentException.class, () -> new RingBuffer<String>(1).put(null));
    }
}
