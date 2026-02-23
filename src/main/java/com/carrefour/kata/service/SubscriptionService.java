package com.carrefour.kata.service;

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
import com.carrefour.kata.web.rest.errors.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SubscriptionService {

    private static final Logger LOG = LoggerFactory.getLogger(SubscriptionService.class);

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final SubscriptionMapper subscriptionMapper;

    public SubscriptionService(
        SubscriptionRepository subscriptionRepository,
        PlanRepository planRepository,
        TransactionRepository transactionRepository,
        UserRepository userRepository,
        SubscriptionMapper subscriptionMapper
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.subscriptionMapper = subscriptionMapper;
    }

    public void createInitialSubscription(User user, String planCode) {
        if (subscriptionRepository.existsByUser(user)) {
            return; // In case the user cancel his subscription.
        }

        Plan plan = planRepository.findById(planCode).orElseThrow(() -> new EntityNotFoundException("Plan", planCode));

        createSubscription(user, plan, Instant.now(), plan.getPrice(), "Initial subscription to " + plan.getName());
    }

    public SubscriptionDTO createSubscription(SubscriptionDTO subscriptionDTO, String login) {
        User user = userRepository.findOneByLogin(login).orElseThrow(() -> new EntityNotFoundException("User", login));

        if (
            subscriptionRepository.existsByUserAndStatus(user, SubscriptionStatus.ACTIVE) ||
            subscriptionRepository.existsByUserAndStatus(user, SubscriptionStatus.PENDING)
        ) {
            throw new IllegalArgumentException("User already has an active or pending subscription");
        }

        Plan plan = planRepository
            .findById(subscriptionDTO.getPlanCode())
            .orElseThrow(() -> new EntityNotFoundException("Plan", subscriptionDTO.getPlanCode()));

        BigDecimal price = plan.getPrice();
        String description = "Subscription to " + plan.getName();

        Optional<Subscription> lastCanceled = subscriptionRepository.findTopByUserAndStatusOrderByEndDateDesc(
            user,
            SubscriptionStatus.CANCELED
        );
        if (lastCanceled.isPresent()) {
            Subscription canceledSub = lastCanceled.get();
            Instant now = Instant.now();
            if (canceledSub.getEndDate().isAfter(now)) {
                BigDecimal unusedValue = calculateUnusedValue(canceledSub, now);
                if (unusedValue.compareTo(BigDecimal.ZERO) > 0) {
                    price = price.subtract(unusedValue);
                    description += " (minus credit from canceled subscription)";
                }
            }
        }

        Subscription subscription = createSubscription(user, plan, Instant.now(), price, description);

        return subscriptionMapper.toDto(subscription);
    }

    public void changePlan(User user, String newPlanCode) {
        Subscription currentSubscription = subscriptionRepository
            .findFirstByUserAndStatus(user, SubscriptionStatus.ACTIVE)
            .orElseThrow(() -> new EntityNotFoundException("Active Subscription", user.getId()));

        Plan newPlan = planRepository
            .findById(newPlanCode)
            .orElseThrow(() -> new EntityNotFoundException("Plan", newPlanCode));

        if (currentSubscription.getPlan().equals(newPlan)) {
            return;
        }

        Instant now = Instant.now();
        BigDecimal unusedValue = calculateUnusedValue(currentSubscription, now);

        // Cancel current subscription
        currentSubscription.setStatus(SubscriptionStatus.CANCELED);
        currentSubscription.setEndDate(now);
        subscriptionRepository.save(currentSubscription);

        // Handle credit/charge
        BigDecimal newCost = newPlan.getPrice();
        BigDecimal amountToCharge = newCost.subtract(unusedValue);
        String description;
        if (amountToCharge.compareTo(BigDecimal.ZERO) < 0) {
            description = "Credit from upgrading/downgrading plan: " + amountToCharge.abs();
        } else {
            description = "Charge for new plan (minus credit): " + amountToCharge;
        }

        createSubscription(user, newPlan, now, amountToCharge, description);
    }

    public void cancelSubscription(User user) {
        // Cancel active subscription to prevent future renewals
        subscriptionRepository
            .findFirstByUserAndStatus(user, SubscriptionStatus.ACTIVE)
            .ifPresent(subscription -> {
                subscription.setStatus(SubscriptionStatus.CANCELED);
                subscriptionRepository.save(subscription);
            });

        // Cancel any pending subscriptions (renewals waiting for payment)
        subscriptionRepository
            .findAllByUserAndStatus(user, SubscriptionStatus.PENDING)
            .forEach(subscription -> {
                subscription.setStatus(SubscriptionStatus.CANCELED);
                subscriptionRepository.save(subscription);
            });

        // Cancel pending transactions to ensure no future charges occur (Cancellation Cutoff)
        transactionRepository
            .findAllByUserAndStatus(user, TransactionStatus.PENDING)
            .forEach(transaction -> {
                transaction.setStatus(TransactionStatus.FAILED);
                transactionRepository.save(transaction);
            });
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void renewExpiringSubscriptions() {
        Instant threshold = Instant.now().plus(1, ChronoUnit.DAYS);
        Pageable pageable = PageRequest.of(0, 100);
        Slice<Subscription> subscriptions;
        do {
            subscriptions = subscriptionRepository.findAllByStatusAndEndDateBefore(
                SubscriptionStatus.ACTIVE,
                threshold,
                pageable
            );
            subscriptions.forEach(subscription -> {
                try {
                    if (
                        !subscriptionRepository.existsByUserAndStatus(
                            subscription.getUser(),
                            SubscriptionStatus.PENDING
                        )
                    ) {
                        createSubscription(
                            subscription.getUser(),
                            subscription.getPlan(),
                            subscription.getEndDate(),
                            subscription.getPlan().getPrice(),
                            "Renewal subscription to " + subscription.getPlan().getName()
                        );
                    }
                } catch (Exception e) {
                    LOG.error("Failed to renew subscription {}", subscription.getId(), e);
                }
            });
            pageable = subscriptions.nextPageable();
        } while (subscriptions.hasNext());
    }

    private Subscription createSubscription(
        User user,
        Plan plan,
        Instant startDate,
        BigDecimal amount,
        String description
    ) {
        boolean isCreditOrFree = amount.compareTo(BigDecimal.ZERO) <= 0;

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setStartDate(startDate);
        subscription.setStatus(isCreditOrFree ? SubscriptionStatus.ACTIVE : SubscriptionStatus.PENDING);
        subscription.setEndDate(calculateEndDate(startDate, plan.getType()));
        subscription = subscriptionRepository.save(subscription);

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setStatus(isCreditOrFree ? TransactionStatus.COMPLETED : TransactionStatus.PENDING);
        transactionRepository.save(transaction);

        return subscription;
    }

    private Instant calculateEndDate(Instant startDate, PlanType type) {
        ZonedDateTime zdt = startDate.atZone(ZoneId.systemDefault());
        return switch (type) {
            case MONTHLY -> zdt.plusMonths(1).toInstant();
            case QUARTERLY -> zdt.plusMonths(3).toInstant();
            case ANNUAL -> zdt.plusYears(1).toInstant();
        };
    }

    private BigDecimal calculateUnusedValue(Subscription subscription, Instant now) {
        if (now.isAfter(subscription.getEndDate())) {
            return BigDecimal.ZERO;
        }

        long totalDays = ChronoUnit.DAYS.between(subscription.getStartDate(), subscription.getEndDate());
        if (totalDays == 0) return BigDecimal.ZERO;

        long remainingDays = ChronoUnit.DAYS.between(now, subscription.getEndDate());
        if (remainingDays <= 0) return BigDecimal.ZERO;

        BigDecimal pricePerDay = subscription
            .getPlan()
            .getPrice()
            .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);
        return pricePerDay.multiply(BigDecimal.valueOf(remainingDays));
    }
}
