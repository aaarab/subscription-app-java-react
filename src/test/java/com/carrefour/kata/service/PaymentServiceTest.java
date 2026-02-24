package com.carrefour.kata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.Transaction;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import com.carrefour.kata.domain.enumerations.TransactionStatus;
import com.carrefour.kata.repository.SubscriptionRepository;
import com.carrefour.kata.repository.TransactionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(transactionRepository, subscriptionRepository, 100);
    }

    @Test
    void processPendingPayments_shouldContinueProcessing_whenOneTransactionFails() {
        Transaction tx1 = new Transaction();
        tx1.setId(1L);
        tx1.setStatus(TransactionStatus.PENDING);

        Transaction tx2 = new Transaction();
        tx2.setId(2L);
        tx2.setStatus(TransactionStatus.PENDING);
        List<Transaction> transactions = new ArrayList<>(Arrays.asList(tx1, tx2));
        Slice<Transaction> slice = new PageImpl<>(transactions);

        when(transactionRepository.findAllByStatus(eq(TransactionStatus.PENDING), any(Pageable.class))).thenReturn(
            slice
        );

        // Simulate an exception when saving the first transaction
        doThrow(new RuntimeException("Simulated failure")).when(transactionRepository).save(tx1);

        paymentService.processPendingPayments();

        // Verify that save was attempted for both transactions
        verify(transactionRepository).save(tx1);
        verify(transactionRepository).save(tx2);
    }

    @Test
    void processPayment_shouldActivateSubscription_whenPaymentSucceeds() {
        User user = new User();
        user.setId("user1");

        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setUser(user);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedDate(Instant.now());

        Subscription subscription = new Subscription();
        subscription.setId(1L);
        subscription.setStatus(SubscriptionStatus.PENDING);

        when(subscriptionRepository.findFirstByUserAndStatus(user, SubscriptionStatus.PENDING)).thenReturn(
            Optional.of(subscription)
        );

        paymentService.processPayment(transaction);

        ArgumentCaptor<Subscription> subscriptionCaptor = ArgumentCaptor.forClass(Subscription.class);
        verify(subscriptionRepository).save(subscriptionCaptor.capture());
        assertThat(subscriptionCaptor.getValue().getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);

        verify(transactionRepository).save(argThat(tx -> tx.getStatus() == TransactionStatus.COMPLETED));
    }
}
