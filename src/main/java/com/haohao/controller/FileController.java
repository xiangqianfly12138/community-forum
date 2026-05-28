package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.service.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 *
 * @author haohao
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传相关接口")
public class FileController {

    private final OssService ossService;

    /**
     * 上传头像
     *
     * @param file 图片文件
     * @return 图片访问URL
     */
    @Operation(summary = "上传头像")
    @PostMapping("/upload/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String avatarUrl = ossService.uploadAvatar(file);
        return Result.success(avatarUrl);
    }

    /**
     * 上传帖子图片
     */
    @Operation(summary = "上传帖子图片")
    @PostMapping("/upload/post")
    public Result<String> uploadPostImage(@RequestParam("file") MultipartFile file) {
        String url = ossService.uploadPostImage(file);
        return Result.success(url);
    }
}
