package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.TagRequest;
import com.example.blog.vo.TagVO;

import java.util.List;

public interface TagService {

    List<TagVO> listPublic();

    PageResult<TagVO> adminPage(long page, long size, String keyword);

    void save(TagRequest request);

    void update(Long id, TagRequest request);

    void delete(Long id);

    TagVO getById(Long id);
}
