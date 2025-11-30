package com.bookshop.gift.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO nhận response từ Payment Service
 * Khớp với PaymentResDTO của Payment Service (port 8080)
 * 
 * Response format từ Payment Service:
 * {
 *   "status": "OK",
 *   "message": "Success",
 *   "URL": "https://sandbox.vnpayment.vn/..."
 * }
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentResDTO {
    private String status;
    private String message;
    private String URL;  // Khớp với Payment Service (chữ hoa)
    
    // Constructors
    public PaymentResDTO() {}
    
    public PaymentResDTO(String status, String message, String URL) {
        this.status = status;
        this.message = message;
        this.URL = URL;
    }
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getURL() {
        return URL;
    }
    
    public void setURL(String URL) {
        this.URL = URL;
    }
}
