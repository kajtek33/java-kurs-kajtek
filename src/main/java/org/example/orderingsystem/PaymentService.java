package org.example.orderingsystem;

import java.util.concurrent.ThreadLocalRandom;

public class PaymentService {
    boolean charge(Order o) {

        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        if (ThreadLocalRandom.current().nextInt(5) == 0) {
            throw new RuntimeException("BŁĄD PŁATNOŚCI DLA ZAMÓWIENIA: " + o.id());
        }
        return true;
    }
}

