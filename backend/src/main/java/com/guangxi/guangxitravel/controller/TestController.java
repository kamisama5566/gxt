package com.guangxi.guangxitravel.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@RestController
@RequestMapping("/api")
public class TestController {



    @GetMapping("/test")
    public String test() {
        return "后端启动成功";
    }

    @GetMapping("/generate-password")
    public ResponseEntity<?> generatePassword(@RequestParam String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encoded = encoder.encode(password);
        return ResponseEntity.ok(Map.of(
            "original", password,
            "encoded", encoded,
            "matches", encoder.matches(password, encoded)
        ));
    }
}