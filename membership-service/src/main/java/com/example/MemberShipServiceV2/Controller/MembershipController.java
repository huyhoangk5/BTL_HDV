package com.example.MemberShipServiceV2.Controller;

import com.example.MemberShipServiceV2.Entity.Membership;
import com.example.MemberShipServiceV2.Service.MembershipService;
import com.example.MemberShipServiceV2.dto.MembershipRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller // Dùng @Controller thay vì @RestController để có thể trả về view (HTML)
@RequestMapping("/api/membership")
public class MembershipController {

    private final MembershipService membershipService;

    // Sửa lại constructor để Spring tự động tiêm (inject) service
    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    /**
     * API này xử lý việc submit form
     * Dùng @ResponseBody để báo Spring trả về JSON thay vì tìm view
     */
    @PostMapping("/register")
    @ResponseBody // Quan trọng!
    public ResponseEntity<Membership> register(@RequestBody MembershipRequest request) {
        Membership saved = membershipService.register(request);
        return ResponseEntity.ok(saved);
    }
}

// === TẠO THÊM 1 FILE CONTROLLER ĐỂ PHỤC VỤ HTML ===
// (Hoặc bạn có thể thêm method vào MembershipController)

//@Controller
//class ViewController {
//    /**
//     * Khi người dùng truy cập "http://localhost:8081/dang-ky-thanh-vien"
//     * Spring Boot (với Thymeleaf) sẽ tìm file "dangKyThanhVien.html"
//     * trong "src/main/resources/templates" và trả về
//     */
//    @GetMapping("/dang-ky-thanh-vien")
//    public String showRegistrationPage() {
//        return "dangKyThanhVien"; // Tên của file HTML (không có .html)
//    }
//}
