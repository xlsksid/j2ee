package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.R;
import com.example.blog.dto.PostQueryRequest;
import com.example.blog.dto.PostSaveRequest;
import com.example.blog.service.PostService;
import com.example.blog.vo.PostDetailVO;
import com.example.blog.vo.PostVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping("/posts")
    public R<PageResult<PostVO>> list(@RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) Long tagId,
                                      @RequestParam(required = false) Long authorId) {
        PostQueryRequest request = new PostQueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setKeyword(keyword);
        request.setCategoryId(categoryId);
        request.setTagId(tagId);
        request.setAuthorId(authorId);
        request.setPublished(true);
        return R.ok(postService.pagePublic(request));
    }

    @GetMapping("/posts/{id}")
    public R<PostDetailVO> detail(@PathVariable Long id) {
        return R.ok(postService.getDetail(id));
    }

    @GetMapping("/admin/posts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PostDetailVO> adminDetail(@PathVariable Long id) {
        return R.ok(postService.getAdminDetail(id));
    }

    @PostMapping("/posts/{id}/like")
    @PreAuthorize("isAuthenticated()")
    public R<Void> like(@PathVariable Long id) {
        postService.like(id);
        return R.ok();
    }

    @DeleteMapping("/posts/{id}/like")
    @PreAuthorize("isAuthenticated()")
    public R<Void> unlike(@PathVariable Long id) {
        postService.unlike(id);
        return R.ok();
    }

    @GetMapping("/admin/posts")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<PostVO>> adminList(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) Long tagId,
                                           @RequestParam(required = false) Long authorId,
                                           @RequestParam(required = false) Boolean published) {
        PostQueryRequest request = new PostQueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setKeyword(keyword);
        request.setCategoryId(categoryId);
        request.setTagId(tagId);
        request.setAuthorId(authorId);
        request.setPublished(published);
        return R.ok(postService.pageAdmin(request));
    }

    @PostMapping("/admin/posts")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Long> save(@Valid @RequestBody PostSaveRequest request) {
        return R.ok(postService.save(request));
    }

    @PutMapping("/admin/posts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PostSaveRequest request) {
        postService.update(id, request);
        return R.ok();
    }

    @DeleteMapping("/admin/posts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return R.ok();
    }

    // debug endpoint (no auth) to fetch admin detail during local testing
    @GetMapping("/debug/admin/posts/{id}")
    public R<PostDetailVO> debugAdminDetail(@PathVariable Long id) {
        return R.ok(postService.getAdminDetail(id));
    }
}
