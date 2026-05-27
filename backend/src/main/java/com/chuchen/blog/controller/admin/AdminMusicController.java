package com.chuchen.blog.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.dto.MusicDTO;
import com.chuchen.blog.entity.Music;
import com.chuchen.blog.service.IFileService;
import com.chuchen.blog.service.MusicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/music")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
@Tag(name = "音乐管理", description = "音乐管理相关接口")
public class AdminMusicController {
    private final MusicService musicService;
    private final IFileService fileService;

    @GetMapping
    @Operation(summary = "分页获取音乐列表", description = "管理员分页获取音乐列表")
    public Result<Page<Music>> getMusicPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return musicService.getMusicPage(pageNum, pageSize);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取音乐详情", description = "根据ID获取音乐详情")
    public Result<Music> getMusicById(@PathVariable Long id) {
        return musicService.getMusicById(id);
    }

    @PostMapping
    @Operation(summary = "添加音乐", description = "添加新的音乐")
    public Result<Music> addMusic(@RequestBody MusicDTO dto) {
        return musicService.addMusic(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新音乐", description = "更新音乐信息")
    public Result<Music> updateMusic(@PathVariable Long id, @RequestBody MusicDTO dto) {
        return musicService.updateMusic(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除音乐", description = "删除音乐")
    public Result<Void> deleteMusic(@PathVariable Long id) {
        return musicService.deleteMusic(id);
    }

    @PostMapping("/upload")
    @Operation(summary = "上传音乐文件", description = "上传音乐文件到OSS，返回文件URL")
    public Result<Map<String, String>> uploadMusic(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.upload(file);
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", file.getOriginalFilename());
            return Result.success(result);
        } catch (Exception e) {
            log.error("音乐文件上传失败: {}", e.getMessage(), e);
            return Result.error("音乐文件上传失败: " + e.getMessage());
        }
    }
}
