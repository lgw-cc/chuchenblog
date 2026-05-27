package com.chuchen.blog.controller;

import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.AboutInfo;
import com.chuchen.blog.service.AboutInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "AboutInfo", description = "关于页面管理")
public class AboutInfoController {

    private final AboutInfoService aboutInfoService;

    @Operation(summary = "获取关于页面信息（公开）")
    @GetMapping("/about")
    public Result<AboutInfo> getAboutInfo() {
        AboutInfo aboutInfo = aboutInfoService.getAboutInfo();
        return Result.success(aboutInfo);
    }

    @Operation(summary = "更新关于页面信息（管理员）")
    @PutMapping("/admin/about")
    public Result<Void> updateAboutInfo(@RequestBody AboutInfo aboutInfo) {
        aboutInfoService.saveAboutInfo(aboutInfo);
        return Result.success();
    }
}
