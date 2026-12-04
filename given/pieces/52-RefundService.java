package com.scaler.paymentservice.services;

import com.scaler.paymentservice.dtos.RefundRequest;
import com.scaler.paymentservice.gateways.GatewayException;
import com.scaler.paymentservice.gateways.GatewayRefund;
import com.scaler.paymentservice.gateways.GatewayRegistry;
import com.scaler.paymentservice.models.Payment;
import com.scaler.paymentservice.models.PaymentStatus;
import com.scaler.paymentservice.models.Refund;
import com.scaler.paymentservice.models.RefundStatus;
import com.scaler.paymentservice.repositories.PaymentRepo;
import com.scaler.paymentservice.repositories.RefundRepo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefundService {

    // created = true for a new refund, false when the same key came again.
    public record Result(Refund refund, boolean created) {
    }

    private final PaymentService payments;
    private final PaymentRepo paymentRepo;
    private final RefundRepo refunds;
    private final GatewayRegistry gateways;

    public RefundService(PaymentService payments, PaymentRepo paymentRepo, RefundRepo refunds, GatewayRegistry gateways) {
        this.payments = payments;
        this.paymentRepo = paymentRepo;
        this.refunds = refunds;
        this.gateways = gateways;
    }

    public List<Refund> list(String userId, UUID paymentId) {
        payments.get(userId, paymentId); // somebody else's payment is a 404
        return refunds.findByPaymentIdOrderByCreatedAt(paymentId);
    }

    // The same pattern as a payment: the key, a row first, then the gateway, then the answer. No transaction stays open.
    public Result refund(String userId, UUID paymentId, String key, RefundRequest request) {
        Payment payment = payments.get(userId, paymentId);
        Optional<Refund> earlier = refunds.findByPaymentIdAndIdempotencyKey(paymentId, key);
        if (earlier.isPresent()) {
            return repeat(earlier.get(), request);
        }
        check(payment, request.amount());

        Refund refund = new Refund();
        refund.setPaymentId(paymentId);
        refund.setIdempotencyKey(key);
        refund.setAmount(request.amount());
        try {
            refund = refunds.saveAndFlush(refund);
        } catch (DataIntegrityViolationException e) {
            return repeat(refunds.findByPaymentIdAndIdempotencyKey(paymentId, key).orElseThrow(), request);
        }

        GatewayRefund answer;
        try {
            answer = gateways.get(payment.getGateway()).refund(payment, request.amount(), refund.getId().toString());
        } catch (GatewayException e) {
            // No answer means we do not know: the refund stays PENDING, and a person looks at it. A "no" is a FAILED refund.
            // The gateway got our key, so asking again with the same key is safe (Stripe: the same Idempotency-Key).
            refund.setFailureReason(e.getMessage());
            if (!e.outcomeUnknown()) {
                refund.setStatus(RefundStatus.FAILED);
            }
            refunds.save(refund);
            throw e;
        }
        refund.setGatewayRefundId(answer.id());
        refund.setStatus(answer.status());
        refund = refunds.save(refund);
        if (refund.getStatus() != RefundStatus.FAILED) {
            book(paymentId, request.amount());
        }
        return new Result(refund, true);
    }

    // The same key is only the same refund if the amount is the same too.
    private Result repeat(Refund earlier, RefundRequest request) {
        if (earlier.getAmount() != request.amount()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This Idempotency-Key was already used for a different refund");
        }
        return new Result(earlier, false);
    }

    private void check(Payment payment, long amount) {
        if (payment.getStatus() != PaymentStatus.PAID && payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a paid payment can be refunded. This one is " + payment.getStatus());
        }
        long left = payment.getAmount() - payment.getRefundedAmount();
        if (amount > left) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only " + left + " is left to refund");
        }
    }

    // Adds the refund to the payment. If another update came first, read the payment again and add it again.
    // The money has already gone back, so this must not be lost.
    private void book(UUID paymentId, long amount) {
        for (int attempt = 1; ; attempt++) {
            try {
                Payment payment = paymentRepo.findById(paymentId).orElseThrow();
                payment.setRefundedAmount(payment.getRefundedAmount() + amount);
                if (payment.getRefundedAmount() == payment.getAmount()) {
                    payment.moveTo(PaymentStatus.REFUNDED);
                } else if (payment.getStatus() == PaymentStatus.PAID) {
                    payment.moveTo(PaymentStatus.PARTIALLY_REFUNDED);
                }
                paymentRepo.save(payment);
                return;
            } catch (ObjectOptimisticLockingFailureException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }
}
