package com.haohao.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * 静态资源映射，将本地上传的文件暴露为 /upload/**
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    /**
     * 本地上传目录，默认指向工程下 src/main/resources/upload
     * 可通过配置 upload.local-path 覆盖
     */
    @Value("${upload.local-path:#{systemProperties['user.dir'] + '/src/main/resources/upload/'}}")
    private String uploadLocalPath;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // classpath 静态资源
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("classpath:/upload/");

        // 文件系统目录，确保运行时新增文件可被访问
        String fileSystemLocation = Path.of(uploadLocalPath.trim()).toUri().toString();
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(fileSystemLocation);
    }
}

