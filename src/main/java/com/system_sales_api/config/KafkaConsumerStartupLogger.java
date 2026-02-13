package com.system_sales_api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaConsumerStartupLogger {

    @Value("${kafka.topic.name}")
    private String topicName;

    @Value("${kafka.consumer.group-id.report}")
    private String groupReport;

    @Value("${kafka.consumer.group-id.stock-log}")
    private String groupStockLog;

    @Value("${kafka.consumer.group-id.monitoring}")
    private String groupMonitoring;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        log.info("========================================");
        log.info("[KAFKA] 3 consumer terdaftar untuk topic: {}", topicName);
        log.info("[KAFKA]   1. report-consumer    -> groupId = {}", groupReport);
        log.info("[KAFKA]   2. stock-log-consumer  -> groupId = {}", groupStockLog);
        log.info("[KAFKA]   3. monitoring-consumer -> groupId = {}", groupMonitoring);
        log.info("[KAFKA] Cek di Kafka: consumer groups untuk topic {} akan menampilkan 3 group di atas setelah ada poll.", topicName);
        log.info("========================================");
    }
}
