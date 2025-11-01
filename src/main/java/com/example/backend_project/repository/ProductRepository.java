// src/main/java/com/example/backend_project/repository/ProductRepository.java
package com.example.backend_project.repository;

import com.example.backend_project.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // search theo name (không phân biệt hoa thường)
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // filter đơn giản theo type/color/tag (có thể mở rộng thêm)
    Page<Product> findByTypeIgnoreCase(String type, Pageable pageable);
}
