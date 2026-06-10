package com.blogapi.service;

import com.blogapi.dto.BlogDto;
import com.blogapi.entity.Comment;
import com.blogapi.entity.Post;
import com.blogapi.entity.User;
import com.blogapi.repository.CommentRepository;
import com.blogapi.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Transactional
    public BlogDto.CommentResponse addComment(Long postId, BlogDto.CommentRequest request) {
        User author = getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .author(author)
                .post(post)
                .build();

        return toResponse(commentRepository.save(comment));
    }

    public Page<BlogDto.CommentResponse> getComments(Long postId, Pageable pageable) {
        return commentRepository.findByPostId(postId, pageable).map(this::toResponse);
    }

    @Transactional
    public BlogDto.CommentResponse updateComment(Long commentId, BlogDto.CommentRequest request) {
        User user = getCurrentUser();
        Comment comment = commentRepository.findByIdAndAuthorId(commentId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Comment not found or not authorized"));
        comment.setContent(request.getContent());
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long commentId) {
        User user = getCurrentUser();
        Comment comment = commentRepository.findByIdAndAuthorId(commentId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Comment not found or not authorized"));
        commentRepository.delete(comment);
    }

    private BlogDto.CommentResponse toResponse(Comment c) {
        BlogDto.CommentResponse r = new BlogDto.CommentResponse();
        r.setId(c.getId());
        r.setContent(c.getContent());
        r.setAuthorUsername(c.getAuthor().getUsername());
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());
        return r;
    }
}
