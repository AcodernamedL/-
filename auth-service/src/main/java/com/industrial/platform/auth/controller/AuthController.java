package com.industrial.platform.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if ("admin".equals(username) && "123456".equals(password)) {
            return ResponseEntity.ok(Map.of(
                "token", "token-admin-888",
                "message", "Login successful"
            ));
        } else {
            return ResponseEntity.status(401).body(Map.of(
                "message", "Invalid username or password"
            ));
        }
    }
}