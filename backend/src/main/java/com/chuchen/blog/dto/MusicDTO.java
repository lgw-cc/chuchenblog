package com.chuchen.blog.dto;

import lombok.Data;

@Data
public class MusicDTO {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private String url;
    private String coverUrl;
    private Integer duration;
    private Integer sortOrder;
    private Integer status;
}
