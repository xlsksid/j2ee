package com.example.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private Long parentId;
    private Long replyUserId;
    private String content;
    private UserVO user;
    private UserVO replyUser;
    private LocalDateTime createTime;
    private List<CommentVO> children = new ArrayList<>();
}
