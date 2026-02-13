package com.system_sales_api.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockLogPayload {

    private Long productId;
    /** Perubahan jumlah (+ atau -). */
    private Integer quantityChange;
    /** SALE | PURCHASE | ADJUSTMENT */
    private String logType;
}
