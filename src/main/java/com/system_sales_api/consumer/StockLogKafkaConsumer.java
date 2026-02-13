package com.system_sales_api.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.system_sales_api.dto.SalesTransactionPayload;
import com.system_sales_api.dto.StockLogPayload;
import com.system_sales_api.service.StockLogKafkaPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockLogKafkaConsumer {

    private static final String LOG_TYPE_SALE = "SALE";

    private final ObjectMapper objectMapper;
    private final StockLogKafkaPersistenceService stockLogKafkaPersistenceService;

    @KafkaListener(
            id = "stock-log-consumer",
            topics = "${kafka.topic.name}",
            groupId = "${kafka.consumer.group-id.stock-log}"
    )
    public void consume(String message) {
        try {
            log.info("[KAFKA CONSUMER STOCK-LOG] Menerima pesan dari topic sales-transaction-hatta");
            SalesTransactionPayload payload = objectMapper.readValue(message, SalesTransactionPayload.class);
            if (payload == null || payload.getDetails() == null || payload.getDetails().isEmpty()) {
                log.warn("[KAFKA CONSUMER STOCK-LOG] Payload tidak valid: null atau details kosong");
                return;
            }
            log.info("[KAFKA CONSUMER STOCK-LOG] Memproses stock log SALE | date={} | items={}", payload.getTransactionDate(), payload.getDetails().size());
            for (SalesTransactionPayload.SalesTransactionDetailPayload d : payload.getDetails()) {
                StockLogPayload stockLogPayload = StockLogPayload.builder()
                        .productId(d.getProductId())
                        .quantityChange(-(d.getQty() != null ? d.getQty() : 0))
                        .logType(LOG_TYPE_SALE)
                        .build();
                stockLogKafkaPersistenceService.saveFromKafkaPayload(stockLogPayload);
            }
            log.info("[KAFKA CONSUMER STOCK-LOG] Selesai menyimpan stock log | type=SALE | itemCount={}", payload.getDetails().size());
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER STOCK-LOG] Error memproses pesan: {}", e.getMessage(), e);
        }
    }
}
