package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.dto.MusicDTO;
import com.chuchen.blog.entity.Music;
import com.chuchen.blog.mapper.MusicMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MusicService {
    private final MusicMapper musicMapper;

    public Result<List<Music>> getEnabledMusic() {
        List<Music> musicList = musicMapper.findByStatus(1);
        return Result.success(musicList);
    }

    public Result<Page<Music>> getMusicPage(int pageNum, int pageSize) {
        Page<Music> page = new Page<>(pageNum, pageSize);
        Page<Music> result = musicMapper.selectPage(page,
            new QueryWrapper<Music>().orderByAsc("sort_order"));
        return Result.success(result);
    }

    public Result<Music> getMusicById(Long id) {
        Music music = musicMapper.selectById(id);
        if (music == null) {
            return Result.error("音乐不存在");
        }
        return Result.success(music);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Music> addMusic(MusicDTO dto) {
        Music music = Music.builder()
            .title(dto.getTitle())
            .artist(dto.getArtist())
            .album(dto.getAlbum())
            .url(dto.getUrl())
            .coverUrl(dto.getCoverUrl())
            .duration(dto.getDuration())
            .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
            .status(dto.getStatus() != null ? dto.getStatus() : 1)
            .build();
        musicMapper.insert(music);
        return Result.success(music);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Music> updateMusic(Long id, MusicDTO dto) {
        Music music = musicMapper.selectById(id);
        if (music == null) {
            return Result.error("音乐不存在");
        }
        music.setTitle(dto.getTitle());
        music.setArtist(dto.getArtist());
        music.setAlbum(dto.getAlbum());
        music.setUrl(dto.getUrl());
        music.setCoverUrl(dto.getCoverUrl());
        music.setDuration(dto.getDuration());
        music.setSortOrder(dto.getSortOrder());
        music.setStatus(dto.getStatus());
        musicMapper.updateById(music);
        return Result.success(music);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteMusic(Long id) {
        musicMapper.deleteById(id);
        return Result.success();
    }
}
