// src/main/java/com/example/backend_project/entity/Post.java
package com.example.backend_project.entity;

import com.example.backend_project.util.StringListJsonConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "posts")
@Getter
@Setter
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // slug: unique
    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String image;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;


    @Column(name = "tags_json", columnDefinition = "JSON")
    @Convert(converter = StringListJsonConverter.class)
    private List<String> tags;

    @Column(name = "published_at", nullable = false, updatable = false)
    private Instant publishedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.publishedAt == null) {
            this.publishedAt = Instant.now();
        }
    }
}
