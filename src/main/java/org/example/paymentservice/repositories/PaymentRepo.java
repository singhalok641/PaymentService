package org.example.paymentservice.repositories;

import org.example.paymentservice.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepo extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByUserIdAndIdempotencyKey(String userId, String idempotencyKey);

    // Somebody else's payment is "not found", not "forbidden".
    Optional<Payment> findByIdAndUserId(UUID id, String userId);
}
