package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.PostQueryRequest;
import com.example.blog.dto.PostSaveRequest;
import com.example.blog.vo.PostDetailVO;
import com.example.blog.vo.PostVO;

public interface PostService {

    PageResult<PostVO> pagePublic(PostQueryRequest request);

    PageResult<PostVO> pageAdmin(PostQueryRequest request);

    PostDetailVO getAdminDetail(Long id);

    PostDetailVO getDetail(Long id);

    Long save(PostSaveRequest request);

    void update(Long id, PostSaveRequest request);

    void delete(Long id);

    void like(Long id);

    void unlike(Long id);

    PageResult<PostVO> pageByCategory(Long categoryId, long page, long size);

    PageResult<PostVO> pageByTag(Long tagId, long page, long size);
}
