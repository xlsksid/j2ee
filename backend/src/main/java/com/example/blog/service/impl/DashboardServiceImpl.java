package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Post;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.mapper.PostMapper;
import com.example.blog.mapper.SysUserMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.DashboardService;
import com.example.blog.vo.DashboardVO;
import com.example.blog.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final SysUserMapper sysUserMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        vo.setUserCount(sysUserMapper.selectCount(null));
        vo.setPostCount(postMapper.selectCount(null));
        vo.setCommentCount(commentMapper.selectCount(null));
        vo.setCategoryCount(categoryMapper.selectCount(null));
        vo.setTagCount(tagMapper.selectCount(null));
        vo.setLatestPosts(loadPosts(new LambdaQueryWrapper<Post>().orderByDesc(Post::getCreateTime)));
        vo.setHotPosts(loadPosts(new LambdaQueryWrapper<Post>().orderByDesc(Post::getLikeCount).orderByDesc(Post::getViewCount)));
        return vo;
    }

    private List<PostVO> loadPosts(LambdaQueryWrapper<Post> wrapper) {
        List<Post> posts = postMapper.selectPage(new Page<>(1, 5), wrapper).getRecords();
        return posts.stream().map(post -> {
            PostVO postVO = new PostVO();
            postVO.setId(post.getId());
            postVO.setTitle(post.getTitle());
            postVO.setSummary(post.getSummary());
            postVO.setCoverUrl(post.getCoverUrl());
            postVO.setCategoryId(post.getCategoryId());
            postVO.setAuthorId(post.getAuthorId());
            postVO.setViewCount(post.getViewCount());
            postVO.setLikeCount(post.getLikeCount());
            postVO.setCommentCount(post.getCommentCount());
            postVO.setCreateTime(post.getCreateTime());
            postVO.setUpdateTime(post.getUpdateTime());
            return postVO;
        }).collect(Collectors.toList());
    }
}
