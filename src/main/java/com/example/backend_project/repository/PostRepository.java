// src/main/java/com/example/backend_project/repository/PostRepository.java
package com.example.backend_project.repository;

import com.example.backend_project.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    Optional<Post> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // check slug trùng khi update (exclude id hiện tại)
    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Post> findAllByOrderByPublishedAtDesc();
}
