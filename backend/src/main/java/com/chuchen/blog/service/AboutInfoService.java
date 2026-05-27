package com.chuchen.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chuchen.blog.entity.AboutInfo;

public interface AboutInfoService extends IService<AboutInfo> {
    AboutInfo getAboutInfo();
    void saveAboutInfo(AboutInfo aboutInfo);
}
