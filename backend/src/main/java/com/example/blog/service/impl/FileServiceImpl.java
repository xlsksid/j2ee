package com.example.blog.service.impl;

import com.example.blog.common.ErrorCode;
import com.example.blog.exception.ApiException;
import com.example.blog.service.FileService;
import com.example.blog.vo.UploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    @Value("${blog.upload-dir}")
    private String uploadDir;

    @Override
    public UploadVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "文件不能为空");
        }
        String sourceName = file.getOriginalFilename();
        if (!StringUtils.hasText(sourceName)) {
            sourceName = "file";
        }
        String originalName = StringUtils.cleanPath(Objects.requireNonNull(sourceName));
        String fileName = UUID.randomUUID().toString().replace("-", "") + "_" + originalName;
        LocalDate today = LocalDate.now();
        String relativeDir = today.getYear() + "/" + String.format("%02d", today.getMonthValue());
        Path dirPath = Paths.get(uploadDir, String.valueOf(today.getYear()), String.format("%02d", today.getMonthValue()));
        try {
            Files.createDirectories(dirPath);
            Path target = dirPath.resolve(fileName);
            Files.copy(file.getInputStream(), Objects.requireNonNull(target), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ApiException(ErrorCode.FAIL, "文件上传失败");
        }

        UploadVO vo = new UploadVO();
        vo.setFileName(fileName);
        vo.setOriginalName(originalName);
        vo.setUrl("/uploads/" + relativeDir + "/" + fileName);
        return vo;
    }
}
