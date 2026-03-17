package com.quickai.backend.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CreationRequest {

    private String prompt;
    private int length;
    private MultipartFile file;
    private boolean publish;
}