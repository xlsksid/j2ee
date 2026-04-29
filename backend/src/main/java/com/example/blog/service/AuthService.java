package com.example.blog.service;

import com.example.blog.dto.AuthLoginRequest;
import com.example.blog.dto.AuthRegisterRequest;
import com.example.blog.vo.LoginResponseVO;

public interface AuthService {

    void register(AuthRegisterRequest request);

    LoginResponseVO login(AuthLoginRequest request);
}
