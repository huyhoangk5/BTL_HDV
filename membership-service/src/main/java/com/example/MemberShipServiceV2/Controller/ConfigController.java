package com.example.MemberShipServiceV2.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.context.annotation.PropertySource; // 👈 Cần import này

import java.util.Map;
import java.util.HashMap;

@PropertySource("classpath:config.properties")
@RestController
@RequestMapping("/config")
//@CrossOrigin(origins = "http://localhost:8081")
public class ConfigController {

    // Inject các giá trị từ config.properties
    @Value("${api.domain}")
    private String domain;

    @Value("${api.bank.discounts}")
    private String bankDiscountsUrl;

    @Value("${api.membership.register}")
    private String membershipRegisterUrl;

    @GetMapping("/frontend-urls")
    public Map<String, String> getFrontendUrls() {
        // Trả về một đối tượng JSON chứa các URL cần thiết cho Frontend
        Map<String, String> config = new HashMap<>();
        config.put("domain", domain);
        config.put("bankDiscountsUrl", bankDiscountsUrl);
        config.put("membershipRegisterUrl", membershipRegisterUrl);
        return config;
    }
}