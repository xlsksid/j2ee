package com.example.blog.vo;

import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {
    private Long userCount;
    private Long postCount;
    private Long commentCount;
    private Long categoryCount;
    private Long tagCount;
    private List<PostVO> latestPosts;
    private List<PostVO> hotPosts;
}
