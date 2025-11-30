package com.mycompany.authservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProtectedController {
    @GetMapping("/protected")
    public java.util.Map<String,String> ok(){ return Map.of("msg","You are authenticated"); }
}
