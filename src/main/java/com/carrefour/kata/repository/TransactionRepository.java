package com.carrefour.kata.repository;

import com.carrefour.kata.domain.Transaction;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.TransactionStatus;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByCreatedDateDesc(User user);
    List<Transaction> findAllByStatus(TransactionStatus status);
    Slice<Transaction> findAllByStatus(TransactionStatus status, Pageable pageable);
    List<Transaction> findAllByUserAndStatus(User user, TransactionStatus status);
}
