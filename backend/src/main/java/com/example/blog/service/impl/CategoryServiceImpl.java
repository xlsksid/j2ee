package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.CategoryRequest;
import com.example.blog.entity.Category;
import com.example.blog.entity.Post;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.PostMapper;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final PostMapper postMapper;

    @Override
    public List<CategoryVO> listPublic() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort).orderByDesc(Category::getCreateTime))
                .stream().map(this::toCategoryVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<CategoryVO> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Category::getName, keyword).or().like(Category::getDescription, keyword);
        }
        wrapper.orderByAsc(Category::getSort).orderByDesc(Category::getCreateTime);
        var result = categoryMapper.selectPage(new Page<>(page, size), wrapper);
        List<CategoryVO> records = result.getRecords().stream().map(this::toCategoryVO).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void save(CategoryRequest request) {
        if (categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getName, request.getName())) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "分类名称已存在");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setSort(request.getSort());
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
    }

    @Override
    public void update(Long id, CategoryRequest request) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        if (categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getName, request.getName()).ne(Category::getId, id)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "分类名称已存在");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setSort(request.getSort());
        category.setId(id);
        categoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        if (postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getCategoryId, id)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "该分类下仍有文章，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public CategoryVO getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        return toCategoryVO(category);
    }

    private CategoryVO toCategoryVO(Category category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setDescription(category.getDescription());
        vo.setSort(category.getSort());
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateTime(category.getUpdateTime());
        vo.setPostCount(postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getCategoryId, category.getId()).eq(Post::getPublished, true)));
        return vo;
    }
}
