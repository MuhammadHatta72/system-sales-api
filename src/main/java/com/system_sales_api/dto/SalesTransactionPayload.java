package com.system_sales_api.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SalesTransactionPayload {

    private LocalDate transactionDate;
    private BigDecimal totalPrice;
    private List<SalesTransactionDetailPayload> details;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SalesTransactionDetailPayload {
        private Long productId;
        private String productName;
        private Integer qty;
        private BigDecimal price;
        private BigDecimal totalPrice;
    }
}
