package com.system_sales_api.repository;

import com.system_sales_api.model.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    @Query("SELECT t FROM TransactionHistory t WHERE t.transactionDate BETWEEN :start AND :end ORDER BY t.transactionDate, t.id")
    List<TransactionHistory> findByTransactionDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    List<TransactionHistory> findAllByOrderByTransactionDateAsc();
}
