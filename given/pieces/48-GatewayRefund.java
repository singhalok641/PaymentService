package com.scaler.paymentservice.gateways;

import com.scaler.paymentservice.models.RefundStatus;

// The refund that a gateway made: its id, and its status in our words.
public record GatewayRefund(String id, RefundStatus status) {
}
