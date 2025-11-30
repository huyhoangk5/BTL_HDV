package com.example.MemberShipServiceV2.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Dùng @Controller (không phải @RestController) cho View
public class ViewController {

    @GetMapping("/dang-ky-thanh-vien")
    public String showRegistrationPage() {
        // Trả về tên file HTML trong thư mục /resources/templates/
        return "dangKyThanhVien";
    }
}
