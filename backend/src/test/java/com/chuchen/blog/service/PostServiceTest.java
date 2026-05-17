package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.dto.PostDTO;
import com.chuchen.blog.entity.Post;
import com.chuchen.blog.entity.User;
import com.chuchen.blog.mapper.CommentMapper;
import com.chuchen.blog.mapper.PostMapper;
import com.chuchen.blog.mapper.TagMapper;
import com.chuchen.blog.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostMapper postMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private CommentMapper commentMapper;
    @Mock
    private TagMapper tagMapper;

    @InjectMocks
    private PostService postService;

    private Post samplePost;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        samplePost = new Post();
        samplePost.setId(1L);
        samplePost.setTitle("测试文章");
        samplePost.setContent("# 测试\n\n内容");
        samplePost.setStatus(1);
        samplePost.setUserId(1L);
        samplePost.setViewCount(0);

        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("admin");
        sampleUser.setNickname("管理员");
        sampleUser.setRole("admin");
    }

    @Test
    void getPosts_返回分页结果() {
        Page<Post> page = new Page<>(1, 10);
        page.setRecords(List.of(samplePost));
        page.setTotal(1);
        when(postMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(userMapper.selectById(1L)).thenReturn(sampleUser);
        when(commentMapper.countByArticleId(1L)).thenReturn(5L);

        Result<Page<Post>> result = postService.getPosts(1, 10, 1);

        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getRecords().size());
        assertEquals("管理员", result.getData().getRecords().get(0).getAuthorName());
        assertEquals(5, result.getData().getRecords().get(0).getCommentCount());
    }

    @Test
    void getPostById_文章不存在返回404() {
        when(postMapper.selectById(999L)).thenReturn(null);

        Result<Post> result = postService.getPostById(999L);

        assertEquals(404, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void getPostById_文章存在返回文章并增加浏览量() {
        when(postMapper.selectById(1L)).thenReturn(samplePost);
        when(userMapper.selectById(1L)).thenReturn(sampleUser);
        when(postMapper.updateById(any(Post.class))).thenReturn(1);

        Result<Post> result = postService.getPostById(1L);

        assertEquals(200, result.getCode());
        assertEquals("测试文章", result.getData().getTitle());
        assertEquals(1, result.getData().getViewCount());
        verify(postMapper).updateById(argThat(p -> p.getViewCount() == 1));
    }

    @Test
    void deletePost_管理员可以删除任何文章() {
        mockSecurityContext("admin");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleUser);
        when(postMapper.selectById(1L)).thenReturn(samplePost);
        when(postMapper.deleteById(1L)).thenReturn(1);

        Result<Void> result = postService.deletePost(1L);

        assertEquals(200, result.getCode());
        verify(postMapper).deleteById(1L);
        SecurityContextHolder.clearContext();
    }

    @Test
    void deletePost_非管理员非作者不能删除() {
        mockSecurityContext("otheruser");
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername("otheruser");
        otherUser.setRole("user");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(otherUser);
        when(postMapper.selectById(1L)).thenReturn(samplePost);

        Result<Void> result = postService.deletePost(1L);

        assertEquals(403, result.getCode());
        verify(postMapper, never()).deleteById(anyLong());
        SecurityContextHolder.clearContext();
    }

    @Test
    void createPost_创建文章成功() {
        mockSecurityContext("admin");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleUser);
        when(postMapper.insert(any(Post.class))).thenReturn(1);
        when(tagMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        PostDTO dto = new PostDTO();
        dto.setTitle("新文章");
        dto.setContent("正文内容");
        dto.setTags(List.of("Java"));

        Result<Void> result = postService.createPost(dto);

        assertEquals(200, result.getCode());
        verify(postMapper).insert(argThat(post -> {
            assertEquals("新文章", post.getTitle());
            assertEquals(1L, post.getUserId());
            assertEquals(0, post.getViewCount());
            return true;
        }));
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(String username) {
        Authentication auth = new UsernamePasswordAuthenticationToken(username, null);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }
}
