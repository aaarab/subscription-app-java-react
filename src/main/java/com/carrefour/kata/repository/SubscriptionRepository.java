package com.carrefour.kata.repository;

import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findFirstByUserAndStatus(User user, SubscriptionStatus status);
    Slice<Subscription> findAllByStatusAndEndDateBefore(SubscriptionStatus status, Instant endDate, Pageable pageable);
    List<Subscription> findAllByUserAndStatus(User user, SubscriptionStatus status);
    boolean existsByUserAndStatus(User user, SubscriptionStatus status);
    boolean existsByUser(User user);
    Optional<Subscription> findTopByUserAndStatusOrderByEndDateDesc(User user, SubscriptionStatus status);

    @EntityGraph(attributePaths = { "plan", "user" })
    Page<Subscription> findAll(Pageable pageable);
}
