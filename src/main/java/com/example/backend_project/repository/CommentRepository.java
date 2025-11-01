// src/main/java/com/example/backend_project/repository/CommentRepository.java
package com.example.backend_project.repository;

import com.example.backend_project.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;  // ✅ thêm dòng này

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // ✅ Lấy danh sách comment theo productId, sắp xếp theo createdAt giảm dần
    List<Comment> findByProductIdOrderByCreatedAtDesc(Long productId);

}
