package com.example.backend_project.controller;

import com.example.backend_project.dto.response.UserDto;
import com.example.backend_project.repository.UserRepository;
import com.example.backend_project.service.UserService;
import com.example.backend_project.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;
    private final JwtService jwt;
    private final UserRepository userRepository;

    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(@Valid @RequestBody UserDto.SignUp req) {
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", service.signUp(req))
        );
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@Valid @RequestBody UserDto.Login req) {
        var tokens = service.login(req);
        return ResponseEntity.ok(
                Map.of(
                        "status", "OK",
                        "access_token", tokens.get("access_token"),
                        "refresh_token", tokens.get("refresh_token")
                )
        );
    }

    @PostMapping("/log-out")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        service.logout(response);
        return ResponseEntity.ok(
                Map.of(
                        "status", "OK",
                        "message", "Logout successfully"
                )
        );
    }


    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(
            @RequestHeader(value = "token", required = false) String rawHeader
    ) {
        var result = service.refreshTokenFromHeader(rawHeader);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", service.getAll())
        );
    }

    @GetMapping("/get-details/{id}")
    public ResponseEntity<?> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", service.getById(id))
        );
    }

    @PutMapping("/update-user/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody UserDto.Update req) {
        return ResponseEntity.ok(
                Map.of("status", "OK", "data", service.update(id, req))
        );
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(
                Map.of("status", "OK", "message", "Deleted")
        );
    }

    @DeleteMapping("/delete-many")
    public ResponseEntity<?> deleteAll() {
        service.deleteAll();
        return ResponseEntity.ok(
                Map.of("status", "OK", "message", "Deleted all")
        );
    }
}
