// src/main/java/com/example/backend_project/dto/response/PostDto.java
package com.example.backend_project.dto.response;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.List;

public final class PostDto {

    @Data
    public static class Create {
        @NotBlank
        private String title;
        private String description;
        @NotBlank
        private String image;
        @NotBlank
        private String content;
        private List<String> tags;
    }

    @Data
    public static class Update {
        private String title;
        private String description;
        private String image;
        private String content;
        private List<String> tags;
    }

    @Data
    public static class View {
        private Long id;
        private String slug;
        private String title;
        private String description;
        private String image;
        private String content;
        private List<String> tags;
        private Instant publishedAt;
    }
}
