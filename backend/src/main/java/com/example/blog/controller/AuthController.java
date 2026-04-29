package com.example.blog.controller;

import com.example.blog.common.R;
import com.example.blog.dto.AuthLoginRequest;
import com.example.blog.dto.AuthRegisterRequest;
import com.example.blog.service.AuthService;
import com.example.blog.service.UserService;
import com.example.blog.vo.LoginResponseVO;
import com.example.blog.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody AuthRegisterRequest request) {
        authService.register(request);
        return R.ok();
    }

    @PostMapping("/login")
    public R<LoginResponseVO> login(@Valid @RequestBody AuthLoginRequest request) {
        return R.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public R<UserVO> me() {
        return R.ok(userService.currentUser());
    }
}
