package com.example.manage.common;

import java.util.List;

public class InsufficientStockException extends RuntimeException {
    private final List<StockInsufficientInfo> stockInsufficientInfoList;
    
    public InsufficientStockException(List<StockInsufficientInfo> stockInsufficientInfoList) {
        super("库存不足");
        this.stockInsufficientInfoList = stockInsufficientInfoList;
    }
    
    public List<StockInsufficientInfo> getStockInsufficientInfoList() {
        return stockInsufficientInfoList;
    }
    
    public static class StockInsufficientInfo {
        private Long productId;
        private String productName;
        private Integer requested;
        private Integer available;
        
        public StockInsufficientInfo(Long productId, String productName, Integer requested, Integer available) {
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
