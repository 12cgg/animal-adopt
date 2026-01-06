package org.example.animaladopt.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在
        try {
            Path uploadDir = Paths.get("uploads").toAbsolutePath();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            // 确保子目录存在
            Path imagesDir = uploadDir.resolve("images");
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
            }
            
            // Serve files under project-root/uploads/ at /uploads/**
            String uploadPath = uploadDir.toUri().toString();
            registry.addResourceHandler("/uploads/**").addResourceLocations(uploadPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}