package com.quickai.backend.controller;

import com.quickai.backend.dto.AuthRequest;
import com.quickai.backend.dto.AuthResponse;
import com.quickai.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity.ok(
                Map.of(
                    "success", true,
                    "email", response.getEmail(),
                    "token", response.getToken()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String,Object>> login(@RequestBody AuthRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(
                Map.of(
                    "success", true,
                    "email", response.getEmail(),
                    "token", response.getToken()
                )
        );
    }
}