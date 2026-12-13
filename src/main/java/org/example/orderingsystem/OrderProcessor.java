package org.example.orderingsystem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class OrderProcessor {
    private final ExecutorService executor;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final EmailService emailService;

    public OrderProcessor() {
        this.executor = Executors.newFixedThreadPool(4);
        this.paymentService = new PaymentService();
        this.inventoryService = new InventoryService();
        this.emailService = new EmailService();
    }

    private OrderResult processOne(Order order) {

        try {
            boolean paid = paymentService.charge(order);
            if (!paid) {
                return new OrderResult(order.id(), false, "PŁATNOŚĆ NIE PRZESZŁA");
            }

            boolean reservedItem = inventoryService.reserve(order);
            if (!reservedItem) {
                return new OrderResult(order.id(), false, "NIE UDAŁO SIĘ ZAREZERWOWAĆ TOWARU W MAGAZYNIE");
            }

            emailService.sendConfirmation(order);

            return new OrderResult(order.id(), true, "OK");
        } catch (RuntimeException e) {
            return new OrderResult(order.id(), false, e.getMessage());
        }
    }

    List<OrderResult> processAll(List<Order> orders) throws InterruptedException, ExecutionException {
        List<Callable<OrderResult>> tasks = new ArrayList<>();

        for (Order order : orders) {
            tasks.add(() -> processOne(order));
        }
        List<Future<OrderResult>> futures = executor.invokeAll(tasks);
        List<OrderResult> results = new ArrayList<>();

        for (Future<OrderResult> future : futures) {
            results.add(future.get());
        }
        return results;
    }

    void shutdown() throws InterruptedException {
        executor.shutdown();

        if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }

    // Używam własnej puli (executor), a nie domyślnej, ponieważ pula domyślna jest jedna wspólna dla całego programu i ma mało wątków.
    // Moje usługi przez większość czasu nic nie liczą, tylko czekają (Thread.sleep()), a to blokuje wątek.
    // Gdyby wszystkie wątki puli domyślnej utknęły na takim czekaniu, kolejne zadania stałyby w kolejce i nic by się nie działo, także w reszcie programu korzystającej z tej puli.
    // Własna pula jest odizolowana od reszty programu i sam ustalam sobie liczbę wątków.

    CompletableFuture<OrderResult> processAsync(Order order) {
        CompletableFuture<Boolean> payment = CompletableFuture.supplyAsync(() -> paymentService.charge(order), executor);

        CompletableFuture<Boolean> reservation = payment.thenCompose(paid -> {
            if (!paid) {
                return CompletableFuture.failedFuture(new RuntimeException("PŁATNOŚĆ NIE PRZESZŁA"));
            }
            return  CompletableFuture.supplyAsync(() -> inventoryService.reserve(order), executor);
            });

        CompletableFuture<Void> email = reservation.thenCompose(reserved -> {
            if (!reserved) {
                return CompletableFuture.failedFuture(new RuntimeException("NIE UDAŁO SIĘ ZAREZERWOWAĆ TOWARU W MAGAZYNIE"));
            }
            return CompletableFuture.runAsync(() -> emailService.sendConfirmation(order), executor);
            });

        CompletableFuture<OrderResult> done = email.thenApply(o -> new OrderResult(order.id(), true, "OK"))
                .exceptionally(ex -> {
                    String text;

                    if (ex.getCause() != null) {
                        text = ex.getCause().getMessage();
                    } else {
                        text = ex.getMessage();
                    }
                    return new OrderResult(order.id(), false, text);
                });
        return done;
    }

    private String fetchCustomer(Order order) {
       try {
           Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
       } catch (InterruptedException e) {
           Thread.currentThread().interrupt();
           throw new RuntimeException(e);
        }
       return "KLIENT: " + order.id();

    }

    private String fetchHistory(Order order) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        return "HISTORIA: " + order.customer();

    }

    private String fetchStock(Order order) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        return "MAGAZYN: " + order.id();
    }

    CompletableFuture<String> buildSummary(Order order) {
        CompletableFuture<String> customer = CompletableFuture.supplyAsync(() -> fetchCustomer(order), executor);
        CompletableFuture<String> history = CompletableFuture.supplyAsync(() -> fetchHistory(order), executor);
        CompletableFuture<String> stock = CompletableFuture.supplyAsync(() -> fetchStock(order), executor);

        CompletableFuture<String> customerAndHistory = customer.thenCombine(history,
                (c, h) -> c + " | " +  h);

        CompletableFuture<String> summary = customerAndHistory.thenCombine(stock,
                (ch, s) -> ch + " | " +  s);

        return summary;
    }

    List<OrderResult> processAllAsync(List<Order> orders) {
        List<CompletableFuture<OrderResult>> futures = new ArrayList<>();

        for (Order order : orders) {
            futures.add(processAsync(order));
        }
        CompletableFuture<Void> allDone = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));
        allDone.join();

        List<OrderResult> results = new ArrayList<>();
        for (CompletableFuture<OrderResult> future : futures) {
            results.add(future.join());
        }
        return results;
    }
}

