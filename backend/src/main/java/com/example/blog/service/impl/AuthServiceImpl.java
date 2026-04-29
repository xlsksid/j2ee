package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.blog.common.ErrorCode;
import com.example.blog.dto.AuthLoginRequest;
import com.example.blog.dto.AuthRegisterRequest;
import com.example.blog.entity.SysUser;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.SysUserMapper;
import com.example.blog.security.JwtUtil;
import com.example.blog.security.UserPrincipal;
import com.example.blog.service.AuthService;
import com.example.blog.vo.LoginResponseVO;
import com.example.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public void register(AuthRegisterRequest request) {
        if (sysUserMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, request.getUsername())) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "用户名已存在");
        }
        if (StringUtils.hasText(request.getEmail()) && sysUserMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getEmail, request.getEmail())) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "邮箱已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setAvatarUrl(null);
        user.setRole("USER");
        user.setStatus(true);
        sysUserMapper.insert(user);
    }

    @Override
    public LoginResponseVO login(AuthLoginRequest request) {
        SysUser user = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, request.getUsername()));
        if (user == null || !Boolean.TRUE.equals(user.getStatus())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }

        UserPrincipal principal = UserPrincipal.from(user);
        LoginResponseVO response = new LoginResponseVO();
        response.setToken(jwtUtil.generateToken(principal));
        response.setExpiresAt(System.currentTimeMillis() / 1000 + 86400L);
        response.setUser(toUserVO(user));
        return response;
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
