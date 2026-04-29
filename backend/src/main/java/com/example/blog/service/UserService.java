package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.AdminUserUpdateRequest;
import com.example.blog.dto.UserUpdatePasswordRequest;
import com.example.blog.dto.UserUpdateProfileRequest;
import com.example.blog.vo.UserVO;

public interface UserService {

    UserVO currentUser();

    void updateCurrentProfile(UserUpdateProfileRequest request);

    void updateCurrentPassword(UserUpdatePasswordRequest request);

    void updateCurrentAvatar(String avatarUrl);

    PageResult<UserVO> adminPage(long page, long size, String keyword, String role);

    void adminUpdateUser(Long id, AdminUserUpdateRequest request);

    void adminDeleteUser(Long id);

    UserVO getUserVO(Long id);
}
