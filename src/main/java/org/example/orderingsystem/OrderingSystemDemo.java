package org.example.orderingsystem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderingSystemDemo {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        //testServices();
        //testBooking();
        //testProcessAll();
        //testProcessorAsync();
        //testBuildSummary();
        //testProcessAllAsync();
        testQueue();
    }

    private static void testServices() {
        InventoryService inventoryService = new InventoryService();
        Order order = new Order("A1", "JAN", new BigDecimal("49.99"));

        int errors = 0;
        for (int i = 0; i < 20; i++) {
            try {
                inventoryService.reserve(order);
                System.out.println("OK");
            } catch (RuntimeException e) {
                errors++;
                System.out.println(e.getMessage());
            }
        }
        System.out.println("LICZBA BŁĘDÓW: " + errors);
    }

    private static void testBooking() throws InterruptedException {
        BookingSystem bookingSystem = new BookingSystem();
        AtomicInteger successes = new AtomicInteger();

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            int number = i;

            Thread t = new Thread(() -> {
                for (int seat = 1; seat <= 5; seat++) {
                    boolean add = bookingSystem.reserve(seat, "KLIENT-" + number);
                    if (add) {
                        successes.incrementAndGet();
                    }
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        System.out.println("LICZBA UDANYCH REZRERWACJI: " + successes.get());
        System.out.println("LICZBA WOLNYCH MIEJSC: " + bookingSystem.availableCount());
        System.out.println("SUKCES: " + bookingSystem.reservations());

        BookingSystem b = new BookingSystem();
        Thread t1 = new Thread(() -> {
            System.out.println(b.reserveAdjacent(3, 4, "JAN"));
        });

        Thread t2 = new Thread(() -> {
            System.out.println(b.reserveAdjacent(5, 3, "ANNA"));
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println(b.reservations());
    }

    private static void testProcessAll() throws InterruptedException, ExecutionException {
        OrderProcessor processor = new OrderProcessor();

        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= 8; i++) {
            orders.add(new Order("A" + i, "KLIENT", new BigDecimal("49.99")));
        }

        List<OrderResult> results = processor.processAll(orders);

        for (OrderResult result : results) {
            System.out.println("ID: " + result.orderId() + ", " + "SUKCES: " + result.success() + ", " + "KOMUNIKAT: " + result.message());
        }
        processor.shutdown();
    }

    private static void testProcessorAsync() throws InterruptedException, ExecutionException {
        OrderProcessor orderProcessor = new OrderProcessor();
        Order order = new Order("A1", "KLIENT", new BigDecimal("49.99"));

        OrderResult result = orderProcessor.processAsync(order).get();
        System.out.println("WYNIK: " + result.message());

        orderProcessor.shutdown();
    }

    private static void testBuildSummary() throws InterruptedException, ExecutionException {
        OrderProcessor orderProcessor = new OrderProcessor();
        Order order = new Order("A2", "JAN", new BigDecimal("49.99"));

        long start = System.currentTimeMillis();
        String summary = orderProcessor.buildSummary(order).get();
        long time = System.currentTimeMillis() - start;

        System.out.println("PODSUMOWANIE: " + summary);
        System.out.println("CZAS: " + time + "MS");

        orderProcessor.shutdown();
    }

    private static void testProcessAllAsync() throws InterruptedException, ExecutionException {
        OrderProcessor processor = new OrderProcessor();

        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= 8; i++) {
            orders.add(new Order("A" + i, "KLIENT", new BigDecimal("49.99")));
        }

        List<OrderResult> results = processor.processAllAsync(orders);

        for (OrderResult result : results) {
            System.out.println("ID: " + result.orderId() + ", " + "SUKCES: " + result.success() + ", " + "KOMUNIKAT: " + result.message());
        }
        processor.shutdown();
    }

    static void consume(OrderQueue orderQueue, AtomicInteger processed, AtomicInteger rejected, ConcurrentHashMap<String, Integer> customerCounts) {
        PaymentService paymentService = new PaymentService();

        while (true) {

            try {
                Order order = orderQueue.take();

                if (order == OrderQueue.POISON_PILL) {
                    return;
                }

                customerCounts.merge(order.customer(), 1, Integer::sum);

                try {
                    paymentService.charge(order);
                    processed.incrementAndGet();
                } catch (RuntimeException e) {
                    rejected.incrementAndGet();
                }
                System.out.println("ID ZAMÓWIENIA: " + order.id());
                } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static void testQueue() throws InterruptedException {
        OrderQueue orderQueue1 = new OrderQueue();
        int consumers = 3;
        AtomicInteger processed = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        ConcurrentHashMap<String, Integer> customerCounts = new ConcurrentHashMap<>();
        int ordersSum = 0;

        Thread thread1 = new Thread(() -> {
            String[] names = {"JAN", "ANNA", "PIOTR"};

            for (int i = 1; i <= 30; i++) {
                String name = names[i % 3];
                Order order = new Order("A" + i, name, new BigDecimal("49.99"));

                try {
                    orderQueue1.put(order);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            for (int i = 0; i < consumers; i++) {

                try {
                    orderQueue1.put(OrderQueue.POISON_PILL);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        thread1.start();
        List<Thread> consumerThreads = new ArrayList<>();

        for (int i = 0; i < consumers; i++) {
           Thread thread = new Thread(() -> {
               consume(orderQueue1, processed, rejected, customerCounts);
           });
           consumerThreads.add(thread);
           thread.start();
        }
        thread1.join();

        for (Thread thread : consumerThreads) {
            thread.join();
        }

        for (int value : customerCounts.values()) {
            ordersSum+= value;
        }

        System.out.println("PRZETWORZONE: " + (processed.get()));
        System.out.println("ODRZUCONE: " + (rejected.get()));
        System.out.println("SUMA: " + (processed.get() + rejected.get()));
        System.out.println("ZAMÓWIENIA PER KLIENT: " + customerCounts);
        System.out.println("SUMA ZAMÓWIEŃ: " + ordersSum);
        System.out.println("KONIEC");
    }
}




