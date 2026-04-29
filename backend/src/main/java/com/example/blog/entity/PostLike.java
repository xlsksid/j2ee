package com.example.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("post_like")
public class PostLike extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long userId;
}
