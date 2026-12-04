package com.scaler.paymentservice.repositories;

import com.scaler.paymentservice.models.Refund;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepo extends JpaRepository<Refund, UUID> {

    Optional<Refund> findByPaymentIdAndIdempotencyKey(UUID paymentId, String idempotencyKey);

    List<Refund> findByPaymentIdOrderByCreatedAt(UUID paymentId);
}
