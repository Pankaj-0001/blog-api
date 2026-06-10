package com.blogapi.dto;

import com.blogapi.entity.PostStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class BlogDto {

    // ---- Auth ----

    @Data
    public static class RegisterRequest {
        @NotBlank private String username;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
        private String bio;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String username;
        private String email;
        private String role;
        public AuthResponse(String token, String username, String email, String role) {
            this.token = token; this.username = username;
            this.email = email; this.role = role;
        }
    }

    // ---- Post ----

    @Data
    public static class PostRequest {
        @NotBlank private String title;
        @NotBlank private String content;
        private String excerpt;
        private PostStatus status;
        private Long categoryId;
        private List<String> tags;
    }

    @Data
    public static class PostResponse {
        private Long id;
        private String title;
        private String slug;
        private String content;
        private String excerpt;
        private PostStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime publishedAt;
        private String authorUsername;
        private String categoryName;
        private List<String> tags;
        private int commentCount;
    }

    @Data
    public static class PostSummary {
        private Long id;
        private String title;
        private String slug;
        private String excerpt;
        private PostStatus status;
        private LocalDateTime publishedAt;
        private String authorUsername;
        private String categoryName;
        private List<String> tags;
    }

    // ---- Category ----

    @Data
    public static class CategoryRequest {
        @NotBlank private String name;
        private String description;
    }

    @Data
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private int postCount;
    }

    // ---- Comment ----

    @Data
    public static class CommentRequest {
        @NotBlank private String content;
    }

    @Data
    public static class CommentResponse {
        private Long id;
        private String content;
        private String authorUsername;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // ---- Tag ----

    @Data
    public static class TagResponse {
        private Long id;
        private String name;
        private String slug;
        private int postCount;
    }
}
