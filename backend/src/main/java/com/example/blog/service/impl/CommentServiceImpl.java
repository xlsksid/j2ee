package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.entity.SysUser;
import com.example.blog.exception.ApiException;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.mapper.PostMapper;
import com.example.blog.mapper.SysUserMapper;
import com.example.blog.security.UserContext;
import com.example.blog.service.CommentService;
import com.example.blog.vo.CommentVO;
import com.example.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public List<CommentVO> listByPostId(Long postId) {
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getCreateTime));
        if (CollectionUtils.isEmpty(comments)) {
            return List.of();
        }
        Map<Long, SysUser> userMap = loadUsers(comments);
        Map<Long, CommentVO> voMap = new HashMap<>();
        List<CommentVO> roots = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO vo = toVo(comment, userMap);
            voMap.put(comment.getId(), vo);
            if (comment.getParentId() == null || comment.getParentId() == 0L) {
                roots.add(vo);
            }
        }
        for (Comment comment : comments) {
            if (comment.getParentId() != null && comment.getParentId() != 0L) {
                CommentVO parent = voMap.get(comment.getParentId());
                if (parent != null) {
                    parent.getChildren().add(voMap.get(comment.getId()));
                }
            }
        }
        roots.forEach(root -> root.getChildren().sort(Comparator.comparing(CommentVO::getCreateTime)));
        return roots;
    }

    @Override
    public void addComment(Long postId, CommentCreateRequest request) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        Long parentId = request.getParentId();
        Long replyUserId = null;
        if (parentId != null && parentId != 0L) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || !Objects.equals(parent.getPostId(), postId)) {
                throw new ApiException(ErrorCode.BAD_REQUEST, "父评论不存在");
            }
            if (parent.getParentId() != null && parent.getParentId() != 0L) {
                throw new ApiException(ErrorCode.BAD_REQUEST, "评论最多两层");
            }
            replyUserId = parent.getUserId();
        } else {
            parentId = null;
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(UserContext.currentUserId());
        comment.setParentId(parentId);
        comment.setReplyUserId(replyUserId);
        comment.setContent(request.getContent());
        commentMapper.insert(comment);

        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
            .eq(Post::getId, postId)
            .setSql("comment_count = COALESCE(comment_count, 0) + 1"));
    }

    @Override
    public void deleteComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        if (!UserContext.isAdmin() && !Objects.equals(comment.getUserId(), UserContext.currentUserId())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "只能删除自己的评论");
        }

        int deletedCount;
        if (comment.getParentId() == null || comment.getParentId() == 0L) {
            deletedCount = commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getId, commentId).or().eq(Comment::getParentId, commentId));
        } else {
            deletedCount = commentMapper.deleteById(commentId);
        }
        if (deletedCount > 0) {
                postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, comment.getPostId())
                    .setSql("comment_count = CASE WHEN COALESCE(comment_count, 0) >= " + deletedCount + " THEN comment_count - " + deletedCount + " ELSE 0 END"));
        }
    }

    @Override
    public PageResult<CommentVO> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Comment::getContent, keyword);
        }
        wrapper.orderByDesc(Comment::getCreateTime);
        var result = commentMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, SysUser> userMap = loadUsers(result.getRecords());
        List<CommentVO> records = result.getRecords().stream().map(comment -> toVo(comment, userMap)).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    private Map<Long, SysUser> loadUsers(List<Comment> comments) {
        if (CollectionUtils.isEmpty(comments)) {
            return Map.of();
        }
        List<Long> userIds = comments.stream()
                .flatMap(comment -> java.util.stream.Stream.of(comment.getUserId(), comment.getReplyUserId()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, user -> user));
    }

    private CommentVO toVo(Comment comment, Map<Long, SysUser> userMap) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setPostId(comment.getPostId());
        vo.setParentId(comment.getParentId());
        vo.setReplyUserId(comment.getReplyUserId());
        vo.setContent(comment.getContent());
        vo.setCreateTime(comment.getCreateTime());
        vo.setUser(toUserVO(userMap.get(comment.getUserId())));
        vo.setReplyUser(toUserVO(userMap.get(comment.getReplyUserId())));
        return vo;
    }

    private UserVO toUserVO(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
