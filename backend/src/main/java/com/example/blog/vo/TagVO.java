package com.example.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TagVO {
    private Long id;
    private String name;
    private Long postCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
