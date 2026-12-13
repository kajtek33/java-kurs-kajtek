package org.example.orderingsystem;

import java.math.BigDecimal;

public record Order(String id, String customer, BigDecimal amount) {
}
