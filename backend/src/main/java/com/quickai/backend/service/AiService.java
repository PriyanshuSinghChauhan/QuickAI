package com.quickai.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.quickai.backend.dto.CreationRequest;
import com.quickai.backend.entity.*;
import com.quickai.backend.repository.*;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.HashSet;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;
    @Value("${clipdrop.api.key}")
    private String clipdropApiKey;

    private final CreationRepository creationRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final Dotenv dotenv = Dotenv.load();
    private final Cloudinary cloudinary = new Cloudinary(dotenv.get("CLOUDINARY_URL"));

    public void saveCreation(CreationRequest request, String response, String type, User user) {

        User managedUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Creation creation = Creation.builder()
                .user(managedUser)
                .prompt(request.getPrompt())
                .content(response)
                .type(type)
                .publish(request.isPublish())
                .likes(new HashSet<>())
                .build();

        creationRepository.save(creation);
    }

    public String generateArticle(CreationRequest request) {

        Client client = Client.builder().apiKey(geminiApiKey).build();

        GenerateContentConfig config = GenerateContentConfig.builder()
                .temperature(0.7f)
                .maxOutputTokens(request.getLength())
                .build();

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        request.getPrompt(),
                        config
                );

        return response.text();
    }

    public String generateBlogTitle(CreationRequest request) {

        Client client = Client.builder().apiKey(geminiApiKey).build();

        GenerateContentConfig config = GenerateContentConfig.builder()
                .temperature(0.7f)
                .maxOutputTokens(100)
                .build();

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        request.getPrompt(),
                        config
                );

        return response.text();
    }

    public String generateImage(CreationRequest request) {

        String url = "https://clipdrop-api.co/text-to-image/v1";

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-api-key", clipdropApiKey);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("prompt", request.getPrompt());

        HttpEntity<MultiValueMap<String, Object>> newRequest =
                new HttpEntity<>(body, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                newRequest,
                byte[].class
        );

        Map uploadResult;

        try {
            uploadResult = cloudinary.uploader().upload(
                    response.getBody(),
                    ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }

        String secureURL = uploadResult.get("secure_url").toString();

        return secureURL;
    }

    public String removeImageBackground(CreationRequest request) {

        MultipartFile image = request.getFile();

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image is empty");
        }

        Map uploadResult;

        try {
            uploadResult = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }

        String secureURL = cloudinary.url()
                .transformation(new Transformation().effect("background_removal"))
                .generate((String) uploadResult.get("public_id"));

        return secureURL;
    }

    public String removeImageObject(CreationRequest request) {

        MultipartFile image = request.getFile();

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image is empty");
        }

        Map uploadResult;

        try {
            uploadResult = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }

        String secureURL = cloudinary.url()
                .transformation(new Transformation().effect("gen_remove:" + request.getPrompt()))
                .generate((String) uploadResult.get("public_id"));

        return secureURL;
    }

    public String resumeReview(CreationRequest request) {

        Client client = Client.builder().apiKey(geminiApiKey).build();

        GenerateContentConfig config = GenerateContentConfig.builder()
                .temperature(0.7f)
                .maxOutputTokens(1000)
                .build();


        String text;

        try (PDDocument document = PDDocument.load(request.getFile().getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(document);
        } catch (IOException e) {
            throw new RuntimeException("Error reading PDF file", e);
        }

        String prompt = request.getPrompt() + text;

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        config
                );

        return response.text();
    }
}