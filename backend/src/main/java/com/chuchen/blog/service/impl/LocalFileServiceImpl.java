package com.chuchen.blog.service.impl;

import com.chuchen.blog.config.FileUploadProperties;
import com.chuchen.blog.service.IFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "file.upload-type", havingValue = "local")
public class LocalFileServiceImpl implements IFileService {

    private final FileUploadProperties fileUploadProperties;

    // 允许的文件扩展名（小写）
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            // 图片
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg", ".ico",
            // 文档
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt",
            // 视频
            ".mp4", ".avi", ".mov", ".wmv", ".flv", ".mkv",
            // 音频
            ".mp3", ".wav", ".flac", ".aac", ".ogg",
            // 压缩包
            ".zip", ".rar", ".7z", ".tar", ".gz"
    );

    // 禁止的文件扩展名（可执行文件、脚本等）
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            ".exe", ".bat", ".cmd", ".sh", ".bash", ".ps1",
            ".jsp", ".jspx", ".php", ".asp", ".aspx", ".cgi", ".pl",
            ".js", ".html", ".htm", ".css", ".xml", ".json",
            ".war", ".jar", ".class", ".py", ".rb", ".java"
    );

    @Override
    public String upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new RuntimeException("文件名为空");
        }

        // 验证文件类型
        validateFileType(originalFilename);

        // 创建上传目录
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = fileUploadProperties.getUploadPath() + "/" + datePath;
        File directory = new File(filePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 生成文件名
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + suffix;

        // 保存文件
        File targetFile = new File(filePath + "/" + fileName);
        try {
            file.transferTo(targetFile);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败");
        }

        // 返回文件URL
        return fileUploadProperties.getDomain() + "/uploads/" + datePath + "/" + fileName;
    }

    /**
     * 验证文件类型是否允许
     */
    private void validateFileType(String filename) {
        // 获取文件扩展名（小写）
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            throw new RuntimeException("文件类型不支持");
        }

        String extension = filename.substring(lastDotIndex).toLowerCase();

        // 检查是否为禁止的文件类型
        if (BLOCKED_EXTENSIONS.contains(extension)) {
            log.warn("尝试上传禁止的文件类型: {}", filename);
            throw new RuntimeException("文件类型不允许上传");
        }

        // 检查是否为允许的文件类型
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            log.warn("尝试上传未支持的文件类型: {}", filename);
            throw new RuntimeException("不支持该文件类型，请上传允许的文件格式");
        }
    }
}
