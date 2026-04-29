package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.R;
import com.example.blog.dto.TagRequest;
import com.example.blog.service.PostService;
import com.example.blog.service.TagService;
import com.example.blog.vo.PostVO;
import com.example.blog.vo.TagVO;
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
public class TagController {

    private final TagService tagService;
    private final PostService postService;

    @GetMapping("/tags")
    public R<List<TagVO>> list() {
        return R.ok(tagService.listPublic());
    }

    @GetMapping("/tags/{id}")
    public R<TagVO> detail(@PathVariable Long id) {
        return R.ok(tagService.getById(id));
    }

    @GetMapping("/tags/{id}/posts")
    public R<PageResult<PostVO>> posts(@PathVariable Long id,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(postService.pageByTag(id, page, size));
    }

    @GetMapping("/admin/tags")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<TagVO>> adminPage(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String keyword) {
        return R.ok(tagService.adminPage(page, size, keyword));
    }

    @PostMapping("/admin/tags")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> save(@Valid @RequestBody TagRequest request) {
        tagService.save(request);
        return R.ok();
    }

    @PutMapping("/admin/tags/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        tagService.update(id, request);
        return R.ok();
    }

    @DeleteMapping("/admin/tags/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return R.ok();
    }
}
