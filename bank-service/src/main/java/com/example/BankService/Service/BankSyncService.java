package com.example.BankService.Service;

import com.example.BankService.Entity.BankDiscount;
import com.example.BankService.Repository.BankDiscountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankSyncService {

    private final BankDiscountRepository repository;
    private final ObjectMapper objectMapper;

    // Tên file lưu trữ
    private static final String FILE_PATH = "src/main/resources/banks.json";

    public void syncDbToFile() {
        // 1. Lấy toàn bộ dữ liệu từ DB
        List<BankDiscount> discounts = repository.findAll();

        // 2. Chuyển đổi List<Entity> sang Map<String, Double> cho dễ dùng
        Map<String, Double> dataMap = new HashMap<>();
        for (BankDiscount item : discounts) {
            dataMap.put(item.getBankName(), item.getDiscountPercent());
        }

        // 3. Ghi đè vào file JSON
        try {
            // Tạo file nếu chưa có (hoặc ghi đè)
            File file = new File(FILE_PATH);
            // Ở đây tôi lưu ra file banks_cache.json để tránh lỗi read-only trong file JAR
            objectMapper.writeValue(new File("banks_cache.json"), dataMap);

            System.out.println("✅ Đã đồng bộ dữ liệu từ DB sang file banks_cache.json: " + dataMap);
        } catch (IOException e) {
            System.err.println("❌ Lỗi ghi file JSON: " + e.getMessage());
        }
    }
}