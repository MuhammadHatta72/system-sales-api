package com.system_sales_api.service;

import com.system_sales_api.dto.SalesTransactionPayload;
import com.system_sales_api.model.TransactionDetail;
import com.system_sales_api.model.TransactionHistory;
import com.system_sales_api.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan payload transaksi dari Kafka ke tabel sales report (transaction_history + transaction_detail).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionKafkaPersistenceService {

    private final TransactionHistoryRepository transactionHistoryRepository;

    @Transactional
    public TransactionHistory saveFromKafkaPayload(SalesTransactionPayload payload) {
        if (payload == null || payload.getDetails() == null || payload.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Payload or details cannot be null or empty");
        }

        TransactionHistory transaction = TransactionHistory.builder()
                .transactionDate(payload.getTransactionDate())
                .totalPrice(payload.getTotalPrice())
                .build();

        List<TransactionDetail> details = new ArrayList<>();
        for (SalesTransactionPayload.SalesTransactionDetailPayload d : payload.getDetails()) {
            TransactionDetail detail = TransactionDetail.builder()
                    .productName(d.getProductName())
                    .qty(d.getQty())
                    .price(d.getPrice())
                    .totalPrice(d.getTotalPrice())
                    .build();
            detail.setTransaction(transaction);
            details.add(detail);
        }
        transaction.setDetails(details);

        transaction = transactionHistoryRepository.save(transaction);
        log.info("[KAFKA CONSUMER REPORT] Tersimpan ke DB | transactionId={} | totalPrice={} | detailCount={}",
                transaction.getId(), transaction.getTotalPrice(), details.size());
        return transaction;
    }
}
