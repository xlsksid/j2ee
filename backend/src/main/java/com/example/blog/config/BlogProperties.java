package com.example.blog.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "blog")
public class BlogProperties {

    private String jwtSecret;
    private long jwtExpireSeconds;
    private String uploadDir;
    private String bootstrapAdminUsername;
    private String bootstrapAdminPassword;
    private String bootstrapAdminEmail;
    private String bootstrapAdminNickname;
}
