package com.chuchen.blog.controller;

import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.Music;
import com.chuchen.blog.service.MusicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "音乐接口", description = "音乐相关接口")
public class MusicController {
    private final MusicService musicService;

    @GetMapping("/enabled")
    @Operation(summary = "获取启用的音乐列表", description = "获取所有启用状态的音乐，用于前端播放器")
    public Result<List<Music>> getEnabledMusic() {
        return musicService.getEnabledMusic();
    }
}
