package com.chuchen.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "about_info", autoResultMap = true)
public class AboutInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String title;
    private String avatarUrl;
    private String bio;
    private String statsJson;
    private String socialLinksJson;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> skills;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<ExperienceItem> experience;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class ExperienceItem {
        private String date;
        private String title;
        private String description;
        private String details;
    }
}
