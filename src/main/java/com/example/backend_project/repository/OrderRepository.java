package com.example.backend_project.repository;

import com.example.backend_project.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Order findByOrderCode(String orderCode);

    // thêm hàm này
    List<Order> findByUserId(Long userId, Sort sort);
}

