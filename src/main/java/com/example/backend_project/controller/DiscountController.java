// src/main/java/com/example/backend_project/controller/DiscountController.java
package com.example.backend_project.controller;

import com.example.backend_project.dto.response.DiscountDto;
import com.example.backend_project.service.DiscountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discount")
@RequiredArgsConstructor
public class DiscountController {

    private final DiscountService service;

    // POST /create
    @PostMapping("/create")
    public ResponseEntity<?> create(@Valid @RequestBody DiscountDto.Create req) {
        return ResponseEntity.ok(service.create(req));
    }

    // POST /check
    @PostMapping("/check")
    public ResponseEntity<?> check(@Valid @RequestBody DiscountDto.CheckRequest req) {
        return ResponseEntity.ok(service.check(req.getCode()));
    }

    // GET /get-all
    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // PUT /update/{id}
    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody DiscountDto.Update req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    // DELETE /delete/{id}
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return ResponseEntity.ok(service.delete(id));
    }
}
