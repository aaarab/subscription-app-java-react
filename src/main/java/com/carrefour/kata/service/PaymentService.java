package com.carrefour.kata.service;

import com.carrefour.kata.domain.Transaction;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import com.carrefour.kata.domain.enumerations.TransactionStatus;
import com.carrefour.kata.repository.SubscriptionRepository;
import com.carrefour.kata.repository.TransactionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final TransactionRepository transactionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final int batchSize;

    public PaymentService(
        TransactionRepository transactionRepository,
        SubscriptionRepository subscriptionRepository,
        @Value("${application.payment.batch-size:100}") int batchSize
    ) {
        this.transactionRepository = transactionRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelay = 60000)
    public void processPendingPayments() {
        Pageable pageable = PageRequest.of(0, batchSize);
        Slice<Transaction> pendingTransactions;
        do {
            pendingTransactions = transactionRepository.findAllByStatus(TransactionStatus.PENDING, pageable);
            pendingTransactions.forEach(transaction -> {
                try {
                    processPayment(transaction);
                } catch (Exception e) {
                    LOG.error("Failed to process transaction {}", transaction.getId(), e);
                }
            });
        } while (pendingTransactions.hasNext());
    }

    public void processPayment(Transaction transaction) {
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            return;
        }

        LOG.debug("Processing payment for transaction {}", transaction.getId());

        // TODO: use payment gateway API to process payment and update transaction status, using webhook.
        boolean success = simulatePayment(transaction);

        if (success) {
            transaction.setStatus(TransactionStatus.COMPLETED);
            LOG.debug("Payment successful for transaction {}", transaction.getId());

            subscriptionRepository
                .findFirstByUserAndStatus(transaction.getUser(), SubscriptionStatus.PENDING)
                .ifPresent(subscription -> {
                    subscription.setStatus(SubscriptionStatus.ACTIVE);
                    subscriptionRepository.save(subscription);
                });
            transactionRepository.save(transaction);
        } else {
            if (transaction.getCreatedDate().isBefore(Instant.now().minus(15, ChronoUnit.DAYS))) {
                subscriptionRepository
                    .findFirstByUserAndStatus(transaction.getUser(), SubscriptionStatus.PENDING)
                    .ifPresent(subscription -> {
                        subscription.setStatus(SubscriptionStatus.CANCELED);
                        subscriptionRepository.save(subscription);
                    });
            }

            transaction.setStatus(TransactionStatus.FAILED);
            LOG.debug("Payment failed for transaction {}", transaction.getId());

            transactionRepository.save(transaction);
        }
    }

    private boolean simulatePayment(Transaction transaction) {
        // Mock payment logic
        return true;
    }
}
