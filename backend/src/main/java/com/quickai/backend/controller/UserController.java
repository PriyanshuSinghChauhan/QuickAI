package com.quickai.backend.controller;

import com.quickai.backend.dto.CreationResponse;
import com.quickai.backend.entity.Creation;
import com.quickai.backend.entity.User;
import com.quickai.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get-user-creations")
    public ResponseEntity<Map<String,Object>> getUserCreations(Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        List<CreationResponse> creations = userService.getUserCreations(user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "creations", creations
        ));
    }

    @GetMapping("/get-published-creations")
    public ResponseEntity<Map<String,Object>> getPublishedCreations() {

        List<CreationResponse> creations = userService.getPublishedCreations();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "creations", creations
        ));
    }

    @PostMapping("/toggle-like-creation")
    public ResponseEntity<Map<String,Object>> toggleLike(@RequestBody Map<String, Long> body, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String message = userService.toggleLike(body.get("id"), user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", message
        ));
    }
}