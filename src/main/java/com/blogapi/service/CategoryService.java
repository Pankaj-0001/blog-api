package com.blogapi.service;

import com.blogapi.dto.BlogDto;
import com.blogapi.entity.Category;
import com.blogapi.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public BlogDto.CategoryResponse createCategory(BlogDto.CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName()))
            throw new IllegalArgumentException("Category already exists: " + request.getName());

        Category category = Category.builder()
                .name(request.getName())
                .slug(PostService.toSlug(request.getName()))
                .description(request.getDescription())
                .build();

        return toResponse(categoryRepository.save(category));
    }

    public List<BlogDto.CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    public BlogDto.CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + slug));
        return toResponse(category);
    }

    @Transactional
    public BlogDto.CategoryResponse updateCategory(Long id, BlogDto.CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        category.setName(request.getName());
        category.setSlug(PostService.toSlug(request.getName()));
        category.setDescription(request.getDescription());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        categoryRepository.delete(category);
    }

    private BlogDto.CategoryResponse toResponse(Category c) {
        BlogDto.CategoryResponse r = new BlogDto.CategoryResponse();
        r.setId(c.getId());
        r.setName(c.getName());
        r.setSlug(c.getSlug());
        r.setDescription(c.getDescription());
        r.setPostCount(c.getPosts() != null ? c.getPosts().size() : 0);
        return r;
    }
}
