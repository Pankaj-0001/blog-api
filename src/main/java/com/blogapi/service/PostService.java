package com.blogapi.service;

import com.blogapi.dto.BlogDto;
import com.blogapi.entity.*;
import com.blogapi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Transactional
    public BlogDto.PostResponse createPost(BlogDto.PostRequest request) {
        User author = getCurrentUser();
        String slug = generateUniqueSlug(request.getTitle());

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        }

        List<Tag> tags = resolveTags(request.getTags());

        Post post = Post.builder()
                .title(request.getTitle())
                .slug(slug)
                .content(request.getContent())
                .excerpt(request.getExcerpt())
                .status(request.getStatus() != null ? request.getStatus() : PostStatus.DRAFT)
                .author(author)
                .category(category)
                .tags(tags)
                .build();

        return toResponse(postRepository.save(post));
    }

    public Page<BlogDto.PostSummary> getPublishedPosts(Long categoryId, Pageable pageable) {
        Page<Post> posts = (categoryId != null)
                ? postRepository.findByStatusAndCategoryId(PostStatus.PUBLISHED, categoryId, pageable)
                : postRepository.findByStatus(PostStatus.PUBLISHED, pageable);
        return posts.map(this::toSummary);
    }

    public Page<BlogDto.PostSummary> searchPosts(String query, Pageable pageable) {
        return postRepository.searchPublished(query, pageable).map(this::toSummary);
    }

    public BlogDto.PostResponse getPostBySlug(String slug) {
        Post post = postRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + slug));
        return toResponse(post);
    }

    public Page<BlogDto.PostSummary> getMyPosts(Pageable pageable) {
        Long authorId = getCurrentUser().getId();
        return postRepository.findByAuthorId(authorId, pageable).map(this::toSummary);
    }

    @Transactional
    public BlogDto.PostResponse updatePost(Long postId, BlogDto.PostRequest request) {
        User user = getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        if (!post.getAuthor().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Not authorized to edit this post");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setExcerpt(request.getExcerpt());
        if (request.getStatus() != null) post.setStatus(request.getStatus());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            post.setCategory(category);
        }

        if (request.getTags() != null) {
            post.setTags(resolveTags(request.getTags()));
        }

        return toResponse(postRepository.save(post));
    }

    @Transactional
    public void deletePost(Long postId) {
        User user = getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        if (!post.getAuthor().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Not authorized to delete this post");
        }

        postRepository.delete(post);
    }

    private List<Tag> resolveTags(List<String> tagNames) {
        if (tagNames == null) return new ArrayList<>();
        List<Tag> tags = new ArrayList<>();
        for (String name : tagNames) {
            String trimmed = name.trim();
            Tag tag = tagRepository.findByName(trimmed).orElseGet(() -> {
                Tag newTag = Tag.builder()
                        .name(trimmed)
                        .slug(toSlug(trimmed))
                        .build();
                return tagRepository.save(newTag);
            });
            tags.add(tag);
        }
        return tags;
    }

    private String generateUniqueSlug(String title) {
        String base = toSlug(title);
        String slug = base;
        int counter = 1;
        while (postRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }

    public static String toSlug(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(normalized).replaceAll("")
                .toLowerCase(Locale.ENGLISH)
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("[\\s-]+", "-");
    }

    private BlogDto.PostResponse toResponse(Post post) {
        BlogDto.PostResponse r = new BlogDto.PostResponse();
        r.setId(post.getId());
        r.setTitle(post.getTitle());
        r.setSlug(post.getSlug());
        r.setContent(post.getContent());
        r.setExcerpt(post.getExcerpt());
        r.setStatus(post.getStatus());
        r.setCreatedAt(post.getCreatedAt());
        r.setUpdatedAt(post.getUpdatedAt());
        r.setPublishedAt(post.getPublishedAt());
        r.setAuthorUsername(post.getAuthor().getUsername());
        r.setCategoryName(post.getCategory() != null ? post.getCategory().getName() : null);
        r.setTags(post.getTags() != null ? post.getTags().stream().map(Tag::getName).toList() : List.of());
        r.setCommentCount(post.getComments() != null ? post.getComments().size() : 0);
        return r;
    }

    private BlogDto.PostSummary toSummary(Post post) {
        BlogDto.PostSummary s = new BlogDto.PostSummary();
        s.setId(post.getId());
        s.setTitle(post.getTitle());
        s.setSlug(post.getSlug());
        s.setExcerpt(post.getExcerpt());
        s.setStatus(post.getStatus());
        s.setPublishedAt(post.getPublishedAt());
        s.setAuthorUsername(post.getAuthor().getUsername());
        s.setCategoryName(post.getCategory() != null ? post.getCategory().getName() : null);
        s.setTags(post.getTags() != null ? post.getTags().stream().map(Tag::getName).toList() : List.of());
        return s;
    }
}
