package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.dto.LoginRequest;
import com.chuchen.blog.dto.LoginResponse;
import com.chuchen.blog.entity.User;
import com.chuchen.blog.mapper.UserMapper;
import com.chuchen.blog.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    private User activeUser;
    private User disabledUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setUsername("admin");
        activeUser.setNickname("管理员");
        activeUser.setPassword("encoded_password");
        activeUser.setRole("admin");
        activeUser.setStatus(1);

        disabledUser = new User();
        disabledUser.setId(2L);
        disabledUser.setUsername("disabled");
        disabledUser.setPassword("encoded_password");
        disabledUser.setRole("user");
        disabledUser.setStatus(0);
    }

    @Test
    void login_成功返回token() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(activeUser);
        when(passwordEncoder.matches("password", "encoded_password")).thenReturn(true);
        when(jwtUtils.generateToken("admin")).thenReturn("mock-jwt-token");

        LoginRequest request = new LoginRequest();
        request.setAccount("admin");
        request.setPassword("password");

        Result<LoginResponse> result = authService.login(request);

        assertEquals(200, result.getCode());
        assertEquals("mock-jwt-token", result.getData().getToken());
        assertEquals("admin", result.getData().getUsername());
        assertEquals("管理员", result.getData().getNickname());
        assertEquals("admin", result.getData().getRole());
    }

    @Test
    void login_用户不存在返回401() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        LoginRequest request = new LoginRequest();
        request.setAccount("nonexistent");
        request.setPassword("password");

        Result<LoginResponse> result = authService.login(request);

        assertEquals(401, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void login_密码错误返回401() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(activeUser);
        when(passwordEncoder.matches("wrong", "encoded_password")).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setAccount("admin");
        request.setPassword("wrong");

        Result<LoginResponse> result = authService.login(request);

        assertEquals(401, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void login_用户被禁用返回403() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(disabledUser);
        when(passwordEncoder.matches("password", "encoded_password")).thenReturn(true);

        LoginRequest request = new LoginRequest();
        request.setAccount("disabled");
        request.setPassword("password");

        Result<LoginResponse> result = authService.login(request);

        assertEquals(403, result.getCode());
        assertNull(result.getData());
    }
}
