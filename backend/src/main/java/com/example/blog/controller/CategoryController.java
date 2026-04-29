package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.R;
import com.example.blog.dto.CategoryRequest;
import com.example.blog.service.CategoryService;
import com.example.blog.service.PostService;
import com.example.blog.vo.CategoryVO;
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

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final PostService postService;

    @GetMapping("/categories")
    public R<List<CategoryVO>> list() {
        return R.ok(categoryService.listPublic());
    }

    @GetMapping("/categories/{id}")
    public R<CategoryVO> detail(@PathVariable Long id) {
        return R.ok(categoryService.getById(id));
    }

    @GetMapping("/categories/{id}/posts")
    public R<PageResult<PostVO>> posts(@PathVariable Long id,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(postService.pageByCategory(id, page, size));
    }

    @GetMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<CategoryVO>> adminPage(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String keyword) {
        return R.ok(categoryService.adminPage(page, size, keyword));
    }

    @PostMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> save(@Valid @RequestBody CategoryRequest request) {
        categoryService.save(request);
        return R.ok();
    }

    @PutMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        categoryService.update(id, request);
        return R.ok();
    }

    @DeleteMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return R.ok();
    }
}
