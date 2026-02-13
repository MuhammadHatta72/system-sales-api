package com.system_sales_api.repository;

import com.system_sales_api.model.StockLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockLogRepository extends JpaRepository<StockLog, Long> {

    @Query("SELECT s FROM StockLog s WHERE s.createdAt BETWEEN :start AND :end ORDER BY s.createdAt, s.id")
    List<StockLog> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<StockLog> findAllByOrderByCreatedAtAsc();
}
