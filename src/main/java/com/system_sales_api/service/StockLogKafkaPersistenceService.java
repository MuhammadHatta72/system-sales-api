package com.system_sales_api.service;

import com.system_sales_api.dto.StockLogPayload;
import com.system_sales_api.model.StockLog;
import com.system_sales_api.repository.StockLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Menyimpan payload stock log dari Kafka ke tabel stock_log (SALE, PURCHASE, ADJUSTMENT).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockLogKafkaPersistenceService {

    private final StockLogRepository stockLogRepository;

    private static final String LOG_TYPE_SALE = "SALE";
    private static final String LOG_TYPE_PURCHASE = "PURCHASE";
    private static final String LOG_TYPE_ADJUSTMENT = "ADJUSTMENT";

    @Transactional
    public StockLog saveFromKafkaPayload(StockLogPayload payload) {
        if (payload == null) {
            throw new IllegalArgumentException("StockLogPayload cannot be null");
        }
        String logType = normalizeLogType(payload.getLogType());
        if (payload.getProductId() == null) {
            throw new IllegalArgumentException("Product id is required");
        }
        if (payload.getQuantityChange() == null) {
            throw new IllegalArgumentException("Quantity change is required");
        }

        StockLog stockLog = StockLog.builder()
                .productId(payload.getProductId())
                .quantityChange(payload.getQuantityChange())
                .logType(logType)
                .build();

        stockLog = stockLogRepository.save(stockLog);
        log.debug("[KAFKA CONSUMER STOCK-LOG] Baris tersimpan | logId={} | productId={} | qtyChange={}", stockLog.getId(), stockLog.getProductId(), stockLog.getQuantityChange());
        return stockLog;
    }

    private String normalizeLogType(String logType) {
        if (logType == null || logType.isBlank()) {
            return LOG_TYPE_ADJUSTMENT;
        }
        String u = logType.toUpperCase().trim();
        if (LOG_TYPE_SALE.equals(u) || LOG_TYPE_PURCHASE.equals(u) || LOG_TYPE_ADJUSTMENT.equals(u)) {
            return u;
        }
        return LOG_TYPE_ADJUSTMENT;
    }
}
