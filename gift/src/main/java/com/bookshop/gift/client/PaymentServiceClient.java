package com.bookshop.gift.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.bookshop.gift.dto.PaymentRequestDTO;
import com.bookshop.gift.dto.PaymentResDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Client để gọi Payment Service theo kiến trúc SOA
 * 
 * Payment Service chạy trên port 8080
 * Endpoint: POST /api/payment/create
 */
@Component
public class PaymentServiceClient {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${payment.service.url:http://localhost:8080}")
    private String paymentServiceUrl;
    
    @Autowired
    public PaymentServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Tạo VNPay payment URL qua Payment Service
     */
    public PaymentResDTO createVNPayPayment(Long orderGiftId, Long amount, String orderInfo) {
        String url = paymentServiceUrl + "/api/payment/create";
        
        try {
            // Tạo request body
            PaymentRequestDTO request = new PaymentRequestDTO();
            request.setAmount(amount);
            request.setOrderInfo(orderInfo);
            request.setOrderId("G" + orderGiftId);  // Thêm prefix "G" để phân biệt Gift Order
            
            System.out.println("=== Calling Payment Service ===");
            System.out.println("URL: " + url);
            System.out.println("Request: orderGiftId=" + orderGiftId + ", amount=" + amount);
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Gọi Payment Service và nhận String response
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(request, headers),
                String.class
            );
            
            System.out.println("Response Status: " + response.getStatusCode());
            System.out.println("Response Body: " + response.getBody());
            
            // Parse JSON response thủ công
            if (response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                PaymentResDTO resDTO = new PaymentResDTO();
                resDTO.setStatus(jsonNode.get("status").asText());
                resDTO.setMessage(jsonNode.get("message").asText());
                
                // Payment Service trả về "url" (chữ thường) do Lombok serialize
                if (jsonNode.has("url")) {
                    resDTO.setURL(jsonNode.get("url").asText());
                } else if (jsonNode.has("URL")) {
                    resDTO.setURL(jsonNode.get("URL").asText());
                }
                
                System.out.println("Parsed - Status: " + resDTO.getStatus());
                System.out.println("Parsed - Message: " + resDTO.getMessage());
                System.out.println("Parsed - URL: " + resDTO.getURL());
                
                return resDTO;
            }
            
            throw new RuntimeException("Empty response from Payment Service");
                
        } catch (Exception e) {
            System.err.println("Error calling Payment Service: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error calling Payment Service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Test connection với Payment Service
     */
    public boolean isPaymentServiceAvailable() {
        try {
            String url = paymentServiceUrl + "/api/payment/create_payment";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }
}
