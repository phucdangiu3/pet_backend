// src/main/java/com/example/backend_project/controller/CommentController.java
package com.example.backend_project.controller;

import com.example.backend_project.dto.response.CommentDto;
import com.example.backend_project.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService service;


    @PostMapping("/create")
    public ResponseEntity<?> create(@Valid @RequestBody CommentDto.Create req) {
        return ResponseEntity.ok(service.create(req));
    }

    // GET /get-details/:id
    @GetMapping("/get-details/{id}")
    public ResponseEntity<?> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDetails(id));
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody CommentDto.Update req) {
        return ResponseEntity.ok(service.update(id, req));
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return ResponseEntity.ok(service.delete(id));
    }

    // GET /get-all
    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    @GetMapping("/get-by-product/{productId}")
    public ResponseEntity<?> getDetailsComment(@PathVariable Long productId) {
        return ResponseEntity.ok(service.getDetailsComment(productId));
    }
}
