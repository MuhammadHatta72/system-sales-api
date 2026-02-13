package com.system_sales_api.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.system_sales_api.dto.SalesTransactionPayload;
import com.system_sales_api.service.TransactionKafkaPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportKafkaConsumer {

    private final ObjectMapper objectMapper;
    private final TransactionKafkaPersistenceService transactionKafkaPersistenceService;

    @KafkaListener(
            id = "report-consumer",
            topics = "${kafka.topic.name}",
            groupId = "${kafka.consumer.group-id.report}"
    )
    public void consume(String message) {
        try {
            log.info("[KAFKA CONSUMER REPORT] Menerima pesan dari topic sales-transaction-hatta");
            SalesTransactionPayload payload = objectMapper.readValue(message, SalesTransactionPayload.class);
            if (payload == null || payload.getDetails() == null || payload.getDetails().isEmpty()) {
                log.warn("[KAFKA CONSUMER REPORT] Payload tidak valid: null atau details kosong");
                return;
            }
            int itemCount = payload.getDetails().size();
            log.info("[KAFKA CONSUMER REPORT] Memproses transaksi | date={} | totalPrice={} | items={}", payload.getTransactionDate(), payload.getTotalPrice(), itemCount);
            var transaction = transactionKafkaPersistenceService.saveFromKafkaPayload(payload);
            log.info("[KAFKA CONSUMER REPORT] Selesai menyimpan sales report | transactionId={} | totalPrice={}", transaction.getId(), transaction.getTotalPrice());
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER REPORT] Error memproses pesan: {}", e.getMessage(), e);
        }
    }
}
