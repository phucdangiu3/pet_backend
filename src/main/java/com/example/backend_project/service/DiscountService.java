// src/main/java/com/example/backend_project/service/DiscountService.java
package com.example.backend_project.service;

import com.example.backend_project.dto.response.DiscountDto;
import com.example.backend_project.entity.Discount;
import com.example.backend_project.repository.DiscountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DiscountService {

    private final DiscountRepository repo;

    // ✅ CREATE
    @Transactional
    public Map<String, Object> create(DiscountDto.Create req) {
        if (repo.existsByCode(req.getCode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Discount code already exists");
        }

        Discount d = new Discount();
        d.setCode(req.getCode());
        d.setType(req.getType());
        d.setValue(req.getValue());
        d.setDesc(req.getDesc());
        d.setStartDate(req.getStartDate());
        d.setEndDate(req.getEndDate());
        d.setMinValue(req.getMinValue());
        d.setActive(true);

        Discount saved = repo.save(d);

        return Map.of(
                "status", "OK",
                "message", "Discount created successfully",
                "data", toView(saved)
        );
    }

    // ✅ CHECK
    @Transactional(readOnly = true)
    public Map<String, Object> check(String code) {
        Discount d = repo.findByCode(code)
                .filter(Discount::getActive)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Discount code is invalid or expired")
                );

        LocalDate now = LocalDate.now();
        if (now.isBefore(d.getStartDate()) || now.isAfter(d.getEndDate())) {
            return Map.of(
                    "status", "ERR",
                    "message", "Discount code is no longer valid"
            );
        }

        return Map.of(
                "status", "OK",
                "message", "Discount code is valid",
                "discount", toView(d)
        );
    }

    // ✅ GET ALL
    @Transactional(readOnly = true)
    public Map<String, Object> getAll() {
        List<DiscountDto.View> list = repo.findAll()
                .stream().map(this::toView).toList();

        return Map.of(
                "status", "OK",
                "message", "Fetched all discounts successfully",
                "data", list
        );
    }

    // ✅ UPDATE
    @Transactional
    public Map<String, Object> update(Long id, DiscountDto.Update req) {
        Discount d = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Discount not found"));

        if (req.getCode() != null && !req.getCode().equals(d.getCode())) {
            if (repo.existsByCode(req.getCode()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Discount code already exists");
            d.setCode(req.getCode());
        }

        if (req.getType() != null) d.setType(req.getType());
        if (req.getValue() != null) d.setValue(req.getValue());
        if (req.getDesc() != null) d.setDesc(req.getDesc());
        if (req.getStartDate() != null) d.setStartDate(req.getStartDate());
        if (req.getEndDate() != null) d.setEndDate(req.getEndDate());
        if (req.getActive() != null) d.setActive(req.getActive());
        if (req.getMinValue() != null) d.setMinValue(req.getMinValue());

        Discount updated = repo.save(d);

        return Map.of(
                "status", "OK",
                "message", "Discount updated successfully",
                "data", toView(updated)
        );
    }

    // ✅ DELETE
    @Transactional
    public Map<String, Object> delete(Long id) {
        Discount d = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Discount not found")
                );
        repo.delete(d);

        return Map.of(
                "status", "OK",
                "message", "Discount deleted successfully",
                "data", toView(d)
        );
    }

    // Helper
    private DiscountDto.View toView(Discount d) {
        DiscountDto.View v = new DiscountDto.View();
        v.setId(d.getId());
        v.setCode(d.getCode());
        v.setType(d.getType());
        v.setValue(d.getValue());
        v.setDesc(d.getDesc());
        v.setStartDate(d.getStartDate());
        v.setEndDate(d.getEndDate());
        v.setActive(d.getActive());
        v.setMinValue(d.getMinValue());
        v.setCreatedAt(d.getCreatedAt());
        return v;
    }
}
