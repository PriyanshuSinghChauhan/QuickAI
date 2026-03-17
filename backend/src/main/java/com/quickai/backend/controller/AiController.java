package com.quickai.backend.controller;

import com.cloudinary.*;
import com.quickai.backend.dto.CreationRequest;
import com.quickai.backend.entity.User;
import com.quickai.backend.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/generate-article")
    public ResponseEntity<Map<String,Object>> generateArticle(@RequestBody CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String response = aiService.generateArticle(request);

        aiService.saveCreation(request, response, "article", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", response
        ));
    }

    @PostMapping("/generate-blog-title")
    public ResponseEntity<Map<String,Object>> generateBlogTitle(@RequestBody CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String response = aiService.generateBlogTitle(request);

        aiService.saveCreation(request, response, "blog-title", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", response
        ));
    }

    @PostMapping("/generate-image")
    public ResponseEntity<Map<String,Object>> generateImage(@RequestBody CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String secureURL = aiService.generateImage(request);

        aiService.saveCreation(request, secureURL, "image", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", secureURL
        ));
    }

    @PostMapping(value = "/remove-image-background", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String,Object>> removeImageBackground(@ModelAttribute CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String secureURL = aiService.removeImageBackground(request);

        aiService.saveCreation(request, secureURL, "image", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", secureURL
        ));
    }

    @PostMapping(value = "/remove-image-object", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String,Object>> removeImageObject(@ModelAttribute CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String secureURL = aiService.removeImageObject(request);

        aiService.saveCreation(request, secureURL, "image", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", secureURL
        ));
    }

    @PostMapping(value = "/resume-review", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String,Object>> resumeReview(@ModelAttribute CreationRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String response = aiService.resumeReview(request);

        aiService.saveCreation(request, response, "resume-review", user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "content", response
        ));
    }
}