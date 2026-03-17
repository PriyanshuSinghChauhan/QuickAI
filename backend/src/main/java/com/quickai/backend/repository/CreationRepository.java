package com.quickai.backend.repository;

import com.quickai.backend.dto.CreationResponse;
import com.quickai.backend.entity.Creation;
import com.quickai.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreationRepository extends JpaRepository<Creation, Long> {

    // Dashboard → Get creations of logged-in user
    List<CreationResponse> findByUserOrderByCreatedAtDesc(User user);

    // Community → Get published creations
    List<CreationResponse> findByPublishTrueOrderByCreatedAtDesc();

    // Get only published creations of specific user
    List<CreationResponse> findByUserAndPublishTrueOrderByCreatedAtDesc(User user);

    // Filter by type (optional future use)
    List<CreationResponse> findByTypeAndPublishTrueOrderByCreatedAtDesc(String type);
}