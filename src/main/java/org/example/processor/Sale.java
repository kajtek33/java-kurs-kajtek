package org.example.processor;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sale(LocalDate date, int productId, String productName, String category, int quantity, BigDecimal unitPrice) {
    BigDecimal revenue() {
        BigDecimal changedQuantity = BigDecimal.valueOf(quantity);
        return unitPrice.multiply(changedQuantity);
    }
}
