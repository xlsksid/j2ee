package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.R;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.service.CommentService;
import com.example.blog.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/posts/{postId}/comments")
    public R<List<CommentVO>> listByPostId(@PathVariable Long postId) {
        return R.ok(commentService.listByPostId(postId));
    }

    @PostMapping("/posts/{postId}/comments")
    @PreAuthorize("isAuthenticated()")
    public R<Void> addComment(@PathVariable Long postId, @Valid @RequestBody CommentCreateRequest request) {
        commentService.addComment(postId, request);
        return R.ok();
    }

    @DeleteMapping("/comments/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public R<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return R.ok();
    }

    @GetMapping("/admin/comments")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<CommentVO>> adminPage(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String keyword) {
        return R.ok(commentService.adminPage(page, size, keyword));
    }

    @DeleteMapping("/admin/comments/{commentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> adminDelete(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return R.ok();
    }
}
