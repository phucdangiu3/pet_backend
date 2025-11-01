// src/main/java/com/example/backend_project/mapper/ProductMapper.java
package com.example.backend_project.mapper;

import com.example.backend_project.dto.response.ProductDto;
import com.example.backend_project.entity.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {


    default Product toEntity(ProductDto.Create dto) {
        if (dto == null) return null;
        Product p = new Product();
        p.setName(dto.getName());
        p.setImage(dto.getImage());
        p.setHoverImage(dto.getHoverImage());
        p.setImages(dto.getImages());
        p.setType(dto.getType());
        p.setManufacturer(dto.getManufacturer());
        p.setColor(dto.getColor());
        p.setTag(dto.getTag());
        p.setPrice(dto.getPrice());
        p.setCountInStock(dto.getCountInStock()); // 👈 QUAN TRỌNG
        p.setRating(dto.getRating());
        p.setDescription(dto.getDescription());
        p.setDiscount(dto.getDiscount());
        p.setSelled(dto.getSelled());
        return p;
    }

    // Entity -> View
    default ProductDto.View toView(Product p) {
        if (p == null) return null;
        ProductDto.View v = new ProductDto.View();
        v.setId(p.getId());
        v.setName(p.getName());
        v.setImage(p.getImage());
        v.setHoverImage(p.getHoverImage());
        v.setImages(p.getImages());
        v.setType(p.getType());
        v.setManufacturer(p.getManufacturer());
        v.setColor(p.getColor());
        v.setTag(p.getTag());
        v.setPrice(p.getPrice());
        v.setCountInStock(p.getCountInStock());
        v.setRating(p.getRating());
        v.setDescription(p.getDescription());
        v.setDiscount(p.getDiscount());
        v.setSelled(p.getSelled());
        return v;
    }


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(ProductDto.Update dto, @MappingTarget Product entity);
}
