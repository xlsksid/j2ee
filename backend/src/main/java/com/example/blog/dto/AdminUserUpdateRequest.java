package com.example.blog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserUpdateRequest {

    @Size(max = 32, message = "昵称长度不能超过32")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String avatarUrl;

    @Pattern(regexp = "ADMIN|USER", message = "角色只能是ADMIN或USER")
    private String role;

    private Boolean status;

    @Size(min = 6, max = 64, message = "密码长度必须在6到64之间")
    private String password;
}
