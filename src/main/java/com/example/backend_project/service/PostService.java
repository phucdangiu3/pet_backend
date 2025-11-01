// src/main/java/com/example/backend_project/service/PostService.java
package com.example.backend_project.service;

import com.example.backend_project.dto.response.PostDto;
import com.example.backend_project.entity.Post;
import com.example.backend_project.repository.PostRepository;
import com.example.backend_project.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository repo;

    // CREATE
    @Transactional
    public PostDto.View createPost(PostDto.Create req) {

        if (req.getTitle() == null || req.getTitle().isBlank()
                || req.getImage() == null || req.getImage().isBlank()
                || req.getContent() == null || req.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }

        String slug = SlugUtil.toSlug(req.getTitle());

        if (repo.existsBySlug(slug)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Slug already exists. Please change the title.");
        }

        Post post = new Post();
        post.setSlug(slug);
        post.setTitle(req.getTitle());
        post.setDescription(req.getDescription());
        post.setImage(req.getImage());
        post.setContent(req.getContent());
        post.setTags(req.getTags());
        post.setPublishedAt(Instant.now()); // giống default Date.now

        Post saved = repo.save(post);
        return toView(saved);
    }


    @Transactional(readOnly = true)
    public PostDto.View getPostBySlug(String slug) {
        Post post = repo.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        return toView(post);
    }

    @Transactional(readOnly = true)
    public List<PostDto.View> getAllPosts() {
        return repo.findAllByOrderByPublishedAtDesc()
                .stream()
                .map(this::toView)
                .toList();
    }


    // UPDATE
    @Transactional
    public PostDto.View updatePost(Long id, PostDto.Update req) {
        Post post = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));


        if (req.getTitle() != null && !req.getTitle().isBlank()
                && !req.getTitle().equals(post.getTitle())) {
            String newSlug = SlugUtil.toSlug(req.getTitle());


            if (repo.existsBySlugAndIdNot(newSlug, id)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Slug for new title already exists");
            }

            post.setTitle(req.getTitle());
            post.setSlug(newSlug);
        }


        if (req.getDescription() != null) post.setDescription(req.getDescription());
        if (req.getImage() != null) post.setImage(req.getImage());
        if (req.getContent() != null) post.setContent(req.getContent());
        if (req.getTags() != null) post.setTags(req.getTags());

        Post saved = repo.save(post);
        return toView(saved);
    }

    // DELETE
    @Transactional
    public void deletePost(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found");
        }
        repo.deleteById(id);
    }


    private PostDto.View toView(Post post) {
        PostDto.View dto = new PostDto.View();
        dto.setId(post.getId());
        dto.setSlug(post.getSlug());
        dto.setTitle(post.getTitle());
        dto.setDescription(post.getDescription());
        dto.setImage(post.getImage());
        dto.setContent(post.getContent());
        dto.setTags(post.getTags());
        dto.setPublishedAt(post.getPublishedAt());
        return dto;
    }
}
