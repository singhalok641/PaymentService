package org.example.paymentservice.models;

public enum PaymentStatus {
    CREATED,
    PENDING, // PROCESSING
    PAID,
    EXPIRED,
    CANCELED,
    FAILED;

    public boolean canMoveTo(PaymentStatus next) {
        return switch (this) {
            case CREATED -> next == PENDING || next == FAILED;
            case PENDING -> next == PAID || next == FAILED || next == EXPIRED || next == CANCELED;
            default -> false;
        };

    }
}
