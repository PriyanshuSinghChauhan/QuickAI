package com.quickai.backend.service;

import com.quickai.backend.dto.CreationResponse;
import com.quickai.backend.entity.Creation;
import com.quickai.backend.entity.User;
import com.quickai.backend.repository.CreationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final CreationRepository creationRepository;

    public List<CreationResponse> getUserCreations(User user) {
        return creationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<CreationResponse> getPublishedCreations() {
        return creationRepository.findByPublishTrueOrderByCreatedAtDesc();
    }

    public String toggleLike(Long id, User user) {

        Creation creation = creationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Creation not found"));

        String message, email = user.getEmail();

        if (creation.getLikes().contains(email)) {
            creation.getLikes().remove(email);
            message = "Creation Unliked";
        } else {
            creation.getLikes().add(email);
            message = "Creation Liked";
        }

        creationRepository.save(creation);

        return message;
    }
}
