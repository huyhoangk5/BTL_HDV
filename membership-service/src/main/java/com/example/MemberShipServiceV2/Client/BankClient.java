package com.example.MemberShipServiceV2.Client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Component
public class BankClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private static String domain;
    private static String discountUrl;

    // Load config khi class được nạp
    static {
        try (InputStream input = BankClient.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);

            domain = prop.getProperty("api.domain");
            discountUrl = prop.getProperty("api.bank.discount");

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public double getDiscount(String bankType) {
        // Gọi API của BankService (đang chạy trên cổng 8080)
        String url = domain + discountUrl + "/" + bankType;

        try {
            // Cẩn thận: Nếu BankService chưa chạy, đoạn này sẽ lỗi
            // getForObject sẽ trả về 0.0 nếu API trả về null
            Double discount = restTemplate.getForObject(url, Double.class);
            return (discount != null) ? discount : 0.0;

        } catch (Exception e) {
            // Xử lý lỗi nếu không gọi được BankService
            System.err.println("Lỗi khi gọi BankService: " + e.getMessage());
            return 0.0; // Trả về 0 nếu có lỗi
        }
    }
}
