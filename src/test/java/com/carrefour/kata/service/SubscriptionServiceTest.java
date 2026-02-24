package com.carrefour.kata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.carrefour.kata.domain.*;
import com.carrefour.kata.domain.enumerations.PlanType;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import com.carrefour.kata.domain.enumerations.TransactionStatus;
import com.carrefour.kata.repository.PlanRepository;
import com.carrefour.kata.repository.SubscriptionRepository;
import com.carrefour.kata.repository.TransactionRepository;
import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import com.carrefour.kata.service.mapper.SubscriptionMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PlanRepository planRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SubscriptionMapper subscriptionMapper;

    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        subscriptionService = new SubscriptionService(
            subscriptionRepository,
            planRepository,
            transactionRepository,
            userRepository,
            subscriptionMapper
        );
    }

    @Test
    void createInitialSubscription_shouldCreate_whenNoActiveSubscription() {
        User user = new User();
        user.setId("user1");
        String planCode = "MONTHLY";
        Plan plan = new Plan();
        plan.setCode(planCode);
        plan.setType(PlanType.MONTHLY);
        plan.setPrice(BigDecimal.TEN);

        when(subscriptionRepository.existsByUser(user)).thenReturn(false);
        when(planRepository.findById(planCode)).thenReturn(Optional.of(plan));

        subscriptionService.createInitialSubscription(user, planCode);

        verify(subscriptionRepository).save(any(Subscription.class));
    }

    @Test
    void changePlan_shouldChargeDifference_whenUpgrading() {
        User user = new User();
        user.setId("user1");

        Plan monthlyPlan = new Plan();
        monthlyPlan.setCode("MONTHLY");
        monthlyPlan.setPrice(BigDecimal.valueOf(30.00));
        monthlyPlan.setType(PlanType.MONTHLY);

        Plan annualPlan = new Plan();
        annualPlan.setCode("ANNUAL");
        annualPlan.setPrice(BigDecimal.valueOf(100.00));
        annualPlan.setType(PlanType.ANNUAL);

        Subscription currentSubscription = new Subscription();
        currentSubscription.setUser(user);
        currentSubscription.setPlan(monthlyPlan);
        currentSubscription.setStatus(SubscriptionStatus.ACTIVE);

        // Simulate subscription started 15 days ago, ends in 15 days (Total 30 days)
        Instant now = Instant.now();
        currentSubscription.setStartDate(now.minus(15, ChronoUnit.DAYS));
        currentSubscription.setEndDate(now.plus(15, ChronoUnit.DAYS));

        when(subscriptionRepository.findFirstByUserAndStatus(user, SubscriptionStatus.ACTIVE)).thenReturn(
            Optional.of(currentSubscription)
        );
        when(planRepository.findById("ANNUAL")).thenReturn(Optional.of(annualPlan));

        subscriptionService.changePlan(user, "ANNUAL");

        // Verify old subscription canceled
        assertThat(currentSubscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELED);

        // Verify transaction
        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());

        Transaction tx = txCaptor.getValue();
        // Unused value: 30 * (15/30) = 15.
        // New cost: 100.
        // Expected charge: 100 - 15 = 85.
        assertThat(tx.getAmount()).isCloseTo(BigDecimal.valueOf(85.00), within(BigDecimal.valueOf(1.0)));
        assertThat(tx.getDescription()).contains("Charge for new plan");
    }

    @Test
    void changePlan_shouldCreditDifference_whenDowngrading() {
        User user = new User();
        user.setId("user1");

        Plan annualPlan = new Plan();
        annualPlan.setCode("ANNUAL");
        annualPlan.setPrice(BigDecimal.valueOf(365.00));
        annualPlan.setType(PlanType.ANNUAL);

        Plan monthlyPlan = new Plan();
        monthlyPlan.setCode("MONTHLY");
        monthlyPlan.setPrice(BigDecimal.valueOf(30.00));
        monthlyPlan.setType(PlanType.MONTHLY);

        Subscription currentSubscription = new Subscription();
        currentSubscription.setUser(user);
        currentSubscription.setPlan(annualPlan);
        currentSubscription.setStatus(SubscriptionStatus.ACTIVE);

        // Simulate subscription started 10 days ago, ends in 355 days (Total 365 days)
        Instant now = Instant.now();
        currentSubscription.setStartDate(now.minus(10, ChronoUnit.DAYS));
        currentSubscription.setEndDate(now.plus(355, ChronoUnit.DAYS));

        when(subscriptionRepository.findFirstByUserAndStatus(user, SubscriptionStatus.ACTIVE)).thenReturn(
            Optional.of(currentSubscription)
        );
        when(planRepository.findById("MONTHLY")).thenReturn(Optional.of(monthlyPlan));

        subscriptionService.changePlan(user, "MONTHLY");

        // Verify old subscription canceled
        assertThat(currentSubscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELED);

        // Verify transaction
        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());

        Transaction tx = txCaptor.getValue();
        // Unused value: 365 * (355/365) = 355.
        // New cost: 30.
        // Expected charge: 30 - 355 = -325.
        assertThat(tx.getAmount()).isCloseTo(BigDecimal.valueOf(-325.00), within(BigDecimal.valueOf(1.0)));
        assertThat(tx.getDescription()).contains("Credit from upgrading/downgrading plan");
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    void createSubscription_shouldDeductUnusedValue_whenReSubscribingAfterCancel() {
        User user = new User();
        user.setId("user1");
        user.setLogin("user1");

        Plan monthlyPlan = new Plan();
        monthlyPlan.setCode("MONTHLY");
        monthlyPlan.setPrice(BigDecimal.valueOf(30.00));
        monthlyPlan.setType(PlanType.MONTHLY);

        Subscription canceledSubscription = new Subscription();
        canceledSubscription.setUser(user);
        canceledSubscription.setPlan(monthlyPlan);
        canceledSubscription.setStatus(SubscriptionStatus.CANCELED);
        // Started 15 days ago, ends in 15 days (Total 30 days)
        Instant now = Instant.now();
        canceledSubscription.setStartDate(now.minus(15, ChronoUnit.DAYS));
        canceledSubscription.setEndDate(now.plus(15, ChronoUnit.DAYS));

        SubscriptionDTO subscriptionDTO = new SubscriptionDTO(null, null, null, null, null, null, "MONTHLY", null);

        when(userRepository.findOneByLogin("user1")).thenReturn(Optional.of(user));
        when(subscriptionRepository.existsByUserAndStatus(user, SubscriptionStatus.ACTIVE)).thenReturn(false);
        when(subscriptionRepository.existsByUserAndStatus(user, SubscriptionStatus.PENDING)).thenReturn(false);
        when(planRepository.findById("MONTHLY")).thenReturn(Optional.of(monthlyPlan));
        when(
            subscriptionRepository.findTopByUserAndStatusOrderByEndDateDesc(user, SubscriptionStatus.CANCELED)
        ).thenReturn(Optional.of(canceledSubscription));

        // Mock save to return something to avoid NPE in mapper
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(i -> i.getArguments()[0]);
        when(subscriptionMapper.toDto(any(Subscription.class))).thenReturn(
            new SubscriptionDTO(null, null, null, null, null, null, "MONTHLY", null)
        );

        subscriptionService.createSubscription(subscriptionDTO, "user1");

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());

        Transaction tx = txCaptor.getValue();
        // Price 30. Unused value ~15. Expected charge ~15.
        assertThat(tx.getAmount()).isCloseTo(BigDecimal.valueOf(15.00), within(BigDecimal.valueOf(1.0)));
        assertThat(tx.getDescription()).contains("minus credit");
    }
}
