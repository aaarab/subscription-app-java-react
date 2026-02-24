package com.carrefour.kata.repository;

import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.domain.enumerations.PlanType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanRepository extends JpaRepository<Plan, String> {
    @EntityGraph(attributePaths = "features")
    List<Plan> findAll();

    Optional<Plan> findFirstByType(PlanType type);
}
