package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.CategoryRequest;
import com.example.blog.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    List<CategoryVO> listPublic();

    PageResult<CategoryVO> adminPage(long page, long size, String keyword);

    void save(CategoryRequest request);

    void update(Long id, CategoryRequest request);

    void delete(Long id);

    CategoryVO getById(Long id);
}
