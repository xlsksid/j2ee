package com.example.blog.controller;

import com.example.blog.common.R;
import com.example.blog.service.FileService;
import com.example.blog.vo.UploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public R<UploadVO> upload(@RequestParam("file") MultipartFile file) {
        UploadVO vo = fileService.upload(file);
        String relativeUrl = java.util.Objects.requireNonNull(vo.getUrl());
        vo.setUrl(ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString());
        return R.ok(vo);
    }
}
