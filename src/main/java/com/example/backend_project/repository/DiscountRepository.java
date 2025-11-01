// src/main/java/com/example/backend_project/repository/DiscountRepository.java
package com.example.backend_project.repository;

import com.example.backend_project.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiscountRepository extends JpaRepository<Discount, Long> {
    Optional<Discount> findByCode(String code);
    boolean existsByCode(String code);
}
