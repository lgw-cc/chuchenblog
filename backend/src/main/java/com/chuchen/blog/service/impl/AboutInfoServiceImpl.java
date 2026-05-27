package com.chuchen.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuchen.blog.entity.AboutInfo;
import com.chuchen.blog.mapper.AboutInfoMapper;
import com.chuchen.blog.service.AboutInfoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AboutInfoServiceImpl extends ServiceImpl<AboutInfoMapper, AboutInfo> implements AboutInfoService {

    @Override
    public AboutInfo getAboutInfo() {
        LambdaQueryWrapper<AboutInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.last("LIMIT 1");
        AboutInfo aboutInfo = getOne(queryWrapper);
        if (aboutInfo == null) {
            // 如果不存在，创建默认数据
            aboutInfo = new AboutInfo();
            aboutInfo.setName("初尘");
            aboutInfo.setTitle("关于我");
            aboutInfo.setBio("热爱技术，分享生活");
            aboutInfo.setSkills(java.util.Arrays.asList("Vue.js", "React", "JavaScript", "TypeScript", "Java", "Spring Boot"));
            save(aboutInfo);
        }
        return aboutInfo;
    }

    @Override
    public void saveAboutInfo(AboutInfo aboutInfo) {
        AboutInfo existing = getAboutInfo();
        if (existing != null) {
            aboutInfo.setId(existing.getId());
            aboutInfo.setUpdatedAt(LocalDateTime.now());
            updateById(aboutInfo);
        } else {
            aboutInfo.setCreatedAt(LocalDateTime.now());
            aboutInfo.setUpdatedAt(LocalDateTime.now());
            save(aboutInfo);
        }
    }
}
