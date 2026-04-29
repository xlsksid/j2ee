package com.example.blog.security;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.blog.entity.SysUser;
import com.example.blog.exception.ApiException;
import com.example.blog.common.ErrorCode;
import com.example.blog.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        return UserPrincipal.from(user);
    }
}
