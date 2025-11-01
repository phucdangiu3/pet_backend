// src/main/java/com/example/backend_project/controller/ProductController.java
package com.example.backend_project.controller;

import com.example.backend_project.dto.response.ProductDto;
import com.example.backend_project.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @PostMapping("/create")
    public ResponseEntity<?> create(@Valid @RequestBody ProductDto.Create req) {
        return ResponseEntity.ok(Map.of("status","OK","data", service.create(req)));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ProductDto.Update req) {
        return ResponseEntity.ok(Map.of("status","OK","data", service.update(id, req)));
    }

    @GetMapping("/get-details/{id}")
    public ResponseEntity<?> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("status","OK","data", service.getById(id)));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of("status","OK","message","Delete product success"));
    }

    @PostMapping("/delete-many")
    public ResponseEntity<?> deleteMany(@RequestBody ProductDto.DeleteMany req) {
        service.deleteMany(req.getIds());
        return ResponseEntity.ok(Map.of("status","OK","message","Delete product success"));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAll(@RequestParam(required=false) Integer limit,
                                    @RequestParam(required=false) Integer page,
                                    @RequestParam(required=false) String sort,
                                    @RequestParam(required=false) String filter,
                                    @RequestParam(required=false, name="search") String q) {
        return ResponseEntity.ok(service.getAll(limit, page, sort, filter, q));
    }

    @GetMapping("/get-all-type")
    public ResponseEntity<?> getAllType() {
        return ResponseEntity.ok(Map.of("status","OK","data", service.getAllType()));
    }
}
