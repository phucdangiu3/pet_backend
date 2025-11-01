// src/main/java/com/example/backend_project/dto/product/ProductDto.java
package com.example.backend_project.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

public final class ProductDto {

    @Data
    public static class Create {
        @NotBlank private String name;
        @NotBlank private String image;
        private String hoverImage;
        private List<@NotBlank String> images;

        @NotBlank private String type;
        private String manufacturer;
        private String color;
        private String tag;

        @NotNull private Double price;
        @com.fasterxml.jackson.annotation.JsonAlias({"count_in_stock","countInStock"})
        @NotNull private Integer countInStock;
        @NotNull private Double rating;

        private String description;
        private Double discount;
        private Integer selled;
    }

    @Data
    public static class Update {
        private String name;
        private String image;
        private String hoverImage;
        private List<String> images;
        private String type;
        private String manufacturer;
        private String color;
        private String tag;
        private Double price;
        private Integer countInStock;
        private Double rating;
        private String description;
        private Double discount;
        private Integer selled;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class View {
        private Long id;
        private String name;
        private String image;
        private String hoverImage;
        private List<String> images;
        private String type;
        private String manufacturer;
        private String color;
        private String tag;
        private Double price;
        private Integer countInStock;
        private Double rating;
        private String description;
        private Double discount;
        private Integer selled;
    }

    @Data
    public static class DeleteMany {
        @NotEmpty private List<Long> ids;
    }
}
