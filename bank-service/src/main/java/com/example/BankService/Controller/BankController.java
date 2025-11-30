package com.example.BankService.Controller;

import com.example.BankService.Service.BankSyncService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/bank")
@RequiredArgsConstructor
public class BankController {

    private final BankSyncService bankSyncService;
    private final ObjectMapper objectMapper;

    // Cache trong RAM để phục vụ siêu tốc
    private Map<String, Double> bankDiscountsCache = new HashMap<>();

    /**
     * Bước 1: Chạy ngay khi khởi động app
     * Sync từ DB -> File -> RAM
     * 
     * Note: Sử dụng @PostConstruct với depends-on để đảm bảo DataInitializer chạy trước
     */
    @PostConstruct
    public void init() {
        // Delay nhỏ để đảm bảo DataInitializer đã chạy xong
        try {
            Thread.sleep(1000); // Đợi 1 giây
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 1. Đồng bộ DB ra File trước
        bankSyncService.syncDbToFile();

        // 2. Đọc từ File vào RAM
        loadCacheFromFile();
    }

    private void loadCacheFromFile() {
        try {
            File file = new File("banks_cache.json");
            if (file.exists()) {
                bankDiscountsCache = objectMapper.readValue(file, new TypeReference<Map<String, Double>>() {});
                System.out.println("📥 Đã tải cache vào RAM: " + bankDiscountsCache);
            }
        } catch (IOException e) {
            System.err.println("Không đọc được file cache: " + e.getMessage());
        }
    }

    /**
     * API đặc biệt: Gọi cái này để cập nhật dữ liệu nóng mà không cần tắt server
     */
    @PostMapping("/refresh")
    public String refreshData() {
        init(); // Chạy lại quy trình Sync -> Load
        return "Dữ liệu đã được cập nhật từ Database!";
    }

    // --- CÁC API CŨ (Đọc từ RAM) ---

    @GetMapping("/discounts")
    public Map<String, Double> getAllDiscounts() {
        return bankDiscountsCache;
    }

    @GetMapping("/discount/{bankType}")
    public Double getDiscount(@PathVariable String bankType) {
        return bankDiscountsCache.getOrDefault(bankType, 0.0);
    }
}