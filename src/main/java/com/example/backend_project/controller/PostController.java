// src/main/java/com/example/backend_project/controller/PostController.java
package com.example.backend_project.controller;

import com.example.backend_project.dto.response.PostDto;
import com.example.backend_project.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService service;

    // createPost
    @PostMapping("/create")
    public ResponseEntity<?> create(@Valid @RequestBody PostDto.Create req) {
        PostDto.View created = service.createPost(req);
        return ResponseEntity.status(201).body(
                Map.of("status", "OK", "data", created)
        );
    }

    // getAllPosts
    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        List<PostDto.View> list = service.getAllPosts();
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", list)
        );
    }

    // getPostDetail by slug
    @GetMapping("/get-details/{slug}")
    public ResponseEntity<?> getDetails(@PathVariable String slug) {
        PostDto.View dto = service.getPostBySlug(slug);
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", dto)
        );
    }

    // updatePost
    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody PostDto.Update req) {
        PostDto.View dto = service.updatePost(id, req);
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", dto)
        );
    }

    // deletePost
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.deletePost(id);
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", Map.of("message", "Post deleted successfully"))
        );
    }
}
