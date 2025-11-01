package com.example.backend_project.controller;

import com.example.backend_project.dto.response.OrderDto;
import com.example.backend_project.service.JwtService;
import com.example.backend_project.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;
    private final JwtService jwtService;


    @PostMapping("/create")
    public ResponseEntity<?> create(
            HttpServletRequest request,
            @Valid @RequestBody OrderDto.Create req
    ) {
        Long userId = getCurrentUserIdFromToken(request); // lấy từ token
        return ResponseEntity.ok(service.create(req, userId));
    }

    @GetMapping("/get-details-order/{id}")
    public ResponseEntity<?> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("status", "OK", "data", service.getById(id)));
    }

    @GetMapping("/get-all-order")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(Map.of("status", "OK", "data", service.getAll()));
    }



    @GetMapping("/get-all-order/{id}")
    public ResponseEntity<?> getAllOrderDetails(@PathVariable("id") Long userId) {

        if (userId == null) {
            return ResponseEntity.ok(
                    Map.of(
                            "status", "ERR",
                            "message", "The userId is required"
                    )
            );
        }

        return ResponseEntity.ok(service.getAllOrderDetails(userId));
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody OrderDto.Update req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/cancel-order/{id}")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancel(id));
    }


    private Long getCurrentUserIdFromToken(HttpServletRequest request) {
        String header = request.getHeader("token");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid token header");
        }

        String rawToken = header.substring(7); // cắt "Bearer "

        return jwtService.extractUserIdFromAccessToken(rawToken);
    }
}

