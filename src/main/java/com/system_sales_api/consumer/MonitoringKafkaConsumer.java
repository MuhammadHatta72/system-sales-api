package com.system_sales_api.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.system_sales_api.dto.SalesTransactionPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonitoringKafkaConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
            id = "monitoring-consumer",
            topics = "${kafka.topic.name}",
            groupId = "${kafka.consumer.group-id.monitoring}"
    )
    public void consume(String message) {
        try {
            log.info("[KAFKA CONSUMER MONITORING] Menerima pesan dari topic sales-transaction-hatta");
            SalesTransactionPayload payload = objectMapper.readValue(message, SalesTransactionPayload.class);
            if (payload != null) {
                int items = payload.getDetails() != null ? payload.getDetails().size() : 0;
                log.info("[KAFKA CONSUMER MONITORING] Event transaksi | date={} | totalPrice={} | items={}",
                        payload.getTransactionDate(), payload.getTotalPrice(), items);
            }
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER MONITORING] Error parsing pesan: {}", e.getMessage());
        }
    }
}
