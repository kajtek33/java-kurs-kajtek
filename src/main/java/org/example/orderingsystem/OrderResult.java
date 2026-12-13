package org.example.orderingsystem;

public record OrderResult(String orderId, boolean success, String message) {
}
