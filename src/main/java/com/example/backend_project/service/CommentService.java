// src/main/java/com/example/backend_project/service/CommentService.java
package com.example.backend_project.service;

import com.example.backend_project.dto.response.CommentDto;
import com.example.backend_project.entity.Comment;
import com.example.backend_project.entity.User;
import com.example.backend_project.repository.CommentRepository;
import com.example.backend_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository repo;
    private final UserRepository userRepo; // ✅ dùng để lấy tên user


    @Transactional
    public Map<String, Object> create(CommentDto.Create req) {


        if (req.getContent() == null || req.getContent().isBlank()
                || req.getProductId() == null
                || req.getUserId() == null
                || req.getRating() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Content, productId, userId, rating are required"
            );
        }


        if (req.getRating() < 1 || req.getRating() > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5"
            );
        }


        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found for userId=" + req.getUserId()
                ));


        Comment c = new Comment();
        c.setContent(req.getContent());
        c.setProductId(req.getProductId());
        c.setUserId(req.getUserId());
        c.setImages(req.getImages());
        c.setRating(req.getRating());
        c.setName(user.getName()); // ✅ snapshot tên user tại thời điểm comment

        Comment saved = repo.save(c);

        return Map.of(
                "status", "OK",
                "message", "SUCCESS",
                "data", toView(saved)
        );
    }


    @Transactional
    public Map<String, Object> update(Long id, CommentDto.Update req) {
        Comment c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy bình luận để cập nhật"
                ));

        if (req.getContent() != null) {
            c.setContent(req.getContent());
        }

        if (req.getRating() != null) {
            int r = req.getRating();
            if (r < 1 || r > 5) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Rating must be between 1 and 5"
                );
            }
            c.setRating(r);
        }

        if (req.getImages() != null) {
            c.setImages(req.getImages());
        }

        Comment saved = repo.save(c);

        return Map.of(
                "status", "OK",
                "message", "Cập nhật bình luận thành công",
                "data", toView(saved)
        );
    }


    @Transactional(readOnly = true)
    public Map<String, Object> getDetails(Long id) {
        Comment c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "The comment is not defined"
                ));

        return Map.of(
                "status", "OK",
                "message", "Success",
                "data", toView(c)
        );
    }


    @Transactional(readOnly = true)
    public Map<String, Object> getAll() {
        List<CommentDto.View> list = repo.findAll().stream()
                .map(this::toView)
                .toList();

        return Map.of(
                "status", "OK",
                "message", "Success",
                "data", list
        );
    }


    @Transactional
    public Map<String, Object> delete(Long id) {
        Comment c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comment not found"
                ));

        repo.delete(c);

        return Map.of(
                "status", "OK",
                "message", "Comment deleted successfully",
                "data", toView(c)
        );
    }


    @Transactional(readOnly = true)
    public Map<String, Object> getDetailsComment(Long productId) {
        // Lấy list comment theo productId, mới nhất trước
        List<Comment> listEntity =
                repo.findByProductIdOrderByCreatedAtDesc(productId);

        // Map -> DTO.View để trả ra FE
        List<CommentDto.View> list = listEntity.stream()
                .map(this::toView)
                .toList();

        return Map.of(
                "status", "OK",
                "message", "Success",
                "data", list
        );
    }


    private CommentDto.View toView(Comment c) {
        CommentDto.View v = new CommentDto.View();
        v.setId(c.getId());
        v.setContent(c.getContent());
        v.setProductId(c.getProductId());
        v.setUserId(c.getUserId());
        v.setUserName(c.getName()); // ✅ thêm tên user để FE hiển thị
        v.setImages(c.getImages());
        v.setRating(c.getRating());
        v.setCreatedAt(c.getCreatedAt());
        v.setUpdatedAt(c.getUpdatedAt());
        return v;
    }
}
