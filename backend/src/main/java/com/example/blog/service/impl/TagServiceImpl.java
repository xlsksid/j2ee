package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.TagRequest;
import com.example.blog.entity.PostTag;
import com.example.blog.entity.Tag;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.PostTagMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;
    private final PostTagMapper postTagMapper;

    @Override
    public List<TagVO> listPublic() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>().orderByDesc(Tag::getCreateTime))
                .stream().map(this::toTagVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<TagVO> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Tag::getName, keyword);
        }
        wrapper.orderByDesc(Tag::getCreateTime);
        var result = tagMapper.selectPage(new Page<>(page, size), wrapper);
        List<TagVO> records = result.getRecords().stream().map(this::toTagVO).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void save(TagRequest request) {
        if (tagMapper.selectCount(new LambdaQueryWrapper<Tag>().eq(Tag::getName, request.getName())) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setName(request.getName());
        tagMapper.insert(tag);
    }

    @Override
    public void update(Long id, TagRequest request) {
        Tag existing = tagMapper.selectById(id);
        if (existing == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "标签不存在");
        }
        if (tagMapper.selectCount(new LambdaQueryWrapper<Tag>().eq(Tag::getName, request.getName()).ne(Tag::getId, id)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setName(request.getName());
        tag.setId(id);
        tagMapper.updateById(tag);
    }

    @Override
    public void delete(Long id) {
        if (postTagMapper.selectCount(new LambdaQueryWrapper<PostTag>().eq(PostTag::getTagId, id)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "该标签仍被文章使用，不能删除");
        }
        tagMapper.deleteById(id);
    }

    @Override
    public TagVO getById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "标签不存在");
        }
        return toTagVO(tag);
    }

    private TagVO toTagVO(Tag tag) {
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setCreateTime(tag.getCreateTime());
        vo.setUpdateTime(tag.getUpdateTime());
        vo.setPostCount(postTagMapper.selectCount(new LambdaQueryWrapper<PostTag>().eq(PostTag::getTagId, tag.getId())));
        return vo;
    }
}
