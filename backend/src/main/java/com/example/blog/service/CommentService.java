package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.vo.CommentVO;

import java.util.List;

public interface CommentService {

    List<CommentVO> listByPostId(Long postId);

    void addComment(Long postId, CommentCreateRequest request);

    void deleteComment(Long commentId);

    PageResult<CommentVO> adminPage(long page, long size, String keyword);
}
