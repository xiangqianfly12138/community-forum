package com.haohao.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.haohao.config.OssConfig;
import com.haohao.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 阿里云OSS服务
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final OSS ossClient;
    private final OssConfig ossConfig;

    /**
     * 允许的图片类型
     */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    /**
     * 最大文件大小（5MB）
     */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /**
     * 上传头像
     *
     * @param file 文件
     * @return 文件访问URL
     */
    public String uploadAvatar(MultipartFile file) {
        return uploadImage(file, "avatar");
    }

    /**
     * 上传帖子图片
     */
    public String uploadPostImage(MultipartFile file) {
        return uploadImage(file, "post");
    }

    /**
     * 通用图片上传
     */
    public String uploadImage(MultipartFile file, String folder) {
        validateFile(file);
        String objectName = generateObjectName(file, folder == null || folder.isBlank() ? "upload" : folder);
        return uploadFile(file, objectName);
    }

    /**
     * 上传文件
     *
     * @param file 文件
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    private String uploadFile(MultipartFile file, String objectName) {
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            log.error("读取文件失败", e);
            throw new BusinessException("文件上传失败");
        }

        // 先尝试上传到 OSS，失败则回退到本地
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(bytes.length);

            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(), objectName, inputStream, metadata);

            ossClient.putObject(putObjectRequest);

            String fileUrl = ossConfig.getUrlPrefix() + "/" + objectName;
            log.info("文件上传成功 (OSS): {}", fileUrl);
            return fileUrl;
        } catch (Exception ex) {
            log.warn("上传 OSS 失败，转存本地: {}", ex.getMessage());
            return saveToLocal(bytes, objectName);
        }
    }

    /**
     * OSS 失败时，保存到本地 resources/upload 目录
     */
    private String saveToLocal(byte[] bytes, String objectName) {
        try {
            Path target = Paths.get(System.getProperty("user.dir"),
                    "src", "main", "resources", "upload", objectName);
            Files.createDirectories(target.getParent());
            Files.write(target, bytes);
            // 注意服务有 context-path=/api，返回绝对路径带上 /api 以便前端直接可用
            String localUrl = "/api/upload/" + objectName;
            log.info("文件已保存到本地: {}", localUrl);
            return localUrl;
        } catch (IOException ioe) {
            log.error("本地保存失败", ioe);
            throw new BusinessException("文件上传失败");
        }
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith(ossConfig.getUrlPrefix())) {
            return;
        }
        
        String objectName = fileUrl.replace(ossConfig.getUrlPrefix() + "/", "");
        try {
            ossClient.deleteObject(ossConfig.getBucketName(), objectName);
            log.info("文件删除成功: {}", objectName);
        } catch (Exception e) {
            log.error("文件删除失败: {}", objectName, e);
        }
    }

    /**
     * 校验文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        
        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过5MB");
        }
        
        // 校验文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException("只支持 JPG、PNG、GIF、WebP 格式的图片");
        }
    }

    /**
     * 生成对象名称
     */
    private String generateObjectName(MultipartFile file, String folder) {
        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 统一放置到指定目录下
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        return folder + "/" + fileName;
    }
}
