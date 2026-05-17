package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.PostDraft;
import com.chuchen.blog.mapper.PostDraftMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostDraftService {

    private final PostDraftMapper postDraftMapper;

    public Result<Void> saveDraft(Long postId, String content) {
        PostDraft draft = new PostDraft();
        draft.setPostId(postId);
        draft.setContent(content);
        draft.setSaveTime(LocalDateTime.now());
        postDraftMapper.insert(draft);
        return Result.success();
    }

    public Result<List<PostDraft>> getDrafts(Long postId) {
        List<PostDraft> drafts = postDraftMapper.selectList(
                new LambdaQueryWrapper<PostDraft>()
                        .eq(PostDraft::getPostId, postId)
                        .orderByDesc(PostDraft::getSaveTime)
                        .last("LIMIT 20")
        );
        return Result.success(drafts);
    }
}
