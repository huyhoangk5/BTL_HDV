package com.fbook.admin_service.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String dashboard() {
        return "index";
    }

    @GetMapping("/order")
    public String orderPage() {
        return "order";
    }

    @GetMapping("/user")
    public String userPage() {
        return "user";
    }

    @GetMapping("/membership")
    public String membershipPage() {
        return "membership";
    }

    @GetMapping("/giftPackage")
    public String giftPackagePage() {
        return "gift-package";
    }

    @GetMapping("/orderGift")
    public String orderGiftPage() {
        return "order-gift";
    }
}
