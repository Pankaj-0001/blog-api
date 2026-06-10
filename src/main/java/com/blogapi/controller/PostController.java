package com.blogapi.controller;

import com.blogapi.dto.BlogDto;
import com.blogapi.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<BlogDto.PostResponse> createPost(@Valid @RequestBody BlogDto.PostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request));
    }

    @GetMapping
    public ResponseEntity<Page<BlogDto.PostSummary>> getPublishedPosts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(postService.searchPosts(search, pageable));
        }
        return ResponseEntity.ok(postService.getPublishedPosts(categoryId, pageable));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<BlogDto.PostResponse> getPost(@PathVariable String slug) {
        return ResponseEntity.ok(postService.getPostBySlug(slug));
    }

    @GetMapping("/me")
    public ResponseEntity<Page<BlogDto.PostSummary>> getMyPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(postService.getMyPosts(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogDto.PostResponse> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody BlogDto.PostRequest request
    ) {
        return ResponseEntity.ok(postService.updatePost(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }
}
