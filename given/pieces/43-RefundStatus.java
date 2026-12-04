package com.scaler.paymentservice.models;

// PENDING: the gateway has the request, and the money is on its way. PROCESSED: the money went back. FAILED: it did not.
public enum RefundStatus {
    PENDING, PROCESSED, FAILED
}
