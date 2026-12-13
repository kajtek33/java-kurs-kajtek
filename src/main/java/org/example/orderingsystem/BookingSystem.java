package org.example.orderingsystem;

import java.util.HashMap;
import java.util.Map;

public class BookingSystem {

    private static final int NUMBER_OF_SEATS = 20;
    private final Map<Integer, String> takenSeats = new HashMap<>();

    synchronized int availableCount() {
        return NUMBER_OF_SEATS - takenSeats.size();
    }

    synchronized Map<Integer, String> reservations() {
        return new HashMap<>(takenSeats);
    }

    //AtomicInteger chroni jedną operację na jednej liczbie. W reserve mam sprawdzenie w mapie i zapis do mapy
    //czyli dwa kroki które nie mogą zostać rozdzielone. Gdybyśmy rozdzielili te dwa kroki między sprawdzeniem,
    //a zapisem inny wątek moze wejść i zająć to samo miejsce czyli dwa wątki dostaną true.
    //Naprawić to mozna przez 'synchronized'. W jednej chwili tylko jeden wątek moze być w środku takiej metody
    //na tym samym obiekcie, więc sprawdzenie i zapis są wykonywane jako jedna całość.

    synchronized boolean reserve(int seatNumber, String customer) {
        if (NUMBER_OF_SEATS < seatNumber || seatNumber < 1) {
            System.out.println("BŁĘDNE MIEJSCE");
            return false;
        }

        if (takenSeats.containsKey(seatNumber)) {
            return false;
        }
        takenSeats.put(seatNumber, customer);
        return true;
    }

    synchronized boolean reserveAdjacent(int first, int count, String customer) {
        for (int seat = first; seat < first + count; seat++) {
            if (NUMBER_OF_SEATS < seat || seat < 1) {
                return false;
            }

            if (takenSeats.containsKey(seat)) {
                return false;
            }
        }
        for (int seat = first; seat < first + count; seat++) {
            takenSeats.put(seat, customer);
        }
        return true;
    }
}
