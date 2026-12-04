package com.scaler.paymentservice.services;

import com.scaler.paymentservice.models.Payment;
import com.scaler.paymentservice.models.PaymentStatus;
import com.scaler.paymentservice.repositories.PaymentRepo;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Every few minutes: ask the gateway about the payments that wait too long. A lost webhook is found here.
@Component
public class ReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationJob.class);

    private final PaymentRepo repo;
    private final PaymentService service;
    private final long minAgeMinutes;

    public ReconciliationJob(PaymentRepo repo, PaymentService service,
                             @Value("${payment.reconcile.min-age-minutes}") long minAgeMinutes) {
        this.repo = repo;
        this.service = service;
        this.minAgeMinutes = minAgeMinutes;
    }

    @Scheduled(fixedDelayString = "${payment.reconcile.interval}")
    public void run() {
        List<Payment> waiting = repo.findByStatusAndCreatedAtBefore(PaymentStatus.PENDING,
                Instant.now().minus(Duration.ofMinutes(minAgeMinutes)));

        for (Payment payment: waiting) {
            try {
                service.sync(payment);
            } catch (RuntimeException e) {
                log.warn("Could not check payment {}: {}", payment.getId(), e.getMessage());
            }
        }

        if (!waiting.isEmpty()) {
            log.info("Reconciliation: asked the gateway about {} waiting tasks", waiting.size());
        }
    }

}
