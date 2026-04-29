package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.AdminUserUpdateRequest;
import com.example.blog.dto.UserUpdatePasswordRequest;
import com.example.blog.dto.UserUpdateProfileRequest;
import com.example.blog.entity.SysUser;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.SysUserMapper;
import com.example.blog.security.UserContext;
import com.example.blog.service.UserService;
import com.example.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserVO currentUser() {
        return getUserVO(UserContext.currentUserId());
    }

    @Override
    public void updateCurrentProfile(UserUpdateProfileRequest request) {
        Long userId = UserContext.currentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (StringUtils.hasText(request.getEmail()) && !Objects.equals(request.getEmail(), user.getEmail())
                && sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, request.getEmail())) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "邮箱已存在");
        }

        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getId, userId);
        if (request.getNickname() != null) {
            updateWrapper.set(SysUser::getNickname, request.getNickname());
        }
        if (request.getEmail() != null) {
            updateWrapper.set(SysUser::getEmail, request.getEmail());
        }
        if (request.getAvatarUrl() != null) {
            updateWrapper.set(SysUser::getAvatarUrl, request.getAvatarUrl());
        }
        sysUserMapper.update(null, updateWrapper);
    }

    @Override
    public void updateCurrentPassword(UserUpdatePasswordRequest request) {
        Long userId = UserContext.currentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "原密码不正确");
        }
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, passwordEncoder.encode(request.getNewPassword())));
    }

    @Override
    public void updateCurrentAvatar(String avatarUrl) {
        Long userId = UserContext.currentUserId();
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getAvatarUrl, avatarUrl));
    }

    @Override
    public PageResult<UserVO> adminPage(long page, long size, String keyword, String role) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getNickname, keyword)
                    .or().like(SysUser::getEmail, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> result = sysUserMapper.selectPage(new Page<>(page, size), wrapper);
        List<UserVO> records = result.getRecords().stream().map(this::toUserVO).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void adminUpdateUser(Long id, AdminUserUpdateRequest request) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (StringUtils.hasText(request.getEmail()) && !Objects.equals(request.getEmail(), user.getEmail())
                && sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, request.getEmail()).ne(SysUser::getId, id)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "邮箱已存在");
        }

        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getId, id);
        if (request.getNickname() != null) {
            updateWrapper.set(SysUser::getNickname, request.getNickname());
        }
        if (request.getEmail() != null) {
            updateWrapper.set(SysUser::getEmail, request.getEmail());
        }
        if (request.getAvatarUrl() != null) {
            updateWrapper.set(SysUser::getAvatarUrl, request.getAvatarUrl());
        }
        if (request.getRole() != null) {
            updateWrapper.set(SysUser::getRole, request.getRole());
        }
        if (request.getStatus() != null) {
            updateWrapper.set(SysUser::getStatus, request.getStatus());
        }
        if (StringUtils.hasText(request.getPassword())) {
            updateWrapper.set(SysUser::getPassword, passwordEncoder.encode(request.getPassword()));
        }
        sysUserMapper.update(null, updateWrapper);
    }

    @Override
    public void adminDeleteUser(Long id) {
        if (Objects.equals(UserContext.currentUserId(), id)) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "不能删除当前登录用户");
        }
        sysUserMapper.deleteById(id);
    }

    @Override
    public UserVO getUserVO(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return toUserVO(user);
    }

    private UserVO toUserVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
