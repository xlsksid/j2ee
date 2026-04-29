package com.example.blog.vo;

import lombok.Data;

@Data
public class LoginResponseVO {
    private String token;
    private Long expiresAt;
    private UserVO user;
}
