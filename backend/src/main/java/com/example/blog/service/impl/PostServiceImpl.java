package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.PostQueryRequest;
import com.example.blog.dto.PostSaveRequest;
import com.example.blog.entity.Category;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.entity.PostLike;
import com.example.blog.entity.PostTag;
import com.example.blog.entity.Tag;
import com.example.blog.entity.SysUser;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.mapper.PostLikeMapper;
import com.example.blog.mapper.PostMapper;
import com.example.blog.mapper.PostTagMapper;
import com.example.blog.mapper.SysUserMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.security.UserContext;
import com.example.blog.service.PostService;
import com.example.blog.vo.PostDetailVO;
import com.example.blog.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostTagMapper postTagMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;
    private final SysUserMapper sysUserMapper;
    private final PostLikeMapper postLikeMapper;
    private final CommentMapper commentMapper;

    @Override
    public PageResult<PostVO> pagePublic(PostQueryRequest request) {
        return doPage(request, true);
    }

    @Override
    public PageResult<PostVO> pageAdmin(PostQueryRequest request) {
        return doPage(request, false);
    }

    @Override
    public PostDetailVO getAdminDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        return buildDetailVO(post);
    }

    @Override
    public PostDetailVO getDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null || !Boolean.TRUE.equals(post.getPublished())) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
            .eq(Post::getId, id)
            .setSql("view_count = COALESCE(view_count, 0) + 1"));
        Post latest = postMapper.selectById(id);
        PostDetailVO vo = buildDetailVO(latest);
        Long currentUserId = tryCurrentUserId();
        if (currentUserId != null) {
            vo.setLiked(postLikeMapper.selectCount(new LambdaQueryWrapper<PostLike>()
                    .eq(PostLike::getPostId, id)
                    .eq(PostLike::getUserId, currentUserId)) > 0);
        } else {
            vo.setLiked(false);
        }
        return vo;
    }

    @Override
    public Long save(PostSaveRequest request) {
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setSummary(StringUtils.hasText(request.getSummary()) ? request.getSummary() : buildSummary(request.getContent()));
        post.setContent(request.getContent());
        post.setCoverUrl(request.getCoverUrl());
        post.setCategoryId(request.getCategoryId());
        post.setAuthorId(UserContext.currentUserId());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setPublished(true);
        postMapper.insert(post);
        saveTags(post.getId(), request.getTagIds());
        return post.getId();
    }

    @Override
    public void update(Long id, PostSaveRequest request) {
        Post existing = postMapper.selectById(id);
        if (existing == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        existing.setTitle(request.getTitle());
        existing.setSummary(StringUtils.hasText(request.getSummary()) ? request.getSummary() : buildSummary(request.getContent()));
        existing.setContent(request.getContent());
        existing.setCoverUrl(request.getCoverUrl());
        existing.setCategoryId(request.getCategoryId());
        existing.setPublished(true);
        postMapper.updateById(existing);
        saveTags(id, request.getTagIds());
    }

    @Override
    public void delete(Long id) {
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getPostId, id));
        postLikeMapper.delete(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, id));
        postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, id));
        postMapper.deleteById(id);
    }

    @Override
    public void like(Long id) {
        Long userId = UserContext.currentUserId();
        if (postLikeMapper.selectCount(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, id).eq(PostLike::getUserId, userId)) > 0) {
            return;
        }
        PostLike like = new PostLike();
        like.setPostId(id);
        like.setUserId(userId);
        postLikeMapper.insert(like);
        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
            .eq(Post::getId, id)
            .setSql("like_count = COALESCE(like_count, 0) + 1"));
    }

    @Override
    public void unlike(Long id) {
        Long userId = UserContext.currentUserId();
        int deleted = postLikeMapper.delete(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, id).eq(PostLike::getUserId, userId));
        if (deleted > 0) {
                postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, id)
                    .setSql("like_count = CASE WHEN COALESCE(like_count, 0) > 0 THEN like_count - 1 ELSE 0 END"));
        }
    }

    @Override
    public PageResult<PostVO> pageByCategory(Long categoryId, long page, long size) {
        PostQueryRequest request = new PostQueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setCategoryId(categoryId);
        return pagePublic(request);
    }

    @Override
    public PageResult<PostVO> pageByTag(Long tagId, long page, long size) {
        PostQueryRequest request = new PostQueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setTagId(tagId);
        return pagePublic(request);
    }

    private PageResult<PostVO> doPage(PostQueryRequest request, boolean publicOnly) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (publicOnly) {
            wrapper.eq(Post::getPublished, true);
        } else if (request.getPublished() != null) {
            wrapper.eq(Post::getPublished, request.getPublished());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(Post::getTitle, request.getKeyword())
                    .or().like(Post::getSummary, request.getKeyword())
                    .or().like(Post::getContent, request.getKeyword()));
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(Post::getCategoryId, request.getCategoryId());
        }
        if (request.getAuthorId() != null) {
            wrapper.eq(Post::getAuthorId, request.getAuthorId());
        }
        if (request.getTagId() != null) {
            List<Long> postIds = postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().eq(PostTag::getTagId, request.getTagId()))
                    .stream().map(PostTag::getPostId).distinct().toList();
            if (postIds.isEmpty()) {
                return new PageResult<>(0, request.getPage(), request.getSize(), List.of());
            }
            wrapper.in(Post::getId, postIds);
        }
        wrapper.orderByDesc(Post::getCreateTime);
        IPage<Post> result = postMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
        List<PostVO> records = toPostVOList(result.getRecords());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    private List<PostVO> toPostVOList(List<Post> posts) {
        if (CollectionUtils.isEmpty(posts)) {
            return List.of();
        }
        Set<Long> postIds = posts.stream().map(Post::getId).collect(Collectors.toSet());
        Set<Long> categoryIds = posts.stream().map(Post::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> authorIds = posts.stream().map(Post::getAuthorId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<PostTag> relations = postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().in(PostTag::getPostId, postIds));
        Set<Long> tagIds = relations.stream().map(PostTag::getTagId).collect(Collectors.toSet());

        Map<Long, Category> categoryMap = categoryIds.isEmpty() ? Map.of() : categoryMapper.selectBatchIds(categoryIds).stream().collect(Collectors.toMap(Category::getId, c -> c));
        Map<Long, SysUser> userMap = authorIds.isEmpty() ? Map.of() : sysUserMapper.selectBatchIds(authorIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, Tag> tagMap = tagIds.isEmpty() ? Map.of() : tagMapper.selectBatchIds(tagIds).stream().collect(Collectors.toMap(Tag::getId, t -> t));

        Map<Long, List<Long>> postTagIdsMap = new HashMap<>();
        Map<Long, List<String>> postTagNamesMap = new HashMap<>();
        for (PostTag relation : relations) {
            postTagIdsMap.computeIfAbsent(relation.getPostId(), key -> new ArrayList<>()).add(relation.getTagId());
            Tag tag = tagMap.get(relation.getTagId());
            if (tag != null) {
                postTagNamesMap.computeIfAbsent(relation.getPostId(), key -> new ArrayList<>()).add(tag.getName());
            }
        }

        return posts.stream().map(post -> {
            PostVO vo = new PostVO();
            vo.setId(post.getId());
            vo.setTitle(post.getTitle());
            vo.setSummary(post.getSummary());
            vo.setCoverUrl(post.getCoverUrl());
            vo.setCategoryId(post.getCategoryId());
            vo.setAuthorId(post.getAuthorId());
            vo.setViewCount(post.getViewCount());
            vo.setLikeCount(post.getLikeCount());
            vo.setCommentCount(post.getCommentCount());
            vo.setCreateTime(post.getCreateTime());
            vo.setUpdateTime(post.getUpdateTime());
            Category category = categoryMap.get(post.getCategoryId());
            SysUser author = userMap.get(post.getAuthorId());
            vo.setCategoryName(category == null ? null : category.getName());
            vo.setAuthorName(author == null ? null : author.getNickname());
            vo.setTagIds(postTagIdsMap.getOrDefault(post.getId(), List.of()));
            vo.setTagNames(postTagNamesMap.getOrDefault(post.getId(), List.of()));
            return vo;
        }).collect(Collectors.toList());
    }

    private PostDetailVO buildDetailVO(Post post) {
        PostDetailVO vo = new PostDetailVO();
        PostVO basic = toPostVOList(List.of(post)).get(0);
        vo.setId(basic.getId());
        vo.setTitle(basic.getTitle());
        vo.setSummary(basic.getSummary());
        vo.setCoverUrl(basic.getCoverUrl());
        vo.setCategoryId(basic.getCategoryId());
        vo.setCategoryName(basic.getCategoryName());
        vo.setAuthorId(basic.getAuthorId());
        vo.setAuthorName(basic.getAuthorName());
        vo.setViewCount(basic.getViewCount());
        vo.setLikeCount(basic.getLikeCount());
        vo.setCommentCount(basic.getCommentCount());
        vo.setTagIds(basic.getTagIds());
        vo.setTagNames(basic.getTagNames());
        vo.setCreateTime(basic.getCreateTime());
        vo.setUpdateTime(basic.getUpdateTime());
        vo.setContent(post.getContent());
        return vo;
    }

    private void saveTags(Long postId, List<Long> tagIds) {
        postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId));
        if (CollectionUtils.isEmpty(tagIds)) {
            return;
        }
        for (Long tagId : new HashSet<>(tagIds)) {
            PostTag relation = new PostTag();
            relation.setPostId(postId);
            relation.setTagId(tagId);
            postTagMapper.insert(relation);
        }
    }

    private Long tryCurrentUserId() {
        try {
            return UserContext.currentUserId();
        } catch (Exception ex) {
            return null;
        }
    }

    private String buildSummary(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        String text = content.replaceAll("(?s)```.*?```", " ")
                .replaceAll("(?s)\\[(.*?)\\]\\((.*?)\\)", "$1")
                .replaceAll("[#>*_`-]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return text.length() > 200 ? text.substring(0, 200) : text;
    }
}
