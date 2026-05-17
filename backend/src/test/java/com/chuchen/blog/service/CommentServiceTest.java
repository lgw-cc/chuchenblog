package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.Comment;
import com.chuchen.blog.entity.Post;
import com.chuchen.blog.entity.SiteConfig;
import com.chuchen.blog.entity.User;
import com.chuchen.blog.event.CommentCreatedEvent;
import com.chuchen.blog.mapper.*;
import com.chuchen.blog.service.impl.CommentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentMapper commentMapper;
    @Mock
    private PostMapper postMapper;
    @Mock
    private PhotoMapper photoMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private SiteConfigMapper siteConfigMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Post samplePost;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        samplePost = new Post();
        samplePost.setId(1L);
        samplePost.setTitle("测试文章");
        samplePost.setUserId(1L);

        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("admin");
        sampleUser.setNickname("管理员");
        sampleUser.setEmail("admin@test.com");
    }

    @Test
    void createComment_文章存在时创建成功() {
        when(postMapper.selectById(1L)).thenReturn(samplePost);
        when(commentMapper.insert(any(Comment.class))).thenAnswer(invocation -> {
            Comment c = invocation.getArgument(0);
            c.setId(10L);
            return 1;
        });

        Result<Comment> result = commentService.createComment(
                1L, 1L, "测试用户", "test@test.com", "评论内容", false, false, null);

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("评论内容", result.getData().getContent());
        verify(commentMapper).insert(any(Comment.class));
    }

    @Test
    void createComment_文章不存在返回404() {
        when(postMapper.selectById(999L)).thenReturn(null);

        Result<Comment> result = commentService.createComment(
                999L, 1L, "测试用户", "test@test.com", "评论内容", false, false, null);

        assertEquals(404, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void getCommentsByArticleId_返回评论列表() {
        Comment comment = new Comment();
        comment.setId(1L);
        comment.setContent("测试评论");
        when(commentMapper.findByArticleId(1L)).thenReturn(List.of(comment));

        Result<List<Comment>> result = commentService.getCommentsByArticleId(1L);

        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertEquals("测试评论", result.getData().get(0).getContent());
    }

    @Test
    void deleteComment_评论存在时删除成功() {
        Comment comment = new Comment();
        comment.setId(1L);
        when(commentMapper.selectById(1L)).thenReturn(comment);
        when(commentMapper.deleteById(1L)).thenReturn(1);

        Result<Void> result = commentService.deleteComment(1L);

        assertEquals(200, result.getCode());
        verify(commentMapper).deleteById(1L);
    }

    @Test
    void deleteComment_评论不存在返回404() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        Result<Void> result = commentService.deleteComment(999L);

        assertEquals(404, result.getCode());
    }

    @Test
    void likeComment_评论存在时点赞成功() {
        Comment comment = new Comment();
        comment.setId(1L);
        when(commentMapper.selectById(1L)).thenReturn(comment);
        when(commentMapper.incrementLikeCount(1L)).thenReturn(1);

        Result<Void> result = commentService.likeComment(1L);

        assertEquals(200, result.getCode());
        verify(commentMapper).incrementLikeCount(1L);
    }

    @Test
    void createGuestComment_成功创建游客评论() {
        when(commentMapper.insert(any(Comment.class))).thenAnswer(invocation -> {
            Comment c = invocation.getArgument(0);
            c.setId(20L);
            return 1;
        });

        Result<Comment> result = commentService.createGuestComment(
                "游客", "guest@test.com", "你好", false, null);

        assertEquals(200, result.getCode());
        assertEquals("你好", result.getData().getContent());
    }

    @Test
    void createGuestComment_内容为空返回400() {
        Result<Comment> result = commentService.createGuestComment(
                "游客", "guest@test.com", "", false, null);

        assertEquals(400, result.getCode());
    }

    @Test
    void createComment_通知博主时发布事件() {
        when(postMapper.selectById(1L)).thenReturn(samplePost);
        when(commentMapper.insert(any(Comment.class))).thenAnswer(invocation -> {
            Comment c = invocation.getArgument(0);
            c.setId(30L);
            return 1;
        });
        SiteConfig config = new SiteConfig();
        config.setConfigValue("admin@test.com");
        when(siteConfigMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(config);

        commentService.createComment(1L, 1L, "用户", "u@test.com", "内容", false, true, null);

        ArgumentCaptor<CommentCreatedEvent> captor = ArgumentCaptor.forClass(CommentCreatedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertEquals("admin@test.com", captor.getValue().getRecipientEmail());
    }
}
