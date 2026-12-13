package com.techlab.store.dto;

public record PaymentSessionContext(Long orderId, String email) {
    public PaymentSessionContext {
        if (orderId == null || email == null || email.isBlank()) {
            throw new IllegalArgumentException("orderId y email son obligatorios");
        }
    }
}