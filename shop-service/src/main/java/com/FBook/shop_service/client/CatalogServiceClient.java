package com.FBook.shop_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class CatalogServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.catalog.url:http://localhost:8082}")
    private String catalogServiceUrl;
    
    public CatalogServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Lấy thông tin sách từ Catalog Service
     */
    public Map<String, Object> getBookById(Long bookId) {
        String url = catalogServiceUrl + "/api/catalog/book/" + bookId;
        return restTemplate.getForObject(url, Map.class);
    }
    
    /**
     * Lấy danh sách tất cả sách
     */
    public List<Map<String, Object>> getAllBooks() {
        String url = catalogServiceUrl + "/api/catalog/books";
        return restTemplate.getForObject(url, List.class);
    }
    
    /**
     * Tìm kiếm sách
     */
    public List<Map<String, Object>> searchBooks(String query) {
        String url = catalogServiceUrl + "/api/catalog/search?query=" + query;
        return restTemplate.getForObject(url, List.class);
    }
}
