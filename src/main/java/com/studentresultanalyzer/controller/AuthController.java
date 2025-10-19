package com.studentresultanalyzer.controller;

import com.studentresultanalyzer.model.User;
import com.studentresultanalyzer.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String username = payload.getOrDefault("username", "");
        String password = payload.getOrDefault("password", "");
        String role = payload.getOrDefault("role", "");
        Optional<User> user = authService.validateLogin(username, password, role);
        return user.<ResponseEntity<?>>map(value -> ResponseEntity.ok(authService.toLoginResponse(value)))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("message", "Invalid credentials")));
    }
}
