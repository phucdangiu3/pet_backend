package com.example.backend_project.service;

import com.example.backend_project.dto.response.UserDto;
import com.example.backend_project.entity.User;
import com.example.backend_project.mapper.UserMapper;
import com.example.backend_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;
    private final JwtService jwt;


    public UserDto.View signUp(UserDto.SignUp req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password mismatch");
        }
        if (repo.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email đã tồn tại");
        }
        if (repo.existsByPhone(req.getPhone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone đã tồn tại");
        }

        User u = new User();
        String email = req.getEmail().trim().toLowerCase();
        String phone = req.getPhone().trim();

        u.setEmail(email);
        u.setPhone(phone);
        u.setName(req.getName());
        u.setIsAdmin(false);
        u.setPassword(encoder.encode(req.getPassword()));

        u = repo.save(u);

        return new UserDto.View(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getIsAdmin(),
                u.getPhone(),
                u.getAddress(),
                u.getAvatar(),
                u.getCity()
        );
    }

    // ================= LOGIN =================
    public Map<String, String> login(UserDto.Login req) {
        User u = repo.findByEmail(req.getEmail())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email không đúng")
                );

        if (!encoder.matches(req.getPassword(), u.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu sai");
        }

        String access = jwt.genAccessToken(u.getId(), u.getIsAdmin());
        String refresh = jwt.genRefreshToken(u.getId(), u.getIsAdmin());

        return Map.of(
                "access_token", access,
                "refresh_token", refresh
        );
    }

    // ================= LOGOUT =================
    // giống Node: clear cookie refresh_token nếu sau này bạn set cookie httpOnly
    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("refresh_token", "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0); // expire ngay
        response.addCookie(cookie);
    }

    // ================= REFRESH TOKEN =================

    public Map<String, Object> refreshTokenFromHeader(String rawHeader) {
        if (rawHeader == null || rawHeader.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The token is required"
            );
        }


        String[] parts = rawHeader.split(" ");
        if (parts.length != 2 || !"Bearer".equalsIgnoreCase(parts[0])) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid token format"
            );
        }

        String refreshToken = parts[1];


        String newAccessToken = jwt.refreshAccessTokenFromRefreshToken(refreshToken);


        return Map.of(
                "status", "OK",
                "access_token", newAccessToken,
                "refresh_token", refreshToken
        );
    }

    // ================= GET ALL USERS =================
    public List<UserDto.View> getAll() {
        return repo.findAll()
                .stream()
                .map(mapper::toView)
                .toList();
    }

    // ================= GET USER BY ID =================
    public UserDto.View getById(Long id) {
        return repo.findById(id)
                .map(mapper::toView)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
                );
    }

    // ================= UPDATE USER =================
    public UserDto.View update(Long id, UserDto.Update req) {
        User u = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
                );

        mapper.updateUserFromDto(req, u);

        // nếu có đổi password -> mã hoá lại
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(encoder.encode(req.getPassword()));
        }


        if (req.getIsAdmin() != null) {
            u.setIsAdmin(req.getIsAdmin());
        }

        u = repo.save(u);
        return mapper.toView(u);
    }

    // ================= DELETE ONE =================
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }
        repo.deleteById(id);
    }

    // ================= DELETE ALL =================
    public void deleteAll() {
        repo.deleteAll();
    }
}
