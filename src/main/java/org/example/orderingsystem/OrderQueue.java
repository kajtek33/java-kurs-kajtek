package org.example.orderingsystem;

import java.math.BigDecimal;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class OrderQueue {
    private final BlockingQueue<Order> queue;
    static final Order POISON_PILL = new Order("KONIEC", "JAN", new BigDecimal("49.99"));

    public OrderQueue() {
        this.queue = new ArrayBlockingQueue<Order>(10);
    }

    void put (Order o) throws InterruptedException {
        queue.put(o);
    }

    Order take() throws InterruptedException {
        return queue.take();
    }
}
