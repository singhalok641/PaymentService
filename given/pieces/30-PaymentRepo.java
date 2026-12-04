package com.scaler.paymentservice.repositories;

import com.scaler.paymentservice.models.Payment;
import com.scaler.paymentservice.models.PaymentStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepo extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByUserIdAndIdempotencyKey(String userId, String idempotencyKey);

    // Somebody else's payment is "not found", not "forbidden".
    Optional<Payment> findByIdAndUserId(UUID id, String userId);

    // The webhook tells us the gateway's id of the link or the session.
    Optional<Payment> findByGatewayAndGatewayReference(String gateway, String gatewayReference);

    // The payments that wait too long for news. The job asks the gateway about these.
    List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus status, Instant cutoff);
}
