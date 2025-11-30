package com.bookshop.gift.dto;

/**
 * DTO gửi request tạo thanh toán VNPay đến Payment Service
 * Khớp với PaymentRequestDTO của Payment Service (port 8080)
 */
public class PaymentRequestDTO {
    private Long amount;
    private String orderInfo;
    private String orderId;  // String để có thể gửi "G123" (với prefix)
    
    // Constructors
    public PaymentRequestDTO() {}
    
    public PaymentRequestDTO(Long amount, String orderInfo, String orderId) {
        this.amount = amount;
        this.orderInfo = orderInfo;
        this.orderId = orderId;
    }
    
    // Getters and Setters
    public Long getAmount() {
        return amount;
    }
    
    public void setAmount(Long amount) {
        this.amount = amount;
    }
    
    public String getOrderInfo() {
        return orderInfo;
    }
    
    public void setOrderInfo(String orderInfo) {
        this.orderInfo = orderInfo;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
