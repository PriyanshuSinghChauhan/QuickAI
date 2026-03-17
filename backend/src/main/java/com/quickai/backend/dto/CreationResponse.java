package com.quickai.backend.dto;

import java.time.LocalDateTime;
import java.util.Set;

public interface CreationResponse {

    Long getId();
    String getPrompt();
    String getContent();
    String getType();
    boolean isPublish();
    Set<String> getLikes();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
}