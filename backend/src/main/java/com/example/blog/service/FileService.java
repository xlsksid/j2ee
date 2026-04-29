package com.example.blog.service;

import com.example.blog.vo.UploadVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    UploadVO upload(MultipartFile file);
}
