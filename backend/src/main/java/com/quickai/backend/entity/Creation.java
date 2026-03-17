package com.quickai.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "creations",
        indexes = {
                @Index(name = "idx_creation_user", columnList = "user_id"),
                @Index(name = "idx_creation_publish", columnList = "publish")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Creation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String prompt;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String type;

    @Column(nullable = false)
    private boolean publish;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "creation_likes",
            joinColumns = @JoinColumn(name = "creation_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"creation_id", "email"})
    )
    @Column(name = "email")
    private Set<String> likes = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}