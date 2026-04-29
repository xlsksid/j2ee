package com.example.blog.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.blog.entity.SysUser;
import com.example.blog.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final BlogProperties blogProperties;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        SysUser existing = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, blogProperties.getBootstrapAdminUsername()));
        if (existing == null) {
            SysUser admin = new SysUser();
            admin.setUsername(blogProperties.getBootstrapAdminUsername());
            admin.setPassword(passwordEncoder.encode(blogProperties.getBootstrapAdminPassword()));
            admin.setEmail(blogProperties.getBootstrapAdminEmail());
            admin.setNickname(blogProperties.getBootstrapAdminNickname());
            admin.setRole("ADMIN");
            admin.setStatus(true);
            sysUserMapper.insert(admin);
            log.info("Bootstrap admin created: {}", admin.getUsername());
        }
    }
}
