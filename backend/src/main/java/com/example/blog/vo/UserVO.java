package com.example.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatarUrl;
    private String role;
    private Boolean status;
    private LocalDateTime createTime;
}
