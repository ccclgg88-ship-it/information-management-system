package com.example.manage.common;

import java.util.List;

public class InsufficientStockException extends RuntimeException {
    private final List<StockShortage> shortages;

    public InsufficientStockException(List<StockShortage> shortages) {
        super("库存不足");
        this.shortages = shortages;
    }

    public List<StockShortage> getShortages() {
        return shortages;
    }

    public static class StockShortage {
        private Long productId;
        private String productName;
        private Integer requested;
        private Integer available;

        public StockShortage(Long productId, String productName, Integer requested, Integer available) {
            this.productId = productId;
            this.productName = productName;
            this.requested = requested;
            this.available = available;
        }

        public Long getProductId() { return productId; }
        public String getProductName() { return productName; }
        public Integer getRequested() { return requested; }
        public Integer getAvailable() { return available; }
    }
}
