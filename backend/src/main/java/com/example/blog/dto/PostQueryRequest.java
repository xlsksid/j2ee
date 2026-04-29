package com.example.blog.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PostQueryRequest {

    @Min(value = 1, message = "page必须大于等于1")
    private long page = 1;

    @Min(value = 1, message = "size必须大于等于1")
    private long size = 10;

    private String keyword;
    private Long categoryId;
    private Long tagId;
    private Long authorId;
    private Boolean published;
}
