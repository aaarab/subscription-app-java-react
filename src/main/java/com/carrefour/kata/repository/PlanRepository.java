package com.carrefour.kata.repository;

import com.carrefour.kata.domain.Plan;
import jakarta.persistence.QueryHint;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanRepository extends JpaRepository<Plan, String> {
    @EntityGraph(attributePaths = "features")
    List<Plan> findAll();
}
