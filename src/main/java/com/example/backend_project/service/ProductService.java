// src/main/java/com/example/backend_project/service/ProductService.java
package com.example.backend_project.service;

import com.example.backend_project.dto.response.ProductDto;
import com.example.backend_project.entity.Product;
import com.example.backend_project.mapper.ProductMapper;
import com.example.backend_project.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repo;
    private final ProductMapper mapper;

    @Transactional
    public ProductDto.View create(ProductDto.Create req) {

        if (req.getCountInStock() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "countInStock is required");
        }
        if (req.getPrice() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "price is required");
        }
        if (req.getRating() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "rating is required");
        }

        // --------- NEW: log để xem giá trị mất ở bước nào
        System.out.println("REQ.countInStock = " + req.getCountInStock());

        Product p = mapper.toEntity(req);

        System.out.println("ENTITY.countInStock = " + p.getCountInStock());
        // -----------------------------------------------

        return mapper.toView(repo.save(p));
    }

    public ProductDto.View getById(Long id) {
        return repo.findById(id)
                .map(mapper::toView)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @Transactional
    public ProductDto.View update(Long id, ProductDto.Update req) {
        Product p = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (req.getName() != null) p.setName(req.getName());
        if (req.getImage() != null) p.setImage(req.getImage());
        if (req.getHoverImage() != null) p.setHoverImage(req.getHoverImage());
        if (req.getImages() != null) p.setImages(req.getImages());
        if (req.getType() != null) p.setType(req.getType());
        if (req.getManufacturer() != null) p.setManufacturer(req.getManufacturer());
        if (req.getColor() != null) p.setColor(req.getColor());
        if (req.getTag() != null) p.setTag(req.getTag());
        if (req.getPrice() != null) p.setPrice(req.getPrice());
        if (req.getCountInStock() != null) p.setCountInStock(req.getCountInStock());
        if (req.getRating() != null) p.setRating(req.getRating());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getDiscount() != null) p.setDiscount(req.getDiscount());
        if (req.getSelled() != null) p.setSelled(req.getSelled());

        return mapper.toView(repo.save(p));
    }


    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        repo.deleteById(id);
    }

    @Transactional
    public void deleteMany(List<Long> ids) {
        if (ids == null || ids.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ids must not be empty");
        repo.deleteAllById(ids);
    }

    // get-all + phân trang + sort + filter + search
    public Map<String, Object> getAll(Integer limit, Integer page,
                                      String sort, String filter, String search) {

        int size = (limit == null || limit <= 0) ? 20 : limit;
        int p = (page == null || page < 0) ? 0 : page;

        // sort: "price:1" hoặc "price:-1"
        Sort sortObj = Sort.unsorted();
        if (sort != null && sort.contains(":")) {
            String[] s = sort.split(":");
            sortObj = "1".equals(s[1]) ? Sort.by(s[0]).ascending() : Sort.by(s[0]).descending();
        }

        Pageable pageable = PageRequest.of(p, size, sortObj);

        // filter: chấp nhận JSON đơn giản: ["field","value"]
        String field = null, value = null;
        if (filter != null && filter.startsWith("[") && filter.endsWith("]")) {
            String[] parts = filter.replace("[","").replace("]","").split(",",2);
            if (parts.length == 2) {
                field = parts[0].replace("\"","").trim();
                value = parts[1].replace("\"","").trim();
            }
        }

        Page<Product> pageData;
        if (search != null && !search.isBlank()) {
            pageData = repo.findByNameContainingIgnoreCase(search, pageable);
        } else if ("type".equalsIgnoreCase(field) && value != null) {
            pageData = repo.findByTypeIgnoreCase(value, pageable);
        } else {
            pageData = repo.findAll(pageable);
        }

        return Map.of(
                "status", "OK",
                "data", pageData.map(mapper::toView).getContent(),
                "total", pageData.getTotalElements(),
                "pageCurrent", p + 1,
                "totalPage", pageData.getTotalPages()
        );
    }

    public List<String> getAllType() {

        return repo.findAll().stream()
                .map(Product::getType)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .toList();
    }
}
