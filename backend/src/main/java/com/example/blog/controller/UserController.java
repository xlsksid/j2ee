package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.R;
import com.example.blog.dto.AdminUserUpdateRequest;
import com.example.blog.dto.UserUpdatePasswordRequest;
import com.example.blog.dto.UserUpdateProfileRequest;
import com.example.blog.service.UserService;
import com.example.blog.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users/me")
    @PreAuthorize("isAuthenticated()")
    public R<UserVO> currentUser() {
        return R.ok(userService.currentUser());
    }

    @PutMapping("/users/me")
    @PreAuthorize("isAuthenticated()")
    public R<Void> updateProfile(@Valid @RequestBody UserUpdateProfileRequest request) {
        userService.updateCurrentProfile(request);
        return R.ok();
    }

    @PutMapping("/users/me/password")
    @PreAuthorize("isAuthenticated()")
    public R<Void> updatePassword(@Valid @RequestBody UserUpdatePasswordRequest request) {
        userService.updateCurrentPassword(request);
        return R.ok();
    }

    @PutMapping("/users/me/avatar")
    @PreAuthorize("isAuthenticated()")
    public R<Void> updateAvatar(@RequestParam String avatarUrl) {
        userService.updateCurrentAvatar(avatarUrl);
        return R.ok();
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<UserVO>> adminUsers(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String role) {
        return R.ok(userService.adminPage(page, size, keyword, role));
    }

    @GetMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<UserVO> adminUserDetail(@PathVariable Long id) {
        return R.ok(userService.getUserVO(id));
    }

    @PutMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> adminUpdateUser(@PathVariable Long id, @Valid @RequestBody AdminUserUpdateRequest request) {
        userService.adminUpdateUser(id, request);
        return R.ok();
    }

    @DeleteMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> adminDeleteUser(@PathVariable Long id) {
        userService.adminDeleteUser(id);
        return R.ok();
    }
}
